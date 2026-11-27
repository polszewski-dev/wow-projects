package wow.character.service.impl.calc;

import static java.lang.Math.max;

/**
 * User: POlszewski
 * Date: 2026-10-25
 */
public abstract class Calculations {
	static double addAndMultiplyByPct(double value, double modifier, double modifierPct) {
		return max(value + modifier, 0) * max(1 + modifierPct / 100, 0);
	}

	static double multiplyByRatio(double value, double ratioPct, double increasePct) {
		return value * max(ratioPct / 100.0, 0) * max(1 + increasePct / 100.0, 0);
	}
}
