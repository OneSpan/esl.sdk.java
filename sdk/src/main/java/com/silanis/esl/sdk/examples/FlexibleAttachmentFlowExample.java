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
 * The Flexible Attachment Flow with the Task Order APPROVAL_REQUIRED_BEFORE_SIGNING: the signer uploads their
 * attachments and finishes their uploads, and the sender accepts the required attachment before the signer can sign.
 * The account needs the Flexible Attachment Flow on.
 */
public class FlexibleAttachmentFlowExample extends SDKSample {

    public static final String SIGNER_ID = "signerId";
    public static final String REQUIRED_ATTACHMENT = "Driver's license";
    public static final String OPTIONAL_ATTACHMENT = "Reference letter";
    public static final String ATTACHMENT_FILE_NAME = "Driver's license.pdf";

    public AttachmentFlow retrievedAttachmentFlow;
    public RequirementStatus statusAfterUpload, statusAfterFinish, optionalStatusAfterFinish, statusAfterAccept;
    public Integer versionAfterFinish;

    public static void main(String... args) {
        new FlexibleAttachmentFlowExample().run();
    }

    @Override
    public void execute() {
        Signer signer = SignerBuilder.newSignerWithEmail(email1)
                .withFirstName("John")
                .withLastName("Smith")
                .withCustomId(SIGNER_ID)
                .withAttachmentRequirement(newAttachmentRequirementWithName(REQUIRED_ATTACHMENT)
                        .withDescription("Please upload a scanned copy of your driver's license.")
                        .isRequiredAttachment()
                        .build())
                .withAttachmentRequirement(newAttachmentRequirementWithName(OPTIONAL_ATTACHMENT)
                        .withDescription("You can upload a reference letter.")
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
        retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();

        // The signer uploads the file: the requirement stays INCOMPLETE.
        String attachmentId = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(REQUIRED_ATTACHMENT).getId();
        byte[] file = new StreamDocumentSource(getClass().getClassLoader().getResourceAsStream("document.pdf")).content();
        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, file, SIGNER_ID);
        statusAfterUpload = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(REQUIRED_ATTACHMENT).getStatus();

        // The signer finishes their uploads: the required attachment becomes SUBMITTED for the sender's review, and
        // the optional one becomes COMPLETE, with or without a file.
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        Signer signerAfterFinish = eslClient.getPackage(packageId).getSigner(email1);
        statusAfterFinish = signerAfterFinish.getAttachmentRequirement(REQUIRED_ATTACHMENT).getStatus();
        optionalStatusAfterFinish = signerAfterFinish.getAttachmentRequirement(OPTIONAL_ATTACHMENT).getStatus();
        versionAfterFinish = signerAfterFinish.getAttachmentRequirement(REQUIRED_ATTACHMENT).getVersion();

        // The sender accepts it, with the signer as read, so its version goes back to the server.
        // Accepting the last required attachment opens signing.
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signerAfterFinish, REQUIRED_ATTACHMENT);
        statusAfterAccept = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(REQUIRED_ATTACHMENT).getStatus();

        eslClient.signDocuments(packageId, SIGNER_ID);
    }
}
