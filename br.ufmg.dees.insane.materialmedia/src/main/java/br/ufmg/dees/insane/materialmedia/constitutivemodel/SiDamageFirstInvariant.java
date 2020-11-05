package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

import java.io.Serializable;
import java.util.HashMap;

public class SiDamageFirstInvariant extends ScalarDamageConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private static final double tol = 0.0000000001;
	
	public SiDamageFirstInvariant() {
		
	}
	
	public String getLabel() {
		return SiDamageFirstInvariant.class.getSimpleName();
	}
	
	public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> mp) throws Exception {
		this.check(am, mat);
		IMatrix ds = am.getDualInternalVariablesOperator(mat.getPs());
		return ds;
	}
	 
	 public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		 
		 double dwde = (Double) cv.get(ScalarDamageConstitutiveModel.TDAMAGE);
		 double eqvStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		 IVector stress = am.getDualInternalVariablesOperator(mat.getPs()).mul(((IVector) cv.get(ScalarDamageConstitutiveModel.STRAINS)));
		 
		 IMatrix aux1 = new IMatrix(3,1);
		 IMatrix aux2 = stress.toMatrix();
		 aux2.transpose();
		 
		 aux1.setElement(0,0,1);
		 aux1.setElement(1,0,1);
		 
		 aux1.mul(aux2);
		 
		/* IMatrix aux1 = am.getDualInternalVariablesOperator(mat.getPs());
		 IVector aux2 = (IVector) cv.get(ScalarDamageConstitutiveModel.STRAINS);   
		 
		 IMatrix aux3 = new IMatrix(3,3);
		 aux3.setElement(0,0,aux2.getElement(0));
		 aux3.setElement(1,0,aux2.getElement(0));
		 aux3.setElement(0,1,aux2.getElement(1));
		 aux3.setElement(1,1,aux2.getElement(1));
		 aux3.setElement(0,2,aux2.getElement(2));
		 aux3.setElement(1,2,aux2.getElement(2));
		 aux3.transpose();
		 aux1.mul(aux3);*/
		 
		 if (dwde > 0.0) {
		      aux1.scale(dwde);
		      /*if (eqvStrain > 0.0) {
		        aux1.scale(eqvStrain);
		      } else {
		        aux1.scale(0.0);
		      }*/
		    } else {
		      aux1.scale(0.0);
		    }
		 
		 IMatrix dS = mountCs(am, mat, cv);
         aux1.scale(-1.0);
	     dS.add(aux1);

   	     return dS;
	}
	 
	  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
		 // Local secant matrix
		 IMatrix dSl = am.getDualInternalVariablesOperator(mat.getPs());
		 dSl.scale((1.0 - (Double) cv.get(ScalarDamageConstitutiveModel.SDAMAGE)));
		 return dSl;
	  }
	  
	  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		    IMatrix strain = am.getActiveInternalVariablesTensor(e);
		    
		    // IVector eigenvalues = am.getPrincipalValues(e);
		  
		    cv.put(ScalarDamageConstitutiveModel.STRAINS, e);

		    double eqvStrain = this.getEquivalentStrain(strain);
		    cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, eqvStrain);

		    // Computing the history variable.
		    double preMaxStrain = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);
		    double curEqvS = eqvStrain;
		    if (preMaxStrain <= curEqvS) {
		      cv.put(ScalarDamageConstitutiveModel.KAPPA, curEqvS);
		    } else {
		      cv.put(ScalarDamageConstitutiveModel.KAPPA, preMaxStrain);
		    }

		    this.unLoadLaw(strain, am, mat, cv, previous);

		    IMatrix dCs = mountCs(am, mat, cv);
		    IVector res = dCs.mul(e);
		    return res;
		  }
	  
	  protected void unLoadLaw(IMatrix eigenvalues, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		    double curEqvStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		    double curSDamage = 0.0;
		    double curTDamage = 0.0;
		    double prevSDamage = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);

		    double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);
		    double kcur = (Double) cv.get(ScalarDamageConstitutiveModel.KAPPA);
		    double kprev = (Double) previous.get(ScalarDamageConstitutiveModel.KAPPA);

		    double f = curEqvStrain - kcur;
		    double kp = kcur - kprev;
		    double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

		    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
		      // Elastic behavior
		      curSDamage = 0.0;
		      curTDamage = 0.0;
		    } else if (Math.abs(f) <= tol && kp >= -tol && Math.abs(fp) <= tol || Math.abs(f) <= tol  && kp >= -tol && fp > tol) {
		      // Loading with damage
		      curSDamage = ((ExponentialDamage) mat).getDamage(curEqvStrain);
		      curTDamage = ((ExponentialDamage) mat).getInelasticModulus(curEqvStrain);
		    } else if (f <= tol && Math.abs(kp) <= tol && fp < -tol) {
		      // Unloading
		      curSDamage = prevSDamage;
		      curTDamage = 0.0;
		    } else if (f <= tol && Math.abs(kp) <= tol && fp > tol && Math.abs(kcur - k0) > tol) {
		      // Reloading
		      curSDamage = prevSDamage;
		      curTDamage = 0.0;
		    } else {
		      System.out.println("Tilt");
		    }

		    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, f);
		    cv.put(ScalarDamageConstitutiveModel.SDAMAGE, curSDamage);
		    cv.put(ScalarDamageConstitutiveModel.TDAMAGE, curTDamage);
		  }
	  
	  public double getEquivalentStrain(IMatrix e) {
		    double es = 0.0;
		    for (int i = 0; i < e.getNumCol(); i++) {
		      double aux = e.getElement(i, i);
		      es = es + aux;
		    }

		    return es;
		  }
	  
	  @Override
	  public int getNumberOfPreviousVariables() {
	    return 6;
	  }

	  @Override
	  public int getNumberOfVariables() {
	    return 6;
	  }

	  @Override
	  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
	    int nIv = am.getNumberOfInternalVariables();

	    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIv, nIv));
	    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, new IMatrix(nIv, nIv));
	    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, 0.0);

	    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, ((ExponentialDamage) mat).getDamage(0.0));
	    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, ((ExponentialDamage) mat).getInelasticModulus(0.0));

	    double k0 = ((ExponentialDamage) mat).getMaterialValues(ExponentialDamage.KAPPA_0);

	    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, 0.0);
	    previous.put(ScalarDamageConstitutiveModel.KAPPA, k0);

	    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIv, nIv));
	    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, new IMatrix(nIv, nIv));
	    cv.put(ScalarDamageConstitutiveModel.STRAINS, new IVector(nIv));
	    cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, 0.0);
	    cv.put(ScalarDamageConstitutiveModel.SDAMAGE, 0.0);
	    cv.put(ScalarDamageConstitutiveModel.TDAMAGE, 0.0);

	    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, 0.0);
	    cv.put(ScalarDamageConstitutiveModel.KAPPA, k0);
	  }

	  @Override
	  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
	    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS));
	    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN));
	    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, cv.get(ScalarDamageConstitutiveModel.SDAMAGE));
	    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, cv.get(ScalarDamageConstitutiveModel.TDAMAGE));
	    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, cv.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));
	    previous.put(ScalarDamageConstitutiveModel.KAPPA, cv.get(ScalarDamageConstitutiveModel.KAPPA));
	  }
	  
	  public void check(AnalysisModel am, Material mat) throws Exception {
		    try {
		      this.check(am);
		      this.check(mat);
		    } catch (AnalysisModelNotValid e) {
		      e.printStackTrace();
		      // System.exit(0);
		      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		    } catch (MaterialNotValid e) {
		      e.printStackTrace();
		      // System.exit(0);
		      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
		    }
		  }

		  @Override
		  public void check(AnalysisModel am) throws AnalysisModelNotValid {
		    if (!(this.isCombinable(am))) {
		      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
		    }
		  }

		  @Override
		  public void check(Material mat) throws MaterialNotValid {
		    if (!(mat instanceof ExponentialDamage)) {
		      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
		    }
		  }

		  @Override
		  public boolean isCombinable(AnalysisModel am) {
		    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof Axisymmetric) {
		      return true;
		    }
		    return true;
		  }
}
