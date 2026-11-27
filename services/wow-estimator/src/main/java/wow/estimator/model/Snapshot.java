package wow.estimator.model;

import lombok.Getter;
import lombok.Setter;
import wow.character.model.snapshot.*;
import wow.commons.model.spell.Ability;
import wow.commons.model.spell.ResourceType;
import wow.estimator.model.stats.EstimatedStatsView;

import static java.lang.Math.max;

/**
 * User: POlszewski
 * Date: 2023-11-09
 */
@Getter
@Setter
public class Snapshot {
	private final Player player;
	private final Ability ability;
	private final Unit target;

	private BaseStatsSnapshot base;
	private SpellCastSnapshot cast;
	private SpellCostSnapshot cost;
	private double hitPct;
	private DirectSpellComponentSnapshot direct;
	private PeriodicSpellComponentSnapshot periodic;
	private EffectDurationSnapshot effectDuration;

	public Snapshot(Player player, Ability ability) {
		this.player = player;
		this.ability = ability;
		this.target = player.getTarget();
	}

	public boolean isInstantCast() {
		return cast.isInstantCast();
	}

	public double getEffectiveCastTime() {
		if (ability.isChanneled()) {
			return max(effectDuration.getDurationSeconds(), cast.getGcd());
		}

		return max(cast.getCastTime(), cast.getGcd());
	}

	public double getEffectiveCooldown() {
		if (hasDotComponent()) {
			return max(getCooldown(), getDuration());
		}
		return getCooldown();
	}

	public double getDuration() {
		if (effectDuration == null) {
			return 0;
		}

		return effectDuration.getDurationSeconds();
	}

	public double getCooldown() {
		return cost.getCooldown();
	}

	public boolean hasDotComponent() {
		return periodic != null;
	}

	public double getTotalDamage() {
		double result = 0;

		if (direct != null) {
			result += getDirectDamage();
		}

		if (periodic != null) {
			result += getPeriodicDamage();
		}

		return result * (hitPct / 100);
	}

	private double getDirectDamage() {
		var addBonus = direct.getCommand().bonus() != null;
		var critDamage = direct.getDirectAmount(RngStrategy.AVERAGED, addBonus, true);
		var nonCritDamage = direct.getDirectAmount(RngStrategy.AVERAGED, addBonus, false);
		var critChance = direct.getCritPct() / 100;

		return critDamage * critChance + nonCritDamage * (1 - critChance);
	}

	private double getPeriodicDamage() {
		var result = 0.0;
		var tickCount = effectDuration.getNumTicks();

		for (int tickNo = 1; tickNo <= tickCount; ++tickNo) {
			result += periodic.getTickAmount(tickNo);
		}

		return result;
	}

	public int getManaCost() {
		return cost.getResourceType() == ResourceType.MANA ? cost.getCost() : 0;
	}

	public int getPower() {
		var directPower = direct != null ? direct.getPower() : 0;
		var dotPower = periodic != null ? periodic.getPower() : 0;

		return max(directPower, dotPower);
	}

	public double getCritPct() {
		return direct != null ? direct.getCritPct() : 0;
	}

	public double getHastePct() {
		return cast.getHastePct();
	}

	public double getCoeffDirect() {
		return direct != null ? direct.getCoeff() : 0;
	}

	public double getCoeffDoT() {
		return periodic != null ? periodic.getCoeff() : 0;
	}

	public double getCritCoeff() {
		return direct != null ? direct.getCritCoeff() : 0;
	}

	public EstimatedStatsView getStatsView() {
		return player.getStatsView();
	}
}
