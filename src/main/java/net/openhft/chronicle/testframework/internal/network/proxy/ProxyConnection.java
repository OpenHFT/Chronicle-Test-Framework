/*
 * Copyright 2013-2026 chronicle.software; SPDX-License-Identifier: Apache-2.0
 */
package net.openhft.chronicle.testframework.internal.network.proxy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Closeable;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.channels.spi.SelectorProvider;

import static net.openhft.chronicle.testframework.CloseableUtil.closeQuietly;
import static net.openhft.chronicle.testframework.ThreadUtil.pause;

/**
 * Handles a single proxied socket connection.
 *
 * <p>When {@link #run()} is invoked an outbound channel is opened to the
 * supplied remote address. Bytes read from either side are written to the
 * other while traffic forwarding is enabled. Traffic may be paused with
 * {@link #stopForwardingTraffic()} without closing the sockets.
 *
 * <p>Invoking {@link #close()} stops the run loop and waits for it to finish so
 * that both channels are closed cleanly. Completion is also published if the
 * run loop fails with an unchecked exception or error.
 */
public class ProxyConnection implements Closeable, Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProxyConnection.class);

    private final SocketChannel inboundChannel;
    private final InetSocketAddress remoteAddress;
    private final ByteBuffer byteBuffer = ByteBuffer.allocate(1024);
    private volatile boolean running = true;
    private volatile boolean finished = false;
    private volatile boolean forwardingTraffic = true;

    /**
     * Create a new proxy connection.
     *
     * @param inboundChannel The accepted client channel, closed when the run loop terminates
     * @param remoteAddress  Upstream host and port to connect to
     */

    public ProxyConnection(SocketChannel inboundChannel, InetSocketAddress remoteAddress) {
        this.inboundChannel = inboundChannel;
        this.remoteAddress = remoteAddress;
    }

    @Override
    public void run() {
        running = true;
        try (final SocketChannel outboundChannel = SelectorProvider.provider().openSocketChannel()) {
            outboundChannel.configureBlocking(true);
            outboundChannel.connect(remoteAddress);
            LOGGER.info("Established connection between {} and {}",
                    inboundChannel.socket().getRemoteSocketAddress(), outboundChannel.socket().getRemoteSocketAddress());
            outboundChannel.configureBlocking(false);
            inboundChannel.configureBlocking(false);
            while (running) {
                if (forwardingTraffic) {
                    relayTraffic(inboundChannel, outboundChannel);
                    relayTraffic(outboundChannel, inboundChannel);
                } else {
                    pause(10);
                }
            }
            LOGGER.info("Terminating connection between {} and {}",
                    inboundChannel.socket().getRemoteSocketAddress(), outboundChannel.socket().getRemoteSocketAddress());
        } catch (IOException e) {
            LOGGER.error("Connection failed", e);
        } finally {
            try {
                closeQuietly(inboundChannel);
            } finally {
                finished = true;
            }
        }
    }

    @SuppressWarnings("java:S1905")
    private void relayTraffic(SocketChannel sourceChannel, SocketChannel destinationChannel) throws IOException {
        // Bind to the Java 8 signatures even when compiled on a newer JDK.
        ((Buffer) byteBuffer).clear();
        int read = sourceChannel.read(byteBuffer);
        if (read > 0) {
            ((Buffer) byteBuffer).flip();
            destinationChannel.write(byteBuffer);
        }
    }

    @Override
    public void close() throws IllegalStateException {
        running = false;
        while (!finished) {
            pause(10);
        }
    }

    public boolean isFinished() {
        return finished;
    }

    public void stopForwardingTraffic() {
        forwardingTraffic = false;
    }
}
