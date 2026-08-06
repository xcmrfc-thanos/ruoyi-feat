package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;

/**
 * /captchaImage 响应
 */
public class CaptchaResult extends R
{
    private boolean captchaEnabled;

    private String uuid;

    private String img;

    public boolean isCaptchaEnabled()
    {
        return captchaEnabled;
    }

    public void setCaptchaEnabled(boolean captchaEnabled)
    {
        this.captchaEnabled = captchaEnabled;
    }

    public String getUuid()
    {
        return uuid;
    }

    public void setUuid(String uuid)
    {
        this.uuid = uuid;
    }

    public String getImg()
    {
        return img;
    }

    public void setImg(String img)
    {
        this.img = img;
    }
}
