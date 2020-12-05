/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import vtk.vtkCellArray;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolygon;
import vtk.vtkXMLPolyDataWriter;

/**
 * @author lapo
 *
 */
public class VtkWriter {
	
	private String vtkPath;
	private String rootName;
	
	private vtkPoints nodesList;
	private HashMap<String, Integer> nodesIndices;
	
	private vtkPoints verticesList;
	private HashMap<String, Integer> verticesIndices;
	
	private vtkCellArray integrationDomainsList;
	private HashMap<String, Integer> integrationDomainsIndices;

	/**
	 * 
	 */
	public VtkWriter() {
		this.nodesList = new vtkPoints();
		this.nodesIndices = new HashMap<String, Integer>();
		this.verticesList = new vtkPoints();
		this.verticesIndices = new HashMap<String, Integer>();
		this.integrationDomainsList = new vtkCellArray();
		this.integrationDomainsIndices = new HashMap<String, Integer>();
	}
	
	public VtkWriter(String path, String rootName) {
		this.nodesList = new vtkPoints();
		this.nodesIndices = new HashMap<String, Integer>();
		this.verticesList = new vtkPoints();
		this.verticesIndices = new HashMap<String, Integer>();
		this.integrationDomainsList = new vtkCellArray();
		this.integrationDomainsIndices = new HashMap<String, Integer>();
		
		this.vtkPath = path + File.pathSeparator + "vtk-files";
		File vtkDirectory = new File(vtkPath);
		if (vtkDirectory.mkdir()) {};
		this.rootName = rootName;
	}
	
	public void SetNodesList(ArrayList<Node> nodesList) {
		int nodeCounter = 0;
		for (Node node : nodesList) {
			this.nodesIndices.put(node.getLabel(), nodeCounter);
			this.nodesList.InsertNextPoint(node.getX(), node.getY(), node.getZ());
			nodeCounter++;
		}
	}
	
	public void SetVerticesList(ArrayList<IntegrationCellVertex> verticesList) {
		int vertexCounter = 0;
		for (IntegrationCellVertex vertex : verticesList) {
			this.verticesIndices.put(vertex.getLabel(), vertexCounter);
			this.verticesList.InsertNextPoint(vertex.getPoint().getX(), 
					vertex.getPoint().getY(), vertex.getPoint().getZ());
			vertexCounter++;
		}
	}
	
	public void setIntegrationDomainsList(ArrayList<IntegrationDomain> integrationDomains) {
		int integrationDomainCounter = 0;
		for (IntegrationDomain integrationDomain : integrationDomains) {
			vtkPolygon polygon = new vtkPolygon();
			polygon.GetPointIds().SetNumberOfIds(integrationDomain.getIntegrationCells().size());
			int vertexIdCounter = 0;
			for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
				//Get the second vertex of each integration cell
				IntegrationCellVertex vertex = intCell.getIncidence().get(
						intCell.getIncidence().size() - 1);
				polygon.GetPointIds().SetId(vertexIdCounter, this.verticesIndices.get(vertex.getLabel()));
				vertexIdCounter++;
			}
			this.integrationDomainsList.InsertNextCell(polygon);
			this.integrationDomainsIndices.put(integrationDomain.getLabel(), integrationDomainCounter);
			integrationDomainCounter++;
		}
		
	}
 	
	public void fillVtkIntegrationDomainsListFromInputData() {
		
		vtkPolyData polydata = new vtkPolyData();
		polydata.SetPoints(this.verticesList);
		polydata.SetPolys(this.integrationDomainsList);
		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
		writer.SetFileName(this.vtkPath + File.pathSeparator + this.rootName + "spim-mesh.vtp");
		writer.AddInputDataObject(polydata);
		writer.Write();
		
	}

	

}
