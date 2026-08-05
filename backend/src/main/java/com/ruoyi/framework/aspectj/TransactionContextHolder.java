package com.ruoyi.framework.aspectj;

import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

/**
 * 事务资源持有器：静态 {@link SqlSessionFactory} + 线程绑定 {@link SqlSession}。
 * <p>
 * {@link TransactionalInterceptor} 在事务方法入口 openSession(false) 并 bind，出口 commit/rollback。
 * 需要参与同一事务的 Service 代码经 {@link #currentSession()} 取会话，再
 * {@code session.getMapper(XxxMapper.class)} 获取绑定该会话的 Mapper（而非注入的自动提交 Mapper）。
 * <p>
 * {@link SqlSessionFactory} 由 {@code TransactionConfig}（@Bean @PostConstruct）在启动期注入。
 */
public final class TransactionContextHolder {

    private static volatile SqlSessionFactory factory;
    private static final ThreadLocal<SqlSession> SESSION = new ThreadLocal<>();

    private TransactionContextHolder() {
    }

    public static void setFactory(SqlSessionFactory sqlSessionFactory) {
        factory = sqlSessionFactory;
    }

    public static SqlSessionFactory getFactory() {
        if (factory == null) {
            throw new IllegalStateException("SqlSessionFactory not initialized; check TransactionConfig/@Bean.order");
        }
        return factory;
    }

    public static void bind(SqlSession session) {
        SESSION.set(session);
    }

    public static SqlSession currentSession() {
        return SESSION.get();
    }

    public static void clear() {
        SESSION.remove();
    }
}
