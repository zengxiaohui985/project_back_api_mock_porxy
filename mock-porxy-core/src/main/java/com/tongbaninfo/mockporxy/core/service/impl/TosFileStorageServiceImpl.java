package com.tongbaninfo.mockporxy.core.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tongbaninfo.mockporxy.core.service.IFileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * TOS文件存储服务实现
 *
 * @author zengxiaohui
 */
@Slf4j
@Service
public class TosFileStorageServiceImpl implements IFileStorageService {
    @Resource
    private RestTemplate restTemplate;

    @Value("${tos.url:}")
    private String tosUrl;

    @Override
    public String upload(MultipartFile file) {
        if (!StringUtils.hasText(tosUrl)) {
            throw new IllegalStateException("未配置tos.url");
        }
        try {
            String uploadUrl = tosUrl + "/project_back_sh_tos/file/upload";
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new MultipartByteArrayResource(file.getBytes(), file.getOriginalFilename()));
            body.add("fileDomainCode", "");
            body.add("expiry", "");
            body.add("createUser", "mock-proxy");
            body.add("fullFileName", file.getOriginalFilename());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            log.info("上传文件到TOS，path=/project_back_sh_tos/file/upload，fileName={}", file.getOriginalFilename());
            ResponseEntity<String> response = restTemplate.postForEntity(uploadUrl, new HttpEntity<>(body, headers), String.class);
            log.info("上传文件到TOS完成，status={}", response.getStatusCodeValue());
            JSONObject object = JSON.parseObject(response.getBody());
            String fileId = object.getString("data");
            if (!StringUtils.hasText(fileId)) {
                throw new IllegalStateException("文件上传失败");
            }
            return fileId;
        } catch (IOException e) {
            throw new IllegalStateException("读取上传文件失败", e);
        }
    }

    @Override
    public byte[] downloadBytes(String fileId) {
        if (!StringUtils.hasText(tosUrl)) {
            throw new IllegalStateException("未配置tos.url");
        }
        String downloadUrl = UriComponentsBuilder.fromHttpUrl(tosUrl + "/project_back_sh_tos/file/m-download")
                .queryParam("fileId", fileId)
                .toUriString();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        log.info("从TOS下载文件，path=/project_back_sh_tos/file/m-download，fileId={}", fileId);
        ResponseEntity<byte[]> response = restTemplate.postForEntity(downloadUrl, new HttpEntity<>(headers), byte[].class);
        log.info("从TOS下载文件完成，fileId={}，status={}", fileId, response.getStatusCodeValue());
        return response.getBody();
    }

    @Override
    public void delete(String fileId) {
        if (!StringUtils.hasText(tosUrl)) {
            throw new IllegalStateException("未配置tos.url");
        }
        String deleteUrl = tosUrl + "/project_back_sh_tos/file/delete";
        Map<String, String> body = new HashMap<>();
        body.put("fileId", fileId);
        restTemplate.postForObject(deleteUrl, body, String.class);
    }

    @Override
    public boolean exists(String fileId) {
        if (!StringUtils.hasText(tosUrl)) {
            throw new IllegalStateException("未配置tos.url");
        }
        String existsUrl = tosUrl + "/project_back_sh_tos/storage/fileExists";
        Map<String, String> body = new HashMap<>();
        body.put("fileId", fileId);
        String response = restTemplate.postForObject(existsUrl, body, String.class);
        JSONObject object = JSON.parseObject(response);
        return object != null && Boolean.TRUE.equals(object.getBoolean("data"));
    }

    private static class MultipartByteArrayResource extends ByteArrayResource {
        private final String filename;

        MultipartByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
