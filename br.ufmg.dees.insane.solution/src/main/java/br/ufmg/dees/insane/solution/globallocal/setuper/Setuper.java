package br.ufmg.dees.insane.solution.globallocal.setuper;

import br.ufmg.dees.insane.solution.globallocal.simulationmanager.SimulationManager;

/**
 * This class is responsible for configuring a numerical model before its
 * solution. It acts as a pre-processing within the runtime of a simulation. 
 * 
 * <p>Each type of simulation (and its respective numerical methods) needs
 * a specific set-up process. For example: Global-Local Simulation have
 * two Setupers, the global and the local ones; Thermo-Mechanical Simulation
 * have the thermo setuper and the mechanical one; etc.
 * 
 * @see SimulationManager;
 * 
 * @author Humberto Monteiro
 *
 */
public abstract class Setuper {
  // "CRIADA PARA ORGANIZAR A ARQUITETURA DO CÓDIGO"
  
  // "Ainda tenho dúvidas sobre a natureza desta classe (se abstrata ou interface).
  // e sobre a existência desse atributo dentro dela.
  // Para mim, ela deveria ser somente uma classe com métodos 
  // que recebessem um SM e que realizassem algo" - HM

  protected SimulationManager simulationManager;

  public SimulationManager getSimulationManager() {
    return simulationManager;
  }

  public void setSimulationManager(SimulationManager sm) {
    this.simulationManager = sm;
  }

}
