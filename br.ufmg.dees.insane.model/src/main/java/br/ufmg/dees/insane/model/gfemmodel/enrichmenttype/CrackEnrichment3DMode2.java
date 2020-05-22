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
package br.ufmg.dees.insane.model.gfemmodel.enrichmenttype;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.HpCloudPlaneStrain;
import br.ufmg.dees.insane.analysismodel.HpCloudPlaneStress;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpBarCell;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a crack enrichment for mode I. For more information see Felicio's
 * PH thesis pg47.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since Aug 2011
 */
public class CrackEnrichment3DMode2 extends EnrichmentType {
	
	private String label;
	private ArrayList<Double> initialPoint = new ArrayList<Double>();
	private double q;
	private double theta0; // distance between direction of the crack (in the
	// way of crack growing) and cartesian coordinate x
	// --> more information see pag 170 Finite Element
	// Analysis B. Szabo and I. Babuska 1991
	private double lambda;
	
	ArrayList<ArrayList<Double>> direction;

	/** {@inheritDoc} */
	public String getLabel() {
		return this.label;
	}

	/** {@inheritDoc} */
	public void setLabel(String label) {
		this.label = label;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfParameters() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

		double xi = currentNode.getX();
		double yi = currentNode.getY();
		double zi = currentNode.getZ();
		
		IMatrix cosSen = new IMatrix(3,3);
		
		cosSen.setElement(0, 0, this.getDirection().get(0).get(0));
    cosSen.setElement(0, 1, this.getDirection().get(0).get(1));
    cosSen.setElement(0, 2, this.getDirection().get(0).get(2));
    cosSen.setElement(1, 0, this.getDirection().get(1).get(0));
    cosSen.setElement(1, 1, this.getDirection().get(1).get(1));
    cosSen.setElement(1, 2, this.getDirection().get(1).get(2));
    cosSen.setElement(2, 0, this.getDirection().get(2).get(0));
    cosSen.setElement(2, 1, this.getDirection().get(2).get(1));
    cosSen.setElement(2, 2, this.getDirection().get(2).get(2));
		
		IMatrix cosSenT = cosSen.transpose3();
		

		double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
		double k = 0;
		if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
			k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
					(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		} else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
			k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		} else {
			k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
			//k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
			//		(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		}

//		double cost = Math.cos(this.theta0);
	//	double sent = Math.sin(this.theta0);
		
		IVector inicialPointInVector = new IVector(3);
		
		inicialPointInVector.setElement(0, this.getInitialPoint().get(0));
		inicialPointInVector.setElement(1, this.getInitialPoint().get(1));
		inicialPointInVector.setElement(2, this.getInitialPoint().get(2));
		
		
		IVector coordenadasNoLocal = new IVector(3);
		
		IVector naturalCoordsInGlobalCoordsMenosInicial = new IVector(3);
		
		naturalCoordsInGlobalCoordsMenosInicial.sub(naturalCoordsInGlobalCoords,inicialPointInVector);
		
		coordenadasNoLocal.mul(cosSenT,naturalCoordsInGlobalCoordsMenosInicial);
		

		double r = this.geometricProperties(coordenadasNoLocal).get(0);
		double theta = this.geometricProperties(coordenadasNoLocal).get(1);

/*		theta = theta - this.theta0;*/
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < -Math.PI) {
			theta = theta + 2 * Math.PI;
		}

		IVector coordinates = new IVector(3);
		coordinates.setElement(0, xi);
		coordinates.setElement(1, yi);
		coordinates.setElement(2, zi);
		
    IVector coordenadasNoLocalNode = new IVector(3);
    
    coordinates.sub(inicialPointInVector);
    
    coordenadasNoLocalNode.mul(cosSenT,coordinates);

		double ri = this.geometricProperties(coordenadasNoLocalNode).get(0);
		double thetai = this.geometricProperties(coordenadasNoLocalNode).get(1);

	/*	thetai = thetai - this.theta0;*/
		if (thetai > Math.PI) {
			thetai = thetai - 2 * Math.PI;
		} else if (thetai < (-Math.PI)) {
			thetai = thetai + 2 * Math.PI;
		}
		
		double phiEps = ((Math.pow(r, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.sin(lambda * theta)) - lambda * Math.sin((lambda - 2) * theta));
    double phiIEps = ((Math.pow(ri, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.sin(lambda * thetai)) - lambda * Math.sin((lambda - 2) * thetai));
    double phiEta = ((-1)*(Math.pow(r, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.cos(lambda * theta)) + lambda * Math.cos((lambda - 2) * theta));
    double phiIEta = ((-1)*(Math.pow(ri, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.cos(lambda * thetai)) + lambda * Math.cos((lambda - 2) * thetai));

    double phiZeta = Math.pow(r, (2 * lambda)) * Math.cos(theta * 2 * lambda) / (2 * g);
    double phiIZeta = phiZeta;
    
    IVector deslocLocal = new IVector(3);
    
    deslocLocal.setElement(0, phiEps);
    deslocLocal.setElement(1, phiEta);
    deslocLocal.setElement(2,phiZeta);
    
    IVector deslocILocal = new IVector(3);
    
    deslocILocal.setElement(0, phiIEps);
    deslocILocal.setElement(1, phiIEta);
    deslocILocal.setElement(2,phiIZeta);

 IVector deslocGlobal = new IVector(3);
 
 deslocGlobal.mul(cosSen, deslocLocal);
 
 IVector deslocIGlobal = new IVector(3);
 
 deslocIGlobal.mul(cosSen, deslocILocal);
		
		
		ArrayList<Double> multipliersX = new ArrayList<Double>();
		ArrayList<Double> multipliersY = new ArrayList<Double>();
    ArrayList<Double> multipliersZ = new ArrayList<Double>();
		double phi;
		double phiI;
		
		phi=deslocGlobal.getElement(0);
		phiI = deslocIGlobal.getElement(0);

		// em x
	/*	phi = phiEps * cost - phiEta * sent;
		phiI = phiIEps * cost - phiIEta * sent;*/
		if (phiI != 0) {
			phi = (phi / phiI) - 1;
		}
		multipliersX.add(phi);

		// em y
	/*	phi = phiEps * sent + phiEta * cost;
		phiI = phiIEps * sent + phiIEta * cost;*/
		
	  phi=deslocGlobal.getElement(1);
    phiI = deslocIGlobal.getElement(1);
		
		if (phiI != 0) {
			phi = (phi / phiI) - 1;
		}
		multipliersY.add(phi);
		
	  multipliersZ.add(deslocGlobal.getElement(2));

		// all nodal dofs have the same multiplier, then:
		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

		multipliers.add(multipliersX);
		multipliers.add(multipliersY);
		multipliers.add(multipliersZ);

/*		// For 3D problems
		ArrayList<Double> multipliersZ = new ArrayList<Double>();
		double phiZeta = Math.pow(r, lambda) * Math.sin(lambda * theta) / (2 * g);
		if (localElement.getLocalCartesianNodalCoordsMatrix().getNumCol() == 3) {
			multipliersZ.add(phiZeta);
			multipliers.add(multipliersZ);
		}*/

		return multipliers;
	}

	/** {@inheritDoc} */
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

		double x0 = initialPoint.get(0);
		double y0 = initialPoint.get(1);
		double z0 = initialPoint.get(2);

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);
		
    IMatrix cosSen = new IMatrix(3,3);
    
    cosSen.setElement(0, 0, this.getDirection().get(0).get(0));
    cosSen.setElement(0, 1, this.getDirection().get(0).get(1));
    cosSen.setElement(0, 2, this.getDirection().get(0).get(2));
    cosSen.setElement(1, 0, this.getDirection().get(1).get(0));
    cosSen.setElement(1, 1, this.getDirection().get(1).get(1));
    cosSen.setElement(1, 2, this.getDirection().get(1).get(2));
    cosSen.setElement(2, 0, this.getDirection().get(2).get(0));
    cosSen.setElement(2, 1, this.getDirection().get(2).get(1));
    cosSen.setElement(2, 2, this.getDirection().get(2).get(2));
    
    IMatrix cosSenT = cosSen.transpose3();
    

		double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
		double k = 0;
		if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
			k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
					(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		} else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
			k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
		} else {
			k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
			//k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
			//		(1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
		}

//		double sent = Math.sin(this.theta0);
//		double cost = Math.cos(this.theta0);
		
    IVector inicialPointInVector = new IVector(3);
    
    inicialPointInVector.setElement(0, this.getInitialPoint().get(0));
    inicialPointInVector.setElement(1, this.getInitialPoint().get(1));
    inicialPointInVector.setElement(2, this.getInitialPoint().get(2));
    
    
    IVector coordenadasNoLocal = new IVector(3);
    
    IVector naturalCoordsInGlobalCoordsMenosInicial = new IVector(3);
    
    naturalCoordsInGlobalCoordsMenosInicial.sub(naturalCoordsInGlobalCoords,inicialPointInVector);
    
    coordenadasNoLocal.mul(cosSenT,naturalCoordsInGlobalCoordsMenosInicial);

		double r = this.geometricProperties(coordenadasNoLocal).get(0);
		double theta = this.geometricProperties(coordenadasNoLocal).get(1);

	/*	theta = theta - this.theta0;*/
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < ((-1) * Math.PI)) {
			theta = theta + 2 * Math.PI;
		}

		IVector nodalPointCoordsInGlobalCoords = new IVector(3);
		nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
		nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());
		nodalPointCoordsInGlobalCoords.setElement(2, currentNode.getZ());
		
	  IVector coordenadasNoLocalNode = new IVector(3);
	    
	  nodalPointCoordsInGlobalCoords.sub(inicialPointInVector);
	    
	    coordenadasNoLocalNode.mul(cosSenT,nodalPointCoordsInGlobalCoords);


		double ri = this.geometricProperties(coordenadasNoLocalNode).get(0);
		double thetaI = this.geometricProperties(coordenadasNoLocalNode).get(1);

		/*thetaI = thetaI - this.theta0;*/
		if (thetaI > Math.PI) {
			thetaI = thetaI - 2 * Math.PI;
		} else if (thetaI < -Math.PI) {
			thetaI = thetaI + 2 * Math.PI;
		}

		double phiIEps = ((Math.pow(ri, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.sin(lambda * thetaI)) - lambda * Math.sin((lambda - 2) * thetaI));
		double phiIEta = ((-1)*(Math.pow(ri, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.cos(lambda * thetaI)) + lambda * Math.cos((lambda - 2) * thetaI));
		double phiIZeta = Math.pow(ri, (lambda)) * Math.sin(thetaI * 3 * lambda) / (2 * g);
		
	//	double dr = (coordenadasNoLocal.getElement(0) * Math.cos(theta) + coordenadasNoLocal.getElement(1) * Math.sin(theta)) / r; // derivadas com
															 // relacao a epsilon
		
		double dr=coordenadasNoLocal.getElement(0)/r;
		double dtheta = - coordenadasNoLocal.getElement(1)/Math.pow(r, 2);
		//double dtheta = -(-coordenadasNoLocal.getElement(0) * Math.sin(theta) + coordenadasNoLocal.getElement(1) * Math.cos(theta)) / Math.pow(r, 2);

		double dPHIepsDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.sin(lambda * theta) - 
        lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) - 
            lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;
		
		double dPHIetaDeps = -1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.cos(lambda * theta) + 
        lambda * Math.cos((lambda - 2) * theta)) - Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) - 
            lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		double dPHIzetaDeps =1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
		
		//dr = (-coordenadasNoLocal.getElement(0) * Math.sin(theta) + coordenadasNoLocal.getElement(1) * Math.cos(theta)) / r; // derivadas com
													   // relacao a eta
		dr=coordenadasNoLocal.getElement(1)/r;
		dtheta=coordenadasNoLocal.getElement(0)/Math.pow(r, 2);
		//dtheta = (coordenadasNoLocal.getElement(0) * Math.cos(theta) + coordenadasNoLocal.getElement(1) * Math.sin(theta)) / Math.pow(r, 2);

		double dPHIepsDeta =1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.sin(lambda * theta) - 
        lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) - 
            lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;
		
		double dPHIetaDeta = -1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.cos(lambda * theta) + 
        lambda * Math.cos((lambda - 2) * theta)) - Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) - 
            lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		double dPHIzetaDeta =  1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
		
		
		
		
	/*	double phiI = 0;
		double dPHIdx = 0;*/

		IMatrix derivLocal = new IMatrix(3,3);
		
		derivLocal.setElement(0, 0, dPHIepsDeps);
		derivLocal.setElement(0, 1, dPHIepsDeta);
		derivLocal.setElement(0, 2, 0);
		derivLocal.setElement(1, 0, dPHIetaDeps);
		derivLocal.setElement(1, 1, dPHIetaDeta);
		derivLocal.setElement(1, 2, 0);
		derivLocal.setElement(2, 0, dPHIzetaDeps);
		derivLocal.setElement(2, 1, dPHIzetaDeta);
		derivLocal.setElement(2, 2, 0);
		
	//  IMatrix derivLocalT = new IMatrix(3,3);
	//  derivLocalT= derivLocal.transpose3();
		
		/*// em X
		ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
		dPHIdx = dPHIepsDeps * Math.pow(Math.cos(theta), 2) + dPHIetaDeta * Math.pow(Math.sin(theta), 2) - (dPHIepsDeta + dPHIetaDeps) * Math.sin(theta) * Math.cos(theta);
		phiI = phiIEps * Math.cos(theta) - phiIEta * Math.sin(theta);
		if (phiI != 0) {
			dPHIdx = dPHIdx / phiI; // ! Normalizando e zerando no ponto
			// x_i,y_i
		}
		derivLocal.setElement(0,dPHIdx);

		// em Y
		ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
		dPHIdx = (dPHIepsDeps - dPHIetaDeta) * (Math.sin(theta) * Math.cos(theta)) - dPHIepsDeta * Math.pow(Math.sin(theta), 2) + dPHIetaDeps * Math.pow(Math.cos(theta), 2);
		phiI = phiIEps * Math.sin(theta) + phiIEta * Math.cos(theta);
		if (phiI != 0) {
			dPHIdx = dPHIdx / phiI; // ! Normalizando e zerando no ponto
			// x_i,y_i
		}
		derivLocal.setElement(1,dPHIdx);
		
		// em Z
		
		ArrayList<Double> xDerivedMult3 = new ArrayList<Double>();
		dPHIdx = dPHIzetaDeps * Math.cos(theta) - dPHIzetaDeta * Math.sin(theta) ;
	//	if (phiIZeta != 0) {
	//		dPHIdx = dPHIdx / phiIZeta; 
	//	}
		derivLocal.setElement(3,dPHIdx);*/
		

		// all nodal dofs have the same multiplier, then:
		
		ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
		ArrayList<Double> xDerivedMult3 = new ArrayList<Double>();
		
		IMatrix derivGlobalAux = new IMatrix(3,3);
		IMatrix derivGlobal = new IMatrix(3,3);
		 
		 derivGlobalAux.mul(cosSenT, derivLocal);
		 derivGlobal.mul(derivGlobalAux,cosSen);

		 xDerivedMult1.add(derivGlobal.getElement(0,0));
		 xDerivedMult2.add(derivGlobal.getElement(1,0));
		 xDerivedMult3.add(derivGlobal.getElement(2,0));
		ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

		xDerivedMult.add(xDerivedMult1);
		xDerivedMult.add(xDerivedMult2);
		xDerivedMult.add(xDerivedMult3);

		return xDerivedMult;

	}

	/** {@inheritDoc} */
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {

	  double x0 = initialPoint.get(0);
    double y0 = initialPoint.get(1);
    double z0 = initialPoint.get(2);

    double a = naturalCoordsInGlobalCoords.getElement(0);
    double b = naturalCoordsInGlobalCoords.getElement(1);
    double c = naturalCoordsInGlobalCoords.getElement(2);
    
    IMatrix cosSen = new IMatrix(3,3);
    
    cosSen.setElement(0, 0, this.getDirection().get(0).get(0));
    cosSen.setElement(0, 1, this.getDirection().get(0).get(1));
    cosSen.setElement(0, 2, this.getDirection().get(0).get(2));
    cosSen.setElement(1, 0, this.getDirection().get(1).get(0));
    cosSen.setElement(1, 1, this.getDirection().get(1).get(1));
    cosSen.setElement(1, 2, this.getDirection().get(1).get(2));
    cosSen.setElement(2, 0, this.getDirection().get(2).get(0));
    cosSen.setElement(2, 1, this.getDirection().get(2).get(1));
    cosSen.setElement(2, 2, this.getDirection().get(2).get(2));
    
    IMatrix cosSenT = cosSen.transpose3();
    

    double g = localElement.getDegenerations().get(0).getMaterial().getShearModulus();
    double k = 0;
    if (localElement.getAnalysisModel() instanceof GFemPlaneStress) {
      k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
          (1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
    } else if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {
      k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
    } else {
      k = 3 - 4 * localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON");
      //k = (3 - localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON")) / 
      //    (1 + localElement.getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"));
    }

//    double sent = Math.sin(this.theta0);
//    double cost = Math.cos(this.theta0);
    
    IVector inicialPointInVector = new IVector(3);
    
    inicialPointInVector.setElement(0, this.getInitialPoint().get(0));
    inicialPointInVector.setElement(1, this.getInitialPoint().get(1));
    inicialPointInVector.setElement(2, this.getInitialPoint().get(2));
    
    
    IVector coordenadasNoLocal = new IVector(3);
    
IVector naturalCoordsInGlobalCoordsMenosInicial = new IVector(3);
    
    naturalCoordsInGlobalCoordsMenosInicial.sub(naturalCoordsInGlobalCoords,inicialPointInVector);
    
    coordenadasNoLocal.mul(cosSenT,naturalCoordsInGlobalCoordsMenosInicial);

    double r = this.geometricProperties(coordenadasNoLocal).get(0);
    double theta = this.geometricProperties(coordenadasNoLocal).get(1);

  /*  theta = theta - this.theta0;*/
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < ((-1) * Math.PI)) {
      theta = theta + 2 * Math.PI;
    }

    IVector nodalPointCoordsInGlobalCoords = new IVector(3);
    nodalPointCoordsInGlobalCoords.setElement(0, currentNode.getX());
    nodalPointCoordsInGlobalCoords.setElement(1, currentNode.getY());
    nodalPointCoordsInGlobalCoords.setElement(2, currentNode.getZ());
    
    IVector coordenadasNoLocalNode = new IVector(3);
      
    nodalPointCoordsInGlobalCoords.sub(inicialPointInVector);
      
      coordenadasNoLocalNode.mul(cosSenT,nodalPointCoordsInGlobalCoords);


    double ri = this.geometricProperties(coordenadasNoLocalNode).get(0);
    double thetaI = this.geometricProperties(coordenadasNoLocalNode).get(1);

    /*thetaI = thetaI - this.theta0;*/
    if (thetaI > Math.PI) {
      thetaI = thetaI - 2 * Math.PI;
    } else if (thetaI < -Math.PI) {
      thetaI = thetaI + 2 * Math.PI;
    }

    double phiIEps = ((Math.pow(ri, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.sin(lambda * thetaI)) - lambda * Math.sin((lambda - 2) * thetaI));
    double phiIEta = (-1*(Math.pow(ri, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.cos(lambda * thetaI)) + lambda * Math.cos((lambda - 2) * thetaI));
    double phiIZeta = Math.pow(ri, (lambda)) * Math.sin(thetaI * 3 * lambda) / (2 * g);
    
  //  double dr = (coordenadasNoLocal.getElement(0) * Math.cos(theta) + coordenadasNoLocal.getElement(1) * Math.sin(theta)) / r; // derivadas com
                               // relacao a epsilon
    
    double dr=coordenadasNoLocal.getElement(0)/r;
    double dtheta = - coordenadasNoLocal.getElement(1)/Math.pow(r, 2);
    //double dtheta = -(-coordenadasNoLocal.getElement(0) * Math.sin(theta) + coordenadasNoLocal.getElement(1) * Math.cos(theta)) / Math.pow(r, 2);

    double dPHIepsDeps =  1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.sin(lambda * theta) - 
        lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) - 
            lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;
    
    double dPHIetaDeps = -1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.cos(lambda * theta) + 
        lambda * Math.cos((lambda - 2) * theta)) - Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) - 
            lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
    double dPHIzetaDeps = 1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
    
    //dr = (-coordenadasNoLocal.getElement(0) * Math.sin(theta) + coordenadasNoLocal.getElement(1) * Math.cos(theta)) / r; // derivadas com
                             // relacao a eta
    dr=coordenadasNoLocal.getElement(1)/r;
    dtheta=coordenadasNoLocal.getElement(0)/Math.pow(r, 2);
    //dtheta = (coordenadasNoLocal.getElement(0) * Math.cos(theta) + coordenadasNoLocal.getElement(1) * Math.sin(theta)) / Math.pow(r, 2);

    double dPHIepsDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.sin(lambda * theta) - 
        lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * (lambda * Math.cos(lambda * theta)) - 
            lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;
    
    double dPHIetaDeta =-1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.cos(lambda * theta) + 
        lambda * Math.cos((lambda - 2) * theta)) - Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * (-lambda * Math.sin(lambda * theta)) - 
            lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
    double dPHIzetaDeta =  1/(g) * lambda * Math.pow(r, (2 * lambda - 1)) * Math.cos((2 * lambda * theta)) * dr - Math.pow(r, 2 * lambda)/(2*g)*Math.sin((lambda*theta*2))*lambda*2*dtheta;
    
    
    
    
  /*  double phiI = 0;
    double dPHIdx = 0;*/

    IMatrix derivLocal = new IMatrix(3,3);
    
    derivLocal.setElement(0, 0, dPHIepsDeps);
    derivLocal.setElement(0, 1, dPHIepsDeta);
    derivLocal.setElement(0, 2, 0);
    derivLocal.setElement(1, 0, dPHIetaDeps);
    derivLocal.setElement(1, 1, dPHIetaDeta);
    derivLocal.setElement(1, 2, 0);
    derivLocal.setElement(2, 0, dPHIzetaDeps);
    derivLocal.setElement(2, 1, dPHIzetaDeta);
    derivLocal.setElement(2, 2, 0);

		ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();
		
		ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
    ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
    ArrayList<Double> yDerivedMult3 = new ArrayList<Double>();
    
    IMatrix derivGlobalAux = new IMatrix(3,3);
    IMatrix derivGlobal = new IMatrix(3,3);
     
     derivGlobalAux.mul(cosSenT, derivLocal);
     derivGlobal.mul(derivGlobalAux,cosSen);

     yDerivedMult1.add(derivGlobal.getElement(0,1));
     yDerivedMult2.add(derivGlobal.getElement(1,1));
     yDerivedMult3.add(derivGlobal.getElement(2,1));


		yDerivedMult.add(yDerivedMult1);
		yDerivedMult.add(yDerivedMult2);
		yDerivedMult.add(yDerivedMult3);

		return yDerivedMult;

	}

	//enriquecimento de trinca para o m�todo h-p cloud
	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, Element element, ParametricElement parametricElement, AnalysisModel analysisModel) {
		//public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector coordsOfxq, MfreeNode currentMfreeNode, ParametricElement parametricElement, AnalysisModel analysisModel) 
		double xi = currentMfreeNode.getX();
		double yi = currentMfreeNode.getY();
		//double zero = 1E-12;
		//double g =localElement.getDegenerations().get(0).getMaterial().getShearModulus();
		double k = 0;
		double g = 0;
		ArrayList<Degeneration> dg = new ArrayList<Degeneration>();
		AnalysisModel an = null;

		if (parametricElement != null) {
			//ArrayList<Degeneration>  dg = parametricElement.getDegenerations();
			dg = parametricElement.getDegenerations();
			an = parametricElement.getAnalysisModel();

		} else if (element != null) {
			dg = element.getDegenerations();
			an = element.getGlobalAnalysisModel();
		}
		g = dg.get(0).getMaterial().getShearModulus();

		if (parametricElement instanceof HpBarCell) {
			if (an instanceof HpCloudPlaneStress) {
				k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
			} else if (an instanceof HpCloudPlaneStrain) {
				k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
			}
		} else {

			if (an instanceof HpCloudPlaneStress) {
				k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
			} else if (an instanceof HpCloudPlaneStrain) {
				k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
			}
		}
		//if (a instanceof PlaneStressMfree) {
		//				if (parametricElement.getGlobalAnalysisModel() instanceof PlaneStressMfree) {
		//					k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
		//				} else if (parametricElement.getGlobalAnalysisModel() instanceof PlaneStrainMfree) {
		//					k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
		//				}
		//			} else {
		//
		//				if (parametricElement.getAnalysisModel() instanceof PlaneStressMfree) {
		//					k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
		//				} else if (parametricElement.getAnalysisModel() instanceof PlaneStrainMfree) {
		//					k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
		//				}

		//			}

		//		 else if (element !=null) {
		//			if (element.getAnalysisModel() instanceof PlaneStressMfree) {
		//				
		//			}
		//		}

		//double cost = Math.cos(this.theta0);
		//double sent = Math.sin(this.theta0);
		double cost = Math.cos(Math.PI);
		double sent = Math.sin(Math.PI);

		double r = this.geometricProperties(coordsOfxq).get(0);
		double theta = this.geometricProperties(coordsOfxq).get(1);

		//theta = theta - this.theta0;
		theta = theta - Math.PI;
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < -Math.PI) {
			theta = theta + 2 * Math.PI;
		}

		IVector coordinates = new IVector(2);
		coordinates.setElement(0, xi);
		coordinates.setElement(1, yi);

		double ri = this.geometricProperties(coordinates).get(0);
		double thetai = this.geometricProperties(coordinates).get(1);

		thetai = thetai - this.theta0;
		if (thetai > Math.PI) {
			thetai = thetai - 2 * Math.PI;
		} else if (thetai < (-Math.PI)) {
			thetai = thetai + 2 * Math.PI;
		}

		double phiEps = ((Math.pow(r, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.cos(lambda * theta)) - lambda * Math.cos((lambda - 2) * theta));
		double phiIEps = ((Math.pow(ri, lambda)) / (2 * g)) * (((k - q * (lambda + 1)) * Math.cos(lambda * thetai)) - lambda * Math.cos((lambda - 2) * thetai));
		double phiEta = ((Math.pow(r, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.sin(lambda * theta)) + lambda * Math.sin((lambda - 2) * theta));
		double phiIEta = ((Math.pow(ri, lambda)) / (2 * g)) * (((k + q * (lambda + 1)) * Math.sin(lambda * thetai)) + lambda * Math.sin((lambda - 2) * thetai));

		ArrayList<Double> multipliersX = new ArrayList<Double>();
		ArrayList<Double> multipliersY = new ArrayList<Double>();
		double phi;
		double phiI;

		// em x
		phi = phiEps * cost - phiEta * sent;
		phiI = phiIEps * cost - phiIEta * sent;
		if (phiI != 0) {
			phi = (phi / phiI) - 1;
		}
		multipliersX.add(phi);

		//teste///////////////
		//multipliersY.add(phi);
		//fim test///////////

		// em y
		phi = phiEps * sent + phiEta * cost;
		phiI = phiIEps * sent + phiIEta * cost;
		if (phiI != 0) {
			phi = (phi / phiI) - 1;
		}
		multipliersY.add(phi);

		//teste///////////////
		//multipliersX.add(phi);
		//fim test///////////

		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> multipliers = new ArrayList<ArrayList<Double>>();

		multipliers.add(multipliersX);
		multipliers.add(multipliersY);

		return multipliers;
	}
	@Override
	public ArrayList<Double> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

		ArrayList<Double> yDerivedMult = new ArrayList<Double>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(g, localElement);

		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}

		IMatrix derivedShapeFunctionY = derivedShapeFunction.getRow2(1);

		IMatrix yDevMultMatrix = derivedShapeFunctionY.mul2(nodalDisplacement);

		for (int i = 0; i < yDevMultMatrix.getNumCol(); i++) {
			yDerivedMult.set(i, yDevMultMatrix.getElement(0, i));
		}

		return yDerivedMult;
	}

	@Override
	public ArrayList<Double> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

		ArrayList<Double> zDerivedMult = new ArrayList<Double>();

		double a = naturalCoordsInGlobalCoords.getElement(0);
		double b = naturalCoordsInGlobalCoords.getElement(1);
		double c = naturalCoordsInGlobalCoords.getElement(2);

		double[] g = new double[3];
		g[0] = a;
		g[1] = b;
		g[2] = c;

		IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(g, localElement);

		double[] nodalDisplacementOnDouble = localElement.getStateVariables();
		IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
		for (int i = 0; i < nodalDisplacement.getNumRow(); i++) {
			nodalDisplacement.setElement(i, 0, nodalDisplacementOnDouble[2 * i]);
			nodalDisplacement.setElement(i, 1, nodalDisplacementOnDouble[2 * i + 1]);
		}

		IMatrix derivedShapeFunctionZ = derivedShapeFunction.getRow2(2);

		IMatrix zDevMultMatrix = derivedShapeFunctionZ.mul2(nodalDisplacement);

		for (int i = 0; i < zDevMultMatrix.getNumCol(); i++) {
			zDerivedMult.set(i, zDevMultMatrix.getElement(0, i));
		}

		return zDerivedMult;
	}

	/**
	 * @param coordinates coordinates.
	 * @return list.
	 */
	public ArrayList<Double> geometricProperties(IVector coordinates) {

		double r;
		double theta;

		double a = coordinates.getElement(0);
		double b = coordinates.getElement(1);
	//	double c = coordinates.getElement(2);

		double lx, ly;

		double x0 = 0;
		double y0 = 0;
	//	double z0 = 0;

		lx = a - x0;
		ly = b - y0;
		//lz = c - z0;

		// if (Math.abs(Math.abs(lx) - Math.abs(ly)) < 1E-10) {
		// if (ly >= 0) {
		// lx = Math.abs(lx);
		// } else {
		// lx = -Math.abs(lx);
		// }
		// //ly = lx;
		// }

		double temp = Math.pow(lx, 2) + Math.pow(ly, 2);
		r = Math.sqrt(temp);

		if (r == 0) {
			theta = 0;
		} else {
			lx = lx / r;
			ly = ly / r;
	//		lz = lz / r;

			theta = Math.acos(lx);

			if (lx > 0) {
				if (ly * lx < 0) {
					theta = 2 * Math.PI - theta; // quarto quadrante
				}
			} else if (lx < 0) {
				if (ly * lx > 0) {
					theta = 2 * Math.PI - theta; // terceiro quadrante
				}
			} else if (lx == 0) {
				if (ly < 0) {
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

	/**
	 * @return q.
	 */
	public double getQ() {
		return q;
	}

	/**
	 * @param q q.
	 */
	public void setQ(double q) {
		this.q = q;
	}

	/**
	 * @return theta0
	 */
	public double getTheta0() {
		return theta0;
	}

	/**
	 * @param theta0 theta0
	 */
	public void setTheta0(double theta0) {
		this.theta0 = theta0;
	}

	/**
	 * @return initialPoint
	 */
	public ArrayList<Double> getInitialPoint() {
		return initialPoint;
	}
	
	/**
	 * @param initialPoint points.
	 */
	public void setInitialPoint(ArrayList<Double> initialPoint) {
		this.initialPoint = initialPoint;
	}

	/**
	 * @return lambda.
	 */
	public double getLambda() {
		return lambda;
	}

	/**
	 * @param lambda to set.
	 */
	public void setLambda(double lambda) {
		this.lambda = lambda;
	}
	
	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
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
	public void setEnrichmentParameters(ArrayList<Integer> parX, ArrayList<Integer> parY, ArrayList<Integer> parZ) {
		// TODO Auto-generated method stub

	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode) {
		return null;
	}

	@Override
	public ArrayList<Double> getXDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, Element localElement) {

		ArrayList<Double> xDerivedMult = new ArrayList<Double>();

		return xDerivedMult;
	}
	
	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector naturalCoordsInGlobalCoords, ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		
		double dPHIdz = 0;
		ArrayList<Double> zDerivedMult1 = new ArrayList<Double>();
		zDerivedMult1.add(dPHIdz);
		ArrayList<Double> zDerivedMult2 = new ArrayList<Double>();
		zDerivedMult2.add(dPHIdz);
		ArrayList<Double> zDerivedMult3 = new ArrayList<Double>();
		zDerivedMult3.add(dPHIdz);

		ArrayList<ArrayList<Double>> zDerivedMult = new ArrayList<ArrayList<Double>>();
		
		zDerivedMult.add(zDerivedMult1);
		zDerivedMult.add(zDerivedMult2);
		zDerivedMult.add(zDerivedMult3);

		return zDerivedMult;
	
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {

		double x0 = initialPoint.get(0);
		double y0 = initialPoint.get(1);

		double a = coordsOfxq.getElement(0);
		double b = coordsOfxq.getElement(1);

		double k = 0;
		double g = 0;
		ArrayList<Degeneration> dg = new ArrayList<Degeneration>();
		AnalysisModel an = null;

		if (parametricElement != null) {
			//ArrayList<Degeneration>  dg = parametricElement.getDegenerations();
			dg = parametricElement.getDegenerations();
			an = parametricElement.getAnalysisModel();

		} else if (element != null) {
			dg = element.getDegenerations();
			an = element.getGlobalAnalysisModel();
		}
		g = dg.get(0).getMaterial().getShearModulus();

		if (parametricElement instanceof HpBarCell) {
			if (an instanceof HpCloudPlaneStress) {
				k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
			} else if (an instanceof HpCloudPlaneStrain) {
				k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
			}
		} else {

			if (an instanceof HpCloudPlaneStress) {
				k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
			} else if (an instanceof HpCloudPlaneStrain) {
				k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
			}
		}

		//double sent = Math.sin(this.theta0);
		//double cost = Math.cos(this.theta0);
		double sent = Math.sin(Math.PI);
		double cost = Math.cos(Math.PI);

		double r = this.geometricProperties(coordsOfxq).get(0);
		double theta = this.geometricProperties(coordsOfxq).get(1);

		theta = theta - this.theta0;
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < ((-1) * Math.PI)) {
			theta = theta + 2 * Math.PI;
		}

		IVector nodalPointCoordsInGlobalCoords = new IVector(2);
		nodalPointCoordsInGlobalCoords.setElement(0, mfreeNode.getX());
		nodalPointCoordsInGlobalCoords.setElement(1, mfreeNode.getY());

		double ri = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
		double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

		//thetaI = thetaI - this.theta0;
		thetaI = thetaI - Math.PI;
		if (thetaI > Math.PI) {
			thetaI = thetaI - 2 * Math.PI;
		} else if (thetaI < -Math.PI) {
			thetaI = thetaI + 2 * Math.PI;
		}

		double phiIEps = (Math.pow(ri, lambda)) / (2 * g) * ((k - q * (lambda + 1)) * Math.cos(lambda * thetaI) - lambda * Math.cos((lambda - 2) * thetaI));
		double phiIEta = (Math.pow(ri, lambda)) / (2 * g) * ((k + q * (lambda + 1)) * Math.sin(lambda * thetaI) + lambda * Math.sin((lambda - 2) * thetaI));

		double dr = ((a - x0) * cost + (b - y0) * sent) / r; // derivadas com
		// rela��o a
		// epsilon
		double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

		double dPHIepsDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) - 
				lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * 
						(-lambda * Math.sin(lambda * theta)) + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		
		double dPHIetaDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) + 
				lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * 
						(lambda * Math.cos(lambda * theta)) + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

		dr = (-(a - x0) * sent + (b - y0) * cost) / r; // derivadas com
		// rela��o a eta
		dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

		double dPHIepsDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) - 
				lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * 
						(-lambda * Math.sin(lambda * theta)) + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		
		double dPHIetaDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) + 
				lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * 
						(lambda * Math.cos(lambda * theta)) + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

		double phiI = 0;
		double dPHIdx = 0;

		// em X
		ArrayList<Double> xDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
		dPHIdx = dPHIepsDeps * Math.pow(cost, 2) + dPHIetaDeta * Math.pow(sent, 2) - (dPHIepsDeta + dPHIetaDeps) * sent * cost;
		phiI = phiIEps * cost - phiIEta * sent;
		if (phiI != 0) {
			dPHIdx = dPHIdx / phiI; // ! Normalizando e zerando no ponto
			// x_i,y_i
		}
		xDerivedMult1.add(dPHIdx);

		//teste
		////////////////////////
		//xDerivedMult2.add(dPHIdx);
		////////////////////////
		//fim teste


		// em Y
		//ArrayList<Double> xDerivedMult2 = new ArrayList<Double>();
		dPHIdx = (dPHIepsDeps - dPHIetaDeta) * (sent * cost) - dPHIepsDeta * Math.pow(sent, 2) + dPHIetaDeps * Math.pow(cost, 2);
		phiI = phiIEps * sent + phiIEta * cost;
		if (phiI != 0) {
			dPHIdx = dPHIdx / phiI; // ! Normalizando e zerando no ponto
			// x_i,y_i
		}
		//teste
		////////////////////////
		//xDerivedMult1.add(dPHIdx);
		////////////////////////
		//fim teste
		xDerivedMult2.add(dPHIdx);

		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> xDerivedMult = new ArrayList<ArrayList<Double>>();

		xDerivedMult.add(xDerivedMult1);
		xDerivedMult.add(xDerivedMult2);

		return xDerivedMult;
	}
	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
		double x0 = initialPoint.get(0);
		double y0 = initialPoint.get(1);

		double a = coordsOfxq.getElement(0);
		double b = coordsOfxq.getElement(1);

		double k = 0;
		double g = 0;
		ArrayList<Degeneration> dg = new ArrayList<Degeneration>();
		AnalysisModel an = null;

		if (parametricElement != null) {
			//ArrayList<Degeneration>  dg = parametricElement.getDegenerations();
			dg = parametricElement.getDegenerations();
			an = parametricElement.getAnalysisModel();

		} else if (element != null) {
			dg = element.getDegenerations();
			an = element.getGlobalAnalysisModel();
		}
		g = dg.get(0).getMaterial().getShearModulus();

		if (parametricElement instanceof HpBarCell) {
			if (an instanceof HpCloudPlaneStress) {
				k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
			} else if (an instanceof HpCloudPlaneStrain) {
				k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
			}
		} else {

			if (an instanceof HpCloudPlaneStress) {
				k = (3 - dg.get(0).getMaterial().getMaterialValues("POISSON")) / (1 + dg.get(0).getMaterial().getMaterialValues("POISSON"));
			} else if (an instanceof HpCloudPlaneStrain) {
				k = 3 - 4 * dg.get(0).getMaterial().getMaterialValues("POISSON");
			}
		}

		//double sent = Math.sin(this.theta0);
		//double cost = Math.cos(this.theta0);
		double sent = Math.sin(Math.PI);
		double cost = Math.cos(Math.PI);

		double r = this.geometricProperties(coordsOfxq).get(0);
		double theta = this.geometricProperties(coordsOfxq).get(1);

		//theta = theta - this.theta0;
		theta = theta - Math.PI;
		if (theta > Math.PI) {
			theta = theta - 2 * Math.PI;
		} else if (theta < ((-1) * Math.PI)) {
			theta = theta + 2 * Math.PI;
		}

		IVector nodalPointCoordsInGlobalCoords = new IVector(2);
		nodalPointCoordsInGlobalCoords.setElement(0, mfreeNode.getX());
		nodalPointCoordsInGlobalCoords.setElement(1, mfreeNode.getY());

		double ri = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(0);
		double thetaI = this.geometricProperties(nodalPointCoordsInGlobalCoords).get(1);

		thetaI = thetaI - this.theta0;
		if (thetaI > Math.PI) {
			thetaI = thetaI - 2 * Math.PI;
		} else if (thetaI < -Math.PI) {
			thetaI = thetaI + 2 * Math.PI;
		}

		double phiIEps = (Math.pow(ri, lambda)) / (2 * g) * ((k - q * (lambda + 1)) * Math.cos(lambda * thetaI) - lambda * Math.cos((lambda - 2) * thetaI));
		double phiIEta = (Math.pow(ri, lambda)) / (2 * g) * ((k + q * (lambda + 1)) * Math.sin(lambda * thetaI) + lambda * Math.sin((lambda - 2) * thetaI));

		double dr = ((a - x0) * cost + (b - y0) * sent) / r; // derivadas com
		// rela��o a
		// epsilon
		double dtheta = -(-(a - x0) * sent + (b - y0) * cost) / Math.pow(r, 2);

		double dPHIepsDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) - 
				lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * 
						(-lambda * Math.sin(lambda * theta)) + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		
		double dPHIetaDeps = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) + 
				lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * 
						(lambda * Math.cos(lambda * theta)) + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

		dr = (-(a - x0) * sent + (b - y0) * cost) / r; // derivadas com
		// rela��o a eta
		dtheta = ((a - x0) * cost + (b - y0) * sent) / Math.pow(r, 2);

		double dPHIepsDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k - q * (lambda + 1)) * Math.cos(lambda * theta) - 
				lambda * Math.cos((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k - q * (lambda + 1)) * 
						(-lambda * Math.sin(lambda * theta)) + lambda * (lambda - 2) * Math.sin((lambda - 2) * theta)) * dtheta;
		
		double dPHIetaDeta = 1 / (2 * g) * lambda * Math.pow(r, (lambda - 1)) * dr * ((k + q * (lambda + 1)) * Math.sin(lambda * theta) + 
				lambda * Math.sin((lambda - 2) * theta)) + Math.pow(r, lambda) / (2 * g) * ((k + q * (lambda + 1)) * 
						(lambda * Math.cos(lambda * theta)) + lambda * (lambda - 2) * Math.cos((lambda - 2) * theta)) * dtheta;

		double phiI = 0;
		double dPHIdy = 0;

		// em X
		ArrayList<Double> yDerivedMult1 = new ArrayList<Double>();
		ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
		dPHIdy = (dPHIepsDeps - dPHIetaDeta) * (sent * cost) - dPHIetaDeps * Math.pow(sent, 2) + dPHIepsDeta * Math.pow(cost, 2);
		phiI = phiIEps * cost - phiIEta * sent;
		if (phiI != 0) {
			dPHIdy = dPHIdy / phiI; // ! Normalizando e zerando no ponto
			// x_i,y_i
		}
		yDerivedMult1.add(dPHIdy);
		
		/////////////////////////
		//teste
		//yDerivedMult2.add(dPHIdy);
		//fim teste
		/////////////////////////////////


		// em Y
		//ArrayList<Double> yDerivedMult2 = new ArrayList<Double>();
		dPHIdy = dPHIepsDeps * Math.pow(sent, 2) + dPHIetaDeta * Math.pow(cost, 2) + (dPHIepsDeta + dPHIetaDeps) * sent * cost;
		phiI = phiIEps * sent + phiIEta * cost;
		if (phiI != 0) {
			dPHIdy = dPHIdy / phiI; // ! Normalizando e zerando no ponto
			// x_i,y_i
		}
		yDerivedMult2.add(dPHIdy);

		/////////////////////////
		//teste
		//yDerivedMult1.add(dPHIdy);
		//fim teste
		/////////////////////////////////
		
		
		// all nodal dofs have the same multiplier, then:

		ArrayList<ArrayList<Double>> yDerivedMult = new ArrayList<ArrayList<Double>>();

		yDerivedMult.add(yDerivedMult1);
		yDerivedMult.add(yDerivedMult2);

		return yDerivedMult;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode, Element element, ParametricElement parametricElement) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector coordsOfxq, MfreeNode mfreeNode) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getZDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getOriginalShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setOriginalShape(Shape originalShape) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public ArrayList<ArrayList<Double>> getEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element element) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getXDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<ArrayList<Double>> getYDerivedEnrichmentMultipliers(
			IVector naturalCoordsInGlobalCoords, double[] g,
			ElementNode currentNode, Element localElement) {
		// TODO Auto-generated method stub
		return null;
	}

	public void setDiscontinuity(LEFMcrackGrowthByGfem crackGrowthByGFEM, IPoint3d initialPoint, double Q, double lambda, double theta) {
		for (int i = 0; i < initialPoint.getCoords().length; i++) {
			this.initialPoint.add(i, initialPoint.getCoords()[i]);
		}
		this.setQ(Q);
		this.setLambda(lambda);
		this.setTheta0(theta);
	}

  @Override
  public int getAddedDofs() {
    return 3;
  }

  public ArrayList<ArrayList<Double>> getDirection() {
    return direction;
  }

  public void setDirection(ArrayList<ArrayList<Double>> direction) {
    this.direction = direction;
  }

  @Override
  public ArrayList<Double> getJumpAtEnrichmentFunctionOnCrack(IVector naturalCoordsInGlobalCoords,
      ElementNode currentNode) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isThisACohesiveCrackEnrichment() {
    // TODO Auto-generated method stub
    return false;
  }
  
  
	
}
