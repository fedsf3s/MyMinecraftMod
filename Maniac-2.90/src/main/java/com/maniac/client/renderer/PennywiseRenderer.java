package com.maniac.client.renderer;

import com.maniac.client.model.PennywiseModel;
import com.maniac.entity.PennywiseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PennywiseRenderer extends MobRenderer<PennywiseEntity, PennywiseModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("maniac", "textures/entity/pennywise.png");

    public PennywiseRenderer(EntityRendererProvider.Context context) {
        super(context, new PennywiseModel(context.bakeLayer(PennywiseModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(PennywiseEntity entity) {
        return TEXTURE;
    }
}
