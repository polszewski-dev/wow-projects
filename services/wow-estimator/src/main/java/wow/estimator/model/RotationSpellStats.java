package wow.estimator.model;

import wow.commons.model.spell.Ability;

/**
 * User: POlszewski
 * Date: 2023-04-07
 */
public record RotationSpellStats(
		Ability spell,
		double numCasts,
		double damage
) {
}
