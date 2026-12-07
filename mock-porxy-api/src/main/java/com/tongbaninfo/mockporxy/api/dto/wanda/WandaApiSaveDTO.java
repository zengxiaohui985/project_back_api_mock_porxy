package com.tongbaninfo.mockporxy.api.dto.wanda;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 万达中台Mock保存请求
 *
 * @author zengxiaohui
 */
@Data
public class WandaApiSaveDTO {
    private Long id;
    @NotBlank(message = "接口中文名称不能为空")
    private String apiCnName;
    @NotBlank(message = "万达接口名不能为空")
    private String apiName;
    @NotNull(message = "Mock开关不能为空")
    private Integer mockEnabled;
    private String responseType;
    private String targetUrl;
    private String mockBody;
    private String fileId;
    private String fileName;
    private String contentType;
    private String remark;
}
