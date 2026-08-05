package com.ruoyi.framework.web.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.UserAgentUtils;
import com.ruoyi.common.utils.ip.AddressUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * token 验证处理（Sa-Token 版）。
 * <p>
 * 取代原 JWT + Redis 实现：登录态完全由 Sa-Token 管理（token 写响应头、会话存 Redis）。
 * LoginUser 经 {@link SecurityUtils#setLoginUser} 存入 Sa-Token 会话。
 *
 * @author ruoyi
 */
@Bean
public class TokenService
{
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    @Autowired
    private com.ruoyi.common.core.redis.RedisCache redisCache;

    /**
     * 创建令牌：Sa-Token 登录并将 LoginUser 存入会话。
     *
     * @param loginUser 登录用户
     * @return 令牌
     */
    public String createToken(LoginUser loginUser)
    {
        StpUtil.login(loginUser.getUserId());
        String token = StpUtil.getTokenValue();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        SecurityUtils.setLoginUser(loginUser);
        redisCache.setCacheObject(CacheConstants.LOGIN_TOKEN_KEY + token, loginUser);
        return token;
    }

    /**
     * 获取当前登录用户身份信息。
     */
    public LoginUser getLoginUser()
    {
        return SecurityUtils.getLoginUser();
    }

    /**
     * 设置用户身份信息（刷新会话缓存）。
     */
    public void setLoginUser(LoginUser loginUser)
    {
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken()))
        {
            loginUser.setLoginTime(System.currentTimeMillis());
            SecurityUtils.setLoginUser(loginUser);
        }
    }

    /**
     * 删除用户身份信息（登出）。
     */
    public void delLoginUser(String token)
    {
        if (StringUtils.isNotEmpty(token))
        {
            redisCache.deleteObject(CacheConstants.LOGIN_TOKEN_KEY + token);
            try
            {
                StpUtil.logoutByTokenValue(token);
            }
            catch (Exception e)
            {
                log.error("登出异常'{}'", e.getMessage());
            }
        }
    }

    /**
     * 刷新令牌有效期（Sa-Token 会话自动续期，此处刷新 LoginUser 缓存）。
     */
    public void refreshToken(LoginUser loginUser)
    {
        loginUser.setLoginTime(System.currentTimeMillis());
        SecurityUtils.setLoginUser(loginUser);
    }

    /**
     * 验证令牌有效期（Sa-Token 自动校验，此处空实现保持兼容）。
     */
    public void verifyToken(LoginUser loginUser)
    {
        // Sa-Token 在 checkLogin 时自动校验会话有效期，无需手动处理
    }

    /**
     * 设置用户代理信息
     */
    public void setUserAgent(LoginUser loginUser)
    {
        String userAgent = ServletUtils.getRequest().getHeader("User-Agent");
        String ip = IpUtils.getIpAddr();
        loginUser.setIpaddr(ip);
        loginUser.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
        loginUser.setBrowser(UserAgentUtils.getBrowser(userAgent));
        loginUser.setOs(UserAgentUtils.getOperatingSystem(userAgent));
    }

    /**
     * 角色权限变更后，刷新所有持有该角色的在线用户权限。
     *
     * @param roleId            变更的角色ID
     * @param permissionService 权限服务
     */
    public void refreshPermissionByRoleId(Long roleId, SysPermissionService permissionService)
    {
        List<String> sessionIds = StpUtil.searchSessionId("", 0, -1, false);
        if (sessionIds == null || sessionIds.isEmpty())
        {
            return;
        }
        for (String sessionId : sessionIds)
        {
            try
            {
                SaSession session = StpUtil.getSessionBySessionId(sessionId);
                LoginUser loginUser = (LoginUser) session.get(SecurityUtils.LOGIN_USER_KEY);
                if (loginUser == null || loginUser.getUser() == null || loginUser.getUser().isAdmin())
                {
                    continue;
                }
                boolean hasRole = loginUser.getUser().getRoles() != null
                        && loginUser.getUser().getRoles().stream().anyMatch(r -> roleId.equals(r.getRoleId()));
                if (!hasRole)
                {
                    continue;
                }
                loginUser.setPermissions(permissionService.getMenuPermission(loginUser.getUser()));
                session.set(SecurityUtils.LOGIN_USER_KEY, loginUser);
                log.info("角色[{}]权限变更，已刷新在线用户[{}]的权限缓存", roleId, loginUser.getUsername());
            }
            catch (Exception e)
            {
                log.warn("刷新在线用户权限跳过会话[{}]：{}", sessionId, e.getMessage());
            }
        }
    }
}
