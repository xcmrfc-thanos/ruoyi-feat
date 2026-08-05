package com.ruoyi.framework.aspectj;

import org.apache.ibatis.session.SqlSession;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;

/**
 * 声明式事务拦截器（方法级）。
 * <p>
 * SPIKE 9.4 结论：Feat AOT 的 {@code MapperSerializer} 为每个 Mapper 方法生成
 * {@code try (SqlSession s = factory.openSession(true)) { s.getMapper(...).method(...); }}
 * ——每次调用自开自提交，{@code openSession(true)}，<b>无共享 session，注入点不可注入</b>。
 * 因此本拦截器<b>无法对注入的 Mapper 透明包裹事务</b>（拦截器开的 session 与 Mapper 的 session 互不相干）。
 * <p>
 * 采用手动 Service 级方案：拦截器开 {@code openSession(false)} 并 bind 到
 * {@link TransactionContextHolder}；需要原子多表写的 Service 经
 * {@link TransactionContextHolder#currentSession()} 取会话、用其 {@code getMapper(...)}
 * 执行写操作，拦截器在方法返回时 commit、异常时 rollback。只读/单表写可继续用注入的自动提交 Mapper。
 */
@Interceptor
public class TransactionalInterceptor {

    @AroundInvoke
    public Object around(InvocationContext context) throws Exception {
        if (context.getMethod().getAnnotation(Transactional.class) == null) {
            return context.proceed();
        }
        // 嵌套 @Transactional：加入外层事务，不重复提交
        if (TransactionContextHolder.currentSession() != null) {
            return context.proceed();
        }
        SqlSession session = TransactionContextHolder.getFactory().openSession(false);
        TransactionContextHolder.bind(session);
        try {
            Object result = context.proceed();
            session.commit();
            return result;
        } catch (Exception e) {
            try {
                session.rollback();
            } catch (Exception ignored) {
            }
            throw e;
        } finally {
            TransactionContextHolder.clear();
            session.close();
        }
    }
}
