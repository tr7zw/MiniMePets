package dev.tr7zw.minimepets;

import com.google.gson.*;
import com.mojang.authlib.*;
import dev.tr7zw.minimepets.config.*;
import net.minecraft.*;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.resources.*;
import net.minecraft.network.chat.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.block.entity.*;
import org.apache.commons.io.*;

import java.net.*;
import java.nio.charset.*;
import java.util.*;
import java.util.concurrent.*;

public class MiniMeResolver {

    //? if < 1.21.10 {
    /*private static ExecutorService exector = Executors.newFixedThreadPool(1);
    private static Map<UUID, GameProfile> cachedProfiles = new HashMap<>();
    private static WeakHashMap<String, GameProfile> profiles = new WeakHashMap<>();
    private static Map<String, UUID> nameCache = new HashMap<>();
    *///? } else {
    private static WeakHashMap<String, ResolvableProfile> profiles = new WeakHashMap<>();
    //? }
    private static Set<String> invalidNames = new HashSet<>();

    //?if < 1.21.10 {

    /*private static GameProfile getProfile(Component customName) {
        if (customName == null) {
            return null;
        }
        String name = customName.getString();
        if (!profiles.containsKey(name)) {
            profiles.put(name, null); // set to null, so only one attempt to load is made
            if (invalidNames.contains(name)) {
                return null;
            }
            exector.submit(() -> {
                nameCache.computeIfAbsent(name, a -> getUuid(name));
                UUID uuid = nameCache.get(name);
                if (uuid == null) { // not a valid name
                    invalidNames.add(name);
                    return;
                }
                if (cachedProfiles.containsKey(uuid)) {
                    profiles.put(name, cachedProfiles.get(uuid));
                } else {
                    resolveProfile(name, uuid);
                }
            });
        }
        return profiles.get(name);
    }
    
    private static UUID getUuid(String name) {
        String url = "https://api.mojang.com/users/profiles/minecraft/" + name;
        try {
            String UUIDJson = IOUtils.toString(new URL(url), StandardCharsets.UTF_8);
            if (UUIDJson.isEmpty()) {
                return null;
            }
            JsonObject jsonObject = new JsonParser().parse(UUIDJson).getAsJsonObject();
            //            MiniMeShared.LOGGER.info("Got uuid for '" + name + "': " + jsonObject.get("id").getAsString());
            return UUID.fromString(jsonObject.get("id").getAsString().replaceFirst(
                    "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)",
                    "$1-$2-$3-$4-$5"));
        } catch (Exception e) {
            // ignore
        }
        return null;
    }
    
    private static void resolveProfile(String name, UUID uuid) {
        SkullBlockEntity.fetchGameProfile(uuid).thenAccept(prof -> {
            profiles.put(name, prof.get());
            cachedProfiles.put(uuid, prof.get());
        });
    }
    *///? } else {
    private static ResolvableProfile getProfile(Component customName) {
        if (customName == null)
            return null;
        String nameString = customName.getString();
        Config config = MiniMeShared.CONFIG_MANAGER.getConfig();
        if (config.whitelist && !config.names.contains(nameString)) {
            return null;
        } else if (!config.whitelist && config.names.contains(nameString)) {
            return null;
        }
        if (!profiles.containsKey(nameString)) {
            profiles.put(nameString, null);
            if (invalidNames.contains(nameString))
                return null;
            CompletableFuture
                    .supplyAsync(() -> Minecraft.getInstance().services().profileResolver().fetchByName(nameString),
                            Util.nonCriticalIoPool())
                    .thenAcceptAsync(profileOpt -> profileOpt.ifPresentOrElse(
                            profile -> profiles.put(nameString, ResolvableProfile.createResolved(profile)),
                            () -> invalidNames.add(nameString)), Minecraft.getInstance());
        }
        return profiles.get(nameString);
    }

    //? }

    public static PlayerSkin getSkin(Component name) {
        if (name == null)
            return null;
        //? if >= 1.21.10 {
        Config config = MiniMeShared.CONFIG_MANAGER.getConfig();
        // TODO: whitelist/blacklist and cache filling get skipped here, probably needs some refactoring
        if (config.prioritizeServerPlayerSkins) {
            PlayerSkin skin = getServerPlayerSkin(name);
            if (skin != null) {
                return skin;
            }
        }
        ResolvableProfile profile = getProfile(name);
        if (profile == null)
            return null;
        return Minecraft.getInstance().playerSkinRenderCache().lookup(profile).getNow(Optional.empty())
                .map(PlayerSkinRenderCache.RenderInfo::playerSkin).orElse(null);
        //? } else {
        /*Config config = MiniMeShared.CONFIG_MANAGER.getConfig();
        if (config.prioritizeServerPlayerSkins) {
            PlayerSkin skin = getServerPlayerSkin(name);
            if (skin != null)
                return skin;
        }
        GameProfile profile = getProfile(name);
        if (profile == null)
            return null;
        return Minecraft.getInstance().getSkinManager().getInsecureSkin(profile);
        *///? }
    }

    private static PlayerSkin getServerPlayerSkin(Component name) {
        if (name == null)
            return null;
        //? if >= 1.21.10 {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null)
            return null;
        PlayerInfo info = connection.getPlayerInfo(name.getString());
        if (info == null)
            return null;
        ResolvableProfile profile = ResolvableProfile.createResolved(info.getProfile());
        return Minecraft.getInstance().playerSkinRenderCache().lookup(profile).getNow(Optional.empty())
                .map(PlayerSkinRenderCache.RenderInfo::playerSkin).orElse(null);
        //? } else {
        /*ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null)
            return null;
        PlayerInfo info = connection.getPlayerInfo(name.getString());
        if (info == null)
            return null;
        return Minecraft.getInstance().getSkinManager().getInsecureSkin(info.getProfile());
        *///? }
    }

}
