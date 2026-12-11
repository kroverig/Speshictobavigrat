package ru.aibuilder;

import com.mojang.logging.LogUtils;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

import java.util.function.Supplier;

@Mod(AIBuilderMod.MOD_ID)
public class AIBuilderMod {
    public static final String MOD_ID = "aibuilder";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final Supplier<EntityType<HelperBot>> HELPER_BOT =
            ENTITY_TYPES.register("helper_bot", () ->
                    EntityType.Builder.of(HelperBot::new, MobCategory.CREATURE)
                            .sized(0.55F, 0.9F)
                            .clientTrackingRange(8)
                            .build("helper_bot"));

    public AIBuilderMod(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(this::registerAttributes);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        LOGGER.info("AI Combat Builder loaded");
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(HELPER_BOT.get(), HelperBot.createAttributes().build());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("aibot")
                        .then(Commands.literal("summon").executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            HelperBot bot = HELPER_BOT.get().create(player.serverLevel());
                            if (bot == null) {
                                context.getSource().sendFailure(Component.literal("Не удалось создать бота."));
                                return 0;
                            }
                            bot.moveTo(player.getX() + 1.0, player.getY(), player.getZ(),
                                    player.getYRot(), 0.0F);
                            bot.setCustomName(Component.literal("Помощник"));
                            bot.setCustomNameVisible(true);
                            player.serverLevel().addFreshEntity(bot);
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Помощник появился."), false);
                            return 1;
                        }))
        );
    }
}
