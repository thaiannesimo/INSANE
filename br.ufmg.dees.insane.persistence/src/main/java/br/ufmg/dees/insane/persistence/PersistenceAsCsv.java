
package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.persistence.datamodelpersistence.VtkWriter;
import br.ufmg.dees.insane.simulationmanager.MultiscaleSimulationManager;
import br.ufmg.dees.insane.simulationmanager.MultiscaleSimulationManagerOnlyMicroPF;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Observable;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import simulationManagerMessages.SolutionOutputMessage;

public class PersistenceAsCsv extends PersistenceAsXml {

  /**
   * The CSV file writer.
   */
  protected FileWriter csvFileWriter;
  protected File csvStepsInfoFile;
  /**
   * A csv file.
   */
  protected File csvFile;

  /**
   * The path pointing to the directory where the csv files will be saved to.
   */
  private String csvPath;
  private String csvBaseFileName;
  private ArrayList<String> nodalHead = new ArrayList<String>();
  private ArrayList<String> elementHead = new ArrayList<String>();

  private File csvNodesOutputFile;
  private File csvIntPointsOutputFile;
  final String NEW_LINE_SEPARATOR = "\n";
  final String COMMA_DELIMITER = ",";
  final String SPACE_DELIMITER = " ";

  private HashMap<String, VtkWriter> vtkWriters = new HashMap<String, VtkWriter>();

  @Override
  public void update(Observable o, Object arg) {
    if (o instanceof MultiscaleSimulationManager) {
      SolutionOutputMessage message = (SolutionOutputMessage) arg;
      PersistenceAsCsv p = this.clone();
      p.setPersistence(message);
      if (!this.vtkWriters.containsKey(message.getCurrentModel().getLabel())) {
        VtkWriter vtkWriter = p.getVtkWriter();
        vtkWriter.setIsMicroscaleModel(message.isMicroscaleModel());
        if (message.isMicroscaleModel()) {
          vtkWriter.setModelName(message.getCurrentModel().getLabel());
        }
        this.vtkWriters.put(message.getCurrentModel().getLabel(), vtkWriter);
        p.getVtkWriters().put(message.getCurrentModel().getLabel(), vtkWriter);
      }
      p.writeFiles(message);
    } else {
      writeFiles();
    }
  }

  public void setPersistence(SolutionOutputMessage message) {
    setCsvDirectories(message);
    this.model = message.getCurrentModel();
  }

  private void writeFiles() {
    if (!this.vtkWriters.containsKey(model.getLabel())) {
      this.initVtkWriter();
    }

    // Writing csv files
    this.fillFileFromModelOutputData();

    // Writting vtk files
    this.writeVtkFiles();

    this.setChanged();
    this.notifyObservers();
  }

  public void writeFiles(SolutionOutputMessage message) {
    // Writing csv files
    this.fillFileFromModelOutputData(message);

    // Writting vtk files
    this.writeVtkFiles();
  }

  /**
   * Write a vtk file.
   * 
   * @throws Exception
   */
  private void writeVtkFiles() {
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");
    String step = "";
    String loadFactor = "";
    if (this.getSolution() instanceof SteadyState) {
      step = "0";
      loadFactor = "1";
    } else if (this.getSolution() instanceof StaticEquilibriumPath) {
      step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
      loadFactor = String.valueOf(fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal()));
    }
    ArrayList<Node> nodesList = this.getModel().getNodesList();
    ArrayList<Element> elementsList = this.getModel().getElementsList();
    AnalysisModel am = this.getModel().getGlobalAnalysisModel();
    VtkWriter vtkWriter = this.vtkWriters.get(model.getLabel());
    vtkWriter.fillFemNodalResults(nodesList, elementsList, am, step);
    // vtkWriter.fillFemIntegrationPointsResults(elementsList, am, step);
  }

  @Override
  public void fillFileFromModelOutputData() {
    this.fillCsvNodesListFromOutputData();
    this.fillCsvIntegrationPointsListFromOutputData();
    this.fillCsvStepsInfo();
  }

  public void fillFileFromModelOutputData(SolutionOutputMessage message) {
    if (message.isMicroscaleModel()) {
      this.csvBaseFileName = message.getCurrentModel().getLabel();
    }
    this.fillCsvNodesListFromOutputData();
    this.fillCsvIntegrationPointsListFromOutputData();
    if (!message.isMicroscaleModel()) {
      this.fillCsvStepsInfo();
    }
  }

  public void fillCsvStepsInfo() {
    String path = this.csvPath + File.separator + this.csvBaseFileName + "-stepsinfo.csv";
    this.csvStepsInfoFile = new File(path);
    if (!this.csvStepsInfoFile.exists()) {
      // If it doesn't exist, create a new file
      createDirectoryFromFilePath(csvPath);

      try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(this.csvStepsInfoFile, true)))) {

        // Setting the header of the file
        fileWriter.append("step" + this.COMMA_DELIMITER);
        fileWriter.append("time" + this.COMMA_DELIMITER);
        fileWriter.append("iterations" + this.COMMA_DELIMITER);
        if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          fileWriter.append("pf-iterations" + this.COMMA_DELIMITER);
          fileWriter.append("dp-iterations" + this.COMMA_DELIMITER);
        }
        fileWriter.append("load-factor" + this.COMMA_DELIMITER);
        fileWriter.append("error" + this.NEW_LINE_SEPARATOR);

      } catch (Exception e) {
        System.out.println("Error in writing steps info");
      }

    } // End of existence check

    try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(this.csvStepsInfoFile, true)))) {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      int step = ((StaticEquilibriumPath) this.getSolution()).getCurrentStep();

      LocalDateTime now = LocalDateTime.now();
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
      String time = now.format(formatter);

      int iteration = 1;
      int pfIteration = 1;
      int dpIteration = 1;

      if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        if (this.getSimulationManager() instanceof MultiscaleSimulationManagerOnlyMicroPF) {
          iteration = ((StaticEquilibriumPath) this.getSolution()).getStep().getCurrentIteration();
        } else {
          iteration = ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) ((StaticEquilibriumPath) this.getSolution()).getStep()).getCurrentGlobalIteration();
          pfIteration = ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) ((StaticEquilibriumPath) this.getSolution()).getStep()).getTotalIterationsFi();
          dpIteration = ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) ((StaticEquilibriumPath) this.getSolution()).getStep()).getTotalIterationsDp();
        }
      } else {
        iteration = ((StaticEquilibriumPath) this.getSolution()).getStep().getCurrentIteration();
      }

      double loadFactor = ((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal();
      double error = ((StaticEquilibriumPath) this.getSolution()).getStep().getCurrentError();

      fileWriter.append(String.valueOf(step));
      fileWriter.append(this.COMMA_DELIMITER);

      fileWriter.append(String.valueOf(time));
      fileWriter.append(this.COMMA_DELIMITER);

      fileWriter.append(String.valueOf(iteration));
      fileWriter.append(this.COMMA_DELIMITER);

      if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        fileWriter.append(String.valueOf(pfIteration));
        fileWriter.append(this.COMMA_DELIMITER);

        fileWriter.append(String.valueOf(dpIteration));
        fileWriter.append(this.COMMA_DELIMITER);
      }

      fileWriter.append(String.valueOf(fmt.format(loadFactor)));
      fileWriter.append(this.COMMA_DELIMITER);

      fileWriter.append(String.valueOf(fmt.format(error)));
      fileWriter.append(this.NEW_LINE_SEPARATOR);

    } catch (Exception e) {
      System.out.println("Error in writing steps info");
    }
  }

  /**
   * Creates the directories necessary to save the csv files.
   */
  private void setCsvDirectories(SolutionOutputMessage message) {
    this.csvBaseFileName = this.fileName;
    this.csvNodesOutputFile = null;
    this.csvIntPointsOutputFile = null;
    this.csvPath = this.path + File.separator + "CSV_RESULTS" + File.separator + this.csvBaseFileName + File.separator;
  }

  private void clearCsvResultDirectories() {
    String path = this.path + File.separator + "CSV_RESULTS" + File.separator + this.csvBaseFileName;
    deleteDirectory(new File(path));
  }

  private void deleteDirectory(File directory) {
    if (!directory.exists()) {
      return;
    }

    if (directory.isDirectory()) {
      File[] files = directory.listFiles();
      if (files != null) {
        for (File file : files) {
          deleteDirectory(file);
        }
      }
    }

    directory.delete();
  }

  private void createDirectoryFromFilePath(String path) {
    File aux = new File(path);

    // If exists don't do anything
    if (aux.exists()) {
      return;
    }

    aux.getParentFile().mkdirs();
  }

  private void createXmlFile() throws IOException {
    String inputFile = this.path + File.separator + this.fileName + ".xml";
    String outputFile = this.csvPath + File.separator + this.fileName + ".xml";
    InputStream in = new FileInputStream(inputFile);
    OutputStream out = new FileOutputStream(outputFile);  // Transferindo bytes
                                                          // de entrada para
                                                          // saída
    byte[] buf = new byte[1024];
    int len;
    while ((len = in.read(buf)) > 0) {
      out.write(buf, 0, len);
    }
    in.close();
    out.close();
  }

  /**
   * Initializes the VtkWriter
   */
  public void initVtkWriter() {
    VtkWriter vtkWriter = new VtkWriter(this.csvPath, this.csvBaseFileName);
    vtkWriter.SetNodesList(this.getModel().getNodesList());
    vtkWriter.setFiniteElementsList(model.getElementsList());
    this.vtkWriters.put(this.model.getLabel(), vtkWriter);
    // this.vtkWriter.setIntegrationPointsList(model.getElementsList());
  }

  public VtkWriter getVtkWriter() {
    VtkWriter vtkWriter = new VtkWriter(this.csvPath, this.csvBaseFileName);
    vtkWriter.SetNodesList(this.getModel().getNodesList());
    vtkWriter.setFiniteElementsList(model.getElementsList());
    return vtkWriter;
  }

  @Override
  public void fillInsaneFromFile(String fileName) throws Exception {
    super.fillInsaneFromFile(fileName);
    this.setCsvDirectories(null);
    this.clearCsvResultDirectories();
    this.fillFileFromModelInputData();
  }

  public void fillInsaneFromCsvFile(String fileName) throws Exception {
    elementRoot = readXmlFile(fileName);
    fillModelFromFile(fileName);
    fillSolutionFromFile(fileName);
    fillProblemDriverFromFile(fileName);
    fillGlobalAnalysisModelFromFile(fileName);
    fillFemModelNodesListFromCsvFile(fileName);
    fillMaterialsListFromFile(fileName);
    fillDegenerationListFromFile(fileName);
    fillFemModelElementsListFromCsvFile(fileName);
    fillLoadingsFromFile(fileName);
    this.initVtkWriter();
    this.fillFileFromModelInputData();
    this.createXmlFile();
  }

  public void fillFemModelNodesListFromCsvFile(String fileName) throws Exception {
    String ns = elementRoot.getNamespace().getNamespaceURI();
    OMElement modelElement = elementRoot.getFirstChildWithName(new QName(ns, "Model"));
    OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "NodeList"));
    String nodesListFileName = nodeListElement.getAttributeValue(new QName(null, "filename")).trim();

    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + nodesListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.nodalHead.add(stkHead.nextToken());
    }

    // Filling the map
    HashMap<String, String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < nodalHead.size(); i++) {
        map.put(nodalHead.get(i), stkValues.nextToken());
      }

      Node node = new Node();
      // Set Label
      node.setLabel(map.get("Node"));

      // Set coords
      String text = map.get("Coord");
      IPoint3d coord = new IPoint3d();
      StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
      coord.setX(Double.parseDouble(stk.nextToken()));
      coord.setY(Double.parseDouble(stk.nextToken()));
      if (stk.hasMoreTokens()) {
        coord.setZ(Double.parseDouble(stk.nextToken()));
      }
      node.setPoint(coord);

      // Set dof-labels
      if (nodalHead.contains("DOFLabels")) {
        text = map.get("DOFLabels");
        StringPointValues spv = new StringPointValues();
        stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          String s = stk.nextToken();
          spv.addPointValue(s);
        }
        node.setNodeValues(Node.DOF_LABELS, spv);
      }

      // Set restraints
      if (nodalHead.contains("Restraints")) {
        text = map.get("Restraints");
        BooleanPointValues bpv = new BooleanPointValues();
        stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          if (stk.nextToken().toLowerCase().equals("true")) {
            bpv.addPointValue(true);
          } else {
            bpv.addPointValue(false);
          }
        }
        node.setNodeValues(Node.RESTRAINTS, bpv);
      }

      // Set prescribed displacements
      if (nodalHead.contains("Pre" + this.getModel().getProblemDriver().getStateVariableLabel())) {
        text = map.get("Pre" + this.getModel().getProblemDriver().getStateVariableLabel());
        DoublePointValues dpv = new DoublePointValues();
        stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          dpv.addPointValue(Double.parseDouble(stk.nextToken()));
        }
        node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
      }

      model.add(node);
    }

  }

  public void fillFemModelElementsListFromCsvFile(String fileName) throws Exception {
    String ns = elementRoot.getNamespace().getNamespaceURI();
    OMElement modelElement = elementRoot.getFirstChildWithName(new QName(ns, "Model"));
    OMElement nodeListElement = modelElement.getFirstChildWithName(new QName(ns, "ElementList"));
    String nodesListFileName = nodeListElement.getAttributeValue(new QName(null, "filename")).trim();

    Element elm;
    Shape shp;
    ConstitutiveModel cm;

    BufferedReader br = new BufferedReader(new FileReader(path + File.separator + nodesListFileName));
    String curLine;
    String head = br.readLine();
    StringTokenizer stkHead = new StringTokenizer(head, ",");
    while (stkHead.hasMoreTokens()) {
      this.elementHead.add(stkHead.nextToken());
    }

    // Filling the map
    HashMap<String, String> map;
    while ((curLine = br.readLine()) != null) {
      map = new HashMap<>();
      StringTokenizer stkValues = new StringTokenizer(curLine, ",");
      for (int i = 0; i < elementHead.size(); i++) {
        map.put(elementHead.get(i), stkValues.nextToken());
      }

      // Creating element
      String att = map.get("Class");
      int endIndex = att.length();
      int beginIndex = att.lastIndexOf(".");
      String shapeId = att.substring(beginIndex + 1, endIndex);
      String elmId = att.substring(0, beginIndex);
      if (model.getShape(shapeId) == null) {
        shp = Shape.createInstance(shapeId);
        model.add(shp);
      }
      elm = Element.createInstance(elmId);
      elm.setShape(model.getShape(shapeId));
      elm.setMyProblemDriver(model.getProblemDriver());

      // Set Label
      elm.setLabel(map.get("Element"));

      // Set incidence
      if (elementHead.contains("Incidence")) {
        String incidence = map.get("Incidence");
        String text = incidence.trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        while (stk.hasMoreTokens()) {
          elm.addNode(model.getNode(stk.nextToken()));
        }
      }

      // Set integration order
      if (elementHead.contains("IntegrationOrder")) {
        String integrationOrder = map.get("IntegrationOrder");
        String text = integrationOrder.trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        int[] io = new int[stk.countTokens()];
        int i = 0;
        while (stk.hasMoreTokens()) {
          io[i] = Integer.parseInt(stk.nextToken());
          i++;
        }
        ((ParametricElement) elm).setIntegrationOrder(io);
      }

      // Set constitutive model
      if (elementHead.contains("ConstitutiveModel")) {
        String constModel = map.get("ConstitutiveModel");
        String text = constModel.trim();
        String anlModel = model.getGlobalAnalysisModel().getLabel();
        cm = ConstitutiveModel.createInstance(text, anlModel);
        if (cm instanceof UnifiedConstitutiveModel) {
          if (((UnifiedConstitutiveModel) cm).getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
            ((ElastoPlasticConstitutiveModelFilter) ((UnifiedConstitutiveModel) cm).getFilter()).setReturnMappingAlgorithm(returnMappingAlgorithm);
          }
        }
        if (cm != null) {
          model.add(cm);
        } else {
          throw new Exception("Invalid ConstitutiveModel");
        }
        cm = model.getConstitutiveModel(text);
        elm.setConstitutiveModel(cm);
      }

      // Set degeneration
      if (elementHead.contains("ElmDegenerations")) {
        String degeneration = map.get("ElmDegenerations");
        String text = degeneration.trim();
        elm.addDegeneration(model.getDegeneration(text));
      }

      // Set analysis model
      if (elementHead.contains("AnalysisModel")) {
        String analysisModel = map.get("AnalysisModel");
        String text = analysisModel.trim();
        if (model.getAnalysisModel(text) == null) {
          model.add(AnalysisModel.createInstance(text));
        }
        elm.setAnalysisModel(model.getAnalysisModel(text));
      }

      // Add element to model
      model.add(elm);
    }
  }

  /**
   * Fill the csv files representing the model input data.
   */
  public void fillFileFromModelInputData() {

    System.out.println("----------------------------------------------------");
    System.out.println("Fill the csv files of the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    // Fill the nodes list
    this.fillNodalHead();
    this.fillCsvFemModelNodesListFromInputData();

    // Fill the finite elements list
    this.fillElementHead();
    this.fillCsvFemModelFiniteElementsListFromInputData();

    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

  }

  private void fillNodalHead() {
    this.nodalHead.add("NodeLabel");
    this.nodalHead.add("Coords");
    this.nodalHead.add("DOFLabels");
    this.nodalHead.add("Restraints");
  }

  private void fillElementHead() {
    this.elementHead.add("Label");
    this.elementHead.add("Class");
    this.elementHead.add("Incidence");
    this.elementHead.add("AnalysisModel");
    this.elementHead.add("IntegrationOrder");
    this.elementHead.add("ConstitutiveModel");
    this.elementHead.add("ElmDegenerations");
  }

  /**
   * Fill a csv file containing the nodes of the model.
   */
  public void fillCsvFemModelNodesListFromInputData() {

    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.000000E00");

    try {

      // Creates the nodes list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-nodeslist.csv");
      createDirectoryFromFilePath(file.getAbsolutePath());

      // Setting the header of the file
      String header = "";
      for (int i = 0; i < nodalHead.size(); i++) {
        header += nodalHead.get(i) + this.COMMA_DELIMITER;
      }
      header = header.substring(0, header.length() - 1);
      header += this.NEW_LINE_SEPARATOR;

      // Setting the file writer
      FileWriter fileWriter = new FileWriter(file, false);

      // Append the header
      fileWriter.append(header);

      // Loop over the nodes
      ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
      while (nodesList.hasNext()) {
        // This node
        Node node = nodesList.next();
        String text = "";

        // The node label
        text += node.getLabel() + this.COMMA_DELIMITER;

        // Reading the coordinates
        String coords = fmt.format(node.getPoint().getX()) + this.SPACE_DELIMITER;
        coords += fmt.format(node.getPoint().getY()) + this.SPACE_DELIMITER;
        coords += fmt.format(node.getPoint().getZ());
        text += coords + this.COMMA_DELIMITER;

        for (int j = 2; j < nodalHead.size(); j++) {
          if (nodalHead.get(j).equals("DOFLabels")) {
            // Fill DOFLabels
            StringPointValues spv = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
            ArrayList<String> spvs = spv.getPointValue();
            String labels = "";
            for (int i = 0; i < spvs.size(); i++) {
              labels += spvs.get(i) + this.SPACE_DELIMITER;
            }
            labels = labels.substring(0, labels.length() - 1);
            text += labels + this.COMMA_DELIMITER;
          } else if (nodalHead.get(j).equals("Restraints")) {
            // Fill Restraints
            BooleanPointValues bpv = (BooleanPointValues) node.getNodeValues(Node.RESTRAINTS);
            ArrayList<Boolean> bpvs = bpv.getBooleanPointValue();
            String rest = "";
            for (int i = 0; i < bpvs.size(); i++) {
              rest += bpvs.get(i) + this.SPACE_DELIMITER;
            }
            rest = rest.substring(0, rest.length() - 1);
            text += rest + this.COMMA_DELIMITER;
          } else if (nodalHead.get(j).equals("Pre" + this.model.getProblemDriver().getStateVariableLabel())) {
            // Fill PreStateVariable
            DoublePointValues dpv = (DoublePointValues) node.getNodeValues(Node.PRE_STATE_VARIABLE);
            ArrayList<Double> dpvs = dpv.getPointValue();
            String preSt = "";
            for (int i = 0; i < dpvs.size(); i++) {
              preSt += dpvs.get(i) + this.SPACE_DELIMITER;
            }
            preSt = preSt.substring(0, preSt.length() - 1);
            text += preSt + this.COMMA_DELIMITER;
          } else {
            new UnsupportedOperationException("Error in filling nodes list from input data");
          }
        }

        // Writing the node data in csv file
        text = text.substring(0, text.length() - 1);
        fileWriter.append(text);
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } // End of loop over the nodes

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * Fill a csv file containing the list of integration domains.
   */
  public void fillCsvFemModelFiniteElementsListFromInputData() {

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      // Creates the elements list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-finiteelements.csv");
      createDirectoryFromFilePath(file.getAbsolutePath());

      // Setting the header of the file
      String header = "";
      for (int i = 0; i < elementHead.size(); i++) {
        header += elementHead.get(i) + this.COMMA_DELIMITER;
      }
      header = header.substring(0, header.length() - 1);
      header += this.NEW_LINE_SEPARATOR;

      // Setting the file writer
      FileWriter fileWriter = new FileWriter(file, false);

      // Append the header
      fileWriter.append(header);

      // Loop over the elements
      ListIterator<Element> elementList = this.getModel().getElementsList().listIterator();
      while (elementList.hasNext()) {
        // This element
        Element element = elementList.next();
        String text = "";

        // Element label
        text += element.getLabel() + this.COMMA_DELIMITER;

        // Element class
        String elmClass = element.getClass().getSuperclass().getSimpleName();
        elmClass += ".";
        elmClass += element.getClass().getSimpleName();
        elmClass += ".";
        elmClass += element.getShape().getClass().getSimpleName();
        text += elmClass + this.COMMA_DELIMITER;

        for (int j = 2; j < elementHead.size(); j++) {
          if (elementHead.get(j).equals("Incidence")) {
            // Fill incidence
            String incidence = "";
            for (Node node : element.getIncidence()) {
              incidence += node.getLabel() + " ";
            }
            incidence = incidence.substring(0, incidence.length() - 1);
            text += incidence + this.COMMA_DELIMITER;
          } else if (elementHead.get(j).equals("AnalysisModel")) {
            // Fill analysis model
            text += element.getAnalysisModel().getLabel() + this.COMMA_DELIMITER;
          } else if (elementHead.get(j).equals("IntegrationOrder")) {
            // Fill integration order
            String intOrder = "";
            if (element instanceof ParametricElement) {
              int[] io = ((ParametricElement) element).getIntegrationOrder();
              if (io[0] != 0) {
                for (int i = 0; i < io.length; i++) {
                  intOrder += io[i];
                  if (i != io.length - 1) {
                    intOrder += " ";
                  }
                }
                text += intOrder;
              }
            }
            text += this.COMMA_DELIMITER;
          } else if (elementHead.get(j).equals("ConstitutiveModel")) {
            // Fill constitutive model
            text += element.getConstitutiveModel().getLabel() + this.COMMA_DELIMITER;
          } else if (elementHead.get(j).equals("ElmDegenerations")) {
            // Fill degeneration
            text += element.getDegenerations().get(0).getOriginalLabel() + this.COMMA_DELIMITER;
          } else {
            new UnsupportedOperationException("Error in filling element list from input data");
          }
        }

        // Writing the element data in csv file
        text = text.substring(0, text.length() - 1);
        fileWriter.append(text);
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } // End of loop over the elements

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * Fill the csv file with the nodes output data.
   */
  public void fillCsvNodesListFromOutputData() {
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    String pathAux = this.csvPath + File.separator + this.csvBaseFileName + "-nodesresults.csv";
    this.csvNodesOutputFile = new File(pathAux);

    // If it doesn't exist, ceate a new file
    if (!this.csvNodesOutputFile.exists()) {
      createDirectoryFromFilePath(pathAux);

      try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(this.csvNodesOutputFile, true)))) {

        // Setting the header of the file
        StringBuilder header = new StringBuilder();
        header.append("step" + this.COMMA_DELIMITER);
        header.append("load-factor" + this.COMMA_DELIMITER);
        header.append("node" + this.COMMA_DELIMITER);
        header.append("x" + this.COMMA_DELIMITER);
        header.append("y" + this.COMMA_DELIMITER);
        header.append("z" + this.COMMA_DELIMITER);

        StringPointValues spv = this.getModel().getGlobalAnalysisModel().getDofLabels();
        ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
        while (dofsLabelsList.hasNext()) {
          header.append(dofsLabelsList.next() + this.COMMA_DELIMITER);
        }

        // Phase Field
        if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModel) model.getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          header.append(additionalDofLabel + this.COMMA_DELIMITER);
        }

        header.deleteCharAt(header.length() - 1);
        header.append(this.NEW_LINE_SEPARATOR);

        // Append the header
        fileWriter.append(header);

      } catch (Exception e) {
        System.out.println("Error in writing csv outputfile");
      }

    } // End of existence check

    try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(this.csvNodesOutputFile, true)))) {

      // Auxiliary variables
      Node node;
      String step = "0";
      String loadFactor = "1";

      // Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal());
      }

      // Loop over the nodes
      ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
      while (nodesList.hasNext()) {
        // This node
        node = nodesList.next();

        // Appending the step
        fileWriter.append(step);
        fileWriter.append(this.COMMA_DELIMITER);

        // Appending the load factor
        fileWriter.append(loadFactor);
        fileWriter.append(this.COMMA_DELIMITER);

        // The node name
        fileWriter.append(node.getLabel());
        fileWriter.append(this.COMMA_DELIMITER);

        // Reading the coordinates
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getX())));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getY())));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getZ())));
        fileWriter.append(this.COMMA_DELIMITER);

        // Reading the state variables
        ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        for (int i = 0; i < stateVariables.size() - 1; i++) {
          fileWriter.append(String.valueOf(fmt.format(stateVariables.get(i))));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        fileWriter.append(String.valueOf(fmt.format(stateVariables.get(stateVariables.size() - 1))));

        // Phase Field
        if ((this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel)) {
          fileWriter.append(this.COMMA_DELIMITER);
          double addStateVariables = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
          fileWriter.append(String.valueOf(fmt.format(addStateVariables)));
        }
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } // End loop over the nodes

    } catch (Exception e) {
      System.out.println("Error in writing csv outputfile");
    }

  }

  /**
   * Fil csv file.
   */
  public void fillCsvIntegrationPointsListFromOutputData() {

    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    String path = this.csvPath + File.separator + this.csvBaseFileName + "-integrationpointsresults.csv";
    this.csvIntPointsOutputFile = new File(path);

    if (!this.csvIntPointsOutputFile.exists()) {
      // If it doesn't exist, create a new file and set its header
      createDirectoryFromFilePath(csvPath);

      try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(this.csvIntPointsOutputFile, true)))) {

        // Setting the header
        fileWriter.append("step" + this.COMMA_DELIMITER);
        fileWriter.append("load-factor" + this.COMMA_DELIMITER);
        fileWriter.append("element" + this.COMMA_DELIMITER);
        fileWriter.append("ip-label" + this.COMMA_DELIMITER);
        fileWriter.append("x" + this.COMMA_DELIMITER);
        fileWriter.append("y" + this.COMMA_DELIMITER);
        fileWriter.append("z" + this.COMMA_DELIMITER);

        String[] spv;
        spv = this.getModel().getGlobalAnalysisModel().getInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          fileWriter.append(spv[i] + this.COMMA_DELIMITER);
        }

        // Phase Field
        if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModel) model.getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          fileWriter.append(additionalDofLabel + this.COMMA_DELIMITER);      
        }

        spv = this.getModel().getGlobalAnalysisModel().getDualInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          fileWriter.append(spv[i] + this.COMMA_DELIMITER);
        }

        fileWriter.append("Constitutive variables labels" + this.COMMA_DELIMITER);
        fileWriter.append("Constitutive variables values" + this.NEW_LINE_SEPARATOR);

      } catch (Exception e) {
        System.out.println("Error in writing integration points list");
      }
    } // End of existence check

    try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(this.csvIntPointsOutputFile, true)))) {

      // Auxiliary variables
      String step = "0";
      String constVarLabels = "";
      String constVarValues = "";
      String loadFactor = "";

      // Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal());
      }

      // Loop over the elements
      ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        // This integration domain
        Element element = elements.next();

        ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
        while (degenerations.hasNext()) {
          Degeneration dg = degenerations.next();

          // Appending the step
          fileWriter.append(step);
          fileWriter.append(COMMA_DELIMITER);

          // Appending the load factor
          fileWriter.append(loadFactor);
          fileWriter.append(this.COMMA_DELIMITER);

          // Appending the element label
          fileWriter.append(element.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);

          // Appending the element label
          fileWriter.append(dg.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);

          // Appending the coordinates
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getX())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getY())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getZ())));
          fileWriter.append(this.COMMA_DELIMITER);

          // Appending the internal and dual-internal variables

          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {
            IVector defVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);

            // Appending the components
            for (int i = 0; i < defVector.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(defVector.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

            IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
            // Appending the components
            for (int i = 0; i < stressVector.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(stressVector.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

          } else {
            // Appending the internal variables
            IVector intVar = element.getPointInternalVariables(dg);
            for (int i = 0; i < intVar.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

            // Phase Field
            if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
              try {
                double addIntVariable = (double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
                fileWriter.append(String.valueOf(fmt.format(addIntVariable)));
                fileWriter.append(this.COMMA_DELIMITER);
              } catch(Exception e) {
                fileWriter.append(String.valueOf(fmt.format(0)));
                fileWriter.append(this.COMMA_DELIMITER);
              }
            }

            // Appending the dual internal variables
            IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
            for (int i = 0; i < dualIntVar.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

          }

          // Appending the constitutive variables
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            // The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            // Setting the field "Constitutive variables labels"
            constVarLabels = "";
            for (int i = 0; i < cvLabels.length; i++) {
              constVarLabels += cvLabels[i] + " ";
            }
            constVarLabels = constVarLabels.trim();

            // Appending the labels
            fileWriter.append(constVarLabels);
            fileWriter.append(this.COMMA_DELIMITER);

            // The constitutive variables
            constVarValues = "";
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              constVarValues += fmt.format(value) + " ";
            }
            fileWriter.append(constVarValues);
            fileWriter.append(this.NEW_LINE_SEPARATOR);

          } else if (dg.getRepresentation().getCm() instanceof PhaseFieldStaggeredConstitutiveModel) {
            // The constitutive variables labels
            String[] cvLabels = new String[] {};
            if (dg.getRepresentation().getCm() instanceof PhaseFieldMacroscaleConstitutiveModel) {
              // cvLabels = new String[] {
              // PhaseFieldStaggeredConstitutiveModel.Y,
              // PhaseFieldStaggeredConstitutiveModel.Y_MAX,
              // PhaseFieldStaggeredConstitutiveModel.DW_DPHI,
              // PhaseFieldMacroscaleConstitutiveModel.GAMA_NORM,
              // PhaseFieldMacroscaleConstitutiveModel.PHI_HOM,
              // PhaseFieldMacroscaleConstitutiveModel.Q_NORM,
              // PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI_NORM,
              // PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI,
              // PhaseFieldMacroscaleConstitutiveModel.STRESSXX_HOM,
              // PhaseFieldMacroscaleConstitutiveModel.STRAINXX_HOM,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCT_11,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCT_22,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCT_33,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCT_12,
              // PhaseFieldMacroscaleConstitutiveModel.TAYLOR_11,
              // PhaseFieldMacroscaleConstitutiveModel.TAYLOR_22,
              // PhaseFieldMacroscaleConstitutiveModel.TAYLOR_33,
              // PhaseFieldMacroscaleConstitutiveModel.TAYLOR_12,
              // PhaseFieldMacroscaleConstitutiveModel.CONSTPF_11,
              // PhaseFieldMacroscaleConstitutiveModel.CONSTPF_22,
              // PhaseFieldMacroscaleConstitutiveModel.CONSTPF_33,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCTPF_11,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCTPF_22,
              // PhaseFieldMacroscaleConstitutiveModel.FLUCTPF_33};
              cvLabels = new String[] { PhaseFieldStaggeredConstitutiveModel.PHI, PhaseFieldStaggeredConstitutiveModel.DW_DPHI, PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI, PhaseFieldMacroscaleConstitutiveModel.PHI_HOMOG };

            } else {
              cvLabels = new String[] { PhaseFieldStaggeredConstitutiveModel.Y, 
                  PhaseFieldStaggeredConstitutiveModel.Y_MAX, 
                  PhaseFieldStaggeredConstitutiveModel.DW_DPHI,
                  PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI,
                  PhaseFieldStaggeredConstitutiveModel.SHAO,
                  PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO };
            }
            // Setting the field "Constitutive variables labels"
            constVarLabels = "";
            for (int i = 0; i < cvLabels.length; i++) {
              constVarLabels += cvLabels[i] + ",";
            }
            constVarLabels = constVarLabels.trim();
            constVarLabels = constVarLabels.substring(0, constVarLabels.length() - 1);

            // Appending the labels
            fileWriter.append(constVarLabels);
            fileWriter.append(this.COMMA_DELIMITER);

            // The constitutive variables
            constVarValues = "";
            for (int i = 0; i < cvLabels.length; i++) {
              Object value = dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              constVarValues += value.toString() + ",";
            }
            constVarValues = constVarValues.trim();
            constVarValues = constVarValues.substring(0, constVarValues.length() - 1);

            fileWriter.append(constVarValues);
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          } else {
            fileWriter.append("none");
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append("none");
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          }
        }
      }

    } catch (Exception e) {
      System.out.println("Error in writing integration points list");
    }

  }

  private int getStep() {
    if (this.getSolution() instanceof StaticEquilibriumPath) {
      return ((StaticEquilibriumPath) this.getSolution()).getStep().getLabel();
    }
    return 0;
  }

  /**
   * Return the csv file path.
   * 
   * @return the csvPath
   */
  public String getCsvPath() {
    return csvPath;
  }

  /**
   * Csvfile path.
   * 
   * @param csvPath the csvPath to set
   */
  public void setCsvPath(String csvPath) {
    this.csvPath = csvPath;
  }

  /**
   * Csv file.
   * 
   * @return the csvBaseFileName
   */
  public String getCsvBaseFileName() {
    return csvBaseFileName;
  }

  /**
   * Csv file..
   * 
   * @param csvBaseFileName the csvBaseFileName to set
   */
  public void setCsvBaseFileName(String csvBaseFileName) {
    this.csvBaseFileName = csvBaseFileName;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public HashMap<String, VtkWriter> getVtkWriters() {
    return vtkWriters;
  }

  public void setVtkWriters(HashMap<String, VtkWriter> vtkWriters) {
    this.vtkWriters = vtkWriters;
  }

  public PersistenceAsCsv clone() {
    PersistenceAsCsv p = new PersistenceAsCsv();
    p.setModel(this.getModel());
    p.setSolution(this.getSolution());
    p.setPath(this.getPath());
    p.setCsvPath(this.getCsvPath());
    p.setCsvBaseFileName(this.getCsvBaseFileName());
    p.setFileName(this.getFileName());
    p.setVtkWriters(this.getVtkWriters());
    p.setSimulationManager(this.getSimulationManager());
    return p;
  }

}
