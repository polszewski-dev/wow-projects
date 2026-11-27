package wow.estimator.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import wow.commons.model.spell.Ability;
import wow.estimator.model.Rotation;
import wow.estimator.model.Snapshot;

import java.util.function.Function;

/**
 * User: POlszewski
 * Date: 2023-04-07
 */
@RequiredArgsConstructor
@Getter
public class RotationDpsCalculator {
	private final Rotation rotation;
	private final Function<Ability, Snapshot> snapshotFunction;

	private double totalDamage = 0;
	private double timeLeft = FIGHT_DURATION;

	private Snapshot fillerSnapshot;
	private double fillerDamage;
	private double fillerEffectiveCastTime;
	private double fillerDps;

	private static final double FIGHT_DURATION = 300;

	public void calculate() {
		setFiller();
		for (var ability : rotation.getCooldowns()) {
			addSpell(ability);
		}
		addFillerDamage();
	}

	public double getDps() {
		return totalDamage / FIGHT_DURATION;
	}

	private void setFiller() {
		fillerSnapshot = getSnapshot(rotation.getFiller());
		fillerDamage = fillerSnapshot.getTotalDamage();
		fillerEffectiveCastTime = fillerSnapshot.getEffectiveCastTime();
		fillerDps = fillerDamage / fillerEffectiveCastTime;
	}

	private void addSpell(Ability ability) {
		var snapshot = getSnapshot(ability);
		var damage = snapshot.getTotalDamage();
		var effectiveCastTime = snapshot.getEffectiveCastTime();
		var dps = damage / effectiveCastTime;

		if (dps <= fillerDps) {
			return;
		}

		var effectiveCooldown = snapshot.getEffectiveCooldown();
		var numCasts = FIGHT_DURATION / effectiveCooldown;

		totalDamage += numCasts * damage;
		timeLeft -= numCasts * effectiveCastTime;

		if (timeLeft < 0) {
			throw new IllegalArgumentException();
		}

		onRotationSpell(ability, numCasts, damage);
	}

	private void addFillerDamage() {
		var numCasts = timeLeft / fillerEffectiveCastTime;

		totalDamage += numCasts * fillerDamage;

		onRotationSpell(rotation.getFiller(), numCasts, fillerDamage);
	}

	private Snapshot getSnapshot(Ability ability) {
		return snapshotFunction.apply(ability);
	}

	protected void onRotationSpell(Ability ability, double numCasts, double damage) {
		// to be overriden
	}
}
