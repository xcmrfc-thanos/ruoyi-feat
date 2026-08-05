package com.ruoyi.framework.satoken;

import cn.dev33.satoken.context.SaTokenContext;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.context.model.SaStorage;
import com.ruoyi.framework.holder.FeatContextHolder;
import tech.smartboot.feat.core.server.HttpRequest;
import tech.smartboot.feat.router.Context;

/**
 * Sa-Token 上下文适配器：把 Sa-Token 桥接到 Feat 的 {@link Context}。
 * <p>
 * 经 {@link FeatContextHolder} 取当前请求的 Feat Context，向 Sa-Token 暴露
 * request/response/storage/isValid。由 {@code LoginRouterInterceptor} 在请求入口
 * set/clear FeatContextHolder。
 * <p>
 * 注册方式：编程式 {@code SaManager.setSaTokenContext(new SaTokenContextForFeat())}
 * （见 SaTokenConfig），未使用 META-INF/services SPI 以遵守“仅创建 framework/ 下文件”约束。
 */
public class SaTokenContextForFeat implements SaTokenContext {

    @Override
    public SaRequest getRequest() {
        Context ctx = FeatContextHolder.current();
        return ctx == null ? null : new SaRequestForFeat(ctx.Request);
    }

    @Override
    public SaResponse getResponse() {
        Context ctx = FeatContextHolder.current();
        return ctx == null ? null : new SaResponseForFeat(ctx.Response);
    }

    @Override
    public SaStorage getStorage() {
        Context ctx = FeatContextHolder.current();
        HttpRequest request = ctx == null ? null : ctx.Request;
        return SaStorageForFeat.current(request);
    }

    @Override
    public boolean isValid() {
        return FeatContextHolder.current() != null;
    }

    /**
     * Ant 风格路径匹配，支持 {@code ?}/{@code *}/{@code **}。
     * Sa-Token 在 {@code SaRouter.match(pattern)} 时回调本方法。
     */
    @Override
    public boolean matchPath(String pattern, String path) {
        if (pattern == null || path == null) {
            return false;
        }
        return doMatch(pattern, path, true);
    }

    private static boolean doMatch(String pattern, String path, boolean fullMatch) {
        if (path.startsWith("/") != pattern.startsWith("/")) {
            return false;
        }
        String[] pattDirs = tokenize(pattern);
        String[] pathDirs = tokenize(path);
        int pattIdxStart = 0;
        int pattIdxEnd = pattDirs.length - 1;
        int pathIdxStart = 0;
        int pathIdxEnd = pathDirs.length - 1;

        while (pattIdxStart <= pattIdxEnd && pathIdxStart <= pathIdxEnd) {
            String pattDir = pattDirs[pattIdxStart];
            if ("**".equals(pattDir)) {
                break;
            }
            if (!matchStrings(pattDir, pathDirs[pathIdxStart])) {
                return false;
            }
            pattIdxStart++;
            pathIdxStart++;
        }
        if (pathIdxStart > pathIdxEnd) {
            if (pattIdxStart > pattIdxEnd) {
                return pattern.endsWith("/") == path.endsWith("/");
            }
            if (!fullMatch) {
                return true;
            }
            if (pattIdxStart == pattIdxEnd && "*".equals(pattDirs[pattIdxStart])) {
                return path.endsWith("/");
            }
            for (int i = pattIdxStart; i <= pattIdxEnd; i++) {
                if (!"**".equals(pattDirs[i])) {
                    return false;
                }
            }
            return true;
        } else if (pattIdxStart > pattIdxEnd) {
            return false;
        }
        while (pattIdxStart <= pattIdxEnd && pathIdxStart <= pathIdxEnd) {
            String pattDir = pattDirs[pattIdxEnd];
            if ("**".equals(pattDir)) {
                break;
            }
            if (!matchStrings(pattDir, pathDirs[pathIdxEnd])) {
                return false;
            }
            pattIdxEnd--;
            pathIdxEnd--;
        }
        if (pathIdxStart > pathIdxEnd) {
            for (int i = pattIdxStart; i <= pattIdxEnd; i++) {
                if (!"**".equals(pattDirs[i])) {
                    return false;
                }
            }
            return true;
        }
        while (pattIdxStart != pattIdxEnd && pathIdxStart <= pathIdxEnd) {
            int patIdxTmp = -1;
            for (int i = pattIdxStart + 1; i <= pattIdxEnd; i++) {
                if ("**".equals(pattDirs[i])) {
                    patIdxTmp = i;
                    break;
                }
            }
            if (patIdxTmp == pattIdxStart + 1) {
                pattIdxStart++;
                continue;
            }
            int patLength = patIdxTmp - pattIdxStart - 1;
            int strLength = pathIdxEnd - pathIdxStart + 1;
            int foundIdx = -1;
            strLoop:
            for (int i = 0; i <= strLength - patLength; i++) {
                for (int j = 0; j < patLength; j++) {
                    String subPat = pattDirs[pattIdxStart + j + 1];
                    String subStr = pathDirs[pathIdxStart + i + j];
                    if (!matchStrings(subPat, subStr)) {
                        continue strLoop;
                    }
                }
                foundIdx = pathIdxStart + i;
                break;
            }
            if (foundIdx == -1) {
                return false;
            }
            pattIdxStart = patIdxTmp;
            pathIdxStart = foundIdx + patLength;
        }
        for (int i = pattIdxStart; i <= pattIdxEnd; i++) {
            if (!"**".equals(pattDirs[i])) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchStrings(String pattern, String str) {
        char[] pat = pattern.toCharArray();
        char[] txt = str.toCharArray();
        int p = 0, t = 0, starIdx = -1, match = 0;
        while (t < txt.length) {
            if (p < pat.length && (pat[p] == '?' || pat[p] == txt[t])) {
                p++;
                t++;
            } else if (p < pat.length && pat[p] == '*') {
                starIdx = p;
                match = t;
                p++;
            } else if (starIdx != -1) {
                p = starIdx + 1;
                match++;
                t = match;
            } else {
                return false;
            }
        }
        while (p < pat.length && pat[p] == '*') {
            p++;
        }
        return p == pat.length;
    }

    private static String[] tokenize(String path) {
        String trimmed = path.startsWith("/") ? path.substring(1) : path;
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return trimmed.split("/");
    }
}
