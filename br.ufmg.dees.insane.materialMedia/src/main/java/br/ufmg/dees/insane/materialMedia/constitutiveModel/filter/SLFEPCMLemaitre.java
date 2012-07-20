/*
 * INSANE - Interactive Structural Analysis Environment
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
import br.ufmg.dees.insane.materialMedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * This class represents the Lemaitre's Elastoplastic Damage Constitutive Model (1985). 
 * The book "Computational Methods for Plasticity: Theory and Applications" (Neto et al., 2008) describes this model (chapter 12).
 * @author Anelize Borges Monteiro
 * @since 25/06/2012; last modified 20/07/2012
 */
public class SLFEPCMLemaitre extends ElastoPlasticConstitutiveModelFilter implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	public static final String ALPHA = "ALPHA"; // strain associated with the hardening/softening
	public static final String SCALAR_DAMAGE = "SCALAR_DAMAGE";
	public static final String STRAIN_TENSOR = "STRAIN_TENSOR"; 
	public static final String STRESS_TENSOR = "STRESS_TENSOR";
	private int numHardeningInternalVar = 1; 
	public static final String TOTAL_STRAIN_VECTOR = "TOTAL_STRAIN_VECTOR"; 
  
	/** Constructs this Constitutive Model. */
	public SLFEPCMLemaitre() {

	}
	
	/**
	 * @param am The analysis model.
	 * @param mat The material model.
	 * @param cv The constitutive variables.
	 * @return The secant tensor.
	 */
	public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { // sobrecarga do tensor secante; calculado com dano
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); 
		return this.getElasticTensor(am, mat, cv).scale(1.0 - d); // E^s = E^0 * (1 - d)
	}
	
	
	//20/07/2012
	
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return m It returns the inelastic potential stress based
	 */
	private Tensor getStressBasedInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //Direção da variação da rigidez em termos de dano (M): regra da degradação generalizada
		Tensor stressTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR)));
		Tensor complianceTensor = this.getComplianceTensor(am, mat, cv); // C: flexibilidade
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE)); // scalar damage D
		double r = mat.getMaterialValues(LemaitreMaterial.CONSTANT_R); 
		double s = mat.getMaterialValues(LemaitreMaterial.CONSTANT_S); 
		
		double v1 = 1.0 / (1.0 - d); // value 1
		double y = Math.pow(v1, 2) * (-(1.0 / 2.0)) * (stressTensor.ijDOTij(complianceTensor.ijklDOTkl(stressTensor))).getElement(0, 0); // Thermodynamical force coupled with damage variables (Y): eq. (2.48)
		double v2 = v1 * Math.pow(-y / r, s); // value 2 = manuscript m: define a direção da taxa de mudança das variáveis de dano dQ/d(-Y)
		//v2.setValue(v1 * Math.pow(-y / r, s)); 
		Tensor m = new Tensor(complianceTensor);
		m.ijklDOTkl(stressTensor).scale(v2);
		
		return m; //m stress based. See the equation (3.69a) (Penna, 2011)
		
	}


	//20/07/2012
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return mb It returns the inelastic potential strain based
	 */
	public Tensor getStrainBasedInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //Direção da variação da rigidez em termos de dano (M): regra da degradação generalizada
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv); //E^0_klij
		Tensor mb = new Tensor(elasticTensor); // M equals to the elastic tensor
		mb.scale(-this.getStressBasedInelasticPotential(am, mat, cv).getValue());
		//Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFEPCMLemaitre.STRAIN_TENSOR)));
		//mb.scale(-this.getStressBasedInelasticPotential(am, mat, cv).getValue());
		//return mb.ijklDOTkl(strainTensor); //mb_ij = Mb_ijkl e_kl -> mb strain based
		return mb; // mb strain based. See the equation (3.69a) (Penna, 2011)
	}
	
	
	// 20/07/2012
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return n It returns the loading function potential stress based
	 */
	private Tensor getStressBasedLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		// See pages 191 and 481 (chapter 12) of the book:
		// "Computational Methods for Plasticity: Theory and Applications". Neto et al. (2008)
		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		double trSig = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		if (trSig != 0) {
			Tensor dev = new Tensor(2); 
			double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
			dev.getTensor().setIdentity();
			dev.scale(-(1.0 / 3.0) * trSig);
			Tensor n = sig.add2(dev);
			double norm = Math.sqrt(n.ijDOTij(n).getElement(0, 0));
			n.scale(Math.sqrt(3.0 / 2.0) * (1.0 / (norm * (1.0 - d)))); 
			return n; // n stress based
		}
		return sig;
	}
	
	/**
	 * @param am Analysis model
	 * @param mat Material
	 * @param cv Constitutive variables
	 * @return nb It returns the loading function potential strain based
	 */
	public Tensor getStrainBasedLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
			Tensor nb = new Tensor(2); 
			nb = this.getSecantTensor(am, mat, cv).ijklDOTkl(this.getStressBasedLoadingFunctionPotential(am, mat, cv)); // Transformation: n stress based to nb strain based = E_ijkl n_kl
			
			return nb; // nb strain based. See the equation (3.69c) (Penna, 2011)
		}
	




// Potential hardening/softening
	
	/** {@inheritDoc} */
	public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
		Tensor m = this.getStressBasedInelasticPotential(am, mat, cv);
		Tensor n = this.getStressBasedLoadingFunctionPotential(am, mat, cv);
		Tensor elasticTensor = this.getElasticTensor(am, mat, cv);

		Tensor dH = n.ijDOTij(elasticTensor.ijklDOTkl(m));

		Tensor h = new Tensor(0); // h = 1 / h 
		double hsModulus = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
		h.setElement(0, 0, hsModulus);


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


	// 04/07/2012: Segundo invariante do tensor desviador (J2)
	/**
	 * @param cv cv.
	 * @return j2.
	 */
	private double getJ2(HashMap<Object, Object> cv) {
		Tensor sig = new Tensor((Tensor) cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		double tr = sig.getElement(0, 0) + sig.getElement(1, 1) + sig.getElement(2, 2);
		Tensor aux = new Tensor(2);
		aux.setElement(0, 0, -(1.0 / 3.0) * tr);
		aux.setElement(1, 1, -(1.0 / 3.0) * tr);
		aux.setElement(2, 2, -(1.0 / 3.0) * tr);
		Tensor s = sig.add2(aux);
		Tensor fi = s.ijDOTij(s);
		fi.scale(1.0 / 2.0);
		return fi.getElement(0, 0); // eq. (4.11), pág 92, Penna (2011).
	}

	// 04/07/2012: Loading function F
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getLoadingFunction(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return Loading function F (loading surface)
	 */
	protected double getLoadingFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double j2 = this.getJ2(cv);
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double v1 = 1.0 / (1.0 - d); // value 1
		double p = ((IVector) cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES)).getElement(0); // Verificar:k = p força termodinâmica associada ao hardening/softening isotrópico. Penna (2011): p são as grandezas internas que controlam o processo de degradação
		double s0 = mat.getMaterialValues(LemaitreMaterial.YIELDING); // tensão limite uniaxial do material não degradado
		double f = (Math.sqrt(3.0 * j2) * v1) - s0 - p; // função de carregamento = critério do limite elástico = superfície de carregamento
		return f;
	}
	

    // 05/07/2012: variáveis internas k = p (framework). Vide a dedução 2 no caderno.
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getInternalVariables(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector.
	 */
	protected IVector getInternalVariables(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector p = new IVector(1);
		double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);    // manuscript H: módulo pós-crítico
		double alpha = ((IVector) cv.get(SLFEPCMLemaitre.ALPHA)).getElement(0); // deformação associada ao hardening/softening (igual a R)
		double kappa = alpha * h; // Check the sign
		p.setElement(0, kappa);
		return p;
	}

	// Fluxo plástico residual
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER);
		IVector fYG = this.getYieldGrad(am, mat, cv, previous);
		fYG.scale(dGamma);

		IVector pPS = am.getActiveInternalVariablesVector(((Tensor) previous.get(SLFEPCMLemaitre.PLASTIC_STRAIN)).getTensor()); // deformação plástica prévia
		IVector cPS = am.getActiveInternalVariablesVector(((Tensor) cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN)).getTensor()); // deformação plástica corrente
		cPS = cPS.scale2(-1.0);

		IVector pAlpha = (IVector) previous.get(SLFEPCMLemaitre.ALPHA); // alfa prévio
		IVector cAlpha = (IVector) cv.get(SLFEPCMLemaitre.ALPHA); // alfa corrente
		cAlpha = cAlpha.scale2(-1.0);

		int size = am.getNumberOfInternalVariables() + this.getNumHardeningInternalVariables();

		IVector vPPS = new IVector(size); // vetor de deformação plástica prévia
		for (int i = 0; i < am.getNumberOfInternalVariables(); i++) {
			vPPS.setElement(i, pPS.getElement(i));
		}
		for (int i = am.getNumberOfInternalVariables(); i < size; i++) {
			vPPS.setElement(i, pAlpha.getElement(i - am.getNumberOfInternalVariables()));
		}

		IVector vCPS = new IVector(size); // vetor de deformação plástica corrente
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


	 //05/07/2012 Gradiente da função de carregamento: verificar (von Mises utiliza uma função de escoamento). F ponto
	// Equação (3.7), página 65. Penna (2011)
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IVector getYieldGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IVector dfds = this.getYieldGradStress(am, mat, cv, previous); // derivada da função f em relação a sigma
		IVector dfdp = this.getYieldGradInternalVar(am, mat, cv, previous); //derivada da função f em relação às variáveis internas p
		int size = dfds.getSize() + dfdp.getSize();
		IVector fYG = new IVector(size);
		for (int i = 0; i < am.getNumberOfDualInternalVariables(); i++) {
			fYG.setElement(i, dfds.getElement(i));
		}
		for (int i = dfds.getSize(); i < fYG.getSize(); i++) {
			fYG.setElement(i, dfdp.getElement(i - dfds.getSize()));
		}
		return fYG;
	}

	//05/07/2012: df/ds. Gradiente da tensão de escoamento
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	public IVector getYieldGradStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor t = this.getStressBasedLoadingFunctionPotential(am, mat, cv); //n
		IVector r = am.getActiveInternalVariablesVector(t.getTensor());
		// o metodo getYieldGradStress(...) tem que ser reduzido pelo
		// getActiveInternalVariablesVector(...)
		// para ser coerente com o algoritmo de retorno em relação às componentes de
		// deformação.
		// Sigma12 = G*Epsilon12
		// Tau12 = G*Gamma12
		// onde: Gamma12 = 2*Epsilon12
		// ou: Gamma12/25 = Epsilon12
		return r;
	}

	//16/07/2012: df/dp = -1. Gradiente da variável interna de escoamento 
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	private IVector getYieldGradInternalVar(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// df/dq = 1.0. See the book "Computational Methods for Plasticity: Theory and Applications" 
		// authors: Souza Neto; Peric; Owen page 204
		IVector fYGIV = new IVector(1);
		fYGIV.setElement(0, -1.0);
		return fYGIV;
	}
	
	
	// Derivadas (closest point)
	
    // 17/07/2012: derivada segunda de F em relação a sigma
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return vector
	 */
	protected IMatrix getD2FDS2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		double d = ((Double) cv.get(SLFEPCMLemaitre.SCALAR_DAMAGE));
		double v1 = 1.0 / (1.0 - d); // value 1
		double qvm = Math.sqrt(3.0 * this.getJ2(cv)) * v1;
		Tensor mb = this.getInelasticPotential(am, mat, cv); // von Mises's model uses m (stress based) and here the inelastic potential is strain based (mb).
		double normM = Math.sqrt(mb.ijDOTij(mb).getElement(0, 0));
		Tensor a = mb.scale2(1.0 / normM);

		Tensor g = new Tensor(2);
		g.getTensor().setIdentity();
		Tensor i = new Tensor(4);
		i.setTensor((g.ikVECjl(g)).getTensor());

		Tensor v2 = g.ijVECkl(g); // value 2
		Tensor v3 = i.sub3(v2.scale2(1.0 / 3.0)); // value 3
		Tensor v4 = v3.sub3(a.ijVECkl(a)); // value 4
		Tensor d2fds2 = new Tensor(4);
		d2fds2 = v4.scale2(3.0 / (qvm * 2.0));

		return am.reduceToMatrix(d2fds2);
	}

    // 17/07/2012: derivada segunda de F em relação às variáveis internas (p) (a primeira derivada é -1)
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDP2(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) { // q changed to p
		Tensor d2fdp2 = new Tensor(4);
		return am.reduceToMatrix(d2fdp2);
	}

    // 17/07/2012: derivada segunda de F em relação a sigma e às variáveis internas (p)
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDSDP(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor d2fdsdp = new Tensor(4);
		return am.reduceToMatrix(d2fdsdp);
	}

    // 17/07/2012: derivada segunda de F em relação às variáveis internas (p) e a sigma
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getD2FDPDS(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		Tensor d2fdpds = new Tensor(4);
		return am.reduceToMatrix(d2fdpds);
	}

	
	// 17/07/2012. Verificar. Módulo tangente consistente. Item 3 closest point
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getResidualPlasticFlow(br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getModuliTangentConsistent(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix d = new IMatrix(this.getNumHardeningInternalVariables(), this.getNumHardeningInternalVariables());
		d.setZero();
		if (this.getNumHardeningInternalVariables() != 0) {
			double h = mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS);
			d.setElement(0, 0, h);
		}
		return d;
	}

	
	// 17/07/2012 Verificar. Matriz Heissiana
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol();

		double dGamma = (Double) cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER);
		IMatrix d2fds2 = this.getD2FDS2(am, mat, cv, previous);

		IMatrix heissian = new IMatrix(size, size);
		heissian.setZero();
		for (int i = 0; i < compliance.getNumRow(); i++) {
			for (int j = 0; j < compliance.getNumCol(); j++) {
				double delta = dGamma * d2fds2.getElement(i, j);
				double value = compliance.getElement(i, j) + delta;
				heissian.setElement(i, j, value);
			}
		}
		IMatrix aux = d.inverse();
		IMatrix d2fdp2 = this.getD2FDP2(am, mat, cv, previous);
		for (int i = compliance.getNumRow(); i < heissian.getNumRow(); i++) {
			for (int j = compliance.getNumCol(); j < heissian.getNumCol(); j++) {
				double value = aux.getElement(i - compliance.getNumRow(), j - compliance.getNumCol()) + dGamma * d2fdp2.getElement(i - compliance.getNumRow(), j - compliance.getNumCol());
				heissian.setElement(i, j, value);
			}
		}

		return heissian;
	}

	
	// Operador
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.ElastoPlasticConstitutiveModelFilter#getHeissianMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, br.ufmg.dees.insane.analysisModel.AnalysisModel, br.ufmg.dees.insane.materialMedia.material.Material, java.util.HashMap, java.util.HashMap)
	 * @param d matrix
	 * @param am am
	 * @param mat mat
	 * @param cv cv
	 * @param previous pr
	 * @return matrix
	 */
	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		IMatrix compliance = am.getCompliance(mat.getPs());
		int size = compliance.getNumCol() + d.getNumCol();

		IMatrix heissian = new IMatrix(size, size);
		heissian.setZero();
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
	protected Tensor getPlasticStrainsIncrements(IVector vector, AnalysisModel am) { // incrementos de deformações plásticas
		Tensor dep = new Tensor(2);
		dep.setTensor(am.getActiveInternalVariablesTensor(vector));
		return dep;
	}

	@Override
	protected IVector getInternalVariblesIncrements(IVector vector, AnalysisModel am) { //incrementos das variáveis internas
		int size = am.getNumberOfInternalVariables();
		IVector dalpha = new IVector(getNumHardeningInternalVariables());
		for (int i = size; i < vector.getSize(); i++) {
			dalpha.setElement(i - size, vector.getElement(i));
		}
		return dalpha;
	}

	
	// Update
	/**
	 * {@inheritDoc}
	 * @throws Exception
	 */
	public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
		// this.unLoadLaw(e, am, mat, cv, previous);
	}

	
	/**
	 * The method computes the unload law. // Lei de descarregamento
	 * @param e strain eigenvalues.
	 * @param am analysis model.
	 * @param mat material.
	 * @param cv constitutive variables.
	 * @param previous constitutive variables.
	 */
	protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

	}

	/** {@inheritDoc} */
	public int getNumberOfPreviousVariables() { // verificar quais e quantas são as variáveis prévias do modelo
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

	// Init
	/** {@inheritDoc} */
	public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
		if (mat.getMaterialValues(LemaitreMaterial.HARDENING_MODULUS) == 0.0) {
			this.numHardeningInternalVar = 0;
		}
		Tensor strp = new Tensor(2); 
		IVector aux = new IVector(getNumHardeningInternalVariables());
		previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables())); // vetor de deformação total e = e^e + e^p
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, strp); // algoritmo de retorno
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, strp); // deformação plástica
		previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, aux);
		previous.put(SLFEPCMLemaitre.ALPHA, aux);
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0); // multiplicador plástico gamma
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0)); // função de carregamento (superfície de carregamento)
		double k0 = ((LemaitreMaterial) mat).getMaterialValues(LemaitreMaterial.YIELDING); // fy
		previous.put(SLFEPCMLemaitre.KAPPA, k0);

		cv.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(SLFEPCMLemaitre.STRESS_TENSOR, strp);
		cv.put(SLFEPCMLemaitre.PLASTIC_STRAIN, strp);
		cv.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, aux);
		cv.put(SLFEPCMLemaitre.ALPHA, aux);
		cv.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, 0.0);
		cv.put(SLFEPCMLemaitre.LOADING_FUNCTION, new Double(0.0));
		cv.put(SLFEPCMLemaitre.KAPPA, k0);

		cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
		cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
	}

	
	
	
	/** {@inheritDoc} */
	public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
		previous.put(SLFEPCMLemaitre.LOADING_FUNCTION, cv.get(SLFEPCMLemaitre.LOADING_FUNCTION));
		previous.put(SLFEPCMLemaitre.KAPPA, cv.get(SLFEPCMLemaitre.KAPPA));
		previous.put(SLFEPCMLemaitre.PLASTIC_MULTIPLIER, cv.get(SLFEPCMLemaitre.PLASTIC_MULTIPLIER));
		previous.put(SLFEPCMLemaitre.ALPHA, cv.get(SLFEPCMLemaitre.ALPHA));
		previous.put(SLFEPCMLemaitre.INTERNAL_VARIABLES, cv.get(SLFEPCMLemaitre.INTERNAL_VARIABLES));
		previous.put(SLFEPCMLemaitre.PLASTIC_STRAIN, cv.get(SLFEPCMLemaitre.PLASTIC_STRAIN));
		previous.put(SLFEPCMLemaitre.STRESS_TENSOR, cv.get(SLFEPCMLemaitre.STRESS_TENSOR));
		previous.put(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR, cv.get(SLFEPCMLemaitre.TOTAL_STRAIN_VECTOR));
	}

	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
//	
//
	@Override
	protected double getYieldingFunction(AnalysisModel am, Material mat,
			HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		// TODO Auto-generated method stub
		return 0;
	}
//
//	@Override
//	protected IVector getInternalVariables(AnalysisModel am, Material mat,
//			HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	@Override
//	protected IVector getResidualPlasticFlow(AnalysisModel am, Material mat,
//			HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		// TODO Auto-generated method stub
//		return null;
//	}

//	@Override
//	protected IVector getYieldGrad(AnalysisModel am, Material mat,
//			HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		// TODO Auto-generated method stub
//		return null;
//	}

//	@Override
//	protected IMatrix getModuliTangentConsistent(AnalysisModel am,
//			Material mat, HashMap<Object, Object> cv,
//			HashMap<Object, Object> previous) {
//		// TODO Auto-generated method stub
//		return null;
//	}

//	@Override
//	protected IMatrix getHeissianMatrix(IMatrix d, AnalysisModel am,
//			Material mat, HashMap<Object, Object> cv,
//			HashMap<Object, Object> previous) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	@Override
//	protected IMatrix getOperator(IMatrix d, AnalysisModel am, Material mat,
//			HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	@Override
//	protected Tensor getPlasticStrainsIncrements(IVector vector,
//			AnalysisModel am) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	@Override
//	protected IVector getInternalVariblesIncrements(IVector vector,
//			AnalysisModel am) {
//		// TODO Auto-generated method stub
//		return null;
//	}

}


