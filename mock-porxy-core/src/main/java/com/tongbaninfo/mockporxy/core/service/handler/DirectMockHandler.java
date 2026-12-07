package com.tongbaninfo.mockporxy.core.service.handler;

import com.tongbaninfo.mockporxy.core.mapper.MockDirectApiMapper;
import com.tongbaninfo.mockporxy.core.service.IFileStorageService;
import com.tongbaninfo.mockporxy.core.service.MockResponseBuilder;
import com.tongbaninfo.mockporxy.core.service.ProxyForwardService;
import com.tongbaninfo.mockporxy.model.entity.MockDirectApi;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 直连接口Mock处理器
 *
 * @author zengxiaohui
 */
@Component
public class DirectMockHandler {
    private static final String PREFIX = "/api/mock-proxy/direct";
    private static final String RESPONSE_TYPE_FILE = "FILE";

    @Resource
    private MockDirectApiMapper mockDirectApiMapper;

    @Resource
    private MockResponseBuilder mockResponseBuilder;

    @Resource
    private ProxyForwardService proxyForwardService;

    @Resource
    private IFileStorageService fileStorageService;

    public ResponseEntity<byte[]> handle(HttpServletRequest request) {
        String matchPath = extractPath(request);
        MockDirectApi config = mockDirectApiMapper.findByMethodAndPath(request.getMethod().toUpperCase(), matchPath);
        if (config == null) {
            return mockResponseBuilder.text(HttpStatus.NOT_FOUND, "未配置直连接口");
        }
        if (Integer.valueOf(1).equals(config.getMockEnabled())) {
            return buildMockResponse(config);
        }
        return proxyForwardService.forward(request, config.getTargetUrl() + matchPath);
    }

    private ResponseEntity<byte[]> buildMockResponse(MockDirectApi config) {
        if (RESPONSE_TYPE_FILE.equalsIgnoreCase(config.getResponseType())) {
            byte[] bytes = fileStorageService.downloadBytes(config.getFileId());
            return mockResponseBuilder.file(bytes, config.getFileName(), config.getContentType());
        }
        return mockResponseBuilder.json(config.getMockBody());
    }

    private String extractPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.startsWith(PREFIX)) {
            return uri.substring(PREFIX.length());
        }
        return uri;
    }
}
