package wow.estimator.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import wow.character.model.stats.CasterStatsView;
import wow.estimator.WowEstimatorSpringTest;
import wow.estimator.model.stats.EstimatedStatsView;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static wow.commons.model.attribute.AttributeId.STAMINA;
import static wow.commons.model.attribute.PowerType.SPELL_DAMAGE;
import static wow.commons.model.spell.component.ComponentCommand.DealDamageDirectly;
import static wow.test.commons.AbilityNames.*;

/**
 * User: POlszewski
 * Date: 2023-11-13
 */
class EffectListTest extends WowEstimatorSpringTest {
	@Test
	void adding_10_stacks_of_aura_of_the_crusader() {
		var effect = getEffect(DARKMOON_CARD_CRUSADE_EFFECT_ID);
		var powerBefore = casterStatsView.getPower();

		statsView.addEffectOverride(effect);

		var powerAfter = casterStatsView.getPower();

		assertThat(powerAfter - powerBefore).isEqualTo(80);
	}

	@Test
	void removing_10_stacks_of_aura_of_the_crusader() {
		var effect = getEffect(DARKMOON_CARD_CRUSADE_EFFECT_ID);
		var powerBefore = casterStatsView.getPower();

		statsView.addEffectOverride(effect);
		statsView.removeEffectOverride(effect);

		var powerAfter = casterStatsView.getPower();

		assertThat(powerAfter - powerBefore).isZero();
	}

	@Test
	void removeEffectNotOnTheListModifierOnly() {
		var staminaBefore = statsView.getStamina();

		statsView.addAttributeOverride(STAMINA, 123);

		var staminaAfter = statsView.getStamina();

		assertThat(staminaAfter - staminaBefore).isEqualTo(123);
	}

	@Test
	void adding_activated_ability() {
		var hexShrunkenHead = getActivatedAbility(HEX_SHRUNKEN_HEAD);
		var skullOfGuldan = getActivatedAbility(THE_SKULL_OF_GULDAN);
		var shiftingNaaruSilver = getActivatedAbility(SHIFTING_NAARU_SLIVER);

		statsView.addActivatedAbilityOverride(hexShrunkenHead);

		assertThat(statsView.getActivatedAbilities()).hasSameElementsAs(List.of(
				skullOfGuldan,
				hexShrunkenHead,
				shiftingNaaruSilver
		));
	}

	@Test
	void removing_activated_ability() {
		var skullOfGuldan = getActivatedAbility(THE_SKULL_OF_GULDAN);
		var shiftingNaaruSilver = getActivatedAbility(SHIFTING_NAARU_SLIVER);

		statsView.removeActivatedAbilityOverride(skullOfGuldan);

		assertThat(statsView.getActivatedAbilities()).isEqualTo(List.of(
				shiftingNaaruSilver
		));
	}

	@Test
	void adding_aura() {
		var effect = getEffect(THICK_FELSTEEL_NECKLACE_EFFECT_ID);

		var staminaBefore = statsView.getStamina();

		statsView.addEffectOverride(effect);

		var staminaAfter = statsView.getStamina();

		assertThat(staminaAfter - staminaBefore).isEqualTo(20);
	}

	Player player;
	EstimatedStatsView statsView;
	CasterStatsView casterStatsView;

	@BeforeEach
	void setup() {
		player = getPlayer();
		statsView = player.getStatsView();

		var ability = player.getAbility(SHADOW_BOLT).orElseThrow();
		var directCommand = (DealDamageDirectly) ability.getDirectCommands().getFirst();
		var target = player.getTarget();

		casterStatsView = statsView.forDirectSpellResolution(ability, target, SPELL_DAMAGE, directCommand);

		equipGearSet(player);
	}

	private static final int DARKMOON_CARD_CRUSADE_EFFECT_ID = 39441;
	private static final int THICK_FELSTEEL_NECKLACE_EFFECT_ID = 124106;
}