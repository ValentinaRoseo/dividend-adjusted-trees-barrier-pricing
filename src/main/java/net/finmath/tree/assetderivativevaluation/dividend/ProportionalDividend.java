package net.finmath.tree.assetderivativevaluation.dividend;

/**
 * This class represents a single proportional dividend payment.
 * In this model, the stock price drops by a discrete percentage (dividend rate) at a specific point in time.
 */
public class ProportionalDividend implements DividendEvent, MultiplicativeDividendModel {

	/**The physical time when the dividend is paid */
	private final double dividendTime;
	
	/** The percentage amount of the dividend */
	private final double dividendRate;
	
	/**
	 * Constructs a new proportional dividend event. 
	 * @param dividendTime The time when the dividend is paid.
	 * @param dividendRate The percentage amount of the dividend (delta).
	 */
	public ProportionalDividend (final double dividendTime, final double dividendRate) {
		this.dividendTime = dividendTime;
		this.dividendRate = dividendRate;
	}
	
	/**
	 * Returns the physical time at which the dividend is paid.
	 * @return The dividend Time.
	 */
	public double getTime() {
		return dividendTime;
	}
	
	/**
	 * Returns the percentage rate of the dividend.
	 * @return The dividend rate. 
	 */
	public double getDividendRate () {
		return dividendRate;
	}
	
	/**
	 * Returns the cumulative multiplicative dividend factor up to the given time.
	 * If the evaluation time is strictly before the dividend time, the factor is 1.0.
	 * If the dividend has already been paid, it returns the discounted factor (1.0 - dividendRate).
	 * @param time The evaluation time.
	 * @return The cumulative dividend factor.
	 */
	public double getCumulativeDividendFactor(final double time) {
		if (time < dividendTime) {
			return 1.0;
		} else {
			return (1.0 - dividendRate);
		}
	}
	
	/**
	 * Returns the forward multiplicative dividend factor between two times.
	 * The factor applies only if the dividend payment strictly falls within the given window (time1, time2].
	 * @param time1 Start time.
	 * @param time2 End time.
	 * @return The forward dividend factor over the interval (time1, time2].
	 */
	public double getForwardDividendFactor (double time1, double time2) {
		if (dividendTime > time1 && dividendTime <= time2) {
			return 1.0-dividendRate;
		} else {
			return 1.0;
		}
	}

	
}
