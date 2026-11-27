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
		var cr = caster.getCombatRatingInfo();

		var intellect = (int) caster.getStatsView().getTotalIntellect();
		var intCrit = intellect / baseStatInfo.getIntellectPerCritPct();
		var ratingCrit = spellStats.getCritRating() / cr.getSpellCrit();
		var baseSpellCritPct = baseStatInfo.getBaseSpellCritPct().value();
		var pctCrit = baseSpellCritPct + spellStats.getCritPct();

		var totalCrit = intCrit + ratingCrit + pctCrit + targetCritTakenPct;

		return clamp(totalCrit, 0, 100);
	}

	static double getSpellCritCoeff(CasterStatsView spellStats) {
		var increasedCriticalEffect = spellStats.getCritEffectPct() / 100;
		var talentIncrease = spellStats.getCritEffectMultiplierPct() / 100;
		var extraCritCoeff = spellStats.getCritCoeffPct();

		return 1 + (0.5 + 1.5 * increasedCriticalEffect) * (1 + talentIncrease) + extraCritCoeff;
	}

	static int getSpellAmount(CasterStatsView spellStats, TargetStatsView targetStats) {
		return (int) (spellStats.getAmount() + targetStats.getAmountTaken());
	}

	static double getSpellAmountPct(CasterStatsView spellStats, TargetStatsView targetStats) {
		return spellStats.getAmountPct() + spellStats.getEffectPct() + targetStats.getAmountTakenPct();
	}

	static int getSpellPower(CasterStatsView spellStats, TargetStatsView targetStats) {
		return (int) (spellStats.getPower() + targetStats.getPowerTaken());
	}

	static double getPowerCoefficient(Coefficient coefficient, CasterStatsView spellStats) {
		var coeff = coefficient.value().value();
		var coeffBonus = spellStats.getPowerCoeffPct();

		return coeff + coeffBonus;
	}
}
