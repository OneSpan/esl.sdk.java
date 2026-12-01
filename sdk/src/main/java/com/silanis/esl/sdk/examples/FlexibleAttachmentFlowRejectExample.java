package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;

/**
 * With APPROVAL_REQUIRED_BEFORE_SIGNING, the sender rejects an attachment with a reason; the signer uploads a new
 * file and submits it again, and the sender accepts it. The accepted attachment stays locked.
 */
public class FlexibleAttachmentFlowRejectExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";
    public static final String PROOF_OF_ADDRESS = "Proof of address";
    public static final String REASON = "Older than 3 months";

    public RequirementStatus passportAfterReview, proofAfterReview, proofAfterNewUpload, proofAfterSecondFinish, proofAfterAccept;
    public String rejectReason, errorFinishBeforeNewFile, errorUploadToAccepted, errorDeleteFromAccepted, errorDeleteFromRejected,
            errorSignBeforeRelease, errorSignAfterRelease;

    public static void main(String... args) {
        new FlexibleAttachmentFlowRejectExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT), requiredAttachment(PROOF_OF_ADDRESS))));
        upload(packageId, email1, SIGNER_ID, PASSPORT);
        upload(packageId, email1, SIGNER_ID, PROOF_OF_ADDRESS);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);

        // The sender accepts one attachment and rejects the other, with the reason the signer sees.
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PASSPORT);
        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, readSigner(packageId, email1), PROOF_OF_ADDRESS, REASON);
        passportAfterReview = status(packageId, email1, PASSPORT);
        proofAfterReview = status(packageId, email1, PROOF_OF_ADDRESS);
        rejectReason = readSigner(packageId, email1).getAttachmentRequirement(PROOF_OF_ADDRESS).getSenderComment();

        // The signer cannot submit again before uploading a new file, and cannot change the accepted attachment.
        errorFinishBeforeNewFile = errorOf(() -> eslClient.finishAttachmentUploads(packageId, SIGNER_ID));
        errorUploadToAccepted = errorOf(() -> upload(packageId, email1, SIGNER_ID, PASSPORT));
        errorDeleteFromAccepted = errorOf(() -> deleteFirstFile(PASSPORT));
        // The signer can remove the file of the rejected attachment.
        errorDeleteFromRejected = errorOf(() -> deleteFirstFile(PROOF_OF_ADDRESS));

        upload(packageId, email1, SIGNER_ID, PROOF_OF_ADDRESS);
        proofAfterNewUpload = status(packageId, email1, PROOF_OF_ADDRESS);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        proofAfterSecondFinish = status(packageId, email1, PROOF_OF_ADDRESS);
        errorSignBeforeRelease = errorOf(() -> eslClient.signDocuments(packageId, SIGNER_ID));

        // Accepting the last required attachment opens signing.
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PROOF_OF_ADDRESS);
        proofAfterAccept = status(packageId, email1, PROOF_OF_ADDRESS);
        errorSignAfterRelease = errorOf(() -> eslClient.signDocuments(packageId, SIGNER_ID));
    }

    private void deleteFirstFile(String attachmentName) {
        com.silanis.esl.sdk.AttachmentRequirement attachment = readSigner(packageId, email1).getAttachmentRequirement(attachmentName);
        eslClient.deleteAttachmentFile(packageId, attachment.getId(), attachment.getFiles().get(0).getId(), SIGNER_ID);
    }
}
