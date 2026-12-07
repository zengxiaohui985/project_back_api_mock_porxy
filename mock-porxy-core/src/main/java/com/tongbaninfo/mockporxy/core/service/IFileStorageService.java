package com.tongbaninfo.mockporxy.core.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务
 *
 * @author zengxiaohui
 */
public interface IFileStorageService {
    String upload(MultipartFile file);

    byte[] downloadBytes(String fileId);

    void delete(String fileId);

    boolean exists(String fileId);
}
