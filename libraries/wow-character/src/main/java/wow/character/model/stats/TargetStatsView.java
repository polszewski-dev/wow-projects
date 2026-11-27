package wow.character.model.stats;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
public interface TargetStatsView {
	double getAmountTaken();

	double getAmountTakenPct();

	double getPowerTaken();

	double getCritTakenPct();

	double getReceivedEffectDuration();

	double getReceivedEffectDurationPct();
}
