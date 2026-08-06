package com.ruoyi.web.controller.common;


import tech.smartboot.feat.cloud.annotation.Controller;
import tech.smartboot.feat.cloud.annotation.RequestMapping;
import tech.smartboot.feat.cloud.annotation.RequestMethod;
import tech.smartboot.feat.cloud.annotation.Autowired;
import tech.smartboot.feat.cloud.annotation.Param;
import tech.smartboot.feat.core.server.HttpResponse;
import tech.smartboot.feat.core.server.HttpRequest;
import tech.smartboot.feat.core.common.multipart.Part;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.result.UploadResult;
import com.ruoyi.common.core.domain.result.UploadsResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.framework.config.ServerConfig;

/**
 * 通用请求处理
 * 
 * @author ruoyi
 */
@Controller("/common")
public class CommonController
{
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Autowired
    private ServerConfig serverConfig;

    private static final String FILE_DELIMITER = ",";

    /**
     * 通用下载请求
     * 
     * @param fileName 文件名称
     * @param delete 是否删除
     */
    @RequestMapping(value = "/download", method = RequestMethod.GET)
    public void fileDownload(@Param("fileName") String fileName, @Param("delete") Boolean delete, HttpResponse response, HttpRequest request)
    {
        try
        {
            if (!FileUtils.checkAllowDownload(fileName))
            {
                throw new Exception(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
            }
            String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
            String filePath = RuoYiConfig.getDownloadPath() + fileName;

            response.setContentType("application/octet-stream");
            FileUtils.setAttachmentResponseHeader(response, realFileName);
            FileUtils.writeBytes(filePath, response.getOutputStream());
            if (delete)
            {
                FileUtils.deleteFile(filePath);
            }
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }

    /**
     * 通用上传请求（单个）
     */
    @RequestMapping(value = "/upload", method = RequestMethod.POST)
    public UploadResult uploadFile(HttpRequest request) throws Exception
    {
        try
        {
            Part file = request.getPart("file");
            String filePath = RuoYiConfig.getUploadPath();
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = serverConfig.getUrl() + fileName;
            UploadResult result = new UploadResult();
            result.success();
            result.setUrl(url);
            result.setFileName(fileName);
            result.setNewFileName(FileUtils.getName(fileName));
            result.setOriginalFilename(file.getSubmittedFileName());
            return result;
        }
        catch (Exception e)
        {
            UploadResult result = new UploadResult();
            result.error(e.getMessage());
            return result;
        }
    }

    /**
     * 通用上传请求（多个）
     */
    @RequestMapping(value = "/uploads", method = RequestMethod.POST)
    public UploadsResult uploadFiles(HttpRequest request) throws Exception
    {
        try
        {
            String filePath = RuoYiConfig.getUploadPath();
            List<String> urls = new ArrayList<String>();
            List<String> fileNames = new ArrayList<String>();
            List<String> newFileNames = new ArrayList<String>();
            List<String> originalFilenames = new ArrayList<String>();
            Collection<Part> parts = request.getParts();
            for (Part file : parts)
            {
                if (file.getSubmittedFileName() == null)
                {
                    continue;
                }
                String fileName = FileUploadUtils.upload(filePath, file);
                String url = serverConfig.getUrl() + fileName;
                urls.add(url);
                fileNames.add(fileName);
                newFileNames.add(FileUtils.getName(fileName));
                originalFilenames.add(file.getSubmittedFileName());
            }
            UploadsResult result = new UploadsResult();
            result.success();
            result.setUrls(StringUtils.join(urls, FILE_DELIMITER));
            result.setFileNames(StringUtils.join(fileNames, FILE_DELIMITER));
            result.setNewFileNames(StringUtils.join(newFileNames, FILE_DELIMITER));
            result.setOriginalFilenames(StringUtils.join(originalFilenames, FILE_DELIMITER));
            return result;
        }
        catch (Exception e)
        {
            UploadsResult result = new UploadsResult();
            result.error(e.getMessage());
            return result;
        }
    }

    /**
     * 本地资源通用下载
     */
    @RequestMapping(value = "/download/resource", method = RequestMethod.GET)
    public void resourceDownload(@Param("resource") String resource, HttpRequest request, HttpResponse response)
            throws Exception
    {
        try
        {
            if (!FileUtils.checkAllowDownload(resource))
            {
                throw new Exception(StringUtils.format("资源文件({})非法，不允许下载。 ", resource));
            }
            // 本地资源路径
            String localPath = RuoYiConfig.getProfile();
            // 数据库资源地址
            String downloadPath = localPath + FileUtils.stripPrefix(resource);
            // 下载名称
            String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
            response.setContentType("application/octet-stream");
            FileUtils.setAttachmentResponseHeader(response, downloadName);
            FileUtils.writeBytes(downloadPath, response.getOutputStream());
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }
}
