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

package br.ufmg.dees.insane.simulationmanager;

import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.solution.ThermoMechanicalSolution;
import setuper.TimeDepThermalSetuper;

/**
 * Simulation manager for singly physics/scale time-dependent FEM analysis.
 * This class differs from its parent class by using a different setuper,
 * this one responsible for setting the state variable boundary conditions
 * combination in the solution object and by observing the solution object
 * to generate output files at the end of each time-step.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since December 2018
 */
public class LinearTimeDepThermoMecSimulationManager extends ThermoMechanicalSimulationManager implements Observer {

  //private TimeDepHeatTransfSetuper setuper;
  public static String getClassName() {
    return "LinearTimeDepThermoMecSimulationManager";
  }

  /**
   * Constructor.
   */
  public LinearTimeDepThermoMecSimulationManager() {    
    super();    
  }
  
  @Override
  public void solve() {
    ((ThermoMechanicalSolution)solution).getThermalSolution().addObserver(this);
    super.solve();
  }
  
  protected void initSetupers() {
    //Instantiate the setuper
    this.setuper = new TimeDepThermalSetuper(this);
    this.addSetuper(SETUPER, setuper);  
  }

  @Override
  public void update(Observable o, Object arg) {
    generateOutput(
        dataManager.getModel(),
        solution,
        solution.getLoadCombination());    
  }  
}
