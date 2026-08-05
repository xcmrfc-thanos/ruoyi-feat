package com.ruoyi.framework.config;

import org.apache.ibatis.session.SqlSessionFactory;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.PostConstruct;
import com.ruoyi.framework.aspectj.TransactionContextHolder;

/**
 * 事务资源装配：把 Feat AOT 注册的 {@code sessionFactory} Bean 注入
 * {@link TransactionContextHolder}，供 {@code TransactionalInterceptor} 使用。
 * <p>
 * {@code sessionFactory} 在 loadBean 阶段由 MybatisSerializer 生成，本 @Bean 的
 * {@code @Autowired}（autowired 阶段，按字段名取 Bean）+ {@code @PostConstruct} 在其后执行。
 */
@Bean
public class TransactionConfig {

    @Autowired
    private SqlSessionFactory sessionFactory;

    @PostConstruct
    public void init() {
        TransactionContextHolder.setFactory(sessionFactory);
    }
}
