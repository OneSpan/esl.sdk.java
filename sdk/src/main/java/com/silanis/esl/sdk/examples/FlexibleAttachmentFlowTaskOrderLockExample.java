package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.AuthenticationClient;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.PackageStatus;

/**
 * Once a signer has started, the Task Order can no longer change: an update gets 400 taskOrderLocked, and sending the
 * package keeps the stored Task Order. Finishing the uploads of a package that is no longer sent is refused.
 */
public class FlexibleAttachmentFlowTaskOrderLockExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

    public String errorFinishOnDraft, errorChangeTaskOrder;
    public AttachmentFlow attachmentFlowAfterChange, attachmentFlowAfterSend;

    public static void main(String... args) {
        new FlexibleAttachmentFlowTaskOrderLockExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
        upload(packageId, email1, SIGNER_ID, PASSPORT);
        // A signer session is opened while the package is sent.
        String signerSessionId = new AuthenticationClient(webpageUrl).getSessionIdForSignerAuthenticationToken(
                eslClient.getAuthenticationTokensService().createSignerAuthenticationToken(packageId.getId(), SIGNER_ID));

        eslClient.changePackageStatusToDraft(packageId);
        errorFinishOnDraft = errorOf(() -> eslClient.getAttachmentRequirementService().finishAttachmentUploads(packageId, signerSessionId));

        // An update that keeps the status.
        DocumentPackage update = eslClient.getPackage(packageId);
        update.setStatus(null);
        update.getSettings().setAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING);
        errorChangeTaskOrder = errorOf(() -> eslClient.updatePackage(packageId, update));
        attachmentFlowAfterChange = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();

        // A send with another Task Order keeps the stored one.
        DocumentPackage send = eslClient.getPackage(packageId);
        send.setStatus(PackageStatus.SENT);
        send.getSettings().setAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING);
        eslClient.updatePackage(packageId, send);
        attachmentFlowAfterSend = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();
    }
}
