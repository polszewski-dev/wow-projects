package wow.estimator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import wow.character.model.equipment.GemFilter;
import wow.character.model.equipment.ItemFilter;
import wow.character.model.equipment.ItemLevelFilter;
import wow.commons.model.categorization.ItemSlot;
import wow.commons.model.categorization.ItemSlotGroup;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static wow.commons.model.categorization.ItemSlot.*;

/**
 * User: POlszewski
 * Date: 2022-11-19
 */
class UpgradeServiceTest extends ServiceTest {
	@Autowired
	UpgradeService underTest;

	@ParameterizedTest
	@CsvSource({
			"HEAD, 		79",
			"NECK, 		69",
			"SHOULDER, 	74",
			"BACK, 		51",
			"CHEST, 	91",
			"WRIST, 	72",
			"HANDS, 	71",
			"WAIST, 	66",
			"LEGS, 		81",
			"FEET, 		68",
			"RANGED, 	38",
	})
	void findUpgradesChestNoEquippedItems(ItemSlot itemSlot, int expectedResultSize) {
		player.getEquipment().reset();

		var slotGroup = ItemSlotGroup.getGroup(itemSlot).orElseThrow();
		var upgrades = underTest.findUpgrades(player, slotGroup, ITEM_FILTER, ITEM_LEVEL_FILTER, GEM_FILTER, ENCHANT_NAMES, MAX_UPGRADES);

		assertThat(upgrades).hasSize(expectedResultSize);
	}

	@ParameterizedTest
	@CsvSource({
			"HEAD, 		79",
			"NECK, 		69",
			"SHOULDER, 	74",
			"BACK, 		48",
			"CHEST, 	91",
			"WRIST, 	72",
			"HANDS, 	71",
			"WAIST, 	66",
			"LEGS, 		81",
			"FEET, 		68",
			"RANGED, 	36",
	})
	void findUpgradesChest(ItemSlot itemSlot, int expectedResultSize) {
		player.equip(null, itemSlot);

		var slotGroup = ItemSlotGroup.getGroup(itemSlot).orElseThrow();
		var upgrades = underTest.findUpgrades(player, slotGroup, ITEM_FILTER, ITEM_LEVEL_FILTER, GEM_FILTER, ENCHANT_NAMES, MAX_UPGRADES);

		assertThat(upgrades).hasSize(expectedResultSize);
	}

	@Test
	void findUpgradesRings() {
		player.equip(null, FINGER_1);
		player.equip(null, FINGER_2);

		var upgrades = underTest.findUpgrades(player, ItemSlotGroup.FINGERS, ITEM_FILTER, ITEM_LEVEL_FILTER, GEM_FILTER, ENCHANT_NAMES, MAX_UPGRADES);

		assertThat(upgrades).hasSize(4975);
	}

	@Test
	void findUpgradesTrinkets() {
		player.equip(null, TRINKET_1);
		player.equip(null, TRINKET_2);

		var upgrades = underTest.findUpgrades(player, ItemSlotGroup.TRINKETS, ITEM_FILTER, ITEM_LEVEL_FILTER, GEM_FILTER, ENCHANT_NAMES, MAX_UPGRADES);

		assertThat(upgrades).hasSize(700);
	}

	@Test
	void findUpgradesWeapons() {
		player.equip(null, MAIN_HAND);
		player.equip(null, OFF_HAND);

		var upgrades = underTest.findUpgrades(player, ItemSlotGroup.WEAPONS, ITEM_FILTER, ITEM_LEVEL_FILTER, GEM_FILTER, ENCHANT_NAMES, MAX_UPGRADES);

		assertThat(upgrades).hasSize(3177);
	}

	@Test
	void getBestItemVariant() {
		var item = underTest.getBestItemVariant(player, getItem("Sunfire Robe").getItem(), CHEST, GEM_FILTER, ENCHANT_NAMES);

		assertThat(item.getEnchant().getName()).isEqualTo("Enchant Chest - Exceptional Stats");

		assertThat(item.getSockets().getGem(0).getName()).isEqualTo("Runed Crimson Spinel");
		assertThat(item.getSockets().getGem(1).getName()).isEqualTo("Runed Crimson Spinel");
		assertThat(item.getSockets().getGem(2).getName()).isEqualTo("Runed Crimson Spinel");
	}

	@BeforeEach
	@Override
	void setup() {
		super.setup();

		equipGearSet(player);
	}

	private static final Set<String> ENCHANT_NAMES = Set.of(
			"Glyph of Power",
			"Greater Inscription of the Orb",
			"Greater Inscription of Discipline",
			"Enchant Cloak - Subtlety",
			"Enchant Chest - Exceptional Stats",
			"Enchant Bracer - Spellpower",
			"Enchant Gloves - Major Spellpower",
			"Enchant Gloves - Spell Strike",
			"Runic Spellthread",
			"Enchant Boots - Boar's Speed",
			"Enchant Weapon - Major Spellpower",
			"Enchant Weapon - Soulfrost",
			"Enchant Weapon - Sunfire",
			"Enchant Ring - Spellpower"
	);

	private static final int MAX_UPGRADES = Integer.MAX_VALUE;

	private static final ItemFilter ITEM_FILTER = ItemFilter.everything();
	private static final ItemLevelFilter ITEM_LEVEL_FILTER = ItemLevelFilter.of(90, 70, 60);
	private static final GemFilter GEM_FILTER = GemFilter.empty();
}