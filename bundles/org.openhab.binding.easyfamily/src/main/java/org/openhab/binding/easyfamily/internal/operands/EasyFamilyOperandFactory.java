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

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.openhab.binding.easyfamily.internal.channel.OperandAddress;
import org.openhab.binding.easyfamily.internal.channel.OperandDefinition;
import org.openhab.core.thing.ChannelUID;

/**
 * Builds an operand from its typed address and protocol definition.
 */
@NonNullByDefault
public class EasyFamilyOperandFactory {

    public EasyFamilyOperand getOperand(ChannelUID uid) {
        var parsedAddress = OperandAddress.parse(uid.getId());
        if (parsedAddress.isEmpty()) {
            return new EasyFamilyNullOperand("", 0, uid);
        }
        OperandAddress address = parsedAddress.get();
        OperandDefinition definition = OperandDefinition.forType(address.type());
        return definition == null ? new EasyFamilyNullOperand(address.type(), address.number(), uid)
                : new EasyFamilyOperand(definition, address, uid);
    }
}
