package com.tongbaninfo.mockporxy.core.service.handler;

import com.tongbaninfo.mockporxy.core.mapper.MockWandaApiMapper;
import com.tongbaninfo.mockporxy.core.service.IFileStorageService;
import com.tongbaninfo.mockporxy.core.service.MockResponseBuilder;
import com.tongbaninfo.mockporxy.core.service.ProxyForwardService;
import com.tongbaninfo.mockporxy.model.entity.MockWandaApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 万达中台Mock处理器
 *
 * @author zengxiaohui
 */
@Slf4j
@Component
public class WandaMockHandler {
    private static final String STRIP_PREFIX = "/api/mock-proxy";
    private static final String RESPONSE_TYPE_FILE = "FILE";

    @Resource
    private MockWandaApiMapper mockWandaApiMapper;

    @Resource
    private MockResponseBuilder mockResponseBuilder;

    @Resource
    private ProxyForwardService proxyForwardService;

    @Resource
    private IFileStorageService fileStorageService;

    @Value("${mock.wanda.gateway-url}")
    private String wandaGatewayUrl;

    public ResponseEntity<byte[]> handle(HttpServletRequest request) {
        String apiName = request.getHeader("apiname");
        if (StringUtils.hasText(apiName)) {
            MockWandaApi config = mockWandaApiMapper.findByApiName(apiName);
            if (config != null && Integer.valueOf(1).equals(config.getMockEnabled())) {
                return buildMockResponse(config);
            }
        }
        String targetUrl = resolveTargetUrl(apiName);
        return proxyForwardService.forwardWithStrippedPrefix(request, targetUrl, STRIP_PREFIX);
    }

    private String resolveTargetUrl(String apiName) {
        if (StringUtils.hasText(apiName)) {
            MockWandaApi config = mockWandaApiMapper.findByApiName(apiName);
            if (config != null && StringUtils.hasText(config.getTargetUrl())) {
                return config.getTargetUrl();
            }
        }
        return wandaGatewayUrl;
    }

    private ResponseEntity<byte[]> buildMockResponse(MockWandaApi config) {
        if (RESPONSE_TYPE_FILE.equalsIgnoreCase(config.getResponseType())) {
            byte[] bytes = fileStorageService.downloadBytes(config.getFileId());
            return mockResponseBuilder.file(bytes, config.getFileName(), config.getContentType());
        }
        return mockResponseBuilder.json(config.getMockBody());
    }
}
