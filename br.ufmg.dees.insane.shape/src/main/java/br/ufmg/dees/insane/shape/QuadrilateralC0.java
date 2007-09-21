/**
 * 
 */
package br.ufmg.dees.insane.shape;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing the shape functions of quadrilateral C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007
 */
public abstract class QuadrilateralC0 extends ShapeC0 {


    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getIntegrationPointsNaturalCoords()
     */
    public IMatrix getIntegrationPointsNaturalCoords(){

	IntegrationPoint ip = new GaussPoint();
	IMatrix ipMatrix = new IMatrix(2,this.getIntegrationOrder()*this.getIntegrationOrder());
	int cont = 0;
	for(int m = 0; m < (this.getIntegrationOrder()); m++)
	{
	    for(int q = 0; q < (this.getIntegrationOrder()); q++)
	    {
		ipMatrix.setElement(0, cont,ip.getCoord(this.getIntegrationOrder()-1, m));
		ipMatrix.setElement(1, cont,ip.getCoord(this.getIntegrationOrder()-1, q));
		cont++;
	    }
	}

	return ipMatrix;
    }	


    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape#getIntegrationPointsWeights()
     */
    public IVector getIntegrationPointsWeights(){
	IntegrationPoint ip = new GaussPoint();
	IVector weight = new IVector(this.getIntegrationOrder()*this.getIntegrationOrder());
	int cont = 0;
	for(int m = 0; m < (this.getIntegrationOrder()); m++)
	{
	    for(int q = 0; q < (this.getIntegrationOrder()); q++)
	    {
		weight.setElement(cont, ip.getWeight(this.getIntegrationOrder()-1, m)*ip.getWeight(this.getIntegrationOrder()-1, q));
		cont++;
	    }
	    
	}
	return weight;
    }

}
