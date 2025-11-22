package bg.sofia.uni.fmi.mjt.todoist.command;

import bg.sofia.uni.fmi.mjt.todoist.user.User;

import java.util.Set;

public record Command(CommandType command,
                      User user, Set<CommandArgument> arguments) { }
