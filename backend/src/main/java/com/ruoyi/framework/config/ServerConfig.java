package com.ruoyi.framework.config;

import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.core.server.HttpRequest;
import com.ruoyi.common.utils.ServletUtils;

/**
 * 服务相关配置（Feat 版，去除 Spring/jakarta.servlet 依赖）。
 *
 * @author ruoyi
 */
@Bean
public class ServerConfig
{
    /**
     * 获取完整的请求路径，包括：scheme、host、端口、上下文访问路径
     *
     * @return 服务地址
     */
    public String getUrl()
    {
        HttpRequest request = ServletUtils.getRequest();
        return getDomain(request);
    }

    public static String getDomain(HttpRequest request)
    {
        String uri = request.getRequestURI();
        String scheme = request.getScheme();
        String host = request.getHeader("Host");
        if (host == null || host.isEmpty())
        {
            host = request.getRemoteAddr();
        }
        String contextPath = "";
        String base = scheme + "://" + host;
        // 去掉请求 URI 部分，保留到上下文路径
        if (uri != null && uri.length() > 0 && base.endsWith("/"))
        {
            base = base.substring(0, base.length() - 1);
        }
        return base + contextPath;
    }
}
