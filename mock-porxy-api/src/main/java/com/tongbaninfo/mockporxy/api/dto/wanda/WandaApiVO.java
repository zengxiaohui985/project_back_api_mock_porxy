package com.tongbaninfo.mockporxy.api.dto.wanda;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 万达中台Mock响应
 *
 * @author zengxiaohui
 */
@Data
public class WandaApiVO {
    private Long id;
    private String apiCnName;
    private String apiName;
    private Integer mockEnabled;
    private String responseType;
    private String mockBody;
    private String fileId;
    private String fileName;
    private String contentType;
    private String targetUrl;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
