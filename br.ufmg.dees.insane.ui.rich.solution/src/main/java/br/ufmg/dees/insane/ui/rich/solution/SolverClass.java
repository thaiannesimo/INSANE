package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;

public abstract class SolverClass implements Runnable {
  
  
private PersistenceAsXml persistence;
private Interface parent;





public static SolverClass getSolver(String solverLabel, Interface parent, PersistenceAsXml persistence) {
 SolverClass  solver = null;
  if(SolverClassMonteCarlo.class.getSimpleName().equals(solverLabel)) {
    solver = new SolverClassMonteCarlo(parent, persistence);
  } else if(SolverSingle.class.getSimpleName().equals(solverLabel)) {
    solver = new SolverSingle(parent, persistence);
  } else {
    solver = new SolverSingle(parent, persistence);
  }
  return solver;
}


public PersistenceAsXml getPersistence() {
  return persistence;
}
public void setPersistence(PersistenceAsXml persistence) {
  this.persistence = persistence;
}
public Interface getParent() {
  return parent;
}
public void setParent(Interface parent) {
  this.parent = parent;
}




  

}
