package com.tongbaninfo.mockporxy.boot.controller;

import com.tongbaninfo.mockporxy.core.service.MockProxyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * Mock 代理入口 Controller
 */
@Api(tags = "Mock代理入口")
@RestController
@RequestMapping("/api/mock-proxy")
@Slf4j
public class MockProxyController {
    
    @Resource
    private MockProxyService mockProxyService;
    
    @ApiOperation("代理转发")
    @RequestMapping("/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request) {
        return mockProxyService.handle(request);
    }
}