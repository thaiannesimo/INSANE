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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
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
import br.ufmg.dees.insane.materialmedia.degeneration.NonLinearPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.XfemPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.BondLaw;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgEs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgLs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawXu;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.DeVreeMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.DoerrBondLaw;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.EligehausenBondLaw;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricDamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.HawkinsBondLaw;
import br.ufmg.dees.insane.materialmedia.material.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.JuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreChabocheMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.LinearBondLaw;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.MazarsModifiedDamage;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialmedia.material.MomentCurvatureMaterial;
import br.ufmg.dees.insane.materialmedia.material.Ottosen;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.ThermalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawBiLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialGeers;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialJirasek;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinearGeneral;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinearJirasek;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPotential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawPotentialSimplified;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Hardenable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawPotential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawSouza;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureAxialLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureBransonLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureGhaliFavreLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureLaw;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureTable;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureTorcionalLaw;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.datamodel.MeshfreeModelGenerator;
import br.ufmg.dees.insane.model.datamodel.PimModelGenerator;
import br.ufmg.dees.insane.model.datamodel.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.Pim2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.DomainAreaValue;
import br.ufmg.dees.insane.util.values.DomainLineValue;
import br.ufmg.dees.insane.util.values.DomainPointValue;
import br.ufmg.dees.insane.util.values.DomainValue;
import br.ufmg.dees.insane.util.values.DomainVolumeValue;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValuesSet;

/**
 * A class for the persistence of a data model, composed by a physical model, 
 * a solution, and a set of parameters for the discretization procedure of 
 * the physical model.
 * 
 * @author Lapo Gori
 * @since july 2017
 *
 */
public class DataModelPersistenceAsXml extends Persistence {

  /**
   * A data model.
   */
  private DataModel dataModel;

  /**
   * A data manager.
   */
  private MeshfreeModelGenerator dataManager;

  /**
   * Default empty constructor.
   */
  public DataModelPersistenceAsXml() {
  }

  /**
   * Fills the data model from an input file.
   * @param path the path of the input file
   */
  public void fillDataModelFromFile(String path) {

    System.out.println("----------------------------------------------------");
    System.out.println("Filling the data model from the input file");
    System.out.println("----------------------------------------------------");
    long startTimeTot = System.currentTimeMillis();

    try {

      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();

      this.dataModel = new DataModel();

      //Fill the solution
      this.fillSolutionFromFile(root, ns);
      this.dataModel.addDiscreteModelParameters(DataModel.SOLUTION, this.getSolution());

      //Fill the physical model
      this.fillPhysicalModelFromFile(root, ns);

      //Fill the data manager
      this.fillDataManager(root, ns);

      long endTimeTot = System.currentTimeMillis();
      System.out.println("OPERATION SUCCEEDED");
      System.out.println("Total time:");
      System.out.println(endTimeTot - startTimeTot + " ms");
      System.out.println("----------------------------------------------------");

    } catch (Exception e) {
      System.out.println("OPERATION FAILED");
      e.printStackTrace();
    }

  }

  /**
   * Fill a model data manager with the discretization strategy defined in the 
   * input file.
   * @param omElement the xml input file
   * @param ns the namespace
   * @throws Exception 
   */
  @SuppressWarnings("unchecked")
  public void fillDataManager(OMElement omElement, String ns) throws Exception {

    //The nodal distribution strategy
    NodalDistributionStrategy nodesStrategy;

    //The integration domains strategy
    IntegrationDomainStrategy intDomStrategy;

    //Auxiliary string attribute
    String text;

    //Read the discrete model parameters
    OMElement discreteModelParametersElement = omElement.getFirstChildWithName(new QName(ns, Persistence.DISCRETE_MODEL_PARAMETERS));  

    if (!(discreteModelParametersElement == null)) {

      //Method and domain
      String method = discreteModelParametersElement.getAttributeValue(new QName(null, "method")).trim();
      String domain = discreteModelParametersElement.getAttributeValue(new QName(null, "domain")).trim();
      this.dataModel.addDiscreteModelParameters(DataModel.METHOD, method);
      this.dataModel.addDiscreteModelParameters(DataModel.DOMAIN, domain);
      
      //Initialization of the model generator
      if (method.equals("PIM")) {
        this.dataManager = new PimModelGenerator();
      } else {
        throw new Exception("Invalid ProblemGenerator");
      }
      
      //Setting the data model into the data manager
      this.dataManager.setDataModel(this.dataModel);

      //Reading <ProblemDriver>
      if (!(discreteModelParametersElement.getFirstChildWithName(new QName(ns, "ProblemDriver")) == null)) {
        String pdLabel = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "ProblemDriver")).getText().trim();
        ProblemDriver pd = ProblemDriver.createInstance(pdLabel);
        this.dataModel.addDiscreteModelParameters(DataModel.PROBLEM_DRIVER, pd);
      } else {
        throw new Exception("Invalid Problem Driver");
      }

      //Reading <GlobalAnalysisModel>
      if (!(discreteModelParametersElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel")) == null)) {
        String gamLabel = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel")).getText().trim();
        AnalysisModel gam = AnalysisModel.createInstance(gamLabel);
        this.dataModel.addDiscreteModelParameters(DataModel.GLOBAL_ANALYSIS_MODEL, gam);
      } else {
        throw new Exception("Invalid Global Analysis Model");
      }

      //Read the <DiscretizationStrategy>
      OMElement discretizationStrategyElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, Persistence.DISCRETIZATION_STRATEGY));

      if (!(discretizationStrategyElement == null)) {

        //Reading the nodal distribution strategy
        OMElement nodesStrategyElement = discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.NODAL_DISTRIBUTION_STRATEGY));
        if (nodesStrategyElement.getAttributeValue(new QName(null, "type")).trim().equals("random")) {
          nodesStrategy = new RandomDistribution();
          ((RandomDistribution) nodesStrategy).setSubdivisionSize(Double.parseDouble(nodesStrategyElement.getAttributeValue(new QName(null, "size")).trim()));
        } else {
          throw new Exception("Invalid NodalDistributionStrategy Class");
        }
        this.dataModel.setNodalDistribution(nodesStrategy);

        //Reading the integration domains strategy
        OMElement intDomStrategyElement = discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.INTEGRATION_DOMAINS_STRATEGY));
        if (intDomStrategyElement.getAttributeValue(new QName(null, "type")).trim().equals("Pim2D")) {
          intDomStrategy = new Pim2dStrategy();
          //The integration order
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);
        } else {
          throw new Exception("Invalid IntegrationDomainsStrategy Class");
        }
        this.dataModel.setIntegrationDomainsStrategy(intDomStrategy);        
      } //End of <DiscretizationStrategy>

      //Reading <ShapeFunctionsList> 
      OMElement shapesListElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "ShapeFunctionsList"));

      if (!(shapesListElement == null)) {

        MeshfreeShape shape;

        //List of meshfree shape functions
        ArrayList<MeshfreeShape> meshfreeShapesList = new ArrayList<>();

        //Iteration over the shape functions
        Iterator<OMElement> shapesListIterator = shapesListElement.getChildElements();
        while (shapesListIterator.hasNext()) {

          //Reading each shape function
          OMElement shapeElement = shapesListIterator.next();
          shape = MeshfreeShape.createInstance(shapeElement.getAttributeValue(new QName(null, "type")).trim());
          shape.setLabel(shapeElement.getAttributeValue(new QName(null, "label")).trim());
          shape.setBasisFunction(BasisFunctions.createInstance(shapeElement.getFirstChildWithName(new QName(ns, "BasisFunctions")).getLocalName().trim()));
          meshfreeShapesList.add(shape);
        }

        this.dataModel.addDiscreteModelParameters(DataModel.SHAPE_FUNCTIONS_LIST, meshfreeShapesList);

      } else {
        throw new Exception("Invalid Shape Function");
      } //End of <ShapeFunctionsList>

      //Reading <SupportNodesScheme>
      OMElement supportNodesSchemeElement = discreteModelParametersElement
          .getFirstChildWithName(new QName(ns, "SupportNodesSelection"));
      if (!(supportNodesSchemeElement == null)) {
        this.dataModel.addDiscreteModelParameters(DataModel.SUPPORT_NODES_SCHEME, SupportNodesStrategy
            .createInstance(supportNodesSchemeElement.getAttributeValue(new QName(null, "type")).trim()));
      } else {
        throw new Exception("Invalid Support Nodes Selecion Scheme");
      }

      //Reading <RestraintsTreatment>
      OMElement restraintsTreatmentElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "RestraintsTreatment"));
      if (!(restraintsTreatmentElement == null)) {

        //Imposition method
        if (!(restraintsTreatmentElement.getAttributeValue(new QName(null, "impositionMethod")) == null)) {
          this.dataModel.addDiscreteModelParameters(DataModel.RESTRAINTS_IMPOSITION_METHOD, 
              restraintsTreatmentElement.getAttributeValue(new QName(null, "impositionMethod")).trim());
        }

        //Iteration over the integrations orders of the restraints
        HashMap<String, int[]> integrationOrders = new HashMap<>();
        Iterator<OMElement> intOrderIterator = restraintsTreatmentElement.getChildElements();
        while (intOrderIterator.hasNext()) {
          OMElement intOrderElement = intOrderIterator.next();
          //The restraint
          text = intOrderElement.getAttributeValue(new QName(null, "object")).trim();
          //The integration order
          int[] intOrd = {0, 0, 0};
          StringTokenizer stk = new StringTokenizer(intOrderElement.getAttributeValue(new QName(null, "intOrd")).trim(), " ");
          for (int i = 0; i < stk.countTokens(); i++) {
            intOrd[i] = Integer.parseInt(stk.nextToken());
          }
          integrationOrders.put(text, intOrd);  
        }
        this.dataModel.addDiscreteModelParameters(DataModel.RESTRAINTS_INTEGRATION_ORDER, integrationOrders);
      }

      //Reading <LoadingsTreatment>
      OMElement loadingsTreatmentElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "LoadingsTreatment"));
      if (!(loadingsTreatmentElement == null)) {

        //Iteration over the integrations orders of the loadings
        HashMap<String, int[]> integrationOrders = new HashMap<>();
        Iterator<OMElement> intOrderIterator = loadingsTreatmentElement.getChildElements();
        while (intOrderIterator.hasNext()) {
          OMElement intOrderElement = intOrderIterator.next();
          //The restraint
          text = intOrderElement.getAttributeValue(new QName(null, "object")).trim();
          //The integration order
          int[] intOrd = {0, 0, 0};
          StringTokenizer stk = new StringTokenizer(intOrderElement.getAttributeValue(new QName(null, "intOrd")).trim(), " ");
          for (int i = 0; i < stk.countTokens(); i++) {
            intOrd[i] = Integer.parseInt(stk.nextToken());
          }
          integrationOrders.put(text, intOrd);     
        }
        this.dataModel.addDiscreteModelParameters(DataModel.LOADINGS_INTEGRATION_ORDER, integrationOrders);   
      }

      //Reading the attributes on the geometry
      if (domain.equals("2D")) {

        OMElement facesAttributesElement = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "FacesAttributes"));
        Iterator<OMElement> facesAttributesiterator = facesAttributesElement.getChildElements();
        while (facesAttributesiterator.hasNext()) {
          OMElement faceAttributes = facesAttributesiterator.next();
          HashMap<String, Object> faceAttributesMap = new HashMap<>();
          //The face label
          String faceLabel = faceAttributes.getAttributeValue(new QName(null, "label"));
          //The analysis model
          String amLabel = faceAttributes.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
          AnalysisModel am = AnalysisModel.createInstance(amLabel);
          //The constitutive model
          String cmLabel = faceAttributes.getFirstChildWithName(new QName(ns, "ConstitutiveModel")).getText().trim();
          ConstitutiveModel cm = ConstitutiveModel.createInstance(cmLabel, amLabel);
          //The degeneration
          String dgLabel = faceAttributes.getFirstChildWithName(new QName(ns, "Degeneration")).getText().trim();
          Degeneration dg = this.dataModel.getPhysicalModel().getDegeneration(dgLabel);
          //The shape function
          String shapeLabel = faceAttributes.getFirstChildWithName(new QName(ns, "ShapeFunction")).getText().trim();
          ArrayList<MeshfreeShape> shapes = (ArrayList<MeshfreeShape>) this.dataModel.getDiscreteModelParameters().get(DataModel.SHAPE_FUNCTIONS_LIST);
          ListIterator<MeshfreeShape> shapesList = shapes.listIterator();
          while (shapesList.hasNext()) {
            MeshfreeShape shape = shapesList.next();
            if (shapeLabel.equals(shape.getLabel())) {
              faceAttributesMap.put(DataModel.SHAPE_FUNCTION, shape);
            }
          }

          faceAttributesMap.put(DataModel.ANALYSIS_MODEL, am);
          faceAttributesMap.put(DataModel.CONSTITUTIVE_MODEL, cm);
          faceAttributesMap.put(DataModel.DEGENERATION, dg);

          //Adding the attributes of this face to the faces attributes map in the data manager
          this.dataModel.addFaceAttribute(faceLabel, faceAttributesMap);
        }
      }

    } else {
      throw new Exception("Error filling the data manager");
    }

  }

  /**
   * Fill a physical model from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @return an instance of the class PhysicalModel
   * @throws Exception exception
   */
  public void fillPhysicalModelFromFile(OMElement omElement, String ns) throws Exception {

    //Read the <PhysicalModel>
    OMElement physicalModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.PHYSICAL_MODEL));

    //The physical model
    PhysicalModel phmod = new PhysicalModel();
    this.dataModel.setPhysicalModel(phmod);

    //Fill the geometric model
    phmod.setDomainTopology(this.fillGeometricModelFromFile(physicalModelElement, ns));

    //Fill the attributes
    OMElement attributesElement = physicalModelElement.getFirstChildWithName(new QName(ns, Persistence.ATTRIBUTES));

    //Fill the loadings
    this.fillLoadingsFromFile(attributesElement, ns);
    //    ArrayList<ValuesSet> loadings = this.fillLoadingsFromFile(attributesElement, ns);
    //    ListIterator<ValuesSet> loadValues = loadings.listIterator();
    //    while (loadValues.hasNext()) {
    //      phmod.addLoading(loadValues.next());
    //    }

    //Fill the restraints
    this.fillRestraintsFromFile(attributesElement, ns);
    //    ArrayList<ValuesSet> restraints = this.fillRestraintsFromFile(attributesElement, ns);
    //    ListIterator<ValuesSet> rValues = restraints.listIterator();
    //    while (rValues.hasNext()) {
    //      phmod.addRestraints(rValues.next());
    //    }

    //Fill the scalar functions
    ArrayList<ScalarFunction> scalarFunctionsList = this.fillScalarFunctionsFromFile(attributesElement, ns);
    ListIterator<ScalarFunction> scalarFunctions = scalarFunctionsList.listIterator();
    while (scalarFunctions.hasNext()) {
      phmod.addScalarFunction(scalarFunctions.next());
    }

    //Fill the load combinations
    ArrayList<LoadCombination> loadCombinationsList = this.fillLoadCombinationsFromFile(attributesElement, ns);
    ListIterator<LoadCombination> loadCombinations = loadCombinationsList.listIterator();
    while (loadCombinations.hasNext()) {
      phmod.addLoadCombination(loadCombinations.next());
    }

    //Fill the materials list
    this.fillMaterialsFromFile(attributesElement, ns);
    //    ArrayList<Material> materialsList = this.fillMaterialsFromFile(attributesElement, ns);
    //    ListIterator<Material> materials = materialsList.listIterator();
    //    while (materials.hasNext()) {
    //      this.dataModel.getPhysicalModel().addMaterial(materials.next());
    //    }

    //Fill the degenerations list
    this.fillDegenerationsFromFile(attributesElement, ns);

  }

  /**
   * Fills a geometric model from the input file.
   * @param omElement the xml child representing the geometric model
   * @param ns the namespace
   * @return an instance of the class HalfEdgeDataStructure
   */
  /* TODO to be reviewed */
  @SuppressWarnings("unchecked")
  public HalfEdgeDataStructure fillGeometricModelFromFile(OMElement omElement, String ns) {

    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();

    //Initialization of the half-edge data structure
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    //Read the <GeometricModel>
    OMElement geomModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.GEOMETRIC_MODEL));

    //Fills the vertices list
    OMElement verticesListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.VERTEX_LIST));
    LinkedList<Vertex> vertices = new LinkedList<>();

    String text;
    IPoint3d coord;
    OMElement aux;

    if (!(verticesListElement == null)) {
      Iterator<Vertex> verticesListIter = verticesListElement.getChildElements();
      while (verticesListIter.hasNext()) {
        OMElement isVertex = (OMElement) verticesListIter.next();
        // read each vertex
        if (!(isVertex == null) && (isVertex.getLocalName().trim().equals(Persistence.VERTEX))) {
          Vertex vertex = new Vertex();
          vertex.setId((isVertex.getAttributeValue(new QName(null, "label"))).trim());
          // Read "<Coord>"
          aux = isVertex.getFirstChildWithName(new QName(ns, Persistence.COORDINATES));
          if (!(aux == null)) {
            text = aux.getText().trim();
            coord = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            coord.setX(Double.parseDouble(stk.nextToken()));
            coord.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              coord.setZ(Double.parseDouble(stk.nextToken()));
            }
            vertex.setCoords(coord);
            heds.addVertex(vertex);
            vertices.add(vertex);
            verticesMap.put(vertex.getId(), vertex);
          } // end of Read "<Coord>"
        }
      } // end of read each vertex.
    } // end of read vertex list.


    //Fills the edges list
    OMElement edgeListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.EDGE_LIST));

    ConstructEdge opMe = new ConstructEdge(heds);
    OMElement aux2;

    // Read <EdgesList>
    if (!(edgeListElement == null)) {
      Iterator<Edge> edgeListIter = edgeListElement.getChildElements();
      while (edgeListIter.hasNext()) {
        OMElement isEdge = (OMElement) edgeListIter.next();
        // read each edge
        if (!(isEdge == null) && (isEdge.getLocalName().trim().equals(Persistence.EDGE))) {
          String label = (isEdge.getAttributeValue(new QName(null, "label"))).trim();
          // Each edge has "Incidence"
          // Read "<Incidence>"
          aux = isEdge.getFirstChildWithName(new QName(ns, Persistence.VERTEX_INCIDENCE));
          aux2 = isEdge.getFirstChildWithName(new QName(ns, Persistence.SHAPE));
          if (!(aux == null)) {
            text = aux.getText().trim();
            String shape = aux2.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");

            if (shape.equals(Persistence.EDGE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());

              LinearCurve linearCurve = new LinearCurve(start.getCoords(), end.getCoords());
              
              opMe.addEdge(start, end, linearCurve, label);
//              opMe.addEdge(start, end, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.CIRCLE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              center.setCtrlVertex(true);

              Circle circle = new Circle(center.getCoords(), start.getCoords());
              opMe.addEdge(start, end, center, circle, label);

              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.ARC)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex center = verticesMap.get(stk.nextToken());
              IPoint3d iP3D = new IPoint3d(center.getCoords().getX() + 15.0, center.getCoords().getY(), center.getCoords().getZ());
              center.setCtrlVertex(true);

              Arc arc = new Arc(center.getCoords(), start.getCoords(), end.getCoords(), iP3D);
              opMe.addEdge(start, end, center, arc, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.L3_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              L3Curve l3curve = new L3Curve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl, l3curve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.QUADRATIC_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl = verticesMap.get(stk.nextToken());
              ctrl.setCtrlVertex(true);

              QuadraticCurve qcurve = new QuadraticCurve(start.getCoords(), ctrl.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl, null, qcurve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.L4_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              L4Curve l4curve = new L4Curve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl1, ctrl2, l4curve, label);
              edgesMap.put(label, opMe.getEdge());

            } else if (shape.equals(Persistence.CUBIC_CURVE)) {

              Vertex start = verticesMap.get(stk.nextToken());
              Vertex end = verticesMap.get(stk.nextToken());
              Vertex ctrl1 = verticesMap.get(stk.nextToken());
              Vertex ctrl2 = verticesMap.get(stk.nextToken());
              ctrl1.setCtrlVertex(true);
              ctrl2.setCtrlVertex(true);

              CubicCurve cubiccurve = new CubicCurve(start.getCoords(), ctrl1.getCoords(), ctrl2.getCoords(), end.getCoords());
              opMe.addEdge(start, end, ctrl1, ctrl2, cubiccurve, label);
              edgesMap.put(label, opMe.getEdge());

            }
          } // end of Read "<Incidence>"
        }
      } // end of read each edge
    } // end of read edges list.


    //Fills the faces list
    OMElement faceListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.FACE_LIST));

    ConstructFace opMf = new ConstructFace(heds);
    OMElement xmlElement;
    OMElement xmlElementHole;

    if (!(faceListElement == null)) {
      Iterator<Face> faceListIter = faceListElement.getChildElements();
      while (faceListIter.hasNext()) {
        OMElement isFace = (OMElement) faceListIter.next();
        // read each face
        if (!(isFace == null) && (isFace.getLocalName().trim().equals(Persistence.FACE))) {
          // Face face = new Face();
          // face.setId((isFace.getAttributeValue(new QName(null,
          // "label"))).trim());

          // Each face has "Incidence"
          // Read "<Incidence>"
          xmlElement = isFace.getFirstChildWithName(new QName(ns, Persistence.EDGE_INCIDENCE));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            ArrayList<Edge> edgesList = new ArrayList<Edge>();

            // If it a circular face
            int i = stk.countTokens();
            if (i == 1) {
              String auxEdgeString = stk.nextToken();
              Edge edge = edgesMap.get(auxEdgeString);
              edgesList.add(edge);
              // Adds the original face to the HEDS.
              opMf.addCircularFace(edge);

            } else {

              int j = 0;

              while (j < i) {
                String auxEdgeString = stk.nextToken();
                Edge edge = edgesMap.get(auxEdgeString);
                edgesList.add(edge);
                j++;
              }

              // Adds the original face to the HEDS.
              LinkedList<HalfEdge> hEdgesOriginalFaceList = heds.getHalfEdgesToFace(edgesList);
              opMf.addFace(hEdgesOriginalFaceList);
            }
            // end of Read "<Incidence>"

            // Read "<Hole>"
            Iterator<Edge> holeChildren = isFace.getChildrenWithName(new QName(ns, Persistence.HOLE));

            while (holeChildren.hasNext()) {
              xmlElementHole = (OMElement) holeChildren.next();

              if (!(xmlElementHole == null)) {

                text = xmlElementHole.getText().trim();
                StringTokenizer ltk = new StringTokenizer(text, " \t\n\r");
                int hIncidenceLenght = ltk.countTokens();
                ArrayList<Edge> holeEdgeList = new ArrayList<Edge>();
                Face originalFace = heds.getFacesList().getLast();

                // If it's not a circular hole
                if (hIncidenceLenght != 1) {
                  int m = 0;
                  while (m < hIncidenceLenght) {
                    String auxEdgeString = ltk.nextToken();
                    Edge edge = edgesMap.get(auxEdgeString);
                    holeEdgeList.add(edge);
                    m++;
                  }

                  LinkedList<HalfEdge> holeHEdgesList = heds.getHalfEdgesToFace(holeEdgeList);

                  // Adds the face of the hole to the HEDS
                  opMf.addFace(holeHEdgesList);
                  Face faceHole = heds.getFacesList().getLast();

                  // Kills the internal face and creates the hole on the
                  // original face
                  CreateHole opKfme = new CreateHole(heds);
                  opKfme.makeHole(originalFace, faceHole);

                } else {

                  String auxEdgeString = ltk.nextToken();
                  Edge edge = edgesMap.get(auxEdgeString);

                  // Kills the internal face and creates the hole on the
                  // original face
                  CreateHole opKfme = new CreateHole(heds);
                  opKfme.makeCircularHole(originalFace, edge);

                }
              }
            } // end of read each hole.
          }
        }
      } // end read each face.
    } // end of read faces list.

    return heds;
  }

  /**
   * Return an ArrayList of Values objects representing a set of loadings, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillLoadingsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the loadings list
    ValuesSet values;

    //Initialization of the loadings list
    //    ArrayList<ValuesSet> loadingsList;

    //Set an auxiliary OMElement attribute for the identification of a loading (Values object)
    OMElement loading;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <LoadingList> (List of Values objects)
    OMElement loadingsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.LOADING_LIST));

    if (!(loadingsListElement == null)) {

      //Initialization of the loading list
      //      loadingsList = new ArrayList<>();

      //Iteration over the sets of loadings
      Iterator<OMElement> loadingsIterator = loadingsListElement.getChildElements();
      while (loadingsIterator.hasNext()) {

        OMElement loadingElement = loadingsIterator.next();
        //Read each child <Loading> (object Values)
        if (!(loadingElement == null) && loadingElement.getLocalName().trim().equals(Persistence.LOADING)) {

          //Initialize of a new values object and set its label
          values = new ValuesSet();
          values.setLabel(loadingElement.getAttributeValue(new QName(null, "label")));
          //Read the each value of this set of loadings (read the elements inside the Values object)
          Iterator<OMElement> loadsIterator = loadingElement.getChildElements();
          while (loadsIterator.hasNext()) {

            loading = loadsIterator.next();
            if (!(loading == null)) {

              //Read a <PointLoad>
              if (loading.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                pointValue = new PointValue();
                //Read the coordinates
                OMElement coords = loading.getFirstChildWithName(new QName(ns, Persistence.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Read the point load
                OMElement loadValue = loading.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                if (!(loadValue == null)) {
                  text = loadValue.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  DoublePointValues dpv = new DoublePointValues();
                  while (stk.hasMoreTokens()) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  pointValue.addValue(dpv);
                }
                //Add a DomainPointValue to the object Values
                value = new DomainPointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointLoad>

              //Reading a <LineLoad>
              if (loading.getLocalName().trim().equals(Persistence.LINE_LOAD)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  intOrder[0] = Integer.parseInt(loading.getAttributeValue(new QName(null, "intOrd")));
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (aux.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = aux.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.addValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainLineValue
                value = new DomainLineValue(pointValues);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addLineValue((DomainLineValue) value);
              }
              if (loading.getLocalName().trim().equals(Persistence.AREA_LOAD)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = loading.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this area
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = aux.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.addValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainAreaValue
                value = new DomainAreaValue(pointValues);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addAreaValue((DomainAreaValue) value);
              }
              if (loading.getLocalName().trim().equals(Persistence.VOLUME_LOAD)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(loading.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = loading.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                  intOrder[2] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this area
                Iterator<OMElement> pointValuesIterator = loading.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_LOAD)) {
                    pointValue = new PointValue();
                    //Read the coordinates
                    OMElement coords = aux.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Read the point load
                    OMElement loadValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(loadValue == null)) {
                      text = loadValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.addValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainAreaValue
                value = new DomainVolumeValue(pointValues);
                value.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                values.addVolumeValue((DomainVolumeValue) value);
              }
            }
          } //End of the iterations over the loads of a loadingElement
          this.dataModel.getPhysicalModel().addLoading(values);
        }
      } //End of the iterations over the loadings
    }
  }

  /**
   * Return an ArrayList of Values objects representing a set of restraints, as defined in the 
   * input file.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillRestraintsFromFile(OMElement omElement, String ns) {

    //Initialization of a values object to fill the restraints list
    ValuesSet values;

    //Set an auxiliary OMElement attribute for the identification of a restraints set (Values object)
    OMElement restraint;

    //Set an auxiliary String attribute
    String text;

    //Set and auxiliary DomainValue
    DomainValue value;

    //Set an auxiliary PointValue
    PointValue pointValue;

    //Read the <RestraintList> (List of Values objects)
    OMElement restraintsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.RESTRAINT_LIST));

    if (!(restraintsListElement == null)) {

      //Iteration over the set of restraints
      Iterator<OMElement> restraintsIterator = restraintsListElement.getChildElements();
      while (restraintsIterator.hasNext()) {

        OMElement restraintElement = restraintsIterator.next();
        //Read each child <Reastraint> (Values object)
        if (!(restraintElement == null) && restraintElement.getLocalName().trim().equals(Persistence.RESTRAINT)) {

          //Initialization of a new Values object and set its label
          values = new ValuesSet();
          values.setLabel(restraintElement.getAttributeValue(new QName(null, "label")));

          //Read the each value of this set of restraints (read the elements inside the Values object)
          Iterator<OMElement> valuesIterator = restraintElement.getChildElements();
          while (valuesIterator.hasNext()) {

            //Read the current restraint
            restraint = valuesIterator.next();
            if (!(restraint == null)) {

              //Read a <PointRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                pointValue = new PointValue();  

                //Reading the <Point>
                OMElement coords = restraint.getFirstChildWithName(new QName(ns, Persistence.POINT));
                if (!(coords == null)) {
                  text = coords.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  double x = Double.parseDouble(stk.nextToken());
                  double y = Double.parseDouble(stk.nextToken());
                  double z = Double.parseDouble(stk.nextToken());
                  pointValue.setCoord(new IPoint3d(x, y, z));
                }
                //Reading the <Value>
                OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                if (!(restValue == null)) {
                  text = restValue.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  DoublePointValues dpv = new DoublePointValues();
                  while (stk.hasMoreTokens()) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  pointValue.setValue(dpv);
                }
                //Reading the <Nature> of this restraint
                OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                if (!(restNature == null)) {
                  text = restNature.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  BooleanPointValues bpv = new BooleanPointValues();
                  while (stk.hasMoreTokens()) {
                    bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                  }
                  pointValue.setNature(bpv);
                }
                //Add this restraint to the Values object
                value = new DomainPointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointRestraint>

              //Read a <VertexRestraint>
              if (restraint.getLocalName().trim().equals("VertexRestraint")) {

                //Initialization of a point value
                pointValue = new PointValue();

                //The vertex label
                String label = restraint.getAttributeValue(new QName(null, "vertex")).trim();
                //The vertex
                Vertex vertex = this.dataModel.getPhysicalModel().getDomainTopology().getVertex(label);
                //Setting the point value coordinates as the ones of the vertex
                pointValue.setCoord(new IPoint3d(vertex.getCoords()));

                //Reading the <Value>
                OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                if (!(restValue == null)) {
                  text = restValue.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  DoublePointValues dpv = new DoublePointValues();
                  while (stk.hasMoreTokens()) {
                    dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                  }
                  pointValue.setValue(dpv);
                }
                //Reading the <Nature> of this restraint
                OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                if (!(restNature == null)) {
                  text = restNature.getText().trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  BooleanPointValues bpv = new BooleanPointValues();
                  while (stk.hasMoreTokens()) {
                    bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                  }
                  pointValue.setNature(bpv);
                }
                //Add this restraint to the Values object
                value = new DomainPointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_RESTRAINT);
                values.addVertexValue(label, (DomainPointValue) value);
              } //End reading <VertexRestraint>

              //Read a <LineRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.LINE_RESTRAINT)) {
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = aux.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    }
                    //Reading the <Nature> of this restraint
                    OMElement restNature = aux.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    }
                    pointValues.add(pointValue);
                  }
                }
                //Adding this line restraint to the list
                value = new DomainLineValue(pointValues);
                value.setNature(DiscreteDomainValue.LINE_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addLineValue((DomainLineValue) value);
              } //End reading <LineRestraint>

              //Read an <EdgeRestraint>
              if (restraint.getLocalName().trim().equals("EdgeRestraint")) {
                //The edge label
                String edgeLabel = restraint.getAttributeValue(new QName(null, "edge"));
                //The restraint label
                String restLabel = restraint.getAttributeValue(new QName(null, "label"));
                //Initialization of the vertices labels string
                String verticesLabels = "";

                //Initialization of the auxiliary map for the edge restraint
                HashMap<String, Object> edgeValuesMap = new HashMap<>();

                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {

                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals("VertexRestraint")) {
                    pointValue = new PointValue();
                    //Read the vertex
                    String vertexLabel = aux.getAttributeValue(new QName(null, "vertex"));
                    Vertex vertex = this.dataModel.getPhysicalModel().getDomainTopology().getVertex(vertexLabel);
                    pointValue.setCoord(vertex.getCoords());
                    verticesLabels = verticesLabels + vertexLabel + " ";

                    //Reading the <Value>
                    OMElement restValue = restraint.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    } //End of <Value>

                    //Reading the <Nature> of this restraint
                    OMElement restNature = restraint.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    } //End of <Nature>
                    //Adding the point value to the list
                    pointValues.add(pointValue);
                  } //End of <PointLoad>
                } //End of loop over the vertices
                
                //Adding this edge restraint to the list
                value = new DomainLineValue(pointValues);
                value.setNature(DiscreteDomainValue.LINE_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                edgeValuesMap.put("EdgeLabel", edgeLabel);
                edgeValuesMap.put("VerticesLabels", verticesLabels);
                edgeValuesMap.put("DomainLineValue", value);
                values.addEdgeValue(restLabel, edgeValuesMap);
              } //End of <EdgeRestraint>

              //Read an <AreaRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.AREA_RESTRAINT)) {
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = aux.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    }
                    //Reading the <Nature> of this restraint
                    OMElement restNature = aux.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    }
                  }
                }
                //Adding this line restraint to the list
                value = new DomainAreaValue(pointValues);
                value.setNature(DiscreteDomainValue.AREA_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addAreaValue((DomainAreaValue) value);
              } //End reading <AreaRestraint>

              //Read a <VolumeRestraint>
              if (restraint.getLocalName().trim().equals(Persistence.VOLUME_RESTRAINT)) {
                //Read the integration order
                //                int[] intOrder = {0, 0, 0};
                //                if (!(restraint.getAttributeValue(new QName(null, "intOrd")) == null)) {
                //                  text = restraint.getAttributeValue(new QName(null, "intOrd")).trim();
                //                  StringTokenizer stk = new StringTokenizer(text, " ");
                //                  intOrder[0] = Integer.parseInt(stk.nextToken());
                //                  intOrder[1] = Integer.parseInt(stk.nextToken());
                //                  intOrder[2] = Integer.parseInt(stk.nextToken());
                //                }
                //Setting the ArrayList for the point loads
                ArrayList<PointValue> pointValues = new ArrayList<>();
                //Read the point loads of this line
                Iterator<OMElement> pointValuesIterator = restraint.getChildElements();
                while (pointValuesIterator.hasNext()) {
                  //Read the <PointLoad>
                  OMElement aux = pointValuesIterator.next();
                  if (!(aux == null) && aux.getLocalName().trim().equals(Persistence.POINT_RESTRAINT)) {
                    pointValue = new PointValue();
                    //Read the <Point>
                    OMElement coords = aux.getFirstChildWithName(new QName(ns, Persistence.POINT));
                    if (!(coords == null)) {
                      text = coords.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      double x = Double.parseDouble(stk.nextToken());
                      double y = Double.parseDouble(stk.nextToken());
                      double z = Double.parseDouble(stk.nextToken());
                      pointValue.setCoord(new IPoint3d(x, y, z));
                    }
                    //Reading the <Value>
                    OMElement restValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
                    if (!(restValue == null)) {
                      text = restValue.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      DoublePointValues dpv = new DoublePointValues();
                      while (stk.hasMoreTokens()) {
                        dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                      }
                      pointValue.setValue(dpv);
                    }
                    //Reading the <Nature> of this restraint
                    OMElement restNature = aux.getFirstChildWithName(new QName(ns, Persistence.NATURE));
                    if (!(restNature == null)) {
                      text = restNature.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      BooleanPointValues bpv = new BooleanPointValues();
                      while (stk.hasMoreTokens()) {
                        bpv.addPointValue(Boolean.parseBoolean(stk.nextToken()));
                      }
                      pointValue.setNature(bpv);
                    }
                  }
                }
                //Adding this volume restraint to the list
                value = new DomainVolumeValue(pointValues);
                value.setNature(DiscreteDomainValue.VOLUME_RESTRAINT);
                value.setId(restraint.getAttributeValue(new QName(null, "label")));
                values.addVolumeValue((DomainVolumeValue) value);
              } //End <VolumeRestraint>
            }
          } //End of the iterations over the restraints of a restraintsElement
          this.dataModel.getPhysicalModel().addRestraints(values);
        }
      } //End of the iterations over the restraints
    }
  }

  /**
   * Fill the materials list.
   * @param omElement the child of the xml input file containing the materials list
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillMaterialsFromFile(OMElement omElement, String ns) {

    Material mat;

    OMElement xmlElement;

    String text;

    // Read "<MaterialList ...>"
    OMElement materialListElement = omElement.getFirstChildWithName(new QName(ns, "MaterialList"));
    if (!(materialListElement == null)) {
      Iterator<OMElement> materialListIter = materialListElement.getChildElements();
      while (materialListIter.hasNext()) {
        OMElement materialNode = materialListIter.next();
        // read each Material
        if (!(materialNode == null) && (materialNode.getLocalName().trim().equals("Material"))) {
          // Read Attribute "<Material class=...>"
          String material = materialNode.getAttributeValue(new QName(null, "class")).trim();
          mat = Material.createInstance(material);

          // Read Attribute "<Material label=...>"
          mat.setLabel(materialNode.getAttributeValue(new QName(null, "label")).trim());

          // Read Material elements
          // Read "<Elasticity ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.ELASTICITY, Double.parseDouble(text));
          }
          // Read "<Elasticity22 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity22"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.ELASTICITY22, Double.parseDouble(text));
          }
          // Read "<Elasticity33 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Elasticity33"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.ELASTICITY33, Double.parseDouble(text));
          }
          // Read "<Poisson ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON, Double.parseDouble(text));
          }
          // Read "<Poisson12 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson12"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON12, Double.parseDouble(text));
          }
          // Read "<Poisson13 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson13"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON13, Double.parseDouble(text));
          }
          // Read "<Poisson21 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson21"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON21, Double.parseDouble(text));
          }
          // Read "<Poisson23 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson23"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON23, Double.parseDouble(text));
          }
          // Read "<Poisson31 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson31"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON31, Double.parseDouble(text));
          }
          // Read "<Poisson32 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Poisson32"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.POISSON32, Double.parseDouble(text));
          }
          // Read "<ThermalCoeff ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermalCoeff"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.THERMAL_COEFF, Double.parseDouble(text));
          }
          // Read "<Density ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Density"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.DENSITY, Double.parseDouble(text));
          }
          // Read "<DampingFactor ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DampingFactor"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.DAMPING_FACTOR, Double.parseDouble(text));
          }
          // Read "<Ec0 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ec0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.E_C0, Double.parseDouble(text));
          }
          // Read "<Ecm ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ecm"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.E_CM, Double.parseDouble(text));
          }
          // Read "<Fcm ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fcm"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.F_CM, Double.parseDouble(text));
          }
          // Read "<Dc1 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dc1"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.D_C1, Double.parseDouble(text));
          }
          // Read "<Dcu ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dcu"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.D_CU, Double.parseDouble(text));
          }
          // Read "<ShearModulus ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.SHEAR_MODULUS, Double.parseDouble(text));
          }
          // Read "<ShearModulus ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus13"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.SHEAR_MODULUS13, Double.parseDouble(text));
          }
          // Read "<ShearModulus ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearModulus23"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.SHEAR_MODULUS23, Double.parseDouble(text));
          }
          // Read "<ShearFactor ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ShearFactor"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Material.SHEAR_FACTOR, Double.parseDouble(text));
          }
          // Read "<Yielding ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Steel.YIELDING, Double.parseDouble(text));
          }
          // Read "<Yielding ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
          }
          // Read "<Yielding ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Yielding"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.YIELDING, Double.parseDouble(text));
          }
          // Read "<HardeningModulus ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, Double.parseDouble(text));
          }
          // Read "<KinematicHardeningModulus ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KinematicModulus"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS, Double.parseDouble(text));
          }
          // Read "<Frictional ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Frictional"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(DruckerPrager.FRICTIONAL_ANGLE, Double.parseDouble(text));
          }
          // Read "<Dilatancy ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dilatancy"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(DruckerPrager.DILATANCY_ANGLE, Double.parseDouble(text));
          }
          // Read "<Aproach ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MC_Aproach"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(DruckerPrager.MOHR_COULOMB_APROX, Double.parseDouble(text));
          }
          // Read "<F_cm ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fcm"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Ottosen.F_CM, Double.parseDouble(text));
          }
          // Read "<F_ctm ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fctm"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Ottosen.F_CTM, Double.parseDouble(text));
          }
          // Read "<Calibration ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Calibration"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Ottosen.CALIBRATION, Double.parseDouble(text));
          }
          // Read "<HardeningModulus ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningModulus"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.HARDENING_MODULUS, Double.parseDouble(text));
          }
          // Read "<Fck ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fck"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.F_CK, Double.parseDouble(text));
          }
          // Read "<Fc ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Fc"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.F_C, Double.parseDouble(text));
          }
          // Read "<Ft ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ft"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.F_T, Double.parseDouble(text));
          }
          // Read "<Ftr1 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr1"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.F_T_R1, Double.parseDouble(text));
          }
          // Read "<Ftr3 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ftr3"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.F_T_R3, Double.parseDouble(text));
          }
          // Read "<lcs ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "lcs"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.L_C_S, Double.parseDouble(text));
          }
          // Read "<alpha ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "alpha"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.ALPHA, Double.parseDouble(text));
          }
          // Read "<sp1 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp1"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.SP1, Double.parseDouble(text));
          }
          // Read "<sp2 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "sp2"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.SP2, Double.parseDouble(text));
          }
          // Read "<ec ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ec"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.E_C, Double.parseDouble(text));
          }
          // Read "<et ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "et"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.E_T, Double.parseDouble(text));
          }
          // Read "<E0 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.E0, Double.parseDouble(text));
          }
          // Read "<Es ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Es"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.E_S, Double.parseDouble(text));
          }
          // Read "<SurfaceShape ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SurfaceShape"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PseudoRankineDamage.SURFACE_SHAPE, Double.parseDouble(text));
          }
          // Read "<gf ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "gf"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.GF, Double.parseDouble(text));
          }
          // Read "<beta ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(Concrete.BETA, Double.parseDouble(text));
          }
          // Read "<Alpha ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alpha"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.ALPHA, Double.parseDouble(text));
          }
          // Read "<Eta ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Eta"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.ETA, Double.parseDouble(text));
          }
          // Read "<LengthBending ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthBending"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, Double.parseDouble(text));
          }
          // Read "<LengthTorsion ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTorsion"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, Double.parseDouble(text));
          }
          // Read "<a1 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a1"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.A1, Double.parseDouble(text));
          }
          // Read "<p1 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p1"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.P1, Double.parseDouble(text));
          }
          // Read "<a ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.A, Double.parseDouble(text));
          }
          // Read "<b ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "b"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.B, Double.parseDouble(text));
          }
          // Read "<p ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.P, Double.parseDouble(text));
          }
          // Read "<q ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "q"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.Q, Double.parseDouble(text));
          }
          // Read "<a2 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a2"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.A2, Double.parseDouble(text));
          }
          // Read "<p2 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p2"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.P2, Double.parseDouble(text));
          }
          // Read "<a3 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a3"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.A3, Double.parseDouble(text));
          }
          // Read "<p3 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "p3"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.P3, Double.parseDouble(text));
          }
          // Read "<etaO ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "etaO"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.ETAO, Double.parseDouble(text));
          }
          // Read "<ka ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ka"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.KA, Double.parseDouble(text));
          }
          // Read "<a3O ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "a30"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.A30, Double.parseDouble(text));
          }
          // Read "<Alfa ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Alfa"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.ALFA, Double.parseDouble(text));
          }
          // Read "<Beta ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Beta"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.BETA, Double.parseDouble(text));
          }
          // Read "<K0 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.KO, Double.parseDouble(text));
          }
          // Read "<Ratio ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Ratio"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicroplaneMaterial.RATIO, Double.parseDouble(text));
          }
          // Read "<C ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "C"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.C, Double.parseDouble(text));
          }
          // Read "<H ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "H"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.H, Double.parseDouble(text));
          }
          // Read "<LengthTension ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LengthTension"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(MicromorphicMaterial.LENGTH_TENSION, Double.parseDouble(text));
          }
          // Read "<AlfaStrainMic ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrainMic"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
          }
          // Read "<AlfaCurvature ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
          }
          // Read "<AlfaMicroexpansionGrad ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaMicroexpansionGrad"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD, Double.parseDouble(text));
          }
          // Read "<BetaStrainMic ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrainMic"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
          }
          // Read "<BetaCurvature ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
          }
          // Read "<BetaMicroexpansionGrad ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaMicroexpansionGrad"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD, Double.parseDouble(text));
          }
          // Read "<k0StrainMic ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0StrainMic"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
          }
          // Read "<k0Curvature ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
          }
          // Read "<k0MicroexpansionGrad ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0MicroexpansionGrad"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD, Double.parseDouble(text));
          }
          // Read "<AlfaStrain ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaStrain"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN, Double.parseDouble(text));
          }
          // Read "<AlfaCurvature ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "AlfaCurvature"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE, Double.parseDouble(text));
          }
          // Read "<BetaStrain ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaStrain"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PolarMicroplaneDamage.BETA_STRAIN, Double.parseDouble(text));
          }
          // Read "<BetaCurvature ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BetaCurvature"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE, Double.parseDouble(text));
          }
          // Read "<k0Strain ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Strain"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PolarMicroplaneDamage.KO_STRAIN, Double.parseDouble(text));
          }
          // Read "<k0Curvature ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "k0Curvature"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(PolarMicroplaneDamage.KO_CURVATURE, Double.parseDouble(text));
          }
          // Read "<LC ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LC"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.H, Double.parseDouble(text));
          }
          // Read "<Bth ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Bth"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.BTH, Double.parseDouble(text));
          }
          // Read "<KAPPA_0 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.KAPPA_0, Double.parseDouble(text));
          }
          // Read "<KAPPA_F ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_F"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialSoftening.KAPPA_F, Double.parseDouble(text));
          }
          // Read "<KAPPA_0_T ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_T"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.KAPPA_0_T, Double.parseDouble(text));
          }
          // Read "<KAPPA_0_C ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_C"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.KAPPA_0_C, Double.parseDouble(text));
          }
          // Read "<KAPPA_0_D ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0_D"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.KAPPA_0_D, Double.parseDouble(text));
          }
          // Read "<Kr ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Kr"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(DeVreeMaterial.K_R, Double.parseDouble(text));
          }
          // Read "<E2 ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "E2"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.E2, Double.parseDouble(text));
          }
          // Read "<Kc ...>" used in materials FMBMCarreira
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KC"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.KC, Double.parseDouble(text));
          }
          // Read "<Kt ...>" used in materials FMBMCarreira
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KT"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.KT, Double.parseDouble(text));
          }
          // Read "<D_0_II ...>" used in materials FMBMShearMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "D_0_II"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.D_0_II, Double.parseDouble(text));
          }
          // Read "<tu ...>" used in materials FMBMShearMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "tu"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.T_U, Double.parseDouble(text));
          }
          // Read "<Gf_s ...>" used in materials FMBMShearMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Gf_s"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(FractureMechanicsBasedMaterials.GF_S, Double.parseDouble(text));
          }
          // Read "<Betha ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.BETHA, Double.parseDouble(text));
          }
          // Read "<Betha_T ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_T"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.BETHA_T, Double.parseDouble(text));
          }
          // Read "<Betha_C ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_C"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.BETHA_C, Double.parseDouble(text));
          }
          // Read "<Betha_D ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Betha_D"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.BETHA_D, Double.parseDouble(text));
          }
          // Read "<Aph ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.ALPHA, Double.parseDouble(text));
          }
          // Read "<Aph_T ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_T"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.ALPHA_T, Double.parseDouble(text));
          }
          // Read "<Aph_C ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_C"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.ALPHA_C, Double.parseDouble(text));
          }
          // Read "<Aph_D ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Aph_D"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.ALPHA_D, Double.parseDouble(text));
          }
          // Read "<KAPPA_0 ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialDamage.KAPPA_0, Double.parseDouble(text));
          }
          // Read "<KAPPA_F ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "KAPPA_F"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ExponentialSoftening.KAPPA_F, Double.parseDouble(text));
          }
          // Read "<at ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "at"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.A_T, Double.parseDouble(text));
          }
          // Read "<bt ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "bt"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.B_T, Double.parseDouble(text));
          }
          // Read "<kat ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "kat"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.KA_T, Double.parseDouble(text));
          }
          // Read "<ac ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ac"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.A_C, Double.parseDouble(text));
          }
          // Read "<bc ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "bc"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.B_C, Double.parseDouble(text));
          }
          // Read "<kac ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "kac"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.KA_C, Double.parseDouble(text));
          }
          // Read "<ft0 ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ft0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.F_T_0, Double.parseDouble(text));
          }
          // Read "<fc0 ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "fc0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.F_C_0, Double.parseDouble(text));
          }
          // Read "<fte ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "fte"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.F_T_E, Double.parseDouble(text));
          }
          // Read "<fce ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "fce"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.F_C_E, Double.parseDouble(text));
          }
          // Read "<Dt0 ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dt0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.D_T_0, Double.parseDouble(text));
          }
          // Read "<Dc0 ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Dc0"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.D_C_0, Double.parseDouble(text));
          }
          // Read "<ct ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ct"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.C_T, Double.parseDouble(text));
          }
          // Read "<cc ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "cc"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.C_C, Double.parseDouble(text));
          }
          // Read "<btht ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "btht"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.BTH_T, Double.parseDouble(text));
          }
          // Read "<bthc ...>" used in materials DamageMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "bthc"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(BidissipativeMaterial.BTH_C, Double.parseDouble(text));
          }
          // Read "<R>" used in LemaitreMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "CONSTANT_R"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(LemaitreMaterial.CONSTANT_R, Double.parseDouble(text));
          }
          // Read "<S>" used in LemaitreMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "CONSTANT_S"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(LemaitreMaterial.CONSTANT_S, Double.parseDouble(text));
          }
          // Read "<BETA_VOLUMETRIC_DAMAGE_FACTOR>" used in
          // GeneralIsotropicDeviatoricVolumetricDamageableMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA_VOLUMETRIC_DAMAGE_FACTOR"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_VOLUMETRIC_DAMAGE_FACTOR, Double.parseDouble(text));
          }
          // Read "<BETA_DEVIATORIC_DAMAGE_FACTOR>" used in
          // GeneralIsotropicDeviatoricVolumetricDamageableMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA_DEVIATORIC_DAMAGE_FACTOR"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_DEVIATORIC_DAMAGE_FACTOR, Double.parseDouble(text));
          }
          // Read "<BETA_SHEAR_COSSERAT_DAMAGE_FACTOR>" used in
          // GeneralIsotropicDeviatoricVolumetricDamageableMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETA_SHEAR_COSSERAT_DAMAGE_FACTOR"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(GeneralIsotropicDeviatoricVolumetricDamageableMaterial.BETA_SHEAR_COSSERAT_DAMAGE_FACTOR, Double.parseDouble(text));
          }

          // Read "<HardeningLaw ...>" used in elastoplastic materials
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "HardeningLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw inelasticLaw = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, inelasticLaw);
            ((Hardenable) mat).setInelasticLaw(inelasticLaw);
          }

          // Read "<DamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((DamageableMaterial) mat).setDamageLaw(dl);
          }

          // Read "<TensionDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "TensionDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((MazarsModifiedDamage) mat).setTensionDamageLaw(dl);
          }

          // Read "<CompessionDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "CompressionDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((MazarsModifiedDamage) mat).setCompressionDamageLaw(dl);
          }

          // Read "<LeukartDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LeukartDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((LeukartRammMaterial) mat).setDamageLaw(dl);
          }
          // Read "<ThermoForceDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ThermoForceDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((ThermoForceMaterial) mat).setDamageLaw(dl);
          }
          // Read "<IFIDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "IFIDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((IfiMaterial) mat).setDamageLaw(dl);
          }
          // Read "<SimoJuDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SimoJuDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((SimoJuMaterial) mat).setDamageLaw(dl);
          }
          // Read "<SimoJuMicropolarDamageLaw ...>" used in materials
          // DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SimoJuMicropolarDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((SimoJuMicropolarMaterial) mat).setDamageLaw(dl);
          }
          // Read "<JuDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "JuDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((JuMaterial) mat).setDamageLaw(dl);
          }
          // Read "<JuMicropolarDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "JuMicropolarDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((JuMicropolarMaterial) mat).setDamageLaw(dl);
          }
          // Read "<MazarsDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((MazarsMaterial) mat).setDamageLaw(dl);
          }
          // Read "<MazarsMicropolarDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsMicropolarDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((MazarsMicropolarMaterial) mat).setDamageLaw(dl);
          }
          // Read "<MazarsLemaitreDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsLemaitreDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((MazarsLemaitreMaterial) mat).setDamageLaw(dl);
          }
          // Read "<MazarsLemaitreMicropolarDamageLaw ...>" used in
          // micro-polar materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsLemaitreMicropolarDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((MazarsLemaitreMicropolarMaterial) mat).setDamageLaw(dl);
          }
          // Read "<DeVreeDamageLaw ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeVreeDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((DeVreeMaterial) mat).setDamageLaw(dl);
          }
          // Read "<DeVreeMicropolarDamageLaw ...>" used in materials
          // DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeVreeMicropolarDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((DeVreeMicropolarMaterial) mat).setDamageLaw(dl);
          }
          // Read "<LemaitreChabocheDamageLaw ...>" used in materials
          // DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LemaitreChabocheDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((LemaitreChabocheMaterial) mat).setDamageLaw(dl);
          }
          // Read "<LemaitreChabocheMicropolarDamageLaw ...>" used in
          // materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LemaitreChabocheMicropolarDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((LemaitreChabocheMicropolarMaterial) mat).setDamageLaw(dl);
          }
          // Read
          // "<GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsDamageLaw
          // ...>" used in materials
          // GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsDamageLaw"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) mat).setDamageLaw(dl);
          }
          // Read "<VolumetricTensionEvolution ...>" used in materials
          // DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "VolumetricTensionEvolution"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((VolumetricMaterial) mat).setVolumetricTensionLaw(dl);
          }
          // Read "<VolumetricCompressionEvolution ...>" used in materials
          // DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "VolumetricCompressionEvolution"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((VolumetricMaterial) mat).setVolumetricCompressionLaw(dl);
          }
          // Read "<DeviatoricEvolution ...>" used in materials DamageLaw
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "DeviatoricEvolution"));
          if (!(xmlElement == null)) {
            InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
            fillInelasticLaw(ns, xmlElement, mat, dl);
            ((VolumetricDeviatoricMaterial) mat).setDeviatoricLaw(dl);
          }
          // Read "<BondLaw ...>" used in materials
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawX"));
          if (!(xmlElement == null)) {
            BondLaw bl = this.getBondLaw(ns, xmlElement);
            fillBondLaw(ns, xmlElement, mat, bl);
            ((BondMaterial) mat).setLawX(bl);
          }
          // Read "<BondLaw ...>" used in materials
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawY"));
          if (!(xmlElement == null)) {
            BondLaw bl = this.getBondLaw(ns, xmlElement);
            fillBondLaw(ns, xmlElement, mat, bl);
            ((BondMaterial) mat).setLawY(bl);
          }
          // Read "<BondLaw ...>" used in materials
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BondLawZ"));
          if (!(xmlElement == null)) {
            BondLaw bl = this.getBondLaw(ns, xmlElement);
            fillBondLaw(ns, xmlElement, mat, bl);
            ((BondMaterial) mat).setLawZ(bl);
          }

          // Read "<FractureEnergy ...>" used in materials
          // ConcreteCohesiveCrack
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "FractureEnergy"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY, Double.parseDouble(text));
          }
          // Read "<TensileStrength ...>" used in materials
          // ConcreteCohesiveCrack
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "TensileStrength"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH, Double.parseDouble(text));
          }
          // Read "<InitialCrackShearStiffness ...>" used in materials
          // ConcreteCohesiveCrack
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "InitialCrackShearStiffness"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS, Double.parseDouble(text));
          }
          // Read "<Conductivity ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Conductivity"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ThermalIsotropicMaterial.CONDUCTIVITY, Double.parseDouble(text));
          }
          // Read "<SpecificHeat ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "SpecificHeat"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ThermalIsotropicMaterial.SPECIFC_HEAT, Double.parseDouble(text));
          }
          // Read "<Emissivity ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Emissivity"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            mat.setMaterialValues(ThermalIsotropicMaterial.EMISSIVITY, Double.parseDouble(text));
          }

          // Read "<MomentCurvatureList ...>"
          xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MomentCurvatureList"));
          if (!(xmlElement == null)) {
            Iterator<Node> mcListIter = xmlElement.getChildElements();
            while (mcListIter.hasNext()) {
              OMElement isNode = (OMElement) mcListIter.next();
              if (!(isNode == null) && (isNode.getLocalName().trim().equals("MomentCurvatureLaw"))) {
                MomentCurvatureLaw mc = this.getMomentCurvatureLaw(ns, isNode);

                fillMomentCurvatureLaw(ns, isNode, mat, mc);

                if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("EA")) {
                  ((MomentCurvatureMaterial) mat).setLawEa(mc);
                }
                if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("EIz")) {
                  ((MomentCurvatureMaterial) mat).setLawEIz(mc);
                }
                if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("EIy")) {
                  ((MomentCurvatureMaterial) mat).setLawEIy(mc);
                }
                if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("GJ")) {
                  ((MomentCurvatureMaterial) mat).setLawGj(mc);
                }
                if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("GAy")) {
                  ((MomentCurvatureMaterial) mat).setLawGAy(mc);
                }
                if (isNode.getAttributeValue(new QName(null, "direction")).trim().equals("GAz")) {
                  ((MomentCurvatureMaterial) mat).setLawGAz(mc);
                }
              }
            }
          }

          this.dataModel.getPhysicalModel().addMaterial(mat);
        } // end of read each Material
      } // end of while (materialListIter.hasNext())
    } else {
      System.out.println("Erro fill material");
    } //end of MaterialListElement
  }

  /**
   * This method fill the damage law of the material.
   * @param xmlElement omeElement.
   * @param ns The name of the Damage Law for one material.
   * @return The damage law.
   */
  private InelasticLaw getInelasticLaw(String ns, OMElement xmlElement) {
    InelasticLaw inelasticLaw = null;
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponential")) {
      inelasticLaw = new DamageLawExponential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponentialGeers")) {
      inelasticLaw = new DamageLawExponentialGeers();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawContinuumPolynomial")) {
      inelasticLaw = new DamageLawContinuumPolynomial();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPolynomial")) {
      inelasticLaw = new DamageLawPolynomial();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinearGeneral")) {
      inelasticLaw = new DamageLawLinearGeneral();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinear")) {
      inelasticLaw = new DamageLawLinear();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawBiLinear")) {
      inelasticLaw = new DamageLawBiLinear();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPotential")) {
      inelasticLaw = new DamageLawPotential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawLinear")) {
      inelasticLaw = new HardeningLawLinear();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawExponential")) {
      inelasticLaw = new HardeningLawExponential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawSouza")) {
      inelasticLaw = new HardeningLawSouza();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HardeningLawExponentialGeneral")) {
      inelasticLaw = new HardeningLawPotential();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawPotentialSimplified")) {
      inelasticLaw = new DamageLawPotentialSimplified();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawExponentialJirasek")) {
      inelasticLaw = new DamageLawExponentialJirasek();
    } else if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DamageLawLinearJirasek")) {
      inelasticLaw = new DamageLawLinearJirasek();
    }

    return inelasticLaw;
  }

  /**
   * This method fill the variables of damage law.
   * @param ns The name of the Damage Law for one material.
   * @param xmlElement omeElemet
   * @param mat The material.
   * @param inl The damage law.
   */
  private void fillInelasticLaw(String ns, OMElement xmlElement, Material mat, InelasticLaw inl) {
    // Exponential variables to fill
    OMElement inlXmlElement;
    if (xmlElement.getFirstChildWithName(new QName(ns, "DamageLawVariables")) != null) {
      inlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "DamageLawVariables"));
    } else if (xmlElement.getFirstChildWithName(new QName(ns, "HardeningVariables")) != null) {
      inlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "HardeningVariables"));
      OMElement internalXmlElement;
      String text;
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "HardeningModulus"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        mat.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KinematicModulus"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        mat.setMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS, Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, Double.parseDouble(text));
        double k0 = mat.getMaterialValues(ElastoPlasticMaterial.YIELDING) / mat.getMaterialValues(Material.ELASTICITY);
        inl.setKappa0(k0);
      }
    } else {
      inlXmlElement = null;
    }

    OMElement internalXmlElement;
    String text;
    if (inl instanceof DamageLawExponential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponential) inl).setAlpha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "BETHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponential) inl).setBetha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawExponential) inl).setKappa(kappa0);
        inl.setKappa0(kappa0);
      }
    }
    if (inl instanceof DamageLawExponentialGeers) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setN(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setN1(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setN2(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "cg"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawExponentialGeers) inl).setCg(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawExponentialGeers) inl).setK0(kappa0);
        inl.setKappa0(kappa0);
      }
    } else if (inl instanceof DamageLawContinuumPolynomial) {
      // Polynomial variables to fill
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "TLim"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawContinuumPolynomial) inl).setTLim(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "DLim"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawContinuumPolynomial) inl).setDLim(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Eeq"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawContinuumPolynomial) inl).setEeq(Double.parseDouble(text));
      }
    } else if (inl instanceof DamageLawPolynomial) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPolynomial) inl).setAlpha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "BETHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPolynomial) inl).setBetha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawPolynomial) inl).setKappa(kappa0);
        inl.setKappa0(kappa0);
      }
    } else if (inl instanceof DamageLawLinearGeneral) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Kdl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawLinearGeneral) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "H"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawLinearGeneral) inl).setInelasticModulus(dlim);
      }
      ((DamageLawLinearGeneral) inl).setElasticModulus(mat.getMaterialValues(Material.ELASTICITY));
    } else if (inl instanceof DamageLawLinear) {
      // Linear variables to fill
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KdlF"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawLinear) inl).setKf(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Kdl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawLinear) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
    } else if (inl instanceof DamageLawBiLinear) {
      // Linear variables to fill
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Kdbl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KdblCR"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawBiLinear) inl).setKcr(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KdblU"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawBiLinear) inl).setKu(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Fdbl0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double f0 = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setF0(f0);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "FdblCR"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fcr = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setFcr(fcr);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "FdblU"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fu = Double.parseDouble(text);
        ((DamageLawBiLinear) inl).setFu(fu);
      }
    } else if (inl instanceof DamageLawPotential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawPotential) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "kf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotential) inl).setKf(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotential) inl).setA(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "b"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotential) inl).setB(Double.parseDouble(text));
      }
    } else if (inl instanceof DamageLawPotentialSimplified) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double dlim = Double.parseDouble(text);
        ((DamageLawPotentialSimplified) inl).setK0(dlim);
        inl.setKappa0(dlim);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "kf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotentialSimplified) inl).setKf(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DamageLawPotentialSimplified) inl).setA(Double.parseDouble(text));
      }
    } else if (inl instanceof DamageLawExponentialJirasek || inl instanceof DamageLawLinearJirasek) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA_0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((DamageLawExponentialJirasek) inl).setKappa(kappa0);
        inl.setKappa0(kappa0);
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA_F"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappaF = Double.parseDouble(text);
        ((DamageLawExponentialJirasek) inl).setKappaF(kappaF);
      }
    } else if (inl instanceof HardeningLawLinear) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "HardeningModulus"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawLinear) inl).setInelaticModulus(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double yielding = (Double.parseDouble(text));
        double elasticity = mat.getMaterialValues(Material.ELASTICITY);
        mat.setMaterialValues(ElastoPlasticMaterial.YIELDING, yielding);
        double k0 = yielding / elasticity;
        ((HardeningLawLinear) inl).setKappa0(k0);
      }
    }
    if (inl instanceof HardeningLawExponential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawExponential) inl).setAlpha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "BETHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawExponential) inl).setBetha(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "KAPPA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double kappa0 = Double.parseDouble(text);
        ((HardeningLawExponential) inl).setKappa(kappa0);
      }
    }
    if (inl instanceof HardeningLawPotential) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setA(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "b"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setB(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "n"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setN(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "k0"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawPotential) inl).setK0(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fy = Double.parseDouble(text);
        ((HardeningLawPotential) inl).setFy(fy);
      }
    }
    if (inl instanceof HardeningLawSouza) {
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "a"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawSouza) inl).setA(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "b"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HardeningLawSouza) inl).setB(Double.parseDouble(text));
      }
      internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "Yielding"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        double fy = Double.parseDouble(text);
        ((HardeningLawSouza) inl).setFy(fy);
      }
    }

    internalXmlElement = inlXmlElement.getFirstChildWithName(new QName(ns, "DamageThreshold"));
    if (!(internalXmlElement == null)) {
      text = internalXmlElement.getText().trim();
      inl.setDamageThreshold(Double.parseDouble(text));
    }
  }

  /**
   * @param ns name space.
   * @param xmlElement omeElement.
   * @return damage law.
   */
  private BondLaw getBondLaw(String ns, OMElement xmlElement) {
    BondLaw bl = null;
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("EligehausenBondLaw")) {
      bl = new EligehausenBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("HawkinsBondLaw")) {
      bl = new HawkinsBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("LinearBondLaw")) {
      bl = new LinearBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("DoerrBondLaw")) {
      bl = new DoerrBondLaw();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveLawHillerborgES")) {
      bl = new CohesiveLawHillerborgEs();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveLawHillerborgLS")) {
      bl = new CohesiveLawHillerborgLs();
    }
    if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("CohesiveLawXu")) {
      bl = new CohesiveLawXu();
    }
    return bl;
  }

  /**
   * @param ns name space.
   * @param xmlElement omeElemet
   * @param mat material.
   * @param bl damage law.
   */
  private void fillBondLaw(String ns, OMElement xmlElement, Material mat, BondLaw bl) {
    // Exponential variables to fill
    OMElement dmlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "BondLawVariables"));

    OMElement internalXmlElement;
    String text;
    if (bl instanceof EligehausenBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setS1(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setS2(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s3"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setS3(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauMax"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setTmax(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauF"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setTf(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((EligehausenBondLaw) bl).setAlpha(Double.parseDouble(text));
      }
    }
    if (bl instanceof HawkinsBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setS1(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setS2(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "s3"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setS3(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauMax"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setTmax(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "TauF"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setTf(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "Tau1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((HawkinsBondLaw) bl).setT1(Double.parseDouble(text));
      }
    }
    if (bl instanceof LinearBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "E"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((LinearBondLaw) bl).setE(Double.parseDouble(text));
      }
    }
    if (bl instanceof DoerrBondLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA1"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha1(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA2"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha2(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA3"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha3(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "BOND_ALPHA4"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setAlpha4(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "fct"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setFct(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "sf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((DoerrBondLaw) bl).setSf(Double.parseDouble(text));
      }
    }

    if (bl instanceof CohesiveLawXu) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "d"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setD(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "ft"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setFt(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "gf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setGf(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "fck"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setFck(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "we"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawXu) bl).setWe(Double.parseDouble(text));
      }
    }

    if (bl instanceof CohesiveLawHillerborgLs) {

      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "ft"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgLs) bl).setFt(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "we"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgLs) bl).setWe(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "wc"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgLs) bl).setWc(Double.parseDouble(text));
      }
    }

    if (bl instanceof CohesiveLawHillerborgEs) {

      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "ft"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setFt(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "we"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setWe(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "wc"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setWc(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "gf"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((CohesiveLawHillerborgEs) bl).setGf(Double.parseDouble(text));
      }

    }
  }

  /**
   * This method fill the damage law of the material.
   * @param xmlElement omeElement.
   * @param ns The name of the Damage Law for one material.
   * @return The damage law.
   */
  private MomentCurvatureLaw getMomentCurvatureLaw(String ns, OMElement xmlElement) {
    MomentCurvatureLaw momentCurvatureLaw = null;

    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("EA")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureAxialLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }
    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("EIz")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureBransonLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureGhaliFavreLaw")) {
        momentCurvatureLaw = new MomentCurvatureGhaliFavreLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }
    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("EIy")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureBransonLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureGhaliFavreLaw")) {
        momentCurvatureLaw = new MomentCurvatureGhaliFavreLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }

    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("GJ")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTorcionalLaw")) {
        momentCurvatureLaw = new MomentCurvatureTorcionalLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }

    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("GAy")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureShearLaw")) {
        momentCurvatureLaw = new MomentCurvatureBransonLaw();
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }
    if (xmlElement.getAttributeValue(new QName(null, "direction")).trim().equals("GAz")) {
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureShearLaw")) {
        //TODO
      }
      if (xmlElement.getAttributeValue(new QName(null, "class")).trim().equals("MomentCurvatureTable")) {
        momentCurvatureLaw = new MomentCurvatureTable();
      }
    }

    return momentCurvatureLaw;
  }

  /**
   * @param ns name space.
   * @param xmlElement omeElemet
   * @param mat material.
   * @param mc MomentCurvature law.
   */
  private void fillMomentCurvatureLaw(String ns, OMElement xmlElement, Material mat, MomentCurvatureLaw mc) {
    // Exponential variables to fill
    OMElement dmlXmlElement = xmlElement.getFirstChildWithName(new QName(ns, "MomentCurvatureVariables"));

    OMElement internalXmlElement;
    String text;
    if (mc instanceof MomentCurvatureBransonLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "my"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cy"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mrn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMrn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "myn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMyn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mun"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setMun(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "crn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCrn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cyn"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCyn(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cun"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureBransonLaw) mc).setCun(Double.parseDouble(text));
      }

    }

    if (mc instanceof MomentCurvatureTorcionalLaw) {
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mtr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setMtr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mtcr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setMtcr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "rtr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setRtr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "rtcr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureTorcionalLaw) mc).setRtcr(Double.parseDouble(text));
      }
    }

    if (mc instanceof MomentCurvatureGhaliFavreLaw) {

      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setMr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "my"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setMy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "mu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setMu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cr"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setCr(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cy"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setCy(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "cu"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setCu(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "i2r"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setI2r(Double.parseDouble(text));
      }
      internalXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "bb"));
      if (!(internalXmlElement == null)) {
        text = internalXmlElement.getText().trim();
        ((MomentCurvatureGhaliFavreLaw) mc).setBb(Double.parseDouble(text));
      }

    }

    if (mc instanceof MomentCurvatureAxialLaw) {
      //TODO
    }

    if (mc instanceof MomentCurvatureTable) {
      OMElement pMcPointsListXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "PositiveMCPointsList"));
      if (!(pMcPointsListXmlElement == null)) {
        @SuppressWarnings("unchecked")
        Iterator<Node> pointsListIter = pMcPointsListXmlElement.getChildElements();
        while (pointsListIter.hasNext()) {
          OMElement mcPointXmlElement = (OMElement) pointsListIter.next();
          if (!(mcPointXmlElement == null) && (mcPointXmlElement.getLocalName().trim().equals("MCPoint"))) {
            text = mcPointXmlElement.getText().trim();
            IPoint3d mcPoint = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            mcPoint.setX(Double.parseDouble(stk.nextToken()));
            mcPoint.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              mcPoint.setZ(Double.parseDouble(stk.nextToken()));
            }
            ((MomentCurvatureTable) mc).getMcPositivePointsList().add(mcPoint);
          }
        }
      }

      OMElement nMcPointsListXmlElement = dmlXmlElement.getFirstChildWithName(new QName(ns, "NegativeMCPointsList"));
      if (!(nMcPointsListXmlElement == null)) {
        @SuppressWarnings("unchecked")
        Iterator<Node> pointsListIter = nMcPointsListXmlElement.getChildElements();
        while (pointsListIter.hasNext()) {
          OMElement mcPointXmlElement = (OMElement) pointsListIter.next();
          if (!(mcPointXmlElement == null) && (mcPointXmlElement.getLocalName().trim().equals("MCPoint"))) {
            text = mcPointXmlElement.getText().trim();
            IPoint3d mcPoint = new IPoint3d();
            StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
            mcPoint.setX(Double.parseDouble(stk.nextToken()));
            mcPoint.setY(Double.parseDouble(stk.nextToken()));
            if (stk.hasMoreTokens()) {
              mcPoint.setZ(Double.parseDouble(stk.nextToken()));
            }
            ((MomentCurvatureTable) mc).getMcNegativePointsList().add(mcPoint);
          }
        }
      }
    }
  }

  /**
   * Fill the degenerations list.
   * @param omElement
   * @param ns
   * @throws Exception 
   */
  @SuppressWarnings("unchecked")
  public void fillDegenerationsFromFile(OMElement omElement, String ns) throws Exception {

    Degeneration dg;

    OMElement xmlElement;

    String text;

    // ***TAGS FOR DEGENERATION DATA INPUT***
    // Read "<DegenerationList ...>"
    OMElement degenerationListElement = omElement.getFirstChildWithName(new QName(ns, "DegenerationList"));
    if (!(degenerationListElement == null)) {
      Iterator<OMElement> degenerationListIter = degenerationListElement.getChildElements();
      while (degenerationListIter.hasNext()) {
        OMElement degenerationNode = degenerationListIter.next();
        // read each Degeneration
        if (!(degenerationNode == null) && (degenerationNode.getLocalName().trim().equals("Degeneration"))) {
          if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
            PrescribedDegeneration pdg = new PrescribedDegeneration();
            dg = pdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("NonLinearPrescribedDegeneration")) {
            NonLinearPrescribedDegeneration pdg = new NonLinearPrescribedDegeneration();
            dg = pdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("UnifiedMicroplaneDegeneration")) {
            UnifiedMicroplaneDegeneration unifMicDg = new UnifiedMicroplaneDegeneration();
            dg = unifMicDg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationOzbolt")) {
            MicroplaneDegenerationOzbolt mdg = new MicroplaneDegenerationOzbolt();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartVree")) {
            MicroplaneDegenerationLeukart mdg = new MicroplaneDegenerationLeukartVree();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationLeukartSimo")) {
            MicroplaneDegenerationLeukart mdg = new MicroplaneDegenerationLeukartSimo();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchVree")) {
            MicroplaneDegenerationMicrostretch mdg = new MicroplaneDegenerationMicrostretchVree();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicrostretchSimo")) {
            MicroplaneDegenerationMicrostretch mdg = new MicroplaneDegenerationMicrostretchSimo();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarVree")) {
            MicroplaneDegenerationMicropolar mdg = new MicroplaneDegenerationMicropolarVree();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("MicroplaneDegenerationMicropolarSimo")) {
            MicroplaneDegenerationMicropolar mdg = new MicroplaneDegenerationMicropolarSimo();
            dg = mdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("CrossSection")) {
            CrossSection csdg = new CrossSection();
            dg = csdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("Thickness")) {
            Thickness csdg = new Thickness();
            dg = csdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PlaneShellThickness")) {
            PlaneShellThickness csdg = new PlaneShellThickness();
            dg = csdg;
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("XFEMPrescribedDegeneration")) {
            PrescribedDegeneration xFemPdg = new XfemPrescribedDegeneration();
            dg = xFemPdg;
          } else {
            throw new Exception("Invalid Degeneration Class");
          }
          dg.setOriginalLabel(degenerationNode.getAttributeValue(new QName(null, "label")).trim());
          dg.setLabel(degenerationNode.getAttributeValue(new QName(null, "label")).trim());

          // Read "<Area ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Area"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setArea(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setArea(Double.parseDouble(text));
            }
          } // end of Read "<Area ...>"

          // Read "<Ix ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Ix"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setIx(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setIx(Double.parseDouble(text));
            }
          } // end of Read "<Ix ...>"

          // Read "<Iy ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iy"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setIy(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setIy(Double.parseDouble(text));
            }
          } // end of Read "<Iy ...>"

          // Read "<Iz ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Iz"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setIz(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setIz(Double.parseDouble(text));
            }
          } // end of Read "<Iz ...>"

          // Read "<Height ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Height"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setHeight(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setHeight(Double.parseDouble(text));
            }
          } // end of Read "<Height ...>"

          // Read "<Thickness ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setThickness(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setThickness(Double.parseDouble(text));
            }
          } // end of Read "<Thickness ...>"

          // Read "<CSMaterial ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "CSMaterial"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setMaterial(this.dataModel.getPhysicalModel().getMaterial(text));
            } else if (dg instanceof NonLinearPrescribedDegeneration) {
              ((NonLinearPrescribedDegeneration) dg).setMaterial(this.dataModel.getPhysicalModel().getMaterial(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setMaterial(this.dataModel.getPhysicalModel().getMaterial(text));
            }
          } // end of Read "<CSMaterial ...>"

          // Read "<FormFactorY ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorY"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setFormFactorY(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setFormFactorY(Double.parseDouble(text));
            }
          } // end of Read "<FormFactorY ...>"

          // Read "<FormFactorZ ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "FormFactorZ"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof PrescribedDegeneration) {
              ((PrescribedDegeneration) dg).setFormFactorZ(Double.parseDouble(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setFormFactorZ(Double.parseDouble(text));
            }
          } // end of Read "<FormFactorZ ...>"

          // Read "<Position ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Position"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setPosition(Integer.parseInt(text));
            }
          } // end of Read "<Position ...>"

          // Read "<numMaxMicroplanes ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "numMaxMicroplanes"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof MicroplaneDegenerationOzbolt) {
              ((MicroplaneDegenerationOzbolt) dg).setNumMaxMicroplanes(Integer.parseInt(text));
            }
            if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
              ((MicroplaneDegenerationLeukart) dg).setNumMaxMicroplanes(Integer.parseInt(text));
            }
            if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
              ((MicroplaneDegenerationMicrostretch) dg).setNumMaxMicroplanes(Integer.parseInt(text));
            }
            if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
              ((MicroplaneDegenerationMicropolar) dg).setNumMaxMicroplanes(Integer.parseInt(text));
            }
          } // end of Read "<numMaxMicroplanes ...>"

          // Read "<symmetric ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "symmetric"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (Boolean.parseBoolean(text)) {
              if (dg instanceof MicroplaneDegenerationOzbolt) {
                ((MicroplaneDegenerationOzbolt) dg).setSymmetric(true);
              }
              if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
                ((MicroplaneDegenerationLeukart) dg).setSymmetric(true);
              }
              if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
                ((MicroplaneDegenerationMicrostretch) dg).setSymmetric(true);
              }
              if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
                ((MicroplaneDegenerationMicropolar) dg).setSymmetric(true);
              }
            }
          } // end of Read "<symmetric ...>"

          // Read "<radius ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "radius"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof MicroplaneDegenerationOzbolt) {
              ((MicroplaneDegenerationOzbolt) dg).setRadius(Double.parseDouble(text));
            }
            if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
              ((MicroplaneDegenerationLeukart) dg).setRadius(Double.parseDouble(text));
            }
            if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
              ((MicroplaneDegenerationMicrostretch) dg).setRadius(Double.parseDouble(text));
            }
            if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
              ((MicroplaneDegenerationMicropolar) dg).setRadius(Double.parseDouble(text));
            }
          } // end of Read "<radius ...>"

          // Read "<thickness ...>"
          xmlElement = degenerationNode.getFirstChildWithName(new QName(ns, "Thickness"));
          if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            if (dg instanceof MicroplaneDegenerationOzbolt) {
              ((MicroplaneDegenerationOzbolt) dg).setThickness(Double.parseDouble(text));
            }
            if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
              ((MicroplaneDegenerationLeukart) dg).setThickness(Double.parseDouble(text));
            }
            if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {
              ((MicroplaneDegenerationMicrostretch) dg).setThickness(Double.parseDouble(text));
            }
            if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {
              ((MicroplaneDegenerationMicropolar) dg).setThickness(Double.parseDouble(text));
            }
          } // end of Read "<thickness ...>"

          this.dataModel.getPhysicalModel().addDegeneration(dg);
        } // end of each Degeneration
      } // end of while (DegenerationListIter.hasNext())
    } else {
      System.out.println("Error fill Degenerations List");
    }
  }

  /**
   * Returns the data model.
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
   * Returns the model data manager.
   * @return the model data manager
   */
  public MeshfreeModelGenerator getDataManager() {
    return dataManager;
  }

  /**
   * Set the model data manager.
   * @param dataManager the model data manager to set
   */
  public void setDataManager(MeshfreeModelGenerator dataManager) {
    this.dataManager = dataManager;
  }

  @Override
  public void update(Observable o, Object arg) {
    // TODO Auto-generated method stub

  }

}
