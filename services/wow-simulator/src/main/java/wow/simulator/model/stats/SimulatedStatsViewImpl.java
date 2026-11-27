package wow.simulator.model.stats;

import wow.character.model.stats.impl.StatsViewImpl;
import wow.commons.model.effect.Effect;
import wow.simulator.model.effect.EffectInstance;
import wow.simulator.model.effect.impl.EffectInstanceImpl;
import wow.simulator.model.unit.impl.UnitImpl;

import java.util.Collection;

/**
 * User: POlszewski
 * Date: 2026-11-27
 */
public class SimulatedStatsViewImpl extends StatsViewImpl {
	private final UnitImpl unitOwner;

	public SimulatedStatsViewImpl(UnitImpl owner) {
		super(owner);
		this.unitOwner = owner;
		init();
	}

	public void effectStarted(EffectInstance effectInstance) {
		addEffect(effectInstance, effectInstance.getNumStacks(), true);
	}

	public void effectRemovedFromQueue(EffectInstanceImpl effectInstance) {
		removeEffect(effectInstance, effectInstance.getNumStacks(), true);
	}

	public void effectStacked(EffectInstance effectInstance, int deltaStacks) {
		addEffect(effectInstance, deltaStacks, false);
	}

	public void effectStacksIncreased(EffectInstance effectInstance) {
		addEffect(effectInstance, 1, false);
	}

	public void effectStacksDecreased(EffectInstance effectInstance) {
		removeEffect(effectInstance, 1, false);
	}

	@Override
	protected Collection<Effect> getPartyAuras() {
		return unitOwner.getParty().getAuras().getEffects();
	}
}
