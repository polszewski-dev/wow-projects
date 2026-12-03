package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.stats.CasterStatsView;
import wow.character.model.stats.TargetStatsView;
import wow.commons.model.spell.Coefficient;

import static java.lang.Math.clamp;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class ComponentCalculations extends Calculations {
	static double getSpellCritPct(Character caster, CasterStatsView spellStats, double targetCritTakenPct) {
		var baseStatInfo = caster.getBaseStatInfo();
		var cr           = caster.getCombatRatingInfo();

		var baseSpellCritPct     = baseStatInfo.baseSpellCritPct().value();
		var intellect            = (int) caster.getStatsView().getTotalIntellect();
		var intellectPerCritPct  = baseStatInfo.intellectPerCritPct();
		var critPct              = spellStats.getCritPct();
		var critRating           = spellStats.getCritRating();
		var critRatingPerCritPct = cr.spellCrit();

		var casterCritPct = baseSpellCritPct + intellect / intellectPerCritPct + critPct + critRating / critRatingPerCritPct;
		var totalCritPct  = casterCritPct + targetCritTakenPct;

		return clamp(totalCritPct, 0, 100);
	}

	static double getSpellCritCoeff(CasterStatsView spellStats) {
		var critEffectPct           = spellStats.getCritEffectPct() / 100;
		var critEffectMultiplierPct = spellStats.getCritEffectMultiplierPct() / 100;
		var critCoeffPct            = spellStats.getCritCoeffPct();

		return 1 + (0.5 + 1.5 * critEffectPct) * (1 + critEffectMultiplierPct) + critCoeffPct;
	}

	static int getSpellAmount(CasterStatsView spellStats, TargetStatsView targetStats) {
		var amount      = spellStats.getAmount();
		var amountTaken = targetStats.getAmountTaken();

		var totalAmount = amount + amountTaken;

		return (int) totalAmount;
	}

	static double getSpellAmountPct(CasterStatsView spellStats, TargetStatsView targetStats) {
		var amountPct      = spellStats.getAmountPct();
		var effectPct      = spellStats.getEffectPct();
		var amountTakenPct = targetStats.getAmountTakenPct();

		return amountPct + effectPct + amountTakenPct;
	}

	static int getSpellPower(CasterStatsView spellStats, TargetStatsView targetStats) {
		var power      = spellStats.getPower();
		var powerTaken = targetStats.getPowerTaken();

		var totalPower = power + powerTaken;

		return (int) totalPower;
	}

	static double getPowerCoefficient(Coefficient coefficient, CasterStatsView spellStats) {
		var coeffPct      = coefficient.value().value();
		var coeffBonusPct = spellStats.getPowerCoeffPct();

		return coeffPct + coeffBonusPct;
	}
}
