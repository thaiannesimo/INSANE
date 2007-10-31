/**
 * 
 */
package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.model.femModel.node.ElementArea;
import br.ufmg.dees.insane.model.femModel.node.ElementLine;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.ElementVolume;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing the shape functions of hexahedral C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSHexahedral implements NaturalCoordsShape, Serializable  {

	@Override
	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		return null;
	}

	@Override
	public IMatrix getIntegrationPointsNaturalCoords(){

		IntegrationPoint ip = new GaussPoint();
		IMatrix ipMatrix = new IMatrix(3,this.getIntegrationOrder()*this.getIntegrationOrder()*this.getIntegrationOrder());
		int cont = 0;
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			for(int q = 0; q < (this.getIntegrationOrder()); q++)
			{
				for(int r = 0; r < (this.getIntegrationOrder()); r++)
				{
					ipMatrix.setElement(0, cont,ip.getCoord(this.getIntegrationOrder()-1, m));
					ipMatrix.setElement(1, cont,ip.getCoord(this.getIntegrationOrder()-1, q));
					ipMatrix.setElement(2, cont,ip.getCoord(this.getIntegrationOrder()-1, r));
					cont++;
				}

			}
		}
		return ipMatrix;
	}

	@Override
	public IVector getIntegrationPointsWeights(){
		IntegrationPoint ip = new GaussPoint();
		IVector weight = new IVector(this.getIntegrationOrder()*this.getIntegrationOrder()*this.getIntegrationOrder());
		int cont = 0;
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			for(int q = 0; q < (this.getIntegrationOrder()); q++)
			{
				for(int r = 0; r < (this.getIntegrationOrder()); r++)
				{
					weight.setElement(cont, ip.getWeight(this.getIntegrationOrder()-1, m)*ip.getWeight(this.getIntegrationOrder()-1, q)*ip.getWeight(this.getIntegrationOrder()-1, r));
					cont++;
				}
			}
		}
		return weight;
	}

	@Override
	public ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence) {
		ArrayList<ElementVolume> volume = new ArrayList<ElementVolume>();
		ElementVolume v = new ElementVolume();
		v.setNodes(incidence);
		v.setShape(this);
		volume.add(v);
		return volume;
	}

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
		ArrayList<ElementArea> areas = new ArrayList<ElementArea>(6);
		for (int i = 0; i <6; i++) {
			areas.add(new ElementArea());
		}
		areas.get(0).setNodes(this.getNodesOfA1(incidence));
		areas.get(1).setNodes(this.getNodesOfA2(incidence));
		areas.get(2).setNodes(this.getNodesOfA3(incidence));
		areas.get(3).setNodes(this.getNodesOfA4(incidence));
		areas.get(4).setNodes(this.getNodesOfA5(incidence));
		areas.get(5).setNodes(this.getNodesOfA6(incidence));
		NaturalCoordsShape areaShape = (NaturalCoordsShape)this.getAreaShape();
		Iterator<ElementArea> it = areas.iterator();
		while (it.hasNext()) {
			ElementArea area = it.next();
			area.setShape(areaShape);
		}
		return areas;
	}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		ArrayList<ElementLine> lines = new ArrayList<ElementLine>(12);
		for (int i = 0; i <12; i++) {
			lines.add(new ElementLine());
		}
		lines.get(0).setNodes(this.getNodesOfL1(incidence));
		lines.get(1).setNodes(this.getNodesOfL2(incidence));
		lines.get(2).setNodes(this.getNodesOfL3(incidence));
		lines.get(3).setNodes(this.getNodesOfL4(incidence));
		lines.get(4).setNodes(this.getNodesOfL5(incidence));
		lines.get(5).setNodes(this.getNodesOfL6(incidence));
		lines.get(6).setNodes(this.getNodesOfL7(incidence));
		lines.get(7).setNodes(this.getNodesOfL8(incidence));
		lines.get(8).setNodes(this.getNodesOfL9(incidence));
		lines.get(9).setNodes(this.getNodesOfL10(incidence));
		lines.get(10).setNodes(this.getNodesOfL11(incidence));
		lines.get(11).setNodes(this.getNodesOfL12(incidence));
		NaturalCoordsShape lineShape = (NaturalCoordsShape)this.getLineShape();
		Iterator<ElementLine> it = lines.iterator();
		while (it.hasNext()) {
			ElementLine line = it.next();
			line.setShape(lineShape);
		}
		return lines;
	}

	protected abstract ArrayList<ElementNode> getNodesOfA1(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfA2(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfA3(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfA4(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfA5(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfA6(ArrayList<ElementNode> incidence);

	protected abstract ArrayList<ElementNode> getNodesOfL1(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL2(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL3(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL4(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL5(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL6(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL7(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL8(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL9(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL10(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL11(ArrayList<ElementNode> incidence);
	protected abstract ArrayList<ElementNode> getNodesOfL12(ArrayList<ElementNode> incidence);

}