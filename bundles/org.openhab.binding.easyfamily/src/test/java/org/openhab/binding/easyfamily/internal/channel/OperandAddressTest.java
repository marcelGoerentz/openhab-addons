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
package org.openhab.binding.easyfamily.internal.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OperandAddressTest {

    @Test
    void parsesOrdinaryOperandIds() {
        var address = OperandAddress.parse("MB03").orElseThrow();

        assertEquals("MB", address.type());
        assertEquals(3, address.number());
        assertEquals(0, address.netId());
    }

    @Test
    void parsesNetworkIdAsSeparateAddressPart() {
        var address = OperandAddress.parse("1ND04").orElseThrow();

        assertEquals("ND", address.type());
        assertEquals(4, address.number());
        assertEquals(1, address.netId());
        assertEquals("1ND04", address.toString());
    }

    @Test
    void rejectsMalformedAndNonNetworkPrefixedIds() {
        assertTrue(OperandAddress.parse("M").isEmpty());
        assertTrue(OperandAddress.parse("1M04").isEmpty());
        assertTrue(OperandAddress.parse("M99999999999999999999").isEmpty());
    }
}
