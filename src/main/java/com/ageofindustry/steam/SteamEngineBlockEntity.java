package com.ageofindustry.steam;

import com.ageofindustry.mechanical.MechanicalNetwork;
import com.ageofindustry.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Steam engine: while the mechanical network around it has demand, it pulls 10 steam per tick
 * from connected boilers and produces 8 mechanical power.
 */
public class SteamEngineBlockEntity extends BlockEntity {
    public static final int STEAM_PER_TICK = 10;
    public static final int POWER = 8;

    private List<BlockPos> boilers = List.of();
    private long nextSteamScan;
    private boolean wantsRun;
    private boolean running;

    public SteamEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_ENGINE.get(), pos, state);
    }

    public boolean isRunning() { return running; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SteamEngineBlockEntity be) {
        be.tick(level, pos, state);
    }

    private void tick(Level level, BlockPos pos, BlockState state) {
        long time = level.getGameTime();
        if (Math.floorMod(time + pos.asLong(), 10L) == 0) {
            wantsRun = MechanicalNetwork.scan(level, pos, 0, true).demand() > 0;
        }

        boolean ok = false;
        if (wantsRun) {
            if (time >= nextSteamScan) {
                boilers = SteamNetwork.findBoilers(level, pos);
                nextSteamScan = time + 20;
            }
            for (BlockPos bp : boilers) {
                if (level.getBlockEntity(bp) instanceof SteamBoilerBlockEntity boiler && boiler.extractSteam(time, STEAM_PER_TICK)) {
                    ok = true;
                    break;
                }
            }
        }

        if (ok != running) {
            running = ok;
            level.setBlock(pos, state.setValue(SteamEngineBlock.LIT, ok), 3);
        }
    }
}
