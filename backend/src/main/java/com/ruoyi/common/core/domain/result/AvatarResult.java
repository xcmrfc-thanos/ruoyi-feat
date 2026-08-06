package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;

/**
 * /system/user/profile/avatar 响应
 */
public class AvatarResult extends R
{
    private String imgUrl;

    public String getImgUrl()
    {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl)
    {
        this.imgUrl = imgUrl;
    }
}
