package com.ruoyi.framework.config;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.quartz.service.ISysJobLogService;
import com.ruoyi.quartz.service.ISysJobService;
import com.ruoyi.quartz.task.RyTask;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.PostConstruct;

/**
 * 将 Feat 容器管理的 Bean 注册到 {@link SpringUtils} 静态注册表，
 * 供 cp 自 ruoyi 的工具类（DictUtils / JobInvokeUtil / ScheduleUtils / AbstractQuartzJob）
 * 在非注入环境通过 SpringUtils.getBean(...) 获取。
 *
 * <p>Feat 的 ApplicationContext 为 cloudServer() 内局部对象，外部不可达；
 * 且 ApplicationContext.start()（含 @PostConstruct 阶段）在 cloudServer() 内同步执行。
 * 故采用 @PostConstruct 桥接：本 Bean 位于 framework.config，其 postConstruct 先于
 * system.service.impl（如 SysDictTypeServiceImpl 字典缓存初始化）执行，
 * 从而在字典缓存加载前完成 RedisCache 注册。</p>
 */
@Bean("featSpringBridge")
public class FeatSpringBridge {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysJobLogService jobLogService;

    @Autowired
    private ISysJobService jobService;

    @Autowired
    private RyTask ryTask;

    @PostConstruct
    public void init() {
        if (redisCache != null) {
            SpringUtils.registerBean(RedisCache.class, redisCache);
            SpringUtils.registerBean("redisCache", redisCache);
        }
        if (jobLogService != null) {
            SpringUtils.registerBean(ISysJobLogService.class, jobLogService);
            SpringUtils.registerBean("jobLogService", jobLogService);
        }
        if (jobService != null) {
            SpringUtils.registerBean(ISysJobService.class, jobService);
            SpringUtils.registerBean("jobService", jobService);
        }
        if (ryTask != null) {
            SpringUtils.registerBean("ryTask", ryTask);
        }
    }
}
