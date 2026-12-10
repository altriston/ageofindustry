package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AgeOfIndustry.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + AgeOfIndustry.MODID + ".main"))
                    .icon(() -> new ItemStack(ModItems.GEAR.get()))
                    .displayItems((params, out) ->
                            ModItems.ITEMS.getEntries().forEach(e -> out.accept(e.get())))
                    .build());
}
