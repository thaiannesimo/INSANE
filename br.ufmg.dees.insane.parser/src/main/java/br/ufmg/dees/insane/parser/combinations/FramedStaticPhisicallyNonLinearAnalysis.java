/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.parser.combinations;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.EulerPoint;
import br.ufmg.dees.insane.continuouspointmodel.TimoPoint;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.OnePointConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FEMLoading;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.shape.HermiteL2;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.L4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativestrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativestrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.WorkControl;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.geometricproperties.DomainDiscretizedGeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.IGeometricPoint;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IVolume;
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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * A class to combine the numerical core classes resulting in a framed static
 * non linear analysis.
 * 
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 18/05/2010
 */
public class FramedStaticPhisicallyNonLinearAnalysis extends Combinable implements Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  private HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap;
  private ContinuousPointModel continuousPointModel;

  /**
   * Constructor default.
   */
  public FramedStaticPhisicallyNonLinearAnalysis() {

  }

  /**
   * Constructs a Framed Static Phisically Non Linear Analysis and assigns the
   * chosen analysis model.
   * 
   * @param analysisModelLabel the label of the chosen analysis model
   */
  public FramedStaticPhisicallyNonLinearAnalysis(String analysisModelLabel) {
    this.setAnalysisModel(analysisModelLabel);

    this.setDegenerationsDataStructureMap(new HashMap<String, HalfEdgeDataStructure>());
    super.setMaterialsMap(new HashMap<String, Material>());
    super.setDegenerationsMap(new HashMap<String, Degeneration>());
    this.setConstitutiveModel(new OnePointConstModel());

    this.addMaterial("Material", "ConcreteEC2", this.getValidMaterialMap("ConcreteEC2"));
    HalfEdgeDataStructure data = new HalfEdgeDataStructure();
    Vertex v1 = new Vertex("v1", new IPoint3d(-1.0, -1.0, 0.0));
    Vertex v2 = new Vertex("v2", new IPoint3d(1.0, -1.0, 0.0));
    Vertex v3 = new Vertex("v3", new IPoint3d(-1.0, 1.0, 0.0));
    Vertex v4 = new Vertex("v4", new IPoint3d(1.0, 1.0, 0.0));

    LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    verticesList.add(v1);
    verticesList.add(v2);
    verticesList.add(v3);
    verticesList.add(v4);
    data.setVerticesList(verticesList);

    LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();
    Edge e1 = new Edge(v1, v2);
    Edge e2 = new Edge(v2, v3);
    Edge e3 = new Edge(v3, v4);
    Edge e4 = new Edge(v4, v1);
    halfEdgeList.add(e1.getRightHalfEdge());
    halfEdgeList.add(e2.getRightHalfEdge());
    halfEdgeList.add(e3.getLeftHalfEdge());
    halfEdgeList.add(e4.getLeftHalfEdge());

    Loop loop = new Loop();
    loop.setHalfEdgeList(halfEdgeList);
    Face face = new Face("", loop);
    face.setValue("point", new IPoint3d(0.0, 0.0, 0.0));
    face.setValue("dx", 2.0);
    face.setValue("dy", 2.0);
    face.setValue("dz", 2.0);
    face.setValue("materialLabel", "Material");
    LinkedList<Face> fList = new LinkedList<Face>();
    fList.add(face);
    data.setFacesList(fList);
    this.addDegeneration("CrossSection", "CrossSection", data);

    super.setProblemDriver(new PhysicallyNonLinear());
    super.setLoadings(new ArrayList<Loading>());
    ArrayList<LoadCombination> combinationList = new ArrayList<LoadCombination>();
    LoadCombination loadCombination = new LoadCombination("LoadCombination1");
    combinationList.add(loadCombination);
    super.setLoadCombinations(combinationList);
    super.setLoadCases(new ArrayList<LoadCase>());
  }

  /**
   * @return the label of this class.
   */
  public String getLabel() {
    return "Framed Static Phisically Non-Linear Analysis";
  }

  /**
   * A method to set the analysis model.
   * 
   * @param s the AnalysisModel label
   */
  public void setAnalysisModel(String s) {
    super.setAnalysisModel(s);

    if (this.getAnalysisModel() instanceof EulerSpaceFrame) {
      continuousPointModel = new EulerPoint();
    } else if (this.getAnalysisModel() instanceof TimoshenkoSpaceFrame) {
      continuousPointModel = new TimoPoint();
    }
  }

  /** {@inheritDoc} */
  protected ArrayList<AnalysisModel> getValidAnalysisModelsFromINSANE() {
    ArrayList<AnalysisModel> anlModelList = new ArrayList<AnalysisModel>();
    anlModelList.add(new TimoshenkoSpaceFrame());
    anlModelList.add(new EulerSpaceFrame());

    return anlModelList;
  }

  /**
   * @return the analysis type list.
   */
  protected ArrayList<IterativeStrategy> getValidIterativeStrategyFromINSANE() {
    ArrayList<IterativeStrategy> iteStratList = new ArrayList<IterativeStrategy>();
    iteStratList.add(new LoadControl());
    iteStratList.add(new DisplacementControl());
    iteStratList.add(new GeneralizedDisplacementControl());
    iteStratList.add(new CilindricalArcLengthControl());
    iteStratList.add(new UpdateOrthogonalArcLengthControl());
    iteStratList.add(new InitialOrthogonalArcLengthControl());
    iteStratList.add(new OrthogonalResidueControl());
    iteStratList.add(new WorkControl());

    return iteStratList;
  }

  /**
   * @return the analysis type list.
   */
  public String[] getValidStepsFromINSANE() {
    String[] keys = new String[2];
    keys[0] = "StandardNewtonRaphson";
    keys[1] = "ModifiedNewtonRaphson";
    return keys;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.parser.combinations.Combinable#getStep(java.lang.String)
   * @param key string
   * @return step
   */
  protected Step getStep(String key) {
    if (key.equals("StandardNewtonRaphson")) {
      return new StandardNewtonRaphson();
    }
    if (key.equals("ModifiedNewtonRaphson")) {
      return new ModifiedNewtonRaphson();
    }
    return null;
  }

  /**
   * @return the analysis type list.
   */
  public String[] getSolutionValues() {
    StaticEquilibriumPath sol = new StaticEquilibriumPath();
    return sol.getKeys();
  }

  /**
   * @return the analysis type list.
   */
  public Solution getSolution() {
    IterativeStrategy[] is = new IterativeStrategy[1];
    is[0] = this.getIterativeStrategy(
        (String) this.getSolutionMap().get(StaticEquilibriumPath.ITERATIVE_STRATEGY));

    this.getSolutionMap().put(LoadControl.LOAD_FACTOR,
        Double.parseDouble((String) (this.getSolutionMap().get(LoadControl.LOAD_FACTOR))));

    if (is[0] instanceof DisplacementControl) {
      this.getSolutionMap().put(DisplacementControl.DIRECTION_CONTROL, Integer
          .parseInt((String) (this.getSolutionMap().get(DisplacementControl.DIRECTION_CONTROL))));
    }

    is[0].setIterativeStrategy(this.getSolutionMap());

    this.getSolutionMap().put(StaticEquilibriumPath.ITERATIVE_STRATEGY, is);

    Step step = this.getStep((String) this.getSolutionMap().get("STEP"));
    this.getSolutionMap().put(StaticEquilibriumPath.STEP, step);

    this.getSolutionMap().put(StaticEquilibriumPath.NUM_MAX_ITERATIONS, Integer
        .parseInt((String) (this.getSolutionMap().get(StaticEquilibriumPath.NUM_MAX_ITERATIONS))));
    this.getSolutionMap().put(StaticEquilibriumPath.NUM_MAX_STEPS, Integer
        .parseInt((String) (this.getSolutionMap().get(StaticEquilibriumPath.NUM_MAX_STEPS))));
    this.getSolutionMap().put(StaticEquilibriumPath.CONVERGENCE_TYPE, Byte
        .parseByte((String) (this.getSolutionMap().get(StaticEquilibriumPath.CONVERGENCE_TYPE))));
    this.getSolutionMap().put(StaticEquilibriumPath.TOLERANCE,
        Double.parseDouble((String) (this.getSolutionMap().get(StaticEquilibriumPath.TOLERANCE))));

    StaticEquilibriumPath sep = new StaticEquilibriumPath();
    sep.setStaticEquilibriumPath(this.getSolutionMap());
    return sep;
  }

  /**
   * @return the analysis type list.
   */
  public String getSolutionName() {
    return "StaticEquilibriumPath";
  }

  /** {@inheritDoc} */
  public void addMaterial(String label, String instance, HashMap<String, Double> map) {
    Material mat = Material.createInstance(instance);
    mat.setMaterialValues(map);
    super.getMaterialsMap().put(label, mat);
  }

  /** {@inheritDoc} */
  @Override
  protected ArrayList<Degeneration> getValidDegenerationsFromINSANE() {
    ArrayList<Degeneration> degenerationsList = new ArrayList<Degeneration>();
    degenerationsList.add(new CrossSection());

    return degenerationsList;
  }

  /**
   * @return the arraylist of degenerations.
   */
  public ArrayList<String> getValidDegenerationTypes() {
    ArrayList<Degeneration> degenerationList = this.getValidDegenerationsFromINSANE();
    ArrayList<String> m = new ArrayList<String>();
    for (int i = 0; i < degenerationList.size(); i++) {
      if (degenerationList.get(i) instanceof CrossSection) {
        m.add("CrossSection");
      }
    }
    return m;

  }

  /**
   * This method returns a hash map with the necessary values for a given
   * instance.
   * 
   * @param s the instance name
   * @return the material values
   */
  public Object getValidDegenerationMap(String s) {

    Degeneration deg = null;

    Object values = null;
    if (deg instanceof CrossSection) {
      values = deg.getMaterialPoints();
    }

    return values;
  }

  /**
   * Allows the degeneration creation.
   * 
   * @param label the degeneration's label.
   * @param instance the type.
   * @param values the degeneration's value.
   */

  @Override
  public void addDegeneration(String label, String instance, Object values) {

    if (instance.equals("CrossSection")) {
      CrossSection css = new CrossSection();
      css.setOriginalLabel(label);
      css.setLabel(label);

      ArrayList<MaterialPoint> matPoints = new ArrayList<MaterialPoint>();
      HalfEdgeDataStructure dataStructure = (HalfEdgeDataStructure) values;
      for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
        Face f = dataStructure.getFacesList().get(i);
        MaterialPoint matPoint = new MaterialPoint();
        matPoint.setLabel("MP-" + f.getId().trim());
        matPoint.setContinuousPointModel(continuousPointModel);
        matPoint.setCm(this.getConstitutiveModel());
        // matPoint.setCm(new OnePointConstModel());
        matPoint.setMaterial(this.getMaterialsMap().get(f.getValue("materialLabel")));
        matPoint.setPoint(new IPoint3d(((IPoint3d) f.getValue("point")).getZ(),
            ((IPoint3d) f.getValue("point")).getY(), ((IPoint3d) f.getValue("point")).getX()));
        matPoint.setVolume((Double) f.getValue("dz"), (Double) f.getValue("dy"),
            (Double) f.getValue("dx"));
        matPoints.add(matPoint);
      }

      css.setMaterialPoints(matPoints);

      this.getDegenerationsMap().put(label, css);
      this.degenerationsDataStructureMap.put(label, dataStructure);
    }

  }

  /**
   * Allows the degeneration creation.
   * 
   * @param data the data structure
   * @return the map
   */
  public HashMap<String, Double> getCrossSectionProperties(HalfEdgeDataStructure data) {

    ArrayList<IGeometricPoint> newGeoPoints = new ArrayList<IGeometricPoint>();

    for (int i = 0; i < data.getFacesList().size(); i++) {
      Face face = data.getFacesList().get(i);
      IPoint3d p = (IPoint3d) face.getValue("point");
      double dx = (Double) face.getValue("dx");
      double dy = (Double) face.getValue("dy");
      double dz = (Double) face.getValue("dz");

      IGeometricPoint newGeoP = new IGeometricPoint(new IPoint3d(-p.getZ(), p.getY(), -p.getX()),
          new IVolume(dz, dy, dx));

      newGeoPoints.add(newGeoP);

    }

    DomainDiscretizedGeometricProperties domainDiscretizedGeoProp = new DomainDiscretizedGeometricProperties(
        newGeoPoints);

    double a = domainDiscretizedGeoProp.getArea();
    double ix = domainDiscretizedGeoProp.getInertiaZ();
    double iy = domainDiscretizedGeoProp.getInertiaY();
    // double iz = domainDiscretizedGeoProp.getInertiaX();
    double fy = domainDiscretizedGeoProp.getFormFactorY();
    double fx = domainDiscretizedGeoProp.getFormFactorZ();

    double dA = (Double) data.getFacesList().get(0).getValue("dx")
        * (Double) data.getFacesList().get(0).getValue("dy");
    double auxQy = 0.0;
    double auxQx = 0.0;

    for (int i = 0; i < data.getFacesList().size(); i++) {
      double x = ((IPoint3d) data.getFacesList().get(i).getValue("point")).getX();
      double y = ((IPoint3d) data.getFacesList().get(i).getValue("point")).getY();

      auxQy += dA * x;
      auxQx += dA * y;

    }

    double xC = auxQy / a;
    double yC = auxQx / a;

    // Moment of inertia (xC, yC)
    // applying Parallel Axis Theorem... (iC = i - area * d * d)
    double iCX = ix - a * yC * yC;
    double iCY = iy - a * xC * xC;

    double iCXY = 0.0;

    for (int i = 0; i < data.getFacesList().size(); i++) {
      iCXY += dA * (((IPoint3d) data.getFacesList().get(i).getValue("point")).getX() - xC)
          * (((IPoint3d) data.getFacesList().get(i).getValue("point")).getY() - yC);
    }

    System.out.println("Icxy: discrete " + iCXY);

    data.getVerticesList().get(0).setValue("PRODUCT_OF_INERTIA_YZ", iCXY);
    data.getVerticesList().get(0).setValue("INERTIA_y", iCY);
    data.getVerticesList().get(0).setValue("INERTIA_X", iCX + iCY);
    data.getVerticesList().get(0).setValue("INERTIA_Z", iCX);
    data.getVerticesList().get(0).setValue("AREA", iCX);
    data.getVerticesList().get(0).setValue("Centroid", new IPoint3d(xC, yC, 0.0));

    HashMap<String, Double> map = new HashMap<String, Double>();
    map.put("AREA", a);
    map.put("INERTIA_X", iCX + iCY);
    map.put("INERTIA_y", iCY);
    map.put("INERTIA_Z", iCX);
    map.put("HEIGHT", 0.0);
    map.put("THICKNESS", 0.0);
    map.put("FORM_FACTOR_Y", fy);
    map.put("FORM_FACTOR_Z", fx);

    return map;
  }

  /**
   * This method returns an object with the existing degeneration values.
   * 
   * @param key the material's name
   * @return the map with the materials values
   */
  public HashMap<String, Double> getDegenerationValues(String key) {
    HashMap<String, Double> map = new HashMap<String, Double>();
    if (this.getDegenerationsMap().keySet().contains(key)) {
      if (this.getDegenerationsMap().get(key) instanceof PrescribedDegeneration) {
        map = this.getDegenerationsMap().get(key).getDegenerationValues();

      } else {
        map = new HashMap<String, Double>();
        map.put("MATERIAL_POINTS", Double
            .parseDouble("" + this.getDegenerationsMap().get(key).getMaterialPoints().size()));
      }
    }

    return map;

  }

  /**
   * This method sets a degeneration value by receiving the degeneration's
   * label, the value's key and the value itself.
   * 
   * @param key the values's name
   * @param label the degeneration's label
   * @param value the value
   */
  public void setDegenerationValues(String label, String key, double value) {

  }

  /**
   * This method sets a material value by receiving the material's label, the
   * value's key and the value itself.
   * 
   * @param key the values's name
   * @param label the degeneration's label
   * @param value the value
   */
  public void setMaterialValues(String label, String key, double value) {
    this.getMaterialsMap().get(label).setMaterialValues(key, value);
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<String> getUsedMaterialsList() {
    ArrayList<String> usedMat = new ArrayList<String>();
    for (int i = 0; i < this.getDegenerationsMap().size(); i++) {
      Degeneration deg = this.getDegenerationsMap().get(i);

      if (deg instanceof CrossSection) {
        for (int j = 0; j < deg.getMaterialPoints().size(); j++) {
          usedMat.add(this.getMaterialKey(deg.getMaterialPoints().get(j).getMaterial()));
        }
      } else if (deg instanceof PrescribedDegeneration) {

        usedMat.add(this.getMaterialKey(deg.getMaterial()));
      }
    }

    return usedMat;
  }

  /**
   * Gets the material of a prescribed degeneration.
   * 
   * @param deg the degeneration's label
   * @return mat the material's label
   */
  @Override
  public String getMaterialOfDegeneration(String deg) {
    Degeneration degeneretion = this.getDegenerationsMap().get(deg);
    String mat = "";
    if (degeneretion instanceof CrossSection) {

      mat = this.getMaterialKey(degeneretion.getMaterialPoints().get(0).getMaterial());

    }

    return mat;
  }

  /**
   * Gets the material of a prescribed degeneration.
   * 
   * @param dataStructure the data structure
   * @return femModel
   */
  public FemModel buildFemModel(HalfEdgeDataStructure dataStructure) {
    ArrayList<String> dOFLabels = super.getAnalysisModelDOFLabels().getPointValue();

    FemModel model = new FemModel();

    // the FEM Model label
    model.setLabel(dataStructure.getId());

    // the analysis model
    model.setGlobalAnalysisModel(this.getAnalysisModel());
    model.add(this.getAnalysisModel());
    model.add(continuousPointModel);
    model.add(this.getConstitutiveModel());

    // the problem driver
    model.setProblemDriver(this.getProblemDriver());

    // the materials

    // the degeneration

    // the constitutive models

    // the shapes

    // creating the nodes
    for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
      Vertex vertex = dataStructure.getVerticesList().get(i);
      Node node = new Node();

      node.setLabel(vertex.getId());
      node.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());

      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(vertex.getCoords());

      DoublePointValues mass = new DoublePointValues();
      mass.setPoint(vertex.getCoords());

      DoublePointValues springs = new DoublePointValues();
      springs.setPoint(vertex.getCoords());

      for (int j = 0; j < dOFLabels.size(); j++) {
        try {
          restraints.addPointValue((Boolean) vertex.getValue("RESTRAINT-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          restraints.addPointValue(false);
        }

        try {
          preDisplacements
              .addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacements.addPointValue(0.0);
        }

        try {
          mass.addPointValue((Double) vertex.getValue("MASS-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          mass.addPointValue(0.0);
        }

        try {
          springs.addPointValue((Double) vertex.getValue("SPRING-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          springs.addPointValue(0.0);
        }
      }

      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
      node.setNodeValues(Node.COEFFICIENTS_C, springs);
      node.setNodeValues(Node.COEFFICIENTS_A, mass);

      /*****************************************/
      node.setAngle(0.0);
      /*****************************************/

      model.add(node);
    }

    // creating the elements
    for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
      Edge edge = dataStructure.getEdgesList().get(i);
      Bar element = new Bar();

      element.setLabel(edge.getId());
      element.setAnalysisModel(super.getAnalysisModel());
      element.setMyProblemDriver(super.getProblemDriver());
      /*****************************************/

      element.setShape(this.getValidShapesFromINSANE().get(0));

      /*****************************************/
      // element.setConstitutiveModel(((Degeneration)
      // super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getMaterial().getConstitutiveModels().get(0));
      element.addDegeneration(
          (Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")));

      /*****************************************/
      if (!model.getDegenerationsList().contains(
          (Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")))) {
        model.add((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")));
      }

      if (!model.getMaterialsList()
          .contains(((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")))
              .getMaterial())) {
        model.add(((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")))
            .getMaterial());
      }

      if (!model.getConstitutiveModelsList()
          .contains(((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")))
              .getMaterial().getConstitutiveModels().get(0))) {
        model.add(((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")))
            .getMaterial().getConstitutiveModels().get(0));
      }
      /*****************************************/

      ArrayList<ElementNode> list = new ArrayList<ElementNode>();

      // initial incidence node
      ElementNode enStart = new ElementNode();
      enStart.setNode(model.getNode(edge.getVStart().getId()));

      BooleanPointValues releasesI = new BooleanPointValues();
      releasesI.setPoint(edge.getVStart().getCoords());

      DoublePointValues preDisplacementsI = new DoublePointValues();
      preDisplacementsI.setPoint(edge.getVStart().getCoords());

      // final incidence node
      ElementNode enEnd = new ElementNode();
      enEnd.setNode(model.getNode(edge.getVEnd().getId()));

      BooleanPointValues releasesF = new BooleanPointValues();
      releasesF.setPoint(edge.getVEnd().getCoords());

      DoublePointValues preDisplacementsF = new DoublePointValues();
      preDisplacementsF.setPoint(edge.getVStart().getCoords());

      for (int j = 0; j < dOFLabels.size(); j++) {
        try {
          releasesI.addPointValue((Boolean) edge.getValue("RELEASE-" + dOFLabels.get(j) + "-I"));
        } catch (NullPointerException e) {
          releasesI.addPointValue(false);
        }

        try {
          releasesF.addPointValue((Boolean) edge.getValue("RELEASE-" + dOFLabels.get(j) + "-F"));
        } catch (NullPointerException e) {
          releasesF.addPointValue(false);
        }

        try {
          preDisplacementsI.addPointValue(
              (Double) edge.getVStart().getValue("PREDISPLACEMENT-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacementsI.addPointValue(0.0);
        }

        try {
          preDisplacementsF.addPointValue(
              (Double) edge.getVEnd().getValue("PREDISPLACEMENT-" + dOFLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacementsF.addPointValue(0.0);
        }
      }

      enStart.setNodeValues(ElementNode.LIBERATIONS, releasesI);
      enEnd.setNodeValues(ElementNode.LIBERATIONS, releasesF);

      enStart.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacementsI);
      enEnd.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacementsF);

      /*****************************************/
      enStart.setAngle(0.0);
      enEnd.setAngle(0.0);
      /*****************************************/

      list.add(enStart);
      list.add(enEnd);

      element.setIncidence(list);

      model.add(element);
    }

    // setting the Loadings list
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

      // the point loads and element line loads
      ArrayList<String> keysPLoad = new ArrayList<String>();
      keysPLoad.addAll(loading.getElementLoads().keySet());
      HashMap<Element, ArrayList<PointLoad>> mapPLoad = new HashMap<Element, ArrayList<PointLoad>>();
      HashMap<Element, ArrayList<ElementLoad>> mapLLoad = new HashMap<Element, ArrayList<ElementLoad>>();

      for (int j = 0; j < keysPLoad.size(); j++) {
        ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));

        ArrayList<PointLoad> pointLoads = new ArrayList<PointLoad>();
        ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();

        for (int k = 0; k < domainLoads.size(); k++) {
          if (domainLoads.get(k) instanceof DomainPontualLoad) {
            PointLoad pl = new PointLoad();
            pl.setCoord(domainLoads.get(k).getList().get(0).getCoord());
            pl.setLoad(domainLoads.get(k).getList().get(0).getLoads());

            pointLoads.add(pl);
          } else if (domainLoads.get(k) instanceof DomainLineLoad) {
            ElementLoad el = new ElementLineLoad();

            PointLoad pl1 = new PointLoad();
            pl1.setCoord(domainLoads.get(k).getList().get(0).getCoord());
            pl1.setLoad(domainLoads.get(k).getList().get(0).getLoads());

            PointLoad pl2 = new PointLoad();
            pl2.setCoord(domainLoads.get(k).getList().get(1).getCoord());
            pl2.setLoad(domainLoads.get(k).getList().get(1).getLoads());

            ((ElementLineLoad) el).add(pl1);
            ((ElementLineLoad) el).add(pl2);
            ((ElementLineLoad) el).initShape();

            elementLoads.add(el);
          }
        }
        mapPLoad.put(model.getElement(keysPLoad.get(j)), pointLoads);
        mapLLoad.put(model.getElement(keysPLoad.get(j)), elementLoads);
      }

      newLoading.setElmPointLoads(mapPLoad);
      newLoading.setElmLineLoads(mapLLoad);

      // adding the Initial Equivalent Nodal Forces
      ArrayList<String> keysIniEq = new ArrayList<String>();
      keysIniEq.addAll(loading.getInitialEquivalentNodalLoads().keySet());
      ArrayList<InitialEquivalentNodalLoad> arrayIniEq = new ArrayList<InitialEquivalentNodalLoad>();

      for (int j = 0; j < loading.getInitialEquivalentNodalLoads().keySet().size(); j++) {

        if (keysIniEq.get(j).split("-")[1].trim().equals("-I")) {

          InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();

          iniEqLoad.setElement(model.getElement(keysIniEq.get(j).split("-")[1].trim()));
          iniEqLoad.setNodeLabel((model.getElement(keysIniEq.get(j).split("-")[1].trim()))
              .getIncidence().get(0).getLabel());
          iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));

          arrayIniEq.add(iniEqLoad);

        } else if (keysIniEq.get(j).split("-")[1].trim().equals("-F")) {

          InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();

          iniEqLoad.setElement(model.getElement(keysIniEq.get(j).split("-")[1].trim()));
          iniEqLoad.setNodeLabel((model.getElement(keysIniEq.get(j).split("-")[1].trim()))
              .getIncidence().get(1).getLabel());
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
        newLoadCase.setIsIncremental(loadCase.isIncremental());
        newLoadCase.setScalarFunction(loadCase.getScalarFunction());

        model.add(loadCase.getScalarFunction());

        newLoadComb.add(newLoadCase);
      }

      model.add(newLoadComb);
    }

    return model;
  }

  /**
   * Verifies if everything is ok with the model information. a) Element without
   * section b) Section without material c) Section with null inertia d) Section
   * without alpha (if there is a temperature change) e) Section without height
   * (if there is a temperature change) f) Load combination without load cases
   * g) No load combinations
   * 
   * @param dataStructure the Half Edge Data Structure to verify
   * @return message The error message.
   */
  public String verifyDataConsistency(HalfEdgeDataStructure dataStructure) {
    int a = 0;
    int b = 0;
    int c = 0;
    int d = 0;
    int e = 0;
    int f = 0;
    int g = 0;

    ArrayList<String> edgesWithTemp = new ArrayList<String>();

    for (int j = 0; j < this.getLoadings().size(); j++) {
      Loading l = this.getLoadings().get(j);
      ArrayList<String> list = new ArrayList<String>();
      list.addAll(l.getTemperature().keySet());
      for (int k = 0; k < list.size(); k++) {
        if ((l.getTemperature().get(list.get(k)).getDoublePointValue(0) != 0.0)
            || (l.getTemperature().get(list.get(k)).getDoublePointValue(0) != 0.0)
            || (l.getTemperature().get(list.get(k)).getDoublePointValue(0) != 0.0)) {

          edgesWithTemp.add(list.get(k));

        }
      }
    }

    if (super.getLoadCombinations().size() == 0) {
      g++;
    } else {
      for (int i = 0; i < super.getLoadCombinations().size(); i++) {
        if (super.getLoadCombinations().get(i).getLoadCasesList().size() == 0) {
          f++;
        }
      }
    }

    String msg = "";

    if (a == 1) {
      msg += "There is an element without a cross section.\n";
    } else if (a > 1) {
      msg += "There are elements without cross section.\n";
    }

    if (b == 1) {
      msg += "There is a cross section without a material.\n";
    } else if (b > 1) {
      msg += "There are cross sections without material.\n";
    }

    if (c == 1) {
      msg += "There is a cross section with a null inertia.\n";
    } else if (c > 1) {
      msg += "There are cross sections with null inertia.\n";
    }

    if (d == 1) {
      msg += "The thermal coefficient for a material is null (and it is necessary).\n";
    } else if (d > 1) {
      msg += "The thermal coefficients for some materials are null (and they are necessary).\n";
    }

    if (e == 1) {
      msg += "The height of a cross section is null (and it is necessary).\n";
    } else if (e > 1) {
      msg += "The heights of some cross sections are null (and they are necessary).\n";
    }

    if (f == 1) {
      msg += "There is a load combination without load cases.\n";
    } else if (f > 1) {
      msg += "There are load combinations without load cases.\n";
    }

    if (g != 0) {
      msg += "There are no load combinations to analyse.\n";
    }

    return msg;
  }

  /**
   * @return the degenerationsDataStructureMap
   */
  public HashMap<String, HalfEdgeDataStructure> getDegenerationsDataStructureMap() {
    return degenerationsDataStructureMap;
  }

  /**
   * @param degenerationsDataStructureMap the degenerationsDataStructureMap to
   *          set
   */
  public void setDegenerationsDataStructureMap(
      HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap) {
    this.degenerationsDataStructureMap = degenerationsDataStructureMap;
  }

  @Override
  public void setMaterialAtDegeneration(String label, String instance, String mat) {
    // TODO Auto-generated method stub

  }

  /**
   * @return the continuousPointModel
   */
  public ContinuousPointModel getContinuousPointModel() {
    return continuousPointModel;
  }

  /**
   * @param continuousPointModel the continuousPointModel to set
   */
  public void setContinuousPointModel(ContinuousPointModel continuousPointModel) {
    this.continuousPointModel = continuousPointModel;
  }

  @Override
  protected ArrayList<Shape> getValidShapesFromINSANE() {
    ArrayList<Shape> list = new ArrayList<Shape>();
    if (this.getAnalysisModel() instanceof EulerSpaceFrame) {
      list.add(new HermiteL2());
    } else if (this.getAnalysisModel() instanceof TimoshenkoSpaceFrame) {
      list.add(new L2());
      list.add(new L3());
      list.add(new L4());
    }
    return list;
  }
}
