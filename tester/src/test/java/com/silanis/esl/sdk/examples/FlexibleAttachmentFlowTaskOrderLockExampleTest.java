package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowTaskOrderLockExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowTaskOrderLockExample example = new FlexibleAttachmentFlowTaskOrderLockExample();
        example.run();

        assertThat(example.errorFinishOnDraft, is("error.validation.updateAttachments.notActivePackage"));
        assertThat(example.errorChangeTaskOrder, is("error.validation.attachment.taskOrderLocked"));
        assertThat(example.attachmentFlowAfterChange, is(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
        assertThat(example.attachmentFlowAfterSend, is(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
    }
}
