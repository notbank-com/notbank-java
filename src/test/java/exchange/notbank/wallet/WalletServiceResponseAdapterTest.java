package exchange.notbank.wallet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import exchange.notbank.core.MoshiFactory;
import exchange.notbank.core.NotbankException;

public class WalletServiceResponseAdapterTest {
  private static final String WITHDRAWAL_ID = "32347216-4a4c-49ee-b0a5-1ad993fe522b";
  private static WalletServiceResponseAdapter adapter;

  @BeforeAll
  public static void beforeAll() {
    adapter = new WalletServiceResponseAdapter(MoshiFactory.create());
  }

  @Test
  public void parsesWithdrawalIdOnly() {
    var json = "{\"status\":\"success\",\"data\":{\"withdrawal_id\":\"" + WITHDRAWAL_ID + "\"}}";
    var result = adapter.toOptionalWithdrawalIdResponse(json);
    assertTrue(result.isRight());
    assertEquals(Optional.of(UUID.fromString(WITHDRAWAL_ID)), result.get());
  }

  @Test
  public void parsesLegacyResponseWithCodeLength() {
    var json = "{\"status\":\"success\",\"data\":{\"withdrawal_id\":\"" + WITHDRAWAL_ID
        + "\",\"code_length\":6,\"user_email\":\"user@example.com\"}}";
    var result = adapter.toOptionalWithdrawalIdResponse(json);
    assertTrue(result.isRight());
    assertEquals(Optional.of(UUID.fromString(WITHDRAWAL_ID)), result.get());
  }

  @Test
  public void confirmFiatWithdrawWithInvalidCodeIsAnError() {
    var json = "{\"status\":\"success\",\"data\":{\"status_code\":\"invalid\",\"remaining_attempts\":2}}";
    var result = adapter.toConfirmFiatWithdrawResponse(json);
    assertTrue(result.isLeft());
    var exception = result.getLeft();
    assertEquals(Optional.of("invalid"), exception.errorCode);
    assertEquals(NotbankException.ErrorType.RESPONSE_ERROR, exception.errorType);
    assertEquals("invalid attempt code. remaining attempts: 2", exception.getMessage());
  }

  @Test
  public void confirmFiatWithdrawAcceptedIsSuccess() {
    var json = "{\"status\":\"success\",\"message\":\"Solicitud recibida\"}";
    var result = adapter.toConfirmFiatWithdrawResponse(json);
    assertTrue(result.isRight());
  }

  @Test
  public void confirmFiatWithdrawServerErrorIsAnError() {
    var json = "{\"status\":\"error\",\"code\":\"invalid_request\",\"message\":\"Solicitud inválida\"}";
    var result = adapter.toConfirmFiatWithdrawResponse(json);
    assertTrue(result.isLeft());
    assertEquals(Optional.of("invalid_request"), result.getLeft().errorCode);
  }
}
