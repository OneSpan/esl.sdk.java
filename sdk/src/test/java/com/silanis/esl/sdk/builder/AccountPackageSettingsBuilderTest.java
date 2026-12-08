package com.silanis.esl.sdk.builder;

import com.silanis.esl.sdk.AccountPackageSettings;
import org.junit.Test;

import static com.silanis.esl.sdk.builder.AccountPackageSettingsBuilder.newAccountPackageSettings;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

public class AccountPackageSettingsBuilderTest {

    @Test
    public void allowSpecifierDownloadIsUnsetByDefault() {
        AccountPackageSettings accountPackageSettings = newAccountPackageSettings().build();
        assertThat("Allow specifier download was set without a call.", accountPackageSettings.getAllowSpecifierDownload(), nullValue());
    }

    @Test
    public void withAllowSpecifierDownload() {
        AccountPackageSettings accountPackageSettings = newAccountPackageSettings().withAllowSpecifierDownload().build();
        assertThat("Allow specifier download was not enabled.", accountPackageSettings.getAllowSpecifierDownload(), is(true));
    }

    @Test
    public void withoutAllowSpecifierDownload() {
        AccountPackageSettings accountPackageSettings = newAccountPackageSettings().withoutAllowSpecifierDownload().build();
        assertThat("Allow specifier download was not disabled.", accountPackageSettings.getAllowSpecifierDownload(), is(false));
    }
}
