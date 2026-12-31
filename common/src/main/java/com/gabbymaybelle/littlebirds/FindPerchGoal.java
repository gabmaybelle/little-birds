package com.gabbymaybelle.littlebirds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

/**
 * A tamed bird without a home looks around now and then for a perch to make its own: the nearest
 * one within reach that no other budgie has claimed. It takes nothing from the other goals (no
 * flags), so it runs alongside whatever the bird is doing.
 */
public class FindPerchGoal extends Goal {
	/** How far, in blocks, a bird looks for a perch. */
	public static final int REACH = 8;
	private static final int REACH_UP = 4;

	private final LittleBird bird;
	private @Nullable BlockPos found;

	public FindPerchGoal(LittleBird bird) {
		this.bird = bird;
	}

	@Override
	public boolean canUse() {
		if (!this.bird.isTame() || this.bird.hasPerch() || this.bird.getRandom().nextInt(reducedTickDelay(100)) != 0) {
			return false;
		}
		this.found = this.nearestFreePerch();
		return this.found != null;
	}

	@Override
	public boolean canContinueToUse() {
		return false;
	}

	@Override
	public void start() {
		if (this.found != null) {
			this.bird.setPerch(this.found);
		}
	}

	private @Nullable BlockPos nearestFreePerch() {
		BlockPos at = this.bird.blockPosition();
		BlockPos nearest = null;
		double best = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(at.offset(-REACH, -REACH_UP, -REACH), at.offset(REACH, REACH_UP, REACH))) {
			if (this.bird.level().getBlockState(pos).is(Perch.BLOCK.get())) {
				double distance = pos.distToCenterSqr(this.bird.position());
				if (distance < best && !this.claimedByAnother(pos)) {
					best = distance;
					nearest = pos.immutable();
				}
			}
		}
		return nearest;
	}

	/**
	 * A perch another bird already calls home is taken, unless the two share (a lovebird and its
	 * partner, two finches) and there is room: a bar seats this bird and its perch mates, no more.
	 */
	private boolean claimedByAnother(BlockPos perch) {
		return !PerchBlock.hasSeatFor(this.bird, this.bird.level(), perch);
	}
}
