/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GeneralizedContinuum;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PhaseFieldStaggeredAnalysisModelMeshfree;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.persistence.sqlentity.ElementDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementNodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.ExtrapolatedNodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.map.IHashMap;

import tech.tablesaw.api.Row;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;

import vtk.vtkCellArray;
import vtk.vtkDataSetSurfaceFilter;
import vtk.vtkDelaunay2D;
import vtk.vtkDoubleArray;
import vtk.vtkMultiBlockDataSet;
import vtk.vtkIdList;
import vtk.vtkNativeLibrary;
import vtk.vtkPointSet;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolygon;
import vtk.vtkStringArray;
import vtk.vtkUnsignedCharArray;
import vtk.vtkXMLMultiBlockDataWriter;
import vtk.vtkUnstructuredGrid;
import vtk.vtkUnstructuredGridWriter;
import vtk.vtkXMLPolyDataWriter;

/**
 * This class countains the vtk writer, used to write a vtk file, to be read in
 * Paraview.
 * 
 * @author lapo Modified by Hugo Mouro Leão in february, 23th, 2022
 */
public class VtkWriter {

  private String vtkPath;
  private String rootName;
  private String modelName;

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

  private vtkPoints integrationPointsList;
  private HashMap<String, Integer> integrationPointsIndices;

  private vtkPolyData internalPointsSurface;

  private boolean isMicroscaleModel;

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
    this.integrationPointsList = new vtkPoints();
    this.integrationPointsIndices = new HashMap<String, Integer>();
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
    this.integrationPointsList = new vtkPoints();
    this.integrationPointsIndices = new HashMap<String, Integer>();

    this.vtkPath = path + File.separator + "vtk-files";
    File vtkDirectory = new File(vtkPath);
    if (!vtkDirectory.exists()) {
      vtkDirectory.mkdirs();
    }

    this.rootName = rootName;
    File vtkFieldVarDirectory = new File(vtkPath + File.separator + "field-variables");
    if (!vtkFieldVarDirectory.exists()) {
      vtkFieldVarDirectory.mkdirs();
    }

    File vtkIntVarDirectory = new File(vtkPath + File.separator + "internal-variables");
    if (!vtkIntVarDirectory.exists()) {
      vtkIntVarDirectory.mkdirs();
    }
  }

  /**
   * This method fills the vtk writer with the nodes coming from INSANE.
   * 
   * @param nodesList The nodes list storage in INSANE model.
   */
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

  /**
   * This method fills the vtk writer with the database nodes
   * 
   * @param nodesList
   */
  public void SetNodesListFromDb(List<NodeDb> nodesList) {
    int nodeCounter = 0;
    for (NodeDb node : nodesList) {
      this.nodesIndices.put(Integer.toString(node.getId()), nodeCounter);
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
      this.verticesList.InsertNextPoint(vertex.getPoint().getX(), vertex.getPoint().getY(), vertex.getPoint().getZ());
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
         * If the integration domain is a node-based smoothing domain it's
         * necessary to divide it into triangles in order to represent correctly
         * the internal variables in Paraview
         */

        // Adding the node to the list of vertices
        Node node = ((NodeBasedSmoothingDomain) integrationDomain).getNode();
        int position = this.verticesIndices.size();
        String nodeLabel = "node-" + node.getLabel();
        this.verticesIndices.put(nodeLabel, position);
        this.verticesList.InsertNextPoint(node.getPoint().getX(), node.getPoint().getY(), node.getPoint().getZ());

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
          // Get the second vertex of each integration cell
          IntegrationCellVertex vertex = intCell.getIncidence().get(intCell.getIncidence().size() - 1);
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
          polygon.GetPointIds().SetId(vertexIdCounter, this.nodesIndices.get(((Node) vertex.getValue(MeshfreeModel.NODE)).getLabel()));
          vertexIdCounter++;
        }
        this.backgroundCellsList.InsertNextCell(polygon);
        this.backgroundCellsIndices.put(backgroundCell.getId(), backgroundCellCounter);
        backgroundCellCounter++;
      }
    }
  }

  /**
   * Fills the vtk writer with the elements list coming from INSANE.
   * 
   * @param elementsList The elements list storage in INSANE model.
   */
  public void setFiniteElementsList(ArrayList<Element> elementsList) {
    if (elementsList.get(0).getAnalysisModel() instanceof Solid) {
      this.set3DFiniteElementsList(elementsList);
    } else {
      this.set2DFiniteElementsList(elementsList);
    }
  }

  /**
   * A private method to set the vtk elements list in a 2D analysis.
   * 
   * @param elementsList The INSANE list of elements
   */
  private void set2DFiniteElementsList(ArrayList<Element> elementsList) {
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

  /**
   * A private method to set the vtk elements list in a 3D analysis.
   * 
   * @param elementsList The INSANE list of elements
   */
  private void set3DFiniteElementsList(ArrayList<Element> elementsList) {
    this.elementsList = new vtkCellArray();
    int finiteElementsCounter = 0;
    for (Element element : elementsList) {
      vtkIdList currentCell = new vtkIdList();
      for (Node node : element.getIncidence()) {
        int nodeIndex = this.nodesIndices.get(node.getLabel());
        currentCell.InsertNextId(nodeIndex);
      }
      this.elementsList.InsertNextCell(currentCell);
      this.elementsIndices.put(element.getLabel(), finiteElementsCounter);
      finiteElementsCounter++;
    }
  }

  /**
   * Fills the vtk writer with the elements list coming from database.
   * 
   * @param elementsList The elements list storage in INSANE model.
   */
  public void setFiniteElementsListFromDb(List<ElementDb> elementsList) {
    this.elementsList = new vtkCellArray();
    this.elementsIndices = new HashMap<String, Integer>();
    int finiteElementsCounter = 0;
    for (ElementDb element : elementsList) {
      vtkPolygon polygon = new vtkPolygon();
      List<ElementNodeDb> elmNodes = element.getNodes();
      polygon.GetPointIds().SetNumberOfIds(elmNodes.size());
      int nodeCounter = 0;
      for (ElementNodeDb elmNode : elmNodes) {
        polygon.GetPointIds().SetId(nodeCounter, this.nodesIndices.get(Integer.toString(elmNode.getNode().getId())));
        nodeCounter++;
      }
      this.elementsList.InsertNextCell(polygon);
      this.elementsIndices.put(element.getId(), finiteElementsCounter);
      finiteElementsCounter++;
    }
  }

  /**
   * This method gets all integration points of the elements and it makes a new
   * 2D Delaunay triangulation with this points. This method is used to generate
   * the vtk output file with the values stored in the Gauss Point.
   * 
   * @param elementsList The elements list storage in INSANE model.
   */
  public void setIntegrationPointsList(ArrayList<Element> elementsList) {
    int nodeCounter = 0;
    for (Element element : elementsList) {
      int ipNumber = element.getDegenerations().size();
      for (int i = 0; i < ipNumber; i++) {
        Degeneration dgn = element.getDegenerations().get(i);
        double x = dgn.getRepresentation().getCartesianCoords().getX();
        double y = dgn.getRepresentation().getCartesianCoords().getY();
        double z = dgn.getRepresentation().getCartesianCoords().getZ();
        String intPointName = "E" + element.getLabel() + "-IP" + i;
        this.integrationPointsIndices.put(intPointName, nodeCounter);
        this.integrationPointsList.InsertNextPoint(x, y, z);
        nodeCounter++;
      }
    }
    vtkPolyData intPointsPolyData = new vtkPolyData();
    intPointsPolyData.SetPoints(integrationPointsList);
    vtkDelaunay2D triangulation = new vtkDelaunay2D();
    triangulation.SetInputData(intPointsPolyData);
    triangulation.Update();
    vtkDataSetSurfaceFilter convexHull = new vtkDataSetSurfaceFilter();
    convexHull.SetInputConnection(triangulation.GetOutputPort());
    convexHull.Update();
    internalPointsSurface = convexHull.GetOutput();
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

  /**
   * This method fills the vtkPolyData of a FEM model with the nodal field
   * results.
   * 
   * @param femPolyData The vtkPolyData.
   * @param nodesList The list of node, stored in INSANE model.
   * @param analysisModel The analysis model.
   */
  private void fillFemNodalFieldResults(vtkPointSet femPolyData, ArrayList<Node> nodesList, AnalysisModel analysisModel) {
    // Preparing the vtk objects that will store the field variables for each
    // step
    vtkDoubleArray displacements = new vtkDoubleArray();
    displacements.SetNumberOfComponents(3);
    displacements.SetName("displacements");
    displacements.SetNumberOfTuples(nodesList.size());

    ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
    for (String fieldVarLabel : this.getNodeDofLabels(analysisModel)) {
      if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) && (!fieldVarLabel.equals("Dz"))) {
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

    femPolyData.GetPointData().AddArray(displacements);
    for (vtkDoubleArray value : otherFieldVariables) {
      femPolyData.GetPointData().AddArray(value);
    }
  }

  /**
   * This method fills the vtkPolyData of a FEM model with the nodal field
   * results.
   * 
   * @param femPolyData The vtkPolyData.
   * @param nodesList The list of node, stored in INSANE model.
   * @param analysisModel The analysis model.
   */
  @SuppressWarnings({ "unchecked" })
  private void fillFemNodalFieldResultsFromDb(vtkPointSet femPolyData, HashMap<String, Object> results) {
    if (results.containsKey(NodeResult2DDb.class.getName())) {
      List<NodeResult2DDb> nodeResults = (List<NodeResult2DDb>) results.get(NodeResult2DDb.class.getName());
      vtkDoubleArray displacements = new vtkDoubleArray();
      displacements.SetNumberOfComponents(3);
      displacements.SetName("displacements");
      displacements.SetNumberOfTuples(nodeResults.size());
      for (NodeResult2DDb node : nodeResults) {
        int nodeIndex = this.nodesIndices.get(Integer.toString(node.getNode().getId()));
        displacements.SetTuple3(nodeIndex, node.getDisplacementX(), node.getDisplacementY(), 0);
      }
      femPolyData.GetPointData().AddArray(displacements);
    }
    if (results.containsKey(NodeResultPfDb.class.getName())) {
      List<NodeResultPfDb> nodeResults = (List<NodeResultPfDb>) results.get(NodeResultPfDb.class.getName());
      vtkDoubleArray variableField = new vtkDoubleArray();
      variableField.SetNumberOfTuples(nodeResults.size());
      variableField.SetName("Phase-Field");
      for (NodeResultPfDb node : nodeResults) {
        int nodeIndex = this.nodesIndices.get(Integer.toString(node.getNode().getId()));
        variableField.SetValue(nodeIndex, node.getPhi());
      }
      femPolyData.GetPointData().AddArray(variableField);
    }
  }

  /**
   * This method fills the vtkPolyData of a FEM model with the internal
   * variables, extrapolated to the nodes.
   * 
   * @param femPolyData The vtkPolyData.
   * @param elementList The elements list, stored in INSANE model.
   * @param analysisModel The analysis model.
   */
  private void fillFemNodalInternalVariablesResults(vtkPointSet femPolyData, ArrayList<Element> elementList, AnalysisModel analysisModel) {
    // Creating internal variable array
    ArrayList<vtkDoubleArray> intVariables = new ArrayList<vtkDoubleArray>();
    String[] intVarLabels = analysisModel.getInternalVariablesLabels();
    for (int i = 0; i < intVarLabels.length; i++) {
      vtkDoubleArray aux = new vtkDoubleArray();
      aux.SetName(intVarLabels[i]);
      aux.SetNumberOfTuples(nodesIndices.size());
      intVariables.add(aux);
    }
    // Creating dual internal variable array
    ArrayList<vtkDoubleArray> dualIntVariables = new ArrayList<vtkDoubleArray>();
    String[] dualIntVarLabels = analysisModel.getDualInternalVariablesLabels();
    for (int i = 0; i < dualIntVarLabels.length; i++) {
      vtkDoubleArray aux = new vtkDoubleArray();
      aux.SetName(dualIntVarLabels[i]);
      aux.SetNumberOfTuples(nodesIndices.size());
      dualIntVariables.add(aux);
    }

    // Creating pf extrapolated results array
    ArrayList<vtkDoubleArray> pfExtrapolated = new ArrayList<vtkDoubleArray>();
    String[] pfExtrapolatedLabel = { "pfHomg" };
    for (int i = 0; i < pfExtrapolatedLabel.length; i++) {
      vtkDoubleArray aux = new vtkDoubleArray();
      aux.SetName(pfExtrapolatedLabel[i]);
      aux.SetNumberOfTuples(nodesIndices.size());
      pfExtrapolated.add(aux);
    }
    // Counter to make nodal average
    int[] counter = new int[nodesIndices.size()];

    IMatrix intVar = new IMatrix(nodesIndices.size(), intVariables.size());
    IMatrix dualIntVar = new IMatrix(nodesIndices.size(), dualIntVariables.size());
    IMatrix pfHomg = new IMatrix(nodesIndices.size(), pfExtrapolated.size());
    // IMatrix gradPhi = new IMatrix(nodesIndices.size(),2);

    // Calculating the extrapolated values
    for (Element element : elementList) {
      // Getting internal variables for the element
      int nRows = element.getAnalysisModel().getNumberOfInternalVariables(); // Associated
                                                                             // to
                                                                             // Internal
                                                                             // Variable

      int nCols = element.getDegenerations().size(); // Associated to Incidence

      // IMatrix auxNablaPhi =
      // element.getExtrapolatedValuesNablaPhi("PHI_X","PHI_Y", 2, nCols, false,
      // 0.0, 0.0);

      IMatrix auxIntVar = element.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
      IMatrix auxDualIntVar = element.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
      IMatrix auxPfHomg = new IMatrix();
      if (element.getConstitutiveModel() instanceof PhaseFieldMacroscaleConstitutiveModel) {
        auxPfHomg = element.getExtrapolatedPfValues(PhaseFieldMacroscaleConstitutiveModel.PHI_HOMOG, 1, nCols, false, 0.0, 0.0);
      }

      ArrayList<ElementNode> incidence = element.getIncidence();
      for (int i = 0; i < incidence.size(); i++) {
        ElementNode node = incidence.get(i);
        int intPointIndex = this.nodesIndices.get(node.getLabel());
        counter[intPointIndex] = counter[intPointIndex] + 1;
        // Adding the value of internal variable and dual internal variable
        for (int j = 0; j < intVarLabels.length; j++) {
          intVar.setElement(intPointIndex, j, intVar.getElement(intPointIndex, j) + auxIntVar.getElement(j, i));
          dualIntVar.setElement(intPointIndex, j, dualIntVar.getElement(intPointIndex, j) + auxDualIntVar.getElement(j, i));
        }
        if (element.getConstitutiveModel() instanceof PhaseFieldMacroscaleConstitutiveModel) {
          pfHomg.setElement(intPointIndex, 0, pfHomg.getElement(intPointIndex, 0) + auxPfHomg.getElement(0, i));
        }
        // for (int n = 0; n < 2; n++) {
        // gradPhi.setElement(intPointIndex, n,
        // gradPhi.getElement(intPointIndex, n) + auxNablaPhi.getElement(n, i));
        // }
      }
    }

    for (int i = 0; i < nodesList.GetNumberOfPoints(); i++) {
      // Correcting the value of internal variable and dual internal variable
      for (int j = 0; j < intVarLabels.length; j++) {
        intVar.setElement(i, j, intVar.getElement(i, j) / counter[i]);
        dualIntVar.setElement(i, j, dualIntVar.getElement(i, j) / counter[i]);
      }
      pfHomg.setElement(i, 0, pfHomg.getElement(i, 0) / counter[i]);
      // for (int n = 0; n < 2; n++) {
      // gradPhi.setElement(i, n, gradPhi.getElement(i, n)/ counter[i]);
      // }
    }

    // Setting internal variable and dual internal variable in vtk double array
    for (int i = 0; i < intVar.getNumRow(); i++) {
      for (int j = 0; j < intVar.getNumCol(); j++) {
        intVariables.get(j).SetValue(i, intVar.getElement(i, j));
        dualIntVariables.get(j).SetValue(i, dualIntVar.getElement(i, j));
      }
    }
    
    if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
      for (int i = 0; i < pfHomg.getNumRow(); i++) {
        for (int j = 0; j < pfHomg.getNumCol(); j++) {
          pfExtrapolated.get(j).SetValue(i, pfHomg.getElement(i, j));
        }
      }
    }

    // Setting internal variables and dual internal variables in vtk poly data
    for (int i = 0; i < intVariables.size(); i++) {
      femPolyData.GetPointData().AddArray(intVariables.get(i));
      femPolyData.GetPointData().AddArray(dualIntVariables.get(i));
    }

    femPolyData.GetPointData().AddArray(pfExtrapolated.get(0));

    // vtkDoubleArray nablaPhi = new vtkDoubleArray();
    // nablaPhi.SetNumberOfComponents(3);
    // nablaPhi.SetName("nablaPhi");
    // nablaPhi.SetNumberOfTuples(nodesList.GetNumberOfPoints());
    //
    // for (Element element : elementList) {
    // ArrayList<ElementNode> incidence = element.getIncidence();
    // for (int i = 0; i < incidence.size(); i++) {
    // ElementNode node = incidence.get(i);
    // int intPointIndex = this.nodesIndices.get(node.getLabel());
    // double phi_x = gradPhi.getElement(intPointIndex, 0);
    // double phi_y = gradPhi.getElement(intPointIndex, 1);
    // nablaPhi.SetTuple3(intPointIndex, phi_x, phi_y, 0);
    // }
    // }
    //
    // femPolyData.GetPointData().AddArray(nablaPhi);

  }

  /**
   * This method writes the vtk file with the nodal variables.
   * 
   * @param nodesList The list of nodes, stored in INSANE model.
   * @param elementsList The list of elements, stored in INSANE model
   * @param analysisModel The analysis model.
   * @param step The current step.
   */
  public void fillFemNodalResults(ArrayList<Node> nodesList, ArrayList<Element> elementsList, AnalysisModel analysisModel, String step) {
    // Write vtk files in case of 3D analysis
    if (analysisModel instanceof Solid) {
      // all elements
      vtkUnstructuredGrid vtkData = new vtkUnstructuredGrid();
      vtkData.SetPoints(this.nodesList);
      vtkData.SetCells(41, this.elementsList);
      this.fillFemNodalFieldResults(vtkData, nodesList, analysisModel);
      this.fillFemNodalInternalVariablesResults(vtkData, elementsList, analysisModel);

      vtkUnstructuredGridWriter writerTopoDebug = new vtkUnstructuredGridWriter();
      writerTopoDebug.SetInputData(vtkData);
      String fileName = this.vtkPath + File.separator + "field-variables" + File.separator + this.rootName + "-step-" + step + ".vtk";
      writerTopoDebug.SetFileName(fileName);
      writerTopoDebug.Update();
      writerTopoDebug.Write();
      writerTopoDebug.Delete();

      // Write vtk files in case of 2D analysis
    } else if (analysisModel instanceof Plane || analysisModel instanceof GeneralizedContinuum) {
      vtkPolyData femPolyData = new vtkPolyData();
      femPolyData.SetPoints(this.nodesList);
      femPolyData.SetPolys(this.elementsList);
      this.fillFemNodalFieldResults(femPolyData, nodesList, analysisModel);
      this.fillFemNodalInternalVariablesResults(femPolyData, elementsList, analysisModel);
      if (this.isMicroscaleModel) {
        this.fillElementsToHomogenize(femPolyData, elementsList);
      }
      vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

      String fileName = this.modelName != null ? this.modelName : this.rootName;
      fileName += "-step-" + step + ".vtp";

      writer.SetFileName(this.vtkPath + File.separator + "field-variables" + File.separator + fileName);
      writer.AddInputDataObject(femPolyData);
      writer.Write();
    }
  }

  /**
   * This method writes the vtk file with the nodal variables.
   * 
   * @param nodesList The list of nodes, stored in INSANE model.
   * @param elementsList The list of elements, stored in INSANE model
   * @param analysisModel The analysis model.
   * @param step The current step.
   */
  public void fillFemNodalResultsFromDb(HashMap<String, Object> results, int step, Table elementNodes, List<NodeDb> nodes) {
    vtkPolyData femPolyData = new vtkPolyData();
    femPolyData.SetPoints(this.nodesList);
    femPolyData.SetPolys(this.elementsList);
    long t0 = System.currentTimeMillis();
    this.fillFemNodalFieldResultsFromDb(femPolyData, results);
    long t1 = System.currentTimeMillis();
    System.out.println("Filling nodal results: " + (t1 - t0) + " ms.");
    t0 = System.currentTimeMillis();
    this.fillFemExtrapolatedResultsFromDb(femPolyData, results);
    t1 = System.currentTimeMillis();
    System.out.println("Filling extrapolated nodal results: " + (t1 - t0) + " ms.");
    vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();
    t0 = System.currentTimeMillis();
    writer.SetFileName(this.vtkPath + File.separator + "field-variables" + File.separator + this.rootName + "-step-" + step + ".vtp");
    writer.AddInputDataObject(femPolyData);
    writer.Write();
    t1 = System.currentTimeMillis();
    System.out.println("Writing vtk files: " + (t1 - t0) + " ms.");
  }

  private void fillElementsToHomogenize(vtkPolyData femPolyData, ArrayList<Element> elementList) {
    vtkUnsignedCharArray cellColors = new vtkUnsignedCharArray();
    cellColors.SetName("HomogenizationCell"); // Defines the array number
    cellColors.SetNumberOfComponents(1); // 1 component

    for (int i = 0; i < elementList.size(); i++) {
      Element e = elementList.get(i);
      if (e.isHomogenizationFlag()) {
        cellColors.InsertNextTuple1(1);
      } else {
        cellColors.InsertNextTuple1(0);
      }
    }

    // Associando o array de cores ao vtkPolyData.
    femPolyData.GetCellData().SetScalars(cellColors);
  }

  /**
   * This method fills the vtkPolyData of a FEM model with the extrapolated
   * nodal field results.
   * 
   * @param femPolyData The vtkPolyData.
   * @param nodesList The list of node, stored in INSANE model.
   * @param analysisModel The analysis model.
   */
  @SuppressWarnings({ "unchecked" })
  private void fillFemExtrapolatedResultsFromDb(vtkPointSet femPolyData, HashMap<String, Object> results) {
    if (results.containsKey(ExtrapolatedNodeResult2DDb.class.getName())) {
      List<ExtrapolatedNodeResult2DDb> nodeResults = (List<ExtrapolatedNodeResult2DDb>) results.get(ExtrapolatedNodeResult2DDb.class.getName());

      vtkDoubleArray stress_xx = new vtkDoubleArray();
      stress_xx.SetNumberOfTuples(nodeResults.size());
      stress_xx.SetName("Stress_xx");

      vtkDoubleArray stress_yy = new vtkDoubleArray();
      stress_yy.SetNumberOfTuples(nodeResults.size());
      stress_yy.SetName("Stress_yy");

      vtkDoubleArray stress_xy = new vtkDoubleArray();
      stress_xy.SetNumberOfTuples(nodeResults.size());
      stress_xy.SetName("Stress_xy");

      vtkDoubleArray strain_xx = new vtkDoubleArray();
      strain_xx.SetNumberOfTuples(nodeResults.size());
      strain_xx.SetName("Strain_xx");

      vtkDoubleArray strain_yy = new vtkDoubleArray();
      strain_yy.SetNumberOfTuples(nodeResults.size());
      strain_yy.SetName("Strain_yy");

      vtkDoubleArray strain_xy = new vtkDoubleArray();
      strain_xy.SetNumberOfTuples(nodeResults.size());
      strain_xy.SetName("Strain_xy");

      for (ExtrapolatedNodeResult2DDb node : nodeResults) {
        int nodeIndex = this.nodesIndices.get(Integer.toString(node.getNode().getId()));
        stress_xx.SetValue(nodeIndex, node.getStress_xx());
        stress_yy.SetValue(nodeIndex, node.getStress_yy());
        stress_xy.SetValue(nodeIndex, node.getStress_xy());
        strain_xx.SetValue(nodeIndex, node.getStrain_xx());
        strain_yy.SetValue(nodeIndex, node.getStrain_yy());
        strain_xy.SetValue(nodeIndex, node.getStrain_xy());
      }
      femPolyData.GetPointData().AddArray(stress_xx);
      femPolyData.GetPointData().AddArray(stress_yy);
      femPolyData.GetPointData().AddArray(stress_xy);
      femPolyData.GetPointData().AddArray(strain_xx);
      femPolyData.GetPointData().AddArray(strain_yy);
      femPolyData.GetPointData().AddArray(strain_xy);
    }
  }

  /**
   * Fills the integration points with the internal variables.
   * 
   * @param elementsList The list of elements, stored in INSANE model.
   * @param analysisModel The analysis model.
   * @param step The current step.
   */
  public void fillFemIntegrationPointsResults(ArrayList<Element> elementsList, AnalysisModel analysisModel, String step) {
    // Preparing the vtk objects that will store the field variables for each
    // step
    // Creating internal variable array
    ArrayList<vtkDoubleArray> intVariables = new ArrayList<vtkDoubleArray>();
    String[] intVarLabels = analysisModel.getInternalVariablesLabels();
    for (int i = 0; i < intVarLabels.length; i++) {
      vtkDoubleArray aux = new vtkDoubleArray();
      aux.SetName(intVarLabels[i]);
      aux.SetNumberOfTuples(integrationPointsIndices.size());
      intVariables.add(aux);
    }
    // Creating dual internal variable array
    ArrayList<vtkDoubleArray> dualIntVariable = new ArrayList<vtkDoubleArray>();
    String[] dualIntVarLabels = analysisModel.getDualInternalVariablesLabels();
    for (int i = 0; i < dualIntVarLabels.length; i++) {
      vtkDoubleArray aux = new vtkDoubleArray();
      aux.SetName(dualIntVarLabels[i]);
      aux.SetNumberOfTuples(integrationPointsIndices.size());
      dualIntVariable.add(aux);
    }

    try {
      for (Element element : elementsList) {
        int ipNumber = element.getDegenerations().size();
        for (int i = 0; i < ipNumber; i++) {
          String intPointName = "E" + element.getLabel() + "-IP" + i;
          int intPointIndex = this.integrationPointsIndices.get(intPointName);
          // Filling internal variable and dual internal variable arrays
          Degeneration dgn = element.getDegenerations().get(i);
          IVector intVar = element.getPointInternalVariables(dgn);
          IVector dualIntVar = dgn.mountDualInternalVariableVector(intVar);
          int variableArrayCounter = 0;
          for (int j = 0; j < intVarLabels.length; j++) {
            intVariables.get(variableArrayCounter).SetValue(intPointIndex, intVar.getElement(j));
            dualIntVariable.get(variableArrayCounter).SetValue(intPointIndex, dualIntVar.getElement(j));
            variableArrayCounter++;
          }
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }

    for (int i = 0; i < intVariables.size(); i++) {
      internalPointsSurface.GetPointData().AddArray(intVariables.get(i));
    }
    for (int i = 0; i < dualIntVariable.size(); i++) {
      internalPointsSurface.GetPointData().AddArray(dualIntVariable.get(i));
    }

    vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

    writer.SetFileName(this.vtkPath + File.separator + "internal-variables" + File.separator + this.rootName + "-step-" + step + ".vtp");
    writer.AddInputDataObject(internalPointsSurface);
    writer.Write();

  }

  public void fillNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
    // Preparing the vtk objects that will store the field variables for each
    // step
    vtkDoubleArray displacements = new vtkDoubleArray();
    displacements.SetNumberOfComponents(3);
    displacements.SetName("displacements");
    displacements.SetNumberOfTuples(nodesList.size());

    ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
    for (String fieldVarLabel : this.getNodeDofLabels(analysisModel)) {
      if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) && (!fieldVarLabel.equals("Dz"))) {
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

    writer.SetFileName(this.vtkPath + File.separator + "field-variables" + File.separator + this.rootName + "step-" + step + ".vtp");
    writer.AddInputDataObject(polydata);
    writer.Write();

  }

  public void fillSmoothingDomainsResults(ArrayList<IntegrationDomain> integrationDomains, AnalysisModel analysisModel, String step) {

    String[] internalVariables = analysisModel.getInternalVariablesLabels();
    String[] dualInternalVariables = analysisModel.getDualInternalVariablesLabels();
    HashMap<String, vtkDoubleArray> smoothingDomainsVariables = new HashMap<String, vtkDoubleArray>();
    // ArrayList<vtkDoubleArray> smoothingDomainsVariables = new
    // ArrayList<vtkDoubleArray>();
    for (String variable : internalVariables) {
      vtkDoubleArray variablesArray = new vtkDoubleArray();
      variablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
      variablesArray.SetName(variable);
      smoothingDomainsVariables.put(variable, variablesArray);
    }
    for (String variable : dualInternalVariables) {
      vtkDoubleArray variablesArray = new vtkDoubleArray();
      variablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
      variablesArray.SetName(variable);
      smoothingDomainsVariables.put(variable, variablesArray);
    }

    // Adding the labels of the constitutive variables
    // TODO see how to generalise
    Degeneration aux = ((SmoothingDomain) integrationDomains.get(0)).getDg();
    if (aux.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

      // The constitutive variables labels
      String[] cvLabels = aux.getRepresentation().getCm().getConstitutiveVariablesLabels();
      for (int i = 0; i < cvLabels.length; i++) {
        vtkDoubleArray variablesArray = new vtkDoubleArray();
        variablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
        variablesArray.SetName(cvLabels[i]);
        smoothingDomainsVariables.put(cvLabels[i], variablesArray);
      }
    }// End constitutive variables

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

        if (integrationDomain instanceof NodeBasedSmoothingDomain) {
          Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

          // Appending the internal variables
          IVector intVar;
          intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
          int internalVariablesCounter = 0;
          for (double value : intVar.getVector()) {

            int intCellCounter = 1;
            for (int i = 0; i < integrationDomain.getIntegrationCells().size(); i++) {
              // for (IntegrationCell intCell :
              // integrationDomain.getIntegrationCells()) {
              String label = integrationDomain.getLabel() + "-" + intCellCounter;
              smoothingDomainsVariables.get(internalVariables[internalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(label), value);
              intCellCounter++;
            }
            internalVariablesCounter++;
          }

          // Appending the dual internal variables
          IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
          int dualInternalVariablesCounter = 0;
          for (double value : dualIntVar.getVector()) {
            int intCellCounter = 1;
            for (int i = 0; i < integrationDomain.getIntegrationCells().size(); i++) {
              String label = integrationDomain.getLabel() + "-" + intCellCounter;
              smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(label), value);
              intCellCounter++;
            }
            dualInternalVariablesCounter++;
          }

          // Adding the value of the constitutive variables
          // TODO see how to generalise
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            // The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);

              int intCellCounter = 1;
              for (int j = 0; j < integrationDomain.getIntegrationCells().size(); j++) {
                // for (IntegrationCell intCell :
                // integrationDomain.getIntegrationCells()) {
                String label = integrationDomain.getLabel() + "-" + intCellCounter;
                smoothingDomainsVariables.get(cvLabels[i]).SetValue(this.integrationDomainsIndices.get(label), value);
                intCellCounter++;
              }
            }
          }

        } else {

          Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

          // Appending the internal variables
          IVector intVar;

          intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();

          int internalVariablesCounter = 0;
          for (double value : intVar.getVector()) {
            smoothingDomainsVariables.get(internalVariables[internalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
            internalVariablesCounter++;
          }

          // Appending the dual internal variables
          IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
          int dualInternalVariablesCounter = 0;
          for (double value : dualIntVar.getVector()) {
            smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
            dualInternalVariablesCounter++;
          }

          // Adding the value of the constitutive variables
          // TODO see how to generalise
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            // The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              smoothingDomainsVariables.get(cvLabels[i]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
            }
          }

          // Appending the phase field
          if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
            String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
            String pfInternalVariables = additionalInternalVariables[0];
            double pfvalue = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
            smoothingDomainsVariables.get(pfInternalVariables).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), pfvalue);
          }
        }
      } else {
        throw new UnsupportedOperationException("Operation not supported");
      }
    }// End loop Smoothing Domains

    vtkPolyData polydata = new vtkPolyData();
    polydata.SetPoints(this.verticesList);
    polydata.SetPolys(this.integrationDomainsList);
    for (vtkDoubleArray value : smoothingDomainsVariables.values()) {
      polydata.GetCellData().AddArray(value);

    }

    vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

    writer.SetFileName(this.vtkPath + File.separator + "internal-variables" + File.separator + this.rootName + "step-" + step + ".vtp");
    writer.AddInputDataObject(polydata);
    writer.Write();
  }

  public void fillCoupledModelCellsResults(ArrayList<IntegrationDomain> integrationDomains, ArrayList<Element> elements, AnalysisModel analysisModel, String step) {

    String[] internalVariables = analysisModel.getInternalVariablesLabels();
    String[] dualInternalVariables = analysisModel.getDualInternalVariablesLabels();
    HashMap<String, vtkDoubleArray> smoothingDomainsVariables = new HashMap<String, vtkDoubleArray>();
    HashMap<String, vtkDoubleArray> femVariables = new HashMap<String, vtkDoubleArray>();

    vtkStringArray spimLabels = new vtkStringArray();
    vtkStringArray femLabels = new vtkStringArray();

    for (String variable : internalVariables) {
      vtkDoubleArray spimVariablesArray = new vtkDoubleArray();
      spimVariablesArray.SetNumberOfTuples(this.integrationDomainsIndices.size());
      spimVariablesArray.SetName(variable);
      smoothingDomainsVariables.put(variable, spimVariablesArray);

      spimLabels.SetNumberOfComponents(1);
      spimLabels.SetName("SPIM Label");
      spimLabels.SetNumberOfTuples(this.integrationDomainsIndices.size());

      vtkDoubleArray femVariablesArray = new vtkDoubleArray();
      femVariablesArray.SetNumberOfTuples(elements.size());
      femVariablesArray.SetName(variable);
      femVariables.put(variable, femVariablesArray);

      femLabels.SetNumberOfComponents(1);
      femLabels.SetName("FEM Label");
      femLabels.SetNumberOfTuples(elements.size());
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

    // Adding the labels of the constitutive variables
    // TODO see how to generalise
    // Degeneration aux = ((SmoothingDomain) integrationDomains.get(0)).getDg();
    Degeneration aux = elements.get(0).getDegenerations().get(0);
    if (aux.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

      // The constitutive variables labels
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

    int intLabelCounter = 0;
    for (IntegrationDomain integrationDomain : integrationDomains) {
      if (integrationDomain instanceof SmoothingDomain) {
        spimLabels.SetValue(intLabelCounter, integrationDomain.getLabel());
        intLabelCounter++;

        if (integrationDomain instanceof NodeBasedSmoothingDomain) {
          Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

          // Appending the internal variables
          IVector intVar;
          intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
          int internalVariablesCounter = 0;
          for (double value : intVar.getVector()) {

            int intCellCounter = 1;
            for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {

              String label = integrationDomain.getLabel() + "-" + intCellCounter;
              smoothingDomainsVariables.get(internalVariables[internalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(label), value);
              intCellCounter++;
            }
            internalVariablesCounter++;
          }

          // Appending the dual internal variables
          try {
            IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
            int dualInternalVariablesCounter = 0;
            for (double value : dualIntVar.getVector()) {

              int intCellCounter = 1;
              for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {

                String label = integrationDomain.getLabel() + "-" + intCellCounter;
                smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(label), value);
                intCellCounter++;
              }
              dualInternalVariablesCounter++;
            }
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          // Adding the value of the constitutive variables
          // TODO see how to generalise
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            // The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);

              int intCellCounter = 1;
              for (IntegrationCell intCell : integrationDomain.getIntegrationCells()) {

                String label = integrationDomain.getLabel() + "-" + intCellCounter;
                smoothingDomainsVariables.get(cvLabels[i]).SetValue(this.integrationDomainsIndices.get(label), value);
                intCellCounter++;
              }
            }
          }

        } else {

          Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

          // Appending the internal variables
          IVector intVar;
          intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
          int internalVariablesCounter = 0;
          for (double value : intVar.getVector()) {
            smoothingDomainsVariables.get(internalVariables[internalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
            internalVariablesCounter++;
          }

          // Appending the dual internal variables
          try {
            IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
            int dualInternalVariablesCounter = 0;
            for (double value : dualIntVar.getVector()) {
              smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
              dualInternalVariablesCounter++;
            }
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }

          // Adding the value of the constitutive variables
          // TODO see how to generalise
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            // The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              smoothingDomainsVariables.get(cvLabels[i]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
            }
          }

          // Appending the phase field
          if (analysisModel instanceof PhaseFieldStaggeredAnalysisModel) {
            String[] additionalInternalVariables = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getAdditionalInternalVariablesLabels();
            String pfInternalVariables = additionalInternalVariables[0];
            double pfvalue = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
            smoothingDomainsVariables.get(pfInternalVariables).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), pfvalue);
          }
        }
      } else {
        throw new UnsupportedOperationException("Operation not supported");
      }
    }// End loop Smoothing Domains

    vtkPolyData spimPolydata = new vtkPolyData();
    spimPolydata.SetPoints(this.verticesList);
    spimPolydata.SetPolys(this.integrationDomainsList);
    for (vtkDoubleArray value : smoothingDomainsVariables.values()) {
      spimPolydata.GetCellData().AddArray(value);
    }
    spimPolydata.GetCellData().AddArray(spimLabels);

    int intLabelElementCounter = 0;
    for (Element element : elements) {
      femLabels.SetValue(intLabelElementCounter, element.getLabel());
      intLabelElementCounter++;

      // Appending the internal variables
      IVector intVar = element.getPointInternalVariables(element.getDegenerations().get(0));
      int internalVariablesCounter = 0;
      for (double value : intVar.getVector()) {
        femVariables.get(internalVariables[internalVariablesCounter]).SetValue(this.elementsIndices.get(element.getLabel()), value);
        internalVariablesCounter++;
      }

      // Appending the dual internal variables
      try {
        IVector dualIntVar = element.getDegenerations().get(0).mountDualInternalVariableVector(intVar);
        int dualInternalVariablesCounter = 0;
        for (double value : dualIntVar.getVector()) {
          femVariables.get(dualInternalVariables[dualInternalVariablesCounter]).SetValue(this.elementsIndices.get(element.getLabel()), value);
          dualInternalVariablesCounter++;
        }
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }

      // Adding the value of the constitutive variables
      // TODO see how to generalise
      if (element.getDegenerations().get(0).getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

        // The constitutive variables labels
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
        femVariables.get(pfInternalVariables).SetValue(this.elementsIndices.get(element.getLabel()), pfvalue);
      }

    }// End loop Elements

    vtkPolyData femPolydata = new vtkPolyData();
    femPolydata.SetPoints(this.nodesList);
    femPolydata.SetPolys(this.elementsList);
    for (vtkDoubleArray value : femVariables.values()) {
      femPolydata.GetCellData().AddArray(value);
    }
    femPolydata.GetCellData().AddArray(femLabels);

    vtkMultiBlockDataSet multiBlocks = new vtkMultiBlockDataSet();
    multiBlocks.SetBlock(0, femPolydata);
    multiBlocks.SetBlock(1, spimPolydata);

    vtkXMLMultiBlockDataWriter writer = new vtkXMLMultiBlockDataWriter();
    writer.SetFileName(this.vtkPath + File.separator + "internal-variables" + File.separator + this.rootName + "step-" + step + ".vtm");
    writer.AddInputDataObject(multiBlocks);
    writer.Write();
  }

  public void fillCoupledModelNodalResults(ArrayList<Node> nodesList, AnalysisModel analysisModel, String step) {
    // Preparing the vtk objects that will store the field variables for each
    // step
    vtkDoubleArray displacements = new vtkDoubleArray();
    displacements.SetNumberOfComponents(3);
    displacements.SetName("displacements");
    displacements.SetNumberOfTuples(nodesList.size());

    vtkStringArray labels = new vtkStringArray();
    labels.SetNumberOfComponents(1);
    labels.SetName("label");
    labels.SetNumberOfTuples(nodesList.size());

    ArrayList<vtkDoubleArray> otherFieldVariables = new ArrayList<vtkDoubleArray>();
    for (String fieldVarLabel : this.getNodeDofLabels(analysisModel)) {
      if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) && (!fieldVarLabel.equals("Dz"))) {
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

      labels.SetValue(nodeIndex, node.getLabel());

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
    femPolyData.GetPointData().AddArray(labels);
    multiBlocks.SetBlock(0, femPolyData);

    vtkPolyData spimPolyData = new vtkPolyData();
    spimPolyData.SetPoints(this.nodesList);
    spimPolyData.SetPolys(this.backgroundCellsList);
    spimPolyData.GetPointData().AddArray(displacements);
    for (vtkDoubleArray value : otherFieldVariables) {
      spimPolyData.GetPointData().AddArray(value);
    }
    spimPolyData.GetPointData().AddArray(labels);
    multiBlocks.SetBlock(1, spimPolyData);

    vtkXMLMultiBlockDataWriter writer = new vtkXMLMultiBlockDataWriter();
    writer.SetFileName(this.vtkPath + File.separator + "field-variables" + File.separator + this.rootName + "step-" + step + ".vtm");
    writer.AddInputDataObject(multiBlocks);
    writer.Write();
  }

  private ArrayList<Double> getNodeStateVariables(Node node) {
    DoublePointValues dpv = new DoublePointValues((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE));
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

  public void update(ArrayList<Node> nodesList, ArrayList<Element> elements, IHashMap<String, HalfEdgeDataStructure> domainTopologies, ArrayList<IntegrationCellVertex> integrationCellsVertices,
      ArrayList<IntegrationDomain> integrationDomains) {
    this.SetNodesList(nodesList);
    this.setFiniteElementsList(elements);
    this.setBackgroundCellsList(domainTopologies);
    this.SetVerticesList(integrationCellsVertices);
    this.setIntegrationDomainsList(integrationDomains);
  }

  public String getModelName() {
    return modelName;
  }

  public void setModelName(String modelName) {
    this.modelName = modelName;
  }

  public boolean getIsMicroscaleModel() {
    return isMicroscaleModel;
  }

  public void setIsMicroscaleModel(boolean isMicroscaleModel) {
    this.isMicroscaleModel = isMicroscaleModel;
  }

}
