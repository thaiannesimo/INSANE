package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.mesh.transfinitemapping.mesh.TransfiniteMapping;
import br.ufmg.dees.insane.model.modeldatamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;

public class MultiscaleTestePersistence {

  static final String MICROSCALE_PATH = "C:\\Users\\eduar\\OneDrive\\Documentos\\AnalysisNovo\\Multiscale\\Microscale.xml";
  static final String MACROSCALE_PATH = "C:\\Users\\eduar\\OneDrive\\Documentos\\AnalysisNovo\\Multiscale\\Macroscale.xml";

  public static void main(String[] args) throws Exception {
    MultiscaleDataManager dataManager = new MultiscaleDataManager();
    dataManager.init();
    dataManager.setModel(getMacroscaleModel());
    setMicroscaleModels(dataManager);
    var a=0;
  }

  private static Model getMacroscaleModel() throws Exception {

    PersistenceAsXml p = new PersistenceAsXml();

    // Getting input file
    File file = new File(MACROSCALE_PATH);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName());
    p.fillInsaneFromFile(MACROSCALE_PATH);

    Assembler a = Assembler.AssemblerFactory.createInstance(p.getModel(), p.getSolution().getSolverType(), p.getSolution().getClass().getSimpleName());
    p.setId("Main");
    p.init();
    a.setModel(p.getModel());
    p.getModel().addObserver(p);
    p.getSolution().setAssembler(a);

    return p.getModel();

  }

  private static Model getMicroscaleModel() throws Exception {

    PersistenceAsXml p = new PersistenceAsXml();

    // Getting input file
    File file = new File(MICROSCALE_PATH);

    p.setPath(file.getParentFile().getAbsolutePath());
    p.setFileName(file.getName());
    p.fillInsaneFromFile(MICROSCALE_PATH);
    return p.getModel();

  }

  private static void setMicroscaleModels(MultiscaleDataManager dataManager) throws Exception {

    Model macroModel = dataManager.getModel();

    for (Element element : macroModel.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        Model microModel = getMicroscaleModel();
        String key = "E-" + element.getLabel() + "," + dg.getLabel();
        dataManager.setMicroscaleModel(key, microModel);
      }
    }

  }

}