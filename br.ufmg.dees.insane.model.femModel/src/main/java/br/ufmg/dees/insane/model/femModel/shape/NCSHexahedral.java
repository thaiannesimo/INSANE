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
	
	
	protected abstract ElementArea getA1(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementArea getA2(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementArea getA3(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementArea getA4(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementArea getA5(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementArea getA6(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	
	
	protected abstract ElementLine getL1(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL2(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL3(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL4(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL5(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL6(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL7(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL8(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL9(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL10(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL11(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	protected abstract ElementLine getL12(ArrayList<ElementNode> incidence, IMatrix integrationCoords);
	
	
	
	
}