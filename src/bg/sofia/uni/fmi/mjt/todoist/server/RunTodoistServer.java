package bg.sofia.uni.fmi.mjt.todoist.server;

import bg.sofia.uni.fmi.mjt.todoist.command.CommandExecutor;

import java.io.IOException;

public class RunTodoistServer {

    public static void main(String[] args)
            throws IOException {
        TodoistServer server = new TodoistServer(
                TodoistServer.SERVER_PORT, new CommandExecutor());
        server.start();
    }
}
