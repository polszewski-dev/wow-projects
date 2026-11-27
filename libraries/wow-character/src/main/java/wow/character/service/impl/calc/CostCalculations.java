package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.SpellCostSnapshot;
import wow.character.model.stats.CasterStatsView;
import wow.commons.model.spell.Ability;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class CostCalculations extends Calculations {
	public static SpellCostSnapshot getSpellCostSnapshot(Character caster, Ability ability, Character target) {
		if (ability.getCost() == null) {
			return null;
		}

		var costStats = caster.forSpell(ability, target);
		var costUnreduced = getCost(caster, ability, costStats);
		var cost = (int)(costUnreduced * (1 - costStats.getCostReductionPct() / 100));
		var cooldown = getCooldown(ability, costStats);

		var snapshot = new SpellCostSnapshot();

		snapshot.setResourceType(ability.getCost().resourceType());
		snapshot.setCost(cost);
		snapshot.setCostUnreduced(costUnreduced);
		snapshot.setCooldown(cooldown);

		return snapshot;
	}

	private static int getCost(Character caster, Ability ability, CasterStatsView costStats) {
		var cost = ability.getCost();
		var result = (double) cost.amount();

		if (!cost.baseStatPct().isZero()) {
			var baseStatValue = caster.getBaseStatValue(cost.resourceType());
			var pct = cost.baseStatPct().getCoefficient();

			result += baseStatValue * pct;
		}

		if (!cost.coefficient().value().isZero()) {
			var coeff = cost.coefficient().value().getCoefficient();
			var power = costStats.getPower();

			result += power * coeff;
		}

		return (int) addAndMultiplyByPct(
				result,
				costStats.getCost(cost.resourceType()),
				costStats.getCostPct(cost.resourceType())
		);
	}

	private static double getCooldown(Ability ability, CasterStatsView costStats) {
		var spellCooldown = ability.getCooldown().getSeconds();
		var cooldown = costStats.getCooldown();
		var cooldownPct = costStats.getCooldownPct();

		return addAndMultiplyByPct(spellCooldown, cooldown, cooldownPct);
	}
}
