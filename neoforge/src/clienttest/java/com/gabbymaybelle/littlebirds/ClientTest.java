package com.gabbymaybelle.littlebirds;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * A small step-by-step in-game test for the NeoForge jar, since NeoForge has no client game test
 * framework like Fabric's. It only runs in the `clientTest` run (`./gradlew :neoforge:runClientTest`),
 * which sets the system property below; this source set is never in the jar players get.
 *
 * <p>Each step runs on the game's own thread, one or more ticks at a time. Every check is printed
 * as it is made; a failed one is kept, and when the steps are done the game closes, with a crash
 * (and so a failed Gradle task) if any check failed. A watchdog ends a run that hangs.
 */
@EventBusSubscriber(modid = LittleBirds.MOD_ID, value = Dist.CLIENT)
final class ClientTest {
	static final boolean ENABLED = Boolean.getBoolean(LittleBirds.MOD_ID + ".clienttest");
	/** A run that takes longer than this has hung (the game thread may be stuck, so a separate thread checks). */
	private static final long WATCHDOG_MILLIS = 10 * 60 * 1000;

	/** One step: returns true once it's done, and is called again next tick until then. */
	interface Step {
		boolean tick(Minecraft mc);
	}

	private static final Deque<Step> STEPS = new ArrayDeque<>();
	private static final List<String> FAILED = new ArrayList<>();
	private static boolean started;
	private static boolean finished;

	private ClientTest() {
	}

	/** Runs once. */
	static void run(Consumer<Minecraft> action) {
		STEPS.add(mc -> {
			action.accept(mc);
			return true;
		});
	}

	/** Waits this many ticks. */
	static void waitTicks(int ticks) {
		int[] left = { ticks };
		STEPS.add(mc -> --left[0] <= 0);
	}

	/** Waits until the condition holds; the wait itself is a check, failed after this many ticks. */
	static void waitUntil(String what, int timeoutTicks, Predicate<Minecraft> condition) {
		int[] waited = { 0 };
		STEPS.add(mc -> {
			if (condition.test(mc)) {
				check(true, what);
				return true;
			}
			if (++waited[0] > timeoutTicks) {
				check(false, what + " (waited " + timeoutTicks + " ticks)");
				return true;
			}
			return false;
		});
	}

	/** Runs this on the singleplayer server's own thread and hands back what it returns. */
	static <T> T onServer(Minecraft mc, Function<MinecraftServer, T> action) {
		IntegratedServer server = mc.getSingleplayerServer();
		if (server == null) {
			throw new AssertionError("No singleplayer server");
		}
		return server.submit(() -> action.apply(server)).join();
	}

	/** A step that runs this on the server's thread. */
	static void server(Consumer<MinecraftServer> action) {
		run(mc -> onServer(mc, s -> {
			action.accept(s);
			return null;
		}));
	}

	/** Runs a command on the singleplayer server as an operator, then gives it a few ticks to reach the client. */
	static void command(String command) {
		server(s -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), command));
		waitTicks(4);
	}

	/** Saves a screenshot in the run's screenshots folder under this name. */
	static void screenshot(String name) {
		run(mc -> Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), message -> {}));
		waitTicks(2);
	}

	/** Notes a check: printed either way, and kept if it failed. */
	static void check(boolean condition, String message) {
		System.out.println("[little_birds_clienttest] " + (condition ? "ok   " : "FAIL ") + message);
		if (!condition) {
			FAILED.add(message);
		}
	}

	/**
	 * Creates a fresh flat creative world with commands on, and waits until the player is in it. The
	 * folder gets the time in its name, so a run never reopens a world an earlier run left behind.
	 */
	static void createWorld(String baseName) {
		String name = baseName + "-" + System.currentTimeMillis();
		waitUntil("the title screen comes up", 2400, mc -> mc.getOverlay() == null && mc.screen != null);
		run(mc -> mc.createWorldOpenFlows().createFreshLevel(name,
				new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
				new WorldOptions(1L, false, false),
				registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(),
				mc.screen));
		waitUntil("the player is in a new world", 2400, mc -> mc.player != null && mc.level != null && mc.screen == null);
		// Time for the chunks around the player to arrive and draw.
		waitTicks(60);
	}

	@SubscribeEvent
	static void onTick(ClientTickEvent.Post event) {
		if (!ENABLED || finished) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (!started) {
			started = true;
			LittleBirds.LOGGER.info("Little Birds: client test starting");
			Thread watchdog = new Thread(() -> {
				try {
					Thread.sleep(WATCHDOG_MILLIS);
				} catch (InterruptedException e) {
					return;
				}
				LittleBirds.LOGGER.error("Little Birds: client test hung for {} minutes; stopping", WATCHDOG_MILLIS / 60000);
				Runtime.getRuntime().halt(3);
			}, "Little Birds client test watchdog");
			watchdog.setDaemon(true);
			watchdog.start();
			LittleBirdsClientTest.steps();
		}
		Step step = STEPS.peek();
		if (step == null) {
			finished = true;
			if (!FAILED.isEmpty()) {
				throw new AssertionError(FAILED.size() + " check(s) failed: " + String.join("; ", FAILED));
			}
			LittleBirds.LOGGER.info("Little Birds: client test passed, every check");
			mc.stop();
			return;
		}
		if (step.tick(mc)) {
			STEPS.poll();
		}
	}
}
