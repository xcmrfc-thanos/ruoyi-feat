package com.ruoyi.web.controller.system;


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
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.framework.interceptor.LogInterceptor;

/**
 * 参数配置 信息操作处理
 * 
 * @author ruoyi
 */
@Controller("/system/config")
@Interceptors(LogInterceptor.class)
public class SysConfigController extends BaseController
{
    @Autowired
    private ISysConfigService configService;

    /**
     * 获取参数配置列表
     */
    @SaCheckPermission("system:config:list")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public TableDataInfo list(SysConfig config)
    {
        startPage();
        List<SysConfig> list = configService.selectConfigList(config);
        return getDataTable(list);
    }

    @Log(title = "参数管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:config:export")
    @RequestMapping(value = "/export", method = RequestMethod.POST)
    public void export(HttpResponse response, SysConfig config)
    {
        List<SysConfig> list = configService.selectConfigList(config);
        ExcelUtil<SysConfig> util = new ExcelUtil<SysConfig>(SysConfig.class);
        util.exportExcel(response, list, "参数数据");
    }

    /**
     * 根据参数编号获取详细信息
     */
    @SaCheckPermission("system:config:query")
    @RequestMapping(value = "/{configId}", method = RequestMethod.GET)
    public AjaxResult getInfo(@PathParam("configId") Long configId)
    {
        return success(configService.selectConfigById(configId));
    }

    /**
     * 根据参数键名查询参数值
     */
    @RequestMapping(value = "/configKey/{configKey}", method = RequestMethod.GET)
    public AjaxResult getConfigKey(@PathParam("configKey") String configKey)
    {
        return success(configService.selectConfigByKey(configKey));
    }

    /**
     * 新增参数配置
     */
    @SaCheckPermission("system:config:add")
    @Log(title = "参数管理", businessType = BusinessType.INSERT)
    @RequestMapping(method = RequestMethod.POST)
    public AjaxResult add(SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return error("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setCreateBy(getUsername());
        return toAjax(configService.insertConfig(config));
    }

    /**
     * 修改参数配置
     */
    @SaCheckPermission("system:config:edit")
    @Log(title = "参数管理", businessType = BusinessType.UPDATE)
    @RequestMapping(method = RequestMethod.PUT)
    public AjaxResult edit(SysConfig config)
    {
        if (!configService.checkConfigKeyUnique(config))
        {
            return error("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }
        config.setUpdateBy(getUsername());
        return toAjax(configService.updateConfig(config));
    }

    /**
     * 删除参数配置
     */
    @SaCheckPermission("system:config:remove")
    @Log(title = "参数管理", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{configIds}", method = RequestMethod.DELETE)
    public AjaxResult remove(@PathParam("configIds") String configIds)
    {
        configService.deleteConfigByIds(com.ruoyi.common.core.text.Convert.toLongArray(configIds));
        return success();
    }

    /**
     * 刷新参数缓存
     */
    @SaCheckPermission("system:config:remove")
    @Log(title = "参数管理", businessType = BusinessType.CLEAN)
    @RequestMapping(value = "/refreshCache", method = RequestMethod.DELETE)
    public AjaxResult refreshCache()
    {
        configService.resetConfigCache();
        return success();
    }
}
