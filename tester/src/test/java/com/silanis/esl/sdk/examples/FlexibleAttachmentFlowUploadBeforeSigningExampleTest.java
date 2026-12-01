package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowUploadBeforeSigningExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowUploadBeforeSigningExample example = new FlexibleAttachmentFlowUploadBeforeSigningExample();
        example.run();

        assertThat(example.retrievedAttachmentFlow, is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
        assertThat(example.errorSignBeforeUpload, is("error.validation.signing.attachmentsIncomplete"));
        assertThat(example.requiredAfterUpload, is(RequirementStatus.COMPLETE));
        assertThat(example.requiredAfterFinish, is(RequirementStatus.COMPLETE));
        assertThat(example.optionalAfterFinish, is(RequirementStatus.INCOMPLETE));
        assertThat(example.requiredAfterReject, is(RequirementStatus.REJECTED));
        assertThat(example.errorSignAfterReject, is("error.validation.signing.attachmentsIncomplete"));
        assertThat(example.requiredAfterSenderAccept, is(RequirementStatus.COMPLETE));
        assertThat(example.requiredAfterNewUpload, is(RequirementStatus.COMPLETE));
        assertThat(example.errorSignAfterNewUpload, nullValue());
    }
}
