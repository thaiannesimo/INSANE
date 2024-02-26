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
import br.ufmg.dees.insane.analysismodel.meshfree.PhaseFieldStaggeredAnalysisModelMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStressPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainPhaseFieldStaggeredSolverMeshfree;
import br.ufmg.dees.insane.analysismodel.meshfree.PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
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
import br.ufmg.dees.insane.materialmedia.material.VonMisesPhaseField;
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
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.coupledmodel.CoupledMeshfreeFemModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.datamodel.DataModel;
import br.ufmg.dees.insane.model.discretevalues.DiscreteAreaValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteLineValue;
import br.ufmg.dees.insane.model.discretevalues.DiscretePointValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.discretevalues.DiscreteVolumeValue;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.SmoothedPimMeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.BasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.basisfunctions.RadialBasisFunctions;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.InfluenceDomain;
import br.ufmg.dees.insane.model.meshfreemodel.influencedomain.Radial;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.CellBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.EdgeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCellVertex;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.NodeBasedSmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad;
import br.ufmg.dees.insane.model.meshfreemodel.shape.MeshfreeShape;
import br.ufmg.dees.insane.model.meshfreemodel.shape.RPimPolyReproductionShape;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.InfluenceDomainsStrategy;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportNodesStrategy;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.map.IObject;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.radialfunction.ExponentialRf;
import br.ufmg.dees.insane.util.radialfunction.MultiquadricRf;
import br.ufmg.dees.insane.util.radialfunction.RadialFunction;
import br.ufmg.dees.insane.util.radialfunction.UnitaryRadius;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Observable;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;

/**
 * A class for the persistence of a discrete model.
 * @author Lapo Gori
 * @since july 2017, last modification august 2020 (Samir Silva Saliba)
 */
public class DiscreteModelPersistenceAsXml extends Persistence {

  /**
   * The discrete model.
   */
  protected MeshfreeModel discreteModel;

  /**
   * A list of loadings.
   */
  protected ArrayList<DiscreteValues> loadingsList = new ArrayList<>();

  /**
   * A list of restraints.
   */
  protected ArrayList<DiscreteValues> restraintsList = new ArrayList<>();

  /**
   * The child for discrete model.
   */
  protected OMElement elmDiscreteModel;

  /**
   * The child for the discrete model parameters.
   */
  protected OMElement elmDiscreteModelParameters;

  /**
   * Integer used in the update method.
   */
  protected int q = 0;

  /**
   * A counter used in the update method.
   */
  protected int cont = 0;

  protected static int printSteps = 1;

  /**
   * The path pointing to the directory where the csv files will be saved to.
   */
  protected String csvPath;

  protected String csvBaseFileName;

  protected File csvNodesOutputFile;

  protected File csvIntPointsOutputFile;
  
  protected File csvElementsOutputFile;
  
  protected File csvStepsInfoFile;

  final String NEW_LINE_SEPARATOR = "\n";

  final String COMMA_DELIMITER = ",";
  
  private VtkWriter vtkWriter;

  /**
   * Default empty constructor.
   */
  public DiscreteModelPersistenceAsXml() {
  }

  /**
   * Fills the insane meshfree model from the informed file.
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
      this.discreteModel = (MeshfreeModel) Model.createInstance(discreteModelType);

      //Setting the geometric model into the discrete model
      this.discreteModel.setDomainTopologies(this.getGeometricModels());

      //Fill the discrete model parameters
      this.fillDiscreteModelParametersFromFile(elmDiscreteModel, ns);

      //Fill the nodes list
      this.fillNodesListFromFile(elmDiscreteModel, ns);

      this.fillIntegrationCellsVerticesListFromFile(elmDiscreteModel, ns);
      
      //Fill the integration domains list
      this.fillIntegrationDomainsListFromFile(elmDiscreteModel, ns);

      //Fill the restraints list 
      this.fillRestraintsListFromFile(elmDiscreteModel, ns);

      //Fill the loadings list
      this.fillLoadingsListFromFile(elmDiscreteModel, ns);

      //Fill the scalar functions
      this.fillScalarFunctionsFromFile(elmDiscreteModel, ns);
      this.discreteModel.addScalarFunctions(this.getScalarFunctionsList());

      //Fill the loading combinations
      this.fillLoadCombinationsFromFile(elmDiscreteModel, ns);
      this.discreteModel.addLoadCombinations(this.getLoadCombinationsList());

    }

  }

  /**
   * Fill the discrete model parameters.
   * @param omElement the child of the XML input file containing the discrete model parameters
   * @param ns the namespace
   * @throws Exception exception
   */
  public void fillDiscreteModelParametersFromFile(OMElement omElement, String ns) throws Exception {

    //Auxiliary text 
    String text;
    BasisFunctions bf;
    RadialFunction rf;

    //Read the <DiscreteModelParameters>
    OMElement elmDiscreteModelParameters = omElement.getFirstChildWithName(new QName(ns, "DiscreteModelParameters"));
    if (!(elmDiscreteModelParameters == null)) {

      //Read the <ShapeFunction>
      /*
       * Maintained for backward compatibility; the <ShapeFunctionsList> should be preferred
       */
      if (elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ShapeFunctionsList")) == null) {
        OMElement elmShapeFunction = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ShapeFunction"));
        if (!(elmShapeFunction == null)) {

          //The shape type
          text = elmShapeFunction.getAttributeValue(new QName(null, "type")).trim();
          //Creating a shape function 
          MeshfreeShape mfreeShape = MeshfreeShape.createInstance(text);
          mfreeShape.setLabel("default");

          //Reading the <BasisFunctions>
          OMElement elmBasisFunctions = elmShapeFunction.getFirstChildWithName(new QName(ns, "BasisFunctions"));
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
            mfreeShape.setBasisFunction(bf);

          } //End of <BasisFunctions>

          if (mfreeShape instanceof RPimPolyReproductionShape) {
            //Read the <PolynomialReproduction>
            OMElement elmPolyRep = elmShapeFunction.getFirstChildWithName(new QName(ns, "PolynomialReproduction"));
            if (!(elmPolyRep == null)) {
              //Read the <PolynomialBasisFunction>
              OMElement elmPolynomialBasis = elmPolyRep.getFirstChildWithName(new QName(ns, "PolynomialBasisFunction"));
              if (!(elmPolynomialBasis == null)) {
                BasisFunctions polyBasis = BasisFunctions.createInstance(elmPolynomialBasis.getText().trim());
                ((RPimPolyReproductionShape) mfreeShape).setPolynomialBasis(polyBasis);
              }
              //Read the <NumberPolynomialTerms>
              OMElement elmNumberPolyTerms = elmPolyRep.getFirstChildWithName(new QName(ns, "NumberPolynomialTerms"));
              if (!(elmNumberPolyTerms == null)) {
                ((RPimPolyReproductionShape) mfreeShape).setNumPolynomialTerms(Integer.parseInt(elmNumberPolyTerms.getText().trim()));
              }
            }
          } //End <PolynomialReproduction>

          //Adding the shape function to the discrete model
          //        this.discreteModel.setShape(mfreeShape);
          this.discreteModel.addShapeFunction(mfreeShape);

        } //End of <ShapeFunction>
      }
      
      //Read the <ShapeFunctionsList>
      OMElement elmShapeFunctionsList = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "ShapeFunctionsList"));
      if (!(elmShapeFunctionsList == null)) {
        Iterator<OMElement> elmShapeFunctions = elmShapeFunctionsList.getChildElements();
        while (elmShapeFunctions.hasNext()) {
          OMElement elmShapeFunction = elmShapeFunctions.next();
          //The shape label
          String label = elmShapeFunction.getAttributeValue(new QName(null, "label")).trim();
          //The shape type
          text = elmShapeFunction.getAttributeValue(new QName(null, "type")).trim();
          //Creating a shape function 
          MeshfreeShape mfreeShape = MeshfreeShape.createInstance(text);
          mfreeShape.setLabel(label);

          //Reading the <BasisFunctions>
          OMElement elmBasisFunctions = elmShapeFunction.getFirstChildWithName(new QName(ns, "BasisFunctions"));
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
            mfreeShape.setBasisFunction(bf);

          } //End of <BasisFunctions>

          if (mfreeShape instanceof RPimPolyReproductionShape) {
            //Read the <PolynomialReproduction>
            OMElement elmPolyRep = elmShapeFunction.getFirstChildWithName(new QName(ns, "PolynomialReproduction"));
            if (!(elmPolyRep == null)) {
              //Read the <PolynomialBasisFunction>
              OMElement elmPolynomialBasis = elmPolyRep.getFirstChildWithName(new QName(ns, "PolynomialBasisFunction"));
              if (!(elmPolynomialBasis == null)) {
                BasisFunctions polyBasis = BasisFunctions.createInstance(elmPolynomialBasis.getText().trim());
                ((RPimPolyReproductionShape) mfreeShape).setPolynomialBasis(polyBasis);
              }
              //Read the <NumberPolynomialTerms>
              OMElement elmNumberPolyTerms = elmPolyRep.getFirstChildWithName(new QName(ns, "NumberPolynomialTerms"));
              if (!(elmNumberPolyTerms == null)) {
                ((RPimPolyReproductionShape) mfreeShape).setNumPolynomialTerms(Integer.parseInt(elmNumberPolyTerms.getText().trim()));
              }
            }
          } //End <PolynomialReproduction>

          //Adding the shape function to the discrete model
//          this.discreteModel.setShape(mfreeShape);
          this.discreteModel.addShapeFunction(mfreeShape);

        } //End of <ShapeFunction>
      }//End of <ShapeFunctionsList>

      //Read the <SupportNodesSelection>
      /*
       * Maintained for backward compatibility; the <SupportNodesStrategiesList> should be preferred
       */
      if (elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "SupportNodesStrategiesList")) == null) {
        OMElement elmSuppNodes = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "SupportNodesSelection"));
        if (!(elmSuppNodes == null)) {
          text = elmSuppNodes.getAttributeValue(new QName(null, "type")).trim();
          //Instance of the selection strategy
          SupportNodesStrategy supportNodesStrategy = SupportNodesStrategy.createInstance(text);
          supportNodesStrategy.setLabel("default");

          //Adding the selection strategy to the discrete model
          this.discreteModel.addSupportNodesStrategy(supportNodesStrategy);
          //        this.discreteModel.setSupportNodesStrategy(supportNodesStrategy);

          if (supportNodesStrategy instanceof InfluenceDomainsStrategy) {

            //Read <InfluenceDomainsList>
            OMElement elmInfluenceDomainsList = elmSuppNodes.getFirstChildWithName(new QName(ns, "InfluenceDomainsList"));
            Iterator<OMElement> influenceDomainsIterator = elmInfluenceDomainsList.getChildElements();
            while (influenceDomainsIterator.hasNext()) {
              OMElement elmInfluenceDomain = influenceDomainsIterator.next();
              InfluenceDomain influenceDomain = InfluenceDomain.createInstance(elmInfluenceDomain.getAttributeValue(new QName(null, "type")));
              influenceDomain.setLabel(elmInfluenceDomain.getAttributeValue(new QName(null, "label")));
              if (influenceDomain instanceof Radial) {
                double radius = Double.parseDouble(elmInfluenceDomain.getFirstChildWithName(new QName(ns, "Radius")).getText().trim());
                ((Radial) influenceDomain).setRadius(radius);
              }
              this.discreteModel.getInfluenceDomainsList().put(influenceDomain.getLabel(), influenceDomain);
            } //End <InfluenceDomainsList>

            if (elmSuppNodes.getFirstChildWithName(new QName(ns, "ProtectedSegmentsList")) != null) {
              OMElement elmProtectedSegmentsList = elmSuppNodes.getFirstChildWithName(new QName(ns, "ProtectedSegmentsList"));
              Iterator<OMElement> protectedSegmentsIterator = elmProtectedSegmentsList.getChildElements();
              while (protectedSegmentsIterator.hasNext()) {
                OMElement elmProtectedSegment = protectedSegmentsIterator.next();
                text = elmProtectedSegment.getFirstChildWithName(new QName(ns, "FirstPoint")).getText().trim();
                StringTokenizer stk = new StringTokenizer(text);
                IPoint3d point = new IPoint3d();
                point.setX(Double.parseDouble(stk.nextToken().trim()));
                point.setY(Double.parseDouble(stk.nextToken().trim()));
                point.setZ(Double.parseDouble(stk.nextToken().trim()));
                Segment segment = new Segment();
                segment.setFirstPoint(point);

                text = elmProtectedSegment.getFirstChildWithName(new QName(ns, "SecondPoint")).getText().trim();
                stk = new StringTokenizer(text);
                point = new IPoint3d();
                point.setX(Double.parseDouble(stk.nextToken().trim()));
                point.setY(Double.parseDouble(stk.nextToken().trim()));
                point.setZ(Double.parseDouble(stk.nextToken().trim()));
                segment = new Segment();
                segment.setSecondPoint(point);

                ((InfluenceDomainsStrategy) supportNodesStrategy).addProtectedSegment(segment);
              }

            }
          }

        } //End <SupportNodesSelection>
      }
      
      //Read <SupportNodesStrategiesList>
      OMElement elmSuppNodesStrategiesList = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "SupportNodesStrategiesList"));
      if (!(elmSuppNodesStrategiesList == null)) {
        Iterator<OMElement> supportNodesStrategiesIterator = elmSuppNodesStrategiesList.getChildElements();
        while (supportNodesStrategiesIterator.hasNext()) {
          
          OMElement elmSupportNodesStrategy = supportNodesStrategiesIterator.next();
          
          text = elmSupportNodesStrategy.getAttributeValue(new QName(null, "type")).trim();
          //Instance of the selection strategy
          SupportNodesStrategy supportNodesStrategy = SupportNodesStrategy.createInstance(text);
          supportNodesStrategy.setLabel(elmSupportNodesStrategy.getAttributeValue(new QName(null, "label")).trim());

          //Adding the selection strategy to the discrete model
          this.discreteModel.addSupportNodesStrategy(supportNodesStrategy);
//          this.discreteModel.setSupportNodesStrategy(supportNodesStrategy);

          if (supportNodesStrategy instanceof InfluenceDomainsStrategy) {

            //Read <InfluenceDomainsList>
            OMElement elmInfluenceDomainsList = elmSupportNodesStrategy.getFirstChildWithName(new QName(ns, "InfluenceDomainsList"));
            Iterator<OMElement> influenceDomainsIterator = elmInfluenceDomainsList.getChildElements();
            while (influenceDomainsIterator.hasNext()) {
              OMElement elmInfluenceDomain = influenceDomainsIterator.next();
              InfluenceDomain influenceDomain = InfluenceDomain.createInstance(elmInfluenceDomain.getAttributeValue(new QName(null, "type")));
              influenceDomain.setLabel(elmInfluenceDomain.getAttributeValue(new QName(null, "label")));
              if (influenceDomain instanceof Radial) {
                double radius = Double.parseDouble(elmInfluenceDomain.getFirstChildWithName(new QName(ns, "Radius")).getText().trim());
                ((Radial) influenceDomain).setRadius(radius);
              }
              this.discreteModel.getInfluenceDomainsList().put(influenceDomain.getLabel(), influenceDomain);
            } //End <InfluenceDomainsList>

            if (elmSupportNodesStrategy.getFirstChildWithName(new QName(ns, "ProtectedSegmentsList")) != null) {
              OMElement elmProtectedSegmentsList = elmSupportNodesStrategy.getFirstChildWithName(new QName(ns, "ProtectedSegmentsList"));
              Iterator<OMElement> protectedSegmentsIterator = elmProtectedSegmentsList.getChildElements();
              while (protectedSegmentsIterator.hasNext()) {
                OMElement elmProtectedSegment = protectedSegmentsIterator.next();
                text = elmProtectedSegment.getFirstChildWithName(new QName(ns, "FirstPoint")).getText().trim();
                StringTokenizer stk = new StringTokenizer(text);
                IPoint3d point = new IPoint3d();
                point.setX(Double.parseDouble(stk.nextToken().trim()));
                point.setY(Double.parseDouble(stk.nextToken().trim()));
                point.setZ(Double.parseDouble(stk.nextToken().trim()));
                Segment segment = new Segment();
                segment.setFirstPoint(point);

                text = elmProtectedSegment.getFirstChildWithName(new QName(ns, "SecondPoint")).getText().trim();
                stk = new StringTokenizer(text);
                point = new IPoint3d();
                point.setX(Double.parseDouble(stk.nextToken().trim()));
                point.setY(Double.parseDouble(stk.nextToken().trim()));
                point.setZ(Double.parseDouble(stk.nextToken().trim()));
                segment = new Segment();
                segment.setSecondPoint(point);

                ((InfluenceDomainsStrategy) supportNodesStrategy).addProtectedSegment(segment);
              }

            }
          }
          
        }
      } //End of <SupportNodesStrategiesList>
      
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
        this.discreteModel.setProblemDriver(pbd);
      } //End of <ProblemDriver>

      //Read the <GlobalAnalysisModel>
      if (!(elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel")) == null)) {
        text = elmDiscreteModelParameters.getFirstChildWithName(new QName(ns, "GlobalAnalysisModel")).getText().trim();
        AnalysisModel am = AnalysisModel.createInstance(text);

        //Adding the analysis model to the discrete model
        this.discreteModel.setGlobalAnalysisModel(am);

      } //End the <GlobalAnalysisModel>

      //Read the <MaterialList>
      this.fillMaterialsFromFile(elmDiscreteModelParameters, ns);
      //Adding the materials list to the discrete model
      this.discreteModel.addMaterials(this.getMaterials());

      //Read the <DegenerationList>
      this.fillDegenerationsFromFile(elmDiscreteModelParameters, ns);
      //Adding the degeneration list to the discrete model
      this.discreteModel.addDegenerations(this.getDegenerations());

      //Read the <AttributesMap>
      this.fillAttributesFromFile(elmDiscreteModelParameters, ns);

    } //End of <DiscreteModelParameters>

  }
  
  /**
   * Fill the supporte node selection.
   * @param omElement the child of the XML input file defining the attributes on the geometry
   * @param ns the namespace
   */
  public void fillSupportNodeSelection(OMElement omElement, String ns) {
    String text;
    //Read the <SupportNodesSelection>
    OMElement elmSuppNodes = omElement.getFirstChildWithName(new QName(ns, "SupportNodesSelection"));
    if (!(elmSuppNodes == null)) {
      text = elmSuppNodes.getAttributeValue(new QName(null, "type")).trim();
      //Instance of the selection strategy
      SupportNodesStrategy supportNodesStrategy = SupportNodesStrategy.createInstance(text);
      supportNodesStrategy.setLabel("default");

      //Adding the selection strategy to the discrete model
      this.discreteModel.addSupportNodesStrategy(supportNodesStrategy);
//      this.discreteModel.setSupportNodesStrategy(supportNodesStrategy);

      if (supportNodesStrategy instanceof InfluenceDomainsStrategy) {

        //Read <InfluenceDomainsList>
        OMElement elmInfluenceDomainsList = elmSuppNodes.getFirstChildWithName(new QName(ns, "InfluenceDomainsList"));
        Iterator<OMElement> influenceDomainsIterator = elmInfluenceDomainsList.getChildElements();
        while (influenceDomainsIterator.hasNext()) {
          OMElement elmInfluenceDomain = influenceDomainsIterator.next();
          InfluenceDomain influenceDomain = InfluenceDomain.createInstance(elmInfluenceDomain.getAttributeValue(new QName(null, "type")));
          influenceDomain.setLabel(elmInfluenceDomain.getAttributeValue(new QName(null, "label")));
          if (influenceDomain instanceof Radial) {
            double radius = Double.parseDouble(elmInfluenceDomain.getFirstChildWithName(new QName(ns, "Radius")).getText().trim());
            ((Radial) influenceDomain).setRadius(radius);
          }
          this.discreteModel.getInfluenceDomainsList().put(influenceDomain.getLabel(), influenceDomain);
        } //End <InfluenceDomainsList>

        if (elmSuppNodes.getFirstChildWithName(new QName(ns, "ProtectedSegmentsList")) != null) {
          OMElement elmProtectedSegmentsList = elmSuppNodes.getFirstChildWithName(new QName(ns, "ProtectedSegmentsList"));
          Iterator<OMElement> protectedSegmentsIterator = elmProtectedSegmentsList.getChildElements();
          while (protectedSegmentsIterator.hasNext()) {
            OMElement elmProtectedSegment = protectedSegmentsIterator.next();
            text = elmProtectedSegment.getFirstChildWithName(new QName(ns, "FirstPoint")).getText().trim();
            StringTokenizer stk = new StringTokenizer(text);
            IPoint3d point = new IPoint3d();
            point.setX(Double.parseDouble(stk.nextToken().trim()));
            point.setY(Double.parseDouble(stk.nextToken().trim()));
            point.setZ(Double.parseDouble(stk.nextToken().trim()));
            Segment segment = new Segment();
            segment.setFirstPoint(point);

            text = elmProtectedSegment.getFirstChildWithName(new QName(ns, "SecondPoint")).getText().trim();
            stk = new StringTokenizer(text);
            point = new IPoint3d();
            point.setX(Double.parseDouble(stk.nextToken().trim()));
            point.setY(Double.parseDouble(stk.nextToken().trim()));
            point.setZ(Double.parseDouble(stk.nextToken().trim()));
            segment = new Segment();
            segment.setSecondPoint(point);

            ((InfluenceDomainsStrategy) supportNodesStrategy).addProtectedSegment(segment);
          }

        }
      }
    } //End <SupportNodesSelection>    
  }

  /**
   * Fill the geometric model with attributes defined on its components.
   * @param omElement the child of the XML input file defining the attributes on the geometry
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillAttributesFromFile(OMElement omElement, String ns) {

    //Auxialiary variables
    String label;
    String am;
    String cm;
    Face face;


    //Read the <AttributesMap>
    OMElement elmAttributesMap = omElement.getFirstChildWithName(new QName(ns, "AttributesMap"));
    if (!(elmAttributesMap == null)) {

      //Read the <FacesAttributes>
      OMElement elmFacesAttributes = omElement.getFirstChildWithName(new QName(ns, "FaceAttributes"));
      if (!(elmFacesAttributes == null)) {

        //Iterations over the <Face>
        Iterator<OMElement> facesIterator = elmFacesAttributes.getChildElements();
        while (facesIterator.hasNext()) {

          //This <Face>
          OMElement elmFace = facesIterator.next();
          if (!(elmFace == null) && elmFace.getLocalName().trim().equals("Face")) {

            if (!(elmFace == null)) {

              //The label of the face
              label = elmFace.getAttributeValue(new QName(null, "label")).trim();

              if (!(label == null)) {
                face = this.discreteModel.getDomainTopologies().get("1").getFace(label);

                //The analysis model
                am = elmFace.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
                face.setValue(DataModel.ANALYSIS_MODEL, AnalysisModel.createInstance(am));  

                //The constitutive model
                cm = elmFace.getFirstChildWithName(new QName(ns, "ConstitutiveModel")).getText().trim();
                face.setValue(DataModel.CONSTITUTIVE_MODEL, ConstitutiveModel.createInstance(cm, 
                    this.discreteModel.getGlobalAnalysisModel().getClass().getSimpleName()));  
              } else {
                //The analysis model
                am = elmFace.getFirstChildWithName(new QName(ns, "AnalysisModel")).getText().trim();
                //The constitutive model
                cm = elmFace.getFirstChildWithName(new QName(ns, "ConstitutiveModel")).getText().trim();
                ListIterator<Face> faces = this.discreteModel.getDomainTopologies().get("1").getFacesList().listIterator();
                while (faces.hasNext()) {
                  face = faces.next();
                  face.setValue(DataModel.ANALYSIS_MODEL, AnalysisModel.createInstance(am));
                  face.setValue(DataModel.CONSTITUTIVE_MODEL, ConstitutiveModel.createInstance(cm, 
                      this.discreteModel.getGlobalAnalysisModel().getClass().getSimpleName()));
                }
              }
            } //End of <Face>

          }
        } //End iterator over <Face>

      } //End of <FacesAttributes>
    } //End of <AttributesMap>
  }

  /**
   * Fill the nodes list.
   * @param omElement the child of the XML input file containing the nodes list
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillNodesListFromFile(OMElement omElement, String ns) {

    //Auxiliary variables
    MeshfreeNode node;
    String label;
    OMElement xmlElement;
    String text;
    IPoint3d coord;

    try {

      //Read the <NodesList>
      OMElement elmNodesList = omElement.getFirstChildWithName(new QName(ns, "NodeList"));
      if (!(elmNodesList == null)) {

        //Iterator over the elements <Node>
        Iterator<OMElement> nodesIterator = elmNodesList.getChildElements();
        while (nodesIterator.hasNext()) {

          //This <Node>
          OMElement elmNode = nodesIterator.next();
          if (!(elmNode == null) && elmNode.getLocalName().trim().equals("Node")) {

            //Initialization of the node
            node = new MeshfreeNode();

            //The label
            label = elmNode.getAttributeValue(new QName(null, "label")).trim();
            node.setLabel(label);

            //The <Coord>
            xmlElement = elmNode.getFirstChildWithName(new QName(ns, "Coord"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              coord = new IPoint3d();
              StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
              coord.setX(Double.parseDouble(stk.nextToken()));
              coord.setY(Double.parseDouble(stk.nextToken()));
              if (stk.hasMoreTokens()) {
                coord.setZ(Double.parseDouble(stk.nextToken()));
              }
              node.setPoint(coord);
            } //End of <Coord>

            //The <Vertex>
            xmlElement = elmNode.getFirstChildWithName(new QName(ns, "Vertex"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              Vertex vertex = this.discreteModel.getDomainTopologies().get("1").getVertex(text);
              //Set the vertex into the node
              ((MeshfreeNode) node).setVertex(vertex);
              //Set the node into the vertex
              vertex.setValue(MeshfreeModel.NODE, node);
            } else {
              if (this.discreteModel instanceof CoupledSmoothedPimMeshfreeFemModel || this.discreteModel instanceof CoupledMeshfreeFemModel) {
                if (this.discreteModel.getDomainTopologies() != null) {
                  Vertex vertex = this.discreteModel.getDomainTopologies().get("1").getVertex(label);
                  //Set the vertex into the node
                  ((MeshfreeNode) node).setVertex(vertex);
                  //Set the node into the vertex
                  vertex.setValue(MeshfreeModel.NODE, node);
                }
              }
            }

            //The <InfluenceDomain>
            xmlElement = elmNode.getFirstChildWithName(new QName(ns, "InfluenceDomain"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              InfluenceDomain influenceDomain = this.discreteModel.getInfluenceDomainsList().get(text);
              node.getNodeValues().put(MeshfreeNode.INFLUENCE_DOMAIN, influenceDomain);
            }

            //The <NodeValues>
            OMElement nodeValuesElement = elmNode.getFirstChildWithName(new QName(ns, "NodeValues"));
            if (!(nodeValuesElement == null)) {
              // Read "<Angle ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Angle"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                node.setAngle(Double.parseDouble(text));
              } // end of Read "<Angle ...>"

              // Read "<DOFLabels ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "DOFLabels"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringPointValues spv = new StringPointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  String s = stk.nextToken();
                  spv.addPointValue(s);
                }
                node.setNodeValues(Node.DOF_LABELS, spv);
              } // end of Read "<DOFLabels ...>"

              // Read "<Restraints ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Restraints"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                BooleanPointValues bpv = new BooleanPointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  if (stk.nextToken().toLowerCase().equals("true")) {
                    bpv.addPointValue(true);
                  } else {
                    bpv.addPointValue(false);
                  }
                }
                node.setNodeValues(Node.RESTRAINTS, bpv);
              } // end of Read "<Restraints ...>"

              // Read "<MasterDOFs ...>"
              /*
               * String for the assignment of master-slave relation between degrees of freedom. The number of input
               * values is the same of the restraints. A false value means that no master-slave relation exists for
               * the considered DOF. Otherwise, the name of the master node related to this one must be informed. Ex:
               * <MasterDOFs>false 3</MasterDOFs> indicates that the first dof has no master-slave relation, while the
               * second dof is related to the same of the node "3". Works only for linear and omogeneous relations,
               * with no multiple slave relations.
               */
              // TODO eventually generalize the approach
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "MasterDOFs"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                StringPointValues spv = new StringPointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                String tokenValue;
                for (int i = 0; i < cont; i++) {
                  tokenValue = stk.nextToken();
                  spv.addPointValue(tokenValue);
                }
                node.setNodeValues(Node.MASTER_SLAVE_DOF, spv);
              } // end of Read "<MasterDOFs ...>"

              // Read "<Stiffness ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, this.discreteModel.getProblemDriver().getCoefficientCLabel()));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                DoublePointValues dpv = new DoublePointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                node.setNodeValues(Node.COEFFICIENTS_C, dpv);
              } // end of Read "<Stiffness ...>"

              // Read "<Mass ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, this.discreteModel.getProblemDriver().getCoefficientALabel()));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                DoublePointValues dpv = new DoublePointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                node.setNodeValues(Node.COEFFICIENTS_A, dpv);
              } // end of Read "<Mass ...>"

              // Read "<Damping ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, this.discreteModel.getProblemDriver().getCoefficientBLabel()));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                DoublePointValues dpv = new DoublePointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                node.setNodeValues(Node.COEFFICIENTS_B, dpv);
              } // end of Read "<Damping ...>"

              // Read "<PreDisplacements ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + this.discreteModel.getProblemDriver().getStateVariableLabel()));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                DoublePointValues dpv = new DoublePointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
              } // end of Read "<PreDisplacements ...>"

              // Read "<PreVelocities ...>"
              xmlElement = nodeValuesElement.getFirstChildWithName(new QName(ns, "Pre" + this.discreteModel.getProblemDriver().getDerivedStateVariableLabel()));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                DoublePointValues dpv = new DoublePointValues();
                StringTokenizer stk = new StringTokenizer(text, " ");
                int cont = stk.countTokens();
                for (int i = 0; i < cont; i++) {
                  dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                }
                node.setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, dpv);
              } // end of Read "<PreVelocities ...>"
            } //End of <NodeValues>

            //Add this node to the model
            this.discreteModel.add(node);
          }
        } //End of loop over nodes
      }

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  public void fillIntegrationCellsVerticesListFromFile(OMElement omElement, String ns) {
    try {

      OMElement xmlElement;
      String text;
      
        //Read the <IntegrationDomainsList>
        OMElement elmVerticesList = omElement.getFirstChildWithName(
            new QName(ns, "IntegrationCellsVerticesList"));
        if (!(elmVerticesList == null)) {

          //Iterator for the <Vertex>
          @SuppressWarnings("unchecked")
      Iterator<OMElement> verticesIterator = elmVerticesList.getChildElements();
          while (verticesIterator.hasNext()) {
            //This <IntegrationDomain>
              OMElement elmVertex = verticesIterator.next();
              if (!(elmVertex == null) && elmVertex.getLocalName().trim().equals("Vertex")) {

                //The label
                  String label = elmVertex.getAttributeValue(new QName(null, "label")).trim();
                  //The <Coord>
                  xmlElement = elmVertex.getFirstChildWithName(new QName(ns, "Coord"));
                  IPoint3d coord = null;
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    coord = new IPoint3d();
                    StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                    coord.setX(Double.parseDouble(stk.nextToken()));
                    coord.setY(Double.parseDouble(stk.nextToken()));
                    if (stk.hasMoreTokens()) {
                      coord.setZ(Double.parseDouble(stk.nextToken()));
                    }
                  } //End of <Coord>  
                  IntegrationCellVertex vertex = new IntegrationCellVertex(label, coord);   
                  
                  xmlElement = elmVertex.getFirstChildWithName(new QName(ns, "ContainingVertex"));
                  if (!(xmlElement == null)) {
                    String vertexId = xmlElement.getText().trim();
                    Vertex containingVertex = this.discreteModel.getDomainTopologies().get("1").getVertex(vertexId);
                    vertex.setContainingVertex(containingVertex);
                  }
                  xmlElement = elmVertex.getFirstChildWithName(new QName(ns, "ContainingFace"));
                  if (!(xmlElement == null)) {
                    String faceId = xmlElement.getText().trim();
                    Face containingFace = this.discreteModel.getDomainTopologies().get("1").getFace(faceId);
                    vertex.setContainingFace(containingFace);
                  }
                  xmlElement = elmVertex.getFirstChildWithName(new QName(ns, "ContainingEdge"));
                  if (!(xmlElement == null)) {
                    String edgeId = xmlElement.getText().trim();
                    Edge containingEdge = this.discreteModel.getDomainTopologies().get("1").getEdge(edgeId);
                    vertex.setContainingEdge(containingEdge);
                  }
                  
                  this.discreteModel.addIntegrationCellsVertex(vertex);
              }
              
          }//End while over vertices
        }
        
              
      } catch (Exception e) {
        // TODO: handle exception
      }
  }
  
  /**
   * Fills the list of integration domains from the input file.
   * @param omElement the child of the XML containing the integration domains list
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillIntegrationDomainsListFromFile(OMElement omElement, String ns) {

    //Auxiliary variables
    IntegrationDomain intDom;
    IntegrationCell intCell;
    OMElement xmlElement;
    String text;
    String label;
    IPoint3d point;
    double[] outwardNormal;
    ConstitutiveModel cm;
    AnalysisModel am;
    String integrationDomainConstitutiveModel = "";

    try {

      //Read the <IntegrationDomainsList>
      OMElement elmIntDomsList = omElement.getFirstChildWithName(new QName(ns, "IntegrationDomainsList"));
      if (!(elmIntDomsList == null)) {

        //Iterator for the <IntegrationDomain>
        Iterator<OMElement> integrationDomainsIterator = elmIntDomsList.getChildElements();
        while (integrationDomainsIterator.hasNext()) {

          //This <IntegrationDomain>
          OMElement elmIntegrationDomain = integrationDomainsIterator.next();
          if (!(elmIntegrationDomain == null) && elmIntegrationDomain.getLocalName().trim().equals("IntegrationDomain")) {

            //Initialization of the integration domain
            text = elmIntegrationDomain.getAttributeValue(new QName(null, "type"));
            intDom = IntegrationDomain.createInstance(text);
            //The label
            text = elmIntegrationDomain.getAttributeValue(new QName(null, "label"));
            intDom.setLabel(text);

            if (intDom instanceof SmoothingDomain) {

              if (intDom instanceof NodeBasedSmoothingDomain) {
                //The <Node>
                xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "Node"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ((NodeBasedSmoothingDomain) intDom).setNode((MeshfreeNode) this.discreteModel.getNode(text));
                }

              } else if (intDom instanceof EdgeBasedSmoothingDomain) {
                //The <Edge>
                xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "Edge"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ((EdgeBasedSmoothingDomain) intDom).setEdge(this.discreteModel.getDomainTopologies().get("1").getEdge(text));
                }
              } else if (intDom instanceof CellBasedSmoothingDomain) {
                //The <Face>
                xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "Face"));
                if (!(xmlElement == null)) {
                  text = xmlElement.getText().trim();
                  ((CellBasedSmoothingDomain) intDom).setFace(this.discreteModel.getDomainTopologies().get("1").getFace(text));
                }
              }

              //The <Degeneration>
              xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "Degeneration"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                ((SmoothingDomain) intDom).setDg(this.discreteModel.getDegeneration(text));
              }

              //The <AnalysisModel>
              xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "AnalysisModel"));
              if (!(xmlElement == null)) {
                text = xmlElement.getText().trim();
                if (this.discreteModel.getAnalysisModel(text) == null) {
                  this.discreteModel.add(AnalysisModel.createInstance(text));
                }
                ((SmoothingDomain) intDom).setAnalysisModel(
                    this.discreteModel.getAnalysisModel(text));
              }

              //The <ConstitutiveModel>
              xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
              if (!(xmlElement == null)) {
                integrationDomainConstitutiveModel = xmlElement.getText().trim();
                cm = ConstitutiveModel.createInstance(integrationDomainConstitutiveModel, 
                    ((SmoothingDomain) intDom).getAnalysisModel().getClass().getSimpleName());
                ((SmoothingDomain) intDom).setConstitutiveModel(cm);
              }

            }

            //The <IntegrationOrder>
            xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "IntegrationOrder"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              StringTokenizer stk = new StringTokenizer(text, " ");
              int tokens = stk.countTokens();
              int[] intOrder = {0, 0, 0};
              for (int i = 0; i < tokens; i++) {
                intOrder[i] = Integer.parseInt(stk.nextToken());
              }
              intDom.setIntegrationOrder(intOrder);
            } //End of <IntegrationOrder>
            
            //The <SupportNodesStrategy>
            xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "SupportNodesStrategy"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              intDom.setSupportNodesStrategy(this.discreteModel.getSupportNodesStrategy(text));
//              intDom.setSupportNodesStrategy(text);
            } else {
              intDom.setSupportNodesStrategy(this.discreteModel.getSupportNodesStrategy("default"));
            } //End of <IntegrationOrder>
            
            //The <ShapeFunction>
            xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "ShapeFunction"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              intDom.setShapeFunction(this.discreteModel.getShapeFunction(text));
            } else {
              intDom.setShapeFunction(this.discreteModel.getShapeFunction("default"));
            }//End of <ShapeFunction>

            //The <Values>
            xmlElement = elmIntegrationDomain.getFirstChildWithName(new QName(ns, "Values"));
            if (!(xmlElement == null)) {

              //The <SmoothingArea>
              if (!(xmlElement.getFirstChildWithName(new QName(ns, "SmoothingArea")) == null)) {
                text = xmlElement.getFirstChildWithName(new QName(ns, "SmoothingArea")).getText().trim();
                intDom.setValue(SmoothingDomain.SMOOTHING_AREA, Double.parseDouble(text));
              } //End of <SmoothingArea>

            } //End of <Values>

            //The <IntegrationCellsList>
            OMElement elmIntCellsList = elmIntegrationDomain
                .getFirstChildWithName(new QName(ns, "IntegrationCellsList"));
            if (!(elmIntCellsList == null)) {

              //Iterator over the elements <IntegrationCell>
              Iterator<OMElement> integrationCellsIterator = elmIntCellsList.getChildElements();
              while (integrationCellsIterator.hasNext()) {

                //This <IntegrationCell>
                OMElement elmIntCell = integrationCellsIterator.next();
                if (!(elmIntCell == null) && elmIntCell.getLocalName().trim().equals("IntegrationCell")) {

                  //The label
                  label = elmIntCell.getAttributeValue(new QName(null, "label"));
                  //The <Cell>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "Cell"));
                  //Initialization of the cell
                  intCell = IntegrationCell.createInstance(xmlElement.getText().trim());
                  intCell.setLabel(label);
                  intCell.setIntegrationDomain(intDom);

                  //The <AnalysisModel>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "AnalysisModel"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    am = AnalysisModel.createInstance(text);
                    intCell.setAnalysisModel(am);
                    this.discreteModel.add(am);
                  } else if (intDom instanceof SmoothingDomain) {
                  intCell.setAnalysisModel(((SmoothingDomain) intDom).getAnalysisModel());  
                  }//End of <AnalysisModel>

                  //The <ConstitutiveModel>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "ConstitutiveModel"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    cm = ConstitutiveModel.createInstance(text, 
                        intCell.getAnalysisModel().getClass().getSimpleName());
                    intCell.setConstitutiveModel(cm);
                    this.discreteModel.add(cm);
                  } else if (intDom instanceof SmoothingDomain) {
                    cm = ConstitutiveModel.createInstance(integrationDomainConstitutiveModel, 
                              intCell.getAnalysisModel().getClass().getSimpleName());
                    intCell.setConstitutiveModel(cm);
                  }//End of <ConstitutiveModel>

                  //The <Degeneration>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "Degeneration"));
                  if (intDom instanceof SmoothingDomain) {
                    intCell.addDegeneration(this.discreteModel
                        .getDegeneration(((SmoothingDomain) intDom).getDg().getOriginalLabel()));
                  } else {
                    if (!(xmlElement == null)) {
                      text = xmlElement.getText().trim();
                      intCell.addDegeneration(this.discreteModel.getDegeneration(text));
                    } 
                  } //End of the <Degeneration>

                  //The <Face>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "Face"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    Face face = this.discreteModel.getDomainTopologies().get("1").getFace(text);
                    intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.FACE, face);
                  } //End of the <Face>
                  //The <Edge>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "Edge"));
                  if (!(xmlElement == null)) {
                    text = xmlElement.getText().trim();
                    Edge edge = this.discreteModel.getDomainTopologies().get("1").getEdge(text);
                    intCell.getDegenerations().get(0).getMeshFreeValues().put(Degeneration.EDGE, edge);
                  } //End of the <Face>

                  //The <Incidence>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "Incidence"));
                  if (!(xmlElement == null)) {
                    
                    if (!(xmlElement.getFirstChildWithName(new QName(ns, "Point")) == null)) {
                      /*
                       * Previous xml format, where the incidence of the integration cells 
                       * was entered directly as coordinates. Maintained for backwards 
                       * compatibility with existent input files.
                       */
                      int vertexLabelCounter = 0;
                      Iterator<OMElement> incidenceIterator = xmlElement.getChildElements();
                          while (incidenceIterator.hasNext()) {
                            OMElement elmPoint = incidenceIterator.next();
                            if (!(elmPoint == null) && elmPoint.getLocalName().trim().equals("Point")) {
                              point = new IPoint3d();
                              text = elmPoint.getText().trim();
                              StringTokenizer stk = new StringTokenizer(text, " ");
                              point.setX(Double.parseDouble(stk.nextToken()));
                              point.setY(Double.parseDouble(stk.nextToken()));
                              if (stk.hasMoreTokens()) {
                                point.setZ(Double.parseDouble(stk.nextToken()));
                              }
                              vertexLabelCounter++;
                              IntegrationCellVertex vertex = new IntegrationCellVertex(
                                  String.valueOf(vertexLabelCounter), point);
                              intCell.addVertex(vertex);
                            }
                          }  
                    } else {
                      text = xmlElement.getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      while (stk.hasMoreTokens()) {
                        IntegrationCellVertex vertex = this.discreteModel.
                            getIntegrationCellsVertex(stk.nextToken());
                        intCell.addVertex(vertex);
                      }
                    }
                    
                    
                  } //End of the <Incidence>

                  //The <CellValues>
                  xmlElement = elmIntCell.getFirstChildWithName(new QName(ns, "CellValues"));
                  if (!(xmlElement == null)) {

                    //The <OutwardNormal>
                    if (!(xmlElement.getFirstChildWithName(new QName(ns, "OutwardNormal")) == null)) {
                      text = xmlElement.getFirstChildWithName(new QName(ns, "OutwardNormal")).getText().trim();
                      StringTokenizer stk = new StringTokenizer(text, " ");
                      outwardNormal = new double[stk.countTokens()];
                      for (int i = 0; i < outwardNormal.length; i++) {
                        outwardNormal[i] = Double.parseDouble(stk.nextToken());
                      }
                      intCell.addValue(IntegrationCell.OUTWARD_NORMAL, outwardNormal);
                    } //End of <OutwardNormal>

                  } //End of <CellValues>

                  //Intialization of the shape of this integration cell
                  intCell.initShape();
                  //Adding this integration cell to the integration domain
                  intDom.addIntegrationCell(intCell);

                } //End of <IntegrationCell>
              } //End of cells iterator
            }
            
            //Setting the domain topology
            intDom.setHalfedge(this.discreteModel.getDomainTopologies().get("1"));

            //Adding this integration domain to the model
            this.discreteModel.addIntegrationDomain(intDom);
          }
        } //End of integration domains iterator
      }
    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * Fill the list of loadings.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillLoadingsListFromFile(OMElement omElement, String ns) {

    //Auxiliary variables
    OMElement xmlElement;
    DiscreteValues discreteValues;
    String text;
    String label;
    DoublePointValues dpv;
    PointValue pv;
    Node node;
    IPoint3d point;

    try {

      //Read the <LoadingList>
      OMElement elmLoadingList = omElement.getFirstChildWithName(new QName(ns, "LoadingList"));
      if (!(elmLoadingList == null)) {

        //The iterator over the <Loading> elements
        Iterator<OMElement> loadingsIterator = elmLoadingList.getChildElements();
        while (loadingsIterator.hasNext()) {

          //This <Loading>
          OMElement elmLoading = loadingsIterator.next();
          if (!(elmLoading == null) && elmLoading.getLocalName().trim().equals("Loading")) {

            //Initialization of an object DiscreteValues
            discreteValues = new DiscreteValues();
            discreteValues.setLabel(elmLoading.getAttributeValue(new QName(null, "label")));

            //Iterator over the loads of this loads set
            Iterator<OMElement> loadsIterator = elmLoading.getChildElements();
            while (loadsIterator.hasNext()) {

              //This load
              xmlElement = loadsIterator.next();
              if (!(xmlElement == null)) {

                //The <NodeLoad>
                if (xmlElement.getLocalName().trim().equals("NodeLoad")) {
                  //The node
                  label = xmlElement.getAttributeValue(new QName(null, "node"));
                  node = this.discreteModel.getNode(label);
                  pv = new PointValue();
                  //The <Value>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "Value")) == null)) {
                    pv.setCoord(node.getPoint());
                    dpv = new DoublePointValues();
                    text = xmlElement.getFirstChildWithName(new QName(ns, "Value")).getText().trim();
                    StringTokenizer stk = new StringTokenizer(text, " ");
                    while (stk.hasMoreTokens()) {
                      dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                    }
                    pv.setValue(dpv);
                  }

                  //Adding the value to the map of nodal values
                  discreteValues.addNodalValue(node, pv);

                } //End of the <NodeLoad>

                //The <PointLoad>
                if (xmlElement.getLocalName().trim().equals("PointLoad")) {

                  DiscretePointValue discretePointValue = new DiscretePointValue();
                  discretePointValue.setNature(DiscreteDomainValue.POINT_DUAL_VARIABLE);
                  pv = new PointValue();
                  
                  //The <ShapeFunction>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "ShapeFunction")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "ShapeFunction")).getText().trim();
                    discretePointValue.setShapeFunction(this.discreteModel.getShapeFunction(text));
                  } else {
                    discretePointValue.setShapeFunction(this.discreteModel.getShapeFunction("default"));
                  }

                  //The <Point>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "Point")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "Point")).getText().trim();
                    StringTokenizer stk = new StringTokenizer(text, " ");
                    point = new IPoint3d();
                    point.setX(Double.parseDouble(stk.nextToken()));
                    point.setY(Double.parseDouble(stk.nextToken()));
                    if (stk.hasMoreTokens()) {
                      point.setZ(Double.parseDouble(stk.nextToken()));
                    }
                    pv.setCoord(point);
                  } //End of <Point>

                  //The <Value>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "Value")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "Value")).getText().trim();
                    StringTokenizer stk = new StringTokenizer(text, " ");
                    dpv = new DoublePointValues();
                    while (stk.hasMoreTokens()) {
                      dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                    }
                    pv.setValue(dpv);
                  } //End of <Value>

                  //Adding the point value
                  discretePointValue.setPointvalue(pv);

                  //The <BaseAnalysisModel>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "BaseAnalysisModel")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "BaseAnalysisModel")).getText().trim();
                    discretePointValue.setBaseAnalysisModel(AnalysisModel.createInstance(text));
                  } //End of <BaseAnalysisModel>

                  //The <Degeneration>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "Degeneration")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "Degeneration")).getText().trim();
                    discretePointValue.getIntCell().addDegeneration(this.discreteModel.getDegeneration(text));
                  } //End of <Degeneration>

                  //Add this point value to the list of point values of this set
                  discreteValues.addPointValue(discretePointValue);

                } //End of <PointLoad>

                //The <LineLoad>
                if (xmlElement.getLocalName().trim().equals("LineLoad")) {

                  //Initialization of the DiscreteLineValue
                  DiscreteLineValue discreteLineValue = new DiscreteLineValue();
                  discreteLineValue.setNature(DiscreteDomainValue.FIELD_DUAL_VARIABLE);
                  

                  //The integration order
                  text = xmlElement.getAttributeValue(new QName(null, "intOrd")).trim();
                  StringTokenizer stk = new StringTokenizer(text, " ");
                  int tokens = stk.countTokens();
                  int[] intOrder = {0, 0, 0};
                  for (int i = 0; i < tokens; i++) {
                    intOrder[i] = Integer.parseInt(stk.nextToken());
                  }
                  discreteLineValue.setIntegrationOrder(intOrder);
                  
                  //The <ShapeFunction>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "ShapeFunction")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "ShapeFunction")).getText().trim();
                    discreteLineValue.setShapeFunction(this.discreteModel.getShapeFunction(text));
                  } else {
                    discreteLineValue.setShapeFunction(this.discreteModel.getShapeFunction("default"));
                  }

                  //The iterator over the <PointLoad> elements
                  Iterator<OMElement> pointValueIterator = xmlElement.getChildElements();
                  while (pointValueIterator.hasNext()) {

                    //This <PointLoad>
                    OMElement elmPointValue = pointValueIterator.next();
                    if (!(elmPointValue == null) && elmPointValue.getLocalName().trim().equals("PointLoad")) {
                      pv = new PointValue();

                      //The <Point>
                      if (!(elmPointValue.getFirstChildWithName(new QName(ns, "Point")) == null)) {
                        text = elmPointValue.getFirstChildWithName(new QName(ns, "Point")).getText().trim();
                        stk = new StringTokenizer(text, " ");
                        point = new IPoint3d();
                        point.setX(Double.parseDouble(stk.nextToken()));
                        point.setY(Double.parseDouble(stk.nextToken()));
                        if (stk.hasMoreTokens()) {
                          point.setZ(Double.parseDouble(stk.nextToken()));
                        }
                        pv.setCoord(point);
                      } //End of <Point>

                      //The <Value>
                      if (!(elmPointValue.getFirstChildWithName(new QName(ns, "Value")) == null)) {
                        text = elmPointValue.getFirstChildWithName(new QName(ns, "Value")).getText().trim();
                        stk = new StringTokenizer(text, " ");
                        dpv = new DoublePointValues();
                        while (stk.hasMoreTokens()) {
                          dpv.addPointValue(Double.parseDouble(stk.nextToken()));
                        }
                        pv.setValue(dpv);
                      } //End of <Value>

                      //Adding the point value to the line value
                      discreteLineValue.addValue(pv);

                    } //End of <PointValue>

                  } //End of iterator over the <PointValue>

                  //The <BaseAnalysisModel>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "BaseAnalysisModel")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "BaseAnalysisModel")).getText().trim();
                    discreteLineValue.setBaseAnalysisModel(AnalysisModel.createInstance(text));
                  } //End of <BaseAnalysisModel>

                  //The <Degeneration>
                  if (!(xmlElement.getFirstChildWithName(new QName(ns, "Degeneration")) == null)) {
                    text = xmlElement.getFirstChildWithName(new QName(ns, "Degeneration")).getText().trim();
                    discreteLineValue.getIntCell().addDegeneration(this.discreteModel.getDegeneration(text));
                  } //End of <Degeneration>

                  //Add this line load to the list of line loads of this set
                  discreteValues.addLineValue(discreteLineValue);

                } //End of <LineLoad>

              }
            } //End loop over the loads of this set

            //Add this set of loadings to the list in the discrete model
            this.discreteModel.addMeshfreeLoading(discreteValues);

          } //End of <Loading>

        } //End loop over the loadings sets
      }

    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * Fill the list of restraints.
   * @param omElement a child of the XML input file
   * @param ns the namespace
   */
  public void fillRestraintsListFromFile(OMElement omElement, String ns) {

    //Auxiliary variables

    try {

      OMElement elmRestraintsList = omElement.getFirstChildWithName(new QName(ns, "RestraintList"));
      if (!(elmRestraintsList == null)) {
        //TODO
      }

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * Generates an XLM file containing the data of the discrete model. 
   */
  public void fillFileFromInputData() {

    System.out.println("----------------------------------------------------");
    System.out.println("Fill the XML file of the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    //Fill the <Solution>
    this.fillFileFromSolution();

    //Fill the <GeometricModel>
    this.setGeometricModels(this.discreteModel.getDomainTopologies());
    this.fillFileFromGeometricModel();

    //Fill the <DiscreteModel>
    this.fillFileFromDiscreteModelInputData();

    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");

  }

  /**
   * Fill the XML file using the data from the discrete model.
   */
  public void fillFileFromDiscreteModelInputData() {

    // Setting the data format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);

    //Axiom factory
    OMFactory fac = Persistence.getFac();

    //Initialization of the child for the discrete model
    this.elmDiscreteModel = fac.createOMElement("DiscreteModel", Persistence.getOmNs());
    elmDiscreteModel.addAttribute("class", this.discreteModel.getClass().getSimpleName(), null);
    Persistence.getRoot().addChild(elmDiscreteModel);

    //Fill the <LocalizationAnalysis>
    if (this.discreteModel instanceof CoupledSmoothedPimMeshfreeFemModel) {
      this.fillFileFromLocalizationAnalysis();
    }
    
    //Fill the <DiscreteModelParameters>
    this.fillFileFromDiscreteModelParameters();

    //Fill the <ProblemDriver>
    this.fillFileFromProblemDriver();

    //Fill the <GlobalAnalysisModel>
    this.fillFileFromGlobalAnalysisModel();

    //Fill the <MaterialList>
    this.fillFileFromMaterial();

    //Fill the <DegenerationList>
    this.fillFileFromDegenerations();

    //Fill the <FacesAttributes>
    this.fillFileFromAttributesOnGeometry();

    //Fill the <NodesList>
    this.fillFileFromNodesInputData();
    
  //Fill the <IntegrationCellsVerticesList>
    this.fillFileFromIntegrationCellsVerticesInputData();

    //Fill the <IntegrationDomainsList>
    this.fillFileFromIntegrationDomainsInputData();
    
    if (this.discreteModel instanceof CoupledSmoothedPimMeshfreeFemModel || this.discreteModel instanceof CoupledMeshfreeFemModel) {
      this.fillFileFromElementsInputData();
    }

    //Fill the <RestraintList>
    this.fillFileFromRestraints();

    //Fill the <LoadingList>
    this.fillFileFromLoadings();

    //Fill the <ScalarFunctions>
    this.fillFileFromScalarFunctions();

    //Fill the <LoadCombinations>
    this.fillFileFromLoadCombinations();

    //Setting the output
    Persistence.setDocOutput(Persistence.getRoot());

  }

  /**
   * Fill the XML file using the data of the discrete model parameters.
   */
  public void fillFileFromDiscreteModelParameters() {

    //Setting the data format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    this.elmDiscreteModelParameters = Persistence.getFac().createOMElement("DiscreteModelParameters", Persistence.getOmNs());

    //Fill the <ShapeFunctionsList>
    OMElement elmShapeFunctionsList = Persistence.getFac().createOMElement("ShapeFunctionsList", Persistence.getOmNs());
    
    for (MeshfreeShape shape : this.getDiscreteModel().getShapeFunctions()) {
    OMElement elmShape = Persistence.getFac().createOMElement("ShapeFunction", Persistence.getOmNs());
    elmShape.addAttribute("type", shape.getClass().getSimpleName(), null);
    elmShape.addAttribute("label", shape.getLabel(), null);

    //Fill the <BasisFunctions>
    OMElement elmBasisFunc = Persistence.getFac().createOMElement("BasisFunctions", Persistence.getOmNs());
    elmBasisFunc.addAttribute("type", shape.getBasisFunction().getClass().getSimpleName(), null);
    elmShape.addChild(elmBasisFunc);

    //Fill the <RadialFunction>
    if (shape.getBasisFunction() instanceof RadialBasisFunctions) {
      OMElement elmRadialFunction = Persistence.getFac().createOMElement("RadialFunction", Persistence.getOmNs());
      RadialFunction rf = ((RadialBasisFunctions) shape.getBasisFunction()).getRf();
      elmRadialFunction.addAttribute("type", rf.getClass().getSimpleName(), null);

      //Fill the parameters of the MultiquadricRf
      if (rf instanceof MultiquadricRf) {

        //Fill the <Sharpness>
        OMElement elmSharpness = Persistence.getFac().createOMElement("Sharpness", Persistence.getOmNs());
        elmSharpness.addChild(Persistence.getFac().createOMText(String.valueOf(fmt.format(((MultiquadricRf) rf).getSharpness()))));
        elmRadialFunction.addChild(elmSharpness);

        //Fill the <Exponential>
        OMElement elmExponential = Persistence.getFac().createOMElement("Exponent", Persistence.getOmNs());
        elmExponential.addChild(Persistence.getFac().createOMText(String.valueOf(fmt.format(((MultiquadricRf) rf).getExp()))));
        elmRadialFunction.addChild(elmExponential);
      }

      //Fill the parameters of the ExponentialRf
      if (rf instanceof ExponentialRf) {
        //Fill the <ShapeParameter>
        OMElement elmShapeParameter = Persistence.getFac().createOMElement("ShapeParameter", Persistence.getOmNs());
        elmShapeParameter.addChild(Persistence.getFac().createOMText(String.valueOf(fmt.format(((ExponentialRf) rf).getcParameter()))));
        elmRadialFunction.addChild(elmShapeParameter);
      }

      //Adding the radial function to the basis functions
      elmBasisFunc.addChild(elmRadialFunction);
    }

    elmShape.addChild(elmBasisFunc);

    //Fill the <PolynomialReproduction>
    if (shape instanceof RPimPolyReproductionShape) {
      OMElement elmPolynomialRep = Persistence.getFac().createOMElement("PolynomialReproduction", Persistence.getOmNs());
      //Fill the <PolynomialBasisFunction>
      OMElement elmPolynomialBasis = Persistence.getFac().createOMElement("PolynomialBasisFunction", Persistence.getOmNs());
      elmPolynomialBasis.addChild(Persistence.getFac().createOMText(((RPimPolyReproductionShape) shape).getPolynomialBasis().getClass().getSimpleName()));
      elmPolynomialRep.addChild(elmPolynomialBasis);
      //Fill the <NumberPolynomialTerms> 
      OMElement elmNumberPolyTerms = Persistence.getFac().createOMElement("NumberPolynomialTerms", Persistence.getOmNs());
      elmNumberPolyTerms.addChild(Persistence.getFac().createOMText(String.valueOf(((RPimPolyReproductionShape) shape).getNumPolynomialTerms())));
      elmPolynomialRep.addChild(elmNumberPolyTerms);

      elmShape.addChild(elmPolynomialRep);
    }

    elmShapeFunctionsList.addChild(elmShape);
    }
    this.elmDiscreteModelParameters.addChild(elmShapeFunctionsList);

    //Fill the <SupportNodesStrategiesList>
    OMElement elmSuppNodesStrategies = Persistence.getFac().createOMElement("SupportNodesStrategiesList", Persistence.getOmNs());
//    for (Map.Entry<String, SupportNodesStrategy> entry : this.discreteModel.getSupportNodesStrategiesList().entrySet()) {
    for (IObject<String, SupportNodesStrategy> entry : this.discreteModel.getSupportNodesStrategiesList().entrySet()) {
      OMElement elmSuppNodes = Persistence.getFac().createOMElement("SupportNodesSelection", Persistence.getOmNs());
      //TODO FINIRE
      elmSuppNodes.addAttribute("type", entry.getValue().getClass().getSimpleName(), null);
      elmSuppNodes.addAttribute("label", entry.getKey(), null);
      elmSuppNodesStrategies.addChild(elmSuppNodes);

      if (this.discreteModel.getSupportNodesStrategy() instanceof InfluenceDomainsStrategy) {
        OMElement elmInfluenceDomainsList = Persistence.getFac().createOMElement("InfluenceDomainsList", Persistence.getOmNs());
        Iterator<String> influenceDomainsKeys = this.discreteModel.getInfluenceDomainsList().keySet().iterator();
        while (influenceDomainsKeys.hasNext()) {
          String label = influenceDomainsKeys.next();
          InfluenceDomain influenceDomain = this.getDiscreteModel().getInfluenceDomainsList().get(label);

          OMElement elmInfluenceDomain = Persistence.getFac().createOMElement("InfluenceDomain", Persistence.getOmNs());
          elmInfluenceDomain.addAttribute("type", influenceDomain.getClass().getSimpleName(), null);
          elmInfluenceDomain.addAttribute("label", label, null);

          if (influenceDomain instanceof Radial) {
            OMElement elmRadius = Persistence.getFac().createOMElement("Radius", Persistence.getOmNs());
            elmRadius.addChild(Persistence.getFac().createOMText(String.valueOf(fmt.format(((Radial) influenceDomain).getRadius()))));
            elmInfluenceDomain.addChild(elmRadius);
          }
          elmInfluenceDomainsList.addChild(elmInfluenceDomain);
        }
        elmSuppNodes.addChild(elmInfluenceDomainsList);
      }
    }
    this.elmDiscreteModelParameters.addChild(elmSuppNodesStrategies);

    this.elmDiscreteModel.addChild(this.elmDiscreteModelParameters);

  }

  /**
   * Fill the XML file using the data from the problem driver.
   */
  public void fillFileFromProblemDriver() {
    try {
      //The axiom factory
      OMFactory fac = Persistence.getFac();

      // Creating element <ProblemDriver>
      OMElement elmProblemDriver = fac.createOMElement("ProblemDriver", Persistence.getOmNs());
      elmProblemDriver.addChild(fac.createOMText(String.valueOf(this.discreteModel.getProblemDriver().getClass().getSimpleName())));
      this.elmDiscreteModelParameters.addChild(elmProblemDriver);
    } catch (Exception e) {
      System.out.println("Error fill file from problem driver");
    }
  }


  /**
   * Fill the XML file using the data from the global analysis model.
   */
  public void fillFileFromGlobalAnalysisModel() {
    try {
      //The axiom factory
      OMFactory fac = Persistence.getFac();

      // Creating element <GlobalAnalysisModel>
      OMElement elmGlobalAnalysisModel = fac.createOMElement("GlobalAnalysisModel", Persistence.getOmNs());
      elmGlobalAnalysisModel.addChild(fac.createOMText(String.valueOf(this.discreteModel.getGlobalAnalysisModel().getClass().getSimpleName())));
      this.elmDiscreteModelParameters.addChild(elmGlobalAnalysisModel);
    } catch (Exception e) {
      System.out.println("Error fill file from global analysis model");
    }
  }

  /**
   * Fill the XML file using the data from the materials list.
   */
  public void fillFileFromMaterial() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);


      //The axiom factory
      OMFactory fac = Persistence.getFac();

      // All the objects which will be serializes are referenced here
      Material material;

      // OMElement elmModel = fac.createOMElement("Model", null);

      // ***MATERIALS TREE***

      // Creating element "MaterialList"
      OMElement elmMaterialList = fac.createOMElement("MaterialList", Persistence.getOmNs());
      this.elmDiscreteModelParameters.addChild(elmMaterialList);

      // Creating elements "Material"
      ListIterator<Material> materials = this.discreteModel.getMaterialsList().listIterator();
      while (materials.hasNext()) {
        material = materials.next();
        // Creating element "Material"
        OMElement elmMaterial = fac.createOMElement("Material", Persistence.getOmNs());
        elmMaterial.addAttribute("class", "" + material.getClass().getSimpleName(), null);
        elmMaterial.addAttribute("label", "" + material.getLabel(), null);
        elmMaterialList.addChild(elmMaterial);

        if (material.getMaterialValues().containsKey(Material.ELASTICITY)) {
          // Creating element "Elasticity"
          OMElement elmElasticity = fac.createOMElement("Elasticity", Persistence.getOmNs());
          elmElasticity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY))));
          elmMaterial.addChild(elmElasticity);
        }

        if (material.getMaterialValues().containsKey(Material.ELASTICITY22)) {
          // Creating element "Elasticity22"
          OMElement elmElasticity22 = fac.createOMElement("Elasticity22", Persistence.getOmNs());
          elmElasticity22.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY22))));
          elmMaterial.addChild(elmElasticity22);
        }

        if (material.getMaterialValues().containsKey(Material.ELASTICITY33)) {
          // Creating element "Elasticity33"
          OMElement elmElasticity33 = fac.createOMElement("Elasticity33", Persistence.getOmNs());
          elmElasticity33.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.ELASTICITY33))));
          elmMaterial.addChild(elmElasticity33);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON)) {
          // Creating element "Poisson"
          OMElement elmPoisson = fac.createOMElement("Poisson", Persistence.getOmNs());
          elmPoisson.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON))));
          elmMaterial.addChild(elmPoisson);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON12)) {
          // Creating element "Poisson12"
          OMElement elmPoisson12 = fac.createOMElement("Poisson12", Persistence.getOmNs());
          elmPoisson12.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON12))));
          elmMaterial.addChild(elmPoisson12);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON13)) {
          // Creating element "Poisson13"
          OMElement elmPoisson13 = fac.createOMElement("Poisson13", Persistence.getOmNs());
          elmPoisson13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON13))));
          elmMaterial.addChild(elmPoisson13);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON21)) {
          // Creating element "Poisson21"
          OMElement elmPoisson21 = fac.createOMElement("Poisson21", Persistence.getOmNs());
          elmPoisson21.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON21))));
          elmMaterial.addChild(elmPoisson21);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON23)) {
          // Creating element "Poisson23"
          OMElement elmPoisson23 = fac.createOMElement("Poisson23", Persistence.getOmNs());
          elmPoisson23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON23))));
          elmMaterial.addChild(elmPoisson23);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON31)) {
          // Creating element "Poisson31"
          OMElement elmPoisson31 = fac.createOMElement("Poisson31", Persistence.getOmNs());
          elmPoisson31.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON31))));
          elmMaterial.addChild(elmPoisson31);
        }

        if (material.getMaterialValues().containsKey(Material.POISSON32)) {
          // Creating element "Poisson32"
          OMElement elmPoisson32 = fac.createOMElement("Poisson32", Persistence.getOmNs());
          elmPoisson32.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.POISSON32))));
          elmMaterial.addChild(elmPoisson32);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
          // Creating element "ShearModulus"
          OMElement elmShearModulus = fac.createOMElement("ShearModulus", Persistence.getOmNs());
          elmShearModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS))));
          elmMaterial.addChild(elmShearModulus);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS13)) {
          // Creating element "ShearModulus13"
          OMElement elmShearModulus13 = fac.createOMElement("ShearModulus13", Persistence.getOmNs());
          elmShearModulus13.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS13))));
          elmMaterial.addChild(elmShearModulus13);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_MODULUS23)) {
          // Creating element "ShearModulus23"
          OMElement elmShearModulus23 = fac.createOMElement("ShearModulus23", Persistence.getOmNs());
          elmShearModulus23.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_MODULUS23))));
          elmMaterial.addChild(elmShearModulus23);
        }

        if (material.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
          // Creating element "ShearFactor"
          OMElement elmShearFactor = fac.createOMElement("ShearFactor", Persistence.getOmNs());
          elmShearFactor.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.SHEAR_FACTOR))));
          elmMaterial.addChild(elmShearFactor);
        }

        if (material.getMaterialValues().containsKey(Material.THERMAL_COEFF)) {
          // Creating element "ThermalCoeff"
          OMElement elmThermalCoeff = fac.createOMElement("ThermalCoeff", Persistence.getOmNs());
          elmThermalCoeff.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.THERMAL_COEFF))));
          elmMaterial.addChild(elmThermalCoeff);
        }

        if (material.getMaterialValues().containsKey(Material.DENSITY)) {
          // Creating element "Density"
          OMElement elmDensity = fac.createOMElement("Density", Persistence.getOmNs());
          elmDensity.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DENSITY))));
          elmMaterial.addChild(elmDensity);
        }

        if (material.getMaterialValues().containsKey(Material.DAMPING_FACTOR)) {
          // Creating element "DampingFactor"
          OMElement elmDamping = fac.createOMElement("DampingFactor", Persistence.getOmNs());
          elmDamping.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Material.DAMPING_FACTOR))));
          elmMaterial.addChild(elmDamping);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.YIELDING)) {
          // Creating element "Yielding"
          OMElement elmYielding = fac.createOMElement("Yielding", Persistence.getOmNs());
          elmYielding.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Steel.YIELDING))));
          elmMaterial.addChild(elmYielding);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.HARDENING_MODULUS)) {
          // Creating element "HardeningModulus"
          OMElement elmHardeningModulus = fac.createOMElement("HardeningModulus", Persistence.getOmNs());
          elmHardeningModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS))));
          elmMaterial.addChild(elmHardeningModulus);
        }

        if (material.getMaterialValues().containsKey(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS)) {
          // Creating element "HardeningModulus"
          OMElement elmKinematicHardeningModulus = fac.createOMElement("KinematicModulus", Persistence.getOmNs());
          elmKinematicHardeningModulus.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS))));
          elmMaterial.addChild(elmKinematicHardeningModulus);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.FRICTIONAL_ANGLE)) {
          // Creating element "HardeningModulus"
          OMElement elmFrictional = fac.createOMElement("Frictional", Persistence.getOmNs());
          elmFrictional.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.FRICTIONAL_ANGLE))));
          elmMaterial.addChild(elmFrictional);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.DILATANCY_ANGLE)) {
          // Creating element "HardeningModulus"
          OMElement elmDilatancy = fac.createOMElement("Dilatancy", Persistence.getOmNs());
          elmDilatancy.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.DILATANCY_ANGLE))));
          elmMaterial.addChild(elmDilatancy);
        }

        if (material.getMaterialValues().containsKey(DruckerPrager.MOHR_COULOMB_APROX)) {
          // Creating element "HardeningModulus"
          OMElement elmAproach = fac.createOMElement("MC_Aproach", Persistence.getOmNs());
          elmAproach.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DruckerPrager.MOHR_COULOMB_APROX))));
          elmMaterial.addChild(elmAproach);
        }

        if (material.getMaterialValues().containsKey(Ottosen.F_CM)) {
          // Creating element "HardeningModulus"
          OMElement elmfcm = fac.createOMElement("Fcm", Persistence.getOmNs());
          elmfcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.F_CM))));
          elmMaterial.addChild(elmfcm);
        }

        if (material.getMaterialValues().containsKey(Ottosen.F_CTM)) {
          // Creating element "HardeningModulus"
          OMElement elmfctm = fac.createOMElement("Fctm", Persistence.getOmNs());
          elmfctm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.F_CTM))));
          elmMaterial.addChild(elmfctm);
        }

        if (material.getMaterialValues().containsKey(Ottosen.CALIBRATION)) {
          // Creating element "HardeningModulus"
          OMElement elmcalibra = fac.createOMElement("Calibration", Persistence.getOmNs());
          elmcalibra.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Ottosen.CALIBRATION))));
          elmMaterial.addChild(elmcalibra);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_CK)) {
          // Creating element "Fck"
          OMElement elmFck = fac.createOMElement("Fck", Persistence.getOmNs());
          elmFck.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CK))));
          elmMaterial.addChild(elmFck);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_C)) {
          // Creating element "Fc"
          OMElement elmFc = fac.createOMElement("Fc", Persistence.getOmNs());
          elmFc.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_C))));
          elmMaterial.addChild(elmFc);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T)) {
          // Creating element "Ft"
          OMElement elmFt = fac.createOMElement("Ft", Persistence.getOmNs());
          elmFt.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T))));
          elmMaterial.addChild(elmFt);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_C)) {
          // Creating element "ec"
          OMElement elmec = fac.createOMElement("ec", Persistence.getOmNs());
          elmec.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C))));
          elmMaterial.addChild(elmec);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_T)) {
          // Creating element "et"
          OMElement elmet = fac.createOMElement("et", Persistence.getOmNs());
          elmet.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_T))));
          elmMaterial.addChild(elmet);
        }

        if (material.getMaterialValues().containsKey(Concrete.E0)) {
          // Creating element "E0"
          OMElement elmE0 = fac.createOMElement("E0", Persistence.getOmNs());
          elmE0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E0))));
          elmMaterial.addChild(elmE0);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_S)) {
          // Creating element "Es"
          OMElement elmEs = fac.createOMElement("Es", Persistence.getOmNs());
          elmEs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_S))));
          elmMaterial.addChild(elmEs);
        }

        if (material.getMaterialValues().containsKey(PseudoRankineDamage.SURFACE_SHAPE)) {
          // Creating element "SurfaceShape"
          OMElement elmgf = fac.createOMElement("SurfaceShape", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(Concrete.GF)) {
          // Creating element "gf"
          OMElement elmgf = fac.createOMElement("gf", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.GF))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.H)) {
          // Creating element "LC" comprimento caracteristico
          OMElement elmgf = fac.createOMElement("LC", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.H))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.BTH)) {
          // Creating element "Bth" fator de retencao ao cisalhamento
          OMElement elmgf = fac.createOMElement("Bth", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.BTH))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_T)) {
          OMElement elmgf = fac.createOMElement("Aph_T", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_T))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.ALPHA_C)) {
          OMElement elmgf = fac.createOMElement("Aph_C", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.ALPHA_C))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_T)) {
          OMElement elmgf = fac.createOMElement("Betha_T", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_T))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(MazarsMaterial.BETHA_C)) {
          OMElement elmgf = fac.createOMElement("Betha_C", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MazarsMaterial.BETHA_C))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.KAPPA_0)) {
          OMElement elmgf = fac.createOMElement("KAPPA_0", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.KAPPA_0))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.ALPHA)) {
          OMElement elmgf = fac.createOMElement("Aph", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.ALPHA))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialDamage.BETHA)) {
          OMElement elmgf = fac.createOMElement("Betha", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialDamage.BETHA))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(ExponentialSoftening.KAPPA_F)) {
          OMElement elmgf = fac.createOMElement("KAPPA_F", Persistence.getOmNs());
          elmgf.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ExponentialSoftening.KAPPA_F))));
          elmMaterial.addChild(elmgf);
        }

        if (material.getMaterialValues().containsKey(Concrete.BETA)) {
          // Creating element "Beta"
          OMElement elmBeta = fac.createOMElement("BETA", Persistence.getOmNs());
          elmBeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.BETA))));
          elmMaterial.addChild(elmBeta);
        }

        if (material.getMaterialValues().containsKey(Concrete.E_C0)) {
          // Creating element "Ec0"
          OMElement elmEc0 = fac.createOMElement("Ec0", Persistence.getOmNs());
          elmEc0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_C0))));
          elmMaterial.addChild(elmEc0);
        }
        if (material.getMaterialValues().containsKey(Concrete.E_CM)) {
          // Creating element "Ecm"
          OMElement elmEcm = fac.createOMElement("Ecm", Persistence.getOmNs());
          elmEcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.E_CM))));
          elmMaterial.addChild(elmEcm);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_CM)) {
          // Creating element "Fcm"
          OMElement elmFcm = fac.createOMElement("Fcm", Persistence.getOmNs());
          elmFcm.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_CM))));
          elmMaterial.addChild(elmFcm);
        }

        if (material.getMaterialValues().containsKey(Concrete.D_C1)) {
          // Creating element "Dc1"
          OMElement elmDc1 = fac.createOMElement("Dc1", Persistence.getOmNs());
          elmDc1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_C1))));
          elmMaterial.addChild(elmDc1);
        }

        if (material.getMaterialValues().containsKey(Concrete.D_CU)) {
          // Creating element "Dcu"
          OMElement elmDcu = fac.createOMElement("Dcu", Persistence.getOmNs());
          elmDcu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.D_CU))));
          elmMaterial.addChild(elmDcu);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
          // Creating element "LengthBending"
          OMElement elmLengthBending = fac.createOMElement("LengthBending", Persistence.getOmNs());
          elmLengthBending.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING))));
          elmMaterial.addChild(elmLengthBending);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
          // Creating element "LengthTorsion"
          OMElement elmLengthTorsion = fac.createOMElement("LengthTorsion", Persistence.getOmNs());
          elmLengthTorsion.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))));
          elmMaterial.addChild(elmLengthTorsion);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
          // Creating element "Alpha"
          OMElement elmAlpha = fac.createOMElement("Alpha", Persistence.getOmNs());
          elmAlpha.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ALPHA))));
          elmMaterial.addChild(elmAlpha);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
          // Creating element "Eta"
          OMElement elmEta = fac.createOMElement("Eta", Persistence.getOmNs());
          elmEta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.ETA))));
          elmMaterial.addChild(elmEta);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A1)) {
          // Creating element "a1"
          OMElement elmA1 = fac.createOMElement("a1", Persistence.getOmNs());
          elmA1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A1))));
          elmMaterial.addChild(elmA1);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P1)) {
          // Creating element "p1"
          OMElement elmP1 = fac.createOMElement("p1", Persistence.getOmNs());
          elmP1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P1))));
          elmMaterial.addChild(elmP1);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A)) {
          // Creating element "a"
          OMElement elmA = fac.createOMElement("a", Persistence.getOmNs());
          elmA.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A))));
          elmMaterial.addChild(elmA);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.B)) {
          // Creating element "b"
          OMElement elmB = fac.createOMElement("b", Persistence.getOmNs());
          elmB.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.B))));
          elmMaterial.addChild(elmB);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P)) {
          // Creating element "p"
          OMElement elmP = fac.createOMElement("p", Persistence.getOmNs());
          elmP.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P))));
          elmMaterial.addChild(elmP);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.Q)) {
          // Creating element "q"
          OMElement elmQ = fac.createOMElement("q", Persistence.getOmNs());
          elmQ.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.Q))));
          elmMaterial.addChild(elmQ);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A2)) {
          // Creating element "a2"
          OMElement elmA2 = fac.createOMElement("a2", Persistence.getOmNs());
          elmA2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A2))));
          elmMaterial.addChild(elmA2);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P2)) {
          // Creating element "p2"
          OMElement elmP2 = fac.createOMElement("p2", Persistence.getOmNs());
          elmP2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P2))));
          elmMaterial.addChild(elmP2);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A3)) {
          // Creating element "a3"
          OMElement elmA3 = fac.createOMElement("a3", Persistence.getOmNs());
          elmA3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A3))));
          elmMaterial.addChild(elmA3);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.P3)) {
          // Creating element "p3"
          OMElement elmP3 = fac.createOMElement("p3", Persistence.getOmNs());
          elmP3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.P3))));
          elmMaterial.addChild(elmP3);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.ETAO)) {
          // Creating element "etaO"
          OMElement elmEtaO = fac.createOMElement("etaO", Persistence.getOmNs());
          elmEtaO.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ETAO))));
          elmMaterial.addChild(elmEtaO);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.KA)) {
          // Creating element "ka"
          OMElement elmka = fac.createOMElement("ka", Persistence.getOmNs());
          elmka.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KA))));
          elmMaterial.addChild(elmka);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.A30)) {
          // Creating element "a3O"
          OMElement elma3O = fac.createOMElement("a30", Persistence.getOmNs());
          elma3O.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.A30))));
          elmMaterial.addChild(elma3O);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.ALFA)) {
          // Creating element "alfa"
          OMElement elmalfa = fac.createOMElement("Alfa", Persistence.getOmNs());
          elmalfa.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.ALFA))));
          elmMaterial.addChild(elmalfa);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.BETA)) {
          // Creating element "beta"
          OMElement elmbeta = fac.createOMElement("Beta", Persistence.getOmNs());
          elmbeta.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.BETA))));
          elmMaterial.addChild(elmbeta);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.KO)) {
          // Creating element "k0"
          OMElement elmk0 = fac.createOMElement("K0", Persistence.getOmNs());
          elmk0.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.KO))));
          elmMaterial.addChild(elmk0);
        }

        if (material.getMaterialValues().containsKey(MicroplaneMaterial.RATIO)) {
          // Creating element "ratio"
          OMElement elmratio = fac.createOMElement("Ratio", Persistence.getOmNs());
          elmratio.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicroplaneMaterial.RATIO))));
          elmMaterial.addChild(elmratio);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.C)) {
          // Creating element "C"
          OMElement elmC = fac.createOMElement("C", Persistence.getOmNs());
          elmC.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.C))));
          elmMaterial.addChild(elmC);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.H)) {
          // Creating element "H"
          OMElement elmH = fac.createOMElement("H", Persistence.getOmNs());
          elmH.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.H))));
          elmMaterial.addChild(elmH);
        }

        if (material.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TENSION)) {
          // Creating element "LengthTension"
          OMElement elmLengthTension = fac.createOMElement("LengthTension", Persistence.getOmNs());
          elmLengthTension.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(MicromorphicMaterial.LENGTH_TENSION))));
          elmMaterial.addChild(elmLengthTension);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_STRAIN)) {
          // Creating element "AlfaStrainMic"
          OMElement elmAlfaStrainMic = fac.createOMElement("AlfaStrainMic", Persistence.getOmNs());
          elmAlfaStrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_STRAIN))));
          elmMaterial.addChild(elmAlfaStrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_CURVATURE)) {
          // Creating element "AlfaCurvature"
          OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", Persistence.getOmNs());
          elmAlfaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_CURVATURE))));
          elmMaterial.addChild(elmAlfaCurvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD)) {
          // Creating element "AlfaMicroexpansionGrad"
          OMElement elmAlfaMicroexpansionGrad = fac.createOMElement("AlfaMicroexpansionGrad", Persistence.getOmNs());
          elmAlfaMicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.ALFA_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmAlfaMicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_STRAIN)) {
          // Creating element "BetaStrainMic"
          OMElement elmBetaStrainMic = fac.createOMElement("BetaStrainMic", Persistence.getOmNs());
          elmBetaStrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_STRAIN))));
          elmMaterial.addChild(elmBetaStrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_CURVATURE)) {
          // Creating element "BetaCurvature"
          OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", Persistence.getOmNs());
          elmBetaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_CURVATURE))));
          elmMaterial.addChild(elmBetaCurvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD)) {
          // Creating element "BetaMicroexpansionGrad"
          OMElement elmBetaMicroexpansionGrad = fac.createOMElement("BetaMicroexpansionGrad", Persistence.getOmNs());
          elmBetaMicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.BETA_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmBetaMicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_STRAIN)) {
          // Creating element "k0StrainMic"
          OMElement elmk0StrainMic = fac.createOMElement("k0StrainMic", Persistence.getOmNs());
          elmk0StrainMic.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_STRAIN))));
          elmMaterial.addChild(elmk0StrainMic);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_CURVATURE)) {
          // Creating element "k0Curvature"
          OMElement elmk0Curvature = fac.createOMElement("k0Curvature", Persistence.getOmNs());
          elmk0Curvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_CURVATURE))));
          elmMaterial.addChild(elmk0Curvature);
        }
        if (material.getMaterialValues().containsKey(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD)) {
          // Creating element "k0MicroexpansionGrad"
          OMElement elmk0MicroexpansionGrad = fac.createOMElement("k0MicroexpansionGrad", Persistence.getOmNs());
          elmk0MicroexpansionGrad.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(StretchPolarMicroplaneDamage.KO_MICROEXPANSION_GRAD))));
          elmMaterial.addChild(elmk0MicroexpansionGrad);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_STRAIN)) {
          // Creating element "AlfaStrain"
          OMElement elmAlfaStrain = fac.createOMElement("AlfaStrain", Persistence.getOmNs());
          elmAlfaStrain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN))));
          elmMaterial.addChild(elmAlfaStrain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.ALFA_CURVATURE)) {
          // Creating element "AlfaCurvature"
          OMElement elmAlfaCurvature = fac.createOMElement("AlfaCurvature", Persistence.getOmNs());
          elmAlfaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE))));
          elmMaterial.addChild(elmAlfaCurvature);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_STRAIN)) {
          // Creating element "BetaStrain"
          OMElement elmBetaStrain = fac.createOMElement("BetaStrain", Persistence.getOmNs());
          elmBetaStrain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN))));
          elmMaterial.addChild(elmBetaStrain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.BETA_CURVATURE)) {
          // Creating element "BetaCurvature"
          OMElement elmBetaCurvature = fac.createOMElement("BetaCurvature", Persistence.getOmNs());
          elmBetaCurvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE))));
          elmMaterial.addChild(elmBetaCurvature);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_STRAIN)) {
          // Creating element "k0Strain"
          OMElement elmk0Strain = fac.createOMElement("k0Strain", Persistence.getOmNs());
          elmk0Strain.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN))));
          elmMaterial.addChild(elmk0Strain);
        }
        if (material.getMaterialValues().containsKey(PolarMicroplaneDamage.KO_CURVATURE)) {
          // Creating element "k0Curvature"
          OMElement elmk0Curvature = fac.createOMElement("k0Curvature", Persistence.getOmNs());
          elmk0Curvature.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE))));
          elmMaterial.addChild(elmk0Curvature);
        }

        if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_T)) {
          OMElement elmMatPar = fac.createOMElement("at", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_T)) {
          OMElement elmMatPar = fac.createOMElement("bt", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_T)) {
          OMElement elmMatPar = fac.createOMElement("kat", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.A_C)) {
          OMElement elmMatPar = fac.createOMElement("ac", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.A_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.B_C)) {
          OMElement elmMatPar = fac.createOMElement("bc", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.B_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.KA_C)) {
          OMElement elmMatPar = fac.createOMElement("kac", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.KA_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_0)) {
          OMElement elmMatPar = fac.createOMElement("ft0", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_0)) {
          OMElement elmMatPar = fac.createOMElement("fc0", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_T_E)) {
          OMElement elmMatPar = fac.createOMElement("fte", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_T_E))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.F_C_E)) {
          OMElement elmMatPar = fac.createOMElement("fce", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.F_C_E))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_T_0)) {
          OMElement elmMatPar = fac.createOMElement("Dt0", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_T_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.D_C_0)) {
          OMElement elmMatPar = fac.createOMElement("Dc0", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.D_C_0))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_T)) {
          OMElement elmMatPar = fac.createOMElement("ct", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.C_C)) {
          OMElement elmMatPar = fac.createOMElement("cc", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.C_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_T)) {
          OMElement elmMatPar = fac.createOMElement("btht", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_T))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(BidissipativeMaterial.BTH_C)) {
          OMElement elmMatPar = fac.createOMElement("bthc", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(BidissipativeMaterial.BTH_C))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_R)) {
          OMElement elmMatPar = fac.createOMElement("CONSTANT_R", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_R))));
          elmMaterial.addChild(elmMatPar);
        }
        if (material.getMaterialValues().containsKey(LemaitreMaterial.CONSTANT_S)) {
          OMElement elmMatPar = fac.createOMElement("CONSTANT_S", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(LemaitreMaterial.CONSTANT_S))));
          elmMaterial.addChild(elmMatPar);
        }

        if (material.getMaterialValues().containsKey(DeVreeMaterial.K_R)) {
          OMElement elmMatPar = fac.createOMElement("Kr", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(DeVreeMaterial.K_R))));
          elmMaterial.addChild(elmMatPar);
        }

        if (material instanceof LeukartRammMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("LeukartDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((LeukartRammMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((LeukartRammMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof LemaitreMaterial) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", Persistence.getOmNs());
          elmHardLaw.addAttribute("class", "" + ((LemaitreMaterial) material).getInelasticLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((LemaitreMaterial) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof VonMises) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", Persistence.getOmNs());
          elmHardLaw.addAttribute("class", "" + ((VonMises) material).getInelasticLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((VonMises) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof DruckerPrager) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", Persistence.getOmNs());
          elmHardLaw.addAttribute("class", "" + ((DruckerPrager) material).getInelasticLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((DruckerPrager) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof Ottosen) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", Persistence.getOmNs());
          elmHardLaw.addAttribute("class", "" + ((Ottosen) material).getInelasticLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((Ottosen) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof PolarVonMises) {
          OMElement elmHardLaw = fac.createOMElement("HardeningLaw", Persistence.getOmNs());
          elmHardLaw.addAttribute("class", "" + ((PolarVonMises) material).getInelasticLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmHardLaw);

          InelasticLaw inelasticLaw = ((PolarVonMises) material).getInelasticLaw();
          fillFileFromInelasticDamageLaw(elmHardLaw, material, inelasticLaw);
        }

        if (material instanceof DeBorstMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("DamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((DeBorstMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((DeBorstMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof ThermoForceMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("ThermoForceDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((ThermoForceMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((ThermoForceMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof IfiMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("IFIDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((IfiMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((IfiMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof SimoJuMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("SimoJuDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((SimoJuMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((SimoJuMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof JuMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("JuDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((JuMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((JuMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof MazarsMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("MazarsDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((MazarsMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((MazarsMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof MazarsLemaitreMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("MazarsLemaitreDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((MazarsLemaitreMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((MazarsLemaitreMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof DeVreeMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("DeVreeDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((DeVreeMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((DeVreeMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof LemaitreChabocheMaterial) {
          OMElement elmTagDamLaw = fac.createOMElement("LemaitreChabocheDamageLaw", Persistence.getOmNs());
          elmTagDamLaw.addAttribute("class", "" + ((LemaitreChabocheMaterial) material).getDamageLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagDamLaw);

          InelasticLaw damLaw = ((LemaitreChabocheMaterial) material).getDamageLaw();
          fillFileFromInelasticDamageLaw(elmTagDamLaw, material, damLaw);
        }

        if (material instanceof VolumetricMaterial || material instanceof VolumetricDeviatoricMaterial) {
          // Tension
          OMElement elmTensionDamLaw = fac.createOMElement("VolumetricTensionEvolution", Persistence.getOmNs());
          elmTensionDamLaw.addAttribute("class", "" + ((VolumetricMaterial) material).getVolumetricTensionLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTensionDamLaw);
          InelasticLaw tensionDamLaw = ((VolumetricMaterial) material).getVolumetricTensionLaw();
          fillFileFromInelasticDamageLaw(elmTensionDamLaw, material, tensionDamLaw);

          // Compression
          OMElement elmCompressionDamLaw = fac.createOMElement("VolumetricCompressionEvolution", Persistence.getOmNs());
          elmCompressionDamLaw.addAttribute("class", "" + ((VolumetricMaterial) material).getVolumetricCompressionLaw().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmCompressionDamLaw);
          InelasticLaw compressionDamLaw = ((VolumetricMaterial) material).getVolumetricCompressionLaw();
          fillFileFromInelasticDamageLaw(elmCompressionDamLaw, material, compressionDamLaw);

          // Deviatoric
          if (material instanceof VolumetricDeviatoricMaterial) {
            OMElement elmDeviatoricDamLaw = fac.createOMElement("DeviatoricEvolution", Persistence.getOmNs());
            elmDeviatoricDamLaw.addAttribute("class", "" + ((VolumetricDeviatoricMaterial) material).getDeviatoricLaw().getClass().getSimpleName(), null);
            elmMaterial.addChild(elmDeviatoricDamLaw);
            InelasticLaw deviatoricDamLaw = ((VolumetricDeviatoricMaterial) material).getDeviatoricLaw();
            fillFileFromInelasticDamageLaw(elmDeviatoricDamLaw, material, deviatoricDamLaw);
          }
        }

        if (material instanceof BondMaterial) {
          OMElement elmTagBondLawX = fac.createOMElement("BondLawX", Persistence.getOmNs());
          elmTagBondLawX.addAttribute("class", "" + ((BondMaterial) material).getLawX().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagBondLawX);
          BondLaw bondLawX = ((BondMaterial) material).getLawX();
          fillFileFromBondLaw(elmTagBondLawX, bondLawX);

          OMElement elmTagBondLawY = fac.createOMElement("BondLawY", Persistence.getOmNs());
          elmTagBondLawY.addAttribute("class", "" + ((BondMaterial) material).getLawY().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagBondLawY);
          BondLaw bondLawY = ((BondMaterial) material).getLawY();
          fillFileFromBondLaw(elmTagBondLawY, bondLawY);

          OMElement elmTagBondLawZ = fac.createOMElement("BondLawZ", Persistence.getOmNs());
          elmTagBondLawZ.addAttribute("class", "" + ((BondMaterial) material).getLawZ().getClass().getSimpleName(), null);
          elmMaterial.addChild(elmTagBondLawZ);

          BondLaw bondLawZ = ((BondMaterial) material).getLawZ();
          fillFileFromBondLaw(elmTagBondLawZ, bondLawZ);

        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.E2)) {
          // Creating element "E2"
          OMElement elmE2 = fac.createOMElement("E2", Persistence.getOmNs());
          elmE2.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.E2))));
          elmMaterial.addChild(elmE2);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.D_0_II)) {
          // Creating element "D_0_II"
          OMElement elmD0Ii = fac.createOMElement("D_0_II", Persistence.getOmNs());
          elmD0Ii.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.D_0_II))));
          elmMaterial.addChild(elmD0Ii);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.T_U)) {
          // Creating element "tu"
          OMElement elmTu = fac.createOMElement("tu", Persistence.getOmNs());
          elmTu.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.T_U))));
          elmMaterial.addChild(elmTu);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.GF_S)) {
          // Creating element "Gf_s"
          OMElement elmGfs = fac.createOMElement("Gf_s", Persistence.getOmNs());
          elmGfs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.GF_S))));
          elmMaterial.addChild(elmGfs);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.ALPHA)) {
          // Creating element "alpha"
          OMElement elmAlpha = fac.createOMElement("alpha", Persistence.getOmNs());
          elmAlpha.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.ALPHA))));
          elmMaterial.addChild(elmAlpha);
        }

        if (material.getMaterialValues().containsKey(FractureMechanicsBasedMaterials.SP1)) {
          // Creating element "sp1"
          OMElement elmSP1 = fac.createOMElement("sp1", Persistence.getOmNs());
          elmSP1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(FractureMechanicsBasedMaterials.SP1))));
          elmMaterial.addChild(elmSP1);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T_R1)) {
          // Creating element "Ftr1"
          OMElement elmFtr1 = fac.createOMElement("Ftr1", Persistence.getOmNs());
          elmFtr1.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T_R1))));
          elmMaterial.addChild(elmFtr1);
        }

        if (material.getMaterialValues().containsKey(Concrete.F_T_R3)) {
          // Creating element "Ftr3"
          OMElement elmFtr3 = fac.createOMElement("Ftr3", Persistence.getOmNs());
          elmFtr3.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.F_T_R3))));
          elmMaterial.addChild(elmFtr3);
        }

        if (material.getMaterialValues().containsKey(Concrete.L_C_S)) {
          // Creating element "lcs"
          OMElement elmLCs = fac.createOMElement("lcs", Persistence.getOmNs());
          elmLCs.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(Concrete.L_C_S))));
          elmMaterial.addChild(elmLCs);
        }

        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.FRACTURE_ENERGY)) {
          // Creating element "FractureEnergy"
          OMElement elmFractureEnergy = fac.createOMElement("FractureEnergy", Persistence.getOmNs());
          elmFractureEnergy.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY))));
          elmMaterial.addChild(elmFractureEnergy);
        }

        if (material.getMaterialValues().containsKey(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS)) {
          // Creating element "InitialCrackShearStiffness"
          OMElement elmInitialCrackShearStiffness = fac.createOMElement("InitialCrackShearStiffness", Persistence.getOmNs());
          elmInitialCrackShearStiffness.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS))));
          elmMaterial.addChild(elmInitialCrackShearStiffness);
        }
        
//Phase-field start
        
        if (material.getMaterialValues().containsKey(PhaseFieldGeneralMaterial.LENGTH_SCALE)) {
          OMElement elmMatPar = fac.createOMElement("LENGTH_SCALE", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PhaseFieldMaterial.LENGTH_SCALE))));
          elmMaterial.addChild(elmMatPar);
        }
        
        if (material instanceof PhaseFieldGeneralMaterial) {
          OMElement elmMatPar = fac.createOMElement("GeometricCrackFunction", Persistence.getOmNs());
          
          OMElement elmMatParValues = fac.createOMElement("GCFClass", Persistence.getOmNs());
          elmMatParValues.addChild(fac.createOMText(((PhaseFieldGeneralMaterial) material).getAlpha().getClass().getSimpleName()));
          elmMatPar.addChild(elmMatParValues);
          
          if (((PhaseFieldGeneralMaterial) material).getAlpha().getGeoCrackFuncValues().size() > 0) {
            GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) material).getAlpha();
            Iterator<String> itr = alpha.getGeoCrackFuncValues().keySet().iterator();
            while (itr.hasNext()) {
              String gKey = itr.next();
              elmMatParValues = fac.createOMElement(gKey, Persistence.getOmNs());
              elmMatParValues.addChild(fac.createOMText(String.valueOf(alpha.getGeoCrackFuncValues().get(gKey))));
              elmMatPar.addChild(elmMatParValues);
            }
          }
          
          elmMaterial.addChild(elmMatPar);
        }
        
        if (material instanceof PhaseFieldGeneralMaterial) {
          OMElement elmMatPar = fac.createOMElement("EnergeticDegradationFunction", Persistence.getOmNs());
          
          OMElement elmMatParValues = fac.createOMElement("EDFClass", Persistence.getOmNs());
          elmMatParValues.addChild(fac.createOMText(((PhaseFieldGeneralMaterial) material).getG().getClass().getSimpleName()));
          elmMatPar.addChild(elmMatParValues);
          
          if (((PhaseFieldGeneralMaterial) material).getG().getEnergDegFuncValues().size() > 0) {
            EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) material).getG();
            Iterator<String> itr = g.getEnergDegFuncValues().keySet().iterator();
            while (itr.hasNext()) {
              String gKey = itr.next();
              elmMatParValues = fac.createOMElement(gKey, Persistence.getOmNs());
              elmMatParValues.addChild(fac.createOMText(String.valueOf(g.getEnergDegFuncValues().get(gKey))));
              elmMatPar.addChild(elmMatParValues);
            }
          }         
          
          elmMaterial.addChild(elmMatPar);
        }
        if (material instanceof VonMisesPhaseField) {
          OMElement elmMatPar = fac.createOMElement("PlasticEnergeticDegradationFunction", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(((VonMisesPhaseField) material).getGp().getClass().getSimpleName()));
          elmMaterial.addChild(elmMatPar);
        }
        
        if (material.getMaterialValues().containsKey(PhaseFieldGeneralMaterial.FRACTURE_ENERGY)) {
          OMElement elmMatPar = fac.createOMElement("FractureEnergy", Persistence.getOmNs());
          elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(PhaseFieldMaterial.FRACTURE_ENERGY))));
          elmMaterial.addChild(elmMatPar);
        }
        
        //Phase-field end
      }
    } catch (Exception e) {
      System.out.println("Error fill file from Material!");
    }
  }

  /**
   * @param elmTagILaw Tags for inelastic law.
   * @param material material
   * @param inelasticLaw inelastic law.
   */
  public void fillFileFromInelasticDamageLaw(OMElement elmTagILaw, Material material, InelasticLaw inelasticLaw) {

    //The axiom factory
    OMFactory fac = Persistence.getFac();

    OMElement elmIlv = fac.createOMElement("DamageLawVariables", Persistence.getOmNs());
    if (inelasticLaw instanceof DamageLawExponential) {
      OMElement elmMatPar = fac.createOMElement("ALPHA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) inelasticLaw).getAlpha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("BETHA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) inelasticLaw).getBetha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KAPPA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponential) inelasticLaw).getKappa())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawExponentialGeers) {
      OMElement elmMatPar = fac.createOMElement("n", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getN())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("n1", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getN1())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("n2", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getN2())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("cg", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawExponentialGeers) inelasticLaw).getCg())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawContinuumPolynomial) {
      OMElement elmMatPar = fac.createOMElement("TLim", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) inelasticLaw).getTLim())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("DLim", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) inelasticLaw).getDLim())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("Eeq", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawContinuumPolynomial) inelasticLaw).getEeq())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawPolynomial) {
      OMElement elmMatPar = fac.createOMElement("ALPHA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) inelasticLaw).getAlpha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("BETHA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) inelasticLaw).getBetha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KAPPA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPolynomial) inelasticLaw).getKappa())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawLinearGeneral) {
      OMElement elmMatPar = fac.createOMElement("Kdl0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdlF", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("FL", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getFl())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("H", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinearGeneral) inelasticLaw).getInelasticModulus())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawLinear) {
      OMElement elmMatPar = fac.createOMElement("Kdl0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinear) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdlF", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawLinear) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawBiLinear) {
      OMElement elmMatPar = fac.createOMElement("Kdbl0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdblCR", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getKcr())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KdblU", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getKu())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("Fdbl0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getF0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("FdblCR", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getFcr())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("FdblU", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawBiLinear) inelasticLaw).getFu())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawPotential) {
      OMElement elmMatPar = fac.createOMElement("a", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("b", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getB())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("kf", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotential) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof DamageLawPotentialSimplified) {
      OMElement elmMatPar = fac.createOMElement("a", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotentialSimplified) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotentialSimplified) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("kf", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((DamageLawPotentialSimplified) inelasticLaw).getKf())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof HardeningLawLinear) {
      elmIlv = fac.createOMElement("HardeningVariables", Persistence.getOmNs());
      OMElement elmMatPar = fac.createOMElement("Yielding", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.YIELDING))));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("HardeningModulus", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawLinear) inelasticLaw).getInelaticModulus())));
      elmIlv.addChild(elmMatPar);
    }

    if (inelasticLaw instanceof HardeningLawExponential) {
      elmIlv = fac.createOMElement("HardeningVariables", Persistence.getOmNs());
      OMElement elmMatPar = fac.createOMElement("Yielding", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(material.getMaterialValues(ElastoPlasticMaterial.YIELDING))));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("ALPHA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawExponential) inelasticLaw).getAlpha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("BETHA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawExponential) inelasticLaw).getBetha())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("KAPPA", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawExponential) inelasticLaw).getKappa())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof HardeningLawSouza) {
      elmIlv = fac.createOMElement("HardeningVariables", Persistence.getOmNs());
      OMElement elmMatPar = fac.createOMElement("Yielding", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawSouza) inelasticLaw).getFy())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("a", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawSouza) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("b", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawSouza) inelasticLaw).getB())));
      elmIlv.addChild(elmMatPar);
    }
    if (inelasticLaw instanceof HardeningLawPotential) {
      elmIlv = fac.createOMElement("HardeningVariables", Persistence.getOmNs());
      OMElement elmMatPar = fac.createOMElement("Yielding", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getFy())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("a", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getA())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("b", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getB())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("k0", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getK0())));
      elmIlv.addChild(elmMatPar);

      elmMatPar = fac.createOMElement("n", Persistence.getOmNs());
      elmMatPar.addChild(fac.createOMText(String.valueOf(((HardeningLawPotential) inelasticLaw).getN())));
      elmIlv.addChild(elmMatPar);
    }

    OMElement elmMatPar = fac.createOMElement("DamageThreshold", Persistence.getOmNs());
    elmMatPar.addChild(fac.createOMText(String.valueOf(inelasticLaw.getDamageThreshold())));
    elmIlv.addChild(elmMatPar);

    elmTagILaw.addChild(elmIlv);
  }

  /**
   * @param elmTagBondLaw omelement.
   * @param bondLaw damage law
   */
  public void fillFileFromBondLaw(OMElement elmTagBondLaw, BondLaw bondLaw) {

    //The axiom factory
    OMFactory fac = Persistence.getFac();

    OMElement elmBlv = fac.createOMElement("BondLawVariables", Persistence.getOmNs());
    if (bondLaw instanceof EligehausenBondLaw) {
      OMElement elmBondPar = fac.createOMElement("s1", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getS1())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s2", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getS2())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s3", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getS3())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauMax", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getTmax())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauF", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getTf())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((EligehausenBondLaw) bondLaw).getAlpha())));
      elmBlv.addChild(elmBondPar);

    }
    if (bondLaw instanceof HawkinsBondLaw) {
      OMElement elmBondPar = fac.createOMElement("s1", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getS1())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s2", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getS2())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("s3", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getS3())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauMax", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getTmax())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("TauF", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getTf())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((HawkinsBondLaw) bondLaw).getT1())));
      elmBlv.addChild(elmBondPar);

    }
    if (bondLaw instanceof LinearBondLaw) {
      OMElement elmBondPar = fac.createOMElement("E", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((LinearBondLaw) bondLaw).getE())));
      elmBlv.addChild(elmBondPar);
    }
    if (bondLaw instanceof DoerrBondLaw) {
      OMElement elmBondPar = fac.createOMElement("BOND_ALPHA1", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha1())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA2", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha2())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA3", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha3())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("BOND_ALPHA4", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getAlpha4())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("fct", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getFct())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("sf", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((DoerrBondLaw) bondLaw).getSf())));
      elmBlv.addChild(elmBondPar);

    }

    if (bondLaw instanceof CohesiveLawXu) {

      OMElement elmBondPar = fac.createOMElement("d", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getD())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("ft", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getFt())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("fck", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getFck())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("we", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getWe())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("wc", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getWc())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("gf", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawXu) bondLaw).getGf())));
      elmBlv.addChild(elmBondPar);

    }

    if (bondLaw instanceof CohesiveLawHillerborgLs) {

      OMElement elmBondPar = fac.createOMElement("ft", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgLs) bondLaw).getFt())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("we", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgLs) bondLaw).getWe())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("wc", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgLs) bondLaw).getWc())));
      elmBlv.addChild(elmBondPar);
    }

    if (bondLaw instanceof CohesiveLawHillerborgEs) {

      OMElement elmBondPar = fac.createOMElement("ft", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getFt())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("gf", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getGf())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("we", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getWe())));
      elmBlv.addChild(elmBondPar);

      elmBondPar = fac.createOMElement("wc", Persistence.getOmNs());
      elmBondPar.addChild(fac.createOMText(String.valueOf(((CohesiveLawHillerborgEs) bondLaw).getWc())));
      elmBlv.addChild(elmBondPar);
    }

    elmTagBondLaw.addChild(elmBlv);
  }

  /**
   * Fill the XML file using the data from the degenerations list.
   */
  public void fillFileFromDegenerations() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      //Axiom factory
      OMFactory fac = Persistence.getFac();

      // All the objects which will be serializes are referenced here
      MaterialPoint degenerationPoint;
      Degeneration dg;

      // ***DEGENERATIONS TREE***

      // Creating element <DegenerationList>
      OMElement elmDegenerationList = fac.createOMElement("DegenerationList", Persistence.getOmNs());
      this.elmDiscreteModelParameters.addChild(elmDegenerationList);

      // Creating DOM elements "Degeneration"
      ListIterator<Degeneration> dgns = this.discreteModel.getDegenerationsList().listIterator();
      while (dgns.hasNext()) {
        dg = dgns.next();
        // Creating element "Degeneration"
        OMElement elmDegeneration = fac.createOMElement("Degeneration", Persistence.getOmNs());
        elmDegeneration.addAttribute("class", "" + dg.getClass().getSimpleName(), null);
        elmDegeneration.addAttribute("label", "" + dg.getOriginalLabel(), null);
        elmDegenerationList.addChild(elmDegeneration);

        // Creating elements "DegenerationPoint"
        ListIterator<MaterialPoint> pnts = dg.getMaterialPoints().listIterator();
        int k = 1;
        while (pnts.hasNext()) {
          degenerationPoint = pnts.next();

          if (dg instanceof UnifiedMicroplaneDegeneration) {
            OMElement elmMpDegenerationPoint = fac.createOMElement("MicroplaneDegenerationPoint", Persistence.getOmNs());
            // elmMPDegenerationPoint.addAttribute("numMicroplanes", "" + k,
            // null);
            // elmMPDegenerationPoint.addAttribute("symmetric", "" + k, null);
            elmMpDegenerationPoint.addAttribute("label", "" + k, null);
            elmDegeneration.addChild(elmMpDegenerationPoint);
            // Creating element "MicroplaneMaterial"
            OMElement elmMicroplaneMaterial = fac.createOMElement("MicroplaneMaterial", Persistence.getOmNs());
            elmMicroplaneMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
            elmMpDegenerationPoint.addChild(elmMicroplaneMaterial);
            // Creating element "MicroplaneContinuousPointModel"
            OMElement elmMicroplaneContinuousPm = fac.createOMElement("MicroplaneContinuousPointModel", Persistence.getOmNs());
            elmMicroplaneContinuousPm.addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
            elmMpDegenerationPoint.addChild(elmMicroplaneContinuousPm);
            // Creating element "MicroplaneConstitutiveModel"
            OMElement elmMicroplaneContitutiveModel = fac.createOMElement("MicroplaneConstitutiveModel", Persistence.getOmNs());
            elmMicroplaneContitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
            elmMpDegenerationPoint.addChild(elmMicroplaneContitutiveModel);
            k++;
          } else if (dg instanceof MicroplaneDegeneration) {
            OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", Persistence.getOmNs());
            elmDegenerationPoint.addAttribute("label", "" + k, null);
            elmDegeneration.addChild(elmDegenerationPoint);
            // Creating element "PointMaterial"
            OMElement elmPointMaterial = fac.createOMElement("PointMaterial", Persistence.getOmNs());
            elmPointMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
            elmDegenerationPoint.addChild(elmPointMaterial);
            // Creating element "PointAnalysisModel"
            OMElement elmPointAnalysisModel = fac.createOMElement("PointAnalysisModel", Persistence.getOmNs());
            elmPointAnalysisModel.addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
            elmDegenerationPoint.addChild(elmPointAnalysisModel);
            // Creating element "PointConstitutiveModel"
            OMElement elmPointConstitutiveModel = fac.createOMElement("PointConstitutiveModel", Persistence.getOmNs());
            elmPointConstitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
            elmDegenerationPoint.addChild(elmPointConstitutiveModel);
            k++;
          } else if (dg instanceof CrossSection) {
            OMElement elmDegenerationPoint = fac.createOMElement("DegenerationPoint", Persistence.getOmNs());
            elmDegenerationPoint.addAttribute("SectionCoord",
                "" + (String.valueOf(fmt.format(degenerationPoint.getPoint().getY()))) + " " + (String.valueOf(fmt.format(degenerationPoint.getPoint().getZ()))), null);
            elmDegenerationPoint.addAttribute("label", "" + k, null);
            elmDegeneration.addChild(elmDegenerationPoint);
            // Creating element "PointMaterial"
            OMElement elmPointMaterial = fac.createOMElement("PointMaterial", Persistence.getOmNs());
            elmPointMaterial.addChild(fac.createOMText(degenerationPoint.getMaterial().getLabel()));
            elmDegenerationPoint.addChild(elmPointMaterial);
            // Creating element "PointAnalysisModel"
            OMElement elmPointAnalysisModel = fac.createOMElement("PointAnalysisModel", Persistence.getOmNs());
            elmPointAnalysisModel.addChild(fac.createOMText(degenerationPoint.getContinuousPointModel().getLabel()));
            elmDegenerationPoint.addChild(elmPointAnalysisModel);
            // Creating element "PointConstitutiveModel"
            OMElement elmPointConstitutiveModel = fac.createOMElement("PointConstitutiveModel", Persistence.getOmNs());
            elmPointConstitutiveModel.addChild(fac.createOMText(degenerationPoint.getCm().getLabel()));
            elmDegenerationPoint.addChild(elmPointConstitutiveModel);
            // Creating elements "Area"
            OMElement elmPointArea = fac.createOMElement("Area", Persistence.getOmNs());
            elmPointArea.addChild(fac.createOMText(String.valueOf(fmt.format(degenerationPoint.getVolume().getDy())) + " " + String.valueOf(fmt.format(degenerationPoint.getVolume().getDz()))));
            elmDegenerationPoint.addChild(elmPointArea);
            k++;
          }
        }
        //        if (dg instanceof CrossSection) {
        //
        //          HalfEdgeDataStructure dataStructure;
        //          if (crossSectionData != null) {
        //            dataStructure = crossSectionData.get(dg.getLabel());
        //          } else {
        //            dataStructure = null;
        //          }
        //
        //          // checks if the cross section was created with the editor
        //          if (dataStructure != null) {
        //
        //            OMElement elmDegenerationGeometry = fac.createOMElement("DegenerationGeometry", Persistence.getOmNs());
        //            elmDegeneration.addChild(elmDegenerationGeometry);
        //            elmDegenerationGeometry.addAttribute("label", "" + dg.getLabel(), null);
        //            // elmdegenerationsGeometryList.addChild(elmDegenerationGeometry);
        //
        //            // The point and its label
        //            IPoint3d p;
        //            String l;
        //
        //            OMElement elmVerticesList = fac.createOMElement("DGVerticesList", Persistence.getOmNs());
        //
        //            elmDegenerationGeometry.addChild(elmVerticesList);
        //
        //            // Creating DOM elements "IPoint3d"
        //            ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
        //            ArrayList<String> labelList = new ArrayList<String>();
        //
        //            for (int j = 0; j < dataStructure.getVerticesList().size(); j++) {
        //              pointList.add(dataStructure.getVerticesList().get(j).getCoords());
        //              labelList.add(dataStructure.getVerticesList().get(j).getId());
        //            }
        //
        //            // The vertices list
        //            ListIterator<IPoint3d> points = pointList.listIterator();
        //            ListIterator<String> labels = labelList.listIterator();
        //
        //            while (points.hasNext()) {
        //              p = points.next();
        //              l = labels.next();
        //              // Creating element "Degeneration"
        //              OMElement elmVertex = fac.createOMElement("DGVertex", Persistence.getOmNs());
        //              elmVertex.addAttribute("label", "" + l, null);
        //
        //              OMElement elmCoord = fac.createOMElement("Coord", Persistence.getOmNs());
        //              fmt.applyPattern("###0.000000000000");
        //              elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(p.getX()))));
        //              elmCoord.addChild(fac.createOMText(" "));
        //              elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(p.getY()))));
        //              elmCoord.addChild(fac.createOMText(" "));
        //              elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(p.getZ()))));
        //              elmVertex.addChild(elmCoord);
        //
        //              elmVerticesList.addChild(elmVertex);
        //            }
        //
        //            // the face
        //            Face f;
        //            // The material points list
        //            ListIterator<Face> faces = dataStructure.getFacesList().listIterator();
        //            while (faces.hasNext()) {
        //              f = faces.next();
        //              // IPoint3d mp = (IPoint3d)f.getValue("point");
        //              OMElement elmMaterialPointGeometry = fac.createOMElement("MaterialPointGeometry", Persistence.getOmNs());
        //              elmMaterialPointGeometry.addAttribute("label", "" + f.getId(), null);
        //
        //              ArrayList<String> vLabel = new ArrayList<String>();
        //              // Composing the incidence list
        //              for (int j = 0; j < f.getLoopList().get(0).getHalfEdgeList().size(); j++) {
        //                String idS = f.getLoopList().get(0).getHalfEdgeList().get(j).getEdge().getVStart().getId();
        //                String idE = f.getLoopList().get(0).getHalfEdgeList().get(j).getEdge().getVEnd().getId();
        //                if (!vLabel.contains(idS)) {
        //                  vLabel.add(idS);
        //                }
        //                if (!vLabel.contains(idE)) {
        //                  vLabel.add(idE);
        //                }
        //              }
        //
        //              OMElement elmIncidence = fac.createOMElement("Incidence", Persistence.getOmNs());
        //              elmIncidence.addChild(fac.createOMText(vLabel.get(0)));
        //              elmIncidence.addChild(fac.createOMText(" "));
        //              elmIncidence.addChild(fac.createOMText(vLabel.get(1)));
        //              elmIncidence.addChild(fac.createOMText(" "));
        //              elmIncidence.addChild(fac.createOMText(vLabel.get(2)));
        //              elmIncidence.addChild(fac.createOMText(" "));
        //              elmIncidence.addChild(fac.createOMText(vLabel.get(3)));
        //
        //              elmMaterialPointGeometry.addChild(elmIncidence);
        //              elmDegenerationGeometry.addChild(elmMaterialPointGeometry);
        //            }
        //          }
        //        }

        if (dg instanceof PrescribedDegeneration) {
          // Creating elements "Area"
          if (((PrescribedDegeneration) dg).getArea() != 0) {
            OMElement elmArea = fac.createOMElement("Area", Persistence.getOmNs());
            fmt.applyPattern("##0.0000000000");
            elmArea.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getArea()))));
            elmDegeneration.addChild(elmArea);
          }
          // Creating elements "Ix"
          if (((PrescribedDegeneration) dg).getIx() != 0) {
            OMElement elmIx = fac.createOMElement("Ix", Persistence.getOmNs());
            fmt.applyPattern("0.00000E00");
            elmIx.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIx()))));
            elmDegeneration.addChild(elmIx);
          }
          // Creating elements "Iy"
          if (((PrescribedDegeneration) dg).getIy() != 0) {
            OMElement elmIy = fac.createOMElement("Iy", Persistence.getOmNs());
            fmt.applyPattern("0.00000E00");
            elmIy.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIy()))));
            elmDegeneration.addChild(elmIy);
          }
          // Creating elements "Iz"
          if (((PrescribedDegeneration) dg).getIz() != 0) {
            OMElement elmIz = fac.createOMElement("Iz", Persistence.getOmNs());
            fmt.applyPattern("0.00000E00");
            elmIz.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getIz()))));
            elmDegeneration.addChild(elmIz);
          }
          // Creating elements "Height"
          if (((PrescribedDegeneration) dg).getHeight() != 0) {
            OMElement elmHeight = fac.createOMElement("Height", Persistence.getOmNs());
            fmt.applyPattern("##0.0000000");
            elmHeight.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getHeight()))));
            elmDegeneration.addChild(elmHeight);
          }
          // Creating elements "CSMaterial"
          OMElement elmCsMaterial = fac.createOMElement("CSMaterial", Persistence.getOmNs());
          elmCsMaterial.addChild(fac.createOMText(((PrescribedDegeneration) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmCsMaterial);
          // Creating elements "Thickness"
          if (((PrescribedDegeneration) dg).getHeight() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", Persistence.getOmNs());
            fmt.applyPattern("##0.0000000");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "FormFactorY"
          if (((PrescribedDegeneration) dg).getFormFactorY() != 0) {
            OMElement elmFy = fac.createOMElement("FormFactorY", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmFy.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getFormFactorY()))));
            elmDegeneration.addChild(elmFy);
          }
          // Creating elements "FormFactorZ"
          if (((PrescribedDegeneration) dg).getFormFactorZ() != 0) {
            OMElement elmFz = fac.createOMElement("FormFactorZ", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmFz.addChild(fac.createOMText(String.valueOf(fmt.format(((PrescribedDegeneration) dg).getFormFactorZ()))));
            elmDegeneration.addChild(elmFz);
          }

        } else if (dg instanceof MicroplaneDegenerationOzbolt) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationOzbolt) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", Persistence.getOmNs());
            elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationOzbolt) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "symmetric"
          if (((MicroplaneDegenerationOzbolt) dg).getSymmetric()) {
            OMElement elmSymmetric = fac.createOMElement("symmetric", Persistence.getOmNs());
            elmSymmetric.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationOzbolt) dg).getSymmetric())));
            elmDegeneration.addChild(elmSymmetric);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationOzbolt) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationOzbolt) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationOzbolt) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationOzbolt) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", Persistence.getOmNs());
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationOzbolt) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationLeukart) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", Persistence.getOmNs());
            elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationLeukart) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationLeukart) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationLeukart) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationLeukart) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationLeukart) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", Persistence.getOmNs());
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationLeukart) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else if (dg instanceof MicroplaneDegenerationMicrostretchVree || dg instanceof MicroplaneDegenerationMicrostretchSimo) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationMicrostretch) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", Persistence.getOmNs());
            elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationMicrostretch) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationMicrostretch) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicrostretch) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationMicrostretch) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicrostretch) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", Persistence.getOmNs());
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationMicrostretch) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else if (dg instanceof MicroplaneDegenerationMicropolarVree || dg instanceof MicroplaneDegenerationMicropolarSimo) {

          // Creating elements "numMaxMicroplanes"
          if (((MicroplaneDegenerationMicropolar) dg).getNumMaxMicroplanes() != 0) {
            OMElement elmNumMaxMicroplanes = fac.createOMElement("numMaxMicroplanes", Persistence.getOmNs());
            elmNumMaxMicroplanes.addChild(fac.createOMText(String.valueOf(((MicroplaneDegenerationMicropolar) dg).getNumMaxMicroplanes())));
            elmDegeneration.addChild(elmNumMaxMicroplanes);
          }
          // Creating elements "radius"
          if (((MicroplaneDegenerationMicropolar) dg).getRadius() != 0) {
            OMElement elmRadius = fac.createOMElement("radius", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmRadius.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicropolar) dg).getRadius()))));
            elmDegeneration.addChild(elmRadius);
          }
          // Creating elements "thickness"
          if (((MicroplaneDegenerationMicropolar) dg).getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("Thickness", Persistence.getOmNs());
            fmt.applyPattern("##0.000");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(((MicroplaneDegenerationMicropolar) dg).getThickness()))));
            elmDegeneration.addChild(elmThickness);
          }
          // Creating elements "MPmaterial"
          OMElement elmMPmaterial = fac.createOMElement("MPmaterial", Persistence.getOmNs());
          elmMPmaterial.addChild(fac.createOMText(((MicroplaneDegenerationMicropolar) dg).getMaterial().getLabel()));
          elmDegeneration.addChild(elmMPmaterial);

        } else {

          // Creating elements "GeometricProperties"
          OMElement elmSectionProps = fac.createOMElement("GeometricProperties", Persistence.getOmNs());
          elmDegeneration.addChild(elmSectionProps);

          GeometricProperties props = dg.getGeometricProperties();

          // Creating elements "SectionArea"
          if (props.getArea() != 0) {
            OMElement elmSectionArea = fac.createOMElement("SectionArea", Persistence.getOmNs());
            fmt.applyPattern("0.000E00");
            elmSectionArea.addChild(fac.createOMText(String.valueOf(fmt.format(props.getArea()))));
            elmSectionProps.addChild(elmSectionArea);
          }
          // Creating elements "InertiaX"
          if (props.getInertiaX() != 0) {
            OMElement elmSectionInertiaX = fac.createOMElement("InertiaX", Persistence.getOmNs());
            fmt.applyPattern("0.000E00");
            elmSectionInertiaX.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaX()))));
            elmSectionProps.addChild(elmSectionInertiaX);
          }
          // Creating elements "InertiaY"
          if (props.getInertiaY() != 0) {
            OMElement elmSectionInertiaY = fac.createOMElement("InertiaY", Persistence.getOmNs());
            fmt.applyPattern("0.000E00");
            elmSectionInertiaY.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaY()))));
            elmSectionProps.addChild(elmSectionInertiaY);
          }
          // Creating elements "InertiaZ"
          if (props.getInertiaZ() != 0) {
            OMElement elmSectionInertiaZ = fac.createOMElement("InertiaZ", Persistence.getOmNs());
            fmt.applyPattern("0.000E00");
            elmSectionInertiaZ.addChild(fac.createOMText(String.valueOf(fmt.format(props.getInertiaZ()))));
            elmSectionProps.addChild(elmSectionInertiaZ);
          }
          // Creating elements "SectionThickness"
          if (props.getThickness() != 0) {
            OMElement elmThickness = fac.createOMElement("SectionThickness", Persistence.getOmNs());
            fmt.applyPattern("0.000E00");
            elmThickness.addChild(fac.createOMText(String.valueOf(fmt.format(props.getThickness()))));
            elmSectionProps.addChild(elmThickness);
          }
        }
      } // End of creating elements <Degeneration>

    } catch (Exception e) {
      System.out.println("Error fill file from Degeneration");
    }
  }

  /**
   * Fill the XML file using the attributes of the faces of the topological structure.
   */
  public void fillFileFromAttributesOnGeometry() {

    try {

      // All the objects which will be serializes are referenced here
      OMFactory fac = Persistence.getFac();
      Face face;

      //Creating the <AttributesMap>
      OMElement elmAttributesMap = fac.createOMElement("AttributesMap", Persistence.getOmNs());
      this.elmDiscreteModelParameters.addChild(elmAttributesMap);

      // Creating element <FaceAttributes>
      OMElement elmFaceAttributes = Persistence.getFac().createOMElement("FaceAttributes", Persistence.getOmNs());
      elmAttributesMap.addChild(elmFaceAttributes);
      //Creating elements <Face>
      ListIterator<Face> faces = this.discreteModel.getDomainTopologies().get("1").getFacesList().listIterator();
      while (faces.hasNext()) {
        face = faces.next();

        OMElement elmFace = fac.createOMElement("Face", Persistence.getOmNs());
        elmFace.addAttribute("label", face.getId(), null);
        elmFaceAttributes.addChild(elmFace);

        //Analysis Model
        OMElement elmAnMod = fac.createOMElement("AnalysisModel", Persistence.getOmNs());
        elmAnMod.addChild(fac.createOMText(((AnalysisModel) face.getValue(DataModel.ANALYSIS_MODEL)).getClass().getSimpleName()));
        elmFace.addChild(elmAnMod);

        //Constitutive model
        OMElement elmConstMod = fac.createOMElement("ConstitutiveModel", Persistence.getOmNs());
        elmConstMod.addChild(fac.createOMText(((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL)).getLabel()));
//        elmConstMod.addChild(fac.createOMText(((ConstitutiveModel) face.getValue(DataModel.CONSTITUTIVE_MODEL)).getClass().getSimpleName()));
        elmFace.addChild(elmConstMod);

        //Degeneration
        OMElement elmDegeneration = fac.createOMElement("Degeneration", Persistence.getOmNs());
        Degeneration dg = (Degeneration) face.getValue(DataModel.DEGENERATION);
        elmDegeneration.addChild(fac.createOMText(dg.getOriginalLabel()));
        elmFace.addChild(elmDegeneration);  
      } //End loop on faces

    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * Fill the XML file using the data from the nodes list.
   */
  public void fillFileFromNodesInputData() {

    try {



      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      // All the objects which will be serializes are referenced here
      Node node;
      OMFactory fac = Persistence.getFac();

      // ***NODES TREE***

      // Creating element "NodeList"
      OMElement elmNodeList = Persistence.getFac().createOMElement("NodeList", Persistence.getOmNs());
      this.elmDiscreteModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = this.discreteModel.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();

        int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

        ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
        for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
          positionsOfInterest.add(i);
        }

        OMElement elmNode = fac.createOMElement("Node", Persistence.getOmNs());
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", Persistence.getOmNs());
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        //Creating the element <Vertex>
        if (node instanceof MeshfreeNode) {
          OMElement elmVertex = fac.createOMElement("Vertex", Persistence.getOmNs());
          elmVertex.addChild(fac.createOMText(((MeshfreeNode) node).getVertex().getId()));
          elmNode.addChild(elmVertex);
        }

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", Persistence.getOmNs());
        elmNode.addChild(elmNodeValues);

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", Persistence.getOmNs());
          StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          positionsOfInterest.clear();
          for (int i = 0; i < spvDofLabels.getSize(); i++) {
            if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM") || !spvDofLabels.getPointValue(i).contains("crackGrowthByGFEM")) {
              positionsOfInterest.add(i);
            }
          }
          numberOfDegreesOfFreedom = positionsOfInterest.size();
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmLabels.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", Persistence.getOmNs());
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmRestraints.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientCLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientALabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientBLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.discreteModel.getProblemDriver().getStateVariableLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000000000000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac.createOMElement("Pre" + this.discreteModel.getProblemDriver().getDerivedStateVariableLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "EnrichmentType"
        if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          OMElement elmEnrichmentType = fac.createOMElement("EnrichmentType", Persistence.getOmNs());
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          ArrayList<EnrichmentType> auxEnrich = new ArrayList<EnrichmentType>();
          for (int i = 0; i < enrich.size(); i++) {
            if (!(enrich.get(i) instanceof DiscontinuousEnrichment)) {
              auxEnrich.add(enrich.get(i));
            }
          }
          for (int i = 0; i < auxEnrich.size(); i++) {
            elmEnrichmentType.addChild(fac.createOMText(String.valueOf(auxEnrich.get(i).getLabel())));
            if (i != auxEnrich.size() - 1) {
              elmEnrichmentType.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmEnrichmentType);
        }

        // Creating elements "ScalingFactor"
        if (node.nodeValuesContainsKey(Node.SCALING_FACTOR)) {
          OMElement elmScalingFactor = fac.createOMElement("ScalingFactor", Persistence.getOmNs());
          fmt.applyPattern("0.0000000000000000E00");
          DoublePointValues scalingFactor = (DoublePointValues) node.getNodeValues(Node.SCALING_FACTOR);
          for (int i = 0; i < scalingFactor.getSize(); i++) {
            elmScalingFactor.addChild(fac.createOMText(String.valueOf(fmt.format(scalingFactor.getDoublePointValue(i)))));
            if (i != scalingFactor.getSize() - 1) {
              elmScalingFactor.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmScalingFactor);
        }

      } // End of creating element "Node"

      //      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from nodes input data!");
    }
  }

  public void fillFileFromIntegrationCellsVerticesInputData() {
    try {
        // Creating formator
        DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000000000000000000E00");

        // All the objects which will be serializes are referenced here
        OMFactory fac = Persistence.getFac();

        //Creating the child <IntegrationCellsVerticesList>
        OMElement elmIntegrationCellsVerticesList = fac.createOMElement("IntegrationCellsVerticesList", Persistence.getOmNs());
        this.elmDiscreteModel.addChild(elmIntegrationCellsVerticesList);

        //Create each <Vertex>
        for (IntegrationCellVertex vertex : this.discreteModel.getIntegrationCellsVertices()) {
          OMElement elmVertex = fac.createOMElement("Vertex", Persistence.getOmNs());
          elmVertex.addAttribute("label", vertex.getLabel(), null);
          
          // Creating <Coord>
            OMElement elmCoord = fac.createOMElement("Coord", Persistence.getOmNs());
            elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(vertex.getPoint().getX()))));
            elmCoord.addChild(fac.createOMText(" "));
            elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(vertex.getPoint().getY()))));
            elmCoord.addChild(fac.createOMText(" "));
            elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(vertex.getPoint().getZ()))));
            elmVertex.addChild(elmCoord);
            
            //Adding the object where the vertex lies on
            if (vertex.getContainingVertex() != null) {
              OMElement elmContainingVertex = fac.createOMElement("ContainingVertex", Persistence.getOmNs());
              elmContainingVertex.addChild(fac.createOMText(vertex.getContainingVertex().getId()));
              elmVertex.addChild(elmContainingVertex);
            }
            if (vertex.getContainingFace() != null) {
              OMElement elmContainingFace = fac.createOMElement("ContainingFace", Persistence.getOmNs());
              elmContainingFace.addChild(fac.createOMText(vertex.getContainingFace().getId()));
              elmVertex.addChild(elmContainingFace);
            }
            if (vertex.getContainingEdge() != null) {
              OMElement elmContainingEdge = fac.createOMElement("ContainingEdge", Persistence.getOmNs());
              elmContainingEdge.addChild(fac.createOMText(vertex.getContainingEdge().getId()));
              elmVertex.addChild(elmContainingEdge);
            }
          
          elmIntegrationCellsVerticesList.addChild(elmVertex);
        }
      } catch (Exception e) {
        System.out.println("Error fill file from integration domains input data!");
      }
  }
  
  /**
   * Fill the list of integration domains.
   */
  public void fillFileFromIntegrationDomainsInputData() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.000000000000000000E00");

      // All the objects which will be serializes are referenced here
      OMFactory fac = Persistence.getFac();

      //Creating the child <IntegrationDomainsList>
      OMElement elmIntegrationDomList = fac.createOMElement("IntegrationDomainsList", Persistence.getOmNs());
      this.elmDiscreteModel.addChild(elmIntegrationDomList);

      //Create each <IntegrationDomain>
      ListIterator<IntegrationDomain> intDoms = this.discreteModel.getIntegrationDomains().listIterator();
      IntegrationDomain intDom;
      while (intDoms.hasNext()) {
        intDom = intDoms.next();

        //Create the <IntegrationDomain>
        OMElement elmIntDom = fac.createOMElement("IntegrationDomain", Persistence.getOmNs());
        elmIntDom.addAttribute("type", intDom.getClass().getSimpleName(), null);
        elmIntDom.addAttribute("label", intDom.getLabel(), null);
        elmIntegrationDomList.addChild(elmIntDom);

        if (intDom instanceof SmoothingDomain) {

          if (intDom instanceof NodeBasedSmoothingDomain) {
            //Create the <Node>
            OMElement elmNode = fac.createOMElement("Node", Persistence.getOmNs());
            elmNode.addChild(fac.createOMText(((NodeBasedSmoothingDomain) intDom).getNode().getLabel()));
            elmIntDom.addChild(elmNode);
          } 

          if (intDom instanceof EdgeBasedSmoothingDomain) {
            //Create the <Edge>
            OMElement elmNode = fac.createOMElement("Edge", Persistence.getOmNs());
            elmNode.addChild(fac.createOMText(((EdgeBasedSmoothingDomain) intDom).getEdge().getId()));
            elmIntDom.addChild(elmNode);
          } 

          if (intDom instanceof CellBasedSmoothingDomain) {
            //Create the <Fece>
            OMElement elmNode = fac.createOMElement("Face", Persistence.getOmNs());
            elmNode.addChild(fac.createOMText(((CellBasedSmoothingDomain) intDom).getFace().getId()));
            elmIntDom.addChild(elmNode);
          } 

          //Create the <Degeneration>
          OMElement elmDegeneration = fac.createOMElement("Degeneration", Persistence.getOmNs());
          elmDegeneration.addChild(fac.createOMText(((SmoothingDomain) intDom).getDg().getOriginalLabel()));
          elmIntDom.addChild(elmDegeneration);

          //Create the <AnalysisModel>
          OMElement elmAnalysisModel = fac.createOMElement("AnalysisModel", Persistence.getOmNs());
          elmAnalysisModel.addChild(fac.createOMText(((SmoothingDomain) intDom).getAnalysisModel().getLabel()));
          elmIntDom.addChild(elmAnalysisModel);

          //Create the <ConstitutiveModel>
          OMElement elmConstitutiveModel = fac.createOMElement("ConstitutiveModel", Persistence.getOmNs());
          elmConstitutiveModel.addChild(fac.createOMText(((SmoothingDomain) intDom).getConstitutiveModel().getLabel()));
          elmIntDom.addChild(elmConstitutiveModel);

        }

        //Set the integration order
        OMElement elmIntOrd = fac.createOMElement("IntegrationOrder", Persistence.getOmNs());
        for (int i = 0; i < intDom.getIntegrationOrder().length; i++) {
          elmIntOrd.addChild(fac.createOMText(String.valueOf(intDom.getIntegrationOrder()[i])));
          elmIntOrd.addChild(fac.createOMText(" "));
        }
        elmIntDom.addChild(elmIntOrd);
        
        //Set the shape function
        OMElement elmShapeFunction = fac.createOMElement("ShapeFunction", Persistence.getOmNs());
        elmShapeFunction.addChild(fac.createOMText(intDom.getShapeFunction().getLabel()));
        elmIntDom.addChild(elmShapeFunction);
        
        //Set the support nodes selection scheme
        OMElement elmSupportNodesScheme = fac.createOMElement("SupportNodesStrategy", Persistence.getOmNs());
        elmSupportNodesScheme.addChild(fac.createOMText(intDom.getSupportNodesStrategy().getLabel()));
        elmIntDom.addChild(elmSupportNodesScheme);

        //Set the values
        if (!intDom.getValues().isEmpty()) {
          OMElement elmValues = fac.createOMElement("Values", Persistence.getOmNs());

          //If it exists, set the smoothing area
          if (intDom.getValues().containsKey(SmoothingDomain.SMOOTHING_AREA)) {
            OMElement elmSmoothingArea = fac.createOMElement("SmoothingArea", Persistence.getOmNs());
            elmSmoothingArea.addChild(fac.createOMText(String.valueOf(fmt.format(intDom.getValues().get(SmoothingDomain.SMOOTHING_AREA)))));
            elmValues.addChild(elmSmoothingArea);
          }

          elmIntDom.addChild(elmValues);
        }

        //Set the <IntegrationCellsList>
        OMElement elmIntCellsList = fac.createOMElement("IntegrationCellsList", Persistence.getOmNs());
        elmIntDom.addChild(elmIntCellsList);
        //Loop over the integration cells of this integration domain
        ListIterator<IntegrationCell> intCellsList = intDom.getIntegrationCells().listIterator();
        IntegrationCell intCell;
        while (intCellsList.hasNext()) {
          intCell = intCellsList.next();
          //Create each <IntegrationCell>
          OMElement elmIntCell = fac.createOMElement("IntegrationCell", Persistence.getOmNs());
          elmIntCell.addAttribute("label", intCell.getLabel(), null);
          elmIntCellsList.addChild(elmIntCell);

          //Set the <Cell>
          OMElement elmCellType = fac.createOMElement("Cell", Persistence.getOmNs());
          elmCellType.addChild(fac.createOMText(intCell.getClass().getSimpleName()));
          elmIntCell.addChild(elmCellType);

          if (!(intDom instanceof SmoothingDomain)) {

            //Set the <AnalysisModel>
            OMElement elmAnMod = fac.createOMElement("AnalysisModel", Persistence.getOmNs());
            elmAnMod.addChild(fac.createOMText(intCell.getAnalysisModel().getClass().getSimpleName()));
            elmIntCell.addChild(elmAnMod);

            //Set the <ConstitutiveModel>
            OMElement elmConstMod = fac.createOMElement("ConstitutiveModel", Persistence.getOmNs());
            elmConstMod.addChild(fac.createOMText(intCell.getConstitutiveModel().getLabel()));
            //          elmConstMod.addChild(fac.createOMText(intCell.getConstitutiveModel().getClass().getSimpleName()));
            elmIntCell.addChild(elmConstMod);

            //Set the <Degeneration>
            OMElement elmDeg = fac.createOMElement("Degeneration", Persistence.getOmNs());
            elmDeg.addChild(fac.createOMText(intCell.getDegenerations().get(0).getOriginalLabel()));
            elmIntCell.addChild(elmDeg);
          }

          //Set the <Incidence>
          OMElement elmIncidence = fac.createOMElement("Incidence", Persistence.getOmNs());
          elmIntCell.addChild(elmIncidence);
          //Loop over the points defining the incidence
          ListIterator<IntegrationCellVertex> vertices = intCell.getIncidence().listIterator();
          while (vertices.hasNext() ) {
            IntegrationCellVertex vertex = vertices.next();
            elmIncidence.addChild(fac.createOMText(vertex.getLabel()));
            if (vertices.hasNext()) {
              elmIncidence.addChild(fac.createOMText(" "));
            }
          }

          //Set the <CellValues>
          if (!(intCell.getValues().isEmpty())) {
            OMElement elmCellValues = fac.createOMElement("CellValues", Persistence.getOmNs());
            elmIntCell.addChild(elmCellValues);
            //The <OutwardNormal>
            if (intCell.getValues().containsKey(IntegrationCell.OUTWARD_NORMAL)) {
              fmt.applyPattern("0.000000000000000000E00");
              OMElement elmOutwardNormal = fac.createOMElement("OutwardNormal", Persistence.getOmNs());
              double[] outwardNormal = (double[]) intCell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
              for (int i = 0; i < outwardNormal.length; i++) {
                elmOutwardNormal.addChild(fac.createOMText(String.valueOf(fmt.format(outwardNormal[i]))));
                elmOutwardNormal.addChild(fac.createOMText(" "));
              }
              elmCellValues.addChild(elmOutwardNormal);
            }
          } //End of <CellValues>

          //Set the <Face> where the integration cell lies in
          if (intCell.getDegenerations().get(0).getMeshFreeValues().containsKey(Degeneration.FACE)) {
            OMElement elmFace = fac.createOMElement("Face", Persistence.getOmNs());
            elmIntCell.addChild(elmFace);
            elmFace.addChild(fac.createOMText(((Face) intCell.getDegenerations().get(0).getMeshFreeValues()
                .get(Degeneration.FACE)).getId()));
          } //End of the <Face>
          //Set the <Edge> where the integration cell lies on
          if (intCell.getDegenerations().get(0).getMeshFreeValues().containsKey(Degeneration.EDGE)) {
            OMElement elmFace = fac.createOMElement("Edge", Persistence.getOmNs());
            elmIntCell.addChild(elmFace);
            elmFace.addChild(fac.createOMText(((Edge) intCell.getDegenerations().get(0).getMeshFreeValues()
                .get(Degeneration.EDGE)).getId()));
          } //End of the <Face>

        } //End loop over integration cells
      } //End loop over integration domains   
    } catch (Exception e) {
      System.out.println("Error fill file from integration domains input data!");
    }
  }

  /**
   * Fill the XML file using the loading data from the discrete model.
   */
  @SuppressWarnings("unused")
  public void fillFileFromLoadings() {

    try {
      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here
      OMFactory fac = Persistence.getFac();

      // ***NODES TREE***

      // Creating element <LoadingList>
      OMElement elmLoadingsList = Persistence.getFac().createOMElement("LoadingList", Persistence.getOmNs());
      this.elmDiscreteModel.addChild(elmLoadingsList);

      // Creating elements <Loading>
      ListIterator<DiscreteValues> loadings = this.discreteModel.getMeshfreeLoadings().listIterator();
      while (loadings.hasNext()) {

        //This set of loadings
        DiscreteValues loading = loadings.next();

        OMElement elmLoading = fac.createOMElement("Loading", Persistence.getOmNs());
        elmLoading.addAttribute("label", loading.getLabel(), null);
        elmLoadingsList.addChild(elmLoading);

        //Loop over the nodal values in this set
        Iterator<Entry<Node, PointValue>> nodalValues = loading.getNodalValues().entrySet().iterator();
        Node node;
        PointValues pv;
        while (nodalValues.hasNext()) {
          Entry<Node, PointValue> pair = (Entry<Node, PointValue>) nodalValues.next();

          //Creating the <NodeLoad> element
          OMElement elmNodalValue = fac.createOMElement("NodeLoad", Persistence.getOmNs());
          elmNodalValue.addAttribute("node", pair.getKey().getLabel(), null);
          elmLoading.addChild(elmNodalValue);

          //Adding the value
          OMElement elmValue = fac.createOMElement("Value", Persistence.getOmNs());
          fmt.applyPattern("###0.000000");
          for (int i = 0; i < pair.getValue().getValues().getSize(); i++) {
            elmValue.addChild(fac.createOMText(String.valueOf(pair.getValue().getValue(i))));
            elmValue.addChild(fac.createOMText(" "));
          }
          elmNodalValue.addChild(elmValue);
        } //End loop over the nodes

        //Loop over DiscreteDomainValue
        ListIterator<DiscreteDomainValue> domainValues = loading.getDomainValues();
        while (domainValues.hasNext()) {
          DiscreteDomainValue domainValue = domainValues.next();

          //Creating the <PointLoad> element
          if (domainValue instanceof DiscretePointValue) {
            OMElement elmPointValue = fac.createOMElement("PointLoad", Persistence.getOmNs());
            elmLoading.addChild(elmPointValue);

            //The point value
            PointValue value = ((DiscretePointValue) domainValue).getPointvalue();

            //Creating the point
            IPoint3d point = value.getCoord();
            OMElement elmPoint = fac.createOMElement("Point", Persistence.getOmNs());
            elmPointValue.addChild(elmPoint);
            fmt.applyPattern("###0.000000");
            elmPoint.addChild(fac.createOMText(String.valueOf(point.getX())));
            elmPoint.addChild(fac.createOMText(" "));
            elmPoint.addChild(fac.createOMText(String.valueOf(point.getY())));
            elmPoint.addChild(fac.createOMText(" "));
            elmPoint.addChild(fac.createOMText(String.valueOf(point.getZ())));

            //Creating the value
            OMElement elmValue = fac.createOMElement("Value", Persistence.getOmNs());
            elmPointValue.addChild(elmValue);
            fmt.applyPattern("###0.000000");
            for (int i = 0; i < value.getSize(); i++) {
              elmValue.addChild(fac.createOMText(String.valueOf(value.getValue(i))));
              elmValue.addChild(fac.createOMText(" "));
            }  

            //Creating the <BaseAnalysisModel>
            OMElement elmBaseAm = fac.createOMElement("BaseAnalysisModel", Persistence.getOmNs());
            elmPointValue.addChild(elmBaseAm);
            elmBaseAm.addChild(fac.createOMText(domainValue.getBaseAnalysisModel().getClass().getSimpleName()));

            //Creating the <Degeneration>
            OMElement elmDegeneration = fac.createOMElement("Degeneration", Persistence.getOmNs());
            elmPointValue.addChild(elmDegeneration);
            elmDegeneration.addChild(fac.createOMText(domainValue.getIntegrationPoints().get(0).getOriginalLabel()));

          } //End of <PointLoad>

          //Creating the <LineLoad> element
          if (domainValue instanceof DiscreteLineValue) {
            OMElement elmLineLoad = fac.createOMElement("LineLoad", Persistence.getOmNs());
            elmLoading.addChild(elmLineLoad);

            //The integration order
            int[] intOrder = ((DiscreteLineValue) domainValue).getIntegrationOrder();
            String intOrderString = "";
            for (int i = 0; i < intOrder.length; i++) {
              intOrderString = intOrderString + intOrder[i];
              intOrderString = intOrderString + " ";
            }
            elmLineLoad.addAttribute("intOrd", intOrderString, null);

            //Setting the <PointValue>
            ListIterator<PointValue> pointValues = ((DiscreteLineValue) domainValue).getValue().listIterator();
            while (pointValues.hasNext()) {
              PointValue pointValue = pointValues.next();

              //The <PointLoad>
              OMElement elmPointLoad = fac.createOMElement("PointLoad", Persistence.getOmNs());
              elmLineLoad.addChild(elmPointLoad);

              //The <Point>
              IPoint3d point = pointValue.getCoord();
              OMElement elmPoint = fac.createOMElement("Point", Persistence.getOmNs());
              elmPointLoad.addChild(elmPoint);
              fmt.applyPattern("###0.000000");
              elmPoint.addChild(fac.createOMText(String.valueOf(point.getX())));
              elmPoint.addChild(fac.createOMText(" "));
              elmPoint.addChild(fac.createOMText(String.valueOf(point.getY())));
              elmPoint.addChild(fac.createOMText(" "));
              elmPoint.addChild(fac.createOMText(String.valueOf(point.getZ())));

              //The <Value>
              OMElement elmValue = fac.createOMElement("Value", Persistence.getOmNs());
              elmPointLoad.addChild(elmValue);
              fmt.applyPattern("###0.000000");
              for (int i = 0; i < pointValue.getSize(); i++) {
                elmValue.addChild(fac.createOMText(String.valueOf(pointValue.getValue(i))));
                elmValue.addChild(fac.createOMText(" "));
              }  

            } //End of <PointValue>

            //Creating the <BaseAnalysisModel>
            OMElement elmBaseAm = fac.createOMElement("BaseAnalysisModel", Persistence.getOmNs());
            elmLineLoad.addChild(elmBaseAm);
            elmBaseAm.addChild(fac.createOMText(domainValue.getBaseAnalysisModel().getClass().getSimpleName()));

            //Creating the <Degeneration>
            OMElement elmDegeneration = fac.createOMElement("Degeneration", Persistence.getOmNs());
            elmLineLoad.addChild(elmDegeneration);
            elmDegeneration.addChild(fac.createOMText(domainValue.getIntegrationPoints().get(0).getOriginalLabel()));

          } //End of <LineLoad>

          //Creating the <AreaLoad> element
          if (domainValue instanceof DiscreteAreaValue) {
            throw new UnsupportedOperationException("Discrete Area Values Unsupported");
          }

          //Creating the <VolumeLoad> element
          if (domainValue instanceof DiscreteVolumeValue) {
            throw new UnsupportedOperationException("Discrete Volume Values Unsupported");
          }

        } //End of the loop over the DiscreteDomainValues of a set
      } //End of the loop over the loadings


    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * Fill the XML file using the restraints data from the discrete model.
   */
  public void fillFileFromRestraints() {
    //TODO
  }

  /**
   * Fill the XML file using the scalar functions from the discrete model.
   */
  public void fillFileFromScalarFunctions() {

    //Auxiliary variables
    ScalarFunction scalarFunction;
    OMElement xmlElement;

    try {

      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here
      OMFactory fac = Persistence.getFac();

      //Creating the element <ScalarFunctions>
      OMElement elmScalarFunctions = fac.createOMElement("ScalarFunctions", Persistence.getOmNs());
      this.elmDiscreteModel.addChild(elmScalarFunctions);

      //Loop over the scalar functions of this model
      ListIterator<ScalarFunction> scalarFunctions = this.discreteModel.getScalarFunctionsList().listIterator();
      while (scalarFunctions.hasNext()) {
        //This <ScalarFunction>
        scalarFunction = scalarFunctions.next();
        xmlElement = fac.createOMElement("ScalarFunction", Persistence.getOmNs());
        elmScalarFunctions.addChild(xmlElement);
        //Setting the type and label
        xmlElement.addAttribute("type", scalarFunction.getClass().getSimpleName(), null);
        xmlElement.addAttribute("label", "" + scalarFunction.getLabel(), null);
        // Creating element "Amplitude"
        if (scalarFunction.getAmplitude() != 0) {
          OMElement elmAmplitude = fac.createOMElement("Amplitude", Persistence.getOmNs());
          elmAmplitude.addChild(fac.createOMText(String.valueOf(fmt.format(scalarFunction.getAmplitude()))));
          xmlElement.addChild(elmAmplitude);
        }

      } //End loop over the scalar functions
    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * Fill the XML file using the load combinations from the discrete model.
   */
  public void fillFileFromLoadCombinations() {

    //Auxiliary variables
    LoadCombination loadCombination;
    LoadCase loadCase;

    try {

      // Creating format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here
      OMFactory fac = Persistence.getFac();

      //Creating the element <LoadCombinations>
      OMElement elmLoadCombinations = fac.createOMElement("LoadCombinations", Persistence.getOmNs());
      elmDiscreteModel.addChild(elmLoadCombinations);

      //Loop over the load combinations
      ListIterator<LoadCombination> loadCombinations = this.discreteModel.getLoadCombinationsList().listIterator();
      while (loadCombinations.hasNext()) {
        //This <LoadCombination>
        loadCombination = loadCombinations.next();
        OMElement elmLoadCombination = fac.createOMElement("LoadCombination", Persistence.getOmNs());
        elmLoadCombination.addAttribute("label", loadCombination.getLabel(), null);
        elmLoadCombinations.addChild(elmLoadCombination);

        //Loop over the load cases
        ListIterator<LoadCase> loadCases = loadCombination.getLoadCasesList().listIterator();
        while (loadCases.hasNext()) {
          //This <LoadCase>
          loadCase = loadCases.next();
          OMElement elmLoadCase = fac.createOMElement("LoadCase", Persistence.getOmNs());
          //Setting the attributes
          elmLoadCase.addAttribute("loading", loadCase.getLabel(), null);
          elmLoadCase.addAttribute("inc", "" + loadCase.isIncremental(), null);
          elmLoadCase.addAttribute("scalarFunction", "" + loadCase.getScalarFunction().getLabel(), null);
          elmLoadCombination.addChild(elmLoadCase);   
        } //End loop over the load cases
      } //End loop over the load combinations

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * This Method fill a xml file with nodes output data.
   */
  public void fillFileFromElementsInputData() {
    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here
      OMFactory fac = Persistence.getFac();

      Element elm;

      // ***ELEMENTS TREE***

      // Creating element "ElementList"
      OMElement elmElementList = fac.createOMElement("ElementList", Persistence.getOmNs());
      elmDiscreteModel.addChild(elmElementList);

      // Creating elements "Element"
      ListIterator<Element> elms = this.discreteModel.getElementsList().listIterator();
      while (elms.hasNext()) {
        // elm = elms.next();
        // OMElement elmElement = fac.createOMElement("Element",
        // omNs);
        // if (elm instanceof FrameElement) {
        // String auxShape = elm.getShape().getClass().getSimpleName();
        // //INCLUSAO!
        // elmElement.addAttribute("class", "" + elm.getClass().getSimpleName()
        // + "." + auxShape, null); //INCLUSAO!
        // //elmElement.addAttribute("class", "" +
        // elm.getClass().getSimpleName(), null); //EXCLUSAO!
        // } else {
        // if (model instanceof BemModel && ((BemElement) elm).isInternal()) {
        // elmElement.addAttribute("class", "" +
        // elm.getClass().getSuperclass().getSimpleName() + "." + "BemCell" +
        // "." + elm.getShape().getClass().getSimpleName(), null);
        // } else {
        // elmElement.addAttribute("class", "" +
        // elm.getClass().getSuperclass().getSimpleName() + "." +
        // elm.getClass().getSimpleName() + "." +
        // elm.getShape().getClass().getSimpleName(), null);
        // }
        // }

        elm = elms.next();
        OMElement elmElement = fac.createOMElement("Element", Persistence.getOmNs());
        String auxShape = elm.getShape().getClass().getSimpleName(); // T3
        String auxClass = elm.getClass().getSimpleName(); //Triangular
        String auxSuperClass = elm.getClass().getSuperclass().getSimpleName(); //ParametricElement
        elmElement.addAttribute("class", "" + auxSuperClass + "." + auxClass + "." + auxShape , null);
        elmElement.addAttribute("label", "" + elm.getLabel(), null);
        if (elm.getInfo() != null) {
          elmElement.addAttribute("info", "" + elm.getInfo(), null);
        }
        elmElementList.addChild(elmElement);

        // Creating element "Incidence"
        OMElement elmIncidence = fac.createOMElement("Incidence", Persistence.getOmNs());
        ListIterator<ElementNode> elementNodes = elm.getIncidence().listIterator();
        while (elementNodes.hasNext()) {
          ElementNode en = elementNodes.next();
          elmIncidence.addChild(fac.createOMText(String.valueOf(en.getNode().getLabel())));
          if (elementNodes.hasNext()) {
            elmIncidence.addChild(fac.createOMText(" "));
          }
          elmElement.addChild(elmIncidence);
        }

        // Creating element "AnalysisModel"
        OMElement elmElementAnalysisModel = fac.createOMElement("AnalysisModel", Persistence.getOmNs());
        elmElementAnalysisModel.addChild(fac.createOMText(elm.getAnalysisModel().getLabel()));
        elmElement.addChild(elmElementAnalysisModel);

        // Creating element "ProblemDriver"
        OMElement elmElementProblemDriver = fac.createOMElement("ProblemDriver", Persistence.getOmNs());
        elmElementProblemDriver.addChild(fac.createOMText(elm.getProblemDriver().getLabel()));
        elmElement.addChild(elmElementProblemDriver);

        // Creating DOM element "IntegrationOrder"
        if (elm instanceof ParametricElement) {
          int[] io = ((ParametricElement) elm).getIntegrationOrder();
          if (io[0] != 0) {
            OMElement elmIntegOrder = fac.createOMElement("IntegrationOrder", Persistence.getOmNs());
            for (int i = 0; i < io.length; i++) {
              elmIntegOrder.addChild(fac.createOMText(String.valueOf(io[i])));
              if (i != io.length - 1) {
                elmIntegOrder.addChild(fac.createOMText(" "));
              }
            }
            elmElement.addChild(elmIntegOrder);
          }
        }

        if (!(elm.getConstitutiveModel() == null)) {
          // Creating element "ConstitutiveModel"
          OMElement elmElementConstitutiveModel = fac.createOMElement("ConstitutiveModel", Persistence.getOmNs());
          elmElementConstitutiveModel.addChild(fac.createOMText(elm.getConstitutiveModel().getLabel()));
          elmElement.addChild(elmElementConstitutiveModel);
        }

        // Creating element "ElementNodeValues"
        OMElement elmNodeValues = fac.createOMElement("ElementNodeValues", Persistence.getOmNs());
        boolean existsElementNodeValues = false;
        Iterator<ElementNode> enIter = elm.getIncidence().iterator();
        while (enIter.hasNext()) {
          ElementNode en = enIter.next();

          // Creating element "Liberations"
          if (en.elementNodeValuesContainsKey(ElementNode.LIBERATIONS)) {
            existsElementNodeValues = true;
            OMElement elmLiberations = fac.createOMElement("Liberations", Persistence.getOmNs());
            elmLiberations.addAttribute("node", "" + en.getLabel(), null);
            PointValues pv = en.getElementNodeValues(ElementNode.LIBERATIONS);
            for (int i = 0; i < pv.getSize(); i++) {
              elmLiberations.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
              if (i != pv.getSize() - 1) {
                elmLiberations.addChild(fac.createOMText(" "));
              }
            }
            elmNodeValues.addChild(elmLiberations);
          }

          // Creating element "ElmPreDisplacements"
          if (en.elementNodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
            existsElementNodeValues = true;
            OMElement elmElmPreDispl = fac.createOMElement("ElmPreDisplacements", Persistence.getOmNs());
            elmElmPreDispl.addAttribute("node", "" + en.getLabel(), null);
            PointValues pv = en.getElementNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE);
            for (int i = 0; i < pv.getSize(); i++) {
              elmElmPreDispl.addChild(fac.createOMText(String.valueOf(pv.getDoublePointValue(i))));
              if (i != pv.getSize() - 1) {
                elmElmPreDispl.addChild(fac.createOMText(" "));
              }
            }
            elmNodeValues.addChild(elmElmPreDispl);
          }

        }
        if (existsElementNodeValues) {
          elmElement.addChild(elmNodeValues);
        }

        // Creating element "TractionPrescribed"
        OMElement elmTractionPrescribed = fac.createOMElement("TractionPrescribed", Persistence.getOmNs());
        boolean existsTractionPrescribed = false;
        Iterator<ElementNode> enTpIter = elm.getIncidence().iterator();
        while (enTpIter.hasNext()) {
          ElementNode en = enTpIter.next();

          // Creating element "ElmBemNode"
          if (en.elementNodeValuesContainsKey(ElementNode.TRACTION_PRESCRIBED)) {
            existsTractionPrescribed = true;
            OMElement elmBemNodeTractionPrescribed = fac.createOMElement("ElmBemNode", Persistence.getOmNs());
            elmBemNodeTractionPrescribed.addAttribute("BemNode", "" + en.getLabel(), null);
            PointValues pv = en.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED);
            for (int i = 0; i < pv.getSize(); i++) {
              elmBemNodeTractionPrescribed.addChild(fac.createOMText(String.valueOf(pv.getBooleanPointValue(i))));
              if (i != pv.getSize() - 1) {
                elmBemNodeTractionPrescribed.addChild(fac.createOMText(" "));
              }
            }
            elmTractionPrescribed.addChild(elmBemNodeTractionPrescribed);
          }
        }
        if (existsTractionPrescribed) {
          elmElement.addChild(elmTractionPrescribed);
        }

        // Creating element "ElmDegenerations"
        OMElement elmElmDegenerations = fac.createOMElement("ElmDegenerations", Persistence.getOmNs());
        elmElmDegenerations.addChild(fac.createOMText(elm.getDegenerations().get(0).getOriginalLabel()));
        elmElement.addChild(elmElmDegenerations);
      }
      // End of creating elements "Element"

    } catch (Exception e) {
      System.out.println("Error fill file from elements input data!");
    }
  }
  
  /**
   * This Method fill a xml file with model attributes data.
   */
  public void fillFileFromLocalizationAnalysis() {
    
    OMFactory fac = Persistence.getFac();

    
    try {
      // Creating element "Localization Analysis"
      if (this.getDiscreteModel().getLocalizationDataManager() != null) {
        OMElement elmLocalizationAnalysis = fac.createOMElement("LocalizationAnalysis", Persistence.getOmNs());
        elmLocalizationAnalysis.addChild(fac.createOMText(String.valueOf(this.getDiscreteModel().getLocalizationDataManager().isActive())));
        elmDiscreteModel.addChild(elmLocalizationAnalysis);
      }
    } catch (Exception e) {
      System.out.println("Error fill file from model atributes");
    }
  }
  
  /**
   * Fill the XML file using the analysis output data.
   */
  public void fillFileFromOutputData() {

    //Fill the <Solution>
    this.fillFileFromSolution();

    //Fill the <GeometricModel>
    this.setGeometricModels(this.discreteModel.getDomainTopologies());
    this.fillFileFromGeometricModel();

    //Setting the data format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);

    //Axiom factory
    OMFactory fac = Persistence.getFac();

    //Initialization of the child for the discrete model
    this.elmDiscreteModel = fac.createOMElement("DiscreteModel", Persistence.getOmNs());
    elmDiscreteModel.addAttribute("model", this.discreteModel.getClass().getSimpleName(), null);
    Persistence.getRoot().addChild(elmDiscreteModel);

    //Fill the <DiscreteModelParameters>
    this.fillFileFromDiscreteModelParameters();

    //Fill the <ProblemDriver>
    this.fillFileFromProblemDriver();

    //Fill the <GlobalAnalysisModel>
    this.fillFileFromGlobalAnalysisModel();

    //Fill the <MaterialList>
    this.fillFileFromMaterial();

    //Fill the <DegenerationList>
    this.fillFileFromDegenerations();

    //Fill the <FacesAttributes>
    this.fillFileFromAttributesOnGeometry();

    //Fill the <NodesList>
    this.fillFileFromNodesOutputData();

    //Fill the <IntegrationDomainsList>
    this.fillFileFromIntegrationDomainsOutputData();

    //Fill the <RestraintList>
    this.fillFileFromRestraints();

    //Fill the <LoadingList>
    this.fillFileFromLoadings();

    //Fill the <ScalarFunctions>
    this.fillFileFromScalarFunctions();

    //Fill the <LoadCombinations>
    this.fillFileFromLoadCombinations();

    //Setting the output
    Persistence.setDocOutput(Persistence.getRoot());

  }

  /**
   * Fill the nodes list using the analysis output data.
   */
  public void fillFileFromNodesOutputData() {

    try {
      // Creating formator
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      // All the objects which will be serializes are referenced here
      Node node;
      OMFactory fac = Persistence.getFac();

      // ***NODES TREE***

      // Creating element "NodeList"
      OMElement elmNodeList = Persistence.getFac().createOMElement("NodeList", Persistence.getOmNs());
      this.elmDiscreteModel.addChild(elmNodeList);

      // Creating elements "Node"
      ListIterator<Node> nodes = this.discreteModel.getNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();

        int numberOfDegreesOfFreedom = node.getNumberOfDegreesOfFreedom();

        ArrayList<Integer> positionsOfInterest = new ArrayList<Integer>();
        for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
          positionsOfInterest.add(i);
        }

        OMElement elmNode = fac.createOMElement("Node", Persistence.getOmNs());
        elmNode.addAttribute("label", "" + node.getLabel(), null);
        elmNodeList.addChild(elmNode);

        // Creating elements "Coord"
        OMElement elmCoord = fac.createOMElement("Coord", Persistence.getOmNs());
        fmt.applyPattern("###0.000000"); // rps
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getX()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getY()))));
        elmCoord.addChild(fac.createOMText(" "));
        elmCoord.addChild(fac.createOMText(String.valueOf(fmt.format(node.getPoint().getZ()))));
        elmNode.addChild(elmCoord);

        //Creating the element <Vertex>
        if (node instanceof MeshfreeNode) {
          OMElement elmVertex = fac.createOMElement("Vertex", Persistence.getOmNs());
          elmVertex.addChild(fac.createOMText(((MeshfreeNode) node).getVertex().getId()));
          elmNode.addChild(elmVertex);
        }

        // Creating element "NodeValues"
        OMElement elmNodeValues = fac.createOMElement("NodeValues", Persistence.getOmNs());
        elmNode.addChild(elmNodeValues);

        // Creating elements "Labels"
        if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
          OMElement elmLabels = fac.createOMElement("DOFLabels", Persistence.getOmNs());
          StringPointValues spvDofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
          positionsOfInterest.clear();
          for (int i = 0; i < spvDofLabels.getSize(); i++) {
            if (!spvDofLabels.getPointValue(i).contains("DiscontinuityByGFEM") || !spvDofLabels.getPointValue(i).contains("crackGrowthByGFEM")) {
              positionsOfInterest.add(i);
            }
          }
          numberOfDegreesOfFreedom = positionsOfInterest.size();
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmLabels.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmLabels.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmLabels);
        }

        // Creating elements "Restraints"
        if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
          OMElement elmRestraints = fac.createOMElement("Restraints", Persistence.getOmNs());
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmRestraints.addChild(fac.createOMText(String.valueOf(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(positionsOfInterest.get(i)))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmRestraints.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmRestraints);
        }

        // Creating element "Stiffness"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          OMElement elmMySpring = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientCLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMySpring.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMySpring.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMySpring);
        }

        // Creating element "Mass"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          OMElement elmMyMass = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientALabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyMass.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyMass.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyMass);
        }

        // Creating element "Damping"
        if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          OMElement elmMyDamping = fac.createOMElement(this.discreteModel.getProblemDriver().getCoefficientBLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmMyDamping.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmMyDamping.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmMyDamping);
        }

        // Creating elements "PreDisplacement"
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          OMElement elmPreDisplacements = fac.createOMElement("Pre" + this.discreteModel.getProblemDriver().getStateVariableLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreDisplacements.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreDisplacements.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreDisplacements);
        }

        // Creating elements "PreVelocities"
        if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          OMElement elmPreVelocities = fac.createOMElement("Pre" + this.discreteModel.getProblemDriver().getDerivedStateVariableLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.00000E00");
          for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
            elmPreVelocities.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue(positionsOfInterest.get(i))))));
            if (i != numberOfDegreesOfFreedom - 1) {
              elmPreVelocities.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmPreVelocities);
        }

        // Creating elements "EnrichmentType"
        if (node.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          OMElement elmEnrichmentType = fac.createOMElement("EnrichmentType", Persistence.getOmNs());
          ArrayList<EnrichmentType> enrich = node.getArrayNodeValues(Node.ENRICHMENT_TYPE);
          ArrayList<EnrichmentType> auxEnrich = new ArrayList<EnrichmentType>();
          for (int i = 0; i < enrich.size(); i++) {
            if (!(enrich.get(i) instanceof DiscontinuousEnrichment)) {
              auxEnrich.add(enrich.get(i));
            }
          }
          for (int i = 0; i < auxEnrich.size(); i++) {
            elmEnrichmentType.addChild(fac.createOMText(String.valueOf(auxEnrich.get(i).getLabel())));
            if (i != auxEnrich.size() - 1) {
              elmEnrichmentType.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmEnrichmentType);
        }

        // Creating elements "ScalingFactor"
        if (node.nodeValuesContainsKey(Node.SCALING_FACTOR)) {
          OMElement elmScalingFactor = fac.createOMElement("ScalingFactor", Persistence.getOmNs());
          fmt.applyPattern("0.0000000000000000E00");
          DoublePointValues scalingFactor = (DoublePointValues) node.getNodeValues(Node.SCALING_FACTOR);
          for (int i = 0; i < scalingFactor.getSize(); i++) {
            elmScalingFactor.addChild(fac.createOMText(String.valueOf(fmt.format(scalingFactor.getDoublePointValue(i)))));
            if (i != scalingFactor.getSize() - 1) {
              elmScalingFactor.addChild(fac.createOMText(" "));
            }
          }
          elmNodeValues.addChild(elmScalingFactor);
        }

        //Creating the <Displacements> element
        if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {

          OMElement elmStateVariable = fac.createOMElement(this.discreteModel
              .getProblemDriver().getStateVariableLabel(), Persistence.getOmNs());
          fmt.applyPattern("0.000000000E00");
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            elmStateVariable.addChild(fac.createOMText(String.valueOf(fmt.format(node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)))));
            if (i != node.getNumberOfDegreesOfFreedom() - 1) {
              elmStateVariable.addChild(fac.createOMText(" "));
            }
          }

          elmNodeValues.addChild(elmStateVariable);
        } //End of <Displacements>

      } // End of creating element "Node"

      //      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from nodes output data!");
    }

  }

  /**
   * Fill the integration domains list using the analysis output data.
   */
  public void fillFileFromIntegrationDomainsOutputData() {

  }

  /**
   * Fill the csv files representing the model input data.
   */
  public void fillCsvFilesFromInputData() {

    System.out.println("----------------------------------------------------");
    System.out.println("Fill the csv files of the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    //Fill the nodes list
    this.fillCsvNodesListFromInputData();

    //Fill the elements (background mesh) list
    this.fillCsvTriangulationFromInputData();

    //Fill the integration cells vertices list
    this.fillCsvIntegrationCellsVerticesListFromInputData();
    
    //Fill the integration domains list
    this.fillCsvIntegrationDomainsListFromInputData();
    
    //Fill the finite elements list
    this.fillCsvFiniteElementsListFromInputData();

    //Fill the geometric boundary
    this.fillCsvBoundary();

    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");


  }
  
  public void fillVtkFilesFromInputData() {

    System.out.println("----------------------------------------------------");
    System.out.println("Fill the csv files of the discrete model");
    System.out.println("----------------------------------------------------");
    final long startTimeTot = System.currentTimeMillis();

    this.vtkWriter = new VtkWriter(this.csvPath, this.csvBaseFileName);
    this.vtkWriter.SetNodesList(this.discreteModel.getNodesList());
    this.vtkWriter.SetVerticesList(this.discreteModel.getIntegrationCellsVertices());
    this.vtkWriter.setIntegrationDomainsList(this.discreteModel.getIntegrationDomains());
//    this.vtkWriter.setFiniteElementsList(this.discreteModel.getElementsList());
    this.vtkWriter.setBackgroundCellsList(this.discreteModel.getDomainTopologies());
    
    this.vtkWriter.fillVtkIntegrationDomainsListFromInputData();
    this.vtkWriter.fillVtkBackgroundCellsListFromInputData();

    final long endTimeTot = System.currentTimeMillis();
    System.out.println("OPERATION SUCCEEDED");
    System.out.println("Total time:");
    System.out.println(endTimeTot - startTimeTot + " ms");
    System.out.println("----------------------------------------------------");
  }

  /**
   * Fill a csv file containing the nodes of the model.
   */
  public void fillCsvNodesListFromInputData() {

    try { 

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Creates the nodes list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-nodeslist.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      //Setting the header of the file
      String header = "";
      header += "node" + this.COMMA_DELIMITER;
      header += "x" + this.COMMA_DELIMITER;
      header += "y" + this.COMMA_DELIMITER;
      header += "z" + this.COMMA_DELIMITER;

      StringPointValues spv = this.getDiscreteModel().getGlobalAnalysisModel().getDofLabels();
      ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
      while (dofsLabelsList.hasNext()) {
        header += dofsLabelsList.next() + this.COMMA_DELIMITER;
      }
      header = header.substring(0, header.length() - 1);
      header += this.NEW_LINE_SEPARATOR;

      //Append the header
      fileWriter.append(header);

      //Loop over the nodes
      ListIterator<Node> nodesList = this.discreteModel.getNodesList().listIterator();
      while (nodesList.hasNext()) {
        //This node
        Node node = nodesList.next();

        //The node name
        fileWriter.append(node.getLabel());
        fileWriter.append(this.COMMA_DELIMITER);

        //Reading the coordinates
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getX())));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getY())));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getZ())));
        fileWriter.append(this.COMMA_DELIMITER);

        //Reading the restraints
        BooleanPointValues bpv = (BooleanPointValues) node.getNodeValues(Node.RESTRAINTS);
        ArrayList<Boolean> bpvs = bpv.getBooleanPointValue();
        for (int i = 0; i < bpvs.size() - 1; i++) {
          fileWriter.append(String.valueOf(bpvs.get(i)));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        fileWriter.append(String.valueOf(bpvs.get(bpvs.size() - 1)));
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } //End of loop over the nodes

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }
  }

  /**
   * Fill a csv file containing the list of triangular background cells.
   */
  public void fillCsvTriangulationFromInputData() {

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Creates the background cells list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-triangulation.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      //Setting the header of the file
      String header = "";
      header += "label" + this.COMMA_DELIMITER;
      header += "n1" + this.COMMA_DELIMITER;
      header += "n1" + this.COMMA_DELIMITER;
      header += "n3" + this.NEW_LINE_SEPARATOR;

      //Appending the header
      fileWriter.append(header);
      
      //Loop over the faces of the triangulation
      for (Face face : this.discreteModel.getDomainTopologies().get("1").getFacesList()) {
        //The label of the face
          fileWriter.append(face.getId());
          fileWriter.append(this.COMMA_DELIMITER);
          
          ListIterator<Vertex> vertices = face.getVertices().listIterator();
          while (vertices.hasNext()) {
            Vertex vertex = vertices.next();
            Node node = (Node) vertex.getValues().get(MeshfreeModel.NODE);
            fileWriter.append(node.getLabel());
            if (vertices.hasNext()) {
              fileWriter.append(this.COMMA_DELIMITER);
            } else {
              fileWriter.append(this.NEW_LINE_SEPARATOR);
            }
          }
          
      }
//      
//
//      //Auxiliary variables
//      Loop loop;
//      Face face;
//      HalfEdge hed;
//      IPoint3d vertex;
//
//      //Loop over the faces of the triangulation
//      ListIterator<Face> faces = this.discreteModel.getDomainTopology().getFacesList().listIterator();
//      while (faces.hasNext()) {
//        //This face
//        face = faces.next();
//
//        //The label of the face
//        fileWriter.append(face.getId());
//        fileWriter.append(this.COMMA_DELIMITER);
//
//        //The first loop of this face
//        loop = face.getLoopList().getFirst();
//
//        //Cycle over the half-edges of this loop
//        List<HalfEdge> heds = loop.getHalfEdgeList();
//        for (int i = 0; i < heds.size() - 1; i++) {
//          hed = heds.get(i);
//
//          //Reading the vertex of this half-edge
//          vertex = (IPoint3d) hed.getVertex().getValues().get(MeshfreeModel.NODE);
//
//          //Persisting the vertex coordinates
//          fileWriter.append(String.valueOf(fmt.format(vertex.getX())));
//          fileWriter.append(this.COMMA_DELIMITER);
//          fileWriter.append(String.valueOf(fmt.format(vertex.getY())));
//          fileWriter.append(this.COMMA_DELIMITER);
//          fileWriter.append(String.valueOf(fmt.format(vertex.getZ())));
//          fileWriter.append(this.COMMA_DELIMITER);
//
//        } //End loop over the half-edges/vertices
//
//        //Reading the last vertex
//        hed = heds.get(heds.size() - 1);
//
//        //Reading the vertex of this half-edge
//        vertex = hed.getVertex().getCoords();
//
//        //Persisting the vertex coordinates
//        fileWriter.append(String.valueOf(fmt.format(vertex.getX())));
//        fileWriter.append(this.COMMA_DELIMITER);
//        fileWriter.append(String.valueOf(fmt.format(vertex.getY())));
//        fileWriter.append(this.COMMA_DELIMITER);
//        fileWriter.append(String.valueOf(fmt.format(vertex.getZ())));
//        fileWriter.append(this.NEW_LINE_SEPARATOR);
//
//      } //End loop over the faces

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  public void fillCsvIntegrationCellsVerticesListFromInputData() {
    try {

        DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.00000000000000E00");

        //Creates the background cells list file
        File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-integrationcellsvertices.csv");

        //Setting the file writer 
        FileWriter fileWriter = new FileWriter(file, false);

        //Setting the header of the file
        String header = "";
        header += "Vertex" + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.NEW_LINE_SEPARATOR;

        //Append the header
        fileWriter.append(header);

        for (IntegrationCellVertex vertex : this.getDiscreteModel().getIntegrationCellsVertices()) {
          fileWriter.append(vertex.getLabel());
            fileWriter.append(this.COMMA_DELIMITER);
            
            fileWriter.append(String.valueOf(fmt.format(vertex.getPoint().getX())));
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append(String.valueOf(fmt.format(vertex.getPoint().getY())));
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append(String.valueOf(fmt.format(vertex.getPoint().getZ())));
            fileWriter.append(this.NEW_LINE_SEPARATOR);
        }

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
  }
  
  /**
   * Fill a csv file containing the list of integration domains.
   */
  public void fillCsvIntegrationDomainsListFromInputData() {

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Creates the background cells list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-integrationdomains.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      //Setting the header of the file
      String header = "";
      header += "integrationdomain" + this.COMMA_DELIMITER;
      if (this.discreteModel instanceof SmoothedPimMeshfreeModel) {
        header += "SmoothingArea" + this.COMMA_DELIMITER;
      }
      header += "cellsnumber" + this.COMMA_DELIMITER;
      header += "integrationcell" + this.COMMA_DELIMITER;
      header += "pointsnumber" + this.COMMA_DELIMITER;

      //Set the number of cells and number of points depending on the model
      if (this.discreteModel instanceof SmoothedPimMeshfreeModel) {
        if (this.discreteModel.getGlobalAnalysisModel().getDominion() == 2) {
          //Set two points for each cell
          header += "v1" + this.COMMA_DELIMITER;
          header += "v2" + this.COMMA_DELIMITER;
          header += "nx" + this.COMMA_DELIMITER;
          header += "ny" + this.NEW_LINE_SEPARATOR;
        }
      } else {
        if (this.getDiscreteModel().getIntegrationDomains().get(0).getIntegrationCells().get(0).getIncidence().size() == 3) {
          //Set three points for each cell
          header += "v1" + this.COMMA_DELIMITER;
          header += "v2" + this.COMMA_DELIMITER;
          header += "v3" + this.NEW_LINE_SEPARATOR;
        }
      }

      //Append the header
      fileWriter.append(header);

      //Auxiliary variables
      String intDomLabel;
      IntegrationDomain intDom;
      IntegrationCell intCell;
      IPoint3d point;
      int cellsNumber;
      int pointsNumber;

      //Loop over the integration domains
      ListIterator<IntegrationDomain> intDoms = this.discreteModel.getIntegrationDomains().listIterator();
      while (intDoms.hasNext()) {
        //This integration domain
        intDom = intDoms.next();

        //The label of this integration domain
        intDomLabel = intDom.getLabel();

        //The number of cells of this integration domain
        cellsNumber = intDom.getIntegrationCells().size();

        //Loop over the integration cells
        ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
        while (intCells.hasNext()) {
          //This integration cell
          intCell = intCells.next();

          //Appending the integration domain label
          fileWriter.append(intDomLabel);
          fileWriter.append(this.COMMA_DELIMITER);

          //The area of the smoothing domain
          if (this.discreteModel instanceof SmoothedPimMeshfreeModel) {
            fileWriter.append(String.valueOf(fmt.format(((SmoothingDomain) intDom).getValues().get(SmoothingDomain.SMOOTHING_AREA))));
            fileWriter.append(this.COMMA_DELIMITER);
          }

          //Appending the number of integration cells of this integration domain
          fileWriter.append(String.valueOf(cellsNumber));
          fileWriter.append(this.COMMA_DELIMITER);

          //Appending the integration cell label
          fileWriter.append(intCell.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);

          //Appending the number of points of this cell
          pointsNumber = intCell.getIncidence().size();
          fileWriter.append(String.valueOf(pointsNumber));
          fileWriter.append(this.COMMA_DELIMITER);

          //Loop over the vertices of this integration cell
          for (IntegrationCellVertex vertex : intCell.getIncidence()) {
            fileWriter.append(vertex.getLabel());
            fileWriter.append(this.COMMA_DELIMITER);
          }

          //Appending the outward normal
          if (this.discreteModel instanceof SmoothedPimMeshfreeModel) {
            if (this.discreteModel.getGlobalAnalysisModel().getDominion() == 2) {
              double[] outwardNormal = (double[]) intCell.getValues().get(IntegrationCell.OUTWARD_NORMAL);
              fileWriter.append(String.valueOf(fmt.format(outwardNormal[0])));
              fileWriter.append(this.COMMA_DELIMITER);
              fileWriter.append(String.valueOf(fmt.format(outwardNormal[1])));
              fileWriter.append(this.NEW_LINE_SEPARATOR);
            }
          } else {
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          }

        } //End loop over the integration cells
      } //End loop over the integration domains

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  
  /**
   * Fill a csv file containing the list of integration domains.
   */
  public void fillCsvFiniteElementsListFromInputData() {

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Creates the file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-finiteelements.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      //Setting the header of the file
      String header = "";
      header += "element" + this.COMMA_DELIMITER;
      header += "number_of_nodes" + this.COMMA_DELIMITER;
      header += "incidence" + this.NEW_LINE_SEPARATOR;

      //Append the header
      fileWriter.append(header);

      //Loop over the elements
      for (Element element : this.discreteModel.getElementsList()) {
        fileWriter.append(element.getLabel());
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(element.getIncidence().size()));
        fileWriter.append(this.COMMA_DELIMITER);
        String incidence = "";
        for (Node node : element.getIncidence()) {
          incidence += node.getLabel() + " ";
        }
        fileWriter.append(incidence);
        fileWriter.append(this.NEW_LINE_SEPARATOR);
      }

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * Fill the csv file containing the boundary of the model.
   */
  public void fillCsvBoundary() {

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Creates the boundary file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-boundary.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      //Setting the header
      String header = "";
      header += "x1" + this.COMMA_DELIMITER;
      header += "y1" + this.COMMA_DELIMITER;
      header += "z1" + this.COMMA_DELIMITER;
      header += "x2" + this.COMMA_DELIMITER;
      header += "y2" + this.COMMA_DELIMITER;
      header += "z2" + this.NEW_LINE_SEPARATOR;

      //Appending the header
      fileWriter.append(header);

      //Auxiliary variables
      Edge edge;
      IPoint3d p1;
      IPoint3d p2;

      ListIterator<Edge> edges = null;
      //Loop over the edges
      if (this.discreteModel instanceof CoupledSmoothedPimMeshfreeFemModel) {
        edges = ((CoupledSmoothedPimMeshfreeFemModel) this.discreteModel).getFemHeds().getEdgesList().listIterator();
      } else {
        edges = this.discreteModel.getDomainTopologies().get("1").getEdgesList().listIterator();
      }
      
      while (edges.hasNext()) {
        //The current edge
        edge = edges.next();

        //Checking if the edge is on the boundary
        if (edge.isOuter()) {
          //Reading the vertices of the edge
          p1 = edge.getVStart().getCoords();
          p2 = edge.getVEnd().getCoords();

          //Appending the points coordinates
          fileWriter.append(String.valueOf(fmt.format(p1.getX())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(p1.getY())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(p1.getZ())));
          fileWriter.append(this.COMMA_DELIMITER);

          fileWriter.append(String.valueOf(fmt.format(p2.getX())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(p2.getY())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(p2.getZ())));
          fileWriter.append(this.NEW_LINE_SEPARATOR);

        }
      } //End loop on the edges

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * Fill the csv file with the nodes output data.
   */
  public void fillCsvNodesListFromOutputData() {

    FileWriter fileWriter;

    if (this.csvNodesOutputFile == null) {
      //If it doesn't exist, ceate a new file
      this.csvNodesOutputFile = new File(this.csvPath + File.separator + this.csvBaseFileName + "-nodesresults.csv");

      try {

        //Initialization of the file writer
        fileWriter = new FileWriter(this.csvNodesOutputFile);

        //Setting the header of the file
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        header += "node" + this.COMMA_DELIMITER;
//        header += "x" + this.COMMA_DELIMITER;
//        header += "y" + this.COMMA_DELIMITER;
//        header += "z" + this.COMMA_DELIMITER;

        StringPointValues spv = this.getDiscreteModel().getGlobalAnalysisModel().getDofLabels();
        ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
        while (dofsLabelsList.hasNext()) {
          header += dofsLabelsList.next() + this.COMMA_DELIMITER;
        }
        //Phase Field
        if (this.getDiscreteModel().getGlobalAnalysisModel() instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || this.getDiscreteModel().getGlobalAnalysisModel() instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModelMeshfree) this.getDiscreteModel().getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          header += additionalDofLabel + this.COMMA_DELIMITER;
        }
        header = header.substring(0, header.length() - 1);
        header += this.NEW_LINE_SEPARATOR;

        //Append the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }

    } //End of existence check

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Setting the file writer 
      fileWriter = new FileWriter(this.csvNodesOutputFile, true);

      //Auxiliary variables
      Node node;
      String step = "0";
      String loadFactor = "1";

      //Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal()));
      }

      //Loop over the nodes
      ListIterator<Node> nodesList = this.discreteModel.getNodesList().listIterator();
      while (nodesList.hasNext()) {
        //This node
        node = nodesList.next();

        //Appending the step
        fileWriter.append(step);
        fileWriter.append(this.COMMA_DELIMITER);

        //Appending the load factor
        fileWriter.append(loadFactor);
        fileWriter.append(this.COMMA_DELIMITER);

        //The node name
        fileWriter.append(node.getLabel());
        fileWriter.append(this.COMMA_DELIMITER);

        //Reading the coordinates
//        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getX())));
//        fileWriter.append(this.COMMA_DELIMITER);
//        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getY())));
//        fileWriter.append(this.COMMA_DELIMITER);
//        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getZ())));
//        fileWriter.append(this.COMMA_DELIMITER);

        //Reading the state variables
        ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        for (int i = 0; i < stateVariables.size(); i++) {
          fileWriter.append(String.valueOf(fmt.format(stateVariables.get(i))));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        
        //Phase Field
        if ((this.getDiscreteModel().getGlobalAnalysisModel() instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree) || (this.getDiscreteModel().getGlobalAnalysisModel() instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree)) {
          double addStateVariables = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
          fileWriter.append(String.valueOf(fmt.format(addStateVariables)));
        }
        //Appending the last value
        //fileWriter.append(String.valueOf(fmt.format(stateVariables.get(stateVariables.size() - 1))));
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } //End loop over the nodes

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  
  public void fillCsvStepsInfo() {
    FileWriter fileWriter;

      if (this.csvStepsInfoFile == null) {
        //If it doesn't exist, ceate a new file
        this.csvStepsInfoFile = new File(this.csvPath + File.separator + this.csvBaseFileName + "-stepsinfo.csv");

        try {

          //Initialization of the file writer
          fileWriter = new FileWriter(this.csvStepsInfoFile);

          //Setting the header of the file
          String header = "";
          header += "step" + this.COMMA_DELIMITER;
          header += "iterations" + this.COMMA_DELIMITER;
          header += "load-factor" + this.COMMA_DELIMITER;
          header += "error" + this.NEW_LINE_SEPARATOR;

          //Append the header
          fileWriter.append(header);

          fileWriter.flush();
          fileWriter.close();

        } catch (Exception e) {
          // TODO: handle exception
        }

      } //End of existence check

      try {
        
        DecimalFormat fmt = new DecimalFormat();
          DecimalFormatSymbols fsym = new DecimalFormatSymbols();
          fsym.setDecimalSeparator('.');
          fmt.setDecimalFormatSymbols(fsym);
          fmt.applyPattern("0.00000000000000E00");

        //Setting the file writer 
        fileWriter = new FileWriter(this.csvStepsInfoFile, true);

        int step = ((StaticEquilibriumPath) this.getSolution()).getCurrentStep();
        
        int iteration = 1;
        if (this.getDiscreteModel().getGlobalAnalysisModel() instanceof PlaneStressPhaseFieldStaggeredSolverMeshfree || this.getDiscreteModel().getGlobalAnalysisModel() instanceof PlaneStrainPhaseFieldStaggeredSolverMeshfree) {
          iteration = ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) ((StaticEquilibriumPath) this.getSolution()).getStep()).
              getCurrentGlobalIteration();
        } else {
          iteration = ((StaticEquilibriumPath) this.getSolution()).getStep().getCurrentIteration();
        }
        
        double loadFactor = ((StaticEquilibriumPath) this.getSolution()).getStep().
            getLoadFactorTotal();
        double error = ((StaticEquilibriumPath) this.getSolution()).getStep().
            getCurrentError();
        
        fileWriter.append(String.valueOf(step));
        fileWriter.append(this.COMMA_DELIMITER);

        fileWriter.append(String.valueOf(iteration));
        fileWriter.append(this.COMMA_DELIMITER);
        
        fileWriter.append(String.valueOf(fmt.format(loadFactor)));
        fileWriter.append(this.COMMA_DELIMITER);
        
        fileWriter.append(String.valueOf(fmt.format(error)));
        fileWriter.append(this.NEW_LINE_SEPARATOR);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
  }

  public void fillCsvIntegrationPointsListFromOutputData() {

    FileWriter fileWriter;

    if (this.csvIntPointsOutputFile == null) {
      //If it doesn't exist, create a new file and set its header
      this.csvIntPointsOutputFile = new File(this.csvPath + File.separator + this.csvBaseFileName + "-integrationpointsresults.csv");

      try {

        //Initialization of the file writer
        fileWriter = new FileWriter(this.csvIntPointsOutputFile);

        //Setting the header
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        if (this.discreteModel instanceof SmoothedPimMeshfreeModel) {
          header += "SmoothingDomain" + this.COMMA_DELIMITER;
          header += "SmoothingArea" + this.COMMA_DELIMITER;
        }
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        String[] spv;
        spv = this.discreteModel.getGlobalAnalysisModel().getInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }

        spv = this.discreteModel.getGlobalAnalysisModel().getDualInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }

        header += "Constitutive variables labels" + this.COMMA_DELIMITER;
        header += "Constitutive variables values" + this.NEW_LINE_SEPARATOR;

        //      header += "D" + this.COMMA_DELIMITER;
        //      header += "1/H" + this.COMMA_DELIMITER;
        //      header += "eq_strain"  + this.NEW_LINE_SEPARATOR;

        //Appending the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
    } //End of existence check

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Setting the file writer 
      fileWriter = new FileWriter(this.csvIntPointsOutputFile, true);

      //Auxiliary variables
      IntegrationDomain intDom;
      IntegrationCell intCell;
      Degeneration dg;
      String step = "0";
      String constVarLabels = "";
      String constVarValues = "";
      String loadFactor = "";

      //Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal()));
      }

      //Loop over the integration domains
      ListIterator<IntegrationDomain> intDoms = this.discreteModel.getIntegrationDomains().listIterator();
      while (intDoms.hasNext()) {
        //This integration domain
        intDom = intDoms.next();

        if (!(intDom instanceof SmoothingDomain)) {

          //The loop over the integration cells
          ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
          while (intCells.hasNext()) {
            //This integration cell
            intCell = intCells.next();

            //The loop over the integration points
            ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
            while (dgs.hasNext()) {
              //This integration point
              dg = dgs.next();

              //Appending the step
              fileWriter.append(step);
              fileWriter.append(COMMA_DELIMITER);

              //Appending the load factor
              fileWriter.append(loadFactor);
              fileWriter.append(this.COMMA_DELIMITER);

              //Appending the coordinates
              fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getX())));
              fileWriter.append(this.COMMA_DELIMITER);
              fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getY())));
              fileWriter.append(this.COMMA_DELIMITER);
              fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getZ())));
              fileWriter.append(this.COMMA_DELIMITER);

              //Appending the internal and dual-internal variables

              //              if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {
              //                IVector defVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
              //
              //                //Appending the components
              //                for (int i = 0; i < defVector.getSize(); i++) {
              //                  fileWriter.append(String.valueOf(fmt.format(defVector.getElement(i))));
              //                  fileWriter.append(COMMA_DELIMITER);
              //                }
              //
              //                IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
              //
              //                //Appending the components
              //                for (int i = 0; i < stressVector.getSize(); i++) {
              //                  fileWriter.append(String.valueOf(fmt.format(stressVector.getElement(i))));
              //                  fileWriter.append(COMMA_DELIMITER);
              //                }
              //
              //              } else {
              //                //Appending the internal variables
              //                IVector intVar = intDom.getPointInternalVariables(dg, intCell);
              //                //              IVector defVector = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
              //                for (int i = 0; i < intVar.getSize(); i++) {
              //                  fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
              //                  fileWriter.append(COMMA_DELIMITER);
              //                }
              //
              //                //Appending the dual internal variables
              //                IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
              //                //              IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
              //                for (int i = 0; i < dualIntVar.getSize(); i++) {
              //                  fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
              //                  fileWriter.append(COMMA_DELIMITER);
              //                }
              //
              //              }
              //Appending the internal variables
              IVector intVar = intDom.getPointInternalVariables(dg, intCell);
              //              IVector defVector = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
              for (int i = 0; i < intVar.getSize(); i++) {
                fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
                fileWriter.append(COMMA_DELIMITER);
              }

              //Appending the dual internal variables
              // Verificar
              IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
//              IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
              //IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
              
              for (int i = 0; i < dualIntVar.getSize(); i++) {
                fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
                fileWriter.append(COMMA_DELIMITER);
              }

              //Appending the constitutive variables
              if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

                //The constitutive variables labels
                String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
                //Setting the field "Constitutive variables labels"
                constVarLabels = "";
                for (int i = 0; i < cvLabels.length; i++) {
                  constVarLabels += cvLabels[i] + " ";
                }
                constVarLabels = constVarLabels.trim();

                //Appending the labels
                fileWriter.append(constVarLabels);
                fileWriter.append(this.COMMA_DELIMITER);

                //The constitutive variables
                constVarValues = "";
                for (int i = 0; i < cvLabels.length; i++) {
                  double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
                  constVarValues += fmt.format(value) + " ";
                }
                fileWriter.append(constVarValues);
                fileWriter.append(this.NEW_LINE_SEPARATOR);

              } else {
                fileWriter.append("none");
                fileWriter.append(this.COMMA_DELIMITER);
                fileWriter.append("none");
                fileWriter.append(this.NEW_LINE_SEPARATOR);
              }

            } //End loop over the integration points
          } //End loop over the integration cells
        } else {

          dg = ((SmoothingDomain) intDom).getDg();

          //Appending the step
          fileWriter.append(step);
          fileWriter.append(this.COMMA_DELIMITER);

          //Appending the load factor
          fileWriter.append(loadFactor);
          fileWriter.append(this.COMMA_DELIMITER);

          fileWriter.append(intDom.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);

          fileWriter.append(String.valueOf(fmt.format(intDom.getValues().get(SmoothingDomain.SMOOTHING_AREA))));
          fileWriter.append(this.COMMA_DELIMITER);

          //Appending the coordinates
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getX())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getY())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getZ())));
          fileWriter.append(this.COMMA_DELIMITER);

          //Appending the internal and dual-internal variables
          //          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {
          //            IVector defVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
          //
          //            //Appending the components
          //            for (int i = 0; i < defVector.getSize(); i++) {
          //              fileWriter.append(String.valueOf(fmt.format(defVector.getElement(i))));
          //              fileWriter.append(COMMA_DELIMITER);
          //            }
          //
          //            IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
          //
          //            //Appending the components
          //            for (int i = 0; i < stressVector.getSize(); i++) {
          //              fileWriter.append(String.valueOf(fmt.format(stressVector.getElement(i))));
          //              fileWriter.append(COMMA_DELIMITER);
          //            }
          //
          //          } else {
          //            //Appending the internal variables
          //            IVector intVar = ((SmoothingDomain) intDom).getPointInternalVariables();
          //            for (int i = 0; i < intVar.getSize(); i++) {
          //              fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
          //              fileWriter.append(COMMA_DELIMITER);
          //            }
          //
          //            //Appending the dual internal variables
          //            IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
          //            for (int i = 0; i < dualIntVar.getSize(); i++) {
          //              fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
          //              fileWriter.append(COMMA_DELIMITER);
          //            }
          //
          //          }

          //Appending the internal variables
          IVector intVar;
          
          if (((SmoothingDomain) intDom).getAnalysisModel() instanceof PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain) {
            intVar = ((SmoothingDomain) intDom).getGreenLagrangeStrainTensor();
          } else {
            intVar = ((SmoothingDomain) intDom).getPointInternalVariables();
          }
          for (int i = 0; i < intVar.getSize(); i++) {
            fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
            fileWriter.append(COMMA_DELIMITER);
          }

          //Appending the dual internal variables
          // Verificar
          IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
          //IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
          for (int i = 0; i < dualIntVar.getSize(); i++) {
            fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
            fileWriter.append(COMMA_DELIMITER);
          }

          //Appending the constitutive variables
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            //The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            //Setting the field "Constitutive variables labels"
            constVarLabels = "";
            for (int i = 0; i < cvLabels.length; i++) {
              constVarLabels += cvLabels[i] + " ";
            }
            constVarLabels = constVarLabels.trim();

            //Appending the labels
            fileWriter.append(constVarLabels);
            fileWriter.append(this.COMMA_DELIMITER);

            //The constitutive variables
            constVarValues = "";
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              constVarValues += fmt.format(value) + " ";
            }
            fileWriter.append(constVarValues);
            fileWriter.append(this.NEW_LINE_SEPARATOR);

          } else {
            fileWriter.append("none");
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append("none");
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          }
        } //End instance check
      } //End loop over the integration domains

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  
  public void fillCsvElementsListFromOutputData() {
    
    FileWriter fileWriter;

    if (this.csvElementsOutputFile == null) {
      //If it doesn't exist, create a new file and set its header
      this.csvElementsOutputFile = new File(this.csvPath + File.separator + this.csvBaseFileName + "-elementsresults.csv");

      try {

        //Initialization of the file writer
        fileWriter = new FileWriter(this.csvElementsOutputFile);

        //Setting the header
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        header += "element" + this.COMMA_DELIMITER;
        header += "number of i.p." + this.COMMA_DELIMITER;
        header += "i.p." + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        String[] spv;
        spv = this.discreteModel.getGlobalAnalysisModel().getInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }

        spv = this.discreteModel.getGlobalAnalysisModel().getDualInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }

        header += "Constitutive variables labels" + this.COMMA_DELIMITER;
        header += "Constitutive variables values" + this.NEW_LINE_SEPARATOR;

        //Appending the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
    } //End of existence check

    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Setting the file writer 
      fileWriter = new FileWriter(this.csvElementsOutputFile, true);

      //Auxiliary variables
      Element element;
      Degeneration dg;
      String step = "0";
      String constVarLabels = "";
      String constVarValues = "";
      String loadFactor = "";
      

      //Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal()));
      }

      //Loop over the elements
      ListIterator<Element> elements = this.discreteModel.getElementsList().listIterator();
      while (elements.hasNext()) {
        //This integration domain
        element = elements.next();
        
        //Loop over the integration points
        ListIterator<Degeneration> dgs = element.getDegenerations().listIterator();
        while (dgs.hasNext()) {
          dg = dgs.next();
          
          //Appending the step
          fileWriter.append(step);
          fileWriter.append(COMMA_DELIMITER);

          //Appending the load factor
          fileWriter.append(loadFactor);
          fileWriter.append(this.COMMA_DELIMITER);
          
          //Appending the element name
          fileWriter.append(element.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);
          
          //Appending the number of integration points
          fileWriter.append(String.valueOf(element.getDegenerations().size()));
          fileWriter.append(this.COMMA_DELIMITER);
          
          //Appending the integration point name
          fileWriter.append(dg.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);

          //Appending the coordinates
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getX())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getY())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getZ())));
          fileWriter.append(this.COMMA_DELIMITER);
          
          //Appending the internal variables
          IVector intVar = element.getPointInternalVariables(dg);
          for (int i = 0; i < intVar.getSize(); i++) {
            fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
            fileWriter.append(COMMA_DELIMITER);
          }

          //Appending the dual internal variables
          
          // Verificar
          IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
          //IVector dualIntVar = (IVector) dg.getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
          for (int i = 0; i < dualIntVar.getSize(); i++) {
            fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
            fileWriter.append(COMMA_DELIMITER);
          }

          //Appending the constitutive variables
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            //The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            //Setting the field "Constitutive variables labels"
            constVarLabels = "";
            for (int i = 0; i < cvLabels.length; i++) {
              constVarLabels += cvLabels[i] + " ";
            }
            constVarLabels = constVarLabels.trim();

            //Appending the labels
            fileWriter.append(constVarLabels);
            fileWriter.append(this.COMMA_DELIMITER);

            //The constitutive variables
            constVarValues = "";
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              constVarValues += fmt.format(value) + " ";
            }
            fileWriter.append(constVarValues);
            fileWriter.append(this.NEW_LINE_SEPARATOR);

          } else {
            fileWriter.append("none");
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append("none");
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          }
          
        }
      }

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }
    
  }

  public void fillCsvLinearSystem() {

    try {
      //Creates the background cells list file
      File file = new File(this.csvPath + File.separator + this.csvBaseFileName + "-matrix.csv");

      //Setting the file writer 
      FileWriter fileWriter = new FileWriter(file, false);

      IMatrix cuu = this.getSolution().getAssembler().getCuu();

      for (int row = 0; row < cuu.getNumRow(); row++) {
        for (int col = 0; col < cuu.getNumCol(); col++) {
          fileWriter.append(String.valueOf(cuu.getElement(row, col)));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        fileWriter.append(this.NEW_LINE_SEPARATOR);
      }

      fileWriter.flush();
      fileWriter.close();

      //Creates the background cells list file
      File file2 = new File(this.csvPath + File.separator + this.csvBaseFileName + "-vector.csv");

      //Setting the file writer 
      FileWriter fileWriter2 = new FileWriter(file2, false);

      IVector vec = this.getSolution().getAssembler().getEp();

      for (int row = 0; row < vec.getSize(); row++) {
        fileWriter2.append(String.valueOf(vec.getElement(row)));
        fileWriter2.append(this.NEW_LINE_SEPARATOR);
      }

      fileWriter2.flush();
      fileWriter2.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }

  /**
   * Fill a csv file with the data for the localization analysis.
   */
  public void fillCsvForLocalizationAnalysis() {
    //TODO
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
   * Returns the list of loadings.
   * @return the list of loadings
   */
  public ArrayList<DiscreteValues> getLoadingsList() {
    return loadingsList;
  }

  /**
   * Set the list of loadings.
   * @param loadings the loadings to set
   */
  public void setLoadingsList(ArrayList<DiscreteValues> loadings) {
    this.loadingsList = loadings;
  }

  /**
   * Returns the list of restraints.
   * @return the list of restraints
   */
  public ArrayList<DiscreteValues> getRestraintsList() {
    return restraintsList;
  }

  /**
   * Set the list of restraints.
   * @param restraints the restraints to set
   */
  public void setRestraintsList(ArrayList<DiscreteValues> restraints) {
    this.restraintsList = restraints;
  }

  @Override
  public void update(Observable o, Object arg) {
    this.init();

    //Fill csv files from output data
    this.fillCsvNodesListFromOutputData();
    this.fillCsvIntegrationPointsListFromOutputData();
    this.fillCsvElementsListFromOutputData();
    this.fillCsvForLocalizationAnalysis();
    
    //Fill vtk files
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
    } else if (this.getSolution() instanceof StaticEquilibriumPath) {
      step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
      loadFactor = String.valueOf(fmt.format(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal()));
    }
    this.vtkWriter.fillNodalResults(this.discreteModel.getNodesList(), 
        this.discreteModel.getGlobalAnalysisModel(), step);
    this.vtkWriter.fillSmoothingDomainsResults(this.discreteModel.getIntegrationDomains(), 
        this.discreteModel.getGlobalAnalysisModel(), step);
    
    this.fillCsvStepsInfo();
    //this.fillCsvLinearSystem();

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

  /**
   * Initialize this persistence.
   */
  public void init() {
    // creating the axiom factory
    Persistence.setFac(OMAbstractFactory.getOMFactory());
    // creating a namespace
    Persistence.setOmNs(Persistence.getFac().createOMNamespace("http://www.dees.ufmg.br", ""));
    // Creating root element "Insane"
    Persistence.setRoot(Persistence.getFac().createOMElement("Insane", Persistence.getOmNs()));
    Persistence.getRoot().declareNamespace(Persistence.getOmNs());
    Persistence.getRoot().declareNamespace("http://www.w3.org/2001/XMLSchema-instance", "xsi");
    Persistence.getRoot().addAttribute("xsi:schemaLocation", "http://www.dees.ufmg.br insane.xsd", null);
  }

  /**
   * @return the csvPath
   */
  public String getCsvPath() {
    return csvPath;
  }

  /**
   * @param csvPath the csvPath to set
   */
  public void setCsvPath(String csvPath) {
    this.csvPath = csvPath;
  }

  /**
   * @return the csvBaseFileName
   */
  public String getCsvBaseFileName() {
    return csvBaseFileName;
  }

  /**
   * @param csvBaseFileName the csvBaseFileName to set
   */
  public void setCsvBaseFileName(String csvBaseFileName) {
    this.csvBaseFileName = csvBaseFileName;
  }
  
  public VtkWriter getVtkWriter() {
    return this.vtkWriter;
  }
  
  public void setVtkWriter(VtkWriter vtkWriter) {
    this.vtkWriter = vtkWriter;
  }





}
