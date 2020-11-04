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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModel3D;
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
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3DforCohesiveCracks;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichmentForTetrahedron3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape3D;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import CGAL.Kernel.Point_3;

/**
 * A class defining a parametric physically non-linear solid mech problem driver for crack surfaces.
 * @author Kelson Wolff
 * @since September 2020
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
public class GFemPhysicallyNonLinearForCrackSurface extends GFemParametric {
  
  private static final long serialVersionUID = 1L;
  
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

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      gns = ((GFemElement) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IPoint3d pLocal = new IPoint3d(representation.getNaturalcoords().getCsi1(), representation.getNaturalcoords().getCsi2(), representation.getNaturalcoords().getCsi3());
        Facet triangle = ((Facet) degeneration.getMeshFreeValues().get("DG_TRIANGULAR_FACET"));
        IVector triangleNormalVector = triangle.getNormalVector();
        
        double iPglobalX = representation.getCartesianCoords().getX();
        double iPglobalY = representation.getCartesianCoords().getY();
        double iPglobalZ = representation.getCartesianCoords().getZ();
        SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
        double r = sD.getGeometryHandler().getROfPoint(new Point_3(iPglobalX, iPglobalY, iPglobalZ));
        
        IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnSurfaceDiscontinuity(pLocal, r);
        if (globalDisplacementJump.dot(triangleNormalVector) < 0) {
          //System.out.println("PAY ATTENTION! The GLOBAL triangle normal vector was multiplied by -1");
          triangleNormalVector.scale(-1.0);
        }
        IMatrix cLocal = ((CohesiveCrackConstitutiveModel3D) representation.getCm()).mountC(e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
        IMatrix cGlobal = this.getGlobalTangentConstitutiveMatrixForCohesiveLaw(globalDisplacementJump, triangleNormalVector, cLocal, degeneration);
        IMatrix localDerivates = ((EnrichedShape3D) e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix);

        IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);
        
        

        /*PointValues dofLabels;
        int column_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          List<Integer> m_Poly = new ArrayList<Integer>();
          List<Integer> m_Sign = new ArrayList<Integer>();
          List<Integer> m_Branch = new ArrayList<Integer>();
          List<Integer> m_Blend = new ArrayList<Integer>();
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).startsWith("Poly")) {
              m_Poly.add(column_Index);
            } else if (dofLabels.getStringPointValue(k).startsWith("Sign")) {
              m_Sign.add(column_Index);
            } else if (dofLabels.getStringPointValue(k).startsWith("Branch")) {
              m_Branch.add(column_Index);
            } else if (dofLabels.getStringPointValue(k).startsWith("Blend")) {
              m_Blend.add(column_Index);
            }
            column_Index++;
          }
          if (!m_Poly.isEmpty()) {
            int p_Poly = 0;
            int last_m_Poly_Index = m_Poly.get(m_Poly.size() - 1);
            for (int k = m_Poly.get(0); k <= last_m_Poly_Index; k = k + 3) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Poly));
              nCrack.setColumn(k + 1, n.getColumn(3 * j + p_Poly));
              nCrack.setColumn(k + 2, n.getColumn(3 * j + p_Poly));
              p_Poly++;
            }
          }
          if (!m_Sign.isEmpty()) {
            int p_Sign = 0;
            int last_m_Sign_Index = m_Sign.get(m_Sign.size() - 1);
            for (int k = m_Sign.get(0); k <= last_m_Sign_Index; k++) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Sign));
              p_Sign++;
            }
          }
          if (!m_Branch.isEmpty()) {
            int p_Branch = 0;
            int last_m_Branch_Index = m_Branch.get(m_Branch.size() - 1);
            for (int k = m_Branch.get(0); k <= last_m_Branch_Index; k = k + 4) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Branch));
              nCrack.setColumn(k + 1, n.getColumn(3 * j + p_Branch));
              nCrack.setColumn(k + 2, n.getColumn(3 * j + p_Branch));
              nCrack.setColumn(k + 3, n.getColumn(3 * j + p_Branch));
              p_Branch++;
            }
          }
          if (!m_Blend.isEmpty()) {
            int p_Blend = 0;
            int last_m_Blend_Index = m_Blend.get(m_Blend.size() - 1);
            for (int k = m_Blend.get(0); k <= last_m_Blend_Index; k = k + 4) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Blend));
              nCrack.setColumn(k + 1, n.getColumn(3 * j + p_Blend));
              nCrack.setColumn(k + 2, n.getColumn(3 * j + p_Blend));
              nCrack.setColumn(k + 3, n.getColumn(3 * j + p_Blend));
              p_Blend++;
            }
          }
        }*/
        
        //////////
        /*PointValues dofLabels;
        int nCrack_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          int n_Index = 0;
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).startsWith("Sign")
                || dofLabels.getStringPointValue(k).startsWith("Branch")
                || dofLabels.getStringPointValue(k).startsWith("Blend")) {
              nCrack.setColumn(nCrack_Index, n.getColumn(n_Index + (3 * j)));
              n_Index++;
              if (n_Index == 3) {
                n_Index = 0;
              }
            }
            nCrack_Index++;
          }
        }*/
        //////////
        
        //////////
        PointValues dofLabels;
        int nCrack_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          Node node = e.getIncidence().get(j).getNode();
          dofLabels = node.getNodeValues(Node.DOF_LABELS);
          boolean nodeIsEnriched = false;
          @SuppressWarnings("unchecked")
          ListIterator<EnrichmentType> enrichmentTypes = ((ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE)).listIterator();
          while (enrichmentTypes.hasNext()) {
            EnrichmentType enrichmentType = enrichmentTypes.next();
            if (enrichmentType instanceof SignEnrichment3D 
                || enrichmentType instanceof BranchEnrichment3D
                || enrichmentType instanceof BranchEnrichment3DforCohesiveCracks) {
              nodeIsEnriched = true;
            }
          }
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (nodeIsEnriched 
                && (dofLabels.getStringPointValue(k).startsWith("Sign"))) {
              if (dofLabels.getStringPointValue(k).contains("-Dx")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(0 + (3 * j)));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dy")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(1 + (3 * j)));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dz")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(2 + (3 * j)));
              }
            }
            if (nodeIsEnriched &&
                (dofLabels.getStringPointValue(k).startsWith("Branch")
                || dofLabels.getStringPointValue(k).startsWith("Blend"))) {
              if (dofLabels.getStringPointValue(k).contains("-Dx")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(0 + (3 * j)).scale2(r));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dy")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(1 + (3 * j)).scale2(r));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dz")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(2 + (3 * j)).scale2(r));
              }
            }
            nCrack_Index++;
          }
        }
        //////////
        
        /*if ((dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
            || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
            || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
            && dofLabelsReordered.getStringPointValue(k).contains("-Dx")) {
          nCrack.setColumn(nCrack_Index, n.getColumn((3 * j))); 
        }*/
        
        //////////
        /*PointValues dofLabels;
        int nCrack_Index = 0;
        PointValues dofLabelsReordered = new StringPointValues();
        PointValues dofLabelsDx = new StringPointValues();
        PointValues dofLabelsDy = new StringPointValues();
        PointValues dofLabelsDz = new StringPointValues();
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dx")) {
              String dx = dofLabels.getStringPointValue(k);
              dofLabelsDx.addPointValue(dx);
            }
            if (dofLabels.getStringPointValue(k).contains("Dy")) {
              String dy = dofLabels.getStringPointValue(k);
              dofLabelsDy.addPointValue(dy);
            }
            if (dofLabels.getStringPointValue(k).contains("Dz")) {
              String dz = dofLabels.getStringPointValue(k);
              dofLabelsDz.addPointValue(dz);
            }
          }
          for (int k = 0; k < dofLabelsDx.getSize(); k++) {
            dofLabelsReordered.addPointValue(dofLabelsDx.getStringPointValue(k));
          }
          for (int k = 0; k < dofLabelsDy.getSize(); k++) {
            dofLabelsReordered.addPointValue(dofLabelsDy.getStringPointValue(k));
          }
          for (int k = 0; k < dofLabelsDz.getSize(); k++) {
            dofLabelsReordered.addPointValue(dofLabelsDz.getStringPointValue(k));
          }
          ((StringPointValues) dofLabelsDx).clearPointValue();
          ((StringPointValues) dofLabelsDy).clearPointValue();
          ((StringPointValues) dofLabelsDz).clearPointValue();
          
          for (int k = 0; k < dofLabelsReordered.getSize(); k++) {
            if ((dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
                && dofLabelsReordered.getStringPointValue(k).contains("-Dx")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j))); 
            }
            if ((dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
                && dofLabelsReordered.getStringPointValue(k).contains("-Dy")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 1)); 
            }
            if ((dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
                && dofLabelsReordered.getStringPointValue(k).contains("-Dz")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 2)); 
            }
            nCrack_Index++;
          }
          ((StringPointValues) dofLabelsReordered).clearPointValue();
        }*/
        //////////
        
        //////////
        /*PointValues dofLabels;
        PointValues reorderedDofLabels = new StringPointValues();
        int nCrack_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dx")) {
              reorderedDofLabels.addPointValue(dofLabels.getStringPointValue(k));
            }
          }
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dy")) {
              reorderedDofLabels.addPointValue(dofLabels.getStringPointValue(k));
            }
          }
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dz")) {
              reorderedDofLabels.addPointValue(dofLabels.getStringPointValue(k));
            }
          }
          
          for (int k = 0; k < reorderedDofLabels.getSize(); k++) {
            if (reorderedDofLabels.getStringPointValue(k).startsWith("Dx")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j))); 
            }
            if (reorderedDofLabels.getStringPointValue(k).startsWith("Dy")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 1)); 
            }
            if (reorderedDofLabels.getStringPointValue(k).startsWith("Dz")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 2)); 
            }
            nCrack_Index++;
          }
          ((StringPointValues) reorderedDofLabels).clearPointValue();
        }*/
        //////////

        IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, cGlobal.getNumCol());
        k1.mulTransposeLeft(nCrack, cGlobal);
        stiffnessMatrix.mul(k1, nCrack);
        double weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        stiffnessMatrix.setScale(weight * integrationFactor);
        finalStiffnessMatrix.add(stiffnessMatrix);
      }
    }
    
    IMatrix s = this.getS(e);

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
      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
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

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    ListIterator<String> keysIt = keys.listIterator();
    while (keysIt.hasNext()) {
      String key = keysIt.next();
      // ///////////////////////////////////////////////////////////////////////////////
      System.out.print(" " + e.getLabel() + "===> ");
      // ///////////////////////////////////////////////////////////////////////////////
      gns = ((GFemElement) e).getCracksIntegrationPoints().get(key).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        Representation representation = degeneration.getRepresentation();
        double[] naturalCoords = representation.getNaturalcoords().toDouble();
        IPoint3d pLocal = new IPoint3d(representation.getNaturalcoords().getCsi1(), representation.getNaturalcoords().getCsi2(), representation.getNaturalcoords().getCsi3());
        Facet triangle = ((Facet) degeneration.getMeshFreeValues().get("DG_TRIANGULAR_FACET"));
        //IPoint3d centroidOfTriangle = triangle.getMyCentroid();
        IVector triangleNormalVector = triangle.getNormalVector();
        // ////////////////////////////////////////////////////////////////////////////////////////
        System.out.print(" " + degeneration.getLabel() + "=" + "  ");
        // //////////////////////////////////////////////////////////////////////////////////////// 
        
        double iPglobalX = representation.getCartesianCoords().getX();
        double iPglobalY = representation.getCartesianCoords().getY();
        double iPglobalZ = representation.getCartesianCoords().getZ();
        SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
        double r = sD.getGeometryHandler().getROfPoint(new Point_3(iPglobalX, iPglobalY, iPglobalZ));
        
        IVector globalDisplacementJump = ((GFemElement) e).getGlobalDisplacementJumpOnSurfaceDiscontinuity(pLocal, r);
        if (globalDisplacementJump.dot(triangleNormalVector) < 0) {
          triangleNormalVector.scale(-1.0);
        }
        IVector tGlobal = this.getGlobalCohesiveForcesVector(globalDisplacementJump, triangleNormalVector, degeneration);
        
        IMatrix localDerivates = ((EnrichedShape3D) e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector shapeFunction = ((EnrichedShape3D) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix);

        IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);
        
        /*PointValues dofLabels;
        int column_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          List<Integer> m_Poly = new ArrayList<Integer>();
          List<Integer> m_Sign = new ArrayList<Integer>();
          List<Integer> m_Branch = new ArrayList<Integer>();
          List<Integer> m_Blend = new ArrayList<Integer>();
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).startsWith("Poly")) {
              m_Poly.add(column_Index);
            } else if (dofLabels.getStringPointValue(k).startsWith("Sign")) {
              m_Sign.add(column_Index);
            } else if (dofLabels.getStringPointValue(k).startsWith("Branch")) {
              m_Branch.add(column_Index);
            } else if (dofLabels.getStringPointValue(k).startsWith("Blend")) {
              m_Blend.add(column_Index);
            }
            column_Index++;
          }
          if (!m_Poly.isEmpty()) {
            int p_Poly = 0;
            int last_m_Poly_Index = m_Poly.get(m_Poly.size() - 1);
            for (int k = m_Poly.get(0); k <= last_m_Poly_Index; k = k + 3) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Poly));
              nCrack.setColumn(k + 1, n.getColumn(3 * j + p_Poly));
              nCrack.setColumn(k + 2, n.getColumn(3 * j + p_Poly));
              p_Poly++;
            }
          }
          if (!m_Sign.isEmpty()) {
            int p_Sign = 0;
            int last_m_Sign_Index = m_Sign.get(m_Sign.size() - 1);
            for (int k = m_Sign.get(0); k <= last_m_Sign_Index; k++) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Sign));
              p_Sign++;
            }
          }
          if (!m_Branch.isEmpty()) {
            int p_Branch = 0;
            int last_m_Branch_Index = m_Branch.get(m_Branch.size() - 1);
            for (int k = m_Branch.get(0); k <= last_m_Branch_Index; k = k + 4) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Branch));
              nCrack.setColumn(k + 1, n.getColumn(3 * j + p_Branch));
              nCrack.setColumn(k + 2, n.getColumn(3 * j + p_Branch));
              nCrack.setColumn(k + 3, n.getColumn(3 * j + p_Branch));
              p_Branch++;
            }
          }
          if (!m_Blend.isEmpty()) {
            int p_Blend = 0;
            int last_m_Blend_Index = m_Blend.get(m_Blend.size() - 1);
            for (int k = m_Blend.get(0); k <= last_m_Blend_Index; k = k + 4) {
              nCrack.setColumn(k, n.getColumn(3 * j + p_Blend));
              nCrack.setColumn(k + 1, n.getColumn(3 * j + p_Blend));
              nCrack.setColumn(k + 2, n.getColumn(3 * j + p_Blend));
              nCrack.setColumn(k + 3, n.getColumn(3 * j + p_Blend));
              p_Blend++;
            }
          }
        }*/
        
        
        
        //////////
        PointValues dofLabels;
        int nCrack_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          Node node = e.getIncidence().get(j).getNode();
          dofLabels = node.getNodeValues(Node.DOF_LABELS);
          boolean nodeIsEnriched = false;
          @SuppressWarnings("unchecked")
          ListIterator<EnrichmentType> enrichmentTypes = ((ArrayList<EnrichmentType>) node.getNodeValues().get(Node.ENRICHMENT_TYPE)).listIterator();
          while (enrichmentTypes.hasNext()) {
            EnrichmentType enrichmentType = enrichmentTypes.next();
            if (enrichmentType instanceof SignEnrichment3D 
                || enrichmentType instanceof BranchEnrichment3D
                || enrichmentType instanceof BranchEnrichment3DforCohesiveCracks) {
              nodeIsEnriched = true;
            }
          }
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (nodeIsEnriched 
                && (dofLabels.getStringPointValue(k).startsWith("Sign"))) {
              if (dofLabels.getStringPointValue(k).contains("-Dx")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(0 + (3 * j)));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dy")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(1 + (3 * j)));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dz")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(2 + (3 * j)));
              }
            }
            if (nodeIsEnriched &&
                (dofLabels.getStringPointValue(k).startsWith("Branch")
                || dofLabels.getStringPointValue(k).startsWith("Blend"))) {
              if (dofLabels.getStringPointValue(k).contains("-Dx")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(0 + (3 * j)).scale2(r));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dy")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(1 + (3 * j)).scale2(r));
              }
              if (dofLabels.getStringPointValue(k).contains("-Dz")) {
                nCrack.setColumn(nCrack_Index, n.getColumn(2 + (3 * j)).scale2(r));
              }
            }
            nCrack_Index++;
          }
        }
        //////////
        
        //////////
        /*PointValues dofLabels;
        int nCrack_Index = 0;
        PointValues dofLabelsReordered = new StringPointValues();
        PointValues dofLabelsDx = new StringPointValues();
        PointValues dofLabelsDy = new StringPointValues();
        PointValues dofLabelsDz = new StringPointValues();
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dx")) {
              String dx = dofLabels.getStringPointValue(k);
              dofLabelsDx.addPointValue(dx);
            }
            if (dofLabels.getStringPointValue(k).contains("Dy")) {
              String dy = dofLabels.getStringPointValue(k);
              dofLabelsDy.addPointValue(dy);
            }
            if (dofLabels.getStringPointValue(k).contains("Dz")) {
              String dz = dofLabels.getStringPointValue(k);
              dofLabelsDz.addPointValue(dz);
            }
          }
          for (int k = 0; k < dofLabelsDx.getSize(); k++) {
            dofLabelsReordered.addPointValue(dofLabelsDx.getStringPointValue(k));
          }
          for (int k = 0; k < dofLabelsDy.getSize(); k++) {
            dofLabelsReordered.addPointValue(dofLabelsDy.getStringPointValue(k));
          }
          for (int k = 0; k < dofLabelsDz.getSize(); k++) {
            dofLabelsReordered.addPointValue(dofLabelsDz.getStringPointValue(k));
          }
          ((StringPointValues) dofLabelsDx).clearPointValue();
          ((StringPointValues) dofLabelsDy).clearPointValue();
          ((StringPointValues) dofLabelsDz).clearPointValue();
          
          for (int k = 0; k < dofLabelsReordered.getSize(); k++) {
            if ((dofLabelsReordered.getStringPointValue(k).startsWith("Poly")
                ||dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
                && dofLabelsReordered.getStringPointValue(k).contains("-Dx")) {
              //nCrack.setColumn(nCrack_Index, n.getColumn((3 * j))); 
              nCrack.setElement(0, nCrack_Index, shapeFunction.getElement(j));
              nCrack.setElement(1, nCrack_Index, shapeFunction.getElement(j));
              nCrack.setElement(2, nCrack_Index, shapeFunction.getElement(j));
            }
            if ((dofLabelsReordered.getStringPointValue(k).startsWith("Poly")
                ||dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
                && dofLabelsReordered.getStringPointValue(k).contains("-Dy")) {
              //nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 1));
              nCrack.setElement(0, nCrack_Index, shapeFunction.getElement(j));
              nCrack.setElement(1, nCrack_Index, shapeFunction.getElement(j));
              nCrack.setElement(2, nCrack_Index, shapeFunction.getElement(j));
            }
            if ((dofLabelsReordered.getStringPointValue(k).startsWith("Poly")
                ||dofLabelsReordered.getStringPointValue(k).startsWith("Sign")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Branch")
                || dofLabelsReordered.getStringPointValue(k).startsWith("Blend"))
                && dofLabelsReordered.getStringPointValue(k).contains("-Dz")) {
              //nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 2)); 
              nCrack.setElement(0, nCrack_Index, shapeFunction.getElement(j));
              nCrack.setElement(1, nCrack_Index, shapeFunction.getElement(j));
              nCrack.setElement(2, nCrack_Index, shapeFunction.getElement(j));
            }
            nCrack_Index++;
          }
          ((StringPointValues) dofLabelsReordered).clearPointValue();
        }*/
        //////////
        
        //////////
        /*PointValues dofLabels;
        PointValues reorderedDofLabels = new StringPointValues();
        int nCrack_Index = 0;
        for (int j = 0; j < e.getIncidence().size(); j++) {
          dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dx")) {
              reorderedDofLabels.addPointValue(dofLabels.getStringPointValue(k));
            }
          }
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dy")) {
              reorderedDofLabels.addPointValue(dofLabels.getStringPointValue(k));
            }
          }
          for (int k = 0; k < dofLabels.getSize(); k++) {
            if (dofLabels.getStringPointValue(k).contains("Dz")) {
              reorderedDofLabels.addPointValue(dofLabels.getStringPointValue(k));
            }
          }
          
          for (int k = 0; k < reorderedDofLabels.getSize(); k++) {
            if (reorderedDofLabels.getStringPointValue(k).startsWith("Dx")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j))); 
            }
            if (reorderedDofLabels.getStringPointValue(k).startsWith("Dy")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 1)); 
            }
            if (reorderedDofLabels.getStringPointValue(k).startsWith("Dz")) {
              nCrack.setColumn(nCrack_Index, n.getColumn((3 * j) + 2)); 
            }
            nCrack_Index++;
          }
          ((StringPointValues) reorderedDofLabels).clearPointValue();
        }*/
        //////////
        
        IVector f = new IVector(numberOfDegreesOfFreedom);
        nCrack.transpose();
        f.mul(nCrack, tGlobal);
        double weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        f.scale(weight * integrationFactor);
        internalForce.add(f);
      }
      // ////////////////////////////////////////////////////////////////////////////////////////
      System.out.print("\n");
      System.out.println();
      // ////////////////////////////////////////////////////////////////////////////////////////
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
    
    boolean isWithCrackSliding = false;
    double tolerance = 1.0e-8;
    double test = 1.0 - (Math.abs(w_n / vector_u.norm()));
    if (test > tolerance) {
      isWithCrackSliding = true;
    }
    
    if (!isWithCrackSliding) {
      double delta_t_n_w_n = matrix_C_ns.getElement(0, 0);
      matrix_C = new IMatrix(3, 3);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          matrix_C.setElement(i, j, vector_n_d.getElement(i) * vector_n_d.getElement(j));
        }
      }
      matrix_C.scale(delta_t_n_w_n);
    } else {
      // normal crack opening vector
      IVector vector_w_n = vector_n_d.scale2(w_n);
      // sliding crack opening vector
      IVector vector_w_s = vector_u.add2(vector_w_n.scale2(-1.0)); 
      // unit vector in the sliding direction
      double norm_vector_w_s = vector_w_s.norm();
      IVector vector_s_d = vector_w_s.scale2(1.0 / norm_vector_w_s);
      // magnitude of the sliding part of the crack opening vector_u
      double w_s = vector_s_d.dot(vector_u);
      // vector r_d
      IVector vector_r_d = vector_n_d.cross(vector_s_d);
      
      // normal and sliding parts of the crack opening vector
      /*IVector vector_wn_ws = new IVector(2);
      vector_wn_ws.setElement(0, w_n);
      vector_wn_ws.setElement(1, w_s);*/
      // normal and shear cohesive forces vector in local coordinate system: vector_t_ns
      /*IVector vector_t_ns = ((CohesiveCrackConstitutiveModel3D) repr.getCm()).mountDualInternalVariableVector(vector_wn_ws, dg.getRepresentation().getAnalysisModel(), 
          dg.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());*/
      IVector vector_t_ns = ((CohesiveCrackConstitutiveModel3D) repr.getCm()).getLocalCohesiveForces(repr.getConstitutiveVariables());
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
    }
    
    return matrix_C;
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
  private IVector getGlobalCohesiveForcesVector(IVector vector_u, IVector vector_n_d, Degeneration dg) {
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
    IVector vector_s_d = vector_w_s.scale2(1.0 / norm_vector_w_s);
    // magnitude of the sliding part of the crack opening vector_u
    double w_s = vector_s_d.dot(vector_u);
    
    Representation repr = dg.getRepresentation();
    // normal and sliding parts of the crack opening vector
    IVector vector_wn_ws = new IVector(2);
    vector_wn_ws.setElement(0, w_n);
    vector_wn_ws.setElement(1, w_s);
    // normal and shear cohesive forces vector in local coordinate system: vector_t_ns
    IVector vector_t_ns = ((CohesiveCrackConstitutiveModel3D) repr.getCm()).mountDualInternalVariableVector(vector_wn_ws, dg.getRepresentation().getAnalysisModel(), 
        dg.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    
    boolean isWithCrackSliding = false;
    double tolerance = 1.0e-8;
    double test = 1.0 - (Math.abs(w_n / vector_u.norm()));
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
  public IMatrix getS(Element e) throws Exception {
    IMatrix sFinal = new IMatrix(1, e.getNumberOfDegreesOfFreedom());
    sFinal.setZero();
    if (e.getElementValues().containsKey("CRACK_TIP_POINTS")) {
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
      EnrichedShape3D shape = (EnrichedShape3D) e.getShape();
      Degeneration dg = e.getDegenerations().get(0);
      SurfaceDiscontinuityByGfem  sD = (SurfaceDiscontinuityByGfem) e.getElementValues("mSurfaceDiscontinuity");
      List<Point_3> crackTipPoints = ((List<Point_3>) e.getElementValues("CRACK_TIP_POINTS"));
      ListIterator<Point_3> pointsList = crackTipPoints.listIterator();
      IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
      int n = 0;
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
        IVector normal = nearestVertex.getNormalVector();
        double nx = normal.getElement(0);
        double ny = normal.getElement(1);
        double nz = normal.getElement(2);
        IMatrix matrixM = new IMatrix(6, 1);
        matrixM.setElement(0, 0, Math.pow(nx, 2.0));
        matrixM.setElement(1, 0, Math.pow(ny, 2.0));
        matrixM.setElement(2, 0, Math.pow(nz, 2.0));
        matrixM.setElement(3, 0, 2.0 * ny * nz);
        matrixM.setElement(4, 0, 2.0 * nx * nz);
        matrixM.setElement(5, 0, 2.0 * nx * ny);
        
        IMatrix shapeFunction = shape.getShapeFunction(localPoint, e);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(localPoint, e);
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
        sFinal.scale(1.0 / n);
      }
    }
    return sFinal;
  }

}
