package cn.lyxc.efabcreate.integration.crafttweaker;

import cn.lyxc.efabcreate.requirement.KineticStressRequirement;
import cn.lyxc.efabcreate.requirement.RotationSpeedRequirement;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import mcjty.efab.api.recipe.EFabRequirementPhase;
import mcjty.efab.compat.crafttweaker.EFabGridRecipeBuilder;
import org.openzen.zencode.java.ZenCodeType;

import java.util.Locale;

@ZenRegister
@ZenCodeType.Expansion("mods.efab.GridRecipeBuilder")
public class EFabCreateRecipeBuilder {
    @ZenCodeType.Method
    public static EFabGridRecipeBuilder rotationSpeed(EFabGridRecipeBuilder builder, float minSpeed) {
        return rotationSpeed(builder, "tick", minSpeed);
    }

    @ZenCodeType.Method
    public static EFabGridRecipeBuilder rotationSpeed(EFabGridRecipeBuilder builder, String phase, float minSpeed) {
        return builder.addRequirements(new RotationSpeedRequirement(parsePhase(phase), minSpeed));
    }

    @ZenCodeType.Method
    public static EFabGridRecipeBuilder kineticStress(EFabGridRecipeBuilder builder, float minStress) {
        return kineticStress(builder, "tick", minStress);
    }

    @ZenCodeType.Method
    public static EFabGridRecipeBuilder kineticStress(EFabGridRecipeBuilder builder, String phase, float minStress) {
        return builder.addRequirements(new KineticStressRequirement(parsePhase(phase), minStress));
    }

    private static EFabRequirementPhase parsePhase(String phase) {
        try {
            return EFabRequirementPhase.valueOf(phase.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown EFab requirement phase: " + phase, e);
        }
    }
}
