package br.ufmg.dees.insane.util.notifications;

import java.beans.PropertyChangeSupport;

public class EventNotifier extends PropertyChangeSupport {

  private static final long serialVersionUID = 1L;

  public EventNotifier(Object source) {
    super(source);
  }
  

}
