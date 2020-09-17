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

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;
import br.ufmg.dees.insane.predefinedmodels.meshing.Shapes;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.HashMap;

/**
 * FemLoadings class.
 **/
public class FemLoadings {

  /**
   * applyConstantLoadOnEdge.
   * @param dT A double[].
   * @param g A GeometryElement.
   * @param model A Model.
   */
  public static void applyConstantLoadOnEdge(double[] dT, GeometryEdge g, Model model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------

    double[] resultantLoadPerElement = new double[dT.length];

    for (int i = 0; i < dT.length; i++) {
      resultantLoadPerElement[i] = dT[i] * (g.getPerimeterPart() / g.getElementsList().size());
    }

    HashMap<Node, PointValues> pointValues = model.getLoadingList().get(0).getNodalValues();
    if (pointValues == null) {
      pointValues = new HashMap<Node, PointValues>();
    }

    for (Element e : g.getElementsList()) {
      for (int k = 0; k < e.getIncidence().size(); k++) {
        Node n = e.getIncidence().get(k).getNode();

        PointValues pv = pointValues.get(n);

        if (pv == null) {
          pv = new DoublePointValues();
          for (int j = 0; j < resultantLoadPerElement.length; j++) {
            pv.addPointValue(0.);
          }
        }

        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.LINEAR)) {
          for (int j = 0; j < pv.getSize(); j++) {
            pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + resultantLoadPerElement[j] * (1. / 2.));
          }
        }

        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.QUADRATIC)) {
          for (int j = 0; j < pv.getSize(); j++) {
            if (k == 0 || k == 1) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + resultantLoadPerElement[j] * (1. / 6.));
            }
            if (k == 2) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + resultantLoadPerElement[j] * (2. / 3.));
            }
          }
        }

        pointValues.put(n, pv);

      }
    }

    model.getLoadingList().get(0).setNodalValues(pointValues);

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
   * @param model A Model.
   */
  public static void applyConstantLoadOnEdgeLocalSystem(double[] dT, GeometryEdge g, Model model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------
    // Particular case. Attention.
    // Specific for 2D Elasticity.

    HashMap<Node, PointValues> pointValues = model.getLoadingList().get(0).getNodalValues();
    if (pointValues == null) {
      pointValues = new HashMap<Node, PointValues>();
    }

    double elementsLentgh = g.getPerimeterPart() / g.getElementsList().size();

    IVector localResultant = new IVector(dT.length);
    for (int k = 0; k < dT.length; k++) {
      localResultant.setElement(k, dT[k] * elementsLentgh);
    }

    for (Element e : g.getElementsList()) {
      for (int k = 0; k < e.getIncidence().size(); k++) {
        ElementNode en = e.getIncidence().get(k);

        IVector vNormal = ((BemElement) e).getNodeNormal(en.getNode());
        IMatrix mL = (new BemPlaneStress()).getLocalSystemRotationLMatrix(null, null, vNormal);
        IVector globalResultant = mL.mul(localResultant);

        PointValues pv = pointValues.get(en.getNode());

        if (pv == null) {
          pv = new DoublePointValues();
          for (int j = 0; j < globalResultant.getSize(); j++) {
            pv.addPointValue(0.);
          }
        }

        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.LINEAR)) {
          for (int j = 0; j < pv.getSize(); j++) {
            pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + globalResultant.getElement(j) * (1. / 2.));
          }
        }

        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.QUADRATIC)) {
          for (int j = 0; j < pv.getSize(); j++) {
            if (k == 0 || k == 1) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + globalResultant.getElement(j) * (1. / 6.));
            }
            if (k == 2) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + globalResultant.getElement(j) * (2. / 3.));
            }
          }
        }

        pointValues.put(en.getNode(), pv);

      }
    }

    model.getLoadingList().get(0).setNodalValues(pointValues);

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
   * @param model A Model.
   */
  public static void applyLinearVaryingLoadOnEdge(double[] dTi, double[] dTf, GeometryEdge g, Model model) {

    consistencyTestForDefiningTractionLoad(g.displacementPrescribed());

    // ------------------------------------

    HashMap<Node, PointValues> pointValues = model.getLoadingList().get(0).getNodalValues();
    if (pointValues == null) {
      pointValues = new HashMap<Node, PointValues>();
    }

    double edgeLentgh = g.getPerimeterPart();
    double elementsLentgh = edgeLentgh / g.getElementsList().size();

    for (Element e : g.getElementsList()) {

      double etai = g.getPointLocation(e.getIncidence().get(0)) / edgeLentgh;
      double etaf = g.getPointLocation(e.getIncidence().get(1)) / edgeLentgh;

      double[] eTi = new double[dTi.length];
      double[] eTf = new double[dTf.length];

      for (int k = 0; k < dTi.length; k++) {
        eTi[k] = (dTi[k] + (dTf[k] - dTi[k]) * (etai));
      }
      for (int k = 0; k < dTf.length; k++) {
        eTf[k] = (dTi[k] + (dTf[k] - dTi[k]) * (etaf));
      }

      for (int k = 0; k < e.getIncidence().size(); k++) {
        Node n = e.getIncidence().get(k).getNode();

        PointValues pv = pointValues.get(n);

        if (pv == null) {
          pv = new DoublePointValues();
          for (int j = 0; j < dTi.length; j++) {
            pv.addPointValue(0.);
          }
        }

        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.LINEAR)) {
          for (int j = 0; j < pv.getSize(); j++) {
            if (k == 0) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + (eTf[j] + 2. * eTi[j]) * (1. / 6.) * elementsLentgh);
            }
            if (k == 1) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + (2. * eTf[j] + eTi[j]) * (1. / 6.) * elementsLentgh);
            }
          }
        }

        if (Shapes.get2DElementType(g.getElementType()).equals(Shapes.QUADRATIC)) {
          for (int j = 0; j < pv.getSize(); j++) {
            if (k == 0) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + (eTi[j]) * (1. / 6.) * elementsLentgh);
            }
            if (k == 1) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + (eTf[j]) * (1. / 6.) * elementsLentgh);
            }
            if (k == 2) {
              pv.setPointValueAsDouble(j, pv.getDoublePointValue(j) + (eTf[j] + eTi[j]) * (1. / 3.) * elementsLentgh);
            }
          }
        }

        pointValues.put(n, pv);

      }

    }

    model.getLoadingList().get(0).setNodalValues(pointValues);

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
   * setUpLoadingObjects.
   * @param model A BemModel.
   **/
  public static void setUpLoadingObjects(Model model) {

    ScalarFunction scalarFunction = new ConstantFunction();
    scalarFunction.setLabel("Constant");
    scalarFunction.setAmplitude(1.0);
    model.add(scalarFunction);

    LoadCase loadCase = new LoadCase();
    loadCase.setLabel("L1");
    loadCase.setIsIncremental(true);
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
  private static void addToModelLabel(Model model, String s) {

    if (SolverPreDefinedModel.getFolderWithLoadParameters()) {
      String l = model.getLabel();
      model.setLabel(l + "_" + s);
    }

  }

}