package com.tongbaninfo.mockporxy.api.dto.zzk;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 证照库Mock模板响应
 *
 * @author zengxiaohui
 */
@Data
public class ZzkCertTemplateVO {
    private Long id;
    private String certName;
    private String catMainCode;
    private String certUuid;
    private String deriveUuid;
    private String baseDataJson;
    private String faceInfoJson;
    private String thumbnailFileId;
    private String thumbnailFileName;
    private String thumbnailContentType;
    private String deriveFileId;
    private String deriveFileName;
    private String deriveContentType;
    private Integer mockEnabled;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
