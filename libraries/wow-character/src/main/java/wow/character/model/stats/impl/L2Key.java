package wow.character.model.stats.impl;

import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeCondition;
import wow.commons.model.attribute.AttributeScaling;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
record L2Key(AttributeCondition condition, AttributeScaling scaling) {
	L2Key(Attribute attribute) {
		this(attribute.condition(), attribute.scaling());
	}
}
