package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.MeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearMeshfree;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPim;
import br.ufmg.dees.insane.persistence.PersistenceAsCsv;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DiscreteModelPersistenceAsCsv;
import br.ufmg.dees.insane.persistence.datamodelpersistence.DiscreteModelPersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;

import javax.swing.JFileChooser;

public class MeshfreeRunXmlToCsv {
  
  private static JFileChooser fileChooser = new JFileChooser();
  private static String path;
  private static String parentPath;
  private static String name;
  private static String saveToPathTextField;
  
  
  public static void main(String[] args) {
    
    final long startTimeModel = System.currentTimeMillis();

    // Modificar para a nova persistence
    DiscreteModelPersistenceAsXml persistance = new DiscreteModelPersistenceAsCsv();
    path = MeshfreeRunXmlToCsv.readFile();
    parentPath = fileChooser.getSelectedFile().getParent();
    name = fileChooser.getSelectedFile().getName();
    int i = name.lastIndexOf('.');
    name = name.substring(0, i);
    
    try {
      persistance.setPath(parentPath);
      persistance.setFileName(name);
      persistance.fillInsaneFromFile(path);
      //((DiscreteModelPersistenceAsCsv) persistance).fillInsaneFromCsvFile(path);
    } catch (Exception e) {
      e.printStackTrace();
    }

    //Initialization of the assembler
    Assembler a = null;
    if (persistance.getDiscreteModel() instanceof CoupledSmoothedPimMeshfreeFemModel) {
      if (persistance.getSolution().getSolverType().getIndex() == 200) {
        a = new CoupledSmoothedMeshfreeFemAssemblerSparse();
      } else {
        a = new CoupledSmoothedMeshfreeFemAssembler();
      }
      
    } else if (persistance.getDiscreteModel() instanceof SmoothedPimMeshfreeModel) {
      if (persistance.getDiscreteModel().getProblemDriver() instanceof PhaseFieldPhysicallyNonLinearSmoothedPim) {
        if (persistance.getSolution().getSolverType().getIndex() == 200) {
          a = new PhaseFieldSmoothedMeshfreeAssemblerSparse();
        } else {
          a = new PhaseFieldSmoothedMeshfreeAssembler();
        }
      } else {
        if (persistance.getSolution().getSolverType().getIndex() == 200) {
          a = new SmoothedMeshfreeAssemblerSparse();
        } else {
          a = new SmoothedMeshfreeAssembler();
        }          
      }
    } else if (persistance.getDiscreteModel() instanceof CoupledMeshfreeFemModel) {
      if (persistance.getSolution().getSolverType().getIndex() == 200) {
        a = new CoupledMeshfreeFemAssemblerSparse();
      } else {
        a = new CoupledMeshfreeFemAssembler();
      }
    } else if (persistance.getDiscreteModel() instanceof MeshfreeModel) {
      if (persistance.getDiscreteModel().getProblemDriver() instanceof PhaseFieldPhysicallyNonLinearMeshfree) {
        if (persistance.getSolution().getSolverType().getIndex() == 200) {
          a = new PhaseFieldMeshfreeAssemblerSparse();
        } else {
          a = new PhaseFieldMeshfreeAssembler();
        }
      } else {
        if (persistance.getSolution().getSolverType().getIndex() == 200) {
          a = new MeshfreeAssemblerSparse();
        } else {
          a = new MeshfreeAssembler();
        }          
      }
    }
    
    //ArrayList<Assembler> al = new ArrayList<Assembler>();

    persistance.setId("Main");
    persistance.init();
    a.setModel(persistance.getDiscreteModel());
    persistance.getDiscreteModel().addObserver(persistance);
    persistance.getSolution().setAssembler(a);
    Iterator<LoadCombination> it = persistance.getDiscreteModel().getLoadCombinationsList().iterator();
    while (it.hasNext()) {
      LoadCombination loadCombination = it.next();
      persistance.getSolution().setLoadCombination(loadCombination);
      try {
        
        final long endTimeModel = System.currentTimeMillis();
        System.out.println("Total time of the model:");
        System.out.println(endTimeModel - startTimeModel + " ms");
        
        final long startTimeAnalysis = System.currentTimeMillis();
        persistance.getSolution().execute();
        long endTimeAnalysis = System.currentTimeMillis();
        System.out.println("Total time of the analysis:");
        System.out.println(endTimeAnalysis - startTimeAnalysis + " ms");
        
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
    
  public static String readFile() {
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
