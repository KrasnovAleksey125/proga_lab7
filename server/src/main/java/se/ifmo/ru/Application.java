package se.ifmo.ru;

import se.ifmo.ru.command.Command;
import se.ifmo.ru.core.CommandRegistry;
import se.ifmo.ru.core.Invoker;
import se.ifmo.ru.core.Receiver;
import se.ifmo.ru.database.DatabaseManager;
import se.ifmo.ru.dto.Request;
import se.ifmo.ru.network.MultithreadedUdpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.Map;
import java.util.concurrent.ForkJoinPool;

public class Application {
    private static final Logger log = LoggerFactory.getLogger(Application.class);
    private final static int PORT = 6789;
    private static final int BUFFER_SIZE = 65535;
    private Receiver receiver;
    private Invoker invoker;
    private MultithreadedUdpServer udpServer;

    public void run(String[] args) {
        try {
            initialize(args);
            loadCollection();
            startCommandLoop();
        } catch (Exception e) {
            log.error("Fatal error in application", e);
        } finally {
            cleanup();
        }
    }

    private void initialize(String[] args) throws Exception {
        log.info("Initializing application...");

        udpServer = new MultithreadedUdpServer(PORT);
        udpServer.start();
        receiver = new Receiver(udpServer);

        CommandRegistry registry = new CommandRegistry(receiver);
        Map<String, Command> commands = registry.getCommands();
        receiver.setCommandRegistry(registry);

        invoker = new Invoker(commands);

        log.info("Application initialized successfully");
    }

    private void loadCollection() {
        log.info("Loading collection from database...");
        receiver.loadCollection();
        log.info("Collection loaded successfully");
    }

    private void startCommandLoop() {
        log.info("Starting command processing loop...");
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        ForkJoinPool readPool = udpServer.getReadPool();

        while (udpServer.isRunning()) {
            SocketAddress clientAddress;
            try {
                buffer.clear();
                DatagramChannel channel = udpServer.getChannel();
                clientAddress = channel.receive(buffer);

                if (clientAddress == null) continue;

                buffer.flip();
                byte[] receivedData = new byte[buffer.limit()];
                buffer.get(receivedData);

                // Обработка запроса в ForkJoinPool
                readPool.submit(() -> {
                    try {
                        Request request = (Request) receiver.deserialize(receivedData);
                        log.info("Received request: {} from {}", request.commandName(), clientAddress);
                        receiver.processRequest(request, clientAddress);
                    } catch (Exception e) {
                        log.error("Error processing request from {}", clientAddress, e);
                    }
                });

            } catch (Exception e) {
                log.error("Error in command loop", e);
            }
        }
    }

    private void cleanup() {
        log.info("Cleaning up application...");
        if (udpServer != null) {
            udpServer.stop();
        }
        DatabaseManager.closeDataSource();
        log.info("Application cleanup completed");
    }

    public static void main(String[] args) {
        new Application().run(args);
    }
}