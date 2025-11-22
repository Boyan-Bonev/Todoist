package bg.sofia.uni.fmi.mjt.todoist.command;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class CommandArgumentTypeTest {

    @Test
    public void testGetCommandArgumentTypeInvalidArgument() {
        assertNull(CommandArgumentType.getCommandArgumentType("invalid"),
                "getCommandArgumentType should return null for an unknown argument.");
    }

    @Test
    public void testGetCommandArgumentTypeValidArgument() {
        assertEquals(CommandArgumentType.USER,CommandArgumentType.getCommandArgumentType("user"),
                "getCommandArgumentType should return a the correspondent command argument.");
    }
}
