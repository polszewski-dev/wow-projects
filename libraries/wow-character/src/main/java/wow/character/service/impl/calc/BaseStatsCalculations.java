package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.BaseStatsSnapshot;

import static wow.commons.constant.SpellConstants.HEALTH_PER_STAMINA;
import static wow.commons.constant.SpellConstants.MANA_PER_INTELLECT;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class BaseStatsCalculations extends Calculations {
	public static BaseStatsSnapshot getBaseStatsSnapshot(Character character) {
		var stats = character.getStatsView();

		var strength = (int) stats.getTotalStrength();
		var agility = (int) stats.getTotalAgility();
		var stamina = (int) stats.getTotalStamina();
		var intellect = (int) stats.getTotalIntellect();
		var spirit = (int) stats.getTotalSpirit();
		var maxHealth = getMaxHealth(character, stamina);
		var maxMana = getMaxMana(character, intellect);

		var snapshot = new BaseStatsSnapshot();

		snapshot.setStrength(strength);
		snapshot.setAgility(agility);
		snapshot.setStamina(stamina);
		snapshot.setIntellect(intellect);
		snapshot.setSpirit(spirit);
		snapshot.setMaxHealth(maxHealth);
		snapshot.setMaxMana(maxMana);

		return snapshot;
	}

	private static int getMaxHealth(Character character, double stamina) {
		var baseStatInfo = character.getBaseStatInfo();
		var stats = character.getStatsView();
		var baseHealth = baseStatInfo.getBaseHealth();
		var healthBonus = HEALTH_PER_STAMINA * (stamina - baseStatInfo.getBaseStamina()) + baseHealth + stats.getMaxHealth();
		var healthBonusPct = stats.getMaxHealthPct();

		return (int) addAndMultiplyByPct(0, healthBonus, healthBonusPct);
	}

	private static int getMaxMana(Character character, double intellect) {
		var baseStatInfo = character.getBaseStatInfo();
		var stats = character.getStatsView();
		var baseMana = baseStatInfo.getBaseMana();
		var manaBonus = MANA_PER_INTELLECT * (intellect - baseStatInfo.getBaseIntellect()) + baseMana + stats.getMaxMana();
		var manaBonusPct = stats.getMaxManaPct();

		return (int) addAndMultiplyByPct(0, manaBonus, manaBonusPct);
	}
}
