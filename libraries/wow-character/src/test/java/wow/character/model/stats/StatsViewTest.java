package wow.character.model.stats;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wow.character.WowCharacterSpringTest;
import wow.character.model.character.PlayerCharacter;
import wow.character.model.equipment.EquippableItem;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.item.Enchant;
import wow.commons.model.item.Gem;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static wow.character.constant.AttributeConditions.*;
import static wow.commons.model.attribute.AttributeId.*;
import static wow.commons.model.categorization.ItemSlot.HEAD;
import static wow.commons.model.categorization.ItemSlot.SHOULDER;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
class StatsViewTest extends WowCharacterSpringTest {
	@Test
	void single_item_no_enchant_no_gems() {
		player.equip(shoulder);

		var actual = statsView.attributeList();
		var expected = List.of(
				Attribute.of(RESISTANCE, 10, SHADOW),
				Attribute.of(ARMOR, 183),
				Attribute.of(STAMINA, 45),
				Attribute.of(INTELLECT, 22),
				Attribute.of(HIT_RATING, 21, SPELL),
				Attribute.of(CRIT_RATING, 13, SPELL),
				Attribute.of(POWER, 46, SPELL)
		);

		assertThat(actual).hasSameElementsAs(expected);
	}

	@Test
	void single_item_with_enchant_no_gems() {
		shoulder.enchant(shoulderEnchant);

		player.equip(shoulder);

		var actual = statsView.attributeList();
		var expected = List.of(
				Attribute.of(RESISTANCE, 10, SHADOW),
				Attribute.of(ARMOR, 183),
				Attribute.of(STAMINA, 45),
				Attribute.of(INTELLECT, 22),
				Attribute.of(HIT_RATING, 21, SPELL),
				Attribute.of(CRIT_RATING, 13 + 15, SPELL),
				Attribute.of(POWER, 46, SPELL),
				Attribute.of(POWER, 12, SPELL_DAMAGE)
		);

		assertThat(actual).hasSameElementsAs(expected);
	}

	@Test
	void single_item_with_enchant_and_gems() {
		shoulder.enchant(shoulderEnchant);
		shoulder.gem(violetGem, orangeGem);

		player.equip(shoulder);

		var actual = statsView.attributeList();
		var expected = List.of(
				Attribute.of(RESISTANCE, 10, SHADOW),
				Attribute.of(ARMOR, 183),
				Attribute.of(STAMINA, 45 + 7),
				Attribute.of(INTELLECT, 22),
				Attribute.of(HIT_RATING, 21, SPELL),
				Attribute.of(CRIT_RATING, 13 + 15, SPELL),
				Attribute.of(HASTE_RATING, 5, SPELL),
				Attribute.of(POWER, 46 + 4, SPELL),
				Attribute.of(POWER, 12 + 6 + 6, SPELL_DAMAGE)
		);

		assertThat(actual).hasSameElementsAs(expected);
	}

	@Test
	void two_item_with_enchant_and_gems_including_meta() {
		head.enchant(headEnchant);
		head.gem(metaGem, violetGem);

		shoulder.enchant(shoulderEnchant);
		shoulder.gem(violetGem, orangeGem);

		player.equip(head);
		player.equip(shoulder);

		var actual = statsView.attributeList();
		var expected = List.of(
				Attribute.of(RESISTANCE, 10, SHADOW),
				Attribute.of(ARMOR, 222 + 183),
				Attribute.of(STAMINA, 51 + 7 + 45 + 7),
				Attribute.of(INTELLECT, 42 + 22),
				Attribute.of(HIT_RATING, 14 + 21, SPELL),
				Attribute.of(CRIT_RATING, 38 + 12 + 13 + 15, SPELL),
				Attribute.of(HASTE_RATING, 30 + 5, SPELL),
				Attribute.of(POWER, 75 + 22 + 5 + 46 + 4, SPELL),
				Attribute.of(POWER, 12 + 6 + 6 + 6, SPELL_DAMAGE),
				Attribute.of(CRIT_EFFECT_PCT, 3, SPELL_DAMAGE)
		);

		assertThat(actual).hasSameElementsAs(expected);
	}

	@Test
	void two_item_equipped_and_then_unequipped() {
		head.enchant(headEnchant);
		head.gem(metaGem, violetGem);

		shoulder.enchant(shoulderEnchant);
		shoulder.gem(violetGem, orangeGem);

		player.equip(head);
		player.equip(shoulder);

		player.equip(null, HEAD);
		player.equip(null, SHOULDER);

		var actual = statsView.attributeList();
		var expected = List.of(
				Attribute.of(RESISTANCE, 10, SHADOW)
		);

		assertThat(actual).hasSameElementsAs(expected);
	}

	PlayerCharacter player;
	StatsView statsView;

	EquippableItem head;
	EquippableItem shoulder;

	Enchant headEnchant;
	Enchant shoulderEnchant;

	Gem metaGem;
	Gem redGem;
	Gem orangeGem;
	Gem yellowGem;
	Gem greenGem;
	Gem blueGem;
	Gem violetGem;

	@BeforeEach
	void setUp() {
		player = getPlayer();
		statsView = player.getStatsView();

		player.getTalents().reset();
		player.getBuffs().reset();
		player.getConsumables().reset();
		player.resetEquipment();

		head = getItem("Dark Conjuror's Collar");
		shoulder = getItem("Mantle of the Malefic");

		headEnchant = getEnchant("Glyph of Power");
		shoulderEnchant = getEnchant("Greater Inscription of the Orb");

		metaGem = getGem("Chaotic Skyfire Diamond");
		redGem = getGem("Runed Crimson Spinel");
		orangeGem = getGem("Reckless Pyrestone");
		yellowGem = getGem("Quick Lionseye");
		greenGem = getGem("Forceful Seaspray Emerald");
		blueGem = getGem("Solid Empyrean Sapphire");
		violetGem  = getGem("Glowing Shadowsong Amethyst");
	}
}