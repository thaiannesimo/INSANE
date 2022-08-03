/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.StringTokenizer;

import javax.naming.OperationNotSupportedException;

import CGAL.Kernel.Point_3;
import CGAL.Kernel.Tetrahedron_3;
import CGAL.Mesh_3.Cell_predicate;
import CGAL.Triangulation_3.CGAL_Triangulation_3;
import CGAL.Triangulation_3.Triangulation_3;
import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.TriangulationDataStructure3D;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.FacetBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.TriangularIntCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import vtk.vtkCellArray;
import vtk.vtkDoubleArray;
import vtk.vtkIdList;
import vtk.vtkIdTypeArray;
import vtk.vtkNativeLibrary;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolygon;
import vtk.vtkStringArray;
import vtk.vtkTetra;
import vtk.vtkUnstructuredGrid;
import vtk.vtkXMLPolyDataWriter;
import vtk.vtkXMLUnstructuredGridWriter;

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
	private HashMap<String, Integer> intDomainsTetrahedraCounter;
	private vtkStringArray verticesLabels;

	private vtkCellArray backgroundCellsList;
	//private HashMap<String, Integer> backgroundCellsIndices;

	//private ArrayList<vtkIdTypeArray> backgroundCellsList3D;
	//private HashMap<String, Integer> backgroundCellsIndices3D;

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
		this.intDomainsTetrahedraCounter = new HashMap<String, Integer>();
		this.backgroundCellsList = new vtkCellArray();
		this.verticesLabels = new vtkStringArray();
		//this.backgroundCellsIndices = new HashMap<String, Integer>();
		//this.backgroundCellsList3D = new ArrayList<vtkIdTypeArray>();
	}

	public VtkWriter(String path, String rootName) {
		this.nodesList = new vtkPoints();
		this.nodesIndices = new HashMap<String, Integer>();
		this.verticesList = new vtkPoints();
		this.verticesIndices = new HashMap<String, Integer>();
		this.integrationDomainsList = new vtkCellArray();
		this.integrationDomainsIndices = new HashMap<String, Integer>();
		this.intDomainsTetrahedraCounter = new HashMap<String, Integer>();
		this.backgroundCellsList = new vtkCellArray();
		this.verticesLabels = new vtkStringArray();
		//this.backgroundCellsIndices = new HashMap<String, Integer>();
		//this.backgroundCellsList3D = new ArrayList<vtkIdTypeArray>();


		this.vtkPath = path + File.separator + "vtk-files";
		File vtkDirectory = new File(vtkPath);
		if (vtkDirectory.mkdir()) {};
		this.rootName = rootName;
		File vtkFieldVarDirectory = new File(vtkPath + File.separator + "field-variables");
		if (vtkFieldVarDirectory.mkdir()) {};
		File vtkIntVarDirectory = new File(vtkPath + File.separator + "internal-variables");
		if (vtkIntVarDirectory.mkdir()) {};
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
		this.verticesLabels.SetName("Vertices labels");
		this.verticesLabels.SetNumberOfValues(verticesList.size());
		for (IntegrationCellVertex vertex : verticesList) {
			this.verticesIndices.put(vertex.getLabel(), vertexCounter);
			this.verticesList.InsertNextPoint(vertex.getPoint().getX(), 
					vertex.getPoint().getY(), vertex.getPoint().getZ());
			this.verticesLabels.InsertNextValue(vertex.getLabel());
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

	public void set3DIntegrationDomainsList(ArrayList<IntegrationDomain> integrationDomains) throws OperationNotSupportedException {
		int tetrahedronCounter = 0;
		for (IntegrationDomain integrationDomain : integrationDomains) {
			if (integrationDomain instanceof NodeBasedSmoothingDomain) {
				/*
				 * In order to be represented in the vtk format, each 3d smoothing domain is 
				 * decomposed is tetrahedra. Each tetrahedron is built using the node of the 
				 * node-based smoothing domain, and the three vertices of a triangular integration 
				 * cell. If an integration cell is on the boundary of the problem domain, the 
				 * corresponding tetrahedron is not built.
				 */
				Node node = ((NodeBasedSmoothingDomain) integrationDomain).getNode();
				String nodeVerdexId = "n-" + node.getLabel(); 
				for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
					if (intCell instanceof TriangularIntCell) {
						
						if (!intCell.getDegenerations().get(0).getMeshFreeValues().containsKey(Degeneration.FACE)) {
							vtkTetra tetrahedron = new vtkTetra();
							int v0 = this.verticesIndices.get(intCell.getIncidence().get(0).getLabel());
							int v1 = this.verticesIndices.get(intCell.getIncidence().get(1).getLabel());
							int v2 = this.verticesIndices.get(intCell.getIncidence().get(2).getLabel());
							if (!this.verticesIndices.containsKey(nodeVerdexId)) {
								int newIndex = this.verticesIndices.size();
								this.verticesIndices.put(nodeVerdexId, newIndex);
								this.verticesList.InsertNextPoint(node.getPoint().getX(), 
										node.getPoint().getY(), node.getPoint().getZ());
							}
							int v3 = this.verticesIndices.get(nodeVerdexId);
							tetrahedron.GetPointIds().SetId(0, v0);
							tetrahedron.GetPointIds().SetId(1, v1);
							tetrahedron.GetPointIds().SetId(2, v2);
							tetrahedron.GetPointIds().SetId(3, v3);
							this.integrationDomainsList.InsertNextCell(tetrahedron);
							this.integrationDomainsIndices.put(integrationDomain.getLabel() + "-" + intCell.getLabel(), tetrahedronCounter);
							tetrahedronCounter++;
						}
					} else {
						throw new OperationNotSupportedException("Operation not supported");
					}
				}
			} else if (integrationDomain instanceof FacetBasedSmoothingDomain) {
				
				/*
				 * Getting the three nodes from the facet associated to the 
				 * smoothing domain
				 */
				String id_label = ((FacetBasedSmoothingDomain) integrationDomain).getFacet();
				StringTokenizer st = new StringTokenizer(id_label, "-");
				st.nextToken();//f
				int v0 = this.verticesIndices.get("n-" + st.nextToken());
				int v1 = this.verticesIndices.get("n-" + st.nextToken());
				int v2 = this.verticesIndices.get("n-" + st.nextToken());
				
				if (integrationDomain.getIntegrationCells().size() == 4) {
					/*
					 * Getting the fourth vertex, searching for a centroid among the 
					 * incidence vertices of each integration cell.
					 */
					int v3 = 0;
					for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
						if (intCell instanceof TriangularIntCell) {
							for (IntegrationCellVertex intCellVertex : intCell.getIncidence()) {
								if (intCellVertex.getLabel().contains("c-")) {
									v3 = this.verticesIndices.get(intCellVertex.getLabel());
									break;
								}
							}
						} else {
							throw new OperationNotSupportedException("Operation not supported");
						}
					}
					vtkTetra tetrahedron = new vtkTetra();
					tetrahedron.GetPointIds().SetId(0, v0);
					tetrahedron.GetPointIds().SetId(1, v1);
					tetrahedron.GetPointIds().SetId(2, v2);
					tetrahedron.GetPointIds().SetId(3, v3);
					this.integrationDomainsList.InsertNextCell(tetrahedron);
					this.integrationDomainsIndices.put(integrationDomain.getLabel(), tetrahedronCounter);
					tetrahedronCounter++;
				} else if (integrationDomain.getIntegrationCells().size() == 6) {
					
					int v3 = 0;
					int v4 = 0;
					
					for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
						if (intCell instanceof TriangularIntCell) {
							for (IntegrationCellVertex intCellVertex : intCell.getIncidence()) {
								if (intCellVertex.getLabel().contains("c-") && v3 == 0) {
									v3 = this.verticesIndices.get(intCellVertex.getLabel());
								} else if (intCellVertex.getLabel().contains("c-") && v3 != 0) {
									v4 = this.verticesIndices.get(intCellVertex.getLabel());
									break;
								}
							}
						} else {
							throw new OperationNotSupportedException("Operation not supported");
						}
					}
					
					vtkTetra tetrahedron1 = new vtkTetra();
					tetrahedron1.GetPointIds().SetId(0, v0);
					tetrahedron1.GetPointIds().SetId(1, v1);
					tetrahedron1.GetPointIds().SetId(2, v2);
					tetrahedron1.GetPointIds().SetId(3, v3);
					this.integrationDomainsList.InsertNextCell(tetrahedron1);
					this.integrationDomainsIndices.put(integrationDomain.getLabel() + "-1", tetrahedronCounter);
					tetrahedronCounter++;
					
					vtkTetra tetrahedron2 = new vtkTetra();
					tetrahedron2.GetPointIds().SetId(0, v0);
					tetrahedron2.GetPointIds().SetId(1, v1);
					tetrahedron2.GetPointIds().SetId(2, v2);
					tetrahedron2.GetPointIds().SetId(3, v4);
					this.integrationDomainsList.InsertNextCell(tetrahedron2);
					this.integrationDomainsIndices.put(integrationDomain.getLabel() + "-2", tetrahedronCounter);
					tetrahedronCounter++;
					
				} else {
					throw new OperationNotSupportedException("Invalid Facet Based Smoothing Domain");
				}
			} else {
				throw new OperationNotSupportedException("Operation not supported");
			}//End of check of SD type
		}

	}

	public void setBackgroundCellsList(HalfEdgeDataStructure domainTopology) {
		//int backgroundCellCounter = 0;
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
			//this.backgroundCellsIndices.put(backgroundCell.getId(), backgroundCellCounter);
			//backgroundCellCounter++;
		}
	}

	public void setBackgroundCellsList(HashMap<String, TriangulationDataStructure3D> domainTopologies, Model model) {
		//int backgroundCellCounter = 0;
		for (TriangulationDataStructure3D triangulationDs : domainTopologies.values()) {
			Triangulation_3 cgalTriangulation = triangulationDs.getCgalTriangulation();
			//			vtkIdTypeArray idArray = new vtkIdTypeArray();
			vtkTetra tetrahedron = new vtkTetra();
			for (CGAL.Triangulation_3.Triangulation_3_Cell_handle cell : cgalTriangulation.finite_cells()) {
				for (int i = 0; i < 4; i++) {
					CGAL.Kernel.Point_3 point = cell.vertex(i).point();
					Node node = model.getNode(point.x(), point.y(), point.z());
					tetrahedron.GetPointIds().SetId(i, this.nodesIndices.get(node.getLabel()));
					//					idArray.InsertNextValue(this.nodesIndices.get(node.getLabel()));
				}
				this.backgroundCellsList.InsertNextCell(tetrahedron);
				//				this.backgroundCellsList3D.add(idArray);
			}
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

	public void fillVtk3DIntegrationDomainsListFromInputData() {
		vtkUnstructuredGrid unstructuredGrid = new vtkUnstructuredGrid();
		unstructuredGrid.SetPoints(this.verticesList);
		unstructuredGrid.SetCells(10, integrationDomainsList);
		//		unstructuredGrid.GetPointData().AddArray(this.verticesLabels);
		vtkXMLUnstructuredGridWriter writer = new vtkXMLUnstructuredGridWriter();
		writer.SetFileName(this.vtkPath + File.separator + this.rootName + "-spim-mesh.vtu");
		writer.AddInputDataObject(unstructuredGrid);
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

	public void fillVtk3DBackgroundCellsListFromInputData() {
		vtkUnstructuredGrid unstructuredGrid = new vtkUnstructuredGrid();
		unstructuredGrid.SetPoints(this.nodesList);
		unstructuredGrid.SetCells(10, this.backgroundCellsList);//10 is the internal identifier for a tetrahedron
		vtkXMLUnstructuredGridWriter writer = new vtkXMLUnstructuredGridWriter();
		writer.SetFileName(this.vtkPath + File.separator + this.rootName + "-spim-background-cells.vtu");
		writer.AddInputDataObject(unstructuredGrid);
		writer.Write();
	}

	public void fillNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
		//Preparing the vtk objects that will store the field variables for each step
		vtkDoubleArray displacements = new vtkDoubleArray();
		displacements.SetNumberOfComponents(3);
		displacements.SetName("displacements");
		displacements.SetNumberOfTuples(nodesList.size());

		ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
		for (String fieldVarLabel : analysisModel.getDofLabels().getStringPointValue()) {
			if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) 
					&& (!fieldVarLabel.equals("Dz"))) {
				vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
				otherFieldVariable.SetNumberOfTuples(nodesList.size());
				otherFieldVariable.SetName(fieldVarLabel);
				otherFieldVariables.add(otherFieldVariable);
			}
		}

		ArrayList<String> fieldVarLabel = analysisModel.getDofLabels().getStringPointValue();
		int nodeCounter = 0;
		for (Node node : nodesList) {
			ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE)
					.getDoublePointValue();
			int nodeIndex = this.nodesIndices.get(node.getLabel());
			int variableCounter = 0;
			int otherVariablesCounter = 0;
			double dx = 0.0;
			double dy = 0.0;
			double dz = 0.0;
			for (double variableValue : stateVariables) {
				if (fieldVarLabel.get(variableCounter).equals("Dx")) {
					dx = variableValue;
				} else if (fieldVarLabel.get(variableCounter).equals("Dy")) {
					dy = variableValue;
				} else if (fieldVarLabel.get(variableCounter).equals("Dz")) {
					dz = variableValue;
				} else {
					otherFieldVariables.get(otherVariablesCounter).SetValue(nodeIndex, variableValue);
					otherVariablesCounter++;
				}
				variableCounter++;
			}
			displacements.SetTuple3(nodeIndex, dx, dy, dz);
			nodeCounter++;
		}

		vtkPolyData polydata = new vtkPolyData();
		polydata.SetPoints(this.nodesList);
		polydata.SetPolys(this.backgroundCellsList);
		polydata.GetPointData().AddArray(displacements);
		for (vtkDoubleArray value : otherFieldVariables) {
			polydata.GetPointData().AddArray(value);
		}

		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

		writer.SetFileName(this.vtkPath + File.separator + "field-variables" 
				+ File.separator + this.rootName 
				+ "step-" + step + ".vtp");
		writer.AddInputDataObject(polydata);
		writer.Write();


	}

	public void fillSmoothingDomainsResults(ArrayList<IntegrationDomain> integrationDomains, 
			AnalysisModel analysisModel, String step) {

		String[] internalVariables = analysisModel.getInternalVariablesLabels();
		String[] dualInternalVariables = analysisModel.getDualInternalVariablesLabels();
		HashMap<String, vtkDoubleArray> smoothingDomainsVariables = new HashMap<String, vtkDoubleArray>();
		//		ArrayList<vtkDoubleArray> smoothingDomainsVariables = new ArrayList<vtkDoubleArray>();
		for (String variable : internalVariables) {
			vtkDoubleArray variablesArray = new vtkDoubleArray();
			variablesArray.SetNumberOfTuples(integrationDomains.size());
			variablesArray.SetName(variable);
			smoothingDomainsVariables.put(variable, variablesArray);
		}
		for (String variable : dualInternalVariables) {
			vtkDoubleArray variablesArray = new vtkDoubleArray();
			variablesArray.SetNumberOfTuples(integrationDomains.size());
			variablesArray.SetName(variable);
			smoothingDomainsVariables.put(variable, variablesArray);
		}

		for (IntegrationDomain integrationDomain : integrationDomains) {
			if (integrationDomain instanceof SmoothingDomain) {
				Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

				//Appending the internal variables
				IVector intVar;
				if (((SmoothingDomain) integrationDomain).getAnalysisModel() instanceof 
						PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
					intVar = ((SmoothingDomain) integrationDomain).getGreenLagrangeStrainTensor();
				} else {
					intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
				}
				int internalVariablesCounter = 0;
				for (double value : intVar.getVector()) {
					smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
					.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
							value);
					internalVariablesCounter++;
				}

				//Appending the dual internal variables
				IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
				int dualInternalVariablesCounter = 0;
				for (double value : dualIntVar.getVector()) {
					smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
					.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
							value);
					dualInternalVariablesCounter++;
				}


				//Appending the constitutive variables
				//TODO

			} else {
				throw new UnsupportedOperationException("Operation not supported"); 
			}


		}
		vtkPolyData polydata = new vtkPolyData();
		polydata.SetPoints(this.verticesList);
		polydata.SetPolys(this.integrationDomainsList);
		for (vtkDoubleArray value : smoothingDomainsVariables.values()) {
			polydata.GetCellData().AddArray(value);
		}

		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

		writer.SetFileName(this.vtkPath + File.separator + "internal-variables" 
				+ File.separator + this.rootName 
				+ "step-" + step + ".vtp");
		writer.AddInputDataObject(polydata);
		writer.Write();


	}

	public void fill3dNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
		//Preparing the vtk objects that will store the field variables for each step
		vtkDoubleArray displacements = new vtkDoubleArray();
		displacements.SetNumberOfComponents(3);
		displacements.SetName("displacements");
		displacements.SetNumberOfTuples(nodesList.size());

		ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
		for (String fieldVarLabel : analysisModel.getDofLabels().getStringPointValue()) {
			if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) 
					&& (!fieldVarLabel.equals("Dz"))) {
				vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
				otherFieldVariable.SetNumberOfTuples(nodesList.size());
				otherFieldVariable.SetName(fieldVarLabel);
				otherFieldVariables.add(otherFieldVariable);
			}
		}

		ArrayList<String> fieldVarLabel = analysisModel.getDofLabels().getStringPointValue();
		int nodeCounter = 0;
		for (Node node : nodesList) {
			ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE)
					.getDoublePointValue();
			int nodeIndex = this.nodesIndices.get(node.getLabel());
			int variableCounter = 0;
			int otherVariablesCounter = 0;
			double dx = 0.0;
			double dy = 0.0;
			double dz = 0.0;
			for (double variableValue : stateVariables) {
				if (fieldVarLabel.get(variableCounter).equals("Dx")) {
					dx = variableValue;
				} else if (fieldVarLabel.get(variableCounter).equals("Dy")) {
					dy = variableValue;
				} else if (fieldVarLabel.get(variableCounter).equals("Dz")) {
					dz = variableValue;
				} else {
					otherFieldVariables.get(otherVariablesCounter).SetValue(nodeIndex, variableValue);
					otherVariablesCounter++;
				}
				variableCounter++;
			}
			displacements.SetTuple3(nodeIndex, dx, dy, dz);
			nodeCounter++;
		}

		vtkUnstructuredGrid unstructuredGrid = new vtkUnstructuredGrid();
		unstructuredGrid.SetPoints(this.nodesList);
		unstructuredGrid.SetCells(10, this.backgroundCellsList);
		unstructuredGrid.GetPointData().AddArray(displacements);
		for (vtkDoubleArray value : otherFieldVariables) {
			unstructuredGrid.GetPointData().AddArray(value);
		}
		vtkXMLUnstructuredGridWriter writer = new vtkXMLUnstructuredGridWriter();
		writer.SetFileName(this.vtkPath + File.separator + "field-variables" 
				+ File.separator + this.rootName 
				+ "step-" + step + ".vtu");
		writer.AddInputDataObject(unstructuredGrid);
		writer.Write();
	}

	public void fill3dSmoothingDomainsResults(ArrayList<IntegrationDomain> integrationDomains, 
			AnalysisModel analysisModel, String step) {

		String[] internalVariables = analysisModel.getInternalVariablesLabels();
		String[] dualInternalVariables = analysisModel.getDualInternalVariablesLabels();
		HashMap<String, vtkDoubleArray> smoothingDomainsVariables = new HashMap<String, vtkDoubleArray>();
		//		ArrayList<vtkDoubleArray> smoothingDomainsVariables = new ArrayList<vtkDoubleArray>();
		for (String variable : internalVariables) {
			vtkDoubleArray variablesArray = new vtkDoubleArray();
//			variablesArray.SetNumberOfTuples(integrationDomains.size());
			variablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
			variablesArray.SetName(variable);
			smoothingDomainsVariables.put(variable, variablesArray);
		}
		for (String variable : dualInternalVariables) {
			vtkDoubleArray variablesArray = new vtkDoubleArray();
//			variablesArray.SetNumberOfTuples(integrationDomains.size());
			variablesArray.SetNumberOfTuples(integrationDomainsIndices.size());
			variablesArray.SetName(variable);
			smoothingDomainsVariables.put(variable, variablesArray);
		}
		
		//Adding the labels of the constitutive variables
		//TODO see how to generalise
		Degeneration aux = ((SmoothingDomain) integrationDomains.get(0)).getDg();
		if (aux.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

			//The constitutive variables labels
			String[] cvLabels = aux.getRepresentation().getCm().getConstitutiveVariablesLabels();
			for (int i = 0; i < cvLabels.length; i++) {
				vtkDoubleArray variablesArray = new vtkDoubleArray();
				variablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
				variablesArray.SetName(cvLabels[i]);
				smoothingDomainsVariables.put(cvLabels[i], variablesArray);
			}
		}

		for (IntegrationDomain integrationDomain : integrationDomains) {
			if (integrationDomain instanceof NodeBasedSmoothingDomain) {
				Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

				IVector intVar;
				if (((SmoothingDomain) integrationDomain).getAnalysisModel() instanceof 
						PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
					intVar = ((SmoothingDomain) integrationDomain).getGreenLagrangeStrainTensor();
				} else {
					intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
				}
				
				IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
				
				for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
					String tetrahedronLabel = integrationDomain.getLabel() + "-" + intCell.getLabel();
					if (this.integrationDomainsIndices.containsKey(tetrahedronLabel)) {
						int internalVariablesCounter = 0;
						for (double value : intVar.getVector()) {
							smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
							.SetValue(this.integrationDomainsIndices.get(tetrahedronLabel), value);
							internalVariablesCounter++;
						}
						int dualInternalVariablesCounter = 0;
						for (double value : dualIntVar.getVector()) {
							smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
							.SetValue(this.integrationDomainsIndices.get(tetrahedronLabel), value);
							dualInternalVariablesCounter++;
						}
					}
				}


				//Appending the constitutive variables
				//TODO

			} else if(integrationDomain instanceof FacetBasedSmoothingDomain) {
				
				Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

				IVector intVar;
				if (((SmoothingDomain) integrationDomain).getAnalysisModel() instanceof 
						PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
					intVar = ((SmoothingDomain) integrationDomain).getGreenLagrangeStrainTensor();
				} else {
					intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
				}
				
				IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
				
				if (integrationDomain.getIntegrationCells().size() == 4) { 

					int internalVariablesCounter = 0;
					for (double value : intVar.getVector()) {
						smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
						internalVariablesCounter++;
					}
					int dualInternalVariablesCounter = 0;
					for (double value : dualIntVar.getVector()) {
						smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
						dualInternalVariablesCounter++;
					}
					
					//Adding the value of the constitutive variables
					//TODO see how to generalise
					if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

						//The constitutive variables labels
						String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
						for (int i = 0; i < cvLabels.length; i++) {
							double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
							smoothingDomainsVariables.get(cvLabels[i]).SetValue(
									this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
									value);
						}
					}
					

				} else if (integrationDomain.getIntegrationCells().size() == 6) {

					int internalVariablesCounter = 0;
					for (double value : intVar.getVector()) {
						smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel() + "-1"), value);
						smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel() + "-2"), value);
						internalVariablesCounter++;
					}
					int dualInternalVariablesCounter = 0;
					for (double value : dualIntVar.getVector()) {
						smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel() + "-1"), value);
						smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel() + "-2"), value);
						dualInternalVariablesCounter++;
					}
					
					//Adding the value of the constitutive variables
					//TODO see how to generalise
					if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

						//The constitutive variables labels
						String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
						for (int i = 0; i < cvLabels.length; i++) {
							double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
							smoothingDomainsVariables.get(cvLabels[i]).SetValue(
									this.integrationDomainsIndices.get(integrationDomain.getLabel() + "-1"), 
									value);
							smoothingDomainsVariables.get(cvLabels[i]).SetValue(
									this.integrationDomainsIndices.get(integrationDomain.getLabel() + "-2"), 
									value);
						}
					}
					
				} else {
					throw new UnsupportedOperationException("Operation not supported"); 
				}

				
			} else {
				throw new UnsupportedOperationException("Operation not supported"); 
			}


		}
		vtkUnstructuredGrid unstructuredGrid = new vtkUnstructuredGrid();
		unstructuredGrid.SetPoints(this.verticesList);
		unstructuredGrid.SetCells(10, this.integrationDomainsList);
		for (vtkDoubleArray value : smoothingDomainsVariables.values()) {
			unstructuredGrid.GetCellData().AddArray(value);
		}
		vtkXMLUnstructuredGridWriter writer = new vtkXMLUnstructuredGridWriter();
		writer.SetFileName(this.vtkPath + File.separator + "internal-variables" 
				+ File.separator + this.rootName 
				+ "step-" + step + ".vtu");
		writer.AddInputDataObject(unstructuredGrid);
		writer.Write();

	}











}
