package menthol.command.commands;

import menthol.command.Command;
import menthol.command.CommandManager;
import menthol.util.Message;

public class Help extends Command {

    public Help() {
        super("help", "Explains what commands do");
    }

    @Override
    public void trigger(String[] splitCommand) {
        for (Command command : CommandManager.commands.stream().skip(1).toList()) {
            Message.command(command.name, command.description.replace('.', CommandManager.prefix.charAt(0)));
        }
    }
}
