package com.tongbaninfo.mockporxy.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongbaninfo.mockporxy.api.dto.direct.DirectApiQueryDTO;
import com.tongbaninfo.mockporxy.api.dto.direct.DirectApiSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.direct.DirectApiVO;
import com.tongbaninfo.mockporxy.api.dto.zzk.FileUploadVO;
import com.tongbaninfo.mockporxy.core.mapper.MockDirectApiMapper;
import com.tongbaninfo.mockporxy.model.entity.MockDirectApi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.stream.Collectors;

/**
 * 直连接口Mock管理服务
 *
 * @author zengxiaohui
 */
@Service
public class DirectMockAdminService {
    private static final String RESPONSE_TYPE_JSON = "JSON";
    private static final String RESPONSE_TYPE_FILE = "FILE";

    @Resource
    private MockDirectApiMapper mockDirectApiMapper;

    @Resource
    private IFileStorageService fileStorageService;

    @Value("${mock.file.max-size:10485760}")
    private Long maxFileSize;

    public Long create(DirectApiSaveDTO dto) {
        fillAndValidateResponse(dto);
        MockDirectApi entity = new MockDirectApi();
        BeanUtils.copyProperties(dto, entity);
        entity.setMethod(dto.getMethod().toUpperCase());
        entity.setStatus(1);
        mockDirectApiMapper.insert(entity);
        return entity.getId();
    }

    public void update(DirectApiSaveDTO dto) {
        MockDirectApi entity = mockDirectApiMapper.selectById(dto.getId());
        if (entity == null) {
            throw new IllegalArgumentException("配置不存在");
        }
        fillAndValidateResponse(dto);
        BeanUtils.copyProperties(dto, entity, "id", "createTime");
        entity.setMethod(dto.getMethod().toUpperCase());
        mockDirectApiMapper.updateById(entity);
    }

    public void delete(Long id) {
        MockDirectApi entity = mockDirectApiMapper.selectById(id);
        if (entity == null) {
            return;
        }
        entity.setStatus(0);
        mockDirectApiMapper.updateById(entity);
    }

    public Page<DirectApiVO> query(DirectApiQueryDTO dto) {
        LambdaQueryWrapper<MockDirectApi> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MockDirectApi::getStatus, 1);
        if (StringUtils.hasText(dto.getApiName())) {
            wrapper.like(MockDirectApi::getApiName, dto.getApiName());
        }
        if (StringUtils.hasText(dto.getMethod())) {
            wrapper.eq(MockDirectApi::getMethod, dto.getMethod().toUpperCase());
        }
        if (StringUtils.hasText(dto.getMatchPath())) {
            wrapper.like(MockDirectApi::getMatchPath, dto.getMatchPath());
        }
        if (dto.getMockEnabled() != null) {
            wrapper.eq(MockDirectApi::getMockEnabled, dto.getMockEnabled());
        }
        wrapper.orderByDesc(MockDirectApi::getUpdateTime);
        Page<MockDirectApi> page = mockDirectApiMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        Page<DirectApiVO> voPage = new Page<>();
        voPage.setTotal(page.getTotal());
        voPage.setCurrent(page.getCurrent());
        voPage.setSize(page.getSize());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    public DirectApiVO getById(Long id) {
        MockDirectApi entity = mockDirectApiMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return toVO(entity);
    }

    public void updateMockStatus(Long id, Integer mockEnabled) {
        MockDirectApi entity = mockDirectApiMapper.selectById(id);
        if (entity == null) {
            throw new IllegalArgumentException("配置不存在");
        }
        entity.setMockEnabled(mockEnabled);
        mockDirectApiMapper.updateById(entity);
    }

    public FileUploadVO uploadFile(MultipartFile file) {
        validateFile(file);
        String fileId = fileStorageService.upload(file);
        FileUploadVO vo = new FileUploadVO();
        vo.setFileId(fileId);
        vo.setFileName(file.getOriginalFilename());
        vo.setContentType(file.getContentType());
        return vo;
    }

    private DirectApiVO toVO(MockDirectApi entity) {
        DirectApiVO vo = new DirectApiVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("文件大小超过限制");
        }
    }

    private void fillAndValidateResponse(DirectApiSaveDTO dto) {
        if (!StringUtils.hasText(dto.getResponseType())) {
            dto.setResponseType(RESPONSE_TYPE_JSON);
        }
        dto.setResponseType(dto.getResponseType().toUpperCase());
        if (RESPONSE_TYPE_JSON.equals(dto.getResponseType()) && !StringUtils.hasText(dto.getMockBody())) {
            throw new IllegalArgumentException("JSON响应内容不能为空");
        }
        if (RESPONSE_TYPE_FILE.equals(dto.getResponseType()) && !StringUtils.hasText(dto.getFileId())) {
            throw new IllegalArgumentException("文件响应必须先上传文件");
        }
        if (!RESPONSE_TYPE_JSON.equals(dto.getResponseType()) && !RESPONSE_TYPE_FILE.equals(dto.getResponseType())) {
            throw new IllegalArgumentException("响应类型不支持");
        }
    }
}
