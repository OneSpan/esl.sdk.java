package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AccountPackageSettings;
import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.DocumentType;
import com.silanis.esl.sdk.EslClient;
import com.silanis.esl.sdk.EventNotificationConfig;
import com.silanis.esl.sdk.NotificationEvent;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.Signer;
import com.silanis.esl.sdk.builder.AccountPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.DocumentBuilder;
import com.silanis.esl.sdk.builder.DocumentPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.EventNotificationConfigBuilder;
import com.silanis.esl.sdk.builder.PackageBuilder;
import com.silanis.esl.sdk.builder.SignatureBuilder;
import com.silanis.esl.sdk.builder.SignerBuilder;
import com.silanis.esl.sdk.EslException;
import com.silanis.esl.sdk.internal.EslServerException;
import com.silanis.esl.sdk.service.AuthenticationService;
import com.silanis.esl.sdk.internal.RequestException;
import org.apache.commons.io.IOUtils;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

import static com.silanis.esl.sdk.builder.AttachmentRequirementBuilder.newAttachmentRequirementWithName;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;

/**
 * The Flexible Attachment Flow scenarios, run against a server where the Flexible Attachment Flow is on for the account.
 */
public class FlexibleAttachmentFlowScenariosTest {

    private static final String SIGNER_ID = "fafSigner";
    private static final String SECOND_SIGNER_ID = "fafSigner2";
    private static final String REQUIRED = "Passport";
    private static final String SECOND_REQUIRED = "Proof of address";
    private static final String OPTIONAL = "Reference letter";
    private static final String FILE_NAME = "attachment.pdf";

    private EslClient eslClient;
    private String signerEmail;
    private String secondSignerEmail;
    private String webpageUrl;
    private byte[] fileContent;
    private final List<PackageId> created = new ArrayList<>();

    private static class Client extends SDKSample {
        @Override
        protected void execute() {
        }
    }

    @Before
    public void setUp() throws Exception {
        Client client = new Client();
        eslClient = client.getEslClient();
        signerEmail = client.email1;
        secondSignerEmail = client.email2;
        webpageUrl = client.webpageUrl;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("document.pdf")) {
            fileContent = IOUtils.toByteArray(in);
        }
    }

    @After
    public void deleteCreatedPackages() {
        for (PackageId packageId : created) {
            try {
                eslClient.getPackageService().deletePackage(packageId);
            } catch (RuntimeException ignored) {
                // A completed package cannot be deleted; it stays on the account.
            }
        }
    }

    // Review flow (APPROVAL_REQUIRED_BEFORE_SIGNING)

    @Test
    public void reviewFlowHappyPathOpensSigningAtTheLastAcceptance() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);

        upload(packageId, REQUIRED);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.INCOMPLETE));

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.SUBMITTED));

        expectError(() -> eslClient.signDocuments(packageId, SIGNER_ID), "error.validation.signing.attachmentsNotReleased");

        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signer(packageId), REQUIRED);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));

        eslClient.signDocuments(packageId, SIGNER_ID);
    }

    @Test
    public void reviewFlowRejectReuploadResubmitAccept() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED, SECOND_REQUIRED);
        upload(packageId, REQUIRED);
        upload(packageId, SECOND_REQUIRED);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);

        Signer read = signer(packageId);
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, read, REQUIRED);
        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, signer(packageId), SECOND_REQUIRED, "Older than 3 months");
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));
        assertThat(status(packageId, SECOND_REQUIRED), is(RequirementStatus.REJECTED));
        assertThat(signer(packageId).getAttachmentRequirement(SECOND_REQUIRED).getSenderComment(), is("Older than 3 months"));

        // Finish before a new file is refused.
        expectError(() -> eslClient.finishAttachmentUploads(packageId, SIGNER_ID), "error.validation.attachments.rejectedNotReplaced");

        // The accepted requirement is locked.
        expectError(() -> upload(packageId, REQUIRED), "error.validation.attachments.lockedAfterSubmission");

        upload(packageId, SECOND_REQUIRED);
        assertThat(status(packageId, SECOND_REQUIRED), is(RequirementStatus.INCOMPLETE));

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        assertThat(status(packageId, SECOND_REQUIRED), is(RequirementStatus.SUBMITTED));

        expectError(() -> eslClient.signDocuments(packageId, SIGNER_ID), "error.validation.signing.attachmentsNotReleased");

        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signer(packageId), SECOND_REQUIRED);
        assertThat(status(packageId, SECOND_REQUIRED), is(RequirementStatus.COMPLETE));

        eslClient.signDocuments(packageId, SIGNER_ID);
    }

    @Test
    public void reviewFlowRejectAfterReleaseIsRefused() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signer(packageId), REQUIRED);

        expectError(() -> eslClient.getAttachmentRequirementService().rejectAttachment(packageId, signer(packageId), REQUIRED, "Too late"),
                "error.validation.attachments.alreadyReleased");
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));
    }

    @Test
    public void reviewFlowDecisionOnAnOutdatedVersionIsRefused() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);

        Signer stale = signer(packageId);
        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, signer(packageId), REQUIRED, "Blurry");

        expectError(() -> eslClient.getAttachmentRequirementService().acceptAttachment(packageId, stale, REQUIRED),
                "error.conflict.attachments.outdatedDecision");
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.REJECTED));
    }

    @Test
    public void reviewFlowFinishWithoutFileIsRefused() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);

        expectError(() -> eslClient.finishAttachmentUploads(packageId, SIGNER_ID), "error.validation.attachments.requiredFilesMissing");
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.INCOMPLETE));
    }

    @Test
    public void reviewFlowFinishCompletesAnOptionalRequirementWithoutReview() {
        PackageId packageId = createAndSend(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                new String[]{REQUIRED}, new String[]{OPTIONAL}));
        upload(packageId, REQUIRED);

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);

        assertThat(status(packageId, REQUIRED), is(RequirementStatus.SUBMITTED));
        assertThat(status(packageId, OPTIONAL), is(RequirementStatus.COMPLETE));
    }

    @Test
    public void reviewFlowOpensSigningOnlyWhenEverySignerIsAccepted() {
        PackageId packageId = createAndSend(twoSignerPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
        upload(packageId, REQUIRED);
        uploadAs(packageId, secondSignerEmail, SECOND_SIGNER_ID, SECOND_REQUIRED);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        eslClient.finishAttachmentUploads(packageId, SECOND_SIGNER_ID);

        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signer(packageId), REQUIRED);
        // The first signer is accepted, but the package is not released until every required attachment is accepted.
        expectError(() -> eslClient.signDocuments(packageId, SIGNER_ID), "error.validation.signing.attachmentsNotReleased");

        eslClient.getAttachmentRequirementService().acceptAttachment(packageId,
                eslClient.getPackage(packageId).getSigner(secondSignerEmail), SECOND_REQUIRED);
        eslClient.signDocuments(packageId, SIGNER_ID);
        eslClient.signDocuments(packageId, SECOND_SIGNER_ID);
    }

    @Test
    public void requiredAttachmentOnARoleThatHasSignedIsRefused() {
        // The second signer has an optional attachment only, so the first signer's acceptance releases the package.
        PackageId packageId = createAndSend(twoSignerPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, true, false));
        upload(packageId, REQUIRED);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        eslClient.finishAttachmentUploads(packageId, SECOND_SIGNER_ID);
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signer(packageId), REQUIRED);
        eslClient.signDocuments(packageId, SECOND_SIGNER_ID);
        eslClient.changePackageStatusToDraft(packageId);

        Signer signed = eslClient.getPackage(packageId).getSigner(secondSignerEmail);
        signed.getAttachmentRequirement(SECOND_REQUIRED).setRequired(true);
        expectError(() -> eslClient.getPackageService().updateSigner(packageId, signed), "error.validation.attachment.roleAlreadySigned");
    }

    @Test
    public void taskOrderIsLockedOnceASignerStarted() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);
        eslClient.changePackageStatusToDraft(packageId);

        // An update that does not change the status: the Task Order lock applies.
        DocumentPackage read = eslClient.getPackage(packageId);
        read.setStatus(null);
        read.getSettings().setAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING);
        expectError(() -> eslClient.updatePackage(packageId, read), "error.validation.attachment.taskOrderLocked");
        assertThat(eslClient.getPackage(packageId).getSettings().getAttachmentFlow(), is(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
    }

    @Test
    public void aSendDoesNotChangeTheTaskOrder() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);
        eslClient.changePackageStatusToDraft(packageId);

        DocumentPackage read = eslClient.getPackage(packageId);
        read.setStatus(com.silanis.esl.sdk.PackageStatus.SENT);
        read.getSettings().setAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING);
        eslClient.updatePackage(packageId, read);

        assertThat(eslClient.getPackage(packageId).getSettings().getAttachmentFlow(), is(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
    }

    @Test
    public void finishOnAPackageThatIsNoLongerSentIsRefused() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);
        // The signer session is opened while the package is sent; a draft does not open one.
        String signerSessionId = new AuthenticationService(webpageUrl).getSessionIdForSignerAuthenticationToken(
                eslClient.getAuthenticationTokensService().createSignerAuthenticationToken(packageId.getId(), SIGNER_ID));
        eslClient.changePackageStatusToDraft(packageId);

        expectError(() -> eslClient.getAttachmentRequirementService().finishAttachmentUploads(packageId, signerSessionId),
                "error.validation.updateAttachments.notActivePackage");
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.INCOMPLETE));
    }

    @Test
    public void uploadsSentTogetherToOneRequirementAreSavedOrRefusedWithAConflict() throws Exception {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        String attachmentId = signer(packageId).getAttachmentRequirement(REQUIRED).getId();
        int before = signer(packageId).getAttachmentRequirement(REQUIRED).getVersion();

        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<String>> results = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            results.add(pool.submit(() -> {
                try {
                    eslClient.uploadAttachment(packageId, attachmentId, FILE_NAME, fileContent, SIGNER_ID);
                    return "saved";
                } catch (EslServerException e) {
                    return e.getServerError().getMessageKey();
                }
            }));
        }
        List<String> outcomes = new ArrayList<>();
        for (Future<String> result : results) {
            outcomes.add(result.get());
        }
        pool.shutdown();

        int saved = Collections.frequency(outcomes, "saved");
        assertThat("each upload is saved or gets 409 resourceConflict: " + outcomes,
                saved + Collections.frequency(outcomes, "error.conflict.resourceConflict"), is(outcomes.size()));
        assertThat("at least one upload is saved: " + outcomes, saved > 0, is(true));
        // Each saved upload changes the version once.
        assertThat(signer(packageId).getAttachmentRequirement(REQUIRED).getVersion(), is(before + saved));
    }

    @Test
    public void senderCannotSetSubmitted() {
        PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);

        Signer read = signer(packageId);
        read.getAttachmentRequirement(REQUIRED).setStatus(RequirementStatus.SUBMITTED);
        expectError(() -> eslClient.getPackageService().updateSigner(packageId, read), "error.validation.cannotChangeAttachmentStatus");
    }

    // Lean flow (UPLOAD_BEFORE_SIGNING)

    @Test
    public void leanFlowSigningWaitsForTheRequiredUpload() {
        PackageId packageId = send(AttachmentFlow.UPLOAD_BEFORE_SIGNING, REQUIRED);

        expectError(() -> eslClient.signDocuments(packageId, SIGNER_ID), "error.validation.signing.attachmentsIncomplete");

        upload(packageId, REQUIRED);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));

        eslClient.signDocuments(packageId, SIGNER_ID);
    }

    @Test
    public void leanFlowRejectedAttachmentBlocksSigningUntilReuploaded() {
        PackageId packageId = send(AttachmentFlow.UPLOAD_BEFORE_SIGNING, REQUIRED);
        upload(packageId, REQUIRED);

        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, signer(packageId), REQUIRED, "Expired");
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.REJECTED));
        expectError(() -> eslClient.signDocuments(packageId, SIGNER_ID), "error.validation.signing.attachmentsIncomplete");

        upload(packageId, REQUIRED);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));

        eslClient.signDocuments(packageId, SIGNER_ID);
    }

    @Test
    public void leanFlowFinishChangesNoStatus() {
        PackageId packageId = createAndSend(newPackage(AttachmentFlow.UPLOAD_BEFORE_SIGNING,
                new String[]{REQUIRED}, new String[]{OPTIONAL}));
        upload(packageId, REQUIRED);

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);

        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));
        assertThat(status(packageId, OPTIONAL), is(RequirementStatus.INCOMPLETE));
    }

    // Upload after signing (default)

    @Test
    public void uploadAfterSigningKeepsTodaysBehaviour() {
        PackageId packageId = send(AttachmentFlow.UPLOAD_AFTER_SIGNING, REQUIRED);

        upload(packageId, REQUIRED);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        assertThat(status(packageId, REQUIRED), is(RequirementStatus.COMPLETE));
    }

    @Test
    public void aPackageWithoutTaskOrderGetsUploadAfterSigning() {
        PackageId packageId = send(null, REQUIRED);
        assertThat(eslClient.getPackage(packageId).getSettings().getAttachmentFlow(), is(AttachmentFlow.UPLOAD_AFTER_SIGNING));
    }

    // Template

    @Test
    public void aPackageFromATemplateTakesTheTemplateTaskOrder() {
        PackageId templateId = eslClient.getTemplateService().createTemplate(
                newPackage(AttachmentFlow.UPLOAD_BEFORE_SIGNING, new String[]{REQUIRED}, new String[0]));
        created.add(templateId);
        assertThat(eslClient.getPackage(templateId).getSettings().getAttachmentFlow(), is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));

        PackageId packageId = eslClient.createPackageFromTemplate(templateId,
                PackageBuilder.newPackageNamed("FlexibleAttachmentFlowScenariosTest from template").build());
        created.add(packageId);

        assertThat(eslClient.getPackage(packageId).getSettings().getAttachmentFlow(), is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
    }

    // Account default

    @Test
    public void aNewPackageTakesTheAccountDefault() {
        AccountPackageSettings settings = AccountPackageSettingsBuilder.newAccountPackageSettings()
                .withAttachmentFlow(AttachmentFlow.UPLOAD_BEFORE_SIGNING)
                .build();
        eslClient.getAccountConfigService().saveAccountPackageSettings(settings);
        try {
            assertThat(eslClient.getAccountConfigService().getAccountPackageSettings().getAttachmentFlow(), is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));

            PackageId packageId = send(null, REQUIRED);
            assertThat(eslClient.getPackage(packageId).getSettings().getAttachmentFlow(), is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
        } finally {
            eslClient.getAccountConfigService().saveAccountPackageSettings(AccountPackageSettingsBuilder.newAccountPackageSettings()
                    .withAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING)
                    .build());
        }
    }

    // eSigning only

    @Test
    public void anInPersonPackageFallsBackToUploadAfterSigningWhenSent() {
        DocumentPackage documentPackage = newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, new String[]{REQUIRED}, new String[0]);
        documentPackage.getSettings().setEnableInPerson(true);

        PackageId packageId = createAndSend(documentPackage);

        assertThat(eslClient.getPackage(packageId).getSettings().getAttachmentFlow(), is(AttachmentFlow.UPLOAD_AFTER_SIGNING));
    }

    // Callback events

    // Registers the callback URL of FAF_CALLBACK_URL for the five events, then runs a review flow that fires each of
    // them: the callback server receives ATTACHMENTS_SUBMITTED, ATTACHMENTS_REVIEW_REQUIRED, ATTACHMENT_REJECTED,
    // ATTACHMENT_ACCEPTED and ATTACHMENTS_RELEASED. Skipped when FAF_CALLBACK_URL is not set. Where the notification
    // service handles callbacks, the account needs the release flags saveCallbackConfigToNotificationService and
    // newNotificationService off.
    @Test
    public void theFlexibleAttachmentFlowEventsCanBeRegisteredAndFire() {
        String url = System.getenv("FAF_CALLBACK_URL");
        Assume.assumeTrue("FAF_CALLBACK_URL is not set", url != null && !url.isEmpty());
        EventNotificationConfig original = eslClient.getEventNotificationService().getEventNotificationConfig();
        try {
            eslClient.getEventNotificationService().register(EventNotificationConfigBuilder.newEventNotificationConfig(url)
                    .forEvent(NotificationEvent.ATTACHMENTS_SUBMITTED)
                    .forEvent(NotificationEvent.ATTACHMENTS_REVIEW_REQUIRED)
                    .forEvent(NotificationEvent.ATTACHMENT_ACCEPTED)
                    .forEvent(NotificationEvent.ATTACHMENT_REJECTED)
                    .forEvent(NotificationEvent.ATTACHMENTS_RELEASED));

            assertThat(eslClient.getEventNotificationService().getEventNotificationConfig().getEvents().containsAll(java.util.Arrays.asList(
                    NotificationEvent.ATTACHMENTS_SUBMITTED, NotificationEvent.ATTACHMENTS_REVIEW_REQUIRED,
                    NotificationEvent.ATTACHMENT_ACCEPTED, NotificationEvent.ATTACHMENT_REJECTED,
                    NotificationEvent.ATTACHMENTS_RELEASED)), is(true));

            PackageId packageId = send(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, REQUIRED);
            upload(packageId, REQUIRED);
            eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
            eslClient.getAttachmentRequirementService().rejectAttachment(packageId, signer(packageId), REQUIRED, "Blurry");
            upload(packageId, REQUIRED);
            eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
            eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signer(packageId), REQUIRED);
            System.out.println("Flexible Attachment Flow events fired for package " + packageId.getId() + " to " + url);
        } finally {
            if (original != null && original.getUrl() != null) {
                eslClient.getEventNotificationService().register(original);
            } else {
                eslClient.getEventNotificationService().register(EventNotificationConfigBuilder.newEventNotificationConfig(""));
            }
        }
    }

    // Send checks

    @Test
    public void reviewFlowWithoutRequiredAttachmentCannotBeSent() {
        DocumentPackage documentPackage = newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, new String[0], new String[]{OPTIONAL});
        expectError(() -> createAndSend(documentPackage), "error.validation.attachmentFlow.noRequiredAttachmentRequest");
    }

    @Test
    public void leanFlowWithoutAttachmentCannotBeSent() {
        DocumentPackage documentPackage = newPackage(AttachmentFlow.UPLOAD_BEFORE_SIGNING, new String[0], new String[0]);
        expectError(() -> createAndSend(documentPackage), "error.validation.attachmentFlow.noAttachmentRequest");
    }

    // Helpers

    private PackageId send(AttachmentFlow attachmentFlow, String... requiredAttachments) {
        return createAndSend(newPackage(attachmentFlow, requiredAttachments, new String[0]));
    }

    private DocumentPackage newPackage(AttachmentFlow attachmentFlow, String[] requiredAttachments, String[] optionalAttachments) {
        SignerBuilder signerBuilder = SignerBuilder.newSignerWithEmail(signerEmail)
                .withFirstName("Alex")
                .withLastName("Signer")
                .withCustomId(SIGNER_ID);
        for (String name : requiredAttachments) {
            signerBuilder.withAttachmentRequirement(newAttachmentRequirementWithName(name)
                    .withDescription("Upload " + name)
                    .isRequiredAttachment()
                    .build());
        }
        for (String name : optionalAttachments) {
            signerBuilder.withAttachmentRequirement(newAttachmentRequirementWithName(name)
                    .withDescription("Upload " + name)
                    .build());
        }

        DocumentPackageSettingsBuilder settings = DocumentPackageSettingsBuilder.newDocumentPackageSettings();
        if (attachmentFlow != null) {
            settings.withAttachmentFlow(attachmentFlow);
        }

        return PackageBuilder.newPackageNamed("FlexibleAttachmentFlowScenariosTest " + new SimpleDateFormat("HH:mm:ss").format(new Date()))
                .withSettings(settings)
                .withSigner(signerBuilder)
                .withDocument(DocumentBuilder.newDocumentWithName("document")
                        .fromStream(getClass().getClassLoader().getResourceAsStream("document.pdf"), DocumentType.PDF)
                        .withSignature(SignatureBuilder.signatureFor(signerEmail)))
                .build();
    }

    private DocumentPackage twoSignerPackage(AttachmentFlow attachmentFlow) {
        return twoSignerPackage(attachmentFlow, true, true);
    }

    // The second signer has SECOND_REQUIRED, required or optional, and a signature when secondSigns is true.
    private DocumentPackage twoSignerPackage(AttachmentFlow attachmentFlow, boolean secondSigns, boolean secondRequired) {
        com.silanis.esl.sdk.builder.DocumentBuilder document = DocumentBuilder.newDocumentWithName("document")
                .fromStream(getClass().getClassLoader().getResourceAsStream("document.pdf"), DocumentType.PDF)
                .withSignature(SignatureBuilder.signatureFor(signerEmail));
        if (secondSigns) {
            document.withSignature(SignatureBuilder.signatureFor(secondSignerEmail).onPage(0).atPosition(100, 300));
        }
        com.silanis.esl.sdk.builder.AttachmentRequirementBuilder second = newAttachmentRequirementWithName(SECOND_REQUIRED)
                .withDescription("Upload " + SECOND_REQUIRED);
        if (secondRequired) {
            second.isRequiredAttachment();
        }
        return PackageBuilder.newPackageNamed("FlexibleAttachmentFlowScenariosTest " + new SimpleDateFormat("HH:mm:ss").format(new Date()))
                .withSettings(DocumentPackageSettingsBuilder.newDocumentPackageSettings().withAttachmentFlow(attachmentFlow))
                .withSigner(SignerBuilder.newSignerWithEmail(signerEmail).withFirstName("Alex").withLastName("Signer")
                        .withCustomId(SIGNER_ID)
                        .withAttachmentRequirement(newAttachmentRequirementWithName(REQUIRED).withDescription("Upload " + REQUIRED)
                                .isRequiredAttachment().build()))
                .withSigner(SignerBuilder.newSignerWithEmail(secondSignerEmail).withFirstName("Sam").withLastName("Signer")
                        .withCustomId(SECOND_SIGNER_ID)
                        .withAttachmentRequirement(second.build()))
                .withDocument(document)
                .build();
    }

    private PackageId createAndSend(DocumentPackage documentPackage) {
        PackageId packageId = eslClient.createAndSendPackage(documentPackage);
        created.add(packageId);
        return packageId;
    }

    private PackageId createDraft(DocumentPackage documentPackage) {
        PackageId packageId = eslClient.createPackage(documentPackage);
        created.add(packageId);
        return packageId;
    }

    private void uploadAs(PackageId packageId, String email, String signerId, String attachmentName) {
        String attachmentId = eslClient.getPackage(packageId).getSigner(email).getAttachmentRequirement(attachmentName).getId();
        eslClient.uploadAttachment(packageId, attachmentId, FILE_NAME, fileContent, signerId);
    }

    private void upload(PackageId packageId, String attachmentName) {
        String attachmentId = signer(packageId).getAttachmentRequirement(attachmentName).getId();
        eslClient.uploadAttachment(packageId, attachmentId, FILE_NAME, fileContent, SIGNER_ID);
    }

    private Signer signer(PackageId packageId) {
        return eslClient.getPackage(packageId).getSigner(signerEmail);
    }

    private RequirementStatus status(PackageId packageId, String attachmentName) {
        return signer(packageId).getAttachmentRequirement(attachmentName).getStatus();
    }

    // Some SDK calls (updateSigner) wrap the server error in an EslException whose cause holds it.
    private static void expectError(Runnable call, String messageKey) {
        try {
            call.run();
        } catch (EslServerException e) {
            assertThat(e.getServerError().getMessageKey(), is(messageKey));
            return;
        } catch (EslException e) {
            if (e.getCause() instanceof RequestException) {
                assertThat(((RequestException) e.getCause()).getServerError().getMessageKey(), is(messageKey));
                return;
            }
            throw e;
        }
        fail("Expected " + messageKey);
    }
}
