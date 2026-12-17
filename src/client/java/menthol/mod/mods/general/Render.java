package menthol.mod.mods.general;

import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;

public class Render extends Mod {

    public static final SliderOption lineWidth = new SliderOption("LineWidth", 2, 1, 5, false);

    public Render() {
        super(ModCategory.General, "Render");
        this.alwaysEnabled = true;
        this.addOptions(lineWidth);
    }
}
