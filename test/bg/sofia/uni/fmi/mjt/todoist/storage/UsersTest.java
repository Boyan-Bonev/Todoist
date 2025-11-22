package bg.sofia.uni.fmi.mjt.todoist.storage;

import bg.sofia.uni.fmi.mjt.todoist.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UsersTest {

    private Users users;

    @Mock
    private User user;

    @BeforeEach
    public void setUpTestCase() {
        users = new Users();
        user = Mockito.mock();
        when(user.getUsername()).thenReturn("name");
    }

    @Test
    public void testAddNullUser() {
        assertThrows(IllegalArgumentException.class, () -> users.add(null),
                "adding null element should result in IllegalArgumentException!");
    }

    @Test
    public void testAddValidUser() {
        assertTrue(users.add(user), "adding new user should return true!");
        verify(user, times(2)).getUsername();
    }

    @Test
    public void testAddAddedUser() {
        users.add(user);
        assertFalse(users.add(user), "adding an already added user should return false!");
        verify(user, times(3)).getUsername();
    }

    @Test
    public void testRemoveUserNullUser() {
        assertFalse(users.remove(null), "removing a null user should return false!");
        verify(user, times(0)).getUsername();
    }

    @Test
    public void testRemoveUserWithNotAddedUser() {
        assertFalse(users.remove(user), "removing a user who is not added should return false!");
        verify(user).getUsername();
    }

    @Test
    public void testRemoveUserAddedUser() {
        users.add(user);
        assertTrue(users.remove(user), "removing an added user should return true!");
        verify(user, times(4)).getUsername();
    }

    @Test
    public void testGetFullData() {
        users.add(user);
        Map<String, User> usersMap = users.getFullData();
        for (Map.Entry<String, User> entry : usersMap.entrySet()) {
            assertEquals("name", entry.getKey(), "The key should be equivalent to user's username!");
            assertEquals(user, entry.getValue(), "The value should be the same!");
        }
        verify(user, atLeastOnce()).getUsername();
    }

    @Test
    public void testContainsNullUser() {
        assertFalse(users.contains(null), "calling contains with a null user should return false!");
    }

    @Test
    public void testContainsNonAddedUser() {
        assertFalse(users.contains(user), "calling contains with a non-added user should return false!");
        verify(user).getUsername();
    }

    @Test
    public void testContainsAddedUser() {
        users.add(user);
        assertTrue(users.contains(user), "calling contains with an added user should return true!");
        verify(user, atLeastOnce()).getUsername();
    }

    @Test
    public void testFindNullUser() {
        assertNull(users.find(null), "calling find with a null user should return null!");
    }

    @Test
    public void testFindNonAddedUser() {
        assertNull(users.find(user), "calling find with a non-added user should return null!");
        verify(user).getUsername();
    }

    @Test
    public void testFindAddedUser() {
        users.add(user);
        assertEquals(user, users.find(user), "calling find with an added user should return the same user");
        verify(user, atLeastOnce()).getUsername();
    }
}
