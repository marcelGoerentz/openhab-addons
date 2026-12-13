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

import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_IOX;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_STATE;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * The typed address of a configurable EasyE4 operand channel.
 */
@NonNullByDefault
public record OperandAddress(String type, int number, int netId) {

    private static final Pattern OPERAND_ID = Pattern.compile("^(\\d*)([A-Za-z]+)(\\d+)$");

    public static Optional<OperandAddress> parse(String channelId) {
        if (CHANNEL_STATE.equals(channelId) || CHANNEL_IOX.equals(channelId)) {
            return Optional.of(new OperandAddress(channelId, 0, 0));
        }

        Matcher matcher = OPERAND_ID.matcher(channelId);
        if (!matcher.matches()) {
            return Optional.empty();
        }

        String netPrefix = matcher.group(1);
        String type = matcher.group(2);
        try {
            int number = Integer.parseInt(matcher.group(3));
            int netId = netPrefix.isEmpty() ? 0 : Integer.parseInt(netPrefix);
            if (netId > 0 && !type.startsWith("N")) {
                return Optional.empty();
            }
            return Optional.of(new OperandAddress(type, number, netId));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static Optional<OperandAddress> parseCommentary(String commentaryAddress) {
        if (commentaryAddress.isEmpty())
            return Optional.empty();
        return parse(commentaryAddress);
    }

    @Override
    public String toString() {
        return (netId > 0 ? Integer.toString(netId) : "") + type + (number < 10 ? "0" : "") + number;
    }
}
