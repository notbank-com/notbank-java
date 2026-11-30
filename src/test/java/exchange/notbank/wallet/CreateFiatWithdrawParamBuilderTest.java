package exchange.notbank.wallet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Types;

import exchange.notbank.core.MoshiFactory;
import exchange.notbank.wallet.constants.DepositPaymentMethod;
import exchange.notbank.wallet.constants.WithdrawalPaymentMethod;
import exchange.notbank.wallet.paramBuilders.CreateFiatWithdrawParamBuilder;

public class CreateFiatWithdrawParamBuilderTest {
  private static JsonAdapter<Map<String, Object>> mapJsonAdapter;

  @BeforeAll
  public static void beforeAll() {
    var mapType = Types.newParameterizedType(Map.class, String.class, Object.class);
    mapJsonAdapter = MoshiFactory.create().adapter(mapType);
  }

  private static Map<String, Object> serialize(CreateFiatWithdrawParamBuilder builder) throws Exception {
    return mapJsonAdapter.fromJson(mapJsonAdapter.toJson(builder.getParams()));
  }

  private static CreateFiatWithdrawParamBuilder builder(WithdrawalPaymentMethod paymentMethod) {
    return new CreateFiatWithdrawParamBuilder(1, paymentMethod, "ARS", new BigDecimal("1000"));
  }

  @Test
  public void otpIsSentWhenSet() throws Exception {
    var body = serialize(builder(WithdrawalPaymentMethod.BANK_TRANSFER)
        .cbu("0000000000000000000000")
        .cuit("20123456789")
        .name("Jane Doe")
        .otp("123456"));
    assertEquals("123456", body.get("otp"));
    assertEquals("0000000000000000000000", body.get("cbu"));
    assertEquals("20123456789", body.get("cuit"));
    assertEquals("Jane Doe", body.get("name"));
    assertEquals("1", body.get("account_id"));
    assertEquals("ARS", body.get("currency"));
    assertEquals("1000", body.get("amount"));
  }

  @Test
  public void otpIsAbsentByDefault() throws Exception {
    var body = serialize(builder(WithdrawalPaymentMethod.BANK_TRANSFER));
    assertFalse(body.containsKey("otp"));
  }

  @Test
  public void bankTransferSerializesToOne() throws Exception {
    var body = serialize(builder(WithdrawalPaymentMethod.BANK_TRANSFER));
    assertEquals(1.0, body.get("payment_method"));
  }

  @Test
  public void cvuSerializesToNine() throws Exception {
    var body = serialize(builder(WithdrawalPaymentMethod.CVU).bankAccountId("bank-account").otp("654321"));
    assertEquals(9.0, body.get("payment_method"));
    assertEquals("654321", body.get("otp"));
  }

  @Test
  public void generalCvuSerializesToEleven() throws Exception {
    var body = serialize(builder(WithdrawalPaymentMethod.GENERAL_CVU));
    assertEquals(11.0, body.get("payment_method"));
  }

  @Test
  @SuppressWarnings("deprecation")
  public void depositPaymentMethodConstructorStillSendsOne() throws Exception {
    var body = serialize(new CreateFiatWithdrawParamBuilder(
        1, DepositPaymentMethod.BANK_TRANSFER, "ARS", new BigDecimal("1000")));
    assertEquals(1.0, body.get("payment_method"));
  }
}
