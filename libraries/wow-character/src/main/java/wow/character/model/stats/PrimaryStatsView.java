package wow.character.model.stats;

/**
 * User: POlszewski
 * Date: 2026-11-29
 */
public interface PrimaryStatsView {
	double getStrength();

	double getStrengthPct();

	double getAgility();

	double getAgilityPct();

	double getStamina();

	double getStaminaPct();

	double getIntellect();

	double getIntellectPct();

	double getSpirit();

	double getSpiritPct();

	double getBaseStats();

	double getBaseStatsPct();

	double getStats();

	double getStatsPct();

	double getTotalStrength();

	double getTotalAgility();

	double getTotalStamina();

	double getTotalIntellect();

	double getTotalSpirit();
}
