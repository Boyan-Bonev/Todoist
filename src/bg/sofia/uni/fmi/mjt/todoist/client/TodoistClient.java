package bg.sofia.uni.fmi.mjt.todoist.client;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.Scanner;

public class TodoistClient {

    private static final int SERVER_PORT = 7777;
    private static final String SERVER_HOST = "localhost";
    private static final int BUFFER_SIZE = 1024;

    private static final ByteBuffer buffer =
            ByteBuffer.allocateDirect(BUFFER_SIZE);

    public static void main(String[] args) {
        try (SocketChannel socketChannel = SocketChannel.open();
             Scanner scanner = new Scanner(System.in)) {
            socketChannel.connect(
                    new InetSocketAddress(SERVER_HOST, SERVER_PORT));

            System.out.println("Connected to the server.");

            while (true) {
                System.out.print("Enter message: ");
                String message = scanner.nextLine();
                if ("quit".equals(message)) {
                    break;
                }

                System.out.println("Sending message <"
                        + message + "> to the server...");
                write(socketChannel, message);

                System.out.println("The server replied:\n"
                        + read(socketChannel));
            }
        } catch (IOException e) {
            throw new RuntimeException(
                    "There is a problem with the network communication", e);
        }
    }

    private static void write(
            SocketChannel socketChannel, String message)
            throws IOException {
        buffer.clear(); // switch to writing mode
        buffer.put(message.getBytes()); // buffer fill
        buffer.flip(); // switch to reading mode
        socketChannel.write(buffer); // buffer drain
    }

    private static String read(SocketChannel socketChannel) throws IOException {

        buffer.clear(); // switch to writing mode
        socketChannel.read(buffer); // buffer fill
        buffer.flip(); // switch to reading mode

        byte[] byteArray = new byte[buffer.remaining()];
        buffer.get(byteArray);
        return new String(byteArray, "UTF-8"); // buffer drain
    }
}
