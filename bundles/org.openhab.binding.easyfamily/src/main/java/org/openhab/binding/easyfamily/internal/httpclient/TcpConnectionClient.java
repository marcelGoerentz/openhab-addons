/**
 * Copyright (c) 2010-2023 Contributors to the openHAB project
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

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link TcpConnectionClient} class checks whether a TCP connection can be
 * established to a client.
 *
 * @author Marcel Goerentz - Initial contribution
 */
@NonNullByDefault
public class TcpConnectionClient {

    private final Logger logger = LoggerFactory.getLogger(TcpConnectionClient.class);

    public boolean canConnect(String host, int port, int timeoutMillis) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMillis);
            return true;
        } catch (IOException e) {
            logger.debug("Unable to establish TCP connection to {}:{}: {}", host, port, e.getMessage());
            return false;
        }
    }
}
