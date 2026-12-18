package com.mohgworks.sledsandskates.client;

import com.mohgworks.sledsandskates.SledsAndSkates;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;

public class SledRenderer extends AbstractBoatRenderer {
    private final EntityModel<BoatRenderState> model;

    public SledRenderer(EntityRendererProvider.Context context, String wood, boolean chest) {
        super(context, SledsAndSkates.id("textures/entity/" + (chest ? "chest_sled/" : "sled/") + wood + ".png"));
        this.model = new SledModel(SledModel.create(chest).bakeRoot());
        this.shadowRadius = 0.6F;
    }

    @Override
    protected EntityModel<BoatRenderState> model() {
        return model;
    }
}
