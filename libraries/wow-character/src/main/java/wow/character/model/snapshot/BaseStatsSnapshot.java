package wow.character.model.snapshot;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * User: POlszewski
 * Date: 2023-10-21
 */
@NoArgsConstructor
@Getter
@Setter
public class BaseStatsSnapshot {
	private int strength;
	private int agility;
	private int stamina;
	private int intellect;
	private int spirit;
	private int maxHealth;
	private int maxMana;
}
