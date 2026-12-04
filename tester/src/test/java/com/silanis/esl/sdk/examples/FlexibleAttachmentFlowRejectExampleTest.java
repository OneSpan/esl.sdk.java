package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowRejectExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowRejectExample example = new FlexibleAttachmentFlowRejectExample();
        example.run();

        assertThat(example.statusAfterReject, is(RequirementStatus.REJECTED));
        assertThat(example.senderComment, is(FlexibleAttachmentFlowRejectExample.REJECTION_REASON));
        assertThat(example.statusAfterNewUpload, is(RequirementStatus.INCOMPLETE));
        assertThat(example.statusAfterSecondFinish, is(RequirementStatus.SUBMITTED));
        assertThat(example.statusAfterAccept, is(RequirementStatus.COMPLETE));
    }
}
