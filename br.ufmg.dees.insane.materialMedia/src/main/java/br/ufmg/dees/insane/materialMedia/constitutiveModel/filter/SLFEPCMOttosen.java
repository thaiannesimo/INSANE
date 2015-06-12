 /* INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.materialMedia.constitutiveModel.filter;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.Ottosen;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.Hardenable;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents a ElastoPlastic VonMises constitutive model.
 * @author Danilo Bento Oliveira
 * @since 29/05/2015
 */
public class SLFEPCMOttosen extends ElastoPlasticConstitutiveModelFilter implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR";
	
	/** The transformation matrix. */
//	public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

	/** The strain eigenvalues matrix. */
//	public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";
	
	private int numHardeningInternalVar = 1;
	
	/** Constructs this Constitutive Model. */
	public SLFEPCMOttosen() {

	}

	/** {@inheritDoc} */
	public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor m = this.getInelasticGrad(am, mat, cv); // m = stress based
		Tensor mb = this.getElasticTensor(am, mat, cv).ijklDOTkl(m); // mb = strain based
		mb.scale(-1.0);
		return mb;
	}

	/** {@inheritDoc} */
	public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor n = this.getInelasticGrad(am, mat, cv); // n = stress based
		Tensor nb = this.getElasticTensor(am, mat, cv).ijklDOTkl(n); // nb = strain based
		return nb;
	}

	/**
	 * Returns the K parameter of this Material.
	 * 
	 * @return The K parameter.
	 */
	public double getK(Material mat, HashMap<Object, Object> cv) {
		double K = 0.1;
		K = mat.getMaterialValues(Ottosen.F_CTM) / mat.getMaterialValues(Ottosen.F_CM);
		return K;
	}
	
	public double geta(Material mat, HashMap<Object, Object> cv) {
		double a = 0.0;
		a = 1.0 / (9.0 * Math.pow(this.getK(mat, cv), 1.4));
		return a;
	}
	
	public double getb(Material mat, HashMap<Object, Object> cv) {
		double b = 0.0;
		b = 1.0 / (3.7 * Math.pow(this.getK(mat, cv), 1.1));
		return b;
	}
	
	public double getc1(Material mat, HashMap<Object, Object> cv) {
		double c1 = 0.0;
		c1 = 1.0 / (0.7 * Math.pow(this.getK(mat, cv), 0.9));
		return c1;
	}
	
	public double getc2(Material mat, HashMap<Object, Object> cv) {
		double c2 = 0.0;
		c2 = 1.0  - (6.8  * Math.pow(this.getK(mat, cv) - 0.07, 2));
		return c2;
	}
	
	/**
	 * Associated plasticity the inelastic gradient n=m.
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @return tensor
	 */
	private Tensor getInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// df/ds -> see page 191 book:
		// "Computational Methods for Plasticity: Theory and Applications" -
		// authors: Souza Neto; Peric; Owen
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			
			Tensor dfdI1 = this.getdfdI1(am, mat, cv);
			Tensor aux = dfdI1.add2(this.getdfdJ2(am, mat, cv));
			Tensor aux2 = aux.add2(this.getdfdJ3(am, mat, cv));
			return aux2;
		/*	double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double cos = this.getcos3Theta(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = this.geta(mat, cv);
			double b = this.getb(mat, cv);
			double h = 2.0 * Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))); 
			double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.sin(Math.acos(cos)) * Math.pow(j2, 2.5));
			double dOdj3 = - Math.sqrt(3.0) / (2.0 * Math.sin(Math.acos(cos)) * Math.pow(j2, 1.5));
			double dfdj2 = (a + (sy + q) * (lambda / Math.sqrt(j2) + DLambdaDO * dOdj2 * Math.sqrt(j2))) / h;
			double dfdI1 = ((sy + q) * b) / h;
			double dfdj3 = - ((sy + q) * DLambdaDO * dOdj3 * Math.sqrt(j2)) / h;
		
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			Tensor e = d.scale( - 2.0 * j2 / 3.0);
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor t = s.ikDOTkj(s);
			s.scale2(dfdj2);
			t.add(e);
			t.scale(dfdj3);
			Tensor f = new Tensor(2);
			f.getTensor().setIdentity();
			f.scale(dfdI1);
			t.add2(f);
			s.add2(t);
			return s;*/
		}
		return sig;
	}
	
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// strain based
		Tensor m = this.getInelasticGrad(am, mat, cv);
		Tensor n = this.getInelasticGrad(am, mat, cv);
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

		Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

		Tensor h = new Tensor(0);
		double alpha = ((IVector) cv.get(SLFEPCMOttosen.ALPHA)).getElement(0);
		double hsModulus = ((Hardenable) mat).getInelasticModulus(alpha);
		double dfdq = this.getYieldGradInternalVar(am, mat, cv, null).getElement(0);
		h.setElement(0, 0, hsModulus * dfdq);

		h.add(dH);
		if (hsModulus < 0.0) {
			h.scale(-1.0);
		}

		if (h.getElement(0, 0) != 0) {
			h.setElement(0, 0, 1.0 / h.getElement(0, 0));
		} else {
			h.setElement(0, 0, 0.0);
		}
		return h;
	}

	/**
	 * @param cv cv.
	 * @return I1.
	 */
	private double getI1(HashMap<Object, Object> cv) {
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double I1 = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		return I1;
	}
	
	/**
	 * @param cv cv.
	 * @return dfdi1.
	 */
	private Tensor getdfdI1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double lambda = this.getLambda(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = this.geta(mat, cv);
			double b = this.getb(mat, cv);
			double h = 2.0 * Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))); 
			double dfdI1 = ((sy + q) * b) / h;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			Tensor aux = d.scale2(dfdI1);
			return aux;
				}
		return sig;
	}
	
	/**
	 * @param cv cv.
	 * @return j2.
	 */
	private double getJ2(HashMap<Object, Object> cv) {
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, -(1.0 / 3.0) * tr);
		aux.setElement(1, 1, -(1.0 / 3.0) * tr);
		aux.setElement(2, 2, -(1.0 / 3.0) * tr);
		Tensor s = sig.add2(aux);
		Tensor fi = s.ijDOTij(s);
		fi.scale(1.0 / 2.0);
		return fi.getElement(0, 0);
	}

	/**
	 * @param cv cv.
	 * @return dfdj2.
	 */
	private Tensor getdfdJ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = this.geta(mat, cv);
			double b = this.getb(mat, cv);
			double h = 2.0 * Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))); 
			double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
			double dfdj2 = (a + (sy + q) * (lambda / Math.sqrt(j2) + DLambdaDO * dOdj2 * Math.sqrt(j2))) / h;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor aux = s.scale2(dfdj2);
			return aux;
				}
		return sig;
	}
	
	/**
	 * @param cv cv.
	 * @return j3.
	 */
	private double getJ3(HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, -(1.0 / 3.0) * tr);
		aux.setElement(1, 1, -(1.0 / 3.0) * tr);
		aux.setElement(2, 2, -(1.0 / 3.0) * tr);
		Tensor s = sig.add2(aux);
		Tensor fi = s.ikDOTkj(s);
		Tensor J3 =  s.ijDOTij(fi);
		J3.scale(1.0 / 3.0);
		return J3.getElement(0, 0);

	}
	
	/**
	 * @param cv cv.
	 * @return dfdj3.
	 */
	private Tensor getdfdJ3(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = this.geta(mat, cv);
			double b = this.getb(mat, cv);
			double h = 2.0 * Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))); 
			double dOdj3 = - Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
			double dfdj3 = - ((sy + q) * DLambdaDO * dOdj3 * Math.sqrt(j2)) / h;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor f = new Tensor(2);
			f.getTensor().setIdentity();
			Tensor t = s.ikDOTkj(s).add2(f.scale( - 2.0 * j2 / 3.0));
			Tensor aux = t.scale2(dfdj3);
			return aux;
				}
		return sig;
	}
	
	/**
	 * @param cv cv.
	 * @return cos(3Theta).
	 */
	private double getcos3Theta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		double j2 = this.getJ2(cv);
		double j3 = this.getJ3(cv);
		double cos = (3.0 * Math.sqrt(3.0) * j3 ) / ( 2.0 * Math.pow (j2 , 1.5));
		return cos;
		
	}
	/**
	 * @param cv cv.
	 * @return lamda.
	 */
	private double getLambda(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double lambda = 0.0;
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
		double c1 = this.getc1(mat, cv);
		double c2 = this.getc2(mat, cv);
		double cos = this.getcos3Theta(am, mat, cv);
		
		if (cos < 0) {
			lambda = c1 * Math.cos(Math.PI / 3.0 - (Math.acos(-c2*cos)) / 3.0);
		} else {
			lambda = c1 * Math.cos( (Math.acos(c2*cos)) / 3.0);
		}
		return lambda;
		}
		return lambda;
	}
	
	/**
	 * @param cv cv.
	 * @return dlamdadj2.
	 */
	private double getDLambdaDTheta(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double dlamdadO = 0.0;
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
		double c1 = this.getc1(mat, cv);
		double c2 = this.getc2(mat, cv);
		double cos = this.getcos3Theta(am, mat, cv);
		if (cos < 0) {
			dlamdadO = -(c1*c2 * Math.sin(Math.PI / 3.0 - (Math.acos(-c2*cos)) / 3.0)) / (Math.sin(Math.acos(-c2*cos)));
		} else {
			dlamdadO = -(c1*c2 * Math.sin( (Math.acos(c2*cos)) / 3.0) / (Math.sin(Math.acos(-c2*cos))));
		}
		return dlamdadO;
		}
		return dlamdadO;
	}
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel=.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return yielding function
	 */
	public double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double j2 = this.getJ2(cv);
		double I1 = this.getI1(cv);
		double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
		double sy = mat.getMaterialValues(Ottosen.YIELDING);
		double a = this.geta(mat, cv);
		double b = this.getb(mat, cv);
		double lambda = this.getLambda(am, mat, cv);
		double phi = Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))) - (sy + q);
		return phi;
	}


	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector.
	 */
	public IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector q = new IVector(1);
		double alpha = ((IVector) cv.get(SLFEPCMOttosen.ALPHA)).getElement(0);
		double h = ((Hardenable) mat).getInelasticModulus(alpha);
		double kappa = alpha * h;
		q.setElement(0, kappa);
		return q;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	public IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double dGamma = (Double) cv.get(SLFEPCMOttosen.PLASTIC_MULTIPLIER);
		IVector fYG = this.getYieldGrad(am, mat, cv, previous);
		fYG.scale(dGamma);

		IVector pPS = am.getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMOttosen.PLASTIC_STRAIN)).getTensor());
		IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMOttosen.PLASTIC_STRAIN)).getTensor());
		cPS = cPS.scale2(-1.0);

		IVector pAlpha = (IVector) previous.get(SLFEPCMOttosen.ALPHA);
		IVector cAlpha = (IVector) cv.get(SLFEPCMOttosen.ALPHA);
		cAlpha = cAlpha.scale2(-1.0);

		int size = am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables();

		IVector vPPS = new IVector(size);
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			vPPS.setElement(i, pPS.getElement(i));
		}
		for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
			vPPS.setElement(i, pAlpha.getElement(i - am.getNumberOfInternalVariables()));
		}

		IVector vCPS = new IVector(size);
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			vCPS.setElement(i, cPS.getElement(i));
		}
		for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
			vCPS.setElement(i, cAlpha.getElement(i - am.getNumberOfInternalVariables()));
		}

		IVector r = new IVector(fYG.getSize());
		IVector aux1 = vCPS.add2(vPPS);
		r = aux1.add2(fYG);

		return r;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	public IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector dfds = this.getYieldGradStress(am, mat, cv, previous);
		IVector dfdq = this.getYieldGradInternalVar(am, mat, cv, previous);
		int size = dfds.getSize() + dfdq.getSize();
		IVector fYG = new IVector(size);
		for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
			fYG.setElement(i, dfds.getElement(i));
		}
		for (int i = dfds.getSize(); i < fYG.getSize(); i++) {
			fYG.setElement(i, dfdq.getElement(i - dfds.getSize()));
		}
		return fYG;
	}
//*//
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor t = this.getInelasticGrad(am, mat, cv);
		IVector r = am.getActiveInternalVariablesVector(t.getTensor());
		return r;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	public IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// df/dq = 1.0 -> see book "Computational Methods for Plasticity: Theory and Applications" -
		// authors: Souza Neto; Peric; Owen page 204
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
		IVector fYGIV = new IVector(1);
		double I1 = this.getI1(cv);
		double j2 = this.getJ2(cv);
		double lambda = this.getLambda(am, mat, cv);
		double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
		double sy = mat.getMaterialValues(Ottosen.YIELDING);
		double a = this.geta(mat, cv);
		double b = this.getb(mat, cv);
		double h = 2.0 * Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))); 
		double f = 1.0 - ((lambda * Math.sqrt(j2) + b * I1 ) / h);
		fYGIV.setElement(0, f);
		return fYGIV;}
		IVector aux = new IVector(1);
		aux.setElement(0,1.0);
		return aux;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	public IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
		if (this.getNumHardeningInternalVariables() != 0) {
			double alpha = ((IVector) cv.get(SLFEPCMOttosen.ALPHA)).getElement(0);
			double h = ((Hardenable) mat).getInelasticModulus(alpha);
			d.setElement(0, 0, h);
		}
		return d;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	public IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol();

		IMatrix heissian = new IMatrix(size, size);
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double value = compliance.getElement(i, j);
				heissian.setElement(i, j, value);
			}
		}
		IMatrix aux = d.inverse();

		for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
			for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
				double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
				heissian.setElement(i, j, value);
			}
		}

		return heissian;
	}

	@Override
	public Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) {
		Tensor dep = new Tensor(2);
		dep.setTensor(am.getActiveInternalVariablesTensor(vector));
		return dep;
	}

	@Override
	public IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) {
		int size = am.getNumberOfInternalVariables();
		IVector dalpha = new IVector(getNumHardeningInternalVariables());
		for (int i = size; i < vector.getSize(); i++) {
			dalpha.setElement(i - size, vector.getElement(i));
		}
		return dalpha;
	}

	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		
		/*Tensor stressEigenvalues = new Tensor(2);
		
			Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR));
			//am.getDualInternalVariablesOperator(sig.getTensor());
			IMatrix aux = new IMatrix (3, 3);
			aux.setElement(0, 0, sig.getElement(0, 0));
			aux.setElement(0, 1, sig.getElement(1, 0));
			aux.setElement(0, 2, sig.getElement(2, 0));
			aux.setElement(1, 0, sig.getElement(1, 0));
			aux.setElement(1, 1, sig.getElement(1, 1));
			aux.setElement(1, 2, sig.getElement(1, 2));
			aux.setElement(2, 0, sig.getElement(2, 0));
			aux.setElement(2, 1, sig.getElement(2, 1));
			aux.setElement(2, 2, sig.getElement(2, 2));
						
			IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
			IMatrix values = ievd.getD();

			stressEigenvalues = new Tensor(2);
			stressEigenvalues.setTensor(values);
			cv.put(SLFEPCMOttosen.STRESS_EIGENVALUES, sig);

			IMatrix eigenvectors = new IMatrix(ievd.getV());
			eigenvectors.transpose();
			IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
			transMatrix.setIdentity();
			cv.put(SLFEPCMOttosen.TRANSFORMATION_MATRIX, transMatrix);*/
		}

	/**
	 * The method computes the unload law.
	 * @param e strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	public int getNumberOfVariables() {
		return 6;
	}

	/**
	 * @return Return the number of hardening internal variables.
	 */
	public int getNumHardeningInternalVariables() {
		return numHardeningInternalVar;
	}

	/**
	 * Returns the constitutive variables labels.
	 * 
	 * @return Returns the constitutive variables labels.
	 */
	public String[] getConstitutiveVariablesLabels() {
		String[] labels = new String[3];
		labels[0] = "Alpha";
		labels[1] = "q";
		labels[2] = "Plastic_Multiplier";
		return labels;
	}

	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		IVector aux = new IVector(getNumHardeningInternalVariables());
		previous.put(SLFEPCMOttosen.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		previous.put(SLFEPCMOttosen.STRESS_TENSOR, new Tensor(2));
		previous.put(SLFEPCMOttosen.PLASTIC_STRAIN, new Tensor(2));
		previous.put(SLFEPCMOttosen.INTERNAL_VARIABLES, aux);
		previous.put(SLFEPCMOttosen.ALPHA, aux);
		previous.put(SLFEPCMOttosen.PLASTIC_MULTIPLIER, 0.0);
		previous.put(SLFEPCMOttosen.LOADING_FUNCTION, new Double(0.0));
		double k0 = ((Ottosen) mat).getMaterialValues(Ottosen.YIELDING);
		previous.put(SLFEPCMOttosen.KAPPA, k0);
		//previous.put(SLFEPCMOttosen.STRESS_EIGENVALUES, new Tensor(2));
		//previous.put(SLFEPCMOttosen.TRANSFORMATION_MATRIX, new IMatrix(3, 3));
		
		cv.put(SLFEPCMOttosen.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SLFEPCMOttosen.STRESS_TENSOR, new Tensor(2));
		cv.put(SLFEPCMOttosen.PLASTIC_STRAIN, new Tensor(2));
		cv.put(SLFEPCMOttosen.INTERNAL_VARIABLES, aux);
		cv.put(SLFEPCMOttosen.ALPHA, aux);
		cv.put(SLFEPCMOttosen.PLASTIC_MULTIPLIER, 0.0);
		cv.put(SLFEPCMOttosen.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFEPCMOttosen.KAPPA, k0);
		//cv.put(SLFEPCMOttosen.STRESS_EIGENVALUES, new Tensor(2));
		//cv.put(SLFEPCMOttosen.TRANSFORMATION_MATRIX, new IMatrix(3, 3));
		
		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
		cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
	}

	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCMOttosen.LOADING_FUNCTION, cv.get(SLFEPCMOttosen.LOADING_FUNCTION));
		previous.put(SLFEPCMOttosen.KAPPA, cv.get(SLFEPCMOttosen.KAPPA));
		previous.put(SLFEPCMOttosen.PLASTIC_MULTIPLIER, cv.get(SLFEPCMOttosen.PLASTIC_MULTIPLIER));
		previous.put(SLFEPCMOttosen.ALPHA, cv.get(SLFEPCMOttosen.ALPHA));
		previous.put(SLFEPCMOttosen.INTERNAL_VARIABLES, cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES));
		previous.put(SLFEPCMOttosen.PLASTIC_STRAIN, new Tensor((Tensor) cv.get(SLFEPCMOttosen.PLASTIC_STRAIN)));
		previous.put(SLFEPCMOttosen.STRESS_TENSOR, new Tensor((Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR)));
		previous.put(SLFEPCMOttosen.TOTAL_STRAIN_VECTOR, new IVector((IVector) cv.get(SLFEPCMOttosen.TOTAL_STRAIN_VECTOR)));
		//previous.put(SLFEPCMOttosen.STRESS_EIGENVALUES, cv.get(SLFEPCMOttosen.STRESS_EIGENVALUES));
		//previous.put(SLFEPCMOttosen.TRANSFORMATION_MATRIX, cv.get(SLFEPCMOttosen.TRANSFORMATION_MATRIX));
		
	}

	@Override
	public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat,
		HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return null;
	}

}