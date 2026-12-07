package com.tongbaninfo.mockporxy.api.dto.zzk;

import lombok.Data;

/**
 * 证照库Mock模板查询请求
 *
 * @author zengxiaohui
 */
@Data
public class ZzkCertTemplateQueryDTO {
    private String certName;
    private String catMainCode;
    private Integer mockEnabled;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
