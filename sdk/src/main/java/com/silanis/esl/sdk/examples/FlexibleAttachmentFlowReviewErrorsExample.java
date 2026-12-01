package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.AuthenticationClient;
import com.silanis.esl.sdk.Signer;

/**
 * The errors of the review flow (APPROVAL_REQUIRED_BEFORE_SIGNING): finishing without a file, the sender setting
 * SUBMITTED, a decision on an attachment that changed since it was read (send back the version you read), and a
 * rejection once signing is open. Finishing the uploads in a session that is not a signer's changes nothing.
 */
public class FlexibleAttachmentFlowReviewErrorsExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

    public String errorFinishWithoutFile, errorFinishBySender, errorSenderSetsSubmitted, errorOutdatedDecision, errorRejectAfterRelease;
    public RequirementStatus afterFinishBySender, afterOutdatedDecision, afterRejectAfterRelease;

    public static void main(String... args) {
        new FlexibleAttachmentFlowReviewErrorsExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
        errorFinishWithoutFile = errorOf(() -> eslClient.finishAttachmentUploads(packageId, SIGNER_ID));

        upload(packageId, email1, SIGNER_ID, PASSPORT);
        // The sender's session has no attachment to submit: the call succeeds and changes nothing.
        String senderSessionId = new AuthenticationClient(webpageUrl).getSessionIdForSenderAuthenticationToken(
                eslClient.getAuthenticationTokensService().createSenderAuthenticationToken(packageId.getId()));
        errorFinishBySender = errorOf(() -> eslClient.getAttachmentRequirementService().finishAttachmentUploads(packageId, senderSessionId));
        afterFinishBySender = status(packageId, email1, PASSPORT);
        // Only the signer submits, by finishing their uploads.
        Signer submitting = readSigner(packageId, email1);
        submitting.getAttachmentRequirement(PASSPORT).setStatus(RequirementStatus.SUBMITTED);
        errorSenderSetsSubmitted = errorOf(() -> eslClient.getPackageService().updateSigner(packageId, submitting));

        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        // A decision made on an attachment read before another change gets 409 outdatedDecision.
        Signer readBeforeRejection = readSigner(packageId, email1);
        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, readSigner(packageId, email1), PASSPORT, "Blurry");
        errorOutdatedDecision = errorOf(() -> eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readBeforeRejection, PASSPORT));
        afterOutdatedDecision = status(packageId, email1, PASSPORT);

        upload(packageId, email1, SIGNER_ID, PASSPORT);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, readSigner(packageId, email1), PASSPORT);
        // Signing is open: a required attachment can no longer be rejected.
        errorRejectAfterRelease = errorOf(() -> eslClient.getAttachmentRequirementService().rejectAttachment(packageId, readSigner(packageId, email1), PASSPORT, "Too late"));
        afterRejectAfterRelease = status(packageId, email1, PASSPORT);
    }
}
