package com.ageofindustry.registry;

import com.ageofindustry.AgeOfIndustry;
import com.ageofindustry.machine.MachineMenu;
import com.ageofindustry.mill.MillMenu;
import com.ageofindustry.modular.ModularTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, AgeOfIndustry.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MACHINE =
            MENUS.register("machine", () -> IMenuTypeExtension.create(MachineMenu::new));


    public static final DeferredHolder<MenuType<?>, MenuType<MillMenu>> MILL =
            MENUS.register("mill", () -> IMenuTypeExtension.create(MillMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ModularTableMenu>> MODULAR_TABLE =
            MENUS.register("modular_table", () -> IMenuTypeExtension.create(ModularTableMenu::new));
}
