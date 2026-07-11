package cn.lyxc.efabcreate.blockentity;

import cn.lyxc.efabcreate.registry.ModBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import mcjty.efab.blockentity.ClientTickingBlockEntity;
import mcjty.efab.blockentity.ServerTickingBlockEntity;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class KineticInterfaceBlockEntity extends KineticBlockEntity
        implements ServerTickingBlockEntity, ClientTickingBlockEntity {

    private static final long RESERVATION_TIMEOUT = 3L;

    private final Map<Long, StressReservation> stressReservations = new HashMap<>();
    private float reservedStress;

    public KineticInterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntity.KINETIC_INTERFACE_BE.get(), pos, state);
    }

    public float getStressCapacity() {
        return hasNetwork() ? getOrCreateNetwork().calculateCapacity() : 0f;
    }

    public Long getKineticNetworkId() {
        return network;
    }

    public float getAvailableStressCapacity(BlockPos machinePos) {
        if (!hasNetwork() || isOverStressed()) {
            return 0f;
        }

        KineticNetwork kineticNetwork = getOrCreateNetwork();
        float ownReservation = getReservedStress(machinePos);
        return Math.max(0f,
                kineticNetwork.calculateCapacity() - kineticNetwork.calculateStress() + ownReservation);
    }

    public void reserveStress(BlockPos machinePos, float amount) {
        if (level == null || level.isClientSide) {
            return;
        }

        long key = machinePos.asLong();
        long expiresAt = level.getGameTime() + RESERVATION_TIMEOUT;
        StressReservation previous = stressReservations.put(key,
                new StressReservation(Math.max(0f, amount), expiresAt));
        if (previous == null || Float.compare(previous.amount(), amount) != 0) {
            updateReservedStress();
        }
    }

    private float getReservedStress(BlockPos machinePos) {
        StressReservation reservation = stressReservations.get(machinePos.asLong());
        return reservation == null ? 0f : reservation.amount();
    }

    private void expireStressReservations() {
        if (level == null || stressReservations.isEmpty()) {
            return;
        }

        long gameTime = level.getGameTime();
        boolean changed = false;
        Iterator<StressReservation> iterator = stressReservations.values().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().expiresAt() < gameTime) {
                iterator.remove();
                changed = true;
            }
        }
        if (changed) {
            updateReservedStress();
        }
    }

    private void updateReservedStress() {
        reservedStress = 0f;
        for (StressReservation reservation : stressReservations.values()) {
            reservedStress += reservation.amount();
        }

        if (hasNetwork()) {
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        }
        setChanged();
        sendData();
    }

    @Override
    public float calculateStressApplied() {
        float speed = Math.abs(getTheoreticalSpeed());
        float impact = speed == 0f ? 0f : reservedStress / speed;
        lastStressApplied = impact;
        return impact;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        if (hasNetwork() && reservedStress > 0f) {
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        }
    }

    @Override
    public void serverTick() {
        tick();
        expireStressReservations();
    }

    @Override
    public void clientTick() {
        tick();
    }

    @Override
    protected boolean isNoisy() {
        return false;
    }

    private record StressReservation(float amount, long expiresAt) {
    }
}
