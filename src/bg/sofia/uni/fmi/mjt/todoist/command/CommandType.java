package bg.sofia.uni.fmi.mjt.todoist.command;

import java.util.HashSet;
import java.util.Set;

public enum CommandType {
    HELP("help", 0, 0,
            new HashSet<>(), new HashSet<>()),
    REGISTER("register", 2, 2,
            Set.of(CommandArgumentType.USERNAME, CommandArgumentType.PASSWORD),
            new HashSet<>()),
    LOGIN("login", 2, 2,
            Set.of(CommandArgumentType.USERNAME, CommandArgumentType.PASSWORD),
            new HashSet<>()),
    ADD_TASK("add-task", 1, 4,
            Set.of(CommandArgumentType.NAME),
            Set.of(CommandArgumentType.DATE, CommandArgumentType.DUE_DATE,
                    CommandArgumentType.DESCRIPTION)),
    UPDATE_TASK("update-task", 2, 3,
            Set.of(CommandArgumentType.NAME,
                    CommandArgumentType.DATE, CommandArgumentType.DUE_DATE,
                    CommandArgumentType.DESCRIPTION),
            Set.of(CommandArgumentType.DATE, CommandArgumentType.DUE_DATE,
                    CommandArgumentType.DESCRIPTION)),
    DELETE_TASK("delete-task", 1, 2,
            Set.of(CommandArgumentType.NAME),
            Set.of(CommandArgumentType.DATE)),
    GET_TASK("get-task", 1, 2,
            Set.of(CommandArgumentType.NAME),
            Set.of(CommandArgumentType.DATE)),
    LIST_TASKS("list-tasks", 0, 1,
            new HashSet<>(),
            Set.of(CommandArgumentType.DATE, CommandArgumentType.COMPLETED,
                    CommandArgumentType.COLLABORATION,
                    CommandArgumentType.LABEL)),
    LIST_DASHBOARD("list-dashboard", 0, 0,
            new HashSet<>(), new HashSet<>()),
    FINISH_TASK("finish-task", 1, 2,
            Set.of(CommandArgumentType.NAME),
            Set.of(CommandArgumentType.DATE)),
    ADD_COLLABORATION("add-collaboration", 1, 1,
            Set.of(CommandArgumentType.NAME), new HashSet<>()),
    DELETE_COLLABORATION("delete-collaboration", 1, 1,
            Set.of(CommandArgumentType.NAME), new HashSet<>()),
    LIST_COLLABORATIONS("list-collaborations", 0, 0,
            new HashSet<>(), new HashSet<>()),
    ADD_USER("add-user", 2, 2,
            Set.of(CommandArgumentType.COLLABORATION, CommandArgumentType.USER),
            new HashSet<>()),
    ASSIGN_TASK("assign-task", 3, 3,
            Set.of(CommandArgumentType.COLLABORATION, CommandArgumentType.USER,
                    CommandArgumentType.TASK), new HashSet<>()),
    LIST_USERS("list-users", 1, 1,
            Set.of(CommandArgumentType.COLLABORATION), new HashSet<>()),
    ADD_LABEL("add-label", 1, 2,
            Set.of(CommandArgumentType.NAME),
            Set.of(CommandArgumentType.DATE)),
    DELETE_LABEL("delete-label", 1, 1,
            Set.of(CommandArgumentType.NAME), new HashSet<>()),
    LIST_LABELS("list-labels", 0, 0,
            new HashSet<>(), new HashSet<>()),
    LABEL_TASK("label-task", 2, 3,
            Set.of(CommandArgumentType.NAME, CommandArgumentType.LABEL),
            Set.of(CommandArgumentType.DATE));

    private final String command;
    private final int minArguments;
    private final int maxArguments;
    private final Set<CommandArgumentType> requiredArgumentTypes;
    private final Set<CommandArgumentType> optionalArgumentTypes;

    CommandType(String command, int minArguments, int maxArguments,
                Set<CommandArgumentType> requiredArgumentTypes,
                Set<CommandArgumentType> optionalArgumentTypes) {
        this.command = command;
        this.minArguments = minArguments;
        this.maxArguments = maxArguments;
        this.requiredArgumentTypes = requiredArgumentTypes;
        this.optionalArgumentTypes = optionalArgumentTypes;
    }

    public int getMaxArguments() {
        return maxArguments;
    }

    public int getMinArguments() {
        return minArguments;
    }

    public String getCommand() {
        return command;
    }

    public Set<CommandArgumentType> getRequiredArgumentTypes() {
        return requiredArgumentTypes;
    }

    public Set<CommandArgumentType> getOptionalArgumentTypes() {
        return optionalArgumentTypes;
    }

    public static CommandType getCommandType(String command) {
        for (CommandType type : CommandType.values()) {
            if (type.getCommand().equals(command)) {
                return type;
            }
        }
        return null;
    }
}
