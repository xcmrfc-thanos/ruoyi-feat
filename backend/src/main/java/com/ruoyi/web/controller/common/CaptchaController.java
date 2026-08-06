package com.ruoyi.web.controller.common;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptors;
import tech.smartboot.feat.core.server.HttpResponse;
import com.wf.captcha.ArithmeticCaptcha;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.enums.LimitType;
import com.ruoyi.common.core.domain.result.CaptchaResult;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.framework.interceptor.RateLimiterInterceptor;
import java.util.concurrent.TimeUnit;

/**
 * 验证码操作处理（easy-captcha 版，替代 kaptcha）
 *
 * @author ruoyi
 */
@Controller
public class CaptchaController
{
    private static final int WIDTH = 130;
    private static final int HEIGHT = 48;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysConfigService configService;

    /**
     * 生成验证码
     */
    @RequestMapping(value = "/captchaImage", method = RequestMethod.GET)
    @RateLimiter(key = CacheConstants.RATE_LIMIT_KEY + "captcha", time = 60, count = 30, limitType = LimitType.IP)
    @Interceptors(RateLimiterInterceptor.class)
    public CaptchaResult getCode(HttpResponse response)
    {
        CaptchaResult result = new CaptchaResult();
        result.success();
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        result.setCaptchaEnabled(captchaEnabled);
        if (!captchaEnabled)
        {
            return result;
        }

        String uuid = IdUtils.simpleUUID();
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;

        String code;
        Captcha captcha;
        String captchaType = RuoYiConfig.getCaptchaType();
        if ("math".equals(captchaType))
        {
            ArithmeticCaptcha math = new ArithmeticCaptcha(WIDTH, HEIGHT);
            math.setLen(2);
            code = math.text();
            captcha = math;
        }
        else
        {
            SpecCaptcha spec = new SpecCaptcha(WIDTH, HEIGHT);
            spec.setLen(4);
            code = spec.text();
            captcha = spec;
        }

        redisCache.setCacheObject(verifyKey, code, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);

        String base64 = captcha.toBase64();
        int comma = base64.indexOf(',');
        result.setUuid(uuid);
        result.setImg(comma >= 0 ? base64.substring(comma + 1) : base64);
        return result;
    }
}
