package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowExample example = new FlexibleAttachmentFlowExample();
        example.run();

        assertThat("The package should keep its Task Order.",
                example.retrievedAttachmentFlow, is(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING));
        assertThat("An upload should keep the requirement INCOMPLETE.",
                example.statusAfterUpload, is(RequirementStatus.INCOMPLETE));
        assertThat("Finishing the uploads should submit the required requirement.",
                example.statusAfterFinish, is(RequirementStatus.SUBMITTED));
        assertThat("Finishing the uploads should complete the optional requirement.",
                example.optionalStatusAfterFinish, is(RequirementStatus.COMPLETE));
        assertThat("The requirement should have a version.", example.versionAfterFinish, notNullValue());
        assertThat("The sender should accept the requirement.",
                example.statusAfterAccept, is(RequirementStatus.COMPLETE));
    }
}
