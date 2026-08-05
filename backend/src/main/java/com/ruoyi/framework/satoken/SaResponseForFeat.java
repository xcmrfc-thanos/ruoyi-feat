package com.ruoyi.framework.satoken;

import cn.dev33.satoken.context.model.SaResponse;
import tech.smartboot.feat.core.server.HttpResponse;

/**
 * Sa-Token 响应适配器，包装 Feat {@link HttpResponse}。
 * <p>
 * 登录时 Sa-Token 经 {@code SaHolder.getResponse().setHeader(tokenName, tokenValue)}
 * 将新 token 写回响应头（Authorization: Bearer xxx）。
 */
public class SaResponseForFeat implements SaResponse {

    private final HttpResponse response;

    public SaResponseForFeat(HttpResponse response) {
        this.response = response;
    }

    @Override
    public Object getSource() {
        return response;
    }

    @Override
    public SaResponseForFeat setHeader(String name, String value) {
        response.setHeader(name, value);
        return this;
    }

    @Override
    public SaResponseForFeat addHeader(String name, String value) {
        response.setHeader(name, value);
        return this;
    }

    @Override
    public SaResponseForFeat setStatus(int sc) {
        response.setHttpStatus(sc, "");
        return this;
    }

    @Override
    public Object redirect(String url) {
        response.setHttpStatus(302, "Found");
        response.setHeader("Location", url);
        return null;
    }
}
