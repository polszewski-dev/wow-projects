package wow.character.model.stats.impl;

import wow.character.model.character.Character;
import wow.character.model.stats.DerivedStatsView;
import wow.character.util.StatConversionConditionChecker;
import wow.commons.model.attribute.AttributeCondition;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.attribute.AttributeTarget;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.effect.Effect;
import wow.commons.model.effect.component.StatConversion;
import wow.commons.model.effect.component.StatConversionType;
import wow.commons.model.spell.ActionType;
import wow.commons.model.spell.Spell;
import wow.commons.model.spell.SpellSchool;

import java.util.List;
import java.util.function.ToDoubleFunction;

import static wow.character.model.stats.impl.StatsViewImpl.getConvertedValue;
import static wow.commons.model.attribute.AttributeTarget.OWNER;
import static wow.commons.model.attribute.AttributeTarget.PET;
import static wow.commons.model.attribute.PowerType.HEALING;

/**
 * User: POlszewski
 * Date: 2026-11-28
 */
abstract class DerivedStatsViewImpl implements DerivedStatsView {
	private final Character owner;
	protected final StatsViewImpl statsView;

	protected final Spell spell;

	protected final ActionType actionType;
	protected final PowerType powerType;
	protected final SpellSchool spellSchool;

	protected boolean direct;
	protected boolean periodic;

	protected Effect appliedEffect;

	protected final boolean isDamage;
	protected final boolean isHealing;

	protected DerivedStatsViewImpl(Character owner, Spell spell, ActionType actionType, PowerType powerType, SpellSchool spellSchool) {
		this.owner = owner;
		this.statsView = (StatsViewImpl) owner.getStatsView();
		this.spell = spell;
		this.actionType = actionType;
		this.powerType = powerType;
		if (spellSchool != null) {
			this.spellSchool = spellSchool;
		} else if (spell != null) {
			this.spellSchool = spell.getSchool();
		} else {
			this.spellSchool = null;
		}
		this.isDamage = powerType != null && powerType != HEALING;
		this.isHealing = powerType == HEALING;
	}

	protected abstract DerivedStatsViewImpl forMaster();

	protected double accumulatedValue(AttributeId attributeId) {
		var result = accumulatedValue(OWNER, attributeId);

		if (owner.isPet()) {
			result += forMaster().accumulatedValue(PET, attributeId);
		}

		return result;
	}

	private double accumulatedValue(AttributeTarget attributeTarget, AttributeId attributeId) {
		return statsView.accumulatedValue(attributeTarget, attributeId, this);
	}

	protected <T extends DerivedStatsView> double getConvertedStat(StatConversionType type, T fromStats, ToDoubleFunction<T> fromSupplier) {
		var statConversions = getStatConversions(type);

		if (statConversions.isEmpty()) {
			return 0;
		}

		var valueFrom = fromSupplier.applyAsDouble(fromStats);
		var result = 0.0;

		for (var statConversion : statConversions) {
			result += getConvertedValue(statConversion, valueFrom);
		}

		return result;
	}

	private List<StatConversion> getStatConversions(StatConversionType type) {
		return statsView.getStatConversions(type).stream()
				.filter(this::toConditionMatches)
				.toList();
	}

	private boolean toConditionMatches(StatConversion statConversion) {
		var checker = new StatConversionConditionChecker(actionType, powerType);

		return checker.check(statConversion);
	}

	protected boolean checkConditionOperator(AttributeCondition.Operator operator) {
		return switch (operator) {
			case AttributeCondition.And(var left, var right) ->
					checkCondition(left) && checkCondition(right);

			case AttributeCondition.Or(var left, var right) ->
					checkCondition(left) || checkCondition(right);

			case AttributeCondition.Comma comma ->
					checkComma(comma);
		};
	}

	private boolean checkComma(AttributeCondition.Comma comma) {
		for (var condition : comma.conditions()) {
			if (checkCondition(condition)) {
				return true;
			}
		}
		return false;
	}

	protected static boolean unsupported(AttributeCondition condition) {
		throw new IllegalArgumentException(condition + "");
	}
}
