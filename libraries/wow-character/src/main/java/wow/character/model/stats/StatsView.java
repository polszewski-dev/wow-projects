package wow.character.model.stats;

import wow.character.model.character.Character;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.effect.Effect;
import wow.commons.model.effect.EffectAugmentations;
import wow.commons.model.spell.Spell;
import wow.commons.model.spell.SpellSchool;

import java.util.Collection;
import java.util.List;

import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
public interface StatsView extends PrimaryStatsView {
	double getMaxHealth();

	double getMaxHealthPct();

	double getMaxMana();

	double getMaxManaPct();

	double getHp5();

	double getMp5();

	double getHealingTakenPct();

	double getHealthRegenPct();

	double getManaRegenPct();

	double getInCombatHealthRegenPct();

	double getInCombatManaRegenPct();

	Collection<Effect> getEventEffects();

	List<Attribute> attributeList();

	CasterStatsView forSpell(Spell spell, Character target);

	CasterStatsView forAnySpell();

	CasterStatsView forAnySpellResolution(PowerType powerType, SpellSchool spellSchool);

	CasterStatsView forDirectSpellResolution(Spell spell, Character target, PowerType powerType, ChangeHealthDirectly command);

	CasterStatsView forPeriodicSpellResolution(Spell spell, Character target, PowerType powerType, PeriodicCommand command);

	CasterStatsView forSpellEffectDuration(Spell spell, Character target, ApplyEffect command);

	CasterStatsView forSpellSummonDuration(Spell spell, Character target);

	CasterStatsView forSpellStats(Spell spell, Character target);

	TargetStatsView forSpellTarget(Spell spell, PowerType powerType);

	TargetStatsView forSpellTarget(Spell spell, PowerType powerType, DirectCommand command);

	TargetStatsView forSpellTarget(Spell spell, PowerType powerType, PeriodicCommand command);

	TargetStatsView forSpellEffectTarget(Spell spell, ApplyEffect command);

	EffectAugmentations getEffectAugmentations(Spell spell, Character target);

	Collection<Effect> getAuras();
}
