package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Uploads sent together to one attachment requirement: one is saved and each other one gets 409 resourceConflict and
 * saves nothing. Send the uploads to one attachment requirement one at a time, and send again on 409. Each saved
 * upload changes the version of the attachment requirement.
 */
public class FlexibleAttachmentFlowConcurrentUploadsExample extends FlexibleAttachmentFlowSample {

    public static final String SIGNER_ID = "signerId";
    public static final String PASSPORT = "Passport";
    public static final int UPLOADS = 4;

    public final List<String> outcomes = new ArrayList<>();
    public Integer versionBefore, versionAfter;

    public static void main(String... args) {
        new FlexibleAttachmentFlowConcurrentUploadsExample().run();
    }

    @Override
    public void execute() {
        packageId = eslClient.createAndSendPackage(newPackage(AttachmentFlow.APPROVAL_REQUIRED_BEFORE_SIGNING,
                signer(email1, SIGNER_ID, requiredAttachment(PASSPORT))));
        String attachmentId = readSigner(packageId, email1).getAttachmentRequirement(PASSPORT).getId();
        versionBefore = readSigner(packageId, email1).getAttachmentRequirement(PASSPORT).getVersion();

        ExecutorService pool = Executors.newFixedThreadPool(UPLOADS);
        try {
            List<Future<String>> uploads = new ArrayList<>();
            for (int i = 0; i < UPLOADS; i++) {
                uploads.add(pool.submit(() -> errorOf(() ->
                        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, attachmentFile, SIGNER_ID))));
            }
            for (Future<String> upload : uploads) {
                outcomes.add(upload.get());
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new IllegalStateException(e);
        } finally {
            pool.shutdown();
        }
        versionAfter = readSigner(packageId, email1).getAttachmentRequirement(PASSPORT).getVersion();
    }
}
