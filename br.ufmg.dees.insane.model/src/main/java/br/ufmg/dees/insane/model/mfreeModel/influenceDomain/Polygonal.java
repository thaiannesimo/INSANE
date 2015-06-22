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

package br.ufmg.dees.insane.model.mfreeModel.influenceDomain;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing an Influence Domain's tensorial-type geometry for Ck/Cinf functions.
 * 
 * @author Débora Cordeiro, Felício Barros
 * @since June 2015
 */
public class Polygonal extends Geometry implements InfluenceDomain {
	/**
	 * The general tensorial-type label.
	 */
	private String label;

	/**
	 * Default tensorial-type constructor.
	 */
	public Polygonal() {

	}
	
	/** {@inheritDoc} */
	public void setLabel(String label) {
		this.label = label;
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return this.label;
	}

	// *************************************************************************************************************
	public double DISTANCIA_RETA(double[] COORD_I, double[] COORD_J,
			double[] COORD_P) {
		double area = 0.5 * (COORD_J[0] * COORD_P[1] + COORD_P[0] * COORD_I[1]
				+ COORD_I[0] * COORD_J[1] - COORD_I[1] * COORD_J[0]
						- COORD_J[1] * COORD_P[0] - COORD_I[0] * COORD_P[1]);
		double comprimento = ((COORD_I[0] - COORD_J[0]) * (COORD_I[1] - COORD_J[1]));
		return 2 * area / comprimento;
	}


	//	Função que retorna:
	//	-1.0 se o ângulo entre os dois segmentos formados por 
	//	NO_1-NO_2 e NO_2-NO_3 for positivo.
	//	- 0.0 se for nulo.
	//	- -1.0 se for negativo.
	//	
	//	Felício Bruzzi Barros - 06 de novembro de 2005
	//	
	public int SINAL_ANGULO(double[] COORD_I, double[] COORD_J, double[] COORD_P) {

		//init variables 
		int sinal = 0;
		double aux = 0.0;

		double[] VEC_1 = new double[3];
		double[] VEC_2 = new double[3];

		for (int i = 0; i < 3; i++) {

			VEC_1[i]=COORD_J[i]-COORD_I[i];
			VEC_2[i]=COORD_P[i]-COORD_J[i];

		}

		aux = VEC_1[0]*VEC_2[1] - VEC_1[1]*VEC_2[0];

		if (aux>0){ 
			sinal = 1;
		}else if(aux==0){
			sinal = 0;
		}else{
			sinal = -1;
		}

		return sinal;
	}


	//w function alpha for a given (x,y) 
	public double wCinf(double x, double y, MfreeNode nodeAlfa) {

		// init variables
		ArrayList<MfreeNode> cloud= (ArrayList<MfreeNode>)nodeAlfa.getNodeValues().get(Node.MFREE_NODAL_CLOUD);
		// constants
		double gama = 0.6;
		double beta = 0.3;

		// other variables
		int m_alfa = 0; // number of cloud boundary function for each cloud
		double c_alfa = 0.0; // scaling parameter
		double w = 0.0; // weight function

		// coordinates
		double[] COORD_NO = new double[3]; 
		double[] COORD_LOCAL = nodeAlfa.getCoords(); // cloud's central noeud coordinate
		double[] COORD_I = new double[3];
		double[] COORD_J = new double[3];
		double[] COORD_K = new double[3];
		double xi = 0.0; // parametric coordinate

		COORD_NO[0] = x;
		COORD_NO[1] = y;

		double produto = 1.0;

		int lim_inicial = 0;

		int lim_final = cloud.size() - 2;

		for (int i_lado = lim_inicial; i_lado <= lim_final; i_lado++) {

			double sinalAnterior = 0;

			COORD_J = cloud.get(i_lado).getCoords();
			COORD_K = cloud.get(i_lado + 1).getCoords();

			if (i_lado == 0) {
				// teste para ver se se trata de uma nuvem de contorno
				// ou de uma nuvem interna
				// if
				// ((NUV_NO(i_no)%vetor(n_nos_nuv,1)==NUV_NO(i_no)%vetor(1,1)).AND.(NUV_NO(i_no)%vetor(n_nos_nuv,2)==NUV_NO(i_no)%vetor(1,2))){
				// //Nuvem interna
				COORD_I = cloud.get(cloud.size() - 1).getCoords();
				sinalAnterior = SINAL_ANGULO(COORD_I, COORD_J, COORD_K);
				// else{
				// sinalAnterior = 1; // Nuvem de contorno (não há como ter este lado côncavo)
				// }
			} else {
				COORD_I = cloud.get(i_lado - 1).getCoords();
				sinalAnterior = SINAL_ANGULO(COORD_I, COORD_J, COORD_K);
			}

			if (sinalAnterior != 0) { // Somente calcula se o lado não estiver alinhado com o anterior.

				double dist = DISTANCIA_RETA(COORD_J, COORD_K, COORD_NO);

				double distalfa = DISTANCIA_RETA(COORD_J, COORD_K,COORD_LOCAL);

				xi = (dist / Math.abs(distalfa))*Math.pow((1.0 - Math.pow(2.0, gama))/ Math.log(beta), (1.0 / gama));

				double eps_n = Math.exp(-xi * (-gama));
				double func_R = eps_n;
				produto = produto * func_R;
				m_alfa = m_alfa + 1;
			}

		}

		c_alfa = m_alfa * (Math.log(beta) / (1.0 - 2.0 * gama));
		w = produto * Math.exp(c_alfa);

		return w;
	}


	public double wCk(double x, double y, MfreeNode nodeAlfa) {

		// init variables
		ArrayList<MfreeNode> cloud= (ArrayList<MfreeNode>)nodeAlfa.getNodeValues().get(Node.MFREE_NODAL_CLOUD);
		// constants
		double gama = 0.6;
		double beta_r = 0.3;
		double kappa = 2.0;

		double wCk = 0.0; // weight function
		// coordinates
		double[] COORD_NO = new double[3]; // node to whom we want to obtain the
		double[] COORD_LOCAL = nodeAlfa.getCoords(); // cloud's central noeud coordinates	// coordinate
		double[] COORD_I = new double[3];
		double[] COORD_J = new double[3];
		double[] COORD_K = new double[3];
		double[] COORD_L = new double[3];
		double xi = 0.0; // parametric coordinate

		COORD_NO[0] = x;
		COORD_NO[1] = y;

		double eps = 0.0;
		double dist = 0.0;
		double distalfa = 0.0;
		double eps_xalfa = 0.0;
		double eps_1 = 0.0;
		double eps_1xalfa = 0.0;
		double eps_m = 0.0;
		double eps_mxalfa = 0.0;
		double eps_n = 0.0;
		double eps_nxalfa = 0.0;
		double func_R = 0.0;
		double func_Ralfa = 0.0;


		int lim_inicial = 0;
		int lim_final = cloud.size() - 2;

		double m_alfa = 0.0;
		double produto = 1.0;

		// verificar valor defaut inicial
		double nuv_interna = 0.0;

		for (int i_lado = lim_inicial; i_lado <= lim_final; i_lado++) {

			if (i_lado == 0) {
				if (cloud.get(0).equals(nodeAlfa)){
					//Nuvem interna
					nuv_interna = 1;
					COORD_I = cloud.get(cloud.size()-1).getCoords();
				}else{
					// Nuvem de contorno	
					nuv_interna = 0;
					COORD_I = cloud.get(cloud.size()-1).getCoords();
				}

			} else {
				COORD_I = cloud.get(i_lado - 1).getCoords();
			}
			COORD_J = cloud.get(i_lado).getCoords();
			COORD_K = cloud.get(i_lado + 1).getCoords();

			if (i_lado==lim_final){
				// if
				// ((NUV_NO(i_no)%vetor(n_nos_nuv,1)==NUV_NO(i_no)%vetor(1,1)).AND.(NUV_NO(i_no)%vetor(n_nos_nuv,2)==NUV_NO(i_no)%vetor(1,2))){
				//Nuvem central
				COORD_L = cloud.get(lim_inicial).getCoords();
				// else{
				// COORD_L = COORD_local; // Nuvem de contorno
				// }
				// else{
				// COORD_L= NUV_NO(i_no)%vetor(i_lado+2,:)
			}

			dist = DISTANCIA_RETA(COORD_J, COORD_K, COORD_NO);

			if (dist > 0) {

				distalfa = DISTANCIA_RETA(COORD_J, COORD_K, COORD_LOCAL);
				xi = (dist / Math.abs(distalfa))
						* ((1.0 - 2.0 * gama) / Math.log(beta_r))
						* (1.0 / gama);
				eps = Math.exp(Math.pow(-xi, -gama));

			} else { // Para posições no contorno da nuvem ou no prolongamento de algum lado do mesmo
				eps = 0.0;
			}
			double sinal_anterior = SINAL_ANGULO(COORD_I, COORD_J,COORD_K);
			double sinal_posterior = SINAL_ANGULO(COORD_J, COORD_K,COORD_L);

			if ((sinal_anterior >= 0) && (sinal_posterior >= 0)) {
				if (sinal_anterior != 0) { // No caso de mesmo
					// alinhamento não se  acrescenta nada
					produto = produto * eps; // Não se usa a função R
					m_alfa = m_alfa + 1; // Contabiliza o número de lados em que a função R não foi usada
				}
			} else {
				if (distalfa > 0) {
					double xi_alfa = (distalfa / Math.abs(distalfa))*((1.0 - 2.0 * gama) / Math.log(beta_r))*(1.0/gama);
					eps_xalfa = Math.exp(-xi_alfa*(-gama));
				} else {
					eps_xalfa = 0.0;
				}

				if (i_lado == 0) { // No caso do primeiro nó da nuvem interna R=eps_x1 V eps_(último lado)
					if ((nuv_interna == 1) && (sinal_anterior == -1)) {
						eps_1 = eps;
						eps_1xalfa = eps_xalfa;
					}
					if (sinal_posterior == -1) {
						eps_m = eps;
						eps_mxalfa = eps_xalfa;
					}
				} else { // Para demais nós, calcula-se R entre o lado atual e o anterior
					if (sinal_anterior == -1) {
						eps_n = eps;
						eps_nxalfa = eps_xalfa;
						func_R = (eps_m + eps_n + (eps_m * 2.0 + eps_n * 2.0) * 0.5)*((eps_m * 2.0 + eps_n * 2.0) * (kappa / 2.0));
						func_Ralfa = (eps_mxalfa + eps_nxalfa + (eps_mxalfa * 2.0 + eps_nxalfa * 2.0) * 0.50)*((eps_mxalfa * 2.0 + eps_nxalfa * 2.0) * (kappa / 2.0));
						produto = produto * func_R / func_Ralfa;
					}

					if (sinal_posterior == -1) { // Armazena-se para o próximo passo do laço caso não seja o último lado
						if ((nuv_interna == 1) && (i_lado == lim_final)) {
							eps_m = eps;
							eps_mxalfa = eps_xalfa;
							eps_n = eps_1;
							eps_nxalfa = eps_1xalfa;
							func_R = (eps_m + eps_n + (eps_m * 2.0 + eps_n * 2.0) * 0.5)
									* ((eps_m * 2.0 + eps_n * 2.0) * (kappa / 2.0));
							func_Ralfa = (eps_mxalfa + eps_nxalfa + (eps_mxalfa * 2.0 + eps_nxalfa * 2.0) * 0.5)
									* ((eps_mxalfa * 2.0 + eps_nxalfa * 2.0) * (kappa / 2.0));
							produto = produto * func_R / func_Ralfa;
						} else {
							eps_m = eps;
							eps_mxalfa = eps_xalfa;
						}

					}
				}
			}
		}

		double calfa = m_alfa * (Math.log(beta_r) / (1.0 - 2.0 * gama));
		wCk = produto * Math.exp(calfa);

		return wCk;
	}
	/**
	 * Gets the influence domain side along x-axis.
	 * 
	 * @return the half length of the side X of the geometry of this influence
	 *         domain.
	 */
	/** {@inheritDoc} */
	public double getPointWeight(IPoint3d x, MfreeNode center) {
		double w = this.wCk(x.getX(),x.getY(),center);

		return w;
	}
	public IVector getPointWeightFirstDerivative(IPoint3d x, MfreeNode center) {
		// TODO Auto-generated method stub
		return null;
	}
	public boolean isInside(IPoint3d x, IPoint3d center) {
		// TODO Auto-generated method stub
		return false;
	}
	public IPoint3d getPointShift(IPoint3d x, MfreeNode center) {
		// TODO Auto-generated method stub
		return null;
	}
	public double getRho() {
		// TODO Auto-generated method stub
		return 0;
	}
	public double getRhoX() {
		// TODO Auto-generated method stub
		return 0;
	}
	public double getRhoY() {
		// TODO Auto-generated method stub
		return 0;
	}
	public double getRhoZ() {
		// TODO Auto-generated method stub
		return 0;
	}
	public double getRho(int dir) {
		// TODO Auto-generated method stub
		return 0;
	}
}