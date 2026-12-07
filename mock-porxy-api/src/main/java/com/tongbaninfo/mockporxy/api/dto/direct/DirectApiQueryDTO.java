package com.tongbaninfo.mockporxy.api.dto.direct;

import lombok.Data;

/**
 * 直连接口Mock查询请求
 *
 * @author zengxiaohui
 */
@Data
public class DirectApiQueryDTO {
    private String apiName;
    private String method;
    private String matchPath;
    private Integer mockEnabled;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
