package org.polyfrost.nickhider;

import net.minecraft.client.Minecraft;
import org.apache.commons.lang3.RandomStringUtils;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.annotations.Button;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;

public class NickHiderConfig extends Config {
    public enum SkinSource { UNCHANGED, DEFAULT, REAL }

    @MasterToggle
    public static boolean enabled = false;

    @Text(title = "nickhider.config.name_seed", description = "nickhider.config.name_seed.description")
    public static String nameSeed = RandomStringUtils.random(6, true, true);

    @Switch(title = "nickhider.config.hide_my_nick", description = "nickhider.config.hide_my_nick.description", subcategory = "nickhider.config.subcategory.names")
    public static boolean hideMyNick = true;

    @Switch(title = "nickhider.config.hide_other_players", description = "nickhider.config.hide_other_players.description", subcategory = "nickhider.config.subcategory.names")
    public static boolean hideOtherPlayers = false;

    @Text(title = "nickhider.config.fake_name_prefix", description = "nickhider.config.fake_name_prefix.description", subcategory = "nickhider.config.subcategory.names")
    public static String fakeNamePrefix = "Player-";

    @Text(title = "nickhider.config.fake_name_suffix", description = "nickhider.config.fake_name_suffix.description", subcategory = "nickhider.config.subcategory.names")
    public static String fakeNameSuffix = "";

    @Dropdown(title = "nickhider.config.my_skin", description = "nickhider.config.my_skin.description", subcategory = "nickhider.config.subcategory.skins", options = {"nickhider.config.skin.option.unchanged", "nickhider.config.skin.option.steve_alex", "nickhider.config.my_skin.option.real_skin"})
    public static SkinSource mySkin = SkinSource.UNCHANGED;

    @Dropdown(title = "nickhider.config.other_players_skins", description = "nickhider.config.other_players_skins.description", subcategory = "nickhider.config.subcategory.skins", options = {"nickhider.config.skin.option.unchanged", "nickhider.config.skin.option.steve_alex", "nickhider.config.other_players_skins.option.my_real_skin"})
    public static SkinSource otherPlayersSkins = SkinSource.UNCHANGED;

    @Button(title = "nickhider.config.forget_names", description = "nickhider.config.forget_names.description", text = "nickhider.config.forget_names.text")
    private void forgetNames() {
        NickHider.reset();
    }

    @Button(title = "nickhider.config.refresh_account", description = "nickhider.config.refresh_account.description", text = "nickhider.config.refresh_account.text")
    private void refreshAccount() {
        NickHider.profile = Minecraft.getMinecraft().getSession().getProfile();
    }

    public NickHiderConfig() {
        super("nickhider.json", "/assets/nickhider/icon.png", "NickHider", Category.HYPIXEL);
        for (String option : new String[]{"enabled", "nameSeed", "hideMyNick", "hideOtherPlayers", "fakeNamePrefix", "fakeNameSuffix"}) {
            addCallback(option, NickHider::reset);
        }
    }
}
