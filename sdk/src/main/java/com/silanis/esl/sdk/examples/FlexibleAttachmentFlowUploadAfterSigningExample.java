package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;

/**
 * A package that sets no Task Order gets UPLOAD_AFTER_SIGNING: an upload completes the attachment, and finishing the
 * uploads changes nothing.
 */
public class FlexibleAttachmentFlowUploadAfterSigningExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

    public AttachmentFlow retrievedAttachmentFlow;
    public RequirementStatus afterUpload, afterFinish;

    public static void main(String... args) {
        new FlexibleAttachmentFlowUploadAfterSigningExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(null, signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
        retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();

        upload(packageId, email1, SIGNER_ID, PASSPORT);
        afterUpload = status(packageId, email1, PASSPORT);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        afterFinish = status(packageId, email1, PASSPORT);
    }
}
