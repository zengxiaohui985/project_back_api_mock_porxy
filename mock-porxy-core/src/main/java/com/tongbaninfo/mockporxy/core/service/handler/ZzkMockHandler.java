package com.tongbaninfo.mockporxy.core.service.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tongbaninfo.mockporxy.core.mapper.MockZzkCertTemplateMapper;
import com.tongbaninfo.mockporxy.core.service.IFileStorageService;
import com.tongbaninfo.mockporxy.core.service.MockResponseBuilder;
import com.tongbaninfo.mockporxy.core.service.ProxyForwardService;
import com.tongbaninfo.mockporxy.model.entity.MockZzkCertTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 证照库Mock处理器
 *
 * @author zengxiaohui
 */
@Component
@Slf4j
public class ZzkMockHandler {
    private static final String STRIP_PREFIX = "/api/mock-proxy";
    @Resource
    private MockZzkCertTemplateMapper mockZzkCertTemplateMapper;

    @Resource
    private MockResponseBuilder mockResponseBuilder;

    @Resource
    private ProxyForwardService proxyForwardService;

    @Resource
    private IFileStorageService fileStorageService;

    @Value("${mock.zzk.gateway-url:}")
    private String zzkGatewayUrl;

    public ResponseEntity<byte[]> handle(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String body = readBody(request);
        log.info("证照库代理请求，method={}, uri={}", request.getMethod(), uri);
        if (uri.endsWith("/login.do") || uri.endsWith("login.do")) {
            log.info("证照库登录接口固定转发真实网关，uri={}", uri);
            return forward(request, body);
        }
        String catMainCode = getParam(request, body, "catMainCode");
        String certUuid = getParam(request, body, "certUuid");
        String deriveUuid = getParam(request, body, "deriveUuid");
        if (uri.endsWith("/queryCertBaseData.do") || uri.endsWith("secQueryCertBaseData.do")) {
            return mockBaseData(request, body, catMainCode);
        }
        if (uri.endsWith("/getCertThumbnail.do") || uri.endsWith("getCertThumbnail.do")) {
            return mockFile(request, body, certUuid, true);
        }
        if (uri.endsWith("/getCertOriginalData.do") || uri.endsWith("getCertOriginalData.do")) {
            return mockBaseDataByCertUuid(request, body, certUuid);
        }
        if (uri.endsWith("/deriveCert.do") || uri.endsWith("deriveCert.do")) {
            return mockDeriveCert(request, body, certUuid);
        }
        if (uri.endsWith("/getDeriveCertFile.do") || uri.endsWith("getDeriveCertFile.do")) {
            return mockDeriveFile(request, body, deriveUuid);
        }
        return forward(request, body);
    }

    private ResponseEntity<byte[]> mockBaseData(HttpServletRequest request, String body, String catMainCode) {
        MockZzkCertTemplate template = StringUtils.hasText(catMainCode) ? mockZzkCertTemplateMapper.findByCatMainCode(catMainCode) : null;
        if (isMockEnabled(template)) {
            log.info("证照库基础数据命中Mock，catMainCode={}", catMainCode);
            return mockResponseBuilder.json(template.getBaseDataJson());
        }
        log.info("证照库基础数据未命中Mock，转发真实网关，catMainCode={}", catMainCode);
        return forward(request, body);
    }

    private ResponseEntity<byte[]> mockBaseDataByCertUuid(HttpServletRequest request, String body, String certUuid) {
        MockZzkCertTemplate template = StringUtils.hasText(certUuid) ? mockZzkCertTemplateMapper.findByCertUuid(certUuid) : null;
        if (isMockEnabled(template)) {
            log.info("证照库原件数据命中Mock，certUuid={}", certUuid);
            return mockResponseBuilder.json(template.getBaseDataJson());
        }
        log.info("证照库原件数据未命中Mock，转发真实网关，certUuid={}", certUuid);
        return forward(request, body);
    }

    private ResponseEntity<byte[]> mockDeriveCert(HttpServletRequest request, String body, String certUuid) {
        MockZzkCertTemplate template = StringUtils.hasText(certUuid) ? mockZzkCertTemplateMapper.findByCertUuid(certUuid) : null;
        if (isMockEnabled(template)) {
            log.info("证照库派生接口命中Mock，certUuid={}", certUuid);
            JSONObject object = new JSONObject();
            object.put("deriveUuid", template.getDeriveUuid());
            object.put("certUuid", template.getCertUuid());
            object.put("catMainCode", template.getCatMainCode());
            return mockResponseBuilder.json(object.toJSONString());
        }
        log.info("证照库派生接口未命中Mock，转发真实网关，certUuid={}", certUuid);
        return forward(request, body);
    }

    private ResponseEntity<byte[]> mockFile(HttpServletRequest request, String body, String certUuid, boolean thumbnail) {
        MockZzkCertTemplate template = StringUtils.hasText(certUuid) ? mockZzkCertTemplateMapper.findByCertUuid(certUuid) : null;
        if (isMockEnabled(template)) {
            log.info("证照库文件接口命中Mock，certUuid={}, thumbnail={}", certUuid, thumbnail);
            String fileId = thumbnail ? template.getThumbnailFileId() : template.getDeriveFileId();
            String contentType = thumbnail ? template.getThumbnailContentType() : template.getDeriveContentType();
            return mockResponseBuilder.bytes(fileStorageService.downloadBytes(fileId), contentType);
        }
        log.info("证照库文件接口未命中Mock，转发真实网关，certUuid={}, thumbnail={}", certUuid, thumbnail);
        return forward(request, body);
    }

    private ResponseEntity<byte[]> mockDeriveFile(HttpServletRequest request, String body, String deriveUuid) {
        MockZzkCertTemplate template = StringUtils.hasText(deriveUuid) ? mockZzkCertTemplateMapper.findByDeriveUuid(deriveUuid) : null;
        if (isMockEnabled(template)) {
            log.info("证照库派生文件命中Mock，deriveUuid={}", deriveUuid);
            return mockResponseBuilder.bytes(fileStorageService.downloadBytes(template.getDeriveFileId()), template.getDeriveContentType());
        }
        log.info("证照库派生文件未命中Mock，转发真实网关，deriveUuid={}", deriveUuid);
        return forward(request, body);
    }

    private ResponseEntity<byte[]> forward(HttpServletRequest request, String body) {
        if (!StringUtils.hasText(zzkGatewayUrl)) {
            log.error("证照库真实网关未配置，uri={}", request.getRequestURI());
            throw new IllegalStateException("证照库真实网关未配置");
        }
        byte[] bytes = body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
        log.info("证照库请求转发真实网关，method={}, uri={}", request.getMethod(), request.getRequestURI());
        return proxyForwardService.forwardWithStrippedPrefix(request, zzkGatewayUrl, STRIP_PREFIX, bytes);
    }

    private boolean isMockEnabled(MockZzkCertTemplate template) {
        return template != null && Integer.valueOf(1).equals(template.getMockEnabled());
    }

    private String getParam(HttpServletRequest request, String body, String name) {
        String value = request.getParameter(name);
        if (StringUtils.hasText(value)) {
            return value;
        }
        if (!StringUtils.hasText(body)) {
            return null;
        }
        JSONObject object = JSON.parseObject(body);
        return object == null ? null : object.getString(name);
    }

    private String readBody(HttpServletRequest request) {
        try {
            byte[] bytes = StreamUtils.copyToByteArray(request.getInputStream());
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }
}
