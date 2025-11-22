package bg.sofia.uni.fmi.mjt.todoist.user;

import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.exceptions.InvalidPasswordException;
import bg.sofia.uni.fmi.mjt.todoist.exceptions.InvalidUsernameException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserTest {

    @Test
    public void testValidationWithNullUsername() {
        assertThrows(InvalidUsernameException.class, () -> new User(null, "MyPassw0rd"), User.USERNAME_HELP_MESSAGE);
    }

    @Test
    public void testValidationWithShortUsername() {
        assertThrows(InvalidUsernameException.class, () -> new User("", "MyPassw0rd"), User.USERNAME_HELP_MESSAGE);
    }

    @Test
    public void testValidationWithLongUsername() {
        assertThrows(InvalidUsernameException.class, () -> new User("1".repeat(33), "MyPassw0rd"), User.USERNAME_HELP_MESSAGE);
    }

    @Test
    public void testValidationWithInvalidSymbolInUsername() {
        assertThrows(InvalidUsernameException.class, () -> new User("MyNameIs\"", "MyPassw0rd"), User.USERNAME_HELP_MESSAGE);
    }

    @Test
    public void testValidationWithInvalidPassword() {
        assertThrows(InvalidPasswordException.class, () -> new User("MyName", "WrongPassword"), User.PASSWORD_HELP_MESSAGE);
    }

    @Test
    public void testValidationWithShortPassword() {
        assertThrows(InvalidPasswordException.class, () -> new User("MyName", "1234567"), User.PASSWORD_HELP_MESSAGE);
    }
    @Test
    public void testValidationWithLongPassword() {
        assertThrows(InvalidPasswordException.class, () -> new User("MyName", "Passw0rd".repeat(6)), User.PASSWORD_HELP_MESSAGE);
    }

    @Test
    public void testAddTaskWithNonExistingTask() {
        User user = new User("MyName", "MyPassw0rd");
        user.addTask(new Task("name"));
        assertTrue(() -> user.getTask("name") != null, "addTask should make tasks accessible to the user through get task");
    }

    @Test
    public void testAddTaskWithExistingTask() {
        User user = new User("MyName", "MyPassw0rd");
        user.addTask(new Task("name"));
        String result = user.addTask(new Task("name"));
        assertEquals("Such task already exists!", result, "addTask should be unsuccessful if the task already exists.");
    }

    @Test
    public void testRemoveTaskWithExistingTask() {
        User user = new User("MyName", "MyPassw0rd");
        user.addTask(new Task("name"));
        assertTrue(user.removeTask("name", null), "removeTask should return true when removing existing task.");
    }

    @Test
    public void testRemoveTaskWithNonExistingTask() {
        User user = new User("MyName", "MyPassw0rd");
        user.addTask(new Task("name"));
        assertFalse(user.removeTask("name1", null), "removeTask should return false when removing a non-existing task.");
    }
}
