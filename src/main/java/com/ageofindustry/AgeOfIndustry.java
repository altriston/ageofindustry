package com.ageofindustry;

import com.ageofindustry.registry.ModAttachments;
import com.ageofindustry.registry.ModBlockEntities;
import com.ageofindustry.registry.ModBlocks;
import com.ageofindustry.registry.ModCreativeTabs;
import com.ageofindustry.registry.ModItems;
import com.ageofindustry.registry.ModMenus;
import com.ageofindustry.registry.ModRecipes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(AgeOfIndustry.MODID)
public class AgeOfIndustry {
    public static final String MODID = "ageofindustry";

    public AgeOfIndustry(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.TYPES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModAttachments.TYPES.register(modBus);
    }
}
