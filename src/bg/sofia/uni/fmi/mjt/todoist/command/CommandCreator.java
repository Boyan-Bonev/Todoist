package bg.sofia.uni.fmi.mjt.todoist.command;

import bg.sofia.uni.fmi.mjt.todoist.user.User;

import java.util.HashSet;
import java.util.Set;

public class CommandCreator {
    private static Set<CommandArgument> getCommandArguments(String[] tokens) {
        Set<CommandArgument> arguments = new HashSet<>();

        for (int i = 1; i < tokens.length; i++) {
            if (!tokens[i].isEmpty()) {
                CommandArgument argument = buildCommandArgument(tokens[i]);
                if (argument == null) {
                    return null;
                }
                arguments.add(argument);
            }
        }
        return arguments;
    }

    public static Command newCommand(User user, String clientInput) {
        if (clientInput == null || clientInput.isEmpty()) {
            return null;
        }
        String[] splitInput = clientInput.split(" ");
        if (splitInput.length == 0) {
            return null;
        }
        CommandType commandType = CommandType.getCommandType(splitInput[0]);
        Set<CommandArgument> arguments =
                CommandCreator.getCommandArguments(splitInput);
        if (commandType == null || arguments == null) {
            return null;
        }

        return new Command(commandType, user, arguments);
    }

    private static CommandArgument buildCommandArgument(String fullArgument) {
        String[] argumentSplit = fullArgument.split("=");
        if (argumentSplit.length == 2) {
            return createCommandArgumentWithNoEquals(argumentSplit);
        } else if (argumentSplit.length > 2) {
            return createCommandArgumentWithEquals(argumentSplit);
        } else {
            return null;
        }
    }

    private static CommandArgument createCommandArgumentWithNoEquals(
            String[] argumentSplit) {
        CommandArgumentType type =
                CommandArgumentType.getCommandArgumentType(
                        argumentSplit[0].substring(2));
        if (type == null) {
            return null;
        }
        return new CommandArgument(type, argumentSplit[1]);
    }

    private static CommandArgument createCommandArgumentWithEquals(
            String[] argumentSplit) {
        CommandArgumentType type =
                CommandArgumentType.getCommandArgumentType(
                        argumentSplit[0].substring(2));
        if (type == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int j = 1; j < argumentSplit.length; j++) {
            builder.append(argumentSplit[j]);
            builder.append("=");
        }
        builder.deleteCharAt(builder.length() - 1);
        return new CommandArgument(type, builder.toString());
    }
}
