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

package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.mesostructuremodel.MesoModelConstants;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;

/**
 * This interface should be implemented by any class whose instances are intended
 * to configure a given numerical model before its solution. The pre-processing data
 * (when it exist) generation is designed to happen inside a data manager, but not
 * restricted to this statement. 
 * 
 * <p>Example: the treatment of the information of a random distribution 
 * of particles. Each numerical method has its own numerical model (FemModel, 
 * GfemModel etc.) and demands a specific way to treat the mesostructure data; 
 * so for each numerical method/model, a new class should be created and ought 
 * to implement this interface. Multiple strategies to introduce the particles 
 * information are possible and should be implemented inside the setup() context.
 * 
 * @author Humberto Monteiro
 *
 */
public interface Setuper {
  
  /**
   * This method setups the numerical model with some pre-process information 
   * (ex: the geometrical info. of a random distribution of particles. It performs 
   * the communication between a numerical  model (FemModel, GfemModel, MfreeModel etc.)
   * and the mesostructureModel, represented by a distribution of particles made 
   * by its dataManager)
   */
  public void setUp(Model numericalModel, ModelDataManager dataManager);

}
