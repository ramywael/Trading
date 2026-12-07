package com.trading.common.web;

import feign.Request;
import feign.RetryableException;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A Feign target that is down gives 503, not 500.
 * BOTH advices are registered: this also proves @Order(HIGHEST_PRECEDENCE) beats
 * GlobalExceptionHandler's @ExceptionHandler(Exception.class) catch-all.
 */
class FeignExceptionHandlerTest {

    @RestController
    static class DownstreamController {

        @GetMapping("/downstream")
        void downstream() {
            Request request = Request.create(Request.HttpMethod.POST,
                    "http://localhost:8080/api/v1/users/42/funds/deduct", Map.of(), null, StandardCharsets.UTF_8, null);
            // What Feign throws when it can't connect: there is no response to decode
            throw new RetryableException(-1, "Connection refused executing POST http://localhost:8080/api/v1/users/42/funds/deduct",
                    Request.HttpMethod.POST, (Long) null, request);
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new DownstreamController())
            .setControllerAdvice(new GlobalExceptionHandler(), new FeignExceptionHandler())
            .build();

    @Test
    void unreachableServiceIsA503WithoutTheUrl() throws Exception {
        mockMvc.perform(get("/downstream"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.errorCodeName").value("SERVICE_UNAVAILABLE"))
                .andExpect(jsonPath("$.detail").value("Service is temporarily unavailable, please try again"))
                // The internal URL stays in the log
                .andExpect(content().string(not(containsString("localhost:8080"))));
    }
}
