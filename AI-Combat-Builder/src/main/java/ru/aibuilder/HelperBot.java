package ru.aibuilder;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

public class HelperBot extends Allay {
    public HelperBot(EntityType<? extends Allay> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Allay.createAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new FollowNearestPlayerGoal(this));
    }

    private static class FollowNearestPlayerGoal extends Goal {
        private final HelperBot bot;
        private Player target;

        private FollowNearestPlayerGoal(HelperBot bot) {
            this.bot = bot;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            this.target = this.bot.level().getNearestPlayer(this.bot, 24.0D);
            return this.target != null && this.target.isAlive()
                    && this.bot.distanceToSqr(this.target) > 9.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null && this.target.isAlive()
                    && this.bot.distanceToSqr(this.target) > 6.25D
                    && this.bot.distanceToSqr(this.target) < 900.0D;
        }

        @Override
        public void start() {
            if (this.target != null) {
                this.bot.getNavigation().moveTo(this.target, 1.15D);
            }
        }

        @Override
        public void tick() {
            if (this.target != null && this.bot.tickCount % 10 == 0) {
                this.bot.getNavigation().moveTo(this.target, 1.15D);
            }
        }

        @Override
        public void stop() {
            this.target = null;
            this.bot.getNavigation().stop();
        }
    }
}
