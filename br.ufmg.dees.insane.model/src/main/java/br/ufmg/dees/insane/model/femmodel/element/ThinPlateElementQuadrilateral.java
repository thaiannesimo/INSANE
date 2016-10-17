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

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;

/**
 * A class representing a thin plate element. (Used in analysis with analytical
 * integration)
 * 
 * @author Samir Silva, Roque Pitangueira, Samuel Silva Penna
 * @since 13/09/2006, last modified 24/08/2012
 */
public class ThinPlateElementQuadrilateral extends ThinPlateElement {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a ThinPlateElement.
   */
  public ThinPlateElementQuadrilateral() {

  }

  /** {@inheritDoc} */
  @Override
  public void initDegenerations() {
    int k = 1;
    IntegrationPoint ip = new GaussPoint();
    int cont = (int) Math.sqrt(this.getDegenerations().size());
    for (int i = 0; i < cont; i++) {
      for (int j = 0; j < cont; j++) {
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getCoord((cont - 1), i));
        nc.setCsi2(ip.getCoord((cont - 1), j));
        representation.setNaturalcoords(nc);
        representation.setWeight(ip.getWeight((cont - 1), i) * ip.getWeight((cont - 1), j));
        representation.setAnalysisModel(this.getAnalysisModel());
        representation.setCm(this.getConstitutiveModel());
        (this.getDegenerations().get(k - 1)).setRepresentation(representation);
        (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
        k++;
      }
    }
  }

  /** {@inheritDoc} */
  @Override
  public IVector getCartesianPointCoords(double[] point) {
    IMatrix matrixN = this.getAnalysisModel()
        .getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
    IVector pointCoords = new IVector(matrixN.getNumRow());
    pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
    return pointCoords;
  }

  /** {@inheritDoc} */
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
    LagrangeanExtrapolation2D extra = new LagrangeanExtrapolation2D(natCoords, value);
    IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i));
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }

}
