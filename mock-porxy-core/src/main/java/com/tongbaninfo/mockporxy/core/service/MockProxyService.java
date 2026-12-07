package com.tongbaninfo.mockporxy.core.service;

import com.tongbaninfo.mockporxy.core.service.MockRouteResolver.MockRouteType;
import com.tongbaninfo.mockporxy.core.service.handler.DirectMockHandler;
import com.tongbaninfo.mockporxy.core.service.handler.WandaMockHandler;
import com.tongbaninfo.mockporxy.core.service.handler.ZzkMockHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;

/**
 * Mock代理核心服务
 *
 * @author zengxiaohui
 */
@Service
@Slf4j
public class MockProxyService {
    @Resource
    private MockRouteResolver mockRouteResolver;

    @Resource
    private WandaMockHandler wandaMockHandler;

    @Resource
    private DirectMockHandler directMockHandler;

    @Resource
    private ZzkMockHandler zzkMockHandler;

    public ResponseEntity<byte[]> handle(HttpServletRequest request) {
        long start = System.currentTimeMillis();
        MockRouteType routeType = mockRouteResolver.resolve(request.getRequestURI());
        try {
            if (MockRouteType.WANDA.equals(routeType)) {
                return wandaMockHandler.handle(request);
            }
            if (MockRouteType.DIRECT.equals(routeType)) {
                return directMockHandler.handle(request);
            }
            if (MockRouteType.ZZK.equals(routeType)) {
                return zzkMockHandler.handle(request);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("不支持的代理类型".getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("Mock代理异常，routeType={}, uri={}", routeType, request.getRequestURI(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Mock代理异常".getBytes(StandardCharsets.UTF_8));
        } finally {
            log.info("Mock代理完成，routeType={}, method={}, uri={}, costMs={}", routeType, request.getMethod(), request.getRequestURI(), System.currentTimeMillis() - start);
        }
    }
}
