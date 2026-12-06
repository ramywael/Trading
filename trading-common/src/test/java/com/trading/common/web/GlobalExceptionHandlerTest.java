package com.trading.common.web;

import com.trading.common.exception.BusinessException;
import com.trading.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks the error contract every service shares: status + detail + errorCodeName.
 * standaloneSetup = only this controller and the handler, no Spring context: fast and isolated.
 */
class GlobalExceptionHandlerTest {

    // A test-only error code, so this test doesn't depend on any service's codes
    enum TestErrorCode implements ErrorCode {
        THING_NOT_FOUND;

        @Override public HttpStatus statusCode() { return HttpStatus.NOT_FOUND; }
        @Override public String messageTemplate() { return "Thing %s not found"; }
    }

    // Each endpoint fails on purpose, in one of the ways the handler must cover
    @RestController
    static class FailingController {

        @GetMapping("/business")
        void business() {
            throw new BusinessException(TestErrorCode.THING_NOT_FOUND, "42");
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new IllegalStateException("db password is secret123");
        }

        @PostMapping("/body")
        void body(@RequestBody Payload payload) { }

        record Payload(String name) { }
    }

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new FailingController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void businessExceptionKeepsItsStatusAndCode() throws Exception {
        mockMvc.perform(get("/business"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Thing 42 not found"))
                .andExpect(jsonPath("$.errorCodeName").value("THING_NOT_FOUND"));
    }

    @Test
    void unexpectedExceptionIsA500WithoutInternals() throws Exception {
        mockMvc.perform(get("/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCodeName").value("INTERNAL_ERROR"))
                // The real message stays in the log, never in the response
                .andExpect(content().string(not(containsString("secret123"))));
    }

    @Test
    void malformedJsonIsA400() throws Exception {
        mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{bad json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCodeName").value("MALFORMED_REQUEST"));
    }
}
