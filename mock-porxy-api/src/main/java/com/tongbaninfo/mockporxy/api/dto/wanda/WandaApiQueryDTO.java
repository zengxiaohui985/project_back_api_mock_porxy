package com.tongbaninfo.mockporxy.api.dto.wanda;

import lombok.Data;

/**
 * 万达中台Mock查询请求
 *
 * @author zengxiaohui
 */
@Data
public class WandaApiQueryDTO {
    private String apiCnName;
    private String apiName;
    private Integer mockEnabled;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
