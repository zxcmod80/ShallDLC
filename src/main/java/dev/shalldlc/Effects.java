package dev.shalldlc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;

public class Effects {
    private final KeyBinding zoom;
    public LivingEntity target;
    private int targetTicks, age, oldFov = -1;
    private boolean gaveVision;

    public Effects(KeyBinding zoom) { this.zoom = zoom; }

    public void hit(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return;
        target = living;
        targetTicks = 100;
        if (!Mod.HIT_PARTICLES.on) return;
        DustParticleEffect dust = new DustParticleEffect(Mod.rgb(), 1.0f);
        for (int i = 0; i < 14; i++) {
            spawn(dust, living.getX() + rand(0.5), living.getBodyY(0.6) + rand(0.5), living.getZ() + rand(0.5), 0);
            if (i < 6) spawn(ParticleTypes.END_ROD, living.getX(), living.getBodyY(0.6), living.getZ(), 0.15);
        }
    }

    public void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            target = null;
            return;
        }
        age++;

        boolean zooming = Mod.ZOOM.on && zoom.isPressed() && client.currentScreen == null;
        if (zooming && oldFov < 0) {
            oldFov = client.options.getFov().getValue();
            client.options.getFov().setValue(30);
        } else if (!zooming && oldFov >= 0) {
            client.options.getFov().setValue(oldFov);
            oldFov = -1;
        }

        if (Mod.FULLBRIGHT.on) {
            client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        DustParticleEffect dust = new DustParticleEffect(Mod.rgb(), 0.6f);

        if (Mod.CHINA_HAT.on && !client.options.getPerspective().isFirstPerson() && age % 3 == 0) {
            double top = client.player.getY() + client.player.getHeight() + 0.3;
            for (int ring = 0; ring < 3; ring++) {
                double r = 0.15 + ring * 0.2;
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8;
                    spawn(dust, client.player.getX() + Math.cos(a) * r, top - ring * 0.1,
                            client.player.getZ() + Math.sin(a) * r, 0);
                }
            }
        }

        if (target == null) return;

        if (!target.isAlive() || target.getHealth() <= 0) {
            if (Mod.KILL_EFFECT.on) {
                for (int i = 0; i < 60; i++) {
                    double a = i * 0.45;
                    spawn(dust, target.getX() + Math.cos(a) * 0.7, target.getY() + i * 0.05,
                            target.getZ() + Math.sin(a) * 0.7, 0);
                    spawn(ParticleTypes.TOTEM_OF_UNDYING, target.getX(), target.getBodyY(0.5), target.getZ(), 0.6);
                }
                client.player.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.5f, 1.6f);
            }
            target = null;
            return;
        }

        if (--targetTicks <= 0) {
            target = null;
            return;
        }

        // Кольцо только вокруг видимой цели
        if (Mod.TARGET_ESP.on && client.player.canSee(target)) {
            double y = target.getBodyY(0.5 + Math.sin(age * 0.2) * 0.45);
            for (int i = 0; i < 3; i++) {
                double a = age * 0.35 + i * Math.PI * 2 / 3;
                spawn(dust, target.getX() + Math.cos(a) * 0.7, y, target.getZ() + Math.sin(a) * 0.7, 0);
            }
        }
    }

    private static double rand(double size) { return (Math.random() - 0.5) * size * 2; }

    private static void spawn(ParticleEffect p, double x, double y, double z, double speed) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) client.world.addParticleClient(p, x, y, z, rand(speed), rand(speed), rand(speed));
    }
}
