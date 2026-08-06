package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;

/**
 * /system/notice/listTop 响应（data + unreadCount）。
 * <p>
 * data 使用 Object 类型以避免 SysNotice.isRead 字段触发 AOT boolean getter 不匹配。
 */
public class NoticeListResult extends R
{
    private Object data;

    private long unreadCount;

    public Object getData()
    {
        return data;
    }

    public void setData(Object data)
    {
        this.data = data;
    }

    public long getUnreadCount()
    {
        return unreadCount;
    }

    public void setUnreadCount(long unreadCount)
    {
        this.unreadCount = unreadCount;
    }
}
