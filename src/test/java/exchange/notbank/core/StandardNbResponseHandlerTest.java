package exchange.notbank.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.squareup.moshi.Moshi;

import exchange.notbank.core.responses.AuthErrorResponse;
import exchange.notbank.core.responses.NbErrorResponse;
import exchange.notbank.core.responses.NbResponse;

public class StandardNbResponseHandlerTest {
  static final String errorJson = "{\"detail\":\"Las credenciales de autenticación no se proveyeron.\"}";
  private static StandardNbResponseHandler handler;

  @BeforeAll
  public static void beforeAll() {
    var moshi = new Moshi.Builder().build();
    handler = new StandardNbResponseHandler(
        moshi.adapter(NbResponse.class),
        moshi.adapter(AuthErrorResponse.class),
        moshi.adapter(NbErrorResponse.class)
    );
  }

  @Test
  public void handleErrorJson() {
    var result = handler.handle(errorJson);
    assertTrue(result.isLeft());
    System.out.println(result);

  }

  // The server answers a missing two-factor code with status "pending", not "error".
  static final String requiredTokenJson =
      "{\"status\":\"pending\",\"code\":\"required_token\",\"message\":\"Two-factor code required\"}";

  @Test
  public void pendingRequiredTokenExposesErrorCode() {
    var result = handler.handle(requiredTokenJson);
    assertTrue(result.isLeft());
    var exception = result.getLeft();
    assertEquals(Optional.of(NotbankException.REQUIRED_TOKEN), exception.errorCode);
    assertEquals(NotbankException.ErrorType.RESPONSE_ERROR, exception.errorType);
    assertEquals("Two-factor code required", exception.getMessage());
    assertEquals(Optional.empty(), exception.code);
  }

  @Test
  public void errorStatusExposesErrorCode() {
    var result = handler.handle("{\"status\":\"error\",\"code\":\"invalid_token\",\"message\":\"Invalid code\"}");
    assertTrue(result.isLeft());
    assertEquals(Optional.of("invalid_token"), result.getLeft().errorCode);
  }

  @Test
  public void errorWithoutCodeHasEmptyErrorCode() {
    var result = handler.handle("{\"status\":\"error\",\"message\":\"Something failed\"}");
    assertTrue(result.isLeft());
    assertEquals(Optional.empty(), result.getLeft().errorCode);
    assertEquals(Optional.empty(), result.getLeft().code);
  }

  @Test
  public void pendingWithoutCodeIsStillAnError() {
    var result = handler.handle("{\"status\":\"pending\",\"message\":\"Waiting\"}");
    assertTrue(result.isLeft());
    assertEquals("Waiting", result.getLeft().getMessage());
  }

  @Test
  public void successIsNotAnError() {
    var json = "{\"status\":\"success\",\"data\":{\"withdrawal_id\":\"x\"}}";
    var result = handler.handle(json);
    assertTrue(result.isRight());
    assertEquals(json, result.get());
  }

  @Test
  public void toStringIncludesErrorCode() {
    var result = handler.handle(requiredTokenJson);
    assertTrue(result.getLeft().toString().contains("(error_code=required_token)"));
  }
}
