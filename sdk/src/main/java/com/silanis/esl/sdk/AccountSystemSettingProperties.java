package com.silanis.esl.sdk;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountSystemSettingProperties {
    private Integer senderLoginMaxFailedAttempts;
    private Integer loginSessionTimeout;
    private Integer sessionTimeoutWarning;
    private Boolean orderLastNameFirstName;
    private String signingDateDefaultFormat;
    private Boolean signingDateAllowSenderChange;
    private Boolean signingDateAllowCustomPattern;
    private Integer expiryWarningDays;
    private Integer expiryWarningDaysDefault;

    public Integer getSenderLoginMaxFailedAttempts() {
        return senderLoginMaxFailedAttempts;
    }

    public void setSenderLoginMaxFailedAttempts(Integer senderLoginMaxFailedAttempts) {
        this.senderLoginMaxFailedAttempts = senderLoginMaxFailedAttempts;
    }

    public Integer getLoginSessionTimeout() {
        return loginSessionTimeout;
    }

    public void setLoginSessionTimeout(Integer loginSessionTimeout) {
        this.loginSessionTimeout = loginSessionTimeout;
    }

    public Integer getSessionTimeoutWarning() {
        return sessionTimeoutWarning;
    }

    public void setSessionTimeoutWarning(Integer sessionTimeoutWarning) {
        this.sessionTimeoutWarning = sessionTimeoutWarning;
    }

    public Boolean getOrderLastNameFirstName() {
        return orderLastNameFirstName;
    }

    public void setOrderLastNameFirstName(Boolean value) {
        this.orderLastNameFirstName = value;
    }

    public String getSigningDateDefaultFormat() {
        return signingDateDefaultFormat;
    }

    public void setSigningDateDefaultFormat(String value) {
        this.signingDateDefaultFormat = value;
    }

    public Boolean getSigningDateAllowSenderChange() {
        return signingDateAllowSenderChange;
    }

    public void setSigningDateAllowSenderChange(Boolean value) {
        this.signingDateAllowSenderChange = value;
    }

    public Boolean getSigningDateAllowCustomPattern() {
        return signingDateAllowCustomPattern;
    }

    public void setSigningDateAllowCustomPattern(Boolean value) {
        this.signingDateAllowCustomPattern = value;
    }

    /**
     * How many days before the expiry date of a transaction its signers get the expiry warning,
     * from 1 to 10. With 1, the warning goes out on the day before the expiry date. The value is
     * the one that applies to the account. Null when the server does not send it, while the
     * feature is not released.
     */
    public Integer getExpiryWarningDays() {
        return expiryWarningDays;
    }

    public void setExpiryWarningDays(Integer value) {
        this.expiryWarningDays = value;
    }

    /**
     * The expiryWarningDays value that applies when the account has no value of its own. Read-only:
     * a save does not send it. Null when the server does not send it.
     */
    @JsonIgnore
    public Integer getExpiryWarningDaysDefault() {
        return expiryWarningDaysDefault;
    }

    public void setExpiryWarningDaysDefault(Integer value) {
        this.expiryWarningDaysDefault = value;
    }

}
