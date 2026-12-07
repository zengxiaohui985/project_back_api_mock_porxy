package com.tongbaninfo.mockporxy.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongbaninfo.mockporxy.model.entity.MockDirectApi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 直连接口Mock配置Mapper
 *
 * @author zengxiaohui
 */
@Mapper
public interface MockDirectApiMapper extends BaseMapper<MockDirectApi> {
    @Select("SELECT * FROM mock_direct_api WHERE method = #{method} AND match_path = #{matchPath} AND status = 1 LIMIT 1")
    MockDirectApi findByMethodAndPath(@Param("method") String method, @Param("matchPath") String matchPath);
}
