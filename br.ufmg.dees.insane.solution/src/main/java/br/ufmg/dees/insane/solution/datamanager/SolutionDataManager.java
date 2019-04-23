package br.ufmg.dees.insane.solution.datamanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.ParallelAssembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.solution.ParallelSolution;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeSet;

public class SolutionDataManager implements RemoteSolutionDataManager, Serializable {
  
  private static final long serialVersionUID = 1L;
  public int size; 
  public int rank;
  private int numProcesses;
  public ArrayList<ArrayList<Element>> rankElementList;
  public ArrayList<ArrayList<Node>> rankNodeList;
  private ArrayList<byte[]> data;

  private static Registry registry;
  
  public void setElementList(ArrayList<ArrayList<Element>> rankElementList) {
    this.rankElementList = rankElementList;
  }
  
  public ArrayList<ArrayList<Element>> getElementList() {
    return rankElementList;
  }
  
  public void setNodeList(ArrayList<ArrayList<Node>> rankNodeList) {
    this.rankNodeList = rankNodeList;
  }
  
  public ArrayList<ArrayList<Node>> getNodeList() {
    return rankNodeList;
  }
  
  public ArrayList<byte[]> getData() {
    return this.data;
  }
  
  public void setData(ArrayList<byte[]> data) {
    this.data = data;
  }

  public int getNumProcesses() {
    return numProcesses;
  }

  public void setNumProcesses(int numProcesses) {
    this.numProcesses = numProcesses;
  }

  @Override
  public ArrayList<byte[]> sendRemoteByte() throws RemoteException {
    return this.data;
  }
  
  @Override
  public void setRemoteByte(ArrayList<byte[]> data) throws RemoteException {
    this.data = data;
  }


  /**Performs the serialization.
   * @param solution instance of solution
   * @throws IOException Exception in IO
   */
  public void writeData(Solution solution) throws IOException {
    
    this.data = new ArrayList<byte[]>(this.numProcesses);
    ByteArrayOutputStream oS = new ByteArrayOutputStream();
    DataOutputStream dS = new DataOutputStream(oS);
    Model model = solution.getAssembler().getModel();
    

    for (int j = 0; j < this.numProcesses; j++) {
      //Writing Solution
      dS.writeUTF(solution.getClass().getSimpleName());
      
      //Writing Solver Type Index
      dS.writeInt(solution.getSolverType().getIndex());
      
      //Writing Model
      dS.writeUTF(model.getClass().getSimpleName());
      
      //Writing Global Analysis Model
      model.getGlobalAnalysisModel().serialize(dS);
      
      //Writing Problem Driver
      model.getProblemDriver().serialize(dS);
      
      //Writing Material List
      dS.writeInt(model.getMaterialsList().size());
      for (Material material : model.getMaterialsList()) {
        material.serialize(dS);
      }
      
      //Writing Degeneration List
      dS.writeInt(model.getDegenerationsList().size());
      for (Degeneration degeneration : model.getDegenerationsList()) {
        degeneration.serialize(dS);
      }
      
      //Writing Shape List
      dS.writeInt(model.getShapesList().size());
      for (Shape shape : model.getShapesList()) {
        shape.serialize(dS);
      }
      
      //Writing Node List
      dS.writeInt(this.rankNodeList.get(j).size());
      for (Node node : this.rankNodeList.get(j)) {
        node.serialize(dS);
      }
   
      //Writing Element List
      dS.writeInt(this.rankElementList.get(j).size());
      for (Element element : this.rankElementList.get(j)) {
        element.serialize(dS);
      }
      
      //Writing LoadCombination
      dS.writeInt(model.getLoadCombinationsList().size());
      for (LoadCombination loadCombination : model.getLoadCombinationsList()) {
        loadCombination.serialize(dS);
      }
      
      //Writing Loadings
      dS.writeInt(model.getNumberOfLoading());
      for (FemLoading loading : model.getLoadingList()) { 
        //TODO: criar função serialize em Femloading
        this.writeLoading(dS, loading, j);
      }
      
      ParallelAssembler assembler = (ParallelAssembler) solution.getAssembler();
      
      //Writing Size of Xu
      dS.writeInt(assembler.getSizeOfXuGlobal());
      
      //Writing Size of Xp
      dS.writeInt(assembler.getSizeOfXpGlobal());
     
      oS.flush();
      this.data.add(oS.toByteArray());
      oS.reset();
    }
    
    oS.close();
  }
  
  /**Performs the deserialization.
   * @param data array of bytes containing the serialized problem
   * @throws IOException Exception in IO
   */
  public ParallelSolution readData(byte[] data) throws IOException, Exception {
    ByteArrayInputStream iS = new ByteArrayInputStream(data);
    DataInputStream dS = new DataInputStream(iS);
    
    //Reading Solution
    String solutionLabel = dS.readUTF();
    ParallelSolution solution = (ParallelSolution) Solution.SolutionFactory.createInstance(solutionLabel);
    
    //Reading Solver Type
    int solverIndex = dS.readInt();
    SolverType solverType = SolverType.getSolverTypeFromNumber(solverIndex);
    solution.setSolverType(solverType);
    
    Model model = null;
    String modelString = dS.readUTF();
    if (modelString.equals(FemModel.class.getSimpleName())) {
      model = new FemModel();
    }
    
    //Creating Assembler
    ParallelAssembler assembler = (ParallelAssembler) Assembler.AssemblerFactory.createInstance(model, solverType, solutionLabel);
    assembler.setModel(model);
    
    solution.setAssemblerParallel(assembler);
    
    //Global Analysis Model
    AnalysisModel globalAnalysisModel = AnalysisModel.deserialize(dS);
    model.setGlobalAnalysisModel(globalAnalysisModel);
    
    //Problem Driver
    ProblemDriver problemDriver = ProblemDriver.deserialize(dS);
    model.setProblemDriver(problemDriver);
    
    //Material List
    int materialSize = dS.readInt();
    for (int i = 0; i < materialSize; i++) {
      Material material = Material.deserialize(dS);
      model.add(material);
    }
    
    //Degeneration List
    int degenerationSize = dS.readInt();
    for (int i = 0; i < degenerationSize; i++) {
      PrescribedDegeneration pD = PrescribedDegeneration.readDegeneration(dS, model.getMaterialsList());
      model.add(pD);
    }
    
    //Shape List
    int shapeSize = dS.readInt();
    for (int i = 0; i < shapeSize; i++) {
      model.add(Shape.deserialize(dS));
    }
    
    //Node List
    int nodeSize = dS.readInt();
    for (int i = 0; i < nodeSize; i++) {
      model.add(Node.deserialize(dS));
    }
    
    //Element List
    int elementSize = dS.readInt();
    for (int i = 0; i < elementSize; i++) {
      model.add(Element.deserialize(dS, model.getNodesList(), model.getShapesList(), model.getDegenerationsList(),
          model.getGlobalAnalysisModel(), model.getProblemDriver()));
    }
    
    //Reading LoadCombination
    int loadCombinationSize = dS.readInt();
    for (int i = 0; i < loadCombinationSize; i++) {
      model.add(LoadCombination.deserialize(dS));
    }
    
    //Reading Loadings
    int loadingSize = dS.readInt();
    for (int i = 0; i < loadingSize; i++) {
      model.add(this.readLoading(dS, model));
    }
    
    //Reading Size of Xu
    assembler.setSizeOfXuGlobal(dS.readInt());
    
    //Writing Size of Xp
    assembler.setSizeOfXpGlobal(dS.readInt());
    
    assembler.initParallel(this.rank);
    
    return solution;
  }
  
  
  
  /** Serializing Results from Parallel Solver.
   * @param assembler solution's parallel assembler
   * @return array of bytes with serialized results
   * @throws IOException exception in I/O
   */
  public byte[] writeResults(ParallelAssembler assembler) throws IOException {
    Model model = assembler.getModel();
    int nDof = model.getGlobalAnalysisModel().getNumberOfDof(1);
    int nLocalNodes = (assembler.getSizeOfXuLocal() + assembler.getSizeOfXpLocal());
    int buffSize = 2 * nLocalNodes * Double.SIZE * nDof + nLocalNodes * 20 + 20;  
    
    MyByteArrayOutputStream oS = new MyByteArrayOutputStream(buffSize);
    DataOutputStream dS = new DataOutputStream(oS);

    //Writing number of local nodes
    dS.writeInt(nLocalNodes);
    
    
    //Writing Nodes displacements and state variable
    for (Node node : model.getNodesList()) {
      if ((int) node.getNodeValuesObject(Node.RANK) == this.rank) {
        dS.writeUTF(node.getLabel());
        for (double displacement : node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue()) {
          dS.writeDouble(displacement);
        }
        
        for (double reactions : node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue()) {
          dS.writeDouble(reactions);
        }
      }
    }
    
    byte[] bytes = oS.getBuffer();
    dS.close();
    return bytes;
  }
  
  /**Method to Read Results from Parallel Solution.
   * @param data array byte from serialized solution
   * @param model model instance
   * @throws IOException Exception in I/O
   */
  public void readResults(byte[] data, Model model) throws IOException {
    ByteArrayInputStream iS = new ByteArrayInputStream(data);
    DataInputStream dS = new DataInputStream(iS);
    
    //Reading number of nodes
    int nodeSize = dS.readInt();
    
    for (int i = 0; i < nodeSize; i++) {
      String nodeLabel = dS.readUTF();
      Node node = model.getNode(nodeLabel);
      //Setting State Variable
      for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
        double value = dS.readDouble();
        node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, value);
      }
      
      for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
        double value = dS.readDouble();
        node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(j, value);
      }
    }
    dS.close();
  }


  private void writeLoading(DataOutputStream dS, FemLoading loading, int rank) throws IOException {
    //Writing Loading Label
    dS.writeUTF(loading.getLabel());
    
    //Writing Loading Nodal Loads
    dS.write(this.writeNodalLoading(dS, loading, rank));
    
    //Writing Element Line Loads
    dS.write(this.writeElementLineLoading(dS, loading, rank));

  }
  
  private byte[] writeNodalLoading(DataOutputStream dS, FemLoading loading, int rank) throws IOException {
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
    dS.flush();
    dS.close();
    return iS2.toByteArray();
  }
  
  @SuppressWarnings("unchecked")
  private byte[] writeElementLineLoading(DataOutputStream dS, FemLoading loading, int rank) throws IOException {
    HashMap<Element, ArrayList<ElementLoad>> elmLineLoads = loading.getElmLineLoads();
    ByteArrayOutputStream iS2 = new ByteArrayOutputStream();
    DataOutputStream dS2 = new DataOutputStream(iS2);
    int count = 0;
    
    for (HashMap.Entry<Element, ArrayList<ElementLoad>> entry: elmLineLoads.entrySet()) {
      Element element = entry.getKey();
      ArrayList<ElementLoad> elementLoadList = entry.getValue();
      TreeSet<Integer> rankList = (TreeSet<Integer>) element.getElementValues(Element.RANK);
      
      if (rankList.contains(rank)) {
        count++;
        //Element Name and Loads Quantity
        dS2.writeUTF(element.getLabel());
        dS2.writeInt(elementLoadList.size());
        
        for (ElementLoad elementLoad : elementLoadList) {
          //Quantity of Point Loads
          dS2.writeInt(elementLoad.getNumberOfLoads());
          for (PointLoad ptLoad : elementLoad.getPointLoadsList()) {
            //Writing Point Loads' Coordinates
            dS2.writeDouble(ptLoad.getCoord().getX());
            dS2.writeDouble(ptLoad.getCoord().getY());
            dS2.writeDouble(ptLoad.getCoord().getZ());
            
            //Writing Point Loads' Load
            DoublePointValues dpv = ptLoad.getLoads();
            dS2.writeInt(dpv.getSize());
            for (double value : dpv.getDoublePointValue()) {
              dS2.writeDouble(value);
            }
          }
        }
      }
    }
    dS.writeInt(count);
    dS.flush();
    dS.close();
    return iS2.toByteArray();
  }
  
  private FemLoading readLoading(DataInputStream dS, Model model) throws IOException {
    FemLoading loading = new FemLoading();
    
    //Reading Loading Label
    loading.setLabel(dS.readUTF());
    //Reading NodalLoad
    this.readNodalLoad(dS, model, loading);
    //Readin ElementLineLoad
    this.readElementLineLoad(dS, model, loading);
    
    return loading;
  }

  /**Read serialization of FemLoading's NodalLoads.
   * @param dS datainputstream
   * @param model instance of model
   * @param loading FemLoading to fill NodalLoads
   * @return FemLoading with NodalLoads
   * @throws IOException Exception in I/O
   */
  public FemLoading readNodalLoad(DataInputStream dS, Model model, FemLoading loading) throws IOException {
    int size = dS.readInt();
    
    //Iterate through 
    for (int i = 0; i < size; i++) {
      String nodeLabel = dS.readUTF();
      for (Node node : model.getNodesList()) {
        if (node.getLabel().equals(nodeLabel)) {
          int nDof = ((StringPointValues) node.getNodeValuesObject(Node.DOF_LABELS)).getSize();
          DoublePointValues dpv = new DoublePointValues();
          for (int j = 0 ; j < nDof; j++) {
            dpv.addPointValue(dS.readDouble());
          }
          loading.setNodalValues(node, dpv);
        }
      }
    }
    return loading;
  }
  
  
  /**Read serialization of FemLoading's ElementLineLoads .
   * @param dS datainputstream
   * @param model instance of model
   * @param loading FemLoading to fill ElementLineLoads
   * @return FemLoading with ElementLineLoads
   * @throws IOException Exception in I/O
   */
  public FemLoading readElementLineLoad(DataInputStream dS, Model model, FemLoading loading) throws IOException {
    int numElementLineLoads = dS.readInt();
    
    //Iterate through elements
    for (int i = 0; i < numElementLineLoads; i++) {
      String eLabel = dS.readUTF();
      Element elm = model.getElement(eLabel);
      ElementLoad elmLoad = new ElementLineLoad();
      int numLineLoadList = dS.readInt();
      int numPointLoads = dS.readInt();
      ArrayList<ElementLoad> elmLoadList = new ArrayList<ElementLoad>(numLineLoadList);
      
      //Iterate through number of point loads
      for (int j = 0; j < numPointLoads; j++) {
        PointLoad ptLoad = new PointLoad();
        //Setting Coordinates
        double x = dS.readDouble();
        double y = dS.readDouble();
        double z = dS.readDouble();
        ptLoad.setCoord(x, y, z);
        //Setting Loads
        int numLoads = dS.readInt();
        DoublePointValues dpv = new DoublePointValues();
        for (int k = 0; k < numLoads; k++) {
          dpv.addPointValue(dS.readDouble());
        }
        ptLoad.setLoad(dpv);
        elmLoad.add(ptLoad);
      }
      elmLoad.initShape();
      elmLoadList.add(elmLoad);
      loading.setElmLineLoad(elm, elmLoadList);
    }
   
    return loading;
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
  
  /*public void writeVectors(int rank) throws FileNotFoundException {
    File fold = new File("/home/gabriela/Documents/vectors" + rank);
    fold.delete();
    File fnew = new File("/home/gabriela/Documents/vectors" + rank);
    PrintWriter pW = null;
    try {     
      pW = new PrintWriter(fnew);
      //Printing DoF's maps to global index
      pW.println(this.dofMapping.length);
      for (int i = 0; i < this.dofMapping.length; i++) {
        pW.println(this.dofMapping[i]);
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
      pW.println(this.sizeOfXu);
      
      //Printing Local Xu
      pW.println(this.sizeOfXuLocal);
      
      //Printing Nonlocal Xu
      pW.println(this.sizeOfXuNonLocal);
      
    } finally {
      pW.close();
    }
  }*/
  
  /**Remote Method Interface for sending data to ParallelSolutionApplication.
   */
  public void sendRemoteDataManager() {
    try {
      registry = LocateRegistry.createRegistry(5099);
      RemoteSolutionDataManager stub = (RemoteSolutionDataManager) UnicastRemoteObject.exportObject(this, 5099);
      registry.bind("dataManager", stub);
    } catch (Exception err) {
      System.out.println(err);
    }
  }
  
  /**Remote Method Interface for getting data from INSANE app.
   * @return return an arraylist of bytes to be deserialized
   */
  public ArrayList<byte[]> getRemoteDataManager() {
    try {
      registry = LocateRegistry.getRegistry("localhost", 5099);
    } catch (RemoteException e) {
      e.printStackTrace();
    }
    try {
      for (String bindingName : registry.list()) {
        if (bindingName.equals("dataManager")) {
          RemoteSolutionDataManager stub = (RemoteSolutionDataManager) registry.lookup(bindingName);
          ArrayList<byte[]> rcv = stub.sendRemoteByte();
          return rcv;
        }
      }
    } catch (RemoteException | NotBoundException e) {
      e.printStackTrace();
    }
    return null;
  }
  
  
  /**Method to send remote results to INSANE.
   * @param arrData arraylist of arrays byte with serialized results
   */
  public void sendRemoteResults(ArrayList<byte[]> arrData) {
    try {
      registry = LocateRegistry.getRegistry("localhost", 5099);
    } catch (RemoteException e) {
      e.printStackTrace();
    }
    try {
      for (String bindingName : registry.list()) {
        if (bindingName.equals("dataManager")) {
          RemoteSolutionDataManager stub = (RemoteSolutionDataManager) registry.lookup(bindingName);
          stub.setRemoteByte(arrData);

        }
      }
    } catch (RemoteException | NotBoundException e) {
      e.printStackTrace();
    }
  }
  
  
  /**Own implementation of ByteArrayOutputStream with buffer size.
   * @author gabriela
   *
   */
  private class MyByteArrayOutputStream extends ByteArrayOutputStream {
    @SuppressWarnings("unused")
    public MyByteArrayOutputStream() { 
      super();
    }
    
    public MyByteArrayOutputStream(int size) {
      super(size);
    }
    
    
    public byte[] getBuffer() { 
      return buf;
    }
  }
  
}
