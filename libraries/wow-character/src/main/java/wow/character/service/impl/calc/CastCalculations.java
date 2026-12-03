package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.SpellCastSnapshot;
import wow.character.model.stats.CasterStatsView;
import wow.commons.model.spell.Ability;

import static java.lang.Math.max;
import static wow.commons.constant.SpellConstants.GCD;
import static wow.commons.constant.SpellConstants.MIN_GCD;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class CastCalculations extends Calculations {
	public static SpellCastSnapshot getSpellCastSnapshot(Character caster, Ability ability, Character target) {
		var castStats = caster.forSpell(ability, target);

		var hastePct = getHastePct(caster, castStats);
		var castTime = getCastTime(ability, castStats, hastePct);
		var gcd      = getGcd(hastePct);

		var snapshot = new SpellCastSnapshot();

		snapshot.setHastePct(hastePct);
		snapshot.setCastTime(castTime);
		snapshot.setGcd(gcd);

		return snapshot;
	}

	private static double getCastTime(Ability ability, CasterStatsView castStats, double hastePct) {
		var baseCastTime = ability.getCastTime().getSeconds();
		var castTime     = castStats.getCastTime();
		var castTimePct  = castStats.getCastTimePct();

		var castTimeBeforeHaste = addAndMultiplyByPct(baseCastTime, castTime, castTimePct);

		return getActualCastTime(castTimeBeforeHaste, hastePct);
	}

	private static double getGcd(double hastePct) {
		var gcd    = GCD.getSeconds();
		var minGcd = MIN_GCD.getSeconds();

		var gcdAfterHaste = getActualCastTime(gcd, hastePct);

		return max(gcdAfterHaste, minGcd);
	}

	static double getActualCastTime(double baseCastTime, double hastePct) {
		return baseCastTime / (1 + hastePct / 100);
	}

	static double getHastePct(Character caster, CasterStatsView castStats) {
		var cr                      = caster.getCombatRatingInfo();
		var hastePct                = castStats.getHastePct();
		var hasteRating             = castStats.getHasteRating();
		var hasteRatingPerHastePct  = cr.spellHaste();

		return hastePct + hasteRating / hasteRatingPerHastePct;
	}
}
