package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.stats.CasterStatsView;
import wow.commons.model.spell.Spell;

import static java.lang.Math.clamp;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class HitCalculations extends Calculations {
	public static double getSpellHitPct(Character caster, Spell spell, Character target) {
		var hitStats        = caster.forSpell(spell, target);
		var levelDifference = Character.getLevelDifference(caster, target);

		return getSpellHitPct(caster, hitStats, levelDifference);
	}

	static double getSpellHitPct(Character caster, CasterStatsView hitStats, int levelDifference) {
		var totalHit = getSpellHitPctBonus(caster, hitStats);

		var gameVersion           = caster.getGameVersion();
		var baseSpellHitChancePct = gameVersion.getBaseSpellHitChancePct(levelDifference);
		var maxSpellHitChancePct  = gameVersion.getMaxPveSpellHitChancePct();

		return clamp(baseSpellHitChancePct + totalHit, 0, maxSpellHitChancePct);
	}

	static double getSpellHitPctBonus(Character caster, CasterStatsView hitStats) {
		var cr                 = caster.getCombatRatingInfo();
		var hitPct             = hitStats.getHitPct();
		var hitRating          = hitStats.getHitRating();
		var hitRatingPerHitPct = cr.spellHit();

		return hitPct + hitRating / hitRatingPerHitPct;
	}
}
