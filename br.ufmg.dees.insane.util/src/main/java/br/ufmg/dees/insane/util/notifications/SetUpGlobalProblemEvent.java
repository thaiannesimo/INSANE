package br.ufmg.dees.insane.util.notifications;

import java.beans.PropertyChangeEvent;

public class SetUpGlobalProblemEvent extends PropertyChangeEvent {

  private static final long serialVersionUID = 1L;
  
  public static final String SETUP_GLOBAL_PROBLEM = "SetUpGlobalProblem";

  public SetUpGlobalProblemEvent(Object source, String propertyName, Object oldValue, Object newValue) {
    super(source, propertyName, oldValue, newValue);
  }

}
