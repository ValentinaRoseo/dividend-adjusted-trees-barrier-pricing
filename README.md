

# Tree-Based Derivatives Pricing Library (Dividends & Barrier Options)

An extension of the `finmath-lib` tree pricing framework developed in Java (Java 17, JUnit 5, Maven). 
This project enhances recombining binomial and trinomial tree models to support discrete and continuous dividend specifications 
and introduces pricing for European-style Barrier Options validated against Black-Scholes analytical benchmarks.

---

## Key Features & Architecture

The library is organized across modular packages separating financial product definitions, 
dividend term structures, and numerical tree engines:

### 1. Dividend Modeling (net.finmath.tree.assetderivativevaluation.dividend)
To eliminate pricing biases on long-dated derivatives without breaking tree recombination or uniform time-grid assumptions, 
a dedicated dividend hierarchy was introduced:
* **Interfaces:**
  * DividendModel: Base marker interface for dividend specifications.
  * DividendEvent: Represents a scheduled discrete dividend payment at time $t$.
  * MultiplicativeDividendModel: Provides cumulative $D(t)$ and forward $D(t_1, t_2)$ multiplicative adjustment factors.
* **Implementations:**
  * ProportionalDividend: Models a single proportional dividend drop $(1 - \delta)$ mapped to the nearest subsequent tree grid point# Tree-Based Derivatives Pricing Library (Dividends & Barrier Options)

An extension of the `finmath-lib` tree pricing framework developed in Java (Java 17, JUnit 5, Maven). 
This project enhances recombining binomial and trinomial tree models to support discrete and continuous dividend specifications 
and introduces pricing for European-style Barrier Options validated against Black-Scholes analytical benchmarks.

---

## Key Features & Architecture

The library is organized across modular packages separating financial product definitions, 
dividend term structures, and numerical tree engines:

### 1. Dividend Modeling (net.finmath.tree.assetderivativevaluation.dividend)
To eliminate pricing biases on long-dated derivatives without breaking tree recombination or uniform time-grid assumptions, 
a dedicated dividend hierarchy was introduced:
* **Interfaces:**
  * DividendModel: Base marker interface for dividend specifications.
  * DividendEvent: Represents a scheduled discrete dividend payment at time $t$.
  * MultiplicativeDividendModel: Provides cumulative $D(t)$ and forward $D(t_1, t_2)$ multiplicative adjustment factors.
* **Implementations:**
  * ProportionalDividend: Models a single proportional dividend drop $(1 - \delta)$ mapped to the nearest subsequent tree grid point, 
  	preserving transition probabilities and tree recombination.
  * DiscreteProportionalDividends: Generalizes proportional dividends across multiple payment dates via $D(t) = \prod_{t_k \le t}(1 - \delta_k)$.
  * ContinuousDividendYield: Models a constant continuous dividend yield $q$, adjusting the risk-neutral drift to $r_{\text{eff}} = r - q$.

### 2. Recombining Tree Models (net.finmath.tree.assetderivativevaluation.models)
All three tree engines were extended with overloaded constructors accepting a DividendModel while maintaining full backward compatibility 
with the original non-dividend constructors:
* **CoxRossRubinsteinModel (CRR):** Scales tree spot levels by $D(t)$ for multiplicative dividends and updates the risk-neutral up-probability 
	using $r_{\text{eff}} = r - q$ under continuous dividend yields.
* **BoyleTrinomial:** Scales spot levels for multiplicative dividends and recomputes both the first moment ($e^{(r-q)\Delta t}$) 
	and second moment ($M_2$) in the $2 \times 2$ linear system for $(p_u, p_m, p_d)$ to preserve the martingale condition.
* **JarrowRuddModel:** Applies cumulative dividend scaling in buildSpotLevel and updates the local drift parameter 
	$\mu^* = (r - q - \frac{1}{2}\sigma^2)\Delta t$ at each time step.

### 3. Barrier Options (net.finmath.tree.assetderivativevaluation.products)
Implemented BarrierOption supporting all 8 combinations of `BarrierType` (`DOWN_IN`, `UP_IN`, `DOWN_OUT`, `UP_OUT`) and `CallOrPut` (`CALL`, `PUT`) 
with cash rebates:
* **Knock-Out Options (OUT):** Priced via backward induction with node-level barrier monitoring; if the barrier $H$ is breached, 
	the node value is overwritten with the rebate.
* **Knock-In Options (IN):** Priced via **In-Out Parity** ($V_{\text{in}} = V_{\text{European}} - V_{\text{out}}$), 
	avoiding path-dependent tree explosion.

---

## Numerical Validation & Results

All implementations are verified via automated JUnit 5 test suites under src/test/java/net/finmath/tree:

### Early Exercise Premium on Dividend-Paying American Calls (`EuropeanAndAmericanOptionWithDividendPricingTest`)
On a 5-year maturity option, introducing dividends breaks the equality $C_{\text{American}} = C_{\text{European}}$ as early exercise 
prior to ex-dividend dates becomes optimal:
* **Single Proportional Dividend ($\delta = 10\%$ at $t=2$):** American call exceeds European call by $\approx 0.12$ across 
	CRR, Jarrow-Rudd, and Boyle models.
* **Discrete Proportional Dividends (5 annual payments of $10\%$):** Early exercise premium increases to $\approx 5.40 - 5.50$.
* **Continuous Dividend Yield ($q = 10\%$):** Early exercise premium reaches $\approx 2.20$.

### Barrier Options vs. Black-Scholes Closed-Form (`BarrierOptionPricingTest`)
All 8 barrier option configurations ($N = 1000$ time steps, $H_{\text{down}} = 85$, $H_{\text{up}} = 120$, rebate $= 10$) were benchmarked 
against Merton / Reiner-Rubinstein closed-form solutions (it.univr.fima.barrieroptionsformulas.BarrierOptions):
* Tree prices closely match analytical values across all models, exhibiting a slight negative bias due to discrete barrier monitoring 
versus continuous monitoring in Black-Scholes (e.g., Down-and-Out Call pricing error: -0.030 for CRR, -0.049 for Jarrow-Rudd, 
-0.119 for Boyle Trinomial).

---

## Project Structure

```text
src/
├── main/java/
│   ├── it/univr/fima/barrieroptionsformulas/   # Black-Scholes analytical barrier reference
│   ├── net/finmath/modelling/products/         # Product enums (BarrierType, CallOrPut)
│   ├── net/finmath/tree/                       # Core tree interfaces & abstract products
│   └── net/finmath/tree/assetderivativevaluation/
│       ├── dividend/                           # Dividend interfaces & models
│       ├── models/                             # CRR, Boyle Trinomial, Jarrow-Rudd engines
│       └── products/                           # European, American & Barrier option products
└── test/java/net/finmath/tree/
    ├── BarrierOptionPricingTest.java           # Tree vs. closed-form barrier tests
    ├── EuropeanAndAmericanOptionPricingTest.java
    └── EuropeanAndAmericanOptionWithDividendPricingTest.java
  
 ---   

## Authors & Contributors
Developed as a Financial Mathematics project at the University of Verona by:
- Valentina Roseo
- Giulia Cabella
- Matteo Miracola
- Martina Zampieri, 
  	preserving transition probabilities and tree recombination.
  * DiscreteProportionalDividends: Generalizes proportional dividends across multiple payment dates via $D(t) = \prod_{t_k \le t}(1 - \delta_k)$.
  * ContinuousDividendYield: Models a constant continuous dividend yield $q$, adjusting the risk-neutral drift to $r_{\text{eff}} = r - q$.

### 2. Recombining Tree Models (net.finmath.tree.assetderivativevaluation.models)
All three tree engines were extended with overloaded constructors accepting a DividendModel while maintaining full backward compatibility 
with the original non-dividend constructors:
* **CoxRossRubinsteinModel (CRR):** Scales tree spot levels by $D(t)$ for multiplicative dividends and updates the risk-neutral up-probability 
	using $r_{\text{eff}} = r - q$ under continuous dividend yields.
* **BoyleTrinomial:** Scales spot levels for multiplicative dividends and recomputes both the first moment ($e^{(r-q)\Delta t}$) 
	and second moment ($M_2$) in the $2 \times 2$ linear system for $(p_u, p_m, p_d)$ to preserve the martingale condition.
* **JarrowRuddModel:** Applies cumulative dividend scaling in buildSpotLevel and updates the local drift parameter 
	$\mu^* = (r - q - \frac{1}{2}\sigma^2)\Delta t$ at each time step.

### 3. Barrier Options (net.finmath.tree.assetderivativevaluation.products)
Implemented BarrierOption supporting all 8 combinations of `BarrierType` (`DOWN_IN`, `UP_IN`, `DOWN_OUT`, `UP_OUT`) and `CallOrPut` (`CALL`, `PUT`) 
with cash rebates:
* **Knock-Out Options (OUT):** Priced via backward induction with node-level barrier monitoring; if the barrier $H$ is breached, 
	the node value is overwritten with the rebate.
* **Knock-In Options (IN):** Priced via **In-Out Parity** ($V_{\text{in}} = V_{\text{European}} - V_{\text{out}}$), 
	avoiding path-dependent tree explosion.

---

## Numerical Validation & Results

All implementations are verified via automated JUnit 5 test suites under src/test/java/net/finmath/tree:

### Early Exercise Premium on Dividend-Paying American Calls (`EuropeanAndAmericanOptionWithDividendPricingTest`)
On a 5-year maturity option, introducing dividends breaks the equality $C_{\text{American}} = C_{\text{European}}$ as early exercise 
prior to ex-dividend dates becomes optimal:
* **Single Proportional Dividend ($\delta = 10\%$ at $t=2$):** American call exceeds European call by $\approx 0.12$ across 
	CRR, Jarrow-Rudd, and Boyle models.
* **Discrete Proportional Dividends (5 annual payments of $10\%$):** Early exercise premium increases to $\approx 5.40 - 5.50$.
* **Continuous Dividend Yield ($q = 10\%$):** Early exercise premium reaches $\approx 2.20$.

### Barrier Options vs. Black-Scholes Closed-Form (`BarrierOptionPricingTest`)
All 8 barrier option configurations ($N = 1000$ time steps, $H_{\text{down}} = 85$, $H_{\text{up}} = 120$, rebate $= 10$) were benchmarked 
against Merton / Reiner-Rubinstein closed-form solutions (it.univr.fima.barrieroptionsformulas.BarrierOptions):
* Tree prices closely match analytical values across all models, exhibiting a slight negative bias due to discrete barrier monitoring 
versus continuous monitoring in Black-Scholes (e.g., Down-and-Out Call pricing error: -0.030 for CRR, -0.049 for Jarrow-Rudd, 
-0.119 for Boyle Trinomial).

---

## Project Structure

```text
src/
├── main/java/
│   ├── it/univr/fima/barrieroptionsformulas/   # Black-Scholes analytical barrier reference
│   ├── net/finmath/modelling/products/         # Product enums (BarrierType, CallOrPut)
│   ├── net/finmath/tree/                       # Core tree interfaces & abstract products
│   └── net/finmath/tree/assetderivativevaluation/
│       ├── dividend/                           # Dividend interfaces & models
│       ├── models/                             # CRR, Boyle Trinomial, Jarrow-Rudd engines
│       └── products/                           # European, American & Barrier option products
└── test/java/net/finmath/tree/
    ├── BarrierOptionPricingTest.java           # Tree vs. closed-form barrier tests
    ├── EuropeanAndAmericanOptionPricingTest.java
    └── EuropeanAndAmericanOptionWithDividendPricingTest.java
    

## Authors & Contributors
Developed as a Financial Mathematics project at the University of Verona by:
- Valentina Roseo
- Giulia Cabella
- Matteo Miracola
- Martina Zampieri
