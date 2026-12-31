package com.gabbymaybelle.littlebirds.gametest.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Little Birds' NeoForge game tests: a little mod of its own that only
 * {@code :neoforge:runGameTestServer} loads, handing vanilla's test framework one test per check
 * (the checks are in {@link BudgieChecks}). The server has no window, so these run anywhere.
 */
@Mod(LittleBirdsGameTests.MOD_ID)
@GameTestHolder(LittleBirdsGameTests.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LittleBirdsGameTests {
	static final String MOD_ID = "little_birds_gametest";
	/** A 1x1x1 template, for tests that build nothing. */
	private static final String EMPTY = "empty";
	/** An empty 7x5x7 room (tools/make-test-room.py), for a test where a bird moves about: everything stays inside the test's loaded, ticking bounds. */
	private static final String ROOM = "room";
	/** The batches run one after another; the tests in a batch run side by side. */
	private static final String PLAIN = "plain";
	/** A batch of its own for the tests that set the clock to morning, so they don't wake the night tests. */
	private static final String MORNING = "morning";

	public LittleBirdsGameTests(IEventBus modBus) {
		modBus.addListener(RegisterGameTestsEvent.class, event -> event.register(LittleBirdsGameTests.class));
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 20)
	public static void loaded(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.loaded(helper);
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 100)
	public static void budgie_lives(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.lives(helper);
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 40)
	public static void seeds_tame_a_budgie(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.tames(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 1600)
	public static void a_budgie_sleeps_on_its_perch(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.roosts(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 200)
	public static void a_budgie_greets_its_owner(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.greets(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 1600)
	public static void a_budgie_rides_a_shoulder(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.shoulder(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 1200)
	public static void a_perch_seats_one_bird(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.oneSeat(helper);
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 20)
	public static void wild_budgies_follow_the_settings(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.spawnRules(helper);
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 20)
	public static void savannas_and_jungles_spawn_budgies(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.biomes(helper);
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 40)
	public static void a_cockatiel_lives_and_tames(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.cockatiel(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 2400)
	public static void lovebirds_pair_and_share_a_perch(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.lovebirds(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 1200)
	public static void fed_budgies_make_a_chick(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.breeding(helper);
	}

	@GameTest(template = ROOM, batch = PLAIN, timeoutTicks = 2400)
	public static void a_lovebird_pair_makes_a_chick(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.lovebirdChick(helper);
	}

	@GameTest(template = EMPTY, batch = PLAIN, timeoutTicks = 40)
	public static void treats_snacks_and_a_no_thank_you(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.eating(helper);
	}

	@GameTest(template = ROOM, batch = MORNING, timeoutTicks = 600)
	public static void a_canary_sings_in_the_morning(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.canary(helper);
	}

	@GameTest(template = ROOM, batch = MORNING, timeoutTicks = 2400)
	public static void zebra_finches_keep_company_and_answer(GameTestHelper helper) {
		BudgieChecks.keepLoaded(helper);
		BudgieChecks.zebraFinches(helper);
	}
}
