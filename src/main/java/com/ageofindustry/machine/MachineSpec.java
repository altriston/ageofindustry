package com.ageofindustry.machine;

import com.ageofindustry.recipe.MachineKind;

/**
 * Static description of a recipe-based machine.
 * @param power mechanical power needed (ignored when fuel is true)
 * @param fuel  true: machine burns fuel from an extra fuel slot instead of using mechanical power
 */
public record MachineSpec(String id, MachineKind kind, int inputs, int outputs, int power, boolean fuel) {
}
