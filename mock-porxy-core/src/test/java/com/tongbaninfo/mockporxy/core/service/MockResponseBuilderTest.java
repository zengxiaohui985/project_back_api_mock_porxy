package com.tongbaninfo.mockporxy.core.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MockResponseBuilderTest {

    @Test
    void shouldBuildFileResponseWithContentTypeAndDisposition() {
        MockResponseBuilder builder = new MockResponseBuilder();
        byte[] bytes = "file-content".getBytes();

        ResponseEntity<byte[]> response = builder.file(bytes, "report.pdf", "application/pdf");

        assertArrayEquals(bytes, response.getBody());
        assertEquals("application/pdf", response.getHeaders().getFirst("Content-Type"));
        assertEquals("attachment; filename=\"report.pdf\"", response.getHeaders().getFirst("Content-Disposition"));
    }
}
