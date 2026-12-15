package com.maniac.client.renderer;

import com.maniac.client.model.NunModel;
import com.maniac.entity.PennywiseEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class PennywiseRenderer extends MobRenderer<PennywiseEntity, NunModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("maniac", "textures/entity/pennywise.png");

    public PennywiseRenderer(EntityRendererProvider.Context context) {
        super(context, new NunModel(context.bakeLayer(NunModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(PennywiseEntity entity) {
        return TEXTURE;
    }
}
