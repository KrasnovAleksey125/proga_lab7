package se.ifmo.ru.network;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.logging.Logger;

public class UdpServer {
    private static final Logger log = Logger.getLogger(UdpServer.class.getName());

    private final int port;
    private DatagramChannel channel;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UdpServer(int port) {
        this.port = port;
    }

    public DatagramChannel getChannel() {
        return channel;
    }

    public void start() {
        try {
            channel = DatagramChannel.open();
            channel.bind(new InetSocketAddress(port));
            channel.configureBlocking(true);
            log.info("Сервер запущен на порту " + port);
        } catch (IOException e) {
            log.severe("Ошибка при запуске сервера: " + e.getMessage());
        }
    }

    public void sendResponse(byte[] requestData, SocketAddress clientAddress) {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(requestData);
            DatagramChannel channel = getChannel();
            if (channel != null && channel.isOpen()) {
                channel.send(buffer, clientAddress);
            }
            log.info("Ответ успешно отправлен клиенту: " + clientAddress);
        } catch (IOException e) {
            log.severe("Ошибка при отправке ответа клиенту: " + e.getMessage());
        }
    }

}
