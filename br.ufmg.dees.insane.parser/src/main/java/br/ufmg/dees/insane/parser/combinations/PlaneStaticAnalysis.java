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

package br.ufmg.dees.insane.parser.combinations;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStress;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlane;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlaneStrain;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlaneStress;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStrainPhaseFieldMonolithicSolver;
import br.ufmg.dees.insane.analysismodel.PlaneStrainPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldMonolithicSolver;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.SquareMicrocontinuum;
import br.ufmg.dees.insane.materialmedia.material.DruckerPrager;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MaterialKeys;
import br.ufmg.dees.insane.materialmedia.material.MicromorphicLinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.PolarVonMises;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeBorstMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMisesDruckerPragerMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffea;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.element.TriangularInterfaceElement;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.MicromorphicMediaParametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.MicromorphicMediaPhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Parametric;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.TrigonometricEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemPhysicallyNonLinear;
import br.ufmg.dees.insane.model.modeldatamanager.LocalizationAnalysisDataManager;
import br.ufmg.dees.insane.solution.PhaseFieldStaticEquilibriumPath;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.iterativestrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativestrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativestrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.WorkControl;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.solveradapter.GfemSolverAdapter;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedSolverPetsc;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.DomainAreaLoad;
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * A class to combine the numerical core classes resulting in a plane static
 * analysis by FEM or GFEM.
 * 
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro &
 *         Leandro Lopes.
 * @since 17/03/2015
 * @version 25/06/2015
 */
public class PlaneStaticAnalysis extends Combinable implements Serializable {

  private static final long serialVersionUID = 1L;

  private boolean isGfem = false;

  private boolean withCrackPropagation = false;

  private boolean onlyOneCrack = false;

  private boolean isLocalizationAnalysisOn = false;

  /* The keys of the applicable constitutive models */

  public static final String LINEAR_ANALYSIS = "Linear Analysis - LinearElasticConstModel";
  public static final String FIXED_SMEARED_CRACKING = "Smeared Cracking - Fixed smeared crack";
  // FixedsmearedcrackCrackCSDA
  public static final String FIXED_SMEARED_CRACKING_CRACK_CSDA = "Smeared Cracking - Fixed smeared crack_CrackCSDA";
  public static final String ROTATING_SMEARED_CRACKING = "Smeared Cracking - Rotating smeared crack";
  public static final String SLFICM_MAZARS = "Isotropic Damage - SLFICM_Mazars";
  public static final String SLFICM_SI_DAMAGE_DEVREE = "Isotropic Damage - SLFICM_SIDamage_DeVree";
  public static final String SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE = "Isotropic Damage - SLFICM_SIDamage_LemaitreChaboche";
  public static final String SLFICM_MAZARS_LEMAITRE = "Isotropic Damage - SLFICM_MazarsLemaitre";
  public static final String SLFICM_SIMO_JU = "Isotropic Damage - SLFICM_SimoJu";
  public static final String SLFICM_IFI_DAMAGE = "Isotropic Damage - SLFICM_IFIDamage";
  public static final String SLFICM_JU = "Isotropic Damage - SLFICM_Ju";
  public static final String SLFICM_SI_DAMAGE_MAZARS = "Isotropic Damage - SLFICM_SIDamage_Mazars";
  public static final String SLFOCM_SO_DAMAGE_DEBORST = "Orthotropic Damage - SLFOCM_SODamage_DeBorst";
  public static final String SLFEPCM_LEMAITRE = "Elastoplastic Damage - SLFEPCM_Lemaitre";
  public static final String SLFOCM_PLASTICITY_VONMISES = "Plasticity - SLFOCM_Plasticity_VonMises";
  public static final String SLFEPCM_MIX_HARDENING_VONMISES = "Plasticity - SLFEPCM_Mix_Hardening_VonMises";
  public static final String SLFEPCM_DRUCKER_PRAGER = "Plasticity - SLFEPCM_DruckerPrager";
  public static final String SLFEPCM_RANKINE = "Plasticity - SLFEPCM_Rankine";
  public static final String SLFEPCM_MICROMORPHIC_PLASTICITY_VONMISES = "Plasticity - SLFEPCMMicropolarVonMises";
  public static final String MLFOCM_THEMODYNAMICAL_FORCE_DAMAGE = "Themodynamical Damage - MLFOCM_Themodynamical_Force_Damage";
  public static final String SLFOCM_PSEUDO_RANKINE = "Orthotropic Damage - SLFOCM_PseudoRankine";
  public static final String MLFICM_BD_DAMAGE_MODEL = "BiDissipative Damage - MLFICM_BD_DamageModel";
  public static final String MLFICM_VOLUMETRIC_DAMAGE_MODEL = "Volumetric Damage - MLFICM_Volumetric_DamageModel";
  public static final String MLFICM_VOLUMETRIC_DEVIATORIC_DAMAGE_MODEL = "Volumetric Damage - MLFICM_Volumetric_Deviatoric_DamageModel";
  // New models
  public static final String SLFICM_MAZARS_DRUCKER_PRAGER = "Isotropic Damage - SlfiCm_MazarsDruckerPrager";
  public static final String SLFICM_MODIFIED_MAZARS_DRUCKER_PRAGER = "Isotropic Damage - SlfiCm_ModifiedMazarsDruckerPrager";
  public static final String SLFICM_MAZARS_MISES_DRUCKER_PRAGER = "Isotropic Damage - SlfiCm_MazarsMisesDruckerPrager";
  // SimoJuCrackCSDA
  public static final String SLFICM_SIMO_JU_CRACK_CSDA = "Isotropic Damage - SLFICM_SimoJu_CrackCSDA";
  // DamageMazarsCrackCSDA
  public static final String SLFICM_SI_DAMAGE_MAZARS_CRACK_CSDA = "Isotropic Damage - SLFICM_SIDamage_Mazars_CrackCSDA";
  // Phase-field models
  public static final String MON_PF_ISOTROPIC = "Monolithic Phase Field - MON_PF_Isotropic";
  public static final String STG_PF_ISOTROPIC = "Staggered Phase Field - STG_PF_Isotropic";
  public static final String STG_PF_ISOTROPIC_KAPPA0 = "Staggered Phase Field - STG_PF_Isotropic_Kappa0";
  public static final String STG_PF_LANCIONI = "Staggered Phase Field - STG_PF_Lancioni";
  public static final String STG_PF_MIEHE = "Staggered Phase Field - STG_PF_Miehe";
  public static final String STG_PF_AMOR = "Staggered Phase Field - STG_PF_Amor";
  public static final String STG_PF_WU2013 = "Staggered Phase Field - STG_PF_Wu2013";
  public static final String STG_PF_WU2018 = "Staggered Phase Field - STG_PF_Wu2018";

  /**
   * Default constructor.
   */
  public PlaneStaticAnalysis() {

  }

  /**
   * Constructs a Plane Static Analysis By FEM or GFEM and assigns the chosen
   * analysis model.
   * 
   * @param analysisModelLabel the label of the chosen analysis model
   */
  public PlaneStaticAnalysis(String analysisModelLabel) {
    this.setAnalysisModel(analysisModelLabel);

    this.setConstitutiveModel(null);
    super.setMaterialsMap(new HashMap<String, Material>());
    super.setDegenerationsMap(new HashMap<String, Degeneration>());
    super.setEnrichmentMap(new HashMap<String, EnrichmentType>());
    super.setDiscontinuityMap(new HashMap<String, LinkedList<Vertex>>());

    // Setting the default Degeneration
    this.addDegeneration("Section", "PrescribedDegeneration", this.getValidDegenerationMap("PrescribedDegeneration"));

    // setting problemDriver
    super.setProblemDriver(null);

    // setting loading
    super.setLoadings(new ArrayList<Loading>());
    ArrayList<LoadCombination> combinationList = new ArrayList<LoadCombination>();
    LoadCombination loadCombination = new LoadCombination("LoadCombination1");
    combinationList.add(loadCombination);
    super.setLoadCombinations(combinationList);
    super.setLoadCases(new ArrayList<LoadCase>());

    // setting enrichment
    this.addEnrichment("E1-PolynomialEnrichment", "PolynomialEnrichment");
    ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
    enrichmentParametersX.add(0);
    ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
    enrichmentParametersY.add(0);
    ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
    enrichmentParametersZ.add(0);
    ((PolynomialEnrichment) this.getEnrichmentMap().get("E1-PolynomialEnrichment")).setEnrichmentParameters(enrichmentParametersX, enrichmentParametersY, enrichmentParametersZ);
  }

  @Override
  public String getLabel() {
    return "Plane Static Analysis";
  }

  @Override
  protected ArrayList<AnalysisModel> getValidAnalysisModelsFromInsane() {
    ArrayList<AnalysisModel> anlModelList = new ArrayList<AnalysisModel>();
    anlModelList.add(new PlaneStress());
    anlModelList.add(new PlaneStrain());
    anlModelList.add(new Axisymmetric());
    anlModelList.add(new MicromorphicMediaPlaneStress());
    anlModelList.add(new MicromorphicMediaPlaneStrain());
    return anlModelList;
  }

  @Override
  public String[] getConstitutiveModelTypes() {
    String[] types = new String[35];
    types[0] = PlaneStaticAnalysis.LINEAR_ANALYSIS;
    types[1] = PlaneStaticAnalysis.FIXED_SMEARED_CRACKING;
    types[2] = PlaneStaticAnalysis.ROTATING_SMEARED_CRACKING;
    types[3] = PlaneStaticAnalysis.SLFICM_MAZARS;
    types[4] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_DEVREE;
    types[5] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE;
    types[6] = PlaneStaticAnalysis.SLFICM_MAZARS_LEMAITRE;
    types[7] = PlaneStaticAnalysis.SLFICM_SIMO_JU;
    types[8] = PlaneStaticAnalysis.SLFICM_IFI_DAMAGE;
    types[9] = PlaneStaticAnalysis.SLFICM_JU;
    types[10] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS;
    types[11] = PlaneStaticAnalysis.SLFOCM_SO_DAMAGE_DEBORST;
    types[12] = PlaneStaticAnalysis.SLFEPCM_LEMAITRE;
    types[13] = PlaneStaticAnalysis.SLFOCM_PLASTICITY_VONMISES;
    types[14] = PlaneStaticAnalysis.SLFEPCM_MIX_HARDENING_VONMISES;
    types[15] = PlaneStaticAnalysis.SLFEPCM_DRUCKER_PRAGER;
    types[16] = PlaneStaticAnalysis.SLFEPCM_RANKINE;
    // types[] = PlaneStaticAnalysis.SLFEPCM_MICROMORPHIC_PLASTICITY_VONMISES;
    types[17] = PlaneStaticAnalysis.MLFOCM_THEMODYNAMICAL_FORCE_DAMAGE;
    types[18] = PlaneStaticAnalysis.SLFOCM_PSEUDO_RANKINE;
    // types[] = PlaneStaticAnalysis.MLFICM_BD_DAMAGE_MODEL;
    types[19] = PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DAMAGE_MODEL;
    types[20] = PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DEVIATORIC_DAMAGE_MODEL;
    types[21] = PlaneStaticAnalysis.SLFICM_MAZARS_DRUCKER_PRAGER;
    types[22] = PlaneStaticAnalysis.SLFICM_MODIFIED_MAZARS_DRUCKER_PRAGER;
    types[23] = PlaneStaticAnalysis.SLFICM_MAZARS_MISES_DRUCKER_PRAGER;
    types[24] = PlaneStaticAnalysis.SLFICM_SIMO_JU_CRACK_CSDA;
    types[25] = PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS_CRACK_CSDA;
    types[26] = PlaneStaticAnalysis.FIXED_SMEARED_CRACKING_CRACK_CSDA;
    types[27] = PlaneStaticAnalysis.MON_PF_ISOTROPIC;
    types[28] = PlaneStaticAnalysis.STG_PF_ISOTROPIC;
    types[29] = PlaneStaticAnalysis.STG_PF_ISOTROPIC_KAPPA0;
    types[30] = PlaneStaticAnalysis.STG_PF_LANCIONI;
    types[31] = PlaneStaticAnalysis.STG_PF_MIEHE;
    types[32] = PlaneStaticAnalysis.STG_PF_AMOR;
    types[33] = PlaneStaticAnalysis.STG_PF_WU2013;
    types[34] = PlaneStaticAnalysis.STG_PF_WU2018;
    return types;
  }

  @Override
  public ArrayList<String> getValidIterativeStrategyTypes() {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      ArrayList<String> m = new ArrayList<String>();
      m.add("Not Supported");
      return m;
    } else {
      return super.getValidIterativeStrategyTypes();
    }
  }

  @Override
  public String[] getIterativeStrategyKeys(String key) {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      String[] isKeys = new String[1];
      isKeys[0] = "Not Supported";
      return isKeys;
    } else {
      return super.getIterativeStrategyKeys(key);
    }
  }

  @Override
  protected ArrayList<IterativeStrategy> getValidIterativeStrategyFromInsane() {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      return null;
    } else {
      ArrayList<IterativeStrategy> iteStratList = new ArrayList<IterativeStrategy>();
      iteStratList.add(new LoadControl());
      iteStratList.add(new DisplacementControl());
      iteStratList.add(new GeneralizedDisplacementControl());
      iteStratList.add(new CilindricalArcLengthControl());
      iteStratList.add(new UpdateOrthogonalArcLengthControl());
      iteStratList.add(new InitialOrthogonalArcLengthControl());
      iteStratList.add(new OrthogonalResidueControl());
      iteStratList.add(new WorkControl());
      return iteStratList;
    }
  }

  @Override
  public String[] getValidStepsFromInsane() {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      String[] keys = new String[1];
      keys[0] = "Not Supported";
      return keys;
    } else if (this.getAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      String[] keys = new String[2];
      keys[0] = "PhaseFieldStandardNewtonRaphsonStaggeredSolver";
      keys[1] = "PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver";
      keys[2] = "PhaseFieldBoundConstrainedSolverPetsc";
      return keys;
    } else {
      String[] keys = new String[2];
      keys[0] = "StandardNewtonRaphson";
      keys[1] = "ModifiedNewtonRaphson";
      return keys;
    }
  }

  @Override
  protected Step getStep(String key) {
    if (key.equals("StandardNewtonRaphson")) {
      return new StandardNewtonRaphson();
    }
    if (key.equals("ModifiedNewtonRaphson")) {
      return new ModifiedNewtonRaphson();
    }
    if (key.equals("PhaseFieldStandardNewtonRaphsonStaggeredSolver")) {
      return new PhaseFieldStandardNewtonRaphsonStaggeredSolver();
    }
    if (key.equals("PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver")) {
      return new PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver();
    }
    if (key.equals("PhaseFieldBoundConstrainedSolverPetsc")) {
      return new PhaseFieldBoundConstrainedSolverPetsc();
    }
    return null;
  }

  @Override
  public String[] getSolutionValues() {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      SteadyState sol = new SteadyState();
      return sol.getKeys();
    } else if (this.getAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      PhaseFieldStaticEquilibriumPath sol = new PhaseFieldStaticEquilibriumPath();
      return sol.getKeys();
    } else {
      StaticEquilibriumPath sol = new StaticEquilibriumPath();
      return sol.getKeys();
    }
  }

  @Override
  public Solution getSolution() {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      SteadyState sep = new SteadyState();
      if (isGfem) {
        sep.setSolverType(SolverType.BabuskaPccgDiag);
      }
      return sep;
    } else {
      IterativeStrategy[] is = new IterativeStrategy[1];
      is[0] = this.getIterativeStrategy((String) this.getSolutionMap().get(StaticEquilibriumPath.ITERATIVE_STRATEGY));

      this.getSolutionMap().put(LoadControl.LOAD_FACTOR, Double.parseDouble((String) (this.getSolutionMap().get(LoadControl.LOAD_FACTOR))));

      if (is[0] instanceof DisplacementControl) {
        this.getSolutionMap().put(DisplacementControl.DIRECTION_CONTROL, Integer.parseInt((String) (this.getSolutionMap().get(DisplacementControl.DIRECTION_CONTROL))));
      }

      is[0].setIterativeStrategy(this.getSolutionMap());

      this.getSolutionMap().put(StaticEquilibriumPath.ITERATIVE_STRATEGY, is);

      Step step = this.getStep((String) this.getSolutionMap().get("STEP"));
      if (isGfem) {
        step.setSolverAdapter(new GfemSolverAdapter());
      } else {
        step.setSolverAdapter(new FemSolverAdapter());
      }
      this.getSolutionMap().put(StaticEquilibriumPath.STEP, step);

      this.getSolutionMap().put(StaticEquilibriumPath.NUM_MAX_ITERATIONS, Integer.parseInt((String) (this.getSolutionMap().get(StaticEquilibriumPath.NUM_MAX_ITERATIONS))));
      this.getSolutionMap().put(StaticEquilibriumPath.NUM_MAX_STEPS, Integer.parseInt((String) (this.getSolutionMap().get(StaticEquilibriumPath.NUM_MAX_STEPS))));
      this.getSolutionMap().put(StaticEquilibriumPath.CONVERGENCE_TYPE, Byte.parseByte((String) (this.getSolutionMap().get(StaticEquilibriumPath.CONVERGENCE_TYPE))));
      this.getSolutionMap().put(StaticEquilibriumPath.TOLERANCE, Double.parseDouble((String) (this.getSolutionMap().get(StaticEquilibriumPath.TOLERANCE))));

      if (this.getAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        PhaseFieldStaticEquilibriumPath sep = new PhaseFieldStaticEquilibriumPath();
        this.getSolutionMap().put(PhaseFieldStaticEquilibriumPath.GLOBAL_TOLERANCE, Double.parseDouble((String) (this.getSolutionMap().get(PhaseFieldStaticEquilibriumPath.GLOBAL_TOLERANCE))));
        sep.setStaticEquilibriumPath(this.getSolutionMap());
        return sep;
      }

      StaticEquilibriumPath sep = new StaticEquilibriumPath();
      sep.setStaticEquilibriumPath(this.getSolutionMap());
      return sep;
    }
  }

  @Override
  public String getSolutionName() {
    if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
      return "SteadyState";
    } else if (this.getAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      return "PhaseFieldStaticEquilibriumPath";
    } else {
      return "StaticEquilibriumPath";
    }
  }

  @Override
  protected ArrayList<Degeneration> getValidDegenerationsFromInsane() {
    ArrayList<Degeneration> degenerationsList = Degeneration.getCombinables(this.getAnalysisModel());
    return degenerationsList;
  }

  @Override
  public ArrayList<String> getValidDegenerationTypes() {
    ArrayList<Degeneration> degenerationList = this.getValidDegenerationsFromInsane();
    ArrayList<String> m = new ArrayList<String>();
    for (int i = 0; i < degenerationList.size(); i++) {
      if (degenerationList.get(i) instanceof PrescribedDegeneration) {
        m.add(degenerationList.get(i).getClass().getSimpleName());
      }
    }
    return m;
  }

  @Override
  public Object getValidDegenerationMap(String s) {
    ArrayList<Degeneration> degenerationList = this.getValidDegenerationsFromInsane();
    Degeneration deg = null;
    for (int i = 0; i < degenerationList.size(); i++) {
      // TODO change ".getName().substring(47);" to ".getSimpleName();" and
      // check errors
      String aux = degenerationList.get(i).getClass().getName().substring(47);
      if (aux.equals(s)) {
        deg = degenerationList.get(i);
        i = degenerationList.size();
      }
    }

    Object values = null;
    HashMap<Object, Object> map = new HashMap<Object, Object>();
    if (deg instanceof PrescribedDegeneration) {
      map.putAll(deg.getDegenerationValues(this.getAnalysisModel()));
    } else {
      map.putAll(deg.getDegenerationValues());
    }
    values = map;

    return values;
  }

  @SuppressWarnings("unchecked")
  @Override
  public void addDegeneration(String label, String instance, Object values) {
    if (instance.equals("PrescribedDegeneration")) {
      PrescribedDegeneration deg = new PrescribedDegeneration();
      deg.setOriginalLabel(label);
      deg.setHeight(0.0);
      deg.setDegenerationValues2((HashMap<String, Double>) values);
      this.getDegenerationsMap().put(label, deg);
    } else if (instance.equals("PhaseFieldPrescribedDegeneration")) {
      PrescribedDegeneration deg = new PhaseFieldPrescribedDegeneration();
      deg.setOriginalLabel(label);
      deg.setHeight(0.0);
      deg.setDegenerationValues2((HashMap<String, Double>) values);
      this.getDegenerationsMap().put(label, deg);
    }
  }

  @Override
  public HashMap<String, Double> getDegenerationValues(String key) {
    HashMap<String, Double> map = new HashMap<String, Double>();
    if (this.getDegenerationsMap().keySet().contains(key)) {
      if (this.getDegenerationsMap().get(key) instanceof PrescribedDegeneration) {
        map = this.getDegenerationsMap().get(key).getDegenerationValues();
      }
    }
    return map;
  }

  @Override
  public void setDegenerationValues(String label, String key, double value) {
    if (this.getDegenerationsMap().get(label) instanceof PrescribedDegeneration) {
      ((PrescribedDegeneration) this.getDegenerationsMap().get(label)).setDegenerationValues2(key, value);
    }
  }

  @Override
  public void addMaterial(String label, String instance, HashMap<String, Double> map) {
    if (this.getAnalysisModel() instanceof MicromorphicMediaPlane && !instance.equals(MicromorphicLinearElasticIsotropic.class.getSimpleName())) {
      map.put(MaterialKeys.L_CH, 0.05); // Default: l_ch = 50 mm
      super.addMaterial(label, instance, map);
      super.getMaterialsMap().get(label).setMicrocontinuumGeometry(SquareMicrocontinuum.DESCRIPTION);
    } else {
      super.addMaterial(label, instance, map);
    }
  }

  @Override
  public void setMaterialValues(String label, String key, double value) {
    this.getMaterialsMap().get(label).setMaterialValues(key, value);
  }

  @Override
  public void setMaterialAtDegeneration(String label, String instance, String mat) {
    if (instance.equals("PrescribedDegeneration") || instance.equals("PhaseFieldPrescribedDegeneration")) {
      ((PrescribedDegeneration) this.getDegenerationsMap().get(label)).setMaterial(this.getMaterialsMap().get(mat));
    }
  }

  @Override
  public ArrayList<String> getUsedMaterialsList() {
    ArrayList<String> keysDegenerations = new ArrayList<String>();
    keysDegenerations.addAll(this.getDegenerationsMap().keySet());
    ArrayList<String> usedMat = new ArrayList<String>();
    for (int i = 0; i < keysDegenerations.size(); i++) {
      Degeneration deg = this.getDegenerationsMap().get(keysDegenerations.get(i));
      if (deg instanceof PrescribedDegeneration) {
        usedMat.add(this.getMaterialKey(deg.getMaterial()));
      }
    }

    return usedMat;
  }

  @Override
  public String getMaterialOfDegeneration(String deg) {
    Degeneration degeneretion = this.getDegenerationsMap().get(deg);
    String mat = "";
    if (degeneretion instanceof PrescribedDegeneration) {
      mat = this.getMaterialKey(degeneretion.getMaterial());
    }

    return mat;
  }

  @Override
  public FemModel buildFemModel(HalfEdgeDataStructure dataStructure) {
    isGfem = false;
    FemModel model;
    ArrayList<String> dofLabels = super.getAnalysisModelDofLabels().getPointValue();

    // the constitutive models
    String text = null;

    if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.LINEAR_ANALYSIS)) {
      text = LinearElasticConstModel.class.getSimpleName();
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.FIXED_SMEARED_CRACKING)) {
      text = "MLFOCM_SCM_FD";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.FIXED_SMEARED_CRACKING_CRACK_CSDA)) {
      text = "MLFOCM_SCM_FD_CrackCSDA";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.ROTATING_SMEARED_CRACKING)) {
      text = "MLFOCM_SCM_RD";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS)) {
      text = "SLFICM_Mazars";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_DEVREE)) {
      text = "SLFICM_SIDamage_DeVree";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE)) {
      text = "SLFICM_SIDamage_LemaitreChaboche";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_LEMAITRE)) {
      text = "SLFICM_MazarsLemaitre";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU)) {
      text = "SLFICM_SimoJu";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_IFI_DAMAGE)) {
      text = "SLFICM_IFIDamage";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_JU)) {
      text = "SLFICM_Ju";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS)) {
      text = "SLFICM_SIDamage_Mazars";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_SO_DAMAGE_DEBORST)) {
      text = "SLFOCM_SODamage_DeBorst";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_LEMAITRE)) {
      text = "SLFEPCM_Lemaitre";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_PLASTICITY_VONMISES)) {
      text = "SLFOCM_Plasticity_VonMises";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_MIX_HARDENING_VONMISES)) {
      text = "SLFEPCM_Mix_Hardening_VonMises";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_DRUCKER_PRAGER)) {
      text = "SLFEPCM_DruckerPrager";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_RANKINE)) {
      text = "SLFEPCM_Rankine";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_MICROMORPHIC_PLASTICITY_VONMISES)) {
      text = "SLFEPCM_Micromorphic_Plasticity_VonMises";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFOCM_THEMODYNAMICAL_FORCE_DAMAGE)) {
      text = "MLFOCM_Themodynamical_Force_Damage";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_PSEUDO_RANKINE)) {
      text = "SLFOCM_PseudoRankine";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFICM_BD_DAMAGE_MODEL)) {
      text = "MLFICM_BD_DamageModel";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DAMAGE_MODEL)) {
      text = "MLFICM_Volumetric_DamageModel";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DEVIATORIC_DAMAGE_MODEL)) {
      text = "MLFICM_Volumetric_Deviatoric_DamageModel";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_DRUCKER_PRAGER)) {
      text = "SLFICM_MazarsDruckerPrager";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MODIFIED_MAZARS_DRUCKER_PRAGER)) {
      text = "SLFICM_ModifiedMazarsDruckerPrager";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_MISES_DRUCKER_PRAGER)) {
      text = "SLFICM_MazarsMisesDruckerPrager";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU_CRACK_CSDA)) {
      text = "SLFICM_SimoJu_CrackCSDA";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS_CRACK_CSDA)) {
      text = "SLFICM_SIDamage_Mazars_CrackCSDA";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MON_PF_ISOTROPIC)) {
      text = "Mon_Pf_Isotropic";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_ISOTROPIC)) {
      text = "Stg_Pf_Isotropic";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_ISOTROPIC_KAPPA0)) {
      text = "Stg_Pf_Isotropic_Kappa0";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_LANCIONI)) {
      text = "Stg_Pf_Lancioni";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_MIEHE)) {
      text = "Stg_Pf_Miehe";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_AMOR)) {
      text = "Stg_Pf_Amor";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_WU2013)) {
      text = "Stg_Pf_Wu2013";
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_WU2018)) {
      text = "Stg_Pf_Wu2018";
    }

    this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

    // TODO: check it for PF
    // Checks whether the analysis is by FEM or GFEM
    if (withCrackPropagation) {
      isGfem = true;
    } else if (super.getDiscontinuitiesKeys().size() != 0) {
      isGfem = true;
    } else {
      for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
        if (dataStructure.getVerticesList().get(i).getValues().containsKey(Node.ENRICHMENT_TYPE)) {
          isGfem = true;
          break;
        }
      }
    }

    // TODO: check it for PF
    if (!isGfem) {
      // The model
      model = new FemModel();

      // the Model label
      model.setLabel(dataStructure.getId());

      if (isLocalizationAnalysisOn) {
        LocalizationAnalysisDataManager localizationDm = new LocalizationAnalysisDataManager(model);
        localizationDm.setActive(isLocalizationAnalysisOn);
        model.setLocalizationDataManager(localizationDm);
      }

      // setting problemDriver
      if (this.getConstitutiveModel() instanceof LinearElasticConstModel) {
        if (!(this.getAnalysisModel() instanceof MicromorphicMediaPlane)) {
          super.setProblemDriver(new Parametric());
        } else {
          super.setProblemDriver(new MicromorphicMediaParametric());
        }
      } else if (this.getConstitutiveModel() instanceof PhaseFieldConstitutiveModel) {
        super.setProblemDriver(new PhaseFieldPhysicallyNonLinear());
      } else {
        if (!(this.getAnalysisModel() instanceof MicromorphicMediaPlane)) {
          super.setProblemDriver(new PhysicallyNonLinear());
        } else {
          super.setProblemDriver(new MicromorphicMediaPhysicallyNonLinear());
        }
      }
      model.setProblemDriver(this.getProblemDriver());

      // the analysis model
      model.setGlobalAnalysisModel(this.getAnalysisModel());
      model.add(this.getAnalysisModel());

      ArrayList<String> dofLabelsWithAdditionals = new ArrayList<>();
      dofLabelsWithAdditionals.addAll(dofLabels);
      if (this.getAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
        StringPointValues additionalDofs = ((PhaseFieldStaggeredAnalysisModel) this.getAnalysisModel()).getAdditionalDofLabels();
        for (int i = 0; i < additionalDofs.getSize(); i++) {
          dofLabelsWithAdditionals.add(additionalDofs.getPointValue(i));
        }

      }
      // creating the nodes
      for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
        Vertex vertex = dataStructure.getVerticesList().get(i);
        Node node = new Node();

        node.setLabel(vertex.getId());
        node.setPoint(vertex.getCoords());

        StringPointValues availableDofs = new StringPointValues();
        availableDofs.setPoint(vertex.getCoords());

        BooleanPointValues restraints = new BooleanPointValues();
        restraints.setPoint(vertex.getCoords());

        DoublePointValues springs = new DoublePointValues();
        springs.setPoint(vertex.getCoords());

        DoublePointValues preDisplacements = new DoublePointValues();
        preDisplacements.setPoint(vertex.getCoords());

        StringPointValues masterSlaveDofs = new StringPointValues();
        masterSlaveDofs.setPoint(vertex.getCoords());

        for (int j = 0; j < dofLabelsWithAdditionals.size(); j++) {

          availableDofs.addPointValue(dofLabelsWithAdditionals.get(j));

          try {
            restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dofLabelsWithAdditionals.get(j)));
          } catch (NullPointerException e) {
            restraints.addPointValue(false);
          }

          try {
            springs.addPointValue((Double) vertex.getValue("SPRING-" + dofLabelsWithAdditionals.get(j)));
          } catch (NullPointerException e) {
            springs.addPointValue(0.0);
          }

          try {
            preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dofLabelsWithAdditionals.get(j)));
          } catch (NullPointerException e) {
            preDisplacements.addPointValue(0.0);
          }

          try {
            if (!((String) vertex.getValue("MASTER_SLAVE_DOF-" + dofLabelsWithAdditionals.get(j))).equals("null")) {
              masterSlaveDofs.addPointValue((String) vertex.getValue("MASTER_SLAVE_DOF-" + dofLabelsWithAdditionals.get(j)));
            } else {
              masterSlaveDofs.addPointValue("false");
            }
          } catch (NullPointerException e) {
            masterSlaveDofs.addPointValue("false");
          }
        }

        node.setNodeValues(Node.DOF_LABELS, availableDofs);
        node.setNodeValues(Node.RESTRAINTS, restraints);
        node.setNodeValues(Node.COEFFICIENTS_C, springs);
        node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
        node.setNodeValues(Node.MASTER_SLAVE_DOF, masterSlaveDofs);
        node.setAngle(0.0);
        model.add(node);
      }

      // creating the elements
      ArrayList<Vertex> incidence = new ArrayList<Vertex>();

      for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
        Face face = dataStructure.getFacesList().get(i);
        ParametricElement element = null;

        if (face.getLoopList().get(0).getHalfEdgeList().size() == 3) {
          if (face.getValues().containsKey("Interface")) {
            element = new TriangularInterfaceElement();
          } else {
            element = new Triangular();
          }
        } else {
          element = new Quadrilateral();
        }

        element.setLabel(face.getId());
        element.setAnalysisModel(super.getAnalysisModel());
        element.setProblemDriver(super.getProblemDriver());
        if (element instanceof Triangular) {
          element.setShape(super.getNcsTriangularShape());
        } else {
          element.setShape(super.getNcsQuadrilateralShape());
        }
        element.setConstitutiveModel(super.getConstitutiveModel());

        // *********************************************************************

        if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU_CRACK_CSDA) || this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS_CRACK_CSDA)
            || this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.FIXED_SMEARED_CRACKING_CRACK_CSDA)) {
          if (!(element instanceof TriangularInterfaceElement)) {
            LinearElasticConstModel constModel = new LinearElasticConstModel();
            element.setConstitutiveModel(constModel);
          }
        }

        // *********************************************************************

        element.addDegeneration((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));

        if (!model.getDegenerationsList().contains((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")))) {
          model.add((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));
        }

        if (!model.getMaterialsList().contains(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial())) {
          model.add(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial());
        }

        if (!model.getConstitutiveModelsList().contains(element.getConstitutiveModel())) {
          model.add(element.getConstitutiveModel());
        }
        incidence.clear();
        HalfEdge halfEdge;
        for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++) {
          halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(j);
          incidence.add(halfEdge.getVertex());
          incidence.addAll(halfEdge.getInternalVertices());
        }
        incidence.addAll(face.getInternalVertices());

        ArrayList<ElementNode> list = new ArrayList<ElementNode>();
        for (int j = 0; j < incidence.size(); j++) {
          ElementNode elementNode = new ElementNode();
          elementNode.setNode(model.getNode(incidence.get(j).getId()));

          DoublePointValues preDisplacements = new DoublePointValues();
          preDisplacements.setPoint(incidence.get(j).getCoords());

          for (int k = 0; k < dofLabels.size(); k++) {
            try {
              preDisplacements.addPointValue((Double) incidence.get(j).getValue("PREDISPLACEMENT-" + dofLabels.get(k)));
            } catch (NullPointerException e) {
              preDisplacements.addPointValue(0.0);
            }
          }

          elementNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacements);
          elementNode.setAngle(0.0);
          list.add(elementNode);
        }

        element.setIncidence(list);
        model.add(element);
      }
    } else {
      // The model
      model = new GFemModel();

      // the Model label
      model.setLabel(dataStructure.getId());

      // setting problemDriver
      if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
        super.setProblemDriver(new GFemParametric());
      } else {
        super.setProblemDriver(new GFemPhysicallyNonLinear());
      }
      model.setProblemDriver(this.getProblemDriver());

      // the analysis model
      Plane analysisModel = null;
      if (this.getAnalysisModel() instanceof PlaneStress) {
        analysisModel = new GFemPlaneStress();
      } else if (this.getAnalysisModel() instanceof PlaneStrain) {
        analysisModel = new GFemPlaneStrain();
      } else if (this.getAnalysisModel() instanceof Axisymmetric) {
        // analysisModel = new
      }
      model.setGlobalAnalysisModel(analysisModel);
      model.add(analysisModel);

      // the enrichment list
      ArrayList<String> keysEnrichment = this.getEnrichmentsKeys();
      for (int i = 0; i < keysEnrichment.size(); i++) {
        ((GFemModel) model).add(this.getEnrichmentMap().get(keysEnrichment.get(i)));
      }

      // creating the nodes
      for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
        Vertex vertex = dataStructure.getVerticesList().get(i);
        Node node = new Node();

        // EnrichmentType
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        if (vertex.getValues().containsKey(Node.ENRICHMENT_TYPE)) {
          enrich.add((EnrichmentType) vertex.getValue(Node.ENRICHMENT_TYPE));
        }
        node.setNodeValues(Node.ENRICHMENT_TYPE, enrich);
        EnrichmentType enrichment;
        try {
          enrichment = enrich.get(0);
        } catch (Exception e) {
          enrichment = null;
        }

        // Scaling factor
        DoublePointValues dpv = new DoublePointValues();
        double h = 0.0;
        if (enrichment instanceof PolynomialEnrichment) {
          for (int j = 0; j < dataStructure.getFacesList().size(); j++) {
            Face face = dataStructure.getFacesList().get(j);
            if (face.contains(vertex)) {
              for (int k = 0; k < face.getLoopList().get(0).getHalfEdgeList().size(); k++) {
                double dist = vertex.distanceTo(face.getLoopList().get(0).getHalfEdgeList().get(k).getVertex());
                if (dist > h) {
                  h = dist;
                }
              }
            }
          }
        } else {
          h = 1.0;
        }
        dpv.addPointValue(h);
        node.setNodeValues(Node.SCALING_FACTOR, dpv);

        // Initializing LOCAL_ENRICHER
        StringPointValues spv = new StringPointValues();
        node.setNodeValues(Node.LOCAL_ENRICHER, spv);
        //

        node.setLabel(vertex.getId());
        node.setPoint(vertex.getCoords());

        BooleanPointValues restraints = new BooleanPointValues();
        restraints.setPoint(vertex.getCoords());

        DoublePointValues springs = new DoublePointValues();
        springs.setPoint(vertex.getCoords());

        DoublePointValues preDisplacements = new DoublePointValues();
        preDisplacements.setPoint(vertex.getCoords());

        ArrayList<String> enrichmentDofLabels = new ArrayList<String>();
        enrichmentDofLabels.addAll(dofLabels);

        if (enrichment instanceof CrackEnrichmentMode1) {
          // ux_crackTip e uy_crackTip
          for (int j = 0; j < 2; j++) {
            enrichmentDofLabels.add("e" + (j + 1));
          }
        } else if (enrichment instanceof GlobalLocalEnrichment) {
          // u_local e v_local
          for (int j = 0; j < 2; j++) {
            enrichmentDofLabels.add("e" + (j + 1));
          }
        } else if (enrichment instanceof PolynomialEnrichment) {
          // DOF_Originals * Monomials
          for (int j = 0; j < dofLabels.size() * ((PolynomialEnrichment) enrichment).getEnrichmentParametersX().size(); j++) {
            enrichmentDofLabels.add("e" + (j + 1));
          }
        } else if (enrichment instanceof TrigonometricEnrichment) {
          // DOF_Originals * Levels * 2 DOF_Additional
          for (int j = 0; j < dofLabels.size() * ((TrigonometricEnrichment) enrichment).getAssociateFrequency().size() * 2; j++) {
            enrichmentDofLabels.add("e" + (j + 1));
          }
        }

        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < enrichmentDofLabels.size(); j++) {
          spvDofLabels.addPointValue(enrichmentDofLabels.get(j));

          try {
            restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + enrichmentDofLabels.get(j)));
          } catch (NullPointerException e) {
            restraints.addPointValue(false);
          }

          try {
            springs.addPointValue((Double) vertex.getValue("SPRING-" + enrichmentDofLabels.get(j)));
          } catch (NullPointerException e) {
            springs.addPointValue(0.0);
          }

          try {
            preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + enrichmentDofLabels.get(j)));
          } catch (NullPointerException e) {
            preDisplacements.addPointValue(0.0);
          }
        }

        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
        node.setNodeValues(Node.RESTRAINTS, restraints);
        node.setNodeValues(Node.COEFFICIENTS_C, springs);
        node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
        node.setAngle(0.0);
        model.add(node);
      }

      // creating the elements
      ArrayList<Vertex> incidence = new ArrayList<Vertex>();

      for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
        Face face = dataStructure.getFacesList().get(i);
        ParametricElement element = null;

        if (face.getLoopList().get(0).getHalfEdgeList().size() == 3) {
          if (face.getValues().containsKey("Interface")) {
            element = new TriangularInterfaceElement();
          } else {
            element = new Triangular();
          }
        } else {
          element = new Quadrilateral();
        }

        element.setLabel(face.getId());
        element.setAnalysisModel(analysisModel);
        element.setProblemDriver(super.getProblemDriver());
        if (element instanceof Triangular) {
          element.setShape(super.getNcsTriangularShape());
        } else {
          element.setShape(super.getNcsQuadrilateralShape());
        }
        model.add(element.getShape());
        element.setConstitutiveModel(super.getConstitutiveModel());
        element.addDegeneration((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));

        if (!model.getDegenerationsList().contains((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")))) {
          model.add((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));
        }

        if (!model.getMaterialsList().contains(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial())) {
          model.add(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial());
        }

        if (!model.getConstitutiveModelsList().contains(element.getConstitutiveModel())) {
          model.add(element.getConstitutiveModel());
        }
        incidence.clear();
        HalfEdge halfEdge;
        for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++) {
          halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(j);
          incidence.add(halfEdge.getVertex());
          incidence.addAll(halfEdge.getInternalVertices());
        }
        incidence.addAll(face.getInternalVertices());

        ArrayList<ElementNode> list = new ArrayList<ElementNode>();
        for (int j = 0; j < incidence.size(); j++) {
          ElementNode elementNode = new ElementNode();
          elementNode.setNode(model.getNode(incidence.get(j).getId()));

          DoublePointValues preDisplacements = new DoublePointValues();
          preDisplacements.setPoint(incidence.get(j).getCoords());

          for (int k = 0; k < elementNode.getNode().getNodeValues(Node.PRE_STATE_VARIABLE).getSize(); k++) {
            try {
              preDisplacements.addPointValue((Double) elementNode.getNode().getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(k));
            } catch (NullPointerException e) {
              preDisplacements.addPointValue(0.0);
            }
          }

          elementNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacements);
          elementNode.setAngle(0.0);
          list.add(elementNode);
        }

        element.setIncidence(list);

        int[] defaultIo = element.getShape().getDerivedIntegrationOrder();
        int[] integrationOrder = new int[3];
        if (element instanceof Triangular) {
          for (int j = 0; j < defaultIo.length; j++) {
            integrationOrder[j] = 2 * defaultIo[j] + 1;
          }
        } else {
          for (int j = 0; j < defaultIo.length; j++) {
            integrationOrder[j] = 2 * defaultIo[j];
          }
        }
        element.setIntegrationOrder(integrationOrder);

        GFemElement elm = new GFemElement();
        elm.setParametricElm(element);

        model.add(elm);
      }
    }

    // setting the Loadings list
    for (int i = 0; i < this.getLoadings().size(); i++) {
      Loading loading = this.getLoadings().get(i);
      FemLoading newLoading = new FemLoading();

      newLoading.setLabel(loading.getId());

      // the nodal loads
      ArrayList<String> keysNodal = new ArrayList<String>();
      keysNodal.addAll(loading.getNodalLoads().keySet());
      HashMap<Node, PointValues> mapNodal = new HashMap<Node, PointValues>();
      if (!isGfem) {
        for (int j = 0; j < loading.getNodalLoads().keySet().size(); j++) {
          mapNodal.put(model.getNode(keysNodal.get(j)), loading.getNodalLoads().get(keysNodal.get(j)));
        }
      } else {
        for (int j = 0; j < loading.getNodalLoads().keySet().size(); j++) {
          int cont = model.getNode(keysNodal.get(j)).getNumberOfDegreesOfFreedom() - loading.getNodalLoads().get(keysNodal.get(j)).getSize();
          if (cont == 0) {
            mapNodal.put(model.getNode(keysNodal.get(j)), loading.getNodalLoads().get(keysNodal.get(j)));
          } else {
            DoublePointValues nodalLoad = new DoublePointValues(loading.getNodalLoads().get(keysNodal.get(j)));
            for (int k = 0; k < cont; k++) {
              nodalLoad.addPointValue(0.0);
            }
            mapNodal.put(model.getNode(keysNodal.get(j)), nodalLoad);
          }
        }
      }
      newLoading.setNodalValues(mapNodal);

      // the point loads and line loads on the edges of the element and the area
      // loads on the face of the element
      ArrayList<String> keysPLoad = new ArrayList<String>();
      keysPLoad.addAll(loading.getElementLoads().keySet());
      HashMap<Element, ArrayList<PointLoad>> mapPLoad = new HashMap<Element, ArrayList<PointLoad>>();
      HashMap<Element, ArrayList<ElementLoad>> mapLLoad = new HashMap<Element, ArrayList<ElementLoad>>();
      HashMap<Element, ArrayList<ElementLoad>> mapALoad = new HashMap<Element, ArrayList<ElementLoad>>();

      for (int j = 0; j < keysPLoad.size(); j++) {

        if (!(keysPLoad.get(j).startsWith("E"))) {

          Edge edge = null;

          for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
            if (keysPLoad.get(j).equals(dataStructure.getEdgesList().get(k).getId())) {
              edge = dataStructure.getEdgesList().get(k);
            }
          }

          double[][] m = { { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(), edge.getVStart().getCoords().getZ() },
              { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(), edge.getVEnd().getCoords().getZ() } };
          IMatrix matrix = new IMatrix(m);
          IMatrix rot = this.getEdgeRotationMatrix(matrix);
          IMatrix rotation = new IMatrix(rot.getMatrix());
          rotation.transpose();

          ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));

          ArrayList<PointLoad> pointLoads = new ArrayList<PointLoad>();
          ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();

          for (int k = 0; k < domainLoads.size(); k++) {
            if (domainLoads.get(k) instanceof DomainPontualLoad) {
              IPoint3d p = domainLoads.get(k).getList().get(0).getCoord();
              IVector pVector = p.toVector();
              IVector temp = new IVector(pVector.getSize());
              temp.mul(rotation, pVector);

              PointLoad pl = new PointLoad();
              pl.setCoord(edge.getVStart().getCoords().getX() + temp.getElement(0), edge.getVStart().getCoords().getY() + temp.getElement(1), edge.getVStart().getCoords().getZ() + temp.getElement(2));
              pl.setLoad(domainLoads.get(k).getList().get(0).getLoads());

              pointLoads.add(pl);
            } else if (domainLoads.get(k) instanceof DomainLineLoad) {
              IPoint3d p1 = domainLoads.get(k).getList().get(0).getCoord();
              IVector p1Vector = p1.toVector();
              IVector temp1 = new IVector(p1Vector.getSize());
              temp1.mul(rotation, p1Vector);

              IPoint3d p2 = domainLoads.get(k).getList().get(1).getCoord();
              IVector p2Vector = p2.toVector();
              IVector temp2 = new IVector(p2Vector.getSize());
              temp2.mul(rotation, p2Vector);

              PointLoad pl1 = new PointLoad();
              pl1.setCoord(edge.getVStart().getCoords().getX() + temp1.getElement(0), edge.getVStart().getCoords().getY() + temp1.getElement(1),
                  edge.getVStart().getCoords().getZ() + temp1.getElement(2));
              pl1.setLoad(domainLoads.get(k).getList().get(0).getLoads());

              PointLoad pl2 = new PointLoad();
              pl2.setCoord(edge.getVStart().getCoords().getX() + temp2.getElement(0), edge.getVStart().getCoords().getY() + temp2.getElement(1),
                  edge.getVStart().getCoords().getZ() + temp2.getElement(2));
              pl2.setLoad(domainLoads.get(k).getList().get(1).getLoads());

              ElementLoad el = new ElementLineLoad();
              ((ElementLineLoad) el).add(pl1);
              ((ElementLineLoad) el).add(pl2);
              ((ElementLineLoad) el).initShape();
              elementLoads.add(el);
            }
          }

          String key = "";
          boolean found = false;

          for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
            for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().size(); l++) {
              if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getEdge().getId().equals(keysPLoad.get(j))) {
                key = dataStructure.getFacesList().get(k).getId();
                found = true;
                break;
              }
            }
            if (found) {
              break;
            }
          }

          if (!found) {
            key = keysPLoad.get(j);
          }

          if (!mapPLoad.containsKey(model.getElement(key))) {
            mapPLoad.put(model.getElement(key), pointLoads);
          } else {
            for (int k = 0; k < pointLoads.size(); k++) {
              mapPLoad.get(model.getElement(key)).add(pointLoads.get(k));
            }
          }
          if (!mapLLoad.containsKey(model.getElement(key))) {
            mapLLoad.put(model.getElement(key), elementLoads);
          } else {
            for (int k = 0; k < elementLoads.size(); k++) {
              mapLLoad.get(model.getElement(key)).add(elementLoads.get(k));
            }
          }
        } else {
          ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));

          ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();

          for (int k = 0; k < domainLoads.size(); k++) {
            if (domainLoads.get(k) instanceof DomainAreaLoad) {
              ElementLoad el = new ElementAreaLoad();

              for (int m = 0; m < domainLoads.get(k).getList().size(); m++) {
                PointLoad pli = new PointLoad();
                pli.setCoord(domainLoads.get(k).getList().get(m).getCoord());
                pli.setLoad(domainLoads.get(k).getList().get(m).getLoads());
                ((ElementAreaLoad) el).add(pli);
              }

              ((ElementAreaLoad) el).initShape();

              elementLoads.add(el);
            }
          }
          mapALoad.put(model.getElement(keysPLoad.get(j)), elementLoads);
        }

      }

      newLoading.setElmPointLoads(mapPLoad);
      newLoading.setElmLineLoads(mapLLoad);
      newLoading.setElmAreaLoads(mapALoad);

      // adding the Initial Equivalent Nodal Forces
      ArrayList<String> keysIniEq = new ArrayList<String>();
      keysIniEq.addAll(loading.getInitialEquivalentNodalLoads().keySet());
      ArrayList<InitialEquivalentNodalLoad> arrayIniEq = new ArrayList<InitialEquivalentNodalLoad>();

      for (int j = 0; j < loading.getInitialEquivalentNodalLoads().keySet().size(); j++) {

        if (keysIniEq.get(j).split("-")[1].trim().equals("I")) {

          String key = "";
          boolean found = false;

          for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
            for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().size(); l++) {
              if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getEdge().getId().equals(keysIniEq.get(j).split("-")[0].trim())) {
                key = dataStructure.getFacesList().get(k).getId();
                found = true;
                break;
              }
            }
            if (found) {
              break;
            }
          }

          if (!found) {
            key = keysIniEq.get(j).split("-")[0].trim();
          }

          Edge edge = null;

          for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
            if (keysIniEq.get(j).split("-")[0].trim().equals(dataStructure.getEdgesList().get(k).getId())) {
              edge = dataStructure.getEdgesList().get(k);
            }
          }

          InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();
          iniEqLoad.setElement(model.getElement(key));
          iniEqLoad.setNodeLabel(edge.getVStart().getId());
          iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));

          arrayIniEq.add(iniEqLoad);

        } else if (keysIniEq.get(j).split("-")[1].trim().equals("F")) {

          String key = "";
          boolean found = false;

          for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
            for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().size(); l++) {
              if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getEdge().getId().equals(keysIniEq.get(j).split("-")[0].trim())) {
                key = dataStructure.getFacesList().get(k).getId();
                found = true;
                break;
              }
            }
            if (found) {
              break;
            }
          }

          if (!found) {
            key = keysIniEq.get(j).split("-")[0].trim();
          }

          Edge edge = null;

          for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
            if (keysIniEq.get(j).split("-")[0].trim().equals(dataStructure.getEdgesList().get(k).getId())) {
              edge = dataStructure.getEdgesList().get(k);
            }
          }

          InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();
          iniEqLoad.setElement(model.getElement(key));
          iniEqLoad.setNodeLabel(edge.getVEnd().getId());
          iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));
          arrayIniEq.add(iniEqLoad);

        }
      }
      newLoading.setIniEqNodalLoad(arrayIniEq);

      // adding the temperature loads
      ArrayList<String> keysTemp = new ArrayList<String>();
      keysTemp.addAll(loading.getTemperature().keySet());

      for (int j = 0; j < loading.getTemperature().keySet().size(); j++) {

        DoublePointValues tempLoad = new DoublePointValues(loading.getTemperature().get(keysTemp.get(j)));

        newLoading.setElmThermalLoad(model.getElement(keysTemp.get(j)), tempLoad);

      }

      model.add(newLoading);
    }

    // setting the LoadCombinations list
    for (int i = 0; i < this.getLoadCombinations().size(); i++) {
      LoadCombination loadComb = this.getLoadCombinations().get(i);
      LoadCombination newLoadComb = new LoadCombination();

      newLoadComb.setLabel(loadComb.getLabel());

      for (int j = 0; j < loadComb.getLoadCasesList().size(); j++) {
        LoadCase loadCase = loadComb.getLoadCasesList().get(j);
        LoadCase newLoadCase = new LoadCase();

        newLoadCase.setLabel(loadCase.getLoading().getId());
        if (this.getConstitutiveModel() instanceof LinearElasticConstModel && !withCrackPropagation) {
          newLoadCase.setIsIncremental(false);
        } else {
          newLoadCase.setIsIncremental(loadCase.isIncremental());
        }
        newLoadCase.setScalarFunction(loadCase.getScalarFunction());

        model.add(loadCase.getScalarFunction());

        newLoadComb.add(newLoadCase);
      }

      model.add(newLoadComb);
    }

    if (isGfem) {
      for (int i = 0; i < super.getDiscontinuitiesKeys().size(); i++) {
        IPoint3d firstPoint = ((LinkedList<Vertex>) super.getDiscontinuityMap().get(super.getDiscontinuitiesKeys().get(i))).get(0).getCoords();
        IPoint3d secondPoint = ((LinkedList<Vertex>) super.getDiscontinuityMap().get(super.getDiscontinuitiesKeys().get(i))).get(1).getCoords();
        String label = super.getDiscontinuitiesKeys().get(i);

        if (((GFemModel) model).getDiscontinuityType().equals("DiscontinuityByGFEM")) {
          ((GFemModel) model).getDiscontinuities().add(new DiscontinuityByGfem(firstPoint, secondPoint, label, model));
        } else if (((GFemModel) model).getDiscontinuityType().equals("crackGrowthByGFEM")) {
          ((GFemModel) model).getDiscontinuities().add(new DiscontinuityByGfem(firstPoint, secondPoint, label, model));
        }

      }
    }

    if (withCrackPropagation) {
      ((GFemModel) model).setWithCrackPropagation(true);
      ((GFemModel) model).setOnlyOneCrack(onlyOneCrack);
    }

    return model;
  }

  @Override
  public String verifyDataConsistency(HalfEdgeDataStructure dataStructure) {
    int a = 0;
    int b = 0;
    int c = 0;
    int d = 0;
    int e = 0;
    int f = 0;
    int g = 0;
    int h = 0;
    int l = 0;
    int m = 0;
    int n = 0;

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      Face face = dataStructure.getFacesList().get(i);

      if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))) == null) {
        a++;
      } else {
        if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial() == null) {
          b++;
        } else {
          if ((Material.requiresDamageLaw(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial()))
              && (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial().getDamageLaw() == null)) {
            h++;
          }
          if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial() instanceof MicromorphicLinearElasticIsotropic) {
            if (((MicromorphicLinearElasticIsotropic) ((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial()).verifyNegativityOfStrainEnergy()) {
              n++;
            }
          }
        }
        if ((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")) instanceof PrescribedDegeneration) {
          if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.THICKNESS) == 0.0) {
            c++;
          }
        }
      }
    }

    if (super.getLoadCombinations().size() == 0) {
      d++;
    } else {
      for (int i = 0; i < super.getLoadCombinations().size(); i++) {
        if (super.getLoadCombinations().get(i).getLoadCasesList().size() == 0) {
          e++;
        }
      }
    }

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      if (dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size() < 3 || dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size() > 4) {
        f++;
      }
    }

    // for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
    // if (dataStructure.getEdgesList().get(i).getRightHalfEdge().getLoop() ==
    // null && dataStructure.getEdgesList().get(i).getLeftHalfEdge().getLoop()
    // == null) {
    // f++;
    // }
    // }

    if (this.getConstitutiveModelLabel() == null) {
      g++;
    } else if (!(this.getConstitutiveModel() instanceof LinearElasticConstModel) || withCrackPropagation) {
      for (int i = 0; i < this.getLoadCombinations().size(); i++) {
        int aux = 0;
        for (int j = 0; j < this.getLoadCombinations().get(i).getLoadCasesList().size(); j++) {
          if (this.getLoadCombinations().get(i).getLoadCasesList().get(j).isIncremental()) {
            aux++;
          }
        }
        if (aux == 0) {
          l++;
          break;
        }
      }
    }

    // Checks whether the analysis is by FEM or GFEM
    boolean aux = false;
    if (withCrackPropagation) {
      aux = true;
    } else if (super.getDiscontinuitiesKeys().size() != 0) {
      aux = true;
    } else {
      for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
        if (dataStructure.getVerticesList().get(i).getValues().containsKey(Node.ENRICHMENT_TYPE)) {
          aux = true;
          break;
        }
      }
    }
    if (aux && (this.getAnalysisModel() instanceof Axisymmetric || this.getAnalysisModel() instanceof MicromorphicMediaPlane)) {
      m++;
    }

    String msg = "";

    if (a == 1) {
      msg += "There is an element without a cross section.\n";
    } else if (a > 1) {
      msg += "There are elements without cross section.\n";
    }

    if (b == 1) {
      msg += "There is a cross section without a material.\n";
    } else if (b > 1) {
      msg += "There are cross sections without material.\n";
    }

    if (c == 1) {
      msg += "There is a cross section with a null thickness.\n";
    } else if (c > 1) {
      msg += "There are cross sections with null thickness.\n";
    }

    if (d != 0) {
      msg += "There are no load combinations to analyse.\n";
    }

    if (e == 1) {
      msg += "There is a load combination without load cases.\n";
    } else if (e > 1) {
      msg += "There are load combinations without load cases.\n";
    }

    if (f == 1) {
      msg += "There is an element that is not triangular or quadrilateral.\n";
    } else if (f > 1) {
      msg += "There are elements that are not triangular or quadrilateral.\n";
    }

    if (g != 0) {
      msg += "The constitutive model wasn't chosen.\n";
    }

    if (h == 1) {
      msg += "The inelastic law for a material is null (and it is necessary).\n";
    } else if (h > 1) {
      msg += "The inelastic law for some materials are null (and they are necessary).\n";
    }

    if (l != 0) {
      msg += "The solution is incremental but there is load combination without load case incremental.\n";
    }

    if (m != 0) {
      msg += "This analysis model by GFEM is in development!\n";
    }

    if (n != 0) {
      msg += "The adopted material parameters imply in negative strain energy!\n";
    }

    return msg;
  }

  @Override
  protected ArrayList<Shape> getValidShapesFromInsane() {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Returns the edge rotation matrix.
   * 
   * @param cN the matrix
   * @return the matrix
   */
  public IMatrix getEdgeRotationMatrix(IMatrix cN) {
    if (!(this.getAnalysisModel() instanceof MicromorphicMediaPlane)) {
      return ((Plane) this.getAnalysisModel()).getEdgeRotationMatrix(cN);
    } else {
      return ((MicromorphicMediaPlane) this.getAnalysisModel()).getEdgeRotationMatrix(cN);
    }
  }

  @Override
  public void setConstitutiveModelLabel(String constitutiveModelLabel) {

    super.setConstitutiveModelLabel(constitutiveModelLabel);

    if (constitutiveModelLabel.startsWith("Monolithic Phase Field")) {
      if (this.getAnalysisModel() instanceof PlaneStress) {
        this.setAnalysisModel(new PlaneStressPhaseFieldMonolithicSolver());
      } else if (this.getAnalysisModel() instanceof PlaneStrain) {
        this.setAnalysisModel(new PlaneStrainPhaseFieldMonolithicSolver());
      }
    } else if (constitutiveModelLabel.startsWith("Staggered Phase Field")) {
      if (this.getAnalysisModel() instanceof PlaneStress) {
        this.setAnalysisModel(new PlaneStressPhaseFieldStaggeredSolver());
      } else if (this.getAnalysisModel() instanceof PlaneStrain) {
        this.setAnalysisModel(new PlaneStrainPhaseFieldStaggeredSolver());
      }
    } else if (this.getAnalysisModel() instanceof PlaneStressPhaseFieldMonolithicSolver || this.getAnalysisModel() instanceof PlaneStressPhaseFieldStaggeredSolver) {
      this.setAnalysisModel(new PlaneStress());
    } else if (this.getAnalysisModel() instanceof PlaneStrainPhaseFieldMonolithicSolver || this.getAnalysisModel() instanceof PlaneStrainPhaseFieldStaggeredSolver) {
      this.setAnalysisModel(new PlaneStrain());
    }

    this.getMaterialsMap().clear();

    ArrayList<String> aux = new ArrayList<String>();

    aux = this.getDegenerationsKeys();

    if (this.getAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
      if (!(this.getDegenerationsMap().get(this.getDegenerationsKeys().get(0)) instanceof PhaseFieldPrescribedDegeneration)) {
        this.getDegenerationsMap().clear();
        this.addDegeneration("Section", "PhaseFieldPrescribedDegeneration", this.getValidDegenerationMap("PhaseFieldPrescribedDegeneration"));
      }
    } else {
      if (this.getDegenerationsMap().get(this.getDegenerationsKeys().get(0)) instanceof PhaseFieldPrescribedDegeneration) {
        this.getDegenerationsMap().clear();
        this.addDegeneration("Section", "PrescribedDegeneration", this.getValidDegenerationMap("PrescribedDegeneration"));
      }
    }

    for (int i = 0; i < aux.size(); i++) {
      if (this.getDegenerationsMap().get(aux.get(i)) instanceof PrescribedDegeneration) {
        ((PrescribedDegeneration) this.getDegenerationsMap().get(aux.get(i))).setMaterial(null);
      }
    }

    String text = null;

    if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.LINEAR_ANALYSIS)) {
      text = LinearElasticConstModel.class.getSimpleName();

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      if (!withCrackPropagation && !(this.getAnalysisModel() instanceof MicromorphicMediaPlane)) {
        this.addMaterial("Material", "LinearElasticIsotropic", this.getValidMaterialMap("LinearElasticIsotropic"));
      } else if (!(this.getAnalysisModel() instanceof MicromorphicMediaPlane)) {
        this.addMaterial("Material", "ConcreteCohesiveCrack", this.getValidMaterialMap("ConcreteCohesiveCrack"));
      } else {
        this.addMaterial("Material", "LinearElasticIsotropic", this.getValidMaterialMap("LinearElasticIsotropic"));
        this.addMaterial("Material2", "MicromorphicLinearElasticIsotropic", this.getValidMaterialMap("MicromorphicLinearElasticIsotropic"));
      }

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.FIXED_SMEARED_CRACKING)) {
      text = "MLFOCM_SCM_FD";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", FmbmCarreiraIngraffea.class.getSimpleName(), this.getValidMaterialMap(FmbmCarreiraIngraffea.class.getSimpleName()));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.FIXED_SMEARED_CRACKING_CRACK_CSDA)) {
      text = "MLFOCM_SCM_FD_CrackCSDA";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", FmbmCarreiraIngraffea.class.getSimpleName(), this.getValidMaterialMap(FmbmCarreiraIngraffea.class.getSimpleName()));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.ROTATING_SMEARED_CRACKING)) {
      text = "MLFOCM_SCM_RD";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", FmbmCarreiraIngraffea.class.getSimpleName(), this.getValidMaterialMap(FmbmCarreiraIngraffea.class.getSimpleName()));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS)) {
      text = "SLFICM_Mazars";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsDamage.class.getSimpleName(), this.getValidMaterialMap(MazarsDamage.class.getSimpleName()));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_DEVREE)) {
      text = "SLFICM_SIDamage_DeVree";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", DeVreeMaterial.class.getSimpleName(), this.getValidMaterialMap(DeVreeMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE)) {
      text = "SLFICM_SIDamage_LemaitreChaboche";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", LemaitreChabocheMaterial.class.getSimpleName(), this.getValidMaterialMap(LemaitreChabocheMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_LEMAITRE)) {
      text = "SLFICM_MazarsLemaitre";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsLemaitreMaterial.class.getSimpleName(), this.getValidMaterialMap(MazarsLemaitreMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU)) {
      text = "SLFICM_SimoJu";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", SimoJuMaterial.class.getSimpleName(), this.getValidMaterialMap(SimoJuMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_IFI_DAMAGE)) {
      text = "SLFICM_IFIDamage";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", IfiMaterial.class.getSimpleName(), this.getValidMaterialMap(IfiMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_JU)) {
      text = "SLFICM_Ju";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", JuMaterial.class.getSimpleName(), this.getValidMaterialMap(JuMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS)) {
      text = "SLFICM_SIDamage_Mazars";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsMaterial.class.getSimpleName(), this.getValidMaterialMap(MazarsMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_SO_DAMAGE_DEBORST)) {
      text = "SLFOCM_SODamage_DeBorst";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", DeBorstMaterial.class.getSimpleName(), this.getValidMaterialMap(DeBorstMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawExponential.DESCRIPTION, InelasticLaw.getParameters(DamageLawExponential.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_LEMAITRE)) {
      text = "SLFEPCM_Lemaitre";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", LemaitreMaterial.class.getSimpleName(), this.getValidMaterialMap(LemaitreMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_PLASTICITY_VONMISES)) {
      text = "SLFOCM_Plasticity_VonMises";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", VonMises.class.getSimpleName(), this.getValidMaterialMap(VonMises.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_MIX_HARDENING_VONMISES)) {
      text = "SLFEPCM_Mix_Hardening_VonMises";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", VonMises.class.getSimpleName(), this.getValidMaterialMap(VonMises.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_DRUCKER_PRAGER)) {
      text = "SLFEPCM_DruckerPrager";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", DruckerPrager.class.getSimpleName(), this.getValidMaterialMap(DruckerPrager.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_RANKINE)) {
      text = "SLFEPCM_Rankine";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", VonMises.class.getSimpleName(), this.getValidMaterialMap(VonMises.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFEPCM_MICROMORPHIC_PLASTICITY_VONMISES)) {
      text = "SLFEPCM_Micromorphic_Plasticity_VonMises";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PolarVonMises.class.getSimpleName(), this.getValidMaterialMap(PolarVonMises.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFOCM_THEMODYNAMICAL_FORCE_DAMAGE)) {
      text = "MLFOCM_Themodynamical_Force_Damage";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", ThermoForceMaterial.class.getSimpleName(), this.getValidMaterialMap(ThermoForceMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFOCM_PSEUDO_RANKINE)) {
      text = "SLFOCM_PseudoRankine";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PseudoRankineDamage.class.getSimpleName(), this.getValidMaterialMap(PseudoRankineDamage.class.getSimpleName()));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFICM_BD_DAMAGE_MODEL)) {
      text = "MLFICM_BD_DamageModel";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", BidissipativeMaterial.class.getSimpleName(), this.getValidMaterialMap(BidissipativeMaterial.class.getSimpleName()));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DAMAGE_MODEL)) {
      text = "MLFICM_Volumetric_DamageModel";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", VolumetricMaterial.class.getSimpleName(), this.getValidMaterialMap(VolumetricMaterial.class.getSimpleName()));
      ((VolumetricMaterial) this.getMaterialsMap().get("Material"))
          .setVolumetricTensionLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
      ((VolumetricMaterial) this.getMaterialsMap().get("Material"))
          .setVolumetricCompressionLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MLFICM_VOLUMETRIC_DEVIATORIC_DAMAGE_MODEL)) {
      text = "MLFICM_Volumetric_Deviatoric_DamageModel";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", VolumetricDeviatoricMaterial.class.getSimpleName(), this.getValidMaterialMap(VolumetricDeviatoricMaterial.class.getSimpleName()));
      ((VolumetricMaterial) this.getMaterialsMap().get("Material"))
          .setVolumetricTensionLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
      ((VolumetricMaterial) this.getMaterialsMap().get("Material"))
          .setVolumetricCompressionLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
      ((VolumetricDeviatoricMaterial) this.getMaterialsMap().get("Material"))
          .setDeviatoricLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_DRUCKER_PRAGER)) {
      text = "SLFICM_MazarsDruckerPrager";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsMisesDruckerPragerMaterial.class.getSimpleName(), this.getValidMaterialMap(MazarsMisesDruckerPragerMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MODIFIED_MAZARS_DRUCKER_PRAGER)) {
      text = "SLFICM_ModifiedMazarsDruckerPrager";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsMisesDruckerPragerMaterial.class.getSimpleName(), this.getValidMaterialMap(MazarsMisesDruckerPragerMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_MAZARS_MISES_DRUCKER_PRAGER)) {
      text = "SLFICM_MazarsMisesDruckerPrager";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsMisesDruckerPragerMaterial.class.getSimpleName(), this.getValidMaterialMap(MazarsMisesDruckerPragerMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SIMO_JU_CRACK_CSDA)) {

      text = "SLFICM_SimoJu_CrackCSDA";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", SimoJuMaterial.class.getSimpleName(), this.getValidMaterialMap(SimoJuMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawExponential.DESCRIPTION, InelasticLaw.getParameters(DamageLawExponential.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.SLFICM_SI_DAMAGE_MAZARS_CRACK_CSDA)) {

      text = "SLFICM_SIDamage_Mazars_CrackCSDA";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", MazarsMaterial.class.getSimpleName(), this.getValidMaterialMap(MazarsMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawExponential.DESCRIPTION, InelasticLaw.getParameters(DamageLawExponential.DESCRIPTION)));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.MON_PF_ISOTROPIC)) {

      text = "Mon_Pf_Isotropic";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));
      ;

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PrescribedDegeneration", "Material");

    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_ISOTROPIC)) {

      text = "Stg_Pf_Isotropic";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_ISOTROPIC_KAPPA0)) {

      text = "Stg_Pf_Isotropic_Kappa0";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_LANCIONI)) {

      text = "Stg_Pf_Lancioni";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_MIEHE)) {

      text = "Stg_Pf_Miehe";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_AMOR)) {

      text = "Stg_Pf_Amor";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_WU2013)) {

      text = "Stg_Pf_Wu2013";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    } else if (this.getConstitutiveModelLabel().equals(PlaneStaticAnalysis.STG_PF_WU2018)) {

      text = "Stg_Pf_Wu2018";

      this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));

      // setting the default Material
      this.addMaterial("Material", PhaseFieldMaterial.class.getSimpleName(), this.getValidMaterialMap(PhaseFieldMaterial.class.getSimpleName()));
      this.getMaterialsMap().get("Material").setEnergeticDegradationFunction(EnergeticDegradationFunction.createInstance("BourdinQuadraticEnergeticFunction"));
      this.getMaterialsMap().get("Material").setGeometricCrackFunction(GeometricCrackFunction.createInstance("AlessiQuadraticCrackFunction"));

      // setting the default Material at default Degeneration
      this.setMaterialAtDegeneration("Section", "PhaseFieldPrescribedDegeneration", "Material");
    }

  }

  /**
   * Returns the withCrackPropagation.
   * 
   * @return the withCrackPropagation
   */
  public boolean isWithCrackPropagation() {
    return withCrackPropagation;
  }

  /**
   * Sets the withCrackPropagation.
   * 
   * @param withCrackPropagation the withCrackPropagation to set
   */
  public void setWithCrackPropagation(boolean withCrackPropagation) {
    this.withCrackPropagation = withCrackPropagation;
  }

  /**
   * Returns the onlyOneCrack.
   * 
   * @return the onlyOneCrack
   */
  public boolean isOnlyOneCrack() {
    return onlyOneCrack;
  }

  /**
   * Sets the onlyOneCrack.
   * 
   * @param onlyOneCrack the onlyOneCrack to set
   */
  public void setOnlyOneCrack(boolean onlyOneCrack) {
    this.onlyOneCrack = onlyOneCrack;
  }

  /**
   * Returns functions map.
   * 
   * @return functions map
   */
  public HashMap<String, Double> getFunctionsMap() {
    return null;
  }

  public boolean isLocalizationAnalysisOn() {
    return isLocalizationAnalysisOn;
  }

  public void setLocalizationAnalysisOn(boolean isLocalizationAnalysisOn) {
    this.isLocalizationAnalysisOn = isLocalizationAnalysisOn;
  }

}