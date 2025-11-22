package bg.sofia.uni.fmi.mjt.todoist.command;

public enum CommandArgumentType {
    USERNAME("username"),
    PASSWORD("password"),
    NAME("name"),
    DATE("date"),
    DUE_DATE("due-date"),
    DESCRIPTION("description"),
    COMPLETED("completed"),
    USER("user"),
    TASK("task"),
    COLLABORATION("collaboration"),
    LABEL("label");

    private final String value;

    CommandArgumentType(String value) {
        this.value = value;
    }

    public static CommandArgumentType getCommandArgumentType(String argument) {
        for (CommandArgumentType type : CommandArgumentType.values()) {
            if (type.value.equals(argument)) {
                return type;
            }
        }
        return null;
    }
}
