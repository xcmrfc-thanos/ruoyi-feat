package com.ruoyi.framework.config;

import cn.dev33.satoken.SaManager;
import com.ruoyi.framework.satoken.SaTokenContextForFeat;
import com.ruoyi.framework.satoken.SaTokenDaoForFeat;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Bean;
import tech.smartboot.feat.cloud.annotation.PostConstruct;
import tech.smartboot.feat.cloud.annotation.Value;

import java.lang.reflect.Method;

/**
 * Sa-Token 配置装配。
 * <p>
 * 经 {@code @Value} 从 feat.yaml 读取 {@code sa-token.*}，在 {@code @PostConstruct} 应用到
 * {@code SaManager.getConfig()}，并编程式注册 Feat 上下文适配器
 * {@link SaTokenContextForFeat}（未用 META-INF/services SPI，以遵守“仅创建 framework/ 下文件”约束）。
 * <p>
 * SPIKE 9.2：本地无 sa-token jar、禁止 mvn、无网络，未能运行期核验；
 * sa-token 1.39 的 SaTokenConfig 布尔 setter 命名（setIsShare vs setShare 等）未确定，
 * 故布尔项用反射兼容两种命名；tokenName/tokenPrefix/timeout 为确定 setter 直接调用。
 */
@Bean
public class SaTokenConfig {

    @Autowired
    private SaTokenDaoForFeat tokenDao;

    @Value("${sa-token.token-name}")
    private String tokenName;

    @Value("${sa-token.token-prefix}")
    private String tokenPrefix;

    @Value("${sa-token.timeout}")
    private int timeout;

    @Value("${sa-token.is-share:false}")
    private String isShare;

    @Value("${sa-token.is-log:false}")
    private String isLog;

    public void setTokenName(String tokenName) {
        this.tokenName = tokenName;
    }

    public void setTokenPrefix(String tokenPrefix) {
        this.tokenPrefix = tokenPrefix;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public void setIsShare(String isShare) {
        this.isShare = isShare;
    }

    public void setIsLog(String isLog) {
        this.isLog = isLog;
    }

    @PostConstruct
    public void init() {
        cn.dev33.satoken.config.SaTokenConfig config = SaManager.getConfig();
        if (tokenName != null && !tokenName.isEmpty()) {
            config.setTokenName(tokenName);
        }
        if (tokenPrefix != null) {
            config.setTokenPrefix(tokenPrefix);
        }
        config.setTimeout(timeout);
        // 布尔项：反射兼容 setIsXxx / setXxx 两种命名
        setBool(config, "share", Boolean.parseBoolean(isShare));
        setBool(config, "log", Boolean.parseBoolean(isLog));
        setBool(config, "readHeader", true);

        SaManager.setSaTokenContext(new SaTokenContextForFeat());
        SaManager.setSaTokenDao(tokenDao);
    }

    private static void setBool(Object config, String fieldBase, boolean value) {
        String cap = Character.toUpperCase(fieldBase.charAt(0)) + fieldBase.substring(1);
        for (String setterName : new String[]{"setIs" + cap, "set" + cap}) {
            try {
                Method setter = config.getClass().getMethod(setterName, boolean.class);
                setter.invoke(config, value);
                return;
            } catch (NoSuchMethodException ignored) {
            } catch (ReflectiveOperationException e) {
                return;
            }
        }
    }
}
