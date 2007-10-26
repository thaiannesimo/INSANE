/**
 * 
 */
package br.ufmg.dees.insane.model.prep.mesh.shape;

import java.io.Serializable;
import java.util.ArrayList;

import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementArea;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementLine;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementNode;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshElementVolume;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing the shape functions of unidimensional C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @version 1.0
 * @since September 2007
 *
 */
public abstract class NCSUnidimensional implements NaturalCoordsShape, Serializable  {
	

	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		return null;
	}
	

	public IMatrix getIntegrationPointsNaturalCoords(){

		IntegrationPoint ip = new GaussPoint();
		IMatrix ipMatrix = new IMatrix(1,this.getIntegrationOrder());
		for(int m = 0; m < (this.getIntegrationOrder()); m++)
		{
			ipMatrix.setElement(0, m,ip.getCoord(this.getIntegrationOrder()-1, m));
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


	public ArrayList<MeshElementArea> getAreas(ArrayList<MeshElementNode> incidence) {
		return null;
	}


	public ArrayList<MeshElementLine> getLines(ArrayList<MeshElementNode> incidence) {
		ArrayList<MeshElementLine> lines = new ArrayList<MeshElementLine>();
		MeshElementLine L = new MeshElementLine();
		L.setNodes(incidence);
		L.setIntegrationPoints(this.getIntegrationPointsNaturalCoords());
		L.setShape(this.getLineShape());
		L.setIntegrationWeights(this.getIntegrationPointsWeights());
		lines.add(L);
		return lines;
	}


	public ArrayList<MeshElementVolume> getVolumes(ArrayList<MeshElementNode> incidence) {
		return null;
	}
}