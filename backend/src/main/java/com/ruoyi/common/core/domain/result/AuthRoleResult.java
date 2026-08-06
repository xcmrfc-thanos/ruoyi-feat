package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;

import java.util.List;

/**
 * /system/user/authRole/{userId} 响应
 */
public class AuthRoleResult extends R
{
    private SysUser user;

    private List<SysRole> roles;

    public SysUser getUser()
    {
        return user;
    }

    public void setUser(SysUser user)
    {
        this.user = user;
    }

    public List<SysRole> getRoles()
    {
        return roles;
    }

    public void setRoles(List<SysRole> roles)
    {
        this.roles = roles;
    }
}
