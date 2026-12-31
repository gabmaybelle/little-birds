package com.gabbymaybelle.littlebirds.client;

/**
 * What a bird's model animates from each frame: which of its colours it is, how hard it's
 * flapping, its pose, where its head looks, how its legs are stepping, and whether it's saying
 * hello. {@link BirdModel} fills it from the bird.
 */
public class BirdRenderState {
	public enum Pose {
		FLYING, STANDING, SITTING,
		/** Asleep on its perch: sitting, with the head tucked down. */
		ROOSTING
	}

	public int variant;
	public float flapAngle;
	public Pose pose = Pose.STANDING;
	/** Where the head looks, in degrees: up and down, and left and right of the body. */
	public float xRot;
	public float yRot;
	/** The walk: how far along its steps the bird is, and how fast it is stepping. */
	public float walkAnimationPos;
	public float walkAnimationSpeed;
	/** How far into its greeting the bird is, in ticks with the frame's fraction; 0 when it isn't greeting. */
	public float greeting;
	/** How far into a head shake (a refused food) the bird is, in ticks; 0 when it isn't shaking. */
	public float shaking;
	/** How far into its song the bird is, in ticks; 0 when it isn't singing. */
	public float singing;
}
