package com.tongbaninfo.mockporxy.core.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProxyForwardServiceTest {

    @Test
    void shouldBuildGatewayTargetUrlByStrippingMockProxyPrefix() throws Exception {
        ProxyForwardService service = new ProxyForwardService();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/mock-proxy/zzk/cert/usage/login.do");
        Method method = ProxyForwardService.class.getDeclaredMethod("buildGatewayTargetUrl", javax.servlet.http.HttpServletRequest.class, String.class, String.class);
        method.setAccessible(true);

        String targetUrl = (String) method.invoke(service, request, "https://zwdtcert.sh.gov.cn", "/api/mock-proxy");

        assertEquals("https://zwdtcert.sh.gov.cn/zzk/cert/usage/login.do", targetUrl);
    }
}
