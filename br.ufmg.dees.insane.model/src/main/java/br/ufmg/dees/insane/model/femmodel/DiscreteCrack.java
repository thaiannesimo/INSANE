package br.ufmg.dees.insane.model.femmodel;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femmodel.element.Element;

public interface DiscreteCrack {
	
	public ArrayList<Element> getWithDuplicateNodeElementList();
	
	void setWithDuplicateNodeElementList(ArrayList<Element> withDuplicateNodeElementList);

	void setIsMaxDamageErosion(boolean isMaxDamageErosion);
	
	void setIsMaxStrainErosion(boolean isMaxStrainErosion);
	
	void setIsMaxPfErosion(boolean isMaxStrainErosion);
	
	public boolean getIsMaxDamageErosion();
	
	public boolean getIsMaxStrainErosion();
	
	public boolean getIsMaxPfErosion();
	
	void setMaxDamageErosion(double maxDamageErosion);
	
	public double getMaxDamageErosion();

	void setMaxStrainErosion(double maxStrainErosion);
	
	public double getMaxStrainErosion();
	
	void setMaxPfErosion(double maxPfErosion);
	
	public double getMaxPfErosion();

	void setErosion2(boolean isErosion2);

	void setPropagDirection(int propagDirection);
	
	public int getPropagDirection();
	
	public ArrayList<String> getNucleationNode();

	void setNucleationNode(ArrayList<String> nucleationNodes);

	void setSingleCrack(boolean isSingle);

	void setCohesion(Boolean cohesion);
	
	/** This methods sets the integer that informs the nucleation criteria into the model
	 * 1 - damage
	 * 2 - phase-field
	 * @param nucleationCriteria
	 */
	public void setNucleationCriteria(int nucleationCriteria);
	
	/** This method return the model crack nucleation criteria
	 * 1 - damage
	 * 2 - phase-field
	 * @return nucleationCriteria
	 */
	public int getNucleationCriteria();
	
	/** This methods sets the nucleation strategy
	 * 1 - average
	 * 2 - maximum value
	 * @param nucleationStrategy
	 */
	public void setNucleationStrategy(int nucleationStrategy);
	
	/** This method return the nucleation strategy selected
<<<<<<< HEAD
	 * 1 - average
	 * 2 - maximum value
	 * @return nucleation strategy
=======
	 * 1 - maximum value
	 * 2 - average
	 * @return nucleationStrategy
>>>>>>> branch 'ContinuousDiscontinuous' of https://git.insane.dees.ufmg.br/insane/insane.git
	 */
	public int getNucleationStrategy();
	
	/** This method return the crack limit value that annunciates an explicit crack
    @return nucleationCriteria
	 */
	public double getCrackLimitValue(); 
	
	/** This method return the crack limit value that annunciates an explicit crack
	 * @param crackLimitValue
	 */
	public void setCrackLimitValue(double crackLimitValue);
	
	

}
