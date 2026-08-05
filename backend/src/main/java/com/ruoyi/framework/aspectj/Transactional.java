package com.ruoyi.framework.aspectj;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 声明式事务注解（替代 Spring {@code @Transactional}）。
 * <p>
 * 标注在 Service 方法上，配合 {@code @Interceptors(TransactionalInterceptor.class)} 使用。
 * RUNTIME 保留，供 {@link TransactionalInterceptor} 反射读取。
 * <p>
 * SPIKE 9.4 限制：见 {@link TransactionalInterceptor} 说明——AOT 生成的 Mapper 每次调用
 * 自开自提交 {@code openSession(true)}，本注解的拦截器无法对注入的 Mapper 透明生效；
 * 需要原子多表写的 Service 须改用 {@link TransactionContextHolder#currentSession()} 的 Mapper。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Transactional {

    /**
     * 回滚异常类型（兼容 RuoYi 原生 {@code @Transactional(rollbackFor = Exception.class)} 用法）。
     * 当前 {@link TransactionalInterceptor} 按异常类型统一回滚，本属性仅作声明保留。
     */
    Class<? extends Throwable>[] rollbackFor() default {};
}
