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

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlane;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class defining a Gfem Micromorphic Parametric solid mech problem driver.
 * @author Pamela Reges, Roque Pitangueira, Leandro Lopes
 * @since January 2025
 */
public class GFemMicromorphicMediaParametric extends GFemParametric {

  private static final long serialVersionUID = 1L;
  
//  public double pLoad; // retirado desse ponto pois foi implementado em GFemParametric
//  
//  public void setPressureLoadValue(double pLoad){
//    this.pLoad = pLoad;
//  }
//  
//  public double getPressureLoadValue() {
//    return pLoad;
//  }
  
  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }
  
  @Override
  public IMatrix getC(Element e) throws Exception { // Considering the same discretization for macro and micromotion  
    Degeneration degeneration;
    double[] naturalCoords;
    IMatrix shapeFunction;
    IMatrix derivedShapeFunction;
    
    IMatrix matrixNtbar;
    IMatrix matrixNsbar;
    IMatrix matrixBu;
    IMatrix matrixBphi;
    
    IMatrix matrixNtbarT;
    IMatrix matrixNsbarT;
    IMatrix matrixBuT;
    IMatrix matrixBphiT;
    
    IMatrix constitutiveModule;
    
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    
    MicromorphicMedia analysisModel = (MicromorphicMedia) e.getAnalysisModel();    
        
    int nMacroDof = ((MicromorphicMediaPlane) analysisModel).getNumberOfMacroDof(e.getIncidence().size(),numberOfDegreesOfFreedom); 
    int nMicroDof = ((MicromorphicMediaPlane) analysisModel).getNumberOfMicroDof(e.getIncidence().size(),numberOfDegreesOfFreedom);
    IMatrix kuu = new IMatrix(nMacroDof, nMacroDof);
    IMatrix kuphi = new IMatrix(nMacroDof, nMicroDof);
    IMatrix kphiu = new IMatrix(nMicroDof, nMacroDof);
    IMatrix kphiphi = new IMatrix(nMicroDof, nMicroDof);
  
    int nt = analysisModel.getNumberOfStressComponents();
    int ns = analysisModel.getNumberOfMicrostressAverageComponents();
    int nm = analysisModel.getNumberOfStressMomentComponents(); 
    int nEpsilon = analysisModel.getNumberOfRelativeDeformationComponents();
    int ne = analysisModel.getNumberOfMicrodeformationComponents();
    int nGamma = analysisModel.getNumberOfMicrodeformationGradientComponents();
    IMatrix matrixA = new IMatrix(nt, nEpsilon);
    IMatrix matrixE = new IMatrix(nt, ne);
    IMatrix matrixEt = new IMatrix(ns, nEpsilon);
    IMatrix matrixB = new IMatrix(ns, ne);
    IMatrix matrixC = new IMatrix(nm, nGamma);
    
    double intFactor;      
    double weight;
    double jac;
    double coeff;
    
    int nNodes = 0;
    
    EnrichedShape shape = (EnrichedShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      degeneration = gns.next();
      naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      shapeFunction = shape.getShapeFunction(naturalCoords, e);
      nNodes = shapeFunction.getNumCol();
      final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);
      
      matrixNtbar = analysisModel.getTransposedMicromotionStateVariablesOperator(shapeFunction.getRowInVectorForm(0));
      matrixNsbar = analysisModel.getSymmetricMicromotionStateVariablesOperator(shapeFunction.getRowInVectorForm(0));
      matrixBu = analysisModel.getMacromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixBphi = analysisModel.getMicromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
      
      matrixNtbarT = matrixNtbar.transpose3();
      matrixNsbarT = matrixNsbar.transpose3();
      matrixBuT = matrixBu.transpose3();
      matrixBphiT = matrixBphi.transpose3();
      
      constitutiveModule = degeneration.mountC();
      
      constitutiveModule.copySubMatrix(0, 0, nt, nEpsilon, 0, 0, matrixA);
      constitutiveModule.copySubMatrix(0, nEpsilon, nt, ne, 0, 0, matrixE);
      constitutiveModule.copySubMatrix(nt, 0, ns, nEpsilon, 0, 0, matrixEt);
      constitutiveModule.copySubMatrix(nt, nEpsilon, ns, ne, 0, 0, matrixB);
      constitutiveModule.copySubMatrix((nt + ns), (nEpsilon + ne), nm, nGamma, 0, 0, matrixC);
      
      kuu.mul(matrixBuT.mul2(matrixA), matrixBu);
      
      kuphi.mul(matrixBuT.mul2(matrixE), matrixNsbar);
      kuphi.sub(matrixBuT.mul2(matrixA).mul2(matrixNtbar));
      
      kphiu.mul(matrixNsbarT.mul2(matrixEt), matrixBu);
      kphiu.sub(matrixNtbarT.mul2(matrixA).mul2(matrixBu));
      
      kphiphi.mul(matrixNtbarT.mul2(matrixA), matrixNtbar);
      kphiphi.sub(matrixNtbarT.mul2(matrixE).mul2(matrixNsbar));
      kphiphi.sub(matrixNsbarT.mul2(matrixEt).mul2(matrixNtbar));
      kphiphi.add(matrixNsbarT.mul2(matrixB).mul2(matrixNsbar));
      kphiphi.add(matrixBphiT.mul2(matrixC).mul2(matrixBphi));
              
      intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      weight = degeneration.getRepresentation().getWeight();
      
      jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      coeff = e.getElmCoefficient();
              
      kuu.setScale(weight * jac * intFactor * coeff);
      kuphi.setScale(weight * jac * intFactor * coeff);
      kphiu.setScale(weight * jac * intFactor * coeff);
      kphiphi.setScale(weight * jac * intFactor * coeff);
      
      stiffnessMatrix.add(kuu, 0, 0);
      stiffnessMatrix.add(kuphi, 0, nMacroDof);
      stiffnessMatrix.add(kphiu, nMacroDof, 0);
      stiffnessMatrix.add(kphiphi, nMacroDof, nMacroDof);               
    }
    
    int[] reorganizer = new int[numberOfDegreesOfFreedom];
    
    int nDofByNode = analysisModel.getNumberOfDof(1);
    int nMacroDofByNode = analysisModel.getNumberOfMacroDof(1);
    int nMicroDofByNode = analysisModel.getNumberOfMicroDof(1);
    
    int k = 0;
    for (int i = 0; i < nNodes; i++) {
      for (int j = 0; j < nMacroDofByNode; j++) {
        reorganizer[k] = i * nDofByNode + j;
        k++;
      }
    }
    for (int i = 0; i < nNodes; i++) {
      for (int j = 0; j < nMicroDofByNode; j++) {
        reorganizer[k] = nMacroDofByNode + i * nDofByNode + j;
        k++;
      }
    }
    
    for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
      for (int j = 0; j < numberOfDegreesOfFreedom; j++) {
        finalStiffnessMatrix.setElement(reorganizer[i], reorganizer[j], stiffnessMatrix.getElement(i, j));          
      }
    }
    
    return (finalStiffnessMatrix);
    
  }
  
  @Override
  public IVector getF(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

      IMatrix shapeFunction = ((EnrichedShape) shape).getShapeFunction(naturalCoords, e);
      final IMatrix originalDerivedShapeFunction = ((EnrichedShape) shape).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix derivedShapeFunction = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, e);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IVector f = new IVector(numberOfDegreesOfFreedom);
      final double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.transpose();
      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixT.transpose();
      internalForce.add(matrixT.mul(f));
    }
    
  //TO-DO: add cohesion

    return internalForce;
  }
  
  /**
   * This method calculates the nodal pressure load for each element 
   * of the mesh in which a crack is inserted 
   */
  public IVector getElementPressureLoad(Element e) throws Exception {
    
    boolean aux2 = false; 
    
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector pressureLoad = new IVector(numberOfDegreesOfFreedom);
    pressureLoad.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      IPoint3d pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      
      IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
      double scale = 1.0 / crackOrientation.norm();
      crackOrientation.scale(scale);
      
      int dominion = e.getAnalysisModel().getDominion();
      
      IVector normal = null;
      // Gets the perpendicular direction to the normal vector (PLANE) for micromorphic continuum
      if (dominion == 2) {
        normal = new IVector(6);
        normal.setElement(0, crackOrientation.getElement(1));
        normal.setElement(1, crackOrientation.getElement(0)*-1);
      }
     
      // The transformation matrix of the global system (XYZ) to the crack local
      // system (normal x tangential).
      
      IMatrix l = new IMatrix(dominion, dominion);
      if (dominion == 2) {
        double cos = crackOrientation.getElement(1);
        double sin = -crackOrientation.getElement(0);
        l.setElement(0, 0, cos);
        l.setElement(0, 1, sin);
        l.setElement(1, 0, -sin);
        l.setElement(1, 1, cos);
      } else {
        throw new UnsupportedOperationException("Operation not supported for dominion 3 (micromorphic)");
      }
      
      IMatrix lt = l.transpose3();
      
      // to calculate the crack opening in the crack extremity nodes
      double[][] naturalCoordsNodes = {{0,-1,0,0},{0,1,0,0}};
      IVector crackOpening = ((GFemElement) e).getCrackOpening(naturalCoordsNodes[0], keys.get(i), ((GFemElement) e).getDiscontinuityType());
      System.out.println("Crack opening " + crackOpening);
      crackOpening = ((GFemElement) e).getCrackOpening(naturalCoordsNodes[1], keys.get(i), ((GFemElement) e).getDiscontinuityType());
      System.out.println("Crack opening " + crackOpening);
      
      
      gns = ((GFemElement) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        
        aux2 = true;
        
        IMatrix localDerivates = ((EnrichedShape) e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector shapeFunction = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix); //gets the shape functions (no enrichment) in matrix form

        //double tn = crackOpening.getElement(0) * this.getPressureLoadValue(); //normal component of the pressure load
        double tn = this.getPressureLoadValue();

        IVector tLocal = new IVector(2);
        tLocal.setElement(0, tn);

        IVector aux = lt.mul(tLocal);
        IVector tGlobal = new IVector(n.getNumRow());
        tGlobal.setElement(0, aux.getElement(0));
        tGlobal.setElement(1, aux.getElement(1)); //pressure components in the global system (considering the additional degrees of freedom of the micromorphic)

        IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);

        PointValues dofLabels;
        int column = 0;
        int dominionAux = n.getNumRow(); //micromorphic dominion (equals 6 if plane analysis)
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          int m = 0;
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("-" + keys.get(i) + "-D")) {
              nCrack.setColumn(column, n.getColumn(dominionAux * j + m));
              m++;
            }
            column++;
          }
        }

        IVector f = new IVector(numberOfDegreesOfFreedom);
        nCrack.transpose();
        f.mul(nCrack, normal);
        f.scale(this.getPressureLoadValue());
        double weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        f.scale(weight * integrationFactor);
        pressureLoad.add(f);
      }
    }
    if (aux2) {
      System.out.println("Pressure load element " + e.getLabel() + ": " + pressureLoad);

    }
    return pressureLoad;
    
  }

  
}

 