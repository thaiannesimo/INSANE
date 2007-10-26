/**
 * 
 */
package br.ufmg.dees.insane.model.prep.mesh.shape;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;

import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementArea;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementLine;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementNode;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementVolume;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing the shape functions of tetrahedral C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSTetrahedral implements NaturalCoordsShape, Serializable  {
	

	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		return null;
	}

	public IMatrix getIntegrationPointsNaturalCoords(){

		IntegrationPoint ip = new GaussPoint();
		IMatrix ipMatrix = new IMatrix(3,this.getIntegrationOrder());
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			ipMatrix.setElement(0, m,ip.getCoord(this.getIntegrationOrder()-1, 4*m));
			ipMatrix.setElement(1, m,ip.getCoord(this.getIntegrationOrder()-1, 4*m+1));
			ipMatrix.setElement(2, m,ip.getCoord(this.getIntegrationOrder()-1, 4*m+2));
		}
		return ipMatrix;
	}	


	public IVector getIntegrationPointsWeights(){
		IntegrationPoint ip = new GaussPoint();
		IVector weight = new IVector(this.getIntegrationOrder());
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			weight.setElement(m, ip.getWeight(this.getIntegrationOrder()-1, m));
		}
		return weight;
	}


	public ArrayList<MeshElementVolume> getVolumes(ArrayList<MeshElementNode> incidence) {
		ArrayList<MeshElementVolume> volume = new ArrayList<MeshElementVolume>();
		MeshElementVolume v = new MeshElementVolume();
		v.setNodes(incidence);
		v.setIntegrationPoints(this.getIntegrationPointsNaturalCoords());
		v.setShape(this);
		v.setIntegrationWeights(this.getIntegrationPointsWeights());
		volume.add(v);
		return volume;
	}


	public ArrayList<MeshElementArea> getAreas(ArrayList<MeshElementNode> incidence) {
			ArrayList<MeshElementArea> areas = new ArrayList<MeshElementArea>(4);
			NaturalCoordsShape areaShape = (NaturalCoordsShape)this.getAreaShape();
			IVector weigts = areaShape.getIntegrationPointsWeights();
			IMatrix integrationCoords = areaShape.getIntegrationPointsNaturalCoords();
			areas.add(this.getA1(incidence, integrationCoords));
			areas.add(this.getA2(incidence, integrationCoords));
			areas.add(this.getA3(incidence, integrationCoords));
			areas.add(this.getA4(incidence, integrationCoords));
			Iterator<MeshElementArea> it = areas.iterator();
			while (it.hasNext()) {
				MeshElementArea area = it.next();
				area.setIntegrationWeights(weigts);
				area.setShape(areaShape);
			}
			return areas;
		}


	public ArrayList<MeshElementLine> getLines(ArrayList<MeshElementNode> incidence) {
		ArrayList<MeshElementLine> lines = new ArrayList<MeshElementLine>(6);
		NaturalCoordsShape lineShape = (NaturalCoordsShape)this.getLineShape();
		IVector weigts = lineShape.getIntegrationPointsWeights();
		IMatrix integrationCoords = lineShape.getIntegrationPointsNaturalCoords();
		lines.add(this.getL1(incidence, integrationCoords));
		lines.add(this.getL2(incidence, integrationCoords));
		lines.add(this.getL3(incidence, integrationCoords));
		lines.add(this.getL4(incidence, integrationCoords));
		lines.add(this.getL5(incidence, integrationCoords));
		lines.add(this.getL6(incidence, integrationCoords));
		Iterator<MeshElementLine> it = lines.iterator();
		while (it.hasNext()) {
			MeshElementLine line = it.next();
			line.setIntegrationWeights(weigts);
			line.setShape(lineShape);
		}
		return lines;
	}
	
	protected abstract MeshElementArea getA1(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementArea getA2(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementArea getA3(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementArea getA4(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	
	protected abstract MeshElementLine getL1(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementLine getL2(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementLine getL3(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementLine getL4(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementLine getL5(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
	protected abstract MeshElementLine getL6(ArrayList<MeshElementNode> incidence, IMatrix integrationCoords);
}