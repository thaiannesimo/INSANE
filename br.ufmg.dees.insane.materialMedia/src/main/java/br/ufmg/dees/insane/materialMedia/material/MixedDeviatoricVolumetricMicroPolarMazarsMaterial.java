/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.material;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Damageable;

/**
 * @author lapo
 *
 */
public class MixedDeviatoricVolumetricMicroPolarMazarsMaterial extends Material
		implements MicromorphicMaterial, Damageable, Serializable {

	/**
	 * 
	 */
	public MixedDeviatoricVolumetricMicroPolarMazarsMaterial() {
		// TODO Auto-generated constructor stub
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Damageable#getDamage(double)
	 */
	public double getDamage(double eps) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Damageable#getInelasticModulus(double)
	 */
	public double getInelasticModulus(double eps) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#getConstitutiveModels()
	 */
	@Override
	public ArrayList<ConstitutiveModel> getConstitutiveModels() {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.material.Material#isCombinable(br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel, br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	@Override
	public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
		// TODO Auto-generated method stub
		return false;
	}

}
