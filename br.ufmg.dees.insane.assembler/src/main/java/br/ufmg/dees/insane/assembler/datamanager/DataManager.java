package br.ufmg.dees.insane.assembler.datamanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.FemAssemblerParallel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

public class DataManager implements RemoteDataManager, Serializable {
  
  private static final long serialVersionUID = 1L;
  
  public int sizeOfXp;
  
  public int sizeOfXu;
  
  public int xuGlobal;
  
  public int xuLocal;
  
  public int xuNonLocal;
  
  private int numProcesses;
  
  private int[] mappingLocal;
  
  private boolean[] dofLocation;
  
  private int[] localDof;
  
  public double[] ax;
  
  public int[] ai;
  
  public int[] ap;
  
  public double[] f;
  
  public int[] localAi;
  
  public int[] localAp;
  
  public int[] localAx;
  
  public int nnz;
  
  int[] dnnz;
  int[] onnz;
  
  private ArrayList<byte[]> data;

  private ArrayList<Element> elementList = new ArrayList<Element>();
  
  private ArrayList<Node> nodeList = new ArrayList<Node>();
  
  private ArrayList<Node> localNodeList = new ArrayList<Node>();
  
  private ProblemDriver problemDriver;
  
  private AnalysisModel globalAnalysisModel;
  
  private ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
  
  private ArrayList<Shape> shapes = new ArrayList<Shape>();
  
  private ArrayList<Material> materials = new ArrayList<Material>();
  
  private ArrayList<LoadCombination> loadCombinationList = new ArrayList<LoadCombination>();
  
  private ArrayList<FemLoading> loadingList = new ArrayList<FemLoading>();
  
  
  public ArrayList<byte[]> getData() {
    return this.data;
  }
  
  public void setData(ArrayList<byte[]> data) {
    this.data = data;
  }
  
  public ArrayList<Node> getNodeList() {
    return nodeList;
  }

  public void setNodeList(ArrayList<Node> nodeList) {
    this.nodeList = nodeList;
  }

  public ArrayList<Element> getElementList() {
    return elementList;
  }

  public void setElementList(ArrayList<Element> elementList) {
    this.elementList = elementList;
  }
  
  public ArrayList<Node> getLocalNodeList() {
    return localNodeList;
  }

  public void setLocalNodeList(ArrayList<Node> localNodeList) {
    this.localNodeList = localNodeList;
  }

  public int getNumProcesses() {
    return numProcesses;
  }

  public void setNumProcesses(int numProcesses) {
    this.numProcesses = numProcesses;
  }
  
  public AnalysisModel getGlobalAnalysisModel() {
    return globalAnalysisModel;
  }

  public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
    this.globalAnalysisModel = globalAnalysisModel;
  }

  @Override
  public ArrayList<byte[]> sendRemoteByte() throws RemoteException {
    return this.data;
  }

  public ProblemDriver getProblemDriver() {
    return problemDriver;
  }

  public void setProblemDriver(ProblemDriver problemDriver) {
    this.problemDriver = problemDriver;
  }
  
  public void setLoadCombinationList(ArrayList<LoadCombination> loadCombinationList) {
    this.loadCombinationList = loadCombinationList;
  }
  
  public ArrayList<LoadCombination> getLoadCombinationList() {
    return this.loadCombinationList;
  }
  
  public FemLoading getLoading(String label) {
    for(FemLoading loading: this.loadingList) {
      if (loading.getLabel().equals(label)) {
        return loading;
      }
    }
    return null;
  }
  
  /**Performs a search through DataManager's node list 
   * @param a node's label
   * @return node with label equals to a
   */
  public Node getNode(String a) {
    Node node;
    ListIterator<Node> nds = this.nodeList.listIterator();
    while (nds.hasNext()) {
      node = nds.next();
      if (node.getLabel().equals(a)) {
        return (node);
      }
    }
    return (null);
  }  

  /**Performs the serialization.
   * @param model model
   * @param rankNodeList arraylist containing nodes for 
   * @param rankElementList arraylist containing elemetos for each rank
   * @throws IOException Exception in IO
   */
  public void writeData(Model model, HashMap<Integer, ArrayList<Node>> rankNodeList , 
      HashMap<Integer, ArrayList<Element>> rankElementList, int sizeOfXu) throws IOException {
    
    this.data = new ArrayList<byte[]>(this.numProcesses);
    ByteArrayOutputStream iS = new ByteArrayOutputStream();
    DataOutputStream dS = new DataOutputStream(iS);

    for (int j = 0; j < this.numProcesses; j++) {
      //Writing Global Analysis Model
      this.writeAnalysisModel(dS, model.getGlobalAnalysisModel());
      
      //Writing Problem Driver
      this.writeProblemDriver(dS, model.getProblemDriver());
      
      //Writing Material List
      ArrayList<Material> materialList = model.getMaterialsList();
      dS.writeInt(materialList.size());
      for (int i = 0; i < materialList.size(); i++) {
        this.writeMaterial(dS, materialList.get(i));
      }
      
      //Writing Degeneration List
      ArrayList<Degeneration> degenerationList = model.getDegenerationsList();
      dS.writeInt(degenerationList.size());
      for (int i = 0; i < degenerationList.size(); i++) {
        this.writeDegeneration(dS, (PrescribedDegeneration) degenerationList.get(i));
      }
      
      //Writing Shape List
      ArrayList<Shape> shapeList = model.getShapesList();
      dS.writeInt(shapeList.size());
      for (int i = 0; i < shapeList.size(); i++) {
        this.writeElementShape(dS, shapeList.get(i));
      }
      
      //Writing Node List
      ArrayList<Node> nodeList = rankNodeList.get(j);
      dS.writeInt(nodeList.size());
      for (int i = 0; i < nodeList.size(); i++) {
        this.writeNode(dS, nodeList.get(i));
      }
   
      //Writing Element List
      ArrayList<Element> elementList = rankElementList.get(j);
      dS.writeInt(elementList.size());
      for (int i = 0; i < elementList.size(); i++) {
        this.writeElement(dS, elementList.get(i));
      }
      
      //Writing LoadCombination
      dS.writeInt(model.getLoadCombinationsList().size());
      for (int i = 0; i < model.getLoadCombinationsList().size(); i++) {
        this.writeLoadCombination(dS, model.getLoadCombinationsList().get(i));
      }
      
      //Writing Loadings
      dS.writeInt(model.getNumberOfLoading());
      for (int i = 0; i < model.getNumberOfLoading(); i++) {
        this.writeLoading(dS, model.getLoadingList().get(i), j);
      }
      
      
      //Writing Size of Xu
      dS.writeInt(sizeOfXu);
     
      this.data.add(iS.toByteArray());
      iS.reset();
    }
  }
  
  /**Performs the deserialization.
   * @param data array of bytes containing the serialized problem
   * @throws IOException Exception in IO
   */
  public void readData(byte[] data) throws IOException {
    ByteArrayInputStream iS = new ByteArrayInputStream(data);
    DataInputStream dS = new DataInputStream(iS);
    
    //Global Analysis Model
    this.globalAnalysisModel = this.readAnalysisModel(dS);
    
    //Problem Driver
    this.setProblemDriver(this.readProblemDriver(dS));
    
    //Material List
    int materialSize = dS.readInt();
    for (int i = 0; i < materialSize; i++) {
      this.materials.add(this.readMaterial(dS));
    }
    
    //Degeneration List
    int degenerationSize = dS.readInt();
    for (int i = 0; i < degenerationSize; i++) {
      this.degenerations.add(this.readDegeneration(dS, this.materials));
    }
    
    //Shape List
    int shapeSize = dS.readInt();
    for (int i = 0; i < shapeSize; i++) {
      this.shapes.add(this.readElementShape(dS));
    }
    
    //Node List
    int nodeSize = dS.readInt();
    for (int i = 0; i < nodeSize; i++) {
      this.nodeList.add(this.readNode(dS));
    }
    
    //Element List
    int elementSize = dS.readInt();
    for (int i = 0; i < elementSize; i++) {
      this.elementList.add(this.readElement(dS));
    }
    
    //Reading LoadCombination
    int loadCombinationSize = dS.readInt();
    for (int i = 0; i < loadCombinationSize; i++) {
      this.loadCombinationList.add(this.readLoadCombination(dS));
    }
    
    //Reading Loadings
    int loadingSize = dS.readInt();
    for (int i = 0; i < loadingSize; i++) {
      this.loadingList.add(this.readLoading(dS));
    }
    
    //Reading Size of Xu
    this.xuGlobal = dS.readInt();
    
  }
  
  
  /**Serialize node in to bytes.
   * @param dS DataOutputStream
   * @param n node
   * @throws IOException Exception in IO
   */
  private void writeNode(DataOutputStream dS, Node n) throws IOException {
    //Node Label
    dS.writeUTF(n.getLabel());
    
    //Node Coordinates
    double[] coord = n.getCoords();
    dS.writeDouble(coord[0]);
    dS.writeDouble(coord[1]);
    dS.writeDouble(coord[2]);
    
    //Node Angle
    dS.writeDouble(n.getAngle());
    
    HashMap<String, Object> nodeValues = n.getNodeValues();
    
    //Node DOF Labels
    StringPointValues spv = (StringPointValues) nodeValues.get(Node.DOF_LABELS);
    ArrayList<String> stringPointValue = spv.getStringPointValue();
    dS.writeInt(stringPointValue.size());
    Iterator<String> iterSpv = stringPointValue.iterator();
    while (iterSpv.hasNext()) {
      dS.writeUTF(iterSpv.next());
    }
    
    
    //Node Restraints
    BooleanPointValues bpv = (BooleanPointValues) nodeValues.get(Node.RESTRAINTS);
    ArrayList<Boolean> booleanPointValue = bpv.getBooleanPointValue();
    Iterator<Boolean> iterBpv = booleanPointValue.iterator();
    while (iterBpv.hasNext()) {
      Boolean restraint = iterBpv.next();
      dS.writeBoolean(restraint);
    }
    
    //Node Equations
    IntPointValues ipv = (IntPointValues) n.getNodeValues(Node.EQUATIONS);
    for (int i = 0; i < n.getNumberOfDegreesOfFreedom(); i++) {
      dS.writeInt(ipv.getIntPointValue(i));
    }
    
    //Node Rank
    dS.writeInt((int) n.getNodeValuesObject("RANK"));
    
    
//    if(nodeValues.containsKey(Node.COEFFICIENTS_C)) {
//      dS.writeInt(8);
//      DoublePointValues dpv = (DoublePointValues) nodeValues.get(Node.COEFFICIENTS_C);
//      ArrayList<Double> doublePointValue = dpv.getDoublePointValue();
//      Iterator<Double> iterDPV = doublePointValue.iterator();
//      while(iterDPV.hasNext()) {
//        double coef = iterDPV.next();
//        dS.writeDouble(coef);
//      }
//    }
  }
  
  private Node readNode(DataInputStream dS) throws IOException {
    Node n = new Node();
    //Node Label
    n.setLabel(dS.readUTF());
    
    //Node Coordinates
    IPoint3d coord = new IPoint3d();
    coord.setX(dS.readDouble());
    coord.setY(dS.readDouble());
    coord.setZ(dS.readDouble());
    n.setPoint(coord);
    
    //Node Angle
    n.setAngle(dS.readDouble());
    
    //Node DOF Label
    int nDoF = dS.readInt();
    StringPointValues spv = new StringPointValues();
    for (int i = 0; i < nDoF; i++) {
      String dofLabel = dS.readUTF();
      spv.addPointValue(dofLabel);
    }
    n.setNodeValues(Node.DOF_LABELS, spv);
    
    //Node Restraints
    BooleanPointValues bpv = new BooleanPointValues();
    for (int i = 0; i < nDoF;i++) {
      Boolean restraint = dS.readBoolean();
      bpv.addPointValue(restraint);
    }
    n.setNodeValues(Node.RESTRAINTS, bpv);
    
    //Node Equations
    IntPointValues ipv = new IntPointValues();
    for (int i = 0; i < nDoF; i++) {
      int eq = dS.readInt();
      ipv.addPointValue(eq);
    }
    n.setNodeValues("OLD_EQUATIONS", ipv);
    //Node Rank
    int rank = dS.readInt();
    n.setNodeValues("RANK", rank);
    
    
    
//    dS.readInt();
//    
//    DoublePointValues dpv = new DoublePointValues();
//    for (int i = 0; i < nDoF; i++) {
//      dpv.addPointValue(dS.readDouble());
//    }
//    n.setNodeValues(Node.COEFFICIENTS_C, dpv);
//    
    return n;
  }
  
  
  private void writeElement(DataOutputStream dS, Element e) throws IOException {
    //Element Type
    dS.writeUTF(e.getClass().getSimpleName());//Triangular
    
    //Element Label
    dS.writeUTF(e.getLabel());
    
    //Element Shape
    dS.writeUTF(e.getShape().getClass().getSimpleName()); //br.ufmg.dees.insane.model.femmodel.shape.T3@378b02df
 
    //Element's Analysis Model 
    dS.writeUTF(e.getAnalysisModel().getClass().getSimpleName());
    
    //Element's Constitutive Model
    dS.writeUTF(e.getConstitutiveModel().getClass().getSimpleName());
       
    ArrayList<ElementNode> nodeList = e.getIncidence();
    Iterator<ElementNode> iterNode = nodeList.listIterator();
    dS.writeInt(nodeList.size());
    while (iterNode.hasNext()) {
      ElementNode node = iterNode.next();
      dS.writeUTF(node.getNode().getLabel());
    }

    ArrayList<Degeneration> degenList =  e.getDegenerations();
    Degeneration degen = degenList.get(0);
    dS.writeUTF(degen.getOriginalLabel()); //degenerations label

  }
    
  private Element readElement(DataInputStream dS) throws IOException {
    Element e = null;
    String type = dS.readUTF();
    String label = dS.readUTF();
    switch (type) {
      case "Quadrilateral":
        e = new Quadrilateral();
        break;
      case "Triangular":
        e = new Triangular();
        break;
    }
    //Element Label
    e.setLabel(label);
    
    //Element Shape
    String shape = dS.readUTF();
    Iterator<Shape> iterShape = this.shapes.iterator();
    while (iterShape.hasNext()) {
      Shape s = iterShape.next();
      if (s.getClass().getSimpleName().equals(shape)) {
        e.setShape(s);
        break;
      }
    }
    
    //Settig Global Analysis Model
    e.setGlobalAnalysisModel(this.globalAnalysisModel);
    
    //Setting Element Problem Driver
    e.setProblemDriver(this.problemDriver);
    
    
    //Setting Element Analysis Model
    String elementAnalysisModel = dS.readUTF();
    e.setAnalysisModel(AnalysisModel.createInstance(elementAnalysisModel));
    
    //Setting Element Constitutive Model
    String elementConstitutiveModel = dS.readUTF();
    ConstitutiveModel cm = ConstitutiveModel.createInstance(elementConstitutiveModel, this.globalAnalysisModel.getLabel());
    e.setConstitutiveModel(cm);

    //Setting Incidence
    int nodeSize = dS.readInt();
    for (int i = 0; i < nodeSize; i++) {
      String nodeLabel = dS.readUTF();
      Node n = this.getNode(nodeLabel);
      e.addNode(n);
    }
    
    //Setting Element Degenerations
    String degenLabel = dS.readUTF();
    Iterator<Degeneration> iterDegen = this.degenerations.iterator();
    while (iterDegen.hasNext()) {
      Degeneration degen = iterDegen.next();
      if (degen.getOriginalLabel().equals(degenLabel)) {
        e.addDegeneration(degen);
        break;
      }
    }
    return e;
  }
  
  /**Material's serialization.
   * @param dS
   * @param mat
   * @throws IOException
   */
  private void writeMaterial(DataOutputStream dS, Material mat) throws IOException {
    dS.writeUTF(mat.getLabel());
    dS.writeUTF(mat.getClass().getSimpleName());
    dS.writeDouble(mat.getMaterialValues(Material.ELASTICITY));
    dS.writeDouble(mat.getMaterialValues(Material.POISSON));
  }
  
  /**Material's deserialization.
   * @param dS
   * @return
   * @throws IOException
   */
  private Material readMaterial(DataInputStream dS) throws IOException {
    String label = dS.readUTF();
    Material mat = Material.createInstance(dS.readUTF());
    mat.setLabel(label);
    mat.setMaterialValues(Material.ELASTICITY, dS.readDouble());
    mat.setMaterialValues(Material.POISSON, dS.readDouble());
    
    return mat; 
  }
  
  
  private ProblemDriver readProblemDriver(DataInputStream dS) throws IOException {
    String label = dS.readUTF();
    return ProblemDriver.createInstance(label);
  }
  
  private void writeProblemDriver(DataOutputStream dS, ProblemDriver problemDriver) throws IOException {
    dS.writeUTF(problemDriver.getLabel());
  }
 
  private Shape readElementShape(DataInputStream dS) throws IOException {
    String type = dS.readUTF();
    return Shape.createInstance(type);
  }
  
  private void writeElementShape(DataOutputStream dS, Shape shp) throws IOException {
    dS.writeUTF(shp.getType());
  }
  
  private AnalysisModel readAnalysisModel(DataInputStream dS) throws IOException {
    String type = dS.readUTF();
    return AnalysisModel.createInstance(type);
  }
  
  private void writeAnalysisModel(DataOutputStream dS, AnalysisModel aM) throws IOException {
    dS.writeUTF(aM.getClass().getSimpleName());
  }
  
  private ConstitutiveModel readConstitutiveModel(DataInputStream dS, String anlModel) throws IOException {
    String type = dS.readUTF();
    return ConstitutiveModel.createInstance(type, anlModel);
  }
    
  private void writeConstitutiveModel(DataOutputStream dS, ConstitutiveModel cM) throws IOException {
    dS.writeUTF(cM.getLabel());
    //dS.writeUTF(str); escrever analysisModel?
  }
  
  
  private void writeDegeneration(DataOutputStream dS, PrescribedDegeneration degen) throws IOException {
    dS.writeUTF(degen.getOriginalLabel());
    dS.writeUTF(degen.getMaterial().getLabel());
    dS.writeDouble(degen.getHeight());
    dS.writeDouble(degen.getThickness());
  }
  
  private PrescribedDegeneration readDegeneration(DataInputStream dS, ArrayList<Material> materialList) throws IOException {
    PrescribedDegeneration pdg = new PrescribedDegeneration();
    pdg.setOriginalLabel(dS.readUTF());;
    String matLabel = dS.readUTF();
    
    Iterator<Material> iterMaterial = materialList.listIterator();
    while (iterMaterial.hasNext()) {
      Material mat = iterMaterial.next();
      if (mat.getLabel().equals(matLabel)) {
        pdg.setMaterial(mat);
        break;
      }
    }
    pdg.setHeight(dS.readDouble());
    pdg.setThickness(dS.readDouble());
    return pdg;
  }
  
  private void writeLoadCombination(DataOutputStream dS, LoadCombination loadCombination) throws IOException {
    //Writing LoadCombination's Label
    dS.writeUTF(loadCombination.getLabel());
    
    //Writing LoadCombination's LoadCases
    dS.writeInt(loadCombination.getNumberOfLoadCases());
    for (LoadCase loadCase : loadCombination.getLoadCasesList()) {
      this.writeLoadCase(dS, loadCase);
    }
    
  }
  
  private LoadCombination readLoadCombination(DataInputStream dS) throws IOException {
    LoadCombination loadCombination = new LoadCombination();
    loadCombination.setLabel(dS.readUTF());
    int loadCaseSize = dS.readInt();
    for (int i = 0; i < loadCaseSize; i++) {
      loadCombination.add(this.readLoadCase(dS));
    }
    return loadCombination;
  }
  
  
  
  private void writeLoadCase(DataOutputStream dS, LoadCase loadCase) throws IOException {
    //Writing LoadCase Label
    dS.writeUTF(loadCase.getLabel());
    
    //Writing LoadCase's Incremental Type
    dS.writeBoolean(loadCase.isIncremental());
    
    //Writing LoadCase's Function
    this.writeScalarFunction(dS, loadCase.getScalarFunction());
  }
  
  private LoadCase readLoadCase(DataInputStream dS) throws IOException {
    LoadCase loadCase = new LoadCase();
    
    //Reading LoadCase Label
    loadCase.setLabel(dS.readUTF());
    
    //Reading LoadCase Incremental Type
    loadCase.setIsIncremental(dS.readBoolean());
    
    //Reading LoadCase Function
    loadCase.setScalarFunction(this.readScalarFunction(dS));
    
    return loadCase;
  }

  private void writeLoading(DataOutputStream dS, FemLoading loading, int rank) throws IOException {
    //Writing Loading Label
    dS.writeUTF(loading.getLabel());
    
    //Writing Loading Nodal Loads
    HashMap<Node, PointValues> lmap = loading.getNodalValues();
    ByteArrayOutputStream iS2 = new ByteArrayOutputStream();
    DataOutputStream dS2 = new DataOutputStream(iS2);
    int count = 0;
    for (HashMap.Entry<Node, PointValues> entry: lmap.entrySet()) {
      Node node = entry.getKey();
      if ((Integer) node.getNodeValuesObject(Node.RANK) == rank) {
        dS2.writeUTF(node.getLabel());
        DoublePointValues dpv = (DoublePointValues) entry.getValue();
        for (int i = 0; i < dpv.getSize(); i++) {
          dS2.writeDouble(dpv.getDoublePointValue(i));
        }
        count++;
      }
    }
    dS.writeInt(count);
    dS.write(iS2.toByteArray());  
  }
  
  private FemLoading readLoading(DataInputStream dS) throws IOException {
    FemLoading loading = new FemLoading();
    
    //Reading Loading Label
    loading.setLabel(dS.readUTF());
    
    //Reading Loading Nodal Loads
    int size = dS.readInt();
    for (int i = 0; i < size; i++) {
      String nodeLabel = dS.readUTF();
      Node node = this.getNode(nodeLabel);
      int nDOF = ((StringPointValues) node.getNodeValuesObject(Node.DOF_LABELS)).getSize();
      DoublePointValues dpv = new DoublePointValues();
      for (int j = 0 ; j < nDOF; j++) {
        dpv.addPointValue(dS.readDouble());
      }
      loading.setNodalValues(node, dpv);
      
    }
    return loading;
  }
  
  private void writeScalarFunction(DataOutputStream dS, ScalarFunction function) throws IOException {
    //Writing Class Name
    dS.writeUTF(function.getClass().getSimpleName());
    
    //Writing ScalarFunction Label
    dS.writeUTF(function.getLabel());
    
    //Writing ScalarFunction Amplitude
    dS.writeDouble(function.getAmplitude());
    
    //Writing ScalarFunction Phase Angle
    dS.writeDouble(function.getPhaseAngle());
    
    //Writing ScalarFunction Period
    dS.writeDouble(function.getPeriod());
    
    //Writing ScalarFunction Start
    dS.writeDouble(function.getStart());
    
    //Writing ScalarFunction End
    dS.writeDouble(function.getEnd());
    
  }
  
  private ScalarFunction readScalarFunction(DataInputStream dS) throws IOException {
    ScalarFunction function = null;
    
    //Reading Class Name
    String className = dS.readUTF();
    
    if (className.equals(ConstantFunction.class.getSimpleName())) {
      function = new ConstantFunction();
    }
    
    //Reading Function Label
    String functionLabel = dS.readUTF();
    function.setLabel(functionLabel);
    
    //Reading ScalarFunction Amplitude
    double amplitude = dS.readDouble();
    function.setAmplitude(amplitude);
    
    //Reading ScalarFunction Phase Angle
    double phaseAngle = dS.readDouble();
    function.setPhaseAngle(phaseAngle);
    
    //Reading ScalarFunction Period
    double period = dS.readDouble();
    function.setPeriod(period);
    
    //Reading ScalarFunction Start
    double start = dS.readDouble();
    function.setStart(start);
    
    //Reading ScalarFunction End
    double end = dS.readDouble();
    function.setEnd(end);
    
    return function;    
  }
  
  
  public void newEquations2(int rank) {
    IntPointValues newEquations;
    IntPointValues oldEquations;
    int rankOwner;
    int eq;
    this.xuLocal = 0;
    this.xuNonLocal = 0;
    this.sizeOfXu = 0;
    
    //Initializing Elements
    for (Element e: this.elementList) {
      e.init();
    }

    //Renumbering Nodes
    for(Node n : this.nodeList) {
      newEquations = new IntPointValues();
      oldEquations = (IntPointValues) n.getNodeValues("OLD_EQUATIONS");
      rankOwner = (int) n.getNodeValuesObject("RANK");
      for (int i = 0; i < n.getNumberOfDegreesOfFreedom(); i++) {
        eq = oldEquations.getIntPointValue(i);
        if (eq > 0 && rankOwner == rank) {
          newEquations.addPointValue(++this.sizeOfXu);
          this.xuLocal++;
        } else if (eq > 0 && rankOwner != rank) {
          newEquations.addPointValue(++this.sizeOfXu);
          this.xuNonLocal++;
        } else {
          newEquations.addPointValue(--this.sizeOfXp);
        }
      }
      n.setNodeValues(Node.EQUATIONS, newEquations); 
    }
    this.mapEquations(rank);
  }

  /**
   * 
   */
  public void newEquations(int rank) {  
    Node n;
    IntPointValues newEquations;
    IntPointValues oldEquations;
    int rankOwner;
    int numberEquation;
    this.xuLocal = 0;
    this.xuNonLocal = 0;
    this.xuGlobal = 0;
    
    //Initializing Elements
    for (Element e: this.elementList) {
      e.init();
    }
    
    //Numbering Local Nodes
    Iterator<Node> iterNode = this.nodeList.iterator();
    while (iterNode.hasNext()) {
      n = iterNode.next();
      rankOwner = (int) n.getNodeValuesObject("RANK");
        
      newEquations = new IntPointValues();
      oldEquations = (IntPointValues) n.getNodeValues("OLD_EQUATIONS");
      for (int i = 0; i < n.getNumberOfDegreesOfFreedom(); i++) {
        numberEquation = oldEquations.getIntPointValue(i);
        if (numberEquation > 0) {
          newEquations.addPointValue(++this.xuGlobal);
          if (rankOwner == rank) {
            this.xuLocal++;
          } else {
            this.xuNonLocal++;
          }
        } else {
          newEquations.addPointValue(--this.sizeOfXp);
          
        }
      }
      n.setNodeValues(Node.EQUATIONS, newEquations);
    }  
    this.mapEquations(rank);
  }
  
  public void mapEquations(int rank) {
    IntPointValues newEquations;
    IntPointValues oldEquations;
    int eq;
    int j = 0;
    int rankOwner;
    this.mappingLocal = new int[this.xuGlobal];
    this.localDof = new int[this.xuLocal];
    this.dofLocation = new boolean[this.xuGlobal];
    
    for (Node n: this.nodeList) {
      rankOwner = (int) n.getNodeValuesObject("RANK");
      newEquations = (IntPointValues) n.getNodeValues(Node.EQUATIONS);
      oldEquations = (IntPointValues) n.getNodeValues("OLD_EQUATIONS");
      for (int i = 0; i < n.getNumberOfDegreesOfFreedom(); i++) {
        eq = newEquations.getIntPointValue(i);
        if (eq > 0) {
          mappingLocal[eq - 1] = oldEquations.getIntPointValue(i);
          if(rankOwner == rank) {
            this.localDof[j++] = mappingLocal[eq - 1];
            dofLocation[eq - 1] = true;
          } else {
            dofLocation[eq - 1] = false;
          }
        }
      }
    }
  }
  
  public void setSparseDs2(int rank) {
    // Auxiliary variables
    int n = this.xuLocal; // number of equations
    int[] elmEqs; // Element's equation numbers
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    this.nnz = 0; // Number of non zeros
    dnnz  = new int[this.xuLocal];
    onnz = new int[this.xuLocal];
    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    for (Element e : this.elementList) {
      elmEqs = this.getElementEquations(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0 && dofLocation[a - 1]) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
              this.setPetscMatrix(a, b);
            }
          }
        }
      }
    }


    this.ap = new int[this.xuLocal + 1]; // Row pointers of the sparse data structure
    this.ai = new int[nnz]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        ai[count] = graph.get(i).pollFirst();
        count++;
      }
      ap[i + 1] = count;
    }

    this.ax = new double[this.nnz];
    
    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.nodeList.size());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", n);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    System.out.printf("%6d\n\n", (n * n));
    System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    System.out.printf("%6d\n\n", nnz);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.1f\n\n", ratio);

  }
  
  public void setPetscMatrix(int a, int b) {
    if(dofLocation[b-1]) {
      this.dnnz[a-1]++;
    } else {
      this.onnz[a-1]++;
    }
  }
  
  public void setSparseDs(int rank) {

    // Auxiliary variables
    int n = this.xuGlobal; // number of equations
    int[] elmEqs; // Element's equation numbers
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    this.nnz = 0; // Number of non zeros
    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    for (Element e: this.elementList) {
      elmEqs = this.getElementEquations(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while

    this.ai = new int[nnz]; // Row pointers of the sparse data structure
    this.ap = new int[n + 1]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        ai[count] = graph.get(i).pollFirst();
        count++;
      }
      ap[i + 1] = count;
    }

    this.ax = new double[this.nnz];
    
    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.nodeList.size());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", n);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    System.out.printf("%6d\n\n", (n * n));
    System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    System.out.printf("%6d\n\n", nnz);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.1f\n\n", ratio);

  }
  
  protected int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getDofLables().getSize();
      for (int j = 0; j < nDof; j++) {
        if (nDof == this.globalAnalysisModel.getNumberOfDof(1)) {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
        } else {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
        }
      }
      i += nDof;
    }
    return equations;
  }
  
//  private boolean[] getElementLocalEquations(Element e, int rank) {
//    boolean localEquations[] = new boolean[e.getNumberOfDegreesOfFreedom()];
//    ElementNode node;
//    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
//    int rankOwner;
//    int i = 0;
//    while (nodes.hasNext()) {
//      node = nodes.next();
//      rankOwner = (int) node.getNode().getNodeValuesObject("RANK");
//      int nDof = node.getDofLables().getSize();
//      for (int j = 0; j < nDof; j++) {
//        if (rankOwner == rank) {
//          localEquations[i] = true;
//        } else {
//          localEquations[i] = false;
//        }
//        i++;
//      }
//    }
//    return localEquations;
//  }
  
  public IMatrix getCuu() throws Exception {
    SparseMatrix kr = new SparseMatrix(this.ap, this.ai);
    
    for (Element element : this.elementList) {
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];  
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0 && dofLocation[b - 1]) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.localNodeList.listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0 && dofLocation[pos - 1]) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    this.ax = kr.getAx();
    return (kr);
  }
  
  public IVector getEp() {
    IVector efv = new IVector(this.xuLocal);
    efv.zero();
    for(Element element: this.elementList) {
      int[] redEquations = this.getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0 && this.dofLocation[a-1]) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
    }
    return (efv);
  }
  
  public IVector getNp() {
    IVector pr = new IVector(this.xuLocal);
    for(Node node : this.nodeList) {
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (a > 0 && this.dofLocation[a -1]) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (pr);
  }
  
  
  public IVector getB() {
    IVector v = this.getNp();
    v.add(this.getEp());
    this.f = v.getVector();
    return v;
  }
  
  static void printMatrix(double[][] matrix) {
    int a = matrix.length;
    int b = matrix[0].length;

    for (int i = 0; i < a; i++) {
      String line = "";
      for (int j = 0; j < b; j++) {
        line = line + matrix[i][j] + " ";
      }
      System.out.println(line);
    }
  }
  
  public void writeVectors(int rank) throws FileNotFoundException {
    File fold = new File("/home/gabriela/Documents/vectors" + rank);
    fold.delete();
    File fnew = new File("/home/gabriela/Documents/vectors" + rank);
    PrintWriter pW = null;
    try {     
      pW = new PrintWriter(fnew);
      //Printing DoF's maps to global index
      pW.println(this.mappingLocal.length);
      for (int i = 0; i < this.mappingLocal.length; i++) {
        pW.println(this.mappingLocal[i]);
      }
      
      //Printing DoF's location
      for (int i = 0; i < this.dofLocation.length; i++) {
        int c = this.dofLocation[i] ? 1 : 0;
        pW.println(c);
      }
      
      //Printing Rows' Pointer
      pW.println(ap.length);
      for (int i = 0; i < ap.length; i++) {
        pW.println(ap[i]);
      }
      
      //Printing Columns' Pointer
      pW.println(ai.length);
      for (int i = 0; i < ai.length; i++) {
        pW.println(ai[i]);
      }
      
      //Printing Matrix Values
      pW.println(ax.length);
      for (int i = 0; i < ax.length; i++) {
        pW.println(ax[i]);
      }
      
      //Printing diagonal number of nonzeros
      pW.println(this.dnnz.length);
      for (int i = 0; i < dnnz.length; i ++) {
        pW.println(dnnz[i]);
      }
      
      //Printing off-diagonal number of nonzeros
      pW.println(this.onnz.length);
      for(int i = 0; i < onnz.length; i++) {
        pW.println(onnz[i]);
      }
      
      //Printing Force Vector
      pW.println(this.f.length);
      for(int i = 0; i < this.f.length; i++) {
        pW.println(this.f[i]);
      }
      
      //Printing Global Xu
      pW.println(this.xuGlobal);
      
      //Printing Local Xu
      pW.println(this.xuLocal);
      
      //Printing Nonlocal Xu
      pW.println(this.xuNonLocal);
      
    } finally {
      pW.close();
    }
  }
  
}
