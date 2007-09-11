/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.imodal.IIIModal;
import br.ufmg.dees.insane.util.imodal.IModal;

/**
 * @author insane
 *
 */
public class SmearedCrackingConstModel implements ConstitutiveModel {

	@Override
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void check(ContinuousPointModel am)
			throws ContinuousPointModelNotValid {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void check(Material mat) throws MaterialNotValid {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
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
	public void init(HashMap<Object, Object> previous,
			HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void init(HashMap<Object, Object> previous,
			HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public IMatrix mountC(AnalysisModel am, Material mat,
			HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat,
			HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCs(AnalysisModel am, Material mat,
			HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat,
			HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat,
			HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat,
			HashMap<Object, Object> cv) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am,
			Material mat, HashMap<Object, Object> cv,
			HashMap<Object, Object> previous) throws Exception {
		//Transform the deformation vector e into a tensor
		//IMatrix def = am.expandTensor(e);
		IMatrix def = new IMatrix(3,3);
		def.setElement(0, 0, e.getElement(0));
		def.setElement(0, 1, e.getElement(3));
		def.setElement(0, 2, e.getElement(4));
		def.setElement(1, 0, e.getElement(3));
		def.setElement(1, 1, e.getElement(2));
		def.setElement(1, 2, e.getElement(5));
		def.setElement(2, 0, e.getElement(3));
		def.setElement(2, 1, e.getElement(5));
		def.setElement(2, 2, e.getElement(2));
		
		//Calculates the eigen values and eigen vector associated to def
		IModal im = new IIIModal();
		im.setModalProblem(def, new IMatrix(def.getNumRow(),def.getNumCol()));
		im.setNumOfModes(3);
		im.setPrecision(0.00001);
		im.modalSolver();
		IVector eP = im.getEigenValues();
		IMatrix Te = im.getEigenVectors();
		
//		IMatrix defP = new IMatrix(3,3);
//		defP.setElement(0, 0, eP.getElement(0));
//		defP.setElement(1, 1, eP.getElement(1));
//		defP.setElement(2, 2, eP.getElement(2));
//		
//		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs(defP));
//		Dlocal.mulTransposeBoth(Dlocal, Te);
//		
//		return Dlocal.mul(e);
		
		return eP;
	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e,
			ContinuousPointModel am, Material mat, HashMap<Object, Object> cv)
			throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void update(HashMap<Object, Object> previous,
			HashMap<Object, Object> vm) {
		// TODO Auto-generated method stub
		
	}

}
