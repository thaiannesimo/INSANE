/**
 * 
 */
package br.ufmg.dees.insane.materialMedia.constitutiveModel;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.continuousPointModel.PlaneStressPoint;
import br.ufmg.dees.insane.materialMedia.material.BilinearDamage;
import br.ufmg.dees.insane.materialMedia.material.CarreiraIngraffea;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.xfem.IEigenvalueDecomposition;

/**
 * @author Carvalho, Alda Carolina
 * 20/10/2007.
 */
public class SmearedCrackingConstModel implements ConstitutiveModel,Serializable {

	private static final long serialVersionUID = 1L;

	/** The values of the strains in the local coordinate system.*/
	public static final String LOCAL_STRAINS = "LOCAL_STRAINS";

	/** The directions of the local coordinate system.*/
	public static final String LOCAL_DIRECTIONS = "LOCAL_DIRECTIONS";


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(AnalysisModel am) throws AnalysisModelNotValid {
		if (!(am instanceof PlaneStrain ||
				am instanceof PlaneStress ||
				am instanceof Axisymmetric ||
				am instanceof Solid)) {
			throw new AnalysisModelNotValid(this.getLabel()+" and "+am.getLabel());
		}

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#check(br.ufmg.dees.insane.analysisModel.AnalysisModel)
	 */
	public void check(ContinuousPointModel am) throws ContinuousPointModelNotValid {
		if (
				!(am instanceof PlaneStressPoint)
			) 
		{
				throw new ContinuousPointModelNotValid(this.getLabel()+" and "+am.getLabel());
		}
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
		return 2;
	}

	@Override
	public int getNumberOfVariables() {
		return 2;
	}

	@Override
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		cv.put(SmearedCrackingConstModel.LOCAL_STRAINS, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, new IMatrix(am.getNumberOfInternalVariables(), am.getNumberOfInternalVariables()));
		previous.put(SmearedCrackingConstModel.LOCAL_STRAINS, cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		previous.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS));

	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#init(java.util.HashMap, java.util.HashMap, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material)
	 */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel am, Material mat) {
	}
	
	@Override
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am,mat);
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs());
		return Dlocal;
	}

	@Override
	public IMatrix mountC(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs());
		return Dlocal;
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel#mountCs(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap)
	 */
	public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am,mat);
		IMatrix def = am.toTensor((IVector)cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs(def));
		IMatrix Te = (IMatrix)cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix A = new IMatrix(Dlocal);
		A.mulTransposeLeft(Te,Dlocal);
		IMatrix Dglobal = new IMatrix(A);
		Dglobal.mul(A,Te);
		return Dglobal;
	}

	@Override
	public IMatrix mountCs(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		IMatrix def = am.toTensor((IVector)cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs(def));
		IMatrix Te = (IMatrix)cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix A = new IMatrix(Dlocal);
		A.mulTransposeLeft(Te,Dlocal);
		IMatrix Dglobal = new IMatrix(A);
		Dglobal.mul(A,Te);
		return Dglobal;
	}

	@Override
	public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am,mat);
		IMatrix def = am.toTensor((IVector)cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPt(def));
		IMatrix Te = (IMatrix)cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix A = new IMatrix(Dlocal);
		A.mulTransposeLeft(Te,Dlocal);
		IMatrix Dglobal = new IMatrix(A);
		Dglobal.mul(A,Te);
		return Dglobal;
	}

	@Override
	public IMatrix mountCt(ContinuousPointModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		this.check(am);
		this.check(mat);
		IMatrix def = am.toTensor((IVector)cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPt(def));
		IMatrix Te = (IMatrix)cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS);
		IMatrix A = new IMatrix(Dlocal);
		A.mulTransposeLeft(Te,Dlocal);
		IMatrix Dglobal = new IMatrix(A);
		Dglobal.mul(A,Te);
		return Dglobal;
	}

	@Override

	public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		this.check(am,mat);
		//Transforms the deformation vector e into a tensor
		IMatrix def = am.toTensor(e);
		//Calculates the eigen values and eigen vector associated to def
//		IModal im = new IIIModal();
//		im.setModalProblem(def, new IMatrix(def.getNumRow(),def.getNumCol()));
//		im.setNumOfModes(3);
//		im.setPrecision(0.00001);
//		im.modalSolver();
		
		IMatrix d = new IMatrix(2,2);
		d.setElement(0, 0, def.getElement(0, 0));
		d.setElement(1, 1, def.getElement(1,1));
		IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(d);
		IVector eP = new IVector (ievd.getRealEigenvalues());
		
		IMatrix aux = ievd.getV();
		IMatrix Te = new IMatrix(3,3);
		Te.setElement(0, 0, aux.getElement(0, 0));
		Te.setElement(1, 0, aux.getElement(1, 0));
		Te.setElement(0, 1, aux.getElement(0, 1));
		Te.setElement(1, 1, aux.getElement(1, 1));
		
		IVector defP = new IVector(3);
		defP.setElement(0, eP.getElement(0));
		defP.setElement(1, eP.getElement(1));
		defP.setElement(2, 0.0);
		
		
		cv.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, Te);
		cv.put(SmearedCrackingConstModel.LOCAL_STRAINS, defP);

		IMatrix Dlocal = am.getDualInternalVariableOperator(mat.getPs(am.toTensor(defP)));
		IMatrix A = new IMatrix(Dlocal);
		A.mulTransposeLeft(Te,Dlocal);
		IMatrix Dglobal = new IMatrix(A);
		Dglobal.mul(A,Te);
		 //calculates the Vector Stress
		IVector T = new IVector(e);
		T.mul(e, Dglobal);
		return T;

	}

	@Override
	public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> pr) throws Exception {
		//TODO Auto-generated method stub
		return null;
	}

	@Override
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SmearedCrackingConstModel.LOCAL_STRAINS, cv.get(SmearedCrackingConstModel.LOCAL_STRAINS));
		previous.put(SmearedCrackingConstModel.LOCAL_DIRECTIONS, cv.get(SmearedCrackingConstModel.LOCAL_DIRECTIONS));
	}

	private void check(AnalysisModel am , Material mat) throws Exception{
		try {
			this.check(am);
			this.check(mat);
		} catch (AnalysisModelNotValid e) {
			e.printStackTrace();
			throw new Exception("Error Analysis Model Not Valid: "+e.getLocalizedMessage());
		}catch (MaterialNotValid e) {
			e.printStackTrace();
			throw new Exception("Error Material Not Valid: "+e.getLocalizedMessage());
		}
	}

}
