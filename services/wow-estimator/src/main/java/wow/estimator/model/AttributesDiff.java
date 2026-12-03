package wow.estimator.model;

import wow.commons.model.attribute.Attribute;

import java.util.List;

/**
 * User: POlszewski
 * Date: 2021-10-13
 */
public record AttributesDiff(
		List<Attribute> attributes,
		List<SpecialAbility> addedAbilities,
		List<SpecialAbility> removedAbilities
) {
}
