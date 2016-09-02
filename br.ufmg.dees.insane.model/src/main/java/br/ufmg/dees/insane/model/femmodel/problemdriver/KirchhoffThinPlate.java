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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ThinPlateElement;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * Class representing KirchhoffThinPlate.
 * 
 * @author Samir Silva, Flavio Fonseca
 * @since 12/09/2006, last modified March 2008
 */
public class KirchhoffThinPlate extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "KirchhoffThinPlate";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getA(Element e) {
    IMatrix cartesianNodalCoordsMatrix = ((ThinPlateElement) e).getCartesianNodalCoordsMatrix();
    double[] propertiesArray = ((ThinPlateElement) e).getPropertiesArray();
    return ((KirchhoffPlate) e.getAnalysisModel()).getMassMatrix(cartesianNodalCoordsMatrix,
        propertiesArray);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getB(Element e) {
    IMatrix cartesianNodalCoordsMatrix = ((ThinPlateElement) e).getCartesianNodalCoordsMatrix();
    double[] propertiesArray = ((ThinPlateElement) e).getPropertiesArray();
    return ((KirchhoffPlate) e.getAnalysisModel()).getDampingMatrix(cartesianNodalCoordsMatrix,
        propertiesArray);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getC(Element e) {
    IMatrix cartesianNodalCoordsMatrix = ((ThinPlateElement) e).getCartesianNodalCoordsMatrix();
    double[] propertiesArray = ((ThinPlateElement) e).getPropertiesArray();
    return ((KirchhoffPlate) e.getAnalysisModel()).getStiffnessMatrix(cartesianNodalCoordsMatrix,
        propertiesArray);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getE(Element e) {
    // TODO Auto-generated method stub
    return new IVector(e.getNumberOfDegreesOfFreedom());
  }

  /** {@inheritDoc} */
  @Override
  public IVector getF(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Returns the centroid of the element.
   * 
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return the centroid of the element.
   */
  public IVector getCentroid(IMatrix cN) {
    IVector c = new IVector(2);
    double n = cN.getNumRow();

    double x = (cN.getElement(0, 0) + cN.getElement(1, 0)) / 2;
    double y = (cN.getElement(0, 1) + cN.getElement(1, 1)) / 2;

    double xAF = 0.0;
    double yAF = 0.0;
    double af = 0.0;

    for (int i = 0; i < (n - 1); i++) {
      double a = 0.0;
      double xo = 0.0;
      double yo = 0.0;
      double x1 = 0.0;
      double y1 = 0.0;
      double x2 = 0.0;
      double y2 = 0.0;

      x1 = cN.getElement((i + 1), 0);
      y1 = cN.getElement((i + 1), 1);
      if (i == (n - 2)) {
        x2 = cN.getElement(0, 0);
        y2 = cN.getElement(0, 1);
      } else {
        x2 = cN.getElement((i + 2), 0);
        y2 = cN.getElement((i + 2), 1);
      }

      a = 0.5 * (x * y1 + y * x2 + y2 * x1 - y1 * x2 - y * x1 - x * y2);
      xo = (x + x1 + x2) / 3;
      yo = (y + y1 + y2) / 3;

      xAF = xAF + (xo * a);
      yAF = yAF + (yo * a);
      af = af + a;
    }

    c.setElement(0, (xAF / af));
    c.setElement(1, (yAF / af));

    return c;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof KirchhoffPlate) {
      return true;
    }
    return false;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpn(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNmComplementary(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}
