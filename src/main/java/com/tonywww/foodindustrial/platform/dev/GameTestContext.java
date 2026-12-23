package com.tonywww.foodindustrial.platform.dev;

import com.mojang.authlib.GameProfile;
import com.tonywww.foodindustrial.platform.network.PlatformNetwork;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;
//? if >=26.4 {
/*import net.minecraft.world.entity.EntityTypes;
*///?} else {
import net.minecraft.world.entity.EntityType;
//?}
//? if >=1.21 {
/*import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
*///?}

/**
 * What a GameTest sees of the game ({@link PlatformGameTests}): the level, the test area's positions, the test clock and
 * the outcome. It wraps the vanilla helper, whose methods differ between the nodes (the failure type, the mock player).
 */
public final class GameTestContext {
    private final GameTestHelper helper;

    GameTestContext(GameTestHelper helper) {
        this.helper = helper;
    }

    public ServerLevel level() {
        return helper.getLevel();
    }

    /** World position of ({@code x}, {@code y}, {@code z}) in the test area; (0, 0, 0) is its lowest corner, above the floor. */
    public BlockPos pos(int x, int y, int z) {
        return helper.absolutePos(new BlockPos(x, y, z));
    }

    /** Ticks since the test started. */
    public long tick() {
        return helper.getTick();
    }

    /** Runs {@code action} once every tick until the test ends. */
    public void everyTick(Runnable action) {
        helper.onEachTick(action);
    }

    /** The test passed. */
    public void succeed() {
        helper.succeed();
    }

    /** Fails the test unless {@code condition} holds. */
    public void check(boolean condition, String message) {
        if (!condition) {
            throw fail(message);
        }
    }

    /** Fails the test: throws the framework's assertion failure; the return value only lets callers write {@code throw}. */
    public RuntimeException fail(String message) {
        helper.fail(message);
        return new IllegalStateException(message);
    }

    /** Spawns a pig without AI at ({@code x}, {@code y}, {@code z}) of the test area (it stays where it is put). */
    public LivingEntity spawnStill(int x, int y, int z) {
        //? if >=26.4 {
        /*return helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(x, y, z));
        *///?} else {
        return helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(x, y, z));
        //?}
    }

    /** A player standing in the test area, for code that needs one (menus); survival mode. */
    public Player mockPlayer() {
        //? if >=1.21 {
        /*return helper.makeMockPlayer(GameType.SURVIVAL);
        *///?} else {
        return helper.makeMockPlayer();
        //?}
    }

    /**
     * A server player logged in through a connection made in code (vanilla's mock server player; on NeoForge with the
     * channels negotiated, {@link PlatformNetwork#prepareTestConnection}), standing at ({@code x}, {@code y}, {@code z}) of
     * the test area. It goes through the server's login as a real player does (login events, data, network sync), but the
     * server does not tick it, because a player is ticked from its network connection: call {@link ServerPlayer#doTick()}
     * every tick. Remove it with the player list's {@code remove} at the end. Like vanilla's mock it is an anonymous
     * subclass: NeoForge 26.1 tells test players from real ones by the class (its config sync).
     */
    public ServerPlayer connectedPlayer(String name, int x, int y, int z) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), name);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        PlatformNetwork.prepareTestConnection(connection);
        //? if >=1.21 {
        /*CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(server, level, profile, cookie.clientInformation()) {
        };
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        *///?} else {
        ServerPlayer player = new ServerPlayer(server, level, profile) {
        };
        server.getPlayerList().placeNewPlayer(connection, player);
        //?}
        BlockPos at = pos(x, y, z);
        player.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        return player;
    }
}
