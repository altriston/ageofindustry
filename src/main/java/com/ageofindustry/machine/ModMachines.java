package com.ageofindustry.machine;

import com.ageofindustry.registry.ModRecipes;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModMachines {
    public static final Map<String, MachineSpec> BY_ID = new LinkedHashMap<>();

    // Early Dawn: burns fuel
    public static final MachineSpec FORGE = add(new MachineSpec("forge", ModRecipes.ALLOYING, 3, 1, 0, true));
    // Mechanical Age: needs mechanical power
    public static final MachineSpec CRUSHER = add(new MachineSpec("crusher", ModRecipes.CRUSHING, 1, 1, 2, false));
    public static final MachineSpec MECHANICAL_PRESS = add(new MachineSpec("mechanical_press", ModRecipes.PRESSING, 1, 1, 2, false));

    private static MachineSpec add(MachineSpec spec) {
        BY_ID.put(spec.id(), spec);
        return spec;
    }
}
