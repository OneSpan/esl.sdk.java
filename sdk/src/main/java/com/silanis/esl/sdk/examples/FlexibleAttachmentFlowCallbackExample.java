package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.EventNotificationConfig;
import com.silanis.esl.sdk.NotificationEvent;
import com.silanis.esl.sdk.builder.EventNotificationConfigBuilder;

import java.util.Collection;

/**
 * Registers a callback for the five Flexible Attachment Flow events and runs a review flow that fires each of them:
 * ATTACHMENTS_SUBMITTED, ATTACHMENTS_REVIEW_REQUIRED, ATTACHMENT_REJECTED, ATTACHMENT_ACCEPTED and
 * ATTACHMENTS_RELEASED. The callback URL comes from the environment variable FAF_CALLBACK_URL. The example removes
 * the callback at the end.
 */
public class FlexibleAttachmentFlowCallbackExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

    public final String callbackUrl = System.getenv("FAF_CALLBACK_URL");
    public Collection<NotificationEvent> registeredEvents;

    public static void main(String... args) {
        new FlexibleAttachmentFlowCallbackExample().run();
    }

    @Override
    public void execute() {
        EventNotificationConfig original = eslClient.getEventNotificationService().getEventNotificationConfig();
        try {
            eslClient.getEventNotificationService().register(EventNotificationConfigBuilder.newEventNotificationConfig(callbackUrl)
                    .forEvent(NotificationEvent.ATTACHMENTS_SUBMITTED)
                    .forEvent(NotificationEvent.ATTACHMENTS_REVIEW_REQUIRED)
                    .forEvent(NotificationEvent.ATTACHMENT_ACCEPTED)
                    .forEvent(NotificationEvent.ATTACHMENT_REJECTED)
                    .forEvent(NotificationEvent.ATTACHMENTS_RELEASED));
            registeredEvents = eslClient.getEventNotificationService().getEventNotificationConfig().getEvents();

            packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                    signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
            upload(packageId, email1, SIGNER_ID, PASSPORT);
            eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
            eslClient.getAttachmentRequirementService().rejectAttachment(packageId, readSigner(packageId, email1), PASSPORT, "Blurry");
            upload(packageId, email1, SIGNER_ID, PASSPORT);
            eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
            eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PASSPORT);
        } finally {
            if (original != null && original.getUrl() != null) {
                eslClient.getEventNotificationService().register(original);
            } else {
                eslClient.getEventNotificationService().register(EventNotificationConfigBuilder.newEventNotificationConfig(""));
            }
        }
    }
}
