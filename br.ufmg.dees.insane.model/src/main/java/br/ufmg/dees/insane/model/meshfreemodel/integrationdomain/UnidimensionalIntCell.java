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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.numericalintegration.GaussLobattoPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

/**
 * A class representing an unidimensional integration cell.
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class UnidimensionalIntCell extends IntegrationCell {

  /**
   * An analysis model used for geometrical operations.
   */
  private Line2D geometricAnMod = new Line2D();


  @Override
  public void initShape() {
    int vertices = this.getIncidence().size();

    switch (vertices) {
      case 2:
        this.setShape(new L2());
        break;
      case 3:
        this.setShape(new L3());
        break;
      default:
        break;
    }
  }

  @Override
  public void initDegenerations(int[] integrationOrder) {
    //A counter for the number of degenerations
    int counter = 1;
    //Instance of the class IntegrationPoint
    //TODO see how to introduce also the Gauss-Lobatto integration, as in the parametric bar element
//    IntegrationPoint ip = new GaussPoint();
    IntegrationPoint ip = new GaussLobattoPoint();
    //Loop over the number of integration points
    for (int i = 0; i < integrationOrder[0]; i++) {
      //A new instance of the class representation to be filled and assigned to the degeneration
      Representation representation = new Representation();
      //A new instance for the representation of natural coordinates
      INaturalCoords nc = new INaturalCoords();
      //Set the natural coordinate
//      nc.setCsi1(ip.getCoord(integrationOrder[0] - 1, i));
      nc.setCsi1(ip.getCoord(integrationOrder[0] - 2, i));
      //Assign the natural coordinates to the representation
      representation.setNaturalcoords(nc);
      //Set the cartesian coordinates of this representations
      representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).getVector()));
      //Set the weight of the integration point
      representation.setWeight(ip.getWeight(integrationOrder[0] - 1, i));
      //Set the analysis model and the constitutive model of the representation 
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      //Assign the representation to a degeneration
      this.getDegenerations().get(counter - 1).setRepresentation(representation);
      this.getDegenerations().get(counter - 1).setLabel("IP-" + counter); 
      //Assign this integration cell to this degeneration
      this.getDegenerations().get(counter - 1).addMeshFreeValue(Degeneration.INTEGRATION_CELL, this);
      counter++;
    }
  }

  @Override
  public double getJacobianTransformation(Degeneration dg) {

    if (this.getShape() instanceof L2) {
      //Length of the integration cell
      double length = this.getIncidence().get(0).getPoint().distance(this.getIncidence().get(1).getPoint());
      return 0.5 * length;
    } else if (this.getShape() instanceof L3) {
      System.out.println("A method for treating a non straight integration cell is missing. "
          + "If this cells has more than two points but it is straight this should be work.");
      //Length of the integration cell
      double length = this.getIncidence().get(0).getPoint().distance(this.getIncidence().get(2).getPoint());
      return 0.5 * length;
    } else {
      throw new UnsupportedOperationException("Operation non supported for unidimensional cells defined by more than two vertices");
    }
  }

  @Override
  public IMatrix getLocalCartesianVerticesCoordsMatrix() {
    // TODO Auto-generated method stub
    return super.getLocalCartesianVerticesCoordsMatrix();
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    // TODO Auto-generated method stub
    return super.getTransformationMatrix(dl, cn);
  }





}
