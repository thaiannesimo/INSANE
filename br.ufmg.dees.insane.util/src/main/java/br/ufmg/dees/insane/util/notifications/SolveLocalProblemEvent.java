package br.ufmg.dees.insane.util.notifications;

import java.beans.PropertyChangeEvent;

public class SolveLocalProblemEvent extends PropertyChangeEvent {
  
  private static final long serialVersionUID = 1L;
  
  public static final String SOLVE_LOCAL_PROBLEM = "SolveLocalProblem";

  public SolveLocalProblemEvent(Object source, String propertyName, Object oldValue, Object newValue) {
    super(source, propertyName, oldValue, newValue);
  }

}
