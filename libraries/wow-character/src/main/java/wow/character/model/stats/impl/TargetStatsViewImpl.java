package wow.character.model.stats.impl;

import wow.character.model.character.Character;
import wow.character.model.stats.TargetStatsView;
import wow.commons.model.attribute.AttributeCondition;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.spell.ActionType;
import wow.commons.model.spell.Spell;
import wow.commons.model.spell.SpellSchool;
import wow.commons.model.talent.TalentTree;

import java.util.Objects;

import static wow.commons.model.attribute.AttributeCondition.*;
import static wow.commons.model.attribute.AttributeId.*;
import static wow.commons.model.spell.ActionType.SPELL;
import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
class TargetStatsViewImpl extends DerivedStatsViewImpl implements TargetStatsView {
	private final Character target;

	private TargetStatsViewImpl(Character target, Spell spell, ActionType actionType, PowerType powerType, SpellSchool spellSchool) {
		super(target, spell, actionType, powerType, spellSchool);
		this.target = target;
	}

	public static TargetStatsView forSpellTarget(Character target, Spell spell, PowerType powerType) {
		return forSpellTarget(target, spell, powerType, (SpellSchool) null);
	}

	public static TargetStatsView forSpellTarget(Character target, Spell spell, PowerType powerType, DirectCommand command) {
		return forSpellTarget(target, spell, powerType, command.school());
	}

	public static TargetStatsView forSpellTarget(Character target, Spell spell, PowerType powerType, PeriodicCommand command) {
		return forSpellTarget(target, spell, powerType, command.school());
	}

	public static TargetStatsView forSpellEffectTarget(Character target, Spell spell, ApplyEffect command) {
		var stats = forSpellTarget(target, spell, null, (SpellSchool) null);

		stats.appliedEffect = command.effect();

		return stats;
	}

	private static TargetStatsViewImpl forSpellTarget(Character target, Spell spell, PowerType powerType, SpellSchool school) {
		Objects.requireNonNull(target);
		Objects.requireNonNull(spell);

		return new TargetStatsViewImpl(target, spell, SPELL, powerType, school);
	}

	@Override
	public double getAmountTaken() {
		if (isDamage) {
			return accumulatedValue(DAMAGE_TAKEN);
		}
		if (isHealing) {
			return accumulatedValue(HEALING_TAKEN);
		}
		return 0;
	}

	@Override
	public double getAmountTakenPct() {
		if (isDamage) {
			return accumulatedValue(DAMAGE_TAKEN_PCT);
		}
		if (isHealing) {
			return accumulatedValue(HEALING_TAKEN_PCT);
		}
		return 0;
	}

	@Override
	public double getPowerTaken() {
		return accumulatedValue(POWER_TAKEN);
	}

	@Override
	public double getCritTakenPct() {
		return accumulatedValue(CRIT_TAKEN_PCT);
	}

	@Override
	public double getReceivedEffectDuration() {
		return accumulatedValue(RECEIVED_EFFECT_DURATION);
	}

	@Override
	public double getReceivedEffectDurationPct() {
		return accumulatedValue(RECEIVED_EFFECT_DURATION_PCT);
	}

	@Override
	public boolean checkCondition(AttributeCondition condition) {
		return switch (condition) {
			case TargetCondition targetCondition ->
					checkTargetCondition(targetCondition);

			case Operator operator ->
					checkConditionOperator(operator);

			default ->
					unsupported(condition);
		};
	}

	private boolean checkTargetCondition(TargetCondition condition) {
		return switch (condition) {
			case ActionTypeCondition(var actionTypeArg) ->
					actionType == actionTypeArg;

			case EffectCategoryCondition(var effectCategory) ->
					appliedEffect != null &&
					appliedEffect.getCategory() == effectCategory;

			case EffectNameCondition(var effectName) ->
					appliedEffect != null &&
					appliedEffect.getName().equals(effectName);

			case EmptyCondition() ->
					true;

			case PetTypeCondition(var petType) ->
					target.getMaster().getActivePetType() == petType;

			case PowerTypeCondition(var powerTypeArg) ->
					powerType == powerTypeArg;

			case SpellSchoolCondition(var spellSchoolArg) ->
					spellSchool == spellSchoolArg;
		};
	}

	@Override
	public int getLevel() {
		return target.getLevel();
	}

	@Override
	public int getNumberOfEffectsOnTarget(TalentTree tree) {
		return target.getNumberOfEffects(tree);
	}

	@Override
	protected TargetStatsViewImpl forMaster() {
		var view = new TargetStatsViewImpl(target.getMaster(), spell, actionType, powerType, spellSchool);

		view.appliedEffect = appliedEffect;

		return view;
	}
}
