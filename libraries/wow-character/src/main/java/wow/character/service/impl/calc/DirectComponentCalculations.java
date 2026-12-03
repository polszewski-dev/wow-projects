package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.DirectSpellComponentSnapshot;
import wow.character.model.stats.CasterStatsView;
import wow.character.model.stats.TargetStatsView;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.spell.Spell;

import static wow.commons.model.attribute.PowerType.HEALING;
import static wow.commons.model.attribute.PowerType.SPELL_DAMAGE;
import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class DirectComponentCalculations extends ComponentCalculations {
	public static DirectSpellComponentSnapshot getDirectSpellDamageSnapshot(Character caster, Spell spell, Character target, DealDamageDirectly command) {
		return getDirectSpellComponentSnapshot(caster, spell, target, command, SPELL_DAMAGE);
	}

	public static DirectSpellComponentSnapshot getDirectHealingSnapshot(Character caster, Spell spell, Character target, HealDirectly command) {
		return getDirectSpellComponentSnapshot(caster, spell, target, command, HEALING);
	}

	private static DirectSpellComponentSnapshot getDirectSpellComponentSnapshot(Character caster, Spell spell, Character target, ChangeHealthDirectly command, PowerType powerType) {
		var spellStats  = caster.forDirectSpellResolution(spell, target, powerType, command);
		var targetStats = target.forSpellTarget(spell, powerType, command);

		return getDirectSpellComponentSnapshot(caster, command, spellStats, targetStats);
	}

	private static DirectSpellComponentSnapshot getDirectSpellComponentSnapshot(Character caster, ChangeHealthDirectly command, CasterStatsView spellStats, TargetStatsView targetStats) {
		var critPct   = getSpellCritPct(caster, spellStats, targetStats.getCritTakenPct());
		var critCoeff = getSpellCritCoeff(spellStats);
		var amount    = getSpellAmount(spellStats, targetStats);
		var amountPct = getSpellAmountPct(spellStats, targetStats);
		var power     = getSpellPower(spellStats, targetStats);
		var powerPct  = spellStats.getPowerPct();
		var coeff     = getPowerCoefficient(command.coefficient(), spellStats);

		var snapshot = new DirectSpellComponentSnapshot(command);

		snapshot.setCritPct(critPct);
		snapshot.setCritCoeff(critCoeff);
		snapshot.setAmount(amount);
		snapshot.setAmountPct(amountPct);
		snapshot.setPower(power);
		snapshot.setPowerPct(powerPct);
		snapshot.setCoeff(coeff);

		return snapshot;
	}
}
