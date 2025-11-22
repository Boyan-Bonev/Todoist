package bg.sofia.uni.fmi.mjt.todoist.task;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Task {

    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy-HH:mm");

    private final String name;
    private LocalDateTime date;
    private LocalDateTime dueDate;
    private String description;
    private String label;
    private boolean isFinished;

    public Task(String name, LocalDateTime date, LocalDateTime dueDate,
                String description, String label, boolean isFinished) {
        validateInput(name, date, dueDate);

        this.name = name;
        setDate(date);
        setDueDate(dueDate);
        setDescription(description);
        setLabel(label);
        setFinished(isFinished);
    }

    public Task(String name, LocalDateTime date,
                LocalDateTime dueDate, String description) {
        this(name, date, dueDate, description, null, false);
    }

    public Task(String name) {
        this(name, null, null, null, null, false);
    }

    public Task(Task task) {
        this(task.getName(), task.getDate(), task.getDueDate(),
                task.getDescription(), task.getLabel(), task.isFinished());
    }

    private void validateInput(String name,
                               LocalDateTime date, LocalDateTime dueDate) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Task name cannot be null or empty!");
        }
        if (date != null && dueDate != null && dueDate.isBefore(date)) {
            throw new IllegalArgumentException(
                    "The date of the task cannot be after its due date!");
        }
    }

    public boolean setDate(LocalDateTime date) {
        if ((this.date == null && date != null)
                || (this.date != null && !this.date.equals(date))) {
            this.date = date;
            return true;
        }
        return false;
    }

    public boolean setDescription(String description) {
        if (this.description == null && description == null) {
            this.description = "";
            return false;
        }
        if (this.description == null || !this.description.equals(description)) {
            this.description = Objects.requireNonNullElse(description, "");
            return true;
        }
        return false;
    }

    public boolean setDueDate(LocalDateTime dueDate) {
        if ((this.dueDate == null && dueDate != null)
                || (this.dueDate != null && !this.dueDate.equals(dueDate))) {
            this.dueDate = dueDate;
            return true;
        }
        return false;
    }

    public boolean setFinished(boolean finished) {
        if (isFinished != finished) {
            this.isFinished = finished;
            return true;
        }
        return false;
    }

    public boolean setLabel(String label) {
        if (this.label == null && label == null) {
            this.label = "";
            return false;
        }

        if (this.label == null || !this.label.equals(label)) {
            this.label = Objects.requireNonNullElse(label, "");
            return true;
        }
        return false;
    }

    public String getName() {
        return name;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Task task)) {
            return false;
        }
        return name.equals(task.name)
                && ((date == null && task.date == null)
                    || (date != null && date.equals(task.date)));
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, date);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append("Task: ").append(name);
        if (description != null && !description.isEmpty()) {
            builder.append("(").append(description).append(")");
        }
        if (label != null && !label.isEmpty()) {
            builder.append(" with label ");
            builder.append(label);
        }
        if (date != null) {
            builder.append(" created at ").append(date.format(FORMATTER));
        }
        if (dueDate != null) {
            builder.append(" , due at ").append(dueDate.format(FORMATTER));
        }
        builder.append(" is");
        if (!isFinished) {
            builder.append(" not");
        }
        builder.append(" finished");

        return builder.toString();
    }
}
