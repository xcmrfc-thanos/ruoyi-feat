package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TreeSelect;

import java.util.ArrayList;
import java.util.List;

/**
 * /system/menu/roleMenuTreeselect/{roleId} 响应
 */
public class MenuTreeResult extends R
{
    private List<Object> checkedKeys;

    private List<TreeSelect> menus;

    public List<?> getCheckedKeys()
    {
        return checkedKeys;
    }

    public void setCheckedKeys(List<?> checkedKeys)
    {
        this.checkedKeys = checkedKeys == null ? null : new ArrayList<>(checkedKeys);
    }

    public List<TreeSelect> getMenus()
    {
        return menus;
    }

    public void setMenus(List<TreeSelect> menus)
    {
        this.menus = menus;
    }
}
