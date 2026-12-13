package com.ageofindustry.robot;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/** Base of the two robots: they belong to a player, follow him and have a storage that opens on right-click. */
public abstract class RobotEntity extends PathfinderMob {
    protected final SimpleContainer inventory;
    private UUID ownerId;

    protected RobotEntity(EntityType<? extends PathfinderMob> type, Level level, int slots) {
        super(type, level);
        this.inventory = new SimpleContainer(slots) {
            @Override
            public boolean stillValid(Player player) {
                return !RobotEntity.this.isRemoved() && player.distanceToSqr(RobotEntity.this) < 64.0;
            }
        };
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createRobotAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    /** The item this robot turns into when it is picked up. */
    protected abstract ItemStack pickupStack();

    /** The storage window (rows of 9 slots). */
    protected abstract AbstractContainerMenu createMenu(int id, Inventory inv);

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        registerRobotGoals();
        goalSelector.addGoal(3, new RobotFollowOwnerGoal(this, 1.15, 4.0f, 2.0f));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0f));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    /** Subclasses add their own goals with priorities 1-2. */
    protected void registerRobotGoals() {}

    // ------------------------------------------------------------------ owner
    public void setOwner(Player player) {
        this.ownerId = player.getUUID();
    }

    public Player getOwner() {
        return ownerId == null ? null : level().getPlayerByUUID(ownerId);
    }

    private boolean isOwner(Player player) {
        return ownerId != null && ownerId.equals(player.getUUID());
    }

    public SimpleContainer getInventory() { return inventory; }

    // ------------------------------------------------------------------ interaction
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (ownerId == null) setOwner(player); // an unclaimed robot belongs to the first player who uses it
        if (!isOwner(player)) return InteractionResult.PASS;

        if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
            if (!level().isClientSide) {
                Containers.dropContents(level(), blockPosition(), inventory);
                spawnAtLocation(pickupStack());
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide && player instanceof ServerPlayer sp) {
            sp.openMenu(new SimpleMenuProvider((id, inv, p) -> createMenu(id, inv), getDisplayName()));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        Containers.dropContents(level, blockPosition(), inventory);
        spawnAtLocation(pickupStack());
    }

    // ------------------------------------------------------------------ misc
    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Inventory", inventory.createTag(registryAccess()));
        if (ownerId != null) tag.putUUID("Owner", ownerId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        inventory.fromTag(tag.getList("Inventory", 10), registryAccess());
        ownerId = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }
}
