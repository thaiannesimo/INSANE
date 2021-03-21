
package br.ufmg.dees.insane.persistence;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStrainPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.persistence.datamodelpersistence.VtkWriter;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class PersistenceAsCsv extends PersistenceAsXml {
  
  /**
   * The CSV file writer.
   */
  protected FileWriter csvFileWriter;

  /**
   * A csv file.
   */
  protected File csvFile;
  
  /**
   * The path pointing to the directory where the csv files will be saved to.
   */
  private String csvPath;
  private String csvBaseFileName;

  private File csvNodesOutputFile;
  private File csvIntPointsOutputFile;
  private File csvElementsOutputFile;
  final String NEW_LINE_SEPARATOR = "\n";
  final String COMMA_DELIMITER = ",";
  
  private VtkWriter vtkWriter;

  @Override
  public void update(Observable o, Object arg) {
    this.init();

    //Writing csv files
    this.writeCsvFiles();
    
    //Writting vtk files
    this.writeVtkFiles();
    
    this.setChanged();
    this.notifyObservers();
  }
  
  /**
  * Write a vtk file.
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
    this.vtkWriter.fillFemNodalResults(this.getModel().getNodesList(), this.getModel().getGlobalAnalysisModel(), step);
  }
  
   /**
   * Write a csv file.
   */
  private void writeCsvFiles() {
    this.fillCsvNodesListFromInputData();
    this.fillCsvFiniteElementsListFromInputData();
    this.fillCsvNodesListFromOutputData();
    this.fillCsvIntegrationPointsListFromOutputData();
  }
  
  /**
   * Creates the directories necessary to save the csv files.
   */
  private void createCsvDirectories() {
    File csvDirectory = new File(this.path + File.separator + "CSV_RESULTS");
    csvDirectory.mkdir();
    this.csvBaseFileName = this.fileName;
    this.csvPath = csvDirectory.getAbsolutePath() + File.separator + this.csvBaseFileName;
    File csvFilesDirectory = new File(this.csvPath);
    csvFilesDirectory.mkdir();
  }
  
  /**
   * Initializes the VtkWriter
   */
  private void initVtkWriter() {
    this.vtkWriter = new VtkWriter(this.csvPath, this.csvBaseFileName);
    this.vtkWriter.SetNodesList(this.getModel().getNodesList());
    this.vtkWriter.setFiniteElementsList(model.getElementsList());
  }
  
  @Override
  public void fillInsaneFromFile(String fileName) throws Exception {
    super.fillInsaneFromFile(fileName);
    this.createCsvDirectories();
    this.initVtkWriter();
  }

  /**
   * Fill the csv file with the nodes output data.
   */
  public void fillCsvNodesListFromOutputDataOLD() {

    FileWriter fileWriter;

    if (this.csvNodesOutputFile == null) {
      // If it doesn't exist, ceate a new file
      this.csvNodesOutputFile = new File(this.path + File.separator + this.fileName + "-nodesresults.csv");

      try {

        // Initialization of the file writer
        fileWriter = new FileWriter(this.csvNodesOutputFile);

        // Setting the header of the file
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "node" + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        StringPointValues spv = this.getModel().getGlobalAnalysisModel().getDofLabels();
        ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
        while (dofsLabelsList.hasNext()) {
          header += dofsLabelsList.next() + this.COMMA_DELIMITER;
        }
        header = header.substring(0, header.length() - 1);
        header += this.NEW_LINE_SEPARATOR;

        // Append the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }

    } // End of existence check

    try {

      // Setting the file writer
      fileWriter = new FileWriter(this.csvNodesOutputFile, true);

      // Auxiliary variables
      Node node;
      String step = "0";

      // Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
      }

      // Loop over the nodes
      ListIterator<Node> nodesList = this.getModel().getNodesList().listIterator();
      while (nodesList.hasNext()) {
        // This node
        node = nodesList.next();

        // Appending the step
        fileWriter.append(step);
        fileWriter.append(this.COMMA_DELIMITER);

        // The node name
        fileWriter.append(node.getLabel());
        fileWriter.append(this.COMMA_DELIMITER);

        // Reading the coordinates
        fileWriter.append(String.valueOf(node.getPoint().getX()));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(node.getPoint().getY()));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(node.getPoint().getZ()));
        fileWriter.append(this.COMMA_DELIMITER);

        // Reading the state variables
        ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        for (int i = 0; i < stateVariables.size() - 1; i++) {
          fileWriter.append(String.valueOf(stateVariables.get(i)));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        // Appending the last value
        fileWriter.append(String.valueOf(stateVariables.get(stateVariables.size() - 1)));
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } // End loop over the nodes

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }


  /**
   * Fill the csv files representing the model input data.
   */
  public void fillCsvFilesFromInputData() {

    System.out.println("----------------------------------------------------");
    System.out.println("Fill the csv files of the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    // Fill the nodes list
    this.fillCsvNodesListFromInputData();

    // Fill the integration domains list
    this.fillCsvFiniteElementsListFromInputData();

    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

  }

  /**
   * Fill a csv file containing the nodes of the model.
   */
  public void fillCsvNodesListFromInputData() {

    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    try {

      // Creates the nodes list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-nodeslist.csv");

      // Setting the header of the file
      String header = "";
      header += "node" + this.COMMA_DELIMITER;
      header += "x" + this.COMMA_DELIMITER;
      header += "y" + this.COMMA_DELIMITER;
      header += "z" + this.COMMA_DELIMITER;

      StringPointValues spv = this.getModel().getGlobalAnalysisModel().getDofLabels();
      ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
      while (dofsLabelsList.hasNext()) {
        header += dofsLabelsList.next() + this.COMMA_DELIMITER;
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

        // Reading the restraints
        BooleanPointValues bpv = (BooleanPointValues) node.getNodeValues(Node.RESTRAINTS);
        ArrayList<Boolean> bpvs = bpv.getBooleanPointValue();
        for (int i = 0; i < bpvs.size() - 1; i++) {
          fileWriter.append(String.valueOf(bpvs.get(i)));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        fileWriter.append(String.valueOf(bpvs.get(bpvs.size() - 1)));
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
public void fillCsvFiniteElementsListFromInputData() {
    
    try {

        DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.00000000000000E00");

        //Creates the file
        File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-finiteelements.csv");

        //Setting the file writer 
        FileWriter fileWriter = new FileWriter(file, false);

        //Setting the header of the file
        String header = "";
        header += "element" + this.COMMA_DELIMITER;
        header += "number_of_nodes" + this.COMMA_DELIMITER;
        header += "incidence" + this.NEW_LINE_SEPARATOR;
        
        //Append the header
        fileWriter.append(header);
        
        //Loop over the elements
        for (Element element : this.model.getElementsList()) {
          fileWriter.append(element.getLabel());
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append(String.valueOf(element.getIncidence().size()));
            fileWriter.append(this.COMMA_DELIMITER);
            String incidence = "";
            for (Node node : element.getIncidence()) {
              incidence += node.getLabel() + " ";
            }
            fileWriter.append(incidence);
            fileWriter.append(this.NEW_LINE_SEPARATOR);
        }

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

    FileWriter fileWriter;

    if (this.csvNodesOutputFile == null) {
      // If it doesn't exist, ceate a new file
      String pathAux = this.csvPath + File.separator + this.csvBaseFileName + "-nodesresults.csv";
      this.csvNodesOutputFile = new File(pathAux);

      try {

        // Initialization of the file writer
        fileWriter = new FileWriter(this.csvNodesOutputFile);

        // Setting the header of the file
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        header += "node" + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        StringPointValues spv = this.getModel().getGlobalAnalysisModel().getDofLabels();
        ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
        while (dofsLabelsList.hasNext()) {
          header += dofsLabelsList.next() + this.COMMA_DELIMITER;
        }
        
        //Phase Field
        if (this.model.getGlobalAnalysisModel() instanceof PlaneStressPhaseFieldStaggeredSolver || 
            this.model.getGlobalAnalysisModel() instanceof PlaneStrainPhaseFieldStaggeredSolver) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModel) model.getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          header += additionalDofLabel + this.COMMA_DELIMITER;
        }
        
        header = header.substring(0, header.length() - 1);
        header += this.NEW_LINE_SEPARATOR;

        // Append the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }

    } // End of existence check

    try {

      // Setting the file writer
      fileWriter = new FileWriter(this.csvNodesOutputFile, true);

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
        
      //Phase Field
        if ((this.model.getGlobalAnalysisModel() instanceof PlaneStressPhaseFieldStaggeredSolver) 
            || (this.model.getGlobalAnalysisModel() instanceof PlaneStrainPhaseFieldStaggeredSolver)) {
          fileWriter.append(this.COMMA_DELIMITER);
          double addStateVariables = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
          fileWriter.append(String.valueOf(fmt.format(addStateVariables)));
        } 
        // Appending the last value
//        fileWriter.append(String.valueOf(fmt.format(stateVariables.get(stateVariables.size() - 1))));
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } // End loop over the nodes

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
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

    FileWriter fileWriter;

    if (this.csvIntPointsOutputFile == null) {
      // If it doesn't exist, create a new file and set its header
      this.csvIntPointsOutputFile = new File(this.csvPath + File.separator + this.csvBaseFileName + "-integrationpointsresults.csv");

      try {

        // Initialization of the file writer
        fileWriter = new FileWriter(this.csvIntPointsOutputFile);

        // Setting the header
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        String[] spv;
        spv = this.getModel().getGlobalAnalysisModel().getInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }
        
      //Phase Field
        if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModel) model.getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          header += additionalDofLabel + this.COMMA_DELIMITER;
        }

        spv = this.getModel().getGlobalAnalysisModel().getDualInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }

        header += "Constitutive variables labels" + this.COMMA_DELIMITER;
        header += "Constitutive variables values" + this.NEW_LINE_SEPARATOR;

        // Appending the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
    } // End of existence check

    try {

      // Setting the file writer
      fileWriter = new FileWriter(this.csvIntPointsOutputFile, true);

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
          //Phase Field
            if (this.model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
              fileWriter.append(this.COMMA_DELIMITER);
              double addIntVariable = (double) dg.getRepresentation().
                  getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
              fileWriter.append(String.valueOf(fmt.format(addIntVariable)));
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

          } else {
            fileWriter.append("none");
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append("none");
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          }
        }
      }

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  

  /**
   * Return the csv file path.
   * @return the csvPath
   */
  public String getCsvPath() {
    return csvPath;
  }

  /**
   * Csvfile path.
   * @param csvPath the csvPath to set
   */
  public void setCsvPath(String csvPath) {
    this.csvPath = csvPath;
  }

  /**
   * Csv file.
   * @return the csvBaseFileName
   */
  public String getCsvBaseFileName() {
    return csvBaseFileName;
  }

  /**
   * Csv file..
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




}
