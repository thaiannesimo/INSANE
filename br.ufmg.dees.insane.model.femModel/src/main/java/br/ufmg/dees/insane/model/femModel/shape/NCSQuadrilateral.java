/**
 * 
 */
package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing the shape functions of quadrilateral C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSQuadrilateral implements NaturalCoordsShape, Serializable{

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		return null;
	}

	@Override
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

	@Override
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

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
		ArrayList<ElementArea> areas = new ArrayList<ElementArea>();
		ElementArea a = new ElementArea();
		a.setNodes(incidence);
		a.setShape(this.getAreaShape());
		areas.add(a);
		return areas;
	}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		ArrayList<ElementLine> lines = new ArrayList<ElementLine>(4);
		NaturalCoordsShape lineShape = (NaturalCoordsShape)this.getLineShape();
		int numberOfNodesPerLine = lineShape.getNumberOfNodes();
		int cont =0;
		for (int i = 0; i < 4; i++) {
			ElementLine L = new ElementLine();
			L.setShape(lineShape);
			ArrayList<ElementNode> nodes = new ArrayList<ElementNode>();
			for (int j = 0; j < numberOfNodesPerLine; j++) {
				nodes.add(incidence.get(cont+j));
			}
			cont+=numberOfNodesPerLine-1;
			L.setNodes(nodes);
			lines.add(L);
		}

		return lines;
	}

	@Override
	public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
		return null;
	}

}