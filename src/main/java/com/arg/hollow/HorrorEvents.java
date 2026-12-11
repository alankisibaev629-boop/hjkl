package com.arg.hollow;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = HollowMod.ID)
public class HorrorEvents {
    /** 3 Minecraft days. */
    public static final long DELAY = 72000L;
    private static final SoundEvent[] SCARES = {
        SoundEvents.WARDEN_HEARTBEAT, SoundEvents.ENDERMAN_STARE, SoundEvents.GHAST_SCREAM,
        SoundEvents.WITHER_AMBIENT, SoundEvents.ELDER_GUARDIAN_CURSE, SoundEvents.WARDEN_NEARBY_CLOSEST,
        SoundEvents.ENDERMAN_SCREAM, SoundEvents.WOODEN_DOOR_CLOSE };

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        var server = e.getServer();
        ServerLevel ow = server.getLevel(Level.OVERWORLD);
        if (ow == null || server.getTickCount() % 20 != 0) return;
        HorrorData d = HorrorData.get(ow);
        if (d.startTick < 0 && !server.getPlayerList().getPlayers().isEmpty()) { d.startTick = ow.getGameTime(); d.setDirty(); }
        if (d.startTick < 0) return;
        long age = ow.getGameTime() - d.startTick;
        boolean active = age >= DELAY;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            ServerLevel lv = p.serverLevel();
            // phase 1: pressure, intensity grows toward the activation moment
            double chance = active ? 0.04 : 0.01 + 0.05 * ((double) age / DELAY);
            if (lv.random.nextDouble() < chance) {
                double a = lv.random.nextDouble() * Math.PI * 2;
                SoundEvent s = SCARES[lv.random.nextInt(SCARES.length)];
                lv.playSound(null, p.getX() + Math.cos(a) * 8, p.getY(), p.getZ() + Math.sin(a) * 8, s, SoundSource.AMBIENT, 1.0f, 0.5f + lv.random.nextFloat() * 0.4f);
            }
            // phase 2: entities start appearing
            if (active && lv.random.nextDouble() < 0.01 && lv.getEntitiesOfClass(WatcherEntity.class, p.getBoundingBox().inflate(64)).size() < 2) {
                double a = lv.random.nextDouble() * Math.PI * 2;
                int x = (int) (p.getX() + Math.cos(a) * 24), z = (int) (p.getZ() + Math.sin(a) * 24);
                int y = lv.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                WatcherEntity w = ModEntities.WATCHER.get().create(lv);
                if (w != null) { w.moveTo(x + 0.5, y, z + 0.5, 0, 0); lv.addFreshEntity(w); }
            }
        }
    }

    /** Talk to any nearby entity in chat; it answers in its dimension's voice. */
    @SubscribeEvent
    public static void chat(ServerChatEvent e) {
        ServerPlayer p = e.getPlayer();
        ServerLevel lv = p.serverLevel();
        List<WatcherEntity> near = lv.getEntitiesOfClass(WatcherEntity.class, p.getBoundingBox().inflate(48));
        if (near.isEmpty()) return;
        WatcherEntity w = near.get(0);
        String m = e.getRawText().toLowerCase();
        String r;
        if (m.contains("who") || m.contains("кто")) r = "I was here before the world loaded.";
        else if (m.contains("help") || m.contains("помо")) r = "no one is listening. except me.";
        else if (m.contains("where") || m.contains("где")) r = "behind you. no, don't turn around.";
        else if (m.contains("name") || m.contains(p.getName().getString().toLowerCase())) r = "I know your name. I always did.";
        else { String[] x = {"...", "keep talking.", "louder.", "I remember " + p.getName().getString() + ".", "the script is breaking."}; r = x[lv.random.nextInt(x.length)]; }
        final String reply = "<" + w.persona() + "> " + r;
        lv.getServer().execute(() -> lv.getServer().getPlayerList().broadcastSystemMessage(Component.literal(reply), false));
    }
}
