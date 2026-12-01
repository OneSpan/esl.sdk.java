package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import org.junit.Assume;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowVirtualRoomExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowVirtualRoomExample example = new FlexibleAttachmentFlowVirtualRoomExample();
        example.run();
        Assume.assumeTrue("The account has no free sender seat to invite the Virtual Room host", example.hostInvited);

        assertThat(example.attachmentFlowBeforeSend, is(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
        assertThat(example.attachmentFlowAfterSend, is(AttachmentFlow.UPLOAD_AFTER_SIGNING));
    }
}
