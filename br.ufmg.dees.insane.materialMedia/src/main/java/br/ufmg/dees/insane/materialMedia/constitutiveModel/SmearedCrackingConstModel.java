/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysisModel.PolarPlaneStress;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.BilinearDamage;
import br.ufmg.dees.insane.materialMedia.material.CarreiraIngraffea;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.imodal.IIIModal;
import br.ufmg.dees.insane.util.imodal.IModal;

/**
 * @author Carvalho, Alda Carolina
 *
 */
public class SmearedCrackingConstModel implements ConstitutiveModel {
	
	private static final long serialVersionUID = 1L;


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PolarPlaneStrain ||
				am instanceof PolarPlaneStress)	) {
			throw new AnalysisModelNotValid(this.getLabel()+" and "+am.getLabel());
		}

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void check(Material mat) throws MaterialNotValid {
		if (!(mat instanceof BilinearDamage||
				mat instanceof CarreiraIngraffea)) {
			throw new MaterialNotValid(this.getLabel()+" and "+mat.getClass());
		}
	}
	
	/**Constructs this Constitutive Model.*/
	public SmearedCrackingConstModel()
	{
	}

	@Override
	public String getLabel() {
		return "SmearedCrackingConstModel";
	}

	@Override
	public int getNumberOfPreviousVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getNumberOfVariables() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		// TODO Auto-generated method stub
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
	}

	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> hm) throws Exception {
		this.check(am,mat);
		return (am.getDualInternalVariableOperator(mat.getPs()));
	}

	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		//Transforms the deformation vector e into a tensor
		IMatrix def = am.expandTensor(e);
				
		//Calculates the eigen values and eigen vector associated to def
		IModal im = new IIIModal();
		im.setModalProblem(def, new IMatrix(def.getNumRow(),def.getNumCol()));
		im.setNumOfModes(3);
		im.setPrecision(0.00001);
		im.modalSolver();
		IVector eP = im.getEigenValues();
    	IMatrix Te = im.getEigenVectors();
		
		IMatrix defP = new IMatrix(3,3);
		defP.setElement(0, 0, eP.getElement(0));
		defP.setElement(1, 1, eP.getElement(1));
		defP.setElement(2, 2, eP.getElement(2));
		
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs(defP));
		Dlocal.mulTransposeBoth(Dlocal, Te);
		
		return Dlocal.mul(e);
		
		
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> vm) {
		// TODO Auto-generated method stub
		
	}
	
	private void check(AnalysisModel am, Material mat) throws Exception{
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error AnalysisModelNotValid: "+e.getLocalizedMessage());
		}catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error MaterialNotValid: "+e.getLocalizedMessage());
		}
	}

}
