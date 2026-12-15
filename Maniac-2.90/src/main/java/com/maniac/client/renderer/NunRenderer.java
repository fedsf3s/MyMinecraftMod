package com.maniac.client.renderer;

import com.maniac.ManiacMod;
import com.maniac.client.model.NunModel;
import com.maniac.entity.NunEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NunRenderer extends MobRenderer<NunEntity, NunModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");

    public NunRenderer(EntityRendererProvider.Context context) {
        super(context, new NunModel(context.bakeLayer(NunModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(NunEntity entity) {
        return TEXTURE;
    }
}
