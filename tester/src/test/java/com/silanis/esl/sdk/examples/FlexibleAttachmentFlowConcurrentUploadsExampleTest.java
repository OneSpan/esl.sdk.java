package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.RequirementStatus;
import org.junit.Test;

import java.util.Collections;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class FlexibleAttachmentFlowConcurrentUploadsExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowConcurrentUploadsExample example = new FlexibleAttachmentFlowConcurrentUploadsExample();
        example.run();

        // Each upload is saved (no error) or gets 409 resourceConflict.
        int saved = Collections.frequency(example.outcomes, null);
        int conflicts = Collections.frequency(example.outcomes, "error.conflict.resourceConflict");
        assertThat("outcomes: " + example.outcomes, saved + conflicts, is(FlexibleAttachmentFlowConcurrentUploadsExample.UPLOADS));
        assertThat("outcomes: " + example.outcomes, saved > 0, is(true));
        assertThat(example.versionAfter, is(example.versionBefore + saved));
    }
}
