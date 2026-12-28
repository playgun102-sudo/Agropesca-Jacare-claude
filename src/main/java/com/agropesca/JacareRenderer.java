package com.agropesca.client;

import com.agropesca.AgropescaMod;
import com.agropesca.JacareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class JacareRenderer extends MobRenderer<JacareEntity, JacareRenderState, JacareModel> {
    private static final Identifier TEXTURA =
            AgropescaMod.id("textures/entity/jacare.png");

    public JacareRenderer(EntityRendererProvider.Context context) {
        super(context, new JacareModel(context.bakeLayer(AgropescaClient.JACARE_LAYER)), 0.6F);
    }

    @Override
    public JacareRenderState createRenderState() {
        return new JacareRenderState();
    }

    @Override
    public void extractRenderState(JacareEntity entity, JacareRenderState state, float parcial) {
        super.extractRenderState(entity, state, parcial);
        state.bebado = entity.estaBebado();
    }

    @Override
    public Identifier getTextureLocation(JacareRenderState state) {
        return TEXTURA;
    }
}
