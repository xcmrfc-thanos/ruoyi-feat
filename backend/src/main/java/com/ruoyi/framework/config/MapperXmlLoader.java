package com.ruoyi.framework.config;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactory;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.PostConstruct;

import java.io.InputStream;

@Bean
public class MapperXmlLoader {

    @Autowired
    private SqlSessionFactory sessionFactory;

    @PostConstruct
    public void init() throws Exception {
        Configuration config = sessionFactory.getConfiguration();
        // Mapper XML 使用短类型别名（如 type="SysConfig"/"SysDept"），需注册 domain 包别名。
        // AOT 生成的 Configuration 未读 mybatis-config-h2.xml 的 <typeAliases>，故在此补注册。
        // 注意：SysUser/SysRole/SysMenu/SysDept/SysDictData/SysDictType 位于 common.core.domain.entity。
        config.getTypeAliasRegistry().registerAliases("com.ruoyi.system.domain");
        config.getTypeAliasRegistry().registerAliases("com.ruoyi.quartz.domain");
        config.getTypeAliasRegistry().registerAliases("com.ruoyi.common.core.domain.entity");
        String[] xmlFiles = {
            "mapper/system/SysConfigMapper.xml",
            "mapper/system/SysDeptMapper.xml",
            "mapper/system/SysDictDataMapper.xml",
            "mapper/system/SysDictTypeMapper.xml",
            "mapper/system/SysLogininforMapper.xml",
            "mapper/system/SysMenuMapper.xml",
            "mapper/system/SysNoticeMapper.xml",
            "mapper/system/SysNoticeReadMapper.xml",
            "mapper/system/SysOperLogMapper.xml",
            "mapper/system/SysPostMapper.xml",
            "mapper/system/SysRoleDeptMapper.xml",
            "mapper/system/SysRoleMapper.xml",
            "mapper/system/SysRoleMenuMapper.xml",
            "mapper/system/SysUserMapper.xml",
            "mapper/system/SysUserPostMapper.xml",
            "mapper/system/SysUserRoleMapper.xml",
            "mapper/quartz/SysJobMapper.xml",
            "mapper/quartz/SysJobLogMapper.xml"
        };
        for (String xmlFile : xmlFiles) {
            try (InputStream is = Resources.getResourceAsStream(xmlFile)) {
                XMLMapperBuilder parser = new XMLMapperBuilder(
                    is, config, xmlFile, config.getSqlFragments());
                parser.parse();
            }
        }
    }
}
