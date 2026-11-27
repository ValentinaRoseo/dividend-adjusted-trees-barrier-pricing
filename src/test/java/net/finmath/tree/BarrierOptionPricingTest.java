package net.finmath.tree;

import org.junit.Assert;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import it.univr.fima.barrieroptionsformulas.BarrierOptions;
import it.univr.fima.barrieroptionsformulas.BarrierOptions.BarrierType;
import net.finmath.modelling.products.CallOrPut;
import net.finmath.tree.assetderivativevaluation.models.BoyleTrinomial;
import net.finmath.tree.assetderivativevaluation.models.CoxRossRubinsteinModel;
import net.finmath.tree.assetderivativevaluation.models.JarrowRuddModel;
import net.finmath.tree.assetderivativevaluation.products.BarrierOption;

/**
 * Test Class for pricing Barrier Options.
 * 
 * This Class compares the numerical prices produced by the Cox-Ross-Rubinstein, 
 * Jarrow-Rudd and Boyle Trinomial tree models against the analytical Black-Scholes
 * closed-form formula.
 */

@FixMethodOrder(MethodSorters.NAME_ASCENDING)

public class BarrierOptionPricingTest {
	
	/**
	 * Test the pricing of a Down-Out Call option.
	 */
	@Test
	public void testDownOutCall() {
		double barrier = 85.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 100.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.CALL, BarrierType.DOWN_OUT);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, true, rebate, barrier, BarrierType.DOWN_OUT);
		
		System.out.println("=== DOWN-OUT CALL OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();
		
		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
	/**
	 * Tests the pricing of a Down-In Call Option.
	 */
	@Test
	public void testDownInCall() {
		double barrier = 85.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 100.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.CALL, BarrierType.DOWN_IN);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, true, rebate, barrier, BarrierType.DOWN_IN);
		
		System.out.println("=== DOWN-IN CALL OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	/**
	 * Tests the pricing of a Up-Out Call Option.
	 */
	@Test
	public void testUpOutCall() {
		double barrier = 120.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 100.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.CALL, BarrierType.UP_OUT);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, true, rebate, barrier, BarrierType.UP_OUT);
		
		System.out.println("=== UP-OUT CALL OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
	/**
	 * Tests the pricing of a Up-In Call Option.
	 */
	@Test
	public void testUpInCall() {
		double barrier = 120.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 100.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.CALL, BarrierType.UP_IN);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, true, rebate, barrier, BarrierType.UP_IN);
		
		System.out.println("=== UP-IN CALL OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
	/**
	 * Tests the pricing of a Down-Out Put Option.
	 */
	@Test
	public void testDownOutPut() {
		double barrier = 85.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 105.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.PUT, BarrierType.DOWN_OUT);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, false, rebate, barrier, BarrierType.DOWN_OUT);
		
		System.out.println("=== DOWN-OUT PUT OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
	/**
	 * Tests the pricing of a Down-In Put Option.
	 */
	@Test
	public void testDownInPut() {
		double barrier = 85.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 105.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.PUT, BarrierType.DOWN_IN);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, false, rebate, barrier, BarrierType.DOWN_IN);
		
		System.out.println("=== DOWN-IN PUT OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
	/**
	 * Tests the pricing of a Up-Out Put Option.
	 */
	@Test
	public void testUpOutPut() {
		double barrier = 120.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 105.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.PUT, BarrierType.UP_OUT);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, false, rebate, barrier, BarrierType.UP_OUT);
		
		System.out.println("=== UP-OUT PUT OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
	/**
	 * Tests the pricing of a Up-In Put Option.
	 */
	@Test
	public void testUpInPut() {
		double barrier = 120.0;
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 1.0;
		double strike = 105.0;
		double rebate = 10.0;
		double tol = 0.1;
		int steps = 1000;
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol, maturity,steps);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps);
		
		BarrierOption barrierOption = new BarrierOption (maturity, strike, barrier, rebate, CallOrPut.PUT, BarrierType.UP_IN);
		
		double barrierCRR = barrierOption.getValue(crr);
		double barrierJR = barrierOption.getValue(jr);
		double barrierTRI = barrierOption.getValue(tri);
		
		double bsPrice = BarrierOptions.blackScholesBarrierOptionValue(spot, rate, 0.0, vol, maturity, strike, false, rebate, barrier, BarrierType.UP_IN);
		
		System.out.println("=== UP-IN PUT OPTION ===");
		System.out.println("Barrier Option -> CRR: " +barrierCRR + " JR: " + barrierJR + " TRI: " +barrierTRI);
		System.out.println("Black Scholes: " + bsPrice);
		System.out.println("Diff -> CRR: " + (barrierCRR - bsPrice) + " JR: " + (barrierJR - bsPrice) + " TRI: " + (barrierTRI - bsPrice));
		System.out.println();

		//Verify that tree prices are close to the analytical price within the tolerance
        Assert.assertEquals(bsPrice, barrierCRR, tol);
        Assert.assertEquals(bsPrice, barrierJR, tol);
        Assert.assertEquals(bsPrice, barrierTRI, tol);
	}
	
}
	

