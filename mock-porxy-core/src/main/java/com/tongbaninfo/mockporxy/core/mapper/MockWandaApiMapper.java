package com.tongbaninfo.mockporxy.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongbaninfo.mockporxy.model.entity.MockWandaApi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 万达中台Mock配置Mapper
 *
 * @author zengxiaohui
 */
@Mapper
public interface MockWandaApiMapper extends BaseMapper<MockWandaApi> {
    @Select("SELECT * FROM mock_wanda_api WHERE api_name = #{apiName} AND status = 1 LIMIT 1")
    MockWandaApi findByApiName(String apiName);
}
