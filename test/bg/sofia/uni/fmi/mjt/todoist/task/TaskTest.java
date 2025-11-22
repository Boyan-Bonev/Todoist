package bg.sofia.uni.fmi.mjt.todoist.task;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TaskTest {

    @Test
    public void testConstructorWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Task(""),
                "Constructing with an empty name should throw IllegalArgumentException.");
    }
    
    @Test
    public void testConstructorWithNullName() {
        String name = null;
        assertThrows(IllegalArgumentException.class, () -> new Task(name),
                "Constructing with a null name should throw IllegalArgumentException.");
    }

    @Test
    public void testConstructorWithDueDateBeforeDate() {
        assertThrows(IllegalArgumentException.class, () -> new Task("name", LocalDateTime.MAX, LocalDateTime.MIN, ""),
                "Constructing with a null name should throw IllegalArgumentException.");
    }

    @Test
    public void testConstructorForDefaultParameters() {
        Task task = new Task("name");
        assertEquals("", task.getDescription(), "Description should be set to empty string by default.");
        assertNull(task.getDueDate(), "Due date should be set to null by default.");
        assertEquals("", task.getLabel(), "Label should be set to empty string by default.");
        assertFalse(task.isFinished(), "Task should not be finished by default");
        assertNull(task.getDate(), "Date should be set to null by default.");
    }

    @Test
    public void testCopyConstructor() {
        Task task = new Task("name", LocalDateTime.now(), LocalDateTime.now(),"description", "label", true);
        Task newTask = new Task(task);
        assertEquals(task, newTask, "copy constructor should make equivalent tasks!");
        assertEquals(task.getDescription(),newTask.getDescription(),
                "copy constructor should make tasks with equivalent descriptions!");
        assertEquals(task.getLabel(), newTask.getLabel(),
                "copy constructor should make tasks with equivalent labels!");
        assertEquals(task.isFinished(), newTask.isFinished(),
                "copy constructor should make tasks with same finished status!");
    }

    @Test
    public void testEqualsWithDifferentNames() {
        Task task1 = new Task("name1");
        Task task2 = new Task("name2");
        assertNotEquals(task1, task2, "Tasks should not be equal.");
    }

    @Test
    public void testEqualsWithDifferentDatesAndSameNames() {
        Task task1 = new Task("name", LocalDateTime.now().plusSeconds(20), null, null);
        Task task2 = new Task("name", LocalDateTime.now(), null, null);
        assertNotEquals(task1, task2, "Tasks should not be equal.");
    }

    @Test
    public void testEqualsWithEqualObjects() {
        Task task1 = new Task("name");
        Task task2 = new Task("name");
        assertEquals(task1, task2, "Tasks should be equal.");
    }
}
