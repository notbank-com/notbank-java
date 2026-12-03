package exchange.notbank.wallet.paramBuilders;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import exchange.notbank.core.HttpConfiguration;
import exchange.notbank.core.ParamBuilder;

/**
 * @deprecated Only for withdrawals created before two-factor verification on
 *             creation; new ARS withdrawals are already authorized.
 */
@Deprecated
public class ConfirmFiatWithdrawParamBuilder implements ParamBuilder {
  protected final Map<String, Object> params;
  protected HttpConfiguration httpConfiguration;
  public final String withdrawalId;

  public ConfirmFiatWithdrawParamBuilder(UUID withdrawalId, String attemptCode) {
    this(withdrawalId.toString(), attemptCode);
  }

  public ConfirmFiatWithdrawParamBuilder(String withdrawalId, String attemptCode) {
    this.httpConfiguration = new HttpConfiguration();
    this.params = new HashMap<>();
    this.params.put("attempt_code", attemptCode);
    this.withdrawalId = withdrawalId;
  }

  public ConfirmFiatWithdrawParamBuilder accountId(Integer accountId){
      this.params.put("account_id", accountId);
      return this;
  }

  public ConfirmFiatWithdrawParamBuilder userId(UUID userId) {
      this.params.put("user_id", userId);
      return this;
  }

  public ConfirmFiatWithdrawParamBuilder userId(String userId) {
      this.params.put("user_id", userId);
      return this;
  }

  public Map<String, Object> getParams() {
    return params;
  }

  public HttpConfiguration getHttpConfiguration() {
    return httpConfiguration;
  }

  public ConfirmFiatWithdrawParamBuilder setHttpConfiguration(HttpConfiguration httpConfiguration) {
    this.httpConfiguration = httpConfiguration;
    return this;
  }
}
