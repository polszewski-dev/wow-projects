package wow.commons.model.item;

import wow.commons.model.Duration;
import wow.commons.model.spell.SpellSchool;

/**
 * User: POlszewski
 * Date: 2021-03-06
 */
public record WeaponStats(
		int damageMin,
		int damageMax,
		SpellSchool damageType,
		double dps,
		Duration speed
) {
	@Override
	public String toString() {
		return String.format(
				"%s - %s%s, dps: %s, speed: %s",
				damageMin, damageMax, (damageType != null ? " " + damageType : ""),
				dps,
				speed
		);
	}
}
