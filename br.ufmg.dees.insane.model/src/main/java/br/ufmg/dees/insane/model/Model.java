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

package br.ufmg.dees.insane.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.modeldatamanager.LocalizationAnalysisDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

/**
 * Class representing Model.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2003
 */
public abstract class Model extends Observable {

  /** This Model's label. */
  private String label;

  /** This Model's Nodes list. */
  private final ArrayList<Node> nodes = new ArrayList<Node>();

  /** This Model's Elements list. */
  private final ArrayList<Element> elements = new ArrayList<Element>();

  /** This Model's AnalysisModel list. */
  private final ArrayList<AnalysisModel> analysisModels = new ArrayList<AnalysisModel>();

  /** This Model's ContinuousPointModel list. */
  private final ArrayList<ContinuousPointModel> continuousPointModels = new ArrayList<ContinuousPointModel>();

  /** This Model's Shapes list. */
  private final ArrayList<Shape> shapes = new ArrayList<Shape>();

  /** This Model's current loadCombination. */
  private String currentLoadCombination;

  /** This Model's loadCombination list. */
  private final ArrayList<LoadCombination> loadCombinations = new ArrayList<LoadCombination>();

  /** This Model's loading list. */
  private final ArrayList<FemLoading> loadings = new ArrayList<FemLoading>();

  /** This Model's scalarFunction list. */
  private final ArrayList<ScalarFunction> scalarFunctions = new ArrayList<ScalarFunction>();

  /** This Model's LocalizationDataManager. */
  private LocalizationAnalysisDataManager LocalizationDataManager;
  
  /** This Model's ProblemDriver. */
  private ProblemDriver probDriver;

  /** This Model's global AnalysisModel. */
  private AnalysisModel globalAnalysisModel;

  /** This Model's Degeneration list. */
  private final ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

  /** This Model's Materials list. */
  private final ArrayList<Material> materials = new ArrayList<Material>();

  /** This Model's ConstitutiveModel list. */
  private final ArrayList<ConstitutiveModel> constitutiveModels = new ArrayList<ConstitutiveModel>();
  
  /**
   * This Model's parameters for computing SIFs
   */
  private IPoint3d crackTipPoint;
  private double theta0;
  private boolean sifsComputationOn;

  /**
   * This Model's constraint imposition method, such Penalty Method and Lagrange Multipliers Method. Empty for Standard
   * FEM (Shape Functions with Kronecker Delta property).
   */
  private String constraintImpositionMethod = "";

  /** A Model's possible constraint imposition method. */
  public static final String PENALTY_METHOD = "PENALTY";

  /** A Model's possible constraint imposition method. */
  public static final String LAGRANGE_MULTIPLIERS = "LAGRANGE_MULTIPLIERS";

  /** A Model's possible constraint imposition method. */
  public static final String NITSCHE_METHOD = "NITSCHE";

  /** A Model's possible integration scheme. */
  public static final String SCNI = "SCNI";

  /** The Penalty Parameter to enforce boundary conditions by this method. */
  private double penaltyParameter = 0.0;

  /** The Integration Scheme adopted. Empty for Gauss Quadrature. */
  private String integrationScheme = "";

  /** This Model's Elements list for Triangulation. */
  private final ArrayList<Element> elementsToTriangulation = new ArrayList<Element>();

  /** Variable that warns if elements and nodes are indexed in its lists for faster search. */
  private boolean indexed;

  /**
   * Returns the integration scheme.
   * @return the integration scheme.
   */
  public String getIntegrationScheme() {
    return integrationScheme;
  }

  /**
   * Sets the integration scheme.
   * @param integrationScheme The integration scheme to set.
   */
  public void setIntegrationScheme(String integrationScheme) {
    this.integrationScheme = integrationScheme;
  }

  /**
   * Sets the list of triangular elements.
   * @param e the triangular element to set
   */
  public void setElementsToTriangulation(Element e) {
    this.elementsToTriangulation.add(e);
  }

  /**
   * Returns the list of triangular elements.
   * @return The list of triangular elements
   */
  public ArrayList<Element> getElementsToTriangulation() {
    return this.elementsToTriangulation;
  }

  /**
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label;.
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the constraintImpositionMethod.
   * @return the constraintImpositionMethod
   */
  public String getConstraintImpositionMethod() {
    return constraintImpositionMethod;
  }

  /**
   * Sets the constraintImpositionMethod;.
   * @param c The constraintImpositionMethod to set.
   */
  public void setConstraintImpositionMethod(String c) {
    this.constraintImpositionMethod = c;
  }

  /**
   * Returns the number of LoadCombinations of this Model.
   * @return The number of LoadCombinations of this Model.
   */
  public int getNumberOfLoadCombinations() {
    return (loadCombinations.size());
  }

  /**
   * Returns this Model's LoadCombinations list.
   * @return This Model's LoadCombinations list.
   */
  public ArrayList<LoadCombination> getLoadCombinationsList() {
    return (loadCombinations);
  }
  
  /**Return the boolean value of indexed flag.
   * @return 
   */
  public boolean isIndexed() {
    return indexed;
  }

  /**Sets the indexed flag.
   * @param indexed boolean value for the flag
   */
  public void setIndexed(boolean indexed) {
    this.indexed = indexed;
  }

  /**
   * Returns the LoadCombination with the specified label.
   * @param a The label of the desired LoadCombination.
   * @return The LoadCombination with the specified label.
   */
  public LoadCombination getLoadCombination(String a) {
    LoadCombination lc;
    ListIterator<LoadCombination> lcs = loadCombinations.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a)) {
        return (lc);
      }
    }
    return (null);
  }

  /**
   * Adds the specified LoadCombination to the LoadCombinations list.
   * @param a The LoadCombination to be added to the LoadCombinations list.
   */
  public void add(LoadCombination a) {
    loadCombinations.add(a);
  }

  /**
   * Adds the specified ScalarFunction to the ScalarFunctions list.
   * @param a The ScalarFunction to be added to the ScalarFunctions list.
   */
  public void add(ScalarFunction a) {
    scalarFunctions.add(a);
  }

  /**
   * Adds the specified LoadCase to the Loading list.
   * @param a The Loading to be added to the Loading list.
   */
  public void add(FemLoading a) {
    FemLoading lc;
    ListIterator<FemLoading> lcs = loadings.listIterator();

    if (!lcs.hasNext()) {
      loadings.add(a);
    } else {
      while (lcs.hasNext()) {
        lc = lcs.next();
        if (lc.getLabel().equals(a.getLabel())) {
          return;
        }
      }
      loadings.add(a);
    }
  }

  /**
   * Adds the specified Element to the Element list.
   * @param a The Element to be added to the Element list.
   */
  public void add(Element a) {
    elements.add(a);
  }

  /**
   * Adds the specified Node to the Nodes list.
   * @param a The Node to be added to the Nodes list.
   */
  public void add(Node a) {
    nodes.add(a);
  }

  /**
   * Adds the specified AnalysisModel to the AnalysisModels list.
   * @param a The AnalysisModel to be added to the AnalysisModels list.
   */
  public void add(AnalysisModel a) {
    AnalysisModel anl;
    ListIterator<AnalysisModel> anls = analysisModels.listIterator();

    if (!anls.hasNext()) {
      analysisModels.add(a);
    } else {
      while (anls.hasNext()) {
        anl = anls.next();
        if (anl.getLabel().equals(a.getLabel())) {
          return;
        }
      }
      analysisModels.add(a);
    }
  }

  /**
   * Adds the specified ContinuousPointModel to the ContinuousPointModels list.
   * @param a The ContinuousPointModel to be added to the ContinuousPointModels list.
   */
  public void add(ContinuousPointModel a) {
    ContinuousPointModel anl;
    ListIterator<ContinuousPointModel> anls = continuousPointModels.listIterator();

    if (!anls.hasNext()) {
      continuousPointModels.add(a);
    } else {
      while (anls.hasNext()) {
        anl = anls.next();

        if (anl.getLabel().equals(a.getLabel())) {
          return;
        }
      }
      continuousPointModels.add(a);
    }
  }

  /**
   * Adds the specified Shape to the Shapes list.
   * @param a The Shape to be added to the Shapes list.
   */
  public void add(Shape a) {
    Shape shp;
    ListIterator<Shape> shps = shapes.listIterator();

    if (!shps.hasNext()) {
      shapes.add(a);
    } else {
      while (shps.hasNext()) {
        shp = shps.next();

        if (shp.getType().equals(a.getType())) {
          return;
        }
      }
      shapes.add(a);
    }
  }

  /**
   * Add a degeneration to this Model.
   * @param dg The degeneration of this Model.
   */
  public void add(Degeneration dg) {
    this.degenerations.add(dg);
  }

  /**
   * Add a material to this Model.
   * @param mat The material of this Model.
   */
  public void add(Material mat) {
    this.materials.add(mat);
  }

  /**
   * Add a ConstitutiveModel to this Model.
   * @param cm The ConstitutiveModel of this Model.
   */
  public void add(ConstitutiveModel cm) {
    this.constitutiveModels.add(cm);
  }
  
  /**
   * Fill the scalar functions list with the informed list.
   * @param sf a list of scalar functions
   */
  public void addScalarFunctions(ArrayList<ScalarFunction> sf) {
	  this.scalarFunctions.addAll(sf);
  }
  
  /**
   * Fill the load combinations list with the informed list.
   * @param lc a list of load combinations
   */
  public void addLoadCombinations(ArrayList<LoadCombination> lc) {
	  this.loadCombinations.addAll(lc);
  }

  /**
   * Removes the specified LoadCombination.
   * @param a The LoadCombination to be removed.
   */
  public void remove(LoadCombination a) {
    LoadCombination lc;
    ListIterator<LoadCombination> lcs = loadCombinations.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a.getLabel())) {
        loadCombinations.remove(lc);
      }
    }
  }

  /**
   * Removes the specified ScalarFunctions.
   * @param a The ScalarFunctions to be removed.
   */
  public void remove(ScalarFunction a) {
    ScalarFunction sf;
    ListIterator<ScalarFunction> sfs = scalarFunctions.listIterator();
    while (sfs.hasNext()) {
      sf = sfs.next();
      if (sf.getLabel().equals(a.getLabel())) {
        scalarFunctions.remove(sf);
      }
    }
  }

  /**
   * Removes the specified Loading.
   * @param a The Loading to be removed.
   */
  public void remove(FemLoading a) {
    FemLoading lc;
    ListIterator<FemLoading> lcs = loadings.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a.getLabel())) {
        loadings.remove(lc);
      }
    }
  }

  /**
   * Removes the specified Element.
   * @param a The Element to be removed.
   */
  public void remove(Element a) {
    Element elm;
    ListIterator<Element> elms = elements.listIterator();
    while (elms.hasNext()) {
      elm = elms.next();
      if (elm.getLabel().equals(a.getLabel())) {
        elements.remove(elm);
      }
    }
  }

  /**
   * Removes the specified Node.
   * @param a The Node to be removed.
   */
  public void remove(Node a) {
    Node node;
    ListIterator<Node> nds = nodes.listIterator();
    while (nds.hasNext()) {
      node = nds.next();
      if (node.getLabel().equals(a.getLabel())) {
        nodes.remove(node);
      }
    }
  }

  /**
   * Removes the specified AnalysisModel.
   * @param a The AnalysisModel to be removed.
   */
  public void remove(AnalysisModel a) {
    AnalysisModel anl;
    ListIterator<AnalysisModel> anls = analysisModels.listIterator();
    while (anls.hasNext()) {
      anl = anls.next();
      if (anl.getLabel().equals(a.getLabel())) {
        analysisModels.remove(anl);
      }
    }
  }

  /**
   * Removes the specified ContinuousPointModel.
   * @param a The ContinuousPointModel to be removed.
   */
  public void remove(ContinuousPointModel a) {
    ContinuousPointModel anl;
    ListIterator<ContinuousPointModel> anls = continuousPointModels.listIterator();
    while (anls.hasNext()) {
      anl = anls.next();
      if (anl.getLabel().equals(a.getLabel())) {
        continuousPointModels.remove(anl);
      }
    }
  }

  /**
   * Returns the number of ScalarFunctions of this Model.
   * @return The number of ScalarFunctions of this Model.
   */
  public int getNumberOfScalarFunctions() {
    return (scalarFunctions.size());
  }

  /**
   * Returns this Model's ScalarFunctions list.
   * @return This Model's ScalarFunctions list.
   */
  public ArrayList<ScalarFunction> getScalarFunctionsList() {
    return (scalarFunctions);
  }

  /**
   * Returns the ScalarFunction with the specified label.
   * @param a The label of the desired ScalarFunction.
   * @return The ScalarFunction with the specified label.
   */
  public ScalarFunction getScalarFunction(String a) {
    ScalarFunction sf;
    ListIterator<ScalarFunction> sfs = scalarFunctions.listIterator();
    while (sfs.hasNext()) {
      sf = sfs.next();
      if (sf.getLabel().equals(a)) {
        return (sf);
      }
    }
    return (null);
  }

  /**
   * Returns the number of Loading of this Model.
   * @return The number of Loading of this Model.
   */
  public int getNumberOfLoading() {
    return (loadings.size());
  }

  /**
   * Returns this Model's Loading list.
   * @return This Model's Loading list.
   */
  public ArrayList<FemLoading> getLoadingList() {
    return (loadings);
  }

  /**
   * Returns the Loading with the specified label.
   * @param a The label of the desired Loading.
   * @return The Loading with the specified label.
   */
  public FemLoading getLoading(String a) {
    FemLoading loading;
    ListIterator<FemLoading> lcs = loadings.listIterator();
    while (lcs.hasNext()) {
      loading = lcs.next();
      if (loading.getLabel().equals(a)) {
        return (loading);
      }
    }
    return (null);
  }

  /**
   * Returns the number of Elements of this Model.
   * @return The number of Elements of this Model.
   */
  public int getNumberOfElements() {
    return (elements.size());
  }

  /**
   * Returns this Model's Elements list.
   * @return This Model's Elements list.
   */
  public ArrayList<Element> getElementsList() {
    return (elements);
  }

  /**
   * Returns the Element with the specified label.
   * @param a The label of the desired Element.
   * @return The Element with the specified label.
   */
  public Element getElement(String a) {
    if (indexed) {
      int elmNumber = Integer.parseInt(a);
      return this.elements.get(elmNumber - 1);
    } else {
      Element elm;
      ListIterator<Element> elms = elements.listIterator();
      while (elms.hasNext()) {
        elm = elms.next();
        if (elm.getLabel().equals(a)) {
          return (elm);
        }
      }
    }
    return (null);
  }

  /**
   * Returns the number of Nodes of this Model.
   * @return The number of Nodes of this Model.
   */
  public int getNumberOfNodes() {
    return (nodes.size());
  }

  /**
   * Returns this Model's Nodes list.
   * @return This Model's Nodes list.
   */
  public ArrayList<Node> getNodesList() {
    return (nodes);
  }

  /**
   * Returns the Node with the specified label.
   * @param a The label of the desired Node.
   * @return The Node with the specified label.
   */
  public Node getNode(String a) {
    if (this.indexed) {
      int nodeNumber = Integer.parseInt(a);
      return this.nodes.get(nodeNumber - 1);
    } else {
      Node node;
      ListIterator<Node> nds = nodes.listIterator();
      while (nds.hasNext()) {
        node = nds.next();
        if (node.getLabel().equals(a)) {
          return (node);
        }
      }
    }
    return (null);
  }

  /**
   * Returns the Node with the specified coords.
   * @param x The coordinate X of the desired Node.
   * @param y The coordinate Y of the desired Node.
   * @return The Node with the specified coords.
   */
  public Node getNode(double x, double y) {
    Node node;
    ListIterator<Node> nds = nodes.listIterator();
    while (nds.hasNext()) {
      node = nds.next();
      if (node.getPoint().getX() == x && node.getPoint().getY() == y && node.getPoint().getZ() == 0) {
        return (node);
      }
    }
    return (null);
  }

  /**
   * Returns the Node with the specified coords.
   * @param x The coordinate X of the desired Node.
   * @param y The coordinate Y of the desired Node.
   * @param z The coordinate Z of the desired Node.
   * @return The Node with the specified coords.
   */
  public Node getNode(double x, double y, double z) {
    Node node;
    ListIterator<Node> nds = nodes.listIterator();
    while (nds.hasNext()) {
      node = nds.next();
      if (node.getPoint().getX() == x && node.getPoint().getY() == y && node.getPoint().getZ() == z) {
        return (node);
      }
    }
    return (null);
  }

  /**
   * Returns the number of AnalysisModels of this Model.
   * @return The number of AnalysisModels of this Model.
   */
  public int getNumberOfAnalysisModels() {
    return (analysisModels.size());
  }

  /**
   * Returns this Model's AnalysisModels list.
   * @return This Model's AnalysisModels list.
   */
  public ArrayList<AnalysisModel> getAnalysisModelsList() {
    return (analysisModels);
  }

  /**
   * Returns the AnalysisModel with the specified label.
   * @param a The label of the desired AnalysisModel.
   * @return The AnalysisModel with the specified label.
   */
  public AnalysisModel getAnalysisModel(String a) {
    AnalysisModel am;
    ListIterator<AnalysisModel> ams = analysisModels.listIterator();
    while (ams.hasNext()) {
      am = ams.next();
      if (am.getLabel().equals(a)) {
        return (am);
      }
    }
    return (null);
  }

  /**
   * Returns the number of AnalysisModels of this Model.
   * @return The number of AnalysisModels of this Model.
   */
  public int getNumberOfContinuousPointModels() {
    return (continuousPointModels.size());
  }

  /**
   * Returns this Model's ContinuousPointModels list.
   * @return This Model's ContinuousPointModels list.
   */
  public ArrayList<ContinuousPointModel> getContinuousPointModelsList() {
    return (continuousPointModels);
  }

  /**
   * Returns the ContinuousPointModel with the specified label.
   * @param a The label of the desired ContinuousPointModel.
   * @return The ContinuousPointModel with the specified label.
   */
  public ContinuousPointModel getContinuousPointModel(String a) {
    ContinuousPointModel am;
    ListIterator<ContinuousPointModel> ams = continuousPointModels.listIterator();
    while (ams.hasNext()) {
      am = ams.next();
      if (am.getLabel().equals(a)) {
        return (am);
      }
    }
    return (null);
  }

  /**
   * Returns the number of Shapes of this Model.
   * @return The number of Shapes of this Model.
   */
  public int getNumberOfShapes() {
    return (shapes.size());
  }

  /**
   * Returns the Shape with the specified label.
   * @param a The label of the desired Shape.
   * @return The Shape with the specified label.
   */
  public Shape getShape(String a) {
    Shape shape;
    ListIterator<Shape> shps = shapes.listIterator();
    while (shps.hasNext()) {
      shape = shps.next();
      if (shape.getType().equals(a)) {
        return (shape);
      }
    }
    return (null);
  }

  /**
   * Returns this Model's Shapes list.
   * @return This Model's Shapes list.
   */
  public ArrayList<Shape> getShapesList() {
    return (shapes);
  }

  /**
   * Returns the global AnalysisModel of this Model.
   * @return The global AnalysisModel of this Model.
   */
  public AnalysisModel getGlobalAnalysisModel() {
    return (globalAnalysisModel);
  }

  /**
   * Sets the global AnalysisModel of this Model.
   * @param a The global AnalysisModel of this Model.
   */
  public void setGlobalAnalysisModel(AnalysisModel a) {
    globalAnalysisModel = a;
  }

  /**
   * Returns the ProblemDriver of this Model.
   * @return The ProblemDriver of this Model.
   */
  public ProblemDriver getProblemDriver() {
    return (probDriver);
  }

  /**
   * Sets the ProblemDriver of this Model.
   * @param a The ProblemDriver of this Model.
   */
  public void setProblemDriver(ProblemDriver a) {
    probDriver = a;
  }

  /**
   * Returns the degeneration list of this Model.
   * @return The degeneration list of this Model.
   */
  public ArrayList<Degeneration> getDegenerationsList() {
    return (degenerations);
  }

  /**
   * Returns the degeneration with the specified label.
   * @param label The specified label.
   * @return The degeneration with the specified label.
   */
  public Degeneration getDegeneration(String label) {
    ListIterator<Degeneration> degenerations = this.getDegenerationsList().listIterator();
    while (degenerations.hasNext()) {
      Degeneration dg = degenerations.next();
      if (dg.getOriginalLabel().equals(label)) {
        return dg;
      }
    }
    return null;
  }
  
  /**
   * Add the informed degenerations to the list.
   * @param dgs a list of degenerations
   */
  public void addDegenerations(ArrayList<Degeneration> dgs) {
    this.degenerations.addAll(dgs);
  }

  /**
   * Returns the material list of this Model.
   * @return The material list of this Model.
   */
  public ArrayList<Material> getMaterialsList() {
    return this.materials;
  }

  /**
   * Returns the material with the specified label.
   * @param label The specified label.
   * @return The material with the specified label.
   */
  public Material getMaterial(String label) {
    ListIterator<Material> mats = this.getMaterialsList().listIterator();
    while (mats.hasNext()) {
      Material mat = mats.next();
      if (mat.getLabel().equals(label)) {
        return mat;
      }
    }
    return null;
  }
  
  /**
   * The the informed materials to the list.
   */
  public void addMaterials(ArrayList<Material> materials) {
    this.materials.addAll(materials);
  }

  /**
   * Returns the ConstitutiveModel list of this Model.
   * @return The ConstitutiveModel list of this Model.
   */
  public ArrayList<ConstitutiveModel> getConstitutiveModelsList() {
    return this.constitutiveModels;
  }

  /**
   * Returns the ConstitutiveModel with the specified label.
   * @param label The specified label.
   * @return The ConstitutiveModel with the specified label.
   */
  public ConstitutiveModel getConstitutiveModel(String label) {
    ListIterator<ConstitutiveModel> cms = this.getConstitutiveModelsList().listIterator();
    while (cms.hasNext()) {
      ConstitutiveModel cm = cms.next();
      if (cm.getLabel().equals(label)) { 
        return cm;
      }
    }
    return null;
  }

  /**
   * Returns the current Load Combination.
   * @return The current Load Combination label.
   */
  public String getCurrentLoadCombination() {
    return currentLoadCombination;
  }

  /**
   * Sets the current Load Combination.
   * @param currentLoadCombination The current Load Combination to be set.
   */
  public void setCurrentLoadCombination(String currentLoadCombination) {
    this.currentLoadCombination = currentLoadCombination;
  }

  @Override
  public synchronized void addObserver(Observer arg0) {
    super.addObserver(arg0);
  }

  @Override
  public synchronized void deleteObserver(Observer arg0) {
    super.deleteObserver(arg0);
  }

  @Override
  public synchronized void deleteObservers() {
    super.deleteObservers();
  }

  @Override
  public synchronized boolean hasChanged() {
    return super.hasChanged();
  }

  @Override
  public synchronized void setChanged() {
    super.setChanged();
  }

  @Override
  public void notifyObservers() {
    super.notifyObservers();
  }

  /**
   * Clears all attributes of this Model, including lists.
   */
  public void clearAll() {
    nodes.clear();
    elements.clear();
    analysisModels.clear();
    shapes.clear();
  }

  /**
   * Init all variables of this Model.
   */
  public abstract void init();

  /**
   * Cleans this model.
   */
  public abstract void clean();

  /**
   * Sets to zero all the results calculated.
   */
  public abstract void cleanResults();

  /**
   * Updates this model.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service -
   *           substitution of system.exit) nedeed because of xfemmodel extends femmodel!
   */
  public abstract void update() throws Exception;
  
  /**
   * Returns a Half Edge Data Structure (HEDS) of a model. This HEDS can be used
   * to perform geometric operations more easily. For example: get the boundary
   * of the domain.
   * <p>
   * *NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * Borrowed from Humberto_GLPropagation_Bruna_Local branch
   * 
   * @author Humberto Monteiro
   * @return A Half Edge Data Structure of the inputed model.
   */
  public HalfEdgeDataStructure getModelHalfEdgeDataStructure() {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    // Fill vertices list
    int numNodes = this.getNodesList().size();
    for (int i = 0; i < numNodes; i++) {
      String id = this.getNodesList().get(i).getLabel();
      double[] coordsVector = this.getNodesList().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector);
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }

    // Fill edge, loop and face lists
    int numElem = this.getElementsList().size();
    for (int i = 0; i < numElem; i++) {
      LinkedList<Vertex> vertices = new LinkedList<Vertex>();
      ArrayList<ElementNode> incidence = this.getElementsList().get(i).getIncidence();

      for (int j = 0; j < incidence.size(); j++) {

        Vertex vertex = heds.getVertex(incidence.get(j).getLabel());
        vertices.add(vertex);
      }
      heds.fillHalfEdgeDataStructureFromFace(vertices, Integer.toString(i + 1));
    }

    return heds;
  }

  /**
   * Sets the penalty parameter.
   * @param penaltyParameter The penalty parameter to set
   */
  public void setPenaltyParameter(double penaltyParameter) {
    this.penaltyParameter = penaltyParameter;
  }

  /**
   * Gets the penalty parameter.
   * @return The penalty parameter
   */
  public double getPenaltyParameter() {
    return penaltyParameter;
  }
  
  /**
   * Return an instance of the class Model.
   * @param st a string defining the model
   * @return an instance of the class model
   */
  public static Model createInstance(String st) {
    
    if (st.equals(MeshfreeModel.class.getSimpleName())) {
      return new MeshfreeModel();
    } 
    if (st.equals(SmoothedPimMeshfreeModel.class.getSimpleName())) {
      return new SmoothedPimMeshfreeModel();
    }
    if (st.equals(CoupledMeshfreeFemModel.class.getSimpleName())) {
      return new CoupledMeshfreeFemModel();
    } 
    if (st.equals(CoupledSmoothedPimMeshfreeFemModel.class.getSimpleName())) {
      return new CoupledSmoothedPimMeshfreeFemModel();
    } 
    
    return null;
  }

  public LocalizationAnalysisDataManager getLocalizationDataManager() {
    return LocalizationDataManager;
  }

  public void setLocalizationDataManager(LocalizationAnalysisDataManager localizationDataManager) {
    LocalizationDataManager = localizationDataManager;
  }
  
  /**
   * Getters and setters of parameters needed to computate SIFs
   */

  public IPoint3d getCrackTipPoint() {
    return crackTipPoint;
  }

  public void setCrackTipPoint(IPoint3d crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  public double getTheta0() {
    return theta0;
  }

  public void setTheta0(double theta0) {
    this.theta0 = theta0;
  }

  public boolean isSifsComputationOn() {
    return sifsComputationOn;
  }

  public void setSifsComputationOn(boolean sifsComputationOn) {
    this.sifsComputationOn = sifsComputationOn;
  }

}