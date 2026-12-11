package org.polyfrost.nickhider.mixins;

import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.nbt.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiScreenBook.class)
public interface GuiScreenBookAccessor {
    @Accessor
    NBTTagList getBookPages();

    @Accessor
    int getCurrPage();
}
