package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.commons.model.spell.Ability;
import wow.commons.model.spell.Spell;

import static wow.commons.model.attribute.PowerType.HEALING;
import static wow.commons.model.attribute.PowerType.SPELL_DAMAGE;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class CopyCalculations extends Calculations {
	public static double getCopiedAmountAsDamage(Character caster, Spell spell, Character target, int amount, double ratioPct) {
		var copyIncreasePct = getCopiedAmountIncreasePct(caster, spell, target);
		var targetStats     = target.forSpellTarget(spell, SPELL_DAMAGE);
		var damageTaken     = targetStats.getAmountTaken();
		var damageTakenPct  = targetStats.getAmountTakenPct();

		return multiplyByRatio(amount + damageTaken, ratioPct + copyIncreasePct, damageTakenPct);
	}

	public static double getCopiedAmountAsHeal(Character caster, Spell spell, Character target, int amount, double ratioPct) {
		var copyIncreasePct = getCopiedAmountIncreasePct(caster, spell, target);
		var targetStats     = target.forSpellTarget(spell, HEALING);
		var healingTaken    = targetStats.getAmountTaken();
		var healingTakenPct = targetStats.getAmountTakenPct();

		return multiplyByRatio(amount + healingTaken, ratioPct + copyIncreasePct, healingTakenPct);
	}

	public static double getCopiedAmountAsManaGain(Character caster, Spell spell, int amount, double ratioPct) {
		var copyIncreasePct = getCopiedAmountIncreasePct(caster, spell, null);

		return multiplyByRatio(amount, ratioPct + copyIncreasePct, 0);
	}

	private static double getCopiedAmountIncreasePct(Character caster, Spell spell, Character target) {
		if (!(spell instanceof Ability ability)) {
			return 0;
		}

		var copyStats = caster.forSpellStats(ability, target);

		return copyStats.getCopyPct();
	}
}
