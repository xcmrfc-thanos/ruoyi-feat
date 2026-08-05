package com.ruoyi.common.utils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;

/**
 * 安全服务工具类
 * 
 * 基于 Sa-Token 实现，保持 RuoYi 兼容的静态方法签名。
 * 登录时由登录流调用 {@link #setLoginUser(LoginUser)} 将 LoginUser 存入 Sa-Token 会话。
 * 
 * @author ruoyi
 */
public class SecurityUtils
{
    /**
     * LoginUser 在 Sa-Token 会话中存储的键
     */
    public static final String LOGIN_USER_KEY = "loginUser";

    /**
     * 用户ID
     **/
    public static Long getUserId()
    {
        try
        {
            return StpUtil.getLoginIdAsLong();
        }
        catch (Exception e)
        {
            throw new ServiceException("获取用户ID异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取部门ID
     **/
    public static Long getDeptId()
    {
        try
        {
            return getLoginUser().getDeptId();
        }
        catch (Exception e)
        {
            throw new ServiceException("获取部门ID异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取用户账户
     **/
    public static String getUsername()
    {
        try
        {
            return getLoginUser().getUsername();
        }
        catch (Exception e)
        {
            throw new ServiceException("获取用户账户异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 获取用户
     **/
    public static LoginUser getLoginUser()
    {
        try
        {
            return (LoginUser) StpUtil.getSession().get(LOGIN_USER_KEY);
        }
        catch (Exception e)
        {
            throw new ServiceException("获取用户信息异常", HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 将登录用户信息存入 Sa-Token 会话。
     * 登录流应先调用 {@link StpUtil#login(Object)} 再调用本方法。
     *
     * @param loginUser 登录用户
     */
    public static void setLoginUser(LoginUser loginUser)
    {
        StpUtil.getSession().set(LOGIN_USER_KEY, loginUser);
    }

    /**
     * 生成BCrypt密码
     *
     * @param password 密码
     * @return 加密字符串
     */
    public static String encryptPassword(String password)
    {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * 判断密码是否相同
     *
     * @param rawPassword 真实密码
     * @param encodedPassword 加密后字符
     * @return 结果
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword)
    {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }

    /**
     * 是否为管理员
     * 
     * @return 结果
     */
    public static boolean isAdmin()
    {
        return isAdmin(getUserId());
    }

    /**
     * 是否为管理员
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }

    /**
     * 验证用户是否具备某权限
     * 
     * @param permission 权限字符串
     * @return 用户是否具备某权限
     */
    public static boolean hasPermi(String permission)
    {
        return hasPermi(getLoginUser().getPermissions(), permission);
    }

    /**
     * 判断是否包含权限
     * 
     * @param authorities 权限列表
     * @param permission 权限字符串
     * @return 用户是否具备某权限
     */
    public static boolean hasPermi(Collection<String> authorities, String permission)
    {
        return authorities.stream().filter(StringUtils::hasText)
                .anyMatch(x -> Constants.ALL_PERMISSION.equals(x) || simpleMatch(x, permission));
    }

    /**
     * 验证用户是否拥有某个角色
     * 
     * @param role 角色标识
     * @return 用户是否具备某角色
     */
    public static boolean hasRole(String role)
    {
        List<SysRole> roleList = getLoginUser().getUser().getRoles();
        Collection<String> roles = roleList.stream().map(SysRole::getRoleKey).collect(Collectors.toSet());
        return hasRole(roles, role);
    }

    /**
     * 判断是否包含角色
     * 
     * @param roles 角色列表
     * @param role 角色
     * @return 用户是否具备某角色权限
     */
    public static boolean hasRole(Collection<String> roles, String role)
    {
        return roles.stream().filter(StringUtils::hasText)
                .anyMatch(x -> Constants.SUPER_ADMIN.equals(x) || simpleMatch(x, role));
    }

    /**
     * 简单模式匹配，替代 {@code org.springframework.util.PatternMatchUtils.simpleMatch}。
     * 支持 {@code *} 通配任意字符序列。
     *
     * @param pattern 模式
     * @param str 待匹配字符串
     * @return 是否匹配
     */
    private static boolean simpleMatch(String pattern, String str)
    {
        if (pattern == null || str == null)
        {
            return false;
        }
        int firstIndex = pattern.indexOf('*');
        if (firstIndex == -1)
        {
            return pattern.equals(str);
        }
        if (firstIndex == 0)
        {
            if (pattern.length() == 1)
            {
                return true;
            }
            int nextIndex = pattern.indexOf('*', firstIndex + 1);
            if (nextIndex == -1)
            {
                return str.endsWith(pattern.substring(1));
            }
            String part = pattern.substring(1, nextIndex);
            int idx = str.indexOf(part);
            while (idx != -1)
            {
                if (simpleMatch(pattern.substring(nextIndex), str.substring(idx + part.length())))
                {
                    return true;
                }
                idx = str.indexOf(part, idx + 1);
            }
            return false;
        }
        String prefix = pattern.substring(0, firstIndex);
        if (!str.startsWith(prefix))
        {
            return false;
        }
        return simpleMatch(pattern.substring(firstIndex), str.substring(firstIndex));
    }
}
