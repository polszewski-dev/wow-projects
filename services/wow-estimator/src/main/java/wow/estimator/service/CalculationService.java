package wow.estimator.service;

import wow.character.model.snapshot.StatSummary;
import wow.commons.model.buff.BuffCategory;
import wow.commons.model.spell.Ability;
import wow.estimator.model.*;

/**
 * User: POlszewski
 * Date: 2021-12-15
 */
public interface CalculationService {
	double getTalentSpEquivalent(String talentName, Player player);

	double getRotationDps(Player player, Rotation rotation);

	RotationStats getRotationStats(Player player, Rotation rotation);

	AbilityStats getAbilityStats(Player player, Ability ability, boolean usesCombatRatings, double equivalentAmount);

	StatSummary getCurrentStats(Player player);

	StatSummary getStats(Player player, BuffCategory... buffCategories);

	StatSummary getEquipmentStats(Player player);

	SpecialAbilityStats getSpecialAbilityStats(SpecialAbility specialAbility, Player player);
}
