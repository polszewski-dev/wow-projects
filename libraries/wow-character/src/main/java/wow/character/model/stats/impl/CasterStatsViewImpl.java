package wow.character.model.stats.impl;

import wow.character.model.character.Character;
import wow.character.model.stats.CasterStatsView;
import wow.commons.model.attribute.AttributeCondition;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.spell.*;
import wow.commons.model.talent.TalentTree;

import java.util.Objects;

import static wow.commons.model.attribute.AttributeCondition.*;
import static wow.commons.model.attribute.AttributeId.*;
import static wow.commons.model.effect.component.StatConversionType.*;
import static wow.commons.model.spell.ActionType.SPELL;
import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
class CasterStatsViewImpl extends DerivedStatsViewImpl implements CasterStatsView {
	private final Character caster;
	private final Character target;

	private CasterStatsViewImpl(Character caster, Spell spell, Character target, ActionType actionType, PowerType powerType, SpellSchool spellSchool) {
		super(caster, spell, actionType, powerType, spellSchool);
		this.caster = caster;
		this.target = target;
	}

	public static CasterStatsViewImpl forSpell(Character caster, Spell spell, Character target) {
		Objects.requireNonNull(caster);
		Objects.requireNonNull(spell);

		return new CasterStatsViewImpl(caster, spell, target, SPELL, null, null);
	}

	public static CasterStatsViewImpl forAnySpell(Character caster) {
		Objects.requireNonNull(caster);

		return new CasterStatsViewImpl(caster, null, null, SPELL, null, null);
	}

	public static CasterStatsView forAnySpellResolution(Character caster, PowerType powerType, SpellSchool spellSchool) {
		Objects.requireNonNull(caster);

		return new CasterStatsViewImpl(caster, null, null, SPELL, powerType, spellSchool);
	}

	public static CasterStatsView forDirectSpellResolution(Character caster, Spell spell, Character target, PowerType powerType, ChangeHealthDirectly command) {
		Objects.requireNonNull(caster);
		Objects.requireNonNull(spell);

		var stats = new CasterStatsViewImpl(caster, spell, target, SPELL, powerType, command.school());

		stats.direct = true;

		return stats;
	}

	public static CasterStatsView forPeriodicSpellResolution(Character caster, Spell spell, Character target, PowerType powerType, PeriodicCommand command) {
		Objects.requireNonNull(caster);
		Objects.requireNonNull(spell);

		var stats = new CasterStatsViewImpl(caster, spell, target, SPELL, powerType, command.school());

		stats.periodic = true;

		return stats;
	}

	public static CasterStatsView forSpellEffectDuration(Character caster, Spell spell, Character target, ApplyEffect command) {
		Objects.requireNonNull(caster);
		Objects.requireNonNull(spell);

		var stats = new CasterStatsViewImpl(caster, spell, target, SPELL, null, null);

		stats.appliedEffect = command.effect();

		return stats;
	}

	public static CasterStatsView forSpellSummonDuration(Character caster, Spell spell, Character target) {
		return forSpell(caster, spell, target);
	}

	public static CasterStatsView forSpellStats(Character caster, Spell spell, Character target) {
		return forSpell(caster, spell, target);
	}

	@Override
	public double getStrength() {
		return statsView.getStrength();
	}

	@Override
	public double getStrengthPct() {
		return statsView.getStrengthPct();
	}

	@Override
	public double getAgility() {
		return statsView.getAgility();
	}

	@Override
	public double getAgilityPct() {
		return statsView.getAgilityPct();
	}

	@Override
	public double getStamina() {
		return statsView.getStamina();
	}

	@Override
	public double getStaminaPct() {
		return statsView.getStaminaPct();
	}

	@Override
	public double getIntellect() {
		return statsView.getIntellect();
	}

	@Override
	public double getIntellectPct() {
		return statsView.getIntellectPct();
	}

	@Override
	public double getSpirit() {
		return statsView.getSpirit();
	}

	@Override
	public double getSpiritPct() {
		return statsView.getSpiritPct();
	}

	@Override
	public double getBaseStats() {
		return statsView.getBaseStats();
	}

	@Override
	public double getBaseStatsPct() {
		return statsView.getBaseStatsPct();
	}

	@Override
	public double getStats() {
		return statsView.getStats();
	}

	@Override
	public double getStatsPct() {
		return statsView.getStatsPct();
	}

	@Override
	public double getTotalStrength() {
		return statsView.getTotalStrength();
	}

	@Override
	public double getTotalAgility() {
		return statsView.getTotalAgility();
	}

	@Override
	public double getTotalStamina() {
		return statsView.getTotalStamina();
	}

	@Override
	public double getTotalIntellect() {
		return statsView.getTotalIntellect();
	}

	@Override
	public double getTotalSpirit() {
		return statsView.getTotalSpirit();
	}

	@Override
	public double getCastTime() {
		return accumulatedValue(CAST_TIME);
	}

	@Override
	public double getCastTimePct() {
		return accumulatedValue(CAST_TIME_PCT);
	}

	@Override
	public double getManaCost() {
		return accumulatedValue(MANA_COST);
	}

	@Override
	public double getManaCostPct() {
		return accumulatedValue(MANA_COST_PCT);
	}

	@Override
	public double getEnergyCost() {
		return accumulatedValue(ENERGY_COST);
	}

	@Override
	public double getEnergyCostPct() {
		return accumulatedValue(ENERGY_COST_PCT);
	}

	@Override
	public double getRageCost() {
		return accumulatedValue(RAGE_COST);
	}

	@Override
	public double getRageCostPct() {
		return accumulatedValue(RAGE_COST_PCT);
	}

	@Override
	public double getHealthCost() {
		return accumulatedValue(HEALTH_COST);
	}

	@Override
	public double getHealthCostPct() {
		return accumulatedValue(HEALTH_COST_PCT);
	}

	@Override
	public double getCost(ResourceType resourceType) {
		return switch (resourceType) {
			case MANA -> getManaCost();
			case ENERGY -> getEnergyCost();
			case RAGE -> getRageCost();
			case HEALTH -> getHealthCost();
			case PET_MANA -> throw new IllegalArgumentException();
		};
	}

	@Override
	public double getCostPct(ResourceType resourceType) {
		return switch (resourceType) {
			case MANA -> getManaCostPct();
			case ENERGY -> getEnergyCostPct();
			case RAGE -> getRageCostPct();
			case HEALTH -> getHealthCostPct();
			case PET_MANA -> throw new IllegalArgumentException();
		};
	}

	@Override
	public double getCostReductionPct() {
		return accumulatedValue(COST_REDUCTION_CT);
	}

	@Override
	public double getCooldown() {
		return accumulatedValue(COOLDOWN);
	}

	@Override
	public double getCooldownPct() {
		return accumulatedValue(COOLDOWN_PCT);
	}

	@Override
	public double getHitRating() {
		var result = accumulatedValue(HIT_RATING);

		if (caster.isPet()) {
			result += getConvertedStat(MASTER_HIT_RATING_TO_HIT_RATING, forMaster(), CasterStatsView::getHitRating);
		}

		return result;
	}

	@Override
	public double getHitPct() {
		var result = accumulatedValue(HIT_PCT);

		if (caster.isPet()) {
			result += getConvertedStat(MASTER_HIT_PCT_TO_HIT_PCT, forMaster(), CasterStatsView::getHitPct);
		}

		return result;
	}

	@Override
	public double getAmount() {
		if (isDamage) {
			return accumulatedValue(DAMAGE);
		}
		if (isHealing) {
			return accumulatedValue(HEALING);
		}
		return 0;
	}

	@Override
	public double getAmountPct() {
		if (isDamage) {
			return accumulatedValue(DAMAGE_PCT);
		}
		if (isHealing) {
			return accumulatedValue(HEALING_PCT);
		}
		return 0;
	}

	@Override
	public double getEffectPct() {
		return accumulatedValue(EFFECT_PCT);
	}

	@Override
	public double getPower() {
		var result = accumulatedValue(POWER);

		result += getConvertedStat(OWNER_INTELLECT_TO_SPELL_POWER, this, CasterStatsView::getTotalIntellect);
		result += getConvertedStat(OWNER_INTELLECT_TO_SPELL_DAMAGE, this, CasterStatsView::getTotalIntellect);
		result += getConvertedStat(OWNER_INTELLECT_TO_SPELL_HEALING, this, CasterStatsView::getTotalIntellect);
		result += getConvertedStat(OWNER_SPIRIT_TO_SPELL_POWER, this, CasterStatsView::getTotalSpirit);

		var pet = caster.getActivePet();

		if (pet != null) {
			result += getConvertedStat(PET_STAMINA_TO_SPELL_DAMAGE, forPet(), CasterStatsView::getTotalStamina);
			result += getConvertedStat(PET_INTELLECT_TO_SPELL_DAMAGE, forPet(), CasterStatsView::getTotalIntellect);
		}

		if (caster.isPet()) {
			result += getConvertedStat(MASTER_POWER_TO_SPELL_DAMAGE, forMaster(), CasterStatsView::getPower);
		}

		return result;
	}

	@Override
	public double getPowerPct() {
		return accumulatedValue(POWER_PCT);
	}

	@Override
	public double getPowerCoeffPct() {
		return accumulatedValue(POWER_COEFFICIENT_PCT);
	}

	@Override
	public double getCritRating() {
		return accumulatedValue(CRIT_RATING);
	}

	@Override
	public double getCritPct() {
		return accumulatedValue(CRIT_PCT);
	}

	@Override
	public double getCritEffectPct() {
		return accumulatedValue(CRIT_EFFECT_PCT);
	}

	@Override
	public double getCritEffectMultiplierPct() {
		return accumulatedValue(CRIT_EFFECT_MULTIPLIER_PCT);
	}

	@Override
	public double getCritCoeffPct() {
		return accumulatedValue(CRIT_COEFF_PCT);
	}

	@Override
	public double getHasteRating() {
		return accumulatedValue(HASTE_RATING);
	}

	@Override
	public double getHastePct() {
		return accumulatedValue(HASTE_PCT);
	}

	@Override
	public double getDuration() {
		return accumulatedValue(DURATION);
	}

	@Override
	public double getDurationPct() {
		return accumulatedValue(DURATION_PCT);
	}

	@Override
	public double getCopyPct() {
		return accumulatedValue(COPY_PCT);
	}

	@Override
	public boolean checkCondition(AttributeCondition condition) {
		return switch (condition) {
			case CasterCondition casterCondition ->
					checkCasterCondition(casterCondition);

			case Operator operator ->
					checkConditionOperator(operator);

			default ->
					unsupported(condition);
		};
	}

	private boolean checkCasterCondition(CasterCondition condition) {
		return switch (condition) {
			case AbilityCategoryCondition(var abilityCategory) ->
					spell instanceof Ability a &&
					a.getCategory() == abilityCategory;

			case AbilityIdCondition(var abilityId) ->
					spell instanceof Ability a &&
					a.getAbilityId().equals(abilityId);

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

			case HasCastTime() ->
					spell instanceof Ability a &&
					a.getCastTime().isPositive();

			case HasCastTimeUnder10Sec() ->
					spell instanceof Ability a &&
					a.getCastTime().getSeconds() < 10;

			case HasHealingComponent() ->
					spell != null &&
					spell.hasHealingComponent();

			case HasPet() ->
					caster.getActivePetType() != null;

			case IsDirect() ->
					direct;

			case IsPeriodic() ->
					periodic;

			case IsInstantCast() ->
					spell instanceof Ability a &&
					a.getCastTime().isZero();

			case OwnerHasEffect(var effectName) ->
					caster.hasEffect(effectName);

			case PetTypeCondition(var petType) ->
					caster.getMaster().getActivePetType() == petType;

			case PowerTypeCondition(var powerTypeArg) ->
					powerType == powerTypeArg;

			case SpellSchoolCondition(var spellSchoolArg) ->
					spellSchool == spellSchoolArg;

			case TargetHealthPctLessThan(var value) ->
					target != null &&
					target.getHealthPct().value() < value;

			case TalentTreeCondition(var talentTree) ->
					spell instanceof ClassAbility a &&
					a.getTalentTree() == talentTree;

			case TargetTypeCondition(var creatureType) ->
					target != null && target.getCreatureType() == creatureType;

			case WeaponTypeCondition ignored ->
					false;
		};
	}

	@Override
	public int getLevel() {
		return caster.getLevel();
	}

	@Override
	public int getNumberOfEffectsOnTarget(TalentTree tree) {
		if (target == null) {
			return 0;
		}
		return target.getNumberOfEffects(tree);
	}

	@Override
	protected CasterStatsViewImpl forMaster() {
		var view = new CasterStatsViewImpl(caster.getMaster(), spell, target, actionType, powerType, spellSchool);

		return copyParams(view);
	}

	private CasterStatsViewImpl forPet() {
		var view = new CasterStatsViewImpl(caster.getActivePet(), spell, target, actionType, powerType, spellSchool);

		return copyParams(view);
	}

	private CasterStatsViewImpl copyParams(CasterStatsViewImpl view) {
		view.direct = direct;
		view.periodic = periodic;
		view.appliedEffect = appliedEffect;

		return view;
	}
}
