/**
 * 
 */
package br.ufmg.dees.insane.model.xfemModel.integrationRule;

import java.util.ArrayList;
import java.util.List;

import br.ufmg.dees.insane.model.xfemModel.xfemElement.XFEMElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Kelson Wolff
 *
 */
public abstract class IntegrationRule implements java.io.Serializable{
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	protected int numberOfIntegrationPoints;
	protected List<IPoint3d> integrationPointsList;
	protected List<Double> weightList;
	
	public IntegrationRule() {
		this.numberOfIntegrationPoints = 0;
		this.integrationPointsList = new ArrayList<IPoint3d>();
		this.weightList = new ArrayList<Double>();
	}

	/**
	 * @return the integrationPointsList
	 */
	public List<IPoint3d> getIntegrationPointsList() {
		return integrationPointsList;
	}

	/**
	 * @return the numberOfIntegrationPoints
	 */
	public int getNumberOfIntegrationPoints() {
		return numberOfIntegrationPoints;
	}

	/**
	 * @return the weightList
	 */
	public List<Double> getWeightList() {
		return weightList;
	}
	
	/**
	 * Computes new integration points for provided XFEMElement e, splited by a crack.
	 * @param e The provided XFEMElement.
	 * @param nPoints The number of integration points for provided XFEMElement e.
	 */
	public abstract void setUpIntegrationPoints(XFEMElement e, int nPoints);

	/**
	 * @param integrationPointsList the integrationPointsList to set
	 */
	public void setIntegrationPointsList(List<IPoint3d> integrationPointsList) {
		this.integrationPointsList = integrationPointsList;
	}

	/**
	 * @param weightList the weightList to set
	 */
	public void setWeightList(List<Double> weightList) {
		this.weightList = weightList;
	}
	
}
