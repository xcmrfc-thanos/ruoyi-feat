package com.ruoyi.common.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * i18n 资源消息工具
 *
 * <p>从 classpath 下的 {@code i18n/messages.properties}（UTF-8）加载消息，按 key 解析，
 * 并使用 {@link MessageFormat} 填充参数。key 未命中时回退为 key 本身，避免向前端返回 null。</p>
 *
 * <p>feat 版本不走 Spring MessageSource，因此采用手动 UTF-8 加载 {@link Properties} 的方式，
 * 兼容 Java 8、无废弃 API。如需多语言，可扩展为按 Locale 选择不同资源文件。</p>
 *
 * @author ruoyi
 */
public final class MessageUtils
{
    private static final Logger log = LoggerFactory.getLogger(MessageUtils.class);

    /** 资源文件基础名（classpath 相对路径，不含 .properties 后缀） */
    private static final String BASE_NAME = "i18n/messages";

    private static final Properties MESSAGES = load();

    private MessageUtils()
    {
    }

    /**
     * 根据消息键和参数获取消息
     *
     * @param code 消息键
     * @param args 参数
     * @return 国际化消息；code 为 null 返回 null；key 未命中返回 key 本身
     */
    public static String message(String code, Object... args)
    {
        if (code == null)
        {
            return null;
        }
        String pattern = MESSAGES.getProperty(code);
        if (pattern == null)
        {
            return code;
        }
        if (args == null || args.length == 0)
        {
            return pattern;
        }
        return MessageFormat.format(pattern, args);
    }

    private static Properties load()
    {
        Properties props = new Properties();
        String resource = BASE_NAME + ".properties";
        try (InputStream in = classLoader().getResourceAsStream(resource))
        {
            if (in == null)
            {
                log.warn("未找到 i18n 资源文件: {}，MessageUtils 将回退为返回 key", resource);
                return props;
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8))
            {
                props.load(reader);
            }
        }
        catch (IOException e)
        {
            log.error("加载 i18n 资源文件失败: {}", resource, e);
        }
        return props;
    }

    private static ClassLoader classLoader()
    {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        return cl != null ? cl : MessageUtils.class.getClassLoader();
    }
}
