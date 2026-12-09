package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.DocumentType;
import com.silanis.esl.sdk.ExtractionType;

import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.silanis.esl.sdk.builder.DocumentBuilder.newDocumentWithName;
import static com.silanis.esl.sdk.builder.DocumentPackageSettingsBuilder.newDocumentPackageSettings;
import static com.silanis.esl.sdk.builder.PackageBuilder.newPackageNamed;
import static com.silanis.esl.sdk.builder.SignerBuilder.newSignerWithEmail;

/**
 * Creates a Remote Online Notarization (RON) package whose notary fields come from text tags in the document.
 * <p>
 * The document holds one text tag for each of the 8 notary field types, all on the notary's role:
 * <pre>
 * {{esl_notarySig:notary1:signature:size(200,40)}}
 * {{esl_name1:notary1:NotaryName:size(150,30)}}
 * {{esl_license1:notary1:NotaryCommissionNumber:size(150,30)}}
 * {{esl_expiry1:notary1:NotaryCommissionExpiryDate:size(150,30)}}
 * {{esl_jurisdiction1:notary1:NotaryJurisdiction:size(150,30)}}
 * {{esl_county1:notary1:NotaryCounty:size(150,30)}}
 * {{esl_country1:notary1:NotaryCountry:size(150,30)}}
 * {{esl_seal1:notary1:NotarySeal:size(100,100)}}
 * {{esl_statement1:notary1:RonStatement:size(300,40)}}
 * {{esl_signerSig:signer1:signature:size(200,40)}}
 * </pre>
 * A notary text tag accepts only the {@code size} and {@code offset} parameters, and the notary's role needs a
 * signature in the document.
 * <p>
 * The notary tags are extracted only when the package has a notary role, so the example sets the notary role when
 * it creates the package. Without one, the tags stay in the document as plain text. The {@code RonStatement} tag is
 * extracted only when the package is a Remote Online Notarization.
 * <p>
 * The sender of the package is its notary. That user must be a notary of the account with a commission for Remote
 * Online Notarization, and the account must have the notary and Remote Online Notarization features.
 * <p>
 * The example leaves the package as a draft. A RON signing session takes place in a virtual room: see
 * {@link VirtualRoomExample} to set one up before the package is sent.
 */
public class RonNotaryTextTagsExample extends SDKSample {
    public static final String DOCUMENT_NAME = "Document with notary text tags";
    public static final String NOTARY_ROLE_ID = "notary1";
    public static final String SIGNER_ROLE_ID = "signer1";
    public static final String NOTARY_SIGNATURE_NAME = "notarySig";
    public static final String SIGNER_SIGNATURE_NAME = "signerSig";

    /** The names of the fields that the 8 notary text tags of the document create. */
    public static final List<String> NOTARY_FIELD_NAMES = Collections.unmodifiableList(Arrays.asList(
            "NotaryName",
            "NotaryLicenseNumber",
            "NotaryLicenseExpiryDate",
            "NotaryJurisdiction",
            "NotaryCounty",
            "NotaryCountry",
            "NotarySeal",
            "ronStatement"));

    public static void main(String... args) {
        new RonNotaryTextTagsExample().run();
    }

    public void execute() {
        InputStream documentWithNotaryTextTags = this.getClass().getClassLoader()
                .getResourceAsStream("document_with_ron_notary_text_tags.pdf");

        DocumentPackage superDuperPackage = newPackageNamed(getPackageName())
                .describedAs("This is a RON package created using OneSpan Sign SDK")
                .withNotarized(true)
                .withNotaryRoleId(NOTARY_ROLE_ID)
                .withSettings(newDocumentPackageSettings()
                        .withRemoteOnlineNotarization())
                .withSigner(newSignerWithEmail(senderEmail)
                        .withCustomId(NOTARY_ROLE_ID)
                        .withFirstName("Nora")
                        .withLastName("Notary"))
                .withSigner(newSignerWithEmail(email1)
                        .withCustomId(SIGNER_ROLE_ID)
                        .withFirstName("John")
                        .withLastName("Smith"))
                .withDocument(newDocumentWithName(DOCUMENT_NAME)
                        .fromStream(documentWithNotaryTextTags, DocumentType.PDF)
                        .withExtractionType(ExtractionType.TEXT_TAGS)
                        .enableExtraction())
                .build();

        packageId = eslClient.createPackageOneStep(superDuperPackage);
        retrievedPackage = eslClient.getPackage(packageId);
    }
}
