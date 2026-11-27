package wow.estimator.model.stats;

import wow.character.model.stats.StatsView;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.effect.Effect;
import wow.commons.model.spell.ActivatedAbility;
import wow.estimator.model.SpecialAbility;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/**
 * User: POlszewski
 * Date: 2026-11-29
 */
public interface EstimatedStatsView extends StatsView {
	void increasePower(double increase);

	void addAttributeOverride(AttributeId attributeId, double value);

	void addAttributeOverrides(List<Attribute> attributes, double scale);

	void addEffectOverride(Effect effect);

	void removeEffectOverride(Effect effect);

	void addActivatedAbilityOverride(ActivatedAbility activatedAbility);

	void removeActivatedAbilityOverride(ActivatedAbility activatedAbility);

	void addSpecialAbilityOverride(SpecialAbility specialAbility);

	void removeSpecialAbilityOverride(SpecialAbility specialAbility);

	void rollbackLastOverride();

	StatsViewOverrideSavePoint getSavePoint();

	void rollbackTo(StatsViewOverrideSavePoint savePoint);

	Stream<SpecialAbility> getSpecialAbilities();

	Collection<Effect> getNonModifierEffects();

	List<ActivatedAbility> getActivatedAbilities();
}
