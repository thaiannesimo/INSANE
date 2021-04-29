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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a point integration cell. This is to be 
 * used mainly in association with the class DiscretePointValue.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class PointIntegrationCell extends IntegrationCell {



  /**
   * Default constructor.
   */
  public PointIntegrationCell() {
    super();
  }

  @Override
  public void initShape() {
  }

  @Override
  public void initDegenerations(int[] integrationOrder) {
    //A new instance of the class representation to be filled and assigned to the degeneration
    Representation representation = new Representation();
    //A new instance for the representation of natural coordinates
    INaturalCoords nc = new INaturalCoords();
    //Set the natural coordinate
    nc.setCsi1(0.0);
    //Assign the natural coordinates to the representation
    representation.setNaturalcoords(nc);
    //Set the cartesian coordinates of this representations
    //The following is necessary? TODO
    //representation.setCartesianCoords(new IPoint3d(this.getCartesianPointCoords(nc.toDouble()).getVector()));
    representation.setCartesianCoords(new IPoint3d(this.getIncidence().get(0).getPoint()));
    //Set the weight of the integration point
    representation.setWeight(1.0);
    //Set the analysis model and the constitutive model of the representation 
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getConstitutiveModel());
    //Assign the representation to a degeneration
    this.getDegenerations().get(0).setRepresentation(representation);
    this.getDegenerations().get(0).setLabel("IP-1"); 
    //Assign this integration cell to this degeneration
    this.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.INTEGRATION_CELL, this);
  }

}
