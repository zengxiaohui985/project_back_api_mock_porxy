package com.tongbaninfo.mockporxy.boot.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 版本信息
 *
 * @author wangyinghu
 * Date: 2021/12/21
 * Time: 10:59
 * <p>
 */
@Api(tags = "版本信息")
@RestController
public class Version {
    @Value("${versionInfo}")
    private String appVersion;

    @ApiOperation(value = "当前打包版本")
    @GetMapping("/version")
    public String getVersion() {
        return appVersion;
    }
}
