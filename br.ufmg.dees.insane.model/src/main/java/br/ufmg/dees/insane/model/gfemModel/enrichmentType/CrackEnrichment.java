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

package br.ufmg.dees.insane.model.gfemModel.enrichmentType;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysisModel.GFemPlaneStress;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a crack enrichment. For more information see Felicio's
 * PH thesis pg47.
 * 
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since Aug 2011
 */
public class CrackEnrichment extends EnrichmentType {

	private String label;
	private ArrayList<Double> initialPoint = new ArrayList<Double>(); 
	private double Q;
	private double theta_0; //distance between direction of the crack (in the way of crack growing) and cartesian coordinate x --> more information see pag 170 Finite Element Analysis B. Szabo and I. Babuska 1991
	private double lambda;

	public String getLabel() {
		return this.label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	@Override
	public int getNumberOfParameters() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

		double x_i = currentNode.getX();
		double y_i = currentNode.getY();
		
		double G = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
		double k=0;
		if(localElement.getAnalysisModel() instanceof GFemPlaneStress){
			k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"))/(1+localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		} 
		else if(localElement.getAnalysisModel() instanceof GFemPlaneStrain){	
			k = 3 - 4*localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		}
		
		double cost = Math.cos(this.theta_0);
		double sent = Math.sin(this.theta_0);

		double r = this.GeometricProperties(naturalCoordsInGlobalCoords).get(0);
		double theta = this.GeometricProperties(naturalCoordsInGlobalCoords).get(1);

		theta = theta - this.theta_0;
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < -Math.PI) {
			theta = theta + 2 * Math.PI;
		}
		
		IVector coordinates = new IVector(2);
		coordinates.setElement(0, x_i);
		coordinates.setElement(1, y_i);

		double r_i = this.GeometricProperties(coordinates).get(0);
		double theta_i = this.GeometricProperties(coordinates).get(1);

		theta_i = theta_i - this.theta_0;
		if (theta_i > Math.PI) {
			theta_i = theta_i - 2 * Math.PI;
		} else if (theta_i < (-Math.PI)) {
			theta_i = theta_i + 2 * Math.PI;
		}		
		
		double PHI_eps = ((Math.pow(r, lambda))/(2*G))*(((k-Q*(lambda + 1)) * Math.cos(lambda * theta)) - lambda* Math.cos((lambda - 2) * theta));
		double PHI_i_eps = ((Math.pow(r_i, lambda)) / (2 * G))* (((k - Q * (lambda + 1)) * Math.cos(lambda * theta_i)) - lambda* Math.cos((lambda - 2) * theta_i));
		double PHI_eta = ((Math.pow(r, lambda)) / (2 * G))* (((k + Q * (lambda + 1)) * Math.sin(lambda * theta)) + lambda* Math.sin((lambda - 2) * theta));
		double PHI_i_eta = ((Math.pow(r_i, lambda)) / (2 * G))* (((k + Q * (lambda + 1)) * Math.sin(lambda * theta_i)) + lambda* Math.sin((lambda - 2) * theta_i));

		ArrayList<Double> multipliersX = new ArrayList<Double>();
		ArrayList<Double> multipliersY = new ArrayList<Double>();
		double PHI;
		double PHI_i;
		
		// em x
		PHI = PHI_eps * cost - PHI_eta * sent;
		PHI_i = PHI_i_eps * cost - PHI_i_eta * sent;
		if (PHI_i != 0) {
			PHI = (PHI / PHI_i) - 1;
		}
		multipliersX.add(PHI);

		// em y
		PHI = PHI_eps * sent + PHI_eta * cost;
		PHI_i = PHI_i_eps * sent + PHI_i_eta * cost;
		if (PHI_i != 0) {
			PHI = (PHI / PHI_i) - 1;
		}
		multipliersY.add(PHI);

		// all nodal dofs have the same multiplier, then:
		
		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

		multipliers.add(multipliersX);
		multipliers.add(multipliersY);
		
		return multipliers;
	}


	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers (IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

		double x_0 = initialPoint.get(0);
		double y_0 = initialPoint.get(1);

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		
		double G = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
		double k = 0;
		if(localElement.getAnalysisModel() instanceof GFemPlaneStress){
			k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"))/(1+localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		} 
		else if(localElement.getAnalysisModel() instanceof GFemPlaneStrain){	
			k = 3 - 4*localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		}
		
		double sent = Math.sin(this.theta_0);
		double cost = Math.cos(this.theta_0);
		
		double r = this.GeometricProperties(naturalCoordsInGlobalCoords).get(0);
		double theta = this.GeometricProperties(naturalCoordsInGlobalCoords).get(1);
		
		theta = theta - this.theta_0;
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < ((-1) * Math.PI)) {
			theta = theta + 2 * Math.PI;
		}
		
		IVector nodalPointCoordsInGlobalCoords = new IVector(2);
		nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
		nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());
		
		double r_i = this.GeometricProperties(nodalPointCoordsInGlobalCoords).get(0);
		double theta_i = this.GeometricProperties(nodalPointCoordsInGlobalCoords).get(1);
		
		theta_i = theta_i - this.theta_0;
		if (theta_i > Math.PI) {
			theta_i = theta_i - 2 * Math.PI;
		} else if (theta_i < -Math.PI) {
			theta_i = theta_i + 2 * Math.PI;
		}

		double PHI_i_eps = (Math.pow(r_i, lambda))/(2*G) * ((k - Q * (lambda + 1)) * Math.cos(lambda * theta_i) - lambda * Math.cos((lambda - 2) * theta_i));
		double PHI_i_eta = (Math.pow(r_i, lambda))/(2*G) * ((k + Q * (lambda + 1)) * Math.sin(lambda * theta_i) + lambda * Math.sin((lambda - 2) * theta_i));

		double dr = ((a - x_0) * cost + (b - y_0) * sent) / r;                                // derivadas com relação a epsilon												
		double dtheta = -(-(a - x_0) * sent + (b - y_0) * cost) / Math.pow(r, 2);

		double dPHIeps_deps = 1 / (2 * G) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - Q * (lambda + 1)) * Math.cos(lambda * theta) - lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k - Q * (lambda + 1)) *(-lambda * Math.sin(lambda * theta)) + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		double dPHIeta_deps = 1 / (2 * G) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + Q * (lambda + 1)) * Math.sin(lambda * theta) + lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k + Q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

		dr = (-(a - x_0) * sent + (b - y_0) * cost) / r;                                       // derivadas com relação a eta
		dtheta = ((a - x_0) * cost + (b - y_0) * sent) / Math.pow(r, 2);

		double dPHIeps_deta = 1 / (2 * G)* lambda* Math.pow(r, (lambda - 1))* dr* ((k - Q * (lambda + 1)) * Math.cos(lambda * theta)	- lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k - Q * (lambda + 1))* (-lambda * Math.sin(lambda * theta)) + lambda* (lambda - 2) * Math.sin((lambda - 2) * theta))* dtheta;
		double dPHIeta_deta = 1 / (2 * G)* lambda* Math.pow(r, (lambda - 1))* dr* ((k + Q * (lambda + 1)) * Math.sin(lambda * theta)	+ lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k + Q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) + lambda* (lambda - 2) * Math.cos((lambda - 2) * theta))	* dtheta;

		double PHI_i = 0;
		double dPHIdx = 0;

		// em X
			ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
			dPHIdx = dPHIeps_deps * Math.pow(cost, 2) + dPHIeta_deta * Math.pow(sent, 2) - (dPHIeps_deta + dPHIeta_deps) * sent * cost;
			PHI_i = PHI_i_eps * cost - PHI_i_eta * sent;
			if (PHI_i != 0) {
				dPHIdx = dPHIdx / PHI_i; // ! Normalizando e zerando no ponto
											// x_i,y_i
			}
			xDerivedMult1.add(dPHIdx);
			
			
		// em Y 
			ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
			dPHIdx = (dPHIeps_deps - dPHIeta_deta) * (sent * cost) - dPHIeps_deta * Math.pow(sent, 2) + dPHIeta_deps * Math.pow(cost, 2);
			PHI_i = PHI_i_eps * sent + PHI_i_eta * cost;
			if (PHI_i != 0) {
				dPHIdx = dPHIdx / PHI_i; // ! Normalizando e zerando no ponto
											// x_i,y_i
			}
			xDerivedMult2.add(dPHIdx);
		
			// all nodal dofs have the same multiplier, then:
			
			ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

			xDerivedMult.add(xDerivedMult1);
			xDerivedMult.add(xDerivedMult2);
			
			return xDerivedMult;

	}

	
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers (IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

		double x_0 = initialPoint.get(0);
		double y_0 = initialPoint.get(1);

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		
		double G = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
		double k = 0;
		if(localElement.getAnalysisModel() instanceof GFemPlaneStress){
			k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"))/(1+localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		} 
//		else if(localElement.getAnalysisModel() instanceof GfemPlaneStrain){	
//			double k = 3 - 4*localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
//		}

		double sent = Math.sin(this.theta_0);
		double cost = Math.cos(this.theta_0);
		
		double r = this.GeometricProperties(naturalCoordsInGlobalCoords).get(0);
		double theta = this.GeometricProperties(naturalCoordsInGlobalCoords).get(1);
		
		theta = theta - this.theta_0;
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < ((-1) * Math.PI)) {
			theta = theta + 2 * Math.PI;
		}

		IVector nodalPointCoordsInGlobalCoords = new IVector(2);
		nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
		nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());
		
		double r_i = this.GeometricProperties(nodalPointCoordsInGlobalCoords).get(0);
		double theta_i = this.GeometricProperties(nodalPointCoordsInGlobalCoords).get(1);
		
		theta_i = theta_i - this.theta_0;
		if (theta_i > Math.PI) {
			theta_i = theta_i - 2 * Math.PI;
		} else if (theta_i < -Math.PI) {
			theta_i = theta_i + 2 * Math.PI;
		}

		double PHI_i_eps = (Math.pow(r_i, lambda))/(2*G) * ((k - Q * (lambda + 1)) * Math.cos(lambda * theta_i) - lambda * Math.cos((lambda - 2) * theta_i));
		double PHI_i_eta = (Math.pow(r_i, lambda))/(2*G) * ((k + Q * (lambda + 1)) * Math.sin(lambda * theta_i) + lambda * Math.sin((lambda - 2) * theta_i));

		double dr = ((a - x_0) * cost + (b - y_0) * sent) / r;                                // derivadas com relação a epsilon												
		double dtheta = -(-(a - x_0) * sent + (b - y_0) * cost) / Math.pow(r, 2);

		double dPHIeps_deps = 1 / (2 * G) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - Q * (lambda + 1)) * Math.cos(lambda * theta) - lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k - Q * (lambda + 1)) *(-lambda * Math.sin(lambda * theta)) + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		double dPHIeta_deps = 1 / (2 * G) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + Q * (lambda + 1)) * Math.sin(lambda * theta) + lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k + Q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

		dr = (-(a - x_0) * sent + (b - y_0) * cost) / r;                                       // derivadas com relação a eta
		dtheta = ((a - x_0) * cost + (b - y_0) * sent) / Math.pow(r, 2);

		double dPHIeps_deta = 1 / (2 * G)* lambda* Math.pow(r, (lambda - 1))* dr* ((k - Q * (lambda + 1)) * Math.cos(lambda * theta)	- lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k - Q * (lambda + 1))* (-lambda * Math.sin(lambda * theta)) + lambda* (lambda - 2) * Math.sin((lambda - 2) * theta))* dtheta;
		double dPHIeta_deta = 1 / (2 * G)* lambda* Math.pow(r, (lambda - 1))* dr* ((k + Q * (lambda + 1)) * Math.sin(lambda * theta)	+ lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * G) * ((k + Q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) + lambda* (lambda - 2) * Math.cos((lambda - 2) * theta))	* dtheta;

		double PHI_i = 0;
		double dPHIdy = 0;

		// em X
			ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
			dPHIdy = (dPHIeps_deps-dPHIeta_deta) * (sent*cost) - dPHIeta_deps*Math.pow(sent, 2)+dPHIeps_deta*Math.pow(cost, 2);
			PHI_i = PHI_i_eps * cost - PHI_i_eta * sent;
			if (PHI_i != 0) {
				dPHIdy = dPHIdy / PHI_i; // ! Normalizando e zerando no ponto x_i,y_i
			}
			yDerivedMult1.add(dPHIdy);
			
			
		// em Y 
			ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
			dPHIdy = dPHIeps_deps*Math.pow(sent, 2)+dPHIeta_deta*Math.pow(cost, 2)+(dPHIeps_deta+dPHIeta_deps)*sent*cost;
			PHI_i = PHI_i_eps*sent   + PHI_i_eta * cost;
			if (PHI_i != 0) {
				dPHIdy = dPHIdy / PHI_i; // ! Normalizando e zerando no ponto x_i,y_i
			}
			yDerivedMult2.add(dPHIdy);
		
			// all nodal dofs have the same multiplier, then:
			
			ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

			yDerivedMult.add(yDerivedMult1);
			yDerivedMult.add(yDerivedMult2);
			
			return yDerivedMult;

	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setEnrichmentParameterX(ArrayList<Integer> parX) {
		// TODO Auto-generated method stub

	}

	@Override
	public void setEnrichmentParameterY(ArrayList<Integer> parY) {
		// TODO Auto-generated method stub

	}

	@Override
	public void setEnrichmentParameterZ(ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub

	}

	@Override
	public void setEnrichmentParameters(ArrayList<Integer> parX,
			ArrayList<Integer> parY, ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub

	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
//		// valores de x e y nodais
//		double x_i = currentNode.getX();
//		double y_i = currentNode.getY();
//
//		double cost = Math.cos(this.theta_0);
//		double sent = Math.sin(this.theta_0);
//
//		double r = this.GeometricProperties(naturalCoordsInGlobalCoords).get(0);
//		double theta = this.GeometricProperties(naturalCoordsInGlobalCoords).get(1);
//
//		theta = theta - this.theta_0;
//		if (theta > Math.PI) {
//			theta = theta - 2 * Math.PI;
//		} else if (theta < -Math.PI) {
//			theta = theta + 2 * Math.PI;
//		}
//
//		IVector coordinates = new IVector(2);
//		coordinates.setElement(0, x_i);
//		coordinates.setElement(1, y_i);
//
//		double r_i = this.GeometricProperties(coordinates).get(0);
//		double theta_i = this.GeometricProperties(coordinates).get(1);
//
//		theta_i = theta_i - this.theta_0;
//		if (theta_i > Math.PI) {
//			theta_i = theta_i - 2 * Math.PI;
//		} else if (theta < (-Math.PI)) {
//			theta_i = theta_i + 2 * Math.PI;
//		}
//
//		double PHI_eps = ((Math.pow(r, lambda)) / (2 * G))* (((k - Q * (lambda + 1)) * Math.cos(lambda * theta)) - lambda* Math.cos((lambda - 2) * theta));
//		double PHI_i_eps = ((Math.pow(r_i, lambda)) / (2 * G))* (((k - Q * (lambda + 1)) * Math.cos(lambda * theta_i)) - lambda* Math.cos((lambda - 2) * theta_i));
//		double PHI_eta = ((Math.pow(r, lambda)) / (2 * G))* (((k - Q * (lambda + 1)) * Math.sin(lambda * theta)) - lambda* Math.sin((lambda - 2) * theta));
//		double PHI_i_eta = ((Math.pow(r_i, lambda)) / (2 * G))* (((k + Q * (lambda + 1)) * Math.sin(lambda * theta_i)) - lambda* Math.sin((lambda - 2) * theta_i));
//
//		// em x
//		ArrayList<Double> multipliersX = new ArrayList<Double>();
//		double PHI;
//		double PHI_i;
//		PHI = PHI_eps * cost - PHI_eta * sent;
//		PHI_i = PHI_i_eps * cost - PHI_i_eta * sent;
//		multipliersX.add(PHI_i);
//
//		// em y
//		ArrayList<Double> multipliersY = new ArrayList<Double>();
//		PHI = PHI_eps * sent - PHI_eta * cost;
//		PHI_i = PHI_i_eps * sent - PHI_i_eta * cost;
//		multipliersY.add(PHI_i);
//
//		if (PHI_i != 0) {
//			PHI = PHI / PHI_i - 1;
//		}
//
//		// all nodal dofs have the same multiplier, then:
//				
//		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();
//
//		multipliers.add(multipliersX);
//		multipliers.add(multipliersY);
//				
//		return multipliers;		
		return null;
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element localElement) {

		ArrayList<Double> xDerivedMult = new ArrayList<Double>();

		return xDerivedMult;
	}

	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element localElement) {

		ArrayList<Double> yDerivedMult = new ArrayList<Double>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape())
				.getDerivedShapeFunction(g, localElement);

		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(
				nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement
					.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1,
					nodalDisplacementOnDouble[2 * i + 1]);
		}

		IMatrix derivedShapeFunctionY = derivedShapeFunction.getRow2(1);

		IMatrix yDevMultMatrix = derivedShapeFunctionY.mul2(nodalDisplacement);

		for (int i = 0; i < yDevMultMatrix.getNumCol(); i++) {
			yDerivedMult.set(i, yDevMultMatrix.getElement(0, i));
		}

		return yDerivedMult;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, Element localElement) {

		ArrayList<Double> zDerivedMult = new ArrayList<Double>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape())
				.getDerivedShapeFunction(g, localElement);

		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(
				nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement
					.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1,
					nodalDisplacementOnDouble[2 * i + 1]);
		}

		IMatrix derivedShapeFunctionZ = derivedShapeFunction.getRow2(2);

		IMatrix zDevMultMatrix = derivedShapeFunctionZ.mul2(nodalDisplacement);

		for (int i = 0; i < zDevMultMatrix.getNumCol(); i++) {
			zDerivedMult.set(i, zDevMultMatrix.getElement(0, i));
		}

		return zDerivedMult;
	}

	public ArrayList<Double> GeometricProperties(IVector coordinates) {

		double r;
		double theta;

		double a = coordinates.getElement(0);
		double b = coordinates.getElement(1);

		double l_x, l_y;
		
		double x_0 = initialPoint.get(0);
		double y_0 = initialPoint.get(1);

		l_x = a - x_0;
		l_y = b - y_0;

//		if (Math.abs(Math.abs(l_x) - Math.abs(l_y)) < 1E-10) {
//			if (l_y >= 0) {
//				l_x = Math.abs(l_x);
//			} else {
//				l_x = -Math.abs(l_x);
//			}
//			//l_y = l_x;
//		}

		double temp = Math.pow(l_x, 2) + Math.pow(l_y, 2);
		r = Math.sqrt(temp);

		if (r == 0) {
			theta = 0;
		} else{
			l_x = l_x / r;
			l_y = l_y / r;

			theta = Math.acos(l_x);

			if (l_x > 0) {
				if (l_y * l_x < 0) {
					theta = 2 * Math.PI - theta; // quarto quadrante
				}
			} else if (l_x < 0) {
				if (l_y * l_x > 0) {
					theta = 2 * Math.PI - theta; // terceiro quadrante
				}
			} else if (l_x == 0) {
				if (l_y < 0) {
					theta = 3 * Math.PI / 2; // terceiro quadrante
				}
			}
		}

		// storing r and theta at ArrayList
		ArrayList<Double> geoProp = new ArrayList<Double>();
		geoProp.add(r);
		geoProp.add(theta);

		return geoProp;
	}
	
	public double getQ() {
		return Q;
	}

	public void setQ(double q) {
		this.Q = q;
	}

	public double getTheta_0() {
		return theta_0;
	}

	public void setTheta_0(double theta_0) {
		this.theta_0 = theta_0;
	}

	public void setInitialPoint(ArrayList<Double> initialPoint){
		this.initialPoint = initialPoint;
	}
	
	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}
	
	public double getLambda() {
		return lambda;
	}

	public void setLambda(double lambda) {
		this.lambda = lambda;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, ElementNode currentNode,
			Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

}
