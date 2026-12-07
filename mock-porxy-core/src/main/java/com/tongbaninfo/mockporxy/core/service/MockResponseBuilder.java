package com.tongbaninfo.mockporxy.core.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * Mock响应构造器
 *
 * @author zengxiaohui
 */
@Component
public class MockResponseBuilder {
    public ResponseEntity<byte[]> json(String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json;charset=UTF-8");
        return new ResponseEntity<>((body == null ? "" : body).getBytes(StandardCharsets.UTF_8), headers, HttpStatus.OK);
    }

    public ResponseEntity<byte[]> json(Integer statusCode, String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json;charset=UTF-8");
        return new ResponseEntity<>((body == null ? "" : body).getBytes(StandardCharsets.UTF_8), headers, HttpStatus.valueOf(statusCode == null ? 200 : statusCode));
    }

    public ResponseEntity<byte[]> text(HttpStatus status, String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "text/plain;charset=UTF-8");
        return new ResponseEntity<>((body == null ? "" : body).getBytes(StandardCharsets.UTF_8), headers, status);
    }

    public ResponseEntity<byte[]> bytes(byte[] bytes, String contentType) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", contentType == null ? "application/octet-stream" : contentType);
        return new ResponseEntity<>(bytes == null ? new byte[0] : bytes, headers, HttpStatus.OK);
    }

    public ResponseEntity<byte[]> file(byte[] bytes, String fileName, String contentType) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", StringUtils.hasText(contentType) ? contentType : "application/octet-stream");
        if (StringUtils.hasText(fileName)) {
            headers.add("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        }
        return new ResponseEntity<>(bytes == null ? new byte[0] : bytes, headers, HttpStatus.OK);
    }
}
