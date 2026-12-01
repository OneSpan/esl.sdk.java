package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowUploadAfterSigningExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowUploadAfterSigningExample example = new FlexibleAttachmentFlowUploadAfterSigningExample();
        example.run();

        assertThat(example.retrievedAttachmentFlow, is(AttachmentFlow.UPLOAD_AFTER_SIGNING));
        assertThat(example.afterUpload, is(RequirementStatus.COMPLETE));
        assertThat(example.afterFinish, is(RequirementStatus.COMPLETE));
    }
}
