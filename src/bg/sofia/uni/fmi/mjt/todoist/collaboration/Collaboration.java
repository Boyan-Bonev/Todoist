package bg.sofia.uni.fmi.mjt.todoist.collaboration;

import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.user.User;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Collaboration {

    private final String name;
    private final User creator;
    private final Set<User> collaborators;
    private final Map<User, Task> tasks; // tasks and their assignees

    public Collaboration(String name, User creator,
                         Set<User> collaborators, Map<User, Task> tasks) {
        validateInput(name, creator);

        this.name = name;
        this.creator = creator;
        this.collaborators =
                Objects.requireNonNullElse(collaborators, new HashSet<>());
        if (collaborators == null) {
            this.collaborators.add(creator);
        }
        this.tasks = Objects.requireNonNullElse(tasks, new HashMap<>());
    }

    public Collaboration(String name, User creator) {
        this(name, creator, null, null);
    }

    private void validateInput(String name, User creator) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty!");
        }
        if (creator == null) {
            throw new IllegalArgumentException("Creator cannot be null!");
        }
    }

    public String getName() {
        return name;
    }

    public User getCreator() {
        return creator;
    }

    public Set<User> getCollaborators() {
        return Collections.unmodifiableSet(collaborators);
    }

    public Map<User, Task> getTasks() {
        return Collections.unmodifiableMap(tasks);
    }

    /**
     * Assigns the task to the given user.
     *
     * @param task - task to be assigned.
     * @param user - user whose responsibility is to do the task.
     * @throws IllegalArgumentException if the user or task is null.
     * @return true if it successfully assigns it or false if the user
     *         is not a collaborator or the task is already assigned.
     */
    public boolean assignTask(Task task, User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null!");
        }
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null!");
        }
        if (collaborators.contains(user) && !tasks.containsKey(user)) {
            tasks.put(user, task);
            return true;
        }
        return false;
    }

    /**
     * Adds the user to the collaborators' guild.
     *
     * @param user - user to be added as a collaborator.
     * @throws IllegalArgumentException if the user is null.
     * @return true if the user is not already included and false if he is.
     */
    public boolean addUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null!");
        }
        return collaborators.add(user);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Collaboration that)) {
            return false;
        }
        return Objects.equals(creator, that.creator)
                && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(creator, name);
    }
}
