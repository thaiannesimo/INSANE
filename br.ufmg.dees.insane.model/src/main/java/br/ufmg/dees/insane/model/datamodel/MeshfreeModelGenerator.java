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

package br.ufmg.dees.insane.model.datamodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.InformedDistribution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A class representing a data manager for meshfree models.
 * @author Lapo Gori
 * @since march 2017, last modification august 2020 (Samir Silva Saliba)
 *
 */
public abstract class MeshfreeModelGenerator {

  /**
   * The data model.
   */
  private DataModel dataModel;

  /**
   * The discrete model.
   */
  private MeshfreeModel discreteModel;

  /**
   * Generate a discrete model.
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public void generateDiscreteModel() throws Exception {

    System.out.println("----------------------------------------------------");
    System.out.println("Generation of the discrete model by the meshfree data manager");
    System.out.println("Method: " + this.dataModel.getDiscreteModelParameters().get(DataModel.MODEL));
    System.out.println("Domain: " + this.dataModel.getDiscreteModelParameters().get(DataModel.DOMAIN));
    System.out.println("Global analysis model: " + ((AnalysisModel) this.dataModel.getDiscreteModelParameters().get(DataModel.GLOBAL_ANALYSIS_MODEL)).getClass().getSimpleName());
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    //The discrete model
    String method = (String) this.dataModel.getDiscreteModelParameters().get(DataModel.MODEL);
    if (method.equals(CoupledSmoothedPimMeshfreeFemModel.class.getSimpleName())) {
      this.discreteModel = new CoupledSmoothedPimMeshfreeFemModel();
    } else if (method.equals(SmoothedPimMeshfreeModel.class.getSimpleName())) { 
      this.discreteModel = new SmoothedPimMeshfreeModel();
    } else if (method.equals(CoupledMeshfreeFemModel.class.getSimpleName())) { 
      this.discreteModel = new CoupledMeshfreeFemModel();
    } else if (method.equals(MeshfreeModel.class.getSimpleName())) { 
      this.discreteModel = new MeshfreeModel();
    } else {
      throw new Exception("Invalid Meshfree Model");
    }

    //Setting the global analysis model into the discrete model
    this.discreteModel.setGlobalAnalysisModel((AnalysisModel) this.dataModel.getDiscreteModelParameters().get(DataModel.GLOBAL_ANALYSIS_MODEL));

    //Setting the problem driver into the discrete model
    this.discreteModel.setProblemDriver((ProblemDriver) this.dataModel.getDiscreteModelParameters().get(DataModel.PROBLEM_DRIVER));

    //Setting the materials list
    this.discreteModel.addMaterials(this.dataModel.getPhysicalModel().getMaterials());

    //Setting the degenerations list
    this.discreteModel.addDegenerations(this.dataModel.getPhysicalModel().getDegenerations());

    //Setting the support nodes strategy
//    this.discreteModel.setSupportNodesStrategy((SupportNodesStrategy) 
//    		this.dataModel.getDiscreteModelParameters().get(DataModel.SUPPORT_NODES_SCHEME));
    this.discreteModel.setSupportNodesStrategiesList((IHashMap<String, SupportNodesStrategy>) 
    		this.dataModel.getDiscreteModelParameters().get(DataModel.SUPPORT_NODES_SCHEMES_LIST));
    
    this.discreteModel.setInfluenceDomainsList((IHashMap<String, InfluenceDomain>) this.dataModel.getDiscreteModelParameters().get(DataModel.INFLUENCE_DOMAINS_LIST));

    //Setting the shape function
    // TODO see how to treat different shape functions
//    this.discreteModel.setShape(((ArrayList<MeshfreeShape>) this.dataModel.getDiscreteModelParameters().get(DataModel.SHAPE_FUNCTIONS_LIST)).get(0));
    this.discreteModel.setShapeFunctionsList((ArrayList<MeshfreeShape>) this.dataModel.getDiscreteModelParameters().get(DataModel.SHAPE_FUNCTIONS_LIST));

    //Setting the scalar functions list
    ListIterator<ScalarFunction> scalarFunctions = this.dataModel.getPhysicalModel().getScalarFunctions().listIterator();
    while (scalarFunctions.hasNext()) {
      this.discreteModel.add(scalarFunctions.next());
    }

    //Setting the loading combinations list
    ListIterator<LoadCombination> loadCombinations = this.dataModel.getPhysicalModel().getLoadCombinations().listIterator();
    while (loadCombinations.hasNext()) {
      this.discreteModel.add(loadCombinations.next());
    }

    /*
     * Generation of the vertices in the physical domain and of 
     * the background half-edge data structure.
     */
    this.generateVertices();

    //Transfer the attributes to the new half-edge data structure
    this.attributesTransfer();

    //Generation of the nodes.
    this.generateNodes();

    //Generation of the integration domains.
    this.generateIntegrationDomain();

    //Generation of the loadings
    this.generateLoadings();


    long endTimeTot = System.currentTimeMillis();
    System.out.println("----------------------------------------------------");
    System.out.println("Discrete model generated");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

  }

  /**
   * Transfer the attributes defined in a map of the data model to the 
   * new half-edge data structure.
   */
  @SuppressWarnings("unchecked")
  private void attributesTransfer() {
    /*
     * Transferring the attributes of the original data structure to the new one. 
     * For each face, the mid points of its edges are evaluated. If at least one 
     * of the mid points fall in one of the faces of the original data structure, 
     * the values of that face are transferred to the considered face.
     */

    ListIterator<Face> faces = this.getDiscreteModel().getDomainTopologies().get("1").getFacesList().listIterator();
    ListIterator<Loop> loops;
    ListIterator<HalfEdge> halfEdges;
    Loop loop;
    HalfEdge halfEdge;
    Edge edge;
    Face face;
    ListIterator<Face> originalFaces;
    Face originalFace;
    Boolean isInside = false;
    AnalysisModel am;
    ConstitutiveModel cm;
    Degeneration dg;
    MeshfreeShape shapeFunction;
    SupportNodesStrategy supportNodesStrategy;

    if (!(this.getDataModel().getNodalDistribution() instanceof InformedDistribution)) {

      while (faces.hasNext()) { //Cycle over the faces
        //A face of the new data structure
        face = faces.next();
        //List iterator for the faces of the original data structure
        originalFaces = this.getDataModel().getPhysicalModel().getDomainTopologies().get("1").getFacesList().listIterator();

        while (originalFaces.hasNext() & !isInside) { //Cycle over the original faces
          //A face of the original data structure
          originalFace = originalFaces.next();
          //List iterator for the loops of the face of the new data structure
          loops = face.getLoopList().listIterator();

          while (loops.hasNext() ) { //Cycle over the loops
            //A loop of the face of the new data structure
            loop = loops.next();
            //List iterator for the half-edges that compose the selected loop
            halfEdges = loop.getHalfEdgeList().listIterator();

            while (halfEdges.hasNext()) { //Cycle over the half-edges
              //A half-edge of the selected loop
              halfEdge = halfEdges.next();
              //The edge associated to the selected half-edge
              edge = halfEdge.getEdge();
              //Checking if the mid point of the edge is inside the originalFace
              isInside = edge.getMidPoint().isInsideWn(originalFace); 

              if (isInside) {
                IHashMap<String, Object> newValues = new IHashMap<>();
                IHashMap<String, Object> previousValues = (IHashMap<String, Object>) this.dataModel.getFacesAttributes().get(originalFace.getId());
                am = (AnalysisModel) previousValues.get(DataModel.ANALYSIS_MODEL);
                cm = (ConstitutiveModel) previousValues.get(DataModel.CONSTITUTIVE_MODEL);
                dg = (Degeneration) previousValues.get(DataModel.DEGENERATION);
                shapeFunction = (MeshfreeShape) previousValues.get(DataModel.SHAPE_FUNCTION);
                supportNodesStrategy = (SupportNodesStrategy) previousValues.get(DataModel.SUPPORT_NODES_SCHEME);
                newValues.put(DataModel.ANALYSIS_MODEL, am);
                newValues.put(DataModel.CONSTITUTIVE_MODEL, cm);
                newValues.put(DataModel.DEGENERATION, dg);
                newValues.put(DataModel.SHAPE_FUNCTION, shapeFunction);
                newValues.put(DataModel.SUPPORT_NODES_SCHEME, supportNodesStrategy);
                face.setValues(newValues.convertToHashMap());
              }

            } //Cycle over the half-edges
          } //Cycle over the loops
        } //Cycle over the original faces

        //Restoring the false values to the field isInside
        isInside = false;

      } //Cycle over the faces

    } else {
      
      //Loop over the faces
      while (faces.hasNext()) { 
        //The current face
        face = faces.next();
        
        IHashMap<String, Object> newValues = new IHashMap<>();
        IHashMap<String, Object> previousValues = (IHashMap<String, Object>) this.dataModel.getFacesAttributes().get(face.getId());
        am = (AnalysisModel) previousValues.get(DataModel.ANALYSIS_MODEL);
        cm = (ConstitutiveModel) previousValues.get(DataModel.CONSTITUTIVE_MODEL);
        dg = (Degeneration) previousValues.get(DataModel.DEGENERATION);
        shapeFunction = (MeshfreeShape) previousValues.get(DataModel.SHAPE_FUNCTION);
        supportNodesStrategy = (SupportNodesStrategy) previousValues.get(DataModel.SUPPORT_NODES_SCHEME);
        newValues.put(DataModel.ANALYSIS_MODEL, am);
        newValues.put(DataModel.CONSTITUTIVE_MODEL, cm);
        newValues.put(DataModel.DEGENERATION, dg);
        newValues.put(DataModel.SHAPE_FUNCTION, shapeFunction);
        newValues.put(DataModel.SUPPORT_NODES_SCHEME, supportNodesStrategy);
        face.setValues(newValues.convertToHashMap());
        
      }

    }
  }

  /**
   * Fills the initial domain with vertices, depending on the strategy 
   * prescribed by the class NodalDistribution.
   * @throws Exception 
   */
  protected abstract void generateVertices() throws Exception;

  /**
   * Generates the nodes list of the model, using the vertices of the 
   * half-edge data structure generated by the NodalDistribution class.
   */
  protected abstract void generateNodes();

  /**
   * Generates the integration domains of the problem, depending 
   * on the strategy prescribed by the class IntegrationDomainStrategy.
   */
  protected void generateIntegrationDomain() {

    System.out.println("3 - Generation of the integration domains");
    long startTime = System.currentTimeMillis();

    this.dataModel.getIntegrationDomainsStrategy().setDomainDataStructure(this.discreteModel.getDomainTopologies().get("1"));
    this.dataModel.getIntegrationDomainsStrategy().setModel(this.discreteModel);
    this.dataModel.getIntegrationDomainsStrategy().generateIntegrationDomains();

    long endTime = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Time: " + (endTime - startTime) + " ms");
  }

  /**
   * Generates the loadings of the discrete model using the 
   * informations contained in the data model.
   */
  protected abstract void generateLoadings();

  /**
   * Return the data model.
   * @return the data model
   */
  public DataModel getDataModel() {
    return dataModel;
  }

  /**
   * Set the data model.
   * @param dataModel the data model to set
   */
  public void setDataModel(DataModel dataModel) {
    this.dataModel = dataModel;
  }

  /**
   * Return the discrete model.
   * @return the discrete model
   */
  public MeshfreeModel getDiscreteModel() {
    return discreteModel;
  }

  /**
   * Set the discrete model.
   * @param discreteModel the discrete model to set
   */
  public void setDiscreteModel(MeshfreeModel discreteModel) {
    this.discreteModel = discreteModel;
  }

  /**
   * Instance factory.
   * @param st label
   * @return instance
   */
  public static MeshfreeModelGenerator createInstance(String st) {
    if (st.equals(PimModelGenerator.class.getSimpleName())) {
      return new PimModelGenerator();
    }
    return null;
  }


}
