package com.ruoyi.common.core.page;

import com.ruoyi.common.core.text.Convert;
import com.ruoyi.framework.holder.FeatContextHolder;

/**
 * 表格数据处理
 * 
 * @author ruoyi
 */
public class TableSupport
{
    /**
     * 当前记录起始索引
     */
    public static final String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static final String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static final String ORDER_BY_COLUMN = "orderByColumn";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static final String IS_ASC = "isAsc";

    /**
     * 分页参数合理化
     */
    public static final String REASONABLE = "reasonable";

    /**
     * 封装分页对象
     */
    public static PageDomain getPageDomain()
    {
        PageDomain pageDomain = new PageDomain();
        pageDomain.setPageNum(Convert.toInt(getParameter(PAGE_NUM), 1));
        pageDomain.setPageSize(Convert.toInt(getParameter(PAGE_SIZE), 10));
        pageDomain.setOrderByColumn(getParameter(ORDER_BY_COLUMN));
        pageDomain.setIsAsc(getParameter(IS_ASC));
        pageDomain.setReasonable(Convert.toBool(getParameter(REASONABLE)));
        return pageDomain;
    }

    public static PageDomain buildPageRequest()
    {
        return getPageDomain();
    }

    /**
     * 从当前 Feat 请求上下文中获取请求参数
     */
    private static String getParameter(String name)
    {
        return FeatContextHolder.current().Request.getParameter(name);
    }
}
