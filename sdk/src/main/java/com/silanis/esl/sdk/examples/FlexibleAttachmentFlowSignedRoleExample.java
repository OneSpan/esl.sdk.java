package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.Signer;

/**
 * A required attachment cannot be added to a signer who has already signed: moving the package back to DRAFT and
 * making their attachment required gets 400 roleAlreadySigned.
 */
public class FlexibleAttachmentFlowSignedRoleExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER1_ID = "signer1Id";
    public static final String SIGNER2_ID = "signer2Id";
    public static final String PASSPORT = "Passport";
    public static final String REFERENCE_LETTER = "Reference letter";

    public String errorRequireAttachmentOfSignedRole;

    public static void main(String... args) {
        new FlexibleAttachmentFlowSignedRoleExample().run();
    }

    @Override
    public void execute() {
        // The second signer has an optional attachment only, so accepting the first signer's attachment opens signing.
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER1_ID, requiredAttachment(PASSPORT)),
                signer(email2, SIGNER2_ID, optionalAttachment(REFERENCE_LETTER))));
        upload(packageId, email1, SIGNER1_ID, PASSPORT);
        eslClient.finishAttachmentUploads(packageId, SIGNER1_ID);
        eslClient.finishAttachmentUploads(packageId, SIGNER2_ID);
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PASSPORT);
        eslClient.signDocuments(packageId, SIGNER2_ID);
        eslClient.changePackageStatusToDraft(packageId);

        Signer signed = readSigner(packageId, email2);
        signed.getAttachmentRequirement(REFERENCE_LETTER).setRequired(true);
        errorRequireAttachmentOfSignedRole = errorOf(() -> eslClient.getPackageService().updateSigner(packageId, signed));
    }
}
