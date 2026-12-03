package wow.character.model.character;

import wow.commons.model.pve.GameVersion;
import wow.commons.model.pve.GameVersionId;

/**
 * User: POlszewski
 * Date: 2021-03-19
 */
public record CombatRatingInfo(
		int level,
		double spellCrit,
		double spellHit,
		double spellHaste,
		GameVersion gameVersion
) {
	@Override
	public String toString() {
		return level + "";
	}

	public GameVersionId gameVersionId() {
		return gameVersion.getGameVersionId();
	}
}
