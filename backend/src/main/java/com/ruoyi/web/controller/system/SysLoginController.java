package com.ruoyi.web.controller.system;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Param;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptors;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.enums.LimitType;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.RData;
import com.ruoyi.common.core.domain.result.GetInfoResult;
import com.ruoyi.common.core.domain.result.LoginResult;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginBody;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.SysLoginService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.holder.FeatContextHolder;
import com.ruoyi.framework.interceptor.RateLimiterInterceptor;
import com.ruoyi.framework.interceptor.RepeatSubmitInterceptor;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysMenuService;

/**
 * 登录验证
 * 
 * @author ruoyi
 */
@Controller
public class SysLoginController
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ISysConfigService configService;

    /**
     * 登出方法
     */
    @RequestMapping(value = "/logout", method = RequestMethod.POST)
    public R logout()
    {
        loginService.logout();
        return R.ok("退出成功");
    }

    /**
     * 登录方法
     * 
     * @param loginBody 登录信息
     * @return 结果
     */
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    @RateLimiter(key = CacheConstants.RATE_LIMIT_KEY + "login", time = 60, count = 10, limitType = LimitType.IP)
    @RepeatSubmit
    @Interceptors({RateLimiterInterceptor.class, RepeatSubmitInterceptor.class})
    public LoginResult login(LoginBody loginBody)
    {
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());
        LoginResult result = new LoginResult();
        result.success();
        result.setToken(token);
        return result;
    }

    /**
     * 获取用户信息
     * 
     * @return 用户信息
     */
    @RequestMapping(value = "/getInfo", method = RequestMethod.GET)
    public GetInfoResult getInfo()
    {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();
        Set<String> roles = permissionService.getRolePermission(user);
        Set<String> permissions = permissionService.getMenuPermission(user);
        if (loginUser.getPermissions() == null || !loginUser.getPermissions().equals(permissions))
        {
            loginUser.setPermissions(permissions);
            tokenService.refreshToken(loginUser);
        }
        GetInfoResult result = new GetInfoResult();
        result.success();
        result.setUser(user);
        result.setRoles(new ArrayList<>(roles));
        result.setPermissions(new ArrayList<>(permissions));
        result.setPwdChrtype(getSysAccountChrtype());
        result.setDefaultModifyPwd(initPasswordIsModify(user.getPwdUpdateDate()));
        result.setPasswordExpired(passwordIsExpiration(user.getPwdUpdateDate()));
        return result;
    }

    /**
     * 获取路由信息
     * 
     * @return 路由信息
     */
    @RequestMapping(value = "/getRouters", method = RequestMethod.GET)
    public RData<Object> getRouters()
    {
        Long userId = SecurityUtils.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return RData.ok(menuService.buildMenus(menus));
    }

    // 获取用户密码自定义配置规则
    public String getSysAccountChrtype()
    {
        return Convert.toStr(configService.selectConfigByKey("sys.account.chrtype"), "0");
    }

    // 检查初始密码是否提醒修改
    public boolean initPasswordIsModify(Date pwdUpdateDate)
    {
        Integer initPasswordModify = Convert.toInt(configService.selectConfigByKey("sys.account.initPasswordModify"));
        return initPasswordModify != null && initPasswordModify == 1 && pwdUpdateDate == null;
    }

    // 检查密码是否过期
    public boolean passwordIsExpiration(Date pwdUpdateDate)
    {
        Integer passwordValidateDays = Convert.toInt(configService.selectConfigByKey("sys.account.passwordValidateDays"));
        if (passwordValidateDays != null && passwordValidateDays > 0)
        {
            if (StringUtils.isNull(pwdUpdateDate))
            {
                // 如果从未修改过初始密码，直接提醒过期
                return true;
            }
            Date nowDate = DateUtils.getNowDate();
            return DateUtils.differentDaysByMillisecond(nowDate, pwdUpdateDate) > passwordValidateDays;
        }
        return false;
    }
}
