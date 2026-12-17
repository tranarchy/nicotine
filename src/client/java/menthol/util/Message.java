package menthol.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import static menthol.util.Common.*;

public class Message {

    private static final String MESSAGE_PREFIX = String.format("%s[%s%s%s] ", ChatFormatting.DARK_GRAY, ChatFormatting.RESET, modMetadata.getName(), ChatFormatting.DARK_GRAY);

    public static void send(String content) {
        mc.player.sendSystemMessage(Component.literal(MESSAGE_PREFIX + content));
    }

    public static void sendWarning(String content) {
        send(String.format("%s%s", ChatFormatting.RED, content));
    }

    public static void sendInfo(String content) {
        send(String.format("%s%s", ChatFormatting.DARK_PURPLE, content));
    }

    public static void command(String name, String description) {
        String content = MESSAGE_PREFIX + String.format("%s - %s%s", name, ChatFormatting.ITALIC, description);
        mc.player.sendSystemMessage(Component.literal(content));
    }
}
