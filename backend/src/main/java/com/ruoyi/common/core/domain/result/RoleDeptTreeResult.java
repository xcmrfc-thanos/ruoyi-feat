package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TreeSelect;

import java.util.ArrayList;
import java.util.List;

/**
 * /system/role/deptTree/{roleId} 响应
 */
public class RoleDeptTreeResult extends R
{
    private List<Object> checkedKeys;

    private List<TreeSelect> depts;

    public List<?> getCheckedKeys()
    {
        return checkedKeys;
    }

    public void setCheckedKeys(List<?> checkedKeys)
    {
        this.checkedKeys = checkedKeys == null ? null : new ArrayList<>(checkedKeys);
    }

    public List<TreeSelect> getDepts()
    {
        return depts;
    }

    public void setDepts(List<TreeSelect> depts)
    {
        this.depts = depts;
    }
}
