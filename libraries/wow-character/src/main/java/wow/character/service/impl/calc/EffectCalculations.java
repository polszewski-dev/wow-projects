package wow.character.service.impl.calc;

import wow.character.model.character.Character;
import wow.character.model.snapshot.EffectDurationSnapshot;
import wow.character.model.stats.CasterStatsView;
import wow.character.model.stats.TargetStatsView;
import wow.commons.model.Duration;
import wow.commons.model.spell.Ability;
import wow.commons.model.spell.Spell;

import static wow.character.service.impl.calc.CastCalculations.getActualCastTime;
import static wow.character.service.impl.calc.CastCalculations.getHastePct;
import static wow.commons.model.spell.SpellTargetType.GROUND;
import static wow.commons.model.spell.component.ComponentCommand.ApplyEffect;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public class EffectCalculations extends Calculations {
	private static TargetStatsView getTargetStats(Spell spell, Character target, ApplyEffect command) {
		if (spell instanceof Ability ability && (ability.isChanneled() || command.target().hasType(GROUND))) {
			return null;
		}

		return target.forSpellEffectTarget(spell, command);
	}

	public static EffectDurationSnapshot getEffectDurationSnapshot(Character caster, Spell spell, Character target, ApplyEffect command) {
		var durationStats       = caster.forSpellEffectDuration(spell, target, command);
		var receivedEffectStats = getTargetStats(spell, target, command);

		if (spell instanceof Ability ability && ability.isChanneled()) {
			return getChanneledEffectDurationSnapshot(caster, command, durationStats, receivedEffectStats);
		}

		var tickInterval = command.effect().getTickInterval();

		if (tickInterval != null) {
			return getPeriodicEffectDurationSnapshot(command, durationStats, receivedEffectStats);
		} else {
			return getNonPeriodicEffectDurationSnapshot(command, durationStats, receivedEffectStats);
		}
	}

	private static EffectDurationSnapshot getChanneledEffectDurationSnapshot(Character caster, ApplyEffect command, CasterStatsView durationStats, TargetStatsView receivedEffectStats) {
		var effect = command.effect();

		var baseDuration           = (Duration) command.duration();
		var baseTickIntervalMillis = effect.getTickInterval().millis();
		var duration               = getEffectDuration(baseDuration, durationStats, receivedEffectStats);
		var durationMillis         = duration.millis();
		var numTicks               = durationMillis / baseTickIntervalMillis;
		var numTicksNotRounded     = (double) durationMillis / baseTickIntervalMillis;

		var hastePct               = getHastePct(caster, durationStats);
		var tickIntervalMillis     = (long) getActualCastTime(baseTickIntervalMillis, hastePct);
		var channelTimeMillis      = (long) (tickIntervalMillis * numTicksNotRounded);

		var durationSnapshot = new EffectDurationSnapshot();

		durationSnapshot.setNumTicks((int) numTicks);
		durationSnapshot.setTickInterval(Duration.millis(tickIntervalMillis));
		durationSnapshot.setDuration(Duration.millis(channelTimeMillis));

		return durationSnapshot;
	}

	private static EffectDurationSnapshot getPeriodicEffectDurationSnapshot(ApplyEffect command, CasterStatsView durationStats, TargetStatsView receivedEffectStats) {
		var effect       = command.effect();
		var baseDuration = (Duration) command.duration();
		var tickInterval = effect.getTickInterval();
		var duration     = getEffectDuration(baseDuration, durationStats, receivedEffectStats);
		var numTicks     = duration.millis() / tickInterval.millis();

		var durationSnapshot = new EffectDurationSnapshot();

		durationSnapshot.setNumTicks((int) numTicks);
		durationSnapshot.setTickInterval(tickInterval);
		durationSnapshot.setDuration(duration);

		return durationSnapshot;
	}

	private static EffectDurationSnapshot getNonPeriodicEffectDurationSnapshot(ApplyEffect command, CasterStatsView durationStats, TargetStatsView receivedEffectStats) {
		var baseDuration = command.duration();
		var duration     = baseDuration.isInfinite()
				? baseDuration
				: getEffectDuration((Duration) baseDuration, durationStats, receivedEffectStats);

		var durationSnapshot = new EffectDurationSnapshot();

		durationSnapshot.setNumTicks(0);
		durationSnapshot.setTickInterval(Duration.ZERO);
		durationSnapshot.setDuration(duration);

		return durationSnapshot;
	}

	private static Duration getEffectDuration(Duration baseDuration, CasterStatsView durationStats, TargetStatsView receivedEffectStats) {
		var baseDurationSeconds = baseDuration.getSeconds();
		var duration            = durationStats.getDuration();
		var durationPct         = durationStats.getDurationPct();

		if (receivedEffectStats != null) {
			duration    += receivedEffectStats.getReceivedEffectDuration();
			durationPct += receivedEffectStats.getReceivedEffectDurationPct();
		}

		var result = addAndMultiplyByPct(baseDurationSeconds, duration, durationPct);

		return Duration.seconds(result);
	}
}
