package com.silanis.esl.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.silanis.esl.api.util.SchemaSanitizer;
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountSystemSettingProperties extends Model implements java.io.Serializable{
    @JsonIgnore
    public static final String FIELD_SENDER_LOGIN_MAX_FAILED_ATTEMPTS = "senderLoginMaxFailedAttempts";
    @JsonIgnore
    public static final String FIELD_LOGIN_SESSION_TIMEOUT = "loginSessionTimeout";
    @JsonIgnore
    public static final String FIELD_SESSION_TIMEOUT_WARNING = "sessionTimeoutWarning";
    @JsonIgnore
    public static final String FIELD_ORDER_LAST_NAME_FIRST_NAME = "orderLastNameFirstName";
    @JsonIgnore
    public static final String FIELD_SIGNING_DATE_DEFAULT_FORMAT = "signingDateDefaultFormat";
    @JsonIgnore
    public static final String FIELD_SIGNING_DATE_ALLOW_SENDER_CHANGE = "signingDateAllowSenderChange";
    @JsonIgnore
    public static final String FIELD_SIGNING_DATE_ALLOW_CUSTOM_PATTERN = "signingDateAllowCustomPattern";
    @JsonIgnore
    public static final String FIELD_EXPIRY_WARNING_DAYS = "expiryWarningDays";
    @JsonIgnore
    public static final String FIELD_EXPIRY_WARNING_DAYS_DEFAULT = "expiryWarningDaysDefault";

    protected Integer _senderLoginMaxFailedAttempts;
    protected Integer _loginSessionTimeout;
    protected Integer _sessionTimeoutWarning;
    protected Boolean _orderLastNameFirstName;
    protected String _signingDateDefaultFormat;
    protected Boolean _signingDateAllowSenderChange;
    protected Boolean _signingDateAllowCustomPattern;
    protected Integer _expiryWarningDays;
    protected Integer _expiryWarningDaysDefault;


    //Empty Constructor
    public AccountSystemSettingProperties() {
        //do nothing
    }

    public AccountSystemSettingProperties setSenderLoginMaxFailedAttempts(Integer value) {
        SchemaSanitizer.throwOnNull(FIELD_SENDER_LOGIN_MAX_FAILED_ATTEMPTS, value);
        this._senderLoginMaxFailedAttempts = value;
        setDirty(FIELD_SENDER_LOGIN_MAX_FAILED_ATTEMPTS);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetSenderLoginMaxFailedAttempts(Integer value ){
        if ( value != null ) {
            this.setSenderLoginMaxFailedAttempts(value);
        }
        return this;
    }
    public int getSenderLoginMaxFailedAttempts() {
        return _senderLoginMaxFailedAttempts;
    }

    @JsonIgnore
    public Integer evalSenderLoginMaxFailedAttempts(){
        return _senderLoginMaxFailedAttempts == null ? 0 : _senderLoginMaxFailedAttempts.intValue();
    }

    public AccountSystemSettingProperties setLoginSessionTimeout(int value) {
        SchemaSanitizer.throwOnNull(FIELD_LOGIN_SESSION_TIMEOUT, value);
        this._loginSessionTimeout = value;
        setDirty(FIELD_LOGIN_SESSION_TIMEOUT);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetLoginSessionTimeout(Integer value ){
        if ( value != null ) {
            this.setLoginSessionTimeout(value);
        }
        return this;
    }

    public int getLoginSessionTimeout() {
        return _loginSessionTimeout;
    }

    @JsonIgnore
    public Integer evalLoginSessionTimeout(){
        return _loginSessionTimeout == null ? 0 : _loginSessionTimeout.intValue();
    }

    public AccountSystemSettingProperties setSessionTimeoutWarning(int value) {
        SchemaSanitizer.throwOnNull(FIELD_SESSION_TIMEOUT_WARNING, value);
        this._sessionTimeoutWarning = value;
        setDirty(FIELD_SESSION_TIMEOUT_WARNING);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetSessionTimeoutWarning(Integer value ){
        if ( value != null ) {
            this.setSessionTimeoutWarning(value);
        }
        return this;
    }

    public int getSessionTimeoutWarning() {
        return _sessionTimeoutWarning;
    }

    @JsonIgnore
    public Integer evalSessionTimeoutWarning(){
        return _sessionTimeoutWarning == null ? 0 : _sessionTimeoutWarning.intValue();
    }

    public AccountSystemSettingProperties setOrderLastNameFirstName( Boolean value ){
        SchemaSanitizer.throwOnNull(FIELD_ORDER_LAST_NAME_FIRST_NAME,value);
        this._orderLastNameFirstName = value;
        setDirty(FIELD_ORDER_LAST_NAME_FIRST_NAME);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetOrderLastNameFirstName( Boolean value ){
        if ( value != null ) { this.setOrderLastNameFirstName( value ); }
        return this;
    }
    public Boolean getOrderLastNameFirstName(){
        return _orderLastNameFirstName;
    }
    @JsonIgnore
    public boolean evalOrderLastNameFirstName(){
        return _orderLastNameFirstName == null ? false : _orderLastNameFirstName.booleanValue();
    }

    public AccountSystemSettingProperties setSigningDateDefaultFormat( String value ){
        SchemaSanitizer.throwOnNull(FIELD_SIGNING_DATE_DEFAULT_FORMAT, value);
        this._signingDateDefaultFormat = value;
        setDirty(FIELD_SIGNING_DATE_DEFAULT_FORMAT);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetSigningDateDefaultFormat( String value ){
        if ( value != null ) { this.setSigningDateDefaultFormat( value ); }
        return this;
    }

    public String getSigningDateDefaultFormat(){
        return _signingDateDefaultFormat;
    }

    public AccountSystemSettingProperties setSigningDateAllowSenderChange( Boolean value ){
        SchemaSanitizer.throwOnNull(FIELD_SIGNING_DATE_ALLOW_SENDER_CHANGE, value);
        this._signingDateAllowSenderChange = value;
        setDirty(FIELD_SIGNING_DATE_ALLOW_SENDER_CHANGE);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetSigningDateAllowSenderChange( Boolean value ){
        if ( value != null ) { this.setSigningDateAllowSenderChange( value ); }
        return this;
    }

    public Boolean getSigningDateAllowSenderChange(){
        return _signingDateAllowSenderChange;
    }

    @JsonIgnore
    public boolean evalSigningDateAllowSenderChange(){
        return _signingDateAllowSenderChange == null ? false : _signingDateAllowSenderChange.booleanValue();
    }

    public AccountSystemSettingProperties setSigningDateAllowCustomPattern( Boolean value ){
        SchemaSanitizer.throwOnNull(FIELD_SIGNING_DATE_ALLOW_CUSTOM_PATTERN, value);
        this._signingDateAllowCustomPattern = value;
        setDirty(FIELD_SIGNING_DATE_ALLOW_CUSTOM_PATTERN);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetSigningDateAllowCustomPattern( Boolean value ){
        if ( value != null ) { this.setSigningDateAllowCustomPattern( value ); }
        return this;
    }

    public Boolean getSigningDateAllowCustomPattern(){
        return _signingDateAllowCustomPattern;
    }

    @JsonIgnore
    public boolean evalSigningDateAllowCustomPattern(){
        return _signingDateAllowCustomPattern == null ? false : _signingDateAllowCustomPattern.booleanValue();
    }

    public AccountSystemSettingProperties setExpiryWarningDays( Integer value ){
        SchemaSanitizer.throwOnNull(FIELD_EXPIRY_WARNING_DAYS, value);
        this._expiryWarningDays = value;
        setDirty(FIELD_EXPIRY_WARNING_DAYS);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetExpiryWarningDays( Integer value ){
        if ( value != null ) { this.setExpiryWarningDays( value ); }
        return this;
    }

    public Integer getExpiryWarningDays(){
        return _expiryWarningDays;
    }

    public AccountSystemSettingProperties setExpiryWarningDaysDefault( Integer value ){
        SchemaSanitizer.throwOnNull(FIELD_EXPIRY_WARNING_DAYS_DEFAULT, value);
        this._expiryWarningDaysDefault = value;
        setDirty(FIELD_EXPIRY_WARNING_DAYS_DEFAULT);
        return this;
    }

    @JsonIgnore
    public AccountSystemSettingProperties safeSetExpiryWarningDaysDefault( Integer value ){
        if ( value != null ) { this.setExpiryWarningDaysDefault( value ); }
        return this;
    }

    public Integer getExpiryWarningDaysDefault(){
        return _expiryWarningDaysDefault;
    }

}
