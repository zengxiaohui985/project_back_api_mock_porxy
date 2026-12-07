package com.tongbaninfo.mockporxy.api.dto.zzk;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 证照库Mock模板保存请求
 *
 * @author zengxiaohui
 */
@Data
public class ZzkCertTemplateSaveDTO {
    private Long id;
    @NotBlank(message = "证照名称不能为空")
    private String certName;
    @NotBlank(message = "catMainCode不能为空")
    private String catMainCode;
    private String certUuid;
    private String deriveUuid;
    @NotBlank(message = "证照基础数据不能为空")
    private String baseDataJson;
    @NotBlank(message = "照面信息不能为空")
    private String faceInfoJson;
    @NotBlank(message = "证照图片文件ID不能为空")
    private String thumbnailFileId;
    private String thumbnailFileName;
    private String thumbnailContentType;
    private String deriveFileId;
    private String deriveFileName;
    private String deriveContentType;
    @NotNull(message = "Mock开关不能为空")
    private Integer mockEnabled;
    private String remark;
}
