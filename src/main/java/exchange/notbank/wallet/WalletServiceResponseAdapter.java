package exchange.notbank.wallet;

import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;

import exchange.notbank.core.ErrorHandler;
import exchange.notbank.core.NotbankException;
import exchange.notbank.core.responses.DataResponse;
import exchange.notbank.wallet.responses.BankAccount;
import exchange.notbank.wallet.responses.BankAccounts;
import exchange.notbank.wallet.responses.Banks;
import exchange.notbank.wallet.responses.CbuOwner;
import exchange.notbank.wallet.responses.CurrencyNetworkTemplates;
import exchange.notbank.wallet.responses.IdResponse;
import exchange.notbank.wallet.responses.Province;
import exchange.notbank.wallet.responses.QrResponse;
import exchange.notbank.wallet.responses.Transaction;
import exchange.notbank.wallet.responses.UrlResponse;
import exchange.notbank.wallet.responses.WhitelistedAddress;
import exchange.notbank.wallet.responses.FiatWithdrawConfirmation;
import exchange.notbank.wallet.responses.WithdrawalIdResponse;
import exchange.notbank.wallet.responses.WithdrawalConfigurationStatus;
import io.vavr.Tuple;
import io.vavr.control.Either;
import io.vavr.control.Try;

public class WalletServiceResponseAdapter {
  private final ErrorHandler errorHandler;
  private final JsonAdapter<Banks> banksJsonAdapter;
  private final JsonAdapter<BankAccounts> bankAccountsJsonAdapter;
  private final JsonAdapter<DataResponse<BankAccount>> bankAccountJsonAdapter;
  private final JsonAdapter<DataResponse<String>> stringJsonAdapter;
  private final JsonAdapter<DataResponse<List<String>>> stringListJsonAdapter;
  private final JsonAdapter<DataResponse<List<WhitelistedAddress>>> whitelistedAddressListJsonAdapter;
  private final JsonAdapter<DataResponse<IdResponse>> idResponseJsonAdapter;
  private final JsonAdapter<DataResponse<List<CurrencyNetworkTemplates>>> currencyNetworkTemplatesJsonAdapter;
  private final JsonAdapter<DataResponse<UrlResponse>> urlResponseJsonAdapter;
  private final JsonAdapter<DataResponse<QrResponse>> qrResponseJsonAdapter;
  private final JsonAdapter<DataResponse<List<CbuOwner>>> cbuOwnerListJsonAdapter;
  private final JsonAdapter<DataResponse<WithdrawalIdResponse>> withdrawalIdResponseJsonAdapter;
  private final JsonAdapter<DataResponse<FiatWithdrawConfirmation>> fiatWithdrawConfirmationJsonAdapter;
  private final JsonAdapter<DataResponse<WithdrawalConfigurationStatus>> withdrawalConfigurationResponseJsonAdapter;
  private final JsonAdapter<DataResponse<List<Transaction>>> transactionListJsonAdapter;
  private final JsonAdapter<DataResponse<List<List<String>>>> rawProvincesResponseJsonAdapter;

  public WalletServiceResponseAdapter(Moshi moshi) {
    this.errorHandler = ErrorHandler.Factory.createNbErrorHandler(moshi);
    this.banksJsonAdapter = moshi.adapter(Banks.class);
    this.bankAccountsJsonAdapter = moshi.adapter(BankAccounts.class);
    ParameterizedType BankAccountResponseType = Types.newParameterizedType(
        DataResponse.class,
        BankAccount.class);
    this.bankAccountJsonAdapter = moshi.adapter(BankAccountResponseType);
    ParameterizedType StringResponseType = Types.newParameterizedType(
        DataResponse.class,
        String.class);
    this.stringJsonAdapter = moshi.adapter(StringResponseType);
    ParameterizedType StringListType = Types.newParameterizedType(
        List.class,
        String.class);
    ParameterizedType StringListResponseType = Types.newParameterizedType(
        DataResponse.class,
        StringListType);
    this.stringListJsonAdapter = moshi.adapter(StringListResponseType);
    ParameterizedType WhitelistAddressListType = Types.newParameterizedType(
        List.class,
        WhitelistedAddress.class);
    ParameterizedType WhitelistAddressListResponseType = Types.newParameterizedType(
        DataResponse.class,
        WhitelistAddressListType);
    this.whitelistedAddressListJsonAdapter = moshi.adapter(WhitelistAddressListResponseType);
    ParameterizedType IdResponseType = Types.newParameterizedType(
        DataResponse.class,
        IdResponse.class);
    this.idResponseJsonAdapter = moshi.adapter(IdResponseType);
    ParameterizedType CurrencyNetworkTemplatesListType = Types.newParameterizedType(
        List.class,
        CurrencyNetworkTemplates.class);
    ParameterizedType CurrencyNetworkTemplatesListResponseType = Types.newParameterizedType(
        DataResponse.class,
        CurrencyNetworkTemplatesListType);
    this.currencyNetworkTemplatesJsonAdapter = moshi.adapter(CurrencyNetworkTemplatesListResponseType);
    ParameterizedType UrlResponseType = Types.newParameterizedType(
        DataResponse.class,
        UrlResponse.class);
    this.urlResponseJsonAdapter = moshi.adapter(UrlResponseType);
    ParameterizedType CbuOwnerListType = Types.newParameterizedType(
        List.class,
        CbuOwner.class);
    ParameterizedType CbuOwnerListResponseType = Types.newParameterizedType(
        DataResponse.class,
        CbuOwnerListType);
    this.cbuOwnerListJsonAdapter = moshi.adapter(CbuOwnerListResponseType);
    ParameterizedType WithdrawalIdResponseType = Types.newParameterizedType(
        DataResponse.class,
        WithdrawalIdResponse.class);
    this.withdrawalIdResponseJsonAdapter = moshi.adapter(WithdrawalIdResponseType);
    ParameterizedType TransactionListType = Types.newParameterizedType(
        List.class,
        Transaction.class);
    ParameterizedType TransactionListResponseType = Types.newParameterizedType(
        DataResponse.class,
        TransactionListType);
    this.transactionListJsonAdapter = moshi.adapter(TransactionListResponseType);
    ParameterizedType qrResponseType = Types.newParameterizedType(
        DataResponse.class,
        QrResponse.class);
    this.qrResponseJsonAdapter = moshi.adapter(qrResponseType);
    ParameterizedType withdrawConfigurationResponseType = Types.newParameterizedType(
        DataResponse.class,
        WithdrawalConfigurationStatus.class);
    this.withdrawalConfigurationResponseJsonAdapter = moshi.adapter(withdrawConfigurationResponseType);
    ParameterizedType RawProvinceAsListType = Types.newParameterizedType(List.class, String.class);
    ParameterizedType RawProvinceListType = Types.newParameterizedType(List.class, RawProvinceAsListType);
    ParameterizedType RawProvincesResponseType = Types.newParameterizedType(DataResponse.class, RawProvinceListType);
    this.rawProvincesResponseJsonAdapter = moshi.adapter(RawProvincesResponseType);
    this.fiatWithdrawConfirmationJsonAdapter = moshi.adapter(
        Types.newParameterizedType(DataResponse.class, FiatWithdrawConfirmation.class));
  }

  public Either<NotbankException, Void> toNone(String jsonStr) {
    return errorHandler.toNone(jsonStr);
  }

  private <T> Either<NotbankException, T> handle(String jsonString, JsonAdapter<T> jsonAdapter) {
    return errorHandler.handleAndThen(jsonAdapter).apply(jsonString);
  }

  public Either<NotbankException, Banks> toBanks(String jsonStr) {
    return handle(jsonStr, banksJsonAdapter);
  }

  Either<NotbankException, BankAccount> toBankAccount(String jsonStr) {
    return handle(jsonStr, bankAccountJsonAdapter).map(response -> response.data);
  }

  Either<NotbankException, BankAccounts> toBankAccounts(String jsonStr) {
    return handle(jsonStr, bankAccountsJsonAdapter);
  }

  Either<NotbankException, List<CurrencyNetworkTemplates>> toCurrencyNetworkTemplates(String jsonStr) {
    return handle(jsonStr, currencyNetworkTemplatesJsonAdapter).map(response -> response.data);
  }

  Either<NotbankException, String> toStringResponse(String jsonStr) {
    return handle(jsonStr, stringJsonAdapter).map(response -> response.data);
  }

  Either<NotbankException, List<String>> toStringList(String jsonStr) {
    return handle(jsonStr, stringListJsonAdapter).map(response -> response.data);
  }

  Either<NotbankException, List<WhitelistedAddress>> toWhiteListedAddressList(String jsonStr) {
    return handle(jsonStr, whitelistedAddressListJsonAdapter).map(response -> response.data);
  }

  Either<NotbankException, UUID> toIdResponse(String jsonStr) {
    return handle(jsonStr, idResponseJsonAdapter).map(response -> response.data.id);
  }

  Either<NotbankException, Optional<String>> toOptionalUrlorQrResponse(String jsonStr) {
    var urlresult = handle(jsonStr, urlResponseJsonAdapter);
    if (urlresult.isLeft()) {
      return handle(jsonStr, qrResponseJsonAdapter).map(response -> response.data.qr).map(Optional::ofNullable);
    } else {
      return urlresult.map(response -> response.data.url).map(Optional::ofNullable);
    }
  }

  Either<NotbankException, List<CbuOwner>> toCbuOwnerList(String jsonStr) {
    return handle(jsonStr, cbuOwnerListJsonAdapter).map(response -> response.data);
  }

  /**
   * The server answers a wrong attempt code with status success and
   * status_code "invalid" in its data.
   */
  Either<NotbankException, Void> toConfirmFiatWithdrawResponse(String jsonStr) {
    return handle(jsonStr, fiatWithdrawConfirmationJsonAdapter)
        .flatMap(response -> {
          var data = response.data;
          if (data != null && "invalid".equals(data.statusCode)) {
            return Either.left(NotbankException.Factory.create(
                "invalid attempt code. remaining attempts: " + data.remainingAttempts, "invalid"));
          }
          return Either.right(null);
        });
  }

  Either<NotbankException, Optional<UUID>> toOptionalWithdrawalIdResponse(String jsonStr) {
    return handle(jsonStr, withdrawalIdResponseJsonAdapter)
        .map(response -> response.data.withdrawalId)
        .map(Optional::ofNullable);
  }

  Either<NotbankException, List<Transaction>> toTransactionList(String jsonStr) {
    return handle(jsonStr, transactionListJsonAdapter).map(response -> response.data);
  }

  Either<NotbankException, WithdrawalConfigurationStatus> toWithdrawStatus(String jsonStr) {
    return handle(jsonStr, withdrawalConfigurationResponseJsonAdapter).map(response -> response.data);
  }

  public Either<NotbankException, List<Province>> toProvinceList(String jsonStr) {
    return handle(jsonStr, rawProvincesResponseJsonAdapter)
        .map(response -> response.data)
        .map(data -> data.stream()
            .filter(rawProvince -> rawProvince.size() == 2)
            .map(rawProvince -> Tuple.of(
                Try.of(() -> Integer.parseInt(rawProvince.get(0))).toJavaOptional(),
                rawProvince.get(1)))
            .filter(rawPovince -> rawPovince._1().isPresent())
            .map(rawProvince -> new Province(rawProvince._1().get(), rawProvince._2()))
            .toList());
  }
}
