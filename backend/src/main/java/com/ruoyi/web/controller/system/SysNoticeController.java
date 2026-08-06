package com.ruoyi.web.controller.system;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import tech.smartboot.feat.core.server.HttpRequest;
import tech.smartboot.feat.cloud.annotation.PathParam;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptors;
import cn.dev33.satoken.annotation.SaCheckPermission;
import java.util.List;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.RData;
import com.ruoyi.common.core.domain.result.NoticeListResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.service.ISysNoticeReadService;
import com.ruoyi.system.service.ISysNoticeService;
import com.ruoyi.framework.interceptor.LogInterceptor;

/**
 * 公告 信息操作处理
 * 
 * @author ruoyi
 */
@Controller("/system/notice")
@Interceptors(LogInterceptor.class)
public class SysNoticeController extends BaseController
{
    @Autowired
    private ISysNoticeService noticeService;

    @Autowired
    private ISysNoticeReadService noticeReadService;

    /**
     * 获取通知公告列表
     */
    @SaCheckPermission("system:notice:list")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public TableDataInfo list(SysNotice notice)
    {
        startPage();
        List<SysNotice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 根据通知公告编号获取详细信息
     */
    @RequestMapping(value = "/{noticeId}", method = RequestMethod.GET)
    public RData<Object> getInfo(@PathParam("noticeId") Long noticeId)
    {
        return success(noticeService.selectNoticeById(noticeId));
    }

    /**
     * 新增通知公告
     */
    @SaCheckPermission("system:notice:add")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @RequestMapping(method = RequestMethod.POST)
    public R add(SysNotice notice)
    {
        notice.setCreateBy(getUsername());
        return toAjax(noticeService.insertNotice(notice));
    }

    /**
     * 修改通知公告
     */
    @SaCheckPermission("system:notice:edit")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @RequestMapping(method = RequestMethod.PUT)
    public R edit(SysNotice notice)
    {
        notice.setUpdateBy(getUsername());
        return toAjax(noticeService.updateNotice(notice));
    }

    /**
     * 首页顶部公告列表（返回全部正常公告，带当前用户已读标记，最多5条）
     */
    @RequestMapping(value = "/listTop", method = RequestMethod.GET)
    public NoticeListResult listTop()
    {
        Long userId = getUserId();
        List<SysNotice> list = noticeReadService.selectNoticeListWithReadStatus(userId, 5);
        long unreadCount = list.stream().filter(n -> !n.getIsRead()).count();
        NoticeListResult result = new NoticeListResult();
        result.success();
        result.setData(list);
        result.setUnreadCount(unreadCount);
        return result;
    }

    /**
     * 标记公告已读
     */
    @RequestMapping(value = "/markRead", method = RequestMethod.POST)
    public R markRead(HttpRequest request)
    {
        Long noticeId = Convert.toLong(request.getParameter("noticeId"));
        Long userId = getUserId();
        noticeReadService.markRead(noticeId, userId);
        return success();
    }

    /**
     * 批量标记已读
     */
    @RequestMapping(value = "/markReadAll", method = RequestMethod.POST)
    public R markReadAll(HttpRequest request)
    {
        String ids = request.getParameter("ids");
        Long userId = getUserId();
        Long[] noticeIds = Convert.toLongArray(ids);
        noticeReadService.markReadBatch(userId, noticeIds);
        return success();
    }

    /**
     * 已读用户列表数据
     */
    @SaCheckPermission("system:notice:list")
    @RequestMapping(value = "/readUsers/list", method = RequestMethod.GET)
    public TableDataInfo readUsersList(HttpRequest request)
    {
        Long noticeId = Convert.toLong(request.getParameter("noticeId"));
        String searchValue = request.getParameter("searchValue");
        startPage();
        List<?> list = noticeReadService.selectReadUsersByNoticeId(noticeId, searchValue);
        return getDataTable(list);
    }

    /**
     * 删除通知公告
     */
    @SaCheckPermission("system:notice:remove")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/{noticeIds}", method = RequestMethod.DELETE)
    public R remove(@PathParam("noticeIds") String noticeIds)
    {
        Long[] noticeIdArr = com.ruoyi.common.core.text.Convert.toLongArray(noticeIds);
        noticeReadService.deleteByNoticeIds(noticeIdArr);
        return toAjax(noticeService.deleteNoticeByIds(noticeIdArr));
    }
}
