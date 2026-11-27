package wow.estimator.model.stats;

import wow.character.model.character.Character;
import wow.character.model.stats.DerivedStatsView;
import wow.character.model.stats.impl.StatsViewImpl;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.effect.Effect;
import wow.commons.model.item.Item;
import wow.commons.model.spell.ActivatedAbility;
import wow.estimator.model.EffectInstance;
import wow.estimator.model.SpecialAbility;

import java.util.*;
import java.util.stream.Stream;

import static wow.commons.model.attribute.AttributeId.POWER;
import static wow.estimator.model.stats.StatsViewOverride.*;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
public class EstimatedStatsViewImpl extends StatsViewImpl implements EstimatedStatsView {
	private final Map<Effect, Integer> nonModifierEffects = new HashMap<>();
	private final List<ActivatedAbility> activatedAbilities = new ArrayList<>();
	private final List<StatsViewOverride> overrides = new ArrayList<>();

	public EstimatedStatsViewImpl(Character owner) {
		super(owner, false);
		init();
	}

	public void copyOverridesFrom(EstimatedStatsViewImpl source) {
		for (var override : source.overrides) {
			executeAndEnqueue(override);
		}
	}

	public void effectApplied(EffectInstance effectInstance) {
		var effect = effectInstance.effect();
		var numStacks = effectInstance.numStacks();

		if (effect.getMaxStacks() != numStacks) {
			throw new IllegalArgumentException();
		}

		addEffect(effect, numStacks, true);
	}

	public void effectRemoved(EffectInstance effectInstance) {
		var effect = effectInstance.effect();
		var numStacks = effectInstance.numStacks();

		if (effect.getMaxStacks() != numStacks) {
			throw new IllegalArgumentException();
		}

		removeEffect(effect, numStacks, true);
	}

	@Override
	protected void addEffect(Effect effect, int numStacks, boolean effectAdded) {
		super.addEffect(effect, numStacks, effectAdded);

		if (effect.hasAugmentedAbilities()) {
			return;
		}

		if (!effect.hasModifierComponent()) {
			var current = nonModifierEffects.getOrDefault(effect, 0);

			nonModifierEffects.put(effect, current + 1);
		}
	}

	@Override
	protected void removeEffect(Effect effect, int numStacks, boolean effectRemoved) {
		super.removeEffect(effect, numStacks, effectRemoved);

		if (effect.hasAugmentedAbilities()) {
			return;
		}

		if (!effect.hasModifierComponent()) {
			var current = nonModifierEffects.get(effect);

			if (current == 1) {
				nonModifierEffects.remove(effect);
			} else {
				nonModifierEffects.put(effect, current - 1);
			}
		}
	}

	@Override
	protected double accumulatedAuraValue(AttributeId attributeId) {
		return 0;
	}

	@Override
	protected double accumulatedAuraValue(AttributeId attributeId, DerivedStatsView derivedStatsView) {
		return 0;
	}

	@Override
	public void itemStatsAdded(Item item) {
		super.itemStatsAdded(item);

		var activatedAbility = item.getActivatedAbility();

		if (activatedAbility != null) {
			activatedAbilities.add(activatedAbility);
		}
	}

	@Override
	public void itemStatsRemoved(Item item) {
		super.itemStatsRemoved(item);

		var activatedAbility = item.getActivatedAbility();

		if (activatedAbility != null) {
			activatedAbilities.remove(activatedAbility);
		}
	}

	@Override
	public void increasePower(double increase) {
		executeAndEnqueue(new IncreasePower(increase));
	}

	@Override
	public void addAttributeOverride(AttributeId attributeId, double value) {
		executeAndEnqueue(new AddAttribute(attributeId, value));
	}

	@Override
	public void addAttributeOverrides(List<Attribute> attributes, double scale) {
		executeAndEnqueue(new AddAttributes(attributes, scale));
	}

	@Override
	public void addEffectOverride(Effect effect) {
		executeAndEnqueue(new AddEffect(effect, effect.getMaxStacks()));
	}

	@Override
	public void removeEffectOverride(Effect effect) {
		executeAndEnqueue(new RemoveEffect(effect, effect.getMaxStacks()));
	}

	@Override
	public void addActivatedAbilityOverride(ActivatedAbility activatedAbility) {
		executeAndEnqueue(new AddActivatedAbility(activatedAbility));
	}

	@Override
	public void removeActivatedAbilityOverride(ActivatedAbility activatedAbility) {
		executeAndEnqueue(new RemoveActivatedAbility(activatedAbility));
	}

	@Override
	public void addSpecialAbilityOverride(SpecialAbility specialAbility) {
		specialAbility.consume(this::addEffectOverride, this::addActivatedAbilityOverride);
	}

	@Override
	public void removeSpecialAbilityOverride(SpecialAbility specialAbility) {
		specialAbility.consume(this::removeEffectOverride, this::removeActivatedAbilityOverride);
	}

	@Override
	public void rollbackLastOverride() {
		var previous = overrides.removeLast();

		execute(previous.reverse());
	}

	@Override
	public StatsViewOverrideSavePoint getSavePoint() {
		return new StatsViewOverrideSavePoint(overrides.size());
	}

	@Override
	public void rollbackTo(StatsViewOverrideSavePoint savePoint) {
		while (overrides.size() > savePoint.position()) {
			rollbackLastOverride();
		}
	}

	private void executeAndEnqueue(StatsViewOverride override) {
		execute(override);
		overrides.add(override);
	}

	private void execute(StatsViewOverride override) {
		switch (override) {
			case IncreasePower(var value) ->
					execIncreasePower(value);

			case AddAttribute(var attributeId, var value) ->
					execAddAttribute(attributeId, value);

			case AddAttributes(var attributes, var scale) ->
					execAddAttributes(attributes, scale);

			case AddEffect(var effect, var stackCount) ->
					execAddEffect(effect, stackCount);

			case RemoveEffect(var effect, var stackCount) ->
					execRemoveEffect(effect, stackCount);

			case AddActivatedAbility(var activatedAbility) ->
					execAddActivatedAbility(activatedAbility);

			case RemoveActivatedAbility(var activatedAbility) ->
					execRemoveActivatedAbility(activatedAbility);
		}
	}

	private void execIncreasePower(double value) {
		execAddAttribute(POWER, value);
	}

	private void execAddAttribute(AttributeId attributeId, double value) {
		add(Attribute.of(attributeId, value), 1);
	}

	private void execAddAttributes(List<Attribute> attributes, double scale) {
		for (var attribute : attributes) {
			add(attribute, scale);
		}
	}

	private void execAddEffect(Effect effect, int stackCount) {
		addEffect(effect, stackCount, true);
	}

	private void execRemoveEffect(Effect effect, int stackCount) {
		removeEffect(effect, stackCount, true);
	}

	private void execAddActivatedAbility(ActivatedAbility activatedAbility) {
		activatedAbilities.add(activatedAbility);
	}

	private void execRemoveActivatedAbility(ActivatedAbility activatedAbility) {
		activatedAbilities.remove(activatedAbility);
	}

	@Override
	public Stream<SpecialAbility> getSpecialAbilities() {
		return Stream.concat(
				getActivatedAbilities().stream().map(SpecialAbility::of),
				getNonModifierEffects().stream().map(SpecialAbility::of)
		);
	}

	@Override
	public List<ActivatedAbility> getActivatedAbilities() {
		return activatedAbilities;
	}

	@Override
	public Collection<Effect> getNonModifierEffects() {
		return nonModifierEffects.keySet();
	}
}
