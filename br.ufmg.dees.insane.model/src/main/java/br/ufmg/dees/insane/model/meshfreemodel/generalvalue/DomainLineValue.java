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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.LineValue;
import br.ufmg.dees.insane.analysismodel.ValueAnalysisModel;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.L4;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.UnidimensionalIntCell;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a generic value distributed onto a line.
 * @author Lapo Gori
 * @since april 2017
 *
 */
public class DomainLineValue extends DomainValue {

  @Override
  public void init(AnalysisModel am) {
    
    //The number of vertices of this line
    int numberOfVertices = this.getValue().size();
    
    //Create a new unidimensional cell
    this.setIntCell(new UnidimensionalIntCell()); 
    
    //Setting the incidence of the cell
    ListIterator<PointValue> pointValues = this.getValue().listIterator();
    while (pointValues.hasNext()) {
      this.getIntCell().addVertex(pointValues.next().getCoord());
    }
    
    //Setting the shape function
    switch (numberOfVertices) {
      case 2:
        this.getIntCell().setShape(new L2());
        break;
      case 3:
        this.getIntCell().setShape(new L3());
        break;
      case 4:
        this.getIntCell().setShape(new L4());
        break;
      default:
        break;
    }
    
    //Setting the analysis model and the base analysis model
    this.getIntCell().setAnalysisModel(new LineValue());
    ((ValueAnalysisModel) this.getIntCell().getAnalysisModel()).setBaseAnalysisModel(am);
    
    //Setting the integration order
    this.getIntCell().initDegenerations(this.getIntegrationOrder());
    
  }

}
