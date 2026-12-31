package com.gabbymaybelle.littlebirds.client;

import com.gabbymaybelle.littlebirds.LittleBird;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * What the birds' models share: each frame the parts go back to their resting pose, the bird's
 * state is read into a {@link BirdRenderState}, and the model animates from that.
 */
public abstract class BirdModel extends HierarchicalModel<LittleBird> {
	private final ModelPart root;
	private final BirdRenderState state = new BirdRenderState();
	private float partialTicks;

	protected BirdModel(ModelPart root) {
		this.root = root;
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void prepareMobModel(LittleBird bird, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	@Override
	public void setupAnim(LittleBird bird, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root.getAllParts().forEach(ModelPart::resetPose);
		BirdRenderState state = this.state;
		state.variant = bird.getVariant();
		float flap = Mth.lerp(this.partialTicks, bird.oFlap, bird.flap);
		float flapSpeed = Mth.lerp(this.partialTicks, bird.oFlapSpeed, bird.flapSpeed);
		state.flapAngle = (Mth.sin(flap) + 1.0F) * flapSpeed;
		state.pose = bird.isRoosting() ? BirdRenderState.Pose.ROOSTING
				: bird.isInSittingPose() || bird.isOnShoulder() ? BirdRenderState.Pose.SITTING
				: bird.isFlying() ? BirdRenderState.Pose.FLYING : BirdRenderState.Pose.STANDING;
		state.xRot = headPitch;
		state.yRot = netHeadYaw;
		state.walkAnimationPos = limbSwing;
		state.walkAnimationSpeed = limbSwingAmount;
		state.greeting = bird.greetTicks > 0 ? bird.greetTicks - this.partialTicks : 0.0F;
		state.shaking = bird.shakeTicks > 0 ? bird.shakeTicks - this.partialTicks : 0.0F;
		state.singing = bird.songTicks > 0 ? bird.songTicks - this.partialTicks : 0.0F;
		this.setupAnim(state);
	}

	/** The bird's own animation, from the state read this frame. */
	protected abstract void setupAnim(BirdRenderState state);
}
