package name.modid;

import name.modid.access.ServerPlayerAccess;
import name.modid.events.PlayerAttackCallback;
import name.modid.events.PlayerDamageCallback;
import name.modid.events.PlayerDeathCallback;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class CombatTag implements ModInitializer {
	public static final String MOD_ID = "combat-tag";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Set<Item> weapons = Set.of(
			Items.NETHERITE_SWORD,
			Items.DIAMOND_SWORD,
			Items.IRON_SWORD,
			Items.GOLDEN_SWORD,
			Items.STONE_SWORD,
			Items.WOODEN_SWORD,
			Items.NETHERITE_AXE,
			Items.DIAMOND_AXE,
			Items.IRON_AXE,
			Items.GOLDEN_AXE,
			Items.STONE_AXE,
			Items.WOODEN_AXE,
			Items.TRIDENT,
			Items.MACE,
			Items.BOW,
			Items.CROSSBOW
	);

    @Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("[{}] loading config...", MOD_ID);

		try {
			Config.load();
			LOGGER.info("[{}] config loaded", MOD_ID);
		} catch (IOException e1) {
			LOGGER.warn("[{}] could not load config", MOD_ID);
			try {
				LOGGER.info("[{}] generating new config file...", MOD_ID);
				Config.write();
				LOGGER.info("[{}] config generated successfully", MOD_ID);
			} catch (IOException e2) {
				LOGGER.error("[{}] could not write new config file {}", MOD_ID, e2.getMessage());
			}
        }

        PlayerDeathCallback.EVENT.register(CombatTag::onPlayerDeath);
		PlayerDamageCallback.EVENT.register(CombatTag::onPlayerDamage);
		PlayerAttackCallback.EVENT.register(CombatTag::onPlayerAttack);

		if (Config.ENABLE_COMBAT_COLOUR) {
			ServerLifecycleEvents.SERVER_STARTED.register(CombatColour::removeOldTeam);
			ServerTickEvents.END_SERVER_TICK.register(CombatColour::tick);
			ServerLifecycleEvents.SERVER_STOPPED.register(server -> CombatColour.reset());
		}
		ServerTickEvents.END_SERVER_TICK.register(CombatBarManager::tickCombatBars);

		LOGGER.info("[{}] listening on event channels", MOD_ID);
	}

	private static void combatTag(ServerPlayer player) {
		if (!player.canBeSeenByAnyone()) {
			LOGGER.warn("[{}] combat tag called on player {} who is not part of the game", MOD_ID, player.getName().getString());
			return;
		}

		if (player.isCreative()) {
			LOGGER.warn("[{}] combat tag called on player {} who is in creative mode", MOD_ID, player.getName().getString());
			return;
		}

		ServerPlayerAccess combatAccessor = (ServerPlayerAccess) player;

		if (!combatAccessor.combat_tag$inCombat()) {
			LOGGER.info("[{}] combat tagged {}", MOD_ID, player.getName().getString());
		}

		combatAccessor.combat_tag$setCombat(true);
		warnOnce(player, combatAccessor);
		CombatCooldownManager.tagCooldowns(player);

		if (Config.ENABLE_ELYTRA_PUNISH) {
			player.stopFallFlying();
		}
	}

	/** Tells a player what quitting costs, the first time they are ever in combat. */
	private static void warnOnce(ServerPlayer player, ServerPlayerAccess combatAccessor) {
		if (!Config.ENABLE_QUIT_WARNING || combatAccessor.combat_tag$isWarned()) return;

		String cost = quitCost();
		if (cost == null) return;

		player.sendSystemMessage(Component.literal(
				"You are in combat! If you quit before the red bar runs out, you will " + cost + "."
		).withStyle(ChatFormatting.RED), false);
		combatAccessor.combat_tag$setWarned(true);
	}

	/** Describes the enabled punishments, or returns null if quitting costs nothing. */
	private static String quitCost() {
		if (Config.ENABLE_HEALTH_PUNISH && Config.HEALTH_REMAINING_PUNISH <= 0) return "die";

		List<String> costs = new ArrayList<>();
		if (Config.ENABLE_HEALTH_PUNISH) {
			float hearts = Config.HEALTH_REMAINING_PUNISH / 2;
			costs.add(hearts == 0.5F ? "half a heart" : hearts == 1 ? "1 heart" : number(hearts) + " hearts");
		}
		if (Config.ENABLE_POISON_PUNISH && Config.POISON_DURATION > 0) {
			costs.add("poison for " + number(Config.POISON_DURATION / 20F) + " seconds");
		}
		return costs.isEmpty() ? null : "come back with " + String.join(" and ", costs);
	}

	private static String number(float value) {
		return new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
	}

	public static void removeCombatTag(ServerPlayer player) {
		ServerPlayerAccess combatAccessor = (ServerPlayerAccess) player;

		if (combatAccessor.combat_tag$inCombat()) {
			LOGGER.info("[{}] removed combat tag from {}", MOD_ID, player.getName().getString());
		}

		combatAccessor.combat_tag$setCombat(false);
	}

	private static void onPlayerDeath(ServerPlayer player, DamageSource source) {
		removeCombatTag(player);
	}

	private static void onPlayerDamage(ServerPlayer player, DamageSource source) {
		ServerPlayer attacker = null;

		if (source.getEntity() instanceof ServerPlayer serverPlayer) {
            attacker = serverPlayer;
		} else if (source.getEntity() instanceof Projectile projectile &&
				projectile.getOwner() instanceof ServerPlayer serverPlayer) {
			attacker = serverPlayer;
		}

		if (attacker != null && !attacker.equals(player)) {
			// PvP is off, they are teammates without friendly fire, or the target is in creative
			if (!attacker.canHarmPlayer(player) || player.isCreative()) return;

			if (Config.ONLY_TAG_WEAPONS) {
				try {
					LOGGER.info("[{}] player damaged by weapon {}", MOD_ID, Objects.requireNonNull(source.getWeaponItem()).getItem().toString());
					LOGGER.info("[{}] player damaged by damage type {}", MOD_ID, source.type().toString());
					if (!(weapons.contains(Objects.requireNonNull(source.getWeaponItem()).getItem()))) {
						// check if damage type is explosion
						if (!source.is(DamageTypes.PLAYER_EXPLOSION)) {
							// exit early
							return;
						}
					}
				} catch (NullPointerException ignored) {
					// check if damage type is explosion
					if (!source.is(DamageTypes.PLAYER_EXPLOSION)) {
						// exit early
						return;
					}
				}
			}

			combatTag(player);
			if (Config.ENABLE_TAG_ON_ATTACK) {
				combatTag(attacker);
			}
			return;
		}

		// guard clause
		if (!Config.ENABLE_PVE_TAG_ON_DAMAGE) {
			return;
		}

		if (source.getEntity() instanceof LivingEntity) {
			combatTag(player);
		} else if (source.getEntity() instanceof Projectile projectile &&
				projectile.getOwner() instanceof LivingEntity) {
			combatTag(player);
		}
	}

	private static void onPlayerAttack(ServerPlayer player, Entity target) {
		if (Config.ENABLE_PVE_TAG_ON_ATTACK && target instanceof LivingEntity && !player.equals(target)) {
			combatTag(player);
		}
	}

	/** Runs before the player is saved and removed, so a death here drops their items right away. */
	public static void logoutPunish(ServerPlayer player) {
		if (Config.ENABLE_HEALTH_PUNISH && Config.HEALTH_REMAINING_PUNISH <= 0) {
			player.setHealth(0);
			player.die(player.damageSources().genericKill());
			return;
		}

		if (Config.ENABLE_HEALTH_PUNISH) {
			player.setHealth(Math.min(player.getHealth(), Config.HEALTH_REMAINING_PUNISH));
		}
		if (Config.ENABLE_ABSORPTION_PUNISH) {
			player.setAbsorptionAmount(Math.min(player.getAbsorptionAmount(), Config.ABSORPTION_REMAINING_PUNISH));
		}
		if (Config.ENABLE_POISON_PUNISH) {
			MobEffectInstance poison = new MobEffectInstance(
					MobEffects.POISON,
					Config.POISON_DURATION,
					Config.POISON_AMPLIFIER
			);
			player.addEffect(poison);
		}
	}
}
