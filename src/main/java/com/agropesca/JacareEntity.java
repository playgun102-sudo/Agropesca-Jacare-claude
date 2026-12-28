package com.agropesca;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class JacareEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> BEBADO =
            SynchedEntityData.defineId(JacareEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int DURACAO = 20 * 60; // 60 segundos
    private static final int TICKS_POR_NOTA = 3;

    // Notas de 0 a 24, como no bloco musical. -1 = pausa.
    private static final int[] MUSICA = {
            13, 8, 17, 13, 20, 17, 13, 8,
            13, 8, 17, 13, 22, 20, 17, 13,
            18, 10, 13, 18, 22, 18, 13, 10,
            17, 8, 13, 17, 20, 17, 13, -1,
            20, 8, 15, 20, 18, 15, 12, 8,
            20, 8, 15, 20, 22, 20, 18, 15,
            17, 13, 20, 17, 15, 12, 8, 12,
            13, 8, 17, 8, 13, -1, 1, -1
    };

    private int tempoBebado;
    private int tempoMusica;

    public JacareEntity(EntityType<? extends JacareEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder criarAtributos() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEBADO, false);
    }

    public boolean estaBebado() {
        return this.entityData.get(BEBADO);
    }

    public void beberPinga() {
        this.tempoBebado = DURACAO;
        if (!this.estaBebado()) {
            this.tempoMusica = 0;
            this.entityData.set(BEBADO, true);
        }
        this.setCustomName(Component.literal("Agropesca Jacaré"));
        this.setCustomNameVisible(true);
    }

    private void ficarSobrio() {
        this.tempoBebado = 0;
        this.entityData.set(BEBADO, false);
        this.setCustomName(null);
        this.setCustomNameVisible(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel server && this.isAlive() && this.estaBebado()) {
            this.getNavigation().stop();
            this.tocarBanjo(server);
            if (--this.tempoBebado <= 0) {
                this.ficarSobrio();
            }
        }
    }

    private void tocarBanjo(ServerLevel server) {
        if (this.tempoMusica % TICKS_POR_NOTA == 0) {
            int nota = MUSICA[(this.tempoMusica / TICKS_POR_NOTA) % MUSICA.length];
            if (nota >= 0) {
                float tom = (float) Math.pow(2.0, (nota - 12) / 12.0);
                server.playSound(null, this.getX(), this.getY() + 1.0, this.getZ(),
                        SoundEvents.NOTE_BLOCK_BANJO, SoundSource.NEUTRAL, 1.5F, tom);
                if (this.tempoMusica % 12 == 0) {
                    server.sendParticles(ParticleTypes.NOTE,
                            this.getX(), this.getY() + 2.3, this.getZ(),
                            1, 0.3, 0.1, 0.3, 1.0);
                }
            }
        }
        this.tempoMusica++;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (BEBADO.equals(data)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return this.estaBebado()
                ? EntityDimensions.scalable(0.9F, 2.0F)
                : super.getDefaultDimensions(pose);
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("tempo_bebado", this.tempoBebado);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.tempoBebado = input.getInt("tempo_bebado").orElse(0);
        this.entityData.set(BEBADO, this.tempoBebado > 0);
    }
}
