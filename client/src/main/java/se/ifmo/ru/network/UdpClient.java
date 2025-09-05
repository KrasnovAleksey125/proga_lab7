package se.ifmo.ru.network;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.Arrays;

public class UdpClient {
    private final static int TIMEOUT = 3000;
    private final static int RETRY_INTERVAL = 500;
    private final static int MAX_RETRIES = 5;
    private DatagramChannel channel;
    private SocketAddress serverAddress;
    private final String host;
    private final int port;

    public UdpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        channel = DatagramChannel.open();
        channel.configureBlocking(false);
        channel.bind(new InetSocketAddress("127.0.0.1", 0));
        serverAddress = new InetSocketAddress(host, port);
    }

    public byte[] sendWithRetry(byte[] data) throws IOException, InterruptedException {
        ByteBuffer buffer = ByteBuffer.wrap(data);

        int attempts = 0;
        long startTime = System.currentTimeMillis();

        while (attempts < MAX_RETRIES) {
            buffer.rewind();
            channel.send(buffer, serverAddress);
            attempts++;

            byte[] response = waitForResponse();
            if (response != null && response.length != 0) {
                return response;
            }

            if (System.currentTimeMillis() - startTime > TIMEOUT) {
                throw new IOException("Таймаут ожидания ответа от сервера");
            }
            Thread.sleep(RETRY_INTERVAL);
        }
        throw new IOException("Превышено максимальное число попыток отправки");
    }

    public byte[] waitForResponse() throws IOException {
        ByteBuffer responseBuffer = ByteBuffer.allocate(65535);
        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < TIMEOUT) {
            SocketAddress sender = channel.receive(responseBuffer);
            if (sender != null) {
                responseBuffer.flip();
                byte[] received = new byte[responseBuffer.remaining()];
                responseBuffer.get(received);
                return received;
            }
            try {
                Thread.sleep(50);
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }
}
