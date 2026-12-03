package wow.estimator.model;

import java.util.List;

/**
 * User: POlszewski
 * Date: 2023-04-07
 */
public record RotationStats(
		List<RotationSpellStats> statList,
		double dps,
		double totalDamage
) {
}
