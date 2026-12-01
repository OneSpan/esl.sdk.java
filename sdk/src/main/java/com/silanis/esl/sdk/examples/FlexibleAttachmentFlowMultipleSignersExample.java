package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;

/**
 * With APPROVAL_REQUIRED_BEFORE_SIGNING, signing opens for everyone only when the sender has accepted every required
 * attachment of the package.
 */
public class FlexibleAttachmentFlowMultipleSignersExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER1_ID = "signer1Id";
    public static final String SIGNER2_ID = "signer2Id";
    public static final String PASSPORT = "Passport";
    public static final String BANK_STATEMENT = "Bank statement";

    public String errorSignAfterFirstAcceptance, errorSigner1SignAfterRelease, errorSigner2SignAfterRelease;

    public static void main(String... args) {
        new FlexibleAttachmentFlowMultipleSignersExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER1_ID, requiredAttachment(PASSPORT)),
                signer(email2, SIGNER2_ID, requiredAttachment(BANK_STATEMENT))));
        upload(packageId, email1, SIGNER1_ID, PASSPORT);
        upload(packageId, email2, SIGNER2_ID, BANK_STATEMENT);
        eslClient.finishAttachmentUploads(packageId, SIGNER1_ID);
        eslClient.finishAttachmentUploads(packageId, SIGNER2_ID);

        // Accepting the first signer's attachment does not open signing: the second one is still waiting.
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PASSPORT);
        errorSignAfterFirstAcceptance = errorOf(() -> eslClient.signDocuments(packageId, SIGNER1_ID));

        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email2), BANK_STATEMENT);
        errorSigner1SignAfterRelease = errorOf(() -> eslClient.signDocuments(packageId, SIGNER1_ID));
        errorSigner2SignAfterRelease = errorOf(() -> eslClient.signDocuments(packageId, SIGNER2_ID));
    }
}
