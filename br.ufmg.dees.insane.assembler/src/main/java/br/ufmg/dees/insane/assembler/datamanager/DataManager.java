package br.ufmg.dees.insane.assembler.datamanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.loads.LoadCombination;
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
import java.util.ListIterator;

public class DataManager implements RemoteDataManager, Serializable {
  
  private static final long serialVersionUID = 1L;
  public int size;
  public int rank;
  
  public Model model;
  
  public int sizeOfXuGlobal;
  
  public int sizeOfXpGlobal;
  
  public int sizeOfXp;
  
  public int sizeOfXu;
    
  public int sizeOfXuLocal;
  
  public int sizeOfXuNonLocal;
  
  public int sizeOfXpLocal;
  
  public int sizeOfXpNonLocal;
  
  private int numProcesses;
  
  public int[] dofMapping;
  
  public boolean[] dofLocation;
  
  public int[] rowPtr;
  
  public int[] colPtr;
  
  public int[] colPtrMapped;

  public int nnz;
  
  public int[] dnnz;
  
  public int[] onnz;
  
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
  
  private static Registry registry;
  
  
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
    for (FemLoading loading: this.loadingList) {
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
      HashMap<Integer, ArrayList<Element>> rankElementList, int sizeOfXu, int sizeOfXp) throws IOException {
    
    this.data = new ArrayList<byte[]>(this.numProcesses);
    ByteArrayOutputStream iS = new ByteArrayOutputStream();
    DataOutputStream dS = new DataOutputStream(iS);

    for (int j = 0; j < this.numProcesses; j++) {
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
      dS.writeInt(rankNodeList.get(j).size());
      for (Node node : rankNodeList.get(j)) {
        node.serialize(dS);
      }
   
      //Writing Element List

      dS.writeInt(rankElementList.get(j).size());
      for (Element element : rankElementList.get(j)) {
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
      
      //Writing Size of Xu
      dS.writeInt(sizeOfXu);
      
      //Writing Size of Xp
      dS.writeInt(sizeOfXp);
     
      this.data.add(iS.toByteArray());
      iS.reset();
    }
  }
  
  /**Performs the deserialization.
   * @param data array of bytes containing the serialized problem
   * @throws IOException Exception in IO
   */
  public Model readData(byte[] data) throws IOException {
    ByteArrayInputStream iS = new ByteArrayInputStream(data);
    DataInputStream dS = new DataInputStream(iS);
    
    //Global Analysis Model
    this.globalAnalysisModel = AnalysisModel.deserialize(dS);
    
    //Problem Driver
    this.setProblemDriver(ProblemDriver.deserialize(dS));
    
    //Material List
    int materialSize = dS.readInt();
    for (int i = 0; i < materialSize; i++) {
      this.materials.add(Material.deserialize(dS));
    }
    
    //Degeneration List
    int degenerationSize = dS.readInt();
    for (int i = 0; i < degenerationSize; i++) {
      PrescribedDegeneration.readDegeneration(dS, this.materials);
    }
    
    //Shape List
    int shapeSize = dS.readInt();
    for (int i = 0; i < shapeSize; i++) {
      this.shapes.add(Shape.deserialize(dS));
    }
    
    //Node List
    int nodeSize = dS.readInt();
    for (int i = 0; i < nodeSize; i++) {
      this.nodeList.add(Node.deserialize(dS));
    }
    
    //Element List
    int elementSize = dS.readInt();
    for (int i = 0; i < elementSize; i++) {
      this.elementList.add(Element.deserialize(dS, this.nodeList, this.shapes, this.degenerations,
          this.globalAnalysisModel, this.problemDriver));
    }
    
    //Reading LoadCombination
    int loadCombinationSize = dS.readInt();
    for (int i = 0; i < loadCombinationSize; i++) {
      this.loadCombinationList.add(LoadCombination.deserialize(dS));
    }
    
    //Reading Loadings
    int loadingSize = dS.readInt();
    for (int i = 0; i < loadingSize; i++) {
      this.loadingList.add(this.readLoading(dS));
    }
    
    //Reading Size of Xu
    this.sizeOfXuGlobal = dS.readInt();
    
    //Writing Size of Xp
    this.sizeOfXpGlobal = dS.readInt();
    
    return new FemModel();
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

  
//  protected int[] getElementEquations(Element e) {
//    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
//    ElementNode node;
//    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
//    int i = 0;
//    while (nodes.hasNext()) {
//      node = nodes.next();
//      int nDof = node.getDofLables().getSize();
//      for (int j = 0; j < nDof; j++) {
//        if (nDof == this.globalAnalysisModel.getNumberOfDof(1)) {
//          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
//        } else {
//          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
//        }
//      }
//      i += nDof;
//    }
//    return equations;
//  }

  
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
//  
//  public void writeVectors(int rank) throws FileNotFoundException {
//    File fold = new File("/home/gabriela/Documents/vectors" + rank);
//    fold.delete();
//    File fnew = new File("/home/gabriela/Documents/vectors" + rank);
//    PrintWriter pW = null;
//    try {     
//      pW = new PrintWriter(fnew);
//      //Printing DoF's maps to global index
//      pW.println(this.dofMapping.length);
//      for (int i = 0; i < this.dofMapping.length; i++) {
//        pW.println(this.dofMapping[i]);
//      }
//      
//      //Printing DoF's location
//      for (int i = 0; i < this.dofLocation.length; i++) {
//        int c = this.dofLocation[i] ? 1 : 0;
//        pW.println(c);
//      }
//      
//      //Printing Rows' Pointer
//      pW.println(ap.length);
//      for (int i = 0; i < ap.length; i++) {
//        pW.println(ap[i]);
//      }
//      
//      //Printing Columns' Pointer
//      pW.println(ai.length);
//      for (int i = 0; i < ai.length; i++) {
//        pW.println(ai[i]);
//      }
//      
//      //Printing Matrix Values
//      pW.println(ax.length);
//      for (int i = 0; i < ax.length; i++) {
//        pW.println(ax[i]);
//      }
//      
//      //Printing diagonal number of nonzeros
//      pW.println(this.dnnz.length);
//      for (int i = 0; i < dnnz.length; i ++) {
//        pW.println(dnnz[i]);
//      }
//      
//      //Printing off-diagonal number of nonzeros
//      pW.println(this.onnz.length);
//      for(int i = 0; i < onnz.length; i++) {
//        pW.println(onnz[i]);
//      }
//      
//      //Printing Force Vector
//      pW.println(this.f.length);
//      for(int i = 0; i < this.f.length; i++) {
//        pW.println(this.f[i]);
//      }
//      
//      //Printing Global Xu
//      pW.println(this.sizeOfXu);
//      
//      //Printing Local Xu
//      pW.println(this.sizeOfXuLocal);
//      
//      //Printing Nonlocal Xu
//      pW.println(this.sizeOfXuNonLocal);
//      
//    } finally {
//      pW.close();
//    }
//  }
  
  /**
   * @param dataManager
   */
  public void sendRemoteDataManager() {
    try {
      registry = LocateRegistry.createRegistry(5099);
      RemoteDataManager stub = (RemoteDataManager) UnicastRemoteObject.exportObject(this, 5099);
      registry.bind("dataManager", stub);
    } catch (Exception err) {
      System.out.println(err);
    }
  }
  
  /**
   * @return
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
          RemoteDataManager stub = (RemoteDataManager) registry.lookup(bindingName);
          ArrayList<byte[]> rcv = stub.sendRemoteByte();
          return rcv;
        }
      }
    } catch (RemoteException | NotBoundException e) {
      e.printStackTrace();
    }
    return null;
  }
  
}
