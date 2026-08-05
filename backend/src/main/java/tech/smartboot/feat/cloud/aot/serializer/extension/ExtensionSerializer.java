/*
 *  Copyright (C) [2024] smartboot [zhengjunweimail@163.com]
 *
 *  企业用户未经smartboot组织特别许可，需遵循Apache-2.0开源协议合理合法使用本项目。
 *
 *   Enterprise users are required to use this project reasonably
 *   and legally in accordance with the Apache-2.0 open source agreement
 *  without special permission from the smartboot organization.
 */

package tech.smartboot.feat.cloud.aot.serializer.extension;

import tech.smartboot.feat.cloud.aot.Serializer;

import javax.annotation.processing.ProcessingEnvironment;
import java.io.PrintWriter;

/**
 * @author 三刀
 * @version v1.0 1/12/26
 */
public class ExtensionSerializer implements Serializer {
    protected final ProcessingEnvironment processingEnv;
    protected final String config;
    protected final PrintWriter printWriter;

    public ExtensionSerializer(ProcessingEnvironment processingEnv, String config, PrintWriter printWriter) {
        this.processingEnv = processingEnv;
        this.config = config;
        this.printWriter = printWriter;
    }

    /**
     * 生成「优先读环境变量、回退到 YAML 编译期值」的 Java 表达式。
     * <p>
     * 编译期落盘的代码中以三元表达式方式选择配置源，运行时无需任何额外处理。
     *
     * @param environmentVariable 环境变量名
     * @param fallback            编译期 YAML 中读取的兜底字符串（可为空、可为 null）
     * @return 可直接拼入 Java 源的三元表达式
     */
    protected String runtimeValue(String environmentVariable, String fallback) {
        return "System.getenv(\"" + environmentVariable + "\") != null ? System.getenv(\""
                + environmentVariable + "\") : " + literal(fallback);
    }

    /**
     * 将编译期字符串字面量转义为合法的 Java 字符串字面量。
     * <p>
     * 处理反斜杠、换行与双引号，避免嵌入到生成代码时引发语法错误。
     *
     * @param value 原始字符串
     * @return Java 字符串字面量（含外侧双引号；null 返回 {@code null}）
     */
    protected String literal(String value) {
        if (value == null) {
            return "null";
        }
        return "\"" + value.replace("\\", "\\\\").replace("\n", "\\n").replace("\"", "\\\"") + "\"";
    }
}
