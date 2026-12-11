package com.arg.hollow;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tall dark entity. Hit = chance to be dragged into another dimension. Persona depends on dimension. */
public class WatcherEntity extends Monster {
    public static final ResourceKey<Level> BROKEN = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(HollowMod.ID, "broken_script"));
    public static final ResourceKey<Level> WONDER = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(HollowMod.ID, "wonder_hollow"));

    public WatcherEntity(EntityType<? extends Monster> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder attrs() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.32)
            .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32f));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public String persona() {
        if (level().dimension() == BROKEN) return "ERR0R";
        if (level().dimension() == WONDER) return "The Host";
        return "The Watcher";
    }

    @Override public boolean doHurtTarget(Entity target) {
        boolean r = super.doHurtTarget(target);
        if (r && target instanceof ServerPlayer p && random.nextFloat() < 0.35f) drag(p);
        return r;
    }

    private void drag(ServerPlayer p) {
        ResourceKey<Level> dest = level().dimension() == Level.OVERWORLD
            ? (random.nextBoolean() ? BROKEN : WONDER) : Level.OVERWORLD;
        ServerLevel to = p.server.getLevel(dest);
        if (to == null) return;
        int x = (int) p.getX(), z = (int) p.getZ();
        int y = to.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 1;
        p.teleportTo(to, x + 0.5, y, z + 0.5, p.getYRot(), p.getXRot());
        p.sendSystemMessage(net.minecraft.network.chat.Component.literal("<" + persona() + "> you were never alone."));
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WARDEN_NEARBY_CLOSEST; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENDERMAN_SCREAM; }
}
