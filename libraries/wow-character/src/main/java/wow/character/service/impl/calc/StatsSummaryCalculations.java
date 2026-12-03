package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.StatSummary;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.spell.SpellSchool;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static wow.character.service.impl.calc.BaseStatsCalculations.getBaseStatsSnapshot;
import static wow.character.service.impl.calc.CastCalculations.getHastePct;
import static wow.character.service.impl.calc.ComponentCalculations.getSpellCritPct;
import static wow.character.service.impl.calc.HitCalculations.getSpellHitPct;
import static wow.character.service.impl.calc.HitCalculations.getSpellHitPctBonus;
import static wow.character.service.impl.calc.RegenCalculations.getRegenSnapshot;
import static wow.commons.model.attribute.PowerType.HEALING;
import static wow.commons.model.attribute.PowerType.SPELL_DAMAGE;
import static wow.commons.model.spell.SpellSchool.magicSpellSchoolsStream;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class StatsSummaryCalculations extends Calculations {
	public static StatSummary getStatSummary(Character character) {
		var baseStatsSnapshot = getBaseStatsSnapshot(character);
		var regenSnapshot     = getRegenSnapshot(character);

		var levelDifference   = 3;

		var casterStats       = character.forAnySpell();

		var strength  = baseStatsSnapshot.getStrength();
		var agility   = baseStatsSnapshot.getAgility();
		var stamina   = baseStatsSnapshot.getStamina();
		var intellect = baseStatsSnapshot.getIntellect();
		var spirit    = baseStatsSnapshot.getSpirit();
		var maxHealth = baseStatsSnapshot.getMaxHealth();
		var maxMana   = baseStatsSnapshot.getMaxMana();

		var spellPower             = (int) casterStats.getPower();
		var spellDamage            = getSpellDamage(character);
		var spellDamageBySchool    = getSpellDamageBySchool(character);
		var spellDamagePctBySchool = getSpellDamagePctBySchool(character);
		var spellHealing           = getSpellHealing(character);
		var spellHitPctBonus       = getSpellHitPctBonus(character, casterStats);
		var spellHitPct            = getSpellHitPct(character, casterStats, levelDifference);
		var spellCritPct           = getSpellCritPct(character, casterStats, 0);
		var hastePct               = getHastePct(character, casterStats);
		var hitRating              = (int) casterStats.getHitRating();
		var critRating             = (int) casterStats.getCritRating();
		var hasteRating            = (int) casterStats.getHasteRating();

		var outOfCombatHealthRegen = regenSnapshot.getOutOfCombatHealthRegen();
		var inCombatHealthRegen    = regenSnapshot.getInCombatHealthRegen();
		var uninterruptedManaRegen = regenSnapshot.getUninterruptedManaRegen();
		var interruptedManaRegen   = regenSnapshot.getInterruptedManaRegen();

		var summary = new StatSummary();

		summary.setStrength(strength);
		summary.setAgility(agility);
		summary.setStamina(stamina);
		summary.setIntellect(intellect);
		summary.setSpirit(spirit);
		summary.setMaxHealth(maxHealth);
		summary.setMaxMana(maxMana);

		summary.setSpellPower(spellPower);
		summary.setSpellDamage(spellDamage);
		summary.setSpellDamageBySchool(spellDamageBySchool);
		summary.setSpellDamagePctBySchool(spellDamagePctBySchool);
		summary.setSpellHealing(spellHealing);
		summary.setSpellHitPctBonus(spellHitPctBonus);
		summary.setSpellHitPct(spellHitPct);
		summary.setSpellCritPct(spellCritPct);
		summary.setSpellHastePct(hastePct);
		summary.setSpellHitRating(hitRating);
		summary.setSpellCritRating(critRating);
		summary.setSpellHasteRating(hasteRating);

		summary.setOutOfCombatHealthRegen(outOfCombatHealthRegen);
		summary.setInCombatHealthRegen(inCombatHealthRegen);
		summary.setUninterruptedManaRegen(uninterruptedManaRegen);
		summary.setInterruptedManaRegen(interruptedManaRegen);

		return summary;
	}

	private static Map<SpellSchool, Integer> getSpellDamageBySchool(Character caster) {
		return magicSpellSchoolsStream().collect(Collectors.toMap(
				Function.identity(),
				school -> getSpellDamage(caster, school)
		));
	}

	private static Map<SpellSchool, Double> getSpellDamagePctBySchool(Character caster) {
		return magicSpellSchoolsStream().collect(Collectors.toMap(
				Function.identity(),
				school -> getSpellDamagePct(caster, school)
		));
	}

	private static int getSpellDamage(Character caster, SpellSchool school) {
		return getSpellAmount(caster, SPELL_DAMAGE, school);
	}

	private static int getSpellDamage(Character caster) {
		return getSpellDamage(caster, null);
	}

	private static double getSpellDamagePct(Character caster, SpellSchool school) {
		return getSpellPctAmount(caster, school);
	}

	private static int getSpellHealing(Character caster) {
		return getSpellAmount(caster, HEALING, null);
	}

	private static int getSpellAmount(Character caster, PowerType powerType, SpellSchool school) {
		var spellStats = caster.forAnySpellResolution(powerType, school);

		return (int) spellStats.getPower();
	}

	private static double getSpellPctAmount(Character caster, SpellSchool school) {
		var spellStats = caster.forAnySpellResolution(SPELL_DAMAGE, school);

		return spellStats.getAmountPct();
	}
}
