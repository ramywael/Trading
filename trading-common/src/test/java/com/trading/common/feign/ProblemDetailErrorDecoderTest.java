package com.trading.common.feign;

import com.trading.common.exception.RemoteServiceException;
import feign.FeignException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the Step 6 Adapter: a remote ProblemDetail becomes our RemoteServiceException,
 * anything else stays a normal FeignException. Plain JUnit: no Spring, no HTTP server.
 */
class ProblemDetailErrorDecoderTest {

    private final ProblemDetailErrorDecoder decoder = new ProblemDetailErrorDecoder(JsonMapper.builder().build());

    @Test
    void problemDetail4xxKeepsTheRemoteStatusAndCode() {
        Exception ex = decode(404, """
                {"status":404,"detail":"Stock not found: XXXX","errorCodeName":"STOCK_NOT_FOUND"}""");

        assertThat(ex).isInstanceOf(RemoteServiceException.class);
        RemoteServiceException remote = (RemoteServiceException) ex;
        assertThat(remote.getErrorCode().statusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(remote.getErrorCode().errorCodeName()).isEqualTo("STOCK_NOT_FOUND");
        assertThat(remote.getMessage()).isEqualTo("Stock not found: XXXX");
    }

    @Test
    void serverErrorStaysAFeignException() {
        Exception ex = decode(500, """
                {"status":500,"errorCodeName":"INTERNAL_ERROR"}""");

        // A remote 500 is OUR problem too: it must not pass through as a client error
        assertThat(ex).isInstanceOf(FeignException.class).isNotInstanceOf(RemoteServiceException.class);
    }

    @Test
    void jsonWithoutErrorCodeNameFallsBack() {
        Exception ex = decode(404, """
                {"timestamp":"2026-12-06","status":404,"error":"Not Found"}""");

        assertThat(ex).isInstanceOf(FeignException.class);
    }

    @Test
    void jsonNullFallsBack() {
        // readValue("null") returns null, not an exception: must not become a NullPointerException
        assertThat(decode(404, "null")).isInstanceOf(FeignException.class);
    }

    @Test
    void missingDetailUsesTheCode() {
        Exception ex = decode(409, """
                {"errorCodeName":"EMAIL_ALREADY_EXISTS"}""");

        assertThat(ex.getMessage()).isEqualTo("EMAIL_ALREADY_EXISTS");
    }

    @Test
    void bodyThatIsNotJsonFallsBackAndKeepsTheBody() {
        Exception ex = decode(400, "<html>Bad Request</html>");

        assertThat(ex).isInstanceOf(FeignException.class);
        // The decoder already read the stream once; the body must still be in the exception
        assertThat(((FeignException) ex).contentUTF8()).contains("Bad Request");
    }

    private Exception decode(int status, String body) {
        Request request = Request.create(Request.HttpMethod.GET, "http://market-data/api/v1/market/stocks/XXXX",
                Map.of(), null, StandardCharsets.UTF_8, null);
        Response response = Response.builder()
                .status(status)
                .request(request)
                .headers(Map.of())
                .body(body, StandardCharsets.UTF_8)
                .build();
        return decoder.decode("MarketDataClient#getPrice(String)", response);
    }
}
