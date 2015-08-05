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
 * This class represents a ElastoPlastic Ottosen constitutive model.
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
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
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
	 * @return d2fd2i1.
	 */
	private Tensor getdf2dI12(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double lambda = this.getLambda(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double h = 8.0 * Math.pow((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5); 
			double df2d2I12 = -(Math.pow((sy + q) * b, 2.0)) / h;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			Tensor aux = d.scale2(df2d2I12);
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
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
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
	 * @return d2fd2j2.
	 */
	private Tensor getd2fdJ22(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double D2LDJ22 = this.getD2LambdaDJ22(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double h = 16.0 * Math.pow(j2* (a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5); 
			double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
			double d2fdj22 = 4.0 * Math.pow(j2, 1.5) * Math.pow(a, 2.0) + 3.0 * Math.sqrt(j2) *  Math.pow(a * lambda, 2.0) + 4.0 * Math.pow(j2, 2.5) * Math.pow(sy + q, 2.0) 
			+ 6.0 * j2 * a * (sy + q) * lambda -  4.0 * Math.pow(j2, 1.5) * Math.pow((sy + q), 2.0) * lambda * DLambdaDO * dOdj2 
			- 8.0 * Math.pow(j2, 3.0) * a * (sy + q) * D2LDJ22  + 2.0 * I1 * b * Math.pow((sy + q), 2.0) * lambda 
			- 8.0 * Math.pow(j2, 2.5) * Math.pow((sy + q), 2.0) * lambda * D2LDJ22 - 8.0 * I1* j2 * b * Math.pow((sy + q), 2.0) * D2LDJ22 
			- 8.0 * I1* j2 * b * Math.pow((sy + q), 2.0) * DLambdaDO * dOdj2;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor aux = s.scale2(-d2fdj22 / h);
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
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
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
	 * @return d2fd2j3.
	 */
	private Tensor getd2fdJ32(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double D2LDJ32 = this.getD2LambdaDJ32(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double h = (sy + q) * Math.sqrt(j2) / (4.0 * Math.pow(j2* (a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5)); 
			double dOdj3 = - Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
			double d2fdj32 = 2.0 * j2 * a * D2LDJ32 - Math.sqrt(j2) * (sy + q) * Math.pow(DLambdaDO * dOdj3, 2.0) + 2.0 * I1 * b * (sy +q) * D2LDJ32 + 2.0 * Math.sqrt(j2) * (sy +q) * lambda *  D2LDJ32;  
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor f = new Tensor(2);
			f.getTensor().setIdentity();
			Tensor t = s.ikDOTkj(s).add2(f.scale( - 2.0 * j2 / 3.0));
			Tensor aux = t.scale2(d2fdj32 * h);
			Tensor aux2 = aux.ikDOTkj(t);
			return aux2;
				}
		return sig;
	}
	
	/**
	 * @param cv cv.
	 * @return d2fdj2j3.
	 */
	private Tensor getd2fdJ2J3(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double D2LDJ2J3 = this.getD2LambdaDJ2J3(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double h = (sy + q) * Math.sqrt(j2) / (8.0 * Math.pow(j2* (a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5)); 
			double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
			double dOdj3 = - Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
			double d2fdj2j3 = (sy + q) * lambda *  DLambdaDO * dOdj3 + 4.0 * Math.pow(j2, 1.5) * D2LDJ2J3 - 2.0 * j2 * (sy + q) *  DLambdaDO * dOdj2 * DLambdaDO * dOdj3 + 4.0 * (sy + q) * lambda * D2LDJ2J3 + 2.0 * I1 * b * (sy + q) * DLambdaDO * dOdj3 * 4.0 * I1 * Math.sqrt(j2) * b * (sy + q) * D2LDJ2J3;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor f = new Tensor(2);
			f.getTensor().setIdentity();
			Tensor t = s.ikDOTkj(s).add2(f.scale( - 2.0 * j2 / 3.0));
			Tensor aux = t.scale2(d2fdj2j3 * h);
			return aux;
				}
		return sig;
	}
	
	/**
	 * @param cv cv.
	 * @return d2fdj2di1.
	 */
	private Tensor getdf2dj2dI1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);	
			double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double h = 4.0 * Math.pow((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5); 
			double df2dj2dI1 = -(sy + q) * b * ( 2.0 * a * Math.sqrt(j2) + (sy + q) * (lambda + 2.0 * j2 * DLambdaDO * dOdj2)) / h;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor aux = s.scale2(df2dj2dI1);
			return aux;
				}
		return sig;
	}
	
	/**
	 * @param cv cv.
	 * @return d2fdj3di1.
	 */
	private Tensor getdf2dj3dI1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);	
			double dOdj3 = - Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double h = 8.0 * Math.sqrt(j2) * Math.pow((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5); 
			double df2dj3dI1 = -Math.pow((sy + q), 2.0) * b * Math.sqrt(j2) *DLambdaDO * dOdj3 / h;
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor f = new Tensor(2);
			f.getTensor().setIdentity();
			Tensor t = s.ikDOTkj(s).add2(f.scale( - 2.0 * j2 / 3.0));
			Tensor aux = t.scale2(df2dj3dI1);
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
		if(cos > 1.0){
			cos = 1.0;
		}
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
		double c1 = ((Ottosen) mat).getc1();
		double c2 = ((Ottosen) mat).getc2();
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
		double c1 = ((Ottosen) mat).getc1();
		double c2 = ((Ottosen) mat).getc2();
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
	
	/**
	 * @param cv cv.
	 * @return D2LambdaD2j2.
	 */
	private double getD2LambdaDJ22(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double D2LambdaDJ22 = 0.0;
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double cos = this.getcos3Theta(am, mat, cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double c1 = ((Ottosen) mat).getc1();
			double c2 = ((Ottosen) mat).getc2();
			double a1 = (27.0 * Math.pow(c2 * j3, 2.0) * c1 * (2.0 * Math.sin(Math.pow(Math.acos(c2*cos) / 6.0 , 2.0)) - 1.0)) / (16.0 * Math.pow(j2, 5.0) - 108.0 * Math.pow(j2 * j3 * c2, 2.0));
			double a2 = (Math.sqrt(177147.0) * Math.pow(j3 * c2, 3.0) * c1 * Math.sin(Math.acos(c2*cos) / 3.0)) / (4.0 * Math.pow(j2, 6.5) * Math.pow(4.0 - (27.0 * Math.pow(j3*c2, 2.0)) / Math.pow(j2, 3.0), 1.5));
			double a3 = (Math.sqrt(675.0) * c1 * c2 * j3 * Math.sin(Math.acos(c2*cos) / 3.0)) / (4.0 * Math.pow(j2, 3.5) * Math.sqrt(4.0 - (27.0 * Math.pow(j3*c2, 2.0)) / Math.pow(j2, 3.0)));
			D2LambdaDJ22 = a1 + a2 + a3;  
			return D2LambdaDJ22;
			}
		return D2LambdaDJ22;
	}
	
	/**
	 * @param cv cv.
	 * @return D2LambdaD2j3.
	 */
	private double getD2LambdaDJ32(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double D2LambdaD2J3 = 0.0;
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double cos = this.getcos3Theta(am, mat, cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double c1 = ((Ottosen) mat).getc1();
			double c2 = ((Ottosen) mat).getc2();
			D2LambdaD2J3 = (3.0 * c1 * Math.pow(c2, 2.0) * Math.cos(Math.acos(c2*cos) / 3.0)) / (4.0 * Math.pow(j2, 3.0) - 27.0 * Math.pow(j3 * c2, 2.0)) + (Math.sqrt(2187.0) * j3 * c1 * Math.pow(c2, 3.0) * Math.sin(Math.acos(c2 * cos) / 3.0 )) / (Math.pow(j2, 4.5)*Math.pow(4.0 - (27.0 * Math.pow(j3*c2, 2.0)) / Math.pow(j2, 3.0), 1.5));  
			return D2LambdaD2J3;	 
			}
		return D2LambdaD2J3;
	}
	
	/**
	 * @param cv cv.
	 * @return D2LambdaDj2j3.
	 */
	private double getD2LambdaDJ2J3(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		double D2LambdaDj2j3 = 0.0;
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			double cos = this.getcos3Theta(am, mat, cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ3(cv);
			double c1 = ((Ottosen) mat).getc1();
			double c2 = ((Ottosen) mat).getc2();
			double a1 = (9.0 * Math.pow(c2, 2.0) * j3 * c1 * Math.cos(Math.acos(c2*cos) / 3.0)) / (8.0 * Math.pow(j2, 4.0) - 54.0 * j2 * Math.pow(j3 * c2, 2.0));
			double a2 = - (Math.sqrt(27.0) * c2 * c1 * Math.sin(Math.acos(c2*cos) / 3.0)) / (2.0 * Math.pow(j2, 2.5) * Math.sqrt(4.0 - (27.0 * Math.pow(j3*c2, 2.0)) / Math.pow(j2, 3.0)));
			double a3 = - (Math.sqrt(19683.0) * c1 * Math.pow(c2, 3.0)  * Math.pow(j3, 2.0) * Math.sin(Math.acos(c2*cos) / 3.0)) / (2.0 * Math.pow(j2, 5.5) * Math.pow(4.0 - (27.0 * Math.pow(j3*c2, 2.0)) / Math.pow(j2, 3.0), 1.5));
			D2LambdaDj2j3 = a1 + a2 + a3;  
			return D2LambdaDj2j3;
			}
		return D2LambdaDj2j3;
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
		double a = ((Ottosen) mat).geta();
		double b = ((Ottosen) mat).getb();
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
		double a = ((Ottosen) mat).geta();
		double b = ((Ottosen) mat).getb();
		double h = 2.0 * Math.sqrt((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1))); 
		double f = 1.0 - ((lambda * Math.sqrt(j2) + b * I1 ) / h);
		fYGIV.setElement(0, f);
		return fYGIV; 
		}
		IVector aux = new IVector(1);
		aux.setElement(0, 1.0);
		return aux;
	}
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	
	
	protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d2fds2 = new IMatrix(3, 3);
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {	
			
			Tensor D2fDI12 = this.getdf2dI12(am, mat, cv);
			Tensor D2fDJ22 = this.getd2fdJ22(am, mat, cv);
			Tensor D2fDJ32 = this.getd2fdJ32(am, mat, cv);
			Tensor D2fDI1DJ2 = this.getdf2dj2dI1(am, mat, cv);
			Tensor D2fDI1DJ3 = this.getdf2dj3dI1(am, mat, cv);
			Tensor D2fDJ2J3 = this.getd2fdJ2J3(am, mat, cv);
			
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			
			Tensor aux1 = D2fDI12.add2(D2fDI1DJ2.add2(D2fDI1DJ3));
			Tensor aux2 = D2fDJ2J3.add2(D2fDJ22.add2(D2fDI1DJ2));
			Tensor aux3 = aux2.ikDOTkj(s);
			Tensor aux4 = D2fDJ2J3.ikDOTkj(s);
			Tensor aux5 = D2fDI1DJ3.add2(D2fDJ32.add2(aux4));
			
			Tensor D2fDs2 = new Tensor(2);
			D2fDs2 = aux1.add2(aux3.add2(aux5));
			d2fds2.setElement(0, 0, D2fDs2.getElement(0, 0));
			d2fds2.setElement(0, 1, D2fDs2.getElement(1, 0));
			d2fds2.setElement(0, 2, D2fDs2.getElement(2, 0));
			d2fds2.setElement(1, 0, D2fDs2.getElement(1, 0));
			d2fds2.setElement(1, 1, D2fDs2.getElement(1, 1));
			d2fds2.setElement(1, 2, D2fDs2.getElement(1, 2));
			d2fds2.setElement(2, 0, D2fDs2.getElement(2, 0));
			d2fds2.setElement(2, 1, D2fDs2.getElement(2, 1));
			d2fds2.setElement(2, 2, D2fDs2.getElement(2, 2));
			return d2fds2;
		}
		return d2fds2;
	}

	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDQ2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d2fdq2 = new IMatrix(3, 3);
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
		
		double I1 = this.getI1(cv);
		double j2 = this.getJ2(cv);
		double lambda = this.getLambda(am, mat, cv);
		double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
		double sy = mat.getMaterialValues(Ottosen.YIELDING);
		double a = ((Ottosen) mat).geta();
		double b = ((Ottosen) mat).getb();
		double h = 4.0 * Math.pow((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5); 
		double f = - Math.pow((lambda * Math.sqrt(j2) + b * I1 ), 2.0) / h;
		d2fdq2.setElement(0, 0, f);
		d2fdq2.setElement(1, 1, f);
		d2fdq2.setElement(2, 2, f);
		return d2fdq2; 
		}
		return d2fdq2;
	}
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDQDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		
		IMatrix d2fdqds = new IMatrix(3, 3);
		Tensor sig = (Tensor) cv.get(SLFEPCMOttosen.STRESS_TENSOR);
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {	
			double I1 = this.getI1(cv);
			double j2 = this.getJ2(cv);
			double j3 = this.getJ2(cv);
			double lambda = this.getLambda(am, mat, cv);
			double DLambdaDO = this.getDLambdaDTheta(am, mat, cv);
			double q = ((IVector) cv.get(SLFEPCMOttosen.INTERNAL_VARIABLES)).getElement(0);
			double sy = mat.getMaterialValues(Ottosen.YIELDING);
			double a = ((Ottosen) mat).geta();
			double b = ((Ottosen) mat).getb();
			double dOdj2 = (3.0 * Math.sqrt(3.0) * j3) / (4.0 * Math.pow(j2, 2.5));
			double dOdj3 = - Math.sqrt(3.0) / (2.0 * Math.pow(j2, 1.5));
			double h = 4.0 * Math.pow((a * j2 + (sy + q) * (lambda * Math.sqrt(j2) + b * I1)), 1.5);
			
			double dqdI1 = b * (2.0 * j2 * a + Math.sqrt(j2) * (sy + q) * lambda + I1 * b * (sy + q)) / h;
			double dqdJ2 = (Math.sqrt(j2)*(sy + q)*Math.pow(lambda, 2.0) + 4.0 * Math.pow(j2, 2.0) * DLambdaDO * dOdj2 + I1 * b * (sy + q) * lambda - 2.0 * I1 * Math.sqrt(j2) * a * b +
			2.0 * Math.pow(j2, 1.5) * (sy + q) * DLambdaDO * dOdj2 * lambda + 2.0 * I1 * j2 * b * (sy + q) * DLambdaDO * dOdj2) / 2.0 * h; 
			double dqdJ3 = (Math.sqrt(j2)* DLambdaDO * dOdj3)*(2.0 * j2 * a + Math.sqrt(j2) * (sy + q) * lambda + I1 * b * (sy + q)) / h; 
					
			Tensor d = new Tensor(2);
			d.getTensor().setIdentity();
			d.scale(-(1.0 / 3.0) * trSig);
			Tensor s = sig.add2(d);
			Tensor f = new Tensor(2);
			f.getTensor().setIdentity();
			Tensor t = s.ikDOTkj(s).add2(f.scale( - 2.0 * j2 / 3.0));
			Tensor g = new Tensor(2);
			g.getTensor().setIdentity();

			Tensor aux1 = g.scale2(dqdI1);
			Tensor aux2 = s.scale2(dqdJ2);
			Tensor aux3 = t.scale2(dqdJ3);
			aux1.add2(aux2.add2(aux3));
			
			d2fdqds.setElement(0, 0, aux1.getElement(0, 0));
			d2fdqds.setElement(0, 1, aux1.getElement(0, 1));
			d2fdqds.setElement(0, 2, aux1.getElement(0, 2));
			d2fdqds.setElement(1, 0, aux1.getElement(1, 0));
			d2fdqds.setElement(1, 1, aux1.getElement(1, 1));
			d2fdqds.setElement(1, 2, aux1.getElement(1, 2));
			d2fdqds.setElement(2, 0, aux1.getElement(2, 0));
			d2fdqds.setElement(2, 1, aux1.getElement(2, 1));
			d2fdqds.setElement(2, 2, aux1.getElement(2, 2));
			return d2fdqds;
		}
		return d2fdqds;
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
	public IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// compliance is the matrix that applied to the stress vector, returns the strain vector
		// for plane stress:
		//
		// |     Exx    |   | (1/E)   -(Nu/E)   0  | |Sxx|
		// |     Eyy    | = |-(Nu/E)   (1/E)    0  |*|Syy|
		// |Gamxy = 2Exy|   |   0        0    (1/G)| |Sxy|
		//
		IMatrix compliance = am.getCompliance(mat.getPs());
		// size = 4, for 2D problems and, size = 7, for 3D problems
		int size = compliance.getNumCol() + d.getNumCol();

		double dGamma = (Double) cv.get(SLFEPCMOttosen.PLASTIC_MULTIPLIER);
		// d2fds2(ijkl) = ((3/2) / [(3/2) ^ 0.5] * norm[s[n+1]]) * aux2
		// where, aux 2 = I(ijkl) - (1/3) * 1(ij) VEC 1(kl) +
		//               -[(s[n+1]ij VEC s[n+1]kl) / (norm[s[n+1]] ^ 2)]
		IMatrix d2fds2 = this.getD2FDS2(am, mat, cv, previous);

		IMatrix heissian = new IMatrix(size, size);
		// First qudrant of matrix Inv[A] of step 3 in the
		// general closest point algorithm - BOX 3.5, page 146
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double delta = dGamma * d2fds2.getElement(i, j);
				double value = compliance.getElement(i, j) + delta;
				heissian.setElement(i, j, value);
			}
		}
		// Second qudrant of matrix Inv[A] of step 3 in the
		// general closest point algorithm - BOX 3.5, page 146
		IMatrix d2fdsdq = this.getD2FDQDS(am, mat, cv, previous);
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
				double delta = dGamma * d2fdsdq.getElement(i, j - compliance.getNumCol());
				heissian.setElement(i, j, delta);
			}
		}
		// Third qudrant of matrix Inv[A] of step 3 in the
		// general closest point algorithm - BOX 3.5, page 146
		IMatrix d2fdqds = this.getD2FDQDS(am, mat, cv, previous);
		for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double delta = dGamma * d2fdqds.getElement(i - compliance.getNumRow(), j);
				heissian.setElement(i, j, delta);
			}
		}
		// Fourth qudrant of matrix Inv[A] of step 3 in the
		// general closest point algorithm - BOX 3.5, page 146
		IMatrix aux = d.inverse();
		IMatrix d2fdq2 = this.getD2FDQ2(am, mat, cv, previous);
		for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
			for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
				double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdq2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
				heissian.setElement(i, j, value);
			}
		}

		return heissian;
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

}