package wow.character.model.stats.impl;

import lombok.Getter;
import lombok.experimental.Accessors;
import wow.commons.model.attribute.*;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
@Accessors(fluent = true)
@Getter
class MutableAttribute {
	private final AttributeTarget target;
	private final AttributeId id;
	private final AttributeCondition condition;
	private final AttributeScaling scaling;
	private double value;

	private MutableAttribute(AttributeTarget target, Attribute attribute) {
		this.target = target;
		this.id = attribute.id();
		this.condition = attribute.condition();
		this.scaling = attribute.scaling();
	}

	public static MutableAttribute usingParamsOf(AttributeTarget target, Attribute attribute) {
		return new MutableAttribute(target, attribute);
	}

	public void increaseBy(double value) {
		this.value += value;
	}

	public void decreaseBy(double value) {
		this.value -= value;
	}

	public boolean isNonZero() {
		return value != 0;
	}

	public double getScaledValue(AttributeScalingParams params) {
		return scaling.getScaledValue(value, params);
	}

	public Attribute toAttribute() {
		return new Attribute(target, id, value, condition, scaling);
	}
}
