package com.tongbaninfo.mockporxy.api.dto.direct;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 直连接口Mock保存请求
 *
 * @author zengxiaohui
 */
@Data
public class DirectApiSaveDTO {
    private Long id;
    @NotBlank(message = "接口名称不能为空")
    private String apiName;
    @NotBlank(message = "请求方法不能为空")
    private String method;
    @NotBlank(message = "匹配路径不能为空")
    private String matchPath;
    @NotBlank(message = "真实地址不能为空")
    private String targetUrl;
    @NotNull(message = "Mock开关不能为空")
    private Integer mockEnabled;
    private String responseType;
    private String mockBody;
    private String fileId;
    private String fileName;
    private String contentType;
    private String remark;
}
