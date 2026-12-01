package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowSendChecksExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowSendChecksExample example = new FlexibleAttachmentFlowSendChecksExample();
        example.run();

        assertThat(example.errorSendWithoutAttachment, is("error.validation.attachmentFlow.noAttachmentRequest"));
        assertThat(example.errorSendReviewWithoutRequired, is("error.validation.attachmentFlow.noRequiredAttachmentRequest"));
        assertThat(example.inPersonAttachmentFlow, is(AttachmentFlow.UPLOAD_AFTER_SIGNING));
    }
}
