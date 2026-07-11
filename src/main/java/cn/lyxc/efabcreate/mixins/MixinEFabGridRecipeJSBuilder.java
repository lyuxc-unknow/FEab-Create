package cn.lyxc.efabcreate.mixins;

import cn.lyxc.efabcreate.integration.kubejs.CreateRequirementJS;
import mcjty.efab.compat.kubejs.EFabGridShapedRecipeJSBuilder;
import mcjty.efab.compat.kubejs.EFabGridShapelessRecipeJSBuilder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({EFabGridShapedRecipeJSBuilder.class, EFabGridShapelessRecipeJSBuilder.class})
public abstract class MixinEFabGridRecipeJSBuilder implements CreateRequirementJS {
}
