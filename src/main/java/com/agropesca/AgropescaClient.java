package com.agropesca.client;

import com.agropesca.AgropescaMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class AgropescaClient implements ClientModInitializer {
    public static final ModelLayerLocation JACARE_LAYER =
            new ModelLayerLocation(AgropescaMod.id("jacare"), "main");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(JACARE_LAYER, JacareModel::criarModelo);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                AgropescaMod.JACARE, JacareRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER,
                AgropescaMod.PINGA_ENTITY, ThrownItemRenderer::new);
    }
}
