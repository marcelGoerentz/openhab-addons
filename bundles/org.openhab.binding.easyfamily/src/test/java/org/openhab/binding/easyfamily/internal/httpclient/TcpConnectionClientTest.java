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

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;

import org.junit.jupiter.api.Test;

class TcpConnectionClientTest {

    @Test
    void connectsToListeningTcpPort() throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            assertTrue(new TcpConnectionClient().canConnect("127.0.0.1", server.getLocalPort(), 1000));
        }
    }
}
