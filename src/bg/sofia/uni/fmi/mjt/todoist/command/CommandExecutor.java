package bg.sofia.uni.fmi.mjt.todoist.command;

import bg.sofia.uni.fmi.mjt.todoist.collaboration.Collaboration;
import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.exceptions.InvalidPasswordException;
import bg.sofia.uni.fmi.mjt.todoist.exceptions.InvalidUsernameException;
import bg.sofia.uni.fmi.mjt.todoist.storage.Collaborations;
import bg.sofia.uni.fmi.mjt.todoist.storage.Storage;
import bg.sofia.uni.fmi.mjt.todoist.storage.fileusage.StorageFileUsage;
import bg.sofia.uni.fmi.mjt.todoist.storage.Users;
import bg.sofia.uni.fmi.mjt.todoist.user.User;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class CommandExecutor {

    private static final String INVALID_ARGS_COUNT_MESSAGE_FORMAT =
            "Invalid count of arguments: \"%s\" expects %d arguments.";
    private static final String INVALID_ARGUMENT_HELP =
            "\"%s\" is an invalid argument for \"%s\". "
                    + "Use help to learn about the function.";
    private static final String MISSING_REQUIRED_ARGUMENT =
            "The required arguments have not been entered for command \"%s\"";
    private static final String TASK_NOT_FOUND =
            "Cannot find a task by the name of %s";
    private static final String COLLABORATION_NOT_FOUND =
            "Cannot find a collaboration by the name of %s";

    private static final String COLLABORATIONS_FILE = "collaborations.json";
    private static final String USERS_FILE = "users.json";

    private final Storage<Collaboration,
            Map<User, Map<String, Collaboration>>> collaborations;
    private final Storage<User, Map<String, User>> users;

    public CommandExecutor() throws IOException {
        this.collaborations =
                new Collaborations(getFilePath(COLLABORATIONS_FILE));
        this.users = new Users(getFilePath(USERS_FILE));
    }

    public CommandExecutor(
            Storage<Collaboration,
                    Map<User, Map<String, Collaboration>>> collaborations,
                           Storage<User, Map<String, User>> users)
            throws IOException {
        this.users =
                Objects.requireNonNullElse(users,
                        new Users(getFilePath(USERS_FILE)));
        this.collaborations =
                Objects.requireNonNullElse(collaborations,
                        new Collaborations(getFilePath(COLLABORATIONS_FILE)));
    }

    public void quit() throws IOException {
        Map<String, User> usersMap = users.getFullData();
        Map<User, Map<String, Collaboration>> collaborationsMap =
                collaborations.getFullData();
        StorageFileUsage.exportToFile(
                getFilePath(COLLABORATIONS_FILE), collaborationsMap);
        StorageFileUsage.exportToFile(getFilePath(USERS_FILE), usersMap);
    }

    public String execute(Command cmd) {
        if (cmd == null) {
            return help();
        }
        String validationMessage = validateCommandArguments(cmd);
        if (validationMessage != null) {
            return validationMessage;
        }
        if (cmd.command() == CommandType.REGISTER
                || cmd.command() == CommandType.LOGIN) {
            if (cmd.user() != null) {
                return "You are already logged in.";
            }
        } else if (cmd.command() != CommandType.HELP) {
            if (cmd.user() == null) {
                return "You are not logged in.";
            }
        }

        return pickAndRunCommand(cmd);
    }

    private String pickAndRunCommand(Command cmd) {
        return switch (cmd.command()) {
            case HELP -> help();
            case REGISTER -> register(cmd);
            case LOGIN -> login(cmd);
            case ADD_TASK -> addTask(cmd);
            case UPDATE_TASK -> updateTask(cmd);
            case DELETE_TASK -> deleteTask(cmd);
            case GET_TASK -> getTask(cmd);
            case LIST_TASKS -> listTasks(cmd);
            case LIST_DASHBOARD -> listDashboard(cmd);
            case FINISH_TASK -> finishTask(cmd);
            case ADD_COLLABORATION -> addCollaboration(cmd);
            case DELETE_COLLABORATION -> deleteCollaboration(cmd);
            case LIST_COLLABORATIONS -> listCollaborations(cmd);
            case ADD_USER -> addUser(cmd);
            case ASSIGN_TASK -> assignTask(cmd);
            case LIST_USERS -> listUsers(cmd);
            case ADD_LABEL -> addLabel(cmd);
            case DELETE_LABEL -> deleteLabel(cmd);
            case LIST_LABELS -> listLabels(cmd);
            case LABEL_TASK -> labelTask(cmd);
        };
    }

    private String getFilePath(String endLocation) {
        Path path = Paths.get("");
        Path file = path.resolve(endLocation);
        return file.toAbsolutePath().toString();
    }

    private String help() {
        return """
                Commands (what is in { } is optional):
                register --username=<username> --password=<password>
                login --username=<username> --password=<password>
                add-task --name=<name> {--date=<date> --due-date=<due-date> --description=<description>}
                update-task --name=<name> {--date=<date> --due-date=<due-date> --description=<description>}
                delete-task --name=<task_name> {--date=<date>}
                get-task --name=<task_name> {--date=<date>}
                list-tasks {--completed=true --date=<date> --collaboration=<name> --label=<name>}
                list-dashboard
                finish-task --name=<name> {--date=<date>}
                add-collaboration --name=<name>
                delete-collaboration --name=<name>
                list-collaborations
                add-user --collaboration=<name> --user=<username>
                assign-task --collaboration=<name> --user=<username> --task=<name>
                list-users --collaboration=<name>
                add-label --name=<name>
                delete-label --name=<name>
                list-labels
                """;
    }

    private String register(Command cmd) {
        try {
            User user = createUser(cmd);
            if (users.add(user)) {
                return "User " + user.getUsername()
                        + " registered successfully.";
            } else {
                return "Such username already exists.";
            }
        } catch (InvalidUsernameException | InvalidPasswordException e) {
            return e.getMessage();
        }
    }

    private String login(Command cmd) {
        try {
            User user = createUser(cmd);
            User userInStorage = users.find(user);
            if (userInStorage == null) {
                return "Incorrect credentials.";
            } else {
                return "You have successfully logged in.";
            }
        } catch (InvalidUsernameException | InvalidPasswordException e) {
            return e.getMessage();
        }
    }

    private String addTask(Command cmd) {
        try {
            Task task = createTask(cmd);
            User user = users.find(cmd.user());
            return user.addTask(task);
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String updateTask(Command cmd) {
        try {
            Task task = createTaskForUpdate(cmd);
            User user = users.find(cmd.user());
            boolean updatedSuccessfully = false;
            for (CommandArgument argument : cmd.arguments()) {
                switch (argument.type()) {
                    case DATE -> updatedSuccessfully =
                            user.updateTaskDate(task,
                                    LocalDateTime.parse(
                                            argument.value(), Task.FORMATTER));
                    case DUE_DATE -> updatedSuccessfully =
                            user.updateTaskDueDate(task,
                                    LocalDateTime.parse(argument.value(),
                                            Task.FORMATTER));
                    case DESCRIPTION -> updatedSuccessfully =
                            user.updateTaskDescription(task, argument.value());
                    default -> { }
                }
            }
            return "Task " + task.getName() + " has "
                    + (updatedSuccessfully ? "" : "not ")
                    + "been updated successfully.";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String deleteTask(Command cmd) {
        try {
            Task task = createTask(cmd);
            User user = users.find(cmd.user());
            if (user.removeTask(task.getName(), task.getDate())) {
                return "Task " + task.getName() + " removed successfully.";
            } else {
                return String.format(TASK_NOT_FOUND, task.getName());
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String getTask(Command cmd) {
        try {
            Task task = createTask(cmd);
            User user = users.find(cmd.user());
            Task taskInStorage = user.getTask(task);
            if (taskInStorage == null) {
                return String.format(TASK_NOT_FOUND, task.getName());
            } else {
                return taskInStorage.toString();
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    //TODO
    private String listTasks(Command cmd) {
        return null;
    }

    private String listDashboard(Command cmd) {
        StringBuilder result = new StringBuilder();
        User user = users.find(cmd.user());
        int dayToday = LocalDateTime.now().getDayOfYear();
        int yearToday = LocalDate.now().getYear();

        for (var tasksMappedByName : user.getTasks().entrySet()) {
            for (var tasksMappedByDate
                    : tasksMappedByName.getValue().entrySet()) {
                LocalDateTime date = tasksMappedByDate.getKey();
                if (date != null && date.getDayOfYear() == dayToday
                        && date.getYear() == yearToday) {
                    result.append(tasksMappedByDate.getValue());
                    result.append("\t");
                }
            }
        }

        if (result.isEmpty()) {
            return "No tasks have been created today.";
        }
        return result.toString();
    }

    private String finishTask(Command cmd) {
        try {
            Task task = createTask(cmd);
            User user = users.find(cmd.user());

            if (user.updateTaskFinishedStatus(task, true)) {
                return "Task " + task.getName()
                        + " has been marked as finished.";
            } else {
                return "Marking as finished has failed on task "
                        + task.getName() + ".";
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String addCollaboration(Command cmd) {
        try {
            Collaboration collaboration = createCollaboration(cmd);
            if (collaborations.add(collaboration)) {
                return "Collaboration " + collaboration.getName()
                        + " added successfully.";
            } else {
                return "Collaboration " + collaboration.getName()
                        + " has already been added.";
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String deleteCollaboration(Command cmd) {
        try {
            Collaboration collaboration = createCollaboration(cmd);
            if (collaborations.remove(collaboration)) {
                return "Collaboration " + collaboration.getName()
                        + " deleted successfully.";
            } else {
                return String.format(
                        COLLABORATION_NOT_FOUND, collaboration.getName());
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    // TODO
    private String listCollaborations(Command cmd) {
        return null;
    }

    private String addUser(Command cmd) {
        try {
            Collaboration collaboration = createCollaboration(cmd);
            Collaboration collaborationInStorage =
                    collaborations.find(collaboration);
            User user = getReferenceToUser(cmd);
            if (collaborationInStorage == null) {
                return String.format(
                        COLLABORATION_NOT_FOUND, collaboration.getName());
            }
            if (user == null) {
                return "User not found.";
            }

            if (collaborationInStorage.addUser(user)) {
                return "User " + user.getUsername() + " added successfully to "
                        + collaboration.getName() + ".";
            } else {
                return "User " + user.getUsername()
                        + " has already been added to "
                        + collaboration.getName() + ".";
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String assignTask(Command cmd) {
        try {
            Collaboration collaboration = createCollaboration(cmd);
            Collaboration collaborationInStorage =
                    collaborations.find(collaboration);
            User user = getReferenceToUser(cmd);
            if (collaborationInStorage == null) {
                return String.format(
                        COLLABORATION_NOT_FOUND, collaboration.getName());
            }
            if (user == null) {
                return "User not found.";
            }
            Task task = getReferenceToTask(cmd);
            if (task == null) {
                return "Error creating task.";
            } else {
                if (collaborationInStorage.getCollaborators().contains(user)) {
                    collaborationInStorage.assignTask(task, user);
                    user.addTask(task);
                    return "Task " + task.getName() + " assigned successfully.";
                } else {
                    return "No such user has been assigned to collaborator role.";
                }
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String listUsers(Command cmd) {
        try {
            Collaboration collaboration = createCollaboration(cmd);
            Collaboration collaborationInStorage =
                    collaborations.find(collaboration);
            if (collaborationInStorage == null) {
                return String.format(
                        COLLABORATION_NOT_FOUND, collaboration.getName());
            }
            StringBuilder result = new StringBuilder();
            result.append("Collaborators: ");
            for (User collaborator
                    : collaborationInStorage.getCollaborators()) {
                result.append(collaborator);
                result.append(", ");
            }
            result.delete(result.length() - 2, result.length());
            return result.toString();
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String addLabel(Command cmd) {
        String label = getLabel(cmd, CommandArgumentType.NAME);
        if (label == null) {
            return String.format(MISSING_REQUIRED_ARGUMENT, cmd.command());
        } else {
            User user = users.find(cmd.user());
            if (user.addLabel(label)) {
                return "Label " + label + " added successfully.";
            } else {
                return "Label " + label + " has already been added.";
            }
        }
    }

    private String deleteLabel(Command cmd) {
        String label = getLabel(cmd, CommandArgumentType.NAME);
        if (label == null) {
            return String.format(MISSING_REQUIRED_ARGUMENT, cmd.command());
        } else {
            User user = users.find(cmd.user());
            if (user.deleteLabel(label)) {
                return "Label " + label + " removed successfully.";
            } else {
                return "Cannot find a label by the name of " + label;
            }
        }
    }

    private String listLabels(Command cmd) {
        User user = users.find(cmd.user());
        return "Labels: " + user.getLabels();
    }

    private String labelTask(Command cmd) {
        try {
            String label = getLabel(cmd, CommandArgumentType.LABEL);
            if (label == null) {
                return String.format(MISSING_REQUIRED_ARGUMENT, cmd.command());
            }
            Task task = createTask(cmd);
            User user = users.find(cmd.user());
            return "Task " + task.getName() + " has "
                    + (user.updateTaskLabel(task, label) ? "not " : "")
                    + "been updated successfully.";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private String validateCommandArguments(Command cmd) {
        int argumentsCount = cmd.arguments().size();

        if (argumentsCount < cmd.command().getMinArguments()
            || argumentsCount > cmd.command().getMaxArguments()) {
            return String.format(
                    INVALID_ARGS_COUNT_MESSAGE_FORMAT,
                    cmd.command(), argumentsCount);
        }

        return checkForRequiredArguments(cmd);
    }

    private String checkForRequiredArguments(Command cmd) {
        Set<CommandArgumentType> requiredArgumentTypes =
                cmd.command().getRequiredArgumentTypes();
        Set<CommandArgumentType> optionalArgumentTypes =
                cmd.command().getOptionalArgumentTypes();
        int coveredRequirements = 0;

        for (CommandArgument argument : cmd.arguments()) {
            CommandArgumentType type = argument.type();
            boolean isRequired = requiredArgumentTypes.contains(type);
            boolean isOptional = optionalArgumentTypes.contains(type);
            if (!isRequired && !isOptional) {
                return String.format(
                        INVALID_ARGUMENT_HELP, argument, cmd.command());
            }
            if (requiredArgumentTypes.contains(argument.type())) {
                coveredRequirements++;
            }
        }

        if (coveredRequirements < cmd.command().getMinArguments()) {
            return String.format(MISSING_REQUIRED_ARGUMENT, cmd.command());
        }
        return null;
    }

    private User createUser(Command cmd) {
        String username = null;
        String password = null;
        for (CommandArgument commandArgument : cmd.arguments()) {
            switch (commandArgument.type()) {
                case USERNAME -> username = commandArgument.value();
                case PASSWORD -> password = commandArgument.value();
                default -> { }
            }
        }
        return new User(username, password);
    }

    private Task createTask(Command cmd) {
        String name = null;
        LocalDateTime date = null;
        LocalDateTime dueDate = null;
        String description = null;
        for (CommandArgument commandArgument : cmd.arguments()) {
            switch (commandArgument.type()) {
                case NAME -> name = commandArgument.value();
                case DATE -> date =
                        LocalDateTime.parse(commandArgument.value(),
                                Task.FORMATTER);
                case DUE_DATE -> dueDate =
                        LocalDateTime.parse(commandArgument.value(),
                                Task.FORMATTER);
                case DESCRIPTION -> description = commandArgument.value();
                default -> { }
            }
        }
        return new Task(name, date, dueDate, description);
    }

    private Task createTaskForUpdate(Command cmd) {
        String name = null;
        // in case where you are given only name and date
        boolean createOnlyByName = false;
        if (cmd.arguments().size() == 2) {
            for (CommandArgument commandArgument : cmd.arguments()) {
                switch (commandArgument.type()) {
                    case NAME -> name = commandArgument.value();
                    case DATE -> createOnlyByName = true;
                    default -> { }
                }
            }
        }
        return createOnlyByName ? new Task(name) : createTask(cmd);
    }

    private Collaboration createCollaboration(Command cmd) {
        String name = null;
        for (CommandArgument commandArgument : cmd.arguments()) {
            if (commandArgument.type() == CommandArgumentType.NAME
                    || commandArgument.type()
                    == CommandArgumentType.COLLABORATION) {
                name = commandArgument.value();
            }
        }
        return new Collaboration(name, cmd.user());
    }

    private User getReferenceToUser(Command cmd) {
        for (CommandArgument argument : cmd.arguments()) {
            if (argument.type() == CommandArgumentType.USER) {
                return users.find(new User(argument.value(), "Fak3Pass"));
            }
        }
        return null;
    }

    private Task getReferenceToTask(Command cmd) {
        for (CommandArgument argument : cmd.arguments()) {
            if (argument.type() == CommandArgumentType.TASK) {
                return new Task(argument.value());
            }
        }
        return null;
    }

    private String getLabel(Command cmd, CommandArgumentType type) {
        for (CommandArgument commandArgument : cmd.arguments()) {
            if (commandArgument.type() == type) {
                return commandArgument.value();
            }
        }
        return null;
    }
}
