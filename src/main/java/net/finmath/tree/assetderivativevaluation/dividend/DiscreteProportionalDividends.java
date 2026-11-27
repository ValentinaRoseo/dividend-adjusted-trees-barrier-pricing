package net.finmath.tree.assetderivativevaluation.dividend;

import java.util.List;

/**
 *  This class represents a model for multiple discrete proportional dividend payments.
 *  The cumulative dividend factor is computed as the product of (1-delta_k) for all dividend events occurring up to the evaluation time.
 *  D(t) = product of (1-delta_k) for all t_k <= t
 */
public class DiscreteProportionalDividends implements MultiplicativeDividendModel{

/** The list of individual proportional dividend events.*/
private  final List<ProportionalDividend> dividendEvents;

/**
 * Constructs a model for discrete proportional dividends.
 * @param dividendEvents A list containing the specific dividend events to be applied.
 */
public  DiscreteProportionalDividends (List<ProportionalDividend> dividendEvents){
	this.dividendEvents = dividendEvents;
}

/**
 * Returns the cumulative multiplicative dividend factor up to the given time.
 * It iterates over all dividend events and multiplies the factor by (1.0 - dividendRate) 
 * for each event that occurred on or before the evaluation time.
 * @param time The evaluation time.
 * @return The cumulative dividend factor.
 */
public double getCumulativeDividendFactor (final double time) {
	double cumulativeFactor = 1.0;
	
	for (final ProportionalDividend event : dividendEvents) {
		if (event.getTime()<= time) {
			cumulativeFactor = cumulativeFactor * (1- event.getDividendRate());
		}
	}
	return cumulativeFactor;
	}

/**
 * Returns the forward multiplicative dividend factor between two times.
 * It considers only the dividend events that are paid strictly within the specified time window (time1, time2]
 * @param time1 Start time.
 * @param time2 End time.
 * @return The forward dividend factor over the interval (time1, time2].
 */
public double getForwardDividendFactor(final double time1, final double time2) {
	double cumulativeFactor = 1.0;
		
	for(final ProportionalDividend event : dividendEvents) {
		final double t = event.getTime();
		if(t>time1 && t<= time2) {
				cumulativeFactor *= (1.0 - event.getDividendRate());
			}
		}
	return cumulativeFactor;
	}
}
