/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.material;

import java.util.HashMap;


/**
 * Class representing ConcreteCohesiveCrack
 * @author Kelson Wolff, Flavio Fonseca
 * @since 2006, last modified September 2007
 */
public class ConcreteCohesiveCrack extends LinearElasticIsotropic implements Concrete {

	private static final long serialVersionUID = 1L;

	/** The initial crack shear stiffness for this material. */
	public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

	public ConcreteCohesiveCrack() {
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
		this.setMaterialValues(Concrete.gf, G_f);
		this.setMaterialValues(Concrete.Ft, f_t);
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
	public ConcreteCohesiveCrack(double elast, double shearmod, double ni, double thermalcoeff, double G_f, double f_t) {
		super(elast, shearmod, ni, thermalcoeff);
		this.setMaterialValues(Concrete.gf, G_f);
		this.setMaterialValues(Concrete.Ft, f_t);
		this.label = "ConcreteCohesiveCrack";
	}

}