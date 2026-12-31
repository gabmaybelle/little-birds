package com.gabbymaybelle.littlebirds.client;

import com.gabbymaybelle.littlebirds.LittleBird;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws a little bird with its model, in the texture of its colour; each bird gives its model and textures. */
public class BirdRenderer<M extends BirdModel> extends MobRenderer<LittleBird, M> {
	private final ResourceLocation[] textures;

	public BirdRenderer(EntityRendererProvider.Context context, M model, float shadow, ResourceLocation[] textures) {
		super(context, model, shadow);
		this.textures = textures;
	}

	@Override
	public ResourceLocation getTextureLocation(LittleBird bird) {
		return this.textures[Mth.clamp(bird.getVariant(), 0, this.textures.length - 1)];
	}

	/** A chick is drawn at its age's size (vanilla's models do this inside the model; these do it here). */
	@Override
	protected void scale(LittleBird bird, PoseStack poseStack, float partialTicks) {
		float ageScale = bird.getAgeScale();
		if (ageScale != 1.0F) {
			poseStack.scale(ageScale, ageScale, ageScale);
		}
	}

	/** A bird on your own shoulder isn't drawn while you look out of your own eyes, like vanilla's shoulder parrots. */
	@Override
	public void render(LittleBird bird, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
		Minecraft minecraft = Minecraft.getInstance();
		boolean hidden = bird.isOnShoulder() && bird.getOwner() == minecraft.getCameraEntity() && minecraft.options.getCameraType().isFirstPerson();
		if (!hidden) {
			super.render(bird, yaw, partialTicks, poseStack, buffers, light);
		}
	}
}
