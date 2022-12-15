package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.analysismodel.CompositeAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.BondLaw;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.ConcreteNB1;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MaterialKeys;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialmedia.material.Ottosen;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.VonMisesPhaseField;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeBorstMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMisesDruckerPragerMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.parser.gmeshToXml.InsaneModel;
import br.ufmg.dees.insane.parser.gmeshToXml.NodeLoad;
import br.ufmg.dees.insane.parser.gmeshToXml.SetUpXMLFile;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.PhaseFieldStaticEquilibriumPath;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import com.itextpdf.text.List;

import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

public class GmeshFileToXml {
  
   private OMFactory fac;
   private OMNamespace omNs;
   private OMElement root;
   private SetUpXMLFile setup;

   /** Creating root element "Model". */
   protected static OMElement elmModel;


   
   
   /** The OMElement (root xml element=insane) which will be serialized. */
   protected static OMElement docOutput;
   
  
  public GmeshFileToXml() {
    super();
    // TODO Auto-generated constructor stub
  }


  /**
   * Initialize this persistence.
   */
  public void init() {
    // creating the axiom factory
    fac = OMAbstractFactory.getOMFactory();
    // creating a namespace
    omNs = fac.createOMNamespace("http://www.dees.ufmg.br", "");
    // Creating root element "Insane"
    root = fac.createOMElement("Insane", omNs);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
  }
  
  public void fillInsaneXmlHeader() {
    
    
    // Creating root element "Insane"
    root = fac.createOMElement("Insane", omNs);
    root.declareNamespace(omNs);
    root.declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    root.addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
  
    // Creating element "Solution"
    OMElement elmSolution = fac.createOMElement("Solution", omNs);
  
    elmSolution.addAttribute("class", "" + setup.getSolution(), null);
    root.addChild(elmSolution);
    
    // Creating element "SolverType"
    OMElement elmSolverType = fac.createOMElement("SolverType", omNs);
    elmSolverType.addChild(fac.createOMText(String.valueOf(setup.getSolverType())));
    elmSolution.addChild(elmSolverType);
    
    // Creating element "NumMaxSteps"
    OMElement elmNumberMaxOfSteps = fac.createOMElement("NumMaxSteps", omNs);
    elmNumberMaxOfSteps.addChild(fac.createOMText(String.valueOf(setup.getNumMaxSteps())));
    elmSolution.addChild(elmNumberMaxOfSteps);
    
    // Creating element "StepNumber"
    
    // Creating element "Step"
    OMElement elmStep = fac.createOMElement("Step", omNs);
    elmStep.addAttribute("class", "" + setup.getStepClass(), null);
    elmSolution.addChild(elmStep);
    
    
    // Creating element "NumMaxIterations"
    OMElement elmNumberMaxIterations = fac.createOMElement("NumMaxIterations", omNs);
    elmNumberMaxIterations.addChild(fac.createOMText(String.valueOf(setup.getNumMaxIterations())));
    elmStep.addChild(elmNumberMaxIterations);
    
    // Creating element "Tolerance"
    OMElement elmTolerance = fac.createOMElement("Tolerance", omNs);
    elmTolerance.addChild(fac.createOMText(String.valueOf(setup.getTolerance())));
    elmStep.addChild(elmTolerance);
    
    // Creating element "GlobalTolerance for Staggered Phase-field
    if (setup.getSolution() == "PhaseFieldStaticEquilibriumPath") {
      OMElement elmGlobalTolerance = fac.createOMElement("GlobalTolerance", omNs);
      elmGlobalTolerance.addChild(fac.createOMText(
          String.valueOf(setup.getGlobalTolerance())));
      elmStep.addChild(elmGlobalTolerance);
    }
    
    // Creating element "ConvergenceType"
    OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", omNs);
    elmConvergenceType.addChild(fac.createOMText(String.valueOf(setup.getIntConvergenceType())));
    elmStep.addChild(elmConvergenceType);

    // Creating element "elmEquilibriumType)"
    OMElement elmEquilibriumType = fac.createOMElement("EquilibriumType", omNs);
    elmEquilibriumType.addChild(fac.createOMText(String.valueOf(setup.getIntEquilibriumType())));
    elmStep.addChild(elmEquilibriumType);
    
    // Creating element "IterativeStrategyList"
    OMElement elmIterativeStrategyList = fac.createOMElement("IterativeStrategyList", omNs);
    elmSolution.addChild(elmIterativeStrategyList);
    
    OMElement elmIterativeStrategy = fac.createOMElement("IterativeStrategy", omNs);
    elmIterativeStrategy.addAttribute("class", "" + setup.getIterativeStrategy(), null);
    elmIterativeStrategy.addAttribute("LoadFactor", "" + setup.getLoadFactor(), null);
    elmIterativeStrategyList.addChild(elmIterativeStrategy);

    if (setup.getIterativeStrategy().equals("DisplacementControl")) {

      // Creating element "NodeControl"
      OMElement elmNodeControl = fac.createOMElement("NodeControl", omNs);
      elmNodeControl.addChild(fac.createOMText(setup.getNodeControl()));
      elmIterativeStrategy.addChild(elmNodeControl);

      // Creating element "DirectionControl"
      OMElement elmDirectionControl = fac.createOMElement("DirectionControl", omNs);
      int direction = setup.getDirectionControl();
      if (direction == DisplacementControl.DIRECTION_X) {
        elmDirectionControl.addChild(fac.createOMText("x"));
      } else if (direction == DisplacementControl.DIRECTION_Y) {
        elmDirectionControl.addChild(fac.createOMText("y"));
      } else if (direction == DisplacementControl.DIRECTION_Z) {
        elmDirectionControl.addChild(fac.createOMText("z"));
      }
      elmIterativeStrategy.addChild(elmDirectionControl);
    }
    
    // Creating element "StepNumber"
    OMElement elmStepNumber = fac.createOMElement("StepNumber", omNs);
    elmStepNumber.addChild(fac.createOMText(String.valueOf(0)));
    elmSolution.addChild(elmStepNumber);

    // Creating element "FinalLoadFactor"
    OMElement elmFinalLoadFactor = fac.createOMElement("FinalLoadFactor", omNs);
    elmFinalLoadFactor.addChild(fac.createOMText(String.valueOf(0.0)));
    elmSolution.addChild(elmFinalLoadFactor);

    docOutput = root;
    
    this.fillFileFromModelTree();
    this.fillFileFromMaterial();
    this.fillFileFromDegenerations();
    this.fillFileFromNodes();
    this.fillFileFromElementsInputData();
    this.fillFileFromLoadings();
    this.serializeTreeIntoXmlDocument();
    

  }
  
  
  /**
   * This Method fill a xml file with model attributes data.
   */
  public void fillFileFromModelTree() {
    try {
      // ***MODEL TREE***
      // Creating element "Model"
      elmModel = fac.createOMElement("Model", omNs);
      elmModel.addAttribute("class", "" + setup.getModel(), null);
      root.addChild(elmModel);
      docOutput = root;
    } catch (Exception e) {
      System.out.println("Error fill file from model atributes");
    }
  }
  
  
  
  /**
   * Serializes the root OMElement into a XML file.
   * 
   * @param resultFile The name of the output file.
   */
  public void serializeTreeIntoXmlDocument() {
    try {
      // setting output properties (indentation and so on...)
      XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
      factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);

      // creating a factory
      OMFactory fac = OMAbstractFactory.getOMFactory();

      // creating a new document element
      OMDocument doc = fac.createOMDocument();

      // filling the document (xml header)
      doc.setXMLVersion(OMDocument.XML_11);
      doc.setOMDocumentElement(docOutput);

      // preparing to write the file
      FileOutputStream os = new FileOutputStream(setup.getPath());
      XMLStreamWriter writer = factory.createXMLStreamWriter(os);

      // serialize the xml
      doc.serializeAndConsume(writer);

      // close the file
      os.flush();
      os.close();
    } catch (Exception e) {
      System.out.println("Problem serializing the Insane OMElement ");
      System.out.println(e.getLocalizedMessage());
      System.exit(1);
    }
  } // end of serializeTreeIntoXMLDocument


  /**
   * @return the setup
   */
  public SetUpXMLFile getSetup() {
    return setup;
  }


  /**
   * @param setup the setup to set
   */
  public void setSetup(SetUpXMLFile setup) {
    this.setup = setup;
  }

  public void fillFileFromDegenerations() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here

      MaterialPoint degenerationPoint;
      Degeneration dg;

      // ***DEGENERATIONS TREE***

      // Creating element "DegenerationList"
      OMElement elmDegenerationList = fac.createOMElement("DegenerationList", omNs);
      elmModel.addChild(elmDegenerationList);
      
      // Creating DOM elements "Degeneration"
      ListIterator<Degeneration> dgns =  setup.getDegenerations().listIterator();
      while (dgns.hasNext()) {
        dg = dgns.next();
        // Creating element "Degeneration"
        OMElement elmDegeneration = fac.createOMElement("Degeneration", omNs);
        elmDegeneration.addAttribute("class", "" + dg.getClass().getSimpleName(), null);
        elmDegeneration.addAttribute("label", "" + dg.getOriginalLabel(), null);
        elmDegenerationList.addChild(elmDegeneration);

        // Creating elements "DegenerationPoint"
        ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
        int k = 1;

        // Creating elements "Height"
        if (((PrescribedDegeneration) dg).getHeight() != 0) {
          OMElement elmHeight = fac.createOMElement("Height", omNs);
          fmt.applyPattern("##0.0000000");
          elmHeight.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getHeight()))));
          elmDegeneration.addChild(elmHeight);
        }
        // Creating elements "CSMaterial"
        OMElement elmCsMaterial = fac.createOMElement("CSMaterial", omNs);
        elmCsMaterial.addChild(fac.createOMText(((PrescribedDegeneration) dg).getMaterial().getLabel()));
        elmDegeneration.addChild(elmCsMaterial);
        // Creating elements "Thickness"
        if (((PrescribedDegeneration) dg).getThickness() != 0) {
          OMElement elmThickness = fac.createOMElement("Thickness", omNs);
          fmt.applyPattern("##0.0000000");
          elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getThickness()))));
          elmDegeneration.addChild(elmThickness);
        }
        
      }
      
      docOutput = root;
      
    }catch (Exception e) {
      // TODO: handle exception
      System.out.println("Error fill file from Degeneration");
    }
    
  };
  
  
  /**
   * This Method fill a xml file with material data.
   */
  public void fillFileFromMaterial() {

    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here

      Material material;

      // OMElement elmModel = fac.createOMElement("Model", null);

      // ***MATERIALS TREE***

      // Creating element "MaterialList"
      OMElement elmMaterialList = fac.createOMElement("MaterialList", omNs);
      elmModel.addChild(elmMaterialList);

      // Creating elements "Material"
      ListIterator<Material> materials = setup.getMaterials().listIterator();
      while (materials.hasNext()) {
        material = materials.next();
        // Creating element "Material"
        OMElement elmMaterial = fac.createOMElement("Material", omNs);
        elmMaterial.addAttribute("class", "" + material.getClass().getSimpleName(), null);
        elmMaterial.addAttribute("label", "" + material.getLabel(), null);
        elmMaterialList.addChild(elmMaterial);

        if (material.getMaterialValues().containsKey(Material.ELASTICITY)) {
          // Creating element "Elasticity"
          OMElement elmElasticity = fac.createOMElement("Elasticity", omNs);
          elmElasticity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY))));
          elmMaterial.addChild(elmElasticity);
        }

        if (material.getMaterialValues().containsKey(Material.ELASTICITY22)) {
          // Creating element "Elasticity22"
          OMElement elmElasticity22 = fac.createOMElement("Elasticity22", omNs);
          elmElasticity22.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY22))));
          elmMaterial.addChild(elmElasticity22);
        }

        if (material.getMaterialValues().containsKey(Material.ELASTICITY33)) {
          // Creating element "Elasticity33"
          OMElement elmElasticity33 = fac.createOMElement("Elasticity33", omNs);
          elmElasticity33.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY33))));
          elmMaterial.addChild(elmElasticity33);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON)) {
          // Creating element "Poisson"
          OMElement elmPoisson = fac.createOMElement("Poisson", omNs);
          elmPoisson.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON))));
          elmMaterial.addChild(elmPoisson);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON12)) {
          // Creating element "Poisson12"
          OMElement elmPoisson12 = fac.createOMElement("Poisson12", omNs);
          elmPoisson12.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON12))));
          elmMaterial.addChild(elmPoisson12);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON13)) {
          // Creating element "Poisson13"
          OMElement elmPoisson13 = fac.createOMElement("Poisson13", omNs);
          elmPoisson13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON13))));
          elmMaterial.addChild(elmPoisson13);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON21)) {
          // Creating element "Poisson21"
          OMElement elmPoisson21 = fac.createOMElement("Poisson21", omNs);
          elmPoisson21.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON21))));
          elmMaterial.addChild(elmPoisson21);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON23)) {
          // Creating element "Poisson23"
          OMElement elmPoisson23 = fac.createOMElement("Poisson23", omNs);
          elmPoisson23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON23))));
          elmMaterial.addChild(elmPoisson23);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON31)) {
          // Creating element "Poisson31"
          OMElement elmPoisson31 = fac.createOMElement("Poisson31", omNs);
          elmPoisson31.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON31))));
          elmMaterial.addChild(elmPoisson31);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON32)) {
          // Creating element "Poisson32"
          OMElement elmPoisson32 = fac.createOMElement("Poisson32", omNs);
          elmPoisson32.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON32))));
          elmMaterial.addChild(elmPoisson32);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
          // Creating element "ShearModulus"
          OMElement elmShearModulus = fac.createOMElement("ShearModulus", omNs);
          elmShearModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS))));
          elmMaterial.addChild(elmShearModulus);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS13)) {
          // Creating element "ShearModulus13"
          OMElement elmShearModulus13 = fac.createOMElement("ShearModulus13", omNs);
          elmShearModulus13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS13))));
          elmMaterial.addChild(elmShearModulus13);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS23)) {
          // Creating element "ShearModulus23"
          OMElement elmShearModulus23 = fac.createOMElement("ShearModulus23", omNs);
          elmShearModulus23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS23))));
          elmMaterial.addChild(elmShearModulus23);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
          // Creating element "ShearFactor"
          OMElement elmShearFactor = fac.createOMElement("ShearFactor", omNs);
          elmShearFactor.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_FACTOR))));
          elmMaterial.addChild(elmShearFactor);
        }

        if (material.getMaterialValues().containsKey(Material.THERMAL_COEFF)) {
          // Creating element "ThermalCoeff"
          OMElement elmThermalCoeff = fac.createOMElement("ThermalCoeff", omNs);
          elmThermalCoeff.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.THERMAL_COEFF))));
          elmMaterial.addChild(elmThermalCoeff);
        }

        if (material.getMaterialValues().containsKey(Material.DENSITY)) {
          // Creating element "Density"
          OMElement elmDensity = fac.createOMElement("Density", omNs);
          elmDensity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DENSITY))));
          elmMaterial.addChild(elmDensity);
        }

        if (material.getMaterialValues().containsKey(Material.DAMPING_FACTOR)) {
          // Creating element "DampingFactor"
          OMElement elmDamping = fac.createOMElement("DampingFactor", omNs);
          elmDamping.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DAMPING_FACTOR))));
          elmMaterial.addChild(elmDamping);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.YIELDING)) {
          // Creating element "Yielding"
          OMElement elmYielding = fac.createOMElement("Yielding", omNs);
          elmYielding.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Steel.YIELDING))));
          elmMaterial.addChild(elmYielding);
        }

        if (material.getMaterialValues().containsKey(Steel.HARDENING)) {
          // Creating element "Yielding"
          OMElement elmHardening = fac.createOMElement("Hardening", omNs);
          elmHardening.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Steel.HARDENING))));
          elmMaterial.addChild(elmHardening);
        }

        if (material.getMaterialValues().containsKey(Steel.EPSILON_MAX)) {
          // Creating element "Yielding"
          OMElement elmEpsilonMax = fac.createOMElement("EpsilonMax", omNs);
          elmEpsilonMax.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Steel.EPSILON_MAX))));
          elmMaterial.addChild(elmEpsilonMax);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.HARDENING_MODULUS)) {
          // Creating element "HardeningModulus"
          OMElement elmHardeningModulus = fac.createOMElement("HardeningModulus", omNs);
          elmHardeningModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS))));
          elmMaterial.addChild(elmHardeningModulus);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS)) {
          // Creating element "HardeningModulus"
          OMElement elmKinematicHardeningModulus = fac.createOMElement("KinematicModulus", omNs);
          elmKinematicHardeningModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS))));
          elmMaterial.addChild(elmKinematicHardeningModulus);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.FRICTIONAL_ANGLE)) {
          // Creating element "HardeningModulus"
          OMElement elmFrictional = fac.createOMElement("Frictional", omNs);
          elmFrictional.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE))));
          elmMaterial.addChild(elmFrictional);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.DILATANCY_ANGLE)) {
          // Creating element "HardeningModulus"
          OMElement elmDilatancy = fac.createOMElement("Dilatancy", omNs);
          elmDilatancy.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.DILATANCY_ANGLE))));
          elmMaterial.addChild(elmDilatancy);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.MOHR_COULOMB_APROX)) {
          // Creating element "HardeningModulus"
          OMElement elmAproach = fac.createOMElement("MC_Aproach", omNs);
          elmAproach.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.MOHR_COULOMB_APROX))));
          elmMaterial.addChild(elmAproach);
        }

        if (material.getMaterialValues().containsKey(Ottosen.F_CM)) {
          // Creating element "HardeningModulus"
          OMElement elmfcm = fac.createOMElement("Fcm", omNs);
          elmfcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.F_CM))));
          elmMaterial.addChild(elmfcm);
        }

        if (material.getMaterialValues().containsKey(Ottosen.F_CTM)) {
          // Creating element "HardeningModulus"
          OMElement elmfctm = fac.createOMElement("Fctm", omNs);
          elmfctm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.F_CTM))));
          elmMaterial.addChild(elmfctm);
        }

        if (material.getMaterialValues().containsKey(Ottosen.CALIBRATION)) {
          // Creating element "HardeningModulus"
          OMElement elmcalibra = fac.createOMElement("Calibration", omNs);
          elmcalibra.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.CALIBRATION))));
          elmMaterial.addChild(elmcalibra);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_CK)) {
          // Creating element "Fck"
          OMElement elmFck = fac.createOMElement("Fck", omNs);
          elmFck.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CK))));
          elmMaterial.addChild(elmFck);
        }

        if (material.getMaterialValues().containsKey(ConcreteNB1.RUSH)) {
          // Creating element "RushEffect"
          OMElement elmRush = fac.createOMElement("RushEffect", omNs);
          elmRush.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteNB1.RUSH))));
          elmMaterial.addChild(elmRush);
        }

        if (material.getMaterialValues().containsKey(ConcreteNB1.GAMMA_C)) {
          // Creating element "Fck"
          OMElement elmgc = fac.createOMElement("Gamma_C", omNs);
          elmgc.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteNB1.GAMMA_C))));
          elmMaterial.addChild(elmgc);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_C)) {
          // Creating element "Fc"
          OMElement elmFc = fac.createOMElement("Fc", omNs);
          elmFc.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_C))));
          elmMaterial.addChild(elmFc);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T)) {
          // Creating element "Ft"
          OMElement elmFt = fac.createOMElement("Ft", omNs);
          elmFt.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T))));
          elmMaterial.addChild(elmFt);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_C)) {
          // Creating element "ec"
          OMElement elmec = fac.createOMElement("ec", omNs);
          elmec.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C))));
          elmMaterial.addChild(elmec);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_T)) {
          // Creating element "et"
          OMElement elmet = fac.createOMElement("et", omNs);
          elmet.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_T))));
          elmMaterial.addChild(elmet);
        }

        if (material.getMaterialValues().containsKey(Concrete.E0)) {
          // Creating element "E0"
          OMElement elmE0 = fac.createOMElement("E0", omNs);
          elmE0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E0))));
          elmMaterial.addChild(elmE0);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_S)) {
          // Creating element "Es"
          OMElement elmEs = fac.createOMElement("Es", omNs);
          elmEs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_S))));
          elmMaterial.addChild(elmEs);
        }

        if (material.getMaterialValues().containsKey(PseudoRankineDamage.SURFACE_SHAPE)) {
          // Creating element "SurfaceShape"
          OMElement elmgf = fac.createOMElement("SurfaceShape", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(Concrete.GF)) {
          // Creating element "gf"
          OMElement elmgf = fac.createOMElement("gf", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.GF))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.H)) {
          // Creating element "LC" comprimento caracteristico
          OMElement elmgf = fac.createOMElement("LC", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.H))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.BTH)) {
          // Creating element "Bth" fator de retencao ao cisalhamento
          OMElement elmgf = fac.createOMElement("Bth", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.BTH))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_T)) {
          OMElement elmgf = fac.createOMElement("Aph_T", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_T))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_C)) {
          OMElement elmgf = fac.createOMElement("Aph_C", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_C))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_T)) {
          OMElement elmgf = fac.createOMElement("Betha_T", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_T))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_C)) {
          OMElement elmgf = fac.createOMElement("Betha_C", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_C))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.KAPPA_0)) {
          OMElement elmgf = fac.createOMElement("KAPPA_0", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.KAPPA_0))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.ALPHA)) {
          OMElement elmgf = fac.createOMElement("Aph", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.ALPHA))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.BETHA)) {
          OMElement elmgf = fac.createOMElement("Betha", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.BETHA))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialSoftening.KAPPA_F)) {
          OMElement elmgf = fac.createOMElement("KAPPA_F", omNs);
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialSoftening.KAPPA_F))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(Concrete.BETA)) {
          // Creating element "Beta"
          OMElement elmBeta = fac.createOMElement("BETA", omNs);
          elmBeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.BETA))));
          elmMaterial.addChild(elmBeta);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_C0)) {
          // Creating element "Ec0"
          OMElement elmEc0 = fac.createOMElement("Ec0", omNs);
          elmEc0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C0))));
          elmMaterial.addChild(elmEc0);
        }
        if (material.getMaterialValues().containsKey(Concrete.E_CM)) {
          // Creating element "Ecm"
          OMElement elmEcm = fac.createOMElement("Ecm", omNs);
          elmEcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_CM))));
          elmMaterial.addChild(elmEcm);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_CM)) {
          // Creating element "Fcm"
          OMElement elmFcm = fac.createOMElement("Fcm", omNs);
          elmFcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CM))));
          elmMaterial.addChild(elmFcm);
        }

        if (material.getMaterialValues().containsKey(Concrete.D_C1)) {
          // Creating element "Dc1"
          OMElement elmDc1 = fac.createOMElement("Dc1", omNs);
          elmDc1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_C1))));
          elmMaterial.addChild(elmDc1);
        }

        if (material.getMaterialValues().containsKey(Concrete.D_CU)) {
          // Creating element "Dcu"
          OMElement elmDcu = fac.createOMElement("Dcu", omNs);
          elmDcu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_CU))));
          elmMaterial.addChild(elmDcu);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
          // Creating element "LengthBending"
          OMElement elmLengthBending = fac.createOMElement("LengthBending", omNs);
          elmLengthBending.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING))));
          elmMaterial.addChild(elmLengthBending);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
          // Creating element "LengthTorsion"
          OMElement elmLengthTorsion = fac.createOMElement("LengthTorsion", omNs);
          elmLengthTorsion.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))));
          elmMaterial.addChild(elmLengthTorsion);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
          // Creating element "Alpha"
          OMElement elmAlpha = fac.createOMElement("Alpha", omNs);
          elmAlpha.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ALPHA))));
          elmMaterial.addChild(elmAlpha);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
          // Creating element "Eta"
          OMElement elmEta = fac.createOMElement("Eta", omNs);
          elmEta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ETA))));
          elmMaterial.addChild(elmEta);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A1)) {
          // Creating element "a1"
          OMElement elmA1 = fac.createOMElement("a1", omNs);
          elmA1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A1))));
          elmMaterial.addChild(elmA1);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P1)) {
          // Creating element "p1"
          OMElement elmP1 = fac.createOMElement("p1", omNs);
          elmP1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P1))));
          elmMaterial.addChild(elmP1);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A)) {
          // Creating element "a"
          OMElement elmA = fac.createOMElement("a", omNs);
          elmA.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A))));
          elmMaterial.addChild(elmA);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.B)) {
          // Creating element "b"
          OMElement elmB = fac.createOMElement("b", omNs);
          elmB.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.B))));
          elmMaterial.addChild(elmB);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P)) {
          // Creating element "p"
          OMElement elmP = fac.createOMElement("p", omNs);
          elmP.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P))));
          elmMaterial.addChild(elmP);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.Q)) {
          // Creating element "q"
          OMElement elmQ = fac.createOMElement("q", omNs);
          elmQ.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.Q))));
          elmMaterial.addChild(elmQ);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A2)) {
          // Creating element "a2"
          OMElement elmA2 = fac.createOMElement("a2", omNs);
          elmA2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A2))));
          elmMaterial.addChild(elmA2);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P2)) {
          // Creating element "p2"
          OMElement elmP2 = fac.createOMElement("p2", omNs);
          elmP2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P2))));
          elmMaterial.addChild(elmP2);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A3)) {
          // Creating element "a3"
          OMElement elmA3 = fac.createOMElement("a3", omNs);
          elmA3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A3))));
          elmMaterial.addChild(elmA3);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P3)) {
          // Creating element "p3"
          OMElement elmP3 = fac.createOMElement("p3", omNs);
          elmP3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P3))));
          elmMaterial.addChild(elmP3);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.ETAO)) {
          // Creating element "etaO"
          OMElement elmEtaO = fac.createOMElement("etaO", omNs);
          elmEtaO.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ETAO))));
          elmMaterial.addChild(elmEtaO);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.KA)) {
          // Creating element "ka"
          OMElement elmka = fac.createOMElement("ka", omNs);
          elmka.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KA))));
          elmMaterial.addChild(elmka);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A30)) {
          // Creating element "a3O"
          OMElement elma3O = fac.createOMElement("a30", omNs);
          elma3O.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A30))));
          elmMaterial.addChild(elma3O);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.ALFA)) {
          // Creating element "alfa"
          OMElement elmalfa = fac.createOMElement("Alfa", omNs);
          elmalfa.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ALFA))));
          elmMaterial.addChild(elmalfa);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.BETA)) {
          // Creating element "beta"
          OMElement elmbeta = fac.createOMElement("Beta", omNs);
          elmbeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.BETA))));
          elmMaterial.addChild(elmbeta);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.KO)) {
          // Creating element "k0"
          OMElement elmk0 = fac.createOMElement("K0", omNs);
          elmk0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KO))));
          elmMaterial.addChild(elmk0);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.RATIO)) {
          // Creating element "ratio"
          OMElement elmratio = fac.createOMElement("Ratio", omNs);
          elmratio.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.RATIO))));
          elmMaterial.addChild(elmratio);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.C)) {
          // Creating element "C"
          OMElement elmC = fac.createOMElement("C", omNs);
          elmC.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.C))));
          elmMaterial.addChild(elmC);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.H)) {
          // Creating element "H"
          OMElement elmH = fac.createOMElement("H", omNs);
          elmH.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.H))));
          elmMaterial.addChild(elmH);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TENSION)) {
          // Creating element "LengthTension"
          OMElement elmLengthTension = fac.createOMElement("LengthTension", omNs);
          elmLengthTension.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION))));
          elmMaterial.addChild(elmLengthTension);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_STRAIN)) {
          // Creating element "AlfaStrainMic"
          OMElement elmAlfaStrainMic = fac.createOMElement("AlfaStrainMic", omNs);
          elmAlfaStrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN))));
          elmMaterial.addChild(elmAlfaStrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_CURVATURE)) {
          // Creating element "AlfaCurvature"
          OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", omNs);
          elmAlfaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE))));
          elmMaterial.addChild(elmAlfaCurvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD)) {
          // Creating element "AlfaMicroexpansionGrad"
          OMElement elmAlfaMicroexpansionGrad = fac.createOMElement("AlfaMicroexpansionGrad", omNs);
          elmAlfaMicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmAlfaMicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_STRAIN)) {
          // Creating element "BetaStrainMic"
          OMElement elmBetaStrainMic = fac.createOMElement("BetaStrainMic", omNs);
          elmBetaStrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN))));
          elmMaterial.addChild(elmBetaStrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_CURVATURE)) {
          // Creating element "BetaCurvature"
          OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", omNs);
          elmBetaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE))));
          elmMaterial.addChild(elmBetaCurvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD)) {
          // Creating element "BetaMicroexpansionGrad"
          OMElement elmBetaMicroexpansionGrad = fac.createOMElement("BetaMicroexpansionGrad", omNs);
          elmBetaMicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmBetaMicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_STRAIN)) {
          // Creating element "k0StrainMic"
          OMElement elmk0StrainMic = fac.createOMElement("k0StrainMic", omNs);
          elmk0StrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN))));
          elmMaterial.addChild(elmk0StrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
          // Creating element "k0Curvature"
          OMElement elmk0Curvature = fac.createOMElement("k0Curvature", omNs);
          elmk0Curvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE))));
          elmMaterial.addChild(elmk0Curvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
          // Creating element "k0MicroexpansionGrad"
          OMElement elmk0MicroexpansionGrad = fac.createOMElement("k0MicroexpansionGrad", omNs);
          elmk0MicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmk0MicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_STRAIN)) {
          // Creating element "AlfaStrain"
          OMElement elmAlfaStrain = fac.createOMElement("AlfaStrain", omNs);
          elmAlfaStrain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN))));
          elmMaterial.addChild(elmAlfaStrain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_CURVATURE)) {
          // Creating element "AlfaCurvature"
          OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", omNs);
          elmAlfaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE))));
          elmMaterial.addChild(elmAlfaCurvature);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_STRAIN)) {
          // Creating element "BetaStrain"
          OMElement elmBetaStrain = fac.createOMElement("BetaStrain", omNs);
          elmBetaStrain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN))));
          elmMaterial.addChild(elmBetaStrain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_CURVATURE)) {
          // Creating element "BetaCurvature"
          OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", omNs);
          elmBetaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE))));
          elmMaterial.addChild(elmBetaCurvature);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_STRAIN)) {
          // Creating element "k0Strain"
          OMElement elmk0Strain = fac.createOMElement("k0Strain", omNs);
          elmk0Strain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN))));
          elmMaterial.addChild(elmk0Strain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_CURVATURE)) {
          // Creating element "k0Curvature"
          OMElement elmk0Curvature = fac.createOMElement("k0Curvature", omNs);
          elmk0Curvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE))));
          elmMaterial.addChild(elmk0Curvature);
        }

        if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_T)) {
          OMElement elmMatPar = fac.createOMElement("at", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_T)) {
          OMElement elmMatPar = fac.createOMElement("bt", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_T)) {
          OMElement elmMatPar = fac.createOMElement("kat", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_C)) {
          OMElement elmMatPar = fac.createOMElement("ac", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_C)) {
          OMElement elmMatPar = fac.createOMElement("bc", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_C)) {
          OMElement elmMatPar = fac.createOMElement("kac", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_0)) {
          OMElement elmMatPar = fac.createOMElement("ft0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_0)) {
          OMElement elmMatPar = fac.createOMElement("fc0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_E)) {
          OMElement elmMatPar = fac.createOMElement("fte", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_E))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_E)) {
          OMElement elmMatPar = fac.createOMElement("fce", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_E))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_T_0)) {
          OMElement elmMatPar = fac.createOMElement("Dt0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_T_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_C_0)) {
          OMElement elmMatPar = fac.createOMElement("Dc0", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_C_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_T)) {
          OMElement elmMatPar = fac.createOMElement("ct", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_C)) {
          OMElement elmMatPar = fac.createOMElement("cc", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_T)) {
          OMElement elmMatPar = fac.createOMElement("btht", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_C)) {
          OMElement elmMatPar = fac.createOMElement("bthc", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_R)) {
          OMElement elmMatPar = fac.createOMElement("CONSTANT_R", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_R))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_S)) {
          OMElement elmMatPar = fac.createOMElement("CONSTANT_S", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_S))));
          elmMaterial.addChild(elmMatPar);
        }

     

        
        if (material.getMaterialValues().containsKey(DeVreeMaterial.K_R)) {
          OMElement elmMatPar = fac.createOMElement("Kr", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DeVreeMaterial.K_R))));
          elmMaterial.addChild(elmMatPar);
        }

        if (material.getMaterialValues().containsKey(MazarsMisesDruckerPragerMaterial.K)) {
          OMElement elmMatPar = fac.createOMElement("K", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMisesDruckerPragerMaterial.K))));
          elmMaterial.addChild(elmMatPar);
        }
        
        //Phase-field start
        
        if (material.getMaterialValues().containsKey(PhaseFieldGeneralMaterial.LENGTH_SCALE)) {
          OMElement elmMatPar = fac.createOMElement("LENGTH_SCALE", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PhaseFieldMaterial.LENGTH_SCALE))));
          elmMaterial.addChild(elmMatPar);
        }
        
        if (material instanceof PhaseFieldGeneralMaterial) {
          OMElement elmMatPar = fac.createOMElement("GeometricCrackFunction", omNs);
          
          OMElement elmMatParValues = fac.createOMElement("GCFClass", omNs);
          elmMatParValues.addChild(fac.createOMText(((PhaseFieldGeneralMaterial) material).getAlpha().getClass().getSimpleName()));
          elmMatPar.addChild(elmMatParValues);
          
          if (((PhaseFieldGeneralMaterial) material).getAlpha().getGeoCrackFuncValues().size() > 0) {
            GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) material).getAlpha();
            Iterator<String> itr = alpha.getGeoCrackFuncValues().keySet().iterator();
            while (itr.hasNext()) {
              String gKey = itr.next();
              elmMatParValues = fac.createOMElement(gKey, omNs);
              elmMatParValues.addChild(fac.createOMText(String.valueOf(alpha.getGeoCrackFuncValues().get(gKey))));
              elmMatPar.addChild(elmMatParValues);
            }
          }
          
          elmMaterial.addChild(elmMatPar);
        }
        
        if (material instanceof PhaseFieldGeneralMaterial) {
          OMElement elmMatPar = fac.createOMElement("EnergeticDegradationFunction", omNs);
          
          OMElement elmMatParValues = fac.createOMElement("EDFClass", omNs);
          elmMatParValues.addChild(fac.createOMText(((PhaseFieldGeneralMaterial) material).getG().getClass().getSimpleName()));
          elmMatPar.addChild(elmMatParValues);
          
          if (((PhaseFieldGeneralMaterial) material).getG().getEnergDegFuncValues().size() > 0) {
            EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) material).getG();
            Iterator<String> itr = g.getEnergDegFuncValues().keySet().iterator();
            while (itr.hasNext()) {
              String gKey = itr.next();
              elmMatParValues = fac.createOMElement(gKey, omNs);
              elmMatParValues.addChild(fac.createOMText(String.valueOf(g.getEnergDegFuncValues().get(gKey))));
              elmMatPar.addChild(elmMatParValues);
            }
          }         
          
          elmMaterial.addChild(elmMatPar);
        }
        if (material instanceof VonMisesPhaseField) {
          OMElement elmMatPar = fac.createOMElement("PlasticEnergeticDegradationFunction", omNs);
          elmMatPar.addChild(fac.createOMText(((VonMisesPhaseField) material).getGp().getClass().getSimpleName()));
          elmMaterial.addChild(elmMatPar);
        }
        
        if (material.getMaterialValues().containsKey(PhaseFieldGeneralMaterial.FRACTURE_ENERGY)) {
          OMElement elmMatPar = fac.createOMElement("FractureEnergy", omNs);
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY))));
          elmMaterial.addChild(elmMatPar);
        }
        
        //Phase-field end

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.E2)) {
          // Creating element "E2"
          OMElement elmE2 = fac.createOMElement("E2", omNs);
          elmE2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.E2))));
          elmMaterial.addChild(elmE2);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.D_0_II)) {
          // Creating element "D_0_II"
          OMElement elmD0Ii = fac.createOMElement("D_0_II", omNs);
          elmD0Ii.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.D_0_II))));
          elmMaterial.addChild(elmD0Ii);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.T_U)) {
          // Creating element "tu"
          OMElement elmTu = fac.createOMElement("tu", omNs);
          elmTu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.T_U))));
          elmMaterial.addChild(elmTu);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.GF_S)) {
          // Creating element "Gf_s"
          OMElement elmGfs = fac.createOMElement("Gf_s", omNs);
          elmGfs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.GF_S))));
          elmMaterial.addChild(elmGfs);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.ALPHA)) {
          // Creating element "alpha"
          OMElement elmAlpha = fac.createOMElement("alpha", omNs);
          elmAlpha.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA))));
          elmMaterial.addChild(elmAlpha);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.SP1)) {
          // Creating element "sp1"
          OMElement elmSP1 = fac.createOMElement("sp1", omNs);
          elmSP1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.SP1))));
          elmMaterial.addChild(elmSP1);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T_R1)) {
          // Creating element "Ftr1"
          OMElement elmFtr1 = fac.createOMElement("Ftr1", omNs);
          elmFtr1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T_R1))));
          elmMaterial.addChild(elmFtr1);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T_R3)) {
          // Creating element "Ftr3"
          OMElement elmFtr3 = fac.createOMElement("Ftr3", omNs);
          elmFtr3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T_R3))));
          elmMaterial.addChild(elmFtr3);
        }

        if (material.getMaterialValues().containsKey(Concrete.L_C_S)) {
          // Creating element "lcs"
          OMElement elmLCs = fac.createOMElement("lcs", omNs);
          elmLCs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.L_C_S))));
          elmMaterial.addChild(elmLCs);
        }

        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.FRACTURE_ENERGY)) {
          // Creating element "FractureEnergy"
          OMElement elmFractureEnergy = fac.createOMElement("FractureEnergy", omNs);
          elmFractureEnergy.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY))));
          elmMaterial.addChild(elmFractureEnergy);
        }

        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS)) {
          // Creating element "InitialCrackShearStiffness"
          OMElement elmInitialCrackShearStiffness = fac.createOMElement("InitialCrackShearStiffness", omNs);
          elmInitialCrackShearStiffness.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS))));
          elmMaterial.addChild(elmInitialCrackShearStiffness);
        }
        
       if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS)) {
          // Creating element "IntermediateCrackShearStiffness"
          OMElement elmIntermediateCrackShearStiffness = fac.createOMElement("IntermediateCrackShearStiffness", omNs);
          elmIntermediateCrackShearStiffness.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.INTERMEDIATE_CRACK_SHEAR_STIFFNESS))));
          elmMaterial.addChild(elmIntermediateCrackShearStiffness);
        }
        
        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.CRITICAL_OPENING)) {
          // Creating element "CriticalOpening"
          OMElement elmCriticalOpening = fac.createOMElement("CriticalOpening", omNs);
          elmCriticalOpening.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING))));
          elmMaterial.addChild(elmCriticalOpening);
        }
        
        // Micromorphic linear elastic isotropic material parameters
        
        if (material.getMaterialValues().containsKey(MaterialKeys.LAMBDA)) {
          OMElement elmLambda = fac.createOMElement("Lambda", omNs);
          elmLambda.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.LAMBDA))));
          elmMaterial.addChild(elmLambda);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.MU)) {
          OMElement elmMu = fac.createOMElement("Mu", omNs);
          elmMu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.MU))));
          elmMaterial.addChild(elmMu);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.KAPPA)) {
          OMElement elmKappa = fac.createOMElement("Kappa", omNs);
          elmKappa.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.KAPPA))));
          elmMaterial.addChild(elmKappa);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.NU)) {
          OMElement elmNu = fac.createOMElement("Nu", omNs);
          elmNu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.NU))));
          elmMaterial.addChild(elmNu);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.SIGMA)) {
          OMElement elmSigma = fac.createOMElement("Sigma", omNs);
          elmSigma.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.SIGMA))));
          elmMaterial.addChild(elmSigma);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU)) {
          OMElement elmTau = fac.createOMElement("Tau", omNs);
          elmTau.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU))));
          elmMaterial.addChild(elmTau);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.ETA)) {
          OMElement elmEta = fac.createOMElement("Eta", omNs);
          elmEta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.ETA))));
          elmMaterial.addChild(elmEta);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_1)) {
          OMElement elmTau1 = fac.createOMElement("Tau_1", omNs);
          elmTau1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_1))));
          elmMaterial.addChild(elmTau1);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_2)) {
          OMElement elmTau2 = fac.createOMElement("Tau_2", omNs);
          elmTau2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_2))));
          elmMaterial.addChild(elmTau2);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_3)) {
          OMElement elmTau3 = fac.createOMElement("Tau_3", omNs);
          elmTau3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_3))));
          elmMaterial.addChild(elmTau3);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_4)) {
          OMElement elmTau4 = fac.createOMElement("Tau_4", omNs);
          elmTau4.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_4))));
          elmMaterial.addChild(elmTau4);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_5)) {
          OMElement elmTau5 = fac.createOMElement("Tau_5", omNs);
          elmTau5.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_5))));
          elmMaterial.addChild(elmTau5);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_6)) {
          OMElement elmTau6 = fac.createOMElement("Tau_6", omNs);
          elmTau6.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_6))));
          elmMaterial.addChild(elmTau6);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_7)) {
          OMElement elmTau7 = fac.createOMElement("Tau_7", omNs);
          elmTau7.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_7))));
          elmMaterial.addChild(elmTau7);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_8)) {
          OMElement elmTau8 = fac.createOMElement("Tau_8", omNs);
          elmTau8.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_8))));
          elmMaterial.addChild(elmTau8);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_9)) {
          OMElement elmTau9 = fac.createOMElement("Tau_9", omNs);
          elmTau9.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_9))));
          elmMaterial.addChild(elmTau9);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_10)) {
          OMElement elmTau10 = fac.createOMElement("Tau_10", omNs);
          elmTau10.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_10))));
          elmMaterial.addChild(elmTau10);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.TAU_11)) {
          OMElement elmTau11 = fac.createOMElement("Tau_11", omNs);
          elmTau11.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.TAU_11))));
          elmMaterial.addChild(elmTau11);
        }
        
        if (material.getMaterialValues().containsKey(MaterialKeys.L_CH)) {
          OMElement elmLch = fac.createOMElement("l_ch", omNs);
          elmLch.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MaterialKeys.L_CH))));
          elmMaterial.addChild(elmLch);
        }
        
        if (material.getMicrocontinuumGeometry() != null) {
          OMElement elmMicrocontinuum = fac.createOMElement("Microcontinuum", omNs);
          elmMicrocontinuum.addChild(fac.createOMText(material.getMicrocontinuumGeometry()));
          elmMaterial.addChild(elmMicrocontinuum);
        }
        
        // End of micromorphic linear elastic isotropic material parameters

        // if (material instanceof MomentCurvatureMaterial) {
        // OMElement elmTagBondLawX = fac.createOMElement("BondLawX",
        // omNs);
        // elmTagBondLawX.addAttribute("class", "" + ((BondMaterial)
        // material).getLawX().getClass().getSimpleName(), null);
        // elmMaterial.addChild(elmTagBondLawX);
        // BondLaw bondLawX = ((BondMaterial) material).getLawX();
        // fillFileFromBondLaw(elmTagBondLawX, bondLawX);
        //
        // OMElement elmMCLaw = fac.createOMElement("MomentCurvatureLaw",
        // omNs);
        // elmMCLaw.addAttribute("class", "" + ((MomentCurvatureMaterial)
        // material).getLawEA().getClass().getSimpleName(), null);
        // elmMaterial.addChild(elmMCLaw);
        //
        // BondLaw bondLawX = ((BondMaterial) material).getLawX();
        // fillFileFromBondLaw(elmTagBondLawX, bondLawX);
        //
        // InelasticLaw inelasticLaw = ((LemaitreMaterial)
        // material).getInelasticLaw();
        // fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        // }

      }

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from Material!");
    }

  }

  
  /**
   * This Method fill a xml file with nodes output data.
   */
  public void fillFileFromNodes() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      // All the objects which will be serializes are referenced here
      Node node;

      // ***NODES TREE***

      // Creating element "NodeList"
      OMElement elmNodeList = fac.createOMElement("NodeList", omNs);
      elmModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = setup.getModelInsane().getInsaneNodeList().listIterator();
      
      while (nodes.hasNext()) {
        node = nodes.next();

        int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

        ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
        for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
          positionsOfInterest.add(i);
        }

        OMElement elmNode = fac.createOMElement("Node", omNs);
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", omNs);
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", omNs);
        elmNode.addChild(elmNodeValues);

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", omNs);
          StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          positionsOfInterest.clear();
          for (int i = 0; i < spvDofLabels.getSize(); i++) {
            if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM") || !spvDofLabels.getPointValue(i).contains("crackGrowthByGFEM")) {
              positionsOfInterest.add(i);
            }
          }
          numberOfDegreesOfFreedom = positionsOfInterest.size();
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmLabels.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          
          //Additional Dof for PhaseField Staggered constitutive model
          if (node.nodeValuesContainsKey(Node.ADDITIONAL_DOF_LABELS)) {
            for (int i = 0; i < node.getNodeValues(Node.ADDITIONAL_DOF_LABELS).getSize(); i++) {
              elmLabels.addChild(fac.createOMText(" "));
              elmLabels.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.ADDITIONAL_DOF_LABELS).getStringPointValue(i))));
              positionsOfInterest.add(positionsOfInterest.get(positionsOfInterest.size() - 1) + i + 1);
            }
            numberOfDegreesOfFreedom = positionsOfInterest.size();
          }
          
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", omNs);
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmRestraints.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }      
          elmNodeValues.addChild(elmRestraints);
        }
        
        if (node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
          OMElement elmMasterSlaveDofs = fac.createOMElement("MasterDOFs", omNs);
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMasterSlaveDofs.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMasterSlaveDofs.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMasterSlaveDofs);
        }



        // Creating elements "EnrichmentType"
        if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          OMElement elmEnrichmentType = fac.createOMElement("EnrichmentType", omNs);
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          ArrayList<EnrichmentType> auxEnrich = new ArrayList<EnrichmentType>();
          for (int i = 0; i < enrich.size(); i++) {
            if (!(enrich.get(i) instanceof DiscontinuousEnrichment)) {
              auxEnrich.add(enrich.get(i));
            }
          }
          for (int i = 0; i < auxEnrich.size(); i++) {
            elmEnrichmentType.addChild(fac.createOMText(String.valueOf(auxEnrich.get(i).getLabel())));
            if (i != auxEnrich.size() - 1) {
              elmEnrichmentType.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmEnrichmentType);
        }

      } // End of creating element "Node"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from nodes input data!");
    }
  }

  public void fillFileFromElementsInputData() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here

      Element elm;

      // ***ELEMENTS TREE***

      // Creating element "ElementList"
      OMElement elmElementList = fac.createOMElement("ElementList", omNs);
      elmModel.addChild(elmElementList);
      
      // Creating elements "Element"
      ListIterator<Element> elms = this.getSetup().getModelInsane().getInaneElementList().listIterator();
      while (elms.hasNext()) {

        elm = elms.next();
        OMElement elmElement = fac.createOMElement("Element", omNs);
        if (elm instanceof FrameElement) {
          String auxShape = elm.getShape().getClass().getSimpleName();
          elmElement.addAttribute("class", "" + elm.getClass().getSimpleName() + "." + auxShape, null);
        } else {
          String auxShape = elm.getShape().getClass().getSimpleName();
          String auxElm = elm.getClass().getSimpleName();
          String s = elm.getClass().getSuperclass().getSimpleName() + "." + auxElm + "." + auxShape;
          elmElement.addAttribute("class", "" + s, null);
        }

        elmElement.addAttribute("label", "" + elm.getLabel(), null);
        if (elm.getInfo() != null) {
          elmElement.addAttribute("info", "" + elm.getInfo(), null);
        }
        elmElementList.addChild(elmElement);

        // Creating element "Incidence"
        OMElement elmIncidence = fac.createOMElement("Incidence", omNs);
        ListIterator<ElementNode> elementNodes = elm.getIncidence().listIterator();
        while (elementNodes.hasNext()) {
          ElementNode en = elementNodes.next();
          elmIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
          if (elementNodes.hasNext()) {
            elmIncidence.addChild(fac.createOMText(" "));
          }
          elmElement.addChild(elmIncidence);
        }

        // Creating element "AnalysisModel"
        OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", omNs);
        elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
        elmElement.addChild(elmElementAnalysisModel);

        // Creating DOM element "IntegrationOrder"
        if (elm instanceof ParametricElement) {
          int[] io = ((ParametricElement) elm).getIntegrationOrder();
          if (io[0] != 0) {
            OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", omNs);
            for (int i = 0; i < io.length; i++) {
              elmIntegOrder.addChild(fac.createOMText(String.valueOf(io[i])));
              if (i != io.length - 1) {
                elmIntegOrder.addChild(fac.createOMText(" "));
              }
            }
            elmElement.addChild(elmIntegOrder);
          }
        }

        if (!(elm.getConstitutiveModel() == null)) {
          // Creating element "ConstitutiveModel"
          OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", omNs);
          elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
          elmElement.addChild(elmElementConstitutiveModel);
        }

        // Creating element "ElementNodeValues"
        OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", omNs);
        boolean existsElementNodeValues = false;
        Iterator<ElementNode> enIter = elm.getIncidence().iterator();
        while (enIter.hasNext()) {
          ElementNode en = enIter.next();

          // Creating element "Liberations"
          if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
            existsElementNodeValues = true;
            OMElement elmLiberations = fac.createOMElement("Liberations", omNs);
            elmLiberations.addAttribute("node", "" + en.getLabel(), null);
            PointValues pv = en.getElementNodeValues(ElementNode.LIBERATIONS);
            for (int i = 0; i < pv.getSize(); i++) {
              elmLiberations.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
              if (i != pv.getSize() - 1) {
                elmLiberations.addChild(fac.createOMText(" "));
              }
            }
            elmNodeValues.addChild(elmLiberations);
          }

          // Creating element "ElmPreDisplacements"
          if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
            existsElementNodeValues = true;
            OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", omNs);
            elmElmPreDispl.addAttribute("node", "" + en.getLabel(), null);
            PointValues pv = en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE);
            for (int i = 0; i < pv.getSize(); i++) {
              elmElmPreDispl.addChild(fac.createOMText(String.valueOf(pv.getDoublePointValue(i))));
              if (i != pv.getSize() - 1) {
                elmElmPreDispl.addChild(fac.createOMText(" "));
              }
            }
            elmNodeValues.addChild(elmElmPreDispl);
          }

        }
        if (existsElementNodeValues) {
          elmElement.addChild(elmNodeValues);
        }

        // Creating element "TractionPrescribed"
        OMElement elmTractionPrescribed = fac.createOMElement("TractionPrescribed", omNs);
        boolean existsTractionPrescribed = false;
        Iterator<ElementNode> enTpIter = elm.getIncidence().iterator();
        while (enTpIter.hasNext()) {
          ElementNode en = enTpIter.next();

          // Creating element "ElmBemNode"
          if (en.elementNodeValuesContainsKey(ElementNode.TRACTION_PRESCRIBED)) {
            existsTractionPrescribed = true;
            OMElement elmBemNodeTractionPrescribed = fac.createOMElement("ElmBemNode", omNs);
            elmBemNodeTractionPrescribed.addAttribute("BemNode", "" + en.getLabel(), null);
            PointValues pv = en.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED);
            for (int i = 0; i < pv.getSize(); i++) {
              elmBemNodeTractionPrescribed.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
              if (i != pv.getSize() - 1) {
                elmBemNodeTractionPrescribed.addChild(fac.createOMText(" "));
              }
            }
            elmTractionPrescribed.addChild(elmBemNodeTractionPrescribed);
          }
        }
        if (existsTractionPrescribed) {
          elmElement.addChild(elmTractionPrescribed);
        }

        // Creating element "ElmDegenerations"
        OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", omNs);
        elmElmDegenerations.addChild(fac.createOMText(elm.getDegenerations().get(0).getOriginalLabel()));
        elmElement.addChild(elmElmDegenerations);
      }
      // End of creating elements "Element"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from elements input data!");
    }
  }
  
  /**
   * This Method fill a xml file with loadings data.
   */
  public void fillFileFromLoadings() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here
      ArrayList<NodeLoad> loadList = setup.getModelInsane().getLoadList();
      Iterator<NodeLoad> ite = loadList.iterator();
      

      
      // ***LOADINGLIST TREE***

      // Creating element "LoadingList"
      OMElement elmLoadingList = fac.createOMElement("LoadingList", omNs);
      root.addChild(elmLoadingList);
      
      // Creating element "Loading"
      OMElement elmLoading = fac.createOMElement("Loading", omNs);
      elmLoading.addAttribute("label", "" + "Carregamento 1", null);
      elmLoadingList.addChild(elmLoading);
      
      // Creating DOM element "NodeLoad"
      int ndf = 2;
      
      while (ite.hasNext()) {
        NodeLoad load = ite.next();
        OMElement elmNodeLoad = fac.createOMElement("NodeLoad", omNs);
        elmNodeLoad.addAttribute("node", "" + load.getNode().getLabelToString(), null);
        
        ArrayList<Double> carga = new ArrayList<>();
        StringTokenizer tokenizer = new StringTokenizer(load.getLoad(), " ");
        
        while (tokenizer.hasMoreElements()) {
            carga.add(Double.parseDouble(tokenizer.nextToken()));
        }

        for (int i = 0; i < ndf; i++) {
          elmNodeLoad.addChild(fac.createOMText(String.valueOf(fmt.format(carga.get(i)))));
          if (i != ndf - 1) {
            elmNodeLoad.addChild(fac.createOMText(" "));
          }
        }
        
        //nodeLoad.setAttribute("node", load.getNode().getLabelToString());
        //nodeLoad.setTextContent(load.getLoad());
        //loading.appendChild(nodeLoad);
        elmLoading.addChild(elmNodeLoad);
        
      }

      

      // ***SCALARFUNCTIONS TREE***

      // Creating element "ScalarFunctions"
      OMElement elmScalarFunctions = fac.createOMElement("ScalarFunctions", omNs);
      root.addChild(elmScalarFunctions);
      
      fmt.applyPattern("0.000E00");
      
      // Creating element "ScalarFunction"
      OMElement elmScalarFunction = fac.createOMElement("ScalarFunction", omNs);
      elmScalarFunction.addAttribute("label", "" + "Function-1.0", null);
      elmScalarFunction.addAttribute("type", "ConstantFunction", null);


       OMElement elmAmplitude = fac.createOMElement("Amplitude", omNs);
       elmAmplitude.addChild(fac.createOMText(String.valueOf(fmt.format(1.000E00))));
       elmScalarFunction.addChild(elmAmplitude);
       elmScalarFunctions.addChild(elmScalarFunction);
      

      // ***LOADCOMBINATIONS TREE***

      // Creating element "LoadCombinations"
      OMElement elmLoadCombinations = fac.createOMElement("LoadCombinations", omNs);
      root.addChild(elmLoadCombinations);
      
      OMElement elmLoadCombination = fac.createOMElement("LoadCombination", omNs);
      elmLoadCombination.addAttribute("label", "" + "LoadCombination1", null);
      elmLoadCombinations.addChild(elmLoadCombination);
      
      OMElement elmLoadCase = fac.createOMElement("LoadCase", omNs);
      
      elmLoadCase.addAttribute("inc", "" + "true", null);
      elmLoadCase.addAttribute("loading", "" + "Carregamento 1", null);
      elmLoadCase.addAttribute("scalarFunction", "" + "Function-1.0", null);
      elmLoadCombination.addChild(elmLoadCase);
      

      // End of creating elements "LoadCombination"

      docOutput = root;

    } catch (Exception e) {
      System.out.println("Fill file from Loadings");
    }
  }
}

