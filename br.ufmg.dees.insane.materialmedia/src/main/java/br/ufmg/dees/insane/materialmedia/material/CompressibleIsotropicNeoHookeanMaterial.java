/**
 * 
 */
package br.ufmg.dees.insane.materialmedia.material;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * This class represents a compressible, isotropic Neo-Hookean 
 * material, characterized by two material parameters: the shear 
 * modulus and the bulk modulus
 * 
 * @author Lapo Gori
 * @since october 2020
 */
public class CompressibleIsotropicNeoHookeanMaterial extends Material {

	private static final long serialVersionUID = 1L;

	public CompressibleIsotropicNeoHookeanMaterial() {
		String label = this.getClass().getSimpleName();
	    this.setLabel(label);
	    this.setMaterialValues(new HashMap<String, Double>(2));
	}
	
	/**
	 * 
	 * @param shearModulus
	 * @param bulkModulus
	 */
	public CompressibleIsotropicNeoHookeanMaterial(double shearModulus, double bulkModulus) {
		String label = this.getClass().getSimpleName();
	    this.setLabel(label);
	    this.setMaterialValues(new HashMap<String, Double>(2));
	    this.setMaterialValues(Material.SHEAR_MODULUS, shearModulus);
	    this.setMaterialValues(Material.BULK_MODULUS, bulkModulus);
	}
	
	/**
	 * Returns a matrix containing the shear modulus and the bulk modulus 
	 * of this material. 
	 */
	@Override
	public IMatrix getPt() {
		IMatrix pt = new IMatrix(2, 1);
		pt.setElement(0, 0, this.getMaterialValues(Material.SHEAR_MODULUS));
		pt.setElement(1, 0, this.getMaterialValues(Material.BULK_MODULUS));
		return pt;
	}

	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		// TODO Auto-generated method stub
		return false;
	}

}
