package com.tongbaninfo.mockporxy.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 证照库Mock证照模板
 *
 * @author zengxiaohui
 */
@Data
@TableName("mock_zzk_cert_template")
public class MockZzkCertTemplate {
    @TableId(type = IdType.AUTO)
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
