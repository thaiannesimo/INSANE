package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialmedia.material.LinearExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

import java.io.Serializable;
import java.util.HashMap;

public class SiDamageBimodularBehavior extends ScalarDamageConstitutiveModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private static final double tol = 0.0000000001;
	
	private static final String KAPPA_T = "KAPPA_T";
	
	private static final String KAPPA_C = "KAPPA_C";
	
	public SiDamageBimodularBehavior() {
		
	}
	
	public String getLabel() {
		return SiDamageBimodularBehavior.class.getSimpleName();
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
		 
		 if (dwde > 0.0) {
		      aux1.scale(dwde);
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
		    double curEqvS = eqvStrain;
		    
		    if(eqvStrain > 0) {
		    	double preMaxStrain = (Double) previous.get(SiDamageBimodularBehavior.KAPPA_T);
		    	if (preMaxStrain <= curEqvS) {
		    		cv.put(SiDamageBimodularBehavior.KAPPA_T, curEqvS);
		    	} else {
		    		cv.put(SiDamageBimodularBehavior.KAPPA_T, preMaxStrain);
		    	}
		    }else {
		    	double preMaxStrain = (Double) previous.get(SiDamageBimodularBehavior.KAPPA_C);
		    	if (Math.abs(preMaxStrain) <= Math.abs(curEqvS)) {
		    		cv.put(SiDamageBimodularBehavior.KAPPA_C, Math.abs(curEqvS));
		    	} else {
		    		cv.put(SiDamageBimodularBehavior.KAPPA_C, Math.abs(preMaxStrain));
		    	}
		    }

		    this.unLoadLaw(am, mat, cv, previous);

		    IMatrix dCs = mountCs(am, mat, cv);
		    IVector res = dCs.mul(e);
		    return res;
		  }
	  
	  protected void unLoadLaw(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		  
		    double curEqvStrain = (Double) cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN);
		    double curSDamage = 0.0;
		    double curTDamage = 0.0;
		    double prevSDamage = (Double) previous.get(ScalarDamageConstitutiveModel.SDAMAGE);
		    
		  if(curEqvStrain > 0) {
		    double k0 = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_T);
		    double kcur = (Double) cv.get(SiDamageBimodularBehavior.KAPPA_T);
		    double kprev = (Double) previous.get(SiDamageBimodularBehavior.KAPPA_T);

		    double f = curEqvStrain - kcur;
		    double kp = kcur - kprev;
		    double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

		    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
		      // Elastic behavior
		      curSDamage = 0.0;
		      curTDamage = 0.0;
		    } else if (f <= tol && kp >= -tol && Math.abs(fp) <= tol || Math.abs(f) <= tol  && kp >= -tol && fp > tol) {
		      // Loading with damage
		      curSDamage = ((LinearExponentialDamage) mat).getDamage(curEqvStrain);
		      curTDamage = ((LinearExponentialDamage) mat).getInelasticModulus(curEqvStrain);
		      //System.out.println(curEqvStrain);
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
		    
		  }else {
			  
			  	double k0 = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_C);
			    double kcur = (Double) cv.get(SiDamageBimodularBehavior.KAPPA_C);
			    double kprev = (Double) previous.get(SiDamageBimodularBehavior.KAPPA_C);

			    double f = Math.abs(curEqvStrain) - kcur;
			    double kp = kcur - kprev;
			    double fp = f - ((Double) previous.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));

			    if (f <= tol && Math.abs(kp) <= tol && fp >= -tol && Math.abs(kcur - k0) <= tol) {
			      // Elastic behavior
			      curSDamage = 0.0;
			      curTDamage = 0.0;
			    } else if (f <= tol && kp >= -tol && Math.abs(fp) <= tol || Math.abs(f) <= tol  && kp >= -tol && fp > tol) {
			      // Loading with damage
			      curSDamage = ((LinearExponentialDamage) mat).getDamage(curEqvStrain);
			      curTDamage = ((LinearExponentialDamage) mat).getInelasticModulus(curEqvStrain);
			      //System.out.println(curEqvStrain);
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
		  }
		    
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

	    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, ((LinearExponentialDamage) mat).getDamage(0.0));
	    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, ((LinearExponentialDamage) mat).getInelasticModulus(0.0));

	    double kt = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_T);
	    double kc = ((LinearExponentialDamage) mat).getMaterialValues(LinearExponentialDamage.KAPPA_C);

	    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, 0.0);
	    previous.put(SiDamageBimodularBehavior.KAPPA_T, kt);
	    previous.put(SiDamageBimodularBehavior.KAPPA_C, kc);

	    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, new IMatrix(nIv, nIv));
	    cv.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, new IMatrix(nIv, nIv));
	    cv.put(ScalarDamageConstitutiveModel.STRAINS, new IVector(nIv));
	    cv.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, 0.0);
	    cv.put(ScalarDamageConstitutiveModel.SDAMAGE, 0.0);
	    cv.put(ScalarDamageConstitutiveModel.TDAMAGE, 0.0);

	    cv.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, 0.0);
	    cv.put(SiDamageBimodularBehavior.KAPPA_T, kt);
	    cv.put(SiDamageBimodularBehavior.KAPPA_C, kc);
	  }

	  @Override
	  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
	    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVALUES));
	    previous.put(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS, cv.get(ScalarDamageConstitutiveModel.STRAIN_EIGENVECTORS));
	    previous.put(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN, cv.get(ScalarDamageConstitutiveModel.EQUIVALENT_STRAIN));
	    previous.put(ScalarDamageConstitutiveModel.SDAMAGE, cv.get(ScalarDamageConstitutiveModel.SDAMAGE));
	    previous.put(ScalarDamageConstitutiveModel.TDAMAGE, cv.get(ScalarDamageConstitutiveModel.TDAMAGE));
	    previous.put(ScalarDamageConstitutiveModel.LOADING_FUNCTION, cv.get(ScalarDamageConstitutiveModel.LOADING_FUNCTION));
	    previous.put(SiDamageBimodularBehavior.KAPPA_T, cv.get(SiDamageBimodularBehavior.KAPPA_T));
	    previous.put(SiDamageBimodularBehavior.KAPPA_C, cv.get(SiDamageBimodularBehavior.KAPPA_C));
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
		    if (!(mat instanceof LinearExponentialDamage)) {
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
