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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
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
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.persistence.heds.FillHedsFromElementsData;
import br.ufmg.dees.insane.persistence.heds.FillHedsFromNodesData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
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
  private ReturnMappingAlgorithm returnMappingAlgorithm;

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

      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();

      //Fill the solution 
      System.out.println("Loading the solution");
      this.fillSolutionFromFile(root, ns);

      //Fill the geometric model. Later the geometric model must be associated to a discrete model
      System.out.println("Loading the geometric model");
      this.fillGeometricModelFromFile(root, ns);

      //Fill the discrete model
      System.out.println("Loading the discrete model");
      this.fillDiscreteModelFromFile(root, ns);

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

    //Read the element <DiscreteModel>
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      //Read the model type
      String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();

      //Model instance
      this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));

      //Setting the geometric model into the discrete model
      this.getDiscreteModel().setDomainTopology(this.getGeometricModel());

      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillNodesListFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillElementsListFromFile(elmDiscreteModel, ns);
      
      //Fill the element list for replacement
      this.fillMeshfreeRegionInformationFromFile(omElement, ns);
      
      //Fill the integration domains list
      this.fillIntegrationDomainsListFromFile(elmDiscreteModel, ns);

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
    }
  }
  
  /**
   * This method fill the elements list.
   * 
   * @param fileName the with data.
   * @throws Exception The exception.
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
      } // end of each Element
    } // end of while (ElementListIter.hasNext())
  } // end of ElementListElement
  
  
  /**
   * Fill the element list for replacement to a meshfree region.
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception 
   */
  public void fillMeshfreeRegionInformationFromFile(OMElement omElement, String ns) throws Exception {
    //Auxiliary string attribute
    String text;
    
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    LinkedList<Edge> edges = new LinkedList<Edge>();
    LinkedList<Face> faces = new LinkedList<Face>();
    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    
    heds.setEdgesList(edges);
    heds.setFacesList(faces);
    heds.setVerticesList(vertices);
    heds.setValue("ProblemDriver", this.getDiscreteModel().getProblemDriver().getLabel());
    heds.setValue("GlobalAnalysisModel", this.getDiscreteModel().getGlobalAnalysisModel().getLabel());
    
    //Read the <DiscreteModel>
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      //Read the <DiscreteModelParameters>
      OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      if (!(elmDiscreteModelParameters == null)) {
        //Read the element <ElementListForReplacement>
        OMElement elmElementListForReplacement = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ElementListForReplacement"));
        if (!(elmElementListForReplacement == null)) {
          System.out.println("Loading the element list for replacement");
          this.elementListForReplacement = new HashSet<String>();
          //Read the <ElementLabel>
          OMElement elmElementLabel = elmElementListForReplacement.getFirstChildWithName(new QName(ns, "ElementLabel"));
          if (!(elmElementLabel == null)) {
            text = elmElementLabel.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            while (stk.hasMoreTokens()) {
              this.elementListForReplacement.add(stk.nextToken());
            }
          }
        
        
          FillHedsFromNodesData.fillNodesListFromFile(heds, verticesMap, elmDiscreteModel, ns);
          OMElement elementListElement = elmDiscreteModel.getFirstChildWithName(new QName(ns, "ElementList"));
          FillHedsFromElementsData.fillElementsListFromFile(heds, verticesMap, elementListElement, ns);
          
          //Instance of DataModelPersistence for store the informations about the meshfree region 
          this.dataModelPersistence = new DataModelPersistenceAsXml();
          this.dataModelPersistence.fillDataManager(elmDiscreteModel, ns);
          
          this.dataModelPersistence.getDataModel().setPhysicalModel(new PhysicalModel());
          this.dataModelPersistence.getDataModel().getPhysicalModel().setDomainTopology(new HalfEdgeDataStructure());
          this.dataModelPersistence.getDataModel().getPhysicalModel().getDomainTopology().setVerticesList(heds.getVerticesList());
          this.dataModelPersistence.getDataModel().getPhysicalModel().getDomainTopology().setEdgesList(heds.getEdgesList());
          
          this.dataModelPersistence.getDataModel().getPhysicalModel().addMaterials(this.getDiscreteModel().getMaterialsList());
          for (Degeneration d : this.getDiscreteModel().getDegenerationsList()) {
            this.dataModelPersistence.getDataModel().getPhysicalModel().addDegeneration(d);
          }
  
          HashMap<String, Object> faceAttributesMap = new HashMap<>();
  
          for (String label : this.getElementListForReplacement()) {
            this.dataModelPersistence.getDataModel().getPhysicalModel().getDomainTopology().addFace(heds.getFace(label));
            faceAttributesMap.put(DataModel.ANALYSIS_MODEL, this.getDiscreteModel().getElement(label).getAnalysisModel());
            faceAttributesMap.put(DataModel.CONSTITUTIVE_MODEL, this.getDiscreteModel().getElement(label).getConstitutiveModel());
            faceAttributesMap.put(DataModel.DEGENERATION, this.getDiscreteModel().getDegenerationsList().get(0));
            this.dataModelPersistence.getDataModel().addFaceAttribute(label, faceAttributesMap);
            this.getDiscreteModel().getElementsList().remove(this.getDiscreteModel().getElement(label));
          }
  
          this.dataModelPersistence.getDataManager().generateDiscreteModel();
          ArrayList<MeshfreeShape> sf;
          
          sf = (ArrayList<MeshfreeShape>) this.dataModelPersistence.getDataModel().getDiscreteModelParameters().get(DataModel.SHAPE_FUNCTIONS_LIST);
          this.getDiscreteModel().setShape((MeshfreeShape)sf.get(0));
          this.getDiscreteModel().setDomainTopology(this.dataModelPersistence.getDataManager().getDiscreteModel().getDomainTopology());
          this.getDiscreteModel().setIntegrationDomains(this.dataModelPersistence.getDataManager().getDiscreteModel().getIntegrationDomains());
          for (IntegrationDomain id : this.getDiscreteModel().getIntegrationDomains()) {
            id.setSupportNodesStrategy("default");
          }
        }
      } // End of <DiscreteModelParametes>
    } // End of <DiscreteModel>
  } // End of fillMeshfreeRegionInformationFromFile
  
  
  
  
}
