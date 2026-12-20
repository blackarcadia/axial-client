package com.zigythebird.playeranim.molang;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.molang.MolangLoader;
import com.zigythebird.playeranimcore.molang.QueryBinding;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;

import net.minecraft.client.option.Perspective;
import net.minecraft.entity.EquipmentHolder;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;



public final class MolangQueries {
   public static final String ACTOR_COUNT = "actor_count";
   public static final String BLOCKING = "blocking";
   public static final String BODY_X_ROTATION = "body_x_rotation";
   public static final String BODY_Y_ROTATION = "body_y_rotation";
   public static final String CARDINAL_FACING = "cardinal_facing";
   public static final String CARDINAL_FACING_2D = "cardinal_facing_2d";
   public static final String CARDINAL_PLAYER_FACING = "cardinal_player_facing";
   public static final String DAY = "day";
   public static final String DEATH_TICKS = "death_ticks";
   public static final String DISTANCE_FROM_CAMERA = "distance_from_camera";
   public static final String EQUIPMENT_COUNT = "equipment_count";
   public static final String FRAME_ALPHA = "frame_alpha";
   public static final String GET_ACTOR_INFO_ID = "get_actor_info_id";
   public static final String GROUND_SPEED = "ground_speed";
   public static final String HAS_CAPE = "has_cape";
   public static final String HAS_COLLISION = "has_collision";
   public static final String HAS_GRAVITY = "has_gravity";
   public static final String HAS_HEAD_GEAR = "has_head_gear";
   public static final String HAS_OWNER = "has_owner";
   public static final String HAS_PLAYER_RIDER = "has_player_rider";
   public static final String HAS_RIDER = "has_rider";
   public static final String HEAD_X_ROTATION = "head_x_rotation";
   public static final String HEAD_Y_ROTATION = "head_y_rotation";
   public static final String HEALTH = "health";
   public static final String HURT_TIME = "hurt_time";
   public static final String INVULNERABLE_TICKS = "invulnerable_ticks";
   public static final String IS_ALIVE = "is_alive";
   public static final String IS_ANGRY = "is_angry";
   public static final String IS_BABY = "is_baby";
   public static final String IS_BREATHING = "is_breathing";
   public static final String IS_FIRE_IMMUNE = "is_fire_immune";
   public static final String IS_FIRST_PERSON = "is_first_person";
   public static final String IS_IN_CONTACT_WITH_WATER = "is_in_contact_with_water";
   public static final String IS_IN_LAVA = "is_in_lava";
   public static final String IS_IN_WATER = "is_in_water";
   public static final String IS_IN_WATER_OR_RAIN = "is_in_water_or_rain";
   public static final String IS_INVISIBLE = "is_invisible";
   public static final String IS_LEASHED = "is_leashed";
   public static final String IS_MOVING = "is_moving";
   public static final String IS_ON_FIRE = "is_on_fire";
   public static final String IS_ON_GROUND = "is_on_ground";
   public static final String IS_RIDING = "is_riding";
   public static final String IS_SADDLED = "is_saddled";
   public static final String IS_SILENT = "is_silent";
   public static final String IS_SLEEPING = "is_sleeping";
   public static final String IS_SNEAKING = "is_sneaking";
   public static final String IS_SPRINTING = "is_sprinting";
   public static final String IS_SWIMMING = "is_swimming";
   public static final String IS_USING_ITEM = "is_using_item";
   public static final String IS_WALL_CLIMBING = "is_wall_climbing";
   public static final String LIFE_TIME = "life_time";
   public static final String LIMB_SWING = "limb_swing";
   public static final String LIMB_SWING_AMOUNT = "limb_swing_amount";
   public static final String MAIN_HAND_ITEM_MAX_DURATION = "main_hand_item_max_duration";
   public static final String MAIN_HAND_ITEM_USE_DURATION = "main_hand_item_use_duration";
   public static final String MAX_HEALTH = "max_health";
   public static final String MOON_BRIGHTNESS = "moon_brightness";
   public static final String MOON_PHASE = "moon_phase";
   public static final String MOVEMENT_DIRECTION = "movement_direction";
   public static final String PLAYER_LEVEL = "player_level";
   public static final String RIDER_BODY_X_ROTATION = "rider_body_x_rotation";
   public static final String RIDER_BODY_Y_ROTATION = "rider_body_y_rotation";
   public static final String RIDER_HEAD_X_ROTATION = "rider_head_x_rotation";
   public static final String RIDER_HEAD_Y_ROTATION = "rider_head_y_rotation";
   public static final String SCALE = "scale";
   public static final String SLEEP_ROTATION = "sleep_rotation";
   public static final String TIME_OF_DAY = "time_of_day";
   public static final String TIME_STAMP = "time_stamp";
   public static final String VERTICAL_SPEED = "vertical_speed";
   public static final String YAW_SPEED = "yaw_speed";

   public static void setDefaultQueryValues(QueryBinding<AnimationController> binding) {
      MolangLoader.setDoubleQuery(binding, "actor_count", actor -> java.util.stream.StreamSupport.stream(MinecraftClient.getInstance().world.getEntities().spliterator(),false).count());
      MolangLoader.setDoubleQuery(binding, "cardinal_player_facing", actor -> ((PlayerAnimationController)actor).getAvatar().getHorizontalFacing().ordinal());
      MolangLoader.setDoubleQuery(binding, "day", actor -> ((PlayerAnimationController)actor).getAvatar().getEntityWorld().getTime() / 24000.0);
      MolangLoader.setDoubleQuery(binding, "frame_alpha", actor -> actor.getAnimationData().getPartialTick());
      MolangLoader.setBoolQuery(binding,"has_cape",actor -> ((PlayerAnimationController)actor).getAvatar().getSkinTextures().capeTexture()!=null);
      MolangLoader.setBoolQuery(
         binding,
         "is_first_person",
         actor -> ((PlayerAnimationController)actor).getAvatar().isMainPlayer()
            ? MinecraftClient.getInstance().options.getPerspective() == Perspective.FIRST_PERSON
            : false
      );
      MolangLoader.setDoubleQuery(binding, "life_time", actor -> actor.isActive() ? actor.getAnimationTime() : 0.0);
      MolangLoader.setDoubleQuery(
         binding,
         "moon_brightness",
         actor -> {
            AbstractClientPlayerEntity avatar = ((PlayerAnimationController)actor).getAvatar();
            return ((net.minecraft.client.world.ClientWorld)avatar.getEntityWorld()).getStarBrightness(actor.getAnimationData().getPartialTick());
         }
      );
      MolangLoader.setDoubleQuery(
         binding,
         "moon_phase",
         actor -> {
            AbstractClientPlayerEntity avatar = ((PlayerAnimationController)actor).getAvatar();
            return avatar.getEntityWorld().getMoonPhase();
         }
      );
      MolangLoader.setDoubleQuery(
         binding,
         "player_level",
         actor -> ((PlayerAnimationController)actor).getAvatar().experienceLevel
      );
      MolangLoader.setDoubleQuery(binding, "time_of_day", actor -> ((PlayerAnimationController)actor).getAvatar().getEntityWorld().getTimeOfDay() / 24000.0);
      MolangLoader.setDoubleQuery(binding, "time_stamp", actor -> ((PlayerAnimationController)actor).getAvatar().getEntityWorld().getTime());
      setDefaultEntityQueryValues(binding);
      setDefaultLivingEntityQueryValues(binding);
   }

   private static void setDefaultEntityQueryValues(QueryBinding<AnimationController> binding) {
      MolangLoader.setDoubleQuery(
         binding, "body_x_rotation", actor -> ((PlayerAnimationController)actor).getAvatar().getPitch(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(
         binding,
         "body_y_rotation",
         actor -> {
            AbstractClientPlayerEntity patt0$temp = ((PlayerAnimationController)actor).getAvatar();
            return patt0$temp instanceof LivingEntity
               ? MathHelper.lerp(actor.getAnimationData().getPartialTick(), patt0$temp.prevBodyYaw, patt0$temp.bodyYaw)
               : ((PlayerAnimationController)actor).getAvatar().getYaw(actor.getAnimationData().getPartialTick());
         }
      );
      MolangLoader.setDoubleQuery(binding, "cardinal_facing", actor -> ((PlayerAnimationController)actor).getAvatar().getHorizontalFacing().getId());
      MolangLoader.setDoubleQuery(binding, "cardinal_facing_2d", actor -> {
         int directionId = ((PlayerAnimationController)actor).getAvatar().getHorizontalFacing().getId();
         return directionId < 2 ? 6.0 : directionId;
      });
      MolangLoader.setDoubleQuery(
         binding,
         "distance_from_camera",
         actor -> MinecraftClient.getInstance()
            .gameRenderer
            .getCamera()
            .getPos()
            .distanceTo(((PlayerAnimationController)actor).getAvatar().getPos())
      );
      MolangLoader.setDoubleQuery(binding, "get_actor_info_id", actor -> ((PlayerAnimationController)actor).getAvatar().getId());
      MolangLoader.setDoubleQuery(
         binding,
         "equipment_count",
         actor -> ((PlayerAnimationController)actor).getAvatar() instanceof EquipmentHolder armorable
            ? Arrays.stream(EquipmentSlot.values()).filter(EquipmentSlot::isArmorSlot).filter(slot -> !armorable.getEquippedStack(slot).isEmpty()).count()
            : 0L
      );
      MolangLoader.setBoolQuery(binding, "has_collision", actor -> !((PlayerAnimationController)actor).getAvatar().noClip);
      MolangLoader.setBoolQuery(binding, "has_gravity", actor -> !((PlayerAnimationController)actor).getAvatar().hasNoGravity());
      MolangLoader.setBoolQuery(
         binding, "has_owner", actor -> ((PlayerAnimationController)actor).getAvatar() instanceof Tameable ownable && ownable.getOwnerUuid() != null
      );
      MolangLoader.setBoolQuery(
         binding, "has_player_rider", actor -> ((PlayerAnimationController)actor).getAvatar().hasPassenger(PlayerEntity.class::isInstance)
      );
      MolangLoader.setBoolQuery(binding, "has_rider", actor -> ((PlayerAnimationController)actor).getAvatar().hasPassengers());
      MolangLoader.setBoolQuery(binding, "is_alive", actor -> ((PlayerAnimationController)actor).getAvatar().isAlive());
      MolangLoader.setBoolQuery(
         binding, "is_angry", actor -> ((PlayerAnimationController)actor).getAvatar() instanceof Angerable neutralMob && neutralMob.hasAngerTime()
      );
      MolangLoader.setBoolQuery(
         binding,
         "is_breathing",
         actor -> ((PlayerAnimationController)actor).getAvatar().getAir() >= ((PlayerAnimationController)actor).getAvatar().getMaxAir()
      );
      MolangLoader.setBoolQuery(binding, "is_fire_immune", actor -> ((PlayerAnimationController)actor).getAvatar().getType().isFireImmune());
      MolangLoader.setBoolQuery(binding, "is_invisible", actor -> ((PlayerAnimationController)actor).getAvatar().isInvisible());
      MolangLoader.setBoolQuery(binding, "is_in_contact_with_water", actor -> ((PlayerAnimationController)actor).getAvatar().isTouchingWaterOrRain());
      MolangLoader.setBoolQuery(binding, "is_in_lava", actor -> ((PlayerAnimationController)actor).getAvatar().isInLava());
      MolangLoader.setBoolQuery(binding, "is_in_water", actor -> ((PlayerAnimationController)actor).getAvatar().isTouchingWater());
      MolangLoader.setBoolQuery(binding, "is_in_water_or_rain", actor -> ((PlayerAnimationController)actor).getAvatar().isTouchingWaterOrRain());
      MolangLoader.setBoolQuery(
         binding, "is_leashed", actor -> ((PlayerAnimationController)actor).getAvatar() instanceof Leashable leashable && leashable.isLeashed()
      );
      MolangLoader.setBoolQuery(binding, "is_moving", actor -> actor.getAnimationData().isMoving());
      MolangLoader.setBoolQuery(binding, "is_on_fire", actor -> ((PlayerAnimationController)actor).getAvatar().isOnFire());
      MolangLoader.setBoolQuery(binding, "is_on_ground", actor -> ((PlayerAnimationController)actor).getAvatar().isOnGround());
      MolangLoader.setBoolQuery(binding, "is_riding", actor -> ((PlayerAnimationController)actor).getAvatar().hasVehicle());
      MolangLoader.setBoolQuery(
         binding,
         "is_saddled",
         actor -> ((PlayerAnimationController)actor).getAvatar() instanceof net.minecraft.entity.Saddleable saddleable && saddleable.isSaddled()
      );
      MolangLoader.setBoolQuery(binding, "is_silent", actor -> ((PlayerAnimationController)actor).getAvatar().isSilent());
      MolangLoader.setBoolQuery(binding, "is_sneaking", actor -> ((PlayerAnimationController)actor).getAvatar().isInSneakingPose());
      MolangLoader.setBoolQuery(binding, "is_sprinting", actor -> ((PlayerAnimationController)actor).getAvatar().isSprinting());
      MolangLoader.setBoolQuery(binding, "is_swimming", actor -> ((PlayerAnimationController)actor).getAvatar().isSwimming());
      MolangLoader.setDoubleQuery(
         binding,
         "movement_direction",
         actor -> actor.getAnimationData().isMoving() ? Direction.getFacing(((PlayerAnimationController)actor).getAvatar().getVelocity()).getId() : 6.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_body_x_rotation",
         actor -> ((PlayerAnimationController)actor).getAvatar().hasPassengers()
            ? (
               ((PlayerAnimationController)actor).getAvatar().getFirstPassenger() instanceof LivingEntity
                  ? 0.0
                  : ((PlayerAnimationController)actor).getAvatar().getFirstPassenger().getPitch(actor.getAnimationData().getPartialTick())
            )
            : 0.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_body_y_rotation",
         actor -> ((PlayerAnimationController)actor).getAvatar().hasPassengers()
            ? (
               ((PlayerAnimationController)actor).getAvatar().getFirstPassenger() instanceof LivingEntity living
                  ? MathHelper.lerp(actor.getAnimationData().getPartialTick(), living.prevBodyYaw, living.bodyYaw)
                  : ((PlayerAnimationController)actor).getAvatar().getFirstPassenger().getYaw(actor.getAnimationData().getPartialTick())
            )
            : 0.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_head_x_rotation",
         actor -> ((PlayerAnimationController)actor).getAvatar().getFirstPassenger() instanceof LivingEntity living
            ? living.getPitch(actor.getAnimationData().getPartialTick())
            : 0.0
      );
      MolangLoader.setDoubleQuery(
         binding,
         "rider_head_y_rotation",
         actor -> ((PlayerAnimationController)actor).getAvatar().getFirstPassenger() instanceof LivingEntity living
            ? living.getYaw(actor.getAnimationData().getPartialTick())
            : 0.0
      );
      MolangLoader.setDoubleQuery(binding, "vertical_speed", actor -> ((PlayerAnimationController)actor).getAvatar().getVelocity().y);
      MolangLoader.setDoubleQuery(
         binding, "yaw_speed", actor -> ((PlayerAnimationController)actor).getAvatar().getYaw() - ((PlayerAnimationController)actor).getAvatar().prevYaw
      );
   }

   private static void setDefaultLivingEntityQueryValues(QueryBinding<AnimationController> binding) {
      MolangLoader.setBoolQuery(binding, "blocking", actor -> ((PlayerAnimationController)actor).getAvatar().isBlocking());
      MolangLoader.setDoubleQuery(
         binding,
         "death_ticks",
         actor -> ((PlayerAnimationController)actor).getAvatar().deathTime == 0
            ? 0.0
            : ((PlayerAnimationController)actor).getAvatar().deathTime + actor.getAnimationData().getPartialTick()
      );
      MolangLoader.setDoubleQuery(binding, "ground_speed", actor -> ((PlayerAnimationController)actor).getAvatar().getVelocity().horizontalLength());
      MolangLoader.setBoolQuery(
         binding, "has_head_gear", actor -> !((PlayerAnimationController)actor).getAvatar().getEquippedStack(EquipmentSlot.HEAD).isEmpty()
      );
      MolangLoader.setDoubleQuery(
         binding, "head_x_rotation", actor -> ((PlayerAnimationController)actor).getAvatar().getPitch(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(
         binding, "head_y_rotation", actor -> ((PlayerAnimationController)actor).getAvatar().getYaw(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(binding, "health", actor -> ((PlayerAnimationController)actor).getAvatar().getHealth());
      MolangLoader.setDoubleQuery(
         binding,
         "hurt_time",
         actor -> ((PlayerAnimationController)actor).getAvatar().hurtTime == 0
            ? 0.0
            : ((PlayerAnimationController)actor).getAvatar().hurtTime - actor.getAnimationData().getPartialTick()
      );
      MolangLoader.setDoubleQuery(
         binding,
         "invulnerable_ticks",
         actor -> ((PlayerAnimationController)actor).getAvatar().timeUntilRegen == 0
            ? 0.0
            : ((PlayerAnimationController)actor).getAvatar().timeUntilRegen - actor.getAnimationData().getPartialTick()
      );
      MolangLoader.setBoolQuery(binding, "is_baby", actor -> ((PlayerAnimationController)actor).getAvatar().isBaby());
      MolangLoader.setBoolQuery(binding, "is_sleeping", actor -> ((PlayerAnimationController)actor).getAvatar().isSleeping());
      MolangLoader.setBoolQuery(binding, "is_using_item", actor -> ((PlayerAnimationController)actor).getAvatar().isUsingItem());
      MolangLoader.setBoolQuery(binding, "is_wall_climbing", actor -> ((PlayerAnimationController)actor).getAvatar().isClimbing());
      MolangLoader.setDoubleQuery(binding, "limb_swing", actor -> ((PlayerAnimationController)actor).getAvatar().limbAnimator.getPos());
      MolangLoader.setDoubleQuery(
         binding,
         "limb_swing_amount",
         actor -> ((PlayerAnimationController)actor).getAvatar().limbAnimator.getSpeed(actor.getAnimationData().getPartialTick())
      );
      MolangLoader.setDoubleQuery(
         binding,
         "main_hand_item_max_duration",
         actor -> ((PlayerAnimationController)actor).getAvatar().getMainHandStack().getMaxUseTime(((PlayerAnimationController)actor).getAvatar())
      );
      MolangLoader.setDoubleQuery(
         binding,
         "main_hand_item_use_duration",
         actor -> ((PlayerAnimationController)actor).getAvatar().getActiveHand() == Hand.MAIN_HAND
            ? ((PlayerAnimationController)actor).getAvatar().getItemUseTime() / 20.0 + actor.getAnimationData().getPartialTick()
            : 0.0
      );
      MolangLoader.setDoubleQuery(binding, "max_health", actor -> ((PlayerAnimationController)actor).getAvatar().getMaxHealth());
      MolangLoader.setDoubleQuery(binding, "scale", actor -> ((PlayerAnimationController)actor).getAvatar().getScale());
      MolangLoader.setDoubleQuery(
         binding,
         "sleep_rotation",
         actor -> Optional.ofNullable(((PlayerAnimationController)actor).getAvatar().getSleepingDirection())
            .<Float>map(Direction::asRotation)
            .orElse(0.0F)
            .floatValue()
      );
   }
}
