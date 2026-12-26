/**
 * Copyright (c) 2010-2026 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.easyfamily.internal.dto.xml;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;

/**
 * @author Marcel Goerentz - Initial contribution
 */
class EasyFamilyXmlTest {

    @Test
    void readsCommentaryEntriesFromControllerXml() throws IOException {
        String xml;
        try (InputStream stream = Objects.requireNonNull(getClass().getResourceAsStream("/dtoExamples/example.xml"))) {
            xml = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        xml = Jsoup.parse(xml).body().toString().replace("<body>", "").replace("</body>", "").strip();

        XStream xstream = new XStream(new StaxDriver());
        xstream.registerConverter(new CommentConverter());
        xstream.allowTypes(
                new Class[] { XNFO.class, Entry.class, Ich.class, ConfigData.class, PData.class, Comment.class });
        xstream.autodetectAnnotations(true);
        xstream.alias("xnfo", XNFO.class);
        xstream.alias("e", Entry.class);
        xstream.alias("i", Ich.class);
        xstream.alias("r", ConfigData.class);
        xstream.alias("p", PData.class);
        xstream.alias("cm", Comment.class);

        XNFO response = (XNFO) xstream.fromXML(xml);
        response.stripComments();

        List<Comment> comments = response.getEntries().getFirst().getConfig().getCm();
        assertFalse(comments.isEmpty());
        assertTrue(comments.stream().anyMatch(comment -> "M09".equals(comment.getN())));
        assertTrue(comments.stream().anyMatch(comment -> "Q38".equals(comment.getN())));
        assertFalse(comments.stream().anyMatch(comment -> comment.getN().startsWith("C:")));
    }
}
