package net.finmath.tree.assetderivativevaluation.dividend;

/**
 * Interface for dividend models where dividends are modeled as multiplicative factors.
 */

public interface MultiplicativeDividendModel extends DividendModel {
	
	/**
	 *Returns the cumulative multiplicative dividend factor up to the given time.
	 *
	 *@param time The evaluation time.
	 *@return The cumulative dividend factor.
	 */
	double getCumulativeDividendFactor (double time);
	
	/**
	 * Returns the forward multiplicative dividend factor between two times.
	 * 
	 * @param time1 Start time.
	 * @param time2 End time.
	 * @return The forward dividend factor over {@code (time1 , time2 ]}.
	 */
	double getForwardDividendFactor (double time1, double time2);
	
	
}
