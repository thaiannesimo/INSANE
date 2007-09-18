/**
 * 
 */
package br.ufmg.dees.insane.shape;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing the shape functions of triangular C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007
 */
public abstract class TriangularC0 extends ShapeC0 {


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.shape.Shape#getIntegrationPointsNaturalCoords()
	 */
	public IMatrix getIntegrationPointsNaturalCoords(){

		IntegrationPoint ip = new GaussPoint();
		IMatrix ipMatrix = new IMatrix(2,this.getIntegrationOrder());
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			ipMatrix.setElement(0, m,ip.getCoord(this.getIntegrationOrder()-1, 3*m));
			ipMatrix.setElement(1, m,ip.getCoord(this.getIntegrationOrder()-1, 3*m+1));
		}
		return ipMatrix;
	}	


	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.shape.Shape#getIntegrationPointsWeights()
	 */
	public IVector getIntegrationPointsWeights(){
		IntegrationPoint ip = new GaussPoint();
		IVector weight = new IVector(this.getIntegrationOrder());
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			weight.setElement(m, ip.getWeight(this.getIntegrationOrder()-1, m));
		}
		return weight;
	}

}
