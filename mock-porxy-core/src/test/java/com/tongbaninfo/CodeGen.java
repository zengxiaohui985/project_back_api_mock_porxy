package com.tongbaninfo.mockporxy;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import org.junit.jupiter.api.Test;

/**
 * <p>
 * 代码生成器
 *
 * @author wangyinghu
 * Date: 2023/3/25
 * Time: 14:18
 * <p>
 */
@SuppressWarnings("all")
class CodeGen {

    @Test
    void gen() {
        // 参考文档: https://baomidou.com/pages/981406/#entity-策略配置
        final String output = "/Users/wangyinghu/Downloads/vscode/src";
        FastAutoGenerator.create("jdbc:mysql://192.168.2.241:3306/model_print", "regadmin", "Asdf3.14")
                .globalConfig(builder -> {
                    builder.author("wangyh") // 设置作者
                            .enableSwagger() // 开启 swagger 模式
                            .outputDir(output); // 指定输出目录
                })
                .packageConfig(builder -> {
                    builder.parent("com.tongbaninfo.mockporxy.mock-porxy") // 设置父包名
                            .moduleName("common").entity("model").xml("mapper"); // 设置父包模块名
                })
                .strategyConfig(builder -> builder.addInclude("xxx_table")// 设置需要生成的表名
                        .enableSkipView()
                        .entityBuilder().fileOverride().enableLombok()
                        .enableChainModel().idType(IdType.INPUT).disableSerialVersionUID()
                        .enableTableFieldAnnotation()
                        .controllerBuilder().enableRestStyle()
                        .mapperBuilder().enableMapperAnnotation()
                        .enableBaseColumnList().enableBaseResultMap())
                .templateEngine(new FreemarkerTemplateEngine()) // 使用Freemarker引擎模板，默认的是Velocity引擎模板
                .execute();
    }
}
