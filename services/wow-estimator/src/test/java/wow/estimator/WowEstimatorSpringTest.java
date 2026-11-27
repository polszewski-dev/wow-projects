package wow.estimator;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import wow.character.model.equipment.EquippableItem;
import wow.character.service.CharacterService;
import wow.commons.model.character.CharacterClassId;
import wow.commons.model.character.CreatureType;
import wow.commons.model.character.RaceId;
import wow.commons.model.effect.Effect;
import wow.commons.model.effect.EffectId;
import wow.commons.model.item.Enchant;
import wow.commons.model.item.Gem;
import wow.commons.model.item.GemId;
import wow.commons.model.pve.PhaseId;
import wow.commons.model.spell.ActivatedAbility;
import wow.commons.repository.item.EnchantRepository;
import wow.commons.repository.item.GemRepository;
import wow.commons.repository.item.ItemRepository;
import wow.commons.repository.spell.SpellRepository;
import wow.estimator.model.Player;
import wow.estimator.model.impl.NonPlayerImpl;
import wow.estimator.model.impl.PlayerImpl;

import static wow.commons.model.character.CharacterClassId.WARLOCK;
import static wow.commons.model.character.CreatureType.UNDEAD;
import static wow.commons.model.pve.PhaseId.TBC_P5;

/**
 * User: POlszewski
 * Date: 2022-12-19
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = WowEstimatorSpringTestConfig.class)
@TestPropertySource({
		"classpath:wow-commons.properties",
		"classpath:wow-character.properties",
		"classpath:wow-estimator.properties",
		"classpath:application.properties"
})
public abstract class WowEstimatorSpringTest {
	@Autowired
	protected ItemRepository itemRepository;

	@Autowired
	protected EnchantRepository enchantRepository;

	@Autowired
	protected GemRepository gemRepository;

	@Autowired
	protected SpellRepository spellRepository;

	@Autowired
	protected CharacterService characterService;

	protected void equipGearSet(Player character) {
		characterService.equipGearSet(character, "Wowhead TBC P5 BiS");
	}

	protected EquippableItem getItem(String name) {
		return new EquippableItem(itemRepository.getItem(name, PHASE).orElseThrow());
	}

	protected Gem getGem(String name) {
		if (name.equals("Runed Crimson Spinel")) {
			return gemRepository.getGem(GemId.of(32196), PHASE).orElseThrow();
		}
		return gemRepository.getGem(name, PHASE).orElseThrow();
	}


	protected Enchant getEnchant(String name) {
		return enchantRepository.getEnchant(name, PHASE).orElseThrow();
	}

	protected Player getPlayer() {
		return getPlayer(CHARACTER_CLASS, RACE);
	}

	protected Player getPlayer(CharacterClassId characterClass, RaceId race) {
		return getPlayer(characterClass, race, LEVEL, PHASE);
	}

	protected Player getPlayer(CharacterClassId characterClass, RaceId race, int level, PhaseId phase) {
		var character = getNakedPlayer("Player", characterClass, race, level, phase);
		var target = getTarget(level, phase);

		character.setTarget(target);

		characterService.applyDefaultCharacterTemplate(character);
		return character;
	}

	protected PlayerImpl getNakedPlayer(String name, CharacterClassId characterClass, RaceId race, int level, PhaseId phase) {
		return characterService.createPlayerCharacter(
				name,
				characterClass,
				race,
				level,
				phase,
				PlayerImpl::new
		);
	}

	protected NonPlayerImpl getTarget(int level, PhaseId phase) {
		return characterService.createNonPlayerCharacter(
				"Target",
				ENEMY_TYPE,
				level + LVL_DIFF,
				phase,
				NonPlayerImpl::new
		);
	}

	protected Effect getEffect(int effectId) {
		return spellRepository.getEffect(EffectId.of(effectId), TBC_P5).orElseThrow();
	}

	protected ActivatedAbility getActivatedAbility(String name) {
		return (ActivatedAbility) spellRepository.getAbility(name, 0, TBC_P5).orElseThrow();
	}

	protected static final CharacterClassId CHARACTER_CLASS = WARLOCK;
	protected static final RaceId RACE = RaceId.UNDEAD;
	protected static final PhaseId PHASE = TBC_P5;
	protected static final int LEVEL = 70;
	protected static final CreatureType ENEMY_TYPE = UNDEAD;
	protected static final int LVL_DIFF = 3;
}
