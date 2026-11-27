package wow.estimator.model;

import wow.character.model.character.Character;
import wow.estimator.model.stats.EstimatedStatsView;

/**
 * User: POlszewski
 * Date: 2024-11-20
 */
public interface Unit extends Character {
	EffectInstances getEffectInstances();

	@Override
	EstimatedStatsView getStatsView();

	@Override
	Unit getTarget();

	void effectApplied(EffectInstance effectInstance);

	void effectRemoved(EffectInstance effectInstance);
}
