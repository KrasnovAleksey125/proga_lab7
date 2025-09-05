package se.ifmo.ru.network;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicBoolean;

public class MultithreadedUdpServer {
    private static final Logger logger = LoggerFactory.getLogger(MultithreadedUdpServer.class);
    private final int port;
    private DatagramChannel channel;
    private final AtomicBoolean running = new AtomicBoolean(false);
    
    // ForkJoinPool для многопоточного чтения запросов
    private final ForkJoinPool readPool = new ForkJoinPool();
    // CachedThreadPool для многопоточной отправки ответов
    private final ExecutorService sendPool = Executors.newCachedThreadPool();
    
    public MultithreadedUdpServer(int port) {
        this.port = port;
    }
    
    public void start() throws IOException {
        if (running.get()) {
            logger.warn("Server is already running");
            return;
        }
        
        channel = DatagramChannel.open();
        channel.configureBlocking(false);
        channel.socket().bind(new InetSocketAddress(port));
        running.set(true);
        
        logger.info("Multithreaded UDP server started on port {}", port);
    }
    
    public void stop() {
        if (!running.get()) {
            return;
        }
        
        running.set(false);
        
        try {
            if (channel != null) {
                channel.close();
            }
        } catch (IOException e) {
            logger.error("Error closing channel", e);
        }
        
        readPool.shutdown();
        sendPool.shutdown();
        
        logger.info("Multithreaded UDP server stopped");
    }
    
    public DatagramChannel getChannel() {
        return channel;
    }
    
    public boolean isRunning() {
        return running.get();
    }
    
    public ForkJoinPool getReadPool() {
        return readPool;
    }
    
    public ExecutorService getSendPool() {
        return sendPool;
    }
    
    public void sendResponse(byte[] data, SocketAddress clientAddress) {
        sendPool.submit(() -> {
            try {
                ByteBuffer buffer = ByteBuffer.wrap(data);
                channel.send(buffer, clientAddress);
                logger.debug("Response sent to {}", clientAddress);
            } catch (IOException e) {
                logger.error("Error sending response to {}", clientAddress, e);
            }
        });
    }
}
