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
package org.openhab.binding.easyfamily.internal.operands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openhab.core.thing.ChannelUID;

class EasyFamilyOperandFactoryTest {

    private final EasyFamilyOperandFactory factory = new EasyFamilyOperandFactory();

    @Test
    void buildsWritableMarkerAndNetworkOperandsFromDefinitions() {
        EasyFamilyOperand marker = factory.getOperand(channel("M03"));
        EasyFamilyOperand networkMarker = factory.getOperand(channel("1ND04"));

        assertTrue(marker.isWritable());
        assertEquals("/api/set/op", marker.getWritePath());
        assertEquals("?op=M&index=3&val=", marker.getWriteQuery());
        assertEquals("?op=ND&index=4&netid=0&val=", networkMarker.getWriteQuery());
        assertEquals(1, networkMarker.getNetID());
    }

    @Test
    void buildsReadonlyIoAndRejectsUnknownOperands() {
        EasyFamilyOperand input = factory.getOperand(channel("I01"));
        EasyFamilyOperand unknown = factory.getOperand(channel("X01"));

        assertFalse(input.isWritable());
        assertEquals("Switch", input.getAcceptedItemType());
        assertFalse(unknown.isValid());
    }

    private static ChannelUID channel(String channelId) {
        return new ChannelUID("easyfamily:easyE4:controller:" + channelId);
    }
}
