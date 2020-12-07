/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import vtk.vtkCellArray;
import vtk.vtkNativeLibrary;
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

	private vtkCellArray backgroundCellsList;
	private HashMap<String, Integer> backgroundCellsIndices;

	static {
		if (!vtkNativeLibrary.LoadAllNativeLibraries()) {
			for (vtkNativeLibrary lib : vtkNativeLibrary.values()) {
				if (!lib.IsLoaded()) {
					System.out.println(lib.GetLibraryName() + " not loaded");
				}
			}
		}
		vtkNativeLibrary.DisableOutputWindow(null);
	}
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
		this.backgroundCellsList = new vtkCellArray();
		this.backgroundCellsIndices = new HashMap<String, Integer>();
	}

	public VtkWriter(String path, String rootName) {
		this.nodesList = new vtkPoints();
		this.nodesIndices = new HashMap<String, Integer>();
		this.verticesList = new vtkPoints();
		this.verticesIndices = new HashMap<String, Integer>();
		this.integrationDomainsList = new vtkCellArray();
		this.integrationDomainsIndices = new HashMap<String, Integer>();
		this.backgroundCellsList = new vtkCellArray();
		this.backgroundCellsIndices = new HashMap<String, Integer>();

		this.vtkPath = path + File.separator + "vtk-files";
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

	public void setBackgroundCellsList(HalfEdgeDataStructure domainTopology) {
		int backgroundCellCounter = 0;
		for (Face backgroundCell : domainTopology.getFacesList()) {
			vtkPolygon polygon = new vtkPolygon();
			polygon.GetPointIds().SetNumberOfIds(backgroundCell.getVertices().size());
			int vertexIdCounter = 0;
			for (Vertex vertex : backgroundCell.getVertices()) {
				polygon.GetPointIds().SetId(vertexIdCounter, this.nodesIndices.get(
						((Node) vertex.getValue(MeshfreeModel.NODE)).getLabel()));
				vertexIdCounter++;
			}
			this.backgroundCellsList.InsertNextCell(polygon);
			this.backgroundCellsIndices.put(backgroundCell.getId(), backgroundCellCounter);
			backgroundCellCounter++;
		}
	}

	public void fillVtkIntegrationDomainsListFromInputData() {

		vtkPolyData polydata = new vtkPolyData();
		polydata.SetPoints(this.verticesList);
		polydata.SetPolys(this.integrationDomainsList);
		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
		writer.SetFileName(this.vtkPath + File.separator + this.rootName + "-spim-mesh.vtp");
		writer.AddInputDataObject(polydata);
		writer.Write();

	}

	public void fillVtkBackgroundCellsListFromInputData() {
		vtkPolyData polydata = new vtkPolyData();
		polydata.SetPoints(this.nodesList);
		polydata.SetPolys(this.backgroundCellsList);
		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
		writer.SetFileName(this.vtkPath + File.separator + this.rootName + "-spim-background-cells.vtp");
		writer.AddInputDataObject(polydata);
		writer.Write();
	}







}
