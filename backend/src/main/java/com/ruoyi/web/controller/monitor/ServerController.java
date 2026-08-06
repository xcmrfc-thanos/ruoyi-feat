package com.ruoyi.web.controller.monitor;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.RData;
import com.ruoyi.framework.web.domain.Server;

/**
 * 服务器监控
 * 
 * @author ruoyi
 */
@Controller("/monitor/server")
public class ServerController
{
    @SaCheckPermission("monitor:server:list")
    @RequestMapping(method = RequestMethod.GET)
    public RData<Object> getInfo() throws Exception
    {
        Server server = new Server();
        server.copyTo();
        return RData.ok(server);
    }
}
