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

import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_ANALOG_INPUTS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_ANALOG_OUTPUTS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_INPUTS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_MARKERS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_MARKER_BYTES;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_MARKER_DWORDS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_MARKER_WORDS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_NET_MARKERS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_NET_MARKER_BYTES;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_NET_MARKER_DWORDS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_NET_MARKER_WORDS;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_OUTPUTS;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * Converts EasyE4's packed response payloads into channel-address/value pairs.
 */
@NonNullByDefault
public final class EasyFamilyDataDecoder {

    private EasyFamilyDataDecoder() {
    }

    public static Map<String, Integer> decodeDigitalIO(String inputs, String outputs) {
        Map<String, Integer> values = new LinkedHashMap<>();
        decodeBits(inputs, CHANNEL_INPUTS, values);
        decodeBits(outputs, CHANNEL_OUTPUTS, values);
        return values;
    }

    public static Map<String, Integer> decodeAnalogIO(String inputs, String outputs) {
        Map<String, Integer> values = new LinkedHashMap<>();
        decodeWords(inputs, CHANNEL_ANALOG_INPUTS, values);
        decodeWords(outputs, CHANNEL_ANALOG_OUTPUTS, values);
        return values;
    }

    public static Map<String, Integer> decodeMarkers(String encoded, int netIndex) {
        byte[] bytes = Base64.getDecoder().decode(encoded);
        requireWordAligned(bytes);
        Map<String, Integer> values = new LinkedHashMap<>();
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int number = 1;
        while (buffer.remaining() >= Integer.BYTES) {
            int value = buffer.getInt();
            String markerType = netIndex > 0 ? CHANNEL_NET_MARKERS : CHANNEL_MARKERS;
            String wordType = netIndex > 0 ? CHANNEL_NET_MARKER_WORDS : CHANNEL_MARKER_WORDS;
            String byteType = netIndex > 0 ? CHANNEL_NET_MARKER_BYTES : CHANNEL_MARKER_BYTES;
            String doubleWordType = netIndex > 0 ? CHANNEL_NET_MARKER_DWORDS : CHANNEL_MARKER_DWORDS;

            addValue(values, doubleWordType, number, value, netIndex);
            int lowWord = value & 0xFFFF;
            int highWord = value >>> 16;
            addValue(values, wordType, (number * 2) - 1, lowWord, netIndex);
            addValue(values, wordType, number * 2, highWord, netIndex);
            decodeBytes(lowWord, (number * 4) - 3, byteType, markerType, netIndex, values);
            decodeBytes(highWord, (number * 4) - 1, byteType, markerType, netIndex, values);
            number++;
        }
        return values;
    }

    private static void decodeBits(String encoded, String type, Map<String, Integer> values) {
        byte[] bytes = Base64.getDecoder().decode(encoded);
        int number = 1;
        for (byte value : bytes) {
            for (int bit = 0; bit < Byte.SIZE; bit++) {
                addValue(values, type, number++, (value >>> bit) & 1, 0);
            }
        }
    }

    private static void decodeWords(String encoded, String type, Map<String, Integer> values) {
        byte[] bytes = Base64.getDecoder().decode(encoded);
        requireWordAligned(bytes);
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int number = 1;
        while (buffer.remaining() >= Integer.BYTES) {
            addValue(values, type, number++, buffer.getInt(), 0);
        }
    }

    private static void decodeBytes(int word, int firstNumber, String byteType, String bitType, int netIndex,
            Map<String, Integer> values) {
        addValue(values, byteType, firstNumber, word & 0xFF, netIndex);
        addValue(values, byteType, firstNumber + 1, (word >>> 8) & 0xFF, netIndex);
        for (int byteOffset = 0; byteOffset < 2; byteOffset++) {
            int byteValue = (word >>> (byteOffset * Byte.SIZE)) & 0xFF;
            int firstBit = (firstNumber + byteOffset - 1) * Byte.SIZE + 1;
            for (int bit = 0; bit < Byte.SIZE; bit++) {
                addValue(values, bitType, firstBit + bit, (byteValue >>> bit) & 1, netIndex);
            }
        }
    }

    private static void addValue(Map<String, Integer> values, String type, int number, int value, int netIndex) {
        StringBuilder channelId = new StringBuilder();
        if (netIndex > 0) {
            channelId.append(netIndex);
        }
        channelId.append(type);
        if (number < 10) {
            channelId.append('0');
        }
        channelId.append(number);
        values.put(channelId.toString(), value);
    }

    private static void requireWordAligned(byte[] bytes) {
        if (bytes.length % Integer.BYTES != 0) {
            throw new IllegalArgumentException("EasyE4 payload length is not aligned to a 32-bit value");
        }
    }
}
