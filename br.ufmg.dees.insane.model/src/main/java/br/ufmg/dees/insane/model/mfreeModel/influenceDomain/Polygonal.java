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
 * @author DÃ©bora Cordeiro, FelÃ­cio Barros
 * @since June 2015
 */
public class Polygonal extends Geometry implements InfluenceDomain {
	/**
	 * The general tensorial-type label.
	 */
	private String label;
	
	private ArrayList<MfreeNode> nodesList;
	


	public ArrayList<MfreeNode> getNodesList() {
		return nodesList;
	}

	public void setNodesList(ArrayList<MfreeNode> nodesList) {
		this.nodesList = nodesList;
	}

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
	
	/**
	 * The distance function
	 */
	public double distLine(double[] coordI, double[] coordJ, double[] coordP) {
		double area = 0.5 * (coordJ[0] * coordP[1] + coordP[0] * coordI[1]
				+ coordI[0] * coordJ[1] - coordI[1] * coordJ[0]
						- coordJ[1] * coordP[0] - coordI[0] * coordP[1]);
		double comprimento = ((coordI[0] - coordJ[0]) * (coordI[1] - coordJ[1]));
		return 2 * area / comprimento;
	}

	/**
	 * The function that returns +1 if angle is +, -1 if angle is -, 0 if angle is 0. 
	 */
	public int sigAngle(double[] coordI, double[] coordJ, double[] coordP) {

		//init variables 
		int sinal = 0;
		double aux = 0.0;

		double[] vec1 = new double[3];
		double[] vec2 = new double[3];

		for (int i = 0; i < 3; i++) {

			vec1[i] = coordJ[i] - coordI[i];
			vec2[i] = coordP[i] - coordJ[i];

		}

		aux = vec1[0] * vec2[1] - vec1[1] * vec2[0];

		if (aux > 0) { 
			sinal = 1;
		} else if (aux == 0) {
			sinal = 0;
		} else {
			sinal = -1;
		}

		return sinal;
	}
	

	//w function alpha for a given (x,y) 
		public double wCinf(double x, double y, MfreeNode nodeAlfa) {

			// init variables
			ArrayList<MfreeNode> cloud= (ArrayList<MfreeNode>)nodeAlfa.getNodeValues().get(Node.CLOUD);
			// constants
			double gama = 0.6;
			double beta = 0.3;

			// other variables
			int m_alfa = 0; // number of cloud boundary function for each cloud
			double c_alfa = 0.0; // scaling parameter
			double w = 0.0; // weight function

			// coordInates
			double[] coordNO = new double[3]; 
			double[] coordLOCAL = nodeAlfa.getCoords(); // cloud's central noeud coordInate
			double[] coordI = new double[3];
			double[] coordJ = new double[3];
			double[] coordK = new double[3];
			double xi = 0.0; // parametric coordInate

			coordNO[0] = x;
			coordNO[1] = y;

			double produto = 1.0;

			int lim_inicial = 0;

			int lim_final = cloud.size() - 2;

			for (int i_lado = lim_inicial; i_lado <= lim_final; i_lado++) {

				double sinalAnterior = 0;

				coordJ = cloud.get(i_lado).getCoords();
				coordK = cloud.get(i_lado + 1).getCoords();

				if (i_lado == 0) {
					// teste para ver se se trata de uma nuvem de contorno
					// ou de uma nuvem interna
					// if
					// ((NUV_NO(i_no)%vetor(n_nos_nuv,1)==NUV_NO(i_no)%vetor(1,1)).AND.(NUV_NO(i_no)%vetor(n_nos_nuv,2)==NUV_NO(i_no)%vetor(1,2))){
					// //Nuvem interna
					coordI = cloud.get(cloud.size() - 1).getCoords();
					sinalAnterior = sigAngle(coordI, coordJ, coordK);
					// else{
					// sinalAnterior = 1; // Nuvem de contorno (não há como ter este lado côncavo)
					// }
				} else {
					coordI = cloud.get(i_lado - 1).getCoords();
					sinalAnterior = sigAngle(coordI, coordJ, coordK);
				}

				if (sinalAnterior != 0) { // Somente calcula se o lado não estiver alinhado com o anterior.

					double dist = distLine(coordJ, coordK, coordNO);

					double distalfa = distLine(coordJ, coordK, coordLOCAL);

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
			ArrayList<MfreeNode> cloud= (ArrayList<MfreeNode>) nodeAlfa.getNodeValues().get(Node.CLOUD);
			
			// constants
			double gama = 0.6;
			double beta_r = 0.3;
			double kappa = 2.0;

			double wCk = 0.0; // weight function
			// coordInates
			double[] coordNO = new double[3]; // node to whom we want to obtain the
			double[] coordLocal = nodeAlfa.getCoords(); // cloud's central noeud coordInates													
			// coordInate
			double[] coordI = new double[3];
			double[] coordJ = new double[3];
			double[] coordK = new double[3];
			double[] coordL = new double[3];
			double xi = 0.0; // parametric coordInate

			coordNO[0] = x;
			coordNO[1] = y;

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
					
					 if (!nodeAlfa.equals(cloud.get(0))) {
						//Nuvem interna
						nuv_interna = 1;
						coordI = cloud.get(cloud.size() - 1).getCoords();
					} else {
						// Nuvem de contorno	
						nuv_interna = 0;
						coordI = cloud.get(cloud.size() - 1).getCoords();
					}
					 
				} else {
					coordI = cloud.get(i_lado - 1).getCoords();
				}
				
				coordJ = cloud.get(i_lado).getCoords();
				coordK = cloud.get(i_lado + 1).getCoords();

				if (i_lado == lim_final) {
					 if (!nodeAlfa.equals(cloud.get(0))) {
							//Nuvem interna
							nuv_interna = 1;
							coordL = cloud.get(lim_inicial).getCoords();
					 } else {
						// Nuvem de contorno
							coordL = coordLocal; 
					 }
						 
					
				} else {
					 coordL = cloud.get(i_lado + 2).getCoords();
				}

				dist = distLine(coordJ, coordK, coordNO);

				if (dist > 0) {

					distalfa = distLine(coordJ, coordK, coordLocal);
					
					xi = (dist / Math.abs(distalfa))
							* ((1.0 - 2.0 * gama) / Math.log(beta_r))
							* (1.0 / gama);
					eps = Math.exp(Math.pow(-xi, -gama));

				} else { // Para posições no contorno da nuvem ou no prolongamento de algum lado do mesmo
					eps = 0.0;
				}
				
				double sinal_anterior = sigAngle(coordI, coordJ,coordK);
				double sinal_posterior = sigAngle(coordJ, coordK,coordL);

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
		ArrayList<IPoint3d> vertices = new ArrayList<IPoint3d>();
		ArrayList<MfreeNode> cloud= new ArrayList<MfreeNode>();
		
		for (int i = 0; i < this.nodesList.size(); i++) {
			
			IPoint3d n = this.nodesList.get(i).getPoint();
			if (n.equals(center)){
				cloud=(ArrayList<MfreeNode>) this.nodesList.get(i).getNodeValues().get(Node.CLOUD); 
			}
		
		}
								
		for (int i = 0; i < cloud.size(); i++) {
			vertices.add(cloud.get(i).getPoint());
		}
		x.isInside(vertices);
		return true;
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