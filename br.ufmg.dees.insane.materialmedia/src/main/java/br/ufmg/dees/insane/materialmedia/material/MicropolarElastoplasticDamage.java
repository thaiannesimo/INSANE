/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.material;

import java.util.HashMap;

/**
 * @author lapo
 *
 */
public class MicropolarElastoplasticDamage extends PolarLinearElasticIsotropic {

	public static final String DAMAGE_HARDENING_MODULUS = "DAMAGE_HARDENING_MODULUS";
	public static final String DAMAGE_TH_FORCE_YIELDING = "DAMAGE_TH_FORCE_YIELDING";
	
//	private double hardeningModulus = 0.0;
//	private double damageHardeningModulus = 0.0;
//	private double yieldStress = 0.0;
//	private double yieldDamageThForce = 0.0;

	/**
	 * 
	 */
	public MicropolarElastoplasticDamage() {
		
		String label = this.getClass().getSimpleName();
	    this.setLabel(label);
	    this.setMaterialValues(new HashMap<String, Double>());
		
//		this.hardeningModulus = 500;
//		this.damageHardeningModulus = 1.25e-3; //Lower than one
//		this.yieldStress = 2.9445;
//		this.yieldDamageThForce = 4.7e-4;
////		this.yieldDamageThForce = 10;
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
		return this.getMaterialValues(ElastoPlasticMaterial.YIELDING);
	}
	
	public double getYieldDamageThermodynamicalForce() {
		return this.getMaterialValues(MicropolarElastoplasticDamage.DAMAGE_TH_FORCE_YIELDING);
	}
	
	/**
	 * @return the hardeningModulus
	 */
	public double getHardeningModulus() {
		return this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS);
	}

	/**
	 * @param hardeningModulus the hardeningModulus to set
	 */
//	public void setHardeningModulus(double hardeningModulus) {
//		this.hardeningModulus = hardeningModulus;
//	}

	/**
	 * @return the damageHardeningModulus
	 */
	public double getDamageHardeningModulus() {
		return this.getMaterialValues(MicropolarElastoplasticDamage.DAMAGE_HARDENING_MODULUS);
	}

	/**
	 * @param damageHardeningModulus the damageHardeningModulus to set
	 */
//	public void setDamageHardeningModulus(double damageHardeningModulus) {
//		this.damageHardeningModulus = damageHardeningModulus;
//	}

}
