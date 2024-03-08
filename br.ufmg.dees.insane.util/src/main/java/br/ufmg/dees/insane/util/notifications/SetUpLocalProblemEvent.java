package br.ufmg.dees.insane.util.notifications;

import java.beans.PropertyChangeEvent;

public class SetUpLocalProblemEvent extends PropertyChangeEvent {

  private static final long serialVersionUID = 1L;
  
  public static final String SETUP_LOCAL_PROBLEM = "SetUpLocalProblem";

  public SetUpLocalProblemEvent(Object source, String propertyName, Object oldValue, Object newValue) {
    super(source, propertyName, oldValue, newValue);
  }

}
