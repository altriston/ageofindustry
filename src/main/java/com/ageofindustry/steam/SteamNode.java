package com.ageofindustry.steam;

/** Implemented by blocks that take part in a steam network (boiler, pipes, engine). */
public interface SteamNode {
    enum Kind { PIPE, BOILER, ENGINE }

    Kind steamKind();
}
