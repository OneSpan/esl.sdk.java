package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.DocumentType;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.Signer;
import com.silanis.esl.sdk.builder.DocumentBuilder;
import com.silanis.esl.sdk.builder.DocumentPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.SignatureBuilder;
import com.silanis.esl.sdk.builder.SignerBuilder;
import com.silanis.esl.sdk.builder.internal.StreamDocumentSource;

import static com.silanis.esl.sdk.builder.AttachmentRequirementBuilder.newAttachmentRequirementWithName;
import static com.silanis.esl.sdk.builder.PackageBuilder.newPackageNamed;

/**
 * The Flexible Attachment Flow with the Task Order APPROVAL_REQUIRED_BEFORE_SIGNING: the sender rejects an attachment
 * with a reason, the signer uploads a new file and finishes their uploads again, and the sender accepts it. The account
 * needs the Flexible Attachment Flow on.
 */
public class FlexibleAttachmentFlowRejectExample extends SDKSample {

    public static final String SIGNER_ID = "signerId";
    public static final String ATTACHMENT_NAME = "Proof of address";
    public static final String ATTACHMENT_FILE_NAME = "Proof of address.pdf";
    public static final String REJECTION_REASON = "The document is older than 3 months.";

    public RequirementStatus statusAfterReject, statusAfterNewUpload, statusAfterSecondFinish, statusAfterAccept;
    public String senderComment;

    public static void main(String... args) {
        new FlexibleAttachmentFlowRejectExample().run();
    }

    @Override
    public void execute() {
        Signer signer = SignerBuilder.newSignerWithEmail(email1)
                .withFirstName("John")
                .withLastName("Smith")
                .withCustomId(SIGNER_ID)
                .withAttachmentRequirement(newAttachmentRequirementWithName(ATTACHMENT_NAME)
                        .withDescription("Please upload a proof of address from the last 3 months.")
                        .isRequiredAttachment()
                        .build())
                .build();

        DocumentPackage documentPackage = newPackageNamed(getPackageName())
                .withSettings(DocumentPackageSettingsBuilder.newDocumentPackageSettings()
                        .withAttachmentFlow(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING))
                .withSigner(signer)
                .withDocument(DocumentBuilder.newDocumentWithName("test document")
                        .fromStream(documentInputStream1, DocumentType.PDF)
                        .withSignature(SignatureBuilder.signatureFor(email1)))
                .build();

        packageId = eslClient.createAndSendPackage(documentPackage);
        String attachmentId = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getId();
        byte[] file = new StreamDocumentSource(getClass().getClassLoader().getResourceAsStream("document.pdf")).content();

        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, file, SIGNER_ID);
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);

        // The sender rejects the attachment, with the reason the signer sees.
        eslClient.getAttachmentRequirementService().rejectAttachment(packageId, eslClient.getPackage(packageId).getSigner(email1),
                ATTACHMENT_NAME, REJECTION_REASON);
        Signer signerAfterReject = eslClient.getPackage(packageId).getSigner(email1);
        statusAfterReject = signerAfterReject.getAttachmentRequirement(ATTACHMENT_NAME).getStatus();
        senderComment = signerAfterReject.getAttachmentRequirement(ATTACHMENT_NAME).getSenderComment();

        // The signer uploads a new file, which sets the requirement back to INCOMPLETE, and finishes again.
        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, file, SIGNER_ID);
        statusAfterNewUpload = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        statusAfterSecondFinish = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();

        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, eslClient.getPackage(packageId).getSigner(email1), ATTACHMENT_NAME);
        statusAfterAccept = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();
    }
}
