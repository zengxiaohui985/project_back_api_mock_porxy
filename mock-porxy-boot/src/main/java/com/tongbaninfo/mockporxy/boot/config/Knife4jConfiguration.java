package com.tongbaninfo.mockporxy.boot.config;

import com.tongbaninfo.mockporxy.common.enums.DBType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;

/**
 * <p>
 * api 文档，正式环境禁用
 *
 * @author wangyinghu
 * Date: 2021/10/20
 * Time: 13:06
 * <p>
 */
@Configuration
@ConditionalOnExpression("'${spring.profiles.active}' == 'local' || '${spring.profiles.active}' == 'dev' " +
        "|| '${spring.profiles.active}' == 'dev_mysql'")
@EnableSwagger2WebMvc
public class Knife4jConfiguration {
    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${versionInfo}")
    private String appVersion;

    @Bean(value = "defaultApi2")
    public Docket defaultApi2() {

        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(new ApiInfoBuilder()
                        .title(String.format("xxxAPIs(%s-%s)", DBType.getDBName(dbUrl), appVersion))
                        .description("description")
                        //.termsOfServiceUrl("")
                        //.contact("")
                        .version(appVersion)
                        .build())
                //分组名称
                //.groupName("1.X")
                .select()
                //这里指定Controller扫描包路径
                .apis(RequestHandlerSelectors.basePackage("com.tongbaninfo.mockporxy"))
                .paths(PathSelectors.any())
                .build();
    }
}
