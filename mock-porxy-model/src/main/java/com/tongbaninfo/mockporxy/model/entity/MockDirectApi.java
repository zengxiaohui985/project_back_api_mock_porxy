package com.tongbaninfo.mockporxy.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 直连接口Mock配置
 *
 * @author zengxiaohui
 */
@Data
@TableName("mock_direct_api")
public class MockDirectApi {
    @TableId(type = IdType.AUTO)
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
