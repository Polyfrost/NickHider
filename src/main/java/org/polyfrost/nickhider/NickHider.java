package org.polyfrost.nickhider;

import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.ornithemc.osl.entrypoints.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.polyfrost.nickhider.NickHiderConfig.SkinSource;
import org.polyfrost.nickhider.mixins.GuiScreenBookAccessor;
import org.polyfrost.oneconfig.api.commands.v1.CommandManager;
import org.polyfrost.oneconfig.api.event.v1.EventManager;
import org.polyfrost.oneconfig.api.event.v1.events.InitializationEvent;
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent;
import org.polyfrost.oneconfig.api.hypixel.v1.HypixelUtils;
import org.polyfrost.oneconfig.utils.v1.Multithreading;
import org.polyfrost.oneconfig.utils.v1.NetworkUtils;
import org.polyfrost.oneconfig.utils.v1.dsl.ScreensKt;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class NickHider implements ModInitializer {
    private static final Logger LOGGER = LogManager.getLogger("NickHider");
    private static final Pattern NEW_NICK = Pattern.compile("We've generated a random username for you: \\s*(?<nick>\\S+)");
    private static final Pattern UUID_PATTERN = Pattern.compile("^([0-9a-f]{8})-([0-9a-f]{4})-([0-9a-f]{4})-([0-9a-f]{4})-([0-9a-f]{12})$", Pattern.CASE_INSENSITIVE);

    private static final List<String> WORDS = loadWords();
    private static final Map<String, String> cache = new HashMap<>();
    private static final Map<String, String> replacements = new LinkedHashMap<>();
    private static Pattern anyName, anyShown;
    private static final Map<String, String> shownToReal = new HashMap<>();
    private static final Pattern NEVER = Pattern.compile("(?!)");
    private static final Map<String, String> uuidToName = new ConcurrentHashMap<>();
    private static String playerRealSkinType = "default";
    private static ResourceLocation playerSkin, playerCape;
    private static boolean startedLoadingSkin;
    static GameProfile profile;

    @Override
    public void init() {
        EventManager.register(InitializationEvent.class, () -> {
            profile = Minecraft.getMinecraft().getSession().getProfile();
            NickHiderConfig config = new NickHiderConfig();
            config.preload();
            CommandManager.INSTANCE.register(ScreensKt.addDefaultCommand(config, "nickhider"));
        });
        EventManager.register(TickEvent.Start.class, () -> {
            if (!active()) return;
            bookCheck();
            profileCheck();
        });
    }

    private static List<String> loadWords() {
        try (InputStream in = NickHider.class.getResourceAsStream("/assets/nickhider/words.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static boolean active() {
        return NickHiderConfig.enabled && HypixelUtils.isHypixel();
    }

    private static String getPseudo(String input) {
        SplittableRandom random = new SplittableRandom((NickHiderConfig.nameSeed + input).hashCode());
        String name = WORDS.get(random.nextInt(WORDS.size())) + WORDS.get(random.nextInt(WORDS.size()));
        return NickHiderConfig.fakeNamePrefix + name + NickHiderConfig.fakeNameSuffix + (NickHiderConfig.fakeNamePrefix.equalsIgnoreCase("Player-") ? "" : "*");
    }

    private static void bookCheck() {
        if (!NickHiderConfig.hideMyNick || !(Minecraft.getMinecraft().currentScreen instanceof GuiScreenBookAccessor book)) return;
        NBTTagList pages = book.getBookPages();
        int page = book.getCurrPage();
        if (pages == null || page >= pages.tagCount()) return;
        try {
            String text = IChatComponent.Serializer.jsonToComponent(pages.getStringTagAt(page)).getUnformattedText().replace("\n", " ");
            Matcher matcher = NEW_NICK.matcher(EnumChatFormatting.getTextWithoutFormattingCodes(text));
            if (matcher.find()) remap(matcher.group("nick"), profile.getName());
        } catch (Exception e) {
            LOGGER.error("Failed to read book.", e);
        }
    }

    private static void profileCheck() {
        if (!NickHiderConfig.hideMyNick && !NickHiderConfig.hideOtherPlayers) return;
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.sendQueue == null) return;
        for (NetworkPlayerInfo info : player.sendQueue.getPlayerInfoMap()) {
            GameProfile gameProfile = info.getGameProfile();
            String name = gameProfile.getName();
            if (gameProfile.getId() != null && gameProfile.getId().equals(profile.getId())) {
                if (NickHiderConfig.hideMyNick && !name.equalsIgnoreCase(profile.getName())) remap(name, profile.getName());
            } else if (NickHiderConfig.hideOtherPlayers && !replacements.containsKey(name.toLowerCase(Locale.ROOT))) {
                remap(name, getPseudo(name));
            }
        }
    }

    public static boolean onChat(IChatComponent message, GuiNewChat chat) {
        if (!active() || !NickHiderConfig.hideOtherPlayers) return false;
        for (IChatComponent component : message.getSiblings()) {
            if (!(component instanceof ChatComponentText)) continue;
            ChatStyle style = component.getChatStyle();
            ClickEvent click = style.getChatClickEvent();
            HoverEvent hover = style.getChatHoverEvent();
            if (click == null || click.getAction() != ClickEvent.Action.RUN_COMMAND) continue;
            if (hover == null || hover.getAction() != HoverEvent.Action.SHOW_TEXT) continue;
            String[] split = click.getValue().split(" ");
            if (split.length != 2 || !UUID_PATTERN.matcher(split[1]).matches()) continue;

            String uuid = split[1].replace("-", "").toLowerCase(Locale.ROOT);
            if (profile.getId() != null && uuid.equals(profile.getId().toString().replace("-", ""))) continue;
            Minecraft mc = Minecraft.getMinecraft();
            Multithreading.submit(() -> {
                String username = uuidToName.computeIfAbsent(uuid, NickHider::fetchName);
                mc.addScheduledTask(() -> {
                    if (!username.isEmpty() && NickHiderConfig.hideOtherPlayers) remap(username, getPseudo(username));
                    chat.printChatMessageWithOptionalDeletion(message, 0);
                });
            });
            return true;
        }
        return false;
    }

    private static String fetchName(String uuid) {
        try {
            String json = NetworkUtils.getString("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid);
            if (json == null) return "";
            JsonObject obj = new JsonParser().parse(json).getAsJsonObject();
            return obj.has("name") ? obj.get("name").getAsString() : "";
        } catch (Exception e) {
            LOGGER.error("Failed to fetch username.", e);
            return "";
        }
    }

    static void reset() {
        replacements.clear();
        anyName = null;
        cache.clear();
    }

    private static void remap(String key, String newKey) {
        key = key.toLowerCase(Locale.ROOT);
        if (key.isEmpty() || key.contains(" ") || replacements.containsKey(key)) return;
        replacements.put(key, key.length() > 2 ? newKey : key);
        anyName = null;
        cache.clear();
    }

    private static void rebuildPatterns() {
        List<String> masked = replacements.keySet().stream()
            .filter(real -> !real.equalsIgnoreCase(replacements.get(real)))
            .toList();
        shownToReal.clear();
        for (String real : longestFirst(masked)) {
            shownToReal.putIfAbsent(replacements.get(real).toLowerCase(Locale.ROOT), real);
        }
        anyName = anyOf(masked);
        anyShown = anyOf(shownToReal.keySet());
    }

    private static Pattern anyOf(Collection<String> names) {
        if (names.isEmpty()) return NEVER;
        return Pattern.compile(longestFirst(names).stream().map(Pattern::quote).collect(Collectors.joining("|")), Pattern.CASE_INSENSITIVE);
    }

    private static List<String> longestFirst(Collection<String> names) {
        return names.stream().sorted(Comparator.comparingInt(String::length).reversed()).toList();
    }

    private static String replace(Pattern pattern, Map<String, String> names, String text) {
        return pattern.matcher(text).replaceAll(m -> Matcher.quoteReplacement(names.get(m.group().toLowerCase(Locale.ROOT))));
    }

    public static String apply(String input) {
        if (input == null || replacements.isEmpty() || !NickHiderConfig.enabled) return input;
        String cached = cache.get(input);
        if (cached != null) return cached;
        if (anyName == null) rebuildPatterns();
        if (cache.size() > 5000) cache.clear();
        String result = replace(anyName, replacements, input);
        cache.put(input, result);
        return result;
    }

    public static String out(String chat) {
        if (!NickHiderConfig.enabled || replacements.isEmpty()) return chat;
        if (anyName == null) rebuildPatterns();
        return replace(anyShown, shownToReal, chat);
    }

    public static String[] tabComplete(String[] in, String soFar) {
        if (!NickHiderConfig.enabled || replacements.isEmpty()) return in;
        for (int i = 0; i < in.length; i++) {
            in[i] = apply(in[i]);
        }
        String[] split = soFar.split(" ");
        String last = split.length == 0 ? "" : split[split.length - 1].toLowerCase(Locale.ROOT);
        Set<String> names = Sets.newHashSet(in);
        for (String shown : replacements.values()) {
            if (shown.toLowerCase(Locale.ROOT).startsWith(last)) names.add(shown);
        }
        return names.toArray(new String[0]);
    }

    private static boolean isOwn(UUID uuid) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        return player != null && uuid != null && uuid.equals(player.getUniqueID());
    }

    private static SkinSource skinSource(UUID id) {
        if (!NickHiderConfig.enabled) return SkinSource.UNCHANGED;
        return isOwn(id) ? NickHiderConfig.mySkin : NickHiderConfig.otherPlayersSkins;
    }

    public static void skin(UUID id, CallbackInfoReturnable<ResourceLocation> cir) {
        SkinSource source = skinSource(id);
        if (source == SkinSource.UNCHANGED) return;
        ResourceLocation real = source == SkinSource.REAL ? getPlayerSkin() : null;
        cir.setReturnValue(real != null ? real : DefaultPlayerSkin.getDefaultSkin(id));
    }

    public static void skinType(UUID id, CallbackInfoReturnable<String> cir) {
        if (skinSource(id) == SkinSource.REAL && getPlayerSkin() != null) {
            cir.setReturnValue(playerRealSkinType);
        }
    }

    public static void cape(UUID id, CallbackInfoReturnable<ResourceLocation> cir) {
        if (cir.getReturnValue() == null && isOwn(id) && skinSource(id) == SkinSource.REAL) {
            cir.setReturnValue(playerCape);
        }
    }

    private static ResourceLocation getPlayerSkin() {
        if (playerSkin == null && !startedLoadingSkin && profile != null) {
            startedLoadingSkin = true;
            Minecraft.getMinecraft().getSkinManager().loadProfileTextures(profile, (type, location, texture) -> {
                if (type == MinecraftProfileTexture.Type.SKIN) {
                    playerSkin = location;
                    String model = texture.getMetadata("model");
                    playerRealSkinType = model == null ? "default" : model;
                } else if (type == MinecraftProfileTexture.Type.CAPE) {
                    playerCape = location;
                }
            }, true);
        }
        return playerSkin;
    }
}
