package wow.character.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import wow.character.WowCharacterSpringTest;
import wow.character.model.character.Character;
import wow.character.model.character.PlayerCharacter;
import wow.commons.model.Duration;
import wow.commons.model.spell.ResourceType;
import wow.commons.model.spell.SpellSchool;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static wow.commons.model.character.CharacterClassId.PRIEST;
import static wow.commons.model.character.RaceId.UNDEAD;
import static wow.commons.model.profession.ProfessionId.TAILORING;
import static wow.commons.model.profession.ProfessionSpecializationId.SPELLFIRE_TAILORING;
import static wow.commons.model.spell.component.ComponentCommand.DealDamageDirectly;
import static wow.commons.model.spell.component.ComponentCommand.DealDamagePeriodically;
import static wow.test.commons.AbilityNames.*;
import static wow.test.commons.TalentNames.IMPROVED_LIFE_TAP;
import static wow.test.commons.TestConstants.PRECISION;

/**
 * User: POlszewski
 * Date: 2023-04-28
 */
class CharacterCalculationServiceTest extends WowCharacterSpringTest {
	@Autowired
	CharacterCalculationService characterCalculationService;

	@Test
	void getBaseStatsSnapshot() {
		player.resetEquipment();
		player.resetBuffs();

		var snapshot = characterCalculationService.getBaseStatsSnapshot(player);

		assertThat(snapshot.getStrength()).isEqualTo(50);
		assertThat(snapshot.getAgility()).isEqualTo(56);
		assertThat(snapshot.getStamina()).isEqualTo(88);
		assertThat(snapshot.getIntellect()).isEqualTo(131);
		assertThat(snapshot.getSpirit()).isEqualTo(136);
		assertThat(snapshot.getMaxHealth()).isEqualTo(4315);
		assertThat(snapshot.getMaxMana()).isEqualTo(4414);
	}

	@Test
	void getSpellCastSnapshot() {
		player.resetEquipment();

		var ability = player.getAbility(SHADOW_BOLT).orElseThrow();
		var snapshot = characterCalculationService.getSpellCastSnapshot(player, ability, null);

		assertThat(snapshot.getHastePct()).isZero();
		assertThat(snapshot.getCastTime()).isEqualTo(2.5);
		assertThat(snapshot.getGcd()).isEqualTo(1.5);
		assertThat(snapshot.isInstantCast()).isFalse();
	}

	@Test
	void getSpellCostSnapshot() {
		player.resetEquipment();

		var ability = player.getAbility(SHADOW_BOLT).orElseThrow();
		var snapshot = characterCalculationService.getSpellCostSnapshot(player, ability, null);

		assertThat(snapshot.getResourceType()).isEqualTo(ResourceType.MANA);
		assertThat(snapshot.getCost()).isEqualTo(399);
		assertThat(snapshot.getCostUnreduced()).isEqualTo(399);
		assertThat(snapshot.getCooldown()).isZero();
	}

	@Test
	void getSpellCostSnapshot2() {
		player.resetEquipment();

		player.getTalents().loadFromTalentLink("https://www.wowhead.com/tbc/talent-calc/warlock/550220200203--55500051221001303025");

		assertThat(player.hasTalent(IMPROVED_LIFE_TAP)).isTrue();

		var ability = player.getAbility(LIFE_TAP).orElseThrow();
		var snapshot = characterCalculationService.getSpellCostSnapshot(player, ability, null);

		assertThat(snapshot.getResourceType()).isEqualTo(ResourceType.HEALTH);
		assertThat(snapshot.getCost()).isEqualTo(698);
		assertThat(snapshot.getCostUnreduced()).isEqualTo(698);
		assertThat(snapshot.getCooldown()).isZero();
	}

	@Test
	void getSpellCostSnapshot3() {
		player.resetEquipment();

		var ability = player.getAbility(SHADOWBURN).orElseThrow();
		var snapshot = characterCalculationService.getSpellCostSnapshot(player, ability, null);

		assertThat(snapshot.getResourceType()).isEqualTo(ResourceType.MANA);
		assertThat(snapshot.getCost()).isEqualTo(489);
		assertThat(snapshot.getCostUnreduced()).isEqualTo(489);
		assertThat(snapshot.getCooldown()).isEqualTo(15);
	}

	@Test
	void getSpellHitPct() {
		player.resetEquipment();

		player.getTalents().loadFromTalentLink("https://www.wowhead.com/tbc/talent-calc/warlock/550220200203--55500051221001303025");

		var ability = player.getAbility(CURSE_OF_AGONY).orElseThrow();
		var hitPct = characterCalculationService.getSpellHitPct(player, ability, target);

		assertThat(hitPct).isEqualTo(93);
	}

	@Test
	void getEffectDurationSnapshotEffectZero() {
		var priest = getPlayer(PRIEST, UNDEAD);

		priest.resetEquipment();

		var ability = priest.getAbility(SHADOW_WORD_PAIN).orElseThrow();
		var command = ability.getApplyEffectCommands().getFirst();
		var durationSnapshot = characterCalculationService.getEffectDurationSnapshot(priest, ability, priest.getTarget(), command);

		assertThat(durationSnapshot.getDuration()).isEqualTo(Duration.seconds(24));
		assertThat(durationSnapshot.getNumTicks()).isEqualTo(8);
		assertThat(durationSnapshot.getTickInterval()).isEqualTo(Duration.seconds(3));
	}

	@Test
	void getEffectDurationSnapshotEffectSomeHaste() {
		var priest = getPlayer(PRIEST, UNDEAD);

		equipGearSet(player);

		var ability = priest.getAbility(SHADOW_WORD_PAIN).orElseThrow();
		var command = ability.getApplyEffectCommands().getFirst();
		var durationSnapshot = characterCalculationService.getEffectDurationSnapshot(priest, ability, priest.getTarget(), command);

		assertThat(durationSnapshot.getDuration()).isEqualTo(Duration.seconds(24));
		assertThat(durationSnapshot.getNumTicks()).isEqualTo(8);
		assertThat(durationSnapshot.getTickInterval()).isEqualTo(Duration.seconds(3));
	}

	@Test
	void getEffectDurationSnapshotChannelZeroHaste() {
		player.resetEquipment();

		var ability = player.getAbility(DRAIN_LIFE).orElseThrow();
		var command = ability.getApplyEffectCommands().getFirst();
		var durationSnapshot = characterCalculationService.getEffectDurationSnapshot(player, ability, target, command);

		assertThat(durationSnapshot.getDuration()).isEqualTo(Duration.seconds(5));
		assertThat(durationSnapshot.getNumTicks()).isEqualTo(5);
		assertThat(durationSnapshot.getTickInterval()).isEqualTo(Duration.seconds(1));
	}

	@Test
	void getEffectDurationSnapshotChannelSomeHaste() {
		equipGearSet(player);

		var ability = player.getAbility(DRAIN_LIFE).orElseThrow();
		var command = ability.getApplyEffectCommands().getFirst();
		var durationSnapshot = characterCalculationService.getEffectDurationSnapshot(player, ability, target, command);

		assertThat(durationSnapshot.getDuration()).isEqualTo(Duration.millis(3785));
		assertThat(durationSnapshot.getNumTicks()).isEqualTo(5);
		assertThat(durationSnapshot.getTickInterval()).isEqualTo(Duration.millis(757));
	}

	@Test
	void getDirectSpellDamageSnapshot() {
		player.resetEquipment();

		var baseStats = characterCalculationService.getBaseStatsSnapshot(player);

		assertThat(baseStats.getIntellect()).isEqualTo(131);

		var ability = player.getAbility(SHADOW_BOLT).orElseThrow();
		var directCommand = (DealDamageDirectly) ability.getDirectCommands().getFirst();
		var snapshot = characterCalculationService.getDirectSpellDamageSnapshot(player, ability, target, directCommand);

		assertThat(snapshot.getCritPct()).isEqualTo(11.97, PRECISION);
		assertThat(snapshot.getCritCoeff()).isEqualTo(2);
		assertThat(snapshot.getAmount()).isZero();
		assertThat(snapshot.getAmountPct()).isZero();
		assertThat(snapshot.getPower()).isEqualTo(139);
		assertThat(snapshot.getPowerPct()).isZero();
		assertThat(snapshot.getCoeff()).isEqualTo(105.71, PRECISION);
	}

	@Test
	void getDirectSpellDamageSnapshotIntToSpConversion() {
		player.resetEquipment();

		player.resetProfessions();
		player.addProfessionMaxLevel(TAILORING, SPELLFIRE_TAILORING);

		player.equip(getItem("Spellfire Robe"));
		player.equip(getItem("Spellfire Gloves"));
		player.equip(getItem("Spellfire Belt"));

		var baseStats = characterCalculationService.getBaseStatsSnapshot(player);

		assertThat(baseStats.getIntellect()).isEqualTo(176);

		var ability = player.getAbility(SHADOW_BOLT).orElseThrow();
		var directCommand = (DealDamageDirectly) ability.getDirectCommands().getFirst();
		var snapshot = characterCalculationService.getDirectSpellDamageSnapshot(player, ability, target, directCommand);

		assertThat(snapshot.getCritPct()).isEqualTo(15.66, PRECISION);
		assertThat(snapshot.getCritCoeff()).isEqualTo(2);
		assertThat(snapshot.getAmount()).isZero();
		assertThat(snapshot.getAmountPct()).isZero();
		assertThat(snapshot.getPower()).isEqualTo(151);
		assertThat(snapshot.getPowerPct()).isZero();
		assertThat(snapshot.getCoeff()).isEqualTo(105.71, PRECISION);
	}

	@Test
	void getPeriodicSpellDamageSnapshot() {
		player.resetEquipment();

		var ability = player.getAbility(CURSE_OF_AGONY).orElseThrow();
		var periodicCommand = (DealDamagePeriodically) ability.getApplyEffectCommands().getFirst().effect().getPeriodicComponent().commands().getFirst();
		var snapshot = characterCalculationService.getPeriodicSpellDamageSnapshot(player, ability, target, periodicCommand);

		assertThat(snapshot.getAmount()).isZero();
		assertThat(snapshot.getAmountPct()).isZero();
		assertThat(snapshot.getPower()).isEqualTo(139);
		assertThat(snapshot.getPowerPct()).isZero();
		assertThat(snapshot.getCoeff()).isEqualTo(120);
	}

	@Test
	void getStatSummary() {
		equipGearSet(player);

		var snapshot = characterCalculationService.getStatSummary(player);

		assertThat(snapshot.getStrength()).isEqualTo(56);
		assertThat(snapshot.getAgility()).isEqualTo(62);
		assertThat(snapshot.getStamina()).isEqualTo(646);
		assertThat(snapshot.getIntellect()).isEqualTo(521);
		assertThat(snapshot.getSpirit()).isEqualTo(161);
		assertThat(snapshot.getMaxHealth()).isEqualTo(10063);
		assertThat(snapshot.getMaxMana()).isEqualTo(10440);
		assertThat(snapshot.getSpellPower()).isEqualTo(1176);
		assertThat(snapshot.getSpellDamage()).isEqualTo(1373);
		assertThat(snapshot.getSpellDamageBySchool()).isEqualTo(Map.ofEntries(
				Map.entry(SpellSchool.FROST, 1507),
				Map.entry(SpellSchool.FIRE, 1453),
				Map.entry(SpellSchool.ARCANE, 1373),
				Map.entry(SpellSchool.SHADOW, 1507),
				Map.entry(SpellSchool.HOLY, 1373),
				Map.entry(SpellSchool.NATURE, 1373)
		));
		assertThat(snapshot.getSpellHitPctBonus()).isEqualTo(13.39, PRECISION);
		assertThat(snapshot.getSpellHitPct()).isEqualTo(96.39, PRECISION);
		assertThat(snapshot.getSpellCritPct()).isEqualTo(23.44, PRECISION);
		assertThat(snapshot.getSpellHastePct()).isEqualTo(31.96, PRECISION);
		assertThat(snapshot.getSpellHitRating()).isEqualTo(169);
		assertThat(snapshot.getSpellCritRating()).isEqualTo(270);
		assertThat(snapshot.getOutOfCombatHealthRegen()).isZero();
		assertThat(snapshot.getInCombatHealthRegen()).isZero();
		assertThat(snapshot.getUninterruptedManaRegen()).isEqualTo(172);
		assertThat(snapshot.getInterruptedManaRegen()).isZero();
	}

	PlayerCharacter player;
	Character target;

	@BeforeEach
	void setup() {
		player = getPlayer();
		target = player.getTarget();
	}
}