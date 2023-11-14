package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

public class PersistenceTxtFile extends Observable implements Persistence, Observer, Serializable {

  /** The Model of this persistence. */
  private Model model;
  
  @Override
  public void update(Observable o, Object arg) {

    System.out.println("Teste Observer persistence Txt");
    
  }
  
  
  
  @Override
  public void fillInsaneFromFile(String file) throws Exception {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void fillFileFromModelOutputData() throws Exception {
    // TODO Auto-generated method stub
    
  }

}
