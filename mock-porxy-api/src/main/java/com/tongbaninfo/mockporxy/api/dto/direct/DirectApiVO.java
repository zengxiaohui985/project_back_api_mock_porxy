package com.tongbaninfo.mockporxy.api.dto.direct;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 直连接口Mock响应
 *
 * @author zengxiaohui
 */
@Data
public class DirectApiVO {
    private Long id;
    private String apiName;
    private String method;
    private String matchPath;
    private String targetUrl;
    private Integer mockEnabled;
    private String responseType;
    private String mockBody;
    private String fileId;
    private String fileName;
    private String contentType;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
