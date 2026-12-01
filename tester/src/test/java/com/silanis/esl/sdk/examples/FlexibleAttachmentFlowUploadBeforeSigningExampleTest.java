package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowUploadBeforeSigningExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowUploadBeforeSigningExample example = new FlexibleAttachmentFlowUploadBeforeSigningExample();
        example.run();

        assertThat(example.retrievedAttachmentFlow, is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
        assertThat(example.statusAfterUpload, is(RequirementStatus.INCOMPLETE));
        assertThat(example.statusAfterFinish, is(RequirementStatus.COMPLETE));
    }
}
