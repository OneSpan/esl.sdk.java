package com.silanis.esl.sdk;

import com.silanis.esl.api.model.CeremonySettings;
import com.silanis.esl.api.model.PackageSettings;
import com.silanis.esl.api.util.JacksonUtil;
import com.silanis.esl.sdk.builder.AccountPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.DocumentPackageSettingsBuilder;
import com.silanis.esl.sdk.internal.Serialization;
import com.silanis.esl.sdk.internal.converter.AccountPackageSettingsConverter;
import com.silanis.esl.sdk.internal.converter.AttachmentRequirementConverter;
import com.silanis.esl.sdk.internal.converter.DocumentPackageSettingsConverter;
import com.silanis.esl.sdk.internal.converter.RequirementStatusConverter;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.core.Is.is;

public class FlexibleAttachmentFlowTest {

    @Test
    public void packageSettingsSendTheTaskOrder() {
        DocumentPackageSettings settings = DocumentPackageSettingsBuilder.newDocumentPackageSettings()
                .withAttachmentFlow(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING)
                .build();

        PackageSettings api = new DocumentPackageSettingsConverter(settings).toAPIPackageSettings();

        assertThat(api.getCeremony().getAttachmentFlow(), is("APPROVAL_REQUIRED_BEFORE_SIGNING"));
        assertThat(Serialization.toJson(api), containsString("\"attachmentFlow\":\"APPROVAL_REQUIRED_BEFORE_SIGNING\""));
    }

    @Test
    public void packageSettingsWithoutTaskOrderDoNotSendIt() {
        DocumentPackageSettings settings = DocumentPackageSettingsBuilder.newDocumentPackageSettings().build();

        PackageSettings api = new DocumentPackageSettingsConverter(settings).toAPIPackageSettings();

        assertThat(api.getCeremony().getAttachmentFlow(), nullValue());
        assertThat(Serialization.toJson(api), not(containsString("attachmentFlow")));
    }

    @Test
    public void packageSettingsReadTheTaskOrder() {
        PackageSettings api = new PackageSettings();
        api.setCeremony(new CeremonySettings().setAttachmentFlow("UPLOAD_BEFORE_SIGNING"));

        DocumentPackageSettings sdk = new DocumentPackageSettingsConverter(api).toSDKPackageSettings();

        assertThat(sdk.getAttachmentFlow(), is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
    }

    @Test
    public void anUnknownTaskOrderIsReadAsNull() {
        assertThat(AttachmentFlow.fromApiValue("SOME_FUTURE_FLOW"), nullValue());
        assertThat(AttachmentFlow.fromApiValue(null), nullValue());
        assertThat(AttachmentFlow.fromApiValue(" upload_after_signing "), is(AttachmentFlow.UPLOAD_AFTER_SIGNING));
    }

    @Test
    public void accountPackageSettingsReadTheDefaultTaskOrder() {
        com.silanis.esl.api.model.AccountPackageSettings api = new com.silanis.esl.api.model.AccountPackageSettings()
                .setAttachmentFlow("UPLOAD_BEFORE_SIGNING");

        AccountPackageSettings sdk = new AccountPackageSettingsConverter(api).toSDKAccountPackageSettings();

        assertThat(sdk.getAttachmentFlow(), is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
    }

    @Test
    public void accountPackageSettingsSendTheDefaultTaskOrder() {
        // AccountConfigClient.saveAccountPackageSettings sends the SDK object as it is.
        AccountPackageSettings sdk = AccountPackageSettingsBuilder.newAccountPackageSettings()
                .withAttachmentFlow(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING)
                .build();

        assertThat(JacksonUtil.serialize(sdk), containsString("\"attachmentFlow\":\"APPROVAL_REQUIRED_BEFORE_SIGNING\""));
    }

    @Test
    public void accountPackageSettingsWithoutTaskOrderDoNotSendIt() {
        // The server refuses a null attachmentFlow on the account package settings.
        assertThat(JacksonUtil.serialize(new AccountPackageSettings()), not(containsString("attachmentFlow")));
    }

    @Test
    public void submittedIsARequirementStatus() {
        assertThat(new RequirementStatusConverter("SUBMITTED").toSDKRequirementStatus(), is(RequirementStatus.SUBMITTED));
        assertThat(new RequirementStatusConverter(RequirementStatus.SUBMITTED).toAPIRequirementStatus(), is("SUBMITTED"));
        assertThat(RequirementStatus.valueOf("SUBMITTED"), is(RequirementStatus.SUBMITTED));
    }

    @Test
    public void theVersionOfARequirementIsReadAndSentBack() {
        com.silanis.esl.api.model.AttachmentRequirement api = JacksonUtil.deserialize(
                "{\"id\":\"req1\",\"name\":\"Passport\",\"status\":\"SUBMITTED\",\"version\":7}",
                com.silanis.esl.api.model.AttachmentRequirement.class);

        AttachmentRequirement sdk = new AttachmentRequirementConverter(api).toSDKAttachmentRequirement();
        assertThat(sdk.getVersion(), is(7));
        assertThat(sdk.getStatus(), is(RequirementStatus.SUBMITTED));

        com.silanis.esl.api.model.AttachmentRequirement sent = new AttachmentRequirementConverter(sdk).toAPIAttachmentRequirement();
        assertThat(sent.getVersion(), is(7));
        assertThat(Serialization.toJson(sent), containsString("\"version\":7"));
    }

    @Test
    public void aRequirementWithoutVersionDoesNotSendIt() {
        AttachmentRequirement sdk = new AttachmentRequirement("Passport");

        com.silanis.esl.api.model.AttachmentRequirement sent = new AttachmentRequirementConverter(sdk).toAPIAttachmentRequirement();

        assertThat(sent.getVersion(), nullValue());
        assertThat(Serialization.toJson(sent), not(containsString("version")));
    }

    @Test
    public void theFlexibleAttachmentFlowEventsAreNotificationEvents() {
        String[] events = {"ATTACHMENTS_SUBMITTED", "ATTACHMENTS_REVIEW_REQUIRED", "ATTACHMENT_ACCEPTED",
                "ATTACHMENT_REJECTED", "ATTACHMENTS_RELEASED"};
        for (String event : events) {
            assertThat(NotificationEvent.valueOf(event).name(), is(event));
        }
    }
}
