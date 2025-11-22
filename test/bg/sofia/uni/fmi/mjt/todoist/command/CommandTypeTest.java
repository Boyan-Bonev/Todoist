package bg.sofia.uni.fmi.mjt.todoist.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class CommandTypeTest {

    @Test
    public void testGetCommandType() {
        assertNull(CommandType.getCommandType("no-command"),
                "getCommandType with non-existent command should return null.");
    }

    @Test
    public void testGetCommandTypeValidCommand() {
        assertEquals(CommandType.LIST_TASKS,CommandType.getCommandType("list-tasks"),
                "getCommandType with existent command should return the command.");
    }
}
