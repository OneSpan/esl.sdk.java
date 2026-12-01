package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.AttachmentFlow;
import com.silanis.esl.sdk.AttachmentRequirement;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.DocumentType;
import com.silanis.esl.sdk.EslException;
import com.silanis.esl.sdk.PackageId;
import com.silanis.esl.sdk.RequirementStatus;
import com.silanis.esl.sdk.Signer;
import com.silanis.esl.sdk.builder.DocumentBuilder;
import com.silanis.esl.sdk.builder.DocumentPackageSettingsBuilder;
import com.silanis.esl.sdk.builder.SignatureBuilder;
import com.silanis.esl.sdk.builder.SignerBuilder;
import com.silanis.esl.sdk.internal.EslServerException;
import com.silanis.esl.sdk.internal.RequestException;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;

import static com.silanis.esl.sdk.builder.AttachmentRequirementBuilder.newAttachmentRequirementWithName;
import static com.silanis.esl.sdk.builder.PackageBuilder.newPackageNamed;

/**
 * Helpers of the Flexible Attachment Flow examples. The account needs the Flexible Attachment Flow on.
 */
public abstract class FlexibleAttachmentFlowSample extends SDKSample {

    public static final String ATTACHMENT_FILE_NAME = "attachment.pdf";

    protected final byte[] attachmentFile;

    protected FlexibleAttachmentFlowSample() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("document.pdf")) {
            attachmentFile = IOUtils.toByteArray(in);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    protected static AttachmentRequirement requiredAttachment(String name) {
        return newAttachmentRequirementWithName(name).withDescription("Please upload your " + name + ".").isRequiredAttachment().build();
    }

    protected static AttachmentRequirement optionalAttachment(String name) {
        return newAttachmentRequirementWithName(name).withDescription("You can upload your " + name + ".").build();
    }

    protected static Signer signer(String email, String signerId, AttachmentRequirement... attachments) {
        SignerBuilder builder = SignerBuilder.newSignerWithEmail(email)
                .withFirstName("John")
                .withLastName("Smith")
                .withCustomId(signerId);
        for (AttachmentRequirement attachment : attachments) {
            builder.withAttachmentRequirement(attachment);
        }
        return builder.build();
    }

    /**
     * A package with one document that each signer signs. A null attachmentFlow leaves the Task Order to the account
     * default.
     */
    protected DocumentPackage newPackage(AttachmentFlow attachmentFlow, Signer... signers) {
        DocumentPackageSettingsBuilder settings = DocumentPackageSettingsBuilder.newDocumentPackageSettings();
        if (attachmentFlow != null) {
            settings.withAttachmentFlow(attachmentFlow);
        }
        DocumentBuilder document = DocumentBuilder.newDocumentWithName("document")
                .fromStream(getClass().getClassLoader().getResourceAsStream("document.pdf"), DocumentType.PDF);
        int y = 100;
        for (Signer signer : signers) {
            document.withSignature(SignatureBuilder.signatureFor(signer.getEmail()).onPage(0).atPosition(100, y));
            y += 100;
        }
        com.silanis.esl.sdk.builder.PackageBuilder builder = newPackageNamed(getPackageName()).withSettings(settings).withDocument(document);
        for (Signer signer : signers) {
            builder.withSigner(signer);
        }
        return builder.build();
    }

    protected void upload(PackageId packageId, String email, String signerId, String attachmentName) {
        String attachmentId = eslClient.getPackage(packageId).getSigner(email).getAttachmentRequirement(attachmentName).getId();
        eslClient.uploadAttachment(packageId, attachmentId, ATTACHMENT_FILE_NAME, attachmentFile, signerId);
    }

    protected Signer readSigner(PackageId packageId, String email) {
        return eslClient.getPackage(packageId).getSigner(email);
    }

    protected RequirementStatus status(PackageId packageId, String email, String attachmentName) {
        return readSigner(packageId, email).getAttachmentRequirement(attachmentName).getStatus();
    }

    /**
     * Runs the call and returns the messageKey of the error the server answered, or null when the call succeeded.
     */
    protected static String errorOf(Runnable call) {
        try {
            call.run();
            return null;
        } catch (EslServerException e) {
            return e.getServerError().getMessageKey();
        } catch (EslException e) {
            if (e.getCause() instanceof RequestException) {
                return ((RequestException) e.getCause()).getServerError().getMessageKey();
            }
            throw e;
        }
    }
}
