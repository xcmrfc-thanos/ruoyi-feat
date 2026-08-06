package com.ruoyi.common.core.domain.result;

import com.ruoyi.common.core.domain.R;

/**
 * /common/uploads 响应
 */
public class UploadsResult extends R
{
    private String urls;

    private String fileNames;

    private String newFileNames;

    private String originalFilenames;

    public String getUrls()
    {
        return urls;
    }

    public void setUrls(String urls)
    {
        this.urls = urls;
    }

    public String getFileNames()
    {
        return fileNames;
    }

    public void setFileNames(String fileNames)
    {
        this.fileNames = fileNames;
    }

    public String getNewFileNames()
    {
        return newFileNames;
    }

    public void setNewFileNames(String newFileNames)
    {
        this.newFileNames = newFileNames;
    }

    public String getOriginalFilenames()
    {
        return originalFilenames;
    }

    public void setOriginalFilenames(String originalFilenames)
    {
        this.originalFilenames = originalFilenames;
    }
}
