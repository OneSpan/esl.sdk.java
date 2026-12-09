package com.silanis.esl.sdk.examples;

import com.silanis.esl.sdk.Document;
import com.silanis.esl.sdk.DocumentPackage;
import com.silanis.esl.sdk.Field;
import com.silanis.esl.sdk.Signature;
import org.junit.Ignore;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.silanis.esl.sdk.examples.RonNotaryTextTagsExample.DOCUMENT_NAME;
import static com.silanis.esl.sdk.examples.RonNotaryTextTagsExample.NOTARY_FIELD_NAMES;
import static com.silanis.esl.sdk.examples.RonNotaryTextTagsExample.NOTARY_ROLE_ID;
import static com.silanis.esl.sdk.examples.RonNotaryTextTagsExample.NOTARY_SIGNATURE_NAME;
import static com.silanis.esl.sdk.examples.RonNotaryTextTagsExample.SIGNER_SIGNATURE_NAME;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

public class RonNotaryTextTagsExampleTest {

    @Test
    @Ignore("Requires the notary and Remote Online Notarization account features ON, and a sender who is a notary with a RON commission.")
    public void verifyResult() {
        RonNotaryTextTagsExample example = new RonNotaryTextTagsExample();
        example.run();

        DocumentPackage documentPackage = example.getRetrievedPackage();

        assertThat("Notarized was not set correctly.", documentPackage.getNotarized(), is(true));
        assertThat("Notary role id was not set correctly.", documentPackage.getNotaryRoleId(), is(NOTARY_ROLE_ID));
        assertThat("Remote online notarization was not set correctly.",
                   documentPackage.getSettings().getRemoteOnlineNotarization(), is(true));

        Document document = documentPackage.getDocument(DOCUMENT_NAME);
        assertThat("TextTags are not set correctly.", document.getSignatures(), hasSize(2));

        assertThat("Notary text tags are not extracted correctly.",
                   fieldNamesOf(signatureNamed(document, NOTARY_SIGNATURE_NAME)),
                   containsInAnyOrder(NOTARY_FIELD_NAMES.toArray()));
        assertThat("The signer's signature must have no notary field.",
                   fieldNamesOf(signatureNamed(document, SIGNER_SIGNATURE_NAME)), is(empty()));
    }

    private static Signature signatureNamed(Document document, String name) {
        for (Signature signature : document.getSignatures()) {
            if (name.equals(signature.getName())) {
                return signature;
            }
        }
        throw new AssertionError("No signature named " + name + " in document " + document.getName());
    }

    private static List<String> fieldNamesOf(Signature signature) {
        List<String> names = new ArrayList<String>();
        for (Field field : signature.getFields()) {
            names.add(field.getName());
        }
        return names;
    }
}
