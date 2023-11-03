/**
 * 
 */
package br.ufmg.dees.insane.persistence.datamodelpersistence;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.poi.ss.formula.functions.T;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.persistence.sqlentity.ElementDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementNodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.leastsquareanalysis.ValuesExtrapolator;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import vtk.vtkCellArray;
import vtk.vtkDataSetSurfaceFilter;
import vtk.vtkDelaunay2D;
import vtk.vtkDoubleArray;
import vtk.vtkIdList;
import vtk.vtkNativeLibrary;
import vtk.vtkPointSet;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolygon;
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

    this.vtkPath = path + File.separator + "vtk-files-" + rootName;
    File vtkDirectory = new File(vtkPath);
    if (vtkDirectory.mkdir()) {
    }
    ;
    this.rootName = rootName;
    File vtkFieldVarDirectory = new File(vtkPath + File.separator + "field-variables");
    if (vtkFieldVarDirectory.mkdir()) {
    }
    ;
    File vtkIntVarDirectory = new File(vtkPath + File.separator + "internal-variables");
    if (vtkIntVarDirectory.mkdir()) {
    }
    ;
  }

  /**
   * This method fills the vtk writer with the nodes coming from INSANE.
   * 
   * @param nodesList The nodes list storage in INSANE model.
   */
  public void SetNodesList(ArrayList<Node> nodesList) {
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
    for(NodeDb node : nodesList) {
      this.nodesIndices.put(Integer.toString(node.getId()), nodeCounter);
      this.nodesList.InsertNextPoint(node.getX(), node.getY(), node.getZ());
      nodeCounter++;
    }
  }

  public void SetVerticesList(ArrayList<IntegrationCellVertex> verticesList) {
    int vertexCounter = 0;
    for (IntegrationCellVertex vertex : verticesList) {
      this.verticesIndices.put(vertex.getLabel(), vertexCounter);
      this.verticesList.InsertNextPoint(vertex.getPoint().getX(), vertex.getPoint().getY(), vertex.getPoint().getZ());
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

  public void setBackgroundCellsList(HalfEdgeDataStructure domainTopology) {
    int backgroundCellCounter = 0;
    for (Face backgroundCell : domainTopology.getFacesList()) {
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
      this.elementsIndices.put(Integer.toString(element.getId()), finiteElementsCounter);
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
    if(results.containsKey(NodeResult2DDb.class.getName())) {
      List<NodeResult2DDb> nodeResults = (List<NodeResult2DDb>) results.get(NodeResult2DDb.class.getName());
      vtkDoubleArray displacements = new vtkDoubleArray();
      displacements.SetNumberOfComponents(2);
      displacements.SetName("displacements");
      displacements.SetNumberOfTuples(nodeResults.size());
      for(NodeResult2DDb node : nodeResults) {
        int nodeIndex = this.nodesIndices.get(Integer.toString(node.getNode().getId()));
        displacements.SetTuple2(nodeIndex, node.getDisplacementX(), node.getDisplacementY());
      }
      femPolyData.GetPointData().AddArray(displacements);
    }
    if(results.containsKey(NodeResultPfDb.class.getName())) {
      List<NodeResultPfDb> nodeResults = (List<NodeResultPfDb>) results.get(NodeResultPfDb.class.getName());
      vtkDoubleArray variableField = new vtkDoubleArray();
      variableField.SetNumberOfTuples(nodeResults.size());
      variableField.SetName("Phase-Field");
      for(NodeResultPfDb node : nodeResults) {
        int nodeIndex = this.nodesIndices.get(Integer.toString(node.getNode().getId()));
        variableField.SetValue(nodeIndex, node.getPhi());
      }
      femPolyData.GetPointData().AddArray(variableField);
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
  private void fillExtrapolatedFemNodalFieldResultsFromDb(vtkPointSet femPolyData, HashMap<String, Object> results, List<ElementNodeDb> elementNodes, List<NodeDb> nodes) {
    ValuesExtrapolator ve = new ValuesExtrapolator(3);
    if(results.containsKey(GaussPointResult2DDb.class.getName())) {
      List<GaussPointResult2DDb> gpResults = (List<GaussPointResult2DDb>) results.get(GaussPointResult2DDb.class.getName());
      
      vtkDoubleArray vtkStressXX = new vtkDoubleArray();
      vtkStressXX.SetNumberOfTuples(gpResults.size());
      vtkStressXX.SetName("Stress_xx");
      
      vtkDoubleArray vtkStrainXX = new vtkDoubleArray();
      vtkStrainXX.SetNumberOfTuples(gpResults.size());
      vtkStrainXX.SetName("Strain_xx");
      
      vtkDoubleArray vtkStressYY = new vtkDoubleArray();
      vtkStressYY.SetNumberOfTuples(gpResults.size());
      vtkStressYY.SetName("Stress_yy");
      
      vtkDoubleArray vtkStrainYY = new vtkDoubleArray();
      vtkStrainYY.SetNumberOfTuples(gpResults.size());
      vtkStrainYY.SetName("Strain_yy");
      
      vtkDoubleArray vtkStressXY = new vtkDoubleArray();
      vtkStressXY.SetNumberOfTuples(gpResults.size());
      vtkStressXY.SetName("Stress_xy");
      
      vtkDoubleArray vtkStrainXY = new vtkDoubleArray();
      vtkStrainXY.SetNumberOfTuples(gpResults.size());
      vtkStrainXY.SetName("Strain_xy");
      
      for(NodeDb node : nodes) {
        // Getting a stream of elements with current node
        Stream<ElementDb> elementStream = elementNodes.stream()
            .filter(i -> i.getNode() == node)
            .map(i -> i.getElement());

        // Getting gauss points of elements
        List<GaussPointDb> gaussPoints = elementStream.map(i -> i.getGaussPoints())
            .flatMap(List::stream)
            .collect(Collectors.toList());
        
        // Defining interest point
        IPoint3d ip = new IPoint3d(node.getX(), node.getY(), node.getZ());
        
        // Defining interpolation points and values
        IPoint3d[] points = new IPoint3d[gaussPoints.size()];
        IMatrix pointValues = new IMatrix(gaussPoints.size(), 6);
        for(int i = 0; i < gaussPoints.size(); i++) {
          GaussPointDb gaussPoint = gaussPoints.get(i);
          IPoint3d point3d = new IPoint3d(gaussPoint.getX(), gaussPoint.getY(), gaussPoint.getZ());
          GaussPointResult2DDb gaussPointResult = gpResults.stream()
              .filter(r -> r.getGaussPoint().getId() == gaussPoint.getId())
              .collect(Collectors.toList()).get(0);
          points[i] = point3d;
          pointValues.setElement(i, 0, gaussPointResult.getStress_xx());
          pointValues.setElement(i, 1, gaussPointResult.getStrain_xx());
          pointValues.setElement(i, 2, gaussPointResult.getStress_yy());
          pointValues.setElement(i, 3, gaussPointResult.getStrain_yy());
          pointValues.setElement(i, 4, gaussPointResult.getStress_xy());
          pointValues.setElement(i, 5, gaussPointResult.getStrain_xy());
        }      
        
        int nodeIndex = this.nodesIndices.get(Integer.toString(node.getId()));
        IMatrix interpolatedValues = ve.recoverExtrapolatedValue(ip, points, pointValues);
        vtkStressXX.SetValue(nodeIndex, interpolatedValues.getElement(0, 0));
        vtkStrainXX.SetValue(nodeIndex, interpolatedValues.getElement(0, 1));
        vtkStressYY.SetValue(nodeIndex, interpolatedValues.getElement(0, 2));
        vtkStrainYY.SetValue(nodeIndex, interpolatedValues.getElement(0, 3));
        vtkStressXY.SetValue(nodeIndex, interpolatedValues.getElement(0, 4));
        vtkStrainXY.SetValue(nodeIndex, interpolatedValues.getElement(0, 5));
      }
      femPolyData.GetPointData().AddArray(vtkStressXX);
      femPolyData.GetPointData().AddArray(vtkStrainXX);
      femPolyData.GetPointData().AddArray(vtkStressYY);
      femPolyData.GetPointData().AddArray(vtkStrainYY);
      femPolyData.GetPointData().AddArray(vtkStressXY);
      femPolyData.GetPointData().AddArray(vtkStrainXY);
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

    // Counter to make nodal average
    int[] counter = new int[nodesIndices.size()];

    IMatrix intVar = new IMatrix(nodesIndices.size(), intVariables.size());
    IMatrix dualIntVar = new IMatrix(nodesIndices.size(), dualIntVariables.size());

    // Calculating the extrapolated values
    for (Element element : elementList) {
      // Getting internal variables for the element
      int nRows = element.getAnalysisModel().getNumberOfInternalVariables(); // Associated
                                                                             // to
                                                                             // Internal
                                                                             // Variable
      int nCols = element.getDegenerations().size(); // Associated to Incidence
      IMatrix auxIntVar = element.getExtrapolatedValues(Degeneration.IVAR, nRows, nCols, false, 0.0, 0.0);
      IMatrix auxDualIntVar = element.getExtrapolatedValues(Degeneration.DIVAR, nRows, nCols, false, 0.0, 0.0);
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
      }
    }

    for (int i = 0; i < nodesList.GetNumberOfPoints(); i++) {
      // Correcting the value of internal variable and dual internal variable
      for (int j = 0; j < intVarLabels.length; j++) {
        intVar.setElement(i, j, intVar.getElement(i, j) / counter[i]);
        dualIntVar.setElement(i, j, dualIntVar.getElement(i, j) / counter[i]);
      }
    }

    // Setting internal variable and dual internal variable in vtk double array
    for (int i = 0; i < intVar.getNumRow(); i++) {
      for (int j = 0; j < intVar.getNumCol(); j++) {
        intVariables.get(j).SetValue(i, intVar.getElement(i, j));
        dualIntVariables.get(j).SetValue(i, dualIntVar.getElement(i, j));
      }
    }

    // Setting internal variables and dual internal variables in vtk poly data
    for (int i = 0; i < intVariables.size(); i++) {
      femPolyData.GetPointData().AddArray(intVariables.get(i));
      femPolyData.GetPointData().AddArray(dualIntVariables.get(i));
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
    } else if (analysisModel instanceof Plane) {
      vtkPolyData femPolyData = new vtkPolyData();
      femPolyData.SetPoints(this.nodesList);
      femPolyData.SetPolys(this.elementsList);
      this.fillFemNodalFieldResults(femPolyData, nodesList, analysisModel);
      this.fillFemNodalInternalVariablesResults(femPolyData, elementsList, analysisModel);
      vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

      writer.SetFileName(this.vtkPath + File.separator + "field-variables" + File.separator + this.rootName + "-step-" + step + ".vtp");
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
  public void fillFemNodalResultsFromDb(HashMap<String, Object> results, int step, List<ElementNodeDb> elementNodes, List<NodeDb> nodes) {
    vtkPolyData femPolyData = new vtkPolyData();
    femPolyData.SetPoints(this.nodesList);
    femPolyData.SetPolys(this.elementsList);
    long t0 = System.currentTimeMillis();
    this.fillFemNodalFieldResultsFromDb(femPolyData, results);
    long t1 = System.currentTimeMillis();
    System.out.println("Filling nodal results: " + (t1 - t0)/1000 + " seconds.");
    t0 = System.currentTimeMillis();
    this.fillExtrapolatedFemNodalFieldResultsFromDb(femPolyData, results, elementNodes, nodes);
    t1 = System.currentTimeMillis();
    System.out.println("Filling extrapolated nodal results: " + (t1 - t0)/1000 + " seconds.");
    vtkXMLPolyDataWriter writer = new vtkXMLPolyDataWriter();

    writer.SetFileName(this.vtkPath + File.separator + "field-variables" + File.separator + this.rootName + "-step-" + step + ".vtp");
    writer.AddInputDataObject(femPolyData);
    writer.Write();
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
    for (String fieldVarLabel : analysisModel.getDofLabels().getStringPointValue()) {
      if ((!fieldVarLabel.equals("Dx")) && (!fieldVarLabel.equals("Dy")) && (!fieldVarLabel.equals("Dz"))) {
        vtkDoubleArray otherFieldVariable = new vtkDoubleArray();
        otherFieldVariable.SetNumberOfTuples(nodesList.size());
        otherFieldVariable.SetName(fieldVarLabel);
        otherFieldVariables.add(otherFieldVariable);
      }
    }

    // PhaseField
    vtkDoubleArray phaseField = new vtkDoubleArray();
    if (analysisModel instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || analysisModel instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
      phaseField.SetNumberOfComponents(1);
      phaseField.SetName("PF");
      phaseField.SetNumberOfTuples(nodesList.size());
    }

    ArrayList<String> fieldVarLabel = analysisModel.getDofLabels().getStringPointValue();
    int nodeCounter = 0;
    for (Node node : nodesList) {
      ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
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

      // Phase Field
      if (analysisModel instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || analysisModel instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
        double addStateVariables = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
        phaseField.SetTuple1(nodeIndex, addStateVariables);
      }

      nodeCounter++;
    }

    vtkPolyData polydata = new vtkPolyData();
    polydata.SetPoints(this.nodesList);
    polydata.SetPolys(this.backgroundCellsList);
    polydata.GetPointData().AddArray(displacements);
    for (vtkDoubleArray value : otherFieldVariables) {
      polydata.GetPointData().AddArray(value);
    }
    // Phase Field
    if (analysisModel instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || analysisModel instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
      polydata.GetPointData().AddArray(phaseField);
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

    // Phase Field
    if (analysisModel instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || analysisModel instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
      // String[] additionalInternalVariables =
      // ((PhaseFieldStaggeredAnalysisModelMeshfree)
      // analysisModel).getAdditionalInternalVariablesLabels();
      // String pfInternalVariables = additionalInternalVariables[0];
      vtkDoubleArray variablesArray = new vtkDoubleArray();
      variablesArray.SetNumberOfTuples(integrationDomains.size());
      variablesArray.SetName("phi");
      smoothingDomainsVariables.put("phi", variablesArray);
    }

    for (IntegrationDomain integrationDomain : integrationDomains) {
      if (integrationDomain instanceof SmoothingDomain) {
        Degeneration dg = ((SmoothingDomain) integrationDomain).getDg();

        // Appending the internal variables
        IVector intVar;
        if (((SmoothingDomain) integrationDomain).getAnalysisModel() instanceof PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
          intVar = ((SmoothingDomain) integrationDomain).getGreenLagrangeStrainTensor();
        } else {
          intVar = ((SmoothingDomain) integrationDomain).getPointInternalVariables();
        }
        int internalVariablesCounter = 0;
        for (double value : intVar.getVector()) {
          smoothingDomainsVariables.get(internalVariables[internalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
          internalVariablesCounter++;
        }

        // Appending the dual internal variables
        try {
          IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
          int dualInternalVariablesCounter = 0;
          for (double value : dualIntVar.getVector()) {
            smoothingDomainsVariables.get(dualInternalVariables[dualInternalVariablesCounter]).SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
            dualInternalVariablesCounter++;
          }
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }

        // Appending the phase field
        if (analysisModel instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || analysisModel instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
          double value = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
          smoothingDomainsVariables.get("phi").SetValue(this.integrationDomainsIndices.get(integrationDomain.getLabel()), value);
        }

        // Appending the constitutive variables
        // TODO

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

    writer.SetFileName(this.vtkPath + File.separator + "internal-variables" + File.separator + this.rootName + "step-" + step + ".vtp");
    writer.AddInputDataObject(polydata);
    writer.Write();

  }

  /**
   * This method returns the state variables values of the nodes.
   * 
   * @param node The node.
   * @return a DoublePointValue with the state variables.
   */
  private ArrayList<Double> getNodeStateVariables(Node node) {
    DoublePointValues dpv = new DoublePointValues((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE));
    DoublePointValues addDpv = new DoublePointValues();
    addDpv = (DoublePointValues) node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE);
    if (addDpv != null) {
      dpv.addPointValue(addDpv.getDoublePointValue(0));
    }
    return dpv.getDoublePointValue();
  }

  /**
   * This method returns the dof labels.
   * 
   * @param analysisModel The analysis model.
   * @return The StringPointValue with the dof labels refering to that analysis
   *         model.
   */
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

}
