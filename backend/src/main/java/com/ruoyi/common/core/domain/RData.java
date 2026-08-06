package com.ruoyi.common.core.domain;

/**
 * 携带 data 字段的统一响应 POJO。
 *
 * @param <T> data 的具体类型；声明为具体类型时 Feat AOT 可生成静态序列化代码，
 *            声明为 {@code Object} 时退化为运行时 fastjson 序列化。
 * @author ruoyi
 */
public class RData<T> extends R
{
    private T data;

    public RData()
    {
    }

    public static <T> RData<T> ok(T data)
    {
        RData<T> r = new RData<>();
        r.success();
        r.data = data;
        return r;
    }

    public static <T> RData<T> ok(String msg, T data)
    {
        RData<T> r = new RData<>();
        r.success(msg);
        r.data = data;
        return r;
    }

    public T getData()
    {
        return data;
    }

    public void setData(T data)
    {
        this.data = data;
    }
}
