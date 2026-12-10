package com.silanis.esl.sdk;

/**
 * One reason the server refused a request, as listed by {@link ServerError#getErrors()}.
 *
 * <p>Match on {@code code} rather than on {@link ServerError#getMessage()}: the code is stable across releases, while
 * the message is meant for people and may change. Current codes are {@code required}, {@code size}, {@code invalid},
 * {@code blocked}, {@code unsafe}, {@code empty} and {@code malformed}.
 *
 * <p>{@code field} is the refused property as a path into the JSON request body, for example {@code url},
 * {@code oauth.clientSecret} or {@code customHeaders[0].value}, and {@code null} when no single property is at fault.
 */
public class ValidationError {
    private String field;
    private String code;

    public ValidationError(String field, String code) {
        this.field = field;
        this.code = code;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
