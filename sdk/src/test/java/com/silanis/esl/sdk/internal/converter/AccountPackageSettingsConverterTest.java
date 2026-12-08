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
    public void convertSDKToAPIWithoutAllowSpecifierDownload() {
        com.silanis.esl.api.model.AccountPackageSettings api = new AccountPackageSettingsConverter(completeSDKSettings()).toAPIAccountPackageSettings();

        assertThat("Allow specifier download was set although the SDK value is unset", api.getAllowSpecifierDownload(), is(nullValue()));
        assertThat("Allow specifier download was marked as changed although the SDK value is unset",
                api.isDirty(com.silanis.esl.api.model.AccountPackageSettings.FIELD_ALLOWSPECIFIERDOWNLOAD), is(false));
    }

    @Test
    public void convertSDKToAPIWithAllowSpecifierDownload() {
        AccountPackageSettings sdk = completeSDKSettings();
        sdk.setAllowSpecifierDownload(true);

        assertThat("Allow specifier download was not correctly set",
                new AccountPackageSettingsConverter(sdk).toAPIAccountPackageSettings().getAllowSpecifierDownload(), is(true));
    }

    @Test
    public void convertSDKToAPIWithoutAllowSpecifierDownloadSetToFalse() {
        AccountPackageSettings sdk = completeSDKSettings();
        sdk.setAllowSpecifierDownload(false);

        assertThat("Allow specifier download was not correctly set",
                new AccountPackageSettingsConverter(sdk).toAPIAccountPackageSettings().getAllowSpecifierDownload(), is(false));
    }

    @Test
    public void convertAPIToSDKWithoutAllowSpecifierDownload() {
        AccountPackageSettings sdk = new AccountPackageSettingsConverter(new com.silanis.esl.api.model.AccountPackageSettings()).toSDKAccountPackageSettings();

        assertThat("Allow specifier download was set although the API value is unset", sdk.getAllowSpecifierDownload(), is(nullValue()));
    }

    @Test
    public void convertAPIToSDKWithAllowSpecifierDownload() {
        com.silanis.esl.api.model.AccountPackageSettings api = new com.silanis.esl.api.model.AccountPackageSettings().setAllowSpecifierDownload(true);

        assertThat("Allow specifier download was not correctly set",
                new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings().getAllowSpecifierDownload(), is(true));
    }

    @Test
    public void convertAPIToSDKWithAllowSpecifierDownloadSetToFalse() {
        com.silanis.esl.api.model.AccountPackageSettings api = new com.silanis.esl.api.model.AccountPackageSettings().setAllowSpecifierDownload(false);

        assertThat("Allow specifier download was not correctly set",
                new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings().getAllowSpecifierDownload(), is(false));
    }

    @Test
    public void readTheAccountValueFromJson() {
        com.silanis.esl.api.model.AccountPackageSettings api = Serialization.fromJson("{\"allowSpecifierDownload\":true}",
                com.silanis.esl.api.model.AccountPackageSettings.class);

        assertThat("Allow specifier download was not read from the JSON", api.getAllowSpecifierDownload(), is(true));
        assertThat("Allow specifier download was not correctly converted",
                new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings().getAllowSpecifierDownload(), is(true));
    }

    @Test
    public void unsetAccountValueIsNotSent() {
        // AccountConfigClient sends the SDK object as it is: an unset value must not reach the server.
        assertThat(JacksonUtil.serialize(new AccountPackageSettings()), not(containsString("allowSpecifierDownload")));

        AccountPackageSettings sdk = new AccountPackageSettings();
        sdk.setAllowSpecifierDownload(true);
        assertThat(JacksonUtil.serialize(sdk), containsString("\"allowSpecifierDownload\":true"));
    }

    /**
     * An SDK object with every value set, except allowSpecifierDownload. The converter refuses a null
     * value for the other fields.
     */
    private AccountPackageSettings completeSDKSettings() {
        return new AccountPackageSettingsConverter(new com.silanis.esl.api.model.AccountPackageSettings()).toSDKAccountPackageSettings();
    }
}
