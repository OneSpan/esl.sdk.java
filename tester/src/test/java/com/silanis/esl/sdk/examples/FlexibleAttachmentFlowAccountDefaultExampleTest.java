package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowAccountDefaultExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowAccountDefaultExample example = new FlexibleAttachmentFlowAccountDefaultExample();
        example.run();

        assertThat(example.accountDefault, is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
        assertThat(example.retrievedAttachmentFlow, is(AttachmentFlow.UPLOAD_BEFORE_SIGNING));
    }
}
