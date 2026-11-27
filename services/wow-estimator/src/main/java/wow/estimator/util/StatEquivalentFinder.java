package wow.estimator.util;

import wow.estimator.model.Player;
import wow.estimator.model.Rotation;
import wow.estimator.model.SpecialAbility;
import wow.estimator.service.CalculationService;

import java.util.function.DoubleUnaryOperator;

/**
 * User: POlszewski
 * Date: 2023-03-20
 */
public class StatEquivalentFinder {
	private final double targetDps;
	private final Player workingCopy;
	private final Rotation rotation;

	private final CalculationService calculationService;

	private StatEquivalentFinder(double targetDps, Player player, Rotation rotation, CalculationService calculationService) {
		this.targetDps = targetDps;
		this.workingCopy = player.copy();
		this.rotation = rotation;
		this.calculationService = calculationService;
	}

	public static StatEquivalentFinder forAdditionalSpecialAbility(
			SpecialAbility specialAbility,
			Player player,
			Rotation rotation,
			CalculationService calculationService
	) {
		var playerWithAbility = withAbility(player, specialAbility);
		var targetDps = calculationService.getRotationDps(playerWithAbility, rotation);

		return forTargetDps(targetDps, player, rotation, calculationService);
	}

	public static StatEquivalentFinder forReplacedSpecialAbility(
			SpecialAbility specialAbility,
			Player player,
			Rotation rotation,
			CalculationService calculationService
	) {
		var playerWithoutAbility = withoutAbility(player, specialAbility);
		var targetDps = calculationService.getRotationDps(player, rotation);

		return forTargetDps(targetDps, playerWithoutAbility, rotation, calculationService);
	}

	private static Player withAbility(Player player, SpecialAbility specialAbility) {
		var copy = player.copy();

		copy.getStatsView().addSpecialAbilityOverride(specialAbility);

		return copy;
	}

	private static Player withoutAbility(Player player, SpecialAbility specialAbility) {
		var copy = player.copy();

		copy.getStatsView().removeSpecialAbilityOverride(specialAbility);

		return copy;
	}

	public static StatEquivalentFinder forTargetDps(
			double targetDps,
			Player player,
			Rotation rotation,
			CalculationService calculationService
	) {
		return new StatEquivalentFinder(targetDps, player, rotation, calculationService);
	}

	public double getDpsStatEquivalent() {
		return findPointA(targetDps, this::getRotationDps);
	}

	private double findPointA(double fa, DoubleUnaryOperator f) {
		var a1 = findPointA(fa, 10, f);
		var a2 = findPointA(fa, a1, f);

		var errorA1 = Math.abs(fa - f.applyAsDouble(a1));
		var errorA2 = Math.abs(fa - f.applyAsDouble(a2));

		return errorA1 < errorA2 ? a1 : a2;
	}

	private double findPointA(double fa, double b, DoubleUnaryOperator f) {
		var f0 = f.applyAsDouble(0);
		var fb = f.applyAsDouble(b);

		return b * (fa - f0) / (fb - f0);
	}

	private double getRotationDps(double increase) {
		var statsView = workingCopy.getStatsView();

		statsView.increasePower(increase);
		var result = calculationService.getRotationDps(workingCopy, rotation);
		statsView.rollbackLastOverride();
		return result;
	}
}
