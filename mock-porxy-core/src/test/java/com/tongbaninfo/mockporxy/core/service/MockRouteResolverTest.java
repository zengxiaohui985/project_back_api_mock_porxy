package com.tongbaninfo.mockporxy.core.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MockRouteResolverTest {

    @Test
    void shouldResolveWandaRoute() {
        MockRouteResolver resolver = new MockRouteResolver();
        assertEquals(MockRouteResolver.MockRouteType.WANDA, resolver.resolve("/api/mock-proxy/clientgateway/"));
    }

    @Test
    void shouldResolveDirectRoute() {
        MockRouteResolver resolver = new MockRouteResolver();
        assertEquals(MockRouteResolver.MockRouteType.DIRECT, resolver.resolve("/api/mock-proxy/direct/company/query"));
    }

    @Test
    void shouldResolveZzkRoute() {
        MockRouteResolver resolver = new MockRouteResolver();
        assertEquals(MockRouteResolver.MockRouteType.ZZK, resolver.resolve("/api/mock-proxy/zzk/cert/usage/login.do"));
    }
}
