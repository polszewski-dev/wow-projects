package wow.estimator.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import wow.character.model.snapshot.StatSummary;
import wow.character.service.CharacterCalculationService;
import wow.character.service.CharacterService;
import wow.commons.model.Duration;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.buff.BuffCategory;
import wow.commons.model.effect.impl.AttributeEffect;
import wow.commons.model.spell.Ability;
import wow.estimator.model.*;
import wow.estimator.service.CalculationService;
import wow.estimator.util.RotationDpsCalculator;
import wow.estimator.util.RotationStatsCalculator;
import wow.estimator.util.SpecialAbilitySolver;
import wow.estimator.util.StatEquivalentFinder;

import java.util.List;
import java.util.stream.Stream;

import static wow.commons.model.attribute.AttributeId.*;
import static wow.commons.model.spell.component.ComponentCommand.DealDamageDirectly;
import static wow.commons.model.spell.component.ComponentCommand.DealDamagePeriodically;

/**
 * User: POlszewski
 * Date: 2021-12-15
 */
@Service
@AllArgsConstructor
public class CalculationServiceImpl implements CalculationService {
	private final CharacterCalculationService characterCalculationService;
	private final CharacterService characterService;
	private final SpecialAbilitySolver specialAbilitySolver;

	@Override
	public double getTalentSpEquivalent(String talentName, Player player) {
		var playerWithDisabledTalent = playerWithDisabledTalent(player, talentName);
		var targetDps = getRotationDps(player, player.getRotation());

		var finder = StatEquivalentFinder.forTargetDps(
				targetDps, playerWithDisabledTalent, playerWithDisabledTalent.getRotation(), this
		);

		return finder.getDpsStatEquivalent();
	}

	private Player playerWithDisabledTalent(Player player, String talentName) {
		var copy = player.copy();

		copy.getTalents().disable(talentName);
		characterService.updateAfterRestrictionChange(copy);
		return copy;
	}

	@Override
	public double getRotationDps(Player player, Rotation rotation) {
		var calculator = new RotationDpsCalculator(
				rotation,
				ability -> getSnapshot(player, ability)
		);

		calculator.calculate();
		return calculator.getDps();
	}

	private DealDamageDirectly getDamagingDirectCommand(Ability ability) {
		for (var directCommand : ability.getDirectCommands()) {
			if (directCommand instanceof DealDamageDirectly dealDamageDirectly) {
				return dealDamageDirectly;
			}
		}

		return null;
	}

	private DealDamagePeriodically getDamagingPeriodicCommand(Ability ability) {
		for (var applyCommand : ability.getApplyEffectCommands()) {
			var periodicCommands = applyCommand.effect().getPeriodicCommands();

			for (var periodicCommand : periodicCommands) {
				if (periodicCommand instanceof DealDamagePeriodically dealDamagePeriodically) {
					return dealDamagePeriodically;
				}
			}
		}

		return null;
	}

	@Override
	public RotationStats getRotationStats(Player player, Rotation rotation) {
		var calculator = new RotationStatsCalculator(
				rotation,
				ability -> getSnapshot(player, ability)
		);

		calculator.calculate();
		return calculator.getStats();
	}

	private Snapshot getSnapshot(Player player, Ability ability) {
		var snapshot = new Snapshot(player, ability);
		var base = characterCalculationService.getBaseStatsSnapshot(player);

		snapshot.setBase(base);
		calculateDamagingSpellStats(snapshot);

		var statsView = player.getStatsView();
		var savePoint = statsView.getSavePoint();
		var recalculate = specialAbilitySolver.solveAbilities(snapshot);

		if (recalculate) {
			calculateDamagingSpellStats(snapshot);
		}

		statsView.rollbackTo(savePoint);

		return snapshot;
	}

	private void calculateDamagingSpellStats(Snapshot snapshot) {
		var player = snapshot.getPlayer();
		var ability = snapshot.getAbility();
		var target = snapshot.getTarget();

		var cast = characterCalculationService.getSpellCastSnapshot(player, ability, target);
		var cost = characterCalculationService.getSpellCostSnapshot(player, ability, target);
		var hitPct = characterCalculationService.getSpellHitPct(player, ability, target);

		snapshot.setCast(cast);
		snapshot.setCost(cost);
		snapshot.setHitPct(hitPct);

		var directCommand = getDamagingDirectCommand(ability);

		if (directCommand != null) {
			var direct = characterCalculationService.getDirectSpellDamageSnapshot(player, ability, target, directCommand);

			snapshot.setDirect(direct);
		}

		if (!ability.getApplyEffectCommands().isEmpty()) {
			var command = ability.getApplyEffectCommands().getFirst();
			var periodicCommand = getDamagingPeriodicCommand(ability);
			var periodic = characterCalculationService.getPeriodicSpellDamageSnapshot(player, ability, target, periodicCommand);
			var effectDuration = characterCalculationService.getEffectDurationSnapshot(player, ability, target, command);

			snapshot.setPeriodic(periodic);
			snapshot.setEffectDuration(effectDuration);
		}
	}

	@Override
	public AbilityStats getAbilityStats(Player player, Ability ability, boolean usesCombatRatings, double equivalentAmount) {
		var snapshot = getSnapshot(player, ability);
		var totalDamage = snapshot.getTotalDamage();
		var effectiveCastTime = snapshot.getEffectiveCastTime();
		var manaCost = snapshot.getManaCost();

		return new AbilityStats(
				player,
				ability,
				totalDamage,
				totalDamage / effectiveCastTime,
				Duration.seconds(effectiveCastTime),
				snapshot.isInstantCast(),
				manaCost,
				totalDamage / manaCost,
				snapshot.getPower(),
				snapshot.getHitPct(),
				snapshot.getCritPct(),
				snapshot.getHastePct(),
				snapshot.getCoeffDirect(),
				snapshot.getCoeffDoT(),
				snapshot.getCritCoeff(),
				getStatEquivalent(player, ability, HIT_RATING, HIT_PCT, usesCombatRatings, equivalentAmount),
				getStatEquivalent(player, ability, CRIT_RATING, CRIT_PCT, usesCombatRatings, equivalentAmount),
				getStatEquivalent(player, ability, HASTE_RATING, HASTE_PCT, usesCombatRatings, equivalentAmount),
				snapshot.getDuration(),
				snapshot.getCooldown(),
				0,
				0
		);
	}

	private double getStatEquivalent(Player player, Ability ability, AttributeId ratingStat, AttributeId pctStat, boolean usesCombatRatings, double equivalentAmount) {
		var stat = usesCombatRatings ? ratingStat : pctStat;

		var specialAbility = SpecialAbility.of(
				new AttributeEffect(
						List.of(Attribute.of(stat, equivalentAmount))
				)
		);

		var finder = StatEquivalentFinder.forAdditionalSpecialAbility(
				specialAbility,
				player,
				Rotation.onlyFiller(ability),
				this
		);

		return finder.getDpsStatEquivalent();
	}

	@Override
	public StatSummary getCurrentStats(Player player) {
		return getStats(player);
	}

	@Override
	public StatSummary getStats(Player player, BuffCategory... buffCategories) {
		var copy = player.copy();

		copy.getBuffs().setIf(buff -> Stream.of(buffCategories).anyMatch(buff::hasCategory));
		copy.getEffectInstances().removeIf(effectInstance -> Stream.of(buffCategories).noneMatch(effectInstance::hasCategory));

		return getStats(copy);
	}

	@Override
	public StatSummary getEquipmentStats(Player player) {
		var copy = player.copy();

		copy.resetBuild();
		copy.resetBuffs();
		copy.getConsumables().reset();
		copy.getEffectInstances().reset();
		characterService.updateAfterRestrictionChange(copy);

		var withEquipment = getStats(copy);

		copy.resetEquipment();

		var withoutEquipment = getStats(copy);

		return withEquipment.difference(withoutEquipment);
	}

	private StatSummary getStats(Player player) {
		return characterCalculationService.getStatSummary(player);
	}

	@Override
	public SpecialAbilityStats getSpecialAbilityStats(SpecialAbility specialAbility, Player player) {
		var finder = StatEquivalentFinder.forReplacedSpecialAbility(
				specialAbility,
				player,
				player.getRotation(),
				this
		);

		var spEquivalent = finder.getDpsStatEquivalent();

		return new SpecialAbilityStats(
				specialAbility,
				spEquivalent
		);
	}

}
