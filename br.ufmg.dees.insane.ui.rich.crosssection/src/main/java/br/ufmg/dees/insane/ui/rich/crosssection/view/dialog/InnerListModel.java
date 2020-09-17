package br.ufmg.dees.insane.ui.rich.crosssection.view.dialog;

import java.util.ArrayList;

import javax.swing.AbstractListModel;

/**
 * A class to specialize an abstract list.
 * @author Samuel Silva Penna
 */
class InnerListModel extends AbstractListModel<String> {

  private static final long serialVersionUID = 0L;

  private String[] strings = {};

  /**
   * The constructor of this class.
   * 
   * @param strings strings.
   */
  public InnerListModel(String[] strings) {
    this.strings = strings;
  }

  /**
   * The constructor of this class.
   */
  public InnerListModel() {

  }

  /**
   * Add.
   * @param addList addList.
   */
  public void add(String[] addList) {
    ArrayList<String> aux = toList(addList);
    ArrayList<String> temp = toList(strings);
    for (int i = 0; i < aux.size(); i++) {
      if (!temp.contains(aux.get(i))) {
        temp.add(aux.get(i));
      }
    }
    this.strings = toArray(temp);
  }

  /**
   * Remove.
   * @param removeList removeList.
   */
  public void remove(String[] removeList) {
    ArrayList<String> aux = toList(removeList);
    ArrayList<String> temp = toList(strings);
    for (int i = 0; i < aux.size(); i++) {
      String s = aux.get(i);
      for (int j = 0; j < temp.size(); j++) {
        if (temp.get(j).equals(s)) {
          temp.remove(j);
        }
      }
    }
    this.strings = toArray(temp);
  }

  /**
   * toList.
   * @param temp temp.
   * @return a list.
   */
  public ArrayList<String> toList(String[] temp) {
    ArrayList<String> strings = new ArrayList<String>();
    for (int i = 0; i < temp.length; i++) {
      strings.add(temp[i]);
    }
    return strings;
  }

  /**
   * toArray.
   * @param temp temp.
   * @return an array.
   */
  public String[] toArray(ArrayList<String> temp) {
    String[] strings = new String[temp.size()];
    for (int i = 0; i < temp.size(); i++) {
      strings[i] = temp.get(i);
    }
    return strings;
  }

  /**
   * Returns element at index.
   * @param index index.
   * @return length.
   */
  public String getElementAt(int index) {
    return strings[index];
  }

  /**
   * Returns length.
   * @return length.
   */
  public int getSize() {
    return strings.length;
  }

  /**
   * The method return the strings.
   * 
   * @return the strings.
   */
  public String[] getStrings() {
    return strings;
  }

  /**
   * Set the strings to strings.
   * 
   * @param strings the strings to set
   */
  public void setStrings(String[] strings) {
    this.strings = strings;
  }

}