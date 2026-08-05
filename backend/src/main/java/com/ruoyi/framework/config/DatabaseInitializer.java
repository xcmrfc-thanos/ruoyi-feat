package com.ruoyi.framework.config;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.apache.ibatis.session.SqlSessionFactory;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.PostConstruct;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 数据库初始化器（开箱即用）。
 *
 * <p>位于 framework.config，@PostConstruct 先于 system.service.impl 的字典缓存初始化执行，
 * 确保业务表在首次查询前就绪。</p>
 *
 * <p>H2 模式下：</p>
 * <ol>
 *   <li>创建 find_in_set / date_format 函数别名，弥补 H2 对 MySQL 函数的缺失
 *      （mapper XML 中 sysdate() 已统一替换为 now()，无需别名）。</li>
 *   <li>检测 sys_user 表是否存在；不存在则执行 sql/ry_20260417.sql 自动建表 + 灌初始数据。</li>
 * </ol>
 *
 * <p>MySQL 模式下：跳过别名创建（内置支持），仅在表不存在时执行初始化脚本。</p>
 */
@Bean
public class DatabaseInitializer {

    @Autowired
    private SqlSessionFactory sessionFactory;

    @PostConstruct
    public void init() throws Exception {
        DataSource ds = sessionFactory.getConfiguration().getEnvironment().getDataSource();
        try (Connection conn = ds.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            boolean isH2 = "H2".equalsIgnoreCase(meta.getDatabaseProductName());

            if (isH2) {
                createH2Aliases(conn);
            }

            if (!tableExists(conn, "sys_user")) {
                runSchemaScript(conn);
            }
        }
    }

    private boolean tableExists(Connection conn, String tableName) throws Exception {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getTables(conn.getCatalog(), conn.getSchema(),
                tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    private void createH2Aliases(Connection conn) throws Exception {
        // H2 的 CREATE ALIAS AS $$ <java source> $$ 会自动补 public static，故源码内不写修饰符。
        String[] aliases = {
            "CREATE ALIAS IF NOT EXISTS find_in_set AS $$\n" + "int find_in_set(String needle, String csvlist) {\n" + "    if (needle == null || csvlist == null) return 0;\n" + "    String[] parts = csvlist.split(\",\");\n" + "    for (int i = 0; i < parts.length; i++) {\n" + "        if (parts[i].equals(needle)) return i + 1;\n" + "    }\n" + "    return 0;\n" + "}\n" + "$$\n",
            "CREATE ALIAS IF NOT EXISTS date_format AS $$\n" + "String date_format(Object d, String f) {\n" + "    if (d == null || f == null) return null;\n" + "    java.util.Date date;\n" + "    if (d instanceof java.util.Date) {\n" + "        date = (java.util.Date) d;\n" + "    } else {\n" + "        String s = d.toString().trim();\n" + "        try {\n" + "            date = new java.text.SimpleDateFormat(\"yyyy-MM-dd HH:mm:ss\").parse(s);\n" + "        } catch (Exception e) {\n" + "            try {\n" + "                date = new java.text.SimpleDateFormat(\"yyyy-MM-dd\").parse(s);\n" + "            } catch (Exception e2) {\n" + "                return s;\n" + "            }\n" + "        }\n" + "    }\n" + "    String jf = f.replace(\"%Y\", \"yyyy\").replace(\"%y\", \"yy\").replace(\"%m\", \"MM\")\n" + "            .replace(\"%d\", \"dd\").replace(\"%H\", \"HH\").replace(\"%h\", \"hh\")\n" + "            .replace(\"%i\", \"mm\").replace(\"%s\", \"ss\");\n" + "    return new java.text.SimpleDateFormat(jf).format(date);\n" + "}\n" + "$$\n"
        };
        try (Statement stmt = conn.createStatement()) {
            for (String sql : aliases) {
                try {
                    stmt.execute(sql);
                } catch (Exception e) {
                    // 别名已存在或创建失败时忽略（IF NOT EXISTS 已覆盖多数情况）
                    System.err.println("[DatabaseInitializer] alias skipped: " + e.getMessage());
                }
            }
        }
    }

    private void runSchemaScript(Connection conn) throws Exception {
        System.out.println("[DatabaseInitializer] sys_user not found, initializing schema...");
        ScriptRunner runner = new ScriptRunner(conn);
        runner.setAutoCommit(true);
        runner.setStopOnError(true);
        runner.setEscapeProcessing(false);
        // 抑制 ScriptRunner 默认输出
        StringWriter sw = new StringWriter();
        runner.setLogWriter(new PrintWriter(sw));
        try (Reader reader = Resources.getResourceAsReader("sql/ry_20260417.sql")) {
            runner.runScript(reader);
        }
        System.out.println("[DatabaseInitializer] schema initialized.\n" + sw);
    }
}
