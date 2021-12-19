/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.material;

/**
 * @author lapo
 *
 */
public class MicropolarElastoplasticDamage extends PolarLinearElasticIsotropic {

	private double hardeningModulus = 0.0;
	private double damageHardeningModulus = 0.0;
	private double yieldStress = 0.0;
	private double yieldDamageThForce = 0.0;

	/**
	 * 
	 */
	public MicropolarElastoplasticDamage() {
		this.hardeningModulus = 100;
		this.damageHardeningModulus = 5.0e-3; //Lower than one
		this.yieldStress = 1.0;
//		this.yieldDamageThForce = 2.08e-3;
		this.yieldDamageThForce = 1.2e-3;
//		this.yieldDamageThForce = 4.0e-2;
	}

	/**
	 * @param elast
	 * @param ni
	 * @param alpha
	 * @param eta
	 * @param lf
	 * @param lt
	 */
	public MicropolarElastoplasticDamage(double elast, double ni, double alpha, double eta, double lf, double lt) {
		super(elast, ni, alpha, eta, lf, lt);
	}

	/**
	 * @param elast
	 * @param shearmod
	 * @param ni
	 * @param alpha
	 * @param eta
	 * @param lf
	 * @param lt
	 */
	public MicropolarElastoplasticDamage(double elast, double shearmod, double ni, double alpha, double eta, double lf,
			double lt) {
		super(elast, shearmod, ni, alpha, eta, lf, lt);
		// TODO Auto-generated constructor stub
	}

	/**
	 * @param elast
	 * @param shearmod
	 * @param ni
	 * @param thermalcoeff
	 * @param alpha
	 * @param eta
	 * @param lf
	 * @param lt
	 */
	public MicropolarElastoplasticDamage(double elast, double shearmod, double ni, double thermalcoeff, double alpha,
			double eta, double lf, double lt) {
		super(elast, shearmod, ni, thermalcoeff, alpha, eta, lf, lt);
		// TODO Auto-generated constructor stub
	}

	public double getYieldStress() {
		return this.yieldStress;
	}
	
	public double getYieldDamageThermodynamicalForce() {
		return this.yieldDamageThForce;
	}
	
	/**
	 * @return the hardeningModulus
	 */
	public double getHardeningModulus() {
		return hardeningModulus;
	}

	/**
	 * @param hardeningModulus the hardeningModulus to set
	 */
	public void setHardeningModulus(double hardeningModulus) {
		this.hardeningModulus = hardeningModulus;
	}

	/**
	 * @return the damageHardeningModulus
	 */
	public double getDamageHardeningModulus() {
		return damageHardeningModulus;
	}

	/**
	 * @param damageHardeningModulus the damageHardeningModulus to set
	 */
	public void setDamageHardeningModulus(double damageHardeningModulus) {
		this.damageHardeningModulus = damageHardeningModulus;
	}

}
