package com.ruoyi.framework.satoken;

import cn.dev33.satoken.context.model.SaRequest;
import tech.smartboot.feat.core.common.Cookie;
import tech.smartboot.feat.core.server.HttpRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sa-Token 请求适配器，包装 Feat {@link HttpRequest}。
 * <p>
 * Sa-Token 经 {@code SaHolder.getRequest().getHeader(tokenName)} 读取 token；
 * 配置 token-name=Authorization、token-prefix=Bearer 后，本类的
 * {@link #getHeader} 即从 {@code Authorization: Bearer xxx} 头取值（前缀剥离由 Sa-Token 完成）。
 */
public class SaRequestForFeat implements SaRequest {

    private final HttpRequest request;

    public SaRequestForFeat(HttpRequest request) {
        this.request = request;
    }

    @Override
    public Object getSource() {
        return request;
    }

    @Override
    public String getParam(String name) {
        return request == null ? null : request.getParameter(name);
    }

    @Override
    public List<String> getParamNames() {
        List<String> names = new ArrayList<>();
        if (request != null && request.getParameters() != null) {
            names.addAll(request.getParameters().keySet());
        }
        return names;
    }

    @Override
    public Map<String, String> getParamMap() {
        Map<String, String> map = new HashMap<>();
        if (request != null && request.getParameters() != null) {
            request.getParameters().forEach((k, v) -> map.put(k, v != null && v.length > 0 ? v[0] : null));
        }
        return map;
    }

    @Override
    public String getHeader(String name) {
        return request == null ? null : request.getHeader(name);
    }

    @Override
    public String getCookieValue(String name) {
        return getCookieFirstValue(name);
    }

    @Override
    public String getCookieFirstValue(String name) {
        Cookie[] cookies = request == null ? null : request.getCookies();
        if (cookies == null || name == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    @Override
    public String getCookieLastValue(String name) {
        Cookie[] cookies = request == null ? null : request.getCookies();
        if (cookies == null || name == null) {
            return null;
        }
        String last = null;
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                last = cookie.getValue();
            }
        }
        return last;
    }

    @Override
    public String getRequestPath() {
        return request == null ? null : request.getRequestURI();
    }

    @Override
    public String getUrl() {
        if (request == null) {
            return null;
        }
        String uri = request.getRequestURI();
        String qs = request.getQueryString();
        return qs == null || qs.isEmpty() ? uri : uri + "?" + qs;
    }

    @Override
    public String getMethod() {
        return request == null ? null : request.getMethod();
    }

    @Override
    public Object forward(String path) {
        return null;
    }
}
