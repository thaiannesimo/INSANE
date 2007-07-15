/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.material;

import java.util.HashMap;


/**
 * @author Kelson Wolff
 *
 */
public class ConcreteCohesiveCrack extends LinearElasticIsotropic {
	
	private static final long serialVersionUID = 1L;
	
	/**
	 * The fracture energy parameter for this material.
	 */
	public final String FRACTURE_ENERGY = "FRACTURE_ENERGY";
	
	/**
	 * The tensile strength for this material.
	 */
	public final String TENSILE_STRENGTH = "TENSILE_STRENGTH";
	
	/**
	 * The initial crack shear stiffness for this material.
	 */
	public final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

	/**
	 * 
	 */
	public ConcreteCohesiveCrack() {
		// TODO Auto-generated constructor stub
		this.label = "ConcreteCohesiveCrack";
		this.materialValues = new HashMap<String, Double>(6);
	}

	/**
	 * @param elast
	 * @param shearmod
	 * @param ni
	 * @param G_f
	 * @param f_t
	 */
	public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double G_f, double f_t) {
		super(elast, shearmod, ni);
		// TODO Auto-generated constructor stub
		this.setMaterialValues(this.FRACTURE_ENERGY, G_f);
		this.setMaterialValues(this.TENSILE_STRENGTH, f_t);
		this.label = "ConcreteCohesiveCrack";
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
		super(elast, shearmod, ni, thermalcoeff);
		// TODO Auto-generated constructor stub
		this.setMaterialValues(this.FRACTURE_ENERGY, G_f);
		this.setMaterialValues(this.TENSILE_STRENGTH, f_t);
		this.label = "ConcreteCohesiveCrack";
	}

}
