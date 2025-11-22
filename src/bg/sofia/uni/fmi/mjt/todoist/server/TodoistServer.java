package bg.sofia.uni.fmi.mjt.todoist.server;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import bg.sofia.uni.fmi.mjt.todoist.command.Command;
import bg.sofia.uni.fmi.mjt.todoist.command.CommandArgument;
import bg.sofia.uni.fmi.mjt.todoist.command.CommandArgumentType;
import bg.sofia.uni.fmi.mjt.todoist.command.CommandCreator;
import bg.sofia.uni.fmi.mjt.todoist.command.CommandExecutor;
import bg.sofia.uni.fmi.mjt.todoist.user.User;

public class TodoistServer {

    private static final int BUFFER_SIZE = 1024;
    private static final String HOST = "localhost";
    protected static final int SERVER_PORT = 7777;
    private static final int SLEEP_TIME = 500;

    private final CommandExecutor commandExecutor;

    private ServerSocketChannel serverSocketChannel;
    private final int port;
    private boolean isServerWorking;


    private ByteBuffer buffer;
    private Selector selector;

    private final Map<SocketChannel, User> users;

    // for the console input (quit or future command) and server
    private final ExecutorService masterThreads;
    private final ExecutorService workerThreads;

    public TodoistServer(int port, CommandExecutor commandExecutor) {
        this.port = port;
        this.commandExecutor = commandExecutor;
        users = new HashMap<>();
        masterThreads = Executors.newFixedThreadPool(2);
        workerThreads = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors());
    }

    public void start() {
        isServerWorking = true;
        submitConsoleThread();
        submitServerThread();
    }

    private void submitConsoleThread() {
        masterThreads.submit(() -> {
            try {
                Thread.sleep(SLEEP_TIME);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            Scanner scanner = new Scanner(System.in);
            while (isServerWorking) {
                if (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.equalsIgnoreCase("quit")) {
                        System.out.println("Shutting down server...");
                        isServerWorking = false;
                        try {
                            commandExecutor.quit();
                        } catch (IOException e) {
                            System.out.println("Error saving to file.");
                        }
                        try {
                            serverSocketChannel.close();
                            selector.close();
                        } catch (IOException e) {
                            System.out.println(
                                    "Error closing server: " + e.getMessage());
                        } finally {
                            masterThreads.shutdown();
                            workerThreads.shutdown();
                        }
                        break;
                    }
                }
            }
        });
    }

    private void submitServerThread() {
        masterThreads.submit(() -> {
            try (ServerSocketChannel serverSocketChannel =
                         ServerSocketChannel.open()) {
                this.serverSocketChannel = serverSocketChannel;
                initializeServerOnStart();
                while (isServerWorking) {
                    try {
                        int readyChannels = selector.select();
                        if (readyChannels == 0) {
                            continue;
                        }

                        Iterator<SelectionKey> keyIterator =
                                selector.selectedKeys().iterator();
                        while (keyIterator.hasNext()) {
                            SelectionKey key = keyIterator.next();
                            keyIterator.remove();
                            dealWithKey(key);
                        }
                    } catch (IOException e) {
                        System.out.println(
                                "Error occurred while "
                                        + "processing client request: "
                                        + e.getMessage());
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to start server: ", e);
            }
        });
    }

    private void dealWithKey(SelectionKey key) {
        try {
            if (key.isAcceptable()) {
                accept(selector, key);
            }

            if (key.isReadable()) {
                read(key);
            }
        } catch (IOException e) {
            System.out.println("Error handling client: "
                    + e.getMessage());
            try {
                key.cancel();
                if (key.channel() != null) {
                    key.channel().close();
                }
            } catch (IOException e1) {
                System.out.println("Error closing channel: "
                        + e1.getMessage());
            }
        }
    }

    private void read(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        User user = users.get(clientChannel);
        String clientInput;
        try {
            clientInput = getClientInput(clientChannel);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Error reaching client's input: ", e);
        }
        System.out.println(clientInput);
        if (clientInput == null) {
            key.cancel();
            return;
        }
        Command command = CommandCreator.newCommand(user, clientInput);
        String output = commandExecutor.execute(command);
        if (output.contains("successfully logged in")) {
            addUser(command, clientChannel);
        }
        try {
            writeClientOutput(clientChannel, output);
        } catch (IOException e) {
            throw new UncheckedIOException("Error writing to client: ", e);
        }
    }

    private void initializeServerOnStart() throws IOException {
        selector = Selector.open();
        configureServerSocketChannel(serverSocketChannel, selector);
        buffer = ByteBuffer.allocate(BUFFER_SIZE);
        isServerWorking = true;
    }

    private void configureServerSocketChannel(
            ServerSocketChannel channel, Selector selector)
            throws IOException {
        channel.bind(new InetSocketAddress(HOST, this.port));
        channel.configureBlocking(false);
        channel.register(selector, SelectionKey.OP_ACCEPT);
    }

    private String getClientInput(SocketChannel clientChannel)
            throws IOException {
        buffer.clear();

        int readBytes = clientChannel.read(buffer);
        if (readBytes < 0) {
            clientChannel.close();
            users.remove(clientChannel);
            return null;
        }

        buffer.flip();

        byte[] clientInputBytes = new byte[buffer.remaining()];
        buffer.get(clientInputBytes);

        return new String(clientInputBytes, StandardCharsets.UTF_8);
    }

    private void writeClientOutput(SocketChannel clientChannel, String output)
            throws IOException {
        byte[] outputBytes = output.getBytes();
        ByteBuffer buffer = ByteBuffer.wrap(outputBytes);

        while (buffer.hasRemaining()) {
            int bytesWritten = clientChannel.write(buffer);
            if (bytesWritten < 0) {
                System.out.println("Client disconnected during write.");
                clientChannel.close();
                return;
            }
        }
    }

    private void accept(Selector selector, SelectionKey key)
            throws IOException {
        ServerSocketChannel sockChannel = (ServerSocketChannel) key.channel();
        SocketChannel accept = sockChannel.accept();

        accept.configureBlocking(false);
        accept.register(selector, SelectionKey.OP_READ);
    }

    private void addUser(Command command, SocketChannel clientChannel) {
        String username = null;
        String password = null;
        for (CommandArgument argument : command.arguments()) {
            if (argument.type() == CommandArgumentType.USERNAME) {
                username = argument.value();
            }
            if (argument.type() == CommandArgumentType.PASSWORD) {
                password = argument.value();
            }
        }
        users.put(clientChannel, new User(username, password));
    }
}