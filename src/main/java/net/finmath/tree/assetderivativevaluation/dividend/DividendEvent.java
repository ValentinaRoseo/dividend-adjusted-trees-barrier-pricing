package net.finmath.tree.assetderivativevaluation.dividend;

/**
 * Interface representing a specific dividend payment event at a certain time.
 */

public interface DividendEvent {
	
	/**
	 * @return The time at which the dividend is paid. 
	 */
	
	double getTime();

}
