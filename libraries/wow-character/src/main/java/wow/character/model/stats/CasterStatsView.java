package wow.character.model.stats;

import wow.commons.model.spell.ResourceType;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
public interface CasterStatsView extends PrimaryStatsView {
	double getCastTime();

	double getCastTimePct();

	double getManaCost();

	double getManaCostPct();

	double getEnergyCost();

	double getEnergyCostPct();

	double getRageCost();

	double getRageCostPct();

	double getHealthCost();

	double getHealthCostPct();

	double getCost(ResourceType resourceType);

	double getCostPct(ResourceType resourceType);

	double getCostReductionPct();

	double getCooldown();

	double getCooldownPct();

	double getHitRating();

	double getHitPct();

	double getAmount();

	double getAmountPct();

	double getEffectPct();

	double getPower();

	double getPowerPct();

	double getPowerCoeffPct();

	double getCritRating();

	double getCritPct();

	double getCritEffectPct();

	double getCritEffectMultiplierPct();

	double getCritCoeffPct();

	double getHasteRating();

	double getHastePct();

	double getDuration();

	double getDurationPct();

	double getCopyPct();
}
