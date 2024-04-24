package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

public class PersistenceTxtFile extends Observable implements Persistence, Observer, Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /** The Model of this persistence. */
  private Model model;

  /** The Solution of this persistence. */
  private Solution solution;

  /**
   * Parameters for TXT printing
   */

  private ArrayList<String> nodeTXTPrintingLoadFactorVsDisplacement;
  private ArrayList<String> directionTXTPrintingLoadFactorVsDisplacement;

  private String path = "";
  private String fileName;
  
  private String pathAux = "";
  private String fileNameAux = "";
  
  

  @Override
  public void fillInsaneFromFile(String file) throws Exception {
    // TODO Auto-generated method stub
  }

  @Override
  public void fillFileFromModelOutputData() throws Exception {
    // TODO Auto-generated method stub
  }


  public void update(Observable o, Object arg) {

    if (solution instanceof StaticEquilibriumPath) {

      File newdirPath = new File(path);
      if (newdirPath.mkdir()) {
        // TODO
      }

      DecimalFormat fmt = new DecimalFormat();
      fmt.applyPattern("000");

      this.setNodeTXTPrintingLoadFactorVsDisplacement(((StaticEquilibriumPath) this.getSolution()).getNodeTXTPrintingLoadFactorVsDisplacement());
      this.setDirectionTXTPrintingLoadFactorVsDisplacement(((StaticEquilibriumPath) this.getSolution()).getDirectionTXTPrintingLoadFactorVsDisplacement());

      // saving LoadFactor vs Displacement
      if (this.getNodeForTXTPrintingLoadFactorVsDisplacement() != null) {
        String path_1 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + "-TxtFiles";
        
        int numberCharsFileName = fileName.length();                 
        String fileNameOriginal = fileName;                  
        for(int i = (numberCharsFileName-12);i>(-1);i--) {
            if(fileName.substring(i,i+12).equals("-MonteCarlo-")) {
                fileNameOriginal = fileName.substring(0,i);
            }
        }
        
        String path_2 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + "-TxtFiles" + File.separator + fileNameOriginal;
        File newdir3 = new File(path_1);
        File newdir4 = new File(path_2);
        ListIterator<String> nodes = this.getNodeForTXTPrintingLoadFactorVsDisplacement().listIterator();
        ListIterator<String> directions = this.getDirectionNodeForTXTPrintingLoadFactorVsDisplacement().listIterator();
        while (nodes.hasNext()) {
          String currentNode = nodes.next();
          String currentDirection = directions.next();
          String path_3 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + "-TxtFiles" + File.separator + fileNameOriginal + File.separator + "Node " + currentNode + "-Direction-" + currentDirection;
          File newdir5 = new File(path_3);
          if (fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()).equals("000")) {
            if (newdir3.mkdir()) {
              // TODO
            }
            if (newdir4.mkdir()) {
             //  TODO
            }
            if (newdir5.mkdir()) {
                //  TODO
            }
            fileLoadFactorVsDisplacementHeader(path_3 + File.separator + fileName + ".txt");
          }
          fileLoadFactorVsDisplacement(path_3 + File.separator + fileName + ".txt", currentNode, currentDirection);
        }

        // Printing materials from degenerations
        if (fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()).equals("000")) {
          if (model.getAnalysisType() != null) {
            if (model.getAnalysisType().equals("Heterogeneity")) {
                String path_4 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + "-TxtFiles" + File.separator + fileNameOriginal + File.separator + "Materials";
                File newdir6 = new File(path_4);
                String path_5 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + "-TxtFiles" + File.separator + fileNameOriginal + File.separator  + "Materials" + File.separator + fileName;
                File newdir7 = new File(path_5);
                if (newdir6.mkdir()) {
                    //  TODO
                }
                if (newdir7.mkdir()) {
                    //  TODO
                }
                printPointsMaterial(model, path_5 + File.separator + fileName + "-");
            }
          }
        }

      }

    }

  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public ArrayList<String> getNodeForTXTPrintingLoadFactorVsDisplacement() {
    return nodeTXTPrintingLoadFactorVsDisplacement;
  }

  public void setNodeTXTPrintingLoadFactorVsDisplacement(ArrayList<String> nodeTXTPrintingLoadFactorVsDisplacement) {
    this.nodeTXTPrintingLoadFactorVsDisplacement = nodeTXTPrintingLoadFactorVsDisplacement;
  }

  public ArrayList<String> getDirectionNodeForTXTPrintingLoadFactorVsDisplacement() {
    return directionTXTPrintingLoadFactorVsDisplacement;
  }

  public void setDirectionTXTPrintingLoadFactorVsDisplacement(ArrayList<String> directionTXTPrintingLoadFactorVsDisplacement) {
    this.directionTXTPrintingLoadFactorVsDisplacement = directionTXTPrintingLoadFactorVsDisplacement;
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  /**
   * Returns the Solution of this application.
   * 
   * @return The Solution of this application.
   */
  public Solution getSolution() {
    return (solution);
  }

  /**
   * Sets the Solution of this application.
   * 
   * @param s The new solution value
   */
  public void setSolution(Solution s) {
    solution = s;
  }

  private void fileLoadFactorVsDisplacementHeader(String pathAux) {
    File path = new File(pathAux);
    try {
      PrintWriter bw = new PrintWriter(new FileWriter(path));
      bw.write("Displacement" + "    " + "Load");
      bw.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  private void fileLoadFactorVsDisplacement(String pathAux, String node, String direction) {
    DecimalFormat numberFormat = new DecimalFormat();
    numberFormat.setDecimalSeparatorAlwaysShown(true);
    numberFormat.setGroupingUsed(false);
    numberFormat.setMaximumFractionDigits(15);
    numberFormat.setMinimumFractionDigits(15);
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator(',');
    numberFormat.setDecimalFormatSymbols(fsym);
    
    
    Node n = this.getSolution().getAssembler().getModel().getNode(node);
    double displacement = 0;

    if (direction.equals("x")) {
      displacement = ((DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue(0);
    }
    if (direction.equals("y")) {
      displacement = ((DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue(1);
    }
    if (direction.equals("z")) {
      displacement = ((DoublePointValues) n.getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue(2);
    }

    File path = new File(pathAux);

    try {
      PrintWriter bw = new PrintWriter(new FileWriter(path, true));
      bw.write("\n");
      double load = (((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal());
      bw.write(numberFormat.format(displacement) + "    " + numberFormat.format(load));
      bw.close();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
 
  
  private static void printPointsMaterial(Model model, String path) {

    String Escrita;

    try {
      int numMaterials = model.getMaterialsList().size();
      for (int l = 0; l < numMaterials; l++) {
        String materialString = model.getMaterialsList().get(l).getLabel();
        String extension = ".txt";
        BufferedWriter bw = new BufferedWriter(new FileWriter(path.concat(materialString.concat(extension))));
        bw.write("x    y    z\n");
        int numElements = model.getNumberOfElements();
        for (int i = 0; i < numElements; i++) {
          int numDgsperElement = model.getElementsList().get(i).getDegenerations().size();
          for (int j = 0; j < numDgsperElement; j++) {
            if (model.getElementsList().get(i).getDegenerations().get(j).getMaterial().getLabel().equals(materialString)) {
              Escrita = String.valueOf(model.getElementsList().get(i).getDegenerations().get(j).getRepresentation().getCartesianCoords().getX());
              bw.write(Escrita);
              bw.write("    ");
              Escrita = String.valueOf(model.getElementsList().get(i).getDegenerations().get(j).getRepresentation().getCartesianCoords().getY());
              bw.write(Escrita);
              bw.write("    ");
              Escrita = String.valueOf(model.getElementsList().get(i).getDegenerations().get(j).getRepresentation().getCartesianCoords().getZ());
              bw.write(Escrita);
              bw.newLine();
            }
          }
        }
        bw.close();
      }
    } catch (IOException e) {
      e.printStackTrace();
    }

  }

}
