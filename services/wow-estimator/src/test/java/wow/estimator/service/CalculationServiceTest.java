package wow.estimator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import wow.commons.model.config.Described;
import wow.estimator.model.SpecialAbility;
import wow.test.commons.TalentNames;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static wow.commons.model.attribute.PowerType.SPELL_DAMAGE;
import static wow.commons.model.buff.BuffCategory.SELF_BUFF;
import static wow.commons.model.spell.SpellSchool.FIRE;
import static wow.commons.model.spell.SpellSchool.SHADOW;
import static wow.commons.model.spell.component.ComponentCommand.DealDamageDirectly;
import static wow.estimator.constant.AbilityIds.CURSE_OF_DOOM;
import static wow.estimator.constant.AbilityIds.SHADOW_BOLT;
import static wow.test.commons.AbilityNames.THE_SKULL_OF_GULDAN;
import static wow.test.commons.TestConstants.PRECISION;

/**
 * User: POlszewski
 * Date: 2022-11-12
 */
class CalculationServiceTest extends ServiceTest {
	@Autowired
	CalculationService calculationService;

	@Test
	void getTalentSpEquivalent() {
		double spEquivalent = calculationService.getTalentSpEquivalent(TalentNames.RUIN, player);

		assertThat(spEquivalent).isEqualTo(288.45, PRECISION);
	}

	@Test
	void getRotationDps() {
		var dps = calculationService.getRotationDps(player, player.getRotation());

		assertThat(dps).isEqualTo(2799.67, PRECISION);
	}

	@Test
	void getAccumulatedRotationStats() {
		var ability = getAbility(SHADOW_BOLT);
		var target = player.getTarget();
		var command = (DealDamageDirectly) ability.getDirectCommands().getFirst();

		var stats = player.getStatsView();
		var casterStats = stats.forSpell(ability, target);
		var targetStats = target.getStatsView().forSpellTarget(ability, SPELL_DAMAGE, command);

		assertThat(stats.getIntellect()).isEqualTo(424);
		assertThat(stats.getIntellectPct()).isZero();
		assertThat(stats.getBaseStatsPct()).isZero();
		assertThat(stats.getStatsPct()).isEqualTo(10);

		assertThat(casterStats.getCastTime()).isEqualTo(-0.5);
		assertThat(casterStats.getCastTimePct()).isZero();
		assertThat(casterStats.getHasteRating()).isEqualTo(504);
		assertThat(casterStats.getHastePct()).isZero();

		assertThat(casterStats.getManaCostPct()).isEqualTo(-5);

		assertThat(targetStats.getAmountTakenPct()).isEqualTo(10);

		assertThat(casterStats.getHitRating()).isEqualTo(169);
		assertThat(casterStats.getHitPct()).isEqualTo(3);

		assertThat(stats.getNonModifierEffects().stream().map(Described::getName).toList()).hasSameElementsAs(List.of(
				"Fel Domination",
				"Demonic Sacrifice",
				"Improved Shadow Bolt",
				"Shadowburn",
				"Nether Protection",
				"Soul Leech",
				"Underwater Breathing",
				"Mana Spring Totem",
				"Malefic Raiment - P2 bonus"
		));
		assertThat(stats.getActivatedAbilities().stream().map(Described::getName).toList()).hasSameElementsAs(List.of(
				"Shifting Naaru Sliver",
				"The Skull of Gul'dan"
		));
	}

	@Test
	void getAccumulatedRotationStatsDirectComponentOnly() {
		var ability = getAbility(SHADOW_BOLT);
		var target = player.getTarget();
		var command = (DealDamageDirectly) ability.getDirectCommands().getFirst();

		var stats = player.getStatsView();
		var direct = stats.forDirectSpellResolution(ability, target, SPELL_DAMAGE, command);

		assertThat(direct.getAmount()).isZero();
		assertThat(direct.getAmountPct()).isEqualTo(21);
		assertThat(direct.getEffectPct()).isZero();
		assertThat(direct.getPower()).isEqualTo(1738);
		assertThat(direct.getPowerPct()).isZero();
		assertThat(direct.getPowerCoeffPct()).isEqualTo(20);
		assertThat(direct.getCritRating()).isEqualTo(270);
		assertThat(direct.getCritPct()).isEqualTo(11, PRECISION);
		assertThat(direct.getCritEffectPct()).isEqualTo(3);
		assertThat(direct.getCritEffectMultiplierPct()).isEqualTo(100);
		assertThat(direct.getCritCoeffPct()).isZero();
	}

	@Test
	void getRotationStats() {
		var stats = calculationService.getRotationStats(player, player.getRotation());

		assertThat(stats.getDps()).isEqualTo(2799.67, PRECISION);
		assertThat(stats.getTotalDamage()).isEqualTo(839903.18, PRECISION);
		assertThat(stats.getStatList()).hasSize(2);

		var codStats = stats.getStatList().get(0);
		var sbStats = stats.getStatList().get(1);

		assertThat(codStats.getSpell().getAbilityId()).isEqualTo(CURSE_OF_DOOM);
		assertThat(codStats.getDamage()).isEqualTo(9630.22, PRECISION);
		assertThat(codStats.getNumCasts()).isEqualTo(5);

		assertThat(sbStats.getSpell().getAbilityId()).isEqualTo(SHADOW_BOLT);
		assertThat(sbStats.getDamage()).isEqualTo(5024.67, PRECISION);
		assertThat(sbStats.getNumCasts()).isEqualTo(157.57, PRECISION);
	}

	@Test
	void getAbilityStats() {
		var ability = getAbility(SHADOW_BOLT);
		var stats = calculationService.getAbilityStats(player, ability, true, 10);

		assertThat(stats.getTotalDamage()).isEqualTo(5024.67, PRECISION);
		assertThat(stats.getDps()).isEqualTo(2689.42, PRECISION);
		assertThat(stats.getCastTime().getSeconds()).isEqualTo(1.86, PRECISION);
		assertThat(stats.getManaCost()).isEqualTo(399);
		assertThat(stats.getDpm()).isEqualTo(12.59, PRECISION);
		assertThat(stats.getHitSpEqv()).isEqualTo(0, PRECISION);
		assertThat(stats.getCritSpEqv()).isEqualTo(10.88, PRECISION);
		assertThat(stats.getHasteSpEqv()).isEqualTo(11.44, PRECISION);
	}

	@Test
	void getCurrentStats() {
		var stats = calculationService.getCurrentStats(player);

		assertThat(stats.getSpellDamage()).isEqualTo(1604);
		assertThat(stats.getSpellDamageBySchool()).containsEntry(SHADOW, 1738);
		assertThat(stats.getSpellDamageBySchool()).containsEntry(FIRE, 1684);
		assertThat(stats.getSpellHitPctBonus()).isEqualTo(16.39, PRECISION);
		assertThat(stats.getSpellHitPct()).isEqualTo(99.00, PRECISION);
		assertThat(stats.getSpellCritPct()).isEqualTo(27.82, PRECISION);
		assertThat(stats.getSpellHastePct()).isEqualTo(31.96, PRECISION);
		assertThat(stats.getSpellHitRating()).isEqualTo(169);
		assertThat(stats.getSpellCritRating()).isEqualTo(270);
		assertThat(stats.getSpellHasteRating()).isEqualTo(504);
		assertThat(stats.getStamina()).isEqualTo(818);
		assertThat(stats.getIntellect()).isEqualTo(632);
		assertThat(stats.getSpirit()).isEqualTo(245);
		assertThat(stats.getMaxHealth()).isEqualTo(11834);
		assertThat(stats.getMaxMana()).isEqualTo(12155);
	}

	@Test
	void getStats() {
		var stats = calculationService.getStats(player, SELF_BUFF);

		assertThat(stats.getSpellDamage()).isEqualTo(1373);
		assertThat(stats.getSpellDamageBySchool()).containsEntry(SHADOW, 1507);
		assertThat(stats.getSpellDamageBySchool()).containsEntry(FIRE, 1453);
		assertThat(stats.getSpellHitPctBonus()).isEqualTo(13.39, PRECISION);
		assertThat(stats.getSpellHitPct()).isEqualTo(96.39, PRECISION);
		assertThat(stats.getSpellCritPct()).isEqualTo(23.44, PRECISION);
		assertThat(stats.getSpellHastePct()).isEqualTo(31.96, PRECISION);
		assertThat(stats.getSpellHitRating()).isEqualTo(169);
		assertThat(stats.getSpellCritRating()).isEqualTo(270);
		assertThat(stats.getSpellHasteRating()).isEqualTo(504);
		assertThat(stats.getStamina()).isEqualTo(646);
		assertThat(stats.getIntellect()).isEqualTo(521);
		assertThat(stats.getSpirit()).isEqualTo(161);
		assertThat(stats.getMaxHealth()).isEqualTo(10063);
		assertThat(stats.getMaxMana()).isEqualTo(10440);
	}

	@Test
	void getEquipmentStats() {
		var stats = calculationService.getEquipmentStats(player);

		assertThat(stats.getSpellDamage()).isEqualTo(1314);
		assertThat(stats.getSpellDamageBySchool()).containsEntry(SHADOW, 1368);
		assertThat(stats.getSpellDamageBySchool()).containsEntry(FIRE, 1314);
		assertThat(stats.getSpellHitPctBonus()).isEqualTo(13.39, PRECISION);
		assertThat(stats.getSpellHitPct()).isEqualTo(13.39, PRECISION);
		assertThat(stats.getSpellCritPct()).isEqualTo(16.47, PRECISION);
		assertThat(stats.getSpellHastePct()).isEqualTo(31.96, PRECISION);
		assertThat(stats.getSpellHitRating()).isEqualTo(169);
		assertThat(stats.getSpellCritRating()).isEqualTo(256);
		assertThat(stats.getSpellHasteRating()).isEqualTo(504);
		assertThat(stats.getStamina()).isEqualTo(485);
		assertThat(stats.getIntellect()).isEqualTo(390);
		assertThat(stats.getSpirit()).isEqualTo(6);
		assertThat(stats.getMaxHealth()).isEqualTo(4850);
		assertThat(stats.getMaxMana()).isEqualTo(5850);
	}

	@Test
	void getSpecialAbilityStats() {
		var activatedAbility = getActivatedAbility(THE_SKULL_OF_GULDAN);
		var stats = calculationService.getSpecialAbilityStats(SpecialAbility.of(activatedAbility), player);

		assertThat(stats.getSpEquivalent()).isEqualTo(32.31, PRECISION);
	}

	@BeforeEach
	@Override
	void setup() {
		super.setup();

		equipGearSet(player);
	}
}