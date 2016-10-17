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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with a dual value
 * prescribed in an element.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since May 2015
 * @see Element
 * @see ElementLoad
 */
public class InitialStrainEquivalentNodalValue extends EquivalentNodalValue {

  /**
   * Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in the element
   */
  public InitialStrainEquivalentNodalValue(Element element, ElementLoad load) {
    super(element, load);
  }

  /**
   * Obtains the equivalent nodal values based on the integration of the
   * internal variable operator matrix times the constitutive matrix times the
   * initial strain vector.
   * 
   * 
   * @return A vector with the Equivalent Nodal value
   * @throws Exception
   */
  public IVector getEquivalentNodalValues() {
    Element e = super.getElement();
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector feq = new IVector(numberOfDegreesOfFreedom);
    IVector feqActiveGaussPoint = new IVector(numberOfDegreesOfFreedom);
    feq.zero();
    feqActiveGaussPoint.zero();
    Shape shape = this.getElmLoad().getShape();
    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) shape).getIntegrationPointsNaturalCoords();
    IVector integrationPointsWeights = ((NaturalCoordsShape) shape).getIntegrationPointsWeights();
    AnalysisModel analysisModel = e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix(); // ****
    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system
      IVector elementShapeFunction = e.getShape().getShapeFunction(rst, cartesianNodalCoordsMatrix);
      IMatrix matrixB = super.getInternalVariableOperatorFunctionMatrix(rst); // Está
                                                                              // utilizando
                                                                              // a
                                                                              // Degeneração0
                                                                              // para
                                                                              // obter
                                                                              // a
                                                                              // matriz
                                                                              // B
                                                                              // também.
                                                                              // //TODO:
                                                                              // Avaliar
                                                                              // a
                                                                              // aplicação
                                                                              // de
                                                                              // carregamentos
                                                                              // na
                                                                              // degeneração
      IMatrix matrixC;
      try {
        matrixC = e.getDegenerations().get(0).mountC(); // TODO: Avaliar a
                                                        // aplicação de
                                                        // carregamentos na
                                                        // degeneração
        IMatrix matrizBtransposeC = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        matrizBtransposeC.mulTransposeLeft(matrixB, matrixC);
        // Calculate the initial strain at the active Gauss Point:
        IVector initialStrain = getInitrialStrainAtLoadNaturalCoordinate(naturalCoords);
        feqActiveGaussPoint.mul(matrizBtransposeC, initialStrain);
        double intFactor = analysisModel.getIntegrationFactor(elementShapeFunction, cartesianNodalCoordsMatrix,
            e.getDegenerations().get(0).getGeometricProperties());
        double jac = this.getTransformationFactor(naturalCoords); // The
                                                                  // transformation
                                                                  // factor
                                                                  // between
                                                                  // global and
                                                                  // load
                                                                  // natural
                                                                  // system
        // if (e.getAnalysisModel() instanceof Axisymmetric) {
        // jac *= this.getAxisymmetricFactor(naturalCoords);
        // }
        if (e instanceof Tetrahedral) {
          jac = jac / 6.0;
        }
        feqActiveGaussPoint.scale(integrationPointsWeights.getElement(i) * jac * intFactor);
        feq.add(feqActiveGaussPoint);
      } catch (Exception e1) {
        // TODO Auto-generated catch block
        e1.printStackTrace();
      }
    }
    return (feq);
  }

  public double[] getLoadPointCartesianCoordinates(double[] loadNaturalCoords) {
    double[] cartesianCoordinates = this.getElementCartesianPointCoords(loadNaturalCoords);
    return cartesianCoordinates;
  }

  /**
   * 
   * @param elementNaturalCoords
   * @return
   */
  public IVector getInitialStrainAtElementNaturalCoordinate(double[] elementNaturalCoords) {
    // The source code was commented because this implementation can�t deal with
    // initial strain loads applied in a region of the element.

    // Check if the load contain the natural coordinate:
    // First, transform from element coordinate to global cartesian coordinates
    // double [] cartesianCoordinates =
    // this.getElementCartesianPointCoords(elementNaturalCoords);
    // Now check if load domain contains the cartesian point calculated above:
    // double[] loadNaturalCoordinates =
    // this.getNaturalCoords(cartesianCoordinates); //Natural coordinates in
    // load domain
    // if(loadNaturalCoordinates[0] >= -1.0 ||
    // loadNaturalCoordinates[0] <= 1.0 ||
    // loadNaturalCoordinates[1] >= -1.0 ||
    // loadNaturalCoordinates[1] <= 1.0 ||
    // loadNaturalCoordinates[2] >= -1.0 ||
    // loadNaturalCoordinates[2] <= 1.0) {
    // The point is contained by the element load domain
    // return getInitrialStrainAtLoadNaturalCoordinate(loadNaturalCoordinates);
    return getInitrialStrainAtLoadNaturalCoordinate(elementNaturalCoords);
    // }
    // else{
    // IVector nullVector = new
    // IVector(this.getElement().getAnalysisModel().getNumberOfInternalVariables());
    // return nullVector;
    // }
  }

  protected IVector getInitrialStrainAtLoadNaturalCoordinate(double[] loadNaturalCoords) {
    IVector loadApplied = this.getLoadVector(loadNaturalCoords);
    return loadApplied;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  public IVector getLoadVector(double[] naturalCoords) {
    ElementLoad elementLoad = super.getElmLoad();
    Element elem = super.getElement();

    IVector loadFunction = (elementLoad.getShape()).getShapeFunction(naturalCoords, null);
    int nloads = loadFunction.getSize();
    ArrayList<PointLoad> pointLoadList = elementLoad.getPointLoadsList();
    int nValues = pointLoadList.get(0).getSize();
    IVector t = new IVector(nValues);
    for (int i = 0; i < nValues; i++) { // for all value being interpolated
      IVector tnodal = new IVector(nloads); // for each component, stores the
      // values of all point loads
      ListIterator<PointLoad> pfs = pointLoadList.listIterator();
      int k = 0;
      while (pfs.hasNext()) {
        PointLoad pf;
        pf = pfs.next();
        tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));
        // for all point loads, puts in k position of tNi the values associated
        // with DOF i
        k++;
      }
      double ti = loadFunction.dot(tnodal);
      t.setElement(i, ti);
    }
    return t;
  }

}
