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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement2;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearCell;
import br.ufmg.dees.insane.model.bemmodel.element.BemElementWithEmbeddedDiscontLinearDisplacements;
import br.ufmg.dees.insane.model.bemmodel.element.BemLinearElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryLine;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometrySurface;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.DomainContinuity;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**  */
public abstract class AreaMeshing {

  private ArrayList<AreaMeshingLayer> layersForElements;

  /** @return The layersForElements. */
  public ArrayList<AreaMeshingLayer> getLayersForElements() {
    return layersForElements;
  }

  /** @param layersForElements The layersForElements to be set. */
  public void setLayersForElements(ArrayList<AreaMeshingLayer> layersForElements) {
    this.layersForElements = layersForElements;
  }

  /**
   * @param model A BemModel.
   * @param surfaceGeometry An ArrayList<GeometrySurface>.
   * @param nodesinternal A boolean.
   * @param nodesactive A boolean.
   * @param elementsinternal A boolean.
   * @param elementsactive A boolean.
   */
  public static void createSurfaceMesh(Model model, ArrayList<GeometrySurface> surfaceGeometry, boolean nodesinternal,
      boolean nodesactive, boolean elementsinternal, boolean elementsactive) {

    for (int i = 0; i < surfaceGeometry.size(); i++) {
      GeometrySurface s = surfaceGeometry.get(i);
      s.getSurfaceAreaMeshing().createSurfaceMesh(model, s, nodesinternal, nodesactive, elementsinternal,
          elementsactive);
    }

  }

  /**
   * @param model A BemModel.
   * @param surfaceGeometry An ArrayList<GeometrySurface>.
   * @param nodesinternal A boolean.
   * @param nodesactive A boolean.
   * @param elementsinternal A boolean.
   * @param elementsactive A boolean.
   */
  public abstract void createSurfaceMesh(Model model, GeometrySurface surfaceGeometry, boolean nodesinternal,
      boolean nodesactive, boolean elementsinternal, boolean elementsactive);

  /**
   * @param model A BemModel.
   * @param surfaceGeometry An ArrayList<GeometrySurface>.
   * @param internal A boolean.
   * @param active A boolean.
   * @param previousRow A CellMeshingLayer.
   * @param row A CellMeshingLayer.
   */
  protected static void createElementsForGivenRow(Model model, GeometrySurface surfaceGeometry, boolean internal,
      boolean active, AreaMeshingLayer previousRow, AreaMeshingLayer row) {

    String elementType = Shapes.get2DElementType(surfaceGeometry.getElementType());

    String elementGeometry = Shapes.get2DElementGeometry(surfaceGeometry.getElementGeometry());

    Shape shape = Shapes.getShapeForMeshGeneration(Shapes.SURFACE, elementType, elementGeometry, model);

    int elementsCount = model.getElementsList().size();

    int aux = 0;
    if (!row.hasOpenSides()) {
      aux = 1;
    }
    int b = (2 * row.getNodesList().size() + aux - 1) / 3;

    int numberOfElements = 0;
    if (elementType.equals(Shapes.LINEAR) 
        || elementType.equals(Shapes.CONSTANT)
        || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT) 
        || elementType.equals(Shapes.CONSTANT2)
        || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS)
        || elementType.equals(Shapes.LINEAR_CELL)
        || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL)) {
      numberOfElements = previousRow.getNodesList().size() - 1;
    }
    if (elementType.equals(Shapes.QUADRATIC)) {
      numberOfElements = (b - 1) / 2;
    }

    for (Integer j = 0; j < numberOfElements + aux; j++) {

      Element e = null;
      Element e1 = null;
      Element e2 = null;
      Element e3 = null;

      if (model instanceof BemModel) {
        e = new BemElement();
        e1 = new BemElement();
        e2 = new BemElement();
        e3 = new BemElement();
      }
      if (elementType.equals(Shapes.CONSTANT)) {
        e = new BemConstantElement();
        e1 = new BemConstantElement();
        e2 = new BemConstantElement();
        e3 = new BemConstantElement();
      }
      if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT)) {
        e = new BemElementWithEmbeddedDiscont();
        e1 = new BemElementWithEmbeddedDiscont();
        e2 = new BemElementWithEmbeddedDiscont();
        e3 = new BemElementWithEmbeddedDiscont();
      }
      if (elementType.equals(Shapes.CONSTANT2)) {
        e = new BemConstantElement2();
        e1 = new BemConstantElement2();
        e2 = new BemConstantElement2();
        e3 = new BemConstantElement2();
      }
      if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS)) {
        e = new BemElementWithEmbeddedDiscontLinearDisplacements();
        e1 = new BemElementWithEmbeddedDiscontLinearDisplacements();
        e2 = new BemElementWithEmbeddedDiscontLinearDisplacements();
        e3 = new BemElementWithEmbeddedDiscontLinearDisplacements();
      }
      if (elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL)) {
        e = new BemElementWithEmbeddedDiscontLinearCell();
        e1 = new BemElementWithEmbeddedDiscontLinearCell();
        e2 = new BemElementWithEmbeddedDiscontLinearCell();
        e3 = new BemElementWithEmbeddedDiscontLinearCell();
      }
      if (elementType.equals(Shapes.LINEAR_CELL)) {
        e = new BemLinearElement();
        e1 = new BemLinearElement();
        e2 = new BemLinearElement();
        e3 = new BemLinearElement();
      }

      if (model instanceof FemModel && elementGeometry.equals(Shapes.QUADRILATERAL)) {
        e = new Quadrilateral();
      }
      if (model instanceof FemModel && elementGeometry.equals(Shapes.TRIANGULAR)) {
        e = new Triangular();
        e1 = new Triangular();
        e2 = new Triangular();
        e3 = new Triangular();
      }

      elementsCount++;
      e.setLabel("E" + elementsCount);

      if (j != numberOfElements) {

        if (elementType.equals(Shapes.LINEAR) 
            || elementType.equals(Shapes.CONSTANT)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT) 
            || elementType.equals(Shapes.CONSTANT2)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS)
            || elementType.equals(Shapes.LINEAR_CELL)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL)) {
          if (elementGeometry.equals(Shapes.TRIANGULAR)) {

            IPoint3d p1 = previousRow.getNodesList().get(j).getPoint();
            IPoint3d p2 = previousRow.getNodesList().get(j + 1);
            IPoint3d p3 = row.getNodesList().get(j + 1);
            IPoint3d p4 = row.getNodesList().get(j);
            Node n = createCentroidNode(model, p1, p2, p3, p4);

            e.addNode(previousRow.getNodesList().get(j));
            e.addNode(previousRow.getNodesList().get(j + 1));
            e.addNode(n);
            elementsCount++;

            e1.setLabel("E" + elementsCount);
            e1.addNode(previousRow.getNodesList().get(j + 1));
            e1.addNode(row.getNodesList().get(j + 1));
            e1.addNode(n);
            elementsCount++;

            e2.setLabel("E" + elementsCount);
            e2.addNode(row.getNodesList().get(j + 1));
            e2.addNode(row.getNodesList().get(j));
            e2.addNode(n);
            elementsCount++;

            e3.setLabel("E" + elementsCount);
            e3.addNode(row.getNodesList().get(j));
            e3.addNode(previousRow.getNodesList().get(j));
            e3.addNode(n);

          }
          if (elementGeometry.equals(Shapes.QUADRILATERAL)) {
            e.addNode(previousRow.getNodesList().get(j));
            e.addNode(previousRow.getNodesList().get(j + 1));
            e.addNode(row.getNodesList().get(j + 1));
            e.addNode(row.getNodesList().get(j));
          }
        }
        if (elementType.equals(Shapes.QUADRATIC)) {
          e.addNode(previousRow.getNodesList().get(2 * j));
          e.addNode(previousRow.getNodesList().get(2 * j + 2));
          e.addNode(row.getNodesList().get(2 * j + 2));
          e.addNode(row.getNodesList().get(2 * j));
          e.addNode(previousRow.getNodesList().get(2 * j + 1));
          e.addNode(row.getNodesList().get(b + j + 1));
          e.addNode(row.getNodesList().get(2 * j + 1));
          e.addNode(row.getNodesList().get(b + j));
        }

      } else {

        // (* Creating Last Internal Cell For Given Row if its closed. *)

        if (elementType.equals(Shapes.LINEAR) || elementType.equals(Shapes.CONSTANT)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT) || elementType.equals(Shapes.CONSTANT2)
            || elementType.equals(Shapes.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS)) {
          if (elementGeometry.equals(Shapes.TRIANGULAR)) {

            IPoint3d p1 = previousRow.getNodesList().get(j).getPoint();
            IPoint3d p2 = previousRow.getNodesList().get(0);
            IPoint3d p3 = row.getNodesList().get(0);
            IPoint3d p4 = row.getNodesList().get(j);
            Node n = createCentroidNode(model, p1, p2, p3, p4);

            e.addNode(previousRow.getNodesList().get(j));
            e.addNode(previousRow.getNodesList().get(0));
            e.addNode(n);
            elementsCount++;

            e1.setLabel("E" + elementsCount);
            e1.addNode(previousRow.getNodesList().get(0));
            e1.addNode(row.getNodesList().get(0));
            e1.addNode(n);
            elementsCount++;

            e2.setLabel("E" + elementsCount);
            e2.addNode(row.getNodesList().get(0));
            e2.addNode(row.getNodesList().get(j));
            e2.addNode(n);
            elementsCount++;

            e3.setLabel("E" + elementsCount);
            e3.addNode(row.getNodesList().get(j));
            e3.addNode(previousRow.getNodesList().get(j));
            e3.addNode(n);

          }
          if (elementGeometry.equals(Shapes.QUADRILATERAL)) {
            e.addNode(previousRow.getNodesList().get(j));
            e.addNode(previousRow.getNodesList().get(0));
            e.addNode(row.getNodesList().get(0));
            e.addNode(row.getNodesList().get(j));
          }
        }
        if (elementType.equals(Shapes.QUADRATIC)) {
          e.addNode(previousRow.getNodesList().get(2 * j));
          e.addNode(previousRow.getNodesList().get(0));
          e.addNode(row.getNodesList().get(0));
          e.addNode(row.getNodesList().get(2 * j));
          e.addNode(previousRow.getNodesList().get(2 * j + 1));
          e.addNode(row.getNodesList().get(b));
          e.addNode(row.getNodesList().get(2 * j + 1));
          e.addNode(row.getNodesList().get(b + j));
        }

      }

      e.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
      e.setAnalysisModel(model.getGlobalAnalysisModel());
      e.setProblemDriver(model.getProblemDriver());
      e.setShape(shape);
      model.add(e);
      row.add(e);
      surfaceGeometry.add(e);

      if (elementGeometry.equals(Shapes.TRIANGULAR)) {
        e1.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
        e1.setAnalysisModel(model.getGlobalAnalysisModel());
        e1.setProblemDriver(model.getProblemDriver());
        e1.setShape(shape);
        model.add(e1);
        row.add(e1);
        surfaceGeometry.add(e1);

        e2.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
        e2.setAnalysisModel(model.getGlobalAnalysisModel());
        e2.setProblemDriver(model.getProblemDriver());
        e2.setShape(shape);
        model.add(e2);
        row.add(e2);
        surfaceGeometry.add(e2);

        e3.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
        e3.setAnalysisModel(model.getGlobalAnalysisModel());
        e3.setProblemDriver(model.getProblemDriver());
        e3.setShape(shape);
        model.add(e3);
        row.add(e3);
        surfaceGeometry.add(e3);
      }

      if (model instanceof BemModel) {

        ((BemElement) e).setInternal(internal);
        ((BemElement) e).setActive(active);
        ((BemElement) e).initDefaultLambdaValues();

        if (!internal) {
          for (int k = 0; k < e.getIncidence().size(); k++) {
            HashMap<String, Object> hash = new HashMap<String, Object>();
            hash.put(ElementNode.TRACTION_PRESCRIBED,
                Mesh.getElementNodeTractionPrescriptonStatus(surfaceGeometry.displacementPrescribed()));
            e.getIncidence().get(k).setElementNodeValues(hash);
          }
        }

        if (elementGeometry.equals(Shapes.TRIANGULAR)) {
          ((BemElement) e1).setInternal(internal);
          ((BemElement) e1).setActive(active);
          ((BemElement) e1).initDefaultLambdaValues();

          ((BemElement) e2).setInternal(internal);
          ((BemElement) e2).setActive(active);
          ((BemElement) e2).initDefaultLambdaValues();

          ((BemElement) e3).setInternal(internal);
          ((BemElement) e3).setActive(active);
          ((BemElement) e3).initDefaultLambdaValues();

          if (!internal) {
            for (int k = 0; k < e1.getIncidence().size(); k++) {
              HashMap<String, Object> hash = new HashMap<String, Object>();
              hash.put(ElementNode.TRACTION_PRESCRIBED,
                  Mesh.getElementNodeTractionPrescriptonStatus(surfaceGeometry.displacementPrescribed()));
              e1.getIncidence().get(k).setElementNodeValues(hash);
            }

            for (int k = 0; k < e2.getIncidence().size(); k++) {
              HashMap<String, Object> hash = new HashMap<String, Object>();
              hash.put(ElementNode.TRACTION_PRESCRIBED,
                  Mesh.getElementNodeTractionPrescriptonStatus(surfaceGeometry.displacementPrescribed()));
              e2.getIncidence().get(k).setElementNodeValues(hash);
            }

            for (int k = 0; k < e3.getIncidence().size(); k++) {
              HashMap<String, Object> hash = new HashMap<String, Object>();
              hash.put(ElementNode.TRACTION_PRESCRIBED,
                  Mesh.getElementNodeTractionPrescriptonStatus(surfaceGeometry.displacementPrescribed()));
              e3.getIncidence().get(k).setElementNodeValues(hash);
            }
          }
        }

      }

      // Element e = null;
      // Element e1 = null;
      //
      // if (model instanceof BemModel) { e = new BemElement(); e1 = new
      // BemElement(); }
      // if (elementType.equals(Shapes.CONSTANT)) { e = new
      // BemConstantElement(); e1 = new BemConstantElement(); }
      //
      // if (model instanceof FemModel &&
      // elementGeometry.equals(Shapes.QUADRILATERAL)) { e = new
      // Quadrilateral(); }
      // if (model instanceof FemModel &&
      // elementGeometry.equals(Shapes.TRIANGULAR)) { e = new Triangular(); e1 =
      // new Triangular(); }
      //
      // elementsCount++;
      // e.setLabel("E" + elementsCount);
      //
      //
      // if (j != numberOfElements) {
      //
      // if (elementType.equals(Shapes.LINEAR) ||
      // elementType.equals(Shapes.CONSTANT)) {
      // if (elementGeometry.equals(Shapes.TRIANGULAR)) {
      // e.addNode(previousRow.getNodesList().get(j));
      // e.addNode(previousRow.getNodesList().get(j + 1));
      // e.addNode(row.getNodesList().get(j + 1));
      // elementsCount++;
      // e1.setLabel("E" + elementsCount);
      // e1.addNode(previousRow.getNodesList().get(j));
      // e1.addNode(row.getNodesList().get(j + 1));
      // e1.addNode(row.getNodesList().get(j));
      // }
      // if (elementGeometry.equals(Shapes.QUADRILATERAL)) {
      // e.addNode(previousRow.getNodesList().get(j));
      // e.addNode(previousRow.getNodesList().get(j + 1));
      // e.addNode(row.getNodesList().get(j + 1));
      // e.addNode(row.getNodesList().get(j));
      // }
      // }
      // if (elementType.equals(Shapes.QUADRATIC)) {
      // e.addNode(previousRow.getNodesList().get(2 * j));
      // e.addNode(previousRow.getNodesList().get(2 * j + 2));
      // e.addNode(row.getNodesList().get(2 * j + 2));
      // e.addNode(row.getNodesList().get(2 * j));
      // e.addNode(previousRow.getNodesList().get(2 * j + 1));
      // e.addNode(row.getNodesList().get(b + j + 1));
      // e.addNode(row.getNodesList().get(2 * j + 1));
      // e.addNode(row.getNodesList().get(b + j));
      // }
      //
      // } else {
      //
      // // (* Creating Last Internal Cell For Given Row if its closed. *)
      //
      // if (elementType.equals(Shapes.LINEAR) ||
      // elementType.equals(Shapes.CONSTANT)) {
      // if (elementGeometry.equals(Shapes.TRIANGULAR)) {
      // e.addNode(previousRow.getNodesList().get(j));
      // e.addNode(previousRow.getNodesList().get(0));
      // e.addNode(row.getNodesList().get(0));
      // elementsCount++;
      // e1.setLabel("E" + elementsCount);
      // e1.addNode(previousRow.getNodesList().get(j));
      // e1.addNode(row.getNodesList().get(0));
      // e1.addNode(row.getNodesList().get(j));
      // }
      // if (elementGeometry.equals(Shapes.QUADRILATERAL)) {
      // e.addNode(previousRow.getNodesList().get(j));
      // e.addNode(previousRow.getNodesList().get(0));
      // e.addNode(row.getNodesList().get(0));
      // e.addNode(row.getNodesList().get(j));
      // }
      // }
      // if (elementType.equals(Shapes.QUADRATIC)) {
      // e.addNode(previousRow.getNodesList().get(2 * j));
      // e.addNode(previousRow.getNodesList().get(0));
      // e.addNode(row.getNodesList().get(0));
      // e.addNode(row.getNodesList().get(2 * j));
      // e.addNode(previousRow.getNodesList().get(2 * j + 1));
      // e.addNode(row.getNodesList().get(b));
      // e.addNode(row.getNodesList().get(2 * j + 1));
      // e.addNode(row.getNodesList().get(b + j));
      // }
      //
      // }
      //
      // e.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
      // e.setAnalysisModel(model.getGlobalAnalysisModel());
      // e.setProblemDriver(model.getProblemDriver());
      // e.setShape(shape);
      // model.add(e);
      // row.add(e);
      // surfaceGeometry.add(e);
      //
      // if (elementGeometry.equals(Shapes.TRIANGULAR)) {
      // e1.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
      // e1.setAnalysisModel(model.getGlobalAnalysisModel());
      // e1.setProblemDriver(model.getProblemDriver());
      // e1.setShape(shape);
      // model.add(e1);
      // row.add(e1);
      // surfaceGeometry.add(e1);
      // }
      //
      // if (model instanceof BemModel) {
      //
      // ((BemElement) e).setInternal(internal);
      // ((BemElement) e).setActive(active);
      // ((BemElement) e).initDefaultLambdaValues();
      //
      // if (!internal) {
      // for (int k = 0; k < e.getIncidence().size(); k++) {
      // HashMap<String, Object> hash = new HashMap<String, Object>();
      // hash.put(ElementNode.TRACTION_PRESCRIBED,
      // Mesh.getElementNodeTractionPrescriptonStatus(surfaceGeometry.displacementPrescribed()));
      // e.getIncidence().get(k).setElementNodeValues(hash);
      // }
      // }
      //
      // if (elementGeometry.equals(Shapes.TRIANGULAR)) {
      // ((BemElement) e1).setInternal(internal);
      // ((BemElement) e1).setActive(active);
      // ((BemElement) e1).initDefaultLambdaValues();
      //
      // if (!internal) {
      // for (int k = 0; k < e1.getIncidence().size(); k++) {
      // HashMap<String, Object> hash = new HashMap<String, Object>();
      // hash.put(ElementNode.TRACTION_PRESCRIBED,
      // Mesh.getElementNodeTractionPrescriptonStatus(surfaceGeometry.displacementPrescribed()));
      // e1.getIncidence().get(k).setElementNodeValues(hash);
      // }
      // }
      // }
      //
      // }

      if (model instanceof FemModel) {

        PrescribedDegeneration dgn = new PrescribedDegeneration();
        dgn.setOriginalLabel("PrescribedDegeneration");
        dgn.setMaterial(model.getMaterialsList().get(0));
        // Representation rep = new
        // Representation(model.getConstitutiveModelsList().get(0), am);
        // rep.init();
        // rep.setCartesianCoords(node.getPoint());
        // rep.getCm().init(rep.getPreviousVariables(),
        // rep.getConstitutiveVariables(), am, mat);
        // dgn.setRepresentation(rep);

        e.addDegeneration(dgn);

        if (elementGeometry.equals(Shapes.TRIANGULAR)) {
          e1.addDegeneration(dgn);
        }

      }

    }

  }

  /**
   * @param initialLayer A CellMeshLayer.
   * @param finalLayer A CellMeshLayer.
   * @param nodeIndex A Integer.
   * @param rowIndex A Integer.
   * @param numberOfRows A Integer.
   * @param factor A double.
   * @return The new node coordinate.
   */
  protected static double[] getCoordsByline(AreaMeshingLayer initialLayer, AreaMeshingLayer finalLayer,
      Integer nodeIndex, Integer rowIndex, Integer numberOfRows, double factor) {

    double[] coords = new double[3];

    factor /= numberOfRows;

    int numberOfNodes = finalLayer.getNodesList().size() - 1;

    Node initialNode = initialLayer.getNodesList().get(nodeIndex);
    Node finalNode = finalLayer.getNodesList().get(numberOfNodes - nodeIndex);

    GeometryEdge g = new GeometryLine("L", initialNode.getPoint(), finalNode.getPoint());

    coords[0] = g.getXCoordAt(rowIndex / numberOfRows.doubleValue() + factor);
    coords[1] = g.getYCoordAt(rowIndex / numberOfRows.doubleValue() + factor);
    coords[2] = g.getZCoordAt(rowIndex / numberOfRows.doubleValue() + factor);

    return coords;

  }

  /**
   * @param row A CellMeshingLayer.
   * @return The sideLength.
   */
  protected double getAvgSideLengthOfARow(AreaMeshingLayer row) {

    double sideLength = 0.0;

    ArrayList<Element> rowElements = row.getElementsList();
    for (int k = 0; k < rowElements.size(); k++) {
      if (rowElements.get(k) instanceof BemElement) {
        sideLength = sideLength + ((BemElement) rowElements.get(k)).getElementLength().norm();
      }
    }

    sideLength = sideLength / rowElements.size();

    return sideLength;

  }

  /** @param model A BemModel. */
  public static void setImposedElementDiscontinuities(BemModel model) {

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_CONTINUITY)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (be.isInternal()) {
          if (be.getElementValues().get(Element.LAMBDA) != null) {
            be.getElementValues().remove(Element.LAMBDA);
            be.initDefaultLambdaValues();
          }
        }
      }
      return;
    }

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (be.isInternal()) {
          double[] lb = new double[4];
          if (be.getShape() instanceof BT3) {
            lb = new double[3];
          }
          for (int i = 0; i < lb.length; i++) {
            lb[i] = Solver.getDomainLambda();
          }
          be.getElementValues().put(Element.LAMBDA, lb);
        }
      }
      return;
    }

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_BOUNDARIES)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (be.isInternal()) {
          double[] lb = checkForBoundaryAndDefineLambdasT1(model, be);
          be.getElementValues().put(Element.LAMBDA, lb);
        }
      }
      return;
    }

    if (Solver.getDomainElementsContinuity().equals(DomainContinuity.IMPOSE_DISCONTINUITY_ONLY_IN_DOMAIN)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (be.isInternal()) {
          double[] lb = checkForBoundaryAndDefineLambdasT2(model, be);
          be.getElementValues().put(Element.LAMBDA, lb);

        }
      }
      return;
    }

    System.out.print("\nError defining domain elements discontinuities. " + "<< " + Solver.getDomainElementsContinuity()
        + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();

  }

  /**
   * @param model A BemModel.
   * @param be A BemElement.
   * @return A double[].
   */
  private static double[] checkForBoundaryAndDefineLambdasT2(BemModel model, BemElement be) {

    if (be.getShape() instanceof BQ4 || be.getShape() instanceof BQ8) {

      double[] lb = new double[4];

      for (int i = 0; i < be.getIncidence().size(); i++) {
        if (!((BemNode) be.getIncidence().get(i).getNode()).isInternal()) {
          for (int j = 0; j < lb.length; j++) {
            lb[j] = 1.0;
          }
          return lb;
        }
      }

      for (int j = 0; j < lb.length; j++) {
        lb[j] = Solver.getDomainLambda();
      }

      return lb;

    }

    if (be.getShape() instanceof BT3) {

      double[] lb = new double[3];

      for (int i = 0; i < be.getIncidence().size(); i++) {
        if (!((BemNode) be.getIncidence().get(i).getNode()).isInternal()) {
          for (int j = 0; j < lb.length; j++) {
            lb[j] = 0.0;
          }
          return lb;
        }
      }

      for (int j = 0; j < lb.length; j++) {
        lb[j] = Solver.getDomainLambda();
      }

      return lb;

    }

    return null;

  }

  /**
   * @param model A BemModel.
   * @param be A BemElement.
   * @return A double[].
   */
  private static double[] checkForBoundaryAndDefineLambdasT1(BemModel model, BemElement be) {

    if (be.getShape() instanceof BQ4) {

      double[] lb = new double[4];

      if (!((BemNode) be.getIncidence().get(3).getNode()).isInternal()
          && !((BemNode) be.getIncidence().get(0).getNode()).isInternal()) {
        lb[0] = Solver.getDomainLambda();
      } else {
        lb[0] = 1.0;
      }
      if (!((BemNode) be.getIncidence().get(1).getNode()).isInternal()
          && !((BemNode) be.getIncidence().get(2).getNode()).isInternal()) {
        lb[1] = Solver.getDomainLambda();
      } else {
        lb[1] = 1.0;
      }
      if (!((BemNode) be.getIncidence().get(0).getNode()).isInternal()
          && !((BemNode) be.getIncidence().get(1).getNode()).isInternal()) {
        lb[2] = Solver.getDomainLambda();
      } else {
        lb[2] = 1.0;
      }
      if (!((BemNode) be.getIncidence().get(2).getNode()).isInternal()
          && !((BemNode) be.getIncidence().get(3).getNode()).isInternal()) {
        lb[3] = Solver.getDomainLambda();
      } else {
        lb[3] = 1.0;
      }

      return lb;

    }

    if (be.getShape() instanceof BQ8) {

      double[] lb = new double[4];

      if (!((BemNode) be.getIncidence().get(7).getNode()).isInternal()) {
        lb[0] = Solver.getDomainLambda();
      } else {
        lb[0] = 1.0;
      }
      if (!((BemNode) be.getIncidence().get(5).getNode()).isInternal()) {
        lb[1] = Solver.getDomainLambda();
      } else {
        lb[1] = 1.0;
      }
      if (!((BemNode) be.getIncidence().get(4).getNode()).isInternal()) {
        lb[2] = Solver.getDomainLambda();
      } else {
        lb[2] = 1.0;
      }
      if (!((BemNode) be.getIncidence().get(6).getNode()).isInternal()) {
        lb[3] = Solver.getDomainLambda();
      } else {
        lb[3] = 1.0;
      }

      return lb;

    }

    if (be.getShape() instanceof BT3) {

      double[] lb = new double[3];

      int nbi = be.getNumberOfBoundaryIncidences();

      // if (nbi == 1) {
      //
      // if(!((BemNode) be.getIncidence().get(1).getNode()).isInternal() ||
      // !((BemNode) be.getIncidence().get(2).getNode()).isInternal()) { lb[0] =
      // Solver.DOMAIN_LAMBDA; } else { lb[0] = 0.0; }
      // if(!((BemNode) be.getIncidence().get(0).getNode()).isInternal() ||
      // !((BemNode) be.getIncidence().get(2).getNode()).isInternal()) { lb[1] =
      // Solver.DOMAIN_LAMBDA; } else { lb[1] = 0.0; }
      // if(!((BemNode) be.getIncidence().get(0).getNode()).isInternal() ||
      // !((BemNode) be.getIncidence().get(1).getNode()).isInternal()) { lb[2] =
      // Solver.DOMAIN_LAMBDA; } else { lb[2] = 0.0; }
      //
      // } else {
      //
      // if(!((BemNode) be.getIncidence().get(1).getNode()).isInternal() &&
      // !((BemNode) be.getIncidence().get(2).getNode()).isInternal()) { lb[0] =
      // Solver.DOMAIN_LAMBDA; } else { lb[0] = 0.0; }
      // if(!((BemNode) be.getIncidence().get(0).getNode()).isInternal() &&
      // !((BemNode) be.getIncidence().get(2).getNode()).isInternal()) { lb[1] =
      // Solver.DOMAIN_LAMBDA; } else { lb[1] = 0.0; }
      // if(!((BemNode) be.getIncidence().get(0).getNode()).isInternal() &&
      // !((BemNode) be.getIncidence().get(1).getNode()).isInternal()) { lb[2] =
      // Solver.DOMAIN_LAMBDA; } else { lb[2] = 0.0; }
      //
      // }

      if (nbi != 0) {
        for (int i = 0; i < lb.length; i++) {
          lb[i] = Solver.getDomainLambda();
        }
      }

      return lb;

    }

    System.out.print("\nError defining domain elements discontinuities. " + "<< " + Solver.getDomainElementsContinuity()
        + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();

  }

  /**
   * @param model The Model.
   * @param p1 A point.
   * @param p2 A point.
   * @param p3 A point.
   * @param p4 A point.
   * @return n A node located at the center of mass of the four points.
   */
  protected static Node createCentroidNode(Model model, IPoint3d p1, IPoint3d p2, IPoint3d p3, IPoint3d p4) {

    double coordX = p1.getX() + p2.getX() + p3.getX() + p4.getX();
    double coordY = p1.getY() + p2.getY() + p3.getY() + p4.getY();
    double coordZ = p1.getZ() + p2.getZ() + p3.getZ() + p4.getZ();

    IPoint3d p0 = new IPoint3d(coordX / 4.0, coordY / 4.0, coordZ / 4.0);

    Node n = null;

    if (model instanceof BemModel) {
      n = new BemNode();
    }

    if (model instanceof FemModel) {
      n = new Node();
    }

    int nodeNumber = model.getNodesList().size() + 1;

    n.setLabel("" + nodeNumber);
    n.setPoint(p0);
    model.add(n);
    if (model instanceof BemModel) {
      ((BemNode) n).setInternal(true);
      ((BemNode) n).setActive(true);
    }

    return n;

  }

}
