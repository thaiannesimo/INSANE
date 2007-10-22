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
		v.setIntegrationPoints(this.getIntegrationPointsNaturalCoords());
		v.setShape(this);
		v.setIntegrationWeights(this.getIntegrationPointsWeights());
		volume.add(v);
		return volume;
	}

	@Override
	public ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence) {
			ArrayList<ElementArea> areas = new ArrayList<ElementArea>(6);
			NaturalCoordsShape areaShape = (NaturalCoordsShape)this.getAreaShape();
			IVector weigts = areaShape.getIntegrationPointsWeights();
			IMatrix integrationCoords = areaShape.getIntegrationPointsNaturalCoords();
			areas.add(this.getA1(incidence, integrationCoords));
			areas.add(this.getA2(incidence, integrationCoords));
			areas.add(this.getA3(incidence, integrationCoords));
			areas.add(this.getA4(incidence, integrationCoords));
			areas.add(this.getA5(incidence, integrationCoords));
			areas.add(this.getA6(incidence, integrationCoords));
			Iterator<ElementArea> it = areas.iterator();
			while (it.hasNext()) {
				ElementArea area = it.next();
				area.setIntegrationWeights(weigts);
				area.setShape(areaShape);
			}
			return areas;
		}

	@Override
	public ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence) {
		ArrayList<ElementLine> lines = new ArrayList<ElementLine>(12);
		NaturalCoordsShape lineShape = (NaturalCoordsShape)this.getLineShape();
		IVector weigts = lineShape.getIntegrationPointsWeights();
		IMatrix integrationCoords = lineShape.getIntegrationPointsNaturalCoords();
		lines.add(this.getL1(incidence, integrationCoords));
		lines.add(this.getL2(incidence, integrationCoords));
		lines.add(this.getL3(incidence, integrationCoords));
		lines.add(this.getL4(incidence, integrationCoords));
		lines.add(this.getL5(incidence, integrationCoords));
		lines.add(this.getL6(incidence, integrationCoords));
		lines.add(this.getL7(incidence, integrationCoords));
		lines.add(this.getL8(incidence, integrationCoords));
		lines.add(this.getL9(incidence, integrationCoords));
		lines.add(this.getL10(incidence, integrationCoords));
		lines.add(this.getL11(incidence, integrationCoords));
		lines.add(this.getL12(incidence, integrationCoords));
		Iterator<ElementLine> it = lines.iterator();
		while (it.hasNext()) {
			ElementLine line = it.next();
			line.setIntegrationWeights(weigts);
			line.setShape(lineShape);
		}
		return lines;
	}
	private ElementArea getA1(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, 1.0);
		}
		ElementArea A = new ElementArea();
		A.setNodes(this.getNodesOfA1(incidence));
		A.setIntegrationPoints(coords);
		return A;
	}
	private ElementArea getA2(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(1,k));
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, -1.0);
		}
		ElementArea A = new ElementArea();
		A.setNodes(this.getNodesOfA2(incidence));
		A.setIntegrationPoints(coords);
		return A;
	}
	private ElementArea getA3(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		ElementArea A = new ElementArea();
		A.setNodes(this.getNodesOfA3(incidence));
		A.setIntegrationPoints(coords);
		return A;
	}
	private ElementArea getA4(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, integrationCoords.getElement(1,k));
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		ElementArea A = new ElementArea();
		A.setNodes(this.getNodesOfA4(incidence));
		A.setIntegrationPoints(coords);
		return A;
	}
	private ElementArea getA5(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, integrationCoords.getElement(1,k));
		}
		ElementArea A = new ElementArea();
		A.setNodes(this.getNodesOfA5(incidence));
		A.setIntegrationPoints(coords);
		return A;
	}
	private ElementArea getA6(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, integrationCoords.getElement(1,k));
		}
		ElementArea A = new ElementArea();
		A.setNodes(this.getNodesOfA6(incidence));
		A.setIntegrationPoints(coords);
		return A;
	}
	
	private ElementLine getL1(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, -1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL1(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL2(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, -1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL2(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL3(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, -1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL3(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL4(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, -1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL4(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL5(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, 1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL5(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL6(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, 1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL6(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL7(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, integrationCoords.getElement(0,k));
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, 1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL7(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL8(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, integrationCoords.getElement(0,k));
			coords.setElement(2, k, 1.0);
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL8(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL9(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL9(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL10(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, 1.0);
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL10(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL11(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, 1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL11(incidence));
		L.setIntegrationPoints(coords);
		return L;
	}
	private ElementLine getL12(ArrayList<ElementNode> incidence, IMatrix integrationCoords) {
		IMatrix coords = new IMatrix(3,integrationCoords.getNumCol());
		for (int k = 0; k < integrationCoords.getNumCol(); k++) {
			coords.setElement(0, k, -1.0);
			coords.setElement(1, k, -1.0);
			coords.setElement(2, k, integrationCoords.getElement(0,k));
		}
		ElementLine L = new ElementLine();
		L.setNodes(this.getNodesOfL12(incidence));
		L.setIntegrationPoints(coords);
		return L;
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