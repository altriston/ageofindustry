package com.ageofindustry.machine;

import com.ageofindustry.registry.ModRecipes;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModMachines {
    public static final Map<String, MachineSpec> BY_ID = new LinkedHashMap<>();

    public static final MachineSpec CRUSHER = add(new MachineSpec("crusher", ModRecipes.CRUSHING, 1, 1, 2));
    public static final MachineSpec MECHANICAL_PRESS = add(new MachineSpec("mechanical_press", ModRecipes.PRESSING, 1, 1, 2));
    public static final MachineSpec ALLOY_FURNACE = add(new MachineSpec("alloy_furnace", ModRecipes.ALLOYING, 3, 1, 2));
    public static final MachineSpec INDUSTRIAL_GRINDER = add(new MachineSpec("industrial_grinder", ModRecipes.GRINDING, 1, 1, 3));
    public static final MachineSpec ASSEMBLER = add(new MachineSpec("assembler", ModRecipes.ASSEMBLING, 3, 1, 3));

    private static MachineSpec add(MachineSpec spec) {
        BY_ID.put(spec.id(), spec);
        return spec;
    }
}
