package menthol.mod.mods.misc;

import menthol.events.CollectPlayerEntriesEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.DropDownOption;
import menthol.util.EventBus;

import java.util.Arrays;

public class Tab extends Mod {

    public static final DropDownOption listedPlayers = new DropDownOption("ListedPlayers", new String[]{"All", "Friends", "Default"});
    public static final DropDownOption friendPrefix = new DropDownOption("FriendPrefix", new String[]{"[F]", "[+]", "[❤]", "None"});

    public Tab() {
        super(ModCategory.Misc, "Tab");
        this.addOptions(Arrays.asList(listedPlayers, friendPrefix));
    }

    @Override
    protected void init() {
        EventBus.register(CollectPlayerEntriesEvent.class, event -> {
            if (!this.enabled || listedPlayers.value.equals("Default"))
                return true;

            return false;
        });
    }
}
