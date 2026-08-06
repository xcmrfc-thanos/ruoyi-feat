package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysUser;

/**
 * /system/user/profile 响应（data=SysUser + roleGroup/postGroup）
 */
public class ProfileResult extends R
{
    private SysUser data;

    private String roleGroup;

    private String postGroup;

    public SysUser getData()
    {
        return data;
    }

    public void setData(SysUser data)
    {
        this.data = data;
    }

    public String getRoleGroup()
    {
        return roleGroup;
    }

    public void setRoleGroup(String roleGroup)
    {
        this.roleGroup = roleGroup;
    }

    public String getPostGroup()
    {
        return postGroup;
    }

    public void setPostGroup(String postGroup)
    {
        this.postGroup = postGroup;
    }
}
