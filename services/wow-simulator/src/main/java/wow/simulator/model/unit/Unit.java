package wow.simulator.model.unit;

import wow.character.model.character.Character;
import wow.character.model.character.Raid;
import wow.character.model.snapshot.*;
import wow.commons.model.AnyDuration;
import wow.commons.model.Duration;
import wow.commons.model.Percent;
import wow.commons.model.character.PetType;
import wow.commons.model.effect.Effect;
import wow.commons.model.spell.*;
import wow.commons.model.talent.TalentTree;
import wow.simulator.model.context.CommandContext;
import wow.simulator.model.context.SpellCastContext;
import wow.simulator.model.effect.EffectInstance;
import wow.simulator.model.effect.impl.EffectInstanceImpl;
import wow.simulator.model.event.EventBus;
import wow.simulator.model.rng.Rng;
import wow.simulator.model.time.AnyTime;
import wow.simulator.simulation.SimulationContextSource;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2023-08-07
 */
public interface Unit extends Character, SimulationContextSource {
	UnitId getId();

	@Override
	String getName();

	@Override
	Unit getTarget();

	void setTarget(Unit target);

	@Override
	Unit getFocus();

	void setFocus(Unit focus);

	StatSummary getStats();

	void setActive();

	void setPassive();

	void cast(AbilityId abilityId);

	void cast(AbilityId abilityId, Unit target);

	void cast(String abilityName);

	void cast(String abilityName, Unit target);

	void cast(Ability ability, Unit target);

	void petCast(String abilityName);

	void petCast(String abilityName, Unit target);

	void petCast(Ability ability, Unit target);

	void petCast(Supplier<Ability> abilitySupplier, Supplier<Unit> targetSupplier);

	PrimaryTarget getPrimaryTarget(Ability ability, Unit explicitTarget);

	void idleUntil(AnyTime time);

	void idleFor(Duration duration);

	void idleUntilNextAction();

	void immediateAction(Consumer<Unit> action);

	void immediateAction(Runnable action);

	void emptyAction();

	void triggerGcd(Duration duration);

	void interruptCurrentAction();

	PrependActionsScope prependActionsScope();

	boolean canCast(String abilityName);

	boolean canCast(String abilityName, Unit target);

	boolean canCast(AbilityId abilityId, Unit target);

	boolean canCast(Ability ability, Unit target);

	boolean canCast(Ability ability, PrimaryTarget primaryTarget);

	SpellCostSnapshot paySpellCost(Ability ability, PrimaryTarget primaryTarget, SpellCastContext parentContext);

	SpellCastSnapshot getSpellCastSnapshot(Ability ability, Unit target);

	double getSpellHitPct(Spell spell, Unit target);

	EffectDurationSnapshot getEffectDurationSnapshot(Spell spell, Unit target);

	EffectDurationSnapshot getEffectDurationSnapshot(Spell spell, Unit target, ApplyEffect command);

	DirectSpellComponentSnapshot getDirectSpellDamageSnapshot(Spell spell, Unit target, DealDamageDirectly command);

	DirectSpellComponentSnapshot getDirectHealingSnapshot(Spell spell, Unit target, HealDirectly command);

	PeriodicSpellComponentSnapshot getPeriodicSpellDamageSnapshot(Spell spell, Unit target, DealDamagePeriodically command);

	PeriodicSpellComponentSnapshot getPeriodicHealingSnapshot(Spell spell, Unit target, HealPeriodically command);

	PeriodicSpellComponentSnapshot getPeriodicManaLossSnapshot(Spell spell, Unit target, LoseManaPeriodically command);

	PeriodicSpellComponentSnapshot getPeriodicManaGainSnapshot(Spell spell, Unit target, GainManaPeriodically command);

	PeriodicSpellComponentSnapshot getPeriodicPctOfTotalManaGainSnapshot(Spell spell, Unit target, GainPctOfTotalManaPeriodically command);

	Rng getRng();

	int getCurrentHealth();

	int getCurrentMana();

	int getMaxHealth();

	int getMaxMana();

	Percent getManaPct();

	void setCurrentHealth(int amount);

	void setCurrentMana(int amount);

	void setHealthToMax();

	void setManaToMax();

	void setAllResourcesToMax();

	void increaseHealth(int amount, boolean direct, boolean crit, Unit caster, Spell spell, CommandContext parentContext);

	void decreaseHealth(int amount, boolean direct, boolean crit, Unit caster, Spell spell, CommandContext parentContext);

	void increaseMana(int amount, boolean direct, boolean crit, Unit caster, Spell spell, CommandContext parentContext);

	void decreaseMana(int amount, boolean direct, boolean crit, Unit caster, Spell spell, CommandContext parentContext);

	void addEffect(EffectInstance effect, EffectReplacementMode replacementMode);

	void addHiddenEffect(String effectName, int numStacks);

	void addHiddenEffect(String effectName, int numStacks, AnyDuration duration);

	void addHiddenEffect(String effectName, int numStacks, AnyDuration duration, Spell sourceSpell);

	void removeEffect(EffectInstance effect);

	void removeEffect(String effectName, Unit owner);

	void removeEffect(String effectName);

	Optional<EffectInstance> getEffect(AbilityId abilityId, Unit owner);

	Optional<EffectInstance> getEffect(String effectName);

	Optional<EffectInstance> getEffect(String effectName, Unit effectOwner);

	boolean hasEffect(AbilityId requiredEffect, Unit effectOwner);

	boolean hasEffect(Pattern effectNamePattern);

	boolean hasEffect(Pattern effectNamePattern, Unit effectOwner);

	Optional<AnyDuration> getRemainingEffectDuration(String effectName, Unit caster);

	Optional<AnyDuration> getRemainingEffectDuration(String effectName);

	Optional<AnyDuration> getRemainingEffectDuration(Ability ability, Unit caster);

	int getNumStacks(String effectName);

	boolean isOnCooldown(AbilityId abilityId);

	boolean isOnCooldown(Ability ability);

	boolean isOnCooldown(CooldownId cooldownId);

	Duration getRemainingCooldown(AbilityId abilityId);

	void triggerCooldown(Ability ability, Duration actualDuration);

	void triggerCooldown(CooldownId cooldownId, Duration actualDuration);

	void resetCooldowns(TalentTree tree, AbilityId exceptAbilityId);

	void regen(Duration sinceLastRegen);

	@Override
	Pet getActivePet();

	@Override
	Unit getMaster();

	void summonPet(PetType petType, AnyDuration baseDuration, Spell spell, CommandContext parentContext);

	void dismissPet(Spell spell, CommandContext parentContext);

	void unsummonPet(Spell spell, CommandContext parentContext);

	void sacrificePet(Spell spell, CommandContext parentContext);

	UnitParty<? extends Unit> getParty();

	default Raid<? extends Unit> getRaid() {
		return getParty().getRaid();
	}

	default List<? extends Unit> getPartyMembers() {
		return getParty().getMembers();
	}

	default void disbandParty() {
		getParty().disband();
	}

	void collectAuras(List<Effect> collector);

	static boolean areFriendly(Unit first, Unit second) {
		return first.isFriendlyWith(second);
	}

	static boolean areHostile(Unit first, Unit second) {
		return first.isHostileWith(second);
	}

	List<Unit> getAllEnemies();

	List<Unit> getAllFriends();

	void onAddedToSimulation();

	void onEffectListChanged(EffectInstance effectInstance);

	void deactivate();

	boolean isAlive();

	boolean isDead();

	void triggerDeath(Unit caster);

	void setOnDeath(Consumer<Unit> onDeath);

	void resetAfterCombat();

	EventBus getEventBus();

	void effectStarted(EffectInstance effectInstance);

	void effectStacked(EffectInstance effectInstance, int deltaStacks);

	void effectStacksIncreased(EffectInstance effectInstance);

	void effectStacksDecreased(EffectInstance effectInstance);

	void effectRemovedFromQueue(EffectInstanceImpl effectInstance);
}
