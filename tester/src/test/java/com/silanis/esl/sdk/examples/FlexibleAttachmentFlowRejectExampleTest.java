package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowRejectExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowRejectExample example = new FlexibleAttachmentFlowRejectExample();
        example.run();

        assertThat(example.passportAfterReview, is(RequirementStatus.COMPLETE));
        assertThat(example.proofAfterReview, is(RequirementStatus.REJECTED));
        assertThat(example.rejectReason, is(FlexibleAttachmentFlowRejectExample.REASON));
        assertThat(example.errorFinishBeforeNewFile, is("error.validation.attachments.rejectedNotReplaced"));
        assertThat(example.errorUploadToAccepted, is("error.validation.attachments.lockedAfterSubmission"));
        assertThat(example.errorDeleteFromAccepted, is("error.validation.attachments.lockedAfterSubmission"));
        assertThat(example.errorDeleteFromRejected, nullValue());
        assertThat(example.proofAfterNewUpload, is(RequirementStatus.INCOMPLETE));
        assertThat(example.proofAfterSecondFinish, is(RequirementStatus.SUBMITTED));
        assertThat(example.errorSignBeforeRelease, is("error.validation.signing.attachmentsNotReleased"));
        assertThat(example.proofAfterAccept, is(RequirementStatus.COMPLETE));
        assertThat(example.errorSignAfterRelease, nullValue());
    }
}
