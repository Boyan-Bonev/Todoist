package bg.sofia.uni.fmi.mjt.todoist.storage;

import bg.sofia.uni.fmi.mjt.todoist.collaboration.Collaboration;
import bg.sofia.uni.fmi.mjt.todoist.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class CollaborationsTest {

    private Collaborations collaborations;

    @Mock
    private Collaboration collaboration;

    @Mock
    private Collaboration collaboration2;

    @Mock
    private User user;

    @Mock
    private User user2;

    @BeforeEach
    public void setUpTestCase() {
        collaborations = new Collaborations();
        collaboration = Mockito.mock();
        collaboration2 = Mockito.mock();
        user = Mockito.mock();
        user2 = Mockito.mock();
        when(collaboration.getCreator()).thenReturn(user);
        when(collaboration.getName()).thenReturn("name");
        when(collaboration2.getName()).thenReturn("different name");
        when(user.getUsername()).thenReturn("username");
        when(user2.getUsername()).thenReturn("different name");
    }

    @Test
    public void testAddWithNullCollaboration() {
        assertThrows(IllegalArgumentException.class, () -> collaborations.add(null),
                "adding a null value should throw IllegalArgumentException!");
    }

    @Test
    public void testAddWithNewCollaboration() {
        assertTrue(collaborations.add(collaboration),
                "adding a new collaboration should return true!");

        verify(collaboration, atLeastOnce()).getCreator();
        verify(collaboration).getName();
    }

    @Test
    public void testAddWithAlreadyAddedCollaboration() {
        collaborations.add(collaboration);
        assertFalse(collaborations.add(collaboration),
                "adding an already added collaboration should return false!");

        verify(collaboration, atLeastOnce()).getCreator();
        verify(collaboration, atLeastOnce()).getName();
    }

    @Test
    public void testRemoveWithNullCollaboration() {
        assertFalse(collaborations.remove(null),
                "removing a null value should return false!");
    }

    @Test
    public void testRemoveWithNonAddedCollaboration() {
        assertFalse(collaborations.remove(collaboration),
                "removing a non-added collaboration should return false!");

        verify(collaboration, atLeastOnce()).getCreator();
    }

    @Test
    public void testRemoveWithAddedCollaboration() {
        collaborations.add(collaboration);
        assertTrue(collaborations.remove(collaboration),
                "removing a added collaboration should return true!");

        verify(collaboration, atLeastOnce()).getCreator();
        verify(collaboration, atLeastOnce()).getName();
    }

    @Test
    public void testRemoveWithSameCreatorDifferentName() {
        when(collaboration2.getCreator()).thenReturn(user);

        collaborations.add(collaboration);
        assertFalse(collaborations.remove(collaboration2),
                "removing a collaboration with a different name should return false!");

        verify(collaboration, atLeastOnce()).getCreator();
        verify(collaboration, atLeastOnce()).getName();
        verify(collaboration2, atLeastOnce()).getCreator();
        verify(collaboration2, atLeastOnce()).getName();
    }

    @Test
    public void testRemoveWithDifferentCreator() {
        when(collaboration2.getCreator()).thenReturn(user2);

        collaborations.add(collaboration);
        assertFalse(collaborations.remove(collaboration2),
                "removing a collaboration with different creator should return false!");

        verify(collaboration, atLeastOnce()).getCreator();
        verify(collaboration, atLeastOnce()).getName();
        verify(collaboration2, atLeastOnce()).getCreator();
    }

    @Test
    public void testGetFullData() {
        collaborations.add(collaboration);

        var fullData = collaborations.getFullData();

        for (var fullDataEntrySet: fullData.entrySet()) {
            assertEquals(user, fullDataEntrySet.getKey(), "The first key should be the valid user!");
            for (var nameToCollabEntrySet: fullDataEntrySet.getValue().entrySet()) {
                assertEquals("name", nameToCollabEntrySet.getKey(), "The second key should be the valid name!");
                assertEquals(collaboration, nameToCollabEntrySet.getValue(), "The value should be the correct collaboration!");
            }
        }

        verify(collaboration, atLeastOnce()).getCreator();
        verify(collaboration, atLeastOnce()).getName();
    }

    @Test
    public void testContainsWithNullCollaboration() {
        assertFalse(collaborations.contains(null),
                "checking if null is contained should result in false!");
    }

    @Test
    public void testContainsWithNonAddedCollaboration() {
        assertFalse(collaborations.contains(collaboration),
                "checking if non-added collaboration is contained should result in false!");
    }

    @Test
    public void testContainsWithAddedCollaboration() {
        collaborations.add(collaboration);
        assertTrue(collaborations.contains(collaboration),
                "checking if added collaboration is contained should result in true!");
    }

    @Test
    public void testContainsWithSameCreatorDifferentName() {
        when(collaboration2.getCreator()).thenReturn(user);

        collaborations.add(collaboration);

        assertFalse(collaborations.contains(collaboration2),
                "checking if collaboration with same creator and "
                        + "different name is contained should result in false!");
    }

    @Test
    public void testContainsWithDifferentCreator() {
        when(collaboration2.getCreator()).thenReturn(user2);

        collaborations.add(collaboration);
        assertFalse(collaborations.contains(collaboration2),
                "checking if collaboration with diffrent creator is contained should result in false!");
    }

    @Test
    public void testFindWithNullCollaboration() {
        assertNull(collaborations.find(null),
                "find with null should return null");
    }

    @Test
    public void testFindWithNonAddedCollaboration() {
        assertNull(collaborations.find(collaboration),
                "find with non-added collaboration should return null");
    }

    @Test
    public void testFindWithAddedCollaboration() {
        collaborations.add(collaboration);
        assertEquals(collaboration, collaborations.find(collaboration),
                "find with added collaboration should return the correct collaboration!");
    }

    @Test
    public void testFindWithSameCreatorDifferentName() {
        when(collaboration2.getCreator()).thenReturn(user);

        collaborations.add(collaboration);

        assertNull(collaborations.find(collaboration2),
                "find with collaboration different name and same creator should return null");
    }

    @Test
    public void testFindWithDifferentCreator() {
        when(collaboration2.getCreator()).thenReturn(user2);

        collaborations.add(collaboration);

        assertNull(collaborations.find(collaboration2),
                "find with collaboration different creator should return null");
    }
}
