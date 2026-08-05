package com.ruoyi.common.utils.spring;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.ruoyi.common.utils.StringUtils;

/**
 * Feat 容器工具类，方便在非注入环境中获取 Bean。
 * 
 * Feat 无 Spring 的 BeanFactory，且 {@code ApplicationContext} 在启动完成后会释放命名 Bean 表，
 * 故此处维护一份独立的静态注册表，由启动流程（S3/S1）在初始化阶段通过
 * {@link #registerBean(String, Object)} / {@link #registerBean(Class, Object)} 注册运行期所需 Bean。
 * 
 * @author ruoyi
 */
public final class SpringUtils
{
    private static final Map<String, Object> BEAN_MAP = new ConcurrentHashMap<>();

    private SpringUtils()
    {
    }

    /**
     * 注册 Bean
     *
     * @param name Bean 名称
     * @param object Bean 实例
     */
    public static void registerBean(String name, Object object)
    {
        if (StringUtils.isNotEmpty(name))
        {
            BEAN_MAP.put(name, object);
        }
    }

    /**
     * 注册 Bean（按类型名）
     *
     * @param clz Bean 类型
     * @param object Bean 实例
     */
    public static void registerBean(Class<?> clz, Object object)
    {
        if (clz != null)
        {
            BEAN_MAP.put(clz.getName(), object);
        }
    }

    /**
     * 获取对象
     *
     * @param name Bean 名称
     * @return 以所给名字注册的 bean 的实例
     */
    @SuppressWarnings("unchecked")
    public static <T> T getBean(String name)
    {
        return (T) BEAN_MAP.get(name);
    }

    /**
     * 获取类型为 requiredType 的对象
     *
     * @param clz Bean 类型
     * @return Bean 实例
     */
    @SuppressWarnings("unchecked")
    public static <T> T getBean(Class<T> clz)
    {
        Object bean = BEAN_MAP.get(clz.getName());
        if (bean != null)
        {
            return (T) bean;
        }
        for (Object candidate : BEAN_MAP.values())
        {
            if (clz.isInstance(candidate))
            {
                return (T) candidate;
            }
        }
        return null;
    }

    /**
     * 是否包含指定名称的 Bean
     *
     * @param name Bean 名称
     * @return boolean
     */
    public static boolean containsBean(String name)
    {
        return BEAN_MAP.containsKey(name);
    }

    /**
     * 获取 AOP 代理对象。
     * 
     * Feat 无 Spring AOP 自动代理，自调用方法上的声明式拦截器无法生效（已知限制）。
     * 此处直接返回原对象，保持调用方兼容。
     * 
     * @param invoker 原对象
     * @return 原对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T getAopProxy(T invoker)
    {
        return invoker;
    }

    /**
     * 获取当前的环境配置，无配置返回空数组
     *
     * @return 当前的环境配置
     */
    public static String[] getActiveProfiles()
    {
        return new String[0];
    }

    /**
     * 获取当前的环境配置，当有多个环境配置时，只获取第一个
     *
     * @return 当前的环境配置
     */
    public static String getActiveProfile()
    {
        final String[] activeProfiles = getActiveProfiles();
        return StringUtils.isNotEmpty(activeProfiles) ? activeProfiles[0] : null;
    }

    /**
     * 获取配置文件中的值
     *
     * @param key 配置文件的key
     * @return 当前的配置文件的值
     */
    public static String getRequiredProperty(String key)
    {
        return null;
    }
}
