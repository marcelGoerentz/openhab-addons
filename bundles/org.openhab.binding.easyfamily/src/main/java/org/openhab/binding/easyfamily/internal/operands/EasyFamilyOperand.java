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

import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.BINDING_ID;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.CHANNEL_STATE;
import static org.openhab.binding.easyfamily.internal.EasyFamilyBindingConstants.ITEM_TYPE_SWITCH;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.easyfamily.internal.EasyDevice;
import org.openhab.binding.easyfamily.internal.channel.OperandAddress;
import org.openhab.binding.easyfamily.internal.channel.OperandDefinition;
import org.openhab.core.library.types.DecimalType;
import org.openhab.core.library.types.OnOffType;
import org.openhab.core.thing.Channel;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.binding.builder.ChannelBuilder;
import org.openhab.core.thing.type.ChannelTypeUID;
import org.openhab.core.types.State;

/**
 * A configured EasyE4 operand channel, backed by its protocol definition and address.
 */
@NonNullByDefault
public class EasyFamilyOperand {

    private final @Nullable OperandDefinition definition;
    private final OperandAddress address;
    private final ChannelUID uid;
    private int value;

    EasyFamilyOperand(@Nullable OperandDefinition definition, OperandAddress address, ChannelUID uid) {
        this.definition = definition;
        this.address = address;
        this.uid = uid;
    }

    public String getChannelID() {
        return uid.getId();
    }

    public int getNumber() {
        return address.number();
    }

    public int getNetID() {
        return address.netId();
    }

    public ChannelUID getUid() {
        return uid;
    }

    public boolean isValid() {
        @Nullable
        OperandDefinition definition = this.definition;
        return definition != null;
    }

    public boolean isWritable() {
        @Nullable
        OperandDefinition definition = this.definition;
        if (definition == null) {
            return false;
        }
        return definition.writable();
    }

    public boolean isNetworkOperand() {
        @Nullable
        OperandDefinition definition = this.definition;
        if (definition == null) {
            return false;
        }
        return definition.networkOperand();
    }

    public String getAcceptedItemType() {
        @Nullable
        OperandDefinition definition = this.definition;
        return definition == null ? "" : definition.itemType();
    }

    public int getMaximumInstance() {
        @Nullable
        OperandDefinition definition = this.definition;
        return definition == null ? 0 : definition.maximumInstance();
    }

    public String getWritePath() {
        @Nullable
        OperandDefinition definition = this.definition;
        return definition == null ? "" : definition.writePath();
    }

    public String getWriteQuery() {
        @Nullable
        OperandDefinition definition = this.definition;
        if (definition == null || !definition.writable()) {
            return "";
        }
        if (definition.type().equals(CHANNEL_STATE)) {
            return "?op=state&v1=";
        }
        StringBuilder query = new StringBuilder("?op=").append(definition.writeOperation()).append("&index=")
                .append(address.number());
        if (definition.networkOperand()) {
            query.append("&netid=").append(address.netId() - 1);
        }
        return query.append("&val=").toString();
    }

    public void setQueries(EasyDevice device) {
        @Nullable
        OperandDefinition definition = this.definition;
        if (definition == null) {
            return;
        }
        switch (definition.queryGroup()) {
            case IO -> device.queries.queryForIOs = true;
            case MARKER -> {
                device.queries.queryForMarkers = true;
                device.queries.setMarkerRanger(rangeValue(definition));
            }
            case NET_MARKER -> {
                device.queries.queryForNetMarkers = true;
                device.queries.setNetMarkerRanger(rangeValue(definition));
            }
            case NONE -> {
            }
        }
    }

    public State getState() {
        if (ITEM_TYPE_SWITCH.equals(getAcceptedItemType())) {
            return value == 0 ? OnOffType.OFF : OnOffType.ON;
        }
        return new DecimalType(value);
    }

    @Nullable
    public Channel createChannelFromOperand(String name) {
        @Nullable
        OperandDefinition definition = this.definition;
        if (definition == null) {
            return null;
        }
        ChannelTypeUID typeUID = new ChannelTypeUID(BINDING_ID, definition.channelType());
        return ChannelBuilder.create(uid, definition.itemType()).withLabel(name).withType(typeUID).build();
    }

    public boolean updateValue(int value) {
        if (this.value != value) {
            this.value = value;
            return true;
        }
        return false;
    }

    private short rangeValue(OperandDefinition definition) {
        return (short) (address.number() * definition.rangeNumerator() / definition.rangeDenominator());
    }
}
