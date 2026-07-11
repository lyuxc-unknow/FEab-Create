package cn.lyxc.efabcreate.integration.kubejs;

import cn.lyxc.efabcreate.requirement.KineticStressRequirement;
import cn.lyxc.efabcreate.requirement.RotationSpeedRequirement;
import mcjty.efab.api.kubejs.RecipeJSBuilder;
import mcjty.efab.api.kubejs.RequirementJS;
import mcjty.efab.api.recipe.EFabRequirementPhase;

public interface CreateRequirementJS extends RequirementJS {

    default RecipeJSBuilder rotationSpeed(float minSpeed) {
        return this.addRequirement(new RotationSpeedRequirement(EFabRequirementPhase.TICK, minSpeed));
    }

    default RecipeJSBuilder kineticStress(float minStress) {
        return this.addRequirement(new KineticStressRequirement(EFabRequirementPhase.TICK, minStress));
    }
}
