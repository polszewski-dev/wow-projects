package wow.commons.model.effect.component;

import wow.commons.model.attribute.Attribute;

import java.util.List;
import java.util.Objects;

/**
 * User: POlszewski
 * Date: 2023-09-16
 */
public record ModifierComponent(
		List<Attribute> attributes
) implements EffectComponent {
	public ModifierComponent {
		Objects.requireNonNull(attributes);
	}
}
