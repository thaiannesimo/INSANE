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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.datamodel.MeshfreeModelGenerator;
import br.ufmg.dees.insane.model.datamodel.physicalmodel.PhysicalModel;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EsPimQuadrilateral2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomainStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPimQuadrilateral2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NsPimTriangular2dStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.TriangularCellBased2D;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.InfluenceDomainsStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.NodalDistributionStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.topology.RandomDistribution;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.radialfunction.ExponentialRf;
import br.ufmg.dees.insane.util.radialfunction.MultiquadricRf;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;
import br.ufmg.dees.insane.util.radialfunction.UnitaryRadius;
import br.ufmg.dees.insane.util.values.DomainAreaValue;
import br.ufmg.dees.insane.util.values.DomainLineValue;
import br.ufmg.dees.insane.util.values.DomainPointValue;
import br.ufmg.dees.insane.util.values.DomainValue;
import br.ufmg.dees.insane.util.values.DomainVolumeValue;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValuesSet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;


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
    this.dataModel = new DataModel();
  }

  /**
   * Fills the data model from an input file.
   * @param path the path of the input file
   */
  public void fillInsaneFromFile(String path) {

    System.out.println("----------------------------------------------------");
    System.out.println("Filling the data model from the input file");
    System.out.println("----------------------------------------------------");
    long startTimeTot = System.currentTimeMillis();

    try {

      OMElement root = readXmlFile(path);
      String ns = root.getNamespace().getNamespaceURI();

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
   * @throws Exception exception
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
      String modelType = discreteModelParametersElement.getAttributeValue(new QName(null, "model")).trim();
      String domain = discreteModelParametersElement.getAttributeValue(new QName(null, "domain")).trim();
      this.dataModel.addDiscreteModelParameters(DataModel.MODEL, modelType);
      this.dataModel.addDiscreteModelParameters(DataModel.DOMAIN, domain);

      //Reading the <PimModelGenerator>
      if (!(discreteModelParametersElement.getFirstChildWithName(new QName(ns, "DiscreteModelGenerator")) == null)) {
        text = discreteModelParametersElement.getFirstChildWithName(new QName(ns, "DiscreteModelGenerator")).getText().trim();
        this.dataManager = MeshfreeModelGenerator.createInstance(text);
      }

      //      //Initialization of the model generator
      //      if (modelType.equals(NsPimMeshfreeModel.class.getSimpleName())) {
      //        this.dataManager = new PimModelGenerator();
      //      } else {
      //        throw new Exception("Invalid ProblemGenerator");
      //      }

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

        //Reading the <NodalDistributionStrategy>
        if (!(discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.NODAL_DISTRIBUTION_STRATEGY)) == null)) {
          OMElement nodesStrategyElement = discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.NODAL_DISTRIBUTION_STRATEGY));
          //The label of the nodal distribution strategy
          text = nodesStrategyElement.getAttributeValue(new QName(null, "type")).trim();
          //Creating an instance of the nodal distribution strategy
          nodesStrategy = NodalDistributionStrategy.createInstance(text);

          //Reading the <TriangularSubdivisionSize>
          if (!(nodesStrategyElement.getFirstChildWithName(new QName(ns, "TriangularSubdivisionSize")) == null)) {
            text = nodesStrategyElement.getFirstChildWithName(new QName(ns, "TriangularSubdivisionSize")).getText().trim();
            ((RandomDistribution) nodesStrategy).setSubdivisionSize(Double.parseDouble(text));
          }

          //Setting the nodal distribution stategy into the model
          this.dataModel.setNodalDistribution(nodesStrategy);

        } else {
          throw new Exception("Invalid NodalDistributionStrategy Class");
        } //End of <NodalDistributionStrategy>

        //Reading the integration domains strategy
        OMElement intDomStrategyElement = discretizationStrategyElement.getFirstChildWithName(new QName(ns, Persistence.INTEGRATION_DOMAINS_STRATEGY));
        String intDomStrategyType = intDomStrategyElement.getAttributeValue(new QName(null, "type")).trim();
        if (intDomStrategyType.equals(NsPimTriangular2dStrategy.class.getSimpleName())) {
          intDomStrategy = new NsPimTriangular2dStrategy();
          //The integration order
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);
        } else if (intDomStrategyType.equals(EsPimTriangular2dStrategy.class.getSimpleName())) {
          intDomStrategy = new EsPimTriangular2dStrategy();
          //The integration order
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);
        } else if (intDomStrategyType.equals(CsPimTriangular2dStrategy.class.getSimpleName())) {
          intDomStrategy = new CsPimTriangular2dStrategy();
          //The integration order
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);

          //The number of cells for each integration domain
          int cellsNumb = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "cells")).trim());
          ((CsPimTriangular2dStrategy) intDomStrategy).setNumberOfCells(cellsNumb);
        } else if (intDomStrategyType.equals(TriangularCellBased2D.class.getSimpleName())) {
          intDomStrategy = new TriangularCellBased2D();
          //The integration order
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);

          //The number of cells for each integration domain
          int cellsNumb = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "cells")).trim());
          ((TriangularCellBased2D) intDomStrategy).setNumberOfCells(cellsNumb);
        } else if (intDomStrategyType.equals(NsPimQuadrilateral2dStrategy.class.getSimpleName())) {
          intDomStrategy = new NsPimQuadrilateral2dStrategy();
          //The integration order
          int[] intOrder = {0, 0, 0};
          if (!(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")) == null)) {
            intOrder[0] = Integer.parseInt(intDomStrategyElement.getAttributeValue(new QName(null, "intOrd")).trim());
          }
          intDomStrategy.setIntegrationOrder(intOrder);
        } else if (intDomStrategyType.equals(EsPimQuadrilateral2dStrategy.class.getSimpleName())) {
          intDomStrategy = new EsPimQuadrilateral2dStrategy();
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
        BasisFunctions bf;
        RadialFunction rf;

        //List of meshfree shape functions
        ArrayList<MeshfreeShape> meshfreeShapesList = new ArrayList<>();

        //Iteration over the shape functions
        Iterator<OMElement> shapesListIterator = shapesListElement.getChildElements();
        while (shapesListIterator.hasNext()) {

          //Reading each shape function
          OMElement elmShape = shapesListIterator.next();
          shape = MeshfreeShape.createInstance(elmShape.getAttributeValue(new QName(null, "type")).trim());
          shape.setLabel(elmShape.getAttributeValue(new QName(null, "label")).trim());
          //Reading the <BasisFunctions>
          OMElement elmBasisFunctions = elmShape.getFirstChildWithName(new QName(ns, "BasisFunctions"));
          if (!(elmBasisFunctions == null)) {
            //Creating the basis function
            bf = BasisFunctions.createInstance(elmBasisFunctions.getAttributeValue(new QName(null, "type")));

            //Reading the <RadialFunction>
            OMElement elmRadialFunction = elmBasisFunctions.getFirstChildWithName(new QName(ns, "RadialFunction"));
            if (!(elmRadialFunction == null)) {
              rf = RadialFunction.createInstance(elmRadialFunction.getAttributeValue(new QName(null, "type")));

              if (rf instanceof MultiquadricRf) {
                //Reading the <Sharpness>
                if (!(elmRadialFunction.getFirstChildWithName(new QName(ns, "Sharpness")) == null)) {
                  ((MultiquadricRf) rf).setSharpness(Double.parseDouble(elmRadialFunction
                      .getFirstChildWithName(new QName(ns, "Sharpness")).getText().trim()));
                }
                //Reading the <Exponent>
                if (!(elmRadialFunction.getFirstChildWithName(new QName(ns, "Exponent")) == null)) {
                  ((MultiquadricRf) rf).setExp(Double.parseDouble(elmRadialFunction
                      .getFirstChildWithName(new QName(ns, "Exponent")).getText().trim()));
                }
              } //End of MultiquadricRf
              
              if (rf instanceof ExponentialRf) {
                //Reading the <ShapeParameter>
                if (!(elmRadialFunction.getFirstChildWithName(new QName(ns, "ShapeParameter")) == null)) {
                  ((ExponentialRf) rf).setcParameter(Double.parseDouble(elmRadialFunction
                      .getFirstChildWithName(new QName(ns, "ShapeParameter")).getText().trim()));
                }
              } //End of ExponentialRf
              
              if (rf instanceof UnitaryRadius) {
                //Reading the <SupportSize>
                if (!(elmRadialFunction.getFirstChildWithName(new QName(ns, "SupportSize")) == null)) {
                  ((UnitaryRadius) rf).setSupportSize(Double.parseDouble(elmRadialFunction
                      .getFirstChildWithName(new QName(ns, "SupportSize")).getText().trim()));
                }
              }

              //Adding the radial function to the basis functions
              ((RadialBasisFunctions) bf).setRf(rf);

            } //End of <RadialFunction>

            //Adding the basis functions to the shape functions
            shape.setBasisFunction(bf);

          } //End of <BasisFunctions>

          if (shape instanceof RPimPolyReproductionShape) {
            //Read the <PolynomialReproduction>
            OMElement elmPolyRep = elmShape.getFirstChildWithName(new QName(ns, "PolynomialReproduction"));
            if (!(elmPolyRep == null)) {
              //Read the <PolynomialBasisFunction>
              OMElement elmPolynomialBasis = elmPolyRep.getFirstChildWithName(new QName(ns, "PolynomialBasisFunction"));
              if (!(elmPolynomialBasis == null)) {
                BasisFunctions polyBasis = BasisFunctions.createInstance(elmPolynomialBasis.getText().trim());
                ((RPimPolyReproductionShape) shape).setPolynomialBasis(polyBasis);
              }
              //Read the <NumberPolynomialTerms>
              OMElement elmNumberPolyTerms = elmPolyRep.getFirstChildWithName(new QName(ns, "NumberPolynomialTerms"));
              if (!(elmNumberPolyTerms == null)) {
                ((RPimPolyReproductionShape) shape).setNumPolynomialTerms(Integer.parseInt(elmNumberPolyTerms.getText().trim()));
              }
            }
          } //End <PolynomialReproduction>

          //Adding the shape function to the list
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
        
        SupportNodesStrategy supportNodesStrategy = SupportNodesStrategy.createInstance(supportNodesSchemeElement.getAttributeValue(new QName(null, "type")).trim());
        this.dataModel.addDiscreteModelParameters(DataModel.SUPPORT_NODES_SCHEME, supportNodesStrategy);
        
        if (supportNodesStrategy instanceof InfluenceDomainsStrategy) {
          
          HashMap<String, InfluenceDomain> influenceDomainsList = new HashMap<>();
          OMElement elmInfluenceDomainsList = supportNodesSchemeElement.getFirstChildWithName(new QName(ns, "InfluenceDomainsList"));
          Iterator<OMElement> iterator = elmInfluenceDomainsList.getChildElements();
          while (iterator.hasNext()) {
            OMElement elmInfluenceDomain = iterator.next();
            InfluenceDomain influenceDomain = InfluenceDomain.createInstance(elmInfluenceDomain.getAttributeValue(new QName(null, "type")));
            influenceDomain.setLabel(elmInfluenceDomain.getAttributeValue(new QName(null, "label")));
            if (influenceDomain instanceof Radial) {
              double radius = Double.parseDouble(elmInfluenceDomain.getFirstChildWithName(new QName(ns, "Radius")).getText().trim());
              ((Radial) influenceDomain).setRadius(radius);
            }
            influenceDomainsList.put(influenceDomain.getLabel(), influenceDomain);
          }
          
          this.dataModel.addDiscreteModelParameters(DataModel.INFLUENCE_DOMAINS_LIST, influenceDomainsList);
          
        }
        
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

          if (!(faceLabel == null)) {

            //The analysis model
            String amLabel = faceAttributes.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
            AnalysisModel am = AnalysisModel.createInstance(amLabel);
            //The constitutive model
            String cmLabel = faceAttributes.getFirstChildWithName(new QName(ns, "ConstitutiveModel")).getText().trim();
            ConstitutiveModel cm = ConstitutiveModel.createInstance(cmLabel, amLabel);
            //The degeneration
            String dgLabel = faceAttributes.getFirstChildWithName(new QName(ns, "Degeneration")).getText().trim();
            Degeneration dg = this.dataModel.getPhysicalModel().getDegeneration(dgLabel);


            faceAttributesMap.put(DataModel.ANALYSIS_MODEL, am);
            faceAttributesMap.put(DataModel.CONSTITUTIVE_MODEL, cm);
            faceAttributesMap.put(DataModel.DEGENERATION, dg);

            //Adding the attributes of this face to the faces attributes map in the data manager
            this.dataModel.addFaceAttribute(faceLabel, faceAttributesMap);

          } else {

            //The analysis model
            String amLabel = faceAttributes.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
            //The constitutive model
            String cmLabel = faceAttributes.getFirstChildWithName(new QName(ns, "ConstitutiveModel")).getText().trim();
            //The degeneration
            String dgLabel = faceAttributes.getFirstChildWithName(new QName(ns, "Degeneration")).getText().trim();
            
            if (this.dataModel.getPhysicalModel() != null) {
              ListIterator<Face> faces = this.dataModel.getPhysicalModel().getDomainTopology().getFacesList().listIterator();
              while (faces.hasNext()) {
                String label = faces.next().getId();
                AnalysisModel am = AnalysisModel.createInstance(amLabel);
                ConstitutiveModel cm = ConstitutiveModel.createInstance(cmLabel, amLabel);
                Degeneration dg = this.dataModel.getPhysicalModel().getDegeneration(dgLabel);
                faceAttributesMap = new HashMap<>();
                faceAttributesMap.put(DataModel.ANALYSIS_MODEL, am);
                faceAttributesMap.put(DataModel.CONSTITUTIVE_MODEL, cm);
                faceAttributesMap.put(DataModel.DEGENERATION, dg);
                this.dataModel.addFaceAttribute(label, faceAttributesMap);
              }
            }
          }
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
   * @throws Exception exception
   */
  public void fillPhysicalModelFromFile(OMElement omElement, String ns) throws Exception {

    //Read the <PhysicalModel>
    OMElement physicalModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.PHYSICAL_MODEL));

    //The physical model
    this.dataModel.setPhysicalModel(new PhysicalModel());

    //Fill the geometric model
    this.fillGeometricModelFromFile(physicalModelElement, ns);
    this.dataModel.getPhysicalModel().setDomainTopology(this.getGeometricModel());

    //Fill the attributes
    OMElement attributesElement = physicalModelElement.getFirstChildWithName(new QName(ns, Persistence.ATTRIBUTES));

    //Fill the loadings
    this.fillLoadingsFromFile(attributesElement, ns);

    //Fill the restraints
    this.fillRestraintsFromFile(attributesElement, ns);

    //Fill the scalar functions
    this.fillScalarFunctionsFromFile(attributesElement, ns);
    this.dataModel.getPhysicalModel().addScalarFunctions(this.getScalarFunctionsList());

    //Fill the load combinations
    this.fillLoadCombinationsFromFile(attributesElement, ns);
    this.dataModel.getPhysicalModel().addLoadCombinations(this.getLoadCombinationsList());

    //Fill the materials list
    this.fillMaterialsFromFile(attributesElement, ns);
    this.dataModel.getPhysicalModel().addMaterials(this.getMaterials());

    //Fill the degenerations list
    this.fillDegenerationsFromFile(attributesElement, ns);
    this.dataModel.getPhysicalModel().addDegenerations(this.getDegenerations());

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
                  pointValue.setValue(dpv);
                }
                //Add a DomainPointValue to the object Values
                value = new DomainPointValue(pointValue);
                value.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
                values.addPointValue((DomainPointValue) value);
              } //End reading <PointLoad>

              //Reading a <VertexLoad>
              if (loading.getLocalName().trim().equals("VertexLoad")) {
                //TODO
              } //End reading <VertexLoad>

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
                      pointValue.setValue(dpv);
                    }
                    //Add the point value to the list
                    pointValues.add(pointValue);
                  }
                }
                //Setting the DomainLineValue
                value = new DomainLineValue(pointValues);
                value.setId(loading.getAttributeValue(new QName(null, "label")).trim());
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
                    OMElement restValue = aux.getFirstChildWithName(new QName(ns, Persistence.VALUE));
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
                    OMElement restNature = aux.getFirstChildWithName(new QName(ns, Persistence.NATURE));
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
  public void setCsvPath(String absolutePath) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void setCsvBaseFileName(String aux) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void fillCsvFilesFromInputData() {
    // TODO Auto-generated method stub
    
  }

}
