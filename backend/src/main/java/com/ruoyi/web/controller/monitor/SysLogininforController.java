package com.ruoyi.web.controller.monitor;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import tech.smartboot.feat.cloud.annotation.PathParam;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptors;
import cn.dev33.satoken.annotation.SaCheckPermission;
import tech.smartboot.feat.core.server.HttpResponse;
import java.util.List;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.service.SysPasswordService;
import com.ruoyi.system.domain.SysLogininfor;
import com.ruoyi.system.service.ISysLogininforService;
import com.ruoyi.framework.interceptor.LogInterceptor;

/**
 * 系统访问记录
 * 
 * @author ruoyi
 */
@Controller("/monitor/logininfor")
@Interceptors(LogInterceptor.class)
public class SysLogininforController extends BaseController
{
    @Autowired
    private ISysLogininforService logininforService;

    @Autowired
    private SysPasswordService passwordService;

    @SaCheckPermission("monitor:logininfor:list")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public TableDataInfo list(SysLogininfor logininfor)
    {
        startPage();
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        return getDataTable(list);
    }

    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @SaCheckPermission("monitor:logininfor:export")
    @RequestMapping(value = "/export", method = RequestMethod.POST)
    public void export(HttpResponse response, SysLogininfor logininfor)
    {
        List<SysLogininfor> list = logininforService.selectLogininforList(logininfor);
        ExcelUtil<SysLogininfor> util = new ExcelUtil<SysLogininfor>(SysLogininfor.class);
        util.exportExcel(response, list, "登录日志");
    }

    @SaCheckPermission("monitor:logininfor:remove")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{infoIds}", method = RequestMethod.DELETE)
    public AjaxResult remove(@PathParam("infoIds") String infoIds)
    {
        return toAjax(logininforService.deleteLogininforByIds(com.ruoyi.common.core.text.Convert.toLongArray(infoIds)));
    }

    @SaCheckPermission("monitor:logininfor:remove")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    @RequestMapping(value = "/clean", method = RequestMethod.DELETE)
    public AjaxResult clean()
    {
        logininforService.cleanLogininfor();
        return success();
    }

    @SaCheckPermission("monitor:logininfor:unlock")
    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    @RequestMapping(value = "/unlock/{userName}", method = RequestMethod.GET)
    public AjaxResult unlock(@PathParam("userName") String userName)
    {
        passwordService.clearLoginRecordCache(userName);
        return success();
    }
}
