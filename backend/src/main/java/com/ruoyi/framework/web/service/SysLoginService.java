package com.ruoyi.framework.web.service;

import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.user.BlackListException;
import com.ruoyi.common.exception.user.CaptchaException;
import com.ruoyi.common.exception.user.CaptchaExpireException;
import com.ruoyi.common.exception.user.UserNotExistsException;
import com.ruoyi.common.exception.user.UserPasswordNotMatchException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.system.domain.SysLogininfor;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysLogininforService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 登录校验方法（Sa-Token 版，去除 Spring Security AuthenticationManager）。
 *
 * @author ruoyi
 */
@Bean("loginService")
public class SysLoginService
{
    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysLogininforService logininforService;

    @Autowired
    private SysPermissionService permissionService;

    /**
     * 登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @param code     验证码
     * @param uuid     唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid)
    {
        // 验证码校验
        validateCaptcha(username, code, uuid);
        // 登录前置校验
        loginPreCheck(username, password);
        // 查询用户
        SysUser user = userService.selectUserByUserName(username);
        if (user == null)
        {
            recordLogininfor(username, Constants.LOGIN_FAIL, "用户不存在/密码错误");
            throw new UserNotExistsException();
        }
        if (com.ruoyi.common.utils.SecurityUtils.isAdmin(user.getUserId()) && !user.isAdmin())
        {
            // 兼容：仅以 userId 判定管理员
        }
        // 校验密码与锁定
        passwordService.validate(user, username, password);
        recordLogininfor(username, Constants.LOGIN_SUCCESS, "登录成功");
        // 构建 LoginUser 并登录
        LoginUser loginUser = new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
        // 记录登录信息
        recordLoginInfo(user.getUserId());
        // 生成 token
        return tokenService.createToken(loginUser);
    }

    /**
     * 登出
     */
    public void logout()
    {
        try
        {
            LoginUser loginUser = com.ruoyi.common.utils.SecurityUtils.getLoginUser();
            if (loginUser != null)
            {
                recordLogininfor(loginUser.getUsername(), Constants.LOGIN_SUCCESS, "退出成功");
            }
        }
        catch (Exception ignored)
        {
        }
        tokenService.delLoginUser(currentToken());
    }

    private String currentToken()
    {
        try
        {
            return cn.dev33.satoken.stp.StpUtil.getTokenValue();
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /**
     * 校验验证码
     */
    public void validateCaptcha(String username, String code, String uuid)
    {
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
            String captcha = redisCache.getCacheObject(verifyKey);
            if (captcha == null)
            {
                recordLogininfor(username, Constants.LOGIN_FAIL, "验证码已失效");
                throw new CaptchaExpireException();
            }
            redisCache.deleteObject(verifyKey);
            if (!code.equalsIgnoreCase(captcha))
            {
                recordLogininfor(username, Constants.LOGIN_FAIL, "验证码错误");
                throw new CaptchaException();
            }
        }
    }

    /**
     * 登录前置校验
     */
    public void loginPreCheck(String username, String password)
    {
        // 用户名或密码为空 错误
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            recordLogininfor(username, Constants.LOGIN_FAIL, "用户名/密码必须填写");
            throw new UserNotExistsException();
        }
        // 密码如果不在指定范围内 错误
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            recordLogininfor(username, Constants.LOGIN_FAIL, "用户不存在/密码错误");
            throw new UserPasswordNotMatchException();
        }
        // 用户名不在指定范围内 错误
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            recordLogininfor(username, Constants.LOGIN_FAIL, "用户不存在/密码错误");
            throw new UserPasswordNotMatchException();
        }
        // IP黑名单校验
        String blackStr = configService.selectConfigByKey("sys.login.blackIPList");
        if (IpUtils.isMatchedIp(blackStr, IpUtils.getIpAddr()))
        {
            recordLogininfor(username, Constants.LOGIN_FAIL, "当前IP禁止登录");
            throw new BlackListException();
        }
    }

    /**
     * 记录登录信息
     */
    public void recordLoginInfo(Long userId)
    {
        userService.updateLoginInfo(userId, IpUtils.getIpAddr(), DateUtils.getNowDate());
    }

    /**
     * 异步记录登录日志（这里同步写入 sys_logininfor）。
     */
    private void recordLogininfor(String username, String status, String message)
    {
        try
        {
            SysLogininfor logininfor = new SysLogininfor();
            logininfor.setUserName(username);
            logininfor.setIpaddr(IpUtils.getIpAddr());
            logininfor.setStatus(status);
            logininfor.setMsg(message);
            logininfor.setLoginTime(DateUtils.getNowDate());
            logininforService.insertLogininfor(logininfor);
        }
        catch (Exception e)
        {
            // 日志记录失败不影响登录主流程
        }
    }
}
