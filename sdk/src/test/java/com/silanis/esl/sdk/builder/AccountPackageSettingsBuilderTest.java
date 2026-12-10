package com.silanis.esl.sdk.builder;

import com.silanis.esl.sdk.AccountPackageSettings;
import org.junit.Test;

import static com.silanis.esl.sdk.builder.AccountPackageSettingsBuilder.newAccountPackageSettings;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

public class AccountPackageSettingsBuilderTest {

    @Test
    public void showSpecifierDownloadIsUnsetByDefault() {
        AccountPackageSettings accountPackageSettings = newAccountPackageSettings().build();
        assertThat("Show specifier download was set without a call.", accountPackageSettings.getShowSpecifierDownload(), nullValue());
    }

    @Test
    public void withShowSpecifierDownload() {
        AccountPackageSettings accountPackageSettings = newAccountPackageSettings().withShowSpecifierDownload().build();
        assertThat("Show specifier download was not enabled.", accountPackageSettings.getShowSpecifierDownload(), is(true));
    }

    @Test
    public void withoutShowSpecifierDownload() {
        AccountPackageSettings accountPackageSettings = newAccountPackageSettings().withoutShowSpecifierDownload().build();
        assertThat("Show specifier download was not disabled.", accountPackageSettings.getShowSpecifierDownload(), is(false));
    }
}
