package com.tongbaninfo.mockporxy.core.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tongbaninfo.mockporxy.api.dto.direct.DirectApiSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiSaveDTO;
import com.tongbaninfo.mockporxy.api.dto.wanda.WandaApiVO;
import com.tongbaninfo.mockporxy.api.dto.zzk.ZzkCertTemplateSaveDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Mock管理DTO JSON绑定测试
 *
 * @author zengxiaohui
 */
class MockAdminDtoJsonBindingTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldBindWandaSaveDto() throws Exception {
        String json = "{\"apiCnName\":\"测试接口通不通\",\"apiName\":\"aaaaaaaaa\",\"mockEnabled\":1,\"mockBody\":\"{}\",\"remark\":\"\"}";

        WandaApiSaveDTO dto = objectMapper.readValue(json, WandaApiSaveDTO.class);

        Assertions.assertEquals("测试接口通不通", dto.getApiCnName());
        Assertions.assertEquals("aaaaaaaaa", dto.getApiName());
        Assertions.assertEquals(Integer.valueOf(1), dto.getMockEnabled());
        Assertions.assertEquals("{}", dto.getMockBody());
    }

    @Test
    void shouldSerializeWandaApiVo() throws Exception {
        WandaApiVO vo = new WandaApiVO();
        vo.setApiCnName("测试接口通不通");
        vo.setApiName("aaaaaaaaa");

        String json = objectMapper.writeValueAsString(vo);

        Assertions.assertTrue(json.contains("\"apiCnName\":\"测试接口通不通\""));
        Assertions.assertTrue(json.contains("\"apiName\":\"aaaaaaaaa\""));
    }

    @Test
    void shouldBindDirectSaveDto() throws Exception {
        String json = "{\"apiName\":\"直连测试\",\"method\":\"POST\",\"matchPath\":\"/test\",\"targetUrl\":\"http://127.0.0.1/test\",\"mockEnabled\":1,\"mockBody\":\"{}\"}";

        DirectApiSaveDTO dto = objectMapper.readValue(json, DirectApiSaveDTO.class);

        Assertions.assertEquals("直连测试", dto.getApiName());
        Assertions.assertEquals("POST", dto.getMethod());
        Assertions.assertEquals("/test", dto.getMatchPath());
        Assertions.assertEquals("http://127.0.0.1/test", dto.getTargetUrl());
        Assertions.assertEquals(Integer.valueOf(1), dto.getMockEnabled());
        Assertions.assertEquals("{}", dto.getMockBody());
    }

    @Test
    void shouldBindZzkSaveDto() throws Exception {
        String json = "{\"certName\":\"证照测试\",\"catMainCode\":\"001\",\"baseDataJson\":\"{}\",\"faceInfoJson\":\"{}\",\"thumbnailFileId\":\"file1\",\"deriveFileId\":\"file2\",\"mockEnabled\":1}";

        ZzkCertTemplateSaveDTO dto = objectMapper.readValue(json, ZzkCertTemplateSaveDTO.class);

        Assertions.assertEquals("证照测试", dto.getCertName());
        Assertions.assertEquals("001", dto.getCatMainCode());
        Assertions.assertEquals("{}", dto.getBaseDataJson());
        Assertions.assertEquals("{}", dto.getFaceInfoJson());
        Assertions.assertEquals("file1", dto.getThumbnailFileId());
        Assertions.assertEquals("file2", dto.getDeriveFileId());
        Assertions.assertEquals(Integer.valueOf(1), dto.getMockEnabled());
    }
}
