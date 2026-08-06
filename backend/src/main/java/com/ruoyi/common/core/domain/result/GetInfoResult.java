package com.ruoyi.common.core.domain.result;

import com.alibaba.fastjson2.annotation.JSONField;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysUser;

import java.util.List;

/**
 * /getInfo 响应
 */
public class GetInfoResult extends R
{
    private SysUser user;

    private List<String> roles;

    private List<String> permissions;

    private String pwdChrtype;

    @JSONField(name = "isDefaultModifyPwd")
    private boolean defaultModifyPwd;

    @JSONField(name = "isPasswordExpired")
    private boolean passwordExpired;

    public SysUser getUser()
    {
        return user;
    }

    public void setUser(SysUser user)
    {
        this.user = user;
    }

    public List<String> getRoles()
    {
        return roles;
    }

    public void setRoles(List<String> roles)
    {
        this.roles = roles;
    }

    public List<String> getPermissions()
    {
        return permissions;
    }

    public void setPermissions(List<String> permissions)
    {
        this.permissions = permissions;
    }

    public String getPwdChrtype()
    {
        return pwdChrtype;
    }

    public void setPwdChrtype(String pwdChrtype)
    {
        this.pwdChrtype = pwdChrtype;
    }

    public boolean isDefaultModifyPwd()
    {
        return defaultModifyPwd;
    }

    public void setDefaultModifyPwd(boolean defaultModifyPwd)
    {
        this.defaultModifyPwd = defaultModifyPwd;
    }

    public boolean isPasswordExpired()
    {
        return passwordExpired;
    }

    public void setPasswordExpired(boolean passwordExpired)
    {
        this.passwordExpired = passwordExpired;
    }
}
