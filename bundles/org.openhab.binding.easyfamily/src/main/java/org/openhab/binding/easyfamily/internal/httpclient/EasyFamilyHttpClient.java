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

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.eclipse.jetty.client.ContentResponse;
import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.Request;
import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.http.HttpMethod;
import org.eclipse.jetty.http.HttpVersion;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.jsoup.Jsoup;
import org.openhab.binding.easyfamily.internal.EasyFamilyConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link EasyFamilyHttpClient} class manages the httpClient connection.
 *
 * @author Marcel Goerentz - Initial contribution
 */
@NonNullByDefault
public class EasyFamilyHttpClient {

    private final Logger logger = LoggerFactory.getLogger(EasyFamilyHttpClient.class);
    private final HttpClient client;
    private final EasyFamilyConfiguration config;
    private final String uri;

    public boolean isClosed = false;

    public EasyFamilyHttpClient(EasyFamilyConfiguration config) {
        this.config = config;
        StringBuilder uriBuilder = new StringBuilder().append("http");
        if (config.encryption) {
            this.client = setUpHttpsClient();
            uriBuilder.append("s");
        } else {
            this.client = new HttpClient();
        }
        uriBuilder.append("://");
        uriBuilder.append(config.ipAddress);
        if ((config.encryption && config.port != 443) || (!config.encryption && config.port != 80)) {
            uriBuilder.append(":").append(config.port);
        }
        uri = uriBuilder.toString();
        try {
            startClient();
        } catch (Exception e) {
            logger.error("Couldn't start Client! Exception: {}", e.toString());
            isClosed = true;
        }
    }

    private HttpClient setUpHttpsClient() {
        SslContextFactory.Client sslContextFactory = new SslContextFactory.Client(true);
        sslContextFactory.setEndpointIdentificationAlgorithm(null);
        sslContextFactory.setExcludeProtocols("SSL", "SSLv2", "SSLv2Hello", "SSLv3", "TLSv1", "TLSv1.1");
        HttpClient httpClient = new HttpClient();
        httpClient.setSslContextFactory(sslContextFactory);
        return httpClient;
    }

    public synchronized void startClient() throws Exception {
        client.setFollowRedirects(false);
        client.setConnectTimeout(config.connectionTimeOut);
        client.setIdleTimeout(config.connectionTimeOut);
        client.setName("EasyFamilyHttpClient");
        client.start();
    }

    public synchronized void stopClient() throws Exception {
        client.stop();
    }

    public synchronized EasyFamilyHttpResponse sendMsg(String path)
            throws InterruptedException, TimeoutException, ExecutionException, URISyntaxException, DataFormatException {
        Request request = setRequest(path);
        ContentResponse response = request.send();
        int status = response.getStatus();
        if (path.contains("xml") && status >= 200 && status < 300) {
            return new EasyFamilyHttpResponse(decompressResponse(response.getContent()), status);
        } else {
            String tmp = response.getContentAsString();
            String content = tmp != null ? tmp : "";
            return new EasyFamilyHttpResponse(content, status);
        }
    }

    private Request setRequest(String path) throws URISyntaxException {
        Request request = client.newRequest(new URI(uri + path));
        request.method(HttpMethod.GET);
        request.version(HttpVersion.HTTP_1_1);
        request.path(path);
        request.headers(headers -> headers.put(HttpHeader.CONTENT_TYPE, "application/json")
                .put(HttpHeader.AUTHORIZATION, "Bearer " + this.config.apiKey)
                .put(HttpHeader.HOST, this.config.ipAddress).put(HttpHeader.CONNECTION, "keep-alive"));
        return request;
    }

    private String decompressResponse(byte @Nullable [] compressed) throws DataFormatException {
        if (compressed == null || compressed.length == 0) {
            return "";
        }
        String uncompressed = new String(compressed, StandardCharsets.UTF_8).stripLeading();
        if (uncompressed.startsWith("\uFEFF")) {
            uncompressed = uncompressed.substring(1).stripLeading();
        }
        if (uncompressed.startsWith("<")) {
            return normalizeXml(uncompressed);
        }

        try {
            return normalizeXml(inflate(compressed, true));
        } catch (DataFormatException rawDeflateException) {
            try {
                return normalizeXml(inflate(compressed, false));
            } catch (DataFormatException zlibException) {
                zlibException.addSuppressed(rawDeflateException);
                throw zlibException;
            }
        }
    }

    private static String inflate(byte[] compressed, boolean nowrap) throws DataFormatException {
        Inflater inflater = new Inflater(nowrap);
        try {
            inflater.setInput(compressed);
            ByteArrayOutputStream output = new ByteArrayOutputStream(compressed.length * 2);
            byte[] buffer = new byte[4096];
            while (!inflater.finished()) {
                int length = inflater.inflate(buffer);
                if (length > 0) {
                    output.write(buffer, 0, length);
                } else if (inflater.needsInput() || inflater.needsDictionary()) {
                    throw new DataFormatException("Compressed XML response ended before the stream was complete");
                } else {
                    throw new DataFormatException("Unable to make progress while decompressing the XML response");
                }
            }
            return output.toString(StandardCharsets.UTF_8);
        } finally {
            inflater.end();
        }
    }

    static String normalizeXml(String xml) {
        String normalizedXml = xml.stripLeading();
        if (normalizedXml.startsWith("\uFEFF")) {
            normalizedXml = normalizedXml.substring(1).stripLeading();
        }
        return Jsoup.parse(normalizedXml).body().toString().replace("<body>", "").replace("</body>", "").strip();
    }

    /**
     *
     */
    public synchronized boolean isConnected() {
        String state = this.client.getState();
        return "STARTED".equals(state);
    }

    /**
     * 
     */
    public synchronized void close() {
        this.isClosed = true;
        try {
            stopClient();
        } catch (Exception e) {
            logger.error("Couldn't close HttpClient! Exception: {}", e.toString());
        }
    }
}
