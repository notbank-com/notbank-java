package exchange.notbank.wallet.constants;

public enum WithdrawalPaymentMethod {
  /** Bank transfer. */
  BANK_TRANSFER(1),
  /** CVU (ARS). Available only when enabled for the account. */
  CVU(9),
  /** General CVU (ARS). */
  GENERAL_CVU(11);

  public final Integer value;

  WithdrawalPaymentMethod(Integer value) {
    this.value = value;
  }
}
