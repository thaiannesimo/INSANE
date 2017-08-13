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
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Vector;

/**
 * A class defining a parametric physically non-linear solid mech problem
 * driver using standard G/XFEM matrix partitioning.
 * 
 * @author Luciana Camara, Roque Pitangueira, Marcos Fonseca, Flavio Fonseca, Kelson Wolff
 * @since May 2005, last modified May 2017
 */
public class GxFemPhysicallyNonLinear extends GFemParametric {
  
  private static final long serialVersionUID = 1L;
  
  @Override
  public String getLabel() {
    return "GxFemPhysicallyNonLinear";
  }
  
  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getC(Element e) throws Exception {
    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    // ArrayList<Element> localElements = ((ArrayList<Element>)
    // e.getElementValues("LOCAL_ELEMENTS"));
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    while (le.hasNext()) {
      Element aux = le.next();
      ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
      // ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
      // incidence = e.getIncidence();
      EnrichedShape shape = (EnrichedShape) aux.getShape();
      IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
      
      // Applies standard XFEM partitioning to derivedShapeFunction matrix
      ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      int nEnrichCols = 0;
      Vector<Boolean> enrClns = new Vector<Boolean>();
      ListIterator<ElementNode> incidence = aux.getIncidence().listIterator();
      while (incidence.hasNext()) {
        Node currentNode = incidence.next().getNode();
        enrClns.add(false);
        ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE");
        if (!enrichmentArray.isEmpty()) {
          ListIterator<EnrichmentType> enrichs = enrichmentArray.listIterator();
          while (enrichs.hasNext()) {
            EnrichmentType enrich = enrichs.next();
            if (enrich instanceof SignEnrichment3D) {
              nEnrichCols = nEnrichCols + 1;
              enrClns.add(true);
            } else if (enrich instanceof BranchEnrichment3D) {
              nEnrichCols = nEnrichCols + 4;
              enrClns.add(true);
              enrClns.add(true);
              enrClns.add(true);
              enrClns.add(true);
            }
          }
        }
      }
      ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
      
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, aux);
        
        // Applies standard XFEM partitioning to derivedShapeFunction matrix
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        //int nNodes = aux.getIncidence().size();
        int nStdCols = derivedShapeFunction.getNumCol() - nEnrichCols;
        IMatrix tempDerivedShapeFunction = new IMatrix(derivedShapeFunction.getNumRow(), derivedShapeFunction.getNumCol());
        /*int s = 0;
        for (int i = 0; i < nStdCols; i++) {
          tempDerivedShapeFunction.setColumn(i, derivedShapeFunction.getColumn(s));
          s = s + 1 + (int) (nEnrichCols / nNodes);
        }
        s = 1;
        for (int i = nEnrichCols; i < derivedShapeFunction.getNumCol(); i++) {
          tempDerivedShapeFunction.setColumn(i, derivedShapeFunction.getColumn(s));
          s = s + 1 + (int) (nEnrichCols / nNodes);
        }*/
        ListIterator<Boolean> enrCls = enrClns.listIterator();
        int stCol = 0;
        int enCol = 0;
        while (enrCls.hasNext()) {
          boolean positionOfColIsEnriched = enrCls.next(); 
          int i = enrCls.previousIndex();
          if (!positionOfColIsEnriched) {
            tempDerivedShapeFunction.setColumn(stCol, derivedShapeFunction.getColumn(i));
            stCol++;
          } else {
            tempDerivedShapeFunction.setColumn((nStdCols + enCol), derivedShapeFunction.getColumn(i));
            enCol++;
          }
        }
        
        
        IMatrix tempDerivedShapeFunction2 = new IMatrix(derivedShapeFunction.getNumRow(), derivedShapeFunction.getNumCol());
        int r = 0;
        int s = 0;
        for (int i = 0; i < 3; i++) {
          s = i;
          for (int j = 0; j < 3; j++) {
            tempDerivedShapeFunction2.setRow(s, tempDerivedShapeFunction.getRowInVectorForm(r));
            s = s + 3;
            r++;
          }
        }
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        
        // initial test code for standard partitioning - it can be deleted in future
        /*int ngl = derivedShapeFunction.getNumCol();
        IMatrix dGAux = new IMatrix(derivedShapeFunction.getNumRow(), derivedShapeFunction.getNumCol());
        int k = (ngl / 2) - 1;
        int m = 0;
        for (int j = 0; j < ngl; j++) {
          for (int r = 0; r < derivedShapeFunction.getNumRow(); r++) {
            if (j == (2 * m) + 1) {
              dGAux.setElement(r, (j + k), derivedShapeFunction.getElement(r, j));
              if (r == derivedShapeFunction.getNumRow() - 1) {
                k--;
                m++;
              }
            } else {
              dGAux.setElement(r, m, derivedShapeFunction.getElement(r, j));
            }
          }
        }*/
        
        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(tempDerivedShapeFunction2, secondDerivedShapeFunction,
            shapeFunction, cartesianNodalCoordsMatrix);
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
        IMatrix matrixC = degeneration.mountC();
        IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
        k1.mulTransposeLeft(matrixB, matrixC);
        stiffnessMatrix.mul(k1, matrixB);
        
        // Applies INSANE GFem partitioning to stiffnessMatrix matrix
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        Vector<Boolean> elementEnrichmentEquations = (Vector<Boolean>) aux.getElementValues("ENRICHMENT_EQUATIONS");
        int nEnrichColumns = aux.getNumberOfEnrichedDof();
        nStdCols = aux.getNumberOfDegreesOfFreedom() - nEnrichColumns;
        IMatrix tempStiffnessMatrix1 = new IMatrix(stiffnessMatrix.getNumRow(), stiffnessMatrix.getNumCol());
        
        ListIterator<Boolean> enrEqs = elementEnrichmentEquations.listIterator();
        int stdCol = 0;
        int enrCol = 0;
        while (enrEqs.hasNext()) {
          boolean positionOfDofIsEnriched = enrEqs.next(); 
          int i = enrEqs.previousIndex();
          if (!positionOfDofIsEnriched) {
            tempStiffnessMatrix1.setColumn(i, stiffnessMatrix.getColumn(stdCol));
            stdCol++;
          } else {
            tempStiffnessMatrix1.setColumn(i, stiffnessMatrix.getColumn(nStdCols + enrCol));
            enrCol++;
          }
        }
        
        int nEnrichRows = aux.getNumberOfEnrichedDof();
        int nStdRows = aux.getNumberOfDegreesOfFreedom() - nEnrichRows;
        IMatrix tempStiffnessMatrix2 = new IMatrix(stiffnessMatrix.getNumRow(), stiffnessMatrix.getNumCol());
        
        enrEqs = elementEnrichmentEquations.listIterator();
        int stdRow = 0;
        int enrRow = 0;
        while (enrEqs.hasNext()) {
          boolean positionOfDofIsEnriched = enrEqs.next(); 
          int i = enrEqs.previousIndex();
          if (!positionOfDofIsEnriched) {
            tempStiffnessMatrix2.setRow(i, tempStiffnessMatrix1.getRowInVectorForm(stdRow));
            stdRow++;
          } else {
            tempStiffnessMatrix2.setRow(i, tempStiffnessMatrix1.getRowInVectorForm(nStdRows + enrRow));
            enrRow++;
          }
        }
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        
        IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
            degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = aux.getElmCoefficient();
        tempStiffnessMatrix2.setScale(weight * jac * integrationFactor * coeff);
        IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        tempStiffnessMatrix2.mul(matrixT);
        matrixT.transpose();
        matrixT.mul(tempStiffnessMatrix2);
        finalStiffnessMatrix.add(matrixT);
      }
    }
    return (finalStiffnessMatrix);
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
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
      IMatrix matrixC = degeneration.mountCt();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      IPoint3d pIni = null;
      IPoint3d pFin = null;
      if (((GFemElement) e).getDiscontinuityType().equals("DiscontinuityByGfem")) {
        pIni = (IPoint3d) ((GFemElement) e).getElm().getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
        pFin = (IPoint3d) ((GFemElement) e).getElm().getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      } else if (((GFemElement) e).getDiscontinuityType().equals("CrackgrowthByGfem")) {
        pIni = (IPoint3d) ((GFemElement) e).getElm().getElementValues(keys.get(i) + "-" + CrackGrowthByGfem.ELM_FIRST_POINT);
        pFin = (IPoint3d) ((GFemElement) e).getElm().getElementValues(keys.get(i) + "-" + CrackGrowthByGfem.ELM_SECOND_POINT);
      }
      IVector crackOrientation = new IVector(
          new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
      double scale = 1.0 / crackOrientation.norm();
      crackOrientation.scale(scale);

      // The transformation matrix of the global system (XYZ) to the crack local
      // system (normal x tangential).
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
        IVector crackOpening = ((GFemElement) e).getCrackOpening(naturalCoords, keys.get(i),
            ((GFemElement) e).getDiscontinuityType());
        Representation representation = degeneration.getRepresentation();
        IMatrix tLocal = ((CohesiveCrackConstModel) representation.getCm()).mountC(crackOpening, e.getAnalysisModel(),
            degeneration.getMaterial(), representation.getConstitutiveVariables());
        IMatrix tGlobal = lt.mul2(tLocal).mul2(l);

        IMatrix localDerivates = ((EnrichedShape) e.getShape()).getOriginalShape()
            .getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector shapeFunction = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction,
            cartesianNodalCoordsMatrix);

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
        double weight = degeneration.getRepresentation().getWeight();
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
            degeneration.getGeometricProperties());
        stiffnessMatrix.setScale(weight * integrationFactor);
        finalStiffnessMatrix.add(stiffnessMatrix);
      }
    }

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
