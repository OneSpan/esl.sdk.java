package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.DocumentType;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.Signer;
import com.silanis.esl.sdk.builder.DocumentBuilder;
import com.silanis.esl.sdk.builder.DocumentPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.SignatureBuilder;
import com.silanis.esl.sdk.builder.SignerBuilder;
import com.silanis.esl.sdk.builder.internal.StreamDocumentSource;
import com.silanis.esl.sdk.EventNotificationConfig;
import com.silanis.esl.sdk.NotificationEvent;
import com.silanis.esl.sdk.builder.EventNotificationConfigBuilder;

import java.util.Collection;

import static com.silanis.esl.sdk.builder.AttachmentRequirementBuilder.newAttachmentRequirementWithName;
import static com.silanis.esl.sdk.builder.PackageBuilder.newPackageNamed;

/**
 * Registers a callback for the five Flexible Attachment Flow events, then runs a review flow that fires them:
 * ATTACHMENTS_SUBMITTED and ATTACHMENTS_REVIEW_REQUIRED when the signer finishes their uploads, ATTACHMENT_REJECTED and
 * ATTACHMENT_ACCEPTED on the sender's decisions, and ATTACHMENTS_RELEASED when signing opens. The callback URL comes
 * from the environment variable FAF_CALLBACK_URL. The example puts back the account's callback at the end. The account needs the
 * Flexible Attachment Flow on.
 */
public class FlexibleAttachmentFlowCallbackExample extends SDKSample {

    public static final String SIGNER_ID = "signerId";
    public static final String ATTACHMENT_NAME = "Driver's license";
    public static final String ATTACHMENT_FILE_NAME = "Driver's license.pdf";

    public final String callbackUrl = System.getenv("FAF_CALLBACK_URL");
    public Collection<NotificationEvent> registeredEvents;

    public static void main(String... args) {
        new FlexibleAttachmentFlowCallbackExample().run();
    }

    @Override
    public void execute() {
        EventNotificationConfig original = eslClient.getEventNotificationService().getEventNotificationConfig();
        eslClient.getEventNotificationService().register(EventNotificationConfigBuilder.newEventNotificationConfig(callbackUrl)
                .forEvent(NotificationEvent.ATTACHMENTS_SUBMITTED)
                .forEvent(NotificationEvent.ATTACHMENTS_REVIEW_REQUIRED)
                .forEvent(NotificationEvent.ATTACHMENT_ACCEPTED)
                .forEvent(NotificationEvent.ATTACHMENT_REJECTED)
                .forEvent(NotificationEvent.ATTACHMENTS_RELEASED));
        try {
            registeredEvents = eslClient.getEventNotificationService().getEventNotificationConfig().getEvents();

            Signer signer = SignerBuilder.newSignerWithEmail(email1)
                    .withFirstName("John")
                    .withLastName("Smith")
                    .withCustomId(SIGNER_ID)
                    .withAttachmentRequirement(newAttachmentRequirementWithName(ATTACHMENT_NAME)
                            .withDescription("Please upload a scanned copy of your driver's license.")
                            .isRequiredAttachment()
                            .build())
                    .build();
            DocumentPackage documentPackage = newPackageNamed(getPackageName())
                    .withSettings(DocumentPackageSettingsBuilder.newDocumentPackageSettings()
                            .withAttachmentFlow(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING))
                    .withSigner(signer)
                    .withDocument(DocumentBuilder.newDocumentWithName("test document")
                            .fromStream(documentInputStream1, DocumentType.PDF)
                            .withSignature(SignatureBuilder.signatureFor(email1)))
                    .build();

            packageId = eslClient.createAndSendPackage(documentPackage);
            String attachmentId = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getId();
            byte[] file = new StreamDocumentSource(getClass().getClassLoader().getResourceAsStream("document.pdf")).content();

            eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, file, SIGNER_ID);
            eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
            eslClient.getAttachmentRequirementService().rejectAttachment(packageId, eslClient.getPackage(packageId).getSigner(email1),
                    ATTACHMENT_NAME, "The picture is blurry.");
            eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, file, SIGNER_ID);
            eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
            eslClient.getAttachmentRequirementService().acceptAttachment(packageId, eslClient.getPackage(packageId).getSigner(email1), ATTACHMENT_NAME);
        } finally {
            if (original != null && original.getUrl() != null) {
                eslClient.getEventNotificationService().register(original);
            } else {
                eslClient.getEventNotificationService().register(EventNotificationConfigBuilder.newEventNotificationConfig(""));
            }
        }
    }
}
