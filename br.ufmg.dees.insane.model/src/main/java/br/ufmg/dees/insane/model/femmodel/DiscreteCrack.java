package br.ufmg.dees.insane.model.femmodel;

import java.util.ArrayList;

public interface DiscreteCrack {

	void setMaxDamageErosion(boolean isMaxDamageErosion);

	void setMaxStrainErosion(double maxStrainErosion);

	void setErosion2(boolean isErosion2);

	void setPropagDirection(int propagDirection);
	
	public int getPropagDirection();
	
	public ArrayList<String> getNucleatioNode();

	void setNucleatioNode(ArrayList<String> nucleationNodes);

	void setSingleCrack(boolean isSingle);

	void setMaxStrainErosion(boolean isMaxStrainErosion);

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
	
	/** This methods sets the way the degradation variable will be calculate
	 * 1 - average
	 * 2 - maximum value
	 * @param degradationCalculus
	 */
	public void setDegradationCalculus(int degradationCalculus);
	
	/** This method return the degradation calculus selected
	 * 1 - maximum value
	 * 2 - average
	 * @return degradationCalculus
	 */
	public int getDegradationCalculus();
	
	/** This method return the crack limit value that annunciates an explicit crack
    @return nucleationCriteria
	 */
	public double getCrackLimitValue(); 
	
	/** This method return the crack limit value that annunciates an explicit crack
	 * @param crackLimitValue
	 */
	public void setCrackLimitValue(double crackLimitValue);
	
	

}
