package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;

/**
 * With UPLOAD_BEFORE_SIGNING, the signer uploads their required attachments before they can sign. There is no sender
 * review: an upload completes the attachment. A rejected attachment blocks signing until the signer uploads a new
 * file. With this Task Order the sender can also set the status of an attachment, as with UPLOAD_AFTER_SIGNING.
 */
public class FlexibleAttachmentFlowUploadBeforeSigningExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";
    public static final String REFERENCE_LETTER = "Reference letter";

    public AttachmentFlow retrievedAttachmentFlow;
    public RequirementStatus requiredAfterUpload, requiredAfterFinish, optionalAfterFinish, requiredAfterReject, requiredAfterSenderAccept,
            requiredAfterNewUpload;
    public String errorSignBeforeUpload, errorSignAfterReject, errorSignAfterNewUpload;

    public static void main(String... args) {
        new FlexibleAttachmentFlowUploadBeforeSigningExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.UPLOAD_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT), optionalAttachment(REFERENCE_LETTER))));
        retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();

        errorSignBeforeUpload = errorOf(() -> eslClient.signDocuments(packageId, SIGNER_ID));

        upload(packageId, email1, SIGNER_ID, PASSPORT);
        requiredAfterUpload = status(packageId, email1, PASSPORT);

        // Finishing the uploads changes no status with this Task Order.
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        requiredAfterFinish = status(packageId, email1, PASSPORT);
        optionalAfterFinish = status(packageId, email1, REFERENCE_LETTER);

        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, readSigner(packageId, email1), PASSPORT, "Expired");
        requiredAfterReject = status(packageId, email1, PASSPORT);
        errorSignAfterReject = errorOf(() -> eslClient.signDocuments(packageId, SIGNER_ID));

        // The sender can accept the attachment again, then reject it.
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PASSPORT);
        requiredAfterSenderAccept = status(packageId, email1, PASSPORT);
        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, readSigner(packageId, email1), PASSPORT, "Expired");

        upload(packageId, email1, SIGNER_ID, PASSPORT);
        requiredAfterNewUpload = status(packageId, email1, PASSPORT);
        errorSignAfterNewUpload = errorOf(() -> eslClient.signDocuments(packageId, SIGNER_ID));
    }
}
