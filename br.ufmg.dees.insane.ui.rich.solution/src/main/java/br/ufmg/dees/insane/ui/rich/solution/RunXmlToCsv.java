package br.ufmg.dees.insane.ui.rich.solution;

import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;

import javax.swing.JFileChooser;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public class RunXmlToCsv {
  
  private static JFileChooser fileChooser = new JFileChooser();
  private static String path;
  private static String parentPath;
  private static String name;
  private static String saveToPathTextField;
  
  
  public static void main(String[] args) {
    
    final long startTimeAnalysis = System.currentTimeMillis();

      PersistenceAsXml persistance = new PersistenceAsCsv();
      path = RunXmlToCsv.readFile();
      parentPath = fileChooser.getSelectedFile().getParent();
      name = fileChooser.getSelectedFile().getName();
      int i = name.lastIndexOf('.');
      name = name.substring(0, i);
      
      try {
        persistance.setPath(parentPath);
        persistance.setFileName(name);
        persistance.fillInsaneFromFile(path);
        //((PersistenceAsCsv) persistance).fillInsaneFromCsvFile(path);
      } catch (Exception e) {
        e.printStackTrace();
      }

      Assembler a = Assembler.AssemblerFactory.createInstance(persistance.getModel(), persistance.getSolution().getSolverType(), persistance.getSolution().getClass().getSimpleName());
      
      ArrayList<Assembler> al = new ArrayList<Assembler>();

      persistance.setId("Main");
      persistance.init();
      a.setModel(persistance.getModel());
      persistance.getModel().addObserver(persistance);
      persistance.getSolution().setAssembler(a);
      Iterator<LoadCombination> it = persistance.getModel().getLoadCombinationsList().iterator();
      ((PersistenceAsCsv) persistance).initVtkWriter();
      while (it.hasNext()) {
        LoadCombination loadCombination = it.next();
        persistance.getSolution().setLoadCombination(loadCombination);
        try {
          persistance.getSolution().execute();
          
          long endTimeAnalysis = System.currentTimeMillis();
          System.out.println("Total time of the analysis:");
          System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");
        } catch (Exception e) {
          e.printStackTrace();
        }
      }

    System.exit(0);
  }
    
  
  public static String readFile(){
    fileChooser = new JFileChooser();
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
  
