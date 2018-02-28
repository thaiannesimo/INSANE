package br.ufmg.dees.insane.initialconditions;

import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public abstract class StateVariableInitialCondition {

  public abstract StringPointValues getEntitiesList();
  public abstract DoublePointValues getValues();
  
}
