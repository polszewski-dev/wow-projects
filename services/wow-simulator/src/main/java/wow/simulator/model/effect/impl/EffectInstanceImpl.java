package wow.simulator.model.effect.impl;

import lombok.Getter;
import wow.commons.model.AnyDuration;
import wow.commons.model.attribute.Attribute;
import wow.commons.model.character.FormType;
import wow.commons.model.config.Description;
import wow.commons.model.config.TimeRestriction;
import wow.commons.model.effect.*;
import wow.commons.model.effect.component.*;
import wow.commons.model.spell.*;
import wow.commons.model.talent.TalentTree;
import wow.simulator.model.action.Action;
import wow.simulator.model.action.ActionStatus;
import wow.simulator.model.context.Context;
import wow.simulator.model.context.EffectUpdateContext;
import wow.simulator.model.effect.EffectInstance;
import wow.simulator.model.effect.EffectInstanceId;
import wow.simulator.model.time.AnyTime;
import wow.simulator.model.unit.Unit;
import wow.simulator.model.unit.impl.UnitImpl;
import wow.simulator.simulation.SimulationContext;
import wow.simulator.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * User: POlszewski
 * Date: 2023-11-03
 */
public abstract class EffectInstanceImpl extends Action implements EffectInstance {
	private static final IdGenerator<EffectInstanceId> ID_GENERATOR = new IdGenerator<>(EffectInstanceId::new);

	protected final EffectInstanceId instanceId = ID_GENERATOR.newId();

	protected final Unit owner;
	protected final Unit target;

	protected Effect effect;
	protected final AnyDuration duration;

	protected int numStacks;
	protected int numCharges;
	protected int numCounters;

	private final EffectSource effectSource;
	private final Spell sourceSpell;

	protected final EffectUpdateContext effectUpdateContext;

	protected AnyTime endTime;

	@Getter
	private boolean removed;
	private boolean deferEvents;
	private List<Runnable> deferredEvents = List.of();

	private Runnable onEffectFinished;

	protected EffectInstanceImpl(
			Unit owner,
			Unit target,
			Effect effect,
			AnyDuration duration,
			int numStacks,
			int numCharges,
			int numCounters,
			EffectSource effectSource,
			Spell sourceSpell,
			Context parentContext
	) {
		super(owner.getClock());
		this.owner = owner;
		this.target = target;
		this.effect = effect;
		this.duration = duration;
		this.numStacks = numStacks;
		this.numCharges = numCharges;
		this.numCounters = numCounters;
		this.effectSource = effectSource;
		this.sourceSpell = sourceSpell;
		this.effectUpdateContext = new EffectUpdateContext(this, parentContext);

		if (numStacks > effect.getMaxStacks()) {
			throw new IllegalArgumentException();
		}
	}

	@Override
	protected final void setUp() {
		resetEndTime();
		doSetUp();
		checkIfStacksAreMaxed(effectUpdateContext.getParentContext());
	}

	protected abstract void doSetUp();

	@Override
	protected void onStarted() {
		effectListChanged();

		if (target != null) {
			target.effectStarted(this);
		}

		getGameLog().effectApplied(this);
		fireDeferredEvents();
	}

	@Override
	protected void onFinished() {
		this.removed = true;

		getGameLog().effectExpired(this);

		if (onEffectFinished != null) {
			onEffectFinished.run();
		}

		effectListChanged();
		fireEffectEnded();
	}

	@Override
	protected void onInterrupted() {
		this.removed = true;
		getScheduler().rescheduleInterruptedActionToPresent(this, endTime);
		getGameLog().effectRemoved(this);
		effectListChanged();
		fireEffectEnded();
	}

	@Override
	public void onRemovedFromQueue() {
		super.onRemovedFromQueue();
		if (target != null) {
			target.effectRemovedFromQueue(this);
			((UnitImpl) target).detach(this);
		}
		effectListChanged();
	}

	private void fireEffectEnded() {
		owner.getEventBus().effectEnded(this, effectUpdateContext);
	}

	@Override
	public boolean matches(AbilityId abilityId, Unit owner) {
		return getSourceSpell() instanceof Ability a && a.getAbilityId().equals(abilityId) && this.owner == owner;
	}

	@Override
	public boolean matches(AbilityId abilityId) {
		return getSourceSpell() instanceof Ability a && a.getAbilityId().equals(abilityId);
	}

	@Override
	public boolean matches(TalentTree tree) {
		return getSourceSpell() instanceof ClassAbility a && a.getTalentTree() == tree;
	}

	@Override
	public boolean matches(String effectName) {
		return getName().equals(effectName);
	}

	@Override
	public boolean matches(String effectName, Unit owner) {
		return getName().equals(effectName) && this.owner == owner;
	}

	@Override
	public boolean matches(Pattern effectNamePattern) {
		return effectNamePattern.matcher(getName()).find();
	}

	@Override
	public boolean matches(Pattern effectNamePattern, Unit owner) {
		return matches(effectNamePattern) && this.owner == owner;
	}

	@Override
	public EffectInstanceId getInstanceId() {
		return instanceId;
	}

	@Override
	public Unit getOwner() {
		return owner;
	}

	@Override
	public Unit getTarget() {
		return target;
	}

	@Override
	public void removeSelf() {
		target.removeEffect(this);
	}

	public void stack(EffectInstance newEffect) {
		if (removed || getMaxStacks() == 1) {
			throw new IllegalStateException();
		}

		this.deferEvents = true;

		var parentContext = ((EffectInstanceImpl) newEffect).effectUpdateContext.getParentContext();

		var numStacksBefore = numStacks;

		resetDuration();
		addStacks(newEffect.getNumStacks(), parentContext);
		addCounters(newEffect.getNumCounters(), parentContext);

		var deltaStacks = numStacks - numStacksBefore;

		if (target != null && deltaStacks != 0) {
			target.effectStacked(this, deltaStacks);
		}

		getGameLog().effectStacked(this);
		fireDeferredEvents();
	}

	@Override
	public void addStack(Context parentContext) {
		if (removed) {
			return;
		}

		var numStacksBefore = numStacks;

		resetDuration();
		addStacks(1, parentContext);

		var deltaStacks = numStacks - numStacksBefore;

		if (target != null && deltaStacks != 0) {
			target.effectStacksIncreased(this);
		}

		getGameLog().effectStacksIncreased(this);
	}

	protected abstract void resetDuration();

	protected void resetEndTime() {
		endTime = now().add(duration);
	}

	private void addStacks(int stacksToAdd, Context parentContext) {
		numStacks = Math.min(numStacks + stacksToAdd, getMaxStacks());

		effectListChanged();

		checkIfStacksAreMaxed(parentContext);
	}

	@Override
	public void addCounters(int countersToAdd, Context parentContext) {
		numCounters = Math.min(numCounters + countersToAdd, getMaxCounters());

		checkIfCountersAreMaxed(parentContext);
	}

	private void checkIfStacksAreMaxed(Context parentContext) {
		if (effect.getMaxStacks() > 1 && numStacks == effect.getMaxStacks()) {
			fireStacksMaxed(parentContext);
		}
	}

	private void checkIfCountersAreMaxed(Context parentContext) {
		if (effect.getMaxCounters() > 1 && numCounters == effect.getMaxCounters()) {
			fireCountersMaxed(parentContext);
		}
	}

	private void fireStacksMaxed(Context parentContext) {
		eventAction(() -> fireStacksMaxedImmediately(parentContext));
	}

	private void fireCountersMaxed(Context parentContext) {
		eventAction(() -> fireCountersMaxedImmediately(parentContext));
	}

	private void eventAction(Runnable event) {
		if (getStatus() == ActionStatus.CREATED || deferEvents) {
			addDeferredEvent(event);
		} else if (getStatus() == ActionStatus.IN_PROGRESS) {
			event.run();
		}
	}

	private void fireStacksMaxedImmediately(Context parentContext) {
		owner.getEventBus().effectStacksMaxed(this, parentContext);
	}

	private void fireCountersMaxedImmediately(Context parentContext) {
		owner.getEventBus().effectCountersMaxed(this, parentContext);
	}

	private void addDeferredEvent(Runnable event) {
		if (deferredEvents.isEmpty()) {
			deferredEvents = new ArrayList<>();
		}
		deferredEvents.add(event);
	}

	private void fireDeferredEvents() {
		for (var deferredEvent : deferredEvents) {
			deferredEvent.run();
		}
		deferredEvents = List.of();
		this.deferEvents = false;
	}

	@Override
	public void removeStack() {
		if (--numStacks <= 0) {
			removeSelf();
		} else {
			effectListChanged();

			if (target != null) {
				target.effectStacksDecreased(this);
			}

			getGameLog().effectStacksDecreased(this);
		}
	}

	@Override
	public void addCharge() {
		++numCharges;
		getGameLog().effectChargesIncreased(this);
	}

	@Override
	public void removeCharge() {
		if (--numCharges <= 0) {
			removeSelf();
		} else {
			getGameLog().effectChargesDecreased(this);
		}
	}

	@Override
	public void setOnEffectFinished(Runnable onEffectFinished) {
		this.onEffectFinished = onEffectFinished;
	}

	@Override
	public Spell getSourceSpell() {
		return sourceSpell;
	}

	@Override
	public SimulationContext getSimulationContext() {
		return owner.getSimulationContext();
	}

	@Override
	public AnyDuration getRemainingDuration() {
		return getRemainingDurationUntil(endTime);
	}

	@Override
	public AnyDuration getDuration() {
		return duration;
	}

	@Override
	public int getNumStacks() {
		return numStacks;
	}

	@Override
	public int getNumCharges() {
		return numCharges;
	}

	@Override
	public int getNumCounters() {
		return numCounters;
	}

	// effect interface

	@Override
	public EffectId getId() {
		return effect.getId();
	}

	@Override
	public EffectCategory getCategory() {
		return effect.getCategory();
	}

	@Override
	public EffectSource getSource() {
		return effectSource;
	}

	@Override
	public List<AbilityId> getAugmentedAbilities() {
		return effect.getAugmentedAbilities();
	}

	@Override
	public int getMaxStacks() {
		return effect.getMaxStacks();
	}

	@Override
	public int getMaxCounters() {
		return effect.getMaxCounters();
	}

	@Override
	public EffectScope getScope() {
		return effect.getScope();
	}

	@Override
	public EffectExclusionGroup getExclusionGroup() {
		return effect.getExclusionGroup();
	}

	@Override
	public FormType getFormType() {
		return effect.getFormType();
	}

	@Override
	public boolean isAura() {
		return effect.isAura();
	}

	@Override
	public PeriodicComponent getPeriodicComponent() {
		return effect.getPeriodicComponent();
	}

	@Override
	public ModifierComponent getModifierComponent() {
		return effect.getModifierComponent();
	}

	@Override
	public List<Attribute> getModifierAttributeList() {
		return effect.getModifierAttributeList();
	}

	@Override
	public AbsorptionComponent getAbsorptionComponent() {
		return effect.getAbsorptionComponent();
	}

	@Override
	public List<SpellSchool> getPreventedSchools() {
		return effect.getPreventedSchools();
	}

	@Override
	public List<StatConversion> getStatConversions() {
		return effect.getStatConversions();
	}

	@Override
	public List<Event> getEvents() {
		return effect.getEvents();
	}

	@Override
	public Description getDescription() {
		return effect.getDescription();
	}

	@Override
	public TimeRestriction getTimeRestriction() {
		return effect.getTimeRestriction();
	}

	@Override
	public String toString() {
		return effect.toString();
	}

	@Override
	public EffectInstance augment(EffectAugmentations augmentations) {
		this.effect = effect.augment(augmentations);
		effectListChanged();
		return this;
	}

	@Override
	public void increaseEffect(double effectIncreasePct) {
		effectUpdateContext.increaseEffect(effectIncreasePct);
	}

	private void effectListChanged() {
		if (target != null) {
			target.onEffectListChanged(this);
		}
	}

	@Override
	public boolean hasResourceModifier() {
		if (getModifierAttributeList().isEmpty()) {
			return false;
		}

		return getModifierAttributeList().stream().anyMatch(x -> x.id().isResourceModifier());
	}
}
