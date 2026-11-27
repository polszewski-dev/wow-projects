package wow.estimator.util;

import wow.character.model.equipment.EquippableItem;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.AttributeCondition;
import wow.commons.model.attribute.AttributeId;
import wow.commons.model.attribute.Attributes;
import wow.commons.model.categorization.ItemSlotGroup;
import wow.commons.model.config.Described;
import wow.commons.model.effect.Effect;
import wow.commons.model.spell.ActivatedAbility;
import wow.estimator.model.AttributesDiff;
import wow.estimator.model.Player;
import wow.estimator.model.SpecialAbility;
import wow.estimator.model.stats.EstimatedStatsView;

import java.util.*;

import static java.util.Comparator.comparing;

/**
 * User: POlszewski
 * Date: 2022-11-09
 */
public class AttributesDiffFinder {
	private final Player player;
	private final EstimatedStatsView reference;
	private final EstimatedStatsView equipped;

	private final Map<String, AttributeValueAccumulator> accumulators = new HashMap<>();

	private final List<Attribute> attributes = new ArrayList<>();
	private final List<SpecialAbility> addedAbilities = new ArrayList<>();
	private final List<SpecialAbility> removedAbilities = new ArrayList<>();

	public AttributesDiffFinder(Player referencePlayer, ItemSlotGroup slotGroup, List<EquippableItem> itemOption) {
		this.player = referencePlayer;

		var equippedCharacter = referencePlayer.copy();
		equippedCharacter.getEquipment().equip(slotGroup, itemOption.toArray(EquippableItem[]::new));

		this.reference = referencePlayer.getStatsView();
		this.equipped = equippedCharacter.getStatsView();
	}

	public AttributesDiff getDiff() {
		modifierDiff();
		effectDiff();
		activatedAbilityDiff();
		sortResults();

		return new AttributesDiff(
				Attributes.of(attributes),
				addedAbilities,
				removedAbilities
		);
	}

	private void modifierDiff() {
		var equippedAttributes = equipped.attributeList();
		var referenceAttributes = reference.attributeList();

		for (var attribute : equippedAttributes) {
			getAccumulator(attribute).add(attribute, player);
		}

		for (var attribute : referenceAttributes) {
			getAccumulator(attribute).subtract(attribute, player);
		}

		for (var accumulator : accumulators.values()) {
			var attribute = accumulator.getResult();
			if (attribute.value() != 0) {
				attributes.add(attribute);
			}
		}
	}

	private void effectDiff() {
		var addedEffects = getEffectDiff(equipped, reference);
		var removedEffects = getEffectDiff(reference, equipped);

		addedEffects.stream()
				.map(SpecialAbility::of)
				.forEach(addedAbilities::add);

		removedEffects.stream()
				.map(SpecialAbility::of)
				.forEach(removedAbilities::add);
	}

	private void activatedAbilityDiff() {
		getActivatedAbilityDiff(equipped, reference).stream()
				.map(SpecialAbility::of)
				.forEach(addedAbilities::add);

		getActivatedAbilityDiff(reference, equipped).stream()
				.map(SpecialAbility::of).
				forEach(removedAbilities::add);
	}

	private Set<Effect> getEffectDiff(EstimatedStatsView list1, EstimatedStatsView list2) {
		var set = new HashSet<>(list1.getNonModifierEffects());

		set.removeAll(list2.getNonModifierEffects());
		return set;
	}

	private Set<ActivatedAbility> getActivatedAbilityDiff(EstimatedStatsView list1, EstimatedStatsView list2) {
		var set = new HashSet<>(list1.getActivatedAbilities());

		for (var activatedAbility : list2.getActivatedAbilities()) {
			set.remove(activatedAbility);
		}

		return set;
	}

	private AttributeValueAccumulator getAccumulator(Attribute attribute) {
		String key = attribute.id() + "#" + attribute.condition();
		return accumulators.computeIfAbsent(key, x -> new AttributeValueAccumulator(attribute));
	}

	private static class AttributeValueAccumulator {
		private final AttributeId id;
		private final AttributeCondition condition;
		private double value;

		AttributeValueAccumulator(Attribute prototype) {
			this.id = prototype.id();
			this.condition = prototype.condition();
		}

		void add(Attribute attribute, Player player) {
			this.value += attribute.getScaledValue(player);
		}

		void subtract(Attribute attribute, Player player) {
			this.value -= attribute.getScaledValue(player);
		}

		Attribute getResult() {
			return Attribute.of(id, value, condition);
		}
	}

	private void sortResults() {
		attributes.sort(comparing(Attribute::id).thenComparing(x -> x.condition().toString()));
		addedAbilities.sort(comparing(Described::getTooltip));
		removedAbilities.sort(comparing(Described::getTooltip));
	}
}
