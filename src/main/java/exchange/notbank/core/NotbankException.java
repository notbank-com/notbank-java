package exchange.notbank.core;

import java.util.Optional;

import exchange.notbank.core.responses.AuthErrorResponse;
import exchange.notbank.core.responses.NbErrorResponse;
import exchange.notbank.core.responses.NbResponse;
import exchange.notbank.core.responses.StandardResponse;

public class NotbankException extends Exception {
  /** Text code returned when a two-factor code is required. */
  public static final String REQUIRED_TOKEN = "required_token";

  public final ErrorType errorType;
  public final Optional<Integer> code;
  public final Optional<String> detail;
  /** Text code of NB errors, for example "required_token". */
  public final Optional<String> errorCode;
  /** HTTP status of NB error responses. */
  public final Optional<Integer> httpStatus;

  public NotbankException(
      ErrorType errorType,
      String message,
      Optional<Integer> code,
      Optional<String> detail

  ) {
    this(errorType, message, code, detail, Optional.empty(), Optional.empty());
  }

  public NotbankException(
      ErrorType errorType,
      String message,
      Optional<Integer> code,
      Optional<String> detail,
      Optional<String> errorCode,
      Optional<Integer> httpStatus) {
    super(message);
    this.errorType = errorType;
    this.code = code;
    this.detail = detail;
    this.errorCode = errorCode;
    this.httpStatus = httpStatus;
  }

  public NotbankException(
      ErrorType errorType,
      String message,
      Throwable cause,
      Optional<Integer> code,
      Optional<String> detail

  ) {
    this(errorType, message, cause, code, detail, Optional.empty(), Optional.empty());
  }

  public NotbankException(
      ErrorType errorType,
      String message,
      Throwable cause,
      Optional<Integer> code,
      Optional<String> detail,
      Optional<String> errorCode,
      Optional<Integer> httpStatus) {
    super(message, cause);
    this.errorType = errorType;
    this.code = code;
    this.detail = detail;
    this.errorCode = errorCode;
    this.httpStatus = httpStatus;
  }

  /** Copy of this exception with the HTTP status of the response. */
  public NotbankException withHttpStatus(int status) {
    var copy = new NotbankException(errorType, getMessage(), getCause(), code, detail, errorCode,
        Optional.of(status));
    copy.setStackTrace(getStackTrace());
    return copy;
  }

  public static class Factory {
    public static NotbankException create(ErrorType errorType, String message) {
      return new NotbankException(errorType, message, Optional.empty(), Optional.empty());
    }

    public static NotbankException create(ErrorType errorType, String message, Throwable cause) {
      return new NotbankException(errorType, message, cause, Optional.empty(), Optional.empty());
    }

    public static NotbankException create(ErrorType errorType, String message, Integer code) {
      return new NotbankException(errorType, message, Optional.ofNullable(code), Optional.empty());
    }

    public static NotbankException create(ErrorType errorType, String message, Integer code, String detail) {
      return new NotbankException(errorType, message, Optional.ofNullable(code), Optional.ofNullable(detail));
    }

    public static NotbankException create(NbResponse nbResponse) {
      if (nbResponse.message != null) {
        return new NotbankException(
            ErrorType.RESPONSE_ERROR,
            nbResponse.message,
            Optional.empty(),
            Optional.ofNullable(nbResponse.detail));
      }
      return new NotbankException(
          ErrorType.RESPONSE_ERROR,
          Optional.ofNullable(nbResponse.detail).orElse("<no message>"),
          Optional.empty(),
          Optional.empty());
    }

    public static NotbankException create(AuthErrorResponse nbResponse) {
      return new NotbankException(
          ErrorType.RESPONSE_ERROR,
          Optional.ofNullable(nbResponse.detail).orElse("<no message>"),
          Optional.empty(),
          Optional.empty());
    }

    public static NotbankException create(NbErrorResponse nbErrorResponse) {
      return new NotbankException(
          ErrorType.RESPONSE_ERROR,
          Optional.ofNullable(nbErrorResponse.message).orElse("<no message>"),
          Optional.empty(),
          Optional.empty(),
          Optional.ofNullable(nbErrorResponse.code),
          Optional.empty());
    }

    public static NotbankException create(String message, String errorCode) {
      return new NotbankException(
          ErrorType.RESPONSE_ERROR,
          message,
          Optional.empty(),
          Optional.empty(),
          Optional.ofNullable(errorCode),
          Optional.empty());
    }

    public static NotbankException create(StandardResponse standardResponse) {
      return new NotbankException(
          ErrorType.RESPONSE_ERROR,
          Optional.ofNullable(standardResponse.errorMessage).orElse("<no message>"),
          Optional.ofNullable(standardResponse.errorCode),
          Optional.ofNullable(standardResponse.detail));
    }
  }

  @Override
  public String toString() {
    var errMsgBuilder = new StringBuilder();
    errMsgBuilder.append("Notbank error ");
    errMsgBuilder.append("(type=");
    errMsgBuilder.append(errorType.value);
    errMsgBuilder.append(")");
    if (code.isPresent()) {
      errMsgBuilder.append(" (code=");
      errMsgBuilder.append(code.get());
      errMsgBuilder.append(")");
    }
    if (errorCode.isPresent()) {
      errMsgBuilder.append(" (error_code=");
      errMsgBuilder.append(errorCode.get());
      errMsgBuilder.append(")");
    }
    if (httpStatus.isPresent()) {
      errMsgBuilder.append(" (http_status=");
      errMsgBuilder.append(httpStatus.get());
      errMsgBuilder.append(")");
    }
    var message = Optional.ofNullable(this.getMessage());
    if (message.isPresent()) {
      errMsgBuilder.append(" ");
      errMsgBuilder.append(message.get());
      if (!message.get().endsWith(".")) {
        errMsgBuilder.append(".");
      }
    }
    if (detail.isPresent()) {
      errMsgBuilder.append(" ");
      errMsgBuilder.append(detail.get());
      if (!detail.get().endsWith(".")) {
        errMsgBuilder.append(".");
      }
    }
    return errMsgBuilder.toString();
  }

  public static enum ErrorType {
    UNKNOWN("unknown"),
    CONFIGURATION_ERROR("configuration error"),
    TIMED_OUT("timed out error"),
    INTERRUPTED("interrupted error"),
    API_CONNECTION("api connection error"),
    HTTP_ERROR("http error"),
    JSON_FORMAT("json format error"),
    RESPONSE_ERROR("server response error"),
    REQUEST_ERROR("request error"),
    EXECUTION_ERROR("execution error");

    public final String value;

    ErrorType(String value) {
      this.value = value;
    }
  }
}
