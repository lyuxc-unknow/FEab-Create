package cn.lyxc.efabcreate.requirement;

import cn.lyxc.efabcreate.blockentity.KineticInterfaceBlockEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mcjty.efab.api.recipe.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public record RotationSpeedRequirement(
        EFabRequirementPhase phase,
        float minSpeed
) implements EFabRecipeRequirement {

    private static final Codec<EFabRequirementPhase> PHASE_CODEC = Codec.STRING.xmap(
            name -> EFabRequirementPhase.valueOf(name.toUpperCase(Locale.ROOT)),
            phase -> phase.name().toLowerCase(Locale.ROOT)
    );

    public static final MapCodec<RotationSpeedRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PHASE_CODEC.optionalFieldOf("phase", EFabRequirementPhase.TICK).forGetter(RotationSpeedRequirement::phase),
            Codec.FLOAT.optionalFieldOf("min_speed", 0.0F).forGetter(RotationSpeedRequirement::minSpeed)
    ).apply(instance, RotationSpeedRequirement::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RotationSpeedRequirement> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public @NotNull RotationSpeedRequirement decode(RegistryFriendlyByteBuf buf) {
            return new RotationSpeedRequirement(buf.readEnum(EFabRequirementPhase.class), buf.readFloat());
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, RotationSpeedRequirement value) {
            buf.writeEnum(value.phase());
            buf.writeFloat(value.minSpeed());
        }
    };

    public static final EFabRecipeRequirementType<RotationSpeedRequirement> TYPE =
            EFabRecipeRequirements.type(CODEC, STREAM_CODEC);

    public RotationSpeedRequirement {
        if (minSpeed < 0.0F) {
            throw new IllegalArgumentException("Rotation speed requirement must not be negative");
        }
    }

    @Override
    public EFabRecipeRequirementType<? extends EFabRecipeRequirement> type() {
        return TYPE;
    }

    @Override
    public boolean apply(EFabCraftingContext context, EFabRequirementPhase phase, int amount, boolean simulate) {
        if (phase != this.phase) {
            return true;
        }

        List<KineticInterfaceBlockEntity> interfaces = findInterfaces(context);
        if (interfaces.isEmpty()) {
            return false;
        }

        for (KineticInterfaceBlockEntity iface : interfaces) {
            if (!iface.isOverStressed() && Math.abs(iface.getSpeed()) >= minSpeed) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Component description() {
        return Component.translatable("requirement.efab.rotation_speed", minSpeed);
    }

    private static List<KineticInterfaceBlockEntity> findInterfaces(EFabCraftingContext context) {
        Level level = context.level();
        Set<KineticInterfaceBlockEntity> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<KineticInterfaceBlockEntity> interfaces = new ArrayList<>();
        for (BlockPos pos : context.craftingArea()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof KineticInterfaceBlockEntity iface) {
                if (seen.add(iface)) {
                    interfaces.add(iface);
                }
            }
        }
        return interfaces;
    }
}
