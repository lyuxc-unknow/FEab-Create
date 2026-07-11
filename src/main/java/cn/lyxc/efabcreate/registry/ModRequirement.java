package cn.lyxc.efabcreate.registry;

import cn.lyxc.efabcreate.EFabCreate;
import cn.lyxc.efabcreate.requirement.KineticStressRequirement;
import cn.lyxc.efabcreate.requirement.RotationSpeedRequirement;
import mcjty.efab.api.recipe.EFabRecipeRequirements;

public class ModRequirement {
    private static void registerRequirement() {
        if (!EFabRecipeRequirements.contains(EFabCreate.rl("rotation_speed"))) {
            EFabRecipeRequirements.register(EFabCreate.rl("rotation_speed"), RotationSpeedRequirement.TYPE);
        }
        if (!EFabRecipeRequirements.contains(EFabCreate.rl("kinetic_stress"))) {
            EFabRecipeRequirements.register(EFabCreate.rl("kinetic_stress"), KineticStressRequirement.TYPE);
        }
    }

    public static void init() {
        registerRequirement();
    }
}
