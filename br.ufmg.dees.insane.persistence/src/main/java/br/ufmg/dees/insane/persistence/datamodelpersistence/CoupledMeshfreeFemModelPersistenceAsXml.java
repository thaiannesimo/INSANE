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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
import br.ufmg.dees.insane.materialmedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolarSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicropolarVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretchSimo;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationMicrostretchVree;
import br.ufmg.dees.insane.materialmedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.material.BondLaw;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgEs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgLs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawXu;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.DoerrBondLaw;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.EligehausenBondLaw;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialmedia.material.HawkinsBondLaw;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.LinearBondLaw;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialmedia.material.Ottosen;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeBorstMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawBiLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialGeers;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinearGeneral;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPotential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPotentialSimplified;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawPotential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawSouza;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.discretevalues.DiscreteAreaValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteLineValue;
import br.ufmg.dees.insane.model.discretevalues.DiscretePointValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.discretevalues.DiscreteVolumeValue;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.InfluenceDomainsStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.radialfunction.ExponentialRf;
import br.ufmg.dees.insane.util.radialfunction.MultiquadricRf;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;
import br.ufmg.dees.insane.util.radialfunction.UnitaryRadius;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Observable;
import java.util.StringTokenizer;
import java.util.Map.Entry;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;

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
      this.setDiscreteModel((CoupledMeshfreeFemModel) Model.createInstance(discreteModelType));

      //Setting the geometric model into the discrete model
      this.getDiscreteModel().setDomainTopology(this.getGeometricModel());

      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillNodesListFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillElementsListFromFile(elmDiscreteModel, ns);
      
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
  @Override
  public void fillLoadingsListFromFile(OMElement omElement, String ns) {
    Node node;
    FemLoading load;
    LoadCombination loadComb;
    ScalarFunction scalarFunction;
    LoadCase loadCas;
    OMElement xmlElement;
    String text;
    
    try {

      // ***TAGS FOR LOADING DATA INPUT***
      // Read "<LoadingList ...>"
      OMElement loadingListElement = omElement.getFirstChildWithName(new QName(ns, "LoadingList"));
      if (!(loadingListElement == null)) {
        Iterator<OMElement> loadingListIter = loadingListElement.getChildElements();
        while (loadingListIter.hasNext()) {
          OMElement loadingNode = loadingListIter.next();
          // read each Loading
          if (!(loadingNode == null) && (loadingNode.getLocalName().trim().equals("Loading"))) {
            load = new FemLoading();
            load.setLabel(loadingNode.getAttributeValue(new QName(null, "label")).trim());
            // read all Loads
            Iterator<OMElement> loadIter = loadingNode.getChildElements();
            while (loadIter.hasNext()) {
              // Read each "<NodeLoad ...>"
              xmlElement = loadIter.next();
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("NodeLoad"))) {
                text = xmlElement.getText().trim();
                node = this.getDiscreteModel().getNode(xmlElement.getAttributeValue(new QName(null, "node")).trim());
                StringTokenizer stk = new StringTokenizer(text, " ");
                DoublePointValues dpv = new DoublePointValues();
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                load.setNodalValues(node, dpv);
              } // end of Read each "<NodeLoad ...>"
            }
            this.getDiscreteModel().add(load);
          }
        }
      }

      // ***TAGS FOR LOADCOMBINATIONS DATA INPUT***

      // Read "<ScalarFunctions ...>"
      OMElement scalarFunctionsElement = omElement.getFirstChildWithName(new QName(ns, "ScalarFunctions"));
      if (!(scalarFunctionsElement == null)) {
        Iterator<OMElement> scalarFunctionsIter = scalarFunctionsElement.getChildElements();
        while (scalarFunctionsIter.hasNext()) {
          OMElement scalarFunctionNode = scalarFunctionsIter.next();
          // read each ScalarFunction
          if (!(scalarFunctionNode == null) && (scalarFunctionNode.getLocalName().trim().equals("ScalarFunction"))) {
            text = scalarFunctionNode.getAttributeValue(new QName(null, "type")).trim();
            String label = scalarFunctionNode.getAttributeValue(new QName(null, "label")).trim();
            scalarFunction = null;
            if (text.equals("ConstantFunction")) {
              if (this.getDiscreteModel().getScalarFunction(label) == null) {
                scalarFunction = new ConstantFunction();
              }
            } else if (text.equals("RampFunction")) {
              if (this.getDiscreteModel().getScalarFunction(label) == null) {
                scalarFunction = new RampFunction();
              }
            } else if (text.equals("HarmonicFunction")) {
              if (this.getDiscreteModel().getScalarFunction(label) == null) {
                scalarFunction = new HarmonicFunction();
              }
            } else {
              throw new Exception("Invalid ScalarFunction Element");
            }
            scalarFunction.setLabel(label);

            // Read "<Amplitude>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Amplitude"));
            if (!(xmlElement == null)) {
              scalarFunction.setAmplitude(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Amplitude>"

            // Read "<PhaseAngle>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "PhaseAngle"));
            if (!(xmlElement == null)) {
              scalarFunction.setPhaseAngle(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<PhaseAngle>"

            // Read "<Period>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Period"));
            if (!(xmlElement == null)) {
              scalarFunction.setPeriod(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Period>"

            // Read "<Frequency>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Frequency"));
            if (!(xmlElement == null)) {
              ((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Frequency>"

            // Read "<EndAmplitude>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "EndAmplitude"));
            if (!(xmlElement == null)) {
              ((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<EndAmplitude>"

            // Read "<Duration>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "Duration"));
            if (!(xmlElement == null)) {
              ((RampFunction) scalarFunction).setDuration(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<Duration>"

            // Read "<FunctionStart>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionStart"));
            if (!(xmlElement == null)) {
              scalarFunction.setStart(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<FunctionStart>"

            // Read "<FunctionEnd>"
            xmlElement = scalarFunctionNode.getFirstChildWithName(new QName(ns, "FunctionEnd"));
            if (!(xmlElement == null)) {
              scalarFunction.setEnd(Double.parseDouble(xmlElement.getText().trim()));
            } // end of Read "<FunctionEnd>"

            this.getDiscreteModel().add(scalarFunction);
          } // end of read each ScalarFunction
        } // end of while (scalarFunctionsIter.hasNext())
      } // end of scalarFunctionsElement

      // Read "<LoadCombinations ...>"
      OMElement loadCombinationsElement = omElement.getFirstChildWithName(new QName(ns, "LoadCombinations"));
      if (!(loadCombinationsElement == null)) {
        Iterator<OMElement> loadCombinationIter = loadCombinationsElement.getChildElements();
        while (loadCombinationIter.hasNext()) {
          OMElement loadCombinationNode = loadCombinationIter.next();
          // read each LoadCombination
          if (!(loadCombinationNode == null) && (loadCombinationNode.getLocalName().trim().equals("LoadCombination"))) {
            loadCas = null;
            loadComb = new LoadCombination();
            loadComb.setLabel(loadCombinationNode.getAttributeValue(new QName(null, "label")).trim());
            // read all LoadCases
            Iterator<OMElement> loadCaseIter = loadCombinationNode.getChildElements();
            while (loadCaseIter.hasNext()) {
              // Read each "<LoadCase ...>"
              xmlElement = loadCaseIter.next();
              if (!(xmlElement == null) && (xmlElement.getLocalName().trim().equals("LoadCase"))) {
                text = xmlElement.getText().trim();
                loadCas = new LoadCase();
                loadCas.setLabel(xmlElement.getAttributeValue(new QName(null, "loading")).trim());
                loadCas.setIsIncremental(Boolean.parseBoolean(xmlElement.getAttributeValue(new QName(null, "inc")).trim()));
                loadCas.setScalarFunction(this.getDiscreteModel().getScalarFunction(xmlElement.getAttributeValue(new QName(null, "scalarFunction")).trim()));
                loadComb.add(loadCas);
              } // end of Read each "<LoadCase ...>"
            } // end of while (LoadCaseIter.hasNext()) {
            this.getDiscreteModel().add(loadComb);
          } // end of each LoadCombination
        } // end of while (LoadCombinationIter.hasNext()) {
      } // end of LoadCombinationsElement
    } catch (Exception e) {
      System.out.println("Error fill loadings.");
    }
  }
  */
}
