package com.tongbaninfo.mockporxy.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 万达中台Mock配置
 *
 * @author zengxiaohui
 */
@Data
@TableName("mock_wanda_api")
public class MockWandaApi {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("api_cn_name")
    private String apiCnName;
    @TableField("api_name")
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
