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
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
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
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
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
 * A class defining a parametric physically non-linear solid mech problem driver.
 * @author Luciana Camara, Roque Pitangueira, Marcos Fonseca, Flavio Fonseca
 * @since May 2005, last modified 05 May 2014
 */
public class MicromorphicGFemPhysicallyNonLinear extends GFemMicromorphicMediaParametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return MicromorphicGFemPhysicallyNonLinear.class.getSimpleName();
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
//    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
//    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
//    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
//    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
//    EnrichedShape shape = (EnrichedShape) e.getShape();
//    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//    while (gns.hasNext()) {
//      Degeneration degeneration = gns.next();
//      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
//      final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);
//
//      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
//      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
//      IMatrix matrixC = degeneration.mountCt();
//      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
//      k1.mulTransposeLeft(matrixB, matrixC);
//      stiffnessMatrix.mul(k1, matrixB);
//      double weight = degeneration.getRepresentation().getWeight();
//      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
//      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
//      double coeff = e.getElmCoefficient() * integrationFactor;
//      stiffnessMatrix.setScale(weight * jac * coeff);
//      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
//      stiffnessMatrix.mul(matrixT);
//      matrixT.transpose();
//      matrixT.mul(stiffnessMatrix);
//      finalStiffnessMatrix.add(matrixT);
//    }
    
    Degeneration degeneration;
    double[] naturalCoords;
    IVector shapeFunction;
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
        
    int nMacroDof = analysisModel.getNumberOfMacroDof(e.getIncidence().size());
    int nMicroDof = analysisModel.getNumberOfMicroDof(e.getIncidence().size());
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
    
    EnrichedShape shape = (EnrichedShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      degeneration = gns.next();
      naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      
      matrixNtbar = analysisModel.getTransposedMicromotionStateVariablesOperator(shapeFunction);
      matrixNsbar = analysisModel.getSymmetricMicromotionStateVariablesOperator(shapeFunction);
      matrixBu = analysisModel.getMacromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixBphi = analysisModel.getMicromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
      
      matrixNtbarT = matrixNtbar.transpose3();
      matrixNsbarT = matrixNsbar.transpose3();
      matrixBuT = matrixBu.transpose3();
      matrixBphiT = matrixBphi.transpose3();
      
      constitutiveModule = degeneration.mountCt();
      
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
              
      intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      weight = degeneration.getRepresentation().getWeight();
      jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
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
    for (int i = 0; i < e.getIncidence().size(); i++) {
      for (int j = 0; j < nMacroDofByNode; j++) {
        reorganizer[k] = i * nDofByNode + j;
        k++;
      }
    }
    for (int i = 0; i < e.getIncidence().size(); i++) {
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
    

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      IPoint3d pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
//      if (((GFemElement) e).getDiscontinuityType().equals("DiscontinuityByGFEM")) {
//        pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
//        pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
//      } else if (((GFemElement) e).getDiscontinuityType().equals("crackgrowthByGFEM")) {
//        pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + CrackGrowthByGfem.ELM_FIRST_POINT);
//        pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + CrackGrowthByGfem.ELM_SECOND_POINT);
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
        degeneration = gns.next();
        naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector crackOpening = ((GFemElement) e).getCrackOpening(naturalCoords, keys.get(i), ((GFemElement) e).getDiscontinuityType());
        Representation representation = degeneration.getRepresentation();
        IMatrix tLocal = ((CohesiveCrackConstModel) representation.getCm()).mountC(crackOpening, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        IMatrix tGlobal = lt.mul2(tLocal).mul2(l);

        IMatrix localDerivates = ((EnrichedShape) e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        shapeFunction = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix);

        IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);

        PointValues dofLabels;
        int column = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          int m = 0;
          for (int p = 0; p < dofLabels.getSize(); p++) {
            if (dofLabels.getStringPointValue(p).contains("-" + keys.get(i) + "-")) {
              nCrack.setColumn(column, n.getColumn(dominion * j + m));
              m++;
            }
            column++;
          }
        }

        IMatrix stiffnessMatrixDiscontinuity = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, tGlobal.getNumCol());
        k1.mulTransposeLeft(nCrack, tGlobal);
        stiffnessMatrixDiscontinuity.mul(k1, nCrack);
        weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        stiffnessMatrixDiscontinuity.setScale(weight * integrationFactor);
        finalStiffnessMatrix.add(stiffnessMatrixDiscontinuity);
      }
    }

    return (finalStiffnessMatrix);
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
//    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
//    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
//    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
//    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
//    EnrichedShape shape = (EnrichedShape) e.getShape();
//    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//    while (gns.hasNext()) {
//      Degeneration degeneration = gns.next();
//      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
//      final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);
//      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
//      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
//      IMatrix matrixC = degeneration.mountCs();
//      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
//      k1.mulTransposeLeft(matrixB, matrixC);
//      stiffnessMatrix.mul(k1, matrixB);
//      double weight = degeneration.getRepresentation().getWeight();
//      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
//      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
//      double coeff = e.getElmCoefficient();
//      stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
//      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
//      stiffnessMatrix.mul(matrixT);
//      matrixT.transpose();
//      matrixT.mul(stiffnessMatrix);
//      finalStiffnessMatrix.add(matrixT);
//    }
    
    Degeneration degeneration;
    double[] naturalCoords;
    IVector shapeFunction;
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
        
    int nMacroDof = analysisModel.getNumberOfMacroDof(e.getIncidence().size());
    int nMicroDof = analysisModel.getNumberOfMicroDof(e.getIncidence().size());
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
    
    EnrichedShape shape = (EnrichedShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      degeneration = gns.next();
      naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      
      matrixNtbar = analysisModel.getTransposedMicromotionStateVariablesOperator(shapeFunction);
      matrixNsbar = analysisModel.getSymmetricMicromotionStateVariablesOperator(shapeFunction);
      matrixBu = analysisModel.getMacromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixBphi = analysisModel.getMicromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
      
      matrixNtbarT = matrixNtbar.transpose3();
      matrixNsbarT = matrixNsbar.transpose3();
      matrixBuT = matrixBu.transpose3();
      matrixBphiT = matrixBphi.transpose3();
      
      constitutiveModule = degeneration.mountCs();
      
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
              
      intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      weight = degeneration.getRepresentation().getWeight();
      jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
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
    for (int i = 0; i < e.getIncidence().size(); i++) {
      for (int j = 0; j < nMacroDofByNode; j++) {
        reorganizer[k] = i * nDofByNode + j;
        k++;
      }
    }
    for (int i = 0; i < e.getIncidence().size(); i++) {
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
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame || am instanceof ReissnerMindlinPlate
        || am instanceof KirchhoffPlate || am instanceof Solid) {
      return true;
    }
    return false;
  }

}