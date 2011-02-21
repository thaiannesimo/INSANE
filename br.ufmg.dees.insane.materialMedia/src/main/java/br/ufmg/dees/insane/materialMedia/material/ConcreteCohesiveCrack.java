/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.material;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * @author Kelson Wolff
 *
 */
public class ConcreteCohesiveCrack extends LinearElasticIsotropic {
	
	private static final long serialVersionUID = 1L;
	
	/**
	 * The fracture energy parameter for this material.
	 */
	public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";
	
	/**
	 * The tensile strength for this material.
	 */
	public static final String TENSILE_STRENGTH = "TENSILE_STRENGTH";
	
	/**
	 * The initial crack shear stiffness for this material.
	 */
	public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";
	
	/**
	 * 
	 */
	protected List<Double> kapaList;
	
	protected double maxKapa;

	/**
	 * 
	 */
	public ConcreteCohesiveCrack() {
		// TODO Auto-generated constructor stub
		this.setLabel("ConcreteCohesiveCrack");
		this.setMaterialValues(new HashMap<String, Double>(6));
		this.kapaList = new ArrayList<Double>();
		this.maxKapa = 0.0;
	}

	/**
	 * @param elast
	 * @param shearmod
	 * @param ni
	 * @param G_f
	 * @param f_t
	 */
	public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double G_f, double f_t) {
//		super(elast, shearmod, ni);
		this.setMaterialValues(ConcreteCohesiveCrack.ELASTICITY, elast);
		this.setMaterialValues(ConcreteCohesiveCrack.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(ConcreteCohesiveCrack.POISSON, ni);
		this.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, G_f);
		this.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, f_t);
		this.setLabel("ConcreteCohesiveCrack");
	}

	/**
	 * @param elast
	 * @param shearmod
	 * @param ni
	 * @param thermalcoeff
	 * @param G_f
	 * @param f_t
	 */
	public ConcreteCohesiveCrack(double elast, double shearmod, double ni,
			double thermalcoeff, double G_f, double f_t) {
//		super(elast, shearmod, ni, thermalcoeff);
		this.setMaterialValues(ConcreteCohesiveCrack.ELASTICITY, elast);
		this.setMaterialValues(ConcreteCohesiveCrack.SHEAR_MODULUS, shearmod);
		this.setMaterialValues(ConcreteCohesiveCrack.POISSON, ni);
		this.setMaterialValues(ConcreteCohesiveCrack.THERMAL_COEFF, thermalcoeff);
		this.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, G_f);
		this.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, f_t);
		this.setLabel("ConcreteCohesiveCrack");
	}
	
	/**
	 * 
	 * @param i
	 * @return
	 */
	public double getKapaList(int i){
		return this.kapaList.get(i);
	}
	
	/**
	 * 
	 * @param i
	 * @param kapa
	 */
	public void setKapaList(int i, double kapa){
		this.kapaList.add(i, kapa);
	}

	/**
	 * @return the kapaList
	 */
	public List<Double> getKapaList() {
		return kapaList;
	}

	/**
	 * @return the maxKapa
	 */
	public double getMaxKapa() {
		return maxKapa;
	}

	/**
	 * @param maxKapa the maxKapa to set
	 */
	public void setMaxKapa(double maxKapa) {
		this.maxKapa = maxKapa;
	}

}
