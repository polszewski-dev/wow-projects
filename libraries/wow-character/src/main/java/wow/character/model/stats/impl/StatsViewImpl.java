package wow.character.model.stats.impl;

import wow.character.model.character.BaseStatInfo;
import wow.character.model.character.Character;
import wow.character.model.stats.CasterStatsView;
import wow.character.model.stats.DerivedStatsView;
import wow.character.model.stats.StatsView;
import wow.character.model.stats.TargetStatsView;
import wow.commons.model.attribute.*;
import wow.commons.model.buff.Buff;
import wow.commons.model.effect.Effect;
import wow.commons.model.effect.EffectAugmentations;
import wow.commons.model.effect.component.Event;
import wow.commons.model.effect.component.StatConversion;
import wow.commons.model.effect.component.StatConversionType;
import wow.commons.model.item.*;
import wow.commons.model.spell.Ability;
import wow.commons.model.spell.Spell;
import wow.commons.model.spell.SpellSchool;
import wow.commons.model.talent.Talent;
import wow.commons.model.talent.TalentTree;

import java.util.*;
import java.util.function.ToDoubleFunction;

import static wow.commons.model.attribute.AttributeId.*;
import static wow.commons.model.attribute.AttributeTarget.*;
import static wow.commons.model.effect.component.StatConversionType.*;
import static wow.commons.model.spell.component.ComponentCommand.*;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
public class StatsViewImpl implements StatsView, AttributeScalingParams {
	private final Character owner;
	private final Map<L1Key, Map<L2Key, MutableAttribute>> accumulatedAttributes = new LinkedHashMap<>();
	private final Map<StatConversionType, List<StatConversion>> statConversionsByType = new EnumMap<>(StatConversionType.class);
	private final Set<Effect> augmentations = new HashSet<>();
	private final Set<Effect> auras = new HashSet<>();
	private final Set<Effect> eventEffects = new HashSet<>();
	private final boolean aurasAsSeparateEffects;

	public StatsViewImpl(Character owner, boolean aurasAsSeparateEffects) {
		this.owner = owner;
		this.aurasAsSeparateEffects = aurasAsSeparateEffects;

		for (var l1key : L1Keys.ALL_L1KEYS) {
			accumulatedAttributes.put(l1key, new LinkedHashMap<>());
		}
	}

	public StatsViewImpl(Character owner) {
		this(owner, true);
	}

	public StatsViewImpl init() {
		addEffects(owner.getRacials());
		return this;
	}

	@Override
	public double getStrength() {
		return accumulatedValue(STRENGTH);
	}

	@Override
	public double getStrengthPct() {
		return accumulatedValue(STRENGTH_PCT);
	}

	@Override
	public double getAgility() {
		return accumulatedValue(AGILITY);
	}

	@Override
	public double getAgilityPct() {
		return accumulatedValue(AGILITY_PCT);
	}

	@Override
	public double getStamina() {
		var result = accumulatedValue(STAMINA);

		if (owner.isPet()) {
			result += getConvertedStat(MASTER_STAMINA_TO_STAMINA, owner.getMaster(), StatsView::getTotalStamina);
		}

		return result;
	}

	@Override
	public double getStaminaPct() {
		return accumulatedValue(STAMINA_PCT);
	}

	@Override
	public double getIntellect() {
		var result = accumulatedValue(INTELLECT);

		if (owner.isPet()) {
			result += getConvertedStat(MASTER_INTELLECT_TO_INTELLECT, owner.getMaster(), StatsView::getTotalIntellect);
		}

		return result;
	}

	@Override
	public double getIntellectPct() {
		return accumulatedValue(INTELLECT_PCT);
	}

	@Override
	public double getSpirit() {
		return accumulatedValue(SPIRIT);
	}

	@Override
	public double getSpiritPct() {
		return accumulatedValue(SPIRIT_PCT);
	}

	@Override
	public double getBaseStats() {
		return accumulatedValue(BASE_STATS);
	}

	@Override
	public double getBaseStatsPct() {
		return accumulatedValue(BASE_STATS_PCT);
	}

	@Override
	public double getStats() {
		return accumulatedValue(STATS);
	}

	@Override
	public double getStatsPct() {
		return accumulatedValue(STATS_PCT);
	}

	@Override
	public double getTotalStrength() {
		return getPrimaryStat(BaseStatInfo::getBaseStrength, getStrength(), getStrengthPct());
	}

	@Override
	public double getTotalAgility() {
		return getPrimaryStat(BaseStatInfo::getBaseAgility, getAgility(), getAgilityPct());
	}

	@Override
	public double getTotalStamina() {
		return getPrimaryStat(BaseStatInfo::getBaseStamina, getStamina(), getStaminaPct());
	}

	@Override
	public double getTotalIntellect() {
		return getPrimaryStat(BaseStatInfo::getBaseIntellect, getIntellect(), getIntellectPct());
	}

	@Override
	public double getTotalSpirit() {
		return getPrimaryStat(BaseStatInfo::getBaseSpirit, getSpirit(), getSpiritPct());
	}

	private double getPrimaryStat(ToDoubleFunction<BaseStatInfo> base, double bonus, double bonusPct) {
		var baseValue = base.applyAsDouble(owner.getBaseStatInfo());

		return getPrimaryStat(baseValue + getBaseStats(), getBaseStatsPct(), bonus + getStats(), bonusPct + getStatsPct());
	}

	private static double getPrimaryStat(double base, double basePct, double bonus, double bonusPct) {
		return (base * (1 + basePct / 100) + bonus) * (1 + bonusPct / 100);
	}

	@Override
	public double getMaxHealth() {
		return accumulatedValue(MAX_HEALTH);
	}

	@Override
	public double getMaxHealthPct() {
		return accumulatedValue(MAX_HEALTH_PCT);
	}

	@Override
	public double getMaxMana() {
		return accumulatedValue(MAX_MANA);
	}

	@Override
	public double getMaxManaPct() {
		return accumulatedValue(MAX_MANA_PCT);
	}

	@Override
	public double getHp5() {
		return accumulatedValue(HP5);
	}

	@Override
	public double getMp5() {
		var result = accumulatedValue(MP5);

		result += getConvertedStat(OWNER_INTELLECT_TO_MP5, owner, StatsView::getTotalIntellect);

		return result;
	}

	@Override
	public double getHealingTakenPct() {
		return accumulatedValue(HEALING_TAKEN_PCT);
	}

	@Override
	public double getHealthRegenPct() {
		return accumulatedValue(HEALTH_REGEN_PCT);
	}

	@Override
	public double getManaRegenPct() {
		return accumulatedValue(MANA_REGEN_PCT);
	}

	@Override
	public double getInCombatHealthRegenPct() {
		return accumulatedValue(IN_COMBAT_HEALTH_REGEN_PCT);
	}

	@Override
	public double getInCombatManaRegenPct() {
		return accumulatedValue(IN_COMBAT_MANA_REGEN_PCT);
	}

	@Override
	public Collection<Effect> getEventEffects() {
		return eventEffects;
	}

	@Override
	public CasterStatsView forSpell(Spell spell, Character target) {
		return CasterStatsViewImpl.forSpell(owner, spell, target);
	}

	@Override
	public CasterStatsView forAnySpell() {
		return CasterStatsViewImpl.forAnySpell(owner);
	}

	@Override
	public CasterStatsView forAnySpellResolution(PowerType powerType, SpellSchool spellSchool) {
		return CasterStatsViewImpl.forAnySpellResolution(owner, powerType, spellSchool);
	}

	@Override
	public CasterStatsView forDirectSpellResolution(Spell spell, Character target, PowerType powerType, ChangeHealthDirectly command) {
		return CasterStatsViewImpl.forDirectSpellResolution(owner, spell, target, powerType, command);
	}

	@Override
	public CasterStatsView forPeriodicSpellResolution(Spell spell, Character target, PowerType powerType, PeriodicCommand command) {
		return CasterStatsViewImpl.forPeriodicSpellResolution(owner, spell, target, powerType, command);
	}

	@Override
	public CasterStatsView forSpellEffectDuration(Spell spell, Character target, ApplyEffect command) {
		return CasterStatsViewImpl.forSpellEffectDuration(owner, spell, target, command);
	}

	@Override
	public CasterStatsView forSpellSummonDuration(Spell spell, Character target) {
		return CasterStatsViewImpl.forSpellSummonDuration(owner, spell, target);
	}

	@Override
	public CasterStatsView forSpellStats(Spell spell, Character target) {
		return CasterStatsViewImpl.forSpellStats(owner, spell, target);
	}

	@Override
	public TargetStatsView forSpellTarget(Spell spell, PowerType powerType) {
		return TargetStatsViewImpl.forSpellTarget(owner, spell, powerType);
	}

	@Override
	public TargetStatsView forSpellTarget(Spell spell, PowerType powerType, DirectCommand command) {
		return TargetStatsViewImpl.forSpellTarget(owner, spell, powerType, command);
	}

	@Override
	public TargetStatsView forSpellTarget(Spell spell, PowerType powerType, PeriodicCommand command) {
		return TargetStatsViewImpl.forSpellTarget(owner, spell, powerType, command);
	}

	@Override
	public TargetStatsView forSpellEffectTarget(Spell spell, ApplyEffect command) {
		return TargetStatsViewImpl.forSpellEffectTarget(owner, spell, command);
	}

	@Override
	public List<Attribute> attributeList() {
		return accumulatedAttributes
				.values().stream()
				.map(Map::values)
				.flatMap(Collection::stream)
				.filter(MutableAttribute::isNonZero)
				.map(MutableAttribute::toAttribute)
				.toList();
	}

	private double accumulatedValue(AttributeId attributeId) {
		var result = accumulatedValue(OWNER, attributeId);

		if (owner.isPet()) {
			result += forMaster().accumulatedValue(PET, attributeId);
		}

		return result;
	}

	private double accumulatedValue(AttributeTarget attributeTarget, AttributeId attributeId) {
		var l1Key = new L1Key(attributeId, attributeTarget);
		var l2Map = accumulatedAttributes.getOrDefault(l1Key, Map.of());

		var result = 0.0;

		for (var attribute : l2Map.values()) {
			result += attribute.getScaledValue(this);
		}

		if (attributeTarget == OWNER) {
			result += accumulatedAuraValue(attributeId);
		}

		return result;
	}

	double accumulatedValue(AttributeTarget attributeTarget, AttributeId attributeId, DerivedStatsView derivedStatsView) {
		var l1Key = new L1Key(attributeId, attributeTarget);
		var l2Map = accumulatedAttributes.getOrDefault(l1Key, Map.of());

		var result = 0.0;

		for (var attribute : l2Map.values()) {
			if (conditionIsTrue(attribute, derivedStatsView)) {
				result += attribute.getScaledValue(derivedStatsView);
			}
		}

		if (attributeTarget == OWNER) {
			result += accumulatedAuraValue(attributeId, derivedStatsView);
		}

		return result;
	}

	protected double accumulatedAuraValue(AttributeId attributeId) {
		var result = 0.0;

		for (var effect : getPartyAuras()) {
			for (var attribute : effect.getModifierAttributeList()) {
				if (attribute.id() == attributeId) {
					result += attribute.getScaledValue(this);
				}
			}
		}

		return result;
	}

	protected double accumulatedAuraValue(AttributeId attributeId, DerivedStatsView derivedStatsView) {
		var result = 0.0;

		for (var effect : getPartyAuras()) {
			for (var attribute : effect.getModifierAttributeList()) {
				if (attribute.id() == attributeId && conditionIsTrue(attribute, derivedStatsView)) {
					result += attribute.getScaledValue(this);
				}
			}
		}

		return result;
	}

	private boolean conditionIsTrue(Attribute attribute, DerivedStatsView checker) {
		return checker.checkCondition(attribute.condition());
	}

	protected Collection<Effect> getPartyAuras() {
		return getAuras();
	}

	private StatsViewImpl forMaster() {
		return (StatsViewImpl) owner.getMaster().getStatsView();
	}

	private boolean conditionIsTrue(MutableAttribute attribute, DerivedStatsView statsView) {
		return statsView.checkCondition(attribute.condition());
	}

	private double getConvertedStat(StatConversionType type, Character fromCharacter, ToDoubleFunction<StatsView> fromSupplier) {
		var statConversions = getStatConversions(type);

		if (statConversions.isEmpty()) {
			return 0;
		}

		var valueFrom = fromSupplier.applyAsDouble(fromCharacter.getStatsView());
		var result = 0.0;

		for (var statConversion : statConversions) {
			result += getConvertedValue(statConversion, valueFrom);
		}

		return result;
	}

	static double getConvertedValue(StatConversion statConversion, double valueFrom) {
		var ratio = statConversion.ratioPct().value() / 100;

		return valueFrom * ratio;
	}

	List<StatConversion> getStatConversions(StatConversionType type) {
		return statConversionsByType.getOrDefault(type, List.of());
	}

	@Override
	public EffectAugmentations getEffectAugmentations(Spell spell, Character target) {
		if (!(spell instanceof Ability ability)) {
			return EffectAugmentations.EMPTY;
		}

		var extraModifiers = new ArrayList<Attribute>();
		var extraStatConversions = new ArrayList<StatConversion>();
		var extraEvents = new ArrayList<Event>();

		for (var effect : augmentations) {
			if (effect.augments(ability.getAbilityId())) {
				var modifierAttributeList = effect.getModifierAttributeList();

				extraModifiers.addAll(modifierAttributeList);
				extraStatConversions.addAll(effect.getStatConversions());
				extraEvents.addAll(effect.getEvents());
			}
		}

		var casterStats = owner.forSpellStats(ability, target);

		return new EffectAugmentations(
				casterStats.getEffectPct(),
				extraModifiers,
				extraStatConversions,
				extraEvents
		);
	}

	@Override
	public Collection<Effect> getAuras() {
		return auras;
	}

	public void itemStatsAdded(Item item) {
		addEffects(item.getEffects());
	}

	public void itemStatsRemoved(Item item) {
		removeEffects(item.getEffects());
	}

	public void itemSetBonusAdded(ItemSetBonus setBonus) {
		addEffect(setBonus.bonusEffect());
	}

	public void itemSetBonusRemoved(ItemSetBonus setBonus) {
		removeEffect(setBonus.bonusEffect());
	}

	public void enchantStatsAdded(Enchant enchant) {
		addEffect(enchant.getEffect());
	}

	public void enchantStatsRemoved(Enchant enchant) {
		removeEffect(enchant.getEffect());
	}

	public void gemStatsAdded(Gem gem) {
		addEffects(gem.getEffects());
	}

	public void gemStatsRemoved(Gem gem) {
		removeEffects(gem.getEffects());
	}

	public void socketBonusAdded(Effect socketBonus) {
		addEffect(socketBonus);
	}

	public void socketBonusRemoved(Effect socketBonus) {
		removeEffect(socketBonus);
	}

	public void talentEnabled(Talent talent) {
		addEffect(talent.getEffect());
	}

	public void talentDisabled(Talent talent) {
		removeEffect(talent.getEffect());
	}

	public void buffEnabled(Buff buff) {
		addEffect(buff.getEffect());
	}

	public void buffDisabled(Buff buff) {
		removeEffect(buff.getEffect());
	}

	public void consumableEnabled(Consumable consumable) {
		// void
	}

	public void consumableDisabled(Consumable consumable) {
		// void
	}

	private void addEffect(Effect effect) {
		addEffect(effect, 1, true);
	}

	private void removeEffect(Effect effect) {
		removeEffect(effect, 1, true);
	}

	private void addEffects(List<? extends Effect> effects) {
		for (var effect : effects) {
			addEffect(effect);
		}
	}

	private void removeEffects(List<Effect> effects) {
		for (var effect : effects) {
			removeEffect(effect);
		}
	}

	protected void addEffect(Effect effect, int numStacks, boolean effectAdded) {
		if (effect.hasAugmentedAbilities()) {
			addAugmentation(effect);
			return;
		}

		if (effect.isAura() && aurasAsSeparateEffects) {
			addAura(effect);
			return;
		}

		for (var attribute : effect.getModifierAttributeList()) {
			add(attribute, numStacks);
		}

		if (effectAdded) {
			addStatConversions(effect);
			addEvents(effect);
		}
	}

	protected void removeEffect(Effect effect, int numStacks, boolean effectRemoved) {
		if (effect.hasAugmentedAbilities()) {
			removeAugmentation(effect);
			return;
		}

		if (effect.isAura() && aurasAsSeparateEffects) {
			removeAura(effect);
			return;
		}

		for (var attribute : effect.getModifierAttributeList()) {
			remove(attribute, numStacks);
		}

		if (effectRemoved) {
			removeStatConversions(effect);
			removeEvents(effect);
		}
	}

	protected void add(Attribute attribute, double scale) {
		getMutableAttribute(attribute).increaseBy(scale * attribute.value());
	}

	private void remove(Attribute attribute, double scale) {
		getMutableAttribute(attribute).decreaseBy(scale * attribute.value());
	}

	private void addStatConversions(Effect effect) {
		for (var statConversion : effect.getStatConversions()) {
			add(statConversion);
		}
	}

	private void removeStatConversions(Effect effect) {
		for (var statConversion : effect.getStatConversions()) {
			remove(statConversion);
		}
	}

	private void add(StatConversion statConversion) {
		statConversionsByType
				.computeIfAbsent(statConversion.type(), x -> new ArrayList<>())
				.add(statConversion);
	}

	private void remove(StatConversion statConversion) {
		statConversionsByType
				.get(statConversion.type())
				.remove(statConversion);
	}

	private void addEvents(Effect effect) {
		if (effect.hasEvents()) {
			eventEffects.add(effect);
		}
	}

	private void removeEvents(Effect effect) {
		eventEffects.remove(effect);
	}

	private void addAugmentation(Effect effect) {
		augmentations.add(effect);
	}

	private void removeAugmentation(Effect effect) {
		augmentations.remove(effect);
	}

	private void addAura(Effect effect) {
		if (effect.getMaxStacks() != 1) {
			throw new IllegalArgumentException("No stacks for auras");
		}

		auras.add(effect);
	}

	private void removeAura(Effect effect) {
		auras.remove(effect);
	}

	private MutableAttribute getMutableAttribute(Attribute attribute) {
		var l1Key = new L1Key(attribute);
		var l2Key = new L2Key(attribute);

		return accumulatedAttributes
				.computeIfAbsent(l1Key, x -> new LinkedHashMap<>())
				.computeIfAbsent(l2Key, x -> newMutableAttribute(attribute));
	}

	private MutableAttribute newMutableAttribute(Attribute attribute) {
		var target = attribute.target();

		if (!aurasAsSeparateEffects && target == PARTY) {
			target = OWNER;
		}

		return MutableAttribute.usingParamsOf(target, attribute);
	}

	@Override
	public int getLevel() {
		return owner.getLevel();
	}

	@Override
	public int getNumberOfEffectsOnTarget(TalentTree tree) {
		return 0;
	}
}
