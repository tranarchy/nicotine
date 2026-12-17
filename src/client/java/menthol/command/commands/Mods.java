package menthol.command.commands;

import net.fabricmc.loader.api.FabricLoader;
import menthol.command.Command;
import menthol.util.Message;

public class Mods extends Command {

    public Mods() {
        super("mods", "Lists all loaded Fabric mods");
    }

    @Override
    public void trigger(String[] splitCommand) {
        Message.send(String.format("%s (%d)", FabricLoader.getInstance().getAllMods().toString(), FabricLoader.getInstance().getAllMods().size()));
    }
}
