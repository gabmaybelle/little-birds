package com.gabbymaybelle.littlebirds;

import static com.gabbymaybelle.littlebirds.ClientTest.check;
import static com.gabbymaybelle.littlebirds.ClientTest.command;
import static com.gabbymaybelle.littlebirds.ClientTest.createWorld;
import static com.gabbymaybelle.littlebirds.ClientTest.onServer;
import static com.gabbymaybelle.littlebirds.ClientTest.run;
import static com.gabbymaybelle.littlebirds.ClientTest.screenshot;
import static com.gabbymaybelle.littlebirds.ClientTest.server;
import static com.gabbymaybelle.littlebirds.ClientTest.waitTicks;
import static com.gabbymaybelle.littlebirds.ClientTest.waitUntil;

import com.gabbymaybelle.littlebirds.client.BirdRenderer;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The NeoForge jar's in-game test: the part of the Fabric game test (fabric/src/gametest) that
 * needs a real game on NeoForge. All five birds are drawn with their own renderer and texture; a
 * budgie rides its owner's shoulder to the Nether and back, through NeoForge's own
 * player-changed-dimension event; it is set down on a perch and settles there; and at night the
 * client knows it is asleep. The rest of the birds' behaviour is in the server game tests.
 */
final class LittleBirdsClientTest {
	private static final List<Supplier<? extends EntityType<? extends LittleBird>>> TYPES = List.of(
			Birds.BUDGIE, Birds.COCKATIEL, Birds.LOVEBIRD, Birds.CANARY, Birds.ZEBRA_FINCH);

	/** Where the player starts, on the ground. */
	private static BlockPos home;
	/** The budgie on the server; replaced by the new one each time it changes worlds. */
	private static LittleBird budgie;

	private LittleBirdsClientTest() {
	}

	static void steps() {
		createWorld("little_birds-clienttest");
		// Quiet chat, so the screenshots show the birds.
		command("gamerule sendCommandFeedback false");
		command("gamerule announceAdvancements false");
		command("gamerule doDaylightCycle false");
		command("gamerule doMobSpawning false");
		command("time set noon");
		run(mc -> home = mc.player.blockPosition());
		birds();
		shoulder();
		perch();
	}

	/** The five birds stand in a row in front of the player, each drawn by its own renderer with a texture that exists. */
	private static void birds() {
		server(s -> {
			ServerLevel level = s.overworld();
			for (int i = 0; i < TYPES.size(); i++) {
				LittleBird bird = TYPES.get(i).get().create(level);
				bird.moveTo(home.getX() - 2 + i + 0.5, home.getY(), home.getZ() + 3.5, 180.0F, 0.0F);
				bird.setYBodyRot(180.0F);
				bird.setYHeadRot(180.0F);
				bird.setNoAi(true);
				level.addFreshEntity(bird);
			}
			player(s).teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.0F, 20.0F);
		});
		waitTicks(100);
		run(mc -> {
			for (Supplier<? extends EntityType<? extends LittleBird>> type : TYPES) {
				String name = pathOf(type);
				LittleBird seen = null;
				for (Entity entity : mc.level.entitiesForRendering()) {
					if (entity.getType() == type.get()) {
						seen = (LittleBird) entity;
					}
				}
				check(seen != null, "the client sees the " + name);
				if (seen == null) {
					continue;
				}
				EntityRenderer<? super LittleBird> renderer = mc.getEntityRenderDispatcher().getRenderer(seen);
				check(renderer instanceof BirdRenderer<?>, "the " + name + " is drawn by its own renderer");
				ResourceLocation texture = renderer.getTextureLocation(seen);
				check(mc.getResourceManager().getResource(texture).isPresent(), "the " + name + "'s texture is in the jar (" + texture + ")");
			}
		});
		screenshot("neoforge_birds");
		for (Supplier<? extends EntityType<? extends LittleBird>> type : TYPES) {
			command("kill @e[type=" + LittleBirds.MOD_ID + ":" + pathOf(type) + "]");
		}
		waitTicks(10);
	}

	/** A tamed budgie gets on its owner's shoulder, and goes to the Nether and back with them. */
	private static void shoulder() {
		server(s -> {
			ServerLevel level = s.overworld();
			budgie = Birds.BUDGIE.get().create(level);
			budgie.moveTo(home.getX() + 1.5, home.getY(), home.getZ() + 0.5, 0.0F, 0.0F);
			budgie.tame(player(s));
			level.addFreshEntity(budgie);
			player(s).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			player(s).setShiftKeyDown(true);
		});
		waitTicks(5);
		server(s -> budgie.mobInteract(player(s), InteractionHand.MAIN_HAND));
		waitTicks(5);
		run(mc -> check(onServer(mc, s -> budgie.isOnShoulder()), "a sneak-use with an empty hand puts the budgie on its owner's shoulder"));
		run(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
		waitTicks(10);
		screenshot("neoforge_shoulder");
		run(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
		server(s -> {
			player(s).setShiftKeyDown(false);
			netherRoom(s);
		});
		command("execute in minecraft:the_nether run tp @a 8.5 100.0 8.5");
		waitUntil("in the Nether, the budgie is on its owner's shoulder", 1200, mc -> onServer(mc, s -> {
			budgie = onShoulderIn(s, Level.NETHER);
			return budgie != null;
		}));
		server(s -> player(s).teleportTo(s.overworld(), home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.0F, 0.0F));
		waitUntil("and back in the Overworld it is on the shoulder again", 1200, mc -> onServer(mc, s -> {
			budgie = onShoulderIn(s, Level.OVERWORLD);
			return budgie != null;
		}));
		waitTicks(40);
		run(mc -> {
			check(onServer(mc, s -> budgie != null && budgie.isAlive() && budgie.isOnShoulder()), "it is still there, alive, two seconds later");
			boolean seen = false;
			for (Entity entity : mc.level.entitiesForRendering()) {
				seen |= entity instanceof LittleBird bird && bird.isOnShoulder() && entity.distanceTo(mc.player) < 3.0F;
			}
			check(seen, "and the client sees it on the shoulder after the trip");
		});
	}

	/** Using a perch with the budgie on the shoulder sets it down there; it settles, and at night the client knows it sleeps. */
	private static void perch() {
		BlockPos[] perch = { null };
		server(s -> {
			ServerLevel level = s.overworld();
			perch[0] = home.offset(-3, 0, 3);
			level.setBlockAndUpdate(perch[0].below(), Blocks.OAK_PLANKS.defaultBlockState());
			level.setBlockAndUpdate(perch[0], Perch.BLOCK.get().defaultBlockState().setValue(PerchBlock.FACING, Direction.NORTH));
			level.getBlockState(perch[0]).useWithoutItem(level, player(s), new BlockHitResult(Vec3.atCenterOf(perch[0]), Direction.UP, perch[0], false));
		});
		waitTicks(5);
		run(mc -> check(onServer(mc, s -> budgie != null && !budgie.isOnShoulder() && perch[0].equals(budgie.getPerch())),
				"using the perch with a bird on the shoulder sets it down there, and the perch is its home"));
		waitUntil("it settles on the perch", 300, mc -> onServer(mc, s -> budgie != null && budgie.isPerched()));
		server(s -> player(s).teleportTo(s.overworld(), perch[0].getX() + 0.5, perch[0].getY(), perch[0].getZ() - 2.5, 0.0F, 10.0F));
		command("time set midnight");
		waitTicks(40);
		run(mc -> {
			check(onServer(mc, s -> budgie != null && budgie.isRoosting()), "at night it sleeps on its perch");
			boolean asleep = false;
			for (Entity entity : mc.level.entitiesForRendering()) {
				asleep |= entity instanceof LittleBird bird && bird.isRoosting();
			}
			check(asleep, "and the client knows it is asleep, so it is drawn with its head tucked");
		});
		screenshot("neoforge_asleep");
	}

	/** The budgie on the player's shoulder in that world, or null if the player or the bird isn't there yet. */
	private static LittleBird onShoulderIn(MinecraftServer server, net.minecraft.resources.ResourceKey<Level> world) {
		ServerPlayer player = player(server);
		if (player.level().dimension() != world) {
			return null;
		}
		List<Budgie> birds = player.serverLevel().getEntitiesOfClass(Budgie.class, player.getBoundingBox().inflate(3.0), LittleBird::isOnShoulder);
		return birds.isEmpty() ? null : birds.getFirst();
	}

	/**
	 * A small obsidian room in the Nether for the world-change check to arrive in. The open Nether
	 * can put the player in lava or inside rock, which a bird on the shoulder does not survive.
	 */
	private static void netherRoom(MinecraftServer server) {
		ServerLevel nether = server.getLevel(Level.NETHER);
		nether.getChunk(0, 0);
		for (BlockPos pos : BlockPos.betweenClosed(4, 99, 4, 12, 105, 12)) {
			boolean wall = pos.getX() == 4 || pos.getX() == 12 || pos.getY() == 99 || pos.getY() == 105 || pos.getZ() == 4 || pos.getZ() == 12;
			nether.setBlockAndUpdate(pos, (wall ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState());
		}
	}

	/** The bird's id without the namespace; asked only once the game has registered it. */
	private static String pathOf(Supplier<? extends EntityType<? extends LittleBird>> type) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(type.get()).getPath();
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}
}
