package com.ruoyi.common.core.domain;

import com.ruoyi.common.constant.HttpStatus;

/**
 * 统一响应基础 POJO（无 data 字段）。
 * <p>
 * Feat AOT 序列化器在编译期按字段生成静态序列化代码，
 * 因此响应类型必须是含 typed field 的 POJO，不能继承 Map。
 *
 * @author ruoyi
 */
public class R
{
    private int code;

    private String msg;

    public R()
    {
    }

    public R(int code, String msg)
    {
        this.code = code;
        this.msg = msg;
    }

    public static R ok()
    {
        return new R(HttpStatus.SUCCESS, "操作成功");
    }

    public static R ok(String msg)
    {
        return new R(HttpStatus.SUCCESS, msg);
    }

    public static R fail()
    {
        return new R(HttpStatus.ERROR, "操作失败");
    }

    public static R fail(String msg)
    {
        return new R(HttpStatus.ERROR, msg);
    }

    public static R fail(int code, String msg)
    {
        return new R(code, msg);
    }

    public static R warn(String msg)
    {
        return new R(HttpStatus.WARN, msg);
    }

    public R success()
    {
        this.code = HttpStatus.SUCCESS;
        this.msg = "操作成功";
        return this;
    }

    public R success(String msg)
    {
        this.code = HttpStatus.SUCCESS;
        this.msg = msg;
        return this;
    }

    public R error()
    {
        this.code = HttpStatus.ERROR;
        this.msg = "操作失败";
        return this;
    }

    public R error(String msg)
    {
        this.code = HttpStatus.ERROR;
        this.msg = msg;
        return this;
    }

    public R error(int code, String msg)
    {
        this.code = code;
        this.msg = msg;
        return this;
    }

    public int getCode()
    {
        return code;
    }

    public void setCode(int code)
    {
        this.code = code;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }
}
