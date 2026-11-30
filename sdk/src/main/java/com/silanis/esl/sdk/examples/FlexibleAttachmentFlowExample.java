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

import java.io.InputStream;

import static com.silanis.esl.sdk.builder.AttachmentRequirementBuilder.newAttachmentRequirementWithName;
import static com.silanis.esl.sdk.builder.PackageBuilder.newPackageNamed;

/**
 * The Flexible Attachment Flow with the Task Order APPROVAL_REQUIRED_BEFORE_SIGNING: the signer uploads and submits
 * their attachment, and the sender accepts it before the signer can sign. The account needs the Flexible Attachment
 * Flow on.
 */
public class FlexibleAttachmentFlowExample extends SDKSample {

    public static final String SIGNER_ID = "signerId";
    public static final String ATTACHMENT_NAME = "Driver's license";
    public static final String ATTACHMENT_FILE_NAME = "Driver's license.pdf";

    public AttachmentFlow retrievedAttachmentFlow;
    public RequirementStatus statusAfterUpload;
    public RequirementStatus statusAfterFinish;
    public RequirementStatus statusAfterAccept;
    public Integer versionAfterFinish;

    private final InputStream attachmentInputStream;

    public static void main(String... args) {
        new FlexibleAttachmentFlowExample().run();
    }

    public FlexibleAttachmentFlowExample() {
        this.attachmentInputStream = this.getClass().getClassLoader().getResourceAsStream("document-for-anchor-extraction.pdf");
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
                        .withAttachmentFlow(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING))
                .withSigner(signer)
                .withDocument(DocumentBuilder.newDocumentWithName("test document")
                        .fromStream(documentInputStream1, DocumentType.PDF)
                        .withSignature(SignatureBuilder.signatureFor(email1)))
                .build();

        packageId = eslClient.createAndSendPackage(documentPackage);
        retrievedPackage = eslClient.getPackage(packageId);
        retrievedAttachmentFlow = retrievedPackage.getSettings().getAttachmentFlow();

        String attachmentId = retrievedPackage.getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getId();

        // The signer uploads the file: the requirement stays INCOMPLETE.
        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME,
                new StreamDocumentSource(attachmentInputStream).content(), SIGNER_ID);
        statusAfterUpload = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();

        // The signer finishes their uploads: the required requirement becomes SUBMITTED.
        eslClient.finishAttachmentUploads(packageId, SIGNER_ID);
        Signer signerAfterFinish = eslClient.getPackage(packageId).getSigner(email1);
        statusAfterFinish = signerAfterFinish.getAttachmentRequirement(ATTACHMENT_NAME).getStatus();
        versionAfterFinish = signerAfterFinish.getAttachmentRequirement(ATTACHMENT_NAME).getVersion();

        // The sender accepts it, with the signer as read, so its version goes back to the server.
        // The last required requirement accepted opens signing.
        eslClient.getAttachmentRequirementService().acceptAttachment(packageId, signerAfterFinish, ATTACHMENT_NAME);
        statusAfterAccept = eslClient.getPackage(packageId).getSigner(email1).getAttachmentRequirement(ATTACHMENT_NAME).getStatus();
    }
}
