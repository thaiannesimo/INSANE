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
package br.ufmg.dees.insane.model.gfemmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class defining a parametric physically non-linear solid mech problem driver.
 * 
 * @author Luciana Camara, Roque Pitangueira, Marcos Fonseca, Flavio Fonseca, Mohammad Malekan
 * @since May 2005, last modified March 2017
 */
public class GFemPhysicallyNonLinear extends GFemParametric {

	private static final long serialVersionUID = 1L;
	
	@Override
	public String getLabel() {
		return "GFemPhysicallyNonLinear";
	}

	/** Modified for non-linear global-local analysis */
	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
	  ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		while (le.hasNext()) {
		  Element aux = le.next();
		  ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
      EnrichedShape shape = (EnrichedShape) aux.getShape();
      IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
  		while (gns.hasNext()) {
  			Degeneration degeneration = gns.next();
  			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
  			IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux); 
  			IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);		
  			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, aux);
  
  			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
  			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
  			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
  			IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
  			IMatrix matrixC = degeneration.mountCt();
  			IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
  			k1.mulTransposeLeft(matrixB, matrixC);
  			stiffnessMatrix.mul(k1, matrixB);
  			double weight = degeneration.getRepresentation().getWeight();
  			double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
  			double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
  			double coeff = aux.getElmCoefficient() * integrationFactor;
  			stiffnessMatrix.setScale(weight * jac * coeff);
  			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
  			stiffnessMatrix.mul(matrixT);
  			matrixT.transpose();
  			matrixT.mul(stiffnessMatrix);
  			finalStiffnessMatrix.add(matrixT);
  		}
		
  		ArrayList<String> keys = new ArrayList<String>();
  		keys.addAll(((GFemElement) aux).getCracksIntegrationPoints().keySet());
  		for (int i = 0; i < keys.size(); i++) {
  			IPoint3d pIni = null;
  			IPoint3d pFin = null;
  			if (((GFemElement) aux).getDiscontinuityType().equals(DiscontinuityByGfem.class.getSimpleName())) {
  				pIni = (IPoint3d) aux.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
  				pFin = (IPoint3d) aux.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
  			} else if (((GFemElement) aux).getDiscontinuityType().equals(LEFMcrackGrowthByGfem.class.getSimpleName())) {
  				pIni = (IPoint3d) aux.getElementValues(keys.get(i) + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
  				pFin = (IPoint3d) aux.getElementValues(keys.get(i) + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
  			}
  			IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
  			double scale = 1.0 / crackOrientation.norm();
  			crackOrientation.scale(scale);
  
  			// The transformation matrix of the global system (XYZ) to the crack local system (normal x tangential).
  			int dominion = aux.getAnalysisModel().getDominion();
  			IMatrix l = new IMatrix(dominion, dominion);
  			if (dominion == 2) {
  				double cos = crackOrientation.getElement(1);
  				double sin = -crackOrientation.getElement(0);
  				l.setElement(0, 0, cos);
  				l.setElement(0, 1, sin);
  				l.setElement(1, 0, -sin);
  				l.setElement(1, 1, cos);
  			} else {
  				throw new UnsupportedOperationException("Operation not supported");
  			}
  			
  			IMatrix lt = l.transpose3();
  			
  			gns = ((GFemElement) aux).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
  			while (gns.hasNext()) {
  				Degeneration degeneration = gns.next();
  				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
  				IVector crackOpening = ((GFemElement) aux).getCrackOpening(naturalCoords, keys.get(i), ((GFemElement) aux).getDiscontinuityType());
  				Representation representation = degeneration.getRepresentation();
  				IMatrix tLocal = ((CohesiveCrackConstModel) representation.getCm()).mountC(crackOpening, aux.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
  				IMatrix tGlobal = lt.mul2(tLocal).mul2(l);
  				
  				IMatrix localDerivates = ((EnrichedShape) aux.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
  				IVector origShape = ((EnrichedShape) aux.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
  				IMatrix shapeFunction = ((EnrichedShape) aux.getShape()).getShapeFunction(naturalCoords, aux);
  				IMatrix n = aux.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix);
  				
  				IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);
  				
  				PointValues dofLabels;
  				int column = 0;
  				for (int j = 0; j < aux.getIncidence().size(); j++) {
  					dofLabels = aux.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
  					int m = 0;
  					for (int k = 0; k < dofLabels.getSize(); k++) {
  						if (((GFemElement) aux).getDiscontinuityType().equals(DiscontinuityByGfem.class.getSimpleName())) {
  							if (dofLabels.getStringPointValue(k).contains("-" + keys.get(i) + "-")) {							
  								nCrack.setColumn(column, n.getColumn(dominion * j + m));
  								m++;
  							}
  						} else if (((GFemElement) aux).getDiscontinuityType().equals(LEFMcrackGrowthByGfem.class.getSimpleName())) {
  							if (dofLabels.getStringPointValue(k).contains(keys.get(i) + "-")) {							
  								nCrack.setColumn(column, n.getColumn(dominion * j + m));
  								m++;
  							}
  						}
  						column++;
  					}	
  				}				
  				
  				IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
  				IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, tGlobal.getNumCol());
  				k1.mulTransposeLeft(nCrack, tGlobal);
  				stiffnessMatrix.mul(k1, nCrack);
  				double weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
  				double integrationFactor = analysisModel.getIntegrationFactor(origShape, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
  				stiffnessMatrix.setScale(weight * integrationFactor);
  				finalStiffnessMatrix.add(stiffnessMatrix);
  			}	
  		}
		} //end of while loop on local elements

		return (finalStiffnessMatrix);
	}

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    EnrichedShape shape = (EnrichedShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
      IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction,
          shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      if(e.isRedefined()) {
        jac = 1.0;
      }
      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }
    
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      IPoint3d pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
//      if (((GFemElement) e).getDiscontinuityType().equals("DiscontinuityByGFEM")) {
//        pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGFEM.ELM_FIRST_POINT);
//        pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGFEM.ELM_SECOND_POINT);
//      } else if (((GFemElement) e).getDiscontinuityType().equals("crackGrowthByGFEM")) {
//        pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + crackGrowthByGFEM.ELM_FIRST_POINT);
//        pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + crackGrowthByGFEM.ELM_SECOND_POINT);
//      }
      IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
      double scale = 1.0 / crackOrientation.norm();
      crackOrientation.scale(scale);

      // The transformation matrix of the global system (XYZ) to the crack local system (normal x tangential).
      int dominion = e.getAnalysisModel().getDominion();
      IMatrix l = new IMatrix(dominion, dominion);
      if (dominion == 2) {
        double cos = crackOrientation.getElement(1);
        double sin = -crackOrientation.getElement(0);
        l.setElement(0, 0, cos);
        l.setElement(0, 1, sin);
        l.setElement(1, 0, -sin);
        l.setElement(1, 1, cos);
      } else {
        throw new UnsupportedOperationException("Operation not supported");
      }
      
      IMatrix lt = l.transpose3();
      
      gns = ((GFemElement) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector crackOpening = ((GFemElement) e).getCrackOpening(naturalCoords, keys.get(i));
        Representation representation = degeneration.getRepresentation();
        IMatrix tLocal = ((CohesiveCrackConstModel) representation.getCm()).mountC(crackOpening, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        IMatrix tGlobal = lt.mul2(tLocal).mul2(l);
        
        IMatrix localDerivates = ((EnrichedShape) e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector shapeFunction = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix);
        
        IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);
        
        PointValues dofLabels;
        int column = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          int m = 0;
          for (int k = 0; k < dofLabels.getSize(); k++) { 
            if (dofLabels.getStringPointValue(k).contains("-" + keys.get(i) + "-")) {             
              nCrack.setColumn(column, n.getColumn(dominion * j + m));
              m++;
            }
            column++;
          } 
        }       
        
        IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, tGlobal.getNumCol());
        k1.mulTransposeLeft(nCrack, tGlobal);
        stiffnessMatrix.mul(k1, nCrack);
        double weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        stiffnessMatrix.setScale(weight * integrationFactor);
        finalStiffnessMatrix.add(stiffnessMatrix);
      } 
    }

    return (finalStiffnessMatrix);
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof TimoshenkoSpaceFrame
        || am instanceof EulerSpaceFrame || am instanceof ReissnerMindlinPlate || am instanceof KirchhoffPlate
        || am instanceof Solid) {
      return true;
    }
    return false;
  }
}