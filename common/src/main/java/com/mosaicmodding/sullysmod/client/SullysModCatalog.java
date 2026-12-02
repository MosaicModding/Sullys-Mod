package com.mosaicmodding.sullysmod.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mosaicmodding.sullysmod.SullysMod;
import net.mehvahdjukaar.moonlight.api.client.gui.ModCatalogAPI;
import net.mehvahdjukaar.moonlight.api.util.FileDownloadUtils;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class SullysModCatalog implements ModCatalogAPI.Catalog {
    public static final SullysModCatalog INSTANCE = new SullysModCatalog();
    
    private static final String MOD_LIST_URL = "https://raw.githubusercontent.com/MosaicModding/raw_content/heads/main/our_mods.json";
    private static final Component MM_NAME = Component.literal("M").withStyle(ChatFormatting.RED)
            .append(Component.literal("o").withStyle(ChatFormatting.YELLOW))
            .append(Component.literal("s").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("a").withStyle(ChatFormatting.GREEN))
            .append(Component.literal("i").withStyle(ChatFormatting.AQUA))
            .append(Component.literal("c").withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.literal(" M").withStyle(ChatFormatting.RED))
            .append(Component.literal("o").withStyle(ChatFormatting.YELLOW))
            .append(Component.literal("d").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("d").withStyle(ChatFormatting.GREEN))
            .append(Component.literal("i").withStyle(ChatFormatting.AQUA))
            .append(Component.literal("n").withStyle(ChatFormatting.LIGHT_PURPLE))
            .append(Component.literal("g").withStyle(ChatFormatting.RED));

    private static final Codec<List<ModCatalogAPI.Entry>> LIST_CODEC = ModCatalogAPI.Entry.CODEC.listOf().fieldOf("mods").codec();
    private static final Gson GSON = new Gson();

    private enum State {NOT_STARTED, LOADING, DONE}

    private volatile SullysModCatalog.State state = SullysModCatalog.State.NOT_STARTED;
    private volatile List<ModCatalogAPI.Entry> mods = List.of();
    
    @Override
    public Component author() {
        return MM_NAME;
    }

    @Override
    public List<ModCatalogAPI.Entry> mods() {
        return mods;
    }

    @Override
    public boolean isLoading() {
        return state == SullysModCatalog.State.LOADING;
    }

    @Override
    public void onScreenOpened() {
        if (state != SullysModCatalog.State.NOT_STARTED) return;
        state = SullysModCatalog.State.LOADING;
        Thread t = new Thread(() -> {
            try {
                JsonElement json = GSON.fromJson(FileDownloadUtils.readString(MOD_LIST_URL), JsonElement.class);
                mods = LIST_CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
            } catch (Exception e) {
                SullysMod.LOG.warn("Failed to fetch mods list from {}: {}", MOD_LIST_URL, e.toString());
            }
            state = SullysModCatalog.State.DONE;
        }, "Sullys-Mod Mod List Fetcher");
        t.setDaemon(true);
        t.start();
    }
}
