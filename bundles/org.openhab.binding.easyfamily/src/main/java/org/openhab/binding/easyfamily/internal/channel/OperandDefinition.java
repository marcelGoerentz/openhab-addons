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

import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.*;

import java.util.Map;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;

/**
 * Protocol and openHAB metadata for one EasyE4 operand type.
 */
@NonNullByDefault
public record OperandDefinition(String type, String channelType, String itemType, int maximumInstance, boolean writable,
        boolean networkOperand, String writePath, String writeOperation, QueryGroup queryGroup, int rangeNumerator,
        int rangeDenominator) {

    private static final Map<String, OperandDefinition> DEFINITIONS = Map.ofEntries(
            Map.entry(CHANNEL_STATE,
                    new OperandDefinition(CHANNEL_STATE, CHANNEL_ID_STATE, ITEM_TYPE_SWITCH, MAX_DEFAULT_INSTANCE, true,
                            false, "/api/set/mode", "state", QueryGroup.NONE, 0, 1)),
            Map.entry(CHANNEL_IOX,
                    new OperandDefinition(CHANNEL_IOX, CHANNEL_ID_IOX, ITEM_TYPE_SWITCH, MAX_DEFAULT_INSTANCE, false,
                            false, "", "", QueryGroup.NONE, 0, 1)),
            Map.entry(CHANNEL_INPUTS, io(CHANNEL_INPUTS, CHANNEL_ID_INPUTS, ITEM_TYPE_SWITCH, MAX_DIGITAL_IO_INSTANCE)),
            Map.entry(CHANNEL_OUTPUTS,
                    io(CHANNEL_OUTPUTS, CHANNEL_ID_OUTPUTS, ITEM_TYPE_SWITCH, MAX_DIGITAL_IO_INSTANCE)),
            Map.entry(CHANNEL_ANALOG_INPUTS,
                    io(CHANNEL_ANALOG_INPUTS, CHANNEL_ID_ANALOG_INPUTS, ITEM_TYPE_NUMBER, MAX_ANALOG_IO_INSTANCE)),
            Map.entry(CHANNEL_ANALOG_OUTPUTS,
                    io(CHANNEL_ANALOG_OUTPUTS, CHANNEL_ID_ANALOG_OUTPUTS, ITEM_TYPE_NUMBER, MAX_ANALOG_IO_INSTANCE)),
            Map.entry(CHANNEL_MARKERS,
                    marker(CHANNEL_MARKERS, CHANNEL_ID_MARKERS, ITEM_TYPE_SWITCH, MAX_MARKER_INSTANCE, "M", false, 1,
                            16)),
            Map.entry(CHANNEL_MARKER_BYTES,
                    marker(CHANNEL_MARKER_BYTES, CHANNEL_ID_MARKER_BYTES, ITEM_TYPE_NUMBER, MAX_MARKER_INSTANCE, "MB",
                            false, 1, 2)),
            Map.entry(CHANNEL_MARKER_WORDS,
                    marker(CHANNEL_MARKER_WORDS, CHANNEL_ID_MARKER_WORDS, ITEM_TYPE_NUMBER, MAX_MARKER_INSTANCE, "MW",
                            false, 1, 1)),
            Map.entry(CHANNEL_MARKER_DWORDS,
                    marker(CHANNEL_MARKER_DWORDS, CHANNEL_ID_MARKER_DWORDS, ITEM_TYPE_NUMBER, MAX_DWORD_INSTANCE, "DW",
                            false, 2, 1)),
            Map.entry(CHANNEL_NET_MARKERS,
                    marker(CHANNEL_NET_MARKERS, CHANNEL_ID_NET_MARKERS, ITEM_TYPE_SWITCH, MAX_MARKER_INSTANCE, "N",
                            true, 1, 16)),
            Map.entry(CHANNEL_NET_MARKER_BYTES,
                    marker(CHANNEL_NET_MARKER_BYTES, CHANNEL_ID_NET_MARKER_BYTES, ITEM_TYPE_NUMBER,
                            MAX_NET_BYTE_MARKER_INSTANCE, "NB", true, 1, 2)),
            Map.entry(CHANNEL_NET_MARKER_WORDS,
                    marker(CHANNEL_NET_MARKER_WORDS, CHANNEL_ID_NET_MARKER_WORDS, ITEM_TYPE_NUMBER,
                            MAX_NET_WORD_MARKER_INSTANCE, "NW", true, 1, 1)),
            Map.entry(CHANNEL_NET_MARKER_DWORDS, marker(CHANNEL_NET_MARKER_DWORDS, CHANNEL_ID_NET_MARKER_DWORDS,
                    ITEM_TYPE_NUMBER, MAX_NET_DWORD_MARKER_INSTANCE, "ND", true, 2, 1)));

    public static @Nullable OperandDefinition forType(String type) {
        return DEFINITIONS.get(type);
    }

    private static OperandDefinition io(String type, String channelType, String itemType, int maximumInstance) {
        return new OperandDefinition(type, channelType, itemType, maximumInstance, false, false, "", "", QueryGroup.IO,
                0, 1);
    }

    private static OperandDefinition marker(String type, String channelType, String itemType, int maximumInstance,
            String writeOperation, boolean networkOperand, int rangeNumerator, int rangeDenominator) {
        return new OperandDefinition(type, channelType, itemType, maximumInstance, true, networkOperand, "/api/set/op",
                writeOperation, networkOperand ? QueryGroup.NET_MARKER : QueryGroup.MARKER, rangeNumerator,
                rangeDenominator);
    }

    public enum QueryGroup {
        NONE,
        IO,
        MARKER,
        NET_MARKER
    }
}
