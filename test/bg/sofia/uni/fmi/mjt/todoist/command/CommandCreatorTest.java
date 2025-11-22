package bg.sofia.uni.fmi.mjt.todoist.command;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommandCreatorTest {

    @Test
    public void testNewCommandNullClientInput() {
        assertNull(CommandCreator.newCommand(null, null),
                "calling newCommand with null client input should return null.");
    }

    @Test
    public void testNewCommandWrongCommandName() {
        assertNull(CommandCreator.newCommand(null, "login --namey=123 --password=Passw0rd"),
                "calling newCommand with invalid command argument should return null.");
    }

    @Test
    public void testNewCommandNoInput() {
        assertNull(CommandCreator.newCommand(null, "login --name="),
                "calling newCommand with no input after argument should return null.");
    }

    @Test
    public void testNewCommandInputContainsEqualsWrongCommandArgumentType() {
        assertNull(CommandCreator.newCommand(null, "login --namey=1=1"),
                "calling newCommand with wrong command argument type where value contains equals should return null.");
    }

    @Test
    public void testNewCommandNoArguments() {
        Command command = CommandCreator.newCommand(null, "help");
        assertEquals(CommandType.HELP, command.command(), "valid client input should result in correct command type.");
        assertNull(command.user(), "valid client input should result in correct user.");
        assertEquals(Set.of(), command.arguments(), "valid client input should result in correct arguments.");
    }

    @Test
    public void testNewCommandInputContainsEquals() {
        Command command = CommandCreator.newCommand(null, "login --name=1=1");
        assertEquals(CommandType.LOGIN,command.command(), "valid client input should result in correct command type.");
        assertNull(command.user(), "valid client input should result in correct user.");
        assertTrue(command.arguments().contains(new CommandArgument(CommandArgumentType.NAME, "1=1")),
                "= in entered value should stay in the value and work normally.");
    }

    @Test
    public void testNewCommandValidClientInput() {
        Command command = CommandCreator.newCommand(null, "login --username=BoJo --password=Passw0rd");
        assertEquals(CommandType.LOGIN,command.command(), "valid client input should result in correct command type.");
        assertNull(command.user(), "valid client input should result in correct user.");
        assertTrue(command.arguments().contains(new CommandArgument(CommandArgumentType.USERNAME, "BoJo")),
                "valid client input should result in correct arguments contained in the set of arguments.");
        assertTrue(command.arguments().contains(new CommandArgument(CommandArgumentType.PASSWORD, "Passw0rd")),
                "valid client input should result in correct arguments contained in the set of arguments.");
    }
}
