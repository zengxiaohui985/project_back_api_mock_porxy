package com.tongbaninfo.mockporxy.api.dto.zzk;

import lombok.Data;

/**
 * 文件上传响应
 *
 * @author zengxiaohui
 */
@Data
public class FileUploadVO {
    private String fileId;
    private String fileName;
    private String contentType;
}
