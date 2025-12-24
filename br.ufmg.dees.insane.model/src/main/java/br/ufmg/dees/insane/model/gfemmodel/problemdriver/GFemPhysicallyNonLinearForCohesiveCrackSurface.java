/**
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
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModel3D_Wells_Sluys;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra4;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3DforCohesiveCracks4;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.ShiftedHeaviside3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape3D;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import CGAL.Interpolation.Point_3_and_double;
import CGAL.Kernel.Point_3;

/**
 * A class defining a parametric physically non-linear solid mech problem driver for cohesive crack surfaces.
 * @author Kelson Wolff
 * @since February 2023
 * @see Jan Jaśkowiec, Frans P. van der Meer,
   A consistent iterative scheme for 2D and 3D cohesive crack analysis in XFEM,
   Computers & Structures,
   Volume 136,
   2014,
   Pages 98-107,
   ISSN 0045-7949,
   https://doi.org/10.1016/j.compstruc.2014.01.029.
   (http://www.sciencedirect.com/science/article/pii/S0045794914000467)
 */
public class GFemPhysicallyNonLinearForCohesiveCrackSurface extends GFemParametric {
  
  public GFemPhysicallyNonLinearForCohesiveCrackSurface() {
    super();
    this.crackTotalArea = 0.0;
    this.useSecantTangentConstitutiveModel = false;
  }

  private static final long serialVersionUID = 1L;
  
  private double crackTotalArea;
  
  private boolean useSecantTangentConstitutiveModel;
  
  private int nIteration;
  
  @Override
  public String getLabel() {
    return GFemPhysicallyNonLinearForCrackSurface.class.getSimpleName();
  }
  
  @Override
  public IMatrix getC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return this.getIncrementalC(e);
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    EnrichedShape3D shape = (EnrichedShape3D) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      /*int pointIsAbove = 0;
      if (degeneration.getMeshFreeValues().containsKey("mGlobalIntegrationPointIsAbove")) {
        pointIsAbove = (int) degeneration.getMeshFreeValues().get("mGlobalIntegrationPointIsAbove");
      }
      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e, pointIsAbove); */
      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
      final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);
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
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }
    //IMatrix cohesiveIncrementalC = this.getCohesiveIncrementalC(e);
    //finalStiffnessMatrix.add(cohesiveIncrementalC);
    return (finalStiffnessMatrix);
  }
  
  public IMatrix getCohesiveIncrementalC(Element e) throws Exception {
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IPoint3d pLocal = new IPoint3d(representation.getNaturalcoords().getCsi1(), representation.getNaturalcoords().getCsi2(), representation.getNaturalcoords().getCsi3());
        Facet triangle = ((Facet) degeneration.getMeshFreeValues().get("DG_TRIANGULAR_FACET"));
        IVector triangleNormalVector = triangle.getNormalVector();
        IVector triangleConormalVector = triangle.getConormalVector();
        IVector triangleTangentVector = triangle.getTangentVector();
        double iPglobalX = representation.getCartesianCoords().getX();
        double iPglobalY = representation.getCartesianCoords().getY();
        double iPglobalZ = representation.getCartesianCoords().getZ();
        double r = sD.getGeometryHandler().getROfPoint(new Point_3(iPglobalX, iPglobalY, iPglobalZ));  

        IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(pLocal, r, (int) sD.getPhiCCWAboveFactor());
        //IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnSurfaceDiscontinuity3(pLocal, r);

        //////////////////////////////////////////////////////////////////////////////////////////////////
        String key = "GLOBAL_DISPLACEMENT_JUMP_SIGNAL_HAS_BEEN_CHANGED";
        boolean elementValuesContainsKey = ((GFemElement) e).elementValuesContainsKey(key);
        if (globalDisplacementJump.dot(triangleNormalVector) < 0) {
          globalDisplacementJump.negate();
          if (!elementValuesContainsKey) {
            Boolean obj = true;
            ((GFemElement) e).setElementValues(key, obj);
          }
        } else {
          if (elementValuesContainsKey) {
            Boolean obj = false;
            ((GFemElement) e).setElementValues(key, obj);
          }
        } 
        ///////////////////////////////////////////////////////////////////////////////////////////////////

        IMatrix rotation = new IMatrix(3, 3);
        rotation.setRow(0, triangleNormalVector);
        rotation.setRow(2, triangleConormalVector);
        rotation.setRow(1, triangleTangentVector);

        IVector localDisplacementJump;
        CohesiveCrackConstModel cm = (CohesiveCrackConstModel) representation.getCm();
        if (cm instanceof CohesiveCrackConstitutiveModel3D_Wells_Sluys) {
          localDisplacementJump = rotation.mul(globalDisplacementJump);
        } else {
          localDisplacementJump = this.getNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw(globalDisplacementJump, triangleNormalVector);;
        }

        IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix cLocal;
        if (this.useSecantTangentConstitutiveModel) {
          cLocal = cm.mountCs(e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        } else {
          cLocal = cm.mountC(localDisplacementJump, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        }

        IMatrix cGlobal = null;
        if (cm instanceof CohesiveCrackConstitutiveModel3D_Wells_Sluys) {
          cGlobal = this.getGlobalTangentConstitutiveMatrixForCohesiveLaw2(rotation, cLocal);
        } else {
          cGlobal = this.getGlobalTangentConstitutiveMatrixForCohesiveLaw(globalDisplacementJump, triangleNormalVector, cLocal, degeneration);
        }
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        IMatrix shapeOnCrack = ((EnrichedShape3D) e.getShape()).getStandardShapeFunctionForCohesiveCrack(naturalCoords, e);
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        IMatrix nCrack = e.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
        //IMatrix nCrack = e.getAnalysisModel().getGeometricOperator(shapeFunction);

        IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, cGlobal.getNumCol());
        k1.mulTransposeLeft(nCrack, cGlobal);
        stiffnessMatrix.mul(k1, nCrack);
        double weight2D = degeneration.getRepresentation().getWeight();
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        stiffnessMatrix.setScale(weight2D * integrationFactor);
        finalStiffnessMatrix.add(stiffnessMatrix); 
      }
    }
    return (finalStiffnessMatrix);
  }
  
  public IMatrix getCohesiveIncrementalCTest(Element e) throws Exception {
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IPoint3d pLocal = new IPoint3d(representation.getNaturalcoords().getCsi1(), representation.getNaturalcoords().getCsi2(), representation.getNaturalcoords().getCsi3());
        Facet triangle = ((Facet) degeneration.getMeshFreeValues().get("DG_TRIANGULAR_FACET"));
        IVector triangleNormalVector = triangle.getNormalVector();
        IVector triangleConormalVector = triangle.getConormalVector();
        IVector triangleTangentVector = triangle.getTangentVector();
        double iPglobalX = representation.getCartesianCoords().getX();
        double iPglobalY = representation.getCartesianCoords().getY();
        double iPglobalZ = representation.getCartesianCoords().getZ();
        double r = sD.getGeometryHandler().getROfPoint(new Point_3(iPglobalX, iPglobalY, iPglobalZ));  

        IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(pLocal, r, (int) sD.getPhiCCWAboveFactor());
        //IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnSurfaceDiscontinuity3(pLocal, r);

        //////////////////////////////////////////////////////////////////////////////////////////////////
        String key = "GLOBAL_DISPLACEMENT_JUMP_SIGNAL_HAS_BEEN_CHANGED";
        boolean elementValuesContainsKey = ((GFemElement) e).elementValuesContainsKey(key);
        if (globalDisplacementJump.dot(triangleNormalVector) < 0) {
          globalDisplacementJump.negate();
          if (!elementValuesContainsKey) {
            Boolean obj = true;
            ((GFemElement) e).setElementValues(key, obj);
          }
        } else {
          if (elementValuesContainsKey) {
            Boolean obj = false;
            ((GFemElement) e).setElementValues(key, obj);
          }
        } 
        ///////////////////////////////////////////////////////////////////////////////////////////////////

        IMatrix rotation = new IMatrix(3, 3);
        rotation.setRow(0, triangleNormalVector);
        rotation.setRow(2, triangleConormalVector);
        rotation.setRow(1, triangleTangentVector);

        IVector localDisplacementJump;
        CohesiveCrackConstModel cm = (CohesiveCrackConstModel) representation.getCm();
        if (cm instanceof CohesiveCrackConstitutiveModel3D_Wells_Sluys) {
          localDisplacementJump = rotation.mul(globalDisplacementJump);
        } else {
          localDisplacementJump = this.getNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw(globalDisplacementJump, triangleNormalVector);;
        }

        IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix cLocal;
        if (this.useSecantTangentConstitutiveModel) {
          cLocal = cm.mountCs(e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        } else {
          cLocal = cm.mountC(localDisplacementJump, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        }

        IMatrix cGlobal = null;
        if (cm instanceof CohesiveCrackConstitutiveModel3D_Wells_Sluys) {
          cGlobal = this.getGlobalTangentConstitutiveMatrixForCohesiveLaw2(rotation, cLocal);
        } else {
          cGlobal = this.getGlobalTangentConstitutiveMatrixForCohesiveLaw(globalDisplacementJump, triangleNormalVector, cLocal, degeneration);
        }
        
        
        

        IMatrix normal = new IMatrix(1, 1);
        double n = 0;
        int j = 0;
        ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
        while (nodes.hasNext()) {
          Node node = nodes.next().getNode();
          if (node.getNodeValues().containsKey(Node.ENRICHMENT_TYPE)) {
            ListIterator<EnrichmentType> enrichTypeList = ((List<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE)).listIterator();
            while (enrichTypeList.hasNext()) {
              EnrichmentType enrichType = enrichTypeList.next();
              if (enrichType instanceof SignEnrichment3D || enrichType instanceof ShiftedHeaviside3D || 
                  enrichType instanceof BranchEnrichment3D || enrichType instanceof BranchEnrichment3DforCohesiveCracks4) {
                n = shapeFunction.getElement(j);
                IMatrix nAux = new IMatrix(3, 3);
                nAux.setElement(0, 0, n);
                nAux.setElement(0, 1, 0);
                nAux.setElement(0, 2, 0);
                
                nAux.setElement(1, 0, 0);
                nAux.setElement(1, 1, n);
                nAux.setElement(1, 2, 0);
                
                nAux.setElement(2, 0, 0);
                nAux.setElement(2, 1, 0);
                nAux.setElement(2, 2, n);
                normal.followedByAtRight(nAux);
              }
            }
          }
          j++;
        }
        
        
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        IMatrix shapeOnCrack = ((EnrichedShape3D) e.getShape()).getStandardShapeFunctionForCohesiveCrack(naturalCoords, e);
        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
        IMatrix nCrack = e.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
        //IMatrix nCrack = e.getAnalysisModel().getGeometricOperator(shapeFunction);

        IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, cGlobal.getNumCol());
        k1.mulTransposeLeft(nCrack, cGlobal);
        stiffnessMatrix.mul(k1, nCrack);
        double weight2D = degeneration.getRepresentation().getWeight();
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        stiffnessMatrix.setScale(weight2D * integrationFactor);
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
    EnrichedShape3D shape = (EnrichedShape3D) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IMatrix shapeFunction;
      if (degeneration.getMeshFreeValues().containsKey("mGlobalIntegrationPointIsAbove")) {
        int pointIsAbove = (int) degeneration.getMeshFreeValues().get("mGlobalIntegrationPointIsAbove");
        shapeFunction = shape.getShapeFunction(naturalCoords, e, pointIsAbove);
      } else {
        shapeFunction = shape.getShapeFunction(naturalCoords, e);
      }
      final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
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

      IMatrix shapeFunction = ((EnrichedShape3D) shape).getShapeFunction(naturalCoords, e);
      final IMatrix originalDerivedShapeFunction = ((EnrichedShape3D) shape).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix derivedShapeFunction = ((EnrichedShape3D) shape).getDerivedShapeFunction(naturalCoords, e);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      /*if (e.getElementValues().containsKey("ONLY_SIGN_ENRICHED")) {
        boolean isEnriched = (boolean) e.getElementValues().get("ONLY_SIGN_ENRICHED");
        if (isEnriched) {
          System.out.println("ELEMENT " + e.getLabel() + " IS ONLY SIGN ENRICHED");
        }
      } */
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
    //IVector cohesiveF = this.getCohesiveF(e);
    //internalForce.add(cohesiveF);
    return internalForce;
  }
  
  public IVector getCohesiveF(Element e) throws Exception {
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    ListIterator<String> keysIt = keys.listIterator();
    while (keysIt.hasNext()) {
      String key = keysIt.next();
      ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(key).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IPoint3d pLocal = new IPoint3d(representation.getNaturalcoords().getCsi1(), representation.getNaturalcoords().getCsi2(), representation.getNaturalcoords().getCsi3());
        Facet triangle = ((Facet) degeneration.getMeshFreeValues().get("DG_TRIANGULAR_FACET"));
        IVector triangleNormalVector = triangle.getNormalVector();
        IVector triangleConormalVector = triangle.getConormalVector();
        IVector triangleTangentVector = triangle.getTangentVector();
        double iPglobalX = representation.getCartesianCoords().getX();
        double iPglobalY = representation.getCartesianCoords().getY();
        double iPglobalZ = representation.getCartesianCoords().getZ();
        double r = 0;
        int phiCCWAboveFactor = 1;
        if (sD != null) {
          r = sD.getGeometryHandler().getROfPoint(new Point_3(iPglobalX, iPglobalY, iPglobalZ));
          phiCCWAboveFactor = (int) sD.getPhiCCWAboveFactor();
        }
     
        IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(pLocal, r, phiCCWAboveFactor);
        //IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnSurfaceDiscontinuity3(pLocal, r);

        if (((GFemElement) e).getElm().getLabel().equals("E3")) {
          System.out.println("DISPLACEMENT JUMP ON ELEMENT " + ((GFemElement) e).getElm().getLabel() + " IS: " + globalDisplacementJump.norm());
        }

        /////////////////////////////////////////////////////////////
        if (globalDisplacementJump.dot(triangleNormalVector) < 0) {
          globalDisplacementJump.negate();
        } 
        if (sD != null) {
          sD.addDisplacementJumpList(globalDisplacementJump);
          sD.addIntegrationPointsList(representation.getCartesianCoords());
        } 
        ////////////////////////////////////////////////////////////

        IMatrix rotation = new IMatrix(3, 3);
        rotation.setRow(0, triangleNormalVector);
        rotation.setRow(2, triangleConormalVector);
        rotation.setRow(1, triangleTangentVector);

        IVector tGlobal = null;
        CohesiveCrackConstModel cm = (CohesiveCrackConstModel) representation.getCm();
        if (cm instanceof CohesiveCrackConstitutiveModel3D_Wells_Sluys) {
          tGlobal = this.getGlobalCohesiveForcesVector2(globalDisplacementJump, rotation, degeneration);
        } else {
          tGlobal = this.getGlobalCohesiveForcesVector(globalDisplacementJump, triangleNormalVector, degeneration);
        }   

        IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// 
        IMatrix shapeOnCrack = ((EnrichedShape3D) e.getShape()).getStandardShapeFunctionForCohesiveCrack(naturalCoords, e);
        ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        IMatrix nCrack = e.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
        //IMatrix nCrack = e.getAnalysisModel().getGeometricOperator(shapeFunction);

        IVector f = new IVector(numberOfDegreesOfFreedom);
        IMatrix nCrackT = nCrack.transpose3();
        f.mul(nCrackT, tGlobal); 
        double weight2D = degeneration.getRepresentation().getWeight();
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        f.scale(weight2D * integrationFactor);
        internalForce.add(f);
      }
    }
    return internalForce;
  }
  
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame || am instanceof ReissnerMindlinPlate
        || am instanceof KirchhoffPlate || am instanceof Solid) {
      return true;
    }
    return false;
  }
  
  /**
   * Computes the normal and sliding part of displacement jump in local coordinate system for the provided crack opening vector at integration point.
   * @param vector_u the provided crack opening vector at a integration point in crack surface
   * @param vector_n_d the vector normal to the crack surface
   * @return the normal and sliding part of displacement jump in local coordinate system
   * @see Jan Jaśkowiec, Frans P. van der Meer,
     A consistent iterative scheme for 2D and 3D cohesive crack analysis in XFEM,
     Computers & Structures,
     Volume 136,
     2014,
     Pages 98-107,
     ISSN 0045-7949,
     https://doi.org/10.1016/j.compstruc.2014.01.029.
     (http://www.sciencedirect.com/science/article/pii/S0045794914000467)
   */
  public IVector getNormalAndSlidingPartOfLocalDisplacementJumpVectorForCohesiveLaw(IVector vector_u, IVector vector_n_d) {
    IVector vector_w_n_w_s = new IVector(2);
    
    // magnitude of the normal part of the crack opening vector_u
    double w_n = vector_n_d.dot(vector_u);
    if (w_n < 0) {
      System.out.println("PROBLEM!!! ==> w_n < 0 !!!");
    }

    // normal crack opening vector
    IVector vector_w_n = vector_n_d.scale2(w_n);
    // sliding crack opening vector
    IVector vector_w_s = vector_u.add2(vector_w_n.scale2(-1.0)); 
    // unit vector in the sliding direction
    double norm_vector_w_s = vector_w_s.norm();
    // magnitude of the sliding part of the crack opening vector_u
    double w_s = 0;
    if (norm_vector_w_s > 0) {
      IVector vector_s_d = vector_w_s.scale2(1.0 / norm_vector_w_s);
      w_s = vector_s_d.dot(vector_u);
    }
    
    vector_w_n_w_s.setElement(0, w_n);
    vector_w_n_w_s.setElement(1, w_s);
    
    return vector_w_n_w_s;
  }
  
  /**
   * Computes the tangent cohesion stiffness matrix in global coordinate system for the provided integration point.
   * @param vector_u the crack opening vector at a integration point in crack surface
   * @param vector_n_d the vector normal to the crack surface
   * @param matrix_C_ns the tangent cohesion stiffness matrix in crack surface local coordinate system 
   * @param dg the provided integration point
   * @return the tangent cohesion stiffness matrix in global coordinate system
   * @see Jan Jaśkowiec, Frans P. van der Meer,
     A consistent iterative scheme for 2D and 3D cohesive crack analysis in XFEM,
     Computers & Structures,
     Volume 136,
     2014,
     Pages 98-107,
     ISSN 0045-7949,
     https://doi.org/10.1016/j.compstruc.2014.01.029.
     (http://www.sciencedirect.com/science/article/pii/S0045794914000467)
   */
  private IMatrix getGlobalTangentConstitutiveMatrixForCohesiveLaw(IVector vector_u, IVector vector_n_d, IMatrix matrix_C_ns, Degeneration dg) {
    IMatrix matrix_C = null;
    
    Representation repr = dg.getRepresentation();
    
    // magnitude of the normal part of the crack opening vector_u
    double w_n = vector_n_d.dot(vector_u);
    if (w_n < 0) {
      System.out.println("PROBLEM!!! ==> w_n < 0 !!!");
    }
    
    // normal crack opening vector
    IVector vector_w_n = vector_n_d.scale2(w_n);
    // sliding crack opening vector
    IVector vector_w_s = vector_u.add2(vector_w_n.scale2(-1.0)); 
    // unit vector in the sliding direction
    double norm_vector_w_s = vector_w_s.norm();
    // magnitude of the sliding part of the crack opening vector_u
    IVector vector_s_d = new IVector(vector_w_s);
    if (norm_vector_w_s > 0) {
      vector_s_d = vector_w_s.scale2(1.0 / norm_vector_w_s); 
    }
    double w_s = vector_s_d.dot(vector_u);
    
    boolean isWithCrackSliding = false;
    double tolerance = 1.0e-8;
    double vector_u_norm = vector_u.norm();
    double test = 0;
    if (vector_u_norm > 0) {
      test = 1.0 - (Math.abs(w_n / vector_u.norm()));
    }
    if (test > tolerance && w_s > tolerance) {
      isWithCrackSliding = true;
    }
    if (isWithCrackSliding) {
      // vector r_d
      IVector vector_r_d = vector_n_d.cross(vector_s_d);
      
      // normal and sliding parts of the crack opening vector
      IVector vector_t_ns = ((CohesiveCrackConstModel) repr.getCm()).getLocalCohesiveForces(repr.getConstitutiveVariables());
      // matrix S
      IMatrix matrix_S = new IMatrix(3, 3);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          matrix_S.setElement(i, j, vector_r_d.getElement(i) * vector_r_d.getElement(j));
        }
      }
      double t_s = vector_t_ns.getElement(1);
      matrix_S.scale(t_s / w_s);
      // transformation matrix Q
      IMatrix matrix_Q = new IMatrix(3, 2);
      matrix_Q.setColumn(0, vector_n_d);
      matrix_Q.setColumn(1, vector_s_d);
      IMatrix matrix_Q_T = matrix_Q.transpose3();
      
      // tangent cohesion stiffness matrix in global coordinate system
      matrix_C = ((matrix_Q.mul2(matrix_C_ns)).mul2(matrix_Q_T)).add2(matrix_S);
    } else {
      double delta_t_n_w_n = matrix_C_ns.getElement(0, 0);
      matrix_C = new IMatrix(3, 3);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          matrix_C.setElement(i, j, vector_n_d.getElement(i) * vector_n_d.getElement(j));
        }
      }
      matrix_C.scale(delta_t_n_w_n);
    }
    
    return matrix_C;
  }
  
  private IMatrix getGlobalTangentConstitutiveMatrixForCohesiveLaw2(IMatrix rotation, IMatrix local_C) {
    IMatrix global_C = new IMatrix(3, 3);
    global_C.mulTransposeLeft(rotation, local_C);
    global_C.mul(rotation); 
    return global_C;
  }
  
  /**
   * Computes the tangent cohesion stiffness matrix in global coordinate system for the provided integration point.
   * @param vector_u the crack opening vector at a integration point in crack surface
   * @param vector_n_d the vector normal to the crack surface
   * @param matrix_C_ns the tangent cohesion stiffness matrix in crack surface local coordinate system 
   * @param dg the provided integration point
   * @return the tangent cohesion stiffness matrix in global coordinate system
   * @see Jan Jaśkowiec, Frans P. van der Meer,
     A consistent iterative scheme for 2D and 3D cohesive crack analysis in XFEM,
     Computers & Structures,
     Volume 136,
     2014,
     Pages 98-107,
     ISSN 0045-7949,
     https://doi.org/10.1016/j.compstruc.2014.01.029.
     (http://www.sciencedirect.com/science/article/pii/S0045794914000467)
   */
  public IVector getGlobalCohesiveForcesVector(IVector vector_u, IVector vector_n_d, Degeneration dg) {
    IVector vector_t_c = null;
    
    // magnitude of the normal part of the crack opening vector_u
    double w_n = vector_n_d.dot(vector_u);
    if (w_n < 0) {
      System.out.println("PROBLEM!!! ==> w_n < 0 !!!");
    }
    // normal crack opening vector
    IVector vector_w_n = vector_n_d.scale2(w_n);
    
    // sliding crack opening vector
    IVector vector_w_s = vector_u.add2(vector_w_n.scale2(-1.0)); 
    // unit vector in the sliding direction
    double norm_vector_w_s = vector_w_s.norm();
    // magnitude of the sliding part of the crack opening vector_u
    IVector vector_s_d = new IVector(vector_w_s);
    if (norm_vector_w_s > 0) {
      vector_s_d = vector_w_s.scale2(1.0 / norm_vector_w_s); 
    }
    double w_s = vector_s_d.dot(vector_u);
    
    Representation repr = dg.getRepresentation();
    // normal and sliding parts of the crack opening vector
    IVector vector_wn_ws = new IVector(2);
    vector_wn_ws.setElement(0, w_n);
    vector_wn_ws.setElement(1, w_s);
    // normal and shear cohesive forces vector in local coordinate system: vector_t_ns
    IVector vector_t_ns = ((CohesiveCrackConstModel) repr.getCm()).mountDualInternalVariableVector(vector_wn_ws, dg.getRepresentation().getAnalysisModel(), 
        dg.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    
    boolean isWithCrackSliding = false;
    double tolerance = 1.0e-8;
    double norm_u = vector_u.norm();
    
    double test = 0;
    if (norm_u > 0) {
      test = 1.0 - (Math.abs(w_n / norm_u));
    }
    if (test > tolerance) {
      isWithCrackSliding = true;
    }
    
    if (!isWithCrackSliding) {
      double t_n = vector_t_ns.getElement(0);
      vector_t_c = vector_n_d.scale2(t_n);
    } else {
      // transformation matrix Q
      IMatrix matrix_Q = new IMatrix(3, 2);
      matrix_Q.setColumn(0, vector_n_d);
      matrix_Q.setColumn(1, vector_s_d);
      
      // vector of cohesive forces in global coordinate system
      vector_t_c = matrix_Q.mul(vector_t_ns);
    }
    
    return vector_t_c;
  }
  
  private IVector getGlobalCohesiveForcesVector2(IVector globalDisplacementJump, IMatrix rotation, Degeneration dg) {
    IVector localDisplacementJump = rotation.mul(globalDisplacementJump); 
    Representation repr = dg.getRepresentation();
    IVector localFcoh = ((CohesiveCrackConstModel) repr.getCm()).mountDualInternalVariableVector(localDisplacementJump, dg.getRepresentation().getAnalysisModel(), 
        dg.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    IMatrix rT = rotation.transpose3();
    IVector globalFcoh = rT.mul(localFcoh);
    return globalFcoh;
  }
  
  /**
   * If the provided element contains the cohesive crack tip, computes the nodal stress 
   * projection vector in the normal direction of the fictitious crack at its tip. 
   * For the cohesive crack problems, the stress projection at the crack tip is required 
   * to be equal to the tensile strength of the material.
   * @param e the provided element.
   * @param point the provided crack tip point where the row matrix S is calculated
   * @return the nodal stress projection vector in the normal direction of the fictitious
   * crack. 
   * @throws Exception 
   */
  public IMatrix getS(Element e, Point_3 point) throws Exception {
    IMatrix sFinal = new IMatrix(1, e.getNumberOfDegreesOfFreedom());
    sFinal.setZero();

    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    EnrichedShape3D shape = (EnrichedShape3D) e.getShape();
    Degeneration dg = e.getDegenerations().get(0);

    Point_3 selectedGlobalPoint = point;

    // Verifies if the selected global point is located on a crack tip vertex or between crack tip vertices
    double[] gPoint = new double[3];
    gPoint[0] = selectedGlobalPoint.x();
    gPoint[1] = selectedGlobalPoint.y();
    gPoint[2] = selectedGlobalPoint.z();
    List<Facet> currentFacetsFront = sD.getCurrentFacetsFront();
    List<Facet> candidateFacets = sD.getFacetsThatContainsPoint(currentFacetsFront, gPoint);
    IVector globalNormalVector = null;
    if (candidateFacets.size() == 1) { // the selected global point is located between the crack tip vertices
      Facet selectedFacet = candidateFacets.get(0);
      globalNormalVector = selectedFacet.getNormalVector();
    } else { // the selected global point is located on a crack tip vertex
      List<Vertex> crackTipVertices = sD.getSurfaceTip();
      Vertex nearestVertex = sD.getVertexNearestFromProvidedPoint(selectedGlobalPoint, crackTipVertices);
      globalNormalVector = nearestVertex.getNormalVector();
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////
    String key = "GLOBAL_DISPLACEMENT_JUMP_SIGNAL_HAS_BEEN_CHANGED";
    boolean elementValuesContainsKey = ((GFemElement) e).elementValuesContainsKey(key);
    if (elementValuesContainsKey) {
      boolean globalDisplacementJumpSignalHasBeenChanged = (Boolean) ((GFemElement) e).getElementValues(key);
      if (globalDisplacementJumpSignalHasBeenChanged) {
        sD.setGlobalDisplacementJumpSignalHasBeenChanged(true);
      } else {
        sD.setGlobalDisplacementJumpSignalHasBeenChanged(false);
      }
    }
    //////////////////////////////////////////////////////////////////////////////////////////////////

    // transform the crack tip point in global coords to local coords of parent tetrahedron element
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] localPoint = ((Tetra4) e.getShape().getOriginalShape()).cartesianCoordsToNaturalCoords(gPoint, cartesianNodalCoordsMatrix);
    double nx = globalNormalVector.getElement(0);
    double ny = globalNormalVector.getElement(1);
    double nz = globalNormalVector.getElement(2);
    IMatrix matrixM = new IMatrix(6, 1);
    matrixM.setElement(0, 0, Math.pow(nx, 2.0));
    matrixM.setElement(1, 0, Math.pow(ny, 2.0));
    matrixM.setElement(2, 0, Math.pow(nz, 2.0));
    matrixM.setElement(3, 0, 2.0 * nx * ny);
    matrixM.setElement(4, 0, 2.0 * nx * nz);
    matrixM.setElement(5, 0, 2.0 * ny * nz);


    IMatrix shapeFunction = shape.getShapeFunction(localPoint, e);
    //IMatrix shapeFunction = shape.getShapeFunctionOnCohesiveSurfaceDiscontinuityTip(localPoint, e, 0.0);
    IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(localPoint, e);
    //IMatrix derivedShapeFunction = shape.getDerivedShapeFunctionOnCohesiveSurfaceDiscontinuityTip(localPoint, e, 0.0);
    IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(localPoint, cartesianNodalCoordsMatrix);
    IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
    //IMatrix matrixC = dg.mountC();
    //IMatrix matrixC = dg.mountCs();
    IMatrix matrixC = dg.mountCt();

    IMatrix sCurrent = new IMatrix(matrixM.getNumCol(), matrixB.getNumCol());
    IMatrix s1 = new IMatrix(matrixM.getNumCol(), matrixC.getNumCol());
    s1.mulTransposeLeft(matrixM, matrixC);
    sCurrent.mul(s1, matrixB);
    sFinal.add(sCurrent);

    ///// TEST
    /*IVector stresses = e.getPointDualInternalVariables(localPoint);
    //double[] displacements = e.getStateVariables();
    matrixM.transpose();
    IVector ftest = matrixM.mul(stresses);
    //System.out.println(" M = " + matrixM.toString());
    System.out.println(" Stresses = " + stresses.toString());
    System.out.println(" Result = " + ftest.toString()); */
    ///// TEST
   
    return sFinal;
  }
  
  /**
   * If the provided element contains the cohesive crack tip, computes the nodal stress 
   * projection vector in the normal direction of the fictitious crack at its tip. 
   * For the cohesive crack problems, the stress projection at the crack tip is required 
   * to be equal to the tensile strength of the material.
   * @param e the provided element.
   * @return the nodal stress projection vector in the normal direction of the fictitious
   * crack. 
   * @throws Exception 
   */
  @SuppressWarnings("unchecked")
  public IMatrix getSForTesting(Element e) throws Exception {
    IMatrix sFinal = new IMatrix(1, e.getNumberOfDegreesOfFreedom());
    sFinal.setZero();
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    if (e.getElementValues().containsKey("CRACK_TIP_POINTS")) {
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
      EnrichedShape3D shape = (EnrichedShape3D) e.getShape();
      Degeneration dg = e.getDegenerations().get(0);
      List<Point_3> elmCrackTipPoints = ((List<Point_3>) e.getElementValues("CRACK_TIP_POINTS"));
      //ListIterator<Point_3> pointsList = elmCrackTipPoints.listIterator();
      /*List<Facet> allCandidateFacets = new ArrayList<Facet>();
      while (pointsList.hasNext()) {
        Point_3 globalPoint = pointsList.next();
        double[] gPoint = new double[3];
        gPoint[0] = globalPoint.x();
        gPoint[1] = globalPoint.y();
        gPoint[2] = globalPoint.z();
        List<Facet> currentFacetsFront = sD.getCurrentFacetsFront();
        //List<Facet> currentFacetsFront = sD.getSurfaceGeometry().getMyFacets();
        List<Facet> candidateFacets = sD.getFacetsThatContainsPoint(currentFacetsFront, gPoint);
        allCandidateFacets.addAll(candidateFacets);
      }
      Facet sharedFacet = null;
      if (allCandidateFacets.size() == 1) {
        sharedFacet = allCandidateFacets.get(0);
      } else {
        Set<Facet> uniqueFacetsList = new HashSet<Facet>();
        for (Facet f:allCandidateFacets) {
          if (!uniqueFacetsList.add(f)) {
            sharedFacet = f;
          }
        }
      }
      if (sharedFacet == null) {
        sharedFacet = allCandidateFacets.get(0);
      }*/
      
      Point_3 selectedGlobalPoint = null;
      if (elmCrackTipPoints.size() == 1) {
        selectedGlobalPoint = elmCrackTipPoints.get(0);
      } else if (elmCrackTipPoints.size() >= 2) {
        if (elmCrackTipPoints.size() == 2) {
          Point_3 p1 = elmCrackTipPoints.get(0);
          Point_3 p2 = elmCrackTipPoints.get(1);
          double x = (p1.x() + p2.x()) / 2.0;
          double y = (p1.y() + p2.y()) / 2.0;
          double z = (p1.z() + p2.z()) / 2.0;
          selectedGlobalPoint = new Point_3(x, y, z);
        } else {
          Point_3 centroid = sD.getGeometryHandler().getCentroidOfPoints(elmCrackTipPoints);
          selectedGlobalPoint = sD.getGeometryHandler().getPointNearestFromProvidedPoint(centroid, elmCrackTipPoints);
        }
      }
      // transform the crack tip point in global coords to local coords of parent tetrahedron element
      double[] gPoint = new double[3];
      gPoint[0] = selectedGlobalPoint.x();
      gPoint[1] = selectedGlobalPoint.y();
      gPoint[2] = selectedGlobalPoint.z();
      IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
      double[] localPoint = ((Tetra4) e.getShape().getOriginalShape()).cartesianCoordsToNaturalCoords(gPoint, cartesianNodalCoordsMatrix);
      List<Vertex> crackTipVertices = sD.getSurfaceTip();
      Vertex nearestVertex = sD.getVertexNearestFromProvidedPoint(selectedGlobalPoint, crackTipVertices);
      IVector globalNormalVector = nearestVertex.getNormalVector();
      //IVector globalNormalVector = sharedFacet.getNormalVector();
      
      /*IMatrix rotation = new IMatrix(3, 3);
      rotation.setRow(0, nearestVertex.getConormalVector().toDoubleArray());
      rotation.setRow(1, nearestVertex.getNormalVector().toDoubleArray());
      rotation.setRow(2, nearestVertex.getTangentVector().toDoubleArray());
      IVector localNormalVector = rotation.mul(globalNormalVector);*/
      
      /*double nx = localNormalVector.getElement(0);
      double ny = localNormalVector.getElement(1);
      double nz = localNormalVector.getElement(2);*/
      double nx = globalNormalVector.getElement(0);
      double ny = globalNormalVector.getElement(1);
      double nz = globalNormalVector.getElement(2);
      IMatrix matrixM = new IMatrix(6, 1);
      matrixM.setElement(0, 0, Math.pow(nx, 2.0));
      matrixM.setElement(1, 0, Math.pow(ny, 2.0));
      matrixM.setElement(2, 0, Math.pow(nz, 2.0));
      matrixM.setElement(3, 0, 2.0 * nx * ny);
      matrixM.setElement(4, 0, 2.0 * nx * nz);
      matrixM.setElement(5, 0, 2.0 * ny * nz);
      
      IMatrix shapeFunction = shape.getShapeFunction(localPoint, e);
      //IMatrix shapeFunction = shape.getShapeFunctionOnCohesiveSurfaceDiscontinuityTip(localPoint, e, 0.0);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(localPoint, e);
      //IMatrix derivedShapeFunction = shape.getDerivedShapeFunctionOnCohesiveSurfaceDiscontinuityTip(localPoint, e, 0.0);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(localPoint, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixC = dg.mountCt();
      
      IMatrix sCurrent = new IMatrix(matrixM.getNumCol(), matrixB.getNumCol());
      IMatrix s1 = new IMatrix(matrixM.getNumCol(), matrixC.getNumCol());
      s1.mulTransposeLeft(matrixM, matrixC);
      sCurrent.mul(s1, matrixB);
      sFinal.add(sCurrent);
      
      
      /*int n = 0;
      IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
      pointsList = elmCrackTipPoints.listIterator();
      while (pointsList.hasNext()) {
        Point_3 globalPoint = pointsList.next();
        // transform the crack tip point in global coords to local coords of parent tetrahedron element
        double[] gPoint = new double[3];
        gPoint[0] = globalPoint.x();
        gPoint[1] = globalPoint.y();
        gPoint[2] = globalPoint.z();
        double[] localPoint = ((Tetra4) e.getShape().getOriginalShape()).cartesianCoordsToNaturalCoords(gPoint, cartesianNodalCoordsMatrix);
        List<Vertex> crackTipVertices = sD.getSurfaceTip();
        Vertex nearestVertex = sD.getVertexNearestFromProvidedPoint(globalPoint, crackTipVertices);
        IVector globalNormalVector = nearestVertex.getNormalVector();
        //IVector globalNormalVector = sharedFacet.getNormalVector();
        
        double nx = globalNormalVector.getElement(0);
        double ny = globalNormalVector.getElement(1);
        double nz = globalNormalVector.getElement(2);
        IMatrix matrixM = new IMatrix(6, 1);
        matrixM.setElement(0, 0, Math.pow(nx, 2.0));
        matrixM.setElement(1, 0, Math.pow(ny, 2.0));
        matrixM.setElement(2, 0, Math.pow(nz, 2.0));
        matrixM.setElement(3, 0, 2.0 * ny * nz);
        matrixM.setElement(4, 0, 2.0 * nx * nz);
        matrixM.setElement(5, 0, 2.0 * nx * ny);
        
        IMatrix shapeFunction = shape.getShapeFunctionOnCohesiveSurfaceDiscontinuityTip(localPoint, e, 0.0);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunctionOnCohesiveSurfaceDiscontinuityTip(localPoint, e, 0.0);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(localPoint, cartesianNodalCoordsMatrix);
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
        IMatrix matrixC = dg.mountCt();
        
        IMatrix sCurrent = new IMatrix(matrixM.getNumCol(), matrixB.getNumCol());
        IMatrix s1 = new IMatrix(matrixM.getNumCol(), matrixC.getNumCol());
        s1.mulTransposeLeft(matrixM, matrixC);
        sCurrent.mul(s1, matrixB);
        sFinal.add(sCurrent);
        n++;
      }
      if (n > 0) {
        sFinal.scale(1.0 / (double) n);
      }*/
    }
    return sFinal;
  }

  /**
   * @param useSecantTangentConstitutiveModel the useSecantTangentConstitutiveModel to set
   */
  public void setUseSecantTangentConstitutiveModel(boolean useSecantTangentConstitutiveModel) {
    this.useSecantTangentConstitutiveModel = useSecantTangentConstitutiveModel;
  }
  
  public double getIntegralOverSurface(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    ListIterator<String> keysIt = keys.listIterator();
    while (keysIt.hasNext()) {
      String key = keysIt.next();
      ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(key).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IVector tGlobal = new IVector(3);
        tGlobal.zero();
        tGlobal.setElement(2, 1.0);  
        IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// 
        IMatrix shapeOnCrack = ((EnrichedShape3D) e.getShape()).getStandardShapeFunctionForCohesiveCrack(naturalCoords, e);
        ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        IMatrix nCrack = e.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);

        IVector f = new IVector(numberOfDegreesOfFreedom);
        nCrack.transpose();
        f.mul(nCrack, tGlobal); 
        double weight2D = degeneration.getRepresentation().getWeight();
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        f.scale(weight2D * integrationFactor);
        internalForce.add(f);
      }
    }
    
    double elemCrackArea = internalForce.sum();
    /*this.crackTotalArea = this.crackTotalArea + elemCrackArea;
    if (elemCrackArea > 0) {
      System.out.println("************************************************************************************");
      System.out.println("CRACK SURFACE AREA FOR ELEMENT " + e.getLabel() + " = " + elemCrackArea);
      System.out.println("CRACK TOTAL AREA " + " = " + this.crackTotalArea);
      System.out.println("************************************************************************************"); 
    } */
    return elemCrackArea;
  }
  
  public IVector getCohesiveFforTesting(Element e, IVector globalDisplacementJump) throws Exception {
    SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    ListIterator<String> keysIt = keys.listIterator();
    while (keysIt.hasNext()) {
      String key = keysIt.next();
      ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(key).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IPoint3d pLocal = new IPoint3d(representation.getNaturalcoords().getCsi1(), representation.getNaturalcoords().getCsi2(), representation.getNaturalcoords().getCsi3());
        Facet triangle = ((Facet) degeneration.getMeshFreeValues().get("DG_TRIANGULAR_FACET"));
        IVector triangleNormalVector = triangle.getNormalVector();
        IVector triangleConormalVector = triangle.getConormalVector();
        IVector triangleTangentVector = triangle.getTangentVector();
        double iPglobalX = representation.getCartesianCoords().getX();
        double iPglobalY = representation.getCartesianCoords().getY();
        double iPglobalZ = representation.getCartesianCoords().getZ();
        double r = 0;
        int phiCCWAboveFactor = 1;
        if (sD != null) {
          r = sD.getGeometryHandler().getROfPoint(new Point_3(iPglobalX, iPglobalY, iPglobalZ));
          phiCCWAboveFactor = (int) sD.getPhiCCWAboveFactor();
        }
     
        //IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(pLocal, r, phiCCWAboveFactor);
        //IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnSurfaceDiscontinuity3(pLocal, r);

        if (((GFemElement) e).getElm().getLabel().equals("E3")) {
          System.out.println("DISPLACEMENT JUMP ON ELEMENT " + ((GFemElement) e).getElm().getLabel() + " IS: " + globalDisplacementJump.norm());
        }

        /////////////////////////////////////////////////////////////
        if (globalDisplacementJump.dot(triangleNormalVector) < 0) {
          globalDisplacementJump.negate();
        } 
        if (sD != null) {
          sD.addDisplacementJumpList(globalDisplacementJump);
          sD.addIntegrationPointsList(representation.getCartesianCoords());
        } 
        ////////////////////////////////////////////////////////////

        IMatrix rotation = new IMatrix(3, 3);
        rotation.setRow(0, triangleNormalVector);
        rotation.setRow(2, triangleConormalVector);
        rotation.setRow(1, triangleTangentVector);

        IVector tGlobal = null;
        CohesiveCrackConstModel cm = (CohesiveCrackConstModel) representation.getCm();
        if (cm instanceof CohesiveCrackConstitutiveModel3D_Wells_Sluys) {
          tGlobal = this.getGlobalCohesiveForcesVector2(globalDisplacementJump, rotation, degeneration);
        } else {
          tGlobal = this.getGlobalCohesiveForcesVector(globalDisplacementJump, triangleNormalVector, degeneration);
        }   

        //IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector shapeFunction = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        //////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// 
        //IMatrix shapeOnCrack = ((EnrichedShape3D) e.getShape()).getStandardShapeFunction(naturalCoords, e);
        ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

        //IMatrix nCrack = e.getAnalysisModel().getStateVariablesOperator(null, shapeOnCrack, null);
        IMatrix nCrack = e.getAnalysisModel().getGeometricOperator(shapeFunction);

        IVector f = new IVector(numberOfDegreesOfFreedom);
        nCrack.transpose();
        f.mul(nCrack, tGlobal); 
        double weight2D = degeneration.getRepresentation().getWeight();
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        f.scale(weight2D * integrationFactor);
        internalForce.add(f);
      }
    }
    return internalForce;
  }

}

