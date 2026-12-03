package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.SpellCostSnapshot;
import wow.character.model.stats.CasterStatsView;
import wow.commons.model.spell.Ability;
import wow.commons.model.spell.Cost;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class CostCalculations extends Calculations {
	public static SpellCostSnapshot getSpellCostSnapshot(Character caster, Ability ability, Character target) {
		if (ability.getCost() == null) {
			return null;
		}

		var costStats        = caster.forSpell(ability, target);
		var costUnreduced    = getCost(caster, ability, costStats);
		var costReductionPct = costStats.getCostReductionPct();
		var cost             = (int)(costUnreduced * (1 - costReductionPct / 100));
		var cooldown         = getCooldown(ability, costStats);

		var snapshot = new SpellCostSnapshot();

		snapshot.setResourceType(ability.getCost().resourceType());
		snapshot.setCost(cost);
		snapshot.setCostUnreduced(costUnreduced);
		snapshot.setCooldown(cooldown);

		return snapshot;
	}

	private static int getCost(Character caster, Ability ability, CasterStatsView costStats) {
		var abilityCost  = ability.getCost();
		var resourceType = abilityCost.resourceType();
		var baseCost     = getBaseCost(caster, costStats, abilityCost);
		var cost         = costStats.getCost(resourceType);
		var costPct      = costStats.getCostPct(resourceType);

		return (int) addAndMultiplyByPct(baseCost, cost, costPct);
	}

	private static double getBaseCost(Character caster, CasterStatsView costStats, Cost cost) {
		var result = (double) cost.amount();

		if (!cost.baseStatPct().isZero()) {
			var resourceType  = cost.resourceType();
			var baseStatValue = caster.getBaseStatValue(resourceType);
			var baseStatPct   = cost.baseStatPct().value();

			result += baseStatValue * baseStatPct / 100.0;
		}

		if (!cost.coefficient().value().isZero()) {
			var coeffPct = cost.coefficient().value().value();
			var power    = costStats.getPower();

			result += power * coeffPct / 100.0;
		}

		return result;
	}

	private static double getCooldown(Ability ability, CasterStatsView costStats) {
		var spellCooldown = ability.getCooldown().getSeconds();
		var cooldown      = costStats.getCooldown();
		var cooldownPct   = costStats.getCooldownPct();

		return addAndMultiplyByPct(spellCooldown, cooldown, cooldownPct);
	}
}
