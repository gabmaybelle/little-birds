package com.gabbymaybelle.littlebirds.client;

import com.gabbymaybelle.littlebirds.LittleBirds;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Draws a zebra finch with {@link ZebraFinchModel}, in the texture of its colour. */
public class ZebraFinchRenderer extends BirdRenderer<ZebraFinchModel> {
	private static final ResourceLocation[] TEXTURES = {
			LittleBirds.id("textures/entity/zebra_finch/zebra_finch_grey.png"),
			LittleBirds.id("textures/entity/zebra_finch/zebra_finch_fawn.png"),
			LittleBirds.id("textures/entity/zebra_finch/zebra_finch_white.png")
	};

	public ZebraFinchRenderer(EntityRendererProvider.Context context) {
		super(context, new ZebraFinchModel(context.bakeLayer(ZebraFinchModel.LAYER)), 0.18F, TEXTURES);
	}
}
