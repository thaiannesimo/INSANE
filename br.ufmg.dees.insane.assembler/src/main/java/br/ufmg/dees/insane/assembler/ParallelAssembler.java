package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;


public interface ParallelAssembler extends Assembler {

  
  public int getSizeOfXuGlobal();

  public void setSizeOfXuGlobal(int sizeOfXuGlobal);
  
  public int getSizeOfXpGlobal();

  public void setSizeOfXpGlobal(int sizeOfXpGlobal);

  public int getSizeOfXuLocal();

  public void setSizeOfXuLocal(int sizeOfXuLocal);

  public int getSizeOfXuNonLocal();

  public void setSizeOfXuNonLocal(int sizeOfXuNonLocal);

  public int getSizeOfXpLocal();

  public void setSizeOfXpLocal(int sizeOfXpLocal);
  
  public int getSizeOfXpNonLocal();

  public void setSizeOfXpNonLocal(int sizeOfXpNonLocal);
  
  public void initParallel(int rank);
  
  /**
   * @param cores
   * @param rankNodeList
   * @param rankElementList
   */
  public void partitionDomains(int cores, ArrayList<ArrayList<Node>> rankNodeList, ArrayList<ArrayList<Element>> rankElementList);

  /**
   * @param rankNodeList
   */
  void numberEquationsParallel(ArrayList<ArrayList<Node>> rankNodeList);
  
}
