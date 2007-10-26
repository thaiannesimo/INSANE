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
 * A class representing the shape functions of quadrilateral C0 elements
 * @author Samuel Penna & Roque Pitangueira
 * @since September 2007
 */
public abstract class NCSQuadrilateral implements NaturalCoordsShape, Serializable{


	public IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN) {
		return null;
	}
	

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


	public ArrayList<MeshElementArea> getAreas(ArrayList<MeshElementNode> incidence) {
		ArrayList<MeshElementArea> areas = new ArrayList<MeshElementArea>();
		MeshElementArea a = new MeshElementArea();
		a.setNodes(incidence);
		a.setIntegrationPoints(this.getIntegrationPointsNaturalCoords());
		a.setShape(this.getAreaShape());
		a.setIntegrationWeights(this.getIntegrationPointsWeights());
		areas.add(a);
		return areas;
	}


	public ArrayList<MeshElementLine> getLines(ArrayList<MeshElementNode> incidence) {
		ArrayList<MeshElementLine> lines = new ArrayList<MeshElementLine>(4);
		NaturalCoordsShape lineShape = (NaturalCoordsShape)this.getLineShape();
		IVector weigts = lineShape.getIntegrationPointsWeights();
		ArrayList<Double> integrationCoords = lineShape.getIntegrationPointsNaturalCoords().getRow(0);
		int numberOfGaussPoints = integrationCoords.size();
		int numberOfNodesPerLine = lineShape.getNumberOfNodes();
		int cont =0;
		for (int i = 0; i < 4; i++) {
			MeshElementLine L = new MeshElementLine();
			L.setShape(lineShape);
			ArrayList<MeshElementNode> nodes = new ArrayList<MeshElementNode>();
			for (int j = 0; j < numberOfNodesPerLine; j++) {
				nodes.add(incidence.get(cont+j));
			}
			cont+=numberOfNodesPerLine-1;
			L.setNodes(nodes);
			L.setIntegrationWeights(weigts);
			lines.add(L);
		}

		IMatrix coords1 = new IMatrix(3,numberOfGaussPoints);
		for (int k = 0; k < numberOfGaussPoints; k++) {
			coords1.setElement(0, k, integrationCoords.get(k));
			coords1.setElement(1, k, -1.0);
			coords1.setElement(2, k, 0.0);
		}
		lines.get(0).setIntegrationPoints(coords1);

		IMatrix coords2 = new IMatrix(3,numberOfGaussPoints);
		for (int k = 0; k < numberOfGaussPoints; k++) {
			coords2.setElement(0, k, 1.0);
			coords2.setElement(1, k, integrationCoords.get(k));
			coords2.setElement(2, k, 0.0);
		}
		lines.get(1).setIntegrationPoints(coords2);

		IMatrix coords3 = new IMatrix(3,numberOfGaussPoints);
		for (int k = 0; k < numberOfGaussPoints; k++) {
			coords3.setElement(0, k, integrationCoords.get(k));
			coords3.setElement(1, k, 1.0);
			coords3.setElement(2, k, 0.0);
		}
		lines.get(2).setIntegrationPoints(coords3);

		IMatrix coords4 = new IMatrix(3,numberOfGaussPoints);
		for (int k = 0; k < numberOfGaussPoints; k++) {
			coords4.setElement(0, k, -1.0);
			coords4.setElement(1, k, integrationCoords.get(k));
			coords4.setElement(2, k, 0.0);
		}
		lines.get(3).setIntegrationPoints(coords4);

		return lines;
	}


	public ArrayList<MeshElementVolume> getVolumes(ArrayList<MeshElementNode> incidence) {
		return null;
	}

}