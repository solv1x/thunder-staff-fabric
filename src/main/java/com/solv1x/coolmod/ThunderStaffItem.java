package com.solv1x.coolmod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class ThunderStaffItem extends Item {
    private static final double RANGE = 48.0;
    private static final int COOLDOWN_TICKS = 60; // 3 seconds
    private static final int DASH_COOLDOWN_TICKS = 35;

    public ThunderStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (user.getItemCooldownManager().isCoolingDown(stack)) {
            return ActionResult.PASS;
        }

        // Shift + RMB = Storm Dash (movement ability)
        if (user.isSneaking()) {
            return doStormDash(world, user, hand, stack);
        }

        HitResult hit = user.raycast(RANGE, 0.0F, false);
        if (hit.getType() == HitResult.Type.MISS) {
            if (!world.isClient()) {
                user.sendMessage(Text.literal("§7No target in range."), true);
            }
            return ActionResult.FAIL;
        }

        Vec3d targetPos;
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            BlockPos pos = blockHit.getBlockPos().up();
            targetPos = Vec3d.ofBottomCenter(pos);
        } else {
            targetPos = hit.getPos();
        }

        if (!world.isClient()) {
            ServerWorld serverWorld = (ServerWorld) world;

            LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, serverWorld);
            lightning.refreshPositionAfterTeleport(targetPos.x, targetPos.y, targetPos.z);
            if (user instanceof net.minecraft.server.network.ServerPlayerEntity sp) {
                lightning.setChanneler(sp);
            }
            serverWorld.spawnEntity(lightning);

            // Visual flair
            serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, targetPos.x, targetPos.y + 0.5, targetPos.z, 50, 0.8, 0.8, 0.8, 0.08);
            serverWorld.spawnParticles(ParticleTypes.END_ROD, targetPos.x, targetPos.y + 1.0, targetPos.z, 16, 0.2, 0.5, 0.2, 0.01);
            serverWorld.spawnParticles(ParticleTypes.CLOUD, targetPos.x, targetPos.y + 0.2, targetPos.z, 10, 0.4, 0.1, 0.4, 0.02);

            // Shockwave: gently push nearby mobs away
            Box area = new Box(BlockPos.ofFloored(targetPos)).expand(4.0);
            List<LivingEntity> nearby = world.getEntitiesByClass(LivingEntity.class, area, e -> e.isAlive() && e != user);
            for (LivingEntity e : nearby) {
                Vec3d push = new Vec3d(e.getX() - targetPos.x, e.getY() - targetPos.y, e.getZ() - targetPos.z);
                double dist = Math.max(push.length(), 0.5);
                Vec3d vel = push.normalize().multiply(0.7 / dist).add(0, 0.25, 0);
                e.addVelocity(vel.x, vel.y, vel.z);
                e.velocityDirty = true;
            }

            // Small self-buff so the caster feels powerful
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0, false, true, true));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 0, false, true, true));

            world.playSound(null, BlockPos.ofFloored(targetPos), SoundEvents.ITEM_TRIDENT_THUNDER.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
            world.playSound(null, BlockPos.ofFloored(targetPos), SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 0.6F, 1.2F);

            int cooldown = world.isThundering() ? 20 : COOLDOWN_TICKS;
            user.getItemCooldownManager().set(stack, cooldown);
            user.sendMessage(Text.literal(world.isThundering() ? "§b⚡ Thunder strikes! §7(Storm power: faster cooldown)" : "§b⚡ Thunder strikes!"), true);
        }

        user.swingHand(hand, true);
        return ActionResult.SUCCESS;
    }

    private ActionResult doStormDash(World world, PlayerEntity user, Hand hand, ItemStack stack) {
        Vec3d look = user.getRotationVec(1.0F).normalize();
        Vec3d dash = new Vec3d(look.x, Math.max(look.y, 0.15), look.z).multiply(1.4);

        if (!world.isClient()) {
            ServerWorld serverWorld = (ServerWorld) world;

            user.addVelocity(dash.x, dash.y, dash.z);
            user.velocityDirty = true;
            user.fallDistance = 0.0F;

            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 50, 0, false, true, true));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 0, false, true, true));

            serverWorld.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getY() + 0.5, user.getZ(), 20, 0.3, 0.2, 0.3, 0.05);
            serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.0, user.getZ(), 25, 0.4, 0.5, 0.4, 0.1);

            world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_2.value(), SoundCategory.PLAYERS, 0.9F, 1.3F);
            world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_TRIDENT_THROW.value(), SoundCategory.PLAYERS, 0.7F, 0.8F);

            user.getItemCooldownManager().set(stack, DASH_COOLDOWN_TICKS);
            user.sendMessage(Text.literal("§3💨 Storm Dash!"), true);
        }

        user.swingHand(hand, true);
        return ActionResult.SUCCESS;
    }
}
