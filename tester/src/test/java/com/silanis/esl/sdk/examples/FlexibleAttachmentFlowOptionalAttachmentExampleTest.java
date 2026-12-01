package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowOptionalAttachmentExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowOptionalAttachmentExample example = new FlexibleAttachmentFlowOptionalAttachmentExample();
        example.run();

        assertThat(example.requiredAfterFinish, is(RequirementStatus.SUBMITTED));
        assertThat(example.optionalAfterFinish, is(RequirementStatus.COMPLETE));
    }
}
