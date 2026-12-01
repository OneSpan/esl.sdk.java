package com.silanis.esl.sdk;

/**
 * <p>The Task Order of a package: when signers upload their attachments, and whether the sender must accept them
 * before anyone signs.</p>
 *
 * <ul>
 *     <li>{@link #UPLOAD_AFTER_SIGNING}: signers sign, then upload their attachments.</li>
 *     <li>{@link #UPLOAD_BEFORE_SIGNING}: a signer uploads their required attachments and finishes their uploads before
 *     they can sign. There is no sender review.</li>
 *     <li>{@link #APPROVAL_REQUIRED_BEFORE_SIGNING}: signers upload and submit their attachments, and the sender
 *     accepts or rejects each one. Signing opens when the sender has accepted every required attachment.</li>
 * </ul>
 *
 * <p>A value other than {@link #UPLOAD_AFTER_SIGNING} needs the Flexible Attachment Flow on the account.</p>
 */
public enum AttachmentFlow {
    UPLOAD_AFTER_SIGNING,
    UPLOAD_BEFORE_SIGNING,
    APPROVAL_REQUIRED_BEFORE_SIGNING;

    /**
     * @param apiValue the value that the API returns
     * @return the matching Task Order, or null when the value is null or unknown to this SDK version
     */
    public static AttachmentFlow fromApiValue(String apiValue) {
        if (apiValue == null) {
            return null;
        }
        for (AttachmentFlow flow : values()) {
            if (flow.name().equalsIgnoreCase(apiValue.trim())) {
                return flow;
            }
        }
        return null;
    }
}
