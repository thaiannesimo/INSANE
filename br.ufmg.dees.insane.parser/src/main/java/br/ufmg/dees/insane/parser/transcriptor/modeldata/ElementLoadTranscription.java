package br.ufmg.dees.insane.parser.transcriptor.modeldata;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.loads.PointLoad;

public class ElementLoadTranscription {
  
  private ElementTranscription element;
  private ArrayList<PointLoad> pointLoads;

  public ArrayList<PointLoad> getPointLoads() {
    return pointLoads;
  }

  public void setPointLoads(ArrayList<PointLoad> pointLoads) {
    this.pointLoads = pointLoads;
  }

  public ElementTranscription getElement() {
    return element;
  }

  public void setElement(ElementTranscription element) {
    this.element = element;
  }
  
  
}