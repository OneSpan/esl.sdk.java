package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.DocumentPackage;

/**
 * The checks when a package with a before-signing Task Order is sent: it needs an attachment requirement, and with
 * APPROVAL_REQUIRED_BEFORE_SIGNING a required one. The before-signing Task Orders apply to eSigning only: an in-person
 * package gets UPLOAD_AFTER_SIGNING when it is sent.
 */
public class FlexibleAttachmentFlowSendChecksExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

    public String errorSendWithoutAttachment, errorSendReviewWithoutRequired;
    public AttachmentFlow inPersonAttachmentFlow;

    public static void main(String... args) {
        new FlexibleAttachmentFlowSendChecksExample().run();
    }

    @Override
    public void execute() {
        errorSendWithoutAttachment = errorOf(() -> eslClient.createAndSendPackage(newPackage(AttachmentFlow.UPLOAD_BEFORE_SIGNING,
                signer(email1, SIGNER_ID))));
        errorSendReviewWithoutRequired = errorOf(() -> eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, optionalAttachment(PASSPORT)))));

        DocumentPackage inPerson = newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING, signer(email1, SIGNER_ID, requiredAttachment(PASSPORT)));
        inPerson.getSettings().setEnableInPerson(true);
        packageId = eslClient.createAndSendPackage(inPerson);
        inPersonAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();
    }
}
