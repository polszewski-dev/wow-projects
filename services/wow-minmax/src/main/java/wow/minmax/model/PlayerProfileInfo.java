package wow.minmax.model;

import wow.commons.model.character.CharacterClassId;
import wow.commons.model.character.RaceId;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * User: POlszewski
 * Date: 2022-12-27
 */
public record PlayerProfileInfo(
		UUID profileId,
		String profileName,
		CharacterClassId characterClassId,
		RaceId raceId,
		LocalDateTime lastModified,
		PlayerId lastUsedPlayerId
) {
}
