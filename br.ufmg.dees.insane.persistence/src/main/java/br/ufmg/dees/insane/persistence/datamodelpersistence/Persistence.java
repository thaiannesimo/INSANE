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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.CreateHole;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ClosestPointProjection;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ReturnMappingAlgorithm;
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
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PlaneShellThickness;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialmedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.XfemPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.BondLaw;
import br.ufmg.dees.insane.materialmedia.material.BondMaterial;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgEs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawHillerborgLs;
import br.ufmg.dees.insane.materialmedia.material.CohesiveLawXu;
import br.ufmg.dees.insane.materialmedia.material.Concrete;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.ConcreteNB1;
import br.ufmg.dees.insane.materialmedia.material.DoerrBondLaw;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.EligehausenBondLaw;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.ExponentialSoftening;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricDamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.HawkinsBondLaw;
import br.ufmg.dees.insane.materialmedia.material.LeukartRammMaterial;
import br.ufmg.dees.insane.materialmedia.material.LinearBondLaw;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.MicroplaneMaterial;
import br.ufmg.dees.insane.materialmedia.material.MomentCurvatureMaterial;
import br.ufmg.dees.insane.materialmedia.material.Ottosen;
import br.ufmg.dees.insane.materialmedia.material.PolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.StretchPolarMicroplaneDamage;
import br.ufmg.dees.insane.materialmedia.material.ThermalIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.VonMisesPhaseField;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMisesDruckerPragerMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsModifiedDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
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
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.ComputeInteractionIntegral;
import br.ufmg.dees.insane.solution.AccelerationSuperposition;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.CentralDifference;
import br.ufmg.dees.insane.solution.DisplacementSuperposition;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.DynamicNonLinearSolution;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.InfluenceLine;
import br.ufmg.dees.insane.solution.ModalSolution;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.ModeSuperposition;
import br.ufmg.dees.insane.solution.NewmarkBeta;
import br.ufmg.dees.insane.solution.NonLinearNewmarkBeta;
import br.ufmg.dees.insane.solution.NonLinearWilsonTheta;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.WilsonTheta;
import br.ufmg.dees.insane.solution.iterativestrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativestrategy.MfreeDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.MfreeGeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativestrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.WorkControl;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.step.MfreeStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.OrthogonalResidueStandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupled;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupledPressureLoad;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverPressureLoad;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolverCoupled;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonBem;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonCoupled;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphsonMls;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.solution.step.ToleranceControl;
import br.ufmg.dees.insane.util.eigenvaluesolver.InverseIteration;
import br.ufmg.dees.insane.util.eigenvaluesolver.SubspaceIteration;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;
import br.ufmg.dees.insane.util.geometry.L4Curve;
import br.ufmg.dees.insane.util.geometry.LinearCurve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.map.IHashMap;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarfunction.RampFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;
import org.apache.axiom.om.impl.builder.StAXOMBuilder;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

/**
 * A class for the persistence to or from XML files.
 * @author Lapo Gori
 * @since july 2017, last modification august 2020 (Samir Silva Saliba)
 *
 */
public abstract class Persistence extends Observable implements Observer {

  /**
   * The label of this persistence.
   */
  private String id;

  /** 
   * Creating the axiom factory. 
   */
  private static OMFactory fac;

  /**
   * Creating a name space.
   */
  private static OMNamespace omNs;

  /**
   * Creating the root element "InsanePhysicalModel".
   */
  private static OMElement root;

  /** 
   * The OMElement (root xml element=insane) which will be serialized. 
   */
  private static OMElement docOutput;

  /**
   * The file path.
   */
  protected String path = "";

  /**
   * The file name.
   */
  protected String fileName = "model";

  /**
   * The sub-path.
   */
  private String subPath = null;

  /**
   * The file extension.
   */
  private String extension = ".dtm";

  /**
   * A solution.
   */
  private Solution solution;
  
  private ReturnMappingAlgorithm returnMappingAlgorithm;

  /**
   * The map with geometric models.
   */
  protected IHashMap<String, HalfEdgeDataStructure> geometricModels;

  /**
   * A list of materials.
   */
  private ArrayList<Material> materials = new ArrayList<>();

  /**
   * A list of degenerations.
   */
  private ArrayList<Degeneration> degenerations = new ArrayList<>();

  /**
   * A list of scalar functions.
   */
  private ArrayList<ScalarFunction> scalarFunctionsList = new ArrayList<>();

  /**
   * A list of load combinations.
   */
  private ArrayList<LoadCombination> loadCombinationsList = new ArrayList<>();

  public static final String SOLUTION = "Solution";
  public static final String STEADY_STATE = "SteadyState";

  public static final String PHYSICAL_MODEL = "PhysicalModel";
  public static final String ATTRIBUTES = "Attributes";

  public static final String GEOMETRIC_MODEL = "GeometricModel";
  public static final String VERTEX_LIST = "VertexList";
  public static final String VERTEX = "Vertex";
  public static final String COORDINATES = "Coord";

  public static final String EDGE_LIST = "EdgeList";
  public static final String EDGE = "Edge";
  public static final String VERTEX_INCIDENCE = "VertexIncidence";
  public static final String SHAPE = "Shape";
  public static final String CIRCLE = "Circle";
  public static final String ARC = "Arc";
  public static final String L3_CURVE = "L3Curve";
  public static final String QUADRATIC_CURVE = "QuadraticCurve";
  public static final String L4_CURVE = "L4Curve";
  public static final String CUBIC_CURVE = "CubicCurve";
  public static final String FACE_LIST = "FaceList";
  public static final String FACE = "Face";
  public static final String EDGE_INCIDENCE = "EdgeIncidence";
  public static final String HOLE = "Hole";

  public static final String LOADING_LIST = "LoadingList";
  public static final String LOADING = "Loading";
  public static final String NODE_LOAD = "NodeLoad";
  public static final String POINT_LOAD = "PointLoad";
  public static final String LINE_LOAD = "LineLoad";
  public static final String AREA_LOAD = "AreaLoad";
  public static final String VOLUME_LOAD = "VolumeLoad";
  public static final String POINT = "Point";
  public static final String VALUE = "Value";

  public static final String RESTRAINT_LIST = "RestraintList";
  public static final String RESTRAINT = "Restraint";
  public static final String POINT_RESTRAINT = "PointRestraint";
  public static final String LINE_RESTRAINT = "LineRestraint";
  public static final String AREA_RESTRAINT = "AreaRestraint";
  public static final String VOLUME_RESTRAINT = "VolumeRestraint";
  public static final String NATURE = "Nature";

  public static final String SCALAR_FUNCTIONS = "ScalarFunctions";
  public static final String SCALAR_FUNCTION = "ScalarFunction";

  public static final String LOAD_COMBINATIONS = "LoadCombinations";
  public static final String LOAD_COMBINATION = "LoadCombination";
  public static final String LOAD_CASE = "LoadCase";

  public static final String DISCRETE_MODEL_PARAMETERS = "DiscreteModelParameters";
  public static final String DISCRETIZATION_STRATEGY = "DiscretizationStrategy";
  public static final String NODAL_DISTRIBUTION_STRATEGY = "NodalDistributionStrategy";
  public static final String INTEGRATION_DOMAINS_STRATEGY = "IntegrationDomainsStrategy";

  /**
   * Default empty constructor.
   */
  public Persistence() {
  }

  /**
   * Return the id.
   * @return the id
   */
  public String getId() {
    return id;
  }

  /**
   * Set the id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the axiom factory.
   * @return the axiom factory
   */
  public static OMFactory getFac() {
    return fac;
  }

  /**
   * Set the axiom factory.
   * @param fac the axiom factory to set
   */
  public static void setFac(OMFactory fac) {
    Persistence.fac = fac;
  }

  /**
   * Return the name space.
   * @return the name space
   */
  public static OMNamespace getOmNs() {
    return omNs;
  }

  /**
   * Set the name space.
   * @param omNs the name space to set
   */
  public static void setOmNs(OMNamespace omNs) {
    Persistence.omNs = omNs;
  }

  /**
   * Returns the root.
   * @return the root
   */
  public static OMElement getRoot() {
    return root;
  }

  /**
   * Set the root.
   * @param root the root to set
   */
  public static void setRoot(OMElement root) {
    Persistence.root = root;
  }

  /**
   * Return the file output.
   * @return the docOutput
   */
  public static OMElement getDocOutput() {
    return docOutput;
  }

  /**
   * Set the file output.
   * @param docOutput the docOutput to set
   */
  public static void setDocOutput(OMElement docOutput) {
    Persistence.docOutput = docOutput;
  }
  
  public abstract void fillInsaneFromFile(String path);

  /**
   * Fill a solution from the input file.
   * @param omElement the xml child representing the solution
   * @param ns the namespace
   * @throws Exception exception
   */
  public void fillSolutionFromFile(OMElement omElement, String ns) throws Exception {

    Step step;
    IterativeStrategy is;
    IterativeStrategy[] isVector;
    ArrayList<IterativeStrategy> isList;
    ToleranceControl toleranceControl;
    ComputeInteractionIntegral interacInteg;

    try {

      // ***TAGS FOR SOLUTION DATA INPUT***
      // Read "<Solution ...>"
      OMElement solElement = omElement.getFirstChildWithName(new QName(ns, "Solution"));
      if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("SteadyState")) {
        solution = new SteadyState();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("InfluenceLine")) {
        solution = new InfluenceLine();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("StaticEquilibriumPath")) {
        solution = new StaticEquilibriumPath();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModalVibration")) {
        solution = new ModalVibration();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NewmarkBeta")) {
        solution = new NewmarkBeta();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("AccelerationSuperposition")) {
        solution = new AccelerationSuperposition();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("DisplacementSuperposition")) {
        solution = new DisplacementSuperposition();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("CentralDifference")) {
        solution = new CentralDifference();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("WilsonTheta")) {
        solution = new WilsonTheta();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLinearNewmarkBeta")) {
        solution = new NonLinearNewmarkBeta();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("NonLinearWilsonTheta")) {
        solution = new NonLinearWilsonTheta();
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals("GlobalLocal")) {
        solution = new GlobalLocal();
        ((GlobalLocal) solution).setGlobalPath(fileName);
      } else if ((solElement.getAttributeValue(new QName(null, "class"))).trim().equals(BemSteadyState.class.getSimpleName())) {
        solution = new BemSteadyState();
      } else {
        throw new Exception("Invalid Solution Class");
      }

      String text;

      // Read "<NumMaxSteps ...>"
      OMElement xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxSteps"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((EquilibriumPath) solution).setNumMaxSteps(Integer.parseInt(text));
      }

      // Read "<SolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "SolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        SolverType solverType = Solver.getSolverType(Integer.parseInt(text));
        solution.setSolverType(solverType);
      }

      // Information for Global-Local analysis
      // Read "<GlobalSolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalSolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        SolverType solverType = Solver.getSolverType(Integer.parseInt(text));
        solution.setGlobalSolverType(solverType);
      }

      // Read "<LocalSolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalSolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        SolverType solverType = Solver.getSolverType(Integer.parseInt(text));
        solution.setLocalSolverType(solverType);
      }

      // Read "<GlobalLocalSolverType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalLocalSolverType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        SolverType solverType = Solver.getSolverType(Integer.parseInt(text));
        solution.setGlobalLocalSolverType(solverType);
      }

      // Read "<GlobalLocalIterations ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalLocalIterations"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        solution.setGlobalLocalIterations(Integer.parseInt(text));
      }

      // Read "<GlobalEnrichedNodes ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "GlobalEnrichedNodes"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        ArrayList<String> gen = new ArrayList<String>();
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          gen.add(stk.nextToken());
        }
        ((GlobalLocal) solution).setGlobalEnrichedNodes(gen);
      }

      // Read "<LocalEnricher ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalEnricherList"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        ArrayList<String> gen = new ArrayList<String>();
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          gen.add(stk.nextToken());
        }
        ((GlobalLocal) solution).setLocalEnricher(gen);
      }

      // Read "<LocalPath ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LocalPath"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        ArrayList<String> gen = new ArrayList<String>();
        int cont = stk.countTokens();
        for (int i = 0; i < cont; i++) {
          gen.add(stk.nextToken());
        }
        ((GlobalLocal) solution).setLocalPath(gen);
      }
      //

      // Read "<Step ...>"
      OMElement stepElement = solElement.getFirstChildWithName(new QName(ns, "Step"));
      if (!(stepElement == null)) {
        step = null;
        if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphson")) {
          step = new StandardNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphson_BEM")) {
          step = new StandardNewtonRaphsonBem();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("ModifiedNewtonRaphson")) {
          step = new ModifiedNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("OrthogonalResidueStandardNewtonRaphson")) {
          step = new OrthogonalResidueStandardNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("MfreeStandardNewtonRaphson")) {
          step = new MfreeStandardNewtonRaphson();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphsonMls")) {
          step = new StandardNewtonRaphsonMls();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("StandardNewtonRaphsonCoupled")) {
          step = new StandardNewtonRaphsonCoupled();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("PhaseFieldStandardNewtonRaphsonStaggeredSolver")) {
          step = new PhaseFieldStandardNewtonRaphsonStaggeredSolver();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("PhaseFieldStandardNewtonRaphsonStaggeredSolverCoupled")) {
          step = new PhaseFieldStandardNewtonRaphsonStaggeredSolverCoupled();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver")) {
          step = new PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverPressureLoad")) {
          step = new PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverPressureLoad();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupled")) {
          step = new PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupled();
        } else if ((stepElement.getAttributeValue(new QName(null, "class"))).trim().equals("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupledPressureLoad")) {
          step = new PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolverCoupledPressureLoad();
        } else {
          throw new Exception("Invalid Step Class");
        }

        // setting the solver adapter
        step.setSolverAdapter(new FemSolverAdapter()); //TODO

        // Read "<NumMaxIterations ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          step.setNumMaxIterations(Integer.parseInt(text));
        }

        // Read "<Tolerance ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "Tolerance"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          step.setTolerance(Double.parseDouble(text));
        }

        // Read "<ConvergenceType ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          step.setConvType(Byte.parseByte(text));
        }

        // Read "<EquilibriumType ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "EquilibriumType"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          try {
            step.setEquilibriumType(Byte.parseByte(text));
          } catch (NumberFormatException e) {
            text = text.toLowerCase();
            if (text.equals("tangent")) {
              step.setEquilibriumType((byte) 1);
            } else if (text.equals("secant")) {
              step.setEquilibriumType((byte) 2);
            } else if (text.equals("initial")) {
              step.setEquilibriumType((byte) 3);
            } else {
              throw new Exception("Invalid Direction Control");
            }
          }
        }

        // Read "<DisplacementMax ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "DisplacementMax"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          ((OrthogonalResidueStandardNewtonRaphson) step).setDXmax(Double.parseDouble(text));
        }

        // Read "<LoadFactorMultiplier ...>"
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "LoadFactorMultiplier"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          step.setLoadFactorMultiplier(Double.parseDouble(text));
        } else {
          step.setLoadFactorMultiplier(1.0);
        }
        
        // Read "<GlobalTolerance ...>" -- In phase-field models
        xmlElement = stepElement.getFirstChildWithName(new QName(ns, "GlobalTolerance"));
        if (!(xmlElement == null)) {
            text = xmlElement.getText().trim();
            ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).setGlobalTolerance(Double.parseDouble(text));
        }

        ((StaticEquilibriumPath) solution).setStep(step);
      } // end of reading step

      // Read "<ToleranceControl ...>"
      OMElement toleranceControlElement = solElement.getFirstChildWithName(new QName(ns, "ToleranceControl"));
      if (!(toleranceControlElement == null)) {
        toleranceControl = new ToleranceControl();
        toleranceControl.setCurrentTolerance(((StaticEquilibriumPath) solution).getStep().getTolerance());
        toleranceControl.setControled(true);

        // Read "<IncrementalFactor ...>"
        xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IncrementalFactor"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          toleranceControl.setIncFactor(Double.parseDouble(text));
        }

        // Read "<IterationControl ...>"
        xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "IterationControl"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          toleranceControl.setIterationControl(Integer.parseInt(text));
        }

        // Read "<ToleranceLimit ...>"
        xmlElement = toleranceControlElement.getFirstChildWithName(new QName(ns, "ToleranceLimit"));
        if (!(xmlElement == null)) {
          text = xmlElement.getText().trim();
          toleranceControl.setToleranceLimit(Double.parseDouble(text));
        }

        ((StaticEquilibriumPath) solution).getStep().setToleranceControl(toleranceControl);
      } // end of reading step

      // Read "<IterativeStrategyList ...>"
      OMElement iterStragListElement = solElement.getFirstChildWithName(new QName(ns, "IterativeStrategyList"));
      if (!(iterStragListElement == null)) {
        isList = new ArrayList<IterativeStrategy>();
        // read each IterativeStrategy
        Iterator<OMElement> iterStragListIter = iterStragListElement.getChildElements();
        while (iterStragListIter.hasNext()) {
          OMElement isNode = iterStragListIter.next();

          if (!(isNode == null) && (isNode.getLocalName().trim().equals("IterativeStrategy"))) {
            is = null;
            String isClass = (isNode.getAttributeValue(new QName(null, "class"))).trim();
            if (isClass.equals("CilindricalArcLengthControl")) {
              is = new CilindricalArcLengthControl();
            } else if (isClass.equals("InitialOrthogonalArcLengthControl")) {
              is = new InitialOrthogonalArcLengthControl();
            } else if (isClass.equals("UpdateOrthogonalArcLengthControl")) {
              is = new UpdateOrthogonalArcLengthControl();
            } else if (isClass.equals("DisplacementControl")) {
              is = new DisplacementControl();
            } else if (isClass.equals("MfreeDisplacementControl")) {
              is = new MfreeDisplacementControl();
            } else if (isClass.equals("GeneralizedDisplacementControl")) {
              is = new GeneralizedDisplacementControl();
            } else if (isClass.equals("MfreeGeneralizedDisplacementControl")) {
              is = new MfreeGeneralizedDisplacementControl();
            } else if (isClass.equals("LoadControl")) {
              is = new LoadControl();
            } else if (isClass.equals("OrthogonalResidueControl")) {
              is = new OrthogonalResidueControl();
            } else if (isClass.equals("WorkControl")) {
              is = new WorkControl();
            } else {
              throw new Exception("Invalid IterativeStrategy Class");
            }

            // Read "<LoadFactor ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "LoadFactor"));
            if (!(xmlElement == null)) {
              //TODO
            }

            // Read "<NodeControl ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "NodeControl"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              ((DisplacementControl) is).setNodeControl(text);
            }

            // Read "<DirectionControl ...>"
            xmlElement = isNode.getFirstChildWithName(new QName(ns, "DirectionControl"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              try {
                ((DisplacementControl) is).setDirectionControl(Integer.parseInt(text));
              } catch (NumberFormatException e) {
                text = text.toLowerCase();
                if (text.equals("x")) {
                  ((DisplacementControl) is).setDirectionControl(DisplacementControl.DIRECTION_X);
                } else if (text.equals("y")) {
                  ((DisplacementControl) is).setDirectionControl(DisplacementControl.DIRECTION_Y);
                } else if (text.equals("z")) {
                  ((DisplacementControl) is).setDirectionControl(DisplacementControl.DIRECTION_Z);
                } else {
                  throw new Exception("Invalid Direction Control");
                }
              }
            }
            String isLoadFactor = (isNode.getAttributeValue(new QName(null, "LoadFactor"))).trim();
            is.setLoadFactor(Double.parseDouble(isLoadFactor));
            isList.add(is);
          } // end of if
        } // end of while (iterStragListIter.hasNext())

        isVector = new IterativeStrategy[isList.size()];
        for (int i = 0; i < isList.size(); i++) {
          isVector[i] = isList.get(i);
        }
        ((StaticEquilibriumPath) solution).setIterativeStrategy(isVector);
      } // end of if (!(iterStragListElement==null)){

      // Read "<ReturnMappingAlgorithm ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ReturnMappingAlgorithm"));
      returnMappingAlgorithm = new ClosestPointProjection();
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        returnMappingAlgorithm = ReturnMappingAlgorithm.createInstance(text);
        if (returnMappingAlgorithm == null) {
          throw new Exception("Invalid ReturnMappingAlgorithm");
        }
      } // end of if (!(xmlElement==null))

      // Read "<ModalProblem ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ModalProblem"));
      if (!(xmlElement == null)) {
        if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("InverseIteration")) {
          ((ModalSolution) solution).setModalSolver(new InverseIteration());
        } else if ((xmlElement.getAttributeValue(new QName(null, "type"))).trim().equals("SubspaceIteration")) {
          ((ModalSolution) solution).setModalSolver(new SubspaceIteration());
        } else {
          throw new Exception("Invalid IterationType Class");
        }
        // Read "<NumberOfModes ...>"
        OMElement xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "NumberOfModes"));
        if (!(xmlNumberOfModes == null)) {
          text = xmlNumberOfModes.getText().trim();
          ((ModalSolution) solution).setNumberOfModes(Integer.parseInt(text));
        }
        // Read "<Precision ...>"
        xmlNumberOfModes = xmlElement.getFirstChildWithName(new QName(ns, "Precision"));
        if (!(xmlNumberOfModes == null)) {
          text = xmlNumberOfModes.getText().trim();
          ((ModalSolution) solution).setPrecision(Double.parseDouble(text));
        }
      }

      // Read "<EndTime ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "EndTime"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((DynamicEquilibriumPath) solution).setEndTime(Double.parseDouble(text));
      }

      // Read "<TimeStepLength ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "TimeStepLength"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((DynamicEquilibriumPath) solution).setTimeStepLength(Double.parseDouble(text));
      }

      // Read "<HilberFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "HilberFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((NewmarkBeta) solution).setHilberFactor(Double.parseDouble(text));
      }

      // Read "<NewmarkFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "NewmarkFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((NewmarkBeta) solution).setNewmarkFactor(Double.parseDouble(text));
      }

      // Read "<NumericalDampingFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumericalDampingFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((NewmarkBeta) solution).setNumericalDampingFactor(Double.parseDouble(text));
      }

      // Read "<ThetaFactor ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ThetaFactor"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((WilsonTheta) solution).setThetaFactor(Double.parseDouble(text));
      }

      // Read "<IterationMethod ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "IterationMethod"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText();
        if (text.equals(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON)) {
          ((DynamicNonLinearSolution) solution).setIterationMethod(DynamicNonLinearSolution.STANDARD_NEWTON_RAPHSON);
        } else if (text.equals(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON)) {
          ((DynamicNonLinearSolution) solution).setIterationMethod(DynamicNonLinearSolution.MODIFIED_NEWTON_RAPHSON);
        }
      }

      // Read "<NumMaxIterations ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "NumMaxIterations"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((DynamicNonLinearSolution) solution).setNumMaxIterations(Integer.parseInt(text));
      }

      // Read "<Tolerance ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "Tolerance"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((DynamicNonLinearSolution) solution).setTolerance(Double.parseDouble(text));
      }

      // Read "<ConvergenceType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "ConvergenceType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((DynamicNonLinearSolution) solution).setConvType(Byte.parseByte(text));
      }

      // Read "<DampingType ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "DampingType"));
      if (!(xmlElement == null)) {
        text = xmlElement.getAttributeValue(new QName(null, "type")).trim();
        if (text.equals(DynamicEquilibriumPath.MATERIAL_DAMPING)) {
          ((DynamicEquilibriumPath) solution).setDampingType(DynamicEquilibriumPath.MATERIAL_DAMPING);
        } else if (text.equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
          ((DynamicEquilibriumPath) solution).setDampingType(DynamicEquilibriumPath.PRESCRIBED_DAMPING);
          // Read "<ModalDampingVector ...>"
          OMElement xmlModalDamping = xmlElement.getFirstChildWithName(new QName(ns, "ModalDampingVector"));
          if (!(xmlModalDamping == null)) {
            text = xmlModalDamping.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " ");
            int cont = stk.countTokens();
            IVector modalDamping = new IVector(cont);
            for (int i = 0; i < cont; i++) {
              modalDamping.setElement(i, Double.parseDouble(stk.nextToken()));
            }
            ((ModeSuperposition) solution).setXi(modalDamping);
          }
        } else if (text.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
          ((DynamicEquilibriumPath) solution).setDampingType(DynamicEquilibriumPath.RAYLEIGH_DAMPING);
          // Read "<RayleighCoefficients ...>"
          OMElement xmlRayleighCoeff = xmlElement.getFirstChildWithName(new QName(ns, "RayleighCoefficients"));
          if (!(xmlRayleighCoeff == null)) {
            text = xmlRayleighCoeff.getText().trim();
            StringTokenizer stk = new StringTokenizer(text, " ");
            ((DynamicEquilibriumPath) solution).setRayleighCoefficientA(Double.parseDouble(stk.nextToken()));
            ((DynamicEquilibriumPath) solution).setRayleighCoefficientB(Double.parseDouble(stk.nextToken()));
          }
        } else {
          throw new Exception("Invalid Damping Type");
        }
      }

      // Read "<Increment ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "Increment"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ((InfluenceLine) solution).setIncrement(Double.parseDouble(text));
      }

      // Read "<LoadingPath ...>"
      xmlElement = solElement.getFirstChildWithName(new QName(ns, "LoadingPath"));
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        StringTokenizer stk = new StringTokenizer(text, " ");
        int cont = stk.countTokens();
        String[] loadingPath = new String[cont];
        for (int i = 0; i < cont; i++) {
          loadingPath[i] = stk.nextToken();
        }
        ((InfluenceLine) solution).setLoadingPath(loadingPath);
      }

      // Read "<ElementSectionsList ...>"
      OMElement elmSectionsListElement = solElement.getFirstChildWithName(new QName(ns, "ElementSectionsList"));
      if (!(elmSectionsListElement == null)) {
        HashMap<String, double[]> sectionsMap = new HashMap<String, double[]>();
        Iterator<OMElement> sectionsListIter = elmSectionsListElement.getChildElements();
        while (sectionsListIter.hasNext()) {
          // Read "<ElementSections ...>"
          OMElement elmSectionsElement = sectionsListIter.next();
          if (!(elmSectionsElement == null)) {
            String label = elmSectionsElement.getAttributeValue(new QName(null, "elmLabel")).trim();

            OMElement positionSectionsElement = elmSectionsElement.getFirstChildWithName(new QName(ns, "PositionSections"));
            if (!(positionSectionsElement == null)) {
              text = positionSectionsElement.getText().trim();
              StringTokenizer stk = new StringTokenizer(text, " ");
              int cont = stk.countTokens();
              double[] positionSections = new double[cont];
              for (int i = 0; i < cont; i++) {
                positionSections[i] = Double.parseDouble(stk.nextToken());
              }
              sectionsMap.put(label, positionSections);
            }
          }
        }
        ((InfluenceLine) solution).setSectionsMap(sectionsMap);
      }

    } catch (Exception e) {
      System.out.println("Error loading Solution from file!");
    }
  }

  /**
   * Fills a geometric model from the input file.
   * @param omElement the xml child representing the geometric model
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillGeometricModelFromFile(OMElement omElement, String ns) {

    HashMap<String, Vertex> verticesMap = new HashMap<String, Vertex>();
    HashMap<String, Edge> edgesMap = new HashMap<String, Edge>();

    //Read the <GeometricModel>
    OMElement geomModelElement = omElement.getFirstChildWithName(new QName(ns, Persistence.GEOMETRIC_MODEL));
    if (geomModelElement != null) {

      //Initialization of the half-edge data structure
      this.geometricModels = new IHashMap<String, HalfEdgeDataStructure>();
      HalfEdgeDataStructure geometricModel = new HalfEdgeDataStructure();
      this.geometricModels.put("1", geometricModel);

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
              this.geometricModels.get("1").addVertex(vertex);
              vertices.add(vertex);
              verticesMap.put(vertex.getId(), vertex);
            } // end of Read "<Coord>"
          }
        } // end of read each vertex.
      } // end of read vertex list.


      //Fills the edges list
      OMElement edgeListElement = geomModelElement.getFirstChildWithName(new QName(ns, Persistence.EDGE_LIST));

      ConstructEdge opMe = new ConstructEdge(this.geometricModels.get("1"));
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

      ConstructFace opMf = new ConstructFace(this.geometricModels.get("1"));
      OMElement xmlElement;
      OMElement xmlElementHole;

      if (!(faceListElement == null)) {
        Iterator<Face> faceListIter = faceListElement.getChildElements();
        while (faceListIter.hasNext()) {
          OMElement isFace = (OMElement) faceListIter.next();
          // read each face
          if (!(isFace == null) && (isFace.getLocalName().trim().equals(Persistence.FACE))) {

            //The face label
            String label = isFace.getAttributeValue(new QName(null, "label"));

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
                LinkedList<HalfEdge> hEdgesOriginalFaceList = this.geometricModels.get("1").getHalfEdgesToFace(edgesList);
                opMf.addFace(hEdgesOriginalFaceList);
                //Adding this line to maintain the original labelling of the faces
                this.geometricModels.get("1").getFacesList().getLast().setId(label);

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
                  Face originalFace = this.geometricModels.get("1").getFacesList().getLast();

                  // If it's not a circular hole
                  if (hIncidenceLenght != 1) {
                    int m = 0;
                    while (m < hIncidenceLenght) {
                      String auxEdgeString = ltk.nextToken();
                      Edge edge = edgesMap.get(auxEdgeString);
                      holeEdgeList.add(edge);
                      m++;
                    }

                    LinkedList<HalfEdge> holeHEdgesList = this.geometricModels.get("1").getHalfEdgesToFace(holeEdgeList);

                    // Adds the face of the hole to the HEDS
                    opMf.addFace(holeHEdgesList);
                    Face faceHole = this.geometricModels.get("1").getFacesList().getLast();

                    // Kills the internal face and creates the hole on the
                    // original face
                    CreateHole opKfme = new CreateHole(this.geometricModels.get("1"));
                    opKfme.makeHole(originalFace, faceHole);

                  } else {

                    String auxEdgeString = ltk.nextToken();
                    Edge edge = edgesMap.get(auxEdgeString);

                    // Kills the internal face and creates the hole on the
                    // original face
                    CreateHole opKfme = new CreateHole(this.geometricModels.get("1"));
                    opKfme.makeCircularHole(originalFace, edge);

                  }
                }
              } // end of read each hole.
            }
          }
        } // end read each face.
      } // end of read faces list.
    }
  }

  /**
   * Fill the materials list.
   * @param omElement the child of the xml input file containing the materials list
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
/**  public void fillMaterialsFromFile(OMElement omElement, String ns) {

    //Auxiliary variable for a material
    Material mat;

    //Auxiliary variable for a child element
    OMElement xmlElement;

    //Auxiliary string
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
          this.addMaterial(mat);
        } // end of read each Material
      } // end of while (materialListIter.hasNext())
    } else {
      System.out.println("Erro fill material");
    } //end of MaterialListElement
  }*/
  
  public void fillMaterialsFromFile(OMElement omElement, String ns) {

    //Auxiliary variable for a material
    Material mat;

    //Auxiliary variable for a child element
    OMElement xmlElement;

    //Auxiliary string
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
            // Read "<BulkModulus ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BulkModulus"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Material.BULK_MODULUS, Double.parseDouble(text));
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
            // Read "<HARDENING ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Hardening"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Steel.HARDENING, Double.parseDouble(text));
            }
            // Read "<EpsilonMax ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "EpsilonMax"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(Steel.EPSILON_MAX, Double.parseDouble(text));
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
            // Read "<RushEffect ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "RushEffect"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ConcreteNB1.RUSH, Double.parseDouble(text));
            }
            // Read "<Gamma_C ...>"
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "Gamma_C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(ConcreteNB1.GAMMA_C, Double.parseDouble(text));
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
            // Read "<K ...>" - MazarsMisesDruckerPrager Materials Parameter
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(MazarsMisesDruckerPragerMaterial.K, Double.parseDouble(text));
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
            
            //LIVIA PHASE-FIELD START
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "LENGTH_SCALE"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE, Double.parseDouble(text));
            }
            
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "FractureEnergy"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY, Double.parseDouble(text));
            }
            
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "PlasticEnergeticDegradationFunction"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              EnergeticDegradationFunction gp = EnergeticDegradationFunction.createInstance(text);
              ((VonMisesPhaseField) mat).setGp(gp);
            }
            
            //Read "<GeometricCrackFunction ...>" used in Phase Field materials
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "GeometricCrackFunction"));
            if (!(xmlElement == null)) {
              text = xmlElement.getFirstChildWithName(new QName(ns, "GCFClass")).getText().trim();
              Iterator<Node> geoCrackItr = xmlElement.getChildElements();
              HashMap<String, Double> geoCrackValues = new HashMap<>();
              while (geoCrackItr.hasNext()) {
                OMElement prop = (OMElement) geoCrackItr.next();
                if (prop.getLocalName().trim().equals("GCFClass")){
                  continue;
                } else {
                  geoCrackValues.put(prop.getLocalName(), Double.valueOf(prop.getText()));
                }
              }
              GeometricCrackFunction alpha = GeometricCrackFunction.createInstance(text, geoCrackValues);
              ((PhaseFieldGeneralMaterial) mat).setAlpha(alpha);
            }
            
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "EnergeticDegradationFunction"));
            if (!(xmlElement == null)) {
              text = xmlElement.getFirstChildWithName(new QName(ns, "EDFClass")).getText().trim();
              Iterator<Node> energItr = xmlElement.getChildElements();
              HashMap<String, Double> energDegValues = new HashMap<>();
              while (energItr.hasNext()) {
                OMElement prop = (OMElement) energItr.next();
                if (prop.getLocalName().trim().equals("EDFClass")) {
                  continue;
                } else {
                  energDegValues.put(prop.getLocalName(), Double.valueOf(prop.getText()));
                }
              }
              EnergeticDegradationFunction g = EnergeticDegradationFunction.createInstance(text, energDegValues);
              if (g.requiresMatProperties()) {
                try {
                  g.setMaterialProperties(mat.getMaterialValues());
                } catch (Exception e1) {
                  e1.printStackTrace();
                }
              }
              if (g.requiresGeoCrackProperties()) {
                try {
                  g.setGeoCrackProperties(((PhaseFieldGeneralMaterial) mat).getAlpha().getGeoCrackFuncValues());
                } catch (Exception e1) {
                  e1.printStackTrace();
                }
              }
              g.initVariables();
              ((PhaseFieldGeneralMaterial) mat).setG(g);
            }
     
            //LIVIA PHASE-FIELD END

            //livia start
            // Read "<K_REF ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "ALPHA_DAMAGE"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.ALPHA_DAMAGE, Double.parseDouble(text));
            }
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "K_REF"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.K_REF, Double.parseDouble(text));
            }
            // Read "<BETHA_REF ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "BETHA_REF"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.BETHA_REF, Double.parseDouble(text));
            }
            // Read "<S_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "S_FOCAL_1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_1, Double.parseDouble(text));
            }
         // Read "<S_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "S_FOCAL_2"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_2, Double.parseDouble(text));
            }
            // Read "<EPS_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "EPS_FOCAL_1"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_1, Double.parseDouble(text));
            }
            // Read "<EPS_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "EPS_FOCAL_2"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_2, Double.parseDouble(text));
            }
            // Read "<S_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "S_FOCAL_C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_C, Double.parseDouble(text));
            }
         // Read "<S_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "S_FOCAL_T"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.S_FOCAL_T, Double.parseDouble(text));
            }
            // Read "<EPS_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "EPS_FOCAL_C"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_C, Double.parseDouble(text));
            }
            // Read "<EPS_SFOCAL ...>" used in materials PopovicsSaenz
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "EPS_FOCAL_T"));
            if (!(xmlElement == null)) {
              text = xmlElement.getText().trim();
              mat.setMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_T, Double.parseDouble(text));
            }
            
            //livia end
            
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
            // Read "<MazarsMicropolarDamageLaw ...>" used in materials
            // DamageLaw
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

            // Read "<MazarsMisesDruckerPragerDamageLaw ...>" used in materials
            // DamageLaw
            xmlElement = materialNode.getFirstChildWithName(new QName(ns, "MazarsMisesDruckerPragerDamageLaw"));
            if (!(xmlElement == null)) {
              InelasticLaw dl = this.getInelasticLaw(ns, xmlElement);
              fillInelasticLaw(ns, xmlElement, mat, dl);
              ((MazarsMisesDruckerPragerMaterial) mat).setDamageLaw(dl);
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

            this.addMaterial(mat);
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
   * @param omElement the child containing the degenerations
   * @param ns the namespace
   * @throws Exception  exception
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
          } else if (degenerationNode.getAttributeValue(new QName(null, "class")).trim().equals("PhaseFieldPrescribedDegeneration")) {
            PrescribedDegeneration pfPdg = new PhaseFieldPrescribedDegeneration();
            dg = pfPdg;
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
              ((PrescribedDegeneration) dg).setMaterial(this.getMaterial(text));
            } else if (dg instanceof NonLinearPrescribedDegeneration) {
              ((NonLinearPrescribedDegeneration) dg).setMaterial(this.getMaterial(text));
            } else if (dg instanceof XfemPrescribedDegeneration) {
              ((XfemPrescribedDegeneration) dg).setMaterial(this.getMaterial(text));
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

          //Adding the degeneration to the list
          this.addDegeneration(dg);

          //this.dataModel.getPhysicalModel().addDegeneration(dg);
        } // end of each Degeneration
      } // end of while (DegenerationListIter.hasNext())
    } else {
      System.out.println("Error fill Degenerations List");
    }
  }

  /**
   * Return an ArrayList of ScalarFunction objects.
   * @param omElement the child of the XML input file containing the scalar functions
   * @param ns the namespace
   * @throws Exception exception
   */
  @SuppressWarnings("unchecked")
  public void fillScalarFunctionsFromFile(OMElement omElement, String ns) throws Exception {

    //Set an auxiliary ScalarFunction attribute for the identification of a scalar function
    ScalarFunction scalarFunction;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Read the <ScalarFunctions>
    OMElement scalarFunctionsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.SCALAR_FUNCTIONS));
    if (!(scalarFunctionsListElement == null)) {

      //Iteration over the scalar functions
      Iterator<OMElement> scalarFunctionsIterator = scalarFunctionsListElement.getChildElements();
      while (scalarFunctionsIterator.hasNext()) {

        //Read each scalar function
        OMElement scalarFunctionElement = scalarFunctionsIterator.next();
        if (!(scalarFunctionElement == null) && (scalarFunctionElement.getLocalName().trim().equals(Persistence.SCALAR_FUNCTION))) {
          text = scalarFunctionElement.getAttributeValue(new QName(null, "type")).trim();
          String label = scalarFunctionElement.getAttributeValue(new QName(null, "label")).trim();
          if (text.equals("ConstantFunction")) {
            scalarFunction = new ConstantFunction();
          } else if (text.equals("RampFunction")) {
            scalarFunction = new RampFunction();
          } else if (text.equals("HarmonicFunction")) {
            scalarFunction = new HarmonicFunction();
          } else {
            scalarFunction = null;
            throw new Exception("Invalid ScalarFunction Element");
          }
          scalarFunction.setLabel(label);

          // Read "<Amplitude>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Amplitude"));
          if (!(aux == null)) {
            scalarFunction.setAmplitude(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Amplitude>"

          // Read "<PhaseAngle>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "PhaseAngle"));
          if (!(aux == null)) {
            scalarFunction.setPhaseAngle(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<PhaseAngle>"

          // Read "<Period>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Period"));
          if (!(aux == null)) {
            scalarFunction.setPeriod(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Period>"

          // Read "<Frequency>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Frequency"));
          if (!(aux == null)) {
            ((HarmonicFunction) scalarFunction).setFrequency(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Frequency>"

          // Read "<EndAmplitude>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "EndAmplitude"));
          if (!(aux == null)) {
            ((RampFunction) scalarFunction).setEndAmplitude(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<EndAmplitude>"

          // Read "<Duration>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "Duration"));
          if (!(aux == null)) {
            ((RampFunction) scalarFunction).setDuration(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<Duration>"

          // Read "<FunctionStart>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "FunctionStart"));
          if (!(aux == null)) {
            scalarFunction.setStart(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<FunctionStart>"

          // Read "<FunctionEnd>"
          aux = scalarFunctionElement.getFirstChildWithName(new QName(ns, "FunctionEnd"));
          if (!(aux == null)) {
            scalarFunction.setEnd(Double.parseDouble(aux.getText().trim()));
          } // end of Read "<FunctionEnd>"
          //Adding this scalar function to the list
          this.scalarFunctionsList.add(scalarFunction);
        } // end of read each ScalarFunction
      } // end of while (scalarFunctionsIterator.hasNext())
    } else {
      System.out.println("Error fill Scalar Functions List");
    } // end of scalarFunctionsElement
  }

  /**
   * Returns an ArrayList containing the load combinations.
   * @param omElement a child of the XML input file defining the load combinations
   * @param ns the namespace
   */
  @SuppressWarnings("unchecked")
  public void fillLoadCombinationsFromFile(OMElement omElement, String ns) {

    //Set an auxiliary LoadCombination attribute for the identification of a load combination
    LoadCombination loadCombination;

    //Set an auxiliary LoadCase attribute
    LoadCase loadCase;

    //Set an auxiliary String attribute
    String text;

    //Auxiliary OMElement
    OMElement aux;

    //Reading the <LoadCombination>
    OMElement loadCombinationsListElement = omElement.getFirstChildWithName(new QName(ns, Persistence.LOAD_COMBINATIONS));
    if (!(loadCombinationsListElement == null)) {

      //Reading each child of the load combinations list
      Iterator<OMElement> loadCombinationIterator = loadCombinationsListElement.getChildElements();
      while (loadCombinationIterator.hasNext()) {

        OMElement loadCombinationElement = loadCombinationIterator.next();
        // read each LoadCombination
        if (!(loadCombinationElement == null) && (loadCombinationElement.getLocalName().trim().equals(Persistence.LOAD_COMBINATION))) {
          loadCase = null;
          loadCombination = new LoadCombination();
          loadCombination.setLabel(loadCombinationElement.getAttributeValue(new QName(null, "label")).trim());
          // read all LoadCases
          Iterator<OMElement> loadCaseIter = loadCombinationElement.getChildElements();
          while (loadCaseIter.hasNext()) {
            // Read each "<LoadCase ...>"
            aux = loadCaseIter.next();
            if (!(aux == null) && (aux.getLocalName().trim().equals(Persistence.LOAD_CASE))) {
              text = aux.getText().trim();
              loadCase = new LoadCase();
              loadCase.setLabel(aux.getAttributeValue(new QName(null, "loading")).trim());
              loadCase.setIsIncremental(Boolean.parseBoolean(aux.getAttributeValue(new QName(null, "inc")).trim()));
              ListIterator<ScalarFunction> scalarFunctionsList = this.scalarFunctionsList.listIterator();
              while (scalarFunctionsList.hasNext()) {
                ScalarFunction sf = scalarFunctionsList.next();
                if (sf.getLabel().equals(aux.getAttributeValue(new QName(null, "scalarFunction")))) {
                  loadCase.setScalarFunction(sf);
                }
              }
              loadCombination.add(loadCase);
            } // end of Read each "<LoadCase ...>"
          } // end of while (LoadCaseIter.hasNext()) {
          this.loadCombinationsList.add(loadCombination);
        } // end of each LoadCombination
      } // end of while (LoadCombinationIter.hasNext()) {
    } else {
      System.out.println("Error fill Load Combinations List");
    } // end of LoadCombinationsElement
  }

  /**
   * Fill the XML discrete model file from the solution data.
   */
  public void fillFileFromSolution() {

    try {
      // Setting the data format
      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);

      //Creating the element <Solution>
      OMElement elmSolution = fac.createOMElement("Solution", omNs);
      elmSolution.addAttribute("class", this.solution.getClass().getSimpleName(), null);
      root.addChild(elmSolution);

      if (solution.getSolverType().getIndex() != 0) {
        // Creating element "SolverType"
        OMElement elmSolverType = fac.createOMElement("SolverType", omNs);
        elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getSolverType().getIndex())));
        elmSolution.addChild(elmSolverType);
      }
      
      // Information for Global-Local Analysis
      if (solution.getSolverType().getIndex() != 0) {
        // Creating element "GlobalSolverType"
        if (solution.getGlobalSolverType() != null) {
          OMElement elmSolverType = fac.createOMElement("GlobalSolverType", omNs);
          elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getGlobalSolverType())));
          elmSolution.addChild(elmSolverType);
        }
      }

      if (solution.getSolverType().getIndex() != 0) {
        // Creating element "LocalSolverType"
        if (solution.getLocalSolverType() != null) {
          OMElement elmSolverType = fac.createOMElement("LocalSolverType", omNs);
          elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getLocalSolverType())));
          elmSolution.addChild(elmSolverType);
        }
      }

      if (solution.getSolverType().getIndex() != 0) {
        // Creating element "GlobalLocalSolverType"
        if (solution.getGlobalLocalSolverType() != null) {
          OMElement elmSolverType = fac.createOMElement("GlobalLocalSolverType", omNs);
          elmSolverType.addChild(fac.createOMText(String.valueOf(solution.getGlobalLocalSolverType())));
          elmSolution.addChild(elmSolverType);
        }
      }
      //

      // Creating element "StepNumber"

      if (solution instanceof StaticEquilibriumPath) {
        // Creating element "NumMaxSteps"
        OMElement elmNumberMaxOfSteps = fac.createOMElement("NumMaxSteps", omNs);
        elmNumberMaxOfSteps.addChild(fac.createOMText(String.valueOf(((EquilibriumPath) solution).getNumMaxSteps())));
        elmSolution.addChild(elmNumberMaxOfSteps);

        // Creating element "Step"
        OMElement elmStep = fac.createOMElement("Step", omNs);
        elmStep.addAttribute("class", "" + ((StaticEquilibriumPath) solution).getStep().getClass().getSimpleName(), null);
        elmSolution.addChild(elmStep);

        // Creating element "NumMaxIterations"
        OMElement elmNumberMaxIterations = fac.createOMElement("NumMaxIterations", omNs);
        elmNumberMaxIterations.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getNumMaxIterations())));
        elmStep.addChild(elmNumberMaxIterations);

        // Creating element "Tolerance"
        OMElement elmTolerance = fac.createOMElement("Tolerance", omNs);
        elmTolerance.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getTolerance())));
        elmStep.addChild(elmTolerance);

        // Creating element "ConvergenceType"
        OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", omNs);
        elmConvergenceType.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getConvType())));
        elmStep.addChild(elmConvergenceType);

        // Creating element "ConvergenceType"
        OMElement elmEquilibriumType = fac.createOMElement("EquilibriumType", omNs);
        elmEquilibriumType.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getEquilibriumType())));
        elmStep.addChild(elmEquilibriumType);

        // Creating element "IterativeStrategyList"
        OMElement elmIterativeStrategyList = fac.createOMElement("IterativeStrategyList", omNs);
        elmSolution.addChild(elmIterativeStrategyList);

        // Creating elements "IterativeStrategy"
        for (int i = 0; i < ((StaticEquilibriumPath) solution).getIterativeStrategy().length; i++) {
          OMElement elmIterativeStrategy = fac.createOMElement("IterativeStrategy", omNs);
          elmIterativeStrategy.addAttribute("class", "" + ((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getClass().getSimpleName(), null);
          elmIterativeStrategy.addAttribute("LoadFactor", "" + ((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getLoadFactor(), null);
          elmIterativeStrategyList.addChild(elmIterativeStrategy);

          if (((StaticEquilibriumPath) solution).getIterativeStrategy()[i].getClass().getSimpleName().equals("DisplacementControl")) {

            // Creating element "NodeControl"
            OMElement elmNodeControl = fac.createOMElement("NodeControl", omNs);
            elmNodeControl.addChild(fac.createOMText(String.valueOf(((DisplacementControl) ((StaticEquilibriumPath) solution).getIterativeStrategy()[i]).getNodeControl())));
            elmIterativeStrategy.addChild(elmNodeControl);

            // Creating element "DirectionControl"
            OMElement elmDirectionControl = fac.createOMElement("DirectionControl", omNs);
            int direction = ((DisplacementControl) ((StaticEquilibriumPath) solution).getIterativeStrategy()[i]).getDirectionControl();
            if (direction == DisplacementControl.DIRECTION_X) {
              elmDirectionControl.addChild(fac.createOMText("x"));
            } else if (direction == DisplacementControl.DIRECTION_Y) {
              elmDirectionControl.addChild(fac.createOMText("y"));
            } else if (direction == DisplacementControl.DIRECTION_Z) {
              elmDirectionControl.addChild(fac.createOMText("z"));
            }
            elmIterativeStrategy.addChild(elmDirectionControl);
          }
        }

        // Creating element "StepNumber"
        OMElement elmStepNumber = fac.createOMElement("StepNumber", omNs);
        elmStepNumber.addChild(fac.createOMText(String.valueOf(((StaticEquilibriumPath) solution).getStep().getLabel())));
        elmSolution.addChild(elmStepNumber);

        // Creating element "FinalLoadFactor"
        OMElement elmFinalLoadFactor = fac.createOMElement("FinalLoadFactor", omNs);
        elmFinalLoadFactor.addChild(fac.createOMText(String.valueOf((((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal()))));
        elmSolution.addChild(elmFinalLoadFactor);

      } else if (solution instanceof DynamicEquilibriumPath) {
        // Creating element "StepStartTime"
        OMElement elmStepStartTime = fac.createOMElement("StepStartTime", omNs);
        elmStepStartTime.addChild(fac.createOMText((((DynamicEquilibriumPath) solution).getTimeVector()[0]) + ""));
        elmSolution.addChild(elmStepStartTime);

        // Creating element "StepEndTime"
        OMElement elmStepEndTime = fac.createOMElement("StepEndTime", omNs);
        // elmStepEndTime.addChild(fac.createOMText(fmt.format(((DynamicEquilibriumPath)
        // solution).getTimeVector()[1])));
        elmStepEndTime.addChild(fac.createOMText((((DynamicEquilibriumPath) solution).getTimeVector()[1]) + ""));
        elmSolution.addChild(elmStepEndTime);

        // Creating element "EndTime"
        OMElement elmEndTime = fac.createOMElement("EndTime", omNs);
        elmEndTime.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getEndTime())));
        elmSolution.addChild(elmEndTime);

        // Creating element "TimeStepLength"
        OMElement elmTimeStepLength = fac.createOMElement("TimeStepLength", omNs);
        elmTimeStepLength.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getTimeStepLength())));
        elmSolution.addChild(elmTimeStepLength);

        // Creating element "DampingType"
        OMElement elmDampingType = fac.createOMElement("DampingType", omNs);
        elmDampingType.addAttribute("type", "" + ((DynamicEquilibriumPath) solution).getDampingType(), null);
        elmSolution.addChild(elmDampingType);

        if (((DynamicEquilibriumPath) solution).getDampingType().equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
          // Creating element "ModalDampingVector"
          OMElement elmModalDamping = fac.createOMElement("ModalDampingVector", omNs);
          fmt.applyPattern("0.000E00");
          for (int i = 0; i < ((ModeSuperposition) solution).getXi().getSize(); i++) {
            elmModalDamping.addChild(fac.createOMText(String.valueOf(fmt.format(((ModeSuperposition) solution).getXi().getElement(i)))));
            if (i != ((ModeSuperposition) solution).getXi().getSize() - 1) {
              elmModalDamping.addChild(fac.createOMText(" "));
            }
          }
          elmDampingType.addChild(elmModalDamping);
        }

        if (((DynamicEquilibriumPath) solution).getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
          // Creating element "RayleighCoefficients"
          OMElement elmRayleighCoefficients = fac.createOMElement("RayleighCoefficients", omNs);
          fmt.applyPattern("0.000E00");
          elmRayleighCoefficients.addChild(fac.createOMText(String.valueOf(fmt.format(((DynamicEquilibriumPath) solution).getRayleighCoefficientA()))));
          elmRayleighCoefficients.addChild(fac.createOMText(" "));
          elmRayleighCoefficients.addChild(fac.createOMText(String.valueOf(fmt.format(((DynamicEquilibriumPath) solution).getRayleighCoefficientB()))));
          elmDampingType.addChild(elmRayleighCoefficients);
        }

        if (solution instanceof NewmarkBeta) {
          // Creating element "HilberFactor"
          OMElement elmHilberFactor = fac.createOMElement("HilberFactor", omNs);
          elmHilberFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getHilberFactor())));
          elmSolution.addChild(elmHilberFactor);

          // Creating element "NewmarkFactor"
          OMElement elmNewmarkFactor = fac.createOMElement("NewmarkFactor", omNs);
          elmNewmarkFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getNewmarkFactor())));
          elmSolution.addChild(elmNewmarkFactor);

          // Creating element "NumericalDampingFactor"
          OMElement elmNumericalDampingFactor = fac.createOMElement("NumericalDampingFactor", omNs);
          elmNumericalDampingFactor.addChild(fac.createOMText(String.valueOf(((NewmarkBeta) solution).getNumericalDampingFactor())));
          elmSolution.addChild(elmNumericalDampingFactor);
        }

        if (solution instanceof WilsonTheta) {
          // Creating element "ThetaFactor"
          OMElement elmThetaFactor = fac.createOMElement("ThetaFactor", omNs);
          elmThetaFactor.addChild(fac.createOMText(String.valueOf(((WilsonTheta) solution).getThetaFactor())));
          elmSolution.addChild(elmThetaFactor);
        }

        if (solution instanceof DynamicNonLinearSolution) {
          // Creating element "IterationMethod"
          OMElement elmIterationMethod = fac.createOMElement("IterationMethod", omNs);
          elmIterationMethod.addChild(fac.createOMText(((DynamicNonLinearSolution) solution).getIterationMethod()));
          elmSolution.addChild(elmIterationMethod);

          // Creating element "NumMaxIterations"
          OMElement elmNumMaxIterations = fac.createOMElement("NumMaxIterations", omNs);
          elmNumMaxIterations.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getNumMaxIterations())));
          elmSolution.addChild(elmNumMaxIterations);

          // Creating element "ConvergenceType"
          OMElement elmConvergenceType = fac.createOMElement("ConvergenceType", omNs);
          elmConvergenceType.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getConvType())));
          elmSolution.addChild(elmConvergenceType);

          // Creating element "Tolerance"
          OMElement elmTolerance = fac.createOMElement("Tolerance", omNs);
          elmTolerance.addChild(fac.createOMText(String.valueOf(((DynamicNonLinearSolution) solution).getTolerance())));
          elmSolution.addChild(elmTolerance);
        }

        // Creating element "StepNumber"
        OMElement elmStepNumber = fac.createOMElement("StepNumber", omNs);
        elmStepNumber.addChild(fac.createOMText(String.valueOf(((DynamicEquilibriumPath) solution).getCurrentStep())));
        elmSolution.addChild(elmStepNumber);
      }

      if (solution instanceof ModalSolution) {
        // Creating element "ModalProblem"
        OMElement elmModalProblem = fac.createOMElement("ModalProblem", omNs);
        elmModalProblem.addAttribute("type", "" + ((ModalSolution) solution).getModalSolver().getClass().getSimpleName(), null);
        elmSolution.addChild(elmModalProblem);

        // Creating element "Precision"
        OMElement elmPrecision = fac.createOMElement("Precision", omNs);
        elmPrecision.addChild(fac.createOMText(String.valueOf(((ModalSolution) solution).getPrecision())));
        elmModalProblem.addChild(elmPrecision);

        // Creating element "NumberOfModes"
        OMElement elmNumberOfModes = fac.createOMElement("NumberOfModes", omNs);
        elmNumberOfModes.addChild(fac.createOMText(String.valueOf(((ModalSolution) solution).getNumberOfModes())));
        elmModalProblem.addChild(elmNumberOfModes);

        // Creating elements "NaturalFrequencies"
        OMElement elmNaturalFrequencies = fac.createOMElement("NaturalFrequencies", omNs);
        fmt.applyPattern("0.000E00");
        for (int i = 0; i < ((ModalSolution) solution).getNumberOfModes(); i++) {
          elmNaturalFrequencies.addChild(fac.createOMText(String.valueOf(fmt.format(((ModalSolution) solution).getNaturalFrequencies().getElement(i)))));
          if (i != ((ModalSolution) solution).getNumberOfModes() - 1) {
            elmNaturalFrequencies.addChild(fac.createOMText(" "));
          }
        }
        elmModalProblem.addChild(elmNaturalFrequencies);
      }

      //Setting the output
      docOutput = root;

    } catch (Exception e) {
      System.out.println("Error fill file from solution!");
    }
  }

  /**
   * Fill the XML output file using the data of the geometric model.
   */
  public void fillFileFromGeometricModel() {

    // Creating format
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    OMElement elmGeometricModel = fac.createOMElement("GeometricModel", omNs);
    root.addChild(elmGeometricModel);

    OMElement elmVertexList = fac.createOMElement("VertexList", omNs);
    OMElement elmEdgesList = fac.createOMElement("EdgeList", omNs);
    OMElement elmFacesList = fac.createOMElement("FaceList", omNs);

    for (int i = 0; i < this.geometricModels.get("1").getVerticesList().size(); i++) {
      Vertex vertex = (Vertex) this.geometricModels.get("1").getVerticesList().get(i);
      String label = this.geometricModels.get("1").getVerticesList().get(i).getId();

      // Creating elements "Vertex"
      OMElement elmVertex = fac.createOMElement("Vertex", omNs);
      elmVertex.addAttribute("label", "" + label, null);

      OMElement elmCoord = fac.createOMElement("Coord", omNs);
      elmCoord.setText(
          String.valueOf(fmt.format(vertex.getCoords().getX())) + " " + (String.valueOf(fmt.format(vertex.getCoords().getY()))) + " " + (String.valueOf(fmt.format(vertex.getCoords().getZ()))));
      elmVertex.addChild(elmCoord);
      elmVertexList.addChild(elmVertex);
    }

    // Checks the edge`s shape
    for (int i = 0; i < this.geometricModels.get("1").getEdgesList().size(); i++) {
      Edge edge = (Edge) this.geometricModels.get("1").getEdgesList().get(i);
      String label = edge.getId();
      String shape = edge.toString();
      Vertex vS = edge.getVStart();
      Vertex vE = edge.getVEnd();
      String incidence = "";

      if (edge.getShapeCurve() == null) {
        incidence = vS.getId() + " " + vE.getId();
        shape = "Edge";
      } else if (edge.getShapeCurve() instanceof LinearCurve) {
        incidence = vS.getId() + " " + vE.getId();
        shape = "Edge";
      } else if (edge.getShapeCurve() instanceof Circle) {
        Vertex vC = edge.getCenter();
        incidence = vS.getId() + " " + vE.getId() + " " + vC.getId();
        shape = "Circle";
      } else if (edge.getShapeCurve() instanceof Arc) {
        Vertex vC = edge.getCenter();
        incidence = vS.getId() + " " + vE.getId() + " " + vC.getId();
        shape = "Arc";
      } else if (edge.getShapeCurve() instanceof L3Curve) {
        Vertex vCtrl1 = edge.getCenter();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId();
        shape = "L3Curve";
      } else if (edge.getShapeCurve() instanceof QuadraticCurve) {
        Vertex vCtrl1 = edge.getControl1();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId();
        shape = "QuadraticCurve";
      } else if (edge.getShapeCurve() instanceof CubicCurve) {
        Vertex vCtrl1 = edge.getControl1();
        Vertex vCtrl2 = edge.getControl2();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " " + vCtrl2.getId();
        shape = "CubicCurve";
      } else if (edge.getShapeCurve() instanceof L4Curve) {
        Vertex vCtrl1 = edge.getControl1();
        Vertex vCtrl2 = edge.getControl2();
        incidence = vS.getId() + " " + vE.getId() + " " + vCtrl1.getId() + " " + vCtrl2.getId();
        shape = "L4Curve";
      }

      // Creating elements "Edge"
      OMElement elmEdge = fac.createOMElement("Edge", omNs);
      OMElement elmIncidence = fac.createOMElement("VertexIncidence", omNs);
      OMElement elmShape = fac.createOMElement("Shape", omNs);
      elmIncidence.setText(incidence);
      elmEdge.addAttribute("label", "" + label, null);
      elmShape.setText(shape);
      elmEdge.addChild(elmIncidence);
      elmEdge.addChild(elmShape);
      elmEdgesList.addChild(elmEdge);
    }

    for (int i = 0; i < this.geometricModels.get("1").getFacesList().size(); i++) {
      Face face = (Face) this.geometricModels.get("1").getFacesList().get(i);

      String facesIncidence = "";
      String auxFacesIncidence;

      LinkedList<Edge> edgesForHoleList = new LinkedList<Edge>();

      // Gets the loop of the original face
      for (int countHelSize = 0; countHelSize < face.getLoopList().get(0).getHalfEdgeList().size(); countHelSize++) {
        auxFacesIncidence = face.getLoopList().get(0).getHalfEdgeList().get(countHelSize).getEdge().getId();

        if (face.getLoopList().get(0).getHalfEdgeList().get(countHelSize).getEdge().getShapeCurve() instanceof Circle) {
          facesIncidence = " " + auxFacesIncidence;
        } else {
          facesIncidence = facesIncidence + " " + auxFacesIncidence;
        }
      }
      facesIncidence = facesIncidence.substring(1, facesIncidence.length()); // Deletes the initial space.

      // Creating elements "Face"
      OMElement elmFace = fac.createOMElement("Face", omNs);
      OMElement elmIncidence = fac.createOMElement("EdgeIncidence", omNs);
      elmIncidence.setText(facesIncidence);
      String label = this.geometricModels.get("1").getFacesList().get(i).getId();
      elmFace.addAttribute("label", "" + label, null);
      elmFace.addChild(elmIncidence);
      elmFacesList.addChild(elmFace);

      // Gets the loops for the associated holes if existent
      for (int countLoopList = 1; countLoopList < face.getLoopList().size(); countLoopList++) {
        String incidenceEdgesHole = "";

        for (int countHelSize = 0; countHelSize < face.getLoopList().get(countLoopList).getHalfEdgeList().size(); countHelSize++) {
          Edge e = face.getLoopList().get(countLoopList).getHalfEdgeList().get(countHelSize).getEdge();

          if (!edgesForHoleList.contains(e)) {
            edgesForHoleList.add(e);

            if (e.getShapeCurve() instanceof Circle) {
              incidenceEdgesHole = " " + e.getId();
            } else {
              incidenceEdgesHole = incidenceEdgesHole + " " + e.getId();
            }
          }
        }
        incidenceEdgesHole = incidenceEdgesHole.substring(1, incidenceEdgesHole.length()); // Deletes the initial space.

        // Creating elements "Hole"
        OMElement elmHole = fac.createOMElement("Hole", omNs);
        elmHole.setText(incidenceEdgesHole);
        elmFace.addChild(elmHole);
      }
    }

    elmGeometricModel.addChild(elmVertexList);
    elmGeometricModel.addChild(elmEdgesList);
    elmGeometricModel.addChild(elmFacesList);

    docOutput = root;
  }

  /**
   * Returns the solution.
   * @return the solution
   */
  public Solution getSolution() {
    return solution;
  }

  /**
   * Set the solution.
   * @param solution the solution to set
   */
  public void setSolution(Solution solution) {
    this.solution = solution;
  }
  
//  /**
//   * Return the geometric model.
//   * @return the half-edge data structure representing the geometric model
//   */
//  public HalfEdgeDataStructure getGeometricModel() {
//    return geometricModel;
//  }
//
//  /**
//   * Set the geometric model.
//   * @param heds the half-edge data structure to set
//   */
//  public void setGeometricModel(HalfEdgeDataStructure heds) {
//    this.geometricModel = heds;
//  }

  /**
   * Return the geometric models.
   * @return the map with the half-edges data structure representing the geometric models
   */
  public IHashMap<String, HalfEdgeDataStructure> getGeometricModels() {
    return geometricModels;
  }

  /**
   * Set the geometric models.
   * @param geometricModels the half-edges data structures to set
   */
  public void setGeometricModels(IHashMap<String, HalfEdgeDataStructure> geometricModels) {
    this.geometricModels = geometricModels;
  }

  /**
   * Returns the list of materials.
   * @return the materials list
   */
  public ArrayList<Material> getMaterials() {
    return materials;
  }

  /**
   * Returns the material associated to the informed label.
   * @param label the label of the material
   * @return the material associated to the label
   */
  public Material getMaterial(String label) {
    ListIterator<Material> mats = this.getMaterials().listIterator();
    while (mats.hasNext()) {
      Material mat = mats.next();
      if (mat.getLabel().equals(label)) {
        return mat;
      }
    }
    return null;
  }

  /**
   * Set the list of materials.
   * @param material the materials list to set
   */
  public void setMaterials(ArrayList<Material> material) {
    this.materials = material;
  }

  /**
   * Add a material to the list.
   * @param mat the material to add
   */
  public void addMaterial(Material mat) {
    this.materials.add(mat);
  }

  /**
   * Returns the list of degenerations.
   * @return the degenerations list
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }

  /**
   * Set the list of degenerations.
   * @param degenerations the degenerations list to set
   */
  public void setDegenerations(ArrayList<Degeneration> degenerations) {
    this.degenerations = degenerations;
  }

  /**
   * Add a degeneration to the list.
   * @param dg the degeneration to add
   */
  public void addDegeneration(Degeneration dg) {
    this.degenerations.add(dg);
  }

  /**
   * Returns the list of scalar functions.
   * @return the list of scalar functions
   */
  public ArrayList<ScalarFunction> getScalarFunctionsList() {
    return scalarFunctionsList;
  }

  /**
   * Set the list of scalar functions
   * @param scalarFunctions the scalar functions to set
   */
  public void setScalarFunctionsList(ArrayList<ScalarFunction> scalarFunctions) {
    this.scalarFunctionsList = scalarFunctions;
  }

  /**
   * Returns the list of load combinations.
   * @return the list of load combinations
   */
  public ArrayList<LoadCombination> getLoadCombinationsList() {
    return loadCombinationsList;
  }

  /**
   * Set the list of load combinations.
   * @param loadCombinations the load combinations to set
   */
  public void setLoadCombinationsList(ArrayList<LoadCombination> loadCombinations) {
    this.loadCombinationsList = loadCombinations;
  }

  /**
   * Reads the root element from a xml file.
   * @param filename The File Name that will be read
   * @return The xml file root element - an Axiom OMElement object
   * @throws Exception An Exception can be thrown
   */
  public static OMElement readXmlFile(String filename) throws Exception {
    // create the parser
    XMLStreamReader parser;
    try {
      // TODO validation
      // Validates The XML file
      //      String validationMsg = ValidateSaxStream.validateXmlDataModel("file:///" + filename);
      //      if (validationMsg.startsWith("Not validated!")) {
      //        Exception e = new Exception(validationMsg);
      //        IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
      //        IConsole.println("Exception:\n" + e.getMessage());
      //        IConsole.setShow(true);
      //        IConsole.getConsole().setVisible(true);
      //      }
      parser = XMLInputFactory.newInstance().createXMLStreamReader(new FileInputStream(filename));

      // create the builder
      StAXOMBuilder builder = new StAXOMBuilder(parser);

      // create the document element to send to the webservice (read from
      // the file)!
      OMElement elem = builder.getDocumentElement();
      return elem;
    } catch (Exception e) {
      IConsole.println("Error reading Xml File: method readXmlFile(String filename)");
      IConsole.println("Exception:\n" + e.getLocalizedMessage());
      IConsole.setShow(true);
      IConsole.getConsole().setVisible(true);
      throw new Exception(e.getLocalizedMessage());
    }
  } // end of readXmlFile

  /**
   * Serializes the root OMElement into a XML file.
   * @param resultFile The name of the output file.
   */
  public void serializeTreeIntoXmlDocument(String resultFile) {
    try {
      // setting output properties (indentation and so on...)
      XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
      factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);

      // creating a factory
      OMFactory fac = OMAbstractFactory.getOMFactory();

      // creating a new document element
      OMDocument doc = fac.createOMDocument();

      // filling the document (xml header)
      doc.setXMLVersion(OMDocument.XML_11);
      doc.setOMDocumentElement(docOutput);

      // preparing to write the file
      OutputStream os = new FileOutputStream(resultFile);
      XMLStreamWriter writer = factory.createXMLStreamWriter(os);

      // serialize the xml
      doc.serializeAndConsume(writer);

      // close the file
      os.flush();
      os.close();
    } catch (Exception e) {
      System.out.println("Problem serializing the Insane OMElement ");
      System.out.println(e.getLocalizedMessage());
      System.exit(1);
    }
  } // end of serializeTreeIntoXMLDocument

  /**
   * Return the path.
   * @return the path
   */
  public String getPath() {
    return path;
  }

  /**
   * Set the path.
   * @param path the path to set
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Return the file name.
   * @return the fileName
   */
  public String getFileName() {
    return fileName;
  }

  /**
   * Set the file name.
   * @param fileName the fileName to set
   */
  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  /**
   * Return the sub-path.
   * @return the subPath
   */
  public String getSubPath() {
    return subPath;
  }

  /**
   * Set the sub-path.
   * @param subPath the subPath to set
   */
  public void setSubPath(String subPath) {
    this.subPath = subPath;
  }

  /**
   * Return the extension.
   * @return the extension
   */
  public String getExtension() {
    return extension;
  }

  /**
   * Set the extension.
   * @param extension the extension to set
   */
  public void setExtension(String extension) {
    this.extension = extension;
  }

  @Override
  public void update(Observable o, Object arg) {
    // TODO Auto-generated method stub

  }
  
  /**
   * Create an instance for each type of persistence.
   * @param type of persistence
   * @return instance of persistence
   */
  public static Persistence createInstance(String type) {
    if (type.equals("CoupledMeshfreeFemModel") || type.equals("CoupledSmoothedPimMeshfreeFemModel")) {
      return new CoupledMeshfreeFemModelPersistenceAsXml();
    } else if (type.equals("MeshfreeModel") || type.equals("SmoothedPimMeshfreeModel")) {
      return new DiscreteModelPersistenceAsXml();
    } else {
      return null;
    }
  }

  public abstract void setCsvPath(String absolutePath);

  public abstract void setCsvBaseFileName(String aux);

  public abstract void fillCsvFilesFromInputData();

  public abstract void fillVtkFilesFromInputData();

}
