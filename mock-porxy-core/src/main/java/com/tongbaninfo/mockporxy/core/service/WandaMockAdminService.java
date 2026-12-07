package com.tongbaninfo.mockporxy.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiQueryDTO;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiVO;
import com.tongbaninfo.mockporxy.api.dto.zzk.FileUploadVO;
import com.tongbaninfo.mockporxy.core.mapper.MockWandaApiMapper;
import com.tongbaninfo.mockporxy.model.entity.MockWandaApi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.stream.Collectors;

/**
 * 万达中台Mock管理服务
 *
 * @author zengxiaohui
 */
@Service
public class WandaMockAdminService {
    private static final String RESPONSE_TYPE_JSON = "JSON";
    private static final String RESPONSE_TYPE_FILE = "FILE";

    @Resource
    private MockWandaApiMapper mockWandaApiMapper;

    @Resource
    private IFileStorageService fileStorageService;

    @Value("${mock.file.max-size:10485760}")
    private Long maxFileSize;

    public Long create(WandaApiSaveDTO dto) {
        fillAndValidateResponse(dto);
        MockWandaApi entity = new MockWandaApi();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        mockWandaApiMapper.insert(entity);
        return entity.getId();
    }

    public void update(WandaApiSaveDTO dto) {
        MockWandaApi entity = mockWandaApiMapper.selectById(dto.getId());
        if (entity == null) {
            throw new IllegalArgumentException("配置不存在");
        }
        fillAndValidateResponse(dto);
        BeanUtils.copyProperties(dto, entity, "id", "createTime");
        mockWandaApiMapper.updateById(entity);
    }

    public void delete(Long id) {
        MockWandaApi entity = mockWandaApiMapper.selectById(id);
        if (entity == null) {
            return;
        }
        entity.setStatus(0);
        mockWandaApiMapper.updateById(entity);
    }

    public Page<WandaApiVO> query(WandaApiQueryDTO dto) {
        LambdaQueryWrapper<MockWandaApi> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MockWandaApi::getStatus, 1);
        if (StringUtils.hasText(dto.getApiCnName())) {
            wrapper.like(MockWandaApi::getApiCnName, dto.getApiCnName());
        }
        if (StringUtils.hasText(dto.getApiName())) {
            wrapper.like(MockWandaApi::getApiName, dto.getApiName());
        }
        if (dto.getMockEnabled() != null) {
            wrapper.eq(MockWandaApi::getMockEnabled, dto.getMockEnabled());
        }
        wrapper.orderByDesc(MockWandaApi::getUpdateTime);
        Page<MockWandaApi> page = mockWandaApiMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        Page<WandaApiVO> voPage = new Page<>();
        voPage.setTotal(page.getTotal());
        voPage.setCurrent(page.getCurrent());
        voPage.setSize(page.getSize());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    public WandaApiVO getById(Long id) {
        MockWandaApi entity = mockWandaApiMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return toVO(entity);
    }

    public void updateMockStatus(Long id, Integer mockEnabled) {
        MockWandaApi entity = mockWandaApiMapper.selectById(id);
        if (entity == null) {
            throw new IllegalArgumentException("配置不存在");
        }
        entity.setMockEnabled(mockEnabled);
        mockWandaApiMapper.updateById(entity);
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

    private WandaApiVO toVO(MockWandaApi entity) {
        WandaApiVO vo = new WandaApiVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setApiCnName(entity.getApiCnName());
        vo.setApiName(entity.getApiName());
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

    private void fillAndValidateResponse(WandaApiSaveDTO dto) {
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
