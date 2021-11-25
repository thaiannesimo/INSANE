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

package br.ufmg.dees.insane.model.meshfreemodel;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.T3Scheme;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.map.IHashMap;

import java.util.List;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * A class representing a generic model for a meshfree method.
 * @author Lapo Gori
 * @since february 2017, last modification august 2020 (Samir Silva Saliba)
 *
 */
public class MeshfreeModel extends Model {

  /**
   * This object represents the data structure of the domain, as 
   * provided by the data manager after the node generation and 
   * redefinition of the half-edge data structure.
   */
  private IHashMap <String, HalfEdgeDataStructure> domainTopologies;

  /**
   * The list of integration domains of this model. It doesn't contains the 
   * integration domains of the boundary of the physical domain of the model. 
   */
  private ArrayList<IntegrationDomain> integrationDomains = new ArrayList<IntegrationDomain>();

  /**
   * The list of vertices of the integration cells of this model. 
   */
  private ArrayList<IntegrationCellVertex> integrationCellsVertices = new ArrayList<IntegrationCellVertex>(); 

  //  /**
  //   * The list of integration domains of this model placed on the boundary.
  //   */
  //  private ArrayList<IntegrationDomain> boundaryIntegrationDomains = new ArrayList<IntegrationDomain>();

  //  /**
  //   * The list of integration domains (both internal or on the boundary) interested by 
  //   * natural boundary conditions. This list should be filled by the assembler inside 
  //   * the method "addLoading": once a support domain is endowed with a certain load, 
  //   * the integration domain which the support domain belongs to is added to this list. 
  //   * This should save some time during the assembly phase.
  //   */
  //  private ArrayList<IntegrationDomain> naturalIntegrationDomains = new ArrayList<IntegrationDomain>();
  //  
  //  /**
  //   * The list of integration domains placed on the essential boundary of the 
  //   * domain of the problem.
  //   */
  //  private ArrayList<IntegrationDomain> essentialBoundaryIntegrationDomains = new ArrayList<IntegrationDomain>();
  //  
  //  /**
  //   * The list of integration domains placed on the essential boundary of the 
  //   * domain of the problem.
  //   */
  //  private ArrayList<IntegrationDomain> naturalBoundaryIntegrationDomains = new ArrayList<IntegrationDomain>();

  /**
   * Indicates the strategy adopted for the protected boundaries treatment.
   */
  private String protectedBoundaryTreatment;

  /**
   * The selection strategy for the support nodes selection.
   */
  private SupportNodesStrategy supportNodesStrategy;

  /**
   * An {@link IHashMap} containing the list of support nodes 
   * strategies associated to this meshfree model, each one identified 
   * by its label as a key.
   */
  private IHashMap<String, SupportNodesStrategy> supportNodesStrategiesList;

  /**
   * The list of influence domains.
   */
  private IHashMap<String, InfluenceDomain> influenceDomainsList;

  /**
   * The meshfree shape function type associated to this model.
   */
  private MeshfreeShape shape;

  /**
   * An {@link ArrayList} of instance of the class {@link MeshfreeShape} 
   * representing the shape functions associated to this model.
   */
  private ArrayList<MeshfreeShape> shapeFunctions;

  /**
   * The list of loadings of this meshfree model, as provided 
   * by the input file.
   */
  private ArrayList<DiscreteValues> meshfreeLoadings;

  /**
   * The list of restraints of this meshfree model, as provided 
   * by the input file and processed by the data manager.
   */
  private ArrayList<DiscreteValues> meshfreeRestraints;

  /**
   * The list of current loads applied to this meshfree model, 
   * as indicated by the loads combination that is being analyzed.
   */
  private ArrayList<DiscreteValues> currentMeshfreeLoadings;

  /**
   * The list of current restraints applied to this meshfree model, 
   * as indicated by the restraints combination that is being analyzed.
   */
  private ArrayList<DiscreteValues> currentMeshfreeRestraints;

  /**
   * A key for the analysis model definition in the 
   * values of the half-edge data structure.
   */
  public static final String ANALYSIS_MODEL = "ANALYSIS_MODEL";

  /**
   * A key for the constitutive model definition in the 
   * values of the half-edge data structure.
   */
  public static final String CONSTITUTIVE_MODEL = "CONSTITUTIVE_MODEL";

  /**
   * A key for the material definition in the 
   * values of the half-edge data structure.
   */
  public static final String MATERIAL = "MATERIAL";

  /**
   * A key for the degeneration definition in the 
   * values of the half-edge data structure.
   */
  public static final String DEGENERATION = "DEGENERATION";

  /**
   * A key for the node definition in the values list 
   * of a vertex of the half-edge data structure.
   */
  public static final String NODE = "NODE";

  /**
   * A key for the integration cell vertex definition in the values list 
   * of a component of the half-edge data structure.
   */
  public static final String INTEGRATION_CELL_VERTEX = "INTEGRATION_CELL_VERTEX";

  //  /**
  //   * Returns the input topology of the domain boundary.
  //   * @return the input topology of the domain boundary
  //   */
  //  public Boundary getInputBoundaryTopology() {
  //    return inputBoundaryTopology;
  //  }

  //  /**
  //   * Set the input topology of the domain boundary.
  //   * @param inputBoundaryTopology the input topology of the domain boundary to set
  //   */
  //  public void setInputBoundaryTopology(Boundary inputBoundaryTopology) {
  //    this.inputBoundaryTopology = inputBoundaryTopology;
  //  }



  /**
   * Returns the domain topologies.
   * @return the domain topologies
   */
  public IHashMap<String, HalfEdgeDataStructure> getDomainTopologies() {
    return domainTopologies;
  }

  public MeshfreeModel() {
    this.supportNodesStrategiesList = new IHashMap<String, SupportNodesStrategy>();
    this.influenceDomainsList = new IHashMap<String, InfluenceDomain>();
    this.shapeFunctions = new ArrayList<MeshfreeShape>();
    this.meshfreeLoadings = new ArrayList<DiscreteValues>();
    this.currentMeshfreeRestraints = new ArrayList<DiscreteValues>();
    this.currentMeshfreeLoadings = new ArrayList<DiscreteValues>();
    this.currentMeshfreeRestraints = new ArrayList<DiscreteValues>();
  }

  /**
   * Set the domain topologies.
   * @param domainTopologies the domain topology to set
   */
  public void setDomainTopologies(IHashMap<String, HalfEdgeDataStructure> domainTopologies) {
    this.domainTopologies = domainTopologies;
  }

  /**
   * Returns the list of integration domains of this model.
   * @return the integration domains of this problem
   */
  public ArrayList<IntegrationDomain> getIntegrationDomains() {
    return integrationDomains;
  }

  /**
   * Set the list of integration domains of this model.
   * @param integrationDomains the integration domains to set
   */
  public void setIntegrationDomains(ArrayList<IntegrationDomain> integrationDomains) {
    this.integrationDomains = integrationDomains;
  }

  /**
   * Returns the integration domain associated to the informed label.
   * @param st the label of the integration domain
   * @return the integration domain associated to the indormed label
   */
  public IntegrationDomain getIntegrationDomain(String st) {
    ListIterator<IntegrationDomain> domains = this.getIntegrationDomains().listIterator();
    while (domains.hasNext()) {
      IntegrationDomain domain = domains.next();
      if (domain.getLabel().equals(st)) {
        return domain;
      }
    }
    return null;
  }

  /**
   * Add a quadrature domain to the integration domains list of this model.
   * @param qd the integration domain to be added to the model
   */
  public void addIntegrationDomain(IntegrationDomain qd) {
    this.integrationDomains.add(qd);
  }

  /**
   * It returns the list of the vertices of the integration cells. 
   * @return an {@link ArrayList} of instances of the class {@link IntegrationCellVertex}
   */
  public ArrayList<IntegrationCellVertex> getIntegrationCellsVertices() {
    return this.integrationCellsVertices;
  }

  /**
   * It set the list of the vertices of the integration cells.
   * @param vertices an {@link ArrayList} of instances of the class {@link IntegrationCellVertex}
   */
  public void setIntegrationCellsVertices(ArrayList<IntegrationCellVertex> vertices) {
    this.integrationCellsVertices = vertices;
  }

  /**
   * It returns the vertex corresponding to the informed label, among the 
   * vertices of the integration cells.
   * @param label a {@link String}
   * @return an instance of the class {@link IntegrationCellVertex}
   */
  public IntegrationCellVertex getIntegrationCellsVertex(String label) {
    for (IntegrationCellVertex vertex : this.getIntegrationCellsVertices()) {
      if (vertex.getLabel().equals(label)) {
        return vertex;
      }
    }
    return null;
  }

  /**
   * 
   * @param label
   * @return
   */
  public IntegrationCellVertex getIntegrationCellsVertexByNodeVertex(String label) {
    for (IntegrationCellVertex vertex : this.getIntegrationCellsVertices()) {
      if (vertex.getContainingVertex().equals(label)) {
        return vertex;
      }
    }
    return null;
  }

  /**
   * 
   * @param label
   * @return
   */
  public IntegrationCellVertex getIntegrationCellsVertexByFace(String label) {
    for (IntegrationCellVertex vertex : this.getIntegrationCellsVertices()) {
      if (vertex.getContainingFace().equals(label)) {
        return vertex;
      }
    }
    return null;
  }

  /**
   * Add the informed vertex to the list of integration cells vertices. 
   * @param vertex an instance of the class {@link IntegrationCellVertex}
   */
  public void addIntegrationCellsVertex(IntegrationCellVertex vertex) {
    this.getIntegrationCellsVertices().add(vertex);
  }

  //  /**
  //   * Returns the boundary integration domains of this model.
  //   * @return the boundary integration domains
  //   */
  //  public ArrayList<IntegrationDomain> getBoundaryIntegrationDomains() {
  //    return boundaryIntegrationDomains;
  //  }
  //
  //  /**
  //   * Set the boundary integration domains of this model.
  //   * @param boundaryIntegrationDomains the boundary integration domains to set
  //   */
  //  public void setBoundaryIntegrationDomains(ArrayList<IntegrationDomain> boundaryIntegrationDomains) {
  //    this.boundaryIntegrationDomains = boundaryIntegrationDomains;
  //  }
  //  
  //  /**
  //   * Add an integration domain to the list of boundary integration 
  //   * domains of this model.
  //   * @param id the integration domain to add
  //   */
  //  public void addBoundaryIntegrationDomain(IntegrationDomain id) {
  //    this.boundaryIntegrationDomains.add(id);
  //  }

  //  /**
  //   * Returns the list of integration domains interested by 
  //   * natural boundary conditions. 
  //   * @return the list of integration domains interested by natural boundary conditions
  //   */
  //  public ArrayList<IntegrationDomain> getNaturalIntegrationDomains() {
  //    return naturalIntegrationDomains;
  //  }
  //
  //  /**
  //   * Set the list of integration domains interested by natural boundary conditions.
  //   * @param naturalIntegrationDomains the list to set
  //   */
  //  public void setNaturalIntegrationDomains(ArrayList<IntegrationDomain> naturalIntegrationDomains) {
  //    this.naturalIntegrationDomains = naturalIntegrationDomains;
  //  }
  //  
  //  /**
  //   * Add an integration domain to the list of integration domains interested 
  //   * by natural boundary conditions.
  //   * @param intDom the integration domain to be added
  //   */
  //  public void addNaturalIntegrationDomain(IntegrationDomain intDom) {
  //    this.naturalIntegrationDomains.add(intDom);
  //  }
  //
  //  /**
  //   * Returns the list of the integration domains placed on the 
  //   * essential boundary of the problem.
  //   * @return the list of integration domains placed on the essential boundary of the problem
  //   */
  //  public ArrayList<IntegrationDomain> getEssentialBoundaryIntegrationDomains() {
  //    return essentialBoundaryIntegrationDomains;
  //  }
  //
  //  /**
  //   * Set the list of integration domains placed on the essential 
  //   * boundary of the problem.
  //   * @param essentialBoundaryIntegrationDomains the list of essential boundary integration 
  //   *        domains to set
  //   */
  //  public void setEssentialBoundaryIntegrationDomains(ArrayList<IntegrationDomain> 
  //        essentialBoundaryIntegrationDomains) {
  //    this.essentialBoundaryIntegrationDomains = essentialBoundaryIntegrationDomains;
  //  }
  //  
  //  /**
  //   * Add an integration domain to the list of essential boundary integration 
  //   * domains of this model.
  //   * @param qd the integration domain to be added to the list of essential 
  //   *        boundary integration domains
  //   */
  //  public void addEssentialBoundaryIntegrationDomain(IntegrationDomain qd) {
  //    this.essentialBoundaryIntegrationDomains.add(qd);
  //  }
  //
  //  /**
  //   * Returns the list of the integration domains placed on the 
  //   * natural boundary of the problem.
  //   * @return the list of natural boundary integration domains
  //   */
  //  public ArrayList<IntegrationDomain> getNaturalBoundaryIntegrationDomains() {
  //    return naturalBoundaryIntegrationDomains;
  //  }
  //
  //  /**
  //   * Set the list of integration domains places on the natural
  //   * boundary of the problem.
  //   * @param naturalBoundaryIntegrationDomains the natural boundary integation domains to set
  //   */
  //  public void setNaturalBoundaryIntegrationDomains(ArrayList<IntegrationDomain> 
  //        naturalBoundaryIntegrationDomains) {
  //    this.naturalBoundaryIntegrationDomains = naturalBoundaryIntegrationDomains;
  //  }
  //  
  //  /**
  //   * Add an integration domain to the list of natural boundary integration 
  //   * domains of the model.
  //   * @param intDom the integration domain to be added to the list of natural 
  //   *        boundary integration domains
  //   */
  //  public void addNaturalBoundaryIntegrationDomain(IntegrationDomain intDom) {
  //    this.naturalBoundaryIntegrationDomains.add(intDom);
  //  }

  /**
   * Returns the scheme adopted for the support nodes selection.
   * @return the scheme for the support node selection
   */
  public SupportNodesStrategy getSupportNodesStrategy() {
    return supportNodesStrategy;
  }

  /**
   * Returns an instance of the class {@link SupportNodesStrategy}.
   * @param label a {@link String} representing the label of a support nodes strategy
   * @return an instance of the class {@link SupportNodesStrategy}
   */
  public SupportNodesStrategy getSupportNodesStrategy(String label) {
    return this.supportNodesStrategiesList.get(label);
  }

  /**
   * Set the scheme adopted for the support nodes selection.
   * @param supportNodesSelectionScheme the scheme for the support nodes selection to set
   */
  public void setSupportNodesStrategy(SupportNodesStrategy supportNodesSelectionScheme) {
    this.supportNodesStrategy = supportNodesSelectionScheme;
  }

  /**
   * Returns an {@link IHashMap} containing the list of support nodes 
   * strategies associated to this meshfree model.
   * @return an instance of the class {@link IHashMap}
   */
  public IHashMap<String, SupportNodesStrategy> getSupportNodesStrategiesList() {
    return supportNodesStrategiesList;
  }

  /**
   * Set the list of support nodes strategies of this meshfree model.
   * @param supportNodesStrategiesList an {@link IHashMap}
   */
  public void setSupportNodesStrategiesList(IHashMap<String, SupportNodesStrategy> supportNodesStrategiesList) {
    this.supportNodesStrategiesList = supportNodesStrategiesList;
  }

  /**
   * Add an instance of the class {@link SupportNodesStrategy} to the {@link IHashMap} 
   * containing the list of support nodes strategies of this meshfree model. 
   * @param supportNodesStrategy an instance of the class {@link SupportNodesStrategy}
   */
  public void addSupportNodesStrategy(SupportNodesStrategy supportNodesStrategy) {
    this.supportNodesStrategiesList.put(supportNodesStrategy.getLabel(), supportNodesStrategy);
  }

  /**
   * Returns the list of influence domains of this meshfree model.
   * @return an instance of the class {@link IHashMap}
   */
  public IHashMap<String, InfluenceDomain> getInfluenceDomainsList() {
    return influenceDomainsList;
  }

  /**
   * @param influenceDomainsList the influenceDomainsList to set
   */
  public void setInfluenceDomainsList(IHashMap<String, InfluenceDomain> influenceDomainsList) {
    this.influenceDomainsList = influenceDomainsList;
  }

  /**
   * Return the shape function associated to this model.
   * @return the shape function associated to this model
   */
  public MeshfreeShape getShape() {
    return shape;
  }

  /**
   * Set the shape function associated to this model.
   * @param shape the shape to set
   */
  public void setShape(MeshfreeShape shape) {
    this.shape = shape;
  }

  /**
   * @return the shapeFunctions
   */
  public ArrayList<MeshfreeShape> getShapeFunctions() {
    return shapeFunctions;
  }

  /**
   * 
   * @param label
   * @return
   * @throws Exception
   */
  public MeshfreeShape getShapeFunction(String label) throws Exception {
    for (MeshfreeShape shape : this.getShapeFunctions()) {
      if (shape.getLabel().equals(label)) {
        return shape;
      }
      throw new Exception("A shape function with the informed label has not been found");
    }
    return null;
  }

  /**
   * 
   * @param shape
   * @throws Exception 
   */
  public void addShapeFunction(MeshfreeShape shape) throws Exception {
    if (this.getShapeFunctions().isEmpty()) {
      this.getShapeFunctions().add(shape);
    } else {
      for (MeshfreeShape existentShape : this.getShapeFunctions()) {
        if (!(existentShape.getLabel().equals(shape.getLabel()))) {
          this.shapeFunctions.add(shape);
        } else {
          throw new Exception("A shape function with the same label already exist");
        }
      }
    }
  }

  public void setShapeFunctionsList(ArrayList<MeshfreeShape> shapeFunctionsList) {
    this.shapeFunctions = shapeFunctionsList;
  }



  /**
   * Returns the strategy adopted for the protected boundaries treatment.
   * @return the strategy adopted for the protected boundaries treatment
   */
  public String getProtectedBoundaryTreatment() {
    return protectedBoundaryTreatment;
  }

  /**
   * Set the strategy for the protected boundaries treatment.
   * @param protectedBoundaryTreatment the strategy for the protected boundaries treatment to set
   */
  public void setProtectedBoundaryTreatment(String protectedBoundaryTreatment) {
    this.protectedBoundaryTreatment = protectedBoundaryTreatment;
  }

  /**
   * Returns the list of loadings.
   * @return the list of loadings
   */
  public ArrayList<DiscreteValues> getMeshfreeLoadings() {
    return meshfreeLoadings;
  }

  /**
   * Returns the meshfree loadings associated to the informed label.
   * @param a the label which the searched meshfree loading is associated to
   * @return the meshfree loading associated to the informed label
   */
  public DiscreteValues getMeshFreeLoadings(String a) {

    DiscreteValues value;

    //Loop over the list of meshfree loadings
    ListIterator<DiscreteValues> values = this.meshfreeLoadings.listIterator();
    while (values.hasNext()) {
      value = values.next();
      if (value.getLabel().equals(a)) {
        return value;
      }
    }
    return null;
  }

  //  /**
  //   * Set the list of loadings.
  //   * @param initialMfreeLoadings the list of loadings to set
  //   */
  //  public void setMeshfreeLoadings(ArrayList<Values> initialMfreeLoadings) {
  //    this.meshfreeLoadings = initialMfreeLoadings;
  //  }

  /**
   * Add a set of values to the list of loads of this meshfree model.
   * @param values the values to add to the list
   */
  public void addMeshfreeLoading(DiscreteValues values) {
    this.meshfreeLoadings.add(values);
  }

  /**
   * Returns the list of restraints.
   * @return the list of restraints
   */
  public ArrayList<DiscreteValues> getMeshfreeRestraints() {
    return meshfreeRestraints;
  }

  //  /**
  //   * Set the list of restraints.
  //   * @param initialMfreeRestraints the list of restraints to set
  //   */
  //  public void setMeshfreeRestraints(ArrayList<Values> initialMfreeRestraints) {
  //    this.meshfreeRestraints = initialMfreeRestraints;
  //  }

  /**
   * Add a set of values to the list of restraints of this meshfree model.
   * @param values the values to be added to the list
   */
  public void addMeshfreeRestraint(DiscreteValues values) {
    this.meshfreeRestraints.add(values);
  }

  /**
   * Returns the list of current loadings of the model.
   * @return the list of current loadings of the model
   */
  public ArrayList<DiscreteValues> getCurrentMeshfreeLoadings() {
    return currentMeshfreeLoadings;
  }

  //  /**
  //   * Set the list of current loadings of the model.
  //   * @param mfreeLoadings the list of current loadings to set
  //   */
  //  public void setCurrentMeshfreeLoadings(ArrayList<Values> mfreeLoadings) {
  //    this.currentMeshfreeLoadings = mfreeLoadings;
  //  }

  /**
   * Add a set of values to the list of current loadings of 
   * this meshfree model.
   * @param values the valus to be added to the list
   */
  public void addCurrentMeshfreeLoading(DiscreteValues values) {
    this.currentMeshfreeLoadings.add(values);
  }

  /**
   * Returns the list of restraints of the model.
   * @return the list of restraints
   */
  public ArrayList<DiscreteValues> getMfreeRestraints() {
    return currentMeshfreeRestraints;
  }

  //  /**
  //   * Set the list of restraints of the model.
  //   * @param mfreeRestraints the list of restraints to set
  //   */
  //  public void setMfreeRestraints(ArrayList<Values> mfreeRestraints) {
  //    this.currentMeshfreeRestraints = mfreeRestraints;
  //  }

  /**
   * Add a set of values to the list of current restaints of this 
   * meshfree model.
   * @param values the values to be added to the list
   */
  public void addCurrentmeshfreeRestraint(DiscreteValues values) {
    this.currentMeshfreeRestraints.add(values);
  }

  @Override
  public void init() {

    this.initKeys();

    ListIterator<Node> i = this.getNodesList().listIterator();
    while (i.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) i.next();
      node.clearDofLables();
    }

    //Initialization of the integration domains. Creates and initializes the degenerations of 
    //the various integration cells
    this.initIntegrationDomains();

    //Creates and initializes the degenerations of the integration cells defining the loadings
    this.initMeshfreeLoadings();

    //Initializes the support domains of the model at each integration point, and find their support nodes
    try {
		this.initSupportDomains();
	} catch (InterruptedException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}

    //Evaluates the shape functions at each integration points.
    this.computeShapeFunctions();

  }

  /**
   * Initiates the static variables of the node, according the Model Problem Driver.
   */
  public void initKeys() {
    Node.setNodeLabels(Node.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
    Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
    Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, this.getProblemDriver().getSecondDerivedStateVariableLabel());
    Node.setNodeLabels(Node.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getStateVariableLabel());
    Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
    Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed " + this.getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown " + this.getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
    Node.setNodeLabels(Node.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
    Node.setNodeLabels(Node.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
  }

  /**
   * Compute the shape functions at the integration points of a meshfree model. The shape functions 
   * are stored in the form of a matrix in the degeneration of each integration point, under 
   * the tag "Degeneration.MESHFREE_SHAPE_FUNCTIONS". This matrix contains both the shape functions 
   * and their first derivatives. 
   */
  public void computeShapeFunctions() {
    //Loop over the integration points in the integration domains domains
    ListIterator<IntegrationDomain> integrationDomains = this.getIntegrationDomains().listIterator();
    Degeneration dg;
    while (integrationDomains.hasNext()) {
      IntegrationDomain intDom = integrationDomains.next();
      MeshfreeShape shapeFunction = intDom.getShapeFunction();
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      while (intCells.hasNext()) {
        ListIterator<Degeneration> dgs = intCells.next().getDegenerations().listIterator();
        while (dgs.hasNext()) {
          dg = dgs.next();
          //Evaluates the shape functions at this integration point
          IMatrix shapes = shapeFunction.getShapeFunctionAndDerivative(dg.getRepresentation().getCartesianCoords(), 
              ((SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
          //Storing the shape functions values into the integration point
          dg.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
        }
      }
    } //End of loop over the integration points in the integration domains

    //Loop over the integration points in the integration domains defining the loadings
    ListIterator<DiscreteValues> loadings = this.getMeshfreeLoadings().listIterator();
    while (loadings.hasNext()) {
      //Loop over the domain values
      ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
      while (values.hasNext()) {
        DiscreteDomainValue domainValue = values.next();
        MeshfreeShape domainValueShapeFunction = domainValue.getShapeFunction();
        ListIterator<Degeneration> dgs = domainValue.getIntegrationPoints().listIterator();
        while (dgs.hasNext()) {
          dg = dgs.next();
          //Evaluates the shape functions at this integration point
          IMatrix shapes = domainValueShapeFunction.getShapeFunctionAndDerivative(dg.getRepresentation().getCartesianCoords(), 
              ((SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getNodesList());
          //Storing the shape functions values into the integration point
          dg.addMeshFreeValue(Degeneration.MESHFREE_SHAPE_FUNCTIONS, shapes);
        }
      }
    }
  }

  /**
   * Initialization of the integration domains.
   */
  public void initIntegrationDomains() {
    ListIterator<IntegrationDomain> intDoms = this.integrationDomains.listIterator();
    IntegrationDomain intDom;
    while (intDoms.hasNext()) {
      intDom = intDoms.next();
      intDom.init();
    } 
  }

  /**
   * Initialization of the meshfree loadings.
   */
  public void initMeshfreeLoadings() {
    ListIterator<DiscreteValues> values = this.meshfreeLoadings.listIterator();
    while (values.hasNext()) {
      DiscreteValues value = values.next();
      value.init();
    }
  }

  /**
   * Initialization of the meshfree restraints.
   */
  public void initMeshfreeRestraints() {
    ListIterator<DiscreteValues> values = this.meshfreeRestraints.listIterator();
    while (values.hasNext()) {
      values.next().init();
    }
  }

  /**
   * Set the support domains of this model.
 * @throws InterruptedException 
   */
  public void initSupportDomains() throws InterruptedException {

    System.out.println("----------------------------------------------------");
    System.out.println("Selection of the support nodes of the integration cells");
//    System.out.println("Support domains creation and support nodes selection");
    final long startTime = System.currentTimeMillis();

    //Creation of a thread pool
    ExecutorService executor = Executors.newFixedThreadPool(
        Runtime.getRuntime().availableProcessors());
    
    //Creation of the list of tasks for the support nodes search
    ArrayList<CallableSupportNodesSearch> supportNodesSearchTasks = new ArrayList<>();
    ListIterator<IntegrationDomain> intDoms = this.integrationDomains.listIterator();
    while (intDoms.hasNext()) {
      IntegrationDomain intDom = intDoms.next();
      supportNodesSearchTasks.add(new CallableSupportNodesSearch(intDom, this));
    }
    
    //Invoking the execution of the support nodes search tasks
    List<Future<Void>> supportNodesSearchFutures = new ArrayList<Future<Void>>();
    try {
		supportNodesSearchFutures = executor.invokeAll(supportNodesSearchTasks);
		System.out.println("Support nodes search SUCCEEDED");
	} catch (InterruptedException e1) {
		e1.printStackTrace();
		throw new InterruptedException(e1.getMessage());
	}
    
    //Checking the result of the support nodes search
//    for (Future<Integer> future : supportNodesSearchFutures) {
//    	if (!future.isCancelled()) {
//    		try {
//    			Integer r = future.get();
//    		} catch (ExecutionException e) {
//    			e.printStackTrace();
//    		} catch (InterruptedException e) {
//    			e.printStackTrace();
//    			Thread.currentThread().interrupt();
//    		}
//    	} else {
//    		throw new CancellationException("A support nodes search thread has been cancelled");
//    	}
//    }
    
    
    //Shutting down the thread pool
    executor.shutdown();
    
    //Initialisation of the support domains
    for (IntegrationDomain intDom : this.getIntegrationDomains()) {
    	for (IntegrationCell intCell : intDom.getIntegrationCells()) {
    		for (Degeneration dg : intCell.getDegenerations()) {
    			SupportDomain sd = (SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
				sd.init();
    		}
    	}
    }
    
    /*
     * The code below deal with the initialisation of the support 
     * domains using a thread pool. However, this code returns some 
     * errors due to the HashMap that stores the node values at each 
     * node. Seems to be solved with the IHashMap.
     */
    //Creation of the list of tasks for the support nodes init
//    ArrayList<CallableSupportDomainsInitialisation> supportNodesInitTasks = new ArrayList<>();
//    intDoms = this.integrationDomains.listIterator();
//    while (intDoms.hasNext()) {
//      IntegrationDomain intDom = intDoms.next();
//      supportNodesInitTasks.add(new CallableSupportDomainsInitialisation(intDom));
//    }
//    
//    //Invoking the execution of the support nodes init tasks
//    List<Future<Integer>> supportNodesInitFutures = new ArrayList<Future<Integer>>();
//    try {
//    	supportNodesInitFutures = executor.invokeAll(supportNodesInitTasks);
//	} catch (InterruptedException e1) {
//		e1.printStackTrace();
//		throw new InterruptedException(e1.getMessage());
//	}
//    
//    //Checking the result of the support nodes init
//    for (Future<Integer> future : supportNodesInitFutures) {
//    	if (!future.isCancelled()) {
//    		try {
//    			Integer r = future.get();
//    		} catch (ExecutionException e) {
//    			e.printStackTrace();
//    		} catch (InterruptedException e) {
//    			e.printStackTrace();
//    			Thread.currentThread().interrupt();
//    		}
//    	} else {
//    		throw new CancellationException("A support nodes init thread has been cancelled");
//    	}
//    }
    System.out.println("Support nodes init SUCCEEDED");
    
    //Loop over the loadings
    ListIterator<DiscreteValues> loadings = this.meshfreeLoadings.listIterator();
    DiscreteDomainValue value;
    while (loadings.hasNext()) {
      //Loop over the domain values
      ListIterator<DiscreteDomainValue> values = loadings.next().getDomainValues();
      while (values.hasNext()) {
        //This value
        value = values.next();
        //Loop over the integration points
        ListIterator<Degeneration> dgs = value.getIntegrationPoints().listIterator();
        while (dgs.hasNext()) {
          //The current degeneration
          Degeneration dg = dgs.next();
          //Initialization of a new support domain
          SupportDomain sd = new SupportDomain();
          //Set the analysis model, problem driver and constitutive model
          sd.setAnalysisModel(value.getBaseAnalysisModel());
          sd.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
          sd.setProblemDriver(this.getProblemDriver());
          //Set the degeneration
          sd.setDegeneration(dg);
          //Set the support node inside the degeneration
          dg.addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd);
          //Find the support nodes
          //TODO See if it's possible to add a selection scheme directly to the load
          T3Scheme t3scheme = new T3Scheme();
          t3scheme.findSupportDomain(sd, this.getDomainTopologies().get("1"));
          //Initialization of the support domain
          sd.init();
        }
      }
    }

    long endTime = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Time: " + (endTime - startTime) + " ms"); 
    System.out.println("----------------------------------------------------");

  }
  
  private class CallableSupportNodesSearch implements Callable<Void> {

	  private IntegrationDomain currentIntegrationDomain;
	  private MeshfreeModel model;

	  public CallableSupportNodesSearch(IntegrationDomain integrationDomain, MeshfreeModel model) {
		  this.currentIntegrationDomain = integrationDomain;
		  this.model = model;
	  }

	  @Override
	  public Void call() throws Exception {

		  //Loop over the integration cells of each integration domain
		  ListIterator<IntegrationCell> intCells = 
				  currentIntegrationDomain.getIntegrationCells().listIterator();
		  while (intCells.hasNext()) {
			  IntegrationCell intCell = intCells.next();
			  //Loop over the integration points of each integration cell
			  ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
			  while (dgs.hasNext()) {

				  try {
					  //This degeneration
					  Degeneration dg = dgs.next();
					  //Initialization of a new support domain
					  SupportDomain sd = new SupportDomain();
					  //Set the analysis model, problem driver and constitutive model
					  sd.setAnalysisModel(intCell.getAnalysisModel());
					  sd.setGlobalAnalysisModel(this.model.getGlobalAnalysisModel());
					  sd.setProblemDriver(this.model.getProblemDriver());
					  sd.setConstitutiveModel(intCell.getConstitutiveModel());
					  //Set the degeneration
					  sd.setDegeneration(dg);
					  //Set the support node inside the degeneration
					  dg.addMeshFreeValue(Degeneration.SUPPORT_DOMAIN, sd);
					  //Find the support nodes
					  currentIntegrationDomain.getSupportNodesStrategy().findSupportDomain(
							  sd, currentIntegrationDomain.getHalfedge());
					  //Initialization of the support domain
					  //				  sd.init();
				  } catch (Exception e) {
					  String error = "Error during support domains search - " + e.getMessage();
					  throw new RuntimeException(error); 
				  }
			  }
		  }
		return null;

	  }//End of call method

  }//End CallableSupportNodesSearch
  
  private class CallableSupportDomainsInitialisation implements Callable<Void> {

	  private IntegrationDomain currentIntegrationDomain;

	  public CallableSupportDomainsInitialisation(IntegrationDomain integrationDomain) {
		  this.currentIntegrationDomain = integrationDomain;
	  }

	  @Override
	  public Void call() throws Exception {
		  ListIterator<IntegrationCell> intCells = 
				  currentIntegrationDomain.getIntegrationCells().listIterator();
		  while (intCells.hasNext()) {
			  IntegrationCell intCell = intCells.next();
			  ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
			  while (dgs.hasNext()) {

				  Degeneration dg = null;
				  SupportDomain sd = null;
				  
				  try {
					  dg = dgs.next();
					  sd = (SupportDomain) dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
					  sd.init();
				  } catch (Exception e) {
					  String error = "Error during support domains initialisation - " + e.getMessage();
					  error += "\n" + "Integration domain: " + currentIntegrationDomain.getLabel();
					  error += "\n" + "Integration cell: " + intCell.getLabel();
					  error += "\n" + "Number of support nodes: " + sd.getNodesList().size();
					  throw new RuntimeException(error); 
				  }
			  }
		  }
		  return null;
	  }//End of call method

  }//End CallableSupportDomainsInitialisation

  @Override
  public void clean() {
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#cleanResults()
   */
  @Override
  public void cleanResults() {
    // TODO Auto-generated method stub

  }

  @Override
  public void update() throws Exception {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(this);

    //Update the integration domains
    ListIterator<IntegrationDomain> intDomains = this.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      intDomain.update();
    }
  }

}