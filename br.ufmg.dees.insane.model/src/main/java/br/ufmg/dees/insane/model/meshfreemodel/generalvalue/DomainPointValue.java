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

import br.ufmg.dees.insane.analysismodel.PointValue;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.shape.L1;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.PointIntegrationCell;

/**
 * @author Lapo Gori
 * @since april 2017
 *
 */
public class DomainPointValue extends DomainValue {

  /**
   * Creates a domain point value and set its integration cell.
   */
  public DomainPointValue() {
    super();
    //Create a new unidimensional cell
    this.setIntCell(new PointIntegrationCell()); 
  }

  @Override
  public void init() {
    //Setting the incidence of the cell
    this.getIntCell().addVertex(this.getValue().get(0).getCoord());
    //Setting the shape function
    this.getIntCell().setShape(new L1());


    //Setting the analysis model and the base analysis model
    PointValue am = new PointValue();
    am.setBaseAnalysisModel(this.getBaseAnalysisModel());
    this.getIntCell().setAnalysisModel(am);


    //Init the integration cell and the degenerations
    this.getIntCell().createDegenerations(this.getIntegrationOrder());
    this.getIntCell().initDegenerations(this.getIntegrationOrder());
    ListIterator<Degeneration> degenerations = this.getIntCell().getDegenerations().listIterator();
    Degeneration degeneration;
    while (degenerations.hasNext()) {
      degeneration = degenerations.next();
      degeneration.init();
    }

  }
}
