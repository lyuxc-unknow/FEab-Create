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

public record KineticStressRequirement(
        EFabRequirementPhase phase,
        float minStress
) implements EFabRecipeRequirement {

    private static final Codec<EFabRequirementPhase> PHASE_CODEC = Codec.STRING.xmap(
            name -> EFabRequirementPhase.valueOf(name.toUpperCase(Locale.ROOT)),
            phase -> phase.name().toLowerCase(Locale.ROOT)
    );

    public static final MapCodec<KineticStressRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PHASE_CODEC.optionalFieldOf("phase", EFabRequirementPhase.TICK).forGetter(KineticStressRequirement::phase),
            Codec.FLOAT.optionalFieldOf("min_stress", 0.0F).forGetter(KineticStressRequirement::minStress)
    ).apply(instance, KineticStressRequirement::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, KineticStressRequirement> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public @NotNull KineticStressRequirement decode(RegistryFriendlyByteBuf buf) {
            return new KineticStressRequirement(buf.readEnum(EFabRequirementPhase.class), buf.readFloat());
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, KineticStressRequirement value) {
            buf.writeEnum(value.phase());
            buf.writeFloat(value.minStress());
        }
    };

    public static final EFabRecipeRequirementType<KineticStressRequirement> TYPE =
            EFabRecipeRequirements.type(CODEC, STREAM_CODEC);

    public KineticStressRequirement {
        if (minStress < 0.0F) {
            throw new IllegalArgumentException("Kinetic stress requirement must not be negative");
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

        Map<Long, KineticInterfaceBlockEntity> interfacesByNetwork = new LinkedHashMap<>();
        for (KineticInterfaceBlockEntity iface : interfaces) {
            Long networkId = iface.getKineticNetworkId();
            if (networkId != null && !iface.isOverStressed()) {
                interfacesByNetwork.putIfAbsent(networkId, iface);
            }
        }

        BlockPos machinePos = context.machine().getBlockPos();
        float available = 0f;
        for (KineticInterfaceBlockEntity iface : interfacesByNetwork.values()) {
            available += iface.getAvailableStressCapacity(machinePos);
        }
        if (available < minStress) {
            return false;
        }

        if (!simulate) {
            float remaining = minStress;
            for (KineticInterfaceBlockEntity iface : interfacesByNetwork.values()) {
                float share = Math.min(remaining, iface.getAvailableStressCapacity(machinePos));
                if (share > 0f) {
                    iface.reserveStress(machinePos, share);
                    remaining -= share;
                }
                if (remaining <= 0f) {
                    break;
                }
            }
        }
        return true;
    }

    @Override
    public Component description() {
        return Component.translatable("requirement.efab.kinetic_stress", minStress);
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
