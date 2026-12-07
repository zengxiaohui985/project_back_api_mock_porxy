package com.tongbaninfo.mockporxy.core.service;

import org.springframework.stereotype.Component;

/**
 * Mock代理路由解析器
 *
 * @author zengxiaohui
 */
@Component
public class MockRouteResolver {
    private static final String WANDA_PREFIX = "/api/mock-proxy/clientgateway";
    private static final String DIRECT_PREFIX = "/api/mock-proxy/direct";
    private static final String ZZK_PREFIX = "/api/mock-proxy/zzk";

    public MockRouteType resolve(String requestUri) {
        if (requestUri == null) {
            return MockRouteType.UNKNOWN;
        }
        if (requestUri.startsWith(WANDA_PREFIX)) {
            return MockRouteType.WANDA;
        }
        if (requestUri.startsWith(DIRECT_PREFIX)) {
            return MockRouteType.DIRECT;
        }
        if (requestUri.startsWith(ZZK_PREFIX)) {
            return MockRouteType.ZZK;
        }
        return MockRouteType.UNKNOWN;
    }

    public enum MockRouteType {
        WANDA,
        DIRECT,
        ZZK,
        UNKNOWN
    }
}
