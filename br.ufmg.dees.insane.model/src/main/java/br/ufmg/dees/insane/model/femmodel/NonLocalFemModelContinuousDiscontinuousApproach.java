/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.femmodel.edgeelement.EdgeElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerElementNeighborhood;
import br.ufmg.dees.insane.model.modeldatamanager.NodalDuplicationCrackTipDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NodalDuplicationDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NodalElementsCloud;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a NonLocal discrete crack FEM model.
 * @author Livia Ramos Santos Pereira
 * @since November 2020
 * @see NonLocalFemModel
 **/

public class NonLocalFemModelContinuousDiscontinuousApproach extends NonLocalFemModel implements ContinuousDiscontinuousApproach, Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
   * This integer informs the initial size of the node list;
   */
  private int nodeListPreviousSize;
  
  /**
   * This integer informs the initial size of the element list;
   */
  private int elementListPreviousSize;
  
  /** This Model's Edges list. */
  private final ArrayList<EdgeElement> edges = new ArrayList<EdgeElement>();
  
  /**
   * Data manager that informs which elements are neighbors of a current element;
   */
  private DataManagerElementNeighborhood elementNeighborhood;
  
  /**
   * Data manager that informs which elements belong to which nodes;
   */
  private NodalElementsCloud elementCloud;
  
  /**
   * Data manager that informs if the current node must be duplicated;
   */
  private NodalDuplicationDataManager nodalDuplication;
  
  /**
   * Limit that defines if there is nodal duplication or not.
   */
  private double crackLimit;
  
  /**
   * Limit that defines if there is element erosion or not.
   */
  private double erosionLimit = 0.0;
  
  /**
   * It informs if the model will have only a single crack.
   */
  private boolean singleCrack = false;
  
  /**
   * It informs the nodes where the cracks starts.
   */
  private ArrayList<Node> crackTipsNodes;
  
  /**
   * It informs the node labels where the cracks starts.
   */
  public String[] crackTipsNodesListLabels;
  
	  /**
	 * This integer represents the crack criterion adopted
	 * 1 - phase-field criterion;
	 * 2 - damage criterion;
	 */
	private int crackCriterion;
	
	/**
	* This integer represents the propagation criterion adopted
   * 0 - the propagation direction is not controlled (rotation matrix = identity)
   * 1 - the propagation direction is based on the transformation matrix
   * 2 - the propagation direction is based on the strain eigenvectors
   * 3 - the propagation direction is based on the strain eigenvalues
   * 4 - the propagation direction is based on the node in the neighborhood with maximum degradation
	*/
	private int propagationCriterion = 0;
	
	/**
	* This boolean informs if the element erosion will be applied or not.
	*/
	boolean elementsErosion = false;
	
  /**
   * This boolean informs if there will be cohesive elements or not.
   */
   boolean elementsCohesive = false;

  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    // initializing the non local model
    super.init();
    // initializing the ElementNeighborhood of an element data manager
    /*elementNeighborhood = new DataManagerElementNeighborhood(this);
    this.setElementNeighborhood(elementNeighborhood);*/
    // initializing the elements of a node data manager
    elementCloud = new NodalElementsCloud(this);
    this.setElementCloud(elementCloud);
    //initializing the nodal duplication data manager
    if(this.crackTipsNodesListLabels == null) {
      nodalDuplication = new NodalDuplicationDataManager(this);
      if(this.isSingleCrack()) {
        ArrayList<Node> crackTipNode = new ArrayList<Node>(0);
        this.setCrackTipsNodes(crackTipNode);
      }
    } else {
      //setting the crack tip node informed by the user
      this.startCrackTipsNodes(); 
      nodalDuplication = new NodalDuplicationCrackTipDataManager(this);
    } 
    this.setNodalDuplication(nodalDuplication);// colocar no init
    // calculating the elements barycenter and which node belongs to which elements
    this.getElementCloud().init();
    //this.getElementNeighborhood().init();
  }
  
  public void startCrackTipsNodes() {
    String[] crackTipNodeLabels = this.getCrackTipsNodesListLabels();
    ArrayList<Node> crackTipsNodes = new  ArrayList<Node>(crackTipNodeLabels.length);
    for (int aux = 0; aux < crackTipNodeLabels.length; aux++) {
      String currentCrackTipNodeLabel = crackTipNodeLabels[aux];
      Node currentCrackTipNode = this.getNode(currentCrackTipNodeLabel);
      crackTipsNodes.add(aux, currentCrackTipNode);
      this.setCrackTipsNodesList(crackTipsNodes);
    }
  }
  
  @Override
  public void update() throws Exception {
    super.update();
    this.getNodalDuplication().compute();   
  }

	public NodalElementsCloud getElementCloud() {
		return elementCloud;
	}
	
	public void setElementCloud(NodalElementsCloud elementCloud) {
		this.elementCloud = elementCloud;
	}
	
	public NodalDuplicationDataManager getNodalDuplication() {
	  return nodalDuplication;
	}
	
	public void setNodalDuplication(NodalDuplicationDataManager nodalDuplication) {
	  this.nodalDuplication = nodalDuplication;
	}
	
	public double getCrackLimit() {
		  return crackLimit;
		}
	
	public void setCrackLimit(double crackLimit) {
		  this.crackLimit = crackLimit;
	    if(this.erosionLimit == 0.0) {
	      this.setErosionLimit(crackLimit);
	    }
		}
	
  public double getErosionLimit() {
    return erosionLimit;
  }
  
  public void setErosionLimit(double erosionLimit) {
    this.erosionLimit = erosionLimit;
  }
	
	public int getCrackCriterion() {
		return crackCriterion;
	}
	
	public void setCrackCriterion(int crackCriterion) {
		this.crackCriterion = crackCriterion;
	}
	
	public int getPropagationCriterion() {
		return propagationCriterion;
	}
	
	public void setPropagationCriterion(int propagationCriterion) {
		this.propagationCriterion = propagationCriterion;
	}  
	
	public int getNodeListPreviousSize() {
		return nodeListPreviousSize;
	}
	
	public void setNodeListPreviousSize(int nodeListPreviousSize) {
		this.nodeListPreviousSize = nodeListPreviousSize;
	}  
	
	public int getElementListPreviousSize() {
    return elementListPreviousSize;
  }

  public void setElementListPreviousSize(int elementListPreviousSize) {
    this.elementListPreviousSize = elementListPreviousSize;
  }

  public boolean isElementsErosion() {
		return elementsErosion;
	}
		
	public void setElementsErosion(boolean elementsErosion) {
		this.elementsErosion = elementsErosion;
	}

  public boolean isElementsCohesive() {
    return elementsCohesive;
  }

  public void setElementsCohesive(boolean elementsCohesive) {
    this.elementsCohesive = elementsCohesive;
  }

  public DataManagerElementNeighborhood getElementNeighborhood() {
    return elementNeighborhood;
  }

  public void setElementNeighborhood(DataManagerElementNeighborhood elementNeighborhood) {
    this.elementNeighborhood = elementNeighborhood;
  }

  public ArrayList<EdgeElement> getEdges() {
    return edges;
  }

  public boolean isSingleCrack() {
    return singleCrack;
  }

  public void setSingleCrack(boolean singleCrack) {
    this.singleCrack = singleCrack;
  }

  public ArrayList<Node> getCrackTipsNodes() {
    return crackTipsNodes;
  }

  public void setCrackTipsNodes(ArrayList<Node> crackTipNode) {
      this.crackTipsNodes = crackTipNode;
  }
  
  public void setCrackTipsNodesList(ArrayList<Node> crackTipNodeList) {
    this.crackTipsNodes = crackTipNodeList;
}

  public String[] getCrackTipsNodesListLabels() {
    return crackTipsNodesListLabels;
  }

  public void setCrackTipsNodesListLabels(String[] crackTipsNodesListLabels) {
    this.crackTipsNodesListLabels = crackTipsNodesListLabels;
  }
  
  
  
}