/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PhaseFieldStaggeredAnalysisModelMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.map.IHashMap;

import vtk.vtkCellArray;
import vtk.vtkDoubleArray;
import vtk.vtkMultiBlockDataSet;
import vtk.vtkNativeLibrary;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolygon;
import vtk.vtkXMLMultiBlockDataWriter;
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
	
	private vtkCellArray elementsList;
	private HashMap<String, Integer> elementsIndices;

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
    this.elementsList = new vtkCellArray();
    this.elementsIndices = new HashMap<String, Integer>();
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
    this.elementsList = new vtkCellArray();
    this.elementsIndices = new HashMap<String, Integer>();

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
	  this.nodesList = new vtkPoints();
    this.nodesIndices = new HashMap<String, Integer>();
		int nodeCounter = 0;
		for (Node node : nodesList) {
			this.nodesIndices.put(node.getLabel(), nodeCounter);
			this.nodesList.InsertNextPoint(node.getX(), node.getY(), node.getZ());
			nodeCounter++;
		}
	}

	public void SetVerticesList(ArrayList<IntegrationCellVertex> verticesList) {
	  this.verticesList = new vtkPoints();
    this.verticesIndices = new HashMap<String, Integer>();
		int vertexCounter = 0;
		for (IntegrationCellVertex vertex : verticesList) {
			this.verticesIndices.put(vertex.getLabel(), vertexCounter);
			this.verticesList.InsertNextPoint(vertex.getPoint().getX(), 
					vertex.getPoint().getY(), vertex.getPoint().getZ());
			vertexCounter++;
		}
	}
	
	public void setIntegrationDomainsList(ArrayList<IntegrationDomain> integrationDomains) {
	  this.integrationDomainsList = new vtkCellArray();
    this.integrationDomainsIndices = new HashMap<String, Integer>();
	  int integrationDomainCounter = 0;
		for (IntegrationDomain integrationDomain : integrationDomains) {
			if (integrationDomain instanceof NodeBasedSmoothingDomain) {
				/*
				 * If the integration domain is a node-based smoothing domain 
				 * it's necessary to divide it into triangles in order to 
				 * represent correctly the internal variables in Paraview
				 */

				//Adding the node to the list of vertices
				Node node = ((NodeBasedSmoothingDomain) integrationDomain).getNode();
				int position = this.verticesIndices.size();
				String nodeLabel = "node-" + node.getLabel();
				this.verticesIndices.put(nodeLabel, position);
				this.verticesList.InsertNextPoint(node.getPoint().getX(), 
						node.getPoint().getY(), node.getPoint().getZ());

				int intCellCounter = 1;
				for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
					vtkPolygon polygon = new vtkPolygon();
					polygon.GetPointIds().SetNumberOfIds(3);
					polygon.GetPointIds().SetId(0, this.verticesIndices.get(intCell.getIncidence().get(0).getLabel()));
					polygon.GetPointIds().SetId(1, this.verticesIndices.get(intCell.getIncidence().get(1).getLabel()));
					polygon.GetPointIds().SetId(2, this.verticesIndices.get(nodeLabel));

					String label = integrationDomain.getLabel() + "-" + intCellCounter;

					this.integrationDomainsList.InsertNextCell(polygon);
					this.integrationDomainsIndices.put(label, integrationDomainCounter);
					integrationDomainCounter++;
					intCellCounter++;
				}
			} else {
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

	}

	public void setBackgroundCellsList(IHashMap<String, HalfEdgeDataStructure> topologicalDomains) {
	  this.backgroundCellsList = new vtkCellArray();
    this.backgroundCellsIndices = new HashMap<String, Integer>();
	  int backgroundCellCounter = 0;
		for (HalfEdgeDataStructure heds : topologicalDomains.values()) {
			for (Face backgroundCell : heds.getFacesList()) {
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
	}

	public void setFiniteElementsList(ArrayList<Element> elementsList) {
	  this.elementsList = new vtkCellArray();
    this.elementsIndices = new HashMap<String, Integer>();
		int finiteElementsCounter = 0;
		for (Element element : elementsList) {
			vtkPolygon polygon = new vtkPolygon();
			polygon.GetPointIds().SetNumberOfIds(element.getIncidence().size());
			int nodeCounter = 0;
			for (Node node : element.getIncidence()) {
				polygon.GetPointIds().SetId(nodeCounter, this.nodesIndices.get(node.getLabel()));
				nodeCounter++;
			}
			this.elementsList.InsertNextCell(polygon);
			this.elementsIndices.put(element.getLabel(), finiteElementsCounter);
			finiteElementsCounter++;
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
	
	 public void fillFemNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
	    //Preparing the vtk objects that will store the field variables for each step
	    vtkDoubleArray displacements = new vtkDoubleArray();
	    displacements.SetNumberOfComponents(3);
	    displacements.SetName("displacements");
	    displacements.SetNumberOfTuples(nodesList.size());

	    ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
	    for (String fieldVarLabel : this.getNodeDofLabels(analysisModel)) {
	      if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) 
	          && (!fieldVarLabel.equals("Dz"))) {
	        vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
	        otherFieldVariable.SetNumberOfTuples(nodesList.size());
	        otherFieldVariable.SetName(fieldVarLabel);
	        otherFieldVariables.add(otherFieldVariable);
	      }
	    }

	    ArrayList<String> fieldVarLabel = this.getNodeDofLabels(analysisModel);
	    int nodeCounter = 0;
	    for (Node node : nodesList) {
	      ArrayList<Double> stateVariables = this.getNodeStateVariables(node);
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
	    
	    vtkPolyData femPolyData = new vtkPolyData();
	    femPolyData.SetPoints(this.nodesList);
	    femPolyData.SetPolys(this.elementsList);
	    femPolyData.GetPointData().AddArray(displacements);
	    for (vtkDoubleArray value : otherFieldVariables) {
	      femPolyData.GetPointData().AddArray(value);
	    }

	    vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

	    writer.SetFileName(this.vtkPath + File.separator + "field-variables" 
	        + File.separator + this.rootName 
	        + "-step-" + step + ".vtp");
	    writer.AddInputDataObject(femPolyData);
	    writer.Write();


	  }

	public void fillNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
		//Preparing the vtk objects that will store the field variables for each step
		vtkDoubleArray displacements = new vtkDoubleArray();
		displacements.SetNumberOfComponents(3);
		displacements.SetName("displacements");
		displacements.SetNumberOfTuples(nodesList.size());

		ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
		for (String fieldVarLabel : this.getNodeDofLabels(analysisModel)) {
			if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) 
					&& (!fieldVarLabel.equals("Dz"))) {
				vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
				otherFieldVariable.SetNumberOfTuples(nodesList.size());
				otherFieldVariable.SetName(fieldVarLabel);
				otherFieldVariables.add(otherFieldVariable);
			}
		}

		ArrayList<String> fieldVarLabel = this.getNodeDofLabels(analysisModel);
		int nodeCounter = 0;
		for (Node node : nodesList) {
			ArrayList<Double> stateVariables = this.getNodeStateVariables(node);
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
				
    if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
      String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
      String pfInternalVariables = additionalInternalVariables[0];
      vtkDoubleArray variablesArray = new vtkDoubleArray();
      variablesArray.SetNumberOfTuples(integrationDomains.size());
      variablesArray.SetName(pfInternalVariables);
      smoothingDomainsVariables.put(pfInternalVariables, variablesArray);   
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
				try {
					IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
					int dualInternalVariablesCounter = 0;
					for (double value : dualIntVar.getVector()) {
						smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
								value);
						dualInternalVariablesCounter++;
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				// Appending the phase field
				if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
				  String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
		      String pfInternalVariables = additionalInternalVariables[0];
				  double value = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
				  smoothingDomainsVariables.get(pfInternalVariables)
          .SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
              value);
		    }
				
								
				//Appending the constitutive variables
				//TODO
				
			} else {
				throw new UnsupportedOperationException("Operation not supported"); 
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


	}

	public void fillCoupledModelCellsResults(ArrayList<IntegrationDomain> integrationDomains,
			ArrayList<Element> elements, AnalysisModel analysisModel, String step) {

		String[] internalVariables = analysisModel.getInternalVariablesLabels();
		String[] dualInternalVariables = analysisModel.getDualInternalVariablesLabels();
		HashMap<String, vtkDoubleArray> smoothingDomainsVariables = new HashMap<String, vtkDoubleArray>();
		HashMap<String, vtkDoubleArray> femVariables = new HashMap<String, vtkDoubleArray>();

		for (String variable : internalVariables) {
			vtkDoubleArray spimVariablesArray = new vtkDoubleArray();
			spimVariablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
			spimVariablesArray.SetName(variable);
			smoothingDomainsVariables.put(variable, spimVariablesArray);

			vtkDoubleArray femVariablesArray = new vtkDoubleArray();
			femVariablesArray.SetNumberOfTuples(elements.size());
			femVariablesArray.SetName(variable);
			femVariables.put(variable, femVariablesArray);
		}
		for (String variable : dualInternalVariables) {
			vtkDoubleArray spimVariablesArray = new vtkDoubleArray();
			spimVariablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
			spimVariablesArray.SetName(variable);
			smoothingDomainsVariables.put(variable, spimVariablesArray);

			vtkDoubleArray femVariablesArray = new vtkDoubleArray();
			femVariablesArray.SetNumberOfTuples(elements.size());
			femVariablesArray.SetName(variable);
			femVariables.put(variable, femVariablesArray);
		}

		//Adding the labels of the constitutive variables
		//TODO see how to generalise
		//		Degeneration aux = ((SmoothingDomain) integrationDomains.get(0)).getDg();
		Degeneration aux = elements.get(0).getDegenerations().get(0);
		if (aux.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

			//The constitutive variables labels
			String[] cvLabels = aux.getRepresentation().getCm().getConstitutiveVariablesLabels();
			for (int i = 0; i < cvLabels.length; i++) {
				vtkDoubleArray variablesArray = new vtkDoubleArray();
				variablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
				variablesArray.SetName(cvLabels[i]);
				smoothingDomainsVariables.put(cvLabels[i], variablesArray);

				vtkDoubleArray femVariablesArray = new vtkDoubleArray();
				femVariablesArray.SetNumberOfTuples(elements.size());
				femVariablesArray.SetName(cvLabels[i]);
				femVariables.put(cvLabels[i], femVariablesArray);
			}
		}
		
		if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
      String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
      String pfInternalVariables = additionalInternalVariables[0];
      
      vtkDoubleArray spimVariablesArray = new vtkDoubleArray();
      spimVariablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
      spimVariablesArray.SetName(pfInternalVariables);
      smoothingDomainsVariables.put(pfInternalVariables, spimVariablesArray);

      vtkDoubleArray femVariablesArray = new vtkDoubleArray();
      femVariablesArray.SetNumberOfTuples(elements.size());
      femVariablesArray.SetName(pfInternalVariables);
      femVariables.put(pfInternalVariables, femVariablesArray);
    }

		for (IntegrationDomain integrationDomain : integrationDomains) {
			if (integrationDomain instanceof SmoothingDomain) {

				if (integrationDomain instanceof NodeBasedSmoothingDomain) {
					Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

					//Appending the internal variables
					IVector intVar;
					intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
					int internalVariablesCounter = 0;
					for (double value : intVar.getVector()) {

						int intCellCounter = 1;
						for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {

							String label = integrationDomain.getLabel() + "-" + intCellCounter;
							smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
							.SetValue(this.integrationDomainsIndices.get(label), value);
							intCellCounter++;
						}
						internalVariablesCounter++;
					}
					
					//Appending the dual internal variables
					try {
						IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
						int dualInternalVariablesCounter = 0;
						for (double value : dualIntVar.getVector()) {
							
							int intCellCounter = 1;
							for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {

								String label = integrationDomain.getLabel() + "-" + intCellCounter;
								smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
								.SetValue(this.integrationDomainsIndices.get(label), 
										value);
								intCellCounter++;
							}
							dualInternalVariablesCounter++;
						}
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					
					//Adding the value of the constitutive variables
					//TODO see how to generalise
					if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

						//The constitutive variables labels
						String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
						for (int i = 0; i < cvLabels.length; i++) {
							double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
							
							int intCellCounter = 1;
							for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {

								String label = integrationDomain.getLabel() + "-" + intCellCounter;
								smoothingDomainsVariables.get(cvLabels[i]).SetValue(
										this.integrationDomainsIndices.get(label), value);
								intCellCounter++;
							}
						}
					}
					
				} else {

					Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

					//Appending the internal variables
					IVector intVar;
					intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
					int internalVariablesCounter = 0;
					for (double value : intVar.getVector()) {
						smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
								value);
						internalVariablesCounter++;
					}

					//Appending the dual internal variables
					try {
						IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
						int dualInternalVariablesCounter = 0;
						for (double value : dualIntVar.getVector()) {
							smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
							.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
									value);
							dualInternalVariablesCounter++;
						}
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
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
					
				// Appending the phase field
	        if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
	          String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
	          String pfInternalVariables = additionalInternalVariables[0];
	          double pfvalue = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
	          smoothingDomainsVariables.get(pfInternalVariables)
	          .SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
	              pfvalue);
	        }
				}
			} else {
				throw new UnsupportedOperationException("Operation not supported"); 
			}
		}//End loop Smoothing Domains

		vtkPolyData spimPolydata = new vtkPolyData();
		spimPolydata.SetPoints(this.verticesList);
		spimPolydata.SetPolys(this.integrationDomainsList);
		for (vtkDoubleArray value : smoothingDomainsVariables.values()) {
			spimPolydata.GetCellData().AddArray(value);
		}

		for (Element element : elements) {

			//Appending the internal variables
			IVector intVar = element.getPointInternalVariables(element.getDegenerations().get(0));
			int internalVariablesCounter = 0;
			for (double value : intVar.getVector()) {
				femVariables.get(internalVariables[internalVariablesCounter])
				.SetValue(this.elementsIndices.get(element.getLabel()), 
						value);
				internalVariablesCounter++;
			}

			//Appending the dual internal variables
			try {
				IVector dualIntVar = element.getDegenerations().get(0).mountDualInternalVariableVector(intVar);
				int dualInternalVariablesCounter = 0;
				for (double value : dualIntVar.getVector()) {
					femVariables.get(dualInternalVariables[dualInternalVariablesCounter])
					.SetValue(this.elementsIndices.get(element.getLabel()), 
							value);
					dualInternalVariablesCounter++;
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			//Adding the value of the constitutive variables
			//TODO see how to generalise
			if (element.getDegenerations().get(0).getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

				//The constitutive variables labels
				String[] cvLabels = element.getDegenerations().get(0).getRepresentation().getCm().getConstitutiveVariablesLabels();
				for (int i = 0; i < cvLabels.length; i++) {
					double value = (double) element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
					femVariables.get(cvLabels[i]).SetValue(this.elementsIndices.get(element.getLabel()), value);
				}
			}
			
		// Appending the phase field
      if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
        String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
        String pfInternalVariables = additionalInternalVariables[0];
        double pfvalue = (double) element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
        femVariables.get(pfInternalVariables)
        .SetValue(this.elementsIndices.get(element.getLabel()), 
            pfvalue);
      }

		}//End loop Elements

		vtkPolyData femPolydata = new vtkPolyData();
		femPolydata.SetPoints(this.nodesList);
		femPolydata.SetPolys(this.elementsList);
		for (vtkDoubleArray value : femVariables.values()) {
			femPolydata.GetCellData().AddArray(value);
		}

		vtkMultiBlockDataSet multiBlocks = new vtkMultiBlockDataSet();
		multiBlocks.SetBlock(0, femPolydata);
		multiBlocks.SetBlock(1, spimPolydata);

		vtkXMLMultiBlockDataWriter writer = new vtkXMLMultiBlockDataWriter();
		writer.SetFileName(this.vtkPath + File.separator + "internal-variables" 
				+ File.separator + this.rootName 
				+ "step-" + step + ".vtm");
		writer.AddInputDataObject(multiBlocks);
		writer.Write();
	}

	public void fillCoupledModelNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel,
			String step) {
		//Preparing the vtk objects that will store the field variables for each step
		vtkDoubleArray displacements = new vtkDoubleArray();
		displacements.SetNumberOfComponents(3);
		displacements.SetName("displacements");
		displacements.SetNumberOfTuples(nodesList.size());

		ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
		for (String fieldVarLabel : this.getNodeDofLabels(analysisModel)) {
			if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) 
					&& (!fieldVarLabel.equals("Dz"))) {
				vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
				otherFieldVariable.SetNumberOfTuples(nodesList.size());
				otherFieldVariable.SetName(fieldVarLabel);
				otherFieldVariables.add(otherFieldVariable);
			}
		}

		ArrayList<String> fieldVarLabel = this.getNodeDofLabels(analysisModel);
		int nodeCounter = 0;
		for (Node node : nodesList) {
			ArrayList<Double> stateVariables = this.getNodeStateVariables(node);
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

		vtkMultiBlockDataSet multiBlocks = new vtkMultiBlockDataSet();

		vtkPolyData femPolyData = new vtkPolyData();
		femPolyData.SetPoints(this.nodesList);
		femPolyData.SetPolys(this.elementsList);
		femPolyData.GetPointData().AddArray(displacements);
		for (vtkDoubleArray value : otherFieldVariables) {
			femPolyData.GetPointData().AddArray(value);
		}
		
		multiBlocks.SetBlock(0, femPolyData);

		vtkPolyData spimPolyData = new vtkPolyData();
		spimPolyData.SetPoints(this.nodesList);
		spimPolyData.SetPolys(this.backgroundCellsList);
		spimPolyData.GetPointData().AddArray(displacements);
		for (vtkDoubleArray value : otherFieldVariables) {
			spimPolyData.GetPointData().AddArray(value);
		}
	  
		multiBlocks.SetBlock(1, spimPolyData);


		vtkXMLMultiBlockDataWriter writer = new vtkXMLMultiBlockDataWriter();
		writer.SetFileName(this.vtkPath + File.separator + "field-variables" 
				+ File.separator + this.rootName 
				+ "step-" + step + ".vtm");
		writer.AddInputDataObject(multiBlocks);
		writer.Write();
	}
	
	private ArrayList<Double> getNodeStateVariables(Node node) {
	  DoublePointValues dpv = new DoublePointValues(
	      (DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE));
	  DoublePointValues addDpv = new DoublePointValues();
	  addDpv = (DoublePointValues) node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE);
	  if (addDpv != null) {
	    dpv.addPointValue(addDpv.getDoublePointValue(0));
	  }
	  return dpv.getDoublePointValue();
	}
	
	 private ArrayList<String> getNodeDofLabels(AnalysisModel analysisModel) {
	    StringPointValues spv = new StringPointValues();
	    spv = (StringPointValues) analysisModel.getDofLabels();
	    if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
	      StringPointValues addSpv = new StringPointValues();
	      addSpv = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getAdditionalDofLabels();
	      spv.addPointValue(addSpv.getStringPointValue(0));
	    }
	    return spv.getStringPointValue();
	  }

	public void update(ArrayList<Node> nodesList, ArrayList<Element> elements, 
			IHashMap<String, HalfEdgeDataStructure> domainTopologies, 
			ArrayList<IntegrationCellVertex> integrationCellsVertices,
			ArrayList<IntegrationDomain> integrationDomains) {
		this.SetNodesList(nodesList);
		this.setFiniteElementsList(elements);
		this.setBackgroundCellsList(domainTopologies);
		this.SetVerticesList(integrationCellsVertices);
		this.setIntegrationDomainsList(integrationDomains);
	}


	//=======
	//import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
	//import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
	//import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
	//import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
	//import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
	//import br.ufmg.dees.insane.model.femmodel.node.Node;
	//import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
	//import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
	//import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
	//import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
	//import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
	//import br.ufmg.dees.insane.util.linearalgebra.IVector;
	//import vtk.vtkCellArray;
	//import vtk.vtkDoubleArray;
	//import vtk.vtkNativeLibrary;
	//import vtk.vtkPoints;
	//import vtk.vtkPolyData;
	//import vtk.vtkPolygon;
	//import vtk.vtkXMLPolyDataWriter;
	//
	///**
	// * @author lapo
	// *
	// */
	//public class VtkWriter {
	//
	//	private String vtkPath;
	//	private String rootName;
	//
	//	private vtkPoints nodesList;
	//	private HashMap<String, Integer> nodesIndices;
	//
	//	private vtkPoints verticesList;
	//	private HashMap<String, Integer> verticesIndices;
	//
	//	private vtkCellArray integrationDomainsList;
	//	private HashMap<String, Integer> integrationDomainsIndices;
	//
	//	private vtkCellArray backgroundCellsList;
	//	private HashMap<String, Integer> backgroundCellsIndices;
	//
	//	static {
	//		if (!vtkNativeLibrary.LoadAllNativeLibraries()) {
	//			for (vtkNativeLibrary lib : vtkNativeLibrary.values()) {
	//				if (!lib.IsLoaded()) {
	//					System.out.println(lib.GetLibraryName() + " not loaded");
	//				}
	//			}
	//		}
	//		vtkNativeLibrary.DisableOutputWindow(null);
	//	}
	//	/**
	//	 * 
	//	 */
	//	public VtkWriter() {
	//		this.nodesList = new vtkPoints();
	//		this.nodesIndices = new HashMap<String, Integer>();
	//		this.verticesList = new vtkPoints();
	//		this.verticesIndices = new HashMap<String, Integer>();
	//		this.integrationDomainsList = new vtkCellArray();
	//		this.integrationDomainsIndices = new HashMap<String, Integer>();
	//		this.backgroundCellsList = new vtkCellArray();
	//		this.backgroundCellsIndices = new HashMap<String, Integer>();
	//	}
	//
	//	public VtkWriter(String path, String rootName) {
	//		this.nodesList = new vtkPoints();
	//		this.nodesIndices = new HashMap<String, Integer>();
	//		this.verticesList = new vtkPoints();
	//		this.verticesIndices = new HashMap<String, Integer>();
	//		this.integrationDomainsList = new vtkCellArray();
	//		this.integrationDomainsIndices = new HashMap<String, Integer>();
	//		this.backgroundCellsList = new vtkCellArray();
	//		this.backgroundCellsIndices = new HashMap<String, Integer>();
	//
	//		this.vtkPath = path + File.separator + "vtk-files";
	//		File vtkDirectory = new File(vtkPath);
	//		if (vtkDirectory.mkdir()) {};
	//		this.rootName = rootName;
	//		File vtkFieldVarDirectory = new File(vtkPath + File.separator + "field-variables");
	//		if (vtkFieldVarDirectory.mkdir()) {};
	//		File vtkIntVarDirectory = new File(vtkPath + File.separator + "internal-variables");
	//		if (vtkIntVarDirectory.mkdir()) {};
	//	}
	//
	//	public void SetNodesList(ArrayList<Node> nodesList) {
	//		int nodeCounter = 0;
	//		for (Node node : nodesList) {
	//			this.nodesIndices.put(node.getLabel(), nodeCounter);
	//			this.nodesList.InsertNextPoint(node.getX(), node.getY(), node.getZ());
	//			nodeCounter++;
	//		}
	//	}
	//
	//	public void SetVerticesList(ArrayList<IntegrationCellVertex> verticesList) {
	//		int vertexCounter = 0;
	//		for (IntegrationCellVertex vertex : verticesList) {
	//			this.verticesIndices.put(vertex.getLabel(), vertexCounter);
	//			this.verticesList.InsertNextPoint(vertex.getPoint().getX(), 
	//					vertex.getPoint().getY(), vertex.getPoint().getZ());
	//			vertexCounter++;
	//		}
	//	}
	//
	//	public void setIntegrationDomainsList(ArrayList<IntegrationDomain> integrationDomains) {
	//		int integrationDomainCounter = 0;
	//		for (IntegrationDomain integrationDomain : integrationDomains) {
	//			vtkPolygon polygon = new vtkPolygon();
	//			polygon.GetPointIds().SetNumberOfIds(integrationDomain.getIntegrationCells().size());
	//			int vertexIdCounter = 0;
	//			for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {
	//				//Get the second vertex of each integration cell
	//				IntegrationCellVertex vertex = intCell.getIncidence().get(
	//						intCell.getIncidence().size() - 1);
	//				polygon.GetPointIds().SetId(vertexIdCounter, this.verticesIndices.get(vertex.getLabel()));
	//				vertexIdCounter++;
	//			}
	//			this.integrationDomainsList.InsertNextCell(polygon);
	//			this.integrationDomainsIndices.put(integrationDomain.getLabel(), integrationDomainCounter);
	//			integrationDomainCounter++;
	//		}
	//
	//	}
	//
	//	public void setBackgroundCellsList(HalfEdgeDataStructure domainTopology) {
	//		int backgroundCellCounter = 0;
	//		for (Face backgroundCell : domainTopology.getFacesList()) {
	//			vtkPolygon polygon = new vtkPolygon();
	//			polygon.GetPointIds().SetNumberOfIds(backgroundCell.getVertices().size());
	//			int vertexIdCounter = 0;
	//			for (Vertex vertex : backgroundCell.getVertices()) {
	//				polygon.GetPointIds().SetId(vertexIdCounter, this.nodesIndices.get(
	//						((Node) vertex.getValue(MeshfreeModel.NODE)).getLabel()));
	//				vertexIdCounter++;
	//			}
	//			this.backgroundCellsList.InsertNextCell(polygon);
	//			this.backgroundCellsIndices.put(backgroundCell.getId(), backgroundCellCounter);
	//			backgroundCellCounter++;
	//		}
	//	}
	//
	//	public void fillVtkIntegrationDomainsListFromInputData() {
	//
	//		vtkPolyData polydata = new vtkPolyData();
	//		polydata.SetPoints(this.verticesList);
	//		polydata.SetPolys(this.integrationDomainsList);
	//		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
	//		writer.SetFileName(this.vtkPath + File.separator + this.rootName + "-spim-mesh.vtp");
	//		writer.AddInputDataObject(polydata);
	//		writer.Write();
	//
	//	}
	//
	//	public void fillVtkBackgroundCellsListFromInputData() {
	//		vtkPolyData polydata = new vtkPolyData();
	//		polydata.SetPoints(this.nodesList);
	//		polydata.SetPolys(this.backgroundCellsList);
	//		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
	//		writer.SetFileName(this.vtkPath + File.separator + this.rootName + "-spim-background-cells.vtp");
	//		writer.AddInputDataObject(polydata);
	//		writer.Write();
	//	}
	//
	//	public void fillNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
	//		//Preparing the vtk objects that will store the field variables for each step
	//		vtkDoubleArray displacements = new vtkDoubleArray();
	//		displacements.SetNumberOfComponents(3);
	//		displacements.SetName("displacements");
	//		displacements.SetNumberOfTuples(nodesList.size());
	//
	//		ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
	//		for (String fieldVarLabel : analysisModel.getDofLabels().getStringPointValue()) {
	//			if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) 
	//					&& (!fieldVarLabel.equals("Dz"))) {
	//				vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
	//				otherFieldVariable.SetNumberOfTuples(nodesList.size());
	//				otherFieldVariable.SetName(fieldVarLabel);
	//				otherFieldVariables.add(otherFieldVariable);
	//			}
	//		}
	//
	//		ArrayList<String> fieldVarLabel = analysisModel.getDofLabels().getStringPointValue();
	//		int nodeCounter = 0;
	//		for (Node node : nodesList) {
	//			ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE)
	//					.getDoublePointValue();
	//			int nodeIndex = this.nodesIndices.get(node.getLabel());
	//			int variableCounter = 0;
	//			int otherVariablesCounter = 0;
	//			double dx = 0.0;
	//			double dy = 0.0;
	//			double dz = 0.0;
	//			for (double variableValue : stateVariables) {
	//				if (fieldVarLabel.get(variableCounter).equals("Dx")) {
	//					dx = variableValue;
	//				} else if (fieldVarLabel.get(variableCounter).equals("Dy")) {
	//					dy = variableValue;
	//				} else if (fieldVarLabel.get(variableCounter).equals("Dz")) {
	//					dz = variableValue;
	//				} else {
	//					otherFieldVariables.get(otherVariablesCounter).SetValue(nodeIndex, variableValue);
	//					otherVariablesCounter++;
	//				}
	//				variableCounter++;
	//			}
	//			displacements.SetTuple3(nodeIndex, dx, dy, dz);
	//			nodeCounter++;
	//		}
	//
	//		vtkPolyData polydata = new vtkPolyData();
	//		polydata.SetPoints(this.nodesList);
	//		polydata.SetPolys(this.backgroundCellsList);
	//		polydata.GetPointData().AddArray(displacements);
	//		for (vtkDoubleArray value : otherFieldVariables) {
	//			polydata.GetPointData().AddArray(value);
	//		}
	//
	//		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
	//
	//		writer.SetFileName(this.vtkPath + File.separator + "field-variables" 
	//				+ File.separator + this.rootName 
	//				+ "step-" + step + ".vtp");
	//		writer.AddInputDataObject(polydata);
	//		writer.Write();
	//
	//
	//	}
	//
	//	public void fillSmoothingDomainsResults(ArrayList<IntegrationDomain> integrationDomains, 
	//			AnalysisModel analysisModel, String step) {
	//
	//		String[] internalVariables = analysisModel.getInternalVariablesLabels();
	//		String[] dualInternalVariables = analysisModel.getDualInternalVariablesLabels();
	//		HashMap<String, vtkDoubleArray> smoothingDomainsVariables = new HashMap<String, vtkDoubleArray>();
	//		//		ArrayList<vtkDoubleArray> smoothingDomainsVariables = new ArrayList<vtkDoubleArray>();
	//		for (String variable : internalVariables) {
	//			vtkDoubleArray variablesArray = new vtkDoubleArray();
	//			variablesArray.SetNumberOfTuples(integrationDomains.size());
	//			variablesArray.SetName(variable);
	//			smoothingDomainsVariables.put(variable, variablesArray);
	//		}
	//		for (String variable : dualInternalVariables) {
	//			vtkDoubleArray variablesArray = new vtkDoubleArray();
	//			variablesArray.SetNumberOfTuples(integrationDomains.size());
	//			variablesArray.SetName(variable);
	//			smoothingDomainsVariables.put(variable, variablesArray);
	//		}
	//
	//		for (IntegrationDomain integrationDomain : integrationDomains) {
	//			if (integrationDomain instanceof SmoothingDomain) {
	//				Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();
	//				
	//				//Appending the internal variables
	//				IVector intVar;
	//				if (((SmoothingDomain) integrationDomain).getAnalysisModel() instanceof 
	//						PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
	//					intVar = ((SmoothingDomain) integrationDomain).getGreenLagrangeStrainTensor();
	//				} else {
	//					intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
	//				}
	//				int internalVariablesCounter = 0;
	//				for (double value : intVar.getVector()) {
	//					smoothingDomainsVariables.get(internalVariables[internalVariablesCounter])
	//					.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
	//							value);
	//					internalVariablesCounter++;
	//				}
	//
	//				//Appending the dual internal variables
	//				try {
	//					IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
	//					int dualInternalVariablesCounter = 0;
	//					for (double value : dualIntVar.getVector()) {
	//						smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter])
	//						.SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), 
	//								value);
	//						dualInternalVariablesCounter++;
	//					}
	//				} catch (Exception e) {
	//					// TODO Auto-generated catch block
	//					e.printStackTrace();
	//				}
	//				
	//				
	//				//Appending the constitutive variables
	//				//TODO
	//				
	//			} else {
	//				throw new UnsupportedOperationException("Operation not supported"); 
	//			}
	//			
	//			
	//		}
	//		vtkPolyData polydata = new vtkPolyData();
	//		polydata.SetPoints(this.verticesList);
	//		polydata.SetPolys(this.integrationDomainsList);
	//		for (vtkDoubleArray value : smoothingDomainsVariables.values()) {
	//			polydata.GetCellData().AddArray(value);
	//		}
	//
	//		vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
	//
	//		writer.SetFileName(this.vtkPath + File.separator + "internal-variables" 
	//				+ File.separator + this.rootName 
	//				+ "step-" + step + ".vtp");
	//		writer.AddInputDataObject(polydata);
	//		writer.Write();
	//
	//
	//	}
	//>>>>>>> refs/remotes/origin/Meshfree_Updatings







}
