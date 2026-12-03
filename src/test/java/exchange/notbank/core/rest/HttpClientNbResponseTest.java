package exchange.notbank.core.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient.Version;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Optional;

import javax.net.ssl.SSLSession;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import exchange.notbank.core.EndpointCategory;
import exchange.notbank.core.MoshiFactory;
import exchange.notbank.core.NotbankException;

public class HttpClientNbResponseTest {
  private static final String REQUIRED_TOKEN_JSON =
      "{\"status\":\"pending\",\"code\":\"required_token\",\"message\":\"Two-factor code required\"}";
  private static HttpClient httpClient;

  @BeforeAll
  public static void beforeAll() {
    httpClient = new HttpClient("example.com", null, MoshiFactory.create(), (request, body) -> {
    }, response -> {
    });
  }

  @Test
  public void nbErrorExposesHttpStatus() {
    var result = httpClient.handleHttpResponse(EndpointCategory.NB, response(401, REQUIRED_TOKEN_JSON));
    assertTrue(result.isLeft());
    var exception = result.getLeft();
    assertEquals(Optional.of(401), exception.httpStatus);
    assertEquals(Optional.of(NotbankException.REQUIRED_TOKEN), exception.errorCode);
    assertEquals("Two-factor code required", exception.getMessage());
    assertTrue(exception.toString().contains("(http_status=401)"));
  }

  @Test
  public void nbTwoFactorNotActivatedHasStatus400() {
    var result = httpClient.handleHttpResponse(EndpointCategory.NB, response(400, REQUIRED_TOKEN_JSON));
    assertEquals(Optional.of(400), result.getLeft().httpStatus);
  }

  @Test
  public void nbSuccessBodyIsReturnedAsIs() {
    var body = "{\"status\":\"success\",\"data\":{}}";
    var result = httpClient.handleHttpResponse(EndpointCategory.NB, response(200, body));
    assertTrue(result.isRight());
    assertEquals(body, result.get());
  }

  @Test
  public void nbUnparsableErrorBodyIsAJsonFormatErrorWithHttpStatus() {
    var result = httpClient.handleHttpResponse(EndpointCategory.NB, response(502, "<html>bad gateway</html>"));
    assertTrue(result.isLeft());
    assertEquals(NotbankException.ErrorType.JSON_FORMAT, result.getLeft().errorType);
    assertEquals(Optional.of(502), result.getLeft().httpStatus);
  }

  private static HttpResponse<String> response(int statusCode, String body) {
    return new HttpResponse<>() {
      public int statusCode() {
        return statusCode;
      }

      public HttpRequest request() {
        return null;
      }

      public Optional<HttpResponse<String>> previousResponse() {
        return Optional.empty();
      }

      public HttpHeaders headers() {
        return HttpHeaders.of(Map.of(), (a, b) -> true);
      }

      public String body() {
        return body;
      }

      public Optional<SSLSession> sslSession() {
        return Optional.empty();
      }

      public URI uri() {
        return URI.create("https://example.com");
      }

      public Version version() {
        return Version.HTTP_1_1;
      }
    };
  }
}
