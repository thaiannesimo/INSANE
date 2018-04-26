package br.ufmg.dees.insane.solution.globallocal.localsetuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Plate;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.CcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.NcsQuadrilateral;
import br.ufmg.dees.insane.model.femmodel.shape.NcsTriangular;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;

public class LocalProblemParser {

  private AnalysisModel analysisModel = new PlaneStress();
  private ProblemDriver problemDriver = new GFemParametric();
  private Material material;
  private Degeneration degeneration;
  private ConstitutiveModel constitutiveModel;
  private String label;

  private Shape shape;
  private CcsUnidimensional ccsUnidimensionalShape;
  private NcsUnidimensional ncsUnidimensionalShape;
  private NcsTriangular ncsTriangularShape;
  private NcsQuadrilateral ncsQuadrilateralShape;

  /**
   * Default constructor.
   */
  public LocalProblemParser() {

    this.setAnalysisModel(analysisModel);

    this.setConstitutiveModel(constitutiveModel);
    this.setCcsUnidimensionalShape(ccsUnidimensionalShape);
    this.setConstitutiveModel(constitutiveModel);
    this.setDegeneration(degeneration);
    this.setLabel(label);
    this.setMaterial(material);
    this.setNcsQuadrilateralShape(ncsQuadrilateralShape);
    this.setNcsTriangularShape(ncsTriangularShape);
    this.setNcsUnidimensionalShape(ncsUnidimensionalShape);
    this.setProblemDriver(problemDriver);
    this.setShape(ccsUnidimensionalShape);

  }

  /**
   * Builds the GFEM local model.
   * 
   * @param dataStructure The HEDS of the local model.
   * @return A local Model.
   */
  public GFemModel buildFemModel(HalfEdgeDataStructure dataStructure) {

    AnalysisModel am = new PlaneStress();
    this.setAnalysisModel(am);

    // Problem Driver
    ProblemDriver pd = new GFemParametric();
    this.setProblemDriver(pd);

    Material mat = Material.createInstance("LinearElasticIsotropic");
    mat.setLabel("mat");
    mat.setMaterialValues(Material.ELASTICITY, 20000);
    mat.setMaterialValues(Material.POISSON, 0.2);
    this.setMaterial(mat);

    // Degenerations
    PrescribedDegeneration deg = new PrescribedDegeneration();
    deg.setThickness(1.0);
    deg.setMaterial(mat);
    this.setDegeneration(deg);

    FemLoading load = new FemLoading();
    load.setLabel("L1");

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    GFemModel model = new GFemModel();

    model.add(this.getDegeneration());

    model.add(this.getConstitutiveModel());
    model.add(this.getMaterial());

    // the FEM Model label
    model.setLabel(this.getLabel());

    // the analysis model
    model.setGlobalAnalysisModel(this.getAnalysisModel());
    model.add(this.getAnalysisModel());

    // the problem driver
    model.setProblemDriver(this.getProblemDriver());

    model.add(lcomb);
    model.add(sf);
    model.add(load);

    // the materials

    // the degeneration

    // the constitutive models

    // the shapes

    // creating the nodes
    ArrayList<String> dofLabels = this.getAnalysisModel().getDofLabels().getPointValue();
    for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
      Vertex vertex = dataStructure.getVerticesList().get(i);
      Node node = new Node();

      node.setLabel(vertex.getId());
      node.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());

      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(vertex.getCoords());

      for (int j = 0; j < dofLabels.size(); j++) {
        try {
          restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dofLabels.get(j)));
        } catch (NullPointerException e) {
          restraints.addPointValue(false);
        }

        try {
          preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dofLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacements.addPointValue(0.0);
        }

      }

      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.DOF_LABELS, dofLabels);

      node.setAngle(0.0);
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
      element.setAnalysisModel(this.getAnalysisModel());
      element.setProblemDriver(this.getProblemDriver());
      if (element instanceof Triangular) {
        element.setShape(this.getNcsTriangularShape());
        int integrationOrder = 2;
        int[] io = new int[3];
        io[0] = integrationOrder;
        io[1] = integrationOrder;
        io[2] = 0;

        element.setIntegrationOrder(io);

      } else {
        element.setShape(this.getNcsQuadrilateralShape());

        int integrationOrder = 4;
        int[] io = new int[3];
        io[0] = integrationOrder;
        io[1] = 0;
        io[2] = 0;

        element.setIntegrationOrder(io);
      }
      element.setConstitutiveModel(this.getConstitutiveModel());
      element.addDegeneration(this.getDegeneration());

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

        elementNode.setAngle(0.0);
        list.add(elementNode);
      }

      element.setIncidence(list);
      model.add(element);
    }

    return model;
  }

  /**
   * Returns the rotation matrix.
   * 
   * @param cN the matrix
   * @return the matrix
   */
  public IMatrix getEdgeRotationMatrix(IMatrix cN) {
    return ((Plate) this.getAnalysisModel()).getEdgeRotationMatrix(cN);
  }

  public AnalysisModel getAnalysisModel() {
    return analysisModel;
  }

  public void setAnalysisModel(AnalysisModel analysisModel) {
    this.analysisModel = analysisModel;
  }

  public ProblemDriver getProblemDriver() {
    return problemDriver;
  }

  public void setProblemDriver(ProblemDriver problemDriver) {
    this.problemDriver = problemDriver;
  }

  public Material getMaterial() {
    return material;
  }

  public void setMaterial(Material material) {
    this.material = material;
  }

  public Degeneration getDegeneration() {
    return degeneration;
  }

  public void setDegeneration(Degeneration degeneration) {
    this.degeneration = degeneration;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public Shape getShape() {
    return shape;
  }

  public void setShape(Shape shape) {
    this.shape = shape;
  }

  public CcsUnidimensional getCcsUnidimensionalShape() {
    return ccsUnidimensionalShape;
  }

  public void setCcsUnidimensionalShape(CcsUnidimensional ccsUnidimensionalShape) {
    this.ccsUnidimensionalShape = ccsUnidimensionalShape;
  }

  public NcsUnidimensional getNcsUnidimensionalShape() {
    return ncsUnidimensionalShape;
  }

  public void setNcsUnidimensionalShape(NcsUnidimensional ncsUnidimensionalShape) {
    this.ncsUnidimensionalShape = ncsUnidimensionalShape;
  }

  public NcsTriangular getNcsTriangularShape() {
    return ncsTriangularShape;
  }

  public void setNcsTriangularShape(NcsTriangular ncsTriangularShape) {
    this.ncsTriangularShape = ncsTriangularShape;
  }

  public NcsQuadrilateral getNcsQuadrilateralShape() {
    return ncsQuadrilateralShape;
  }

  public void setNcsQuadrilateralShape(NcsQuadrilateral ncsQuadrilateralShape) {
    this.ncsQuadrilateralShape = ncsQuadrilateralShape;
  }

  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  public String getLabel() {
    return label;
  }

}
