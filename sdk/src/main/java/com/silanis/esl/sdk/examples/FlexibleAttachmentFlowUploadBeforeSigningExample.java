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
 * The Flexible Attachment Flow with the Task Order UPLOAD_BEFORE_SIGNING: the signer uploads their required
 * attachments and finishes their uploads before they can sign, with no sender review. The account needs the Flexible
 * Attachment Flow on.
 */
public class FlexibleAttachmentFlowUploadBeforeSigningExample extends SDKSample {

    public static final String SIGNER_ID = "signerId";
    public static final String ATTACHMENT_NAME = "Driver's license";
    public static final String ATTACHMENT_FILE_NAME = "Driver's license.pdf";

    public AttachmentFlow retrievedAttachmentFlow;
    public RequirementStatus statusAfterUpload, statusAfterFinish;

    public static void main(String... args) {
        new FlexibleAttachmentFlowUploadBeforeSigningExample().run();
    }

    @Override
    public void execute() {
        Signer signer = SignerBuilder.newSignerWithEmail(email1)
                .withFirstName("John")
                .withLastName("Smith")
                .withCustomId(SIGNER_ID)
                .withAttachmentRequirement(newAttachmentRequirementWithName(ATTACHMENT_NAME)
                        .withDescription("Please upload a scanned copy of your driver's license.")
                        .isRequiredAttachment()
                        .build())
                .build();

        DocumentPackage documentPackage = newPackageNamed(getPackageName())
                .withSettings(DocumentPackageSettingsBuilder.newDocumentPackageSettings()
                        .withAttachmentFlow(AttachmentFlow.UPLOAD_BEFORE_SIGNING))
                .withSigner(signer)
                .withDocument(DocumentBuilder.newDocumentWithName("test document")
                        .fromStream(documentInputStream1, DocumentType.PDF)
                        .withSignature(SignatureBuilder.signatureFor(email1)))
                .build();

        packageId = eslClient.createAndSendPackage(documentPackage);
        retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();

        // The signer uploads the required attachment: it stays INCOMPLETE until they finish their uploads.
        String attachmentId = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getId();
        byte[] file = new StreamDocumentSource(getClass().getClassLoader().getResourceAsStream("document.pdf")).content();
        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, file, SIGNER_ID);
        statusAfterUpload = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();

        // Finishing the uploads completes the attachment and opens signing.
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        statusAfterFinish = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();

        eslClient.signDocuments(packageId, SIGNER_ID);
    }
}
