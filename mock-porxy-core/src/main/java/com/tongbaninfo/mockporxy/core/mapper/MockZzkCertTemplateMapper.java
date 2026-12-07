package com.tongbaninfo.mockporxy.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongbaninfo.mockporxy.model.entity.MockZzkCertTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 证照库Mock模板Mapper
 *
 * @author zengxiaohui
 */
@Mapper
public interface MockZzkCertTemplateMapper extends BaseMapper<MockZzkCertTemplate> {
    @Select("SELECT * FROM mock_zzk_cert_template WHERE cat_main_code = #{catMainCode} AND status = 1 LIMIT 1")
    MockZzkCertTemplate findByCatMainCode(String catMainCode);

    @Select("SELECT * FROM mock_zzk_cert_template WHERE cert_uuid = #{certUuid} AND status = 1 LIMIT 1")
    MockZzkCertTemplate findByCertUuid(String certUuid);

    @Select("SELECT * FROM mock_zzk_cert_template WHERE derive_uuid = #{deriveUuid} AND status = 1 LIMIT 1")
    MockZzkCertTemplate findByDeriveUuid(String deriveUuid);
}
