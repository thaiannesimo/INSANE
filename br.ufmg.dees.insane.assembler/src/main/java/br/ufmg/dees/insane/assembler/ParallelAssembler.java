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
  
  /**
   * Init all variables of this Domain.
   */
  public void initParallelAssembler(int rank);
  
  /**Method to invoke METIS Graph Partitioning on the Analysis Mesh.
   * @param cores number of partitions
   * @param domainNodeList list of nodes for each partition
   * @param domainElementList list of elements for each partition
   */
  public void partitionDomains(int cores, ArrayList<ArrayList<Node>> domainNodeList, ArrayList<ArrayList<Element>> domainElementList);

  /**
   * Numbers the equations of this Domain.
   * 
   * <p>Positive numbers are related to possible state variables.<br>
   * Negative numbers are related to restraints to that state variables.<br>
   * Zero is related to invalid state variable to that type of AnalysisModel.
   */
  public void numberDomainsEquations(ArrayList<ArrayList<Node>> domainsNodeList);
  
  
}

