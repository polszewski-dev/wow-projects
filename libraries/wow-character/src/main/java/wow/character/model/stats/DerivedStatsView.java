package wow.character.model.stats;

import wow.commons.model.attribute.AttributeCondition;
import wow.commons.model.attribute.AttributeScalingParams;

/**
 * User: POlszewski
 * Date: 2026-11-29
 */
public interface DerivedStatsView extends AttributeScalingParams {
	boolean checkCondition(AttributeCondition condition);
}
