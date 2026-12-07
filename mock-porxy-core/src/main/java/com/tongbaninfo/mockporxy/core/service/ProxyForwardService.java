package com.tongbaninfo.mockporxy.core.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import java.io.IOException;
import java.util.Collection;
import java.util.Enumeration;

/**
 * HTTP 转发 Service
 *
 * @author zengxiaohui
 */
@Service
@Slf4j
public class ProxyForwardService {

    @Resource
    private RestTemplate restTemplate;

    public ResponseEntity<byte[]> forward(HttpServletRequest request, String targetUrl) {
        return forwardInternal(request, targetUrl, null);
    }

    public ResponseEntity<byte[]> forward(HttpServletRequest request, String targetUrl, byte[] requestBody) {
        return forwardInternal(request, targetUrl, requestBody);
    }

    public ResponseEntity<byte[]> forwardWithStrippedPrefix(HttpServletRequest request, String gatewayBaseUrl, String stripPrefix) {
        String targetUrl = buildGatewayTargetUrl(request, gatewayBaseUrl, stripPrefix);
        return forwardInternal(request, targetUrl, null);
    }

    public ResponseEntity<byte[]> forwardWithStrippedPrefix(HttpServletRequest request, String gatewayBaseUrl, String stripPrefix, byte[] requestBody) {
        String targetUrl = buildGatewayTargetUrl(request, gatewayBaseUrl, stripPrefix);
        return forwardInternal(request, targetUrl, requestBody);
    }

    private ResponseEntity<byte[]> forwardInternal(HttpServletRequest request, String targetUrl, byte[] requestBody) {
        String method = request.getMethod();
        String contentType = request.getContentType();
        String finalUrl = buildTargetUrlWithQueryString(request, targetUrl);

        log.info("HTTP转发请求，method={}, uri={}, targetUrl={}, contentType={}", method, request.getRequestURI(), removeQueryString(finalUrl), contentType);

        if (isMultipart(contentType)) {
            return forwardMultipart(request, finalUrl);
        }

        byte[] body = requestBody != null ? requestBody : readRequestBody(request);
        HttpHeaders headers = copyHeaders(request);
        log.info("HTTP转发请求体，targetUrl={}, bodyLength={}, bodyPreview={}", removeQueryString(finalUrl), body.length, previewBody(body));
        return restTemplate.exchange(finalUrl, HttpMethod.valueOf(method), new HttpEntity<>(body, headers), byte[].class);
    }

    private ResponseEntity<byte[]> forwardMultipart(HttpServletRequest request, String finalUrl) {
        try {
            Collection<Part> parts = request.getParts();
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            for (Part part : parts) {
                if (StringUtils.hasText(part.getSubmittedFileName())) {
                    byte[] bytes = StreamUtils.copyToByteArray(part.getInputStream());
                    body.add(part.getName(), new NamedByteArrayResource(bytes, part.getSubmittedFileName()));
                    log.info("HTTP转发multipart字段，name={}, fileName={}, size={}", part.getName(), part.getSubmittedFileName(), bytes.length);
                } else {
                    String value = StreamUtils.copyToString(part.getInputStream(), java.nio.charset.StandardCharsets.UTF_8);
                    body.add(part.getName(), value);
                    log.info("HTTP转发multipart字段，name={}, value={}", part.getName(), value);
                }
            }
            HttpHeaders headers = copyHeaders(request);
            headers.remove(HttpHeaders.CONTENT_TYPE);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            return restTemplate.exchange(finalUrl, HttpMethod.valueOf(request.getMethod()), new HttpEntity<>(body, headers), byte[].class);
        } catch (Exception e) {
            log.error("multipart转发失败，targetUrl={}", removeQueryString(finalUrl), e);
            throw new IllegalStateException("multipart转发失败", e);
        }
    }

    private boolean isMultipart(String contentType) {
        return StringUtils.hasText(contentType) && contentType.toLowerCase().startsWith("multipart/");
    }

    private String previewBody(byte[] body) {
        if (body == null || body.length == 0) {
            return "";
        }
        int max = Math.min(body.length, 512);
        return new String(body, 0, max, java.nio.charset.StandardCharsets.UTF_8);
    }

    private HttpHeaders copyHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if ("host".equalsIgnoreCase(headerName) || "content-length".equalsIgnoreCase(headerName)) {
                continue;
            }
            Enumeration<String> values = request.getHeaders(headerName);
            while (values.hasMoreElements()) {
                headers.add(headerName, values.nextElement());
            }
        }
        return headers;
    }

    private byte[] readRequestBody(HttpServletRequest request) {
        try {
            return StreamUtils.copyToByteArray(request.getInputStream());
        } catch (IOException e) {
            log.error("读取请求体失败", e);
            return new byte[0];
        }
    }

    private String buildTargetUrlWithQueryString(HttpServletRequest request, String targetUrl) {
        String queryString = request.getQueryString();
        if (!StringUtils.hasText(queryString)) {
            return targetUrl;
        }
        return targetUrl.contains("?") ? targetUrl + "&" + queryString : targetUrl + "?" + queryString;
    }

    private String removeQueryString(String url) {
        int index = url.indexOf('?');
        return index < 0 ? url : url.substring(0, index);
    }

    private String buildGatewayTargetUrl(HttpServletRequest request, String gatewayBaseUrl, String stripPrefix) {
        if (!StringUtils.hasText(gatewayBaseUrl)) {
            throw new IllegalStateException("真实网关未配置");
        }
        String uri = request.getRequestURI();
        String targetPath = uri.startsWith(stripPrefix) ? uri.substring(stripPrefix.length()) : uri;
        if (!targetPath.startsWith("/")) {
            targetPath = "/" + targetPath;
        }
        return gatewayBaseUrl.replaceAll("/+$", "") + targetPath;
    }

    private static class NamedByteArrayResource extends ByteArrayResource {
        private final String filename;

        NamedByteArrayResource(byte[] bytes, String filename) {
            super(bytes);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
