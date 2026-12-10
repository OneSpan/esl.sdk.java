package com.silanis.esl.sdk.internal.converter;

import com.silanis.esl.api.util.JacksonUtil;
import com.silanis.esl.sdk.AccountPackageSettings;
import com.silanis.esl.sdk.internal.Serialization;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

public class AccountPackageSettingsConverterTest {

    @Test
    public void convertSDKToAPIWithoutShowSpecifierDownload() {
        com.silanis.esl.api.model.AccountPackageSettings api = new AccountPackageSettingsConverter(completeSDKSettings()).toAPIAccountPackageSettings();

        assertThat("Show specifier download was set although the SDK value is unset", api.getShowSpecifierDownload(), is(nullValue()));
        assertThat("Show specifier download was marked as changed although the SDK value is unset",
                api.isDirty(com.silanis.esl.api.model.AccountPackageSettings.FIELD_SHOWSPECIFIERDOWNLOAD), is(false));
    }

    @Test
    public void convertSDKToAPIWithShowSpecifierDownload() {
        AccountPackageSettings sdk = completeSDKSettings();
        sdk.setShowSpecifierDownload(true);

        assertThat("Show specifier download was not correctly set",
                new AccountPackageSettingsConverter(sdk).toAPIAccountPackageSettings().getShowSpecifierDownload(), is(true));
    }

    @Test
    public void convertSDKToAPIWithoutShowSpecifierDownloadSetToFalse() {
        AccountPackageSettings sdk = completeSDKSettings();
        sdk.setShowSpecifierDownload(false);

        assertThat("Show specifier download was not correctly set",
                new AccountPackageSettingsConverter(sdk).toAPIAccountPackageSettings().getShowSpecifierDownload(), is(false));
    }

    @Test
    public void convertAPIToSDKWithoutShowSpecifierDownload() {
        AccountPackageSettings sdk = new AccountPackageSettingsConverter(new com.silanis.esl.api.model.AccountPackageSettings()).toSDKAccountPackageSettings();

        assertThat("Show specifier download was set although the API value is unset", sdk.getShowSpecifierDownload(), is(nullValue()));
    }

    @Test
    public void convertAPIToSDKWithShowSpecifierDownload() {
        com.silanis.esl.api.model.AccountPackageSettings api = new com.silanis.esl.api.model.AccountPackageSettings().setShowSpecifierDownload(true);

        assertThat("Show specifier download was not correctly set",
                new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings().getShowSpecifierDownload(), is(true));
    }

    @Test
    public void convertAPIToSDKWithShowSpecifierDownloadSetToFalse() {
        com.silanis.esl.api.model.AccountPackageSettings api = new com.silanis.esl.api.model.AccountPackageSettings().setShowSpecifierDownload(false);

        assertThat("Show specifier download was not correctly set",
                new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings().getShowSpecifierDownload(), is(false));
    }

    @Test
    public void readTheAccountValueFromJson() {
        com.silanis.esl.api.model.AccountPackageSettings api = Serialization.fromJson("{\"showSpecifierDownload\":true}",
                com.silanis.esl.api.model.AccountPackageSettings.class);

        assertThat("Show specifier download was not read from the JSON", api.getShowSpecifierDownload(), is(true));
        assertThat("Show specifier download was not correctly converted",
                new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings().getShowSpecifierDownload(), is(true));
    }

    @Test
    public void unsetAccountValueIsNotSent() {
        // AccountConfigClient sends the SDK object as it is: an unset value must not reach the server.
        assertThat(JacksonUtil.serialize(new AccountPackageSettings()), not(containsString("showSpecifierDownload")));

        AccountPackageSettings sdk = new AccountPackageSettings();
        sdk.setShowSpecifierDownload(true);
        assertThat(JacksonUtil.serialize(sdk), containsString("\"showSpecifierDownload\":true"));
    }

    /**
     * An SDK object with every value set, except showSpecifierDownload. The converter refuses a null
     * value for the other fields.
     */
    private AccountPackageSettings completeSDKSettings() {
        return new AccountPackageSettingsConverter(new com.silanis.esl.api.model.AccountPackageSettings()).toSDKAccountPackageSettings();
    }
}
