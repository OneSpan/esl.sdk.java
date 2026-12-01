package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.builder.AccountPackageSettingsBuilder;

/**
 * The account default Task Order: a new package that sets none takes it. The example sets the default back to
 * UPLOAD_AFTER_SIGNING at the end.
 */
public class FlexibleAttachmentFlowAccountDefaultExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";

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
            packageId = eslClient.createAndSendPackage(newPackage(null, signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
            retrievedAttachmentFlow = eslClient.getPackage(packageId).getSettings().getAttachmentFlow();
        } finally {
            eslClient.getAccountConfigService().saveAccountPackageSettings(AccountPackageSettingsBuilder.newAccountPackageSettings()
                    .withAttachmentFlow(AttachmentFlow.UPLOAD_AFTER_SIGNING)
                    .build());
        }
    }
}
