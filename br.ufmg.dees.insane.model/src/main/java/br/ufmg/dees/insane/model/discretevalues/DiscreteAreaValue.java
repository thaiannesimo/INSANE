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

package br.ufmg.dees.insane.model.discretevalues;

import br.ufmg.dees.insane.analysismodel.AreaValueAm;
import br.ufmg.dees.insane.model.femmodel.shape.Q16;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Q9;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.T6;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.QuadrilateralIntCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.TriangularIntCell;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a generic value distributed in an area.
 * 
 * @author Lapo Gori
 * @since april 2017
 *
 */
public class DiscreteAreaValue extends DiscreteFieldValue {

  /**
   * Default empty constructor.
   */
  public DiscreteAreaValue() {
    super();
  }

  /**
   * Construct an area value, set its integration cell, its point 
   * values, and its integration order.
   * @param value the point values composing this area value
   * @param integrationOrder the integration order
   */
  public DiscreteAreaValue(ArrayList<PointValue> value, int[] integrationOrder) {
    super(value, integrationOrder);
    /*
     * Creation of the integration cell, triangular or quadrilateral depending on the number of 
     * points that define the value.
     */
    switch (this.getValue().size()) {
    case 3:
      this.setIntCell(new TriangularIntCell());
      break;
    case 4:
      this.setIntCell(new QuadrilateralIntCell());  
      break;
    case 6:
      this.setIntCell(new TriangularIntCell());
      break;
    case 8:
      this.setIntCell(new QuadrilateralIntCell());
      break;
    case 9:
      this.setIntCell(new TriangularIntCell());
      break;
    case 10:
      this.setIntCell(new TriangularIntCell());
      break;
    case 16:
      this.setIntCell(new QuadrilateralIntCell());
      break;
    default:
      break;
    }
  }



  @Override
  public void init() {

    //The number of vertices of this area value
    int numberOfVertices = this.getValue().size();

    //Setting the incidence of the cell
    ListIterator<PointValue> pointValues = this.getValue().listIterator();
    int vertexCounter = 0;
    while (pointValues.hasNext()) {
    	vertexCounter++;
      this.getIntCell().addVertex(new IntegrationCellVertex(String.valueOf(vertexCounter), 
    		  pointValues.next().getCoord()));
    }

    //Setting the shape function
    switch (numberOfVertices) {
    case 3:
      this.getIntCell().setShape(new T3());
      break;
    case 4:
      this.getIntCell().setShape(new Q4());
      break;
    case 6:
      this.getIntCell().setShape(new T6());
      break;
    case 8:
      this.getIntCell().setShape(new Q8());
      break;
    case 9:
      this.getIntCell().setShape(new Q9());
      break;
    case 10:
      this.getIntCell().setShape(new T10());
      break;
    case 16:
      this.getIntCell().setShape(new Q16());
      break;
    default:
      break;
    }

    //Setting the analysis model and the base analysis model
    AreaValueAm am = new AreaValueAm();
    am.setBaseAnalysisModel(this.getBaseAnalysisModel());
    this.getIntCell().setAnalysisModel(am);

    //Init the integration cell and the degenerations
    this.getIntCell().createDegenerations(this.getIntegrationOrder());
    this.getIntCell().initDegenerations(this.getIntegrationOrder());
    //Removing the call to the init method of Degeneration? //TODO
//    ListIterator<Degeneration> degenerations = this.getIntCell().getDegenerations().listIterator();
//    Degeneration degeneration;
//    while (degenerations.hasNext()) {
//      degeneration = degenerations.next();
//      degeneration.init();
//    }



  }

}
