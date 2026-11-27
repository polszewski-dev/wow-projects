package wow.estimator.util;

import wow.character.model.equipment.EquippableItem;
import wow.commons.model.categorization.ItemSlotGroup;
import wow.estimator.model.Player;
import wow.estimator.model.Rotation;
import wow.estimator.model.Upgrade;
import wow.estimator.service.CalculationService;

import java.util.List;

/**
 * User: POlszewski
 * Date: 2023-11-16
 */
public class CharacterUpgradeContext {
	private final Player referenceCharacter;
	private final Rotation rotation;
	private final ItemSlotGroup slotGroup;
	private final double referenceDps;
	private final Player workingCharacter;

	private final CalculationService calculationService;

	public CharacterUpgradeContext(Player referenceCharacter, ItemSlotGroup slotGroup, CalculationService calculationService) {
		this.calculationService = calculationService;
		this.referenceCharacter = referenceCharacter;
		this.rotation = referenceCharacter.getRotation();
		this.slotGroup = slotGroup;
		this.referenceDps = calculationService.getRotationDps(referenceCharacter, rotation);
		this.workingCharacter = referenceCharacter.copy();
	}

	public double getChangePct(EquippableItem[] itemOption) {
		workingCharacter.equip(slotGroup, itemOption);

		var dps = calculationService.getRotationDps(workingCharacter, rotation);
		return 100 * (dps / referenceDps - 1);
	}

	public Upgrade getUpgrade(EquippableItem[] itemOption, double changePct) {
		return new Upgrade(
				slotGroup,
				List.of(itemOption),
				changePct,
				referenceCharacter
		);
	}
}
