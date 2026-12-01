package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.DocumentType;
import com.silanis.esl.sdk.builder.AccountPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.DocumentBuilder;
import com.silanis.esl.sdk.builder.SignatureBuilder;
import com.silanis.esl.sdk.builder.SignerBuilder;

import static com.silanis.esl.sdk.builder.AttachmentRequirementBuilder.newAttachmentRequirementWithName;
import static com.silanis.esl.sdk.builder.PackageBuilder.newPackageNamed;

/**
 * The account default Task Order: a new package that sets none takes it. The example sets the default back to
 * UPLOAD_AFTER_SIGNING at the end. The account needs the Flexible Attachment Flow on.
 */
public class FlexibleAttachmentFlowAccountDefaultExample extends SDKSample {

    public AttachmentFlow accountDefault, retrievedAttachmentFlow;

    public static void main(String... args) {
        new FlexibleAttachmentFlowAccountDefaultExample().run();
    }

    @Override
    public void execute() {
        eslClient.getAccountConfigService().saveAccountPackageSettings(AccountPackageSettingsBuilder.newAccountPackageSettings()
                .withAttachmentFlow(AttachmentFlow.UPLOAD_BEFORE_SIGNING)
                .build());
        try {
            accountDefault = eslClient.getAccountConfigService().getAccountPackageSettings().getAttachmentFlow();

            // The package does not set a Task Order.
            DocumentPackage documentPackage = newPackageNamed(getPackageName())
                    .withSigner(SignerBuilder.newSignerWithEmail(email1)
                            .withFirstName("John")
                            .withLastName("Smith")
                            .withAttachmentRequirement(newAttachmentRequirementWithName("Driver's license")
                                    .withDescription("Please upload a scanned copy of your driver's license.")
                                    .isRequiredAttachment()
                                    .build()))
                    .withDocument(DocumentBuilder.newDocumentWithName("test document")
                            .fromStream(documentInputStream1, DocumentType.PDF)
                            .withSignature(SignatureBuilder.signatureFor(email1)))
                    .build();
            packageId = eslClient.createPackage(documentPackage);
            retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();
        } finally {
            eslClient.getAccountConfigService().saveAccountPackageSettings(AccountPackageSettingsBuilder.newAccountPackageSettings()
                    .withAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING)
                    .build());
        }
    }
}
