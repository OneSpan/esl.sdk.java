package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.NotificationEvent;
import org.junit.Assume;
import org.junit.Test;

import java.util.Arrays;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Needs a callback server (FAF_CALLBACK_URL), and is skipped without one. Where the notification service handles
 * callbacks, the account needs the release flags saveCallbackConfigToNotificationService and newNotificationService off.
 * The callback server receives the five events.
 */
public class FlexibleAttachmentFlowCallbackExampleTest {

    @Test
    public void verifyResult() {
        FlexibleAttachmentFlowCallbackExample example = new FlexibleAttachmentFlowCallbackExample();
        Assume.assumeTrue("FAF_CALLBACK_URL is not set", example.callbackUrl != null && !example.callbackUrl.isEmpty());
        example.run();

        assertThat(example.registeredEvents.containsAll(Arrays.asList(NotificationEvent.ATTACHMENTS_SUBMITTED,
                NotificationEvent.ATTACHMENTS_REVIEW_REQUIRED, NotificationEvent.ATTACHMENT_ACCEPTED,
                NotificationEvent.ATTACHMENT_REJECTED, NotificationEvent.ATTACHMENTS_RELEASED)), is(true));
    }
}
