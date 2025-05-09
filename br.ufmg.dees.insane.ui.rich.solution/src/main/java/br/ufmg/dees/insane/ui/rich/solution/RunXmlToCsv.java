 package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;

import java.awt.Font;
import java.io.File;

import javax.swing.JFileChooser;

public class RunXmlToCsv {

  public static void main(String[] args) {
    args = new String[] {"D:\\Modelling\\MultiscaleResults\\HeterogeneousTest\\SingleScaleWu\\SingleScaleWuHiperbolic.xml"};
    //args = new String[] {"D:\\Modelling\\MultiscaleResults\\HeterogeneousTest\\SingleScaleWu\\1-elm-hiperbolic.xml"};
    final long startTimeAnalysis = System.currentTimeMillis();

    PersistenceAsXml persistance = new PersistenceAsCsv();
    String path; 
    
    if(args == null || args.length == 0) {
      path = RunXmlToCsv.readFile();
    } else {
      path = args[0];
    }
    
    File file = new File(path);
    File parentDirectory = file.getParentFile();
    String parentPath = parentDirectory.getAbsolutePath();
    
    String name = file.getName();
    int i = name.lastIndexOf('.');
    name = name.substring(0, i);

    try {
      persistance.setPath(parentPath);
      persistance.setFileName(name);
      persistance.fillInsaneFromFile(path);
      // ((PersistenceAsCsv) persistance).fillInsaneFromCsvFile(path);
    } catch (Exception e) {
      e.printStackTrace();
    }

    SimulationManager sm = persistance.getSimulationManager();
    sm.addObserver(persistance);

    sm.solve();

    final long endTimeAnalysis = System.currentTimeMillis();

    System.out.println("Total time of the analysis:");
    System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");

    System.exit(0);
  }

  public static String readFile() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.requestFocus();
    fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
    String path = System.getProperty("user.home");
    String s = "";
    int retVal = fileChooser.showDialog(null, "Choose File");
    if (retVal == JFileChooser.APPROVE_OPTION) {
      // Getting the file name
      s = fileChooser.getSelectedFile().getName();

      // Getting the file extension
      String ext = new String();
      int i = s.lastIndexOf('.');
      if (i > 0 && i < s.length() - 1) {
        ext = s.substring(i + 1).toLowerCase();
      }
      // Comparing the extension
      if (!ext.equals("xml")) {
        s = s + ".xml";
        File file = fileChooser.getSelectedFile();
        // Changing the file in case of no good extensions
        fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
      }
    }
    if (fileChooser.getSelectedFile() != null) {
      path = fileChooser.getSelectedFile().getAbsolutePath();
    }
    fileChooser.setVisible(false);
    return path;
  }

}
