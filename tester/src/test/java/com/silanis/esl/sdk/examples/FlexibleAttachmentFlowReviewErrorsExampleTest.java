package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowReviewErrorsExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowReviewErrorsExample example = new FlexibleAttachmentFlowReviewErrorsExample();
        example.run();

        assertThat(example.errorFinishWithoutFile, is("error.validation.attachments.requiredFilesMissing"));
        assertThat(example.errorFinishBySender, nullValue());
        assertThat(example.afterFinishBySender, is(RequirementStatus.INCOMPLETE));
        assertThat(example.errorSenderSetsSubmitted, is("error.validation.cannotChangeAttachmentStatus"));
        assertThat(example.errorOutdatedDecision, is("error.conflict.attachments.outdatedDecision"));
        assertThat(example.afterOutdatedDecision, is(RequirementStatus.REJECTED));
        assertThat(example.errorRejectAfterRelease, is("error.validation.attachments.alreadyReleased"));
        assertThat(example.afterRejectAfterRelease, is(RequirementStatus.COMPLETE));
    }
}
