package wow.character.model.character;

import wow.character.model.equipment.Equipment;
import wow.character.model.equipment.EquippableItem;
import wow.character.model.stats.CasterStatsView;
import wow.character.model.stats.StatsView;
import wow.character.model.stats.TargetStatsView;
import wow.character.model.talent.Talents;
import wow.commons.model.Percent;
import wow.commons.model.attribute.PowerType;
import wow.commons.model.buff.Buff;
import wow.commons.model.categorization.ItemSlot;
import wow.commons.model.categorization.ItemSlotGroup;
import wow.commons.model.categorization.PveRole;
import wow.commons.model.character.*;
import wow.commons.model.config.CharacterInfo;
import wow.commons.model.effect.Effect;
import wow.commons.model.effect.RacialEffect;
import wow.commons.model.item.*;
import wow.commons.model.pve.GameVersion;
import wow.commons.model.pve.GameVersionId;
import wow.commons.model.pve.Phase;
import wow.commons.model.pve.PhaseId;
import wow.commons.model.spell.*;
import wow.commons.model.talent.Talent;
import wow.commons.model.talent.TalentTree;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2022-10-31
 */
public interface Character extends CharacterInfo {
	String getName();

	Phase getPhase();

	default PhaseId getPhaseId() {
		return getPhase().getPhaseId();
	}

	default GameVersion getGameVersion() {
		return getPhase().getGameVersion();
	}

	default GameVersionId getGameVersionId() {
		return getPhase().getGameVersionId();
	}

	CharacterClass getCharacterClass();

	@Override
	default CharacterClassId getCharacterClassId() {
		return getCharacterClass().getCharacterClassId();
	}

	CreatureType getCreatureType();

	// race

	Race getRace();

	@Override
	default RaceId getRaceId() {
		var race = getRace();

		return race != null ? race.getRaceId() : null;
	}

	default List<RacialEffect> getRacials() {
		var race = getRace();

		return race != null ? race.getRacials(this) : List.of();
	}

	// target

	Character getTarget();

	void setTarget(Character target);

	// focus

	Character getFocus();

	void setFocus(Character focus);

	// stats

	BaseStatInfo getBaseStatInfo();

	CombatRatingInfo getCombatRatingInfo();

	default double getBaseStatValue(ResourceType resourceType) {
		return switch (resourceType) {
			case HEALTH -> getBaseStatInfo().getBaseHealth();
			case MANA -> getBaseStatInfo().getBaseMana();
			default -> throw new IllegalArgumentException("Unhandled resource: " + resourceType);
		};
	}

	// build

	Talents getTalents();

	@Override
	default boolean hasTalent(String name) {
		return getTalents().has(name);
	}

	default String getTalentLink() {
		return getTalents().getTalentLink();
	}

	void setRole(PveRole role);

	String getScript();

	void setScript(String script);

	void resetBuild();

	void invalidateCaches();

	// spellbook

	Spellbook getSpellbook();

	Optional<Ability> getAbility(AbilityId abilityId);

	default Optional<Ability> getAbility(AbilityId abilityId, int rank) {
		return getSpellbook().getAbility(abilityId, rank);
	}

	default Optional<Ability> getAbility(String abilityName) {
		return getSpellbook().getAbility(abilityName);
	}

	default Optional<Ability> getAbility(String abilityName, int rank) {
		return getSpellbook().getAbility(abilityName, rank);
	}

	// equipment

	Equipment getEquipment();

	default void equip(EquippableItem item, ItemSlot slot) {
		getEquipment().equip(item, slot);
	}

	default void equip(EquippableItem item) {
		getEquipment().equip(item);
	}

	default void unequip(ItemSlot slot) {
		getEquipment().unequip(slot);
	}

	default void equip(ItemSlotGroup slotGroup, EquippableItem[] itemOption) {
		getEquipment().equip(slotGroup, itemOption);
	}

	default void unequip(ItemSlotGroup slotGroup) {
		getEquipment().unequip(slotGroup);
	}

	default void setEquipment(Equipment equipment) {
		getEquipment().setEquipment(equipment);
	}

	default void setTalents(Talents talents) {
		getTalents().setIds(talents.getIds(), Function.identity());
	}

	default EquippableItem getEquippedItem(ItemSlot slot) {
		return getEquipment().get(slot);
	}

	default boolean canEquip(ItemSlot itemSlot, Item item) {
		return getCharacterClass().canEquip(itemSlot, item.getItemType(), item.getItemSubType());
	}

	default void resetEquipment() {
		getEquipment().reset();
	}

	default String getEquippedItemName(ItemSlot slot) {
		var item = getEquipment().get(slot);
		return item != null ? item.getName() : null;
	}

	// consumables

	Consumables getConsumables();

	// buffs

	Buffs getBuffs();

	default void resetBuffs() {
		getBuffs().reset();
	}

	// pet

	PetCharacter getActivePet();

	void setActivePet(PetCharacter pet);

	default PetType getActivePetType() {
		return getActivePet() != null ? getActivePet().getPetType() : null;
	}

	@Override
	default PetType getPetType() {
		return null;
	}

	default boolean isPet() {
		return getPetType() != null;
	}

	Character getMaster();

	//

	static int getLevelDifference(Character caster, Character target) {
		return target.getLevel() - caster.getLevel();
	}

	Percent getHealthPct();

	void setHealthPct(Percent healthPct);

	default MovementType getMovementType() {
		return MovementType.RUNNING;
	}

	default FormType getForm() {
		return FormType.CASTER_FORM;
	}

	default boolean hasEffect(String effectName) {
		return false;
	}

	default int getNumberOfEffects(TalentTree tree) {
		return 0;
	}

	default boolean isFriendlyWith(Character target) {
		return this.getSide().isFriendlyWith(target.getSide());
	}

	default boolean isHostileWith(Character target) {
		return !isFriendlyWith(target);
	}

	default void dismissPet() {
		setActivePet(null);
	}

	StatsView getStatsView();

	void itemStatsAdded(Item item);

	void itemStatsRemoved(Item item);

	void itemSetBonusAdded(ItemSetBonus setBonus);

	void itemSetBonusRemoved(ItemSetBonus setBonus);

	void enchantStatsAdded(Enchant enchant);

	void enchantStatsRemoved(Enchant enchant);

	void gemStatsAdded(Gem gem);

	void gemStatsRemoved(Gem gem);

	void socketBonusAdded(Effect socketBonus);

	void socketBonusRemoved(Effect socketBonus);

	void talentEnabled(Talent talent);

	void talentDisabled(Talent talent);

	void buffEnabled(Buff buff);

	void buffDisabled(Buff buff);

	void consumableEnabled(Consumable consumable);

	void consumableDisabled(Consumable consumable);

	default CasterStatsView forSpell(Spell spell, Character target) {
		return getStatsView().forSpell(spell, target);
	}

	default CasterStatsView forAnySpell() {
		return getStatsView().forAnySpell();
	}

	default CasterStatsView forAnySpellResolution(PowerType powerType, SpellSchool spellSchool) {
		return getStatsView().forAnySpellResolution(powerType, spellSchool);
	}

	default CasterStatsView forDirectSpellResolution(Spell spell, Character target, PowerType powerType, ChangeHealthDirectly command) {
		return getStatsView().forDirectSpellResolution(spell, target, powerType, command);
	}

	default CasterStatsView forPeriodicSpellResolution(Spell spell, Character target, PowerType powerType, PeriodicCommand command) {
		return getStatsView().forPeriodicSpellResolution(spell, target, powerType, command);
	}

	default CasterStatsView forSpellEffectDuration(Spell spell, Character target, ApplyEffect command) {
		return getStatsView().forSpellEffectDuration(spell, target, command);
	}

	default CasterStatsView forSpellSummonDuration(Spell spell, Character target) {
		return getStatsView().forSpellSummonDuration(spell, target);
	}

	default CasterStatsView forSpellStats(Spell spell, Character target) {
		return getStatsView().forSpellStats(spell, target);
	}

	default TargetStatsView forSpellTarget(Spell spell, PowerType powerType) {
		return getStatsView().forSpellTarget(spell, powerType);
	}

	default TargetStatsView forSpellTarget(Spell spell, PowerType powerType, DirectCommand command) {
		return getStatsView().forSpellTarget(spell, powerType, command);
	}

	default TargetStatsView forSpellTarget(Spell spell, PowerType powerType, PeriodicCommand command) {
		return getStatsView().forSpellTarget(spell, powerType, command);
	}

	default TargetStatsView forSpellEffectTarget(Spell spell, ApplyEffect command) {
		return getStatsView().forSpellEffectTarget(spell, command);
	}
}
