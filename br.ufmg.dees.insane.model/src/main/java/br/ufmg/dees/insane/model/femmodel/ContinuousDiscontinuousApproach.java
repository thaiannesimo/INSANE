package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.femmodel.node.Node;

/** This interface identifies a discrete crack model.
 * All the models with remesh must have the methods that 
 * inform the crack criterion and the crack limit.
 * @author Livia Ramos 28/01/2021
 *
 */
public interface ContinuousDiscontinuousApproach {

	public double getCrackLimit();

	public void setCrackLimit(double crackLimit);
	
	public Node getCrackTipNode();
	
	public void setCrackTipNode(String crackTipNode);
	
	public boolean isSingleCrack();

  public void setSingleCrack(boolean singleCrack);
	
	public double getErosionLimit();

  public void setErosionLimit(double crackLimit);

	public int getCrackCriterion();

	public void setCrackCriterion(int crackCriterion);  
	
	public int getPropagationCriterion();

	public void setPropagationCriterion(int propagationCretirion);
	
	public int getNodeListPreviousSize();

	public void setNodeListPreviousSize(int elementListPreviousSize);
	
	public int getElementListPreviousSize();

  public void setElementListPreviousSize(int elementListPreviousSize);
	
	public boolean isElementsErosion();

	public void setElementsErosion(boolean elementsCohesive);
	
	 public boolean isElementsCohesive();

	  public void setElementsCohesive(boolean elementsCohesive);
	
}
