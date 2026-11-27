package wow.character.model.stats.impl;

import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.attribute.AttributeTarget;

import static wow.commons.model.attribute.AttributeTarget.PET;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
record L1Key(AttributeId id, AttributeTarget target) {
	L1Key {
		if (target != PET) {
			target = null;
		}
	}

	L1Key(Attribute attribute) {
		this(attribute.id(), attribute.target());
	}
}
