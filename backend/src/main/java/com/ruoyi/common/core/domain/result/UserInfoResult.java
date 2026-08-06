package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysPost;

import java.util.ArrayList;
import java.util.List;

/**
 * /system/user/ 详情响应（含 data=SysUser + 额外字段）
 */
public class UserInfoResult extends R
{
    private SysUser data;

    private List<Object> postIds;

    private List<Object> roleIds;

    private List<SysRole> roles;

    private List<SysPost> posts;

    public SysUser getData()
    {
        return data;
    }

    public void setData(SysUser data)
    {
        this.data = data;
    }

    public List<?> getPostIds()
    {
        return postIds;
    }

    public void setPostIds(List<?> postIds)
    {
        this.postIds = postIds == null ? null : new ArrayList<>(postIds);
    }

    public List<?> getRoleIds()
    {
        return roleIds;
    }

    public void setRoleIds(List<?> roleIds)
    {
        this.roleIds = roleIds == null ? null : new ArrayList<>(roleIds);
    }

    public List<SysRole> getRoles()
    {
        return roles;
    }

    public void setRoles(List<SysRole> roles)
    {
        this.roles = roles;
    }

    public List<SysPost> getPosts()
    {
        return posts;
    }

    public void setPosts(List<SysPost> posts)
    {
        this.posts = posts;
    }
}
