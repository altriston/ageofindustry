package com.ageofindustry.modular;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ModuleItem extends Item {
    private final String moduleId;

    public ModuleItem(Properties properties, String moduleId) {
        super(properties);
        this.moduleId = moduleId;
    }

    public String moduleId() { return moduleId; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("module.ageofindustry." + moduleId + ".desc").withStyle(ChatFormatting.GRAY));
        Modules.Type type = Modules.TYPES.get(moduleId);
        if (type != null) {
            MutableComponent kinds = Component.empty();
            boolean first = true;
            for (Equipment.Kind k : type.kinds()) {
                if (!first) kinds.append(", ");
                kinds.append(Component.translatable("kind.ageofindustry." + k.name().toLowerCase()));
                first = false;
            }
            tooltip.add(Component.translatable("module.ageofindustry.fits", kinds).withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
