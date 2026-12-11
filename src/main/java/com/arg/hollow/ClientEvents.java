package com.arg.hollow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

public class ClientEvents {
    public static class WatcherRenderer extends MobRenderer<WatcherEntity, HumanoidModel<WatcherEntity>> {
        static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(HollowMod.ID, "textures/entity/watcher.png");
        public WatcherRenderer(EntityRendererProvider.Context c) { super(c, new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER)), 0.5f); }
        @Override public ResourceLocation getTextureLocation(WatcherEntity e) { return TEX; }
    }

    @EventBusSubscriber(modid = HollowMod.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class Mod {
        @SubscribeEvent public static void r(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(ModEntities.WATCHER.get(), WatcherRenderer::new); }
    }

    @EventBusSubscriber(modid = HollowMod.ID, value = Dist.CLIENT)
    public static class Game {
        /** Full moon (phase 0) = blood-red fog; other phases get gradual darkening. */
        @SubscribeEvent public static void fog(ViewportEvent.ComputeFogColor e) {
            var lv = Minecraft.getInstance().level; if (lv == null) return;
            int ph = lv.getMoonPhase();
            if (ph == 0) { e.setRed(0.45f); e.setGreen(0.02f); e.setBlue(0.02f); }
            else { float k = 1f - 0.08f * Math.min(4, ph); e.setRed(e.getRed() * k); e.setGreen(e.getGreen() * k); e.setBlue(e.getBlue() * k); }
        }
    }
}
