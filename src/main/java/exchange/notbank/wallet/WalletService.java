package exchange.notbank.wallet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;

import exchange.notbank.core.EndpointCategory;
import exchange.notbank.core.NotbankConnection;
import exchange.notbank.core.NotbankException;
import exchange.notbank.core.ParamBuilder;
import exchange.notbank.wallet.constants.Endpoints;
import exchange.notbank.wallet.paramBuilders.AddWhitelistedAddressesParamBuilder;
import exchange.notbank.wallet.paramBuilders.ConfirmFiatWithdrawParamBuilder;
import exchange.notbank.wallet.paramBuilders.ConfirmWhitelistedAddressesParamBuilder;
import exchange.notbank.wallet.paramBuilders.AddClientBankAccountParamBuilder;
import exchange.notbank.wallet.paramBuilders.CreateCryptoWithdrawParamBuilder;
import exchange.notbank.wallet.paramBuilders.CreateDepositAddressParamBuilder;
import exchange.notbank.wallet.paramBuilders.CreateFiatDepositParamBuilder;
import exchange.notbank.wallet.paramBuilders.CreateFiatWithdrawParamBuilder;
import exchange.notbank.wallet.paramBuilders.DeleteClientBankAccountParamBuilder;
import exchange.notbank.wallet.paramBuilders.DeleteWhitelistedAddressesParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetClientBankAccountParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetClientBankAccountsParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetBanksParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetDepositAddressesParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetOwnersFiatWithdrawParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetProvincesParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetTransactionsParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetWhitelistedAddressesParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetnetworksTemplatesParamBuilder;
import exchange.notbank.wallet.paramBuilders.ResendVerificationCodeWhitelistedAddresParamBuilder;
import exchange.notbank.wallet.paramBuilders.TransferFundsParamBuilder;
import exchange.notbank.wallet.paramBuilders.UpdateOneStepWithdrawParamBuilder;
import exchange.notbank.wallet.paramBuilders.GetWithdrawConfigStatusParamBuilder;
import exchange.notbank.wallet.responses.BankAccount;
import exchange.notbank.wallet.responses.BankAccounts;
import exchange.notbank.wallet.responses.Banks;
import exchange.notbank.wallet.responses.CbuOwner;
import exchange.notbank.wallet.responses.CurrencyNetworkTemplates;
import exchange.notbank.wallet.responses.Province;
import exchange.notbank.wallet.responses.Transaction;
import exchange.notbank.wallet.responses.WhitelistedAddress;
import exchange.notbank.wallet.responses.WithdrawalConfigurationStatus;
import io.vavr.control.Either;

public class WalletService {
  private final Supplier<CompletableFuture<NotbankConnection>> getNotbankConnection;
  private final WalletServiceResponseAdapter responseAdapter;

  public WalletService(Supplier<CompletableFuture<NotbankConnection>> getNotbankConnection,
      WalletServiceResponseAdapter responseAdapter) {
    this.getNotbankConnection = getNotbankConnection;
    this.responseAdapter = responseAdapter;
  }

  private <T> CompletableFuture<T> requestPost(String endpoint, ParamBuilder paramBuilder,
      Function<String, Either<NotbankException, T>> deserializeFn) {
    return getNotbankConnection.get()
        .thenCompose(
            connection -> connection.requestPost(EndpointCategory.NB, endpoint, paramBuilder, deserializeFn));
  }

  private <T> CompletableFuture<T> requestGet(String endpoint, ParamBuilder paramBuilder,
      Function<String, Either<NotbankException, T>> deserializeFn) {
    return getNotbankConnection.get()
        .thenCompose(
            connection -> connection.requestGet(EndpointCategory.NB, endpoint, paramBuilder, deserializeFn));
  }

  private <T> CompletableFuture<T> requestDelete(String endpoint, ParamBuilder paramBuilder,
      Function<String, Either<NotbankException, T>> deserializeFn) {
    return getNotbankConnection.get()
        .thenCompose(
            connection -> connection.requestDelete(EndpointCategory.NB, endpoint, paramBuilder,
                deserializeFn));
  }

  /**
   * https://apidoc.notbank.exchange/#getbanks
   */
  public CompletableFuture<Banks> getBanks(GetBanksParamBuilder paramBuilder) {
    return requestGet(Endpoints.BANKS, paramBuilder, responseAdapter::toBanks);
  }

  /**
   * https://apidoc.notbank.exchange/#addclientbankaccount
   */
  public CompletableFuture<BankAccount> addClientBankAccount(AddClientBankAccountParamBuilder paramBuilder) {
    return requestPost(Endpoints.BANK_ACCOUNTS, paramBuilder, responseAdapter::toBankAccount);
  }

  /**
   * https://apidoc.notbank.exchange/#getclientbankaccount
   */
  public CompletableFuture<BankAccount> getClientBankAccount(GetClientBankAccountParamBuilder paramBuilder) {
    return requestGet(Endpoints.BANK_ACCOUNTS + "/" + paramBuilder.getBankAccountId(), paramBuilder,
        responseAdapter::toBankAccount);
  }

  /**
   * https://apidoc.notbank.exchange/#getclientbankaccounts
   */
  public CompletableFuture<BankAccounts> getClientBankAccounts(GetClientBankAccountsParamBuilder paramBuilder) {
    return requestGet(Endpoints.BANK_ACCOUNTS, paramBuilder, responseAdapter::toBankAccounts);
  }

  /**
   * https://apidoc.notbank.exchange/#deleteclientbankaccount
   *
   */
  public CompletableFuture<Void> deleteClientBankAccount(DeleteClientBankAccountParamBuilder paramBuilder) {
    return requestDelete(Endpoints.BANK_ACCOUNTS + "/" + paramBuilder.getBankAccountId(), paramBuilder,
        responseAdapter::toNone);
  }

  /**
   *https://apidoc.notbank.exchange/#getnetworkstemplates
   */
  public CompletableFuture<List<CurrencyNetworkTemplates>> getNetworksTemplates(
      GetnetworksTemplatesParamBuilder paramBuilder) {
    return requestGet(Endpoints.GET_NETWORK_TEMPLATES, paramBuilder, responseAdapter::toCurrencyNetworkTemplates);
  }

  /**
   * https://apidoc.notbank.exchange/#getdepositaddresses
   */
  public CompletableFuture<List<String>> getDepositAddresses(
      GetDepositAddressesParamBuilder paramBuilder) {
    return requestGet(Endpoints.DEPOSIT_ADDRESS, paramBuilder, responseAdapter::toStringList);
  }

  /**
   * https://apidoc.notbank.exchange/#createdepositaddress
   */
  public CompletableFuture<String> createDepositAddress(
      CreateDepositAddressParamBuilder paramBuilder) {
    return requestPost(Endpoints.DEPOSIT_ADDRESS, paramBuilder, responseAdapter::toStringResponse);
  }

  /**
   * https://apidoc.notbank.exchange/#getwhitelistedaddresses
   */
  public CompletableFuture<List<WhitelistedAddress>> getWhitelistedAddresses(
      GetWhitelistedAddressesParamBuilder paramBuilder) {
    return requestGet(Endpoints.WHITELISTED_ADDRESSES, paramBuilder, responseAdapter::toWhiteListedAddressList);
  }

  /**
   * https://apidoc.notbank.exchange/#addwhitelistedaddress
   */
  public CompletableFuture<UUID> addWhitelistedAddress(
      AddWhitelistedAddressesParamBuilder paramBuilder) {
    return requestPost(Endpoints.WHITELISTED_ADDRESSES, paramBuilder, responseAdapter::toIdResponse);
  }

  /**
   * https://apidoc.notbank.exchange/#confirmwhitelistedaddress
   */
  public CompletableFuture<Void> confirmWhitelistedAddress(ConfirmWhitelistedAddressesParamBuilder paramBuilder) {
    return requestPost(Endpoints.WHITELISTED_ADDRESSES + "/" + paramBuilder.getWhitelistAddressId() + "/verification",
        paramBuilder,
        responseAdapter::toNone);
  }

  /**
   * https://apidoc.notbank.exchange/#resendverificationcodewhitelistedaddress

   */
  public CompletableFuture<Void> resendVerificationCodeWhitelistedAddress(ResendVerificationCodeWhitelistedAddresParamBuilder paramBuilder) {
    return requestGet(Endpoints.WHITELISTED_ADDRESSES + "/" + paramBuilder.getWhitelistAddressId() + "/verification",
        paramBuilder,
        responseAdapter::toNone);
  }

  /**
   * https://apidoc.notbank.exchange/#deletewhitelistedaddress
   */
  public CompletableFuture<Void> deleteWhitelistedAddress(DeleteWhitelistedAddressesParamBuilder paramBuilder) {
    return requestDelete(Endpoints.WHITELISTED_ADDRESSES + "/" + paramBuilder.getWhitelistAddressId(), paramBuilder,
        responseAdapter::toNone);
  }


  /**
   * https://apidoc.notbank.exchange/#updateonestepwithdraw
   */

  public CompletableFuture<Void> updateOneStepWithdraw(UpdateOneStepWithdrawParamBuilder paramBuilder) {
    return requestPost(Endpoints.UPDATE_ONE_STEP_WITHDRAW, paramBuilder, responseAdapter::toNone);
  }

  /**
   * https://apidoc.notbank.exchange/#getonestepwithdraw
   */

  public CompletableFuture<WithdrawalConfigurationStatus> getOneStepWithdrawStatus(GetWithdrawConfigStatusParamBuilder paramBuilder) {
    return requestGet(Endpoints.UPDATE_ONE_STEP_WITHDRAW, paramBuilder, responseAdapter::toWithdrawStatus);
  }

  /**
   * https://apidoc.notbank.exchange/#createcryptowithdraw
   */
  public CompletableFuture<String> createCryptoWithdraw(CreateCryptoWithdrawParamBuilder paramBuilder) {
    return requestPost(Endpoints.CREATE_CRIPTO_WITHDRAW, paramBuilder, responseAdapter::toStringResponse);
  }

  /**
   * https://apidoc.notbank.exchange/#createfiatdeposit
   */

  public CompletableFuture<Optional<String>> createFiatDeposit(CreateFiatDepositParamBuilder paramBuilder) {
    return requestPost(Endpoints.FIAT_DEPOSIT, paramBuilder, responseAdapter::toOptionalUrlorQrResponse);
  }

  /**
   * https://apidoc.notbank.exchange/#getownersfiatwithdraw
   */
  public CompletableFuture<List<CbuOwner>> getOwnersFiatWithdraw(GetOwnersFiatWithdrawParamBuilder paramBuilder) {
    return requestGet(Endpoints.GET_OWNERS_FIAT_WITHDRAW, paramBuilder, responseAdapter::toCbuOwnerList);
  }

  /**
   * https://apidoc.notbank.exchange/#createfiatwithdraw
   * <p>
   * Returns the withdrawal id for ARS withdrawals ({@code BANK_TRANSFER},
   * {@code CVU}, {@code GENERAL_CVU}) and empty when the server acknowledges the
   * withdrawal without an id. {@code CVU} works only when it is enabled on the
   * server; otherwise the future fails with a
   * {@link exchange.notbank.core.NotbankException}.
   * <p>
   * ARS withdrawals with {@code BANK_TRANSFER} or {@code CVU} are verified on
   * creation: send the two-factor code with
   * {@link CreateFiatWithdrawParamBuilder#otp(String)}. With one step withdraw
   * enabled ({@link #updateOneStepWithdraw}) and an amount under its limit, no
   * otp is needed. No email code is sent and {@link #confirmFiatWithdraw} is not
   * needed. {@code GENERAL_CVU} needs {@code bankAccountId} and no otp. On
   * {@code userId} requests, the two-factor of that user is checked, or the one
   * of its parent user when that user has none.
   * <p>
   * Errors fail the future with a {@link exchange.notbank.core.NotbankException};
   * check its {@code errorCode}, not the HTTP status alone:
   * <ul>
   * <li>{@code errorCode} {@link exchange.notbank.core.NotbankException#REQUIRED_TOKEN}
   * with {@code httpStatus} 401: the otp is missing. No withdrawal is created;
   * retry with the otp.</li>
   * <li>{@code errorCode} {@code required_token} with {@code httpStatus} 400: the
   * user has no (non legacy) two-factor enabled, so sending an otp does not
   * help.</li>
   * <li>{@code errorCode} {@code invalid_token}: the otp is wrong or was already
   * used.</li>
   * <li>{@code errorCode} {@code invalid_request}: among others, the amount
   * exceeds the daily limit of one step withdraw, with or without otp.</li>
   * </ul>
   * An accepted otp can not be used again, even when the withdrawal fails
   * afterwards: retry with the next code. Each call creates a new withdrawal,
   * so do not retry a call that may have succeeded.
   */
  public CompletableFuture<Optional<UUID>> createFiatWithdraw(CreateFiatWithdrawParamBuilder paramBuilder) {
    return requestPost(Endpoints.FIAT_WITHDRAW, paramBuilder, responseAdapter::toOptionalWithdrawalIdResponse);
  }

  /**
   * https://apidoc.notbank.exchange/#confirmfiatwithdraw
   *
   * <p>
   * A wrong attempt code fails the future with a
   * {@link exchange.notbank.core.NotbankException} whose {@code errorCode} is
   * {@code invalid} and whose message has the remaining attempts.
   *
   * @deprecated Only for withdrawals created before two-factor verification on
   *             creation; new ARS withdrawals are already authorized.
   */
  @Deprecated
  public CompletableFuture<Void> confirmFiatWithdraw(ConfirmFiatWithdrawParamBuilder paramBuilder) {
    return requestPost(Endpoints.FIAT_WITHDRAW + "/" + paramBuilder.withdrawalId, paramBuilder,
        responseAdapter::toConfirmFiatWithdrawResponse);
  }

  /**
   * https://apidoc.notbank.exchange/?http#transferfunds
   */
  public CompletableFuture<String> transferFunds(TransferFundsParamBuilder paramBuilder) {
    return requestPost(Endpoints.TRANSFER_FUNDS, paramBuilder, responseAdapter::toStringResponse);
  }

  /**
   * https://apidoc.notbank.exchange/?http#gettransactions
   */
  public CompletableFuture<List<Transaction>> getTransactions(GetTransactionsParamBuilder paramBuilder) {
    return requestGet(Endpoints.TRANSACTIONS, paramBuilder, responseAdapter::toTransactionList);
  }

    /**
   * https://apidoc.notbank.exchange/?http#getprovinces
   */
  public CompletableFuture<List<Province>> getProvinces(GetProvincesParamBuilder paramBuilder) {
    return requestGet(Endpoints.PROVINCES, paramBuilder, responseAdapter::toProvinceList);
  }
}
