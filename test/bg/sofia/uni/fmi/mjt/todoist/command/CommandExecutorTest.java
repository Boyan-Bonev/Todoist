package bg.sofia.uni.fmi.mjt.todoist.command;

import bg.sofia.uni.fmi.mjt.todoist.collaboration.Collaboration;
import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.storage.Storage;
import bg.sofia.uni.fmi.mjt.todoist.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class CommandExecutorTest {

    private static final String NOT_LOGGED_IN =
            "entering command which requires to be logged in should return a message about not being logged in.";

    private static final String LOGGED_IN =
            "entering command which requires to not be logged in should return a message about being logged in.";


    private CommandExecutor executor;

    @Mock
    private Storage<User, Map<String, User>> users;

    @Mock
    private Storage<Collaboration, Map<User, Map<String, Collaboration>>> collaborations;

    @Mock
    private Command command;

    @Mock
    private User user;

    @BeforeEach
    public void setUpTestCase() throws IOException {
        users = Mockito.mock();
        collaborations = Mockito.mock();
        executor = new CommandExecutor(collaborations, users);
        command = Mockito.mock();
        user = Mockito.mock();
    }

    @Test
    public void testHelpInvalidCommandArgument() {
        setUpCommand(CommandType.HELP, user, Set.of(new CommandArgument(CommandArgumentType.LABEL, " ")));
        assertTrue(executor.execute(command).contains("Invalid count of arguments"),
                "entering wrong command arguments should return a message about invalid count.");
    }

    @Test
    public void testHelp() {
        setUpCommand(CommandType.HELP, user, Set.of());

        assertContainsCommandName("register");
        assertContainsCommandName("login");
        assertContainsCommandName("add-task");
        assertContainsCommandName("update-task");
        assertContainsCommandName("delete-task");
        assertContainsCommandName("get-task");
        assertContainsCommandName("list-tasks");
        assertContainsCommandName("list-dashboard");
        assertContainsCommandName("finish-task");
        assertContainsCommandName("add-collaboration");
        assertContainsCommandName("delete-collaboration");
        assertContainsCommandName("list-collaborations");
        assertContainsCommandName("add-user");
        assertContainsCommandName("assign-task");
        assertContainsCommandName("list-users");
        assertContainsCommandName("add-label");
        assertContainsCommandName("delete-label");
        assertContainsCommandName("list-labels");
    }

    private void assertContainsCommandName(String commandName) {
        assertTrue(executor.execute(command).contains(commandName),
                "help message should contain info about" + commandName);
    }

    @Test
    public void testRegisterLoggedIn() {
        setUpCommand(CommandType.REGISTER, user,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));

        assertTrue(executor.execute(command).contains("already logged in"), LOGGED_IN);
    }

    @Test
    public void testRegisterInvalidUsername() {
        setUpCommand(CommandType.REGISTER, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"use"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));

        assertEquals(User.USERNAME_HELP_MESSAGE, executor.execute(command),
                "invalid username should return a help message.");
    }

    @Test
    public void testRegisterInvalidPassword() {
        setUpCommand(CommandType.REGISTER, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Password")));

        assertEquals(User.PASSWORD_HELP_MESSAGE, executor.execute(command),
                "invalid password should return a help message.");
    }

    @Test
    public void testRegisterValidUser() {
        setUpCommand(CommandType.REGISTER, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));
        when(users.add(any())).thenReturn(true);

        assertTrue(executor.execute(command).contains("registered successfully"),
                "a valid unregistered user should get a successful message.");
    }

    @Test
    public void testRegisterRegisteredUser() {
        setUpCommand(CommandType.REGISTER, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));
        when(users.add(any())).thenReturn(false);

        assertTrue(executor.execute(command).contains("already exists"),
                "a valid registered user should get a message that it already exists.");
    }

    @Test
    public void testLoginLoggedIn() {
        setUpCommand(CommandType.LOGIN, user,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));

        assertTrue(executor.execute(command).contains("already logged in"), LOGGED_IN);
    }

    @Test
    public void testLoginInvalidUsername() {
        setUpCommand(CommandType.LOGIN, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"\"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));

        assertEquals(User.USERNAME_HELP_MESSAGE, executor.execute(command),
                "invalid username should return a help message.");
    }

    @Test
    public void testLoginInvalidPassword() {
        setUpCommand(CommandType.LOGIN, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Password")));;

        assertEquals(User.PASSWORD_HELP_MESSAGE, executor.execute(command),
                "invalid password should return a help message.");
    }

    @Test
    public void testLoginUnregisteredUser() {
        setUpCommand(CommandType.LOGIN, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));
        when(users.find(any())).thenReturn(null);

        assertTrue(executor.execute(command).contains("Incorrect credentials."),
                "unregistered users trying to login should get an incorrect credentials message");
    }

    @Test
    public void testLoginRegisteredUser() {
        setUpCommand(CommandType.LOGIN, null,
                Set.of(new CommandArgument(CommandArgumentType.USERNAME,"user"),
                        new CommandArgument(CommandArgumentType.PASSWORD,"Passw0rd")));
        when(users.find(any())).thenReturn(user);

        assertTrue(executor.execute(command).contains("successfully logged in"),
                "registered users trying to login should get an successful message");
    }

    @Test
    public void testAddTaskNotLoggedIn() {
        setUpCommand(CommandType.ADD_TASK, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"task")));

        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testAddTaskInvalidTask() {
        setUpCommand(CommandType.ADD_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "adding invalid task should result in error message.");
    }

    @Test
    public void testAddTaskNonAddedTask() {
        setUpCommand(CommandType.ADD_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        String success = "Successfully added";
        when(users.find(any())).thenReturn(user);
        when(user.addTask(any())).thenReturn(success);

        assertTrue(executor.execute(command).contains(success),
                "entering a new task should return a successful message.");
    }

    @Test
    public void testAddTaskAddedTask() {
        setUpCommand(CommandType.ADD_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        String alreadyAdded = "task already added";
        when(users.find(any())).thenReturn(user);
        when(user.addTask(any())).thenReturn(alreadyAdded);

        assertTrue(executor.execute(command).contains(alreadyAdded),
                "entering an added task should return a message that it has been added.");
    }

    @Test
    public void testUpdateTaskNotLoggedIn() {
        setUpCommand(CommandType.UPDATE_TASK, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name"),
                        new CommandArgument(CommandArgumentType.DESCRIPTION,"description")));

        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testUpdateTaskInvalidTask() {
        setUpCommand(CommandType.UPDATE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,""),
                        new CommandArgument(CommandArgumentType.DESCRIPTION,"description")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "adding invalid task should result in error message.");
    }

    @Test
    public void testUpdateTaskNonAddedTask() {
        setUpCommand(CommandType.UPDATE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name"),
                        new CommandArgument(CommandArgumentType.DESCRIPTION,"description")));
        when(users.find(any())).thenReturn(user);
        when(user.getTask((Task) any())).thenReturn(null);

        assertTrue(executor.execute(command).contains("not been updated successfully"),
                "updating a non-added task should return a failure message.");
    }

    @Test
    public void testUpdateTaskDescriptionAddedTask() {
        setUpCommand(CommandType.UPDATE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name"),
                        new CommandArgument(CommandArgumentType.DESCRIPTION,"description")));
        when(users.find(any())).thenReturn(user);
        when(user.updateTaskDescription(any(), anyString())).thenReturn(true);

        assertTrue(executor.execute(command).contains("has been updated successfully"),
                "updating an added task should return a successful message.");
    }

    @Test
    public void testUpdateTaskDateAddedTask() {
        setUpCommand(CommandType.UPDATE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name"),
                        new CommandArgument(CommandArgumentType.DATE,"06.02.2025-21:57")));
        when(users.find(any())).thenReturn(user);
        when(user.updateTaskDate(any(), any(LocalDateTime.class))).thenReturn(true);

        assertTrue(executor.execute(command).contains("has been updated successfully"),
                "updating an added task should return a successful message.");
    }

    @Test
    public void testUpdateTaskDueDateAddedTask() {
        setUpCommand(CommandType.UPDATE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name"),
                        new CommandArgument(CommandArgumentType.DUE_DATE,"06.02.2025-21:57")));
        when(users.find(any())).thenReturn(user);
        when(user.updateTaskDueDate(any(), any(LocalDateTime.class))).thenReturn(true);

        assertTrue(executor.execute(command).contains("has been updated successfully"),
                "updating an added task should return a successful message.");
    }

    @Test
    public void testUpdateTaskThreeArgumentsAddedTask() {
        setUpCommand(CommandType.UPDATE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name"),
                        new CommandArgument(CommandArgumentType.DUE_DATE,"06.02.2025-21:57"),
                        new CommandArgument(CommandArgumentType.DESCRIPTION,"description")));
        when(users.find(any())).thenReturn(user);
        when(user.updateTaskDueDate(any(), any(LocalDateTime.class))).thenReturn(true);
        when(user.updateTaskDescription(any(), anyString())).thenReturn(true);

        assertTrue(executor.execute(command).contains("has been updated successfully"),
                "updating an added task should return a successful message.");
    }

    @Test
    public void testDeleteTaskNotLoggedIn() {
        setUpCommand(CommandType.DELETE_TASK, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));

        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testDeleteTaskInvalidTask() {
        setUpCommand(CommandType.DELETE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "deleting an invalid task should result in error message.");
    }

    @Test
    public void testDeleteTaskNonAddedTask() {
        setUpCommand(CommandType.DELETE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        when(users.find(any())).thenReturn(user);
        when(user.removeTask(anyString(), any(LocalDateTime.class))).thenReturn(false);

        assertTrue(executor.execute(command).contains("Cannot find"),
                "deleting a non-added task should result in a failure message.");
    }

    @Test
    public void testDeleteTaskAddedTask() {
        setUpCommand(CommandType.DELETE_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        when(users.find(any())).thenReturn(user);
        when(user.removeTask("name",null)).thenReturn(true);

        assertTrue(executor.execute(command).contains("removed successfully"),
                "deleting an added task should result in a successful message.");
    }

    @Test
    public void testGetTaskNotLoggedIn() {
        setUpCommand(CommandType.GET_TASK, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));

        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testGetTaskInvalidTask() {
        setUpCommand(CommandType.GET_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "getting an invalid task should result in error message.");
    }

    @Test
    public void testGetTaskNonAddedTask() {
        setUpCommand(CommandType.GET_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        when(users.find(any())).thenReturn(user);
        when(user.getTask(any(Task.class))).thenReturn(null);
        assertTrue(executor.execute(command).contains("Cannot find"),
                "getting a non-added task should result in failure message.");
    }

    @Test
    public void testGetTaskAddedTask() {
        Task task = Mockito.mock();

        setUpCommand(CommandType.GET_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        when(users.find(any())).thenReturn(user);
        when(user.getTask(any(Task.class))).thenReturn(task);
        when(task.toString()).thenReturn("correct task");
        assertTrue(executor.execute(command).contains("correct task"),
                "getting an added task should result in successful message.");
    }

    @Test
    public void testListDashboardNotLoggedIn() {
        setUpCommand(CommandType.LIST_DASHBOARD, null, Set.of());
        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testListDashboardNoTasks() {
        setUpCommand(CommandType.LIST_DASHBOARD, user, Set.of());
        when(users.find(any())).thenReturn(user);
        when(user.getTasks()).thenReturn(new HashMap<>());

        assertTrue(executor.execute(command).contains("No tasks"),
                "listing the dashboard with no tasks today should result in message that no tasks are created today");
    }

    @Test
    public void testListDashboardTwoTasks() {
        Task task1 = Mockito.mock();
        Task task2 = Mockito.mock();
        setUpCommand(CommandType.LIST_DASHBOARD, user, Set.of());
        when(users.find(any())).thenReturn(user);
        when(user.getTasks()).thenReturn(Map.of("name1", Map.of(LocalDateTime.now(), task1), "name2", Map.of(LocalDateTime.now(), task2)));
        when(task1.toString()).thenReturn("task1");
        when(task2.toString()).thenReturn("task2");

        assertTrue(executor.execute(command).contains("task1"),
                "listing the dashboard with multiple tasks today should contain all matching tasks.");
        assertTrue(executor.execute(command).contains("task2"),
                "listing the dashboard with multiple tasks today should contain all matching tasks.");
    }

    @Test
    public void testFinishTaskNotLoggedIn() {
        setUpCommand(CommandType.FINISH_TASK, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testFinishTaskInvalidTask() {
        setUpCommand(CommandType.FINISH_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "finishing an invalid task should result in error message.");
    }

    @Test
    public void testFinishTaskNonAddedTask() {
        setUpCommand(CommandType.FINISH_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        when(users.find(any())).thenReturn(user);
        when(user.updateTaskFinishedStatus(any(Task.class), anyBoolean())).thenReturn(false);

        assertTrue(executor.execute(command).contains("failed"),
                "finishing a non-added task should result in failure message.");
    }

    @Test
    public void testFinishTaskAddedTask() {
        setUpCommand(CommandType.FINISH_TASK, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME,"name")));
        when(users.find(any())).thenReturn(user);
        when(user.updateTaskFinishedStatus(any(Task.class), anyBoolean())).thenReturn(true);

        assertTrue(executor.execute(command).contains("has been marked as finished"),
                "finishing an added task should result in successful message.");
    }

    @Test
    public void testAddCollaborationNotLoggedIn() {
        setUpCommand(CommandType.ADD_COLLABORATION, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "name")));

        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testAddCollaborationInvalidCollaboration() {
        setUpCommand(CommandType.ADD_COLLABORATION, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "adding an invalid collaboration should result in error message.");
    }

    @Test
    public void testAddCollaborationAddedCollaboration() {
        setUpCommand(CommandType.ADD_COLLABORATION, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "name")));
        when(collaborations.add(any(Collaboration.class))).thenReturn(false);

        assertTrue(executor.execute(command).contains("already been added"),
                "adding an added collaboration should result in failure message.");
    }

    @Test
    public void testAddCollaborationNonAddedCollaboration() {
        setUpCommand(CommandType.ADD_COLLABORATION, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "name")));
        when(collaborations.add(any(Collaboration.class))).thenReturn(true);

        assertTrue(executor.execute(command).contains("added successfully"),
                "adding a non-added collaboration should result in successful message.");
    }

    @Test
    public void testDeleteCollaborationNotLoggedIn() {
        setUpCommand(CommandType.DELETE_COLLABORATION, null,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "name")));

        assertTrue(executor.execute(command).contains("not logged in"), NOT_LOGGED_IN);
    }

    @Test
    public void testDeleteCollaborationInvalidCollaboration() {
        setUpCommand(CommandType.DELETE_COLLABORATION, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "")));

        assertTrue(executor.execute(command).contains("cannot be null or empty"),
                "deleting an invalid collaboration should result in error message.");
    }

    @Test
    public void testDeleteCollaborationNonAddedCollaboration() {
        setUpCommand(CommandType.DELETE_COLLABORATION, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "name")));
        when(collaborations.remove(any(Collaboration.class))).thenReturn(false);

        assertTrue(executor.execute(command).contains("Cannot find"),
                "deleting a non-added collaboration should result in failure message.");
    }

    @Test
    public void testDeleteCollaborationAddedCollaboration() {
        setUpCommand(CommandType.DELETE_COLLABORATION, user,
                Set.of(new CommandArgument(CommandArgumentType.NAME, "name")));
        when(collaborations.remove(any(Collaboration.class))).thenReturn(true);

        assertTrue(executor.execute(command).contains("deleted successfully"),
                "deleting an added collaboration should result in successful message.");
    }

    private void setUpCommand(CommandType commandType, User user, Set<CommandArgument> commandArguments) {
        when(command.command()).thenReturn(commandType);
        when(command.user()).thenReturn(user);
        when(command.arguments()).thenReturn(commandArguments);
    }
}
