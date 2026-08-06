package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;

/**
 * /login 响应
 */
public class LoginResult extends R
{
    private String token;

    public String getToken()
    {
        return token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }
}
