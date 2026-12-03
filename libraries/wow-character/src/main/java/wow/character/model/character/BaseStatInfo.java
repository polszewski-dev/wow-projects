package wow.character.model.character;

import wow.commons.model.Percent;
import wow.commons.model.character.CharacterClass;
import wow.commons.model.character.CharacterClassId;
import wow.commons.model.character.Race;
import wow.commons.model.character.RaceId;
import wow.commons.model.pve.GameVersion;
import wow.commons.model.pve.GameVersionId;
import wow.commons.model.pve.Phase;

/**
 * User: POlszewski
 * Date: 2021-03-19
 */
public record BaseStatInfo(
		int level,
		CharacterClass characterClass,
		Race race,
		int baseStrength,
		int baseAgility,
		int baseStamina,
		int baseIntellect,
		int baseSpirit,
		int baseHealth,
		int baseMana,
		Percent baseSpellCritPct,
		double intellectPerCritPct,
		GameVersion gameVersion
) {
	public RaceId raceId() {
		return race.getRaceId();
	}

	public CharacterClassId characterClassId() {
		return characterClass.getCharacterClassId();
	}

	public GameVersionId gameVersionId() {
		return gameVersion.getGameVersionId();
	}

	@Override
	public String toString() {
		return String.format("%s,%s,%s", characterClassId(), raceId(), level);
	}

	public static BaseStatInfo getDummyBaseStatInfo(CharacterClass characterClass, int level, Phase phase) {
		return new BaseStatInfo(level, characterClass, null, 0, 0, 0, 0, 0, 1, 0, Percent.ZERO, 1, phase.getGameVersion());
	}
}
