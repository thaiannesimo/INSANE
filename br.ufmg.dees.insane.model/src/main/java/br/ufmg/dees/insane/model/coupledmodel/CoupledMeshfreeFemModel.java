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

package br.ufmg.dees.insane.model.coupledmodel;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;

import java.util.ListIterator;

/**
 * This class represent a coupled model.
 * @author Samir Silva Saliba
 * @since September 2019
 */

public class CoupledMeshfreeFemModel extends MeshfreeModel {
  
  /**
   * This attribute represent the half-edge data structure of the FEM domain.
   */
  private HalfEdgeDataStructure heds;
  
  /**
   * Return the heds of the FEM domain.
   * @return FEM half-edge data structure
   */
  public HalfEdgeDataStructure getHeds() {
    return heds;
  }

  /**
   * Set the heds of the FEM domain.
   */
  public void setHeds(HalfEdgeDataStructure heds) {
    this.heds = heds;
  }
  
  @Override
  public void init() {
    
    super.init();

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();
    }
  }
}
