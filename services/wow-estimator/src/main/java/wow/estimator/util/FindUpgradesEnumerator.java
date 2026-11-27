package wow.estimator.util;

import wow.character.model.equipment.GemFilter;
import wow.character.model.equipment.ItemFilter;
import wow.character.model.equipment.ItemLevelFilter;
import wow.commons.model.categorization.ItemRarity;
import wow.commons.model.categorization.ItemSlot;
import wow.commons.model.categorization.ItemSlotGroup;
import wow.commons.model.item.AbstractItem;
import wow.commons.model.item.Item;
import wow.estimator.model.Player;
import wow.estimator.service.CalculationService;
import wow.estimator.service.ItemService;

import java.util.List;
import java.util.Set;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.groupingBy;

/**
 * User: POlszewski
 * Date: 2022-11-13
 */
public class FindUpgradesEnumerator extends ItemVariantEnumerator {
	private final ItemFilter itemFilter;
	private final ItemLevelFilter itemLevelFilter;

	private static final int MAX_UNCOMMON_ITEMS = 12;

	public FindUpgradesEnumerator(
			Player referenceCharacter,
			ItemSlotGroup slotGroup,
			ItemFilter itemFilter,
			ItemLevelFilter itemLevelFilter,
			GemFilter gemFilter,
			Set<String> enchantNames,
			ItemService itemService,
			CalculationService calculationService
	) {
		super(referenceCharacter, slotGroup, gemFilter, enchantNames, itemService, calculationService);
		this.itemFilter = itemFilter;
		this.itemLevelFilter = itemLevelFilter;
	}

	@Override
	protected boolean isAcceptable(double changePct) {
		return changePct > 0;
	}

	@Override
	protected List<Item> getItemsToAnalyze(ItemSlot itemSlot) {
		var items = itemService.getItemsBySlot(referenceCharacter, itemSlot, itemFilter, itemLevelFilter);

		var byRarity = items.stream().collect(groupingBy(AbstractItem::getRarity));

		return byRarity.entrySet().stream()
				.map(entry -> restrictNumbers(entry.getKey(), entry.getValue()))
				.flatMap(List::stream)
				.toList();
	}

	private List<Item> restrictNumbers(ItemRarity rarity, List<Item> items) {
		if (rarity != ItemRarity.UNCOMMON) {
			return items;
		}

		return items.stream()
				.sorted(comparing(Item::getItemLevel).reversed())
				.limit(MAX_UNCOMMON_ITEMS)
				.toList();
	}
}
