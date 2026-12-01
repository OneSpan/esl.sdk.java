package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.builder.PackageBuilder;

/**
 * A package created from a template takes the Task Order of the template.
 */
public class FlexibleAttachmentFlowTemplateExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

    public PackageId templateId;
    public AttachmentFlow templateAttachmentFlow, retrievedAttachmentFlow;

    public static void main(String... args) {
        new FlexibleAttachmentFlowTemplateExample().run();
    }

    @Override
    public void execute() {
        templateId = eslClient.getTemplateService().createTemplate(newPackage(AttachmentFlow.UPLOAD_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
        templateAttachmentFlow = eslClient.getPackage(templateId).getSettings().getAttachmentFlow();

        packageId = eslClient.createPackageFromTemplate(templateId, PackageBuilder.newPackageNamed(getPackageName()).build());
        retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();
    }
}
