package net.finmath.tree.assetderivativevaluation.products;

import java.util.function.DoubleUnaryOperator;

import it.univr.fima.barrieroptionsformulas.BarrierOptions.BarrierType;
import net.finmath.modelling.products.CallOrPut;
import net.finmath.stochastic.RandomVariable;
import net.finmath.tree.TreeModel;
import net.finmath.montecarlo.RandomVariableFromDoubleArray;

/** 
 * This class represents a discrete barrier option priced on a recombining tree.
 * It supports both IN and OUT options (Up/Down).
 * OUT options are evaluated via standard backward induction.
 * IN options are evaluated using the In-Out Parity: IN = European-OUT.
 */

public class BarrierOption extends AbstractNonPathDependentProduct{
	
	 /** The strike price X of the underlying call or put payoff. */
	private final double strike;
	
	/** The barrier level H. */
	private final double barrier;
	
	/**
     * The rebate paid when the barrier is hit (for OUT options)
     * or not hit (for IN options) before expiration.
     */
	private final double rebate;
	
	/** Specifies whether the underlying payoff is a call or a put. */
	private final CallOrPut callOrPut;
	
	/** Specifies the type of barrier: DOWN_IN, DOWN_OUT, UP_IN or UP_OUT. */
	private final BarrierType barrierType; 
	
	
	/**
     * Constructs a barrier option with the given parameters.
     *
     * @param maturity The maturity T of the contract.
     * @param strike The strike price X of the underlying call or put payoff.
     * @param barrier The barrier level H.
     * @param rebate The rebate paid if the barrier condition is triggered.
     * @param callOrPut Whether the payoff is a call or a put.
     * @param barrierType The type of barrier (DOWN_IN, DOWN_OUT, UP_IN, UP_OUT).
     */
	public BarrierOption (final double maturity, final double strike, final double barrier, final double rebate, final CallOrPut callOrPut, final BarrierType barrierType) {
		super(maturity);
		this.strike = strike;
		this.barrier = barrier;
		this.rebate = rebate;
		this.callOrPut = callOrPut;
		this.barrierType = barrierType;
	}
	
	
	/**
     * Returns the payoff function of the option, ignoring the barrier.
     * For a call: f(S) = max(S - X, 0).
     * For a put:  f(S) = max(X - S, 0).
     *
     * @return The payoff function.
     */
	public DoubleUnaryOperator getPayOffFunction () {
		if (callOrPut == CallOrPut.CALL) {
			return s-> Math.max(s-strike, 0.0);
		} else {
			return s -> Math.max(strike-s, 0.0);
		}
	}
	
	
	/**
     * Returns true if the barrier has been hit at the given spot value.
     * For DOWN barriers, the barrier is hit when the spot is at or below H.
     * For UP barriers, the barrier is hit when the spot is at or above H.
     *
     * @param spotValue The current spot price S.
     * @return True if the barrier condition is triggered, false otherwise.
     */
	private boolean isBarrierHit (double spotValue) {
		if (barrierType == BarrierType.DOWN_OUT || barrierType == BarrierType.DOWN_IN) {
			return spotValue <= barrier;
		} else {
			return spotValue >= barrier;
		}	
	}
	
	
	/**
     * Returns true if this is an IN barrier option (DOWN_IN or UP_IN).
     *
     * @return True if this is an IN option, false if it is an OUT option.
     */
	private boolean isInOption () {
		return barrierType == BarrierType.DOWN_IN || barrierType == BarrierType.UP_IN;
		}
	
	
	 /**
     * Returns true if this option has a DOWN barrier (DOWN_IN or DOWN_OUT).
     *
     * @return True if the barrier is a DOWN barrier, false if it is an UP barrier.
     */
	private boolean isDownBarrier () {
		return barrierType == BarrierType.DOWN_IN || barrierType == BarrierType.DOWN_OUT;
	}

	
	/**
     * Computes the array of option values via backward induction.
     * IN options are priced using the in-out parity relation.
     * OUT options are priced directly via backward induction with barrier monitoring.
     *
     * @param evaluationTime The time at which the valuation starts (usually 0.0).
     * @param model The recombining tree model to use.
     * @return An array of RandomVariable with option values from evaluationTime to maturity.
     */
	public RandomVariable [] getValues (final double evaluationTime, final TreeModel model) {
		
		validate (evaluationTime, model);
		
		if (isInOption()) {
			return getValuesViaInOutParity(evaluationTime, model);
		}
		return getValuesForOutOption (evaluationTime, model);
	}
	
	
	/**
	 * Computes the value of an IN option using the In-Out Parity.
	 * The corresponding OUT option is priced first, then subtracted from the European price node by node.
	 * When a non-zero rebate is present, the parity relation becomes:
	 * IN = (European + Rebate) - OUT
	 * 
	 * @param evaluationTime The time at which the valuation starts.
     * @param model The recombining tree model to use.
     * @return An array of RandomVariable with IN option values from evaluationTime to maturity.
     */
	private RandomVariable [] getValuesViaInOutParity (final double evaluationTime, final TreeModel model) {
		DoubleUnaryOperator augmentedPayOff = s -> getPayOffFunction().applyAsDouble(s)+rebate;
		EuropeanNonPathDependent european = new EuropeanNonPathDependent (getMaturity(), augmentedPayOff);
		
		// If the current option is a DOWN_IN, its complement is a DOWN_OUT (and vice versa for UP).
		BarrierType outType;
		if (isDownBarrier()) {
			outType = BarrierType.DOWN_OUT;
		} else {
			outType = BarrierType.UP_OUT;
		}
		
		BarrierOption outOption = new BarrierOption (getMaturity(), strike, barrier, rebate, callOrPut, outType);
		
		RandomVariable [] europeanValues = european.getValues(evaluationTime, model);
		RandomVariable [] outValues = outOption.getValues(evaluationTime, model);
		
		// It iterates through each time step (k) in the tree and subtract the results.
		RandomVariable [] inValues = new RandomVariable [europeanValues.length];
		for (int k = 0; k < europeanValues.length; k++) {
			inValues[k] = europeanValues[k].sub(outValues[k]);
		}
		return inValues;
	}

	
	/**
     * Calculates the values of an OUT Barrier Option across the tree levels using backward induction.
     *
     * @param evaluationTime The time at which the valuation starts (level k0 on the tree).
     * @param model The recombining tree model to use.
     * @return An array of RandomVariable with OUT option values from evaluationTime to maturity.
     */
	private RandomVariable[] getValuesForOutOption(final double evaluationTime, final TreeModel model) {
		final int k0 = timeToIndex (evaluationTime, model);
		final int n = model.getNumberOfTimes()-1;
		final RandomVariable [] outValues = new RandomVariable [n- k0 + 1];
		
		// Terminal payoff: rebate if barrier is hit, vanilla payoff otherwise
		DoubleUnaryOperator terminalPayoff = s -> {
			if (isBarrierHit(s)) {
				return rebate;
			} else {
				return getPayOffFunction().applyAsDouble(s);
			}
		};
		outValues [n-k0] = model.getSpotAtGivenTimeIndexRV(n).apply(terminalPayoff);
	
		// Backward induction from level n-1 down to k0
		for (int k = n-1; k >= k0; k--) {
			final RandomVariable continuation = model.getConditionalExpectationRV(outValues [(k+1)-k0], k);
			final RandomVariable spotK = model.getSpotAtGivenTimeIndexRV(k);
		
			final int size = spotK.size();
			final double [] nodeValues = new double [size];
		
			for (int i = 0; i < size; i++) {
			if (isBarrierHit(spotK.get(i))) {
				nodeValues[i] = rebate;
			} else {
				nodeValues [i] = continuation.get(i);
			}
		}
		outValues[k-k0] = new RandomVariableFromDoubleArray (0.0, nodeValues);
		}
		return outValues;
}
}


