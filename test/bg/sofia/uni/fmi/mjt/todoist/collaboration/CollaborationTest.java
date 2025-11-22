package bg.sofia.uni.fmi.mjt.todoist.collaboration;

import bg.sofia.uni.fmi.mjt.todoist.task.Task;
import bg.sofia.uni.fmi.mjt.todoist.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CollaborationTest {

    @Mock
    private User user;

    @Mock
    private Task task;

    private Collaboration collaboration;

    @BeforeEach
    public void setUp() {
        user = Mockito.mock();
        task = Mockito.mock();
        collaboration = new Collaboration("name", user);
    }

    @Test
    public void testConstructorWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Collaboration(null, user),
                "Creating a new collaboration with null name should throw IllegalArgumentException.");
    }

    @Test
    public void testConstructorWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Collaboration("", user),
                "Creating a new collaboration with null name should throw IllegalArgumentException.");
    }

    @Test
    public void testConstructorWithNullCreator() {
        assertThrows(IllegalArgumentException.class, () -> new Collaboration("name", null),
                "Creating a new collaboration with null creator should throw IllegalArgumentException.");
    }

    @Test
    public void testConstructorAddsCreatorToCollaborators() {
        assertTrue(collaboration.getCollaborators().contains(user),
                "the creator should be part of the collaborators");
    }

    @Test
    public void testAddUserWithNullUser() {
        assertThrows(IllegalArgumentException.class, () -> collaboration.addUser(null),
                "calling addUser with null user should throw IllegalArgumentException.");
    }

    @Test
    public void testAddUserWithUserWhoIsAlreadyAdded() {
        assertFalse(collaboration.addUser(user),
                "addUser with already added user should return false.");
    }

    @Test
    public void testAddUserWithValidUser() {
        User collaborator = Mockito.mock(User.class);
        assertTrue(collaboration.addUser(collaborator),
                "addUser should return true whenever adding a new collaborator.");
        assertTrue(collaboration.getCollaborators().contains(collaborator),
                "the newly added collaborator should be part of the collaborators.");
    }

    @Test
    public void testAssignTaskWithNullUser() {
        assertThrows(IllegalArgumentException.class, () -> collaboration.assignTask(task, null),
                "assignTask with null user should throw IllegalArgumentException.");
    }

    @Test
    public void testAssignTaskWithNullTask() {
        assertThrows(IllegalArgumentException.class, () -> collaboration.assignTask(null, user),
                "assignTask with null task should throw IllegalArgumentException.");
    }

    @Test
    public void testAssignTaskWithNonCollaborator() {
        User nonCollaborator = Mockito.mock();
        assertFalse(collaboration.assignTask(task, nonCollaborator),
                "assignTask with non collaborator should return false.");
    }

    @Test
    public void testAssignTaskWithCollaboratorAndNewTask() {
        assertTrue(collaboration.assignTask(task, user),
                "assignTask with a collaborator should return true.");
        assertTrue(collaboration.getTasks().containsKey(user),
                "after assigning a new task the task should be in the getFullData of tasks.");
        assertEquals(collaboration.getTasks().get(user), task,
                "the task should be assigned to the correct collaborator.");
    }

    @Test
    public void testAssignTaskWithAnAlreadyAssignedTask() {
        assertTrue(collaboration.assignTask(task, user),
                "assignTask with a collaborator should return true.");
        assertFalse(collaboration.assignTask(task, user),
                "assignTask with an already assigned task should return false.");
    }

    @Test
    public void testEqualsWithOtherObject() {
        assertNotEquals(collaboration, new Object(), "comparing to object from different class should return false.");
    }

    @Test
    public void testEqualsWithSameObject() {
        assertEquals(collaboration, collaboration,
                "comparing objects with same name and creator should return true.");
    }

    @Test
    public void testEqualsWithSameCreatorDifferentName() {
        Collaboration collaboration2 = new Collaboration("different name", user);
        assertNotEquals(collaboration, collaboration2,
                "comparing collaborations with different names should return false.");
    }

    @Test
    public void testEqualsWithDifferentCreatorSameName() {
        Collaboration collaboration2 = new Collaboration("name", Mockito.mock());
        assertNotEquals(collaboration, collaboration2, "comparing collaborations with different creators should return false.");
    }
}
