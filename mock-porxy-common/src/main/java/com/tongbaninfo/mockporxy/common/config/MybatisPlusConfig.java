package com.tongbaninfo.mockporxy.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.tongbaninfo.mockporxy.common.enums.DBType;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * MybatisPlus配置类
 *
 * @author wyh
 */
@EnableTransactionManagement
@Configuration
@ConditionalOnProperty(name = "spring.datasource.url")
@MapperScan(basePackages = {"com.tongbaninfo.mockporxy.common.mapper", "com.tongbaninfo.mockporxy.core.mapper"})
public class MybatisPlusConfig {
    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor paginationInnerInterceptor;

        if (dbUrl.startsWith(DBType.kingbase.getUrl())) {
            paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.KINGBASE_ES);
        } else if (dbUrl.startsWith(DBType.dameng.getUrl())) {
            paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.DM);
        } else {
            paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        }
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        return interceptor;
    }
}
