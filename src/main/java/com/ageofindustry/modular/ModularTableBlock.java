package com.ageofindustry.modular;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The Modular Table. tier 1 works with iron equipment, 2 adds diamond, 3 adds netherite. */
public class ModularTableBlock extends Block {
    public static final MapCodec<ModularTableBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("tier").forGetter(ModularTableBlock::tier),
            propertiesCodec()
    ).apply(inst, ModularTableBlock::new));

    private final int tier;

    public ModularTableBlock(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public int tier() { return tier; }

    @Override
    protected MapCodec<? extends Block> codec() { return CODEC; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer sp) {
            sp.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ModularTableMenu(id, inv, ContainerLevelAccess.create(level, pos), tier),
                    getName()), buf -> buf.writeInt(tier));
        }
        return InteractionResult.CONSUME;
    }
}
