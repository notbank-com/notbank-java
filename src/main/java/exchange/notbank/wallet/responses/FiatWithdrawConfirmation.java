package exchange.notbank.wallet.responses;

import com.squareup.moshi.Json;

public class FiatWithdrawConfirmation {
  /** "invalid" when the attempt code is wrong. */
  @Json(name = "status_code")
  public final String statusCode;
  @Json(name = "remaining_attempts")
  public final Integer remainingAttempts;

  public FiatWithdrawConfirmation(String statusCode, Integer remainingAttempts) {
    this.statusCode = statusCode;
    this.remainingAttempts = remainingAttempts;
  }
}
