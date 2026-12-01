package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.Sender;
import com.silanis.esl.sdk.builder.AccountMemberBuilder;
import com.silanis.esl.sdk.builder.VirtualRoomBuilder;
import com.silanis.esl.sdk.internal.EslServerException;

import java.util.Date;

/**
 * The before-signing Task Orders apply to eSigning only: a Virtual Room package gets UPLOAD_AFTER_SIGNING when it is
 * sent. The Virtual Room host must be a recipient with an account, so the example invites a sender to host it and
 * deletes the sender at the end. An account with no free sender seat cannot invite one: hostInvited stays false.
 */
public class FlexibleAttachmentFlowVirtualRoomExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String HOST_ID = "hostId";
    public static final String PASSPORT = "Passport";

    public boolean hostInvited;
    public AttachmentFlow attachmentFlowBeforeSend, attachmentFlowAfterSend;

    public static void main(String... args) {
        new FlexibleAttachmentFlowVirtualRoomExample().run();
    }

    @Override
    public void execute() {
        String hostEmail = getRandomEmail();
        Sender host;
        try {
            host = eslClient.getAccountService().inviteUser(AccountMemberBuilder.newAccountMember(hostEmail)
                    .withFirstName("Virtual Room")
                    .withLastName("Host")
                    .withCompany("OneSpan")
                    .withTitle("Host")
                    .build());
        } catch (EslServerException e) {
            if ("error.payment.usersExceeded".equals(e.getServerError().getMessageKey())) {
                return;
            }
            throw e;
        }
        hostInvited = true;
        try {
            packageId = eslClient.createPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                    signer(email1, SIGNER_ID, requiredAttachment(PASSPORT)),
                    signer(hostEmail, HOST_ID)));
            eslClient.getVirtualRoomService().setVirtualRoom(packageId, VirtualRoomBuilder.newVirtualRoom()
                    .withHostUid(HOST_ID)
                    .withVideo(false)
                    .withVideoRecording(false)
                    .withStartDateTime(new Date(System.currentTimeMillis() + 3_600_000L))
                    .build());
            attachmentFlowBeforeSend = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();

            eslClient.sendPackage(packageId);
            attachmentFlowAfterSend = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();
        } finally {
            if (packageId != null) {
                eslClient.getPackageService().deletePackage(packageId);
            }
            eslClient.getAccountService().deleteSender(host.getId());
        }
    }
}
