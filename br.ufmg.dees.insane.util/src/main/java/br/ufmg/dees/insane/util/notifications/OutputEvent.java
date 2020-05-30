package br.ufmg.dees.insane.util.notifications;

import java.util.HashMap;

public class OutputEvent {
  
  public static final String CURRENT_MODEL = "CurrentModel";
  
  public static final String CURRENT_SOLUTION = "CurrentSolution";

  // This is the notification to be sent to Persistence
  private HashMap<Object,Object> notification = new HashMap<Object,Object>();
  
  public HashMap<Object, Object> getNotification() {
    return notification;
  }

  public void setNotification(HashMap<Object, Object> notification) {
    this.notification = notification;
  }
  
  public Object getValue(Object key) {
    return notification.get(key);    
  }
  
  public void setValue(Object key, Object value) {
    this.notification.put(key, value);
  }
  
  public void clear() {
    this.notification.clear();
  }
  
}
