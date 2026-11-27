package wow.estimator.model.stats;

import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.effect.Effect;
import wow.commons.model.spell.ActivatedAbility;

import java.util.List;

/**
 * User: POlszewski
 * Date: 2026-12-01
 */
sealed interface StatsViewOverride {
	StatsViewOverride reverse();

	record IncreasePower(double value) implements StatsViewOverride {
		@Override
		public IncreasePower reverse() {
			return new IncreasePower(-value);
		}
	}

	record AddAttribute(AttributeId attributeId, double value) implements StatsViewOverride {
		@Override
		public AddAttribute reverse() {
			return new AddAttribute(attributeId, -value);
		}
	}

	record AddAttributes(List<Attribute> attributes, double scale) implements StatsViewOverride {
		@Override
		public AddAttributes reverse() {
			return new AddAttributes(attributes, -scale);
		}
	}

	record AddEffect(Effect effect, int stackCount) implements StatsViewOverride {
		@Override
		public RemoveEffect reverse() {
			return new RemoveEffect(effect, stackCount);
		}
	}

	record RemoveEffect(Effect effect, int stackCount) implements StatsViewOverride {
		@Override
		public AddEffect reverse() {
			return new AddEffect(effect, stackCount);
		}
	}

	record AddActivatedAbility(ActivatedAbility activatedAbility) implements StatsViewOverride {
		@Override
		public RemoveActivatedAbility reverse() {
			return new RemoveActivatedAbility(activatedAbility);
		}
	}

	record RemoveActivatedAbility(ActivatedAbility activatedAbility) implements StatsViewOverride {
		@Override
		public AddActivatedAbility reverse() {
			return new AddActivatedAbility(activatedAbility);
		}
	}
}
