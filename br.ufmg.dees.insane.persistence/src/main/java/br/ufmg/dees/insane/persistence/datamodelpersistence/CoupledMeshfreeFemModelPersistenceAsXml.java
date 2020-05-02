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

package br.ufmg.dees.insane.persistence.datamodelpersistence;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.CompositeReinforcedConcrete;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.datamodel.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.persistence.heds.FillHedsFromElementsData;
import br.ufmg.dees.insane.persistence.heds.FillHedsFromNodesData;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * A class for the persistence of a coupled meshfree-finite element method.
 * @author Samir Silva Saliba
 * @since August 2019
 */

public class CoupledMeshfreeFemModelPersistenceAsXml extends DiscreteModelPersistenceAsXml {

  /**
   * The discrete model.
   */
  //private CoupledMeshfreeFemModel coupledDiscreteModel;
  
  private ReturnMappingAlgorithm returnMappingAlgorithm;
  
  private Set<String> elementListForReplacement;
  
  private List<IPoint3d> regionForReplacement;

  private HalfEdgeDataStructure heds;
  
  private DataModelPersistenceAsXml dataModelPersistence;

  private String saveName;  
  
  /**
   * Fills the insane coupled meshfree-fem model from the informed file.
   * @param path the path to the file defining the discrete model
   */
  public void fillInsaneFromFile(String path) {

    System.out.println("----------------------------------------------------");
    System.out.println("Load the discrete model from the input file");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    try {

      this.saveName = path;

      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();

      //Fill the solution 
      System.out.println("Loading the solution");
      this.fillSolutionFromFile(root, ns);

      //Fill the geometric model. Later the geometric model must be associated to a discrete model
      System.out.println("Loading the geometric model");
      this.fillGeometricModelFromFile(root, ns);

//      //Fill the elements list for replacement in the coupled meshfree-fem model
//      this.fillElementListForReplacementFromFile(root, ns);
//      if (this.getGeometricModel() == null) {
//        // Fill the coupled discrete model with the elements list for replacement
//        this.fillCoupledDiscreteModelFromFile(root, ns);
//      } else {
  
        //Fill the discrete model
        this.fillDiscreteModelFromFile(root, ns);
//      }
  
      long endTimeTot = System.currentTimeMillis();
      System.out.println("----------------------------------------------------");
      System.out.println("Discrete model loaded");
      System.out.println("Total time:");
      System.out.println(endTimeTot - startTimeTot + " ms");
      System.out.println("----------------------------------------------------");

    } catch (Exception e) {
      System.out.println(e);
      // TODO: handle exception
    }
  }

  /**
   * Fill the discrete model.
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  public void fillDiscreteModelFromFile(OMElement omElement, String ns) throws Exception {
    boolean aux = false;
    //Read the element <DiscreteModel>
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (this.getGeometricModel() != null) {
      if (!(elmDiscreteModel == null)) {
        System.out.println("Loading the discrete model");
        //Read the model type
        String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();
  
        //Model instance
        this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));
  
        //Setting the geometric model into the discrete model
        this.getDiscreteModel().setDomainTopology(this.getGeometricModel());
  
        //Fill the discrete model parameters
        this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);
  
        //Fill the integration domains list
        this.fillIntegrationDomainsListFromFile(elmDiscreteModel, ns);
      }
    } else {
      aux = true;
      //Create the half edge data structure
      this.createHalfEdgeDataStructure(omElement, ns);
      
      //Instance of DataModelPersistence for store the informations about the meshfree region
      this.createMeshfreeModel(omElement, ns);
      
      //Set the meshfree model in discrete model
      this.setDiscreteModel(this.dataModelPersistence.getDataManager().getDiscreteModel());
      
      //Setting the geometric model into the discrete model
      this.getDiscreteModel().setDomainTopology(this.heds);
      
      System.out.println("Loading the discrete model");
      //Fill the supporte node selection
      OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      this.fillSupportNodeSelection(elmDiscreteModelParameters, ns);
      
      //Clear the node list created in data model persistence
      this.getDiscreteModel().getNodesList().clear();
      
      //Fill the replacement information (element list or region)
      this.fillReplacementInformationFromFile(omElement, ns);
    }
    
    //Fill the nodes list
    this.fillNodesListFromFile(elmDiscreteModel, ns);

    //Fill the elements list
    this.fillElementsListFromFile(elmDiscreteModel, ns);

    //Fill the restraints list 
    this.fillRestraintsListFromFile(elmDiscreteModel, ns);

    //Fill the loadings list
    this.fillLoadingsListFromFile(elmDiscreteModel, ns);

    //Fill the scalar functions
    this.fillScalarFunctionsFromFile(elmDiscreteModel, ns);
    this.getDiscreteModel().addScalarFunctions(this.getScalarFunctionsList());

    //Fill the loading combinations
    this.fillLoadCombinationsFromFile(elmDiscreteModel, ns);
    this.getDiscreteModel().addLoadCombinations(this.getLoadCombinationsList());
    
    
    if (aux) {
      //Remove the objects (elements and integration domains) from list
      this.removeElementsAndIntegrationDomais();
      //Write a new xml file with complete coupled model
      this.writeXmlFile();
    }
  }
  
//  /**
//   * Fill the coupled discrete model when have a elements list for replacement.
//   * @param omElement a child of the xml input file
//   * @param ns the namespace
//   * @throws Exception exception
//   */
//  public void fillCoupledDiscreteModelFromFile(OMElement omElement, String ns) throws Exception {
//    
//    //Fill the partial discrete model
//    this.fillProblemDriverAndGlobalAnalysisModelFromFile(omElement, ns);
//    
//    //Create the half edge data structure
//    this.createHalfEdgeDataStructure(omElement, ns);
//    
//    //Instance of DataModelPersistence for store the informations about the meshfree region
//    this.createMeshfreeModel(omElement, ns);
//    
//    //Set the meshfree model in discrete model
//    this.setDiscreteModel(this.dataModelPersistence.getDataManager().getDiscreteModel());
//    
//    //Setting the geometric model into the discrete model
//    this.getDiscreteModel().setDomainTopology(this.heds);
//    
//    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
//    //Fill the nodes list
//    this.getDiscreteModel().getNodesList().clear();
//    this.fillNodesListFromFile(elmDiscreteModel, ns);
//
//    //Include the element list in the model
//    this.fillElementsListFromFile(elmDiscreteModel, ns);
//    
//    //Fill the supporte node selection
//    OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
//    this.fillSupportNodeSelection(elmDiscreteModelParameters, ns);
//    
//    //Fill the restraints list 
//    this.fillRestraintsListFromFile(elmDiscreteModel, ns);
//
//    //Fill the loadings list
//    this.fillLoadingsListFromFile(elmDiscreteModel, ns);
//
//    //Fill the scalar functions
//    this.fillScalarFunctionsFromFile(elmDiscreteModel, ns);
//    this.getDiscreteModel().addScalarFunctions(this.getScalarFunctionsList());
//
//    //Fill the loading combinations
//    this.fillLoadCombinationsFromFile(elmDiscreteModel, ns);
//    this.getDiscreteModel().addLoadCombinations(this.getLoadCombinationsList());
//
//    //Remove the objects (elements and integration domains) from list
//    boolean mf;
//    String elemLabel;
//    for (int i = 0; i < this.getDiscreteModel().getElementsList().size(); i++) {
//      mf = false;
//      elemLabel = this.getDiscreteModel().getElementsList().get(i).getLabel();
//      for (String label : this.elementListForReplacement) {
//        if (label.equals(elemLabel)) {
//          mf = true;
//        }
//      }
//      if (mf) {
//        this.getDiscreteModel().getElementsList().remove(this.getDiscreteModel().getElement(elemLabel));
//        i--;
//      } else {
//        this.getDiscreteModel().getIntegrationDomains().remove(this.getDiscreteModel().getIntegrationDomain("SD-"+elemLabel));
//      }
//    }
//    
//    //Write a new xml file with complete coupled model
//    this.writeXmlFile();
//  }
  
  /**
   * This method fill the elements list.
   * 
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public void fillElementsListFromFile(OMElement omElement, String ns) throws Exception {
    Element elm;
    Shape shp;
    ConstitutiveModel cm;

    String text;

    OMElement xmlElement;

    // ***TAGS FOR ELEMENTS DATA INPUT***
    // Read "<ElementList ...>"
    OMElement elementListElement = omElement.getFirstChildWithName(new QName(ns, "ElementList"));
    if (!(elementListElement == null)) {
      elm = null;
      Iterator<OMElement> elementListIter = elementListElement.getChildElements();
      while (elementListIter.hasNext()) {
        OMElement elementNode = elementListIter.next();

        // read each Element
        if (!(elementNode == null) && (elementNode.getLocalName().trim().equals("Element"))) {

          // Creating Element
          String att = elementNode.getAttributeValue(new QName(null, "class")).trim();
          int endIndex = att.length();
          int beginIndex = att.lastIndexOf(".");
          String shapeId = att.substring(beginIndex + 1, endIndex);
          String elmId = att.substring(0, beginIndex);

          if (this.getDiscreteModel().getShape(shapeId) == null) {
            shp = Shape.createInstance(shapeId);
            this.getDiscreteModel().add(shp);
          }

          elm = Element.createInstance(elmId);
          elm.setShape(this.getDiscreteModel().getShape(shapeId));
          elm.setMyProblemDriver(this.getDiscreteModel().getProblemDriver());
          if (elmId.equals("ParametricElement.Bar")) {
            // Read "<IntegrationPointType>" para Elements do tipo
            // "ParametricElement.Bar"
            xmlElement = elementNode.getFirstChildWithName(new QName(ns, "IntegrationPointType"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              ((Bar) elm).setIntegrationPointType(Integer.parseInt(text));
            } else {
              ((Bar) elm).setIntegrationPointType(0);
            }
            // end a Read "<IntegrationPointType>"
          }

          elm.setLabel(elementNode.getAttributeValue(new QName(null, "label")).trim());

          if (elementNode.getAttribute(new QName(null, "info")) != null) {
            elm.setInfo(elementNode.getAttributeValue(new QName(null, "info")).trim());
          }

          // Read "<Incidence ...>"
          xmlElement = elementNode.getFirstChildWithName(new QName(ns, "Incidence"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            while (stk.hasMoreTokens()) {
              elm.addNode(this.getDiscreteModel().getNode(stk.nextToken()));
            }
          }
        } // end a Read "<Incidence ...>"

        // Read "<IntegrationOrder>"
        xmlElement = elementNode.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          StringTokenizer stk = new StringTokenizer(text, " ");
          int[] io = new int[stk.countTokens()];
          int i = 0;
          while (stk.hasMoreTokens()) {
            io[i] = Integer.parseInt(stk.nextToken());
            i++;
          }
          ((ParametricElement) elm).setIntegrationOrder(io);
        } // end a Read "<IntegrationOrder>"

        // Read "<ProblemDriver>"
        xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ProblemDriver"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          ProblemDriver pr = ProblemDriver.createInstance(text);
          elm.setMyProblemDriver(pr);
        } // end of Read "<ProblemDriver>"

        // Read "<ConstitutiveModel>"
        xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          String anlModel;
          if (this.getDiscreteModel().getGlobalAnalysisModel() instanceof CompositeReinforcedConcrete) {
            anlModel = ((CompositeReinforcedConcrete) this.getDiscreteModel().getGlobalAnalysisModel()).getParentAnalysisModel().getLabel();
          } else {
            anlModel = this.getDiscreteModel().getGlobalAnalysisModel().getLabel();
          }

          cm = ConstitutiveModel.createInstance(text, anlModel);
          if (cm instanceof UnifiedConstitutiveModel) {
            if (((UnifiedConstitutiveModel) cm).getFilter() instanceof ElastoPlasticConstitutiveModelFilter) {
              ((ElastoPlasticConstitutiveModelFilter) ((UnifiedConstitutiveModel) cm).getFilter()).setReturnMappingAlgorithm(returnMappingAlgorithm);
            }
          }
          if (cm != null) {
            this.getDiscreteModel().add(cm);
          } else {
            throw new Exception("Invalid ConstitutiveModel");
          }
          cm = this.getDiscreteModel().getConstitutiveModel(text);
          elm.setConstitutiveModel(cm);
        } // end of Read "<ConstitutiveModel...>"

        // Read "<ElmDegenerations>"
        xmlElement = elementNode.getFirstChildWithName(new QName(ns, "ElmDegenerations"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          elm.addDegeneration(this.getDiscreteModel().getDegeneration(text));
        } // end a Read "<ElmDegenerations>"

        // Read "<AnalysisModel...>"
        xmlElement = elementNode.getFirstChildWithName(new QName(ns, "AnalysisModel"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          if (this.getDiscreteModel().getAnalysisModel(text) == null) {
            this.getDiscreteModel().add(AnalysisModel.createInstance(text));
          }
          elm.setAnalysisModel(this.getDiscreteModel().getAnalysisModel(text));
        } // end of Read "<AnalysisModel...>"

        this.getDiscreteModel().add(elm);
        
        if (this.regionForReplacement != null) {
          this.fillElementListForReplacement(elm);
        }
      } // end of each Element
    } // end of while (ElementListIter.hasNext())
  } // end of ElementListElement
  
  /**
   * This method fill the informations about the replacement type (elements label or region).
   * 
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public void fillReplacementInformationFromFile(OMElement omElement, String ns) throws Exception {
    //Auxiliary string attribute
    OMElement xmlElement;
    String text;
    IPoint3d coord;
    
    this.elementListForReplacement = new HashSet<String>();
    OMElement elmElementListForReplacement = omElement.getFirstChildWithName(new QName(ns, "ElementListForReplacement"));
    if (!(elmElementListForReplacement == null)) {
      System.out.println("Loading the element list for replacement");
      //Read the <ElementLabel>
      OMElement elmElementLabel = elmElementListForReplacement.getFirstChildWithName(new QName(ns, "ElementLabel"));
      if (!(elmElementLabel == null)) {
        text = elmElementLabel.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
        while (stk.hasMoreTokens()) {
          this.elementListForReplacement.add(stk.nextToken());
        }
      }
    }
    OMElement regionForReplacement = omElement.getFirstChildWithName(new QName(ns, "RegionForReplacement"));
    if (!(regionForReplacement == null)) {
      this.regionForReplacement = new ArrayList<IPoint3d>();
      Iterator<OMElement> vertexIterator = regionForReplacement.getChildElements();
      while (vertexIterator.hasNext()) {
        //This <Node>
        OMElement elmVertex = vertexIterator.next();
        if (!(elmVertex == null) && elmVertex.getLocalName().trim().equals("Vertex")) {
          //The <Coord>
          xmlElement = elmVertex.getFirstChildWithName(new QName(ns, "Coord"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            coord = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            coord.setX(Double.parseDouble(stk.nextToken()));
            coord.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              coord.setZ(Double.parseDouble(stk.nextToken()));
            }
            this.regionForReplacement.add(coord);
          } //End of <Coord>
        }
      }
    }
  }
  
  /**
   * This method creates the HEDS for discrete model.
   * 
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  public void createHalfEdgeDataStructure(OMElement omElement, String ns) throws Exception {
    this.heds = new HalfEdgeDataStructure();
    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    LinkedList<Edge> edges = new LinkedList<Edge>();
    LinkedList<Face> faces = new LinkedList<Face>();
    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    
    //Fill the halfedge structure with void components
    heds.setEdgesList(edges);
    heds.setFacesList(faces);
    heds.setVerticesList(vertices);
    
    //Fill the partial discrete model
    this.fillProblemDriverAndGlobalAnalysisModelFromFile(omElement, ns);
    
    //Set the problemDriver and GlobalAnalysisModel to HEDS
    heds.setValue("ProblemDriver", this.getDiscreteModel().getProblemDriver().getLabel());
    heds.setValue("GlobalAnalysisModel", this.getDiscreteModel().getGlobalAnalysisModel().getLabel());

    //Read the <DiscreteModel>
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      FillHedsFromNodesData.fillNodesListFromFile(heds, verticesMap, elmDiscreteModel, ns);
      OMElement elementListElement = elmDiscreteModel.getFirstChildWithName(new QName(ns, "ElementList"));
      FillHedsFromElementsData.fillElementsListFromFile(heds, verticesMap, elementListElement, ns);
    }
    
    //Provisório
    this.removeDuplicateEdges();
  }
  
  /**
   * This method partially fills the parameters of the discrete model.
   * 
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  public void fillProblemDriverAndGlobalAnalysisModelFromFile(OMElement omElement, String ns) throws Exception {
    
    String text;
    
    //Read the element <DiscreteModel>
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      //Read the model type
      String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();

      //Model instance
      this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));
      
      OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      //Read the <ProblemDriver>
      if (!(elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ProblemDriver")) == null)) {
        text = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ProblemDriver")).getText().trim();
        ProblemDriver pbd = ProblemDriver.createInstance(text);
        if (pbd == null) {
          throw new Exception("Invalid ProblemDriver");
        }
        //Adding the problem driver to the discrete model
        this.getDiscreteModel().setProblemDriver(pbd);

      } //End of <ProblemDriver>

      //Read the <GlobalAnalysisModel>
      if (!(elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel")) == null)) {
        text = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel")).getText().trim();
        AnalysisModel am = AnalysisModel.createInstance(text);

        //Adding the analysis model to the discrete model
        this.getDiscreteModel().setGlobalAnalysisModel(am);

      } //End the <GlobalAnalysisModel>
    }    
  }
  
  /**
   * This method creates a meshfree model from elements.
   * 
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  public void createMeshfreeModel(OMElement omElement, String ns) throws Exception {
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
      //Instance of DataModelPersistence for store the informations about the meshfree region
      this.dataModelPersistence = new DataModelPersistenceAsXml();
      
      this.dataModelPersistence.fillSolutionFromFile(omElement, ns);
      this.dataModelPersistence.getDataModel().addDiscreteModelParameters(DataModel.SOLUTION, this.getSolution());
      
      //Set the PhysicalModel with halfedge data structure
      this.dataModelPersistence.getDataModel().setPhysicalModel(new PhysicalModel());
      this.dataModelPersistence.getDataModel().getPhysicalModel().setDomainTopology(this.heds);
      
      OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      //Fill the materials list
      this.dataModelPersistence.fillMaterialsFromFile(elmDiscreteModelParameters, ns);
      this.dataModelPersistence.getDataModel().getPhysicalModel().addMaterials(this.dataModelPersistence.getMaterials());

      //Fill the degenerations list
      this.dataModelPersistence.fillDegenerationsFromFile(elmDiscreteModelParameters, ns);
      this.dataModelPersistence.getDataModel().getPhysicalModel().addDegenerations(this.dataModelPersistence.getDegenerations());

      //Fill data manager
      this.dataModelPersistence.fillDataManager(elmDiscreteModel, ns);
      
      //Create the meshfree region
      this.dataModelPersistence.getDataManager().generateDiscreteModel();
      
      for (IntegrationDomain id : this.dataModelPersistence.getDataManager().getDiscreteModel().getIntegrationDomains()) {
        id.setSupportNodesStrategy("default");
      }
  }
  
  /**
   * Remove the elements and integration domains from list
   */
  public void removeElementsAndIntegrationDomais() {
    // auxiliary
    boolean mf;
    String elemLabel;
    for (int i = 0; i < this.getDiscreteModel().getElementsList().size(); i++) {
      mf = false;
      elemLabel = this.getDiscreteModel().getElementsList().get(i).getLabel();
      for (String label : this.elementListForReplacement) {
        if (label.equals(elemLabel)) {
          mf = true;
        }
      }
      if (mf) {
        this.getDiscreteModel().getElementsList().remove(this.getDiscreteModel().getElement(elemLabel));
        i--;
      } else {
        this.getDiscreteModel().getIntegrationDomains().remove(this.getDiscreteModel().getIntegrationDomain("SD-"+elemLabel));
      }
    }
  }

  /**
   * This method writes a new xml file with complete coupled model.
   */
  public void writeXmlFile() {
    this.init();
    String aux = saveName.replace(".xml", "");
//    String path = fileChooser.getSelectedFile().getPath().replaceAll(saveName, "");
    String path = File.separator + aux + "_NEW.xml";
    this.setPath(path);
    this.fillFileFromInputData();
    this.serializeTreeIntoXmlDocument(path);    
  }

 /**
  * Fill the element list for replacement to meshfree 
  * @param elm a element of whole list
  */
  public void fillElementListForReplacement(Element elm) {
    double xcg = 0.0;
    double ycg = 0.0;
    boolean isInsideRegion = false;
    
    if (elm.getIncidence().size() == 3) {
      xcg = (elm.getNode(0).getCoords()[0] + elm.getNode(1).getCoords()[0] + elm.getNode(2).getCoords()[0]) / 3.0;
      ycg = (elm.getNode(0).getCoords()[1] + elm.getNode(1).getCoords()[1] + elm.getNode(2).getCoords()[1]) / 3.0;
    } else {
      System.out.println("Necessary implement the method for quadrilateral elements!!!");
    }
    
    if (this.regionForReplacement.size() == 2) {
      isInsideRegion = this.isInsideRectangle(xcg, ycg, this.regionForReplacement.get(0), this.regionForReplacement.get(1));
    }
    
    if (isInsideRegion) {
      this.elementListForReplacement.add(elm.getLabel());
      System.out.println(elm.getLabel());
    }
    
  }
  
  /**
   * This method verify if the point is inside a rectangle
   * @param xcg coordinate x of the point
   * @param ycg coordinate y of the point
   * @param vertexA vertex of the diagonal of a rectangle 
   * @param vertexB vertex of the diagonal of a rectangle
   * @return boolean
   */
  public boolean isInsideRectangle(double xcg, double ycg, IPoint3d vertexA, IPoint3d vertexB) {
    double xmin = 0.0;
    double xmax = 0.0;
    double ymin = 0.0;
    double ymax = 0.0;
    
    if(vertexA.getX() > vertexB.getX()) {
      xmax = vertexA.getX();
      xmin = vertexB.getX();
    } else {
      xmax = vertexB.getX();
      xmin = vertexA.getX();
    }
    
    if (vertexA.getY() > vertexB.getY()) {
      ymax = vertexA.getY();
      ymin = vertexB.getY();
    } else {
      ymax = vertexB.getY();
      ymin = vertexA.getY();
    }
    
    // verify xmin <= xcg <= xmax and ymin <= ycg <= ymax if true the point is inside the rectangle
    return (xcg >= xmin && xcg <= xmax && ycg >= ymin && ycg <= ymax);
  }
  
  // Método provisório até correção da HEDS
  public void removeDuplicateEdges() {
    boolean sameVertex = false;
    ArrayList<Edge> remove = new ArrayList<Edge>();
    for (Edge edge : this.heds.getEdgesList()) {
      String vId = edge.getId();
      String vStart = edge.getVStart().getId();
      String vEnd = edge.getVEnd().getId();
      for (Edge aresta : this.heds.getEdgesList()) {
        String aId = aresta.getId();
        String aStart = aresta.getVStart().getId();
        String aEnd = aresta.getVEnd().getId();
        if (!aId.equals(vId)) {
          if (aStart.equals(vStart) || aStart.equals(vEnd)) {
            if (aEnd.equals(vStart) || aEnd.equals(vEnd)) {
              sameVertex =  true;
              if (remove.size() != 0) {
                for (Edge e : remove) {
                  if (e.getId().equals(vId)) {
                    sameVertex = false;
                  }
                }
              }
            }
          }
        }
//        if (aresta.isSimilarTo(edge) && !aId.equals(vId)) {
//          sameVertex =  true;          
//        }
        if (sameVertex) {
          sameVertex = false;
          for (Face face : this.heds.getFacesList()) {
            for (Loop l : face.getLoopList()) {
              for (HalfEdge e : l.getHalfEdgeList()) {
                String id = e.getEdge().getId();
                if (id.equals(aId)) {
//                  System.out.println("Edge: " + aId);
                  e.setEdge(edge);
                  remove.add(aresta);
                }
              }
            }
          }
        }
      }
    }
//    System.out.println("Remove list size: " + remove.size());
//    for (Edge edge : remove) {
//      System.out.println("Edge removed: " + edge.getId());
//      this.heds.getEdgesList().remove(edge);
//    }
  }
}
