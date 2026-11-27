package wow.simulator.model.effect;

import lombok.RequiredArgsConstructor;
import wow.character.model.character.Party;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.effect.Effect;
import wow.commons.model.effect.impl.AttributeEffect;
import wow.simulator.model.unit.Unit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * User: POlszewski
 * Date: 2026-08-15
 */
@RequiredArgsConstructor
public class Auras {
	private final Party<? extends Unit> party;

	private boolean needsRefresh;

	private final List<Effect> effects = new ArrayList<>();

	public List<Effect> getEffects() {
		refresh();

		return effects;
	}

	private void refresh() {
		if (!needsRefresh) {
			return;
		}

		collectAuras();

		needsRefresh = false;
	}

	private void collectAuras() {
		var auraCollector = new ArrayList<Effect>();

		party.forEachMemberAndPet((Unit memberOrPet) -> memberOrPet.collectAuras(auraCollector));

		var uniqueEffects = new LinkedHashSet<Effect>();
		var nonUniqueEffectsByName = new LinkedHashMap<String, Effect>();

		for (var effect : auraCollector) {
			if (effect instanceof AttributeEffect) {
				uniqueEffects.add(effect);
			} else {
				var existingEffect = nonUniqueEffectsByName.get(effect.getName());

				if (existingEffect == null || getEffectStrength(effect) > getEffectStrength(existingEffect)) {
					nonUniqueEffectsByName.put(effect.getName(), effect);
				}
			}
		}

		effects.clear();
		effects.addAll(uniqueEffects);
		effects.addAll(nonUniqueEffectsByName.values());
	}

	public void invalidate() {
		this.needsRefresh = true;
	}

	private static double getEffectStrength(Effect effect) {
		return effect.getModifierAttributeList().stream().mapToDouble(Attribute::value).sum();
	}
}
