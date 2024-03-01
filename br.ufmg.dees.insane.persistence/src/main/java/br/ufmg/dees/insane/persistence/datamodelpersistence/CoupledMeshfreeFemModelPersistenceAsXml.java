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
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.RemoveVertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.datamodel.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPim2dVoronoiStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad;
import br.ufmg.dees.insane.model.modeldatamanager.LocalizationAnalysisDataManager;
import br.ufmg.dees.insane.persistence.heds.FillHedsFromElementsData;
import br.ufmg.dees.insane.persistence.heds.FillHedsFromNodesData;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.map.IHashMap;

import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Observable;
import java.util.Set;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * A class for the persistence of a coupled meshfree-finite element method.
 * @author Samir Silva Saliba
 * @since August 2019, last modification august 2020
 */

public class CoupledMeshfreeFemModelPersistenceAsXml extends DiscreteModelPersistenceAsXml {

  /**
   * The discrete model.
   */
  //private CoupledMeshfreeFemModel coupledDiscreteModel;
  
  private ReturnMappingAlgorithm returnMappingAlgorithm;
  
  private Set<String> elementListForReplacement;  
  private List<IPoint3d> regionForReplacement;
  
  //private HalfEdgeDataStructure heds;
  private IHashMap<String, HalfEdgeDataStructure> domainTopologies;
  
  private DataModelPersistenceAsXml dataModelPersistence;
  
//  private boolean isLocalization;
  private boolean isAdaptive;
  
  private boolean isRestricted;

  private String saveName;  
  
  private String path = "";
  
  private File csvLocalizationInfoFile;
  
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

      //Fill the discrete model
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
    boolean aux = false;
    //Read the element <DiscreteModel>
    OMElement elmElementListForReplacement = omElement.getFirstChildWithName(new QName(ns, "ElementListForReplacement"));
    OMElement regionForReplacement = omElement.getFirstChildWithName(new QName(ns, "RegionForReplacement"));
    
    OMElement additionalVariableRestricted = omElement.getFirstChildWithName(new QName(ns, "AdditionalVariableRestrictedtoRegionForReplacement"));
    if(additionalVariableRestricted != null) {
      this.isRestricted = Boolean.parseBoolean(additionalVariableRestricted.getText().trim());
    }

    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    
    //Fill the adaptive analysis
    OMElement xmlElement = elmDiscreteModel.getFirstChildWithName(new QName(ns, "AdaptiveAnalysis"));
    if (!(xmlElement == null)) {
      this.isAdaptive = Boolean.parseBoolean(xmlElement.getText().trim());
    }
    
//    //Fill the localization analysis
//    this.fillLocalizationAnalysisFromFile(elmDiscreteModel, ns);

    if (this.isAdaptive && regionForReplacement == null && elmElementListForReplacement == null) {
      this.fillAdaptiveDiscreteModelFromFile(omElement, ns);
      this.fillAdaptiveCoupledModelParameters(elmDiscreteModel, ns);
    } else if (!this.isAdaptive && regionForReplacement == null && elmElementListForReplacement == null) {
      this.fillCombinedDiscreteModelFromFile(omElement, ns);
    } else {
      aux = true;
      this.fillSubstituteDiscreteModelFromFile(omElement, ns);
    }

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
  
  
  private void fillCombinedDiscreteModelFromFile(OMElement omElement, String ns) throws Exception {
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      System.out.println("Loading the discrete model");
      //Read the model type
      String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();

      //Model instance
      this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));

      //Setting the geometric model into the discrete model
      this.getDiscreteModel().setDomainTopologies(this.getGeometricModels());

      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillNodesListFromFile(elmDiscreteModel, ns);

      this.fillIntegrationCellsVerticesListFromFile(elmDiscreteModel, ns);
      
      //Fill the integration domains list
      this.fillIntegrationDomainsListFromFile(elmDiscreteModel, ns);
    }
  }
  
  private void fillSubstituteDiscreteModelFromFile(OMElement omElement, String ns) throws Exception {
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      System.out.println("Loading the discrete model");
      //Read the model type
      String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();

      //Model instance
      this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));
    
      //Create the half edge data structure
      this.createHalfEdgeDataStructure(omElement, ns);
      
      //Instance of DataModelPersistence for store the informations about the meshfree region
      this.createMeshfreeModel(omElement, ns);
      
      //Set the meshfree model in discrete model
      this.setDiscreteModel(this.dataModelPersistence.getDataManager().getDiscreteModel());
      
      //Setting the geometric model into the discrete model
      this.getDiscreteModel().setDomainTopologies(domainTopologies);
      
      System.out.println("Loading the discrete model");
      //Fill the supporte node selection
      OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      this.fillSupportNodeSelection(elmDiscreteModelParameters, ns);
      
      //Clear the node list created in data model persistence
      this.getDiscreteModel().getNodesList().clear();
      
      //Fill the replacement information (element list or region)
      this.fillReplacementInformationFromFile(omElement, ns);
  
      //Fill the nodes list
      this.fillNodesListFromFile(elmDiscreteModel, ns);
    }
  }
  
  private void fillAdaptiveDiscreteModelFromFile(OMElement omElement, String ns) throws Exception {
    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
    if (!(elmDiscreteModel == null)) {
      System.out.println("Loading the discrete model");
      //Read the model type
      String discreteModelType = elmDiscreteModel.getAttributeValue(new QName(null, "class")).trim();
    
      //Model instance
      this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));
  
      //Create the half edge data structure
      this.createHalfEdgeDataStructure(omElement, ns);
      ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setFemHeds(this.domainTopologies.get("1"));
//      ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setInitialFemHeds(this.domainTopologies.get("1").clone());
        //this.createMeshfreeModel(omElement, ns);
  //      ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setIntegrationDomainStragtegy(this.dataModelPersistence.getDataModel().getIntegrationDomainsStrategy());
    //  ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setIntegrationDomainStragtegy(new NsPim2dStrategy());
    
      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);
  
      //Fill the meshfree model parameters
      this.fillMeshfreeModelParametersFromFile(elmDiscreteModel, ns);
      
      //Fill the nodes list
      this.fillNodesListFromFile(elmDiscreteModel, ns);
    
      ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setDomainTopologies(new IHashMap<String, HalfEdgeDataStructure>());
      ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setAdaptive(isAdaptive);
      
//      // setting the localization analysis in the model
//      LocalizationAnalysisDataManager localizationDm = null;
//      localizationDm = new LocalizationAnalysisDataManager(this.getDiscreteModel());
//      localizationDm.setActive(isLocalization);
//      this.getDiscreteModel().setLocalizationDataManager(localizationDm);
    }
  }
  
  /**
   * Fill the meshfree model parameters.
   * @param omElement the child of the XML input file containing the nodes list
   * @param ns the namespace
   */
  public void fillMeshfreeModelParametersFromFile(OMElement omElement, String ns) {

    try {
      OMElement elmDiscreteModelParameters = omElement.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      if (!(elmDiscreteModelParameters == null)) {
        OMElement discretizationStrategy = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "DiscretizationStrategy"));
        if (discretizationStrategy != null) {
          //Set nodal distribution strategy
          OMElement nodalDistributionStrategy = discretizationStrategy.getFirstChildWithName(new QName(ns, "NodalDistributionStrategy"));
          String nodalDistributionStrategyType = nodalDistributionStrategy.getAttributeValue(new QName(null, "type")).trim();
          ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setValues("NodalDistributionStrategy", nodalDistributionStrategyType);
          
          //Set integration domain strategy
          OMElement integrationDomainsStrategy = discretizationStrategy.getFirstChildWithName(new QName(ns, "IntegrationDomainsStrategy"));
          String integrationDomainsStrategyType = integrationDomainsStrategy.getAttributeValue(new QName(null, "type")).trim();
          int[] integrationOrder = {0, 0, 0};
          if (!(integrationDomainsStrategy.getAttributeValue(new QName(null, "intOrd")) == null)) {
            integrationOrder[0] = Integer.parseInt(integrationDomainsStrategy.getAttributeValue(new QName(null, "intOrd")).trim());
          }          
          IntegrationDomainStrategy ids;
          if (integrationDomainsStrategyType.equals(NsPim2dStrategy.class.getSimpleName())) {
            ids = new NsPim2dStrategy();
            ids.setIntegrationOrder(integrationOrder);
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setIntegrationDomainStrategy(ids);
          } else if (integrationDomainsStrategyType.equals(EsPim2dStrategy.class.getSimpleName())) {
            ids = new EsPim2dStrategy();
            ids.setIntegrationOrder(integrationOrder);
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setIntegrationDomainStrategy(ids);
          } else if (integrationDomainsStrategyType.equals(CsPimTriangular2dStrategy.class.getSimpleName())) {
            ids = new CsPimTriangular2dStrategy();
            ids.setIntegrationOrder(integrationOrder);
            String cells = integrationDomainsStrategy.getAttributeValue(new QName(null, "cells")).trim();
            ((CsPimTriangular2dStrategy) ids).setNumberOfCells(Integer.valueOf(cells));
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setIntegrationDomainStrategy(ids);
          } else if (integrationDomainsStrategyType.equals(NsPim2dVoronoiStrategy.class.getSimpleName())) {
        	  ids = new NsPim2dVoronoiStrategy();
              ids.setIntegrationOrder(integrationOrder);
              ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setIntegrationDomainStrategy(ids);
          }
        }
      }
      
    } catch (Exception e) {
      // TODO: handle exception
    }
  }  
  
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
          
          if(text.equals(PhaseFieldPhysicallyNonLinearPressureLoad.class.getSimpleName())) {
            OMElement pLoad = xmlElement.getFirstChildWithName(new QName(ns, "PressureLoad"));
            text = pLoad.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " ");
              int cont = stk.countTokens();
              for (int i = 0; i < cont; i++) {
                ((PhaseFieldPhysicallyNonLinearPressureLoad) pr).setPressureLoadValue(Double.parseDouble(stk.nextToken()));
              } 
          }
          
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
    } else {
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
  }
  
  /**
   * This method creates the HEDS for discrete model.
   * 
   * @param omElement a child of the xml input file
   * @param ns the namespace
   * @throws Exception exception
   */
  public void createHalfEdgeDataStructure(OMElement omElement, String ns) throws Exception {
    this.domainTopologies = new IHashMap<String, HalfEdgeDataStructure>();
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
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
    
    domainTopologies.put("1", heds);    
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
//      this.setDiscreteModel((MeshfreeModel) Model.createInstance(discreteModelType));
      OMElement elmDiscreteModelParameters = elmDiscreteModel.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      //Read the <ProblemDriver>
      OMElement xmlProblemDriver = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ProblemDriver"));
      if (!(xmlProblemDriver == null)) {
        text = xmlProblemDriver.getText().trim();
        ProblemDriver pbd = ProblemDriver.createInstance(text);
        if(text.equals(PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad.class.getSimpleName())) {
          OMElement pLoad = xmlProblemDriver.getFirstChildWithName(new QName(ns, "PressureLoad"));
          text = pLoad.getText().trim();
          StringTokenizer stk = new StringTokenizer(text, " ");
            int cont = stk.countTokens();
            for (int i = 0; i < cont; i++) {
              ((PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad) pbd).setPressureLoadValue(Double.parseDouble(stk.nextToken()));
            } 
        }    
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
    //Instance of DataModelPersistence for store the informations about the meshfree region
    this.dataModelPersistence = new DataModelPersistenceAsXml();

    this.dataModelPersistence.fillSolutionFromFile(omElement, ns);
    this.dataModelPersistence.getDataModel().addDiscreteModelParameters(DataModel.SOLUTION, this.getSolution());

    //Set the PhysicalModel with halfedge data structure
    this.dataModelPersistence.getDataModel().setPhysicalModel(new PhysicalModel());
    this.dataModelPersistence.getDataModel().getPhysicalModel().setDomainTopologies(this.domainTopologies);

    OMElement elmDiscreteModel = omElement.getFirstChildWithName(new QName(ns, "DiscreteModel"));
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
  }
  
  /**
   * Remove the elements and integration domains from list.
   */
  public void removeElementsAndIntegrationDomais() {
    String elemLabel;
    boolean mf = false;
    HashSet<Vertex> vertexRemain = new HashSet<Vertex>();
    HalfEdgeDataStructure heds = this.domainTopologies.get("1");
    
    for (int i = 0; i < this.getDiscreteModel().getElementsList().size(); i++) {
      elemLabel = this.getDiscreteModel().getElementsList().get(i).getLabel();
      Iterator<String> elemList = this.elementListForReplacement.iterator();
      while (elemList.hasNext() && !mf) {
        mf = elemList.next().equals(elemLabel);
      }
      if (mf) {
        Face f = heds.getFace(elemLabel);
        for (int j = 0; j < f.getVertices().size(); j++) {
          vertexRemain.add(f.getVertices().get(j));
        }
        this.getDiscreteModel().getElementsList().remove(this.getDiscreteModel().getElement(elemLabel));
        i--;
        mf = false;
      }
    }

    for (int j = 0; j < heds.getVerticesList().size(); j++) {
      boolean remove = true;
      Iterator<Vertex> vIterator = vertexRemain.iterator();
      while (vIterator.hasNext() && remove) {
        Vertex vertex = (Vertex) vIterator.next();
        if (heds.getVerticesList().get(j).getId().equals(vertex.getId())) {
          remove = false;
        }
      }
      if (remove) {
        RemoveVertex rv = new RemoveVertex(heds);
        rv.removeVertex(heds.getVerticesList().get(j).getId());
        j--;
      }
    }
    
    this.getDiscreteModel().getIntegrationDomains().clear();
    this.getDiscreteModel().setDomainTopologies(domainTopologies);
    this.dataModelPersistence.getDataModel().getIntegrationDomainsStrategy().setDomainDataStructure(this.getDiscreteModel().getDomainTopologies().get("1"));
    this.dataModelPersistence.getDataModel().getIntegrationDomainsStrategy().setModel(this.getDiscreteModel());
    this.dataModelPersistence.getDataModel().getIntegrationDomainsStrategy().generateIntegrationDomains();
  }

  /**
   * Fill the element list for replacement to meshfree. 
   * @param elm a element of whole list
   */
  public void fillElementListForReplacement(Element elm) {
    boolean isInsideRegion = true;
    
    if (this.regionForReplacement.size() == 2) {
      this.regionForReplacement.add(1, new IPoint3d(this.regionForReplacement.get(1).getX(), this.regionForReplacement.get(0).getY()));
      this.regionForReplacement.add(3, new IPoint3d(this.regionForReplacement.get(0).getX(), this.regionForReplacement.get(2).getY()));
    }

    Iterator<ElementNode> nodeList = elm.getIncidence().iterator();
    while (nodeList.hasNext() && isInsideRegion) {
      Node node = nodeList.next();
      IPoint3d point = new IPoint3d(node.getCoords());
      isInsideRegion = ComputationalGeometry.isPointInOrOnPolygon(point, this.regionForReplacement);
    }
    
    if(isRestricted && !isInsideRegion) {
      Iterator<ElementNode> nodeListAux = elm.getIncidence().iterator();
      while(nodeListAux.hasNext()) {
        Node node = nodeListAux.next();
        node.getNodeValues(Node.RESTRAINTS).setPointValueAsBoolean(2,true);
      }
    }
    
    if (isInsideRegion) {
      this.elementListForReplacement.add(elm.getLabel());
      //System.out.println(elm.getLabel());
    }
  }
  
  /**
   * This method writes a new xml file with complete coupled model.
   */
  public void writeXmlFile() {
    this.init();
    String aux = saveName.replace(".xml", "");
    String path = File.separator + aux + "_Coupled.xml";
    this.setPath(path);
    this.fillFileFromInputData();
    this.serializeTreeIntoXmlDocument(path);    
  }
  
  @Override
  public void fillVtkFilesFromInputData() {

	  System.out.println("----------------------------------------------------");
	  System.out.println("Fill the csv files of the discrete model");
	  System.out.println("----------------------------------------------------");
	  final long startTimeTot = System.currentTimeMillis();

	  this.setVtkWriter(new VtkWriter(this.csvPath, this.csvBaseFileName));
	  this.getVtkWriter().SetNodesList(this.getDiscreteModel().getNodesList());
    this.getVtkWriter().setFiniteElementsList(this.getDiscreteModel().getElementsList());
    this.getVtkWriter().SetVerticesList(this.getDiscreteModel().getIntegrationCellsVertices());
    this.getVtkWriter().setIntegrationDomainsList(this.getDiscreteModel().getIntegrationDomains());
    //if (isLocalization || this.regionForReplacement != null || this.elementListForReplacement != null) {
//    if (isLocalization) {
//    if (isAdaptive) {
    if (isAdaptive || this.regionForReplacement != null || this.elementListForReplacement != null) {
      this.getVtkWriter().setBackgroundCellsList(this.getDiscreteModel().getDomainTopologies());
    }
	  
//	  this.getVtkWriter().fillVtkIntegrationDomainsListFromInputData();
//	  this.getVtkWriter().fillVtkBackgroundCellsListFromInputData();

	  final long endTimeTot = System.currentTimeMillis();
	  System.out.println("OPERATION SUCCEEDED");
	  System.out.println("Total time:");
	  System.out.println(endTimeTot - startTimeTot + " ms");
	  System.out.println("----------------------------------------------------");
  }

  /**
   * This method fills the localization analysis status.
   * @param omElement OMElement
   * @param ns String
   * @throws Exception exception treatment
   */
  public void fillLocalizationAnalysisFromFile(OMElement omElement, String ns) throws Exception {
//    LocalizationAnalysisDataManager localizationDm = null;
    String text;

    try {
      // Read "<LocalizationAnalysis>"
      OMElement xmlElement = omElement.getFirstChildWithName(new QName(ns, "LocalizationAnalysis"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
//        isLocalization = Boolean.parseBoolean(text);
//        localizationDm = new LocalizationAnalysisDataManager(this.getDiscreteModel());
//        localizationDm.setActive(isLocalization);
//        this.getDiscreteModel().setLocalizationDataManager(localizationDm);

      } // end of if (!(xmlElement==null))
    } catch (Exception e) {
      System.out.println("Error fill Localization Analysis Data Manager!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }
  
  /**
   * Fill the adaptive coupled model parameters.
   * @param omElement
   * @param ns
   * @throws Exception
   */
  public void fillAdaptiveCoupledModelParameters(OMElement omElement, String ns) throws Exception {
    try {
      OMElement elmDiscreteModelParameters = omElement.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
      OMElement aCMPElement = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "AdaptiveCoupledModelParameters"));
      if (aCMPElement != null) {
        
        // Information regarding the substitution strategy employed
        OMElement substitutionStrategy = aCMPElement.getFirstChildWithName(new QName(ns, "SubstitutionStrategy"));
        if (substitutionStrategy != null) {
          String type = substitutionStrategy.getAttributeValue(new QName(null, "type")).trim();
          String convertIP = substitutionStrategy.getAttributeValue(new QName(null, "convertIP")).trim();
          ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setSubstitutionMethod(type);
          if (type.equals("AcousticTensor")) {
            // setting the localization analysis in the model
            LocalizationAnalysisDataManager localizationDm = null;
            localizationDm = new LocalizationAnalysisDataManager(this.getDiscreteModel());
            localizationDm.setActive(true);
            this.getDiscreteModel().setLocalizationDataManager(localizationDm);
          } else if (type.equals("StrainEnergy")) {
            String refValue = substitutionStrategy.getAttributeValue(new QName(null, "refValue")).trim();
            if (refValue != null) {
              ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setFactorCriteria(Double.parseDouble(refValue));
            }
          } else if (type.equals("EquivalentStrain")) {
            String refValue = substitutionStrategy.getAttributeValue(new QName(null, "refValue")).trim();
            if (refValue != null) {
              ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setThresholdValue(Double.parseDouble(refValue));
            }
          } else if (type.equals("PhaseFieldCritical")) {
            String refValue = substitutionStrategy.getAttributeValue(new QName(null, "refValue")).trim();
            if (refValue != null) {
              ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setThresholdValue(Double.parseDouble(refValue));
            }
          } else if (type.equals("ShaoCriteria")) {
            String refValue = substitutionStrategy.getAttributeValue(new QName(null, "refValue")).trim();
            if (refValue != null) {
              ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setFactorCriteria(Double.parseDouble(refValue));
            }
            String refValuePf = substitutionStrategy.getAttributeValue(new QName(null, "refValuePf")).trim();
            if (refValuePf != null) {
              ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setThresholdValue(Double.parseDouble(refValuePf));
            }
          }
          
          if (convertIP != null) {
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setConvertIntegrationPoint(Boolean.parseBoolean(convertIP));
          }
        }
          
        // Information regarding substitution area
        OMElement substitutionArea = aCMPElement.getFirstChildWithName(new QName(ns, "SubstitutionArea"));
        if (substitutionArea != null) {
          String shape = substitutionArea.getAttributeValue(new QName(null, "shape")).trim();
          String scale = substitutionArea.getAttributeValue(new QName(null, "scale")).trim();
          if (shape != null) {
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setShapeOfSubstitutionArea(shape);
          }
          
          if (scale != null) {
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setScale(Double.parseDouble(scale));
          }
        }
        
        // Information regarding variable transfer strategy
        OMElement variableTransferStrategy = aCMPElement.getFirstChildWithName(new QName(ns, "VariableTransferStrategy"));
        if (variableTransferStrategy != null) {
          String type = variableTransferStrategy.getAttributeValue(new QName(null, "type")).trim();
          String numberOfMonomials = variableTransferStrategy.getAttributeValue(new QName(null, "numberOfMonomials")).trim();
          if (type != null) {
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setVariableTransferStrategy(type);
          }
          
          if (numberOfMonomials != null) {
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setNumberOfMonomials(Integer.parseInt(numberOfMonomials));
          }
        }
        
        // Information regarding the meshfree area
        OMElement meshfreeArea = aCMPElement.getFirstChildWithName(new QName(ns, "MeshfreeArea"));
        if (meshfreeArea != null) {
          String text = meshfreeArea.getAttributeValue(new QName(null, "refine")).trim();
  
          if (text != null) {
            boolean refine = Boolean.parseBoolean(text);
            ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setRefineMeshfreeArea(refine);
            
            if (refine) {
              String maxNumberOfRefinements = meshfreeArea.getAttributeValue(new QName(null, "maxNumberOfRefinements")).trim();
              String factorCriticalValue = meshfreeArea.getAttributeValue(new QName(null, "factorCriticalValue")).trim();

              if (maxNumberOfRefinements != null) {
                ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setMaxNumberOfRefinements(Integer.valueOf(maxNumberOfRefinements));
              }
              
              if (factorCriticalValue != null) {
                ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setFactorCriticalValue(Double.parseDouble(factorCriticalValue));
              }
              
              if (((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
                String levelOfRefinement = meshfreeArea.getAttributeValue(new QName(null, "levelOfRefinement")).trim();
                if (levelOfRefinement != null) {
                  ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setLevelOfRefinement(Integer.valueOf(levelOfRefinement));
                }
                
                String type = meshfreeArea.getAttributeValue(new QName(null, "type")).trim();
                if (type != null) {
                  ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setRefinementMethod(type);
                }
                
                String factorDecayRate = meshfreeArea.getAttributeValue(new QName(null, "factorDecayRate")).trim();
                if (factorDecayRate != null) {
                  ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setFactorDecayRate(Double.parseDouble(factorDecayRate));
                }
                
                String ratiol0h = meshfreeArea.getAttributeValue(new QName(null, "ratiol0h")).trim();
                if (ratiol0h != null) {
                  ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setRatiol0h(Integer.valueOf(ratiol0h));
                } else {
                  ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).setRatiol0h(0);
                }
              }
            }
          }
        }
      }
    } catch (Exception e) {
      // TODO: handle exception
    }
  }
  
  
//  @Override
//  public void update(Observable o, Object arg) {
//    this.init();
//    
//    File coupledFolder = new File(this.getPath() + File.separator + "COUPLED_RESULTS");
//    if (!coupledFolder.exists()) {
//      coupledFolder.mkdir();
//    }
//  
//    File xmlPath = new File(saveName);
//    String modelName = xmlPath.getName().replace(".xml", "");
//    
//    File resultsFolder = new File(coupledFolder.getAbsolutePath() + File.separator + modelName);
//    if (!resultsFolder.exists()) {
//      resultsFolder.mkdir();
//    }
//    
//    this.setCsvPath(resultsFolder.getAbsolutePath().toString());
//    
//    //Fill csv files from output data
////    this.fillCsvNodesListFromOutputData();
//    this.fillCsvStepsInfo();
//    
//    if (this.getSolution() instanceof StaticEquilibriumPath) {
//      File models = new File(resultsFolder.getAbsolutePath() + File.separator + "STEPS");
//      if (!models.exists()) {
//        models.mkdir();
//      }
//      
//      if (((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).isDetectedLocalization()) {
//        this.fillCsvLocalizationInfo();
//      }
//      
//      File currentModel = new File(models.getAbsolutePath() + File.separator + "STEP-" + ((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
//      if (!currentModel.exists()) {
//        currentModel.mkdir();
//      }
//      
//      this.setCsvPath(currentModel.getAbsolutePath().toString());
//      this.csvIntPointsOutputFile = null;
//      this.csvElementsOutputFile = null;
//      this.csvNodesOutputFile = null;
//      this.fillCsvFilesFromInputData();
//      this.fillCsvIntegrationPointsListFromOutputData();
//      this.fillCsvElementsListFromOutputData();
//      this.fillCsvForLocalizationAnalysis();
//      this.fillCsvNodesListFromOutputData();
//    } // end of else
//  }
//  
//  
//  @Override
//  public void fillCsvTriangulationFromInputData() {
//
//    try {
//
//      DecimalFormat fmt = new DecimalFormat();
//      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
//      fsym.setDecimalSeparator('.');
//      fmt.setDecimalFormatSymbols(fsym);
//      fmt.applyPattern("0.00000000000000E00");
//
//      //Creates the background cells list file
//      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-triangulation.csv");
//
//      //Setting the file writer 
//      FileWriter fileWriter = new FileWriter(file, false);
//
//      //Setting the header of the file
//      String header = "";
//      header += "label" + this.COMMA_DELIMITER;
//      header += "x1" + this.COMMA_DELIMITER;
//      header += "y1" + this.COMMA_DELIMITER;
//      header += "z1" + this.COMMA_DELIMITER;
//      header += "x2" + this.COMMA_DELIMITER;
//      header += "y2" + this.COMMA_DELIMITER;
//      header += "z2" + this.COMMA_DELIMITER;
//      header += "x3" + this.COMMA_DELIMITER;
//      header += "y3" + this.COMMA_DELIMITER;
//      header += "z3" + this.NEW_LINE_SEPARATOR;
//
//      //Appending the header
//      fileWriter.append(header);
//
//      //Auxiliary variables
//      Loop loop;
//      Face face;
//      HalfEdge hed;
//      IPoint3d vertex;
//
//      //Loop over the faces of the triangulation
//      Set<String> domainTopologiesKey = ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).getMeshfreeHE().keySet();
//      for (String key : domainTopologiesKey) {
//        ListIterator<Face> faces = ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).getMeshfreeHE().get(key).getFacesList().listIterator();
//        while (faces.hasNext()) {
//          //This face
//          face = faces.next();
//  
//          //The label of the face
//          fileWriter.append(face.getId());
//          fileWriter.append(this.COMMA_DELIMITER);
//  
//          //The first loop of this face
//          loop = face.getLoopList().getFirst();
//  
//          //Cycle over the half-edges of this loop
//          List<HalfEdge> heds = loop.getHalfEdgeList();
//          for (int i = 0; i < heds.size() - 1; i++) {
//            hed = heds.get(i);
//  
//            //Reading the vertex of this half-edge
//            vertex = (IPoint3d) hed.getVertex().getValues().get(MeshfreeModel.NODE);
//  
//            //Persisting the vertex coordinates
//            fileWriter.append(String.valueOf(fmt.format(vertex.getX())));
//            fileWriter.append(this.COMMA_DELIMITER);
//            fileWriter.append(String.valueOf(fmt.format(vertex.getY())));
//            fileWriter.append(this.COMMA_DELIMITER);
//            fileWriter.append(String.valueOf(fmt.format(vertex.getZ())));
//            fileWriter.append(this.COMMA_DELIMITER);
//  
//          } //End loop over the half-edges/vertices
//  
//          //Reading the last vertex
//          hed = heds.get(heds.size() - 1);
//  
//          //Reading the vertex of this half-edge
//          vertex = hed.getVertex().getCoords();
//  
//          //Persisting the vertex coordinates
//          fileWriter.append(String.valueOf(fmt.format(vertex.getX())));
//          fileWriter.append(this.COMMA_DELIMITER);
//          fileWriter.append(String.valueOf(fmt.format(vertex.getY())));
//          fileWriter.append(this.COMMA_DELIMITER);
//          fileWriter.append(String.valueOf(fmt.format(vertex.getZ())));
//          fileWriter.append(this.NEW_LINE_SEPARATOR);
//  
//        } //End loop over the faces
//  
//        fileWriter.flush();
//        fileWriter.close();
//      }
//    } catch (Exception e) {
//      // TODO: handle exception
//    }
//  }
//  
//  public void fillCsvLocalizationInfo() {
//    FileWriter fileWriter;
//
//    if (this.csvLocalizationInfoFile == null) {
//      //If it doesn't exist, ceate a new file
//      this.csvLocalizationInfoFile = new File(this.csvPath + File.separator + this.csvBaseFileName + "-localizationinfo.csv");
//
//      try {
//
//        //Initialization of the file writer
//        fileWriter = new FileWriter(this.csvLocalizationInfoFile);
//
//        //Setting the header of the file
//        String header = "";
//        header += "step" + this.COMMA_DELIMITER;
//        header += "number of elements" + this.NEW_LINE_SEPARATOR;
//
//        //Append the header
//        fileWriter.append(header);
//
//        fileWriter.flush();
//        fileWriter.close();
//
//      } catch (Exception e) {
//        // TODO: handle exception
//      }
//
//    } //End of existence check
//
//    try {
//
//      //Setting the file writer 
//      fileWriter = new FileWriter(this.csvLocalizationInfoFile, true);
//
//      int step = ((StaticEquilibriumPath) this.getSolution()).getCurrentStep();
//      int numberOfElements = ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).getNumberOfElementsChanged();
//
//      fileWriter.append(String.valueOf(step));
//      fileWriter.append(this.COMMA_DELIMITER);
//
//      fileWriter.append(String.valueOf(numberOfElements));
//      fileWriter.append(this.NEW_LINE_SEPARATOR);
//
//      fileWriter.flush();
//      fileWriter.close();
//
//    } catch (Exception e) {
//      // TODO: handle exception
//    }
//  }
  
  @Override
  public void update(Observable o, Object arg) {
    this.init();
    
//    boolean localization = ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).isDetectedLocalization();
//    boolean localization = ((CoupledSmoothedPimMeshfreeFemModel) this.getDiscreteModel()).isSubstitutionRealized();

    //Fill csv files from output data
    this.fillCsvNodesListFromOutputData();
    this.fillCsvIntegrationPointsListFromOutputData();
    this.fillCsvElementsListFromOutputData();
    this.fillCsvForLocalizationAnalysis();
    this.fillCsvFilesFromInputData();
    
    //Fill vtk files
//    if (isLocalization) {
    if (isAdaptive) {
      this.getVtkWriter().update(this.getDiscreteModel().getNodesList(), 
      		this.getDiscreteModel().getElementsList(),
      		this.getDiscreteModel().getDomainTopologies(),
      		this.getDiscreteModel().getIntegrationCellsVertices(), 
      		this.getDiscreteModel().getIntegrationDomains());
    }
    
    //this.getVtkWriter().setBackgroundCellsList(this.getDiscreteModel().getDomainTopologies());
    
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");
    String step = "";
    String loadFactor = "";
    if (this.getSolution() instanceof SteadyState) {
      step = "0";
      loadFactor = "1";

      this.fillCsvConditionNumber();
      this.fillCsvLinearSystem();

    } else if (this.getSolution() instanceof StaticEquilibriumPath) {
      step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
      loadFactor = String.valueOf(fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal()));
    }
    this.getVtkWriter().fillCoupledModelNodalResults(this.getDiscreteModel().getNodesList(), 
    		this.getDiscreteModel().getGlobalAnalysisModel(), step);
    this.getVtkWriter().fillCoupledModelCellsResults(this.getDiscreteModel().getIntegrationDomains(), this.getDiscreteModel().getElementsList(), 
    		this.getDiscreteModel().getGlobalAnalysisModel(), step);
    
    this.fillCsvStepsInfo();
    
    if (this.getPath().equals("")) {
      //      File newdir0 = new File("RESULTS");
      //      if (newdir0.mkdir()) {
      //        //TODO
      //      }
      //      File newdir = new File(newdir0.getAbsolutePath() + File.separator + this.discreteModel.getLabel());
      //      if (newdir.mkdir()) {
      //        //TODO
      //      }
      //
      //      DecimalFormat fmt = new DecimalFormat();
      //      fmt.applyPattern("000");

      //this.fillFileFromOutputData();

      //      if (this.getSolution() instanceof StaticEquilibriumPath) {
      //        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() 
      //            + File.separator + this.discreteModel.getLabel() + "-STEP-" 
      //            + fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel()) + ".xml");
      //      } else if (this.getSolution() instanceof DynamicEquilibriumPath) {
      //        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() 
      //            + File.separator + this.discreteModel.getLabel() 
      //            + "-STEP-" + fmt.format(((DynamicEquilibriumPath) this.getSolution()).getCurrentStep()) + ".xml");
      //      } else if (this.getSolution() instanceof SteadyState) {
      //        this.serializeTreeIntoXmlDocument(newdir.getAbsolutePath() 
      //            + File.separator + this.discreteModel.getLabel() 
      //            + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
      //        q++;
      //      }
    } else {

      //      File newdirPath = new File(this.getPath());
      //      if (newdirPath.mkdir()) {
      //        //TODO
      //      }
      //      File newdir0 = new File(newdirPath.getAbsolutePath() + File.separator + "RESULTS");
      //      if (newdir0.mkdir()) {
      //        //TODO
      //      }
      //      File newdir1;
      //      if (this.getSubPath() != null) {
      //        newdir1 = new File(newdir0.getAbsolutePath() + File.separator + this.getSubPath());
      //      } else {
      //        newdir1 = new File(newdir0.getAbsolutePath() + File.separator);
      //      }
      //      if (newdir1.mkdir()) {
      //        //TODO
      //      }
      //      DecimalFormat fmt = new DecimalFormat();
      //      fmt.applyPattern("000");
      //      File newdir2;

      //      if (this.getSolution() instanceof DynamicEquilibriumPath) {
      //        int loadCombNumber = Integer.parseInt(((DynamicEquilibriumPath) this.getSolution())
      //            .getLoadCombination().getLabel());
      //        newdir2 = new File(newdir1.getAbsolutePath() + File.separator + "LoadCombination" + fmt.format(loadCombNumber));
      //      } else {
      //        newdir2 = newdir1;
      //      }
      //      if (newdir2.mkdir()) {
      //        //TODO
      //      }
      //      this.fillFileFromOutputData();
      //
      //
      //      if (this.getSolution() instanceof StaticEquilibriumPath) {
      //        if (((StaticEquilibriumPath) this.getSolution()).getStep().getLabel() == cont) {
      //          fmt = new DecimalFormat();
      //          fmt.applyPattern("000");
      //          this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + this.getFileName() 
      //          + "-STEP-" + fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel()) + ".xml");
      //          cont += printSteps;
      //        }
      //      } else if (this.getSolution() instanceof DynamicEquilibriumPath) {
      //        fmt = new DecimalFormat();
      //        fmt.applyPattern("000");
      //        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + this.getFileName() 
      //        + "-STEP-" + fmt.format(((DynamicEquilibriumPath) this.getSolution()).getCurrentStep()) + ".xml");
      //      } else if (this.getSolution() instanceof SteadyState || this.getSolution() instanceof BemSteadyState) {
      //        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + this.getFileName() 
      //        + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
      //        q++;
      //      } else if (this.getSolution() instanceof ModalVibration) {
      //        fmt = new DecimalFormat();
      //        fmt.applyPattern("000");
      //        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + this.getFileName() 
      //        + "-MODE-" + fmt.format(((ModalVibration) this.getSolution()).getCurrentMode()) + ".xml");
      //      } else if (this.getSolution() instanceof GlobalLocal) {
      //        this.serializeTreeIntoXmlDocument(newdir2.getAbsolutePath() + File.separator + this.getFileName() 
      //        + "-LOAD_COMBINATION-" + fmt.format((q + 1)) + ".xml");
      //        this.setFileName(this.getFileName() + "-GlobalEnriched");
      //      }
      this.setChanged();
      this.notifyObservers();
    } // end of else

  }
  
  public void fillCsvConditionNumber() {

    try {
      //Creates the background cells list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-conditionNumber.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      IMatrix cuu = this.getSolution().getAssembler().getCuu();

      fileWriter.append(String.valueOf(cuu.cond2norm()));

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  
  
}
