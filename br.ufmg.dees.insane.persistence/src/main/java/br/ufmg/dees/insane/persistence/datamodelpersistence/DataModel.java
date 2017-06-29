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

package br.ufmg.dees.insane.persistence.datamodelpersistence;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.modeldatamanager.MeshfreeDataManager;
import br.ufmg.dees.insane.model.physicalModel.PhysicalModel;
import br.ufmg.dees.insane.solution.Solution;

/**
 * A class representing a data model, i.e., an object containing a 
 * set of informations used to set and solve a discrete model. This 
 * object should contain a physical model, composed by a geometry and 
 * a set of attributes (loadings, restraints, materials, etc.), a solution, 
 * and a set of parameters that should be used to set the discrete model 
 * from the geometry.
 * 
 * @author Lapo Gori
 * @since june 2017
 *
 */
public class DataModel {
  
  private PhysicalModel physicalModel;

  private Solution solution;
  
  private MeshfreeDataManager dataManager;
  
  /**
   * 
   */
  public DataModel() {
    // TODO Auto-generated constructor stub
  }

}
