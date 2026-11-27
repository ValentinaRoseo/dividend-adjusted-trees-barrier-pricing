package net.finmath.tree.assetderivativevaluation.dividend;

/**
 * This class represents a continuous dividend yield model.
 * It assumes a constant continuous dividend yield (q) over time.
 */
public class ContinuousDividendYield implements DividendModel{

	/** The constant continuous dividend yield (q) */
	private final double q;
	
	/**
	 * Constructs a new continuous dividend yield model.
	 * @param q The constant continuous dividend yield. 
	 */
	public ContinuousDividendYield (double q) {
		this.q = q;
	}
	
	/**
	 * Returns the constant continuous dividend yield.
	 * @return The dividend yield (q).
	 */
	public double getDividendYield () {
		return q;
	}
}
