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
package org.openhab.binding.easyfamily.internal.protocol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Base64;

import org.junit.jupiter.api.Test;

class EasyFamilyDataDecoderTest {

    @Test
    void decodesDigitalBitsLeastSignificantBitFirst() {
        var values = EasyFamilyDataDecoder.decodeDigitalIO("gQ==", "Ag==");

        assertEquals(1, values.get("I01"));
        assertEquals(1, values.get("I08"));
        assertEquals(0, values.get("I02"));
        assertEquals(1, values.get("Q02"));
    }

    @Test
    void decodesAnalogValuesAsLittleEndianIntegers() {
        var values = EasyFamilyDataDecoder.decodeAnalogIO("AQAAAA==", "//8AAA==");

        assertEquals(1, values.get("IA01"));
        assertEquals(65535, values.get("IQ01"));
    }

    @Test
    void decodesMarkerHierarchyAndNetAddress() {
        String encoded = Base64.getEncoder().encodeToString(new byte[] { (byte) 0xFF, 0, 1, (byte) 0x80 });

        var values = EasyFamilyDataDecoder.decodeMarkers(encoded, 1);

        assertEquals(0x800100FF, values.get("1ND01"));
        assertEquals(0x8001, values.get("1NW02"));
        assertEquals(0x80, values.get("1NB04"));
        assertEquals(1, values.get("1N32"));
    }

    @Test
    void rejectsMisalignedPayloads() {
        assertThrows(IllegalArgumentException.class, () -> EasyFamilyDataDecoder.decodeAnalogIO("AQ==", ""));
        assertThrows(IllegalArgumentException.class, () -> EasyFamilyDataDecoder.decodeMarkers("AQ==", 0));
    }
}
