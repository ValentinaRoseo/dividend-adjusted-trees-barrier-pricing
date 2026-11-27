package net.finmath.tree;

import java.util.List;

import org.junit.Assert;
import org.junit.FixMethodOrder;

import net.finmath.modelling.products.CallOrPut;
import net.finmath.tree.assetderivativevaluation.products.AmericanNonPathDependent;
import net.finmath.tree.assetderivativevaluation.products.EuropeanOption;

import org.junit.Test;
import org.junit.runners.MethodSorters;

import net.finmath.tree.assetderivativevaluation.dividend.ContinuousDividendYield;
import net.finmath.tree.assetderivativevaluation.dividend.DiscreteProportionalDividends;
import net.finmath.tree.assetderivativevaluation.dividend.ProportionalDividend;
import net.finmath.tree.assetderivativevaluation.models.BoyleTrinomial;
import net.finmath.tree.assetderivativevaluation.models.CoxRossRubinsteinModel;
import net.finmath.tree.assetderivativevaluation.models.JarrowRuddModel;


/**
 * Test class to verify the pricing of European and American options
 * considering different dividend models.
 */

@FixMethodOrder(MethodSorters.NAME_ASCENDING)

public class EuropeanAndAmericanOptionWithDividendPricingTest {
	
	
	/**Test proportional dividend model */
	@Test
	public void testCall_ProportionalDividend () {
		
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 5.0;
		int steps = 100;
		double strike = 110.0;
		double tol = 1e-2;
		
		ProportionalDividend dividend = new ProportionalDividend (2.0, 0.10);
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps, dividend);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol,maturity, steps, dividend);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps, dividend);
		
		EuropeanOption euCall = new EuropeanOption(maturity, strike, CallOrPut.CALL);
		AmericanNonPathDependent usCall = new AmericanNonPathDependent (maturity, s -> Math.max(s-strike, 0.0));
		
		double euCRR = euCall.getValue(crr);
		double euJR = euCall.getValue(jr);
		double euTRI = euCall.getValue(tri);
		
		double usCRR = usCall.getValue(crr);
		double usJR = usCall.getValue(jr);
		double usTRI = usCall.getValue(tri);
		
		System.out.println("=== CALL OPTION TEST WITH PROPORTIONAL DIVIDEND (10%) ===");
		System.out.println("EU Call -> CRR: " +euCRR + " JR: " + euJR +" TRI: "+ euTRI);
		System.out.println("US Call -> CRR: " +usCRR + " JR " + usJR + " TRI " + usTRI);
		
		System.out.println("Diff US-EU -> CRR: " + (usCRR-euCRR) + " JR: " +(usJR-euJR) + " TRI: " +(usTRI-euTRI));
		
		System.out.println();
		
		/** Verifies that the American Call price is higher than the European one by at least the tolerance amount */
		Assert.assertTrue("US Call CRR > EU Call CRR with dividend ", usCRR > euCRR + tol);
		Assert.assertTrue("US Call JR > EU Call JR with dividend ", usJR > euJR + tol);
		Assert.assertTrue("US Call TRI > EU Call TRI with dividend ", usTRI > euTRI + tol);

	}

	/**Test discrete proportional dividends model */
	@Test
	public void testCall_DiscreteProportionalDividends() {
		
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 5.0;
		int steps = 100;
		double strike = 110.0;
		double tol = 1e-2;
		
		DiscreteProportionalDividends dividends = new DiscreteProportionalDividends(
				List.of(
						new ProportionalDividend (1.0, 0.10),
						new ProportionalDividend (2.0, 0.10),
						new ProportionalDividend (3.0, 0.10),
						new ProportionalDividend (4.0, 0.10),
						new ProportionalDividend (5.0, 0.10)
						)
				);
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps, dividends);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol,maturity, steps, dividends);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps, dividends);
		
		EuropeanOption euCall = new EuropeanOption (maturity, strike, CallOrPut.CALL);
		AmericanNonPathDependent usCall = new AmericanNonPathDependent (maturity, s -> Math.max(s-strike, 0.0));
		
		double euCRR = euCall.getValue(crr);
		double euJR = euCall.getValue(jr);
		double euTRI = euCall.getValue(tri);
		
		double usCRR = usCall.getValue(crr);
		double usJR = usCall.getValue(jr);
		double usTRI = usCall.getValue(tri);
		
		System.out.println("=== CALL OPTION TEST WITH DISCRETE PROPORTIONAL DIVIDENDS (10%) ===");
		System.out.println("EU Call -> CRR: " +euCRR + " JR: " + euJR +" TRI: "+ euTRI);
		System.out.println("US Call -> CRR: " +usCRR + " JR " + usJR + " TRI " + usTRI);
		
		System.out.println("Diff US-EU -> CRR: " + (usCRR-euCRR) + " JR: " +(usJR-euJR) + " TRI: " +(usTRI-euTRI));
		
		System.out.println();
		
		/** Verifies that the American Call price is higher than the European one by at least the tolerance amount */
		Assert.assertTrue("US Call CRR > EU Call CRR with dividends ", usCRR > euCRR + tol);
		Assert.assertTrue("US Call JR > EU Call JR with dividends ", usJR > euJR + tol);
		Assert.assertTrue("US Call TRI > EU Call TRI with dividends ", usTRI > euTRI + tol);
		
	}
	
	/**Test continuous dividend yield model */
	@Test
	public void testCall_ContinuousDividendYield() {
		
		double spot = 100.0;
		double rate = 0.05;
		double vol = 0.2;
		double maturity = 5.0;
		int steps = 100;
		double strike = 110.0;
		double tol = 1e-2;
		
		ContinuousDividendYield dividend = new ContinuousDividendYield (0.10);
		
		CoxRossRubinsteinModel crr = new CoxRossRubinsteinModel (spot, rate, vol, maturity, steps, dividend);
		JarrowRuddModel jr = new JarrowRuddModel (spot, rate, vol,maturity, steps, dividend);
		BoyleTrinomial tri = new BoyleTrinomial (spot, rate, vol, maturity, steps, dividend);
		
		EuropeanOption euCall = new EuropeanOption (maturity, strike, CallOrPut.CALL);
		AmericanNonPathDependent usCall = new AmericanNonPathDependent (maturity, s -> Math.max(s-strike, 0.0));
		
		double euCRR = euCall.getValue(crr);
		double euJR = euCall.getValue(jr);
		double euTRI = euCall.getValue(tri);
		
		double usCRR = usCall.getValue(crr);
		double usJR = usCall.getValue(jr);
		double usTRI = usCall.getValue(tri);
		
		System.out.println("=== CALL OPTION TEST WITH CONTINUOUS DIVIDEND (10%) ===");
		System.out.println("EU Call -> CRR: " +euCRR + " JR: " + euJR +" TRI: "+ euTRI);
		System.out.println("US Call -> CRR: " +usCRR + " JR " + usJR + " TRI " + usTRI);
		
		System.out.println("Diff US-EU -> CRR: " + (usCRR-euCRR) + " JR: " +(usJR-euJR) + " TRI: " +(usTRI-euTRI));
		
		System.out.println();
		
		//Verifies that the American Call price is higher than the European one by at least the tolerance amount
		Assert.assertTrue("US Call CRR > EU Call CRR with dividends ", usCRR > euCRR + tol);
		Assert.assertTrue("US Call JR > EU Call JR with dividends ", usJR > euJR + tol);
		Assert.assertTrue("US Call TRI > EU Call TRI with dividends ", usTRI > euTRI + tol);
		
	}
}
	

