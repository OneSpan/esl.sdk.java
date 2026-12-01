package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;

/**
 * With APPROVAL_REQUIRED_BEFORE_SIGNING, finishing the uploads submits the required attachments for review and
 * completes the optional ones, with or without a file: the sender does not review them.
 */
public class FlexibleAttachmentFlowOptionalAttachmentExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";
    public static final String REFERENCE_LETTER = "Reference letter";

    public RequirementStatus requiredAfterFinish, optionalAfterFinish;

    public static void main(String... args) {
        new FlexibleAttachmentFlowOptionalAttachmentExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT), optionalAttachment(REFERENCE_LETTER))));
        upload(packageId, email1, SIGNER_ID, PASSPORT);

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        requiredAfterFinish = status(packageId, email1, PASSPORT);
        optionalAfterFinish = status(packageId, email1, REFERENCE_LETTER);
    }
}
