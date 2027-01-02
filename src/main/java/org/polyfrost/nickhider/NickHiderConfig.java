package org.polyfrost.nickhider;

import net.minecraft.client.Minecraft;
import org.apache.commons.lang3.RandomStringUtils;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.annotations.Button;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;

public class NickHiderConfig extends Config {
    public enum SkinSource { UNCHANGED, DEFAULT, REAL }

    @MasterToggle
    public static boolean enabled = false;

    @Text(title = "Name Seed", description = "Fake names are generated from this. Friends with the same seed see the same fake names.")
    public static String nameSeed = RandomStringUtils.random(6, true, true);

    @Switch(title = "Hide My Nick", description = "Show your real name wherever your Hypixel nick appears.", subcategory = "Names")
    public static boolean hideMyNick = true;

    @Switch(title = "Hide Other Players", description = "Replace other players' names with fake ones.", subcategory = "Names")
    public static boolean hideOtherPlayers = false;

    @Text(title = "Fake Name Prefix", description = "Text placed before every fake name.", subcategory = "Names")
    public static String fakeNamePrefix = "Player-";

    @Text(title = "Fake Name Suffix", description = "Text placed after every fake name.", subcategory = "Names")
    public static String fakeNameSuffix = "";

    @Dropdown(title = "My Skin", description = "While nicked, Hypixel gives you a random skin. Real Skin shows your account's skin and cape instead.", subcategory = "Skins", options = {"Unchanged", "Steve/Alex", "Real Skin"})
    public static SkinSource mySkin = SkinSource.UNCHANGED;

    @Dropdown(title = "Other Players' Skins", description = "Show other players with their own skin, Steve/Alex, or your real skin.", subcategory = "Skins", options = {"Unchanged", "Steve/Alex", "My Real Skin"})
    public static SkinSource otherPlayersSkins = SkinSource.UNCHANGED;

    @Button(title = "Forget Names", description = "Forget every detected nick and fake name.", text = "Forget")
    private void forgetNames() {
        NickHider.reset();
    }

    @Button(title = "Refresh Account", description = "Re-read your account name and UUID, e.g. after switching accounts.", text = "Refresh")
    private void refreshAccount() {
        NickHider.profile = Minecraft.getMinecraft().getSession().getProfile();
    }

    public NickHiderConfig() {
        super("nickhider.json", "/assets/nickhider/icon.png", "NickHider", Category.HYPIXEL);
        for (String option : new String[]{"enabled", "nameSeed", "hideMyNick", "hideOtherPlayers", "fakeNamePrefix", "fakeNameSuffix"}) {
            addCallback(option, NickHider::reset);
        }
        for (String option : new String[]{"nameSeed", "fakeNamePrefix", "fakeNameSuffix"}) {
            addDependency(option, "hideOtherPlayers");
        }
    }

    @Override
    protected void onInitialized(Tree tree) {
        NickHider.reset();
    }
}
