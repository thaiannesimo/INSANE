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

package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.modeldatamanager.ElementCloudDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NodalDuplicationDataManager;

import java.io.Serializable;

/**
 * A class representing a NonLocal FEM model.
 * @author Samuel Silva Penna
 * @since October 2010, (13/10/2010)
 * @see FemModel
 **/

public class DiscreteCrackFemModel extends FemModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private ElementCloudDataManager elementCloud;
  private NodalDuplicationDataManager nodalDuplication;

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    // initializing the model
    super.init();
    // calculating the elements barycenter and which node belongs to which elements
    elementCloud = new ElementCloudDataManager(this);
    this.setElementCloud(elementCloud);
    this.getElementCloud().init();
  }
  
  @Override
  public void update() throws Exception {
    super.update();
    nodalDuplication = new NodalDuplicationDataManager(this);
    this.setNodalDuplication(nodalDuplication);
    this.getNodalDuplication().compute();   
  }

public ElementCloudDataManager getElementCloud() {
	return elementCloud;
}

public void setElementCloud(ElementCloudDataManager elementCloud) {
	this.elementCloud = elementCloud;
}

public NodalDuplicationDataManager getNodalDuplication() {
  return nodalDuplication;
}

public void setNodalDuplication(NodalDuplicationDataManager nodalDuplication) {
  this.nodalDuplication = nodalDuplication;
}



  

}