package com.tongbaninfo.mockporxy.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateQueryDTO;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateVO;
import com.tongbaninfo.mockporxy.core.mapper.MockZzkCertTemplateMapper;
import com.tongbaninfo.mockporxy.model.entity.MockZzkCertTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 证照库Mock模板管理服务
 *
 * @author zengxiaohui
 */
@Service
public class ZzkCertMockAdminService {
    @Resource
    private MockZzkCertTemplateMapper mockZzkCertTemplateMapper;

    public Long create(ZzkCertTemplateSaveDTO dto) {
        MockZzkCertTemplate entity = new MockZzkCertTemplate();
        fillEntity(dto, entity);
        entity.setStatus(1);
        mockZzkCertTemplateMapper.insert(entity);
        return entity.getId();
    }

    public void update(ZzkCertTemplateSaveDTO dto) {
        MockZzkCertTemplate entity = mockZzkCertTemplateMapper.selectById(dto.getId());
        if (entity == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        fillEntity(dto, entity);
        mockZzkCertTemplateMapper.updateById(entity);
    }

    public void delete(Long id) {
        MockZzkCertTemplate entity = mockZzkCertTemplateMapper.selectById(id);
        if (entity == null) {
            return;
        }
        entity.setStatus(0);
        mockZzkCertTemplateMapper.updateById(entity);
    }

    public Page<ZzkCertTemplateVO> query(ZzkCertTemplateQueryDTO dto) {
        LambdaQueryWrapper<MockZzkCertTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MockZzkCertTemplate::getStatus, 1);
        if (StringUtils.hasText(dto.getCertName())) {
            wrapper.like(MockZzkCertTemplate::getCertName, dto.getCertName());
        }
        if (StringUtils.hasText(dto.getCatMainCode())) {
            wrapper.eq(MockZzkCertTemplate::getCatMainCode, dto.getCatMainCode());
        }
        if (dto.getMockEnabled() != null) {
            wrapper.eq(MockZzkCertTemplate::getMockEnabled, dto.getMockEnabled());
        }
        wrapper.orderByDesc(MockZzkCertTemplate::getUpdateTime);
        Page<MockZzkCertTemplate> page = mockZzkCertTemplateMapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        Page<ZzkCertTemplateVO> voPage = new Page<>();
        voPage.setTotal(page.getTotal());
        voPage.setCurrent(page.getCurrent());
        voPage.setSize(page.getSize());
        voPage.setRecords(page.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    public ZzkCertTemplateVO getById(Long id) {
        MockZzkCertTemplate entity = mockZzkCertTemplateMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return toVO(entity);
    }

    public void updateMockStatus(Long id, Integer mockEnabled) {
        MockZzkCertTemplate entity = mockZzkCertTemplateMapper.selectById(id);
        if (entity == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        entity.setMockEnabled(mockEnabled);
        mockZzkCertTemplateMapper.updateById(entity);
    }

    private void fillEntity(ZzkCertTemplateSaveDTO dto, MockZzkCertTemplate entity) {
        BeanUtils.copyProperties(dto, entity, "id", "createTime", "status");
        if (!StringUtils.hasText(entity.getCertUuid())) {
            entity.setCertUuid(UUID.randomUUID().toString().replace("-", ""));
        }
        if (!StringUtils.hasText(entity.getDeriveUuid())) {
            entity.setDeriveUuid(UUID.randomUUID().toString().replace("-", ""));
        }
        entity.setBaseDataJson(normalizeBaseDataJson(entity));
    }

    private String normalizeBaseDataJson(MockZzkCertTemplate entity) {
        JSONArray array = JSON.parseArray(entity.getBaseDataJson());
        if (!array.isEmpty()) {
            JSONObject first = array.getJSONObject(0);
            first.put("catMainCode", entity.getCatMainCode());
            first.put("certUuid", entity.getCertUuid());
        }
        return array.toJSONString();
    }

    private ZzkCertTemplateVO toVO(MockZzkCertTemplate entity) {
        ZzkCertTemplateVO vo = new ZzkCertTemplateVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
