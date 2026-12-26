package io.github.antthluca.blue_hearts.handlers;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ItemTooltipHandler {
    public static final Component HOLD_SHIFT = Component.translatable("item.blue_hearts.common.hold_shift").withStyle(ChatFormatting.DARK_PURPLE);
    public static final String LIST_ITEM = "– ";

    public static void addSpace(Consumer<Component> builder) {
        builder.accept(Component.empty());
    }

    public static void addLoreAndEffects(String itemName, int cont, Consumer<Component> builder) {
        if (isShiftPressed()) {
            addAbilities(itemName, cont, builder);
        } else {
            addLore(itemName, builder);
            builder.accept(HOLD_SHIFT);
        }
    }

    public static void addLore(String itemName, Consumer<Component> builder) {
        addSpace(builder);
        builder.accept(Component.translatable(itemName + ".lore").withStyle(ChatFormatting.GRAY));
    }

    public static void addAbilities(String itemName, int cont, Consumer<Component> builder) {
        addSpace(builder);
        builder.accept(Component.translatable("item.blue_hearts.common.abilities").append(":").withStyle(ChatFormatting.LIGHT_PURPLE));

        String baseKey = itemName + ".ability";
        for (int c = 1; c <= cont; c++) {
            builder.accept(
                Component.literal(LIST_ITEM)
                        .append(Component.translatable(baseKey + c))
                        .withStyle(ChatFormatting.GRAY)
            );
        }
    }

    public static boolean isShiftPressed() {
        return Minecraft.getInstance().hasShiftDown();
    }

}
