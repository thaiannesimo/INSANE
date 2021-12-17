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

package br.ufmg.dees.insane.predefinedmodels.loadings;

import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BU1;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.selectors.ShapeTypeSelector;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * BemLoadings class.
 **/
public class BemLoadings {

  /**
   * applyConstantLoadOnDomain.
   * @param load A double [].
   * @param model A BemModel.
   * @param fieldLabel A String.
   */
  public static void applyConstantLoadOnDomain(double[] load, BemModel model, String fieldLabel) {

    boolean consitency = false;

    for (int i = 0; i < model.getElementsList().size(); i++) {
      BemElement c = ((BemElement) model.getElementsList().get(i));
      if (c.isInternal()) {

        double[][] loads = new double[c.getIncidence().size()][];
        for (int j = 0; j < c.getIncidence().size(); j++) {
          loads[j] = load;
        }

        intLoad(loads, c, model, fieldLabel);

        consitency = true;

      }
    }

    if (!consitency) {
      System.out.print("\nNo internal element to apply prescribed internal load. \n\n");
      throw new UnsupportedOperationException();
    }

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    if (load.length > 0) {
      s += "p" + (int) load[0];
    }
    if (load.length > 1) {
      s += "p" + (int) load[1];
    }
    if (load.length > 2) {
      s += "p" + (int) load[2];
    }
    addToModelLabel(model, s);

  }

  /**
   * applyLinearVaryingLoadOnDomain.
   * @param xvc A double[], x coordinate varying coefficient.
   * @param yvc A double[], y coordinate varying coefficient. *
   * @param zvc A double[], z coordinate varying coefficient.
   * @param cc A double[], constant coefficient.
   * @param model A BemModel.
   * @param fieldLabel A String defining the field to be applied.
   */
  public static void applyLinearVaryingLoadOnDomain(double[] xvc, double[] yvc, double[] zvc, double[] cc, BemModel model, String fieldLabel) {

    boolean consitency = false;

    for (Element e : model.getElementsList()) {
      BemElement be = (BemElement) e;

      if (be.isInternal()) {

        double[][] enloads = new double[be.getIncidence().size()][xvc.length];

        for (int i = 0; i < be.getIncidence().size(); i++) {
          IPoint3d enp = be.getIncidence().get(i).getPoint();
          for (int j = 0; j < xvc.length; j++) {
            enloads[i][j] = xvc[j] * enp.getX() + yvc[j] * enp.getY() + zvc[j] * enp.getZ() + cc[j];
          }
        }

        intLoad(enloads, be, model, fieldLabel);
        consitency = true;

      }
    }

    // ------------------------------------

    if (!consitency) {
      System.out.print("\nNo internal element to apply prescribed internal load. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * intLoad.
   * @param loads A double [][].
   * @param coords A IPoint3d[].
   * @param model A BemModel.
   * @param fieldLabel A String.
   * @param active A boolean.
   */
  public static void intLoad(double[][] loads, IPoint3d[] coords, BemModel model, String fieldLabel, boolean active) {

    if (coords.length != loads.length) {
      System.out
          .print("\nCheck model defined internal load. Size mismatch.\n" + "Number of prescribed nodal loads is different from the defined number of nodes of the current internal element. \n\n");
      throw new UnsupportedOperationException();
    }

    // ------------------------------------

    Shape shape = getLoadCellShape(model, coords.length);

    BemElement c = new BemElement();
    c.setLabel("C" + model.getNumberOfActiveAndInactiveInternalElements());
    c.setProblemDriver(model.getProblemDriver());
    c.setAnalysisModel(model.getGlobalAnalysisModel());
    c.setShape(shape);
    c.setInternal(true);
    model.add(c);

    int count = model.getNumberOfActiveAndInactiveInternalNodes();
    for (int i = 0; i < coords.length; i++) {
      count++;
      BemNode n = new BemNode(coords[i]);
      n.setLabel("L" + count);
      n.setInternal(true);
      n.setActive(active);
      c.addNode(n);
      model.add(n);
    }

    intLoad(loads, c, model, fieldLabel);

  }

  /**
   * intLoad.
   * @param loads A double [][].
   * @param c A BemElement.
   * @param model A BemModel.
   * @param fieldLabel A String.
   */
  private static void intLoad(double[][] loads, BemElement c, BemModel model, String fieldLabel) {

    c.setFieldLabel(fieldLabel);
    c.setActive(true);

    ElementLoad elmLoad = new ElementLineLoad();

    for (int i = 0; i < loads.length; i++) {
      DoublePointValues dpv = new DoublePointValues();
      for (int j = 0; j < loads[i].length; j++) {
        dpv.addPointValue(loads[i][j]);
      }
      PointLoad ptLoad = new PointLoad();
      ptLoad.setLoad(dpv);
      elmLoad.add(ptLoad);
    }

    elmLoad.initShape();
    model.getLoadingList().get(0).addLineLoad(c, elmLoad);

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    s += c.getShape().getClass().getSimpleName();
    addToModelLabel(model, s);

  }

  /**
   * getLoadCellShape.
   * @param model A BemModel.
   * @param i An int.
   * @return A shape.
   */
  private static Shape getLoadCellShape(BemModel model, int i) {

    Shape shape = null;
    switch (i) {
      case 1:
        shape = model.getShape(BU1.class.getSimpleName());
        if (shape == null) {
          shape = new BU1();
          model.add(shape);
        }
        return shape;
      case 2:
        shape = model.getShape(BL2.class.getSimpleName());
        if (shape == null) {
          shape = new BL2();
          model.add(shape);
        }
        return shape;
      case 3:
        shape = model.getShape(BL3.class.getSimpleName());
        if (shape == null) {
          shape = new BL3();
          model.add(shape);
        }
        return shape;
      case 4:
        shape = model.getShape(BQ4.class.getSimpleName());
        if (shape == null) {
          shape = new BQ4();
          model.add(shape);
        }
        return shape;
      case 8:
        shape = model.getShape(BQ8.class.getSimpleName());
        if (shape == null) {
          shape = new BQ8();
          model.add(shape);
        }
        return shape;
      default:
        System.out.print("\nUndefined load shape. \n\n");
        throw new UnsupportedOperationException();
    }

  }

  /**
   * applyConstantDisp.
   * @param dU A double[].
   * @param g A GeometryElement.
   * @param model A BemModel.
   */
  public static void applyConstantDisp(double[] dU, GeometryEdge g, BemModel model) {

    for (Node n : g.getNodesList()) {

      DoublePointValues nodalDpv = new DoublePointValues();

      for (int k = 0; k < n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().size(); k++) {
        consistencyTestForDefiningDisplacementLoad(n, k, dU[k]);
        nodalDpv.addPointValue(dU[k]);
      }

      n.setNodeValues(Node.PRE_STATE_VARIABLE, nodalDpv);

    }

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    if (dU.length > 0) {
      s += "u" + (int) dU[0];
    }
    if (dU.length > 1) {
      s += "u" + (int) dU[1];
    }
    if (dU.length > 2) {
      s += "u" + (int) dU[2];
    }
    addToModelLabel(model, s);

  }

  /**
   * applyConstantLoad.
   * @param dT A double[].
   * @param g A GeometryElement.
   * @param model A BemModel.
   */
  public static void applyConstantLoad(double[] dT, Geometry g, BemModel model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------

    ElementLoad elmLoad = new ElementLineLoad();

    DoublePointValues dpv = new DoublePointValues();
    for (int i = 0; i < dT.length; i++) {
      dpv.addPointValue(dT[i]);
    }

    int numberOfNodesPerElement = g.getElementsList().get(0).getIncidence().size();
    for (int i = 0; i < numberOfNodesPerElement; i++) {
      PointLoad ptLoadn = new PointLoad();
      ptLoadn.setLoad(dpv);
      elmLoad.add(ptLoadn);

    }

    for (int j = 0; j < g.getElementsList().size(); j++) {
      model.getLoadingList().get(0).addLineLoad(g.getElementsList().get(j), elmLoad);
    }

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    if (dT.length > 0) {
      s += "p" + (int) dT[0];
    }
    if (dT.length > 1) {
      s += "p" + (int) dT[1];
    }
    if (dT.length > 2) {
      s += "p" + (int) dT[2];
    }
    s += "at" + g.getLabel();
    addToModelLabel(model, s);

  }

  /**
   * applyConstantLoadOnEdgeLocalSystem.
   * @param dT A double[].
   * @param g A GeometryElement.
   * @param model A BemModel.
   */
  public static void applyConstantLoadOnEdgeLocalSystem(double[] dT, GeometryEdge g, BemModel model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------
    // Particular case. Attention.
    // Specific for 2D Elasticity.

    IVector local = new IVector(dT.length);
    for (int i = 0; i < dT.length; i++) {
      local.setElement(i, dT[i]);
    }

    for (int j = 0; j < g.getElementsList().size(); j++) {

      ElementLoad elmLoad = new ElementLineLoad();
      Element e = g.getElementsList().get(j);
      BemAnalysisModel am = (BemAnalysisModel) e.getAnalysisModel();

      for (int k = 0; k < e.getIncidence().size(); k++) {

        DoublePointValues nodalDpv = new DoublePointValues();

        BemNode node = (BemNode) e.getIncidence().get(k).getNode();
        ArrayList<BemElement> nodeElements = model.getNodeBoundaryElements(node);

        IVector vNormal = new IVector(local.getSize());

        if (!SolverPreDefinedModel.getShapeType1D().equals(ShapeTypeSelector.CONSTANT)) {

          if (g.getElementsList().contains(nodeElements.get(0))) {
            vNormal = vNormal.add2(nodeElements.get(0).getNodeNormal(node));
          }

        }

        if (nodeElements.size() == 2) {
          if (g.getElementsList().contains(nodeElements.get(1))) {
            vNormal = vNormal.add2(nodeElements.get(1).getNodeNormal(node));
          }
        }

        vNormal.scale(1.0 / vNormal.norm());
        IMatrix mL = am.getLocalSystemRotationLMatrix(null, null, vNormal);
        IVector global = mL.mul(local);

        for (int i = 0; i < global.getSize(); i++) {
          nodalDpv.addPointValue(global.getElement(i));
        }

        PointLoad ptLoadn = new PointLoad();
        ptLoadn.setLoad(nodalDpv);
        elmLoad.add(ptLoadn);

      }

      model.getLoadingList().get(0).addLineLoad(g.getElementsList().get(j), elmLoad);
    }

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    if (dT.length > 0) {
      s += "p" + (int) dT[0];
    }
    if (dT.length > 1) {
      s += "p" + (int) dT[1];
    }
    s += "at" + g.getLabel();
    addToModelLabel(model, s);

  }

  /**
   * applyLinearVaryingLoadOnEdge.
   * @param dTi A double[].
   * @param dTf A double[].
   * @param g A GeometryElement.
   * @param model A BemModel.
   */
  public static void applyLinearVaryingLoadOnEdge(double[] dTi, double[] dTf, GeometryEdge g, BemModel model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------

    double edgeLentgh = g.getPerimeterPart();

    for (Element e : g.getElementsList()) {

      ElementLoad elmLoad = new ElementLineLoad();

      for (ElementNode en : e.getIncidence()) {

        double eta = g.getPointLocation(en.getNode().getPoint());
        DoublePointValues dpv = new DoublePointValues();

        for (int k = 0; k < dTi.length; k++) {
          dpv.addPointValue(dTi[k] + (dTf[k] - dTi[k]) * (eta / edgeLentgh));
        }
        PointLoad ptLoadn = new PointLoad();
        ptLoadn.setLoad(dpv);
        elmLoad.add(ptLoadn);

      }

      model.getLoadingList().get(0).addLineLoad(e, elmLoad);

    }

  }

  /**
   * applyLinearVaryingDisplacementOnEdge.
   * @param dUi A double[].
   * @param dUf A double[].
   * @param g A GeometryElement.
   * @param model A BemModel.
   */
  public static void applyLinearVaryingDisplacementOnEdge(double[] dUi, double[] dUf, GeometryEdge g, BemModel model) {

    double edgeLentgh = g.getPerimeterPart();

    for (Node n : g.getNodesList()) {

      double eta = g.getPointLocation(n.getPoint());
      DoublePointValues nodalDpv = new DoublePointValues();

      for (int k = 0; k < n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().size(); k++) {

        double dU = dUi[k] + (dUf[k] - dUi[k]) * (eta / edgeLentgh);
        consistencyTestForDefiningDisplacementLoad(n, k, dU);
        nodalDpv.addPointValue(dU);

      }

      n.setNodeValues(Node.PRE_STATE_VARIABLE, nodalDpv);

    }

  }
  
  /**
   * dtractionStress.
   * @param dS A IMatrix.
   * @param elmGeo A String.
   * @param boundaryGeometry A ArrayList of GeometryElements.
   * @param model A BemModel.
   */
  public static void dtractionStress(IMatrix dS, String elmGeo, ArrayList<GeometryEdge> boundaryGeometry, BemModel model) {

    Geometry g = GeometryEdge.getGeometryEdge(elmGeo, boundaryGeometry);
    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------
    // Particular case. Attention.
    // Specific for 2D Elasticity.

    for (int j = 0; j < g.getElementsList().size(); j++) {

      ElementLoad elmLoad = new ElementLineLoad();
      Element e = g.getElementsList().get(j);

      for (int k = 0; k < e.getIncidence().size(); k++) {

        DoublePointValues nodalDpv = new DoublePointValues();

        BemNode node = (BemNode) e.getIncidence().get(k).getNode();
        ArrayList<BemElement> nodeElements = model.getNodeBoundaryElements(node);

        IVector vNormal = new IVector(2);

        if (g.getElementsList().contains(nodeElements.get(0))) {
          vNormal = vNormal.add2(nodeElements.get(0).getNodeNormal(node));
        }

        if (nodeElements.size() == 2) {
          if (g.getElementsList().contains(nodeElements.get(1))) {
            vNormal = vNormal.add2(nodeElements.get(1).getNodeNormal(node));
          }
        }

        vNormal.scale(1.0 / vNormal.norm());
        IVector traction = dS.mul(vNormal);

        for (int i = 0; i < traction.getSize(); i++) {
          nodalDpv.addPointValue(traction.getElement(i));
        }

        PointLoad ptLoadn = new PointLoad();
        ptLoadn.setLoad(nodalDpv);
        elmLoad.add(ptLoadn);

      }

      model.getLoadingList().get(0).addLineLoad(g.getElementsList().get(j), elmLoad);
    }

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    if (dS.getElement(0, 0) != 0) {
      s += "xx" + (int) dS.getElement(0, 0);
    }
    if (dS.getElement(1, 1) != 0) {
      s += "yy" + (int) dS.getElement(1, 1);
    }
    if (dS.getElement(0, 1) != 0) {
      s += "xy" + (int) dS.getElement(0, 1);
    }
    s += "at" + elmGeo;
    addToModelLabel(model, s);

  }

  /**
   * dtractionStress.
   * @param dS A IMatrix.
   * @param boundaryGeometry A ArrayList of GeometryElements.
   * @param model A BemModel.
   */
  public static void dtractionStress(IMatrix dS, ArrayList<GeometryEdge> boundaryGeometry, BemModel model) {

    for (int i = 0; i < boundaryGeometry.size(); i++) {
      BemLoadings.dtractionStress(dS, boundaryGeometry.get(i).getLabel(), boundaryGeometry, model);
    }

    // -----------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    if (dS.getElement(0, 0) != 0) {
      s += "xx" + (int) dS.getElement(0, 0);
    }
    if (dS.getElement(1, 1) != 0) {
      s += "yy" + (int) dS.getElement(1, 1);
    }
    if (dS.getElement(0, 1) != 0) {
      s += "xy" + (int) dS.getElement(0, 1);
    }
    addToModelLabel(model, s);

  }

  /**
   * consistencyTestForDefiningTractionLoad.
   * @param bpv A BooleanPointValues.
   */
  private static void consistencyTestForDefiningTractionLoad(BooleanPointValues bpv) {

    if (bpv == Mesh.BPV_T | bpv == Mesh.BPV_TT || bpv == Mesh.BPV_TTT) {

      System.out
          .print("\nCheck model's boundary conditions definitions. \n" + "Currently trying to prescribe displacement values and tractions at the same \n" + "geometric element at the same time. \n\n");

      throw new UnsupportedOperationException();
    }

  }

  /**
   * consistencyTestForDefiningDisplacementLoad.
   * @param n A Node.
   * @param k A int.
   * @param dU A double.
   */
  private static void consistencyTestForDefiningDisplacementLoad(Node n, int k, double dU) {

    if (dU != 0. && !n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().get(k)) {
      System.out
          .print("\nCheck model's boundary conditions definitions. \n" + "Currently trying to prescribe displacement values and tractions at the same \n" + "geometric element at the same time. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * setUpLoadingObjects.
   * @param model A BemModel.
   **/
  public static void setUpLoadingObjects(BemModel model) {

    ScalarFunction scalarFunction = new ConstantFunction();
    scalarFunction.setLabel("Constant");
    scalarFunction.setAmplitude(1.0);
    model.add(scalarFunction);

    LoadCase loadCase = new LoadCase();
    loadCase.setLabel("L1");
    loadCase.setIsIncremental(false);
    loadCase.setScalarFunction(scalarFunction);

    LoadCombination loadComb = new LoadCombination();
    loadComb.setLabel("LComb1");
    loadComb.add(loadCase);
    model.add(loadComb);

    FemLoading load = new FemLoading();
    load.setLabel("L1");
    model.add(load);

  }

  /**
   * addToModelLabel.
   * @param model A BemModel.
   * @param s A String.
   */
  private static void addToModelLabel(BemModel model, String s) {

    if (SolverPreDefinedModel.getFolderWithLoadParameters()) {
      String l = model.getLabel();
      model.setLabel(l + "_" + s);
    }

  }

  
  
  
  
  
  /**
   * applyConstantLoad at a surface in 3D model.
   * @param load A double.
   * @param g A GeometryElement of surface.
   * @param model A BemModel.
   */
  public static void applyConstantLoadOnSurfaceNormalDirection(double load, Geometry g, BemModel model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------
    // Particular case. Attention.
    // Specific for 3D.
    
    
    for (int i = 0; i < g.getElementsList().size(); i++) {

      ElementLoad elmLoad = new ElementLineLoad();
      Element e = g.getElementsList().get(i);
      
      for (int j = 0; j < e.getIncidence().size(); j++) {

        DoublePointValues nodalDpv = new DoublePointValues();
        BemNode node = (BemNode) e.getIncidence().get(j).getNode();
        ArrayList<BemElement> nodeElements = model.getNodeBoundaryElements(node);
        IVector vNormal = new IVector(3);

        for (int j1 = 0; j1 < g.getElementsList().size(); j1++) {
          for (int j2 = 0; j2 < nodeElements.size(); j2++) {
            if (nodeElements.get(j2).equals(g.getElementsList().get(j1))) {
              vNormal = vNormal.add2(nodeElements.get(j2).getNodeNormal(node));
            }
          }
        }
        vNormal.scale(1.0 / vNormal.norm());
        IVector vLoad =  vNormal.scaleVector(load);
        for (int k = 0; k < vLoad.getSize(); k++) {
          nodalDpv.addPointValue(vLoad.getElement(k));
        }
        PointLoad ptLoadn = new PointLoad();
        ptLoadn.setLoad(nodalDpv);
        elmLoad.add(ptLoadn);
      }

      model.getLoadingList().get(0).addLineLoad(g.getElementsList().get(i), elmLoad);
    
    }

    // ------------------------------------

    String s = Thread.currentThread().getStackTrace()[1].getMethodName();
    s += "p" + load + "at" + g.getLabel();
    addToModelLabel(model, s);

  }

  
  
  
  
  
}