package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowMultipleSignersExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowMultipleSignersExample example = new FlexibleAttachmentFlowMultipleSignersExample();
        example.run();

        assertThat(example.errorSignAfterFirstAcceptance, is("error.validation.signing.attachmentsNotReleased"));
        assertThat(example.errorSigner1SignAfterRelease, nullValue());
        assertThat(example.errorSigner2SignAfterRelease, nullValue());
    }
}
