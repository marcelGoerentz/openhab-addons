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
package org.openhab.binding.easyfamily.internal.httpclient;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringReader;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

import org.junit.jupiter.api.Test;

/**
 * @author Marcel Goerentz - Initial contribution
 */
class EasyFamilyHttpClientTest {

    @Test
    void normalizesBomBeforeParsingXml() throws Exception {
        String normalizedXml = EasyFamilyHttpClient.normalizeXml("\uFEFF \r\n<xnfo/>");

        XMLStreamReader reader = XMLInputFactory.newFactory().createXMLStreamReader(new StringReader(normalizedXml));
        try {
            assertEquals(XMLStreamConstants.START_ELEMENT, reader.next());
        } finally {
            reader.close();
        }
    }
}
