package com.ageofindustry.machine;

import com.ageofindustry.recipe.MachineKind;

/** Static description of a recipe-based machine: id, recipe kind, slot counts and mechanical power needed. */
public record MachineSpec(String id, MachineKind kind, int inputs, int outputs, int power) {
}
