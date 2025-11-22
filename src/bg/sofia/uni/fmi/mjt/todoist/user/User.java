package bg.sofia.uni.fmi.mjt.todoist.user;

import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.exceptions.InvalidPasswordException;
import bg.sofia.uni.fmi.mjt.todoist.exceptions.InvalidUsernameException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

public class User {

    private static final String VALID_USERNAME =
            "[\\w\\p{Punct}&&[^\"]]{4,32}";
    private static final String VALID_PASSWORD =
            "(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,32}";
    public static final String PASSWORD_HELP_MESSAGE =
            "Password should be between 8 and 32 characters long, "
                    + "should contain an uppercase "
                    + "and lowercase letter and a digit!";
    public static final String USERNAME_HELP_MESSAGE =
            "Your username should be between 4 and 32 characters long "
                    + "can contain letters, numbers "
                    + "and punctuation that's not quotation marks!";

    private final String username;
    private final String password; //TODO: DO NOT DO IT IN PLAIN TEXTzx
    /**
     * Tasks represented by a map, that's first mapped by name, then by date.
     */
    private final Map<String, Map<LocalDateTime, Task>> tasks;
    private final Map<String, Set<Task>> tasksByLabel;

    public User(String username, String password,
                Map<String, Map<LocalDateTime, Task>> tasks,
                Map<String, Set<Task>> tasksByLabel) {
        validateInput(username, password);

        this.username = username;
        this.password = password;
        this.tasks = Objects.requireNonNullElse(tasks, new HashMap<>());
        this.tasksByLabel =
                Objects.requireNonNullElse(tasksByLabel, new HashMap<>());
    }

    public User(String username, String password) {
        this(username, password, null, null);
    }

    private void validateInput(String username, String password) {
        if (!isValidUsername(username)) {
            throw new InvalidUsernameException(USERNAME_HELP_MESSAGE);
        }
        if (!isValidPassword(password)) {
            throw new InvalidPasswordException(PASSWORD_HELP_MESSAGE);
        }
    }

    private boolean isValidPassword(String password) {
        Pattern pattern = Pattern.compile(VALID_PASSWORD);
        return pattern.matcher(password).matches();
    }

    private boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }
        Pattern pattern = Pattern.compile(VALID_USERNAME);
        return pattern.matcher(username).matches();
    }

    public String getUsername() {
        return username;
    }

    public Map<String, Map<LocalDateTime, Task>> getTasks() {
        return Collections.unmodifiableMap(tasks);
    }

    public Map<String, Set<Task>> getTasksByLabel() {
        return Collections.unmodifiableMap(tasksByLabel);
    }

    public String addTask(Task task) {
        if (tasks.containsKey(task.getName())
                && tasks.get(task.getName()).containsKey(task.getDate())) {
            return "Such task already exists!";
        }

        tasks.putIfAbsent(task.getName(), new HashMap<>());
        tasks.get(task.getName()).put(task.getDate(), task);

        if (task.getLabel() != null) {
            tasksByLabel.putIfAbsent(task.getLabel(), new HashSet<>());
            tasksByLabel.get(task.getLabel()).add(task);
        }

        return "Successfully added " + task + "!";
    }

    public Task getTask(String name, LocalDateTime date) {
        if (tasks.containsKey(name)) {
            return tasks.get(name).get(date);
        }
        return null;
    }

    public Task getTask(String name) {
        return getTask(name, null);
    }

    public Task getTask(Task task) {
        return getTask(task.getName(), task.getDate());
    }

    public boolean updateTaskDate(Task task, LocalDateTime date) {
        Task myTask = getTask(task);
        if (myTask == null) {
            return false;
        }

        removeTask(myTask.getName(), myTask.getDate());
        myTask.setDate(date);
        addTask(myTask);
        return true;
    }

    public boolean updateTaskDueDate(Task task, LocalDateTime dueDate) {
        Task myTask = getTask(task);
        return myTask != null && myTask.setDueDate(dueDate);
    }

    public boolean updateTaskDescription(Task task, String description) {
        Task myTask = getTask(task);
        return myTask != null && myTask.setDescription(description);
    }

    public boolean updateTaskLabel(Task task, String label) {
        Task myTask = getTask(task);
        if (myTask == null) {
            return false;
        }

        if (!myTask.getLabel().equals(label)) {
            changeTaskLabel(label, myTask);
            return true;
        } else {
            return false;
        }
    }

    public boolean updateTaskFinishedStatus(Task task, boolean status) {
        Task myTask = getTask(task);
        return myTask != null && myTask.setFinished(status);
    }

    private void changeTaskLabel(String label, Task task) {
        if (task.getLabel() != null) {
            tasksByLabel.get(task.getLabel()).remove(task);
        }

        task.setLabel(label);

        if (task.getLabel() != null) {
            tasksByLabel.putIfAbsent(task.getLabel(), new HashSet<>());
            tasksByLabel.get(task.getLabel()).add(task);
        }
    }

    public boolean removeTask(String name, LocalDateTime date) {
        Task task = getTask(name, date);
        if (task != null) {
            tasks.get(name).remove(date);
            if (tasks.get(name).isEmpty()) {
                tasks.remove(name);
            }
            tasksByLabel.get(task.getLabel()).remove(task);
            return true;
        }
        return false;
    }

    public boolean addLabel(String label) {
        return label != null
                && tasksByLabel.putIfAbsent(label, new HashSet<>()) == null;
    }

    public boolean deleteLabel(String label) {
        if (tasksByLabel.containsKey(label)) {
            for (Task task : tasksByLabel.get(label)) {
                tasksByLabel.get(task.getLabel()).remove(task);
                task.setLabel(null);
                tasksByLabel.get(task.getLabel()).add(task);
            }
            return tasksByLabel.remove(label) != null;
        }
        return false;
    }

    public List<String> getLabels() {
        return new ArrayList<>(tasksByLabel.keySet());
    }

    public Set<Task> getTasksByLabel(String label) {
        return tasksByLabel.get(label);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof User user)) {
            return false;
        }
        return Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(username);
    }

    @Override
    public String toString() {
        return username;
    }
}
