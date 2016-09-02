
package br.ufmg.dees.insane.parser.combinations;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FEMLoading;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.DomainAreaLoad;
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.statistics.distributionfunction.BellDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.ConstantDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;
import br.ufmg.dees.insane.util.statistics.distributionfunction.GaussianDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.LinearDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.StepDistribution;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

@SuppressWarnings("serial")
public class NonLocalStaticAnalysis extends PlaneStaticAnalysis implements Serializable {

  public DistributionFunction function;

  /* The keys of the applicable constitutive models */

  /**
   * Constructor default.
   */
  public NonLocalStaticAnalysis() {

  }

  /**
   * Constructs a NonLocalStaticAnalysis() By FEM or GFEM and assigns the chosen
   * analysis model.
   * 
   * @param analysisModelLabel the label of the chosen analysis model
   */
  public NonLocalStaticAnalysis(String analysisModelLabel) {
    this.setAnalysisModel(analysisModelLabel);

    this.setConstitutiveModel(null);
    super.setMaterialsMap(new HashMap<String, Material>());
    super.setDegenerationsMap(new HashMap<String, Degeneration>());
    super.setEnrichmentMap(new HashMap<String, EnrichmentType>());
    super.setDiscontinuityMap(new HashMap<String, LinkedList<Vertex>>());
    // Setting the default Degeneration
    this.addDegeneration("Section", "PrescribedDegeneration",
        this.getValidDegenerationMap("PrescribedDegeneration"));
    // setting problemDriver
    super.setProblemDriver(null);
    // // setting loading
    this.setLoadings(new ArrayList<Loading>());
    ArrayList<LoadCombination> combinationList = new ArrayList<LoadCombination>();
    LoadCombination loadCombination = new LoadCombination("LoadCombination1");
    combinationList.add(loadCombination);
    this.setLoadCombinations(combinationList);
    this.setLoadCases(new ArrayList<LoadCase>());

  }

  /**
   * @return the label of this class.
   */
  public String getLabel() {
    return "Non Local Static Analysis";
  }

  // public DistributionFunction createFunction(String functionlabel) {
  // function = DistributionFunction.createInstance(functionlabel);
  // return function;
  // }

  public DistributionFunction InitFunctions(String label) {
    if (GaussianDistribution.class.getSimpleName().equals(label)) {
      function = new GaussianDistribution();
    } else if (StepDistribution.class.getSimpleName().equals(label)) {
      function = new StepDistribution();
    } else if (ConstantDistribution.class.getSimpleName().equals(label)) {
      function = new ConstantDistribution();
    } else if (LinearDistribution.class.getSimpleName().equals(label)) {
      function = new LinearDistribution();
    } else if (BellDistribution.class.getSimpleName().equals(label)) {
      function = new BellDistribution();
    }
    return function;
  }

  /** {@inheritDoc} */
  protected ArrayList<AnalysisModel> getValidAnalysisModelsFromINSANE() {
    ArrayList<AnalysisModel> anlModelList = new ArrayList<AnalysisModel>();
    anlModelList.add(new PlaneStress());
    anlModelList.add(new PlaneStrain());
    anlModelList.add(new Axisymmetric());
    return anlModelList;
  }

  /** {@inheritDoc} */
  // array de strings com os nomes das funcoes
  public String[] getStaticDistributionFunctions() {
    String[] functionslabel = new String[6];
    for (int i = 0; i < DistributionFunction.getInstanciables().size(); i++) {
      functionslabel[i] = DistributionFunction.getInstanciables().get(i).getClass().getSimpleName();
    }
    return functionslabel;
  }

  /** {@inheritDoc} */
  public String[] getConstitutiveModelTypes() {
    // renumerar
    String[] types = new String[9];
    types[0] = PlaneStaticAnalysis.LINEAR_ANALYSIS;
    types[1] = PlaneStaticAnalysis.SLFICM_MAZARS;
    types[2] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_DEVREE;
    types[3] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE;
    types[4] = PlaneStaticAnalysis.SLFICM_MAZARS_LEMAITRE;
    types[5] = PlaneStaticAnalysis.SLFICM_SIMO_JU;
    types[6] = PlaneStaticAnalysis.SLFICM_JU;
    types[7] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS;
    types[8] = PlaneStaticAnalysis.SLFOCM_SO_DAMAGE_DEBORST;

    // types[8] = PlaneStaticAnalysis.SLFICM_IFI_DAMAGE;
    // types[1] = PlaneStaticAnalysis.FIXED_SMEARED_CRACKING;
    // types[2] = PlaneStaticAnalysis.ROTATING_SMEARED_CRACKING;
    // types[12] = PlaneStaticAnalysis.SLFEPCM_LEMAITRE;
    // types[13] = PlaneStaticAnalysis.SLFOCM_PLASTICITY_VONMISES;
    // types[14] = PlaneStaticAnalysis.SLFEPCM_MIX_HARDENING_VONMISES;
    // types[15] = PlaneStaticAnalysis.SLFEPCM_DRUCKER_PRAGER;
    // types[16] = PlaneStaticAnalysis.SLFEPCM_RANKINE;
    // types[17] = PlaneStaticAnalysis.MLFOCM_THEMODYNAMICAL_FORCE_DAMAGE;
    // types[18] = PlaneStaticAnalysis.SLFOCM_PSEUDO_RANKINE;
    // types[19] = PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DAMAGE_MODEL;
    // types[20] =
    // PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DEVIATORIC_DAMAGE_MODEL;
    return types;
  }
  // public void setConstitutiveModelLabel(String constitutiveModelLabel) {
  //
  // super.setConstitutiveModelLabel(constitutiveModelLabel);
  //
  // this.getMaterialsMap().clear();
  //
  // ArrayList<String> aux = new ArrayList<String>();
  //
  // aux = this.getDegenerationsKeys();
  //
  // for (int i = 0; i < aux.size(); i++) {
  // if (this.getDegenerationsMap().get(aux.get(i)) instanceof
  // PrescribedDegeneration) {
  // ((PrescribedDegeneration)
  // this.getDegenerationsMap().get(aux.get(i))).setMaterial(null);
  // }
  // }
  //
  // String text = null;
  //
  // if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.LINEAR_ANALYSIS))
  // {
  // text = LinearElasticConstModel.class.getSimpleName();
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  //
  // this.addMaterial("Material", "LinearElasticIsotropic",
  // this.getValidMaterialMap("LinearElasticIsotropic"));
  //
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS))
  // {
  // text = "SLFICM_Mazars";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "MazarsDamage",
  // this.getValidMaterialMap("MazarsDamage"));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_DEVREE))
  // {
  // text = "SLFICM_SIDamage_DeVree";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "DeVreeMaterial",
  // this.getValidMaterialMap("DeVreeMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE))
  // {
  // text = "SLFICM_SIDamage_LemaitreChaboche";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "LemaitreChabocheMaterial",
  // this.getValidMaterialMap("LemaitreChabocheMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_LEMAITRE))
  // {
  // text = "SLFICM_MazarsLemaitre";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "MazarsLemaitreMaterial",
  // this.getValidMaterialMap("MazarsLemaitreMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU))
  // {
  // text = "SLFICM_SimoJu";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "SimoJuMaterial",
  // this.getValidMaterialMap("SimoJuMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_JU))
  // {
  // text = "SLFICM_Ju";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "JuMaterial",
  // this.getValidMaterialMap("JuMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS))
  // {
  // text = "SLFICM_SIDamage_Mazars";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "MazarsMaterial",
  // this.getValidMaterialMap("MazarsMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // } else if
  // (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_SO_DAMAGE_DEBORST))
  // {
  // text = "SLFOCM_SODamage_DeBorst";
  //
  // this.setConstitutiveModel(ConstitutiveModel.createInstance(text,
  // this.getAnalysisModelLabel()));
  //
  // //setting the default Material
  // this.addMaterial("Material", "DeBorstMaterial",
  // this.getValidMaterialMap("DeBorstMaterial"));
  // this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawExponential.DESCRIPTION,
  // InelasticLaw.getParameters(DamageLawExponential.DESCRIPTION)));
  //
  // //setting the default Material at default Degeneration
  // this.setMaterialAtDegeneration("Section", "PrescribedDegeneration",
  // "Material");
  //
  // }
  //
  // }

  /**
   * Builder of the finite element model.
   * 
   * @param dataStructure the data structure
   * @return femModel
   */
  public NonLocalFemModel buildFemModel(HalfEdgeDataStructure dataStructure) {
    NonLocalFemModel model;
    ArrayList<String> dOFLabels = super.getAnalysisModelDOFLabels().getPointValue();

    // the constitutive models
    String text = null;
    if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.LINEAR_ANALYSIS)) {
      text = LinearElasticConstModel.class.getSimpleName();
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS)) {
      text = "SLFICM_NonLocal_Mazars";
    } else if (this.getConstitutiveModelLabel()
        .equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_DEVREE)) {
      text = "SLFICM_NonLocal_SIDamage_DeVree";
    } else if (this.getConstitutiveModelLabel()
        .equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE)) {
      text = "SLFICM_NonLocal_SIDamage_LemaitreChaboche";
    } else if (this.getConstitutiveModelLabel()
        .equals(PlaneStaticAnalysis.SLFICM_MAZARS_LEMAITRE)) {
      text = "SLFICM_NonLocal_MazarsLemaitre";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU)) {
      text = "SLFICM_NonLocal_SimoJu";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_JU)) {
      text = "SLFICM_NonLocal_Ju";
    } else if (this.getConstitutiveModelLabel()
        .equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS)) {
      text = "SLFICM_NonLocal_SIDamage_Mazars";
    } else if (this.getConstitutiveModelLabel()
        .equals(PlaneStaticAnalysis.SLFOCM_SO_DAMAGE_DEBORST)) {
      text = "SLFOCM_NonLocal_SODamage_DeBorst";
    }

    this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

    // The model
    model = new NonLocalFemModel();

    // the Model label
    model.setLabel(dataStructure.getId());
    model.setDistributionFunction(this.function);
    // setting problemDriver
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel) {
      super.setProblemDriver(new Parametric());
    } else {
      super.setProblemDriver(new PhysicallyNonLinear());
    }
    model.setProblemDriver(this.getProblemDriver());

    // the analysis model
    model.setGlobalAnalysisModel(this.getAnalysisModel());
    model.add(this.getAnalysisModel());

    // Convertendo HEDS em FEM Model

    // creating the nodes
    for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
      Vertex vertex = dataStructure.getVerticesList().get(i);
      Node node = new Node();

      node.setLabel(vertex.getId());
      node.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());

      DoublePointValues springs = new DoublePointValues();
      springs.setPoint(vertex.getCoords());

      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(vertex.getCoords());

      for (int j = 0; j < dOFLabels.size(); j++) {
        try {
          restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          restraints.addPointValue(false);
        }

        try {
          springs.addPointValue((Double) vertex.getValue("SPRING-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          springs.addPointValue(0.0);
        }

        try {
          preDisplacements
              .addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacements.addPointValue(0.0);
        }

      }

      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.COEFFICIENTS_C, springs);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);

      /*****************************************/
      node.setAngle(0.0);
      /*****************************************/

      model.add(node);
    }

    // creating the elements
    ArrayList<Vertex> incidence = new ArrayList<Vertex>();

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      Face face = dataStructure.getFacesList().get(i);
      ParametricElement element = null;

      if (face.getLoopList().get(0).getHalfEdgeList().size() == 3) {
        element = new Triangular();
      } else {
        element = new Quadrilateral();
      }

      element.setLabel(face.getId());
      element.setAnalysisModel(super.getAnalysisModel());
      element.setProblemDriver(super.getProblemDriver());
      /*****************************************/
      if (element instanceof Triangular) {
        element.setShape(super.getNCSTriangularShape());
      } else {
        element.setShape(super.getNCSQuadrilateralShape());
      }
      /*****************************************/
      element.setConstitutiveModel(super.getConstitutiveModel());
      element.addDegeneration(
          (Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));

      /*****************************************/
      if (!model.getDegenerationsList().contains(
          (Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")))) {
        model.add((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));
      }

      if (!model.getMaterialsList()
          .contains(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")))
              .getMaterial())) {
        model.add(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")))
            .getMaterial());
      }

      if (!model.getConstitutiveModelsList().contains(super.getConstitutiveModel())) {
        model.add(super.getConstitutiveModel());
      }
      /*****************************************/
      incidence.clear();
      HalfEdge halfEdge;
      for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++) {
        halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(j);
        incidence.add(halfEdge.getVertex());
        incidence.addAll(halfEdge.getInternalVertices());
      }
      incidence.addAll(face.getInternalVertices());

      ArrayList<ElementNode> list = new ArrayList<ElementNode>();
      for (int j = 0; j < incidence.size(); j++) {
        ElementNode elementNode = new ElementNode();
        elementNode.setNode(model.getNode(incidence.get(j).getId()));

        DoublePointValues preDisplacements = new DoublePointValues();
        preDisplacements.setPoint(incidence.get(j).getCoords());

        for (int k = 0; k < dOFLabels.size(); k++) {
          try {
            preDisplacements.addPointValue(
                (Double) incidence.get(j).getValue("PREDISPLACEMENT-" + dOFLabels.get(k)));
          } catch (NullPointerException e) {
            preDisplacements.addPointValue(0.0);
          }
        }

        elementNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacements);

        /*****************************************/
        elementNode.setAngle(0.0);
        /*****************************************/

        list.add(elementNode);
      }

      element.setIncidence(list);
      model.add(element);
    }
    for (int i = 0; i < this.getLoadings().size(); i++) {
      Loading loading = this.getLoadings().get(i);
      FEMLoading newLoading = new FEMLoading();

      newLoading.setLabel(loading.getId());

      // the nodal loads
      ArrayList<String> keysNodal = new ArrayList<String>();
      keysNodal.addAll(loading.getNodalLoads().keySet());
      HashMap<Node, PointValues> mapNodal = new HashMap<Node, PointValues>();
      for (int j = 0; j < loading.getNodalLoads().keySet().size(); j++) {
        mapNodal.put(model.getNode(keysNodal.get(j)),
            loading.getNodalLoads().get(keysNodal.get(j)));
      }

      newLoading.setNodalValues(mapNodal);

      // the point loads and line loads on the edges of the element and
      // the area loads on the face of the element
      ArrayList<String> keysPLoad = new ArrayList<String>();
      keysPLoad.addAll(loading.getElementLoads().keySet());
      HashMap<Element, ArrayList<PointLoad>> mapPLoad = new HashMap<Element, ArrayList<PointLoad>>();
      HashMap<Element, ArrayList<ElementLoad>> mapLLoad = new HashMap<Element, ArrayList<ElementLoad>>();
      HashMap<Element, ArrayList<ElementLoad>> mapALoad = new HashMap<Element, ArrayList<ElementLoad>>();

      for (int j = 0; j < keysPLoad.size(); j++) {

        if (!(keysPLoad.get(j).startsWith("E"))) {

          Edge edge = null;

          for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
            if (keysPLoad.get(j).equals(dataStructure.getEdgesList().get(k).getId())) {
              edge = dataStructure.getEdgesList().get(k);
            }
          }

          double[][] m = {
              { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(),
                  edge.getVStart().getCoords().getZ() },
              { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(),
                  edge.getVEnd().getCoords().getZ() } };
          IMatrix matrix = new IMatrix(m);
          IMatrix rot = this.getEdgeRotationMatrix(matrix);
          IMatrix rotation = new IMatrix(rot.getMatrix());
          rotation.transpose();

          ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));

          ArrayList<PointLoad> pointLoads = new ArrayList<PointLoad>();
          ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();

          for (int k = 0; k < domainLoads.size(); k++) {
            if (domainLoads.get(k) instanceof DomainPontualLoad) {
              IPoint3d p = domainLoads.get(k).getList().get(0).getCoord();
              IVector pVector = p.toVector();
              IVector temp = new IVector(pVector.getSize());
              temp.mul(rotation, pVector);

              PointLoad pl = new PointLoad();
              pl.setCoord(edge.getVStart().getCoords().getX() + temp.getElement(0),
                  edge.getVStart().getCoords().getY() + temp.getElement(1),
                  edge.getVStart().getCoords().getZ() + temp.getElement(2));
              pl.setLoad(domainLoads.get(k).getList().get(0).getLoads());

              pointLoads.add(pl);
            } else if (domainLoads.get(k) instanceof DomainLineLoad) {
              IPoint3d p1 = domainLoads.get(k).getList().get(0).getCoord();
              IVector p1Vector = p1.toVector();
              IVector temp1 = new IVector(p1Vector.getSize());
              temp1.mul(rotation, p1Vector);

              IPoint3d p2 = domainLoads.get(k).getList().get(1).getCoord();
              IVector p2Vector = p2.toVector();
              IVector temp2 = new IVector(p2Vector.getSize());
              temp2.mul(rotation, p2Vector);

              ElementLoad el = new ElementLineLoad();

              PointLoad pl1 = new PointLoad();
              pl1.setCoord(edge.getVStart().getCoords().getX() + temp1.getElement(0),
                  edge.getVStart().getCoords().getY() + temp1.getElement(1),
                  edge.getVStart().getCoords().getZ() + temp1.getElement(2));
              pl1.setLoad(domainLoads.get(k).getList().get(0).getLoads());

              PointLoad pl2 = new PointLoad();
              pl2.setCoord(edge.getVStart().getCoords().getX() + temp2.getElement(0),
                  edge.getVStart().getCoords().getY() + temp2.getElement(1),
                  edge.getVStart().getCoords().getZ() + temp2.getElement(2));
              pl2.setLoad(domainLoads.get(k).getList().get(1).getLoads());

              ((ElementLineLoad) el).add(pl1);
              ((ElementLineLoad) el).add(pl2);
              ((ElementLineLoad) el).initShape();

              elementLoads.add(el);
            }
          }

          String key = "";
          boolean found = false;

          for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
            for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0)
                .getHalfEdgeList().size(); l++) {
              if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l)
                  .getEdge().getId().equals(keysPLoad.get(j))) {
                key = dataStructure.getFacesList().get(k).getId();
                found = true;
                break;
              }
            }
            if (found) {
              break;
            }
          }

          if (!found) {
            key = keysPLoad.get(j);
          }

          if (!mapPLoad.containsKey(model.getElement(key))) {
            mapPLoad.put(model.getElement(key), pointLoads);
          } else {
            for (int k = 0; k < pointLoads.size(); k++) {
              mapPLoad.get(model.getElement(key)).add(pointLoads.get(k));
            }
          }
          if (!mapLLoad.containsKey(model.getElement(key))) {
            mapLLoad.put(model.getElement(key), elementLoads);
          } else {
            for (int k = 0; k < elementLoads.size(); k++) {
              mapLLoad.get(model.getElement(key)).add(elementLoads.get(k));
            }
          }
        } else {
          ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));

          ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();

          for (int k = 0; k < domainLoads.size(); k++) {
            if (domainLoads.get(k) instanceof DomainAreaLoad) {
              ElementLoad el = new ElementAreaLoad();

              for (int m = 0; m < domainLoads.get(k).getList().size(); m++) {
                PointLoad pli = new PointLoad();
                pli.setCoord(domainLoads.get(k).getList().get(m).getCoord());
                pli.setLoad(domainLoads.get(k).getList().get(m).getLoads());
                ((ElementAreaLoad) el).add(pli);
              }

              ((ElementAreaLoad) el).initShape();

              elementLoads.add(el);
            }
          }
          mapALoad.put(model.getElement(keysPLoad.get(j)), elementLoads);
        }

      }

      newLoading.setElmPointLoads(mapPLoad);
      newLoading.setElmLineLoads(mapLLoad);
      newLoading.setElmAreaLoads(mapALoad);

      // adding the Initial Equivalent Nodal Forces
      ArrayList<String> keysIniEq = new ArrayList<String>();
      keysIniEq.addAll(loading.getInitialEquivalentNodalLoads().keySet());
      ArrayList<InitialEquivalentNodalLoad> arrayIniEq = new ArrayList<InitialEquivalentNodalLoad>();

      for (int j = 0; j < loading.getInitialEquivalentNodalLoads().keySet().size(); j++) {

        if (keysIniEq.get(j).split("-")[1].trim().equals("I")) {

          InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();

          String key = "";
          boolean found = false;

          for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
            for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0)
                .getHalfEdgeList().size(); l++) {
              if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l)
                  .getEdge().getId().equals(keysIniEq.get(j).split("-")[0].trim())) {
                key = dataStructure.getFacesList().get(k).getId();
                found = true;
                break;
              }
            }
            if (found) {
              break;
            }
          }

          if (!found) {
            key = keysIniEq.get(j).split("-")[0].trim();
          }

          Edge edge = null;

          for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
            if (keysIniEq.get(j).split("-")[0].trim()
                .equals(dataStructure.getEdgesList().get(k).getId())) {
              edge = dataStructure.getEdgesList().get(k);
            }
          }

          iniEqLoad.setElement(model.getElement(key));
          iniEqLoad.setNodeLabel(edge.getVStart().getId());
          iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));

          arrayIniEq.add(iniEqLoad);

        } else if (keysIniEq.get(j).split("-")[1].trim().equals("F")) {

          InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();

          String key = "";
          boolean found = false;

          for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
            for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0)
                .getHalfEdgeList().size(); l++) {
              if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l)
                  .getEdge().getId().equals(keysIniEq.get(j).split("-")[0].trim())) {
                key = dataStructure.getFacesList().get(k).getId();
                found = true;
                break;
              }
            }
            if (found) {
              break;
            }
          }

          if (!found) {
            key = keysIniEq.get(j).split("-")[0].trim();
          }

          Edge edge = null;

          for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
            if (keysIniEq.get(j).split("-")[0].trim()
                .equals(dataStructure.getEdgesList().get(k).getId())) {
              edge = dataStructure.getEdgesList().get(k);
            }
          }

          iniEqLoad.setElement(model.getElement(key));
          iniEqLoad.setNodeLabel(edge.getVEnd().getId());
          iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));

          arrayIniEq.add(iniEqLoad);

        }
      }
      newLoading.setIniEqNodalLoad(arrayIniEq);

      // adding the temperature loads
      ArrayList<String> keysTemp = new ArrayList<String>();
      keysTemp.addAll(loading.getTemperature().keySet());

      for (int j = 0; j < loading.getTemperature().keySet().size(); j++) {

        DoublePointValues tempLoad = new DoublePointValues(
            loading.getTemperature().get(keysTemp.get(j)));

        newLoading.setElmThermalLoad(model.getElement(keysTemp.get(j)), tempLoad);

      }

      model.add(newLoading);
    }

    // setting the LoadCombinations list
    for (int i = 0; i < this.getLoadCombinations().size(); i++) {
      LoadCombination loadComb = this.getLoadCombinations().get(i);
      LoadCombination newLoadComb = new LoadCombination();

      newLoadComb.setLabel(loadComb.getLabel());

      for (int j = 0; j < loadComb.getLoadCasesList().size(); j++) {
        LoadCase loadCase = loadComb.getLoadCasesList().get(j);
        LoadCase newLoadCase = new LoadCase();

        newLoadCase.setLabel(loadCase.getLoading().getId());
        if (this.getConstitutiveModel() instanceof LinearElasticConstModel) {
          newLoadCase.setIsIncremental(false);
        } else {
          newLoadCase.setIsIncremental(loadCase.isIncremental());
        }
        newLoadCase.setScalarFunction(loadCase.getScalarFunction());

        model.add(loadCase.getScalarFunction());

        newLoadComb.add(newLoadCase);
      }

      model.add(newLoadComb);
    }

    return model;
  }

  public HashMap<String, Double> getFunctionsMap() {
    return this.function.getParametersMap();
  }

  public void setParameters(Double[] par) {
    this.function.setParameters(par);
  }

}
