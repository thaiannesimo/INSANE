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

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.elementedge.ElementEdge;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerElementNeighborhood;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerSetUpEdges;
import br.ufmg.dees.insane.model.modeldatamanager.DiscreteCrackDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ErosionDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.MaterialPropertiesDrawDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NodalElementsCloud;

/**
 * A class representing a NonLocal discrete crack FEM model.
 * @author Livia Ramos Santos Pereira
 * @since November 2020
 * @see NonLocalFemModel
 **/

public class NonLocalFemModelContinuousDiscontinuousDiscreteCrack extends NonLocalFemModel implements ContinuousDiscontinuousApproach, DiscreteCrack, Serializable {

  private static final long serialVersionUID = 1L;
  
  /**
  * This parameter informs the limit value that informs a crack nucleation
  */
  private double crackLimitValue;
  
  /**
   * This integer informs the initial size of the node list;
   */
  private int nodeListPreviousSize;
  
  /**
   * This integer informs the initial size of the element list;
   */
  private int elementListPreviousSize;
  
  /**
   * This integer informs the crack nucleation criteria
   * 1 - damage
   * 2 - phase-field
   */
  private int nucleationCriteria;
  
  /**
   * This integer informs the nucleation strategy   
   * 1 - maximum value
   * 2 - average 
   */
  private int nucleationStrategy;
  
  /** This Model's Edges list. */
  private final ArrayList<ElementEdge> edges = new ArrayList<ElementEdge>();
  
  private ArrayList<Node> crackNodes = new ArrayList<Node>();
  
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
  private MaterialPropertiesDrawDataManager materialPropertiesDrawDataManager;
  private DiscreteCrackDataManager dataManager;
  private ErosionDataManager erosionDataManager;
  private ArrayList<String> nucleationNode = new ArrayList<String>();
  private boolean isErosion = false;
  private boolean isMaxDamageErosion = false;
  private boolean isMaxPfErosion = false;
  private boolean isMaxStrainErosion = false;
  private boolean isErosion2 = false;


private int propagDirection = 1;
  private boolean cohesion = false;
  private double maxStrainErosion = 0.0;
  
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
   
   private double maxDamageErosion = 1.0;
   
   /**
    * List of elements that at least one node has already gone through the duplication process.
    */
   private ArrayList<Element> withDuplicateNodeElementList = new ArrayList<Element>();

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
      dataManager = new DiscreteCrackDataManager(this);
      if(this.isSingleCrack()) {
        ArrayList<Node> crackTipNode = new ArrayList<Node>(0);
        this.setCrackTipsNodes(crackTipNode);
      }
    } else {
      //setting the crack tip node informed by the user
      this.startCrackTipsNodes(); 
      dataManager = new DiscreteCrackDataManager(this);
    } 
    dataManager.init();
    this.setDataManager(dataManager);// colocar no init
    // calculating the elements barycenter and which node belongs to which elements
    this.getElementCloud().init();
    //this.getElementNeighborhood().init();
    DataManagerSetUpEdges edgeDataManager = new DataManagerSetUpEdges(this);
    edgeDataManager.init();
    if(this.isErosion()) {
    	erosionDataManager = new ErosionDataManager(this);
    	erosionDataManager.init();
    	this.setErosionDataManager(erosionDataManager);
    }
    if(materialPropertiesDrawDataManager.isMaterialPropertiesDrawIsEnable()) {
        materialPropertiesDrawDataManager.setModel(this);
        materialPropertiesDrawDataManager.init();
    }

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
    this.getDataManager().compute();   
    this.setCrackNodes(this.getDataManager().getCrackPath());
    if(this.isErosion()) {
    	this.getErosionDataManager().compute();
    }
  }

	public NodalElementsCloud getElementCloud() {
		return elementCloud;
	}
	
	public void setElementCloud(NodalElementsCloud elementCloud) {
		this.elementCloud = elementCloud;
	}
	
	public DiscreteCrackDataManager getDataManager() {
	  return dataManager;
	}
	
	public void setDataManager(DiscreteCrackDataManager dataManager) {
	  this.dataManager = dataManager;
	}
	
	
	public ErosionDataManager getErosionDataManager() {
		return erosionDataManager;
	}

	public void setErosionDataManager(ErosionDataManager erosionDataManager) {
		this.erosionDataManager = erosionDataManager;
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

  public ArrayList<ElementEdge> getEdges() {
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


	  public ArrayList<String> getNucleationNode() {
	    return nucleationNode;
	  }

	  public void setNucleationNode(ArrayList<String> nucleationNode) {
	    this.nucleationNode = nucleationNode;
	  }

	  public void setMaxDamageErosion(boolean isMaxDamageErosion) {
	    this.isMaxDamageErosion = isMaxDamageErosion;
	  }

	  public boolean isMaxStrainErosion() {
	    return isMaxStrainErosion;
	  }

	  public void setMaxStrainErosion(boolean isMaxStrainErosion) {
	    this.isMaxStrainErosion = isMaxStrainErosion;
	  }

	  public boolean isErosion2() {
	    return isErosion2;
	  }

	  public void setErosion2(boolean isErosion2) {
	    this.isErosion2 = isErosion2;
	  }

	  public int getPropagDirection() {
	    return propagDirection;
	  }

	  public void setPropagDirection(int propagDirection) {
	    this.propagDirection = propagDirection;
	  }

	  public boolean isCohesion() {
	    return cohesion;
	  }

	  public void setCohesion(boolean cohesion) {
	    this.cohesion = cohesion;
	  }

	  public double getMaxStrainErosion() {
	    return maxStrainErosion;
	  }

	  public void setMaxStrainErosion(double maxStrainErosion) {
	    this.maxStrainErosion = maxStrainErosion;
	  }

	@Override
	public void setCohesion(Boolean cohesion) {
		// TODO Auto-generated method stub
		
	}
	
	/** This methods sets the integer that informs the nucleation criteria into the model
	 * 1 - damage
	 * 2 - phase-field
	 * @param nucleationCriteria
	 */
	public void setNucleationCriteria(int nucleationCriteria) {
		this.nucleationCriteria = nucleationCriteria;
	}
	
	/** This method return the model crack nucleation criteria
	 * 1 - damage
	 * 2 - phase-field
	 * @return nucleationCriteria
	 */
	public int getNucleationCriteria() {
		return this.nucleationCriteria;
	}
	
	/** This methods sets the way the degradation variable will be calculate
	   * 1 - average
	   * 2 - maximum value 
	 */
	public void setNucleationStrategy(int nucleationStrategy) {
		this.nucleationStrategy = nucleationStrategy;
	}

	/** This method return the degradation calculus selected
	   * 1 - average
	   * 2 - maximum value 
	 * @return nucleationStrategy
	 */
	public int getNucleationStrategy() {
		return this.nucleationStrategy;
	}

	
	public double getCrackLimitValue() {
		return crackLimitValue;
		}

	public void setCrackLimitValue(double crackLimitValue) {
		this.crackLimitValue = crackLimitValue;
		}
	
	public boolean isErosion() {
		if(this.isMaxDamageErosion || this.isMaxPfErosion || this.isMaxStrainErosion) {
			isErosion = true;
		}
		return isErosion;
	}

	public void setErosion(boolean isErosion) {
		this.isErosion = isErosion;
	}

	@Override
	public void setIsMaxDamageErosion(boolean isMaxDamageErosion) {
		this.isMaxDamageErosion = isMaxDamageErosion;
		
	}

	@Override
	public boolean getIsMaxDamageErosion() {
		return this.isMaxDamageErosion;
	}

	public boolean isMaxPfErosion() {
		return isMaxPfErosion;
	}

	public void setMaxPfErosion(boolean isMaxPfErosion) {
		this.isMaxPfErosion = isMaxPfErosion;
	}

	@Override
	public void setMaxDamageErosion(double maxDamageErosion) {
		this.maxDamageErosion = maxDamageErosion;
		
	}

	@Override
	public double getMaxDamageErosion() {
		return this.maxDamageErosion;
	}

  public ArrayList<Node> getCrackNodes() {
    return crackNodes;
  }

  public void setCrackNodes(ArrayList<Node> crackNodes) {
    this.crackNodes = crackNodes;
  }

@Override
public void setIsMaxStrainErosion(boolean isMaxStrainErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public void setIsMaxPfErosion(boolean isMaxStrainErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public boolean getIsMaxStrainErosion() {
	// TODO Auto-generated method stub
	return false;
}

@Override
public boolean getIsMaxPfErosion() {
	// TODO Auto-generated method stub
	return false;
}

@Override
public void setMaxPfErosion(double maxPfErosion) {
	// TODO Auto-generated method stub
	
}

@Override
public double getMaxPfErosion() {
	// TODO Auto-generated method stub
	return 0;
}

@Override
public ArrayList<Element> getWithDuplicateNodeElementList() {
	return this.withDuplicateNodeElementList;
}

@Override
public void setWithDuplicateNodeElementList(ArrayList<Element> withDuplicateNodeElementList) {
	this.withDuplicateNodeElementList = withDuplicateNodeElementList;
}

public MaterialPropertiesDrawDataManager getMaterialPropertiesDrawDataManager() {
	return materialPropertiesDrawDataManager;
}

public void setMaterialPropertiesDrawDataManager(MaterialPropertiesDrawDataManager materialPropertiesDrawDataManager) {
	this.materialPropertiesDrawDataManager = materialPropertiesDrawDataManager;
}


  
  
}