/**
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

package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import static jeigen.Shortcuts.eye;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.surface3d.Facet;
import br.ufmg.dees.insane.geometry.surface3d.FacetEdge;
import br.ufmg.dees.insane.geometry.surface3d.Surface3d;
import br.ufmg.dees.insane.geometry.surface3d.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModel3D;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModel3D_Wells_Sluys;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstitutiveModelBilinear;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra4;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.DisplacementCorrelationMethod;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.DisplacementCorrelationMethodLinearLeastSquare;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3DforCohesiveCracks;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchEnrichment3DforCohesiveCracks4;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichmentForTetrahedron3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.ShiftedBranchEnrichment3DforCohesiveCracks4;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.ShiftedHeaviside3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.SignEnrichment3D;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape3D;
import br.ufmg.dees.insane.util.analyticalstressintensityfactor.CompactTensionSpecimen;
import br.ufmg.dees.insane.util.analyticalstressintensityfactor.SingleEdgeNotchedTension;
import br.ufmg.dees.insane.util.analyticalstressintensityfactor.ThreePointBending;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.movingleastsquaresmethod.BasisFunction;
import br.ufmg.dees.insane.util.movingleastsquaresmethod.CubicSplineWeightingFunction1D;
import br.ufmg.dees.insane.util.movingleastsquaresmethod.MovingLeastSquaresApproximation;
import br.ufmg.dees.insane.util.movingleastsquaresmethod.PolynomialsBasisFunction1D;
import br.ufmg.dees.insane.util.movingleastsquaresmethod.WeightingFunction;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.TriangularAreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.TriangularAreaGaussPoint2;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.swing.filechooser.FileSystemView;

import org.apache.commons.math3.analysis.UnivariateFunction;
import org.apache.commons.math3.analysis.differentiation.DerivativeStructure;
import org.apache.commons.math3.analysis.differentiation.UnivariateDifferentiableFunction;
import org.apache.commons.math3.analysis.solvers.BrentSolver;
import org.apache.commons.math3.exception.DimensionMismatchException;
import org.apache.commons.math3.exception.NoBracketingException;

import CGAL.AABB_tree.AABB_tree_Polyhedron_3_Facet_handle;
import CGAL.AABB_tree.Object_and_Polyhedron_3_Facet_handle;
import CGAL.Kernel.CGAL_Kernel;
import CGAL.Kernel.Line_3;
import CGAL.Kernel.Object;
import CGAL.Kernel.Point_3;
import CGAL.Kernel.Segment_3;
import CGAL.Kernel.Triangle_3;
import CGAL.Kernel.Vector_3;
import CGAL.Polyhedron_3.Polyhedron_3;
import CGAL.Polyhedron_3.Polyhedron_3_Facet_handle;
import CGAL.Polyhedron_3.Polyhedron_3_Halfedge_around_facet_circulator;
import CGAL.Polyhedron_3.Polyhedron_3_Vertex_handle;
import jeigen.DenseMatrix;
import vtk.vtkActor;
import vtk.vtkAppendPolyData;
import vtk.vtkArrowSource;
import vtk.vtkCellArray;
import vtk.vtkIdList;
import vtk.vtkMath;
import vtk.vtkMatrix4x4;
import vtk.vtkPoints;
import vtk.vtkPolyData;
import vtk.vtkPolyDataMapper;
import vtk.vtkPolyDataWriter;
import vtk.vtkRenderWindow;
import vtk.vtkRenderWindowInteractor;
import vtk.vtkRenderer;
import vtk.vtkTransform;
import vtk.vtkTransformPolyDataFilter;
import vtk.vtkTriangle;
import vtk.vtkUnstructuredGrid;
import vtk.vtkUnstructuredGridWriter;

/**
 * A class that allows a surface discontinuity formed by triangles to cut a solid 3D mesh.
 * @author Kelson Wolff
 * @since April, 2017
 * @see "http://journals.ub.uni-heidelberg.de/index.php/emcl-pp/article/view/17635"
 * @see Insane GitLab GFEM_3D branch
 */
public class SurfaceDiscontinuityByGfem {

  /** The label of this Discontinuity. */
  private String label;
  
  /** The path of the vtk file containing the solid. */
  private String solid;
  
  /** The path of the vtk file containing the initial surface discontinuity. */
  private String initialSurface;
  
  /**  
   * The path of the vtk file containing the partial surface discontinuity front updated after propagation
   * and located inside solid boundaries.
   */
  private String partialSurfaceFrontInsideBoundaries;
  
  /**  
   * The path of the vtk file containing the partial surface discontinuity front updated after propagation
   * and located outside solid boundaries.
   */
  private String partialSurfaceFrontOutsideBoundaries;
  
  /** 
   * The path of the vtk file containing the total surface discontinuity updated after propagation
   * and located inside solid boundaries.
   */
  private String totalUpdatedSurfaceInsideBoundaries;
  
  /** 
   * The path of the vtk file containing the total surface discontinuity updated after propagation
   * and located outside solid boundaries.
   */
  private String totalUpdatedSurfaceOutsideBoundaries;
  
  /** The tool box for geometric handling between solid 3D mesh and surface discontinuity. */
  private DiscontinuityGeometryHandler3D geometryHandler;
  
  private EnrichmentType polyEnrichment;
  
  /** The sign enrichment. */
  private EnrichmentType signEnrichment;
  
  /** The branch enrichment. */
  private EnrichmentType branchEnrichment;
  
  /** The FEM Model. */
  private Model model;

  /** FEM Model's Elements list. */
  private ArrayList<Element> elements;
  
  /** List of elements that interact with this discontinuity. If the element is separated or 
   * partially separated by discontinuity, then it will be put into list. */
  private ArrayList<Element> elemDiscontinuity;

  /** List of sign function enriched nodes to represent this discontinuity. */
  private ArrayList<Node> signFunctionEnrichedNodes;
  
  /** List of branch function enriched nodes to represent this discontinuity. */
  private ArrayList<Node> branchFunctionEnrichedNodes;
  
  /** List of blend branch function enriched nodes to represent this discontinuity. */
  private ArrayList<Node> blendBranchFunctionEnrichedNodes;
  
  /** Number of integration points to be applied over solid integral computations. */
  private int numberOfIntegrationPoints;
  
  /**
   * The 3D surface geometry of this surface discontinuity.
   */
  private Surface3d surfaceGeometry;
  
  /**
   * The 3D surface geometry used temporarily for propagation purpose.
   */
  private Surface3d surfaceAuxiliary;
  
  /**
   * The list of vertices located at the tip of this surface discontinuity.
   */
  private List<Vertex> surfaceTip;
  
  private List<Point_3> surfaceTipPointsAll;
  
  private List<Point_3> surfaceTipPointsInsideBoundaries;
  
  private List<Point_3> updatedSurfaceVerticesOutside;
  
  /**
   * The list of edges located at the tip of this surface discontinuity.
   */
  private List<FacetEdge> surfaceTipEdges;
  
  /**
   * The list of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   */
  private List<double[]> verticesDisplacementCorrelationMethodPoints;
  
  /**
   * The list of the integration points used for crack initiation computations.
   */
  private List<double[]> integrationPointsForCrackInitiation;
  
  /**
   * The list of Polyhedron_3 used to store the partial surface discontinuity at each step.
   */
  private List<Polyhedron_3> polyhedron3List;
  
  /**
   * The list of the Stress Intensity Factors computed at the tip of this surface discontinuity.
   */
  private Map<Vertex, double[]> sIFsAtVertices;
  
  /**
   * The list of DCM data, used for SIF computation, for each vertex belonging to the tip of this surface discontinuity.
   */
  private Map<Integer, List<IPoint3d>> dataPoints;
  
  /**
   * Option for using or discarding the elements enriched with branch functions on
   * DCM (Displacement Correlation Method) computations. The default value is false.
   */
  private boolean discardBranchEnrichedElementsOnDcmComputations;
  
  /**
   * Option for applying blending elements treatment or not. True if the blending 
   * elements are treated and false if it isn't.
   */
  private boolean treatBlendingElements;
  
  /**
   * Option for applying an offset or dislocation to this surface discontinuity. If this parameter is
   * set to true, the surface discontinuity should propagate outside the boundaries of the solid. 
   * The default value is false.
   */
  private boolean offsetSurfaceDiscontinuity;
  
  /**
   * Number of additional  branch enriched layers to be applied on branch enrichment.
   */
  private int numAddBranchEnrLayers;
  
  /**
   * The step number from non linear analysis used to control the surface discontinuity updating.
   */
  private int nStep;
  
  /**
   * The number of vertices located at this surface discontinuity tip.
   */
  private int nTipVertices;
  
  /**
   * The coordinates of this surface discontinuity's tip vertices.
   */
  private List<double[]> surfaceTipVerticesCoords;
  
  /**
   * The unit normal vector of this Surface Discontinuity used as reference.
   */
  private IVector normalRef;
  
  private int propagationCounter;
  
  /**
   * The scale factor used to scale the displaced mesh.
   */
  private double displacedMeshScaleFactor;
  
  private int polynomialEnrichmentDegree;
  
  /**
   * The global tangent vector applied to each vertex at the crack front for DCM computation.
   */
  private double[] globalCrackFrontTangentVector;
  
  /**
   * The global conormal vector applied asa reference to each surface triangle of this surface discontinuity for cohesive crack computation.
   */
  private IVector globalCrackFrontConormalVector;
  
  /**
   * The global normal vector applied as a reference to each surface triangle of this surface discontinuity for cohesive crack computation.
   */
  private IVector globalCrackFrontNormalVector;
  
  /**
   * The file path defined by Insane PersistenceAsVtk.
   */
  private StringBuilder filePathFromPersistence;
  
  /**
   * A marker to indicate the need for computing the crack direction at crack tip vertices by SIFs extraction. 
   */
  private boolean computeCrackDirectionUsingSiFs;
  
  /**
   * A marker defining if this Surface Discontinuity is a cohesive crack or not.
   */
  private boolean isCohesiveCrack;
  
  /**
   * The analysis model for the cohesive crack computations.
   */
  private AnalysisModel cohesiveCrackAnalysisModel;
  
  /**
   * The constitutive model for the cohesive crack computations.
   */
  private ConstitutiveModel cohesiveCrackConstitutiveModel;
  
  /**
   * The shape for the cohesive crack computations.
   */
  private Shape cohesiveCrackShape;
  
  /**
   * The integration point class of 2D quadrature for the cohesive crack computations.
   */
  private IntegrationPoint cohesiveCrack2DQuad;
  
  /**
   * The integration point class of 3D quadrature for the cohesive crack computations.
   */
  private IntegrationPoint cohesiveCrack3DQuad;
  
  /**
   * The integration order for the cohesive crack computations.
   */
  int cohesiveCrackIntegrationOrder;
  
  /**
   * The material for the cohesive crack computations.
   */
  private Material cohesiveCrackMaterial;
  
  /**
   * The shape for the solid's tetrahedrons.
   */
  private Shape solidShape;
  
  /**
   * The current Polyhedron geometry of the cohesive crack front.
   */
  private Polyhedron_3 currentCrackFront;
  
  /**
   * The current Facet geometry of the cohesive crack front.
   */
  private List<Facet> currentFacetsFront;
  
  /**
   * The number of branch enriched functions.
   */
  private int numberOfBranchFunctions;
  
  
  /**
   * Indicates if the cohesive crack propagation was started.
   */
  private boolean cohesivePropagationWasStarted;
  
  /**
   * Return true if the nodal stresses vector is computed in multiple points of the
   * cohesive crack tip and false if the nodal stresses vector is computed in a single point.
   */
  private boolean computeCohesiveCrackTipNodalStressesInMultiplePoints;
  
  /**
   * Return true if there was crack propagation and false if there wasn't.
   */
  private boolean thereWasCrackPropagation;
  
  private List<Node> polyEnrichedNodes;
  
  private List<Node> signEnrichedNodes;
  
  private List<Node> branchEnrichedNodes;
  
  /**
   * Returns true if the crack must completely split the solid, false if it don't must.
   */
  private boolean crackMustCompletelySplitTheSolid;
  
  /**
   * Returns true if the crack has completely split the solid, false if it has not.
   */
  private boolean crackCompletelySplitTheSolid;
  
  /**
   * Returns true if the crack is going to split the solid, but don't split yet. and return false if it has not.
   */
  private boolean crackAlmostSplitTheSolid;
  
  /**
   * The multiplication factor (+1.0) or (-1.0) associated to the CCW phi orientation in regard to the Above or below position of a point.
   */
  private double phiCCWAboveFactor;
  
  /**
   * The standard crack front advance
   */
  private double standardCrackFrontAdvance;
  
  /**
   * The prescribed crack front advance
   */
  private double prescribedCrackFrontAdvance;
  
  private List<IVector> displacementJumpList;
  private List<IPoint3d> integrationPointsList;
  
  /**
   * The provided crack direction vector, used to build the ultimate crack tip edge, at the end of propagation, when the crack completely split the solid.
   * The provided crack direction vector is a double array with length 3, defined by: [dirVectorX, dirVectorY, dirVectorZ].
   */
  private double[] fixedCrackDirectionVector;
  
  private IPoint3d polyEnrichRegionVertex1;
  
  private IPoint3d polyEnrichRegionVertex2;
  
  private boolean applyAveragedAdvanceVector;
  
  private boolean firstCohesivePropagationIsOver;
  
  private boolean globalDisplacementJumpSignalHasBeenChanged;
  
  private double totalCrackLength;
  
  private double currentCrackLength;
  
  /**
   * True if is Stable GFEM or false if is standard GFEM.
   */
  private boolean isSGFEM;
  
  /**
   * True if the problem is controled by cohesive crack length (cohesive crack opening) or false if it isn't.
   */
  private boolean isCohesiveCrackLengthControl;
  
  private int numberOfStepPropagation;
  
  private IVector averagedAdvanceVector;
  
  private double notchLength;
  
  private double rateOfHybridCriterionForCrackDirection;

  /**
   * The default constructor of class SurfaceDiscontinuityByGfem.
   */
  public SurfaceDiscontinuityByGfem() {

  }
  
  /**
   * The constructor of class SurfaceDiscontinuityByGfem.
   * @param label The label of this surface discontinuity
   * @param solid The path of the vtk file containing the solid
   * @param surface The path of the vtk file containing the surface discontinuity
   * @param numAddBranchEnrLayers Number of additional  branch enriched layers to be applied on branch enrichment
   * @param discardBranchEnrichedElementsOnDcmComputations option for using or discarding the elements enriched with branch functions on DCM computations
   * @param treatBlendingElements option for applying blending elements treatment or not
   * @param offsetSurfaceDiscontinuity option for applying an offset to surface discontinuity
   * @param displacedMeshScaleFactor the scale factor used to scale the displaced mesh
   * @param polynomialEnrichmentDegree the polynomial enrichment degree
   * @param globalCrackFrontTangentVector the global tangent vector applied to each vertex at the crack front for DCM computation
   * @param globalCrackFrontConormalVector the global conormal vector applied to each surface triangle of this surface discontinuity for cohesive crack computation
   * @param globalCrackFrontNormalVector the global normal vector applied to each surface triangle of this surface discontinuity for cohesive crack computation
   * @param isCohesiveCrack a marker defining if this Surface Discontinuity is a cohesive crack or not
   * @param standardCrackFrontAdvance the standard crack front advance
   * @param prescribedCrackFrontAdvance the prescribed crack front advance
   * @param phiCCWAboveFactor the multiplication factor (+1.0) or (-1.0) associated to the CCW phi orientation in regard to the Above or below position of a point
   */
  public SurfaceDiscontinuityByGfem(String label, String solid, String surface, Model model, int numIntPoint, 
      int numAddBranchEnrLayers, boolean discardBranchEnrichedElementsOnDcmComputations, boolean treatBlendingElements,
      boolean offsetSurfaceDiscontinuity, double displacedMeshScaleFactor, int polynomialEnrichmentDegree, 
      double[] globalCrackFrontTangentVector, double[] globalCrackFrontConormalVector, double[] globalCrackFrontNormalVector,
      boolean isCohesiveCrack, double prescribedCrackFrontAdvance, double notchLength,
      double phiCCWAboveFactor, boolean crackMustCompletelySplitTheSolid, double[] fixedCrackDirectionVector, double[] polynomialEnrichmentRegionVertex1, 
      double[] polynomialEnrichmentRegionVertex2, boolean applyAveragedAdvanceVector, boolean isSGFEM, boolean isCohesiveCrackLengthControl, 
      double rateOfHybridCriterionForCrackDirection) {
    this.phiCCWAboveFactor = phiCCWAboveFactor;
    this.label = label;
    this.solid = solid;
    this.initialSurface = surface;
    this.model = model;
    this.numAddBranchEnrLayers = numAddBranchEnrLayers;
    this.nStep = 0;
    this.nTipVertices = 0;
    this.elements = model.getElementsList();
    this.numberOfIntegrationPoints = numIntPoint;
    this.geometryHandler = new DiscontinuityGeometryHandler3D(globalCrackFrontNormalVector, phiCCWAboveFactor);
    try {
      this.geometryHandler.initSolid(this.solid);
      this.geometryHandler.initCut(this.initialSurface, numAddBranchEnrLayers, this.numberOfBranchFunctions);
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    this.updatedSurfaceVerticesOutside = new ArrayList<Point_3>();
    this.updatedSurfaceVerticesOutside.addAll(this.geometryHandler.cutPointsList);
    Polyhedron_3 initialSurfaceOutside = this.geometryHandler.advancingFrontSurfaceReconstruction(this.updatedSurfaceVerticesOutside);
    this.polyhedron3List = new ArrayList<Polyhedron_3>();
    this.polyhedron3List.add(initialSurfaceOutside);
    this.polyEnrichment = new PolynomialEnrichmentForTetrahedron3D();
    ArrayList<Integer> parX = new ArrayList<Integer>();
    parX.add(1);
    parX.add(0);
    parX.add(0);
    /*parX.add(2);
    parX.add(1);
    parX.add(1);
    parX.add(0);
    parX.add(0);
    parX.add(0);*/
    ArrayList<Integer> parY = new ArrayList<Integer>();
    parY.add(0);
    parY.add(1);
    parY.add(0); 
    /*parY.add(0);
    parY.add(1);
    parY.add(0);
    parY.add(2);
    parY.add(1);
    parY.add(0);*/
    ArrayList<Integer> parZ = new ArrayList<Integer>();
    parZ.add(0);
    parZ.add(0);
    parZ.add(1);
    /*parZ.add(0);
    parZ.add(0);
    parZ.add(1);
    parZ.add(0);
    parZ.add(1);
    parZ.add(2);*/
    this.polyEnrichment.setEnrichmentParameters(parX, parY, parZ);
    //this.signEnrichment = new SignEnrichment3D();
    this.signEnrichment = new ShiftedHeaviside3D();
    this.signEnrichment.setEnrichmentParameters(parX, parY, parZ);
    this.computeCrackDirectionUsingSiFs = false;
    if (isCohesiveCrack) {
      this.branchEnrichment = new BranchEnrichment3DforCohesiveCracks4();
      ((BranchEnrichment3DforCohesiveCracks4) this.branchEnrichment).setDiscontinuity(this);
      //this.branchEnrichment = new ShiftedBranchEnrichment3DforCohesiveCracks4();
      //((ShiftedBranchEnrichment3DforCohesiveCracks4) this.branchEnrichment).setDiscontinuity(this);
      this.numberOfBranchFunctions = 4;
    } else {
      this.branchEnrichment = new BranchEnrichment3D();
      ((BranchEnrichment3D) this.branchEnrichment).setDiscontinuity(this);
      this.numberOfBranchFunctions = 4;
    }

    this.elemDiscontinuity = new ArrayList<Element>();
    this.signFunctionEnrichedNodes = new ArrayList<Node>();
    this.branchFunctionEnrichedNodes = new ArrayList<Node>();
    this.blendBranchFunctionEnrichedNodes = new ArrayList<Node>();
    this.surfaceGeometry = this.geometryHandler.getSurface3d();
    this.surfaceAuxiliary = new Surface3d();
    ((SignEnrichment3D) this.signEnrichment).setDiscontinuity(this);
    this.verticesDisplacementCorrelationMethodPoints = new ArrayList<double[]>();
    this.integrationPointsForCrackInitiation = new ArrayList<double[]>();
    this.discardBranchEnrichedElementsOnDcmComputations = discardBranchEnrichedElementsOnDcmComputations;
    this.treatBlendingElements = treatBlendingElements;
    this.offsetSurfaceDiscontinuity = offsetSurfaceDiscontinuity;
    this.surfaceTipPointsInsideBoundaries = new ArrayList<Point_3>();
    this.surfaceTipVerticesCoords = new ArrayList<double[]>();
    this.sIFsAtVertices = new HashMap<Vertex, double[]>();
    this.dataPoints = new HashMap<Integer, List<IPoint3d>>();
    this.normalRef = new IVector(3);
    this.surfaceTipPointsAll = new ArrayList<Point_3>();
    this.propagationCounter = 1;
    this.displacedMeshScaleFactor = displacedMeshScaleFactor;
    this.polynomialEnrichmentDegree = polynomialEnrichmentDegree;
    this.globalCrackFrontTangentVector = globalCrackFrontTangentVector;
    this.globalCrackFrontConormalVector = new IVector(globalCrackFrontConormalVector);
    this.globalCrackFrontNormalVector = new IVector(globalCrackFrontNormalVector);
    this.surfaceGeometry.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
    this.surfaceGeometry.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
    this.isCohesiveCrack = isCohesiveCrack;
    this.solidShape = new EnrichedShape3D();
    this.currentFacetsFront = new ArrayList<Facet>();
    this.storeOriginalInformationFromNodes();
    this.polyEnrichedNodes = new ArrayList<Node>();
    this.signEnrichedNodes = new ArrayList<Node>();
    this.branchEnrichedNodes = new ArrayList<Node>();
    this.polyEnrichRegionVertex1 = new IPoint3d(polynomialEnrichmentRegionVertex1);
    this.polyEnrichRegionVertex2 = new IPoint3d(polynomialEnrichmentRegionVertex2);
    this.buildCrack();
    this.buildSurfaceDiscontinuityTip(null);
    this.displacementJumpList = new ArrayList<IVector>();
    this.integrationPointsList = new ArrayList<IPoint3d>();
    if (isCohesiveCrack) {
      cohesiveCrackAnalysisModel = new PlaneStress();
      //cohesiveCrackConstitutiveModel = new CohesiveCrackConstitutiveModel3D_Wells_Sluys();
      //cohesiveCrackConstitutiveModel = new CohesiveCrackConstitutiveModel3D();
      cohesiveCrackConstitutiveModel = new CohesiveCrackConstitutiveModelBilinear();
      //cohesiveCrackConstitutiveModel = new CohesiveCrackConstModel();
      cohesiveCrackShape = new T3();
      cohesiveCrack2DQuad = new TriangularAreaGaussPoint();
      cohesiveCrack3DQuad = new VolumeGaussPoint();
      //cohesiveCrackIntegrationOrder = 3;
      cohesiveCrackIntegrationOrder = 1;
      cohesiveCrackMaterial = this.elements.get(0).getParametricElm().getDegenerations().get(0).getMaterial();
      cohesivePropagationWasStarted = false;
      computeCohesiveCrackTipNodalStressesInMultiplePoints = false;
      this.globalDisplacementJumpSignalHasBeenChanged = false;
      this.rateOfHybridCriterionForCrackDirection = rateOfHybridCriterionForCrackDirection;
    }
    this.setThereWasCrackPropagation(false);
    this.prescribedCrackFrontAdvance = prescribedCrackFrontAdvance;
    Facet facet = this.surfaceGeometry.getMyFacets().get(0);
    this.standardCrackFrontAdvance = 1.0 * Math.sqrt(facet.getMyArea());
    this.crackMustCompletelySplitTheSolid = crackMustCompletelySplitTheSolid;
    this.crackCompletelySplitTheSolid = false;
    this.crackAlmostSplitTheSolid = false;
    this.fixedCrackDirectionVector = fixedCrackDirectionVector;
    this.applyAveragedAdvanceVector = applyAveragedAdvanceVector;
    this.firstCohesivePropagationIsOver = false;
    this.totalCrackLength = getPredictionOfTotalCrackLength();
    this.currentCrackLength = 0;
    this.isSGFEM = isSGFEM;
    if (this.isSGFEM) {
      this.branchEnrichment = new StableEnrichmentType(this.branchEnrichment);
      ((StableEnrichmentType) this.branchEnrichment).setK(0.1);
    }
    this.isCohesiveCrackLengthControl = isCohesiveCrackLengthControl; 
    this.numberOfStepPropagation = 0;
    this.averagedAdvanceVector = new IVector(3);
    this.notchLength = notchLength;
  }
  
  /**
   * Stores the original information from model's nodes.
   */
  @SuppressWarnings("unchecked")
  private void storeOriginalInformationFromNodes() { 
    ListIterator<Node> nodesFromGfemModel = model.getNodesList().listIterator();
    while (nodesFromGfemModel.hasNext()) {
      Node nodeFromGfemModel = nodesFromGfemModel.next();
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ArrayList<EnrichmentType> o = new ArrayList<EnrichmentType>();
        o.addAll((ArrayList<EnrichmentType>) nodeFromGfemModel.getNodeValues().get(Node.ENRICHMENT_TYPE));
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_ENRICHMENT_TYPE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.DOF_LABELS)) {
        StringPointValues o = new StringPointValues(); 
        o.setPointValueAsString(((StringPointValues) nodeFromGfemModel.getNodeValues().get(Node.DOF_LABELS)).getStringPointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_DOF_LABELS", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.RESTRAINTS)) {
        BooleanPointValues o = new BooleanPointValues(); 
        o.setPointValueAsBoolean(((BooleanPointValues) nodeFromGfemModel.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue());;
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_RESTRAINTS", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.COEFFICIENTS_A)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_COEFFICIENTS_A", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.COEFFICIENTS_B)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_COEFFICIENTS_B", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.COEFFICIENTS_C)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_COEFFICIENTS_C", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues();
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.PRE_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_PRE_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_ELEMENT_PRE_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_PRE_DERIVED_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_DERIVED_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_SECOND_DERIVED_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_UNKNOWN_DUAL_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.DUAL_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_DUAL_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.EQUATIONS)) {
        IntPointValues o = new IntPointValues(); 
        o.setPointValueAsInt(((IntPointValues) nodeFromGfemModel.getNodeValues().get(Node.EQUATIONS)).getIntPointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_EQUATIONS", o);
      }
    }  
  }
  
  /**
   * Stores the previous information from model's nodes.
   */
  @SuppressWarnings("unchecked")
  private void storePreviousInformationFromNodes() { 
    ListIterator<Node> nodesFromGfemModel = model.getNodesList().listIterator();
    while (nodesFromGfemModel.hasNext()) {
      Node nodeFromGfemModel = nodesFromGfemModel.next();
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ArrayList<EnrichmentType> o = new ArrayList<EnrichmentType>();
        o.addAll((ArrayList<EnrichmentType>) nodeFromGfemModel.getNodeValues().get(Node.ENRICHMENT_TYPE));
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_ENRICHMENT_TYPE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.DOF_LABELS)) {
        StringPointValues o = new StringPointValues(); 
        o.setPointValueAsString(((StringPointValues) nodeFromGfemModel.getNodeValues().get(Node.DOF_LABELS)).getStringPointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_DOF_LABELS", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.RESTRAINTS)) {
        BooleanPointValues o = new BooleanPointValues(); 
        o.setPointValueAsBoolean(((BooleanPointValues) nodeFromGfemModel.getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue());;
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_RESTRAINTS", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.COEFFICIENTS_A)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_COEFFICIENTS_A", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.COEFFICIENTS_B)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_COEFFICIENTS_B", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.COEFFICIENTS_C)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_COEFFICIENTS_C", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues();
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.PRE_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_PRE_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_ELEMENT_PRE_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_PRE_DERIVED_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_DERIVED_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_SECOND_DERIVED_STATE_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_UNKNOWN_DUAL_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        DoublePointValues o = new DoublePointValues(); 
        o.setPointValueAsDouble(((DoublePointValues) nodeFromGfemModel.getNodeValues().get(Node.DUAL_VARIABLE)).getDoublePointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_DUAL_VARIABLE", o);
      }
      if (nodeFromGfemModel.nodeValuesContainsKey(Node.EQUATIONS)) {
        IntPointValues o = new IntPointValues(); 
        o.setPointValueAsInt(((IntPointValues) nodeFromGfemModel.getNodeValues().get(Node.EQUATIONS)).getIntPointValue());
        nodeFromGfemModel.getNodeValues().put("ORIGINAL_EQUATIONS", o);
      }
    }  
  }
  
  /**
   * Builds a crack surface through the representation of an initial Discontinuity by the
   * nodal enrichment with discontinuous function.
   */
  @SuppressWarnings("unchecked")
  private void buildCrack() {
    ListIterator<Element> elms = this.model.getElementsList().listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
      while (nodes.hasNext()) {
        Node node = nodes.next().getNode();
        List<Element> elementsIBelongTo = (List<Element>) node.getNodeValues().get("ELEMENTS_I_BELONG_TO");
        if (elementsIBelongTo == null) {
          elementsIBelongTo = new ArrayList<Element>();
        }
        if (!elementsIBelongTo.contains(elm)) {
          elementsIBelongTo.add(elm);
        }
        node.getNodeValues().put("ELEMENTS_I_BELONG_TO", elementsIBelongTo);
      }
    }
    
    int numberOfSolidTetrahedra = this.geometryHandler.getM_objectConnectTetrahedra().size(); 
    for (int solidTetrahedronId = 0; solidTetrahedronId < numberOfSolidTetrahedra; solidTetrahedronId++) {
      Vector<IMatrix> pointsInCurrentTetrahedron = new Vector<IMatrix>();
      Vector<Integer> pointIds = new Vector<Integer>();
      
      Vector<Integer> pointIsAbove = new Vector<Integer>();
      Vector<Integer> signEnrichedVertexIds = new Vector<Integer>();
      Vector<Integer> branchEnrichedVertexIds = new Vector<Integer>();
      Vector<Integer> blendBranchEnrichedVertexIds = new Vector<Integer>();
      
      informationAboutPointsOnTetrahedron(solidTetrahedronId, pointIsAbove, signEnrichedVertexIds, branchEnrichedVertexIds, 
          blendBranchEnrichedVertexIds, pointIds, pointsInCurrentTetrahedron);
      
      Vector<IMatrix> tetrahedronConnectTriangle = new Vector<IMatrix>();
      Vector<Integer> triangleInFaceId = new Vector<Integer>();
      Vector<Integer> triangleAbove = new Vector<Integer>();
      getConnectTriangle(solidTetrahedronId, pointIds, pointIsAbove, tetrahedronConnectTriangle, triangleInFaceId, triangleAbove);
      
      Vector<Integer> connect = this.geometryHandler.getM_objectConnectTetrahedraWithEnrichedNodes().get(solidTetrahedronId);
      
      int[][] neighboursOfFaces = new int[4][2];
      for (int faceId = 0; faceId < 4; faceId++) {
        for (int i = 0; i < 2; i++) {
          neighboursOfFaces[faceId][i] = -1;
        }
        int currentNeighbourGlobalFaceId = this.geometryHandler.getM_globalFaceIdHasNeighbourWithglobalFaceId().get(solidTetrahedronId * 4 + faceId);
        if (currentNeighbourGlobalFaceId != -1) {
          neighboursOfFaces[faceId][0] = currentNeighbourGlobalFaceId / 4;
          neighboursOfFaces[faceId][1] = currentNeighbourGlobalFaceId % 4;
        }
      }
      
      Element currentTetrahedron = this.elements.get(solidTetrahedronId);
      this.initiateElement(currentTetrahedron, solidTetrahedronId, connect, neighboursOfFaces, pointsInCurrentTetrahedron, pointIsAbove, 
          signEnrichedVertexIds, branchEnrichedVertexIds, blendBranchEnrichedVertexIds, tetrahedronConnectTriangle, triangleInFaceId, triangleAbove);
      this.addNewIntegrationPointsToElement2(currentTetrahedron);
      // If the currentTetrahedron is separated or partially separated by discontinuity, then the associated element will be put into elemDiscontinuity list.
      int separated = (int) currentTetrahedron.getElementValues("mTetrahedronIsSeparated");
      int partSeparated = (int) currentTetrahedron.getElementValues("mTetrahedronIsPartiallySeparated");
      if ((separated == 1 || partSeparated == 1) && !this.elemDiscontinuity.contains(currentTetrahedron)) {
        this.elemDiscontinuity.add(currentTetrahedron);
      }
    }

    this.enrichingNodes();
    elms = this.elements.listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
      Vector<Boolean> elementEnrichmentEquations = new Vector<Boolean>();
      Vector<String> elementEnrichmentLabels = new Vector<String>();
      while (nodes.hasNext()) {
        Node node = nodes.next().getNode();
        StringPointValues dofLabels = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
        int numberOfStdDofs = 3;
        ListIterator<String> lbls = dofLabels.getStringPointValue().listIterator();
        int counter = 0;
        while (lbls.hasNext()) {
          if (counter < numberOfStdDofs) {
            elementEnrichmentEquations.addElement(false);
            counter++;
          } else {
            elementEnrichmentEquations.addElement(true);
          }
          String dofLabel = lbls.next();
          if (dofLabel.startsWith("D")) {
            elementEnrichmentLabels.addElement("std");
          } else {
            if (dofLabel.startsWith("Poly")) {
              elementEnrichmentLabels.addElement("Poly");
            }
            if (dofLabel.startsWith("Branch")) {
              elementEnrichmentLabels.addElement("Branch");
            }
            if (dofLabel.startsWith("Sign")) {
              elementEnrichmentLabels.addElement("Sign");
            }
            if (dofLabel.startsWith("Blend")) {
              elementEnrichmentLabels.addElement("Blend");
            }
          }
        }
      }
      boolean isEnriched = false;
      if (elementEnrichmentLabels.contains("Poly") 
          || elementEnrichmentLabels.contains("Sign")
          || elementEnrichmentLabels.contains("Branch") 
          || elementEnrichmentLabels.contains("Blend")) {
        isEnriched = true;
      }
      elm.getElementValues().put("ENRICHMENT_EQUATIONS", elementEnrichmentEquations);
      elm.getElementValues().put("ENRICHMENT_LABELS", elementEnrichmentLabels);
      elm.getElementValues().put("IS_ENRICHED", isEnriched);
      
      boolean onlySignEnriched = false;
      boolean onlyBranchEnriched = false;
      int nStdDofs = 0;
      int nPolyDofs = 0;
      int nSignDofs = 0;
      int nBranchDofs = 0;
      for (int i = 0; i < elementEnrichmentLabels.size(); i++) {
        String dofLabel = elementEnrichmentLabels.get(i);
        if (dofLabel.equalsIgnoreCase("std")) {
          nStdDofs++;
        } else if (dofLabel.equalsIgnoreCase("Poly")) {
          nPolyDofs++;
        } else if (dofLabel.equalsIgnoreCase("Sign")) {
          nSignDofs++;
        } else if (dofLabel.equalsIgnoreCase("Branch")) {
          nBranchDofs++;
        } 
      }
      if (elementEnrichmentLabels.size() - nPolyDofs - nStdDofs == nSignDofs) {
        onlySignEnriched = true;
      } else if (elementEnrichmentLabels.size() - nPolyDofs - nStdDofs == nBranchDofs) {
        onlyBranchEnriched = true;
      }
      elm.getElementValues().put("ONLY_SIGN_ENRICHED", onlySignEnriched);
      elm.getElementValues().put("ONLY_BRANCH_ENRICHED", onlyBranchEnriched);
      
      /*if (onlySignEnriched == false && onlyBranchEnriched == false) {
        System.out.print("ELEMENT " + elm.getLabel() + " ENRICHMENT LABELS : ");
        ListIterator<String> elmLbls = elementEnrichmentLabels.listIterator();
        while (elmLbls.hasNext()) {
          String elmLbl = elmLbls.next();
          System.out.print(elmLbl + "  ");
        }
        System.out.println();
      } */
    }
  }
  
  private int[] findCrackTipVerticesLabels(List<double[]> tipVtxCoords) {
    List<Integer> tipVtxLabelsList = new ArrayList<Integer>();
    double epsilon = 0.01 * Math.sqrt(this.getSurfaceGeometry().getMyFacets().get(0).getMyArea());
    ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vtx = vertices.next();
      ListIterator<double[]> vtxCoords = tipVtxCoords.listIterator();
      while (vtxCoords.hasNext()) {
        double[] vtxCoord = vtxCoords.next();
        double x = vtxCoord[0];
        double y = vtxCoord[1];
        double z = vtxCoord[2];
        IPoint3d vtxPoint = new IPoint3d(x, y, z);
        if (vtx.getCoords().distance(vtxPoint) < epsilon) {
          tipVtxLabelsList.add(vtx.getLabel());
        }
      }
    }
    int[] tipVtxLabels = new int[tipVtxLabelsList.size()];
    ListIterator<Integer> iterator = tipVtxLabelsList.listIterator();
    int i = 0;
    while (iterator.hasNext()) {
      int label = iterator.next();
      tipVtxLabels[i] = label;
      i++;
    }
    return tipVtxLabels;
  }
  
  private int[] findCrackTipVerticesLabelsCloser(List<double[]> tipVtxCoords) {
    int[] tipVtxLabels = new int[tipVtxCoords.size()];
    int i = 0;
    ListIterator<double[]> vtxCoords = tipVtxCoords.listIterator();
    while (vtxCoords.hasNext()) {
      double closerDistance = Double.POSITIVE_INFINITY;
      double dist = Double.POSITIVE_INFINITY;
      double[] vtxCoord = vtxCoords.next();
      double x = vtxCoord[0];
      double y = vtxCoord[1];
      double z = vtxCoord[2];
      int vtxLabel = -1;
      IPoint3d vtxPoint = new IPoint3d(x, y, z);
      ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        dist = vtxPoint.distance(vtx.getCoords());
        if (dist < closerDistance) {
          closerDistance = dist;
          vtxLabel = vtx.getLabel();
        }
      }
      tipVtxLabels[i] = vtxLabel;
      i++;
    }
    return tipVtxLabels;
  }
  
  /**
   * Builds the tip border of this surface discontinuity. Computes the orthonormal basis vectors
   * (normal, conormal and tangent vectors) for the vertices located at tip.
   * @param crackTipVertices Provided vertices labels at surface discontinuity tip.
   */
  private void buildSurfaceDiscontinuityTip(int[] crackTipVertices) {
    if (this.surfaceTip == null) {
      this.surfaceTip = new ArrayList<Vertex>();
    } else {
      this.surfaceTip.clear();
    }

    if (crackTipVertices == null || crackTipVertices.length == 0) {
      double epsilon = 0.001;
      Vector<Segment_3> mCutBoundary = this.geometryHandler.getM_cutBoundary();
      Iterator<Segment_3> tipSegments = mCutBoundary.iterator();
      while (tipSegments.hasNext()) {
        Segment_3 segment = tipSegments.next();
        double x0 = segment.vertex(0).x();
        double y0 = segment.vertex(0).y();
        double z0 = segment.vertex(0).z();
        double x1 = segment.vertex(1).x();
        double y1 = segment.vertex(1).y();
        double z1 = segment.vertex(1).z();
        ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
        while (vertices.hasNext()) {
          Vertex vtx = vertices.next();
          double x = vtx.getCoords().getX();
          double y = vtx.getCoords().getY();
          double z = vtx.getCoords().getZ();
          if (Math.abs(x0 - x) < epsilon && Math.abs(y0 - y) < epsilon && Math.abs(z0 - z) < epsilon && !this.surfaceTip.contains(vtx)) {
            this.surfaceTip.add(vtx);
            vtx.setTipVertex(true);
          } else if (Math.abs(x1 - x) < epsilon && Math.abs(y1 - y) < epsilon && Math.abs(z1 - z) < epsilon && !this.surfaceTip.contains(vtx)) {
            this.surfaceTip.add(vtx);
            vtx.setTipVertex(true);
          }
        }
      }
    } else {
      List<Integer> providedTipVerticesLabels = new ArrayList<Integer>();
      for (int i = 0; i < crackTipVertices.length; i++) {
        providedTipVerticesLabels.add(crackTipVertices[i]);
      }
      ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (providedTipVerticesLabels.contains(vtx.getLabel())) {
          this.surfaceTip.add(vtx);
          vtx.setTipVertex(true);
        }
      }
    }

    // for each vertex on surface discontinuity tip verifies if vertex is on, inside or outside the solid boundaries
    int nbOfTipVertices = this.surfaceTip.size();
    int nbOfTipVerticesOutSide = 0;
    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] point = tipVertex.getCoords().getCoords();
      boolean inside = false;
      ListIterator<Element> elms = this.model.getElementsList().listIterator();
      while (elms.hasNext() && !inside) {
        Element elm = elms.next();
        if (this.isInsideTetrahedron(point, elm)) {
          tipVertex.setInsideBoundaries(true);
          tipVertex.setOutsideBoundaries(false);
          tipVertex.setOnBoundary(false);
          inside = true;
        } else if (this.isOnTetrahedronBoundaries(point, elm)) {
          tipVertex.setInsideBoundaries(true);
          tipVertex.setOutsideBoundaries(false);
          tipVertex.setOnBoundary(true);
          inside = true;
        } 
      }
      if (inside == false) {
        tipVertex.setInsideBoundaries(false);
        tipVertex.setOutsideBoundaries(true);
        tipVertex.setOnBoundary(false);
        nbOfTipVerticesOutSide++;
      }
    }
    if (nbOfTipVerticesOutSide == nbOfTipVertices && this.crackMustCompletelySplitTheSolid) {
      this.crackCompletelySplitTheSolid = true;
    }

    // computes normal vector at vertices belonging to the surface tip
    this.surfaceGeometry.computeOffsetQuadricNormalVectors(this.surfaceTip); 
    // computes tangent vector at vertices belonging to the surface tip
    this.surfaceGeometry.computeTangentVectors(this.surfaceTip);
    // computes conormal vector at vertices belonging to the surface tip
    this.surfaceGeometry.computeConormalVectors(this.surfaceTip);

    // Finds the tip facet edges of this surface discontinuity
    List<FacetEdge> myTipFacetEdges = new ArrayList<FacetEdge>();
    tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      ListIterator<Facet> tipFacets = tipVertex.getFacetsIbelongTo().listIterator();
      while (tipFacets.hasNext()) {
        Facet tipFacet = tipFacets.next();
        ListIterator<FacetEdge> tipFacetEdges = tipFacet.getMyEdges().listIterator();
        while (tipFacetEdges.hasNext()) {
          FacetEdge tipFacetEdge = tipFacetEdges.next();
          if (tipFacetEdge.isTipFacetEdge() && !myTipFacetEdges.contains(tipFacetEdge)) {
            myTipFacetEdges.add(tipFacetEdge);
          }
        }
      }
    }
    this.setSurfaceTipEdges(myTipFacetEdges);

    // Finds the tip facet edges that are partially outside the solid boundaries
    List<FacetEdge> myTipFacetEdgesPartiallyOutsideBoundaries = new ArrayList<FacetEdge>();
    ListIterator<FacetEdge> myTipFacetEdgesIterator = myTipFacetEdges.listIterator();
    while (myTipFacetEdgesIterator.hasNext()) {
      FacetEdge tipFacetEdge = myTipFacetEdgesIterator.next();
      int nVtxInside = 0;
      int nVtxOutside = 0;
      int nVtxOnBoundary = 0;
      ListIterator<Vertex> vertices = tipFacetEdge.getMyVertices().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOutsideBoundaries()) {
          nVtxOutside++;
        } else {
          if (vtx.isOnBoundary()) {
            nVtxOnBoundary++;
          } else {
            nVtxInside++;
          }
        }
      }
      if (((nVtxInside == 1 && nVtxOutside == 1) || (nVtxInside == 1 && nVtxOnBoundary == 1) || (nVtxOutside == 1 && nVtxOnBoundary == 1)) 
          && !myTipFacetEdgesPartiallyOutsideBoundaries.contains(tipFacetEdge)) {
        myTipFacetEdgesPartiallyOutsideBoundaries.add(tipFacetEdge);
      }
    }
    // Computes the intersection between tip facet edges that are partially outside the solid boundaries and the solid
    // and creates a new vertex on boundary
    List<Vertex> boundaryVertices = new ArrayList<Vertex>();
    int borderVertexCounter = 0;
    ListIterator<FacetEdge> myTipFacetEdgesOutsideBoundariesIterator = myTipFacetEdgesPartiallyOutsideBoundaries.listIterator();
    while (myTipFacetEdgesOutsideBoundariesIterator.hasNext()) {
      FacetEdge tipFacetEdgeOutsideBoundaries = myTipFacetEdgesOutsideBoundariesIterator.next();
      ListIterator<IPoint3d> points = tipFacetEdgeOutsideBoundaries.getAlignedPointsOnMe(20).listIterator();
      List<Element> elms = new ArrayList<Element>();
      while (points.hasNext()) {
        IPoint3d point = points.next();
        List<Element> elmList = this.getElementsThatOwnsPoint(point.getCoords());
        if (!elmList.isEmpty()) {
          ListIterator<Element> listOfElms = elmList.listIterator();
          while (listOfElms.hasNext()) {
            Element element = listOfElms.next();
            if (!elms.contains(element)) {
              elms.add(element);
            }
          }
        }
      }
      List<Point_3> intersectionPointList = new ArrayList<Point_3>();
      Vector<Triangle_3> objectTriangles = this.geometryHandler.getM_objectTriangles();
      ListIterator<Element> elements = elms.listIterator();
      while (elements.hasNext()) {
        Element elm = elements.next();
        int elmIndex = this.model.getElementsList().indexOf(elm);
        int elmTriangleStartIndex = elmIndex * 4;
        int elmTriangleEndIndex = elmTriangleStartIndex + 4;
        List<Triangle_3> elmTriangles = new ArrayList<Triangle_3>();
        for (int i = elmTriangleStartIndex; i < elmTriangleEndIndex; i++) {
          elmTriangles.add(objectTriangles.get(i));
        }
        List<Triangle_3> elmBorderTriangles = new ArrayList<Triangle_3>();
        elmBorderTriangles.addAll(elmTriangles);

        // test - 27-07-19
        ListIterator<Triangle_3> elmBorderTrianglesIterator = elmBorderTriangles.listIterator();
        while (elmBorderTrianglesIterator.hasNext()) {
          Triangle_3 elmBorderTriangle = elmBorderTrianglesIterator.next();
          double xA = tipFacetEdgeOutsideBoundaries.getMyVertices().get(0).getCoords().getX();
          double yA = tipFacetEdgeOutsideBoundaries.getMyVertices().get(0).getCoords().getY();
          double zA = tipFacetEdgeOutsideBoundaries.getMyVertices().get(0).getCoords().getZ();
          Point_3 pointA = new Point_3(xA, yA, zA);
          double xB = tipFacetEdgeOutsideBoundaries.getMyVertices().get(1).getCoords().getX();
          double yB = tipFacetEdgeOutsideBoundaries.getMyVertices().get(1).getCoords().getY();
          double zB = tipFacetEdgeOutsideBoundaries.getMyVertices().get(1).getCoords().getZ();
          Point_3 pointB = new Point_3(xB, yB, zB);
          Line_3 tipBorderLine = new Line_3(pointA, pointB);
          Object intersection = CGAL.Kernel.CGAL_Kernel.intersection(tipBorderLine, elmBorderTriangle);
          if (intersection.is_Point_3()) {
            Point_3 intersectionPoint = intersection.get_Point_3();
            intersectionPointList.add(intersectionPoint);
          }
        }
      }
      Vertex vtxRef = getReferenceVertexCloserToSurfaceTipCentroid();
      Point_3 pointRef = new Point_3(vtxRef.getCoords().getX(), vtxRef.getCoords().getY(), vtxRef.getCoords().getZ());
      Point_3 intersectionPoint = getPointFurtherFromProvidedPoint(pointRef, intersectionPointList);
      // test - 27-07-19

      //verifies if the intersection point lies inside de crack tip facet edges
      double[] point = new double[3];
      point[0] = intersectionPoint.x();
      point[1] = intersectionPoint.y();
      point[2] = intersectionPoint.z();
      boolean intersectionPointIsInsideFacetEdge = tipFacetEdgeOutsideBoundaries.pointLiesInsideMe(point);
      if (intersectionPointIsInsideFacetEdge) {
        Vertex boundaryVertex = new Vertex();
        boundaryVertex.setLabel(9999900 + borderVertexCounter); 
        boundaryVertex.setCoords(new IPoint3d(intersectionPoint.x(), intersectionPoint.y(), intersectionPoint.z()));
        boundaryVertex.setInsideBoundaries(true);
        boundaryVertex.setOutsideBoundaries(false);
        boundaryVertex.setOnBoundary(true);
        boundaryVertex.setTipVertex(true);
        boundaryVertex.setMySurface(this.getSurfaceGeometry());
        Vertex neighborVertexInsideBoundary = null;
        if (tipFacetEdgeOutsideBoundaries.getMyVertices().get(0).isInsideBoundaries()) {
          neighborVertexInsideBoundary = tipFacetEdgeOutsideBoundaries.getMyVertices().get(0);
        } else {
          neighborVertexInsideBoundary = tipFacetEdgeOutsideBoundaries.getMyVertices().get(1);
        }
        IVector normal = neighborVertexInsideBoundary.getNormalVector();
        IVector tangent = tipFacetEdgeOutsideBoundaries.getMyNormalizedVector();
        if (neighborVertexInsideBoundary.getTangentVector().dot(tangent) < 0) {
          tangent.scale(-1.0); 
        }
        
        if (this.globalCrackFrontNormalVector.dot(normal) < 0) {
          normal.scale(-1.0);
        }
        IVector glCrackFrontTangentVector = new IVector(this.globalCrackFrontTangentVector);
        if (glCrackFrontTangentVector.dot(tangent) < 0) {
          tangent.scale(-1.0);
        }
        
        IVector conormal = normal.cross(tangent);
        boundaryVertex.setNormalVector(normal);
        boundaryVertex.setTangentVector(tangent);
        boundaryVertex.setConormalVector(conormal);
        List<Facet> facetsA = tipFacetEdgeOutsideBoundaries.getMyVertices().get(0).getFacetsIbelongTo();
        List<Facet> facetsB = tipFacetEdgeOutsideBoundaries.getMyVertices().get(1).getFacetsIbelongTo();
        List<Facet> facetsAb = new ArrayList<Facet>();
        facetsAb.addAll(facetsA);
        facetsAb.addAll(facetsB);
        final Set<Facet> setToReturn = new HashSet<Facet>();
        final Set<Facet> set1 = new HashSet<Facet>();
        for (Facet currentFacet : facetsAb) {
          if (!set1.add(currentFacet)) {
            setToReturn.add(currentFacet);
          }
        }
        List<Facet> facetsThatOwnsBoundaryVertex = new ArrayList<Facet>(setToReturn);
        boundaryVertex.setFacetsIbelongTo(facetsThatOwnsBoundaryVertex);
        ListIterator<Facet> facetsThatOwnsBoundaryVertexIterator = facetsThatOwnsBoundaryVertex.listIterator();
        while (facetsThatOwnsBoundaryVertexIterator.hasNext()) {
          Facet facetThatOwnsBoundaryVertex = facetsThatOwnsBoundaryVertexIterator.next();
          if (!facetThatOwnsBoundaryVertex.getMyVertices().contains(boundaryVertex)) {
            facetThatOwnsBoundaryVertex.addVertex(boundaryVertex);
          }
        }
        tipFacetEdgeOutsideBoundaries.addVertex(boundaryVertex);
        if (!boundaryVertices.contains(boundaryVertex)) {
          boundaryVertices.add(boundaryVertex);
        }
        borderVertexCounter++;
      }
    }
    List<Vertex> boundaryVerticesToExclude = new ArrayList<Vertex>();
    List<Vertex> boundaryVerticesToInclude = new ArrayList<Vertex>();
    // Verifies if there are duplicate (or very closer) boundary vertices
    if (boundaryVertices.size() > 2) {
      double epsilon = 0.01 * Math.sqrt(this.getSurfaceGeometry().getMyFacets().get(0).getMyArea());
      System.out.println("epsilon = " + epsilon);
      List<Vertex> boundaryVerticesAux1 = new ArrayList<Vertex>();
      boundaryVerticesAux1.addAll(boundaryVertices);
      List<Vertex> boundaryVerticesAux2 = new ArrayList<Vertex>();
      boundaryVerticesAux2.addAll(boundaryVertices);
      ListIterator<Vertex> boundaryVerticesAux1It = boundaryVerticesAux1.listIterator();
      while (boundaryVerticesAux1It.hasNext()) {
        Vertex boundaryVertexAux1 = boundaryVerticesAux1It.next();
        ListIterator<Vertex> boundaryVerticesAux2It = boundaryVerticesAux2.listIterator();
        while (boundaryVerticesAux2It.hasNext()) {
          Vertex boundaryVertexAux2 = boundaryVerticesAux2It.next();
          if (boundaryVertexAux1.equals(boundaryVertexAux2) && !boundaryVerticesToInclude.contains(boundaryVertexAux1) && !boundaryVerticesToExclude.contains(boundaryVertexAux1)) {
            boundaryVerticesToInclude.add(boundaryVertexAux1);
          } else {
            double dist = boundaryVertexAux1.getCoords().distance(boundaryVertexAux2.getCoords());
            System.out.println("dist = " + dist);
            if (dist < epsilon && !boundaryVerticesToExclude.contains(boundaryVertexAux2) && !boundaryVerticesToInclude.contains(boundaryVertexAux2)) {
              boundaryVerticesToExclude.add(boundaryVertexAux2);
            }
          }
        }
      }
      boundaryVertices.removeAll(boundaryVerticesToExclude);
    }
    
    for (int i = 0; i < boundaryVertices.size(); i++) {
      Vertex boundaryVertex = boundaryVertices.get(i);
      boundaryVertex.setLabel(9999900 + i);
    }
    
    this.surfaceTip.addAll(boundaryVertices);
  }
  
  private void informationAboutPointsOnTetrahedron(int tetrahedronId, Vector<Integer> pointIsAbove, Vector<Integer> signEnrichedVertexIds, 
      Vector<Integer> branchEnrichedVertexIds, Vector<Integer> blendBranchEnrichedVertexIds, Vector<Integer> pointIds, Vector<IMatrix> points) {
    for (int localPointId = 0; localPointId < 4; localPointId++) {
      int currentPointId = (this.geometryHandler.getM_objectConnectTetrahedraWithEnrichedNodes().get(tetrahedronId)).get(localPointId);
      pointIds.add(currentPointId);
      int id = this.geometryHandler.getVectorIdOfIntEntry(currentPointId, this.geometryHandler.getM_signEnrichedObjectPoints(), -1);
      if (id != -1) {
        signEnrichedVertexIds.add(localPointId);
      }

      id = this.geometryHandler.getVectorIdOfIntEntry(currentPointId, this.geometryHandler.getM_branchEnrichedObjectPoints(), -1);
      if (id != -1) {
        branchEnrichedVertexIds.add(localPointId);
      }
      
      id = this.geometryHandler.getVectorIdOfIntEntry(currentPointId, this.geometryHandler.getM_blendBranchEnrichedObjectPoints(), -1);
      if (id != -1) {
        blendBranchEnrichedVertexIds.add(localPointId);
      }
    }
    this.geometryHandler.getVectorIdsOfIntEntry(tetrahedronId, this.geometryHandler.getM_intersectionPointInObjectTetrahedronId(), pointIds);
    ListIterator<Integer> iter = pointIds.listIterator();
    while (iter.hasNext()) {
      int currentId = iter.next();
      Point_3 currentPointCgal = this.geometryHandler.getM_intersectionPoints().get(currentId);
      IMatrix currentPoint = new IMatrix(3, 1);
      for (int i = 0; i < 3; i++) {
        double value = 0;
        if (i == 0) {
          value = currentPointCgal.x();
        }
        if (i == 1) {
          value = currentPointCgal.y();
        }
        if (i == 2) {
          value = currentPointCgal.z();
        }
        currentPoint.setElement(i, 0, value);
      }
      points.add(currentPoint);
      pointIsAbove.add(this.geometryHandler.getM_intersectionPointAbove().get(currentId));
    }
  }
  
  private void getConnectTriangle(int tetrahedronId, Vector<Integer> pointIds, Vector<Integer> pointIsAbove, Vector<IMatrix> connectTriangle, 
      Vector<Integer> triangleInFaceId, Vector<Integer> triangleAbove) {
    int[][] nodesOnTetrahedronFaces = {{1, 2, 3}, {0, 3, 2}, {0, 1, 3}, {0, 2, 1}};

    IMatrix currentConnectTriangle = null;
    for (int faceId = 0; faceId < 4; faceId++) {
      if (!faceIntersectsWithCut(tetrahedronId * 4 + faceId)) {
        currentConnectTriangle = new IMatrix(3, 1);
        for (int pointId = 0; pointId < 3; pointId++) {
          currentConnectTriangle.setElement(pointId, 0, nodesOnTetrahedronFaces[faceId][pointId]);
        }
        connectTriangle.add(currentConnectTriangle);
        triangleInFaceId.add(faceId);
        triangleAbove.add(pointIsAbove.get(nodesOnTetrahedronFaces[faceId][0]));//vertexIsAbove[nodesOnTetrahedronFaces[faceId][0]]
      }
    }

    Vector<Integer> triangleIds = new Vector<Integer>();
    this.geometryHandler.getVectorIdsOfIntEntry(tetrahedronId, this.geometryHandler.getM_TriangleOfTriangulationInObjectTetrahedronId(), triangleIds);
    ListIterator<Integer> iter = triangleIds.listIterator();
    while (iter.hasNext()) {
      currentConnectTriangle = new IMatrix(3, 1);
      int triangleId = iter.next();
      int idInMcutModelMintersectionPoints = this.geometryHandler.getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle().get(triangleId).get(0);
      int idInPointsInCurrentTetrahedron = this.geometryHandler.getVectorIdOfIntEntry(idInMcutModelMintersectionPoints, pointIds, -1);
      currentConnectTriangle.setElement(0, 0, idInPointsInCurrentTetrahedron);
      idInMcutModelMintersectionPoints = this.geometryHandler.getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle().get(triangleId).get(1);
      idInPointsInCurrentTetrahedron = this.geometryHandler.getVectorIdOfIntEntry(idInMcutModelMintersectionPoints, pointIds, -1);
      currentConnectTriangle.setElement(1, 0, idInPointsInCurrentTetrahedron);
      idInMcutModelMintersectionPoints = this.geometryHandler.getM_triangulationOfCutObjectTetrahedronFacesConnectTriangle().get(triangleId).get(2);
      idInPointsInCurrentTetrahedron = this.geometryHandler.getVectorIdOfIntEntry(idInMcutModelMintersectionPoints, pointIds, -1);
      currentConnectTriangle.setElement(2, 0, idInPointsInCurrentTetrahedron);

      connectTriangle.add(currentConnectTriangle);
      triangleInFaceId.add(this.geometryHandler.getM_TriangleOfTriangulationInObjectTriangleId().get(triangleId) % 4);
      triangleAbove.add(this.geometryHandler.getM_TriangleOfTriangulationAbove().get(triangleId));
    }
  }
  
  private boolean faceIntersectsWithCut(int globalFaceId) {
    int[][] edgesOnTetrahedronFaces = {{1, 5, 3}, {4, 5, 2}, {0, 3, 4}, {2, 1, 0}};

    for (int edgeId = 0; edgeId < 3; edgeId++) {
      int currentGlobalEdgeId = (globalFaceId / 4) * 6 + edgesOnTetrahedronFaces[globalFaceId % 4][edgeId];
      int id = this.geometryHandler.getVectorIdOfIntEntry(currentGlobalEdgeId, this.geometryHandler.getM_objectSplitSegmentIds(), -1);
      if (id != -1) {
        return true;
      }
    }
    return false;
  }
  
  @SuppressWarnings("unchecked")
  private void initiateElement(Element elm, int solidTetrahedronId, Vector<Integer> connect, int[][] neighboursOfFaces, Vector<IMatrix> pointsInCurrentTetrahedron,
      Vector<Integer> pointIsAbove, Vector<Integer> signEnrichedVertexIds, Vector<Integer> branchEnrichedVertexIds, Vector<Integer> blendBranchEnrichedVertexIds, 
      Vector<IMatrix> tetrahedronConnectTriangle, Vector<Integer> triangleInFaceId, Vector<Integer> triangleAbove) {
    
    elm.setElementValues("mSurfaceDiscontinuity", this);
        
    Integer mTetrahedronId = solidTetrahedronId;
    elm.setElementValues("mTetrahedronId", mTetrahedronId);
    Vector<Integer> mConnect = connect;
    elm.setElementValues("mConnect", mConnect);
    int[][] mNeighboursOfFaces = neighboursOfFaces;
    elm.setElementValues("mNeighboursOfFaces", mNeighboursOfFaces);
    
    Vector<Integer> mTriangleInFaceId = new Vector<Integer>();
    for (int faceId = 0; faceId < 4; faceId++) {
      for (int i = 0; i < 2; i++) { // i=0 is the element and i=1 is the local face Id
        mNeighboursOfFaces[faceId][i] = neighboursOfFaces[faceId][i];
      }
      mTriangleInFaceId.add(faceId);
    }
    elm.setElementValues("mTriangleInFaceId", mTriangleInFaceId);
    
    Vector<IMatrix> mPoints = pointsInCurrentTetrahedron;
    elm.setElementValues("mPoints", mPoints);
    
    Vector<IMatrix> mConnectTriangle = new Vector<IMatrix>(); // for the visualization
    int[][] nodesOnTetrahedronFaces = {{1, 2, 3}, {0, 3, 2}, {0, 1, 3}, {0, 2, 1}};
    for (int faceId = 0; faceId < 4; faceId++) {
      IMatrix currentConnectTriangle = new IMatrix(3, 1);
      for (int pointId = 0; pointId < 3; pointId++) {
        currentConnectTriangle.setElement(pointId, 0, nodesOnTetrahedronFaces[faceId][pointId]);
      }
      mConnectTriangle.add(currentConnectTriangle);
    }
    elm.setElementValues("mConnectTriangle", mConnectTriangle);
    
    Vector<Integer> mPointIsAbove = pointIsAbove;
    elm.setElementValues("mPointIsAbove", mPointIsAbove);
    
    Vector<Double> mPointsR = new Vector<Double>();
    Vector<Double> mPointsPhi = new Vector<Double>();
    int numberOfPointsIncludingTheCutPoints = mPoints.size();
    for (int j = 0; j < numberOfPointsIncludingTheCutPoints; j++) {
      mPointsR.add(0.0);
      mPointsPhi.add(0.0);
    }
    elm.setElementValues("mPointsR", mPointsR);
    elm.setElementValues("mPointsPhi", mPointsPhi);
    Vector<Vector<Double>> mShapeFunctions = new Vector<Vector<Double>>(); // here we calculate the shape function of all points
    mShapeFunctions.setSize(numberOfPointsIncludingTheCutPoints);
    Vector<Vector<Double>> mShapeFunctionsOriginal = new Vector<Vector<Double>>();
    mShapeFunctionsOriginal.setSize(numberOfPointsIncludingTheCutPoints);
    elm.setElementValues("mShapeFunctions", mShapeFunctions);
    Vector<IMatrix> mPointsDisplaced = new Vector<IMatrix>();
    mPointsDisplaced.setSize(numberOfPointsIncludingTheCutPoints);
    elm.setElementValues("mPointsDisplaced", mPointsDisplaced);
    
    IMatrix mGlobalToLocal = new IMatrix(3, 3);
    getGlobalToLocal(mPoints, mGlobalToLocal);
    elm.setElementValues("mGlobalToLocal", mGlobalToLocal);
    
    int[] mEdgeIsSplit = new int[6];
    int[] mFaceIsSeparated = new int[4];
    int[] mFaceIsPartiallySeparated = new int[4];
    int mTetrahedronIsSeparated = 0;
    int mTetrahedronIsPartiallySeparated = 0;
    int[] mTetrahedronIsSeparatedAndPartiallySeparated = getInformationAboutPartialAndCompleteCut(mTetrahedronId, mEdgeIsSplit, mFaceIsSeparated, mFaceIsPartiallySeparated, 
        mTetrahedronIsSeparated, mTetrahedronIsPartiallySeparated);
    mTetrahedronIsSeparated = mTetrahedronIsSeparatedAndPartiallySeparated[0];
    mTetrahedronIsPartiallySeparated = mTetrahedronIsSeparatedAndPartiallySeparated[1];
    elm.setElementValues("mEdgeIsSplit", mEdgeIsSplit);
    elm.setElementValues("mFaceIsSeparated", mFaceIsSeparated);
    elm.setElementValues("mFaceIsPartiallySeparated", mFaceIsPartiallySeparated);
    elm.setElementValues("mTetrahedronIsSeparated", mTetrahedronIsSeparated);
    elm.setElementValues("mTetrahedronIsPartiallySeparated", mTetrahedronIsPartiallySeparated);
    
    Vector<Integer> mSignEnrichedVertexIds = new Vector<Integer>();
    Vector<Integer> mBranchEnrichedVertexIds = new Vector<Integer>();
    Vector<Integer> mBlendBranchEnrichedVertexIds = new Vector<Integer>();
    /*if (mTetrahedronIsSeparated == 1) {
      mSignEnrichedVertexIds = signEnrichedVertexIds;
    }*/  
    mSignEnrichedVertexIds = signEnrichedVertexIds; // Teste
    mBranchEnrichedVertexIds = branchEnrichedVertexIds;
    mBlendBranchEnrichedVertexIds = blendBranchEnrichedVertexIds;
    elm.setElementValues("mSignEnrichedVertexIds", mSignEnrichedVertexIds);
    elm.setElementValues("mBranchEnrichedVertexIds", mBranchEnrichedVertexIds);
    elm.setElementValues("mBlendBranchEnrichedVertexIds", mBlendBranchEnrichedVertexIds);
    
    elm.setElementValues("mTreatBlendingElements", this.treatBlendingElements);
    
    Integer mNumberOfElementNodes = 4 + mTetrahedronIsSeparated * signEnrichedVertexIds.size() + this.numberOfBranchFunctions * branchEnrichedVertexIds.size() + this.numberOfBranchFunctions * blendBranchEnrichedVertexIds.size();
    elm.setElementValues("mNumberOfElementNodes", mNumberOfElementNodes);
    
    getShapeFunctionsOf_m_points(mPoints, mGlobalToLocal, mSignEnrichedVertexIds, mBranchEnrichedVertexIds, mBlendBranchEnrichedVertexIds, mPointIsAbove, mPointsR, mPointsPhi, mShapeFunctions, mShapeFunctionsOriginal, elm);
    elm.setElementValues("mPointsR", mPointsR);
    elm.setElementValues("mPointsPhi", mPointsPhi);
    elm.setElementValues("mShapeFunctions", mShapeFunctions);
    elm.setElementValues("mShapeFunctionsOriginal", mShapeFunctionsOriginal);
    
    mConnectTriangle = tetrahedronConnectTriangle;
    elm.setElementValues("mConnectTriangle", mConnectTriangle);
    mTriangleInFaceId = triangleInFaceId;
    elm.setElementValues("mTriangleInFaceId", mTriangleInFaceId);
    Vector<Integer> mTriangleAbove = triangleAbove;
    elm.setElementValues("mTriangleAbove", mTriangleAbove);

    // get the gauss integration points in the unit element
    Vector<IMatrix> mGaussIntPoints = new Vector<IMatrix>();
    Vector<Double> mGaussIntWeights = new Vector<Double>();
    getGaussIntegrationPoints(mGaussIntPoints, mGaussIntWeights);
    elm.setElementValues("mGaussIntPoints", mGaussIntPoints);
    elm.setElementValues("mGaussIntWeights", mGaussIntWeights);

    // get the integration points
    int mNumberOfIntegrationPoints = 0;
    int mNumberOfSegments = 0;
    int[] numberOfIPsAndSegs = getNumberOfEquallyDistributedIntegrationPoints(this.numberOfIntegrationPoints, mNumberOfIntegrationPoints, mNumberOfSegments);
    mNumberOfIntegrationPoints = numberOfIPsAndSegs[0];
    mNumberOfSegments = numberOfIPsAndSegs[1];
    elm.setElementValues("mNumberOfIntegrationPoints", mNumberOfIntegrationPoints);
    elm.setElementValues("mNumberOfSegments", mNumberOfSegments);
    getEquallyDistributedIntegrationPoints(mNumberOfSegments, elm);

    // get cgal representation of integration points
    Vector<Point_3> integrationPointsCgal = new Vector<Point_3>();
    ListIterator<IMatrix> iter = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).listIterator();
    while (iter.hasNext()) {
      IMatrix currentPoint = iter.next();
      Point_3 currentPointCgal = new Point_3(currentPoint.getElement(0, 0), currentPoint.getElement(1, 0), currentPoint.getElement(2, 0));
      integrationPointsCgal.add(currentPointCgal);
    }

    // check whether integration points are above or below
    Vector<Integer> mIntegrationPointIsAbove = new Vector<Integer>();
    if (signEnrichedVertexIds.size() != 0) {
      this.geometryHandler.pointsAbove2(integrationPointsCgal, mIntegrationPointIsAbove);
      for (int integrationPointId = 0; integrationPointId < mNumberOfIntegrationPoints; integrationPointId++) {
        if (mIntegrationPointIsAbove.get(integrationPointId) < -1) {
          System.out.println("WATCH OUT, in Element " +  mTetrahedronId + " the integration point with Id " + integrationPointId + " lies ON the cut!");
        }
      }
    }
    elm.setElementValues("mIntegrationPointIsAbove", mIntegrationPointIsAbove);

    // get the coordinates of the integration points in the (r,phi) coordinate system, 
    Vector<Double> mIntegrationPointR = new Vector<Double>();
    Vector<Double> mIntegrationPointPhi = new Vector<Double>();
    Vector<Double> mIntegrationPointXdependentOnCutFront = new Vector<Double>();
    Vector<Double> mIntegrationPointYdependentOnCutFront = new Vector<Double>();
    Vector<Integer> mIntegrationPointClosestToCutBoundaryElementId = new Vector<Integer>();
    if (mBranchEnrichedVertexIds.size() != 0) {
      mIntegrationPointR.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointPhi.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointXdependentOnCutFront.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointYdependentOnCutFront.setSize(mNumberOfIntegrationPoints);
      mIntegrationPointClosestToCutBoundaryElementId.setSize(mNumberOfIntegrationPoints);

      this.geometryHandler.getR_Phi_XAndYOfPointsDependentOnCutFront(integrationPointsCgal,
          mIntegrationPointR, mIntegrationPointPhi,
          mIntegrationPointXdependentOnCutFront, mIntegrationPointYdependentOnCutFront,
          mIntegrationPointClosestToCutBoundaryElementId);
    }
    elm.setElementValues("mIntegrationPointR", mIntegrationPointR);
    elm.setElementValues("mIntegrationPointPhi", mIntegrationPointPhi);
    elm.setElementValues("mIntegrationPointXdependentOnCutFront", mIntegrationPointXdependentOnCutFront);
    elm.setElementValues("mIntegrationPointYdependentOnCutFront", mIntegrationPointYdependentOnCutFront);
    elm.setElementValues("mIntegrationPointClosestToCutBoundaryElementId", mIntegrationPointClosestToCutBoundaryElementId);
  }
  
  private int[] getInformationAboutPartialAndCompleteCut(Integer mTetrahedronId, int[] mEdgeIsSplit, int[] mFaceIsSeparated, int[] mFaceIsPartiallySeparated, 
      int mTetrahedronIsSeparated, int mTetrahedronIsPartiallySeparated) {
    int[][] edgesOnTetrahedronFaces = {{1, 5, 3}, {4, 5, 2}, {0, 3, 4}, {2, 1, 0}};

    for (int edgeId = 0; edgeId < 6; edgeId++) {
      int currentGlobalEdgeId = mTetrahedronId * 6 + edgeId;
      int id = this.geometryHandler.getVectorIdOfIntEntry(currentGlobalEdgeId, this.geometryHandler.getM_objectSplitSegmentIds(), 0);
      int idNotEqualToMinusOne = 0;
      if (id != -1) {
        idNotEqualToMinusOne = 1;
      }
      mEdgeIsSplit[edgeId] = (idNotEqualToMinusOne);
    }
    int helpEdge = 0;
    for (int edgeId = 0; edgeId < 6; edgeId++) {
      helpEdge += mEdgeIsSplit[edgeId];
    }
    if (helpEdge != 0) {
      int helpElement = 0;
      for (int faceId = 0; faceId < 4; faceId++) {
        int helpFace = 0;
        for (int edgeIdFace = 0; edgeIdFace < 3; edgeIdFace++) {
          helpFace += mEdgeIsSplit[edgesOnTetrahedronFaces[faceId][edgeIdFace]]; 
        }
        int helpFaceGreaterThanOne = 0;
        if (helpFace > 1) {
          helpFaceGreaterThanOne = 1;
        }
        int helpFaceEqualToOne = 0;
        if (helpFace == 1) {
          helpFaceEqualToOne = 1;
        }
        mFaceIsSeparated[faceId] = helpFaceGreaterThanOne;
        mFaceIsPartiallySeparated[faceId] = helpFaceEqualToOne;
        helpElement += mFaceIsSeparated[faceId];
      }
      int helpElementGreaterThanTwo = 0;
      if (helpElement > 2) {
        helpElementGreaterThanTwo = 1;
      }
      int helpElementLessThanThree = 0;
      if (helpElement < 3) {
        helpElementLessThanThree = 1;
      }
      mTetrahedronIsSeparated = helpElementGreaterThanTwo;
      mTetrahedronIsPartiallySeparated = helpElementLessThanThree;
    } else {
      mTetrahedronIsSeparated = 0;
      mTetrahedronIsPartiallySeparated = 0;
      for (int faceId = 0; faceId < 4; faceId++) {
        mFaceIsSeparated[faceId] = 0;
        mFaceIsPartiallySeparated[faceId] = 0;
      }
    }
    int[] mTetrahedronIsSeparatedAndPartiallySeparated = new int[2];
    mTetrahedronIsSeparatedAndPartiallySeparated[0] = mTetrahedronIsSeparated;
    mTetrahedronIsSeparatedAndPartiallySeparated[1] = mTetrahedronIsPartiallySeparated;
    return mTetrahedronIsSeparatedAndPartiallySeparated;
  } 
  
  private void getGaussIntegrationPoints(Vector<IMatrix> integrationPoints, Vector<Double> integrationWeights) {
    int numberOfIntegrationPointsTet = 1;
    // follows XFEMForceField<DataTypes>::InitializeIntegrationPointsAndWeights()
    double alpha1 = 0.58541020;
    double beta1 = 0.13819660;

    double alpha2 = 0.785714285714286;
    double beta2 = 0.071428571428571;

    double alpha3 = 0.399403576166799;
    double  beta3 = 0.100596423833201;

    double[] intPoints = new double[numberOfIntegrationPointsTet * 3];
    double[] intWeights = new double[numberOfIntegrationPointsTet];

    switch (numberOfIntegrationPointsTet) {
      case 1:
        intPoints[0] = 0.25;
        intPoints[1] = 0.25;
        intPoints[2] = 0.25;
        intWeights[0] = (double) 1.0;
        break;
      case 4:
        intPoints[0] = alpha1;
        intPoints[1] = beta1;
        intPoints[2] = beta1;
        intPoints[3] = beta1;
        intPoints[4] = alpha1;
        intPoints[5] = beta1;
        intPoints[6] = beta1;
        intPoints[7] = beta1;
        intPoints[8] = alpha1;
        intPoints[9] = beta1;
        intPoints[10] = beta1;
        intPoints[11] = beta1;
        intWeights[0] = 0.25;
        intWeights[1] = 0.25;
        intWeights[2] = 0.25;
        intWeights[3] = 0.25;
        break;
      case 5:
        intPoints[0] = 0.25;
        intPoints[1] = 0.25;
        intPoints[2] = 0.25;
        intPoints[3] = 0.5;
        intPoints[4] = 1.0 / 6.0;
        intPoints[5] = 1.0 / 6.0;
        intPoints[6] = 1.0 / 6.0;
        intPoints[7] = 0.5;
        intPoints[8] = 1.0 / 6.0;
        intPoints[9] = 1.0 / 6.0;
        intPoints[10] = 1.0 / 6.0;
        intPoints[11] = 0.5;
        intPoints[12] = 1.0 / 6.0;
        intPoints[13] = 1.0 / 6.0;
        intPoints[14] = 1.0 / 6.0;
        intWeights[0] = -0.8;
        intWeights[1] = 9.0 / 20.0;
        intWeights[2] = 9.0 / 20.0;
        intWeights[3] = 9.0 / 20.0;
        intWeights[4] = 9.0 / 20.0;
        break;
      case 11:
        intPoints[0] = 0.25;
        intPoints[1] = 0.25;
        intPoints[2] = 0.25;
        intPoints[3] = alpha2;
        intPoints[4] = beta2;
        intPoints[5] = beta2;
        intPoints[6] = beta2;
        intPoints[7] = alpha2;
        intPoints[8] = beta2;
        intPoints[9] = beta2;
        intPoints[10] = beta2;
        intPoints[11] = alpha2;
        intPoints[12] = beta2;
        intPoints[13] = beta2;
        intPoints[14] = beta2;
        intPoints[15] = alpha3;
        intPoints[16] = alpha3;
        intPoints[17] = beta3;
        intPoints[18] = alpha3;
        intPoints[19] = beta3;
        intPoints[20] = alpha3;
        intPoints[21] = alpha3;
        intPoints[22] = beta3;
        intPoints[23] = beta3;
        intPoints[24] = beta3;
        intPoints[25] = alpha3;
        intPoints[26] = alpha3;
        intPoints[27] = beta3;
        intPoints[28] = alpha3;
        intPoints[29] = beta3;
        intPoints[30] = beta3;
        intPoints[31] = beta3;
        intPoints[32] = alpha3;
        intWeights[0] = -0.013133333333336;
        intWeights[1] = 0.007622222222222;
        intWeights[2] = 0.007622222222222;
        intWeights[3] = 0.007622222222222;
        intWeights[4] = 0.007622222222222;
        intWeights[5] = 0.24888888888889;
        intWeights[6] = 0.24888888888889;
        intWeights[7] = 0.24888888888889;
        intWeights[8] = 0.24888888888889;
        intWeights[9] = 0.24888888888889;
        intWeights[10] = 0.24888888888889;
        break;
      default:
        break;
    }

    for (int intPointId = 0; intPointId < numberOfIntegrationPointsTet; intPointId++) {
      IMatrix currentintPointId = new IMatrix(3, 1);
      for (int i = 0; i < 3; i++) {
        currentintPointId.setElement(i, 0, intPoints[intPointId * 3 + i]);
      }
      integrationPoints.add(currentintPointId);
      integrationWeights.add(intWeights[intPointId]);
    }
  }
  
  private int[] getNumberOfEquallyDistributedIntegrationPoints(int numberOfIntegrationPointsWanted, int mNumberOfIntegrationPoints, int mNumberOfSegments) {
    /* since the integration points have a certain distribution over the
     * tetrahedron they can't be chosen arbitrarily; the functions determines
     * the smallest possible number of integration points more than
     * nIntPointsWanted, returns the actual number of integration points
     * nIntPoints and the number of segments in each direction for further
     * information I am refering to my Diploma thesis:
     * "Simulation beliebiger Schnitte in Weichgewebe mit der Extended
     * Finite Element Method" page 68; follows notes on page 102,103,211-215*/

    int numberOfIntegrationPointsTet = 1;

    // initialize the variables
    mNumberOfIntegrationPoints = 0;
    mNumberOfSegments = 0;

    // increase number of cubes until we receive more integration points than needed
    while (numberOfIntegrationPointsWanted >= mNumberOfIntegrationPoints) {
      mNumberOfSegments++;
      mNumberOfIntegrationPoints = ((((mNumberOfSegments - 2) + 3) * (mNumberOfSegments - 2) + 2) * (mNumberOfSegments - 2)
          + mNumberOfSegments * (mNumberOfSegments - 1) * 5 / 2
          + (mNumberOfSegments + 1) * mNumberOfSegments / 2)
          * numberOfIntegrationPointsTet;
    }
    int[] result = new int[2];
    result[0] = mNumberOfIntegrationPoints;
    result[1] = mNumberOfSegments;
    return result;
  }
  
  private void getEquallyDistributedIntegrationPoints(int mNumberOfSegments, Element elm) {
    // get the unit cube - [0,1]^3 - and the separation of the unit cube in tetrahedra
    int[][] tetrahedronConnectOfCube8 = {{0, 1, 3, 4}, {1, 2, 3, 4}, {3, 2, 7, 4}, {1, 4, 5, 2}, {5, 4, 7, 2}, {2, 6, 7, 5}};
    IMatrix coordsReferenceCube = new IMatrix(8, 3);

    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 2; j++) {
        for (int k = 0; k < 2; k++) {
          double value0 = 0;
          double value1 = 0;
          double value2 = 0;
          if (k != j) {
            value0 = 1;
          }
          if (j == 1) {
            value1 = 1;
          }
          if (i == 1) {
            value2 = 1;
          }

          coordsReferenceCube.setElement(i * 4 + j * 2 + k, 0, value0);
          coordsReferenceCube.setElement(i * 4 + j * 2 + k, 1, value1);
          coordsReferenceCube.setElement(i * 4 + j * 2 + k, 2, value2);
        }
      }
    }

    // calculation of the integration points ...
    int numberOfTetrahedra = 0;
    Vector<IMatrix> mLocalIntegrationPoints = new Vector<IMatrix>();
    Vector<IMatrix> mGlobalIntegrationPoints = new Vector<IMatrix>();
    Vector<Double> mIntegrationWeights = new Vector<Double>();

    for (int walkZ = 0; walkZ < mNumberOfSegments; walkZ++) {
      for (int walkY = 0; walkY < mNumberOfSegments - walkZ; walkY++) {
        // ... the points that come from the cubes
        for (int walkX = 0; walkX < mNumberOfSegments - walkY - walkZ; walkX++) {
          if (walkX < mNumberOfSegments - 2 - walkY - walkZ) {
            numberOfTetrahedra = 6;
          } else if (walkX == mNumberOfSegments - 2 - walkY - walkZ) {
            numberOfTetrahedra = 5;
          } else if (walkX == mNumberOfSegments - 1 - walkY - walkZ) {
            numberOfTetrahedra = 1;
          }

          getGlobalIntegrationPointsIn_Cube_CubeWithoutTet_Tet(walkX, walkY, walkZ, coordsReferenceCube, tetrahedronConnectOfCube8, numberOfTetrahedra, elm,
              mLocalIntegrationPoints, mGlobalIntegrationPoints, mIntegrationWeights);
        }
      }
    }
    elm.setElementValues("mLocalIntegrationPoints", mLocalIntegrationPoints);
    elm.setElementValues("mGlobalIntegrationPoints", mGlobalIntegrationPoints);
    elm.setElementValues("mIntegrationWeights", mIntegrationWeights);
  }
  
  @SuppressWarnings("unchecked")
  private void getGlobalIntegrationPointsIn_Cube_CubeWithoutTet_Tet(int walkX, int walkY, int walkZ, 
      IMatrix CoordsReferenceCube, int[][] tetrahedronConnectOfCube8, int numberOfTetrahedra, Element elm,
      Vector<IMatrix> mLocalIntegrationPoints, Vector<IMatrix> mGlobalIntegrationPoints, 
      Vector<Double> mIntegrationWeights) {
    int numberOfElementNodes = 4;
    int numberOfIntegrationPointsTet = 1;
    IMatrix currentCoords = new IMatrix(3, 1);
    IMatrix currentGaussIntegrationPoint = new IMatrix(3, 1);
    IMatrix currentLocalIntegrationPoint = new IMatrix(3, 1);
    IMatrix currentGlobalIntegrationPoint = new IMatrix(3, 1);
    
    currentCoords.setElement(0, 0, (double)walkX / (double)(int)elm.getElementValues("mNumberOfSegments"));
    currentCoords.setElement(1, 0, (double)walkY / (double)(int)elm.getElementValues("mNumberOfSegments"));
    currentCoords.setElement(2, 0, (double)walkZ / (double)(int)elm.getElementValues("mNumberOfSegments"));
    
    for (int tetrahedronNumberInCube = 0; tetrahedronNumberInCube < numberOfTetrahedra; tetrahedronNumberInCube++) {
      Vector<IMatrix> coordsCurrentTetrahedronInCube = new Vector<IMatrix>();
      for (int j = 0; j < numberOfElementNodes; j++) {
        IMatrix currentTetrahedronPoint = new IMatrix(3, 1);
        for (int i = 0; i < 3; i++) {
          currentTetrahedronPoint.setElement(i, 0, currentCoords.getElement(i, 0) 
              + CoordsReferenceCube.getElement(tetrahedronConnectOfCube8[tetrahedronNumberInCube][j], i) / (double)(int)elm.getElementValues("mNumberOfSegments"));
        }
        coordsCurrentTetrahedronInCube.add(currentTetrahedronPoint); 
      }
      for (int integrationPointNumberTet = 0; integrationPointNumberTet < numberOfIntegrationPointsTet; integrationPointNumberTet++) {
        currentGaussIntegrationPoint = ((Vector<IMatrix>)elm.getElementValues("mGaussIntPoints")).get(integrationPointNumberTet);
        transformLocalToGlobalCoordinatesByUsingLinearShapeFunctions(coordsCurrentTetrahedronInCube, currentGaussIntegrationPoint, currentLocalIntegrationPoint);
        mLocalIntegrationPoints.add(currentLocalIntegrationPoint);
        transformLocalToGlobalCoordinatesByUsingLinearShapeFunctions((Vector<IMatrix>)elm.getElementValues("mPoints"), currentLocalIntegrationPoint, currentGlobalIntegrationPoint);
        mGlobalIntegrationPoints.add(currentGlobalIntegrationPoint);
        mIntegrationWeights.add(((Vector<Double>)elm.getElementValues("mGaussIntWeights")).get(integrationPointNumberTet) / (double)(int)elm.getElementValues("mNumberOfIntegrationPoints"));
      }
    }
  }

  private void transformLocalToGlobalCoordinatesByUsingLinearShapeFunctions(Vector<IMatrix> TetCoords, IMatrix xi, IMatrix x) {
    Vector<Double> sF = new Vector<Double>();
    getShapeFunctionDependentOnLocalCoords(xi, sF);

    double[] aux = new double[3];

    int numberOfElementNodes = 4;

    for (int j = 0; j < 3; j++) {
      aux[j] = 0;
      for (int i = 0; i < numberOfElementNodes; i++) {
        aux[j] += sF.get(i) * (TetCoords.get(i)).getElement(j, 0);
      }
    }

    x.set(aux);
  }
  
  /**
   * Sets the shape function in provided vector shapeFunction.
   * @param xi the xi
   * @param shapeFunction the provided vector shapeFunction
   */
  public void getShapeFunctionDependentOnLocalCoords(IMatrix xi, Vector<Double> shapeFunction) {
    shapeFunction.add(xi.getElement(0, 0));
    shapeFunction.add(xi.getElement(1, 0));
    shapeFunction.add(1 - xi.getElement(0, 0) - xi.getElement(1, 0) - xi.getElement(2, 0));
    shapeFunction.add(xi.getElement(2, 0));
    
  }
  
  private void getShapeFunctionPolyEnrichedNode(Element elm, IMatrix point, Vector<Double> ShapeFunctionIn, Vector<Double> ShapeFunctionOut) {
    ListIterator<ElementNode> myNodes = elm.getIncidence().listIterator();
    int currentNodeId = 0;
    while (myNodes.hasNext()) {
      Node myNode = myNodes.next().getNode();
      double hMax;
      /*if (myNode.getNodeValues().containsKey("SCALING_FACTOR")) {
        PointValues scf = myNode.getNodeValues("SCALING_FACTOR");
        hMax = scf.getDoublePointValue(0);
      } else {
        hMax = this.getScalingFactor(myNode);
      } */
      hMax = this.getScalingFactor(myNode);
      double h = hMax;
      double a = point.getElement(0, 0);
      double b = point.getElement(1, 0);
      double c = point.getElement(2, 0);

      ArrayList<Double> multipliers = new ArrayList<Double>();

      double xi = myNode.getX();
      double yi = myNode.getY();
      double zi = myNode.getZ();
      
      int exponent = this.polynomialEnrichmentDegree - 1;
      int counter = this.polynomialEnrichmentDegree - 1;

      for (int contParameter = 0; contParameter < counter; contParameter++) {
        double mult1 = Math.pow(((a - xi) / h), exponent);
        double mult2 = Math.pow(((b - yi) / h), exponent);
        double mult3 = Math.pow(((c - zi) / h), exponent);
        multipliers.add(mult1);
        multipliers.add(mult2);
        multipliers.add(mult3);
        exponent++;
      }
      
      for (int j = 0; j < multipliers.size(); j++) {
        double currentShapeFctValue = multipliers.get(j) * ShapeFunctionIn.get(currentNodeId);
        ShapeFunctionOut.add(currentShapeFctValue);
      }
      currentNodeId++;
    }
  }
  
  
  /**
   * Get the shape functions for m_points.
   */
  private void getShapeFunctionsOf_m_points(Vector<IMatrix> mPoints, IMatrix mGlobalToLocal, Vector<Integer> mSignEnrichedVertexIds, Vector<Integer> mBranchEnrichedVertexIds, 
      Vector<Integer> mBlendBranchEnrichedVertexIds, Vector<Integer> mPointIsAbove, Vector<Double> mPointsR, Vector<Double> mPointsPhi, Vector<Vector<Double>> mShapeFunctions,
      Vector<Vector<Double>> mShapeFunctionsOriginal, Element elm) {
    ListIterator<IMatrix> iter = mPoints.listIterator();
    int currentPointId = 0;
    while (iter.hasNext()) {
      IMatrix currentPoint = iter.next();
      
      Vector<Double> currentShapeFct = new Vector<Double>();
      getShapeFunction(currentPoint, currentShapeFct, mPoints, mGlobalToLocal);
      
      Vector<Double> currentShapeFctOriginal = new Vector<Double>();
      getShapeFunction(currentPoint, currentShapeFctOriginal, mPoints, mGlobalToLocal);
      
      Vector<Double> helper = new Vector<Double>();
      getShapeFunction(currentPoint, helper, mPoints, mGlobalToLocal);
      
      if (this.polynomialEnrichmentDegree >= 2) {
        getShapeFunctionPolyEnrichedNode(elm, currentPoint, helper, currentShapeFct);
      }
      
      if (this.treatBlendingElements) {
        getShapeFunctionSignEnrichedNode2Shifted(mPointIsAbove.get(currentPointId), helper, currentShapeFct, mSignEnrichedVertexIds, mPointIsAbove, currentShapeFctOriginal);
      } else {
        getShapeFunctionSignEnrichedNode2(mPointIsAbove.get(currentPointId), helper, currentShapeFct, mSignEnrichedVertexIds, elm, currentPoint);
      }
      
      Point_3 currentPointCgal = new Point_3(currentPoint.getElement(0, 0), currentPoint.getElement(1, 0), currentPoint.getElement(2, 0));
      if (currentPointId < 4 && mBranchEnrichedVertexIds.size() != 0) {
        HashMap<String, Double> rAndPhi = this.geometryHandler.getRAndPhiOfPointDependentOnCutFront(currentPointCgal, mPointsR.get(currentPointId), mPointsPhi.get(currentPointId));
        mPointsR.set(currentPointId, rAndPhi.get("r"));
        mPointsPhi.set(currentPointId, rAndPhi.get("phi"));
      } else if (mBranchEnrichedVertexIds.size() != 0) {
        mPointsR.set(currentPointId, this.geometryHandler.getROfPoint(currentPointCgal));
        double aux = Math.atan(1.0) * 4 * (mPointIsAbove.get(currentPointId) * 2 - 1); //  atan(1.0)*4 = pi = 3.1415...
        double phi = this.phiCCWAboveFactor * aux;
        mPointsPhi.set(currentPointId, phi); 
      }
      
      if (this.treatBlendingElements) {
        getShapeFunctionBranchEnrichedNodeBlended(mPointsR.get(currentPointId), mPointsPhi.get(currentPointId), helper, currentShapeFct, mBranchEnrichedVertexIds, mBlendBranchEnrichedVertexIds, mPointsR, mPointsPhi);
        //getShapeFunctionBranchEnrichedNodeShifted(mPointsR.get(currentPointId), mPointsPhi.get(currentPointId), helper, currentShapeFct, mBranchEnrichedVertexIds, mBlendBranchEnrichedVertexIds, mPointsR, mPointsPhi);
        //getShapeFunctionBranchEnrichedNodeBlendedShifted(mPointsR.get(currentPointId), mPointsPhi.get(currentPointId), helper, currentShapeFct, mBranchEnrichedVertexIds, mBlendBranchEnrichedVertexIds, mPointsR, mPointsPhi, currentShapeFctOriginal);
      } else {
        getShapeFunctionBranchEnrichedNode(mPointsR.get(currentPointId), mPointsPhi.get(currentPointId), helper, currentShapeFct, mBranchEnrichedVertexIds, mBlendBranchEnrichedVertexIds, mPointsR, mPointsPhi);
      }
        
      mShapeFunctions.set(currentPointId, currentShapeFct);
      mShapeFunctionsOriginal.set(currentPointId, currentShapeFctOriginal);
      currentPointId++;
    }
  }
  
  /**
   * Sets the shape function in the provided shapeFunction parameter.
   * @param x the provided matrix x
   * @param shapeFunction the provided shapeFunction parameter 
   * @param mPoints the provided vector mPoints
   * @param mGlobalToLocal the provided matrix mGlobalToLocal
   */
  public void getShapeFunction(IMatrix x, Vector<Double> shapeFunction, Vector<IMatrix> mPoints, IMatrix mGlobalToLocal) {
    IMatrix xi = new IMatrix(3, 1);
    transformGlobalToLocalCoordinatesByUsingLinearShapeFunctions(x, xi, mPoints, mGlobalToLocal);
    getShapeFunctionDependentOnLocalCoords(xi, shapeFunction);
  }
  
  private void transformGlobalToLocalCoordinatesByUsingLinearShapeFunctions(IMatrix x, IMatrix xi, Vector<IMatrix> mPoints, IMatrix mGlobalToLocal) {
    double[] a = new double[3];
    for (int i = 0; i < 3; i++) {
      a[i] = 0;
      for (int j = 0; j < 3; j++) {
        a[i] += mGlobalToLocal.getElement(i, j) * (x.getElement(j, 0) - (mPoints.get(2)).getElement(j, 0));
      }
    }
    for (int k = 0; k < 3; k++) {
      xi.setElement(k, 0, a[k]);
    }
  }
  
  private void getGlobalToLocal(Vector<IMatrix> mPoints, IMatrix mGlobalToLocal) {
    IMatrix inverseOfGlobalToLocal = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      inverseOfGlobalToLocal.setElement(i, 0, (mPoints.get(0)).getElement(i, 0) - (mPoints.get(2)).getElement(i, 0));
      inverseOfGlobalToLocal.setElement(i, 1, (mPoints.get(1)).getElement(i, 0) - (mPoints.get(2)).getElement(i, 0));
      inverseOfGlobalToLocal.setElement(i, 2, (mPoints.get(3)).getElement(i, 0) - (mPoints.get(2)).getElement(i, 0));
    }
    DenseMatrix dm1 = new DenseMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dm1.set(i, j, inverseOfGlobalToLocal.getElement(i, j));
      }
    }
    DenseMatrix dm2 = eye(3);
    DenseMatrix inverseDenseMatrix = dm1.fullPivHouseholderQRSolve(dm2);
    IMatrix inverse = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        inverse.setElement(i, j, inverseDenseMatrix.get(i, j));
      }
    }
    
    mGlobalToLocal.set(inverse);
  }
  
  private void getShapeFunctionSignEnrichedNode2(int pointIsAbove, Vector<Double> ShapeFunctionIn, 
      Vector<Double> ShapeFunctionOut, Vector<Integer> mSignEnrichedVertexIds, Element elm, IMatrix point) {
    ListIterator<Integer> iter = mSignEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      double currentFctValue = (double) (pointIsAbove);
      double currentShapeFctValue = currentFctValue * ShapeFunctionIn.get(currentNodeId);
      ShapeFunctionOut.add(currentShapeFctValue);
      
      if (this.polynomialEnrichmentDegree >= 2) {
        Node myNode = ((ArrayList<ElementNode>) elm.getIncidence()).get(currentNodeId).getNode();
        double hMax;
        /*if (myNode.getNodeValues().containsKey("SCALING_FACTOR")) {
          PointValues scf = myNode.getNodeValues("SCALING_FACTOR");
          hMax = scf.getDoublePointValue(0);
        } else {
          hMax = this.getScalingFactor(myNode);
        } */
        hMax = this.getScalingFactor(myNode);
        double h = hMax;
        double a = point.getElement(0, 0);
        double b = point.getElement(1, 0);
        double c = point.getElement(2, 0);

        ArrayList<Double> multipliers = new ArrayList<Double>();

        double xi = myNode.getX();
        double yi = myNode.getY();
        double zi = myNode.getZ();
        
        int exponent = this.polynomialEnrichmentDegree - 1;
        int counter = this.polynomialEnrichmentDegree - 1;

        for (int contParameter = 0; contParameter < counter; contParameter++) {
          double mult1 = Math.pow(((a - xi) / h), exponent);
          double mult2 = Math.pow(((b - yi) / h), exponent);
          double mult3 = Math.pow(((c - zi) / h), exponent);
          multipliers.add(mult1);
          multipliers.add(mult2);
          multipliers.add(mult3);
          exponent++;
        }
        
        for (int j = 0; j < multipliers.size(); j++) {
          currentShapeFctValue = currentFctValue * multipliers.get(j) * ShapeFunctionIn.get(currentNodeId);
          ShapeFunctionOut.add(currentShapeFctValue);
        }    
      }
    }
  }
  
  private void getShapeFunctionSignEnrichedNode2Shifted(int pointIsAbove, Vector<Double> ShapeFunctionIn, 
      Vector<Double> ShapeFunctionOut, Vector<Integer> mSignEnrichedVertexIds, Vector<Integer> mPointIsAbove, Vector<Double> currentShapeFctOriginal) {
    ListIterator<Integer> iter = mSignEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      double currentShapeFctValue = (double) (pointIsAbove - mPointIsAbove.get(currentNodeId)) * ShapeFunctionIn.get(currentNodeId);
      ShapeFunctionOut.add(currentShapeFctValue);
      currentShapeFctOriginal.add(ShapeFunctionIn.get(currentNodeId));
    }
  }

  private void getShapeFunctionBranchEnrichedNode(double r, double phi, Vector<Double> ShapeFunctionIn, 
      Vector<Double> ShapeFunctionOut, Vector<Integer> mBranchEnrichedVertexIds, Vector<Integer> mBlendBranchEnrichedVertexIds, 
      Vector<Double> mPointsR, Vector<Double> mPointsPhi) {
    Vector<Double> currentActfs = new Vector<Double>();
    currentActfs.setSize(this.numberOfBranchFunctions);
    getAsymptoticCrackTipFunctions(r, phi, currentActfs);
    
    List<Integer> allEnrichedVertexIds = new ArrayList<Integer>();
    allEnrichedVertexIds.addAll(mBranchEnrichedVertexIds);

    for (int i = 0; i < 4; i++) {
      int currentNodeId = i;
      if (allEnrichedVertexIds.contains(currentNodeId)) {
        for (int actfNumber = 0; actfNumber < this.numberOfBranchFunctions; actfNumber++) {
          double currentShapeFctValue = currentActfs.get(actfNumber) * ShapeFunctionIn.get(currentNodeId);
          ShapeFunctionOut.add(currentShapeFctValue);
        }
      }
    }
  }
  
  private void getShapeFunctionBranchEnrichedNodeBlended(double r, double phi, Vector<Double> ShapeFunctionIn, 
      Vector<Double> ShapeFunctionOut, Vector<Integer> mBranchEnrichedVertexIds, Vector<Integer> mBlendBranchEnrichedVertexIds, 
      Vector<Double> mPointsR, Vector<Double> mPointsPhi) {
    Vector<Double> currentActfs = new Vector<Double>();
    currentActfs.setSize(this.numberOfBranchFunctions);
    getAsymptoticCrackTipFunctions(r, phi, currentActfs);
    
    double rampFct = getRampFunctionForBranchBlending(ShapeFunctionIn, mBranchEnrichedVertexIds);
    
    List<Integer> allEnrichedVertexIds = new ArrayList<Integer>();
    allEnrichedVertexIds.addAll(mBranchEnrichedVertexIds);
    allEnrichedVertexIds.addAll(mBlendBranchEnrichedVertexIds);
    
    for (int i = 0; i < 4; i++) {
      int currentNodeId = i;
      if (allEnrichedVertexIds.contains(currentNodeId)) {
        for (int actfNumber = 0; actfNumber < this.numberOfBranchFunctions; actfNumber++) {
          double currentShapeFctValue = currentActfs.get(actfNumber) * ShapeFunctionIn.get(currentNodeId) * rampFct;
          ShapeFunctionOut.add(currentShapeFctValue);
        }
      }
    }
  }
  
  private void getShapeFunctionBranchEnrichedNodeShifted(double r, double phi, Vector<Double> ShapeFunctionIn, 
      Vector<Double> ShapeFunctionOut, Vector<Integer> mBranchEnrichedVertexIds, Vector<Integer> mBlendBranchEnrichedVertexIds, 
      Vector<Double> mPointsR, Vector<Double> mPointsPhi) {
    Vector<Double> currentActfs = new Vector<Double>();
    currentActfs.setSize(this.numberOfBranchFunctions);
    getAsymptoticCrackTipFunctions(r, phi, currentActfs);

    ListIterator<Integer> iter = mBranchEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      Vector<Double> nodeActfs = new Vector<Double>();
      nodeActfs.setSize(4);
      getAsymptoticCrackTipFunctions(mPointsR.get(currentNodeId), mPointsPhi.get(currentNodeId), nodeActfs);
      for (int actfNumber = 0; actfNumber < this.numberOfBranchFunctions; actfNumber++) {
        double currentShapeFctValue = (currentActfs.get(actfNumber) - nodeActfs.get(actfNumber)) * ShapeFunctionIn.get(currentNodeId); // 04/03/2018
        ShapeFunctionOut.add(currentShapeFctValue);
      }
    }
    
    iter = mBlendBranchEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      Vector<Double> nodeActfs = new Vector<Double>();
      nodeActfs.setSize(this.numberOfBranchFunctions);
      getAsymptoticCrackTipFunctions(mPointsR.get(currentNodeId), mPointsPhi.get(currentNodeId), nodeActfs);
      for (int actfNumber = 0; actfNumber < this.numberOfBranchFunctions; actfNumber++) {
        double currentShapeFctValue = (currentActfs.get(actfNumber) - nodeActfs.get(actfNumber)) * ShapeFunctionIn.get(currentNodeId); // 04/03/2018
        ShapeFunctionOut.add(currentShapeFctValue);
      }
    }
  }
  
  private void getShapeFunctionBranchEnrichedNodeBlendedShifted(double r, double phi, Vector<Double> ShapeFunctionIn, 
      Vector<Double> ShapeFunctionOut, Vector<Integer> mBranchEnrichedVertexIds, Vector<Integer> mBlendBranchEnrichedVertexIds, 
      Vector<Double> mPointsR, Vector<Double> mPointsPhi, Vector<Double> currentShapeFctOriginal) {
    Vector<Double> currentActfs = new Vector<Double>();
    currentActfs.setSize(this.numberOfBranchFunctions);
    getAsymptoticCrackTipFunctions(r, phi, currentActfs);
    
    double rampFct = getRampFunctionForBranchBlending(ShapeFunctionIn, mBranchEnrichedVertexIds);

    ListIterator<Integer> iter = mBranchEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      Vector<Double> nodeActfs = new Vector<Double>();
      nodeActfs.setSize(this.numberOfBranchFunctions);
      getAsymptoticCrackTipFunctions(mPointsR.get(currentNodeId), mPointsPhi.get(currentNodeId), nodeActfs);
      for (int actfNumber = 0; actfNumber < this.numberOfBranchFunctions; actfNumber++) {
        double currentShapeFctValue = (currentActfs.get(actfNumber) - nodeActfs.get(actfNumber)) * rampFct * ShapeFunctionIn.get(currentNodeId);
        ShapeFunctionOut.add(currentShapeFctValue);
        currentShapeFctOriginal.add(currentShapeFctValue);
      }
    }
    
    iter = mBlendBranchEnrichedVertexIds.listIterator();
    while (iter.hasNext()) {
      int currentNodeId = iter.next();
      Vector<Double> nodeActfs = new Vector<Double>();
      nodeActfs.setSize(this.numberOfBranchFunctions);
      getAsymptoticCrackTipFunctions(mPointsR.get(currentNodeId), mPointsPhi.get(currentNodeId), nodeActfs);
      for (int actfNumber = 0; actfNumber < this.numberOfBranchFunctions; actfNumber++) {
        double currentShapeFctValue = (currentActfs.get(actfNumber) - nodeActfs.get(actfNumber)) * rampFct * ShapeFunctionIn.get(currentNodeId);
        ShapeFunctionOut.add(currentShapeFctValue);
        currentShapeFctOriginal.add(currentShapeFctValue);
      }
    }
  }

  private void getAsymptoticCrackTipFunctions(double r, double phi, Vector<Double> actfs) {
    if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
      actfs.setSize(1);
      actfs.set(0, r * Math.sin(phi / 2.0));
    } else if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks4) {
      actfs.setSize(4);
      actfs.set(0, r * Math.sin(phi / 2.0));
      actfs.set(1, r * Math.cos(phi / 2.0));
      actfs.set(2, r * Math.sin(phi) * Math.sin(phi / 2.0));
      actfs.set(3, r * Math.sin(phi) * Math.cos(phi / 2.0));
    } else {
      actfs.setSize(4);
      actfs.set(0, Math.sqrt(r) * Math.sin(phi / 2.0));
      actfs.set(1, Math.sqrt(r) * Math.cos(phi / 2.0));
      actfs.set(2, Math.sqrt(r) * Math.sin(phi) * Math.sin(phi / 2.0));
      actfs.set(3, Math.sqrt(r) * Math.sin(phi) * Math.cos(phi / 2.0));
    }
  }
  
  /**
   * Enriching the nodes to represent this surface discontinuity through GFEM.
   */
  @SuppressWarnings("unchecked")
  private void enrichingNodesOld() {
    ArrayList<Node> nodesToBeEnrichedWithPolynomialFunction = new ArrayList<Node>();
    if (this.polynomialEnrichmentDegree > 1) {
      nodesToBeEnrichedWithPolynomialFunction.addAll(model.getNodesList());
    }
    if (this.polyEnrichment instanceof PolynomialEnrichmentForTetrahedron3D) {
      ((PolynomialEnrichmentForTetrahedron3D) polyEnrichment).setPolynomialEnrichmentDegree(polynomialEnrichmentDegree);
    }
    ((SignEnrichment3D) signEnrichment).setPolynomialEnrichmentDegree(polynomialEnrichmentDegree);
    
    ArrayList<Node> nodesToBeEnrichedWithSignFunction = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedWithBranchFunction = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedWithBlendBranchFunction = new ArrayList<Node>();
    
    Vector<Integer> signEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_signEnrichedObjectPoints();
    Vector<Integer> branchEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_branchEnrichedObjectPoints();
    Vector<Integer> blendBranchEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_blendBranchEnrichedObjectPoints();
    
    ListIterator<Node> nodesFromGfemModel = model.getNodesList().listIterator();
    while (nodesFromGfemModel.hasNext()) {
      Node nodeFromGfemModel = nodesFromGfemModel.next();
      ListIterator<Integer> signIterator = signEnrichedNodesIdsFromGeometry.listIterator();
      while (signIterator.hasNext()) {
        int signEnrichedNodeId = signIterator.next() + 1; 
        if (nodeFromGfemModel.getLabel().equals(Integer.toString(signEnrichedNodeId))) {
          nodesToBeEnrichedWithSignFunction.add(nodeFromGfemModel);
        }
      }
      ListIterator<Integer> branchIterator = branchEnrichedNodesIdsFromGeometry.listIterator();
      while (branchIterator.hasNext()) {
        int branchEnrichedNodeId = branchIterator.next() + 1;
        if (nodeFromGfemModel.getLabel().equals(Integer.toString(branchEnrichedNodeId))) {
          nodesToBeEnrichedWithBranchFunction.add(nodeFromGfemModel);
        }
      }
      if (this.treatBlendingElements) {
        ListIterator<Integer> blendBranchIterator = blendBranchEnrichedNodesIdsFromGeometry.listIterator();
        while (blendBranchIterator.hasNext()) {
          int blendBranchEnrichedNodeId = blendBranchIterator.next() + 1;
          if (nodeFromGfemModel.getLabel().equals(Integer.toString(blendBranchEnrichedNodeId))) {
            nodesToBeEnrichedWithBlendBranchFunction.add(nodeFromGfemModel);
          }
        }
      }
    }
    
    ArrayList<String> dofLabels = elements.get(0).getAnalysisModel().getDofLabels().getPointValue();
    ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
    int nAdditionalPolyDofs = 0;
    int nAdditionalSignDofs = 0;
    if (this.polynomialEnrichmentDegree > 1) {
      // Quadratic enrichment
      if (this.polynomialEnrichmentDegree == 2) {
        nAdditionalPolyDofs = 3;
        nAdditionalSignDofs = 3;
      }
    }
    
    for (int i = 0; i < nodesToBeEnrichedWithPolynomialFunction.size(); i++) {
      // Assigns polynomial enrichment.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
        .add(polyEnrichment);
      } else {
        enrich.add(polyEnrichment);
        nodesToBeEnrichedWithPolynomialFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to polynomial enrichment.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((StringPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("PolynomialFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            spvDofLabels.addPointValue("PolynomialFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }
        nodesToBeEnrichedWithPolynomialFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to polynomial enrichment.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((BooleanPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }
      }

      // Includes mass relating to polynomial enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }

      // Includes damping relating to polynomial enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }

      // Includes spring relating to polynomial enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }

      // Includes pre state variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes element pre state variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes pre derivede state variable relating to polynomial enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes state variable relating to polynomial enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }

      // Includes derived state variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes second derived state variable relating to polynomial enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes unknown dual variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }
      
      // Includes EQUATIONS relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((IntPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0.0);
          }
        }
      }

      // Includes nodal loads relating to polynomial enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithPolynomialFunction.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithPolynomialFunction.get(i)).addPointValue(0.0);
            for (int l = 0; l < nAdditionalPolyDofs; l++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithPolynomialFunction.get(i)).addPointValue(0.0);
            }
          }
        }
      }
      
      // Includes SCALING_FACTOR relating to polynomial enrichment, if the node
      // requires this information.

      List<Element> elmsList = ((List<Element>) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get("ELEMENTS_I_BELONG_TO"));
      ListIterator<Element> elms = elmsList.listIterator();
      double hMax = -1.0;
      while (elms.hasNext()) {
        Element elmNeighbor = elms.next();
        double hCurrent = Math.sqrt(this.getVolumeOfTetra4(elmNeighbor));
        if (hCurrent > hMax) {
          hMax = hCurrent;
        }
      }
      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(hMax);
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey("SCALING_FACTOR")) {
        nodesToBeEnrichedWithPolynomialFunction.get(i).setNodeValues("SCALING_FACTOR", dpv);
      } else {
        nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().put("SCALING_FACTOR", dpv);
      }
    }
    
    for (int i = 0; i < nodesToBeEnrichedWithSignFunction.size(); i++) {
      // Assigns linear sign enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
        .add(signEnrichment);
      } else {
        enrich.add(signEnrichment);
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to sign function enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j));
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((StringPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }
        
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j));
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            spvDofLabels.addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to sign enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }
      }

      // Includes mass relating to sign enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }

      // Includes damping relating to sign enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }

      // Includes spring relating to sign enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }

      // Includes pre state variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes element pre state variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes pre derivede state variable relating to sign enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes state variable relating to sign enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }

      // Includes derived state variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes second derived state variable relating to sign enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes unknown dual variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }
      
      // Includes EQUATIONS relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((IntPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.EQUATIONS))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((IntPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0.0);
          }
        }
      }

      // Includes nodal loads relating to sign enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithSignFunction.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithSignFunction.get(i)).addPointValue(0.0);
            for (int l = 0; l < nAdditionalSignDofs; l++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithSignFunction.get(i)).addPointValue(0.0);
            }
          }
        }
      }
    }
    
    for (int i = 0; i < nodesToBeEnrichedWithBranchFunction.size(); i++) {
      // Assigns enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
            .add(branchEnrichment);
      } else {
        enrich.add(branchEnrichment);
        nodesToBeEnrichedWithBranchFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to branch function enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
                .addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
                .addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("BranchFunction2" + "-" + label + "-" + dofLabels.get(j));
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("BranchFunction3" + "-" + label + "-" + dofLabels.get(j));
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("BranchFunction4" + "-" + label + "-" + dofLabels.get(j));
          }
        }
        
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            spvDofLabels.addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            spvDofLabels.addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
            spvDofLabels.addPointValue("BranchFunction2" + "-" + label + "-" + dofLabels.get(j));
            spvDofLabels.addPointValue("BranchFunction3" + "-" + label + "-" + dofLabels.get(j));
            spvDofLabels.addPointValue("BranchFunction4" + "-" + label + "-" + dofLabels.get(j));
          }
        }
        nodesToBeEnrichedWithBranchFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        } 
      }

      // Includes mass relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }

      // Includes damping relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }

      // Includes spring relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }

      // Includes pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes element pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes pre derivede state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }

      // Includes derived state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        } 
      }

      // Includes second derived state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        } 
      }

      // Includes unknown dual variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }
      
      // Includes EQUATIONS relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0.0);
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0.0);
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0.0);
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0.0);
          }
        }
      }

      // Includes nodal loads relating to enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBranchFunction.get(i))) {
            for (int k = 0; k < dofLabels.size(); k++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            }
          }
        } else {
          if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBranchFunction.get(i))) {
            for (int k = 0; k < dofLabels.size(); k++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            }
          }
        }
      }
    }
    
    if (this.treatBlendingElements) {
      for (int i = 0; i < nodesToBeEnrichedWithBlendBranchFunction.size(); i++) {
        // Assigns enrichment.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
              .add(branchEnrichment);
        } else {
          enrich.add(branchEnrichment);
          nodesToBeEnrichedWithBlendBranchFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
        }

        // Includes DOFLabels relating to branch function enrichment.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((StringPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("BlendBranchFunction1" + "-" + label + "-" + dofLabels.get(j));
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((StringPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("BlendBranchFunction1" + "-" + label + "-" + dofLabels.get(j));
              ((StringPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("BlendBranchFunction2" + "-" + label + "-" + dofLabels.get(j));
              ((StringPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("BlendBranchFunction3" + "-" + label + "-" + dofLabels.get(j));
              ((StringPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue("BlendBranchFunction4" + "-" + label + "-" + dofLabels.get(j));
            }
          }
        } else {
          StringPointValues spvDofLabels = new StringPointValues();
          for (int j = 0; j < dofLabels.size(); j++) {
            spvDofLabels.addPointValue(dofLabels.get(j));
          }
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              spvDofLabels.addPointValue("BlendBranchFunction1" + "-" + label + "-" + dofLabels.get(j));
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              spvDofLabels.addPointValue("BlendBranchFunction1" + "-" + label + "-" + dofLabels.get(j));
              spvDofLabels.addPointValue("BlendBranchFunction2" + "-" + label + "-" + dofLabels.get(j));
              spvDofLabels.addPointValue("BlendBranchFunction3" + "-" + label + "-" + dofLabels.get(j));
              spvDofLabels.addPointValue("BlendBranchFunction4" + "-" + label + "-" + dofLabels.get(j));
            }
          }
          nodesToBeEnrichedWithBlendBranchFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
        }

        // Includes restraint relating to enrichment.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((BooleanPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((BooleanPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
              ((BooleanPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
              ((BooleanPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
              ((BooleanPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            }
          }
        }

        // Includes mass relating to enrichment, if the node requires this
        // information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            }
          }
        }

        // Includes damping relating to enrichment, if the node requires this
        // information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            }
          }
        }

        // Includes spring relating to enrichment, if the node requires this
        // information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            }
          }
        }

        // Includes pre state variable relating to enrichment, if the node
        // requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          }
        }

        // Includes element pre state variable relating to enrichment, if the node
        // requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          }
        }

        // Includes pre derivede state variable relating to enrichment, if the
        // node requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          }
        }

        // Includes state variable relating to enrichment, if the node requires
        // this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            }
          }
        }

        // Includes derived state variable relating to enrichment, if the node
        // requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          }
        }

        // Includes second derived state variable relating to enrichment, if the
        // node requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
            }
          }
        }

        // Includes unknown dual variable relating to enrichment, if the node
        // requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
              ((DoublePointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
            }
          }
        }
        
        // Includes EQUATIONS relating to enrichment, if the node
        // requires this information.
        if (nodesToBeEnrichedWithBlendBranchFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((IntPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
              .addPointValue(0.0);
            }
          } else {
            for (int j = 0; j < dofLabels.size(); j++) {
              ((IntPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
              .addPointValue(0.0);
              ((IntPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
              .addPointValue(0.0);
              ((IntPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
              .addPointValue(0.0);
              ((IntPointValues) nodesToBeEnrichedWithBlendBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
              .addPointValue(0.0);
            }
          }
        }

        // Includes nodal loads relating to enrichment, if the node requires this
        // information.
        for (int j = 0; j < model.getLoadingList().size(); j++) {
          if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
            if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBlendBranchFunction.get(i))) {
              for (int k = 0; k < dofLabels.size(); k++) {
                model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBlendBranchFunction.get(i)).addPointValue(0.0);
              }
            }
          } else {
            if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBlendBranchFunction.get(i))) {
              for (int k = 0; k < dofLabels.size(); k++) {
                model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBlendBranchFunction.get(i)).addPointValue(0.0);
                model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBlendBranchFunction.get(i)).addPointValue(0.0);
                model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBlendBranchFunction.get(i)).addPointValue(0.0);
                model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBlendBranchFunction.get(i)).addPointValue(0.0);
              }
            }
          }
        }
      }
    }
    
    // Stores the nodes that were enriched with sign function.
    signFunctionEnrichedNodes.addAll(nodesToBeEnrichedWithSignFunction);

    /*if (!signFunctionEnrichedNodes.isEmpty()) {
      // Print the enriched nodes due to this discontinuity.
      System.out.println("\nSign Function Enriched nodes due to the surface discontinuity: " + label + ": \n");
      for (int i = 0; i < signFunctionEnrichedNodes.size(); i++) {
        System.out.println(signFunctionEnrichedNodes.get(i).getLabel());
      }
    }*/
    
    
    // Stores the nodes that were enriched with branch function.
    branchFunctionEnrichedNodes.addAll(nodesToBeEnrichedWithBranchFunction);
    
    /*if (!branchFunctionEnrichedNodes.isEmpty()) {
      // Print the enriched nodes due to this discontinuity.
      System.out.println("\nBranch Function Enriched nodes due to the surface discontinuity: " + label + ": \n");
      for (int i = 0; i < branchFunctionEnrichedNodes.size(); i++) {
        System.out.println(branchFunctionEnrichedNodes.get(i).getLabel());
      }
    }*/
    
    if (this.treatBlendingElements) {
      // Stores the nodes that were enriched with blend branch function.
      blendBranchFunctionEnrichedNodes.addAll(nodesToBeEnrichedWithBlendBranchFunction);
    }
    
    
    /*if (!blendBranchFunctionEnrichedNodes.isEmpty()) {
      // Print the enriched nodes due to this discontinuity.
      System.out.println("\nBlend Branch Function Enriched nodes due to the surface discontinuity: " + label + ": \n");
      for (int i = 0; i < blendBranchFunctionEnrichedNodes.size(); i++) {
        System.out.println(blendBranchFunctionEnrichedNodes.get(i).getLabel());
      }
    }*/
  }
  
  /**
   * Enriching the nodes to represent this surface discontinuity through GFEM.
   */
  @SuppressWarnings("unchecked")
  private void enrichingNodes() {
    ArrayList<String> dofLabels = elements.get(0).getAnalysisModel().getDofLabels().getPointValue();
    List<Node> nodesToBeEnrichedWithPolynomialFunction = new ArrayList<Node>();
    ListIterator<Node> nodesFromGfemModel = model.getNodesList().listIterator();
    
    // Add ADDITIONAL_STATE_VARIABLE to each node pertaining to the GFemModel - The additional state variables are used only for SIF computation
    nodesFromGfemModel = model.getNodesList().listIterator();
    while (nodesFromGfemModel.hasNext()) {
      Node node = nodesFromGfemModel.next();
      if (!node.nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        int dofs = node.getNumberOfDegreesOfFreedom();
        DoublePointValues additionalStateVariables = new DoublePointValues();
        for (int i = 0; i < dofs; i++) {
          additionalStateVariables.addPointValue(0.0);
        }
        node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, additionalStateVariables);
      }
    }
    
    if (this.polynomialEnrichmentDegree > 1 && this.polyEnrichedNodes.isEmpty()) {
      ///////////////////////
      //CUBOID REGION FOR POLYNOMIAL ENRICHMENT
      // vertices defining a cuboid region
      IPoint3d vtx1 = this.polyEnrichRegionVertex1;
      IPoint3d vtx2 = this.polyEnrichRegionVertex2;
      ///////////////////////
      while (nodesFromGfemModel.hasNext()) {
        Node nodeFromGfemModel = nodesFromGfemModel.next();
        /*boolean nodeIsRestrained = false;
        boolean restraintWasFound = false;
        if (nodeFromGfemModel.nodeValuesContainsKey(Node.RESTRAINTS)) {
          BooleanPointValues originalRestraints = new BooleanPointValues((BooleanPointValues) nodeFromGfemModel.getNodeValues().get(Node.RESTRAINTS));
          for (int j = 0; j < dofLabels.size(); j++) {
            boolean originalRestraint = originalRestraints.getBooleanPointValue(j);
            if (originalRestraint == true && restraintWasFound == false) {
              nodeIsRestrained = true;
              restraintWasFound = true;
            }
          }
        } */
        ////////////////////
        // Point to be tested if it is inside cuboid region
        IPoint3d point = nodeFromGfemModel.getPoint();
        boolean pointIsInsideCuboid = this.getGeometryHandler().pointIsInsideCuboid(vtx1, vtx2, point);
        ////////////////////
        if (/*!nodeIsRestrained && */ pointIsInsideCuboid) {
          this.polyEnrichedNodes.add(nodeFromGfemModel);
          nodesToBeEnrichedWithPolynomialFunction.add(nodeFromGfemModel);
        }
      }
      //this.polyEnrichedNodes.addAll(model.getNodesList());
      //nodesToBeEnrichedWithPolynomialFunction.addAll(model.getNodesList());
    }
    if (this.polyEnrichment instanceof PolynomialEnrichmentForTetrahedron3D) {
      ((PolynomialEnrichmentForTetrahedron3D) polyEnrichment).setPolynomialEnrichmentDegree(polynomialEnrichmentDegree);
    }
    
    if (signEnrichment instanceof StableEnrichmentType) {
      EnrichmentType enrichType = ((StableEnrichmentType) signEnrichment).getEnrich();
      if (enrichType instanceof SignEnrichment3D) {
        ((SignEnrichment3D) enrichType).setPolynomialEnrichmentDegree(polynomialEnrichmentDegree);
      }
    } else {
      ((SignEnrichment3D) signEnrichment).setPolynomialEnrichmentDegree(polynomialEnrichmentDegree);
    }
    
    List<Node> nodesToBeEnrichedWithSignFunction = new ArrayList<Node>();
    List<Node> nodesToBeEnrichedWithBranchFunction = new ArrayList<Node>();
    
    Vector<Integer> signEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_signEnrichedObjectPoints();
    Vector<Integer> branchEnrichedNodesIdsFromGeometry = this.geometryHandler.getM_branchEnrichedObjectPoints();
    
    nodesFromGfemModel = model.getNodesList().listIterator();
    while (nodesFromGfemModel.hasNext()) {
      Node nodeFromGfemModel = nodesFromGfemModel.next();
      ListIterator<Integer> signIterator = signEnrichedNodesIdsFromGeometry.listIterator();
      while (signIterator.hasNext()) {
        int signEnrichedNodeId = signIterator.next() + 1; 
        if (nodeFromGfemModel.getLabel().equals(Integer.toString(signEnrichedNodeId)) && !this.signEnrichedNodes.contains(nodeFromGfemModel)) {
          this.signEnrichedNodes.add(nodeFromGfemModel);
          nodesToBeEnrichedWithSignFunction.add(nodeFromGfemModel);
        }
      }
      ListIterator<Integer> branchIterator = branchEnrichedNodesIdsFromGeometry.listIterator();
      while (branchIterator.hasNext()) {
        int branchEnrichedNodeId = branchIterator.next() + 1;
        if (nodeFromGfemModel.getLabel().equals(Integer.toString(branchEnrichedNodeId)) && !this.branchEnrichedNodes.contains(nodeFromGfemModel)) {
          this.branchEnrichedNodes.add(nodeFromGfemModel);
          nodesToBeEnrichedWithBranchFunction.add(nodeFromGfemModel);
        }
      }
    }
    
      
    ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
    int nAdditionalPolyDofs = 0;
    int nAdditionalSignDofs = 0;
    if (this.polynomialEnrichmentDegree > 1) {
      // Quadratic enrichment
      if (this.polynomialEnrichmentDegree == 2) {
        //nAdditionalPolyDofs = 3; //this.polyEnrichment.getNumberOfParameters();
        //nAdditionalSignDofs = 3; //this.signEnrichment.getNumberOfParameters();
        nAdditionalPolyDofs = this.polyEnrichment.getNumberOfParameters();
        nAdditionalSignDofs = this.signEnrichment.getNumberOfParameters();
      }
    }
    
    // find the nodes enriched by both branch and sign enrichment functions, then, remove branch enrichment and keep only the poly and sign enrichment
    List<Node> twiceEnrichedNodes = new ArrayList<Node>();
    ListIterator<Node> branchFunctionNodesIterator = this.branchEnrichedNodes.listIterator();
    while (branchFunctionNodesIterator.hasNext()) {
      Node branchFunctionNode = branchFunctionNodesIterator.next();
      if (nodesToBeEnrichedWithSignFunction.contains(branchFunctionNode)) {
        twiceEnrichedNodes.add(branchFunctionNode);
      }
    }
    
    ListIterator<Node> twiceEnrichedNodesIterator = twiceEnrichedNodes.listIterator();
    while (twiceEnrichedNodesIterator.hasNext()) {
      Node twiceFunctionNode = twiceEnrichedNodesIterator.next();
      if (this.branchEnrichedNodes.contains(twiceFunctionNode)) {
        this.branchEnrichedNodes.remove(twiceFunctionNode);
      }
    }
    
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // applies the information from the branch enriched nodes to that ones that will be enriched with sign function
    /*List<Node> twiceEnrichedNodesToBeTreated = new ArrayList<Node>();
    ListIterator<Element> splittedElms = this.elemDiscontinuity.listIterator();
    while (splittedElms.hasNext()) {
      Element splittedElm = splittedElms.next();
      ListIterator<ElementNode> nodesFromSplittedElm = splittedElm.getIncidence().listIterator();
      while (nodesFromSplittedElm.hasNext()) {
        Node nodeFromSplittedElm = nodesFromSplittedElm.next().getNode();
        if (twiceEnrichedNodes.contains(nodeFromSplittedElm) && !twiceEnrichedNodesToBeTreated.contains(nodeFromSplittedElm)) {
          twiceEnrichedNodesToBeTreated.add(nodeFromSplittedElm);
        }
      }
    }
    List<Node> twiceEnrichedNodesAlreadyTreated = new ArrayList<Node>();
    splittedElms = this.elemDiscontinuity.listIterator();
    while (splittedElms.hasNext()) {
      Element splittedElm = splittedElms.next();
      ListIterator<ElementNode> nodesFromSplittedElm = splittedElm.getIncidence().listIterator();
      while (nodesFromSplittedElm.hasNext()) {
        Node nodeFromSplittedElm = nodesFromSplittedElm.next().getNode();
        if (twiceEnrichedNodesToBeTreated.contains(nodeFromSplittedElm) && !twiceEnrichedNodesAlreadyTreated.contains(nodeFromSplittedElm)) {
          Point_3 point = new Point_3(nodeFromSplittedElm.getPoint().getX(), nodeFromSplittedElm.getPoint().getY(), nodeFromSplittedElm.getPoint().getZ());
          int pointIsAbove = this.getGeometryHandler().pointAbove(point);
          IVector branchDisplacement = ((GFemElement) splittedElm).getBranchEnrichmentDisplacementJumpOnNode(nodeFromSplittedElm, pointIsAbove);
          nodeFromSplittedElm.setNodeValues("BRANCH_DISPLACEMENT_IVECTOR", branchDisplacement);
          twiceEnrichedNodesAlreadyTreated.add(nodeFromSplittedElm);
        }
      }
    } */
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    
    twiceEnrichedNodesIterator = twiceEnrichedNodes.listIterator();
    while (twiceEnrichedNodesIterator.hasNext()) {
      Node twiceEnrichedNode = twiceEnrichedNodesIterator.next();
      int numberOfPositionsToBeRemoved = 0;
      
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ArrayList<EnrichmentType> enrichmentTypeList = (ArrayList<EnrichmentType>) twiceEnrichedNode.getNodeValues().get(Node.ENRICHMENT_TYPE);
        ArrayList<EnrichmentType> enrichmentTypeListAux = new ArrayList<EnrichmentType>();
        enrichmentTypeListAux.addAll(enrichmentTypeList);
        ListIterator<EnrichmentType> iterator = enrichmentTypeListAux.listIterator();
        while (iterator.hasNext()) {
          EnrichmentType enrichmentType = iterator.next();
          if (enrichmentType instanceof BranchEnrichment3D || enrichmentType instanceof BranchEnrichment3DforCohesiveCracks || enrichmentType instanceof BranchEnrichment3DforCohesiveCracks4
              || enrichmentType instanceof StableEnrichmentType) {
            EnrichmentType enrichmentType2 = enrichmentType;
            if (enrichmentType2 instanceof StableEnrichmentType) {
              enrichmentType2 = ((StableEnrichmentType) enrichmentType2).getEnrich();
            }
            enrichmentTypeList.remove(enrichmentType);
            if (enrichmentType2 instanceof BranchEnrichment3D || enrichmentType2 instanceof BranchEnrichment3DforCohesiveCracks4) {
              numberOfPositionsToBeRemoved = 12;
            } else {
              numberOfPositionsToBeRemoved = 3;
            }
          }
        }
        twiceEnrichedNode.getNodeValues().put(Node.ENRICHMENT_TYPE, enrichmentTypeList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.DOF_LABELS)) {
        StringPointValues list = ((StringPointValues) twiceEnrichedNode.getNodeValues().get(Node.DOF_LABELS));
        ArrayList<String> listAux = new ArrayList<String>();
        listAux.addAll(list.getStringPointValue());
        ListIterator<String> listIterator = listAux.listIterator();
        while (listIterator.hasNext()) {
          String o = listIterator.next();
          if (o.startsWith("BranchFunction")) {
            list.getStringPointValue().remove(o);
          }
        }
        twiceEnrichedNode.getNodeValues().put(Node.DOF_LABELS, list);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.RESTRAINTS)) {
        BooleanPointValues list = ((BooleanPointValues) twiceEnrichedNode.getNodeValues().get(Node.RESTRAINTS));
        BooleanPointValues trimList = new BooleanPointValues();
        int finalPosition = list.getBooleanPointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getBooleanPointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.RESTRAINTS, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.COEFFICIENTS_A));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.COEFFICIENTS_A, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.COEFFICIENTS_B));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.COEFFICIENTS_B, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.COEFFICIENTS_C));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.COEFFICIENTS_C, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.PRE_STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.PRE_STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(ElementNode.ELEMENT_PRE_STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.PRE_DERIVED_STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.ADDITIONAL_STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.DERIVED_STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.DERIVED_STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.SECOND_DERIVED_STATE_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.UNKNOWN_DUAL_VARIABLE, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.EQUATIONS)) {
        IntPointValues list = ((IntPointValues) twiceEnrichedNode.getNodeValues().get(Node.EQUATIONS));
        IntPointValues trimList = new IntPointValues();
        int finalPosition = list.getIntPointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getIntPointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.EQUATIONS, trimList);
      }
      if (twiceEnrichedNode.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        DoublePointValues list = ((DoublePointValues) twiceEnrichedNode.getNodeValues().get(Node.DUAL_VARIABLE));
        DoublePointValues trimList = new DoublePointValues();
        int finalPosition = list.getDoublePointValue().size() - numberOfPositionsToBeRemoved;
        for (int i = 0; i < finalPosition; i++) {
          trimList.addPointValue(list.getDoublePointValue().get(i));
        }
        twiceEnrichedNode.getNodeValues().replace(Node.DUAL_VARIABLE, trimList);
      }
    }
    
    /////////////////////////////////////////////POLYNOMIAL ENRICHMENT////////////////////////////////////////////////////
    
    for (int i = 0; i < nodesToBeEnrichedWithPolynomialFunction.size(); i++) {
      // Assigns polynomial enrichment.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
        .add(polyEnrichment);
      } else {
        enrich.add(polyEnrichment);
        nodesToBeEnrichedWithPolynomialFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to polynomial enrichment.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        StringPointValues originalDofLabels = new StringPointValues((StringPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.DOF_LABELS));
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((StringPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("PolynomialFunction" + "-" + label + "-" + originalDofLabels.getPointValue(j) + "-" + k);
          }
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            spvDofLabels.addPointValue("PolynomialFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }
        nodesToBeEnrichedWithPolynomialFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to polynomial enrichment.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((BooleanPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }
      }
      
      /*if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        BooleanPointValues originalRestraints = new BooleanPointValues((BooleanPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.RESTRAINTS));
        for (int j = 0; j < dofLabels.size(); j++) {
          boolean newRestraint = originalRestraints.getBooleanPointValue(j);
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((BooleanPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(newRestraint);
          }
        }
      }*/

      // Includes mass relating to polynomial enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }

      // Includes damping relating to polynomial enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }

      // Includes spring relating to polynomial enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }

      // Includes pre state variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes element pre state variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes pre derived state variable relating to polynomial enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes state variable relating to polynomial enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes additional state variable relating to polynomial enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }

      // Includes derived state variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes second derived state variable relating to polynomial enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes unknown dual variable relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }
      
      // Includes EQUATIONS relating to polynomial enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          for (int k = 0; k < nAdditionalPolyDofs; k++) {
            ((IntPointValues) nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0);
          }
        }
      }

      // Includes nodal loads relating to polynomial enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithPolynomialFunction.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithPolynomialFunction.get(i)).addPointValue(0.0);
            for (int l = 0; l < nAdditionalPolyDofs; l++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithPolynomialFunction.get(i)).addPointValue(0.0);
            }
          }
        }
      }
      
      // Includes SCALING_FACTOR relating to polynomial enrichment, if the node
      // requires this information.

      double hMax = this.getScalingFactor(nodesToBeEnrichedWithPolynomialFunction.get(i));
      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(hMax);
      if (nodesToBeEnrichedWithPolynomialFunction.get(i).nodeValuesContainsKey("SCALING_FACTOR")) {
        nodesToBeEnrichedWithPolynomialFunction.get(i).setNodeValues("SCALING_FACTOR", dpv);
      } else {
        nodesToBeEnrichedWithPolynomialFunction.get(i).getNodeValues().put("SCALING_FACTOR", dpv);
      }
      //System.out.println(" NODE " + nodesToBeEnrichedWithPolynomialFunction.get(i).getLabel() + " SCALING FACTOR = " + dpv.getDoublePointValue(0));
    }
    
    /////////////////////////////////////////////SIGN ENRICHMENT////////////////////////////////////////////////////
    
    for (int i = 0; i < nodesToBeEnrichedWithSignFunction.size(); i++) {
      // Assigns linear sign enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
        .add(signEnrichment);
      } else {
        enrich.add(signEnrichment);
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }
      
      // Includes DOFLabels relating to sign function enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + "main");
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((StringPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }

      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j));
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            spvDofLabels.addPointValue("SignFunction" + "-" + label + "-" + dofLabels.get(j) + "-" + k);
          }
        }
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to sign enrichment.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((BooleanPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        }
      }

      // Includes mass relating to sign enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }

      // Includes damping relating to sign enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }

      // Includes spring relating to sign enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }

      // Includes pre state variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes element pre state variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes pre derivede state variable relating to sign enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes state variable relating to sign enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes additional state variable relating to sign enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }

      // Includes derived state variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes second derived state variable relating to sign enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes unknown dual variable relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
          .addPointValue(0.0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }
      
      // Includes EQUATIONS relating to sign enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((IntPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.EQUATIONS))
          .addPointValue(0);
          for (int k = 0; k < nAdditionalSignDofs; k++) {
            ((IntPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0);
          }
        }
      }

      // Includes nodal loads relating to sign enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithSignFunction.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithSignFunction.get(i)).addPointValue(0.0);
            for (int l = 0; l < nAdditionalSignDofs; l++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithSignFunction.get(i)).addPointValue(0.0);
            }
          }
        }
      }
    }
    
    /*for (int i = 0; i < nodesToBeEnrichedWithSignFunction.size(); i++) {
      if (nodesToBeEnrichedWithSignFunction.get(i).nodeValuesContainsKey("BRANCH_DISPLACEMENT_IVECTOR")) {
        IVector branchDisplacement = (IVector) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get("BRANCH_DISPLACEMENT_IVECTOR");
        DoublePointValues stateVariables = ((DoublePointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE));
        int countDofs = 0;
        StringPointValues list = ((StringPointValues) nodesToBeEnrichedWithSignFunction.get(i).getNodeValues().get(Node.DOF_LABELS));
        ArrayList<String> listAux = new ArrayList<String>();
        listAux.addAll(list.getStringPointValue());
        ListIterator<String> listIterator = listAux.listIterator();
        while (listIterator.hasNext()) {
          String o = listIterator.next();
          if (o.startsWith("SignFunction") && o.contains("Dx-main")) {
            stateVariables.setPointValueAsDouble(countDofs, branchDisplacement.getElement(0));
          }
          if (o.startsWith("SignFunction") && o.contains("Dy-main")) {
            stateVariables.setPointValueAsDouble(countDofs, branchDisplacement.getElement(1));
          }
          if (o.startsWith("SignFunction") && o.contains("Dz-main")) {
            stateVariables.setPointValueAsDouble(countDofs, branchDisplacement.getElement(2));
          }
          countDofs++;
        }
        //stateVariables.setPointValueAsDouble(0, stateVariables.getDoublePointValue(0) + branchDisplacement.getElement(0));
        //stateVariables.setPointValueAsDouble(1, stateVariables.getDoublePointValue(1) + branchDisplacement.getElement(1));
        //stateVariables.setPointValueAsDouble(2, stateVariables.getDoublePointValue(2) + branchDisplacement.getElement(2));
        nodesToBeEnrichedWithSignFunction.get(i).setNodeValues(Node.STATE_VARIABLE, stateVariables); 
      }
    } */
    
    /////////////////////////////////////////////BRANCH ENRICHMENT////////////////////////////////////////////////////
    
    for (int i = 0; i < nodesToBeEnrichedWithBranchFunction.size(); i++) {
      // Assigns enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE))
            .add(branchEnrichment);
      } else {
        enrich.add(branchEnrichment);
        nodesToBeEnrichedWithBranchFunction.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to branch function enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
                .addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
                .addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("BranchFunction2" + "-" + label + "-" + dofLabels.get(j));
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("BranchFunction3" + "-" + label + "-" + dofLabels.get(j));
            ((StringPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue("BranchFunction4" + "-" + label + "-" + dofLabels.get(j));
          }
        }
        
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            spvDofLabels.addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            spvDofLabels.addPointValue("BranchFunction1" + "-" + label + "-" + dofLabels.get(j));
            spvDofLabels.addPointValue("BranchFunction2" + "-" + label + "-" + dofLabels.get(j));
            spvDofLabels.addPointValue("BranchFunction3" + "-" + label + "-" + dofLabels.get(j));
            spvDofLabels.addPointValue("BranchFunction4" + "-" + label + "-" + dofLabels.get(j));
          }
        }
        nodesToBeEnrichedWithBranchFunction.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to enrichment.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
            ((BooleanPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          }
        } 
      }

      // Includes mass relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }

      // Includes damping relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }

      // Includes spring relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }

      // Includes pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes element pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes pre derivede state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }

      // Includes state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes additional state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.ADDITIONAL_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }

      // Includes derived state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        } 
      }

      // Includes second derived state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE))
            .addPointValue(0.0);
          }
        } 
      }

      // Includes unknown dual variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
            ((DoublePointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
            .addPointValue(0.0);
          }
        }
      }
      
      // Includes EQUATIONS relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithBranchFunction.get(i).nodeValuesContainsKey(Node.EQUATIONS)) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS)).addPointValue(0);
          }
        } else {
          for (int j = 0; j < dofLabels.size(); j++) {
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0);
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0);
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0);
            ((IntPointValues) nodesToBeEnrichedWithBranchFunction.get(i).getNodeValues().get(Node.EQUATIONS))
            .addPointValue(0);
          }
        }
      }

      // Includes nodal loads relating to enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (this.branchEnrichment instanceof BranchEnrichment3DforCohesiveCracks) {
          if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBranchFunction.get(i))) {
            for (int k = 0; k < dofLabels.size(); k++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            }
          }
        } else {
          if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithBranchFunction.get(i))) {
            for (int k = 0; k < dofLabels.size(); k++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithBranchFunction.get(i)).addPointValue(0.0);
            }
          }
        }
      }
    }
    
    /*System.out.println(" POLY ENRICHED NODES: " + " STEP " + this.getnStep());
    ListIterator<Node> polyList = nodesToBeEnrichedWithPolynomialFunction.listIterator();
    while (polyList.hasNext()) {
      Node node = polyList.next();
      System.out.print(node.getLabel()+ "  ");
    }
    System.out.println();
    System.out.println(" SIGN ENRICHED NODES: " + " STEP " + this.getnStep());
    ListIterator<Node> signList = nodesToBeEnrichedWithSignFunction.listIterator();
    while (signList.hasNext()) {
      Node node = signList.next();
      System.out.print(node.getLabel()+ "  ");
    }
    System.out.println();
    System.out.println(" BRANCH ENRICHED NODES: " + " STEP " + this.getnStep());
    ListIterator<Node> branchList = nodesToBeEnrichedWithBranchFunction.listIterator();
    while (branchList.hasNext()) {
      Node node = branchList.next();
      System.out.print(node.getLabel()+ "  ");
    }
    System.out.println();
    System.out.println(" TWICE ENRICHED NODES: " + " STEP " + this.getnStep());
    ListIterator<Node> twiceList = twiceEnrichedNodes.listIterator();
    while (twiceList.hasNext()) {
      Node node = twiceList.next();
      System.out.print(node.getLabel()+ "  ");
    }
    System.out.println(); */
  }
  
  /**
   * Updates the representation of this discontinuity due to the propagation.
   * @throws Exception the exception
   */
  public void update() throws Exception {
    this.numberOfStepPropagation = 0;
    int lastElasticStep = 1;
    double currentCrackFrontAdvance = this.standardCrackFrontAdvance;
    if (this.prescribedCrackFrontAdvance > 0) {
      currentCrackFrontAdvance = this.prescribedCrackFrontAdvance;
    }
    if (this.nStep == 0) {
      //////////////////////////////////////////////////////////////////////////////////////////////////////////
      List<Point_3> initialCrackPoints = new ArrayList<Point_3>();
      initialCrackPoints.addAll(this.geometryHandler.cutPointsList);
      Polyhedron_3 initialCrack = this.geometryHandler.advancingFrontSurfaceReconstruction(initialCrackPoints);
      buildInitialCohesiveCrack(initialCrack, 0); 
      //////////////////////////////////////////////////////////////////////////////////////////////////////////
      this.currentCrackLength = this.notchLength;
    } else {
      this.setMeshDisplacedPoints();
    }
    /*if (this.computeCrackDirectionUsingSiFs == false) {
      if (this.currentCrackLength >= 0.2 * this.totalCrackLength) {
        this.computeCrackDirectionUsingSiFs = true;
      }
    } 
    if (this.computeCrackDirectionUsingSiFs == true) {
      // Computation of SIFs
      computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip();
    } */
    if (this.nStep >= lastElasticStep) {
      //this.setMeshDisplacedPoints();
      int countLoopPropagation = 0;
      boolean propagation = true;
      while (propagation) {
        double ft = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
        // verifies the propagation criteria
        // if propagation is false, exit this loop
        if ((!this.crackCompletelySplitTheSolid && verifiesPropagationCriterion(ft, currentCrackFrontAdvance, propagation)) /*|| this.crackAlmostSplitTheSolid*/) {
          this.numberOfStepPropagation ++;
          /*if (this.crackAlmostSplitTheSolid && this.crackMustCompletelySplitTheSolid) {
            this.crackCompletelySplitTheSolid = true;
            propagation = false;
          } */
          Double capacity = 1.2 * this.getSurfaceGeometry().getMyVertices().size();
          ((ArrayList<Point_3>) this.surfaceTipPointsInsideBoundaries).ensureCapacity(capacity.intValue());
          List<Point_3> currentCrackTipPointsInside = new ArrayList<Point_3>();
          List<Point_3> currentCrackTipPointsOutside = new ArrayList<Point_3>();
          double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
          
          currentCrackFrontAdvance = this.prescribedCrackFrontAdvance;
          this.currentCrackLength += currentCrackFrontAdvance;
          System.out.println("Current crack length = " + this.currentCrackLength);
          System.out.println("Total crack length = " + this.totalCrackLength);
          
          if (this.computeCrackDirectionUsingSiFs == false) {
            //if (this.currentCrackLength >= 0.05 * this.totalCrackLength || this.cohesivePropagationWasStarted) {
            if (this.currentCrackLength >= this.rateOfHybridCriterionForCrackDirection * this.totalCrackLength) {  
              this.computeCrackDirectionUsingSiFs = true;
            }
          }
          if (this.computeCrackDirectionUsingSiFs == true) {
            // Computation of SIFs
            computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip();
          } 
          
          this.setThereWasCrackPropagation(true); 
          countLoopPropagation++;
          int outsideVerticesCounter = 0;
          double initialBeta = 0;
          int numberOfInitialBeta = 0;
          currentCrackTipPointsInside.clear();
          currentCrackTipPointsOutside.clear();
          List<Vertex> currentTipVertices = this.getSurfaceTip();
          ListIterator<Vertex> currentTipVerticesIt = currentTipVertices.listIterator();
          
          while (currentTipVerticesIt.hasNext()) {
            Vertex currentTipVertex = currentTipVerticesIt.next();
            Point_3 curentTipPoint = new Point_3(currentTipVertex.getCoords().getX(), currentTipVertex.getCoords().getY(), currentTipVertex.getCoords().getZ());
            if (this.computeCrackDirectionUsingSiFs == true && numberOfStepPropagation == 1) {
              // Computation of SIFs
              //computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip();
              double[] sIFsAtVertex = sIFsAtVertices.get(currentTipVertex);
              double phi = 0;
              double psi = 0;
              double sIF0 = sIFsAtVertex[0];
              double sIF1 = sIFsAtVertex[1];
              double sIF2 = sIFsAtVertex[2];
              //System.out.println("SIFs : " + sIF0 + "  " + sIF1 + "  " + sIF2);
              if (Double.isNaN(sIF0) || Double.isNaN(sIF1) || Double.isNaN(sIF2)) {
                System.out.println("SIF is NaN!!!" );
                System.out.println("The crack direction will be calculated WITHOUT SIFs");
                this.computeCrackDirectionUsingSiFs = false;
              } else if (sIF0 < 0) {
                System.out.println("SIF for Mode I is negative! " + "SIF = " + sIF0);
                System.out.println("The crack direction will be calculated WITHOUT SIFs");
                this.computeCrackDirectionUsingSiFs = false;
              } else {
                phi = this.getCrackDeflectionAnglePhi(sIF0, sIF1, sIF2);
                psi = this.getCrackDeflectionAnglePsi(phi, sIF0, sIF1, sIF2, nu);
                //System.out.println("Tip Vertex " + currentTipVertex.getLabel() + " phi = " + phi + " psi = " + psi);
                currentTipVertex.setCrackDeflectionAnglePhi(phi);
                currentTipVertex.setCrackDeflectionAnglePsi(psi);
                initialBeta = initialBeta + Math.abs(sIFsAtVertex[2] / sIFsAtVertex[0]);
                numberOfInitialBeta++;
                if (Double.isNaN(phi) || Double.isNaN(psi)) {
                  System.out.println("phi = " + phi + "; " + "psi = " + psi);
                  System.out.println("The crack direction will be calculated WITHOUT SIFs");
                  this.computeCrackDirectionUsingSiFs = false;
                }
              }
            }

            if (!currentTipVertex.isOnBoundary()) {
              currentCrackTipPointsOutside.add(curentTipPoint);
            }
            
            if (currentTipVertex.isOutsideBoundaries()) {
              outsideVerticesCounter++;
            } else {
              currentCrackTipPointsInside.add(curentTipPoint);
            }
          }
          
          if (!currentCrackTipPointsInside.isEmpty()) {
            if (this.propagationCounter % 2 == 0) {
              this.setPointsInAscendingOrder(currentCrackTipPointsInside);
            } else {
              this.setPointsInDescendingOrder(currentCrackTipPointsInside);
            }
          }
           
          if (this.surfaceTipPointsInsideBoundaries.isEmpty()) {
            this.surfaceTipPointsInsideBoundaries.addAll(currentCrackTipPointsInside);
          }
          
          /*if (this.updatedSurfaceVerticesOutside.isEmpty()) {
            this.updatedSurfaceVerticesOutside.addAll(this.geometryHandler.cutPointsList);
          }*/
          this.updatedSurfaceVerticesOutside.clear();
          this.updatedSurfaceVerticesOutside.addAll(currentCrackTipPointsOutside);
          
          System.out.println("=== There was crack propagation at step " + this.nStep + " !!! ===");
          System.out.print("Current surface tip vertices labels: ");
          currentTipVerticesIt = currentTipVertices.listIterator();
          while (currentTipVerticesIt.hasNext()) {
            Vertex currentTipVertex = currentTipVerticesIt.next();
            System.out.print(currentTipVertex.getLabel() + " ");
          }
          System.out.println();
          
          double initialBetaAveraged = initialBeta / numberOfInitialBeta;
          orderingSurfaceTipVertices();
          if (this.offsetSurfaceDiscontinuity == true && outsideVerticesCounter <= 2) {
            offsetSurfaceDiscontinuityFront();
            System.out.println("The Surface Discontinuity was moved out (offset)");
          }
          List<FacetEdge> currentSurfaceTipEdges = this.getSurfaceTipEdges();
          FemModel1DSurfaceDiscontinuityTip femModel1D = new FemModel1DSurfaceDiscontinuityTip(initialBetaAveraged);
          femModel1D.init(currentSurfaceTipEdges, currentTipVertices);
          
          int loopCounter = 0;
          // updates this surface geometry
          do {
            List<Point_3> previousSurfaceTipPoints = new ArrayList<Point_3>();
            previousSurfaceTipPoints.addAll(this.surfaceTipPointsAll);
            if (numberOfStepPropagation == 1) {
              if (this.computeCrackDirectionUsingSiFs == true) {
                femModel1D.solve(currentCrackFrontAdvance);
                computeAdvanceVectors(currentCrackFrontAdvance);
                System.out.println("=== The crack direction is being computed WITH SIFs in loop " + loopCounter + " ===");
              } else {
                int numberOfDegenerations = computeAdvanceVectorsByWeightedAverageOfEigenVectors(ft, currentCrackFrontAdvance);
                //int numberOfDegenerations = computeAdvanceVectorsByWeightedAverageOfEigenVectors2(ft, currentCrackFrontAdvance);
                if (numberOfDegenerations == 0) {
                  numberOfDegenerations = computeAdvanceVectorsByWeightedAverageOfEigenVectors(currentCrackFrontAdvance);
                  if (numberOfDegenerations == 0) {
                    System.out.println("============================================================================================");
                    System.out.println("There is no degenerations ahead of crack tip: The crack has split the solid almost entirely");
                    System.out.println("============================================================================================");
                    this.crackAlmostSplitTheSolid = true;
                    IVector providedCrackDirectionVector = new IVector(this.fixedCrackDirectionVector);
                    computeAdvanceVectorsByProvidedCrackDirection(providedCrackDirectionVector, currentCrackFrontAdvance);
                  }
                }
                System.out.println("=== The crack direction is being computed WITHOUT SIFs in loop " + loopCounter + " ===");
              }
            } else {
              if (this.applyAveragedAdvanceVector) {
                // applies the previous advance vectors to the crack tip vertices
                computeAdvanceVectorsByProvidedCrackDirection(this.averagedAdvanceVector, 1.0);
              } else {
                // To maintain accuracy in calculating the crack direction, the crack can only advance once at each step.
                propagation = false;
              }
            }
            
            updateCrackFrontPosition(femModel1D.getNodes());
            
            if (this.geometryHandler.treatGeometry1() || this.geometryHandler.treatGeometry2()) {
              this.removePointsFromList(this.updatedSurfaceVerticesOutside, previousSurfaceTipPoints);
              int lastPosition = this.polyhedron3List.size() - 1;
              this.polyhedron3List.remove(lastPosition);
              currentCrackFrontAdvance = 1.05 * currentCrackFrontAdvance;
              // slightly adjust the crack propagation direction in order to solve the geometry problem
              System.out.println("There was treatment of the surface discontinuity geometry!!!");
            }
            
            this.updatedSurfaceVerticesOutside.addAll(this.surfaceTipPointsAll);
            Polyhedron_3 newSurfaceOutside = this.geometryHandler.advancingFrontSurfaceReconstruction(this.updatedSurfaceVerticesOutside);
            this.polyhedron3List.add(newSurfaceOutside);
            //this.geometryHandler.loadSurface3dFromPolyhedron(this.surfaceAuxiliary, newSurfaceOutside);
            this.geometryHandler.loadSurface3dFromPolyhedronList(this.surfaceAuxiliary, this.polyhedron3List);
            this.surfaceAuxiliary.setMyBoundaries();
            this.surfaceAuxiliary.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
            this.surfaceAuxiliary.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
            //this.geometryHandler.purgeFaultyTrianglesFromSurface3d(surfaceAuxiliary, 0.2, Math.PI / 2.4, null);
            this.writeSurface3dToVtkFile(surfaceAuxiliary, this.totalUpdatedSurfaceOutsideBoundaries);
            
            this.geometryHandler.initCut(this.totalUpdatedSurfaceOutsideBoundaries, this.numAddBranchEnrLayers, this.numberOfBranchFunctions);
            
            loopCounter++;
          } while ((this.geometryHandler.treatGeometry1() || this.geometryHandler.treatGeometry2()) && loopCounter <= 3);
          
          if (this.checkIfCrackHasSplitSolidAlmostEntirely() == true && this.crackCompletelySplitTheSolid == false) {
            System.out.println("=================================================================");
            System.out.println("Checked: The crack has split the solid almost entirely");
            this.crackAlmostSplitTheSolid = true;
          }
          
          this.setSurfaceGeometry(this.geometryHandler.getSurface3d());
          this.clearCrackTipInformationFromElementValues();
          this.buildCrack();
          int[] cTipLabels = this.findCrackTipVerticesLabelsCloser(this.surfaceTipVerticesCoords);
          this.buildSurfaceDiscontinuityTip(cTipLabels);
          this.updateVerticesStatus();
          
          if (this.crackAlmostSplitTheSolid == true) {
            if (this.crackCompletelySplitTheSolid == false) {
              System.out.println();
              System.out.println("After next propagation, the crack will split the solid completely");
              System.out.println("=================================================================");
            } else {
              System.out.println();
              System.out.println("=================================================================");
              System.out.println("THE CRACK HAS SPLIT THE SOLID COMPLETELY");
              System.out.println("=================================================================");
              this.crackAlmostSplitTheSolid = false;
            }
            if (this.crackMustCompletelySplitTheSolid == false) {
              propagation = false;
            }
          }
          
          List<Point_3> lastCrackTipPoints = null;
          if (this.crackCompletelySplitTheSolid) {
            lastCrackTipPoints = this.buildLastCrackTip(currentCrackTipPointsInside, currentTipVertices);
          }
          
          double epsilon = 0.001;
          List<Point_3> newCrackTipPointsInside = new ArrayList<Point_3>();
          
          ListIterator<Vertex> updatedTipVertices = this.getSurfaceTip().listIterator();
          while (updatedTipVertices.hasNext()) {
            Vertex updatedTipVertex = updatedTipVertices.next();
            if (!updatedTipVertex.isOutsideBoundaries()) {
              double xRef = updatedTipVertex.getCoords().getX();
              double yRef = updatedTipVertex.getCoords().getY();
              double zRef = updatedTipVertex.getCoords().getZ();
              ListIterator<Point_3> updatedSurfaceTipPointsIt = this.surfaceTipPointsAll.listIterator();
              while (updatedSurfaceTipPointsIt.hasNext()) {
                Point_3 updatedSurfaceTipPoint = updatedSurfaceTipPointsIt.next();
                double x = updatedSurfaceTipPoint.x();
                double y = updatedSurfaceTipPoint.y();
                double z = updatedSurfaceTipPoint.z();
                if (Math.abs(xRef - x) < epsilon && Math.abs(yRef - y) < epsilon && Math.abs(zRef - z) < epsilon) {
                  if (!this.surfaceTipPointsInsideBoundaries.contains(updatedSurfaceTipPoint)) {
                    newCrackTipPointsInside.add(updatedSurfaceTipPoint);
                  }
                } else if (updatedTipVertex.isOnBoundary()) {
                  Point_3 boundaryTipPoint = new Point_3(xRef, yRef, zRef);
                  if (!this.surfaceTipPointsInsideBoundaries.contains(boundaryTipPoint)) {
                    newCrackTipPointsInside.add(boundaryTipPoint);
                  }
                }
              } 
            }
          }
          
          if (newCrackTipPointsInside.isEmpty() && lastCrackTipPoints != null) { 
            newCrackTipPointsInside.addAll(lastCrackTipPoints);
          }
          
          if (!newCrackTipPointsInside.isEmpty()) {
            if (this.propagationCounter % 2 == 0) {
              this.setPointsInAscendingOrder(newCrackTipPointsInside);
            } else {
              this.setPointsInDescendingOrder(newCrackTipPointsInside);
            }
          }
          
          List<Point_3> orderedCrackTipPointsInside = new ArrayList<Point_3>();
          orderedCrackTipPointsInside.addAll(currentCrackTipPointsInside);
          orderedCrackTipPointsInside.addAll(newCrackTipPointsInside);

          Polyhedron_3 newCrackFrontInside = this.geometryHandler.advancingFrontSurfaceReconstruction(orderedCrackTipPointsInside);
          this.geometryHandler.loadSurface3dFromPolyhedron(this.surfaceAuxiliary, newCrackFrontInside);
          //this.geometryHandler.purgeFaultyTrianglesFromSurface3d(surfaceAuxiliary, 0.2, Math.PI / 2.4, null);
          DecimalFormat fmt = new DecimalFormat();
          fmt.applyPattern("000");
          /*StringBuilder partialSurfaceFrontInsideFilename = new StringBuilder(this.partialSurfaceFrontInsideBoundaries);
          partialSurfaceFrontInsideFilename.append("-propagation-");
          partialSurfaceFrontInsideFilename.append(fmt.format(countLoopPropagation));
          partialSurfaceFrontInsideFilename.append(".vtk");
          writeSurface3dToVtkFile(surfaceAuxiliary, partialSurfaceFrontInsideFilename.toString());*/

          /*this.surfaceTipPointsInsideBoundaries.addAll(newCrackTipPointsInside);
            Polyhedron_3 newSurfaceInside = this.geometryHandler.advancingFrontSurfaceReconstruction(this.surfaceTipPointsInsideBoundaries);
            this.geometryHandler.loadSurface3dFromPolyhedron(this.surfaceAuxiliary, newSurfaceInside);
            this.surfaceAuxiliary.setMyBoundaries();
            this.geometryHandler.purgeFaultyTrianglesFromSurface3d(surfaceAuxiliary, 0.2, Math.PI / 2.4, null);
            writeSurface3dToVtkFile(surfaceAuxiliary, this.totalUpdatedSurfaceInsideBoundaries);*/

          List<Point_3> orderedCrackTipPointsOutside = new ArrayList<Point_3>();
          orderedCrackTipPointsOutside.addAll(currentCrackTipPointsOutside);
          orderedCrackTipPointsOutside.addAll(this.surfaceTipPointsAll);

          Polyhedron_3 newCrackFrontOutside = this.geometryHandler.advancingFrontSurfaceReconstruction(orderedCrackTipPointsOutside);
          this.geometryHandler.loadSurface3dFromPolyhedron(this.surfaceAuxiliary, newCrackFrontOutside);
          //this.geometryHandler.purgeFaultyTrianglesFromSurface3d(surfaceAuxiliary, 0.2, Math.PI / 2.4, null);
          /*StringBuilder partialSurfaceFrontOutsideFilename = new StringBuilder(this.partialSurfaceFrontOutsideBoundaries);
          partialSurfaceFrontOutsideFilename.append("-propagation-");
          partialSurfaceFrontOutsideFilename.append(fmt.format(countLoopPropagation));
          partialSurfaceFrontOutsideFilename.append(".vtk");
          writeSurface3dToVtkFile(surfaceAuxiliary, partialSurfaceFrontOutsideFilename.toString()); */
          this.currentCrackFront = newCrackFrontOutside;
          this.currentFacetsFront.clear();
          this.currentFacetsFront.addAll(surfaceAuxiliary.getMyFacets());

          if (this.isCohesiveCrack) {
            buildCohesiveCrack(newCrackFrontOutside, countLoopPropagation);
          }

          System.out.print("Updated surface tip vertices labels: ");
          currentTipVerticesIt = this.getSurfaceTip().listIterator();
          while (currentTipVerticesIt.hasNext()) {
            Vertex currentTipVertex = currentTipVerticesIt.next();
            System.out.print(currentTipVertex.getLabel() + " ");
          }
          
          if (this.isCohesiveCrack()) {
            if (!this.cohesivePropagationWasStarted) {
              this.cohesivePropagationWasStarted = true;
            }
            if (isCohesiveCrackLengthControl && firstCohesivePropagationIsOver) {
              propagation = false;
            } 
          }
          
          System.out.println();
          System.out.println("Step: " + nStep + "  - crack propagation: " + countLoopPropagation);
          this.propagationCounter++;
        } else {
          propagation = false;
        }
      } 
    }
    this.nStep++;
  }
  
  /**
   * Adds new integration point to an Insane element due to surface discontinuity.
   * @param elm The Insane Element
   */
  @SuppressWarnings("unchecked")
  public void addNewIntegrationPointsToElement(Element elm) {
    Material mat = elm.getParametricElm().getDegenerations().get(0).getMaterial();
    elm.getParametricElm().getDegenerations().clear();
    int numberOfDgns = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).size();
    int k = 1;
    for (int i = 0; i < numberOfDgns; i++) {
      Vector<IMatrix> localIntPoints = ((Vector<IMatrix>)elm.getElementValues("mLocalIntegrationPoints"));
      double csi1 = localIntPoints.get(i).getElement(0, 0);
      double csi2 = localIntPoints.get(i).getElement(1, 0);
      double csi3 = localIntPoints.get(i).getElement(2, 0);
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(csi1);
      nc.setCsi2(csi2);
      nc.setCsi3(csi3);
      nc.setCsi4((1.0 - csi1 - csi2 - csi3));
      Representation representation = new Representation();
      representation.setNaturalcoords(nc);
      representation.setWeight(((Vector<Double>)elm.getElementValues("mIntegrationWeights")).get(i));
      representation.setAnalysisModel(elm.getAnalysisModel());
      representation.setCm(elm.getConstitutiveModel());
      double x = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(0, 0);
      double y = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(1, 0);
      double z = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(2, 0);
      representation.setCartesianCoords(new IPoint3d(x, y, z));
      PrescribedDegeneration newDgn = new PrescribedDegeneration();
      newDgn.setRepresentation(representation);
      newDgn.setLabel("IP-" + k);
      newDgn.setMaterial(mat);
      newDgn.init();
      elm.getParametricElm().getDegenerations().add(newDgn);
      k++;
    }
  }
  
  /**
   * Adds new integration point to an Insane element due to surface discontinuity.
   * @param elm The Insane Element
   */
  @SuppressWarnings("unchecked")
  public void addNewIntegrationPointsToElement2(Element elm) {
    List<Degeneration> degenerationsList = elm.getParametricElm().getDegenerations();
    if (degenerationsList.isEmpty() || degenerationsList.size() <=1 ) {
      Material mat = elm.getParametricElm().getDegenerations().get(0).getMaterial();
      elm.getParametricElm().getDegenerations().clear();
      int numberOfDgns = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).size();
      int k = 1;
      for (int i = 0; i < numberOfDgns; i++) {
        Vector<IMatrix> localIntPoints = ((Vector<IMatrix>)elm.getElementValues("mLocalIntegrationPoints"));
        double csi1 = localIntPoints.get(i).getElement(0, 0);
        double csi2 = localIntPoints.get(i).getElement(1, 0);
        double csi3 = localIntPoints.get(i).getElement(2, 0);
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(csi1);
        nc.setCsi2(csi2);
        nc.setCsi3(csi3);
        nc.setCsi4((1.0 - csi1 - csi2 - csi3));
        Representation representation = new Representation();
        representation.setNaturalcoords(nc);
        representation.setWeight(((Vector<Double>)elm.getElementValues("mIntegrationWeights")).get(i));
        representation.setAnalysisModel(elm.getAnalysisModel());
        representation.setCm(elm.getConstitutiveModel());
        double x = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(0, 0);
        double y = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(1, 0);
        double z = ((Vector<IMatrix>)elm.getElementValues("mGlobalIntegrationPoints")).get(i).getElement(2, 0);
        representation.setCartesianCoords(new IPoint3d(x, y, z));
        /////////////////////////////////////////////////////////////////////
        // Testing if cartesian coords are the same
        /*Point_3 point1 = new Point_3(x, y, z);
        IVector point2Vector = elm.getCartesianPointCoords(nc.toDouble());
        Point_3 point2 = new Point_3(point2Vector.getElement(0), point2Vector.getElement(1), point2Vector.getElement(2));
        if (point1.equals(point2)) {
          System.out.println("points ARE equal");      
        } else {
          System.out.println("points ARE NOT equal");
        } 
        System.out.println(point1.toString());
        System.out.println(point2.toString()); */
        /////////////////////////////////////////////////////////////////////
        PrescribedDegeneration newDgn = new PrescribedDegeneration();
        newDgn.setRepresentation(representation);
        newDgn.setLabel("IP-" + k);
        newDgn.setMaterial(mat);
        newDgn.init();
        elm.getParametricElm().getDegenerations().add(newDgn);
        k++;
      }
    }
    Vector<Integer> mSignEnrichedVertexIds = (Vector<Integer>) elm.getElementValues().get("mSignEnrichedVertexIds");
    Vector<Integer> mBranchEnrichedVertexIds = (Vector<Integer>) elm.getElementValues().get("mBranchEnrichedVertexIds");
    if (!mSignEnrichedVertexIds.isEmpty() || !mBranchEnrichedVertexIds.isEmpty()) {
      //System.out.println(" Element " + elm.getLabel() + " Integration Points:");
      int i = 0;
      ListIterator<Degeneration> dgns = elm.getParametricElm().getDegenerations().listIterator();
      while (dgns.hasNext()) {
        Degeneration dg = dgns .next();
        IPoint3d point = dg.getRepresentation().getCartesianCoords();
        Point_3 gPoint = new Point_3(point.getX(), point.getY(), point.getZ());
        int pointAbove = 0;
        Vector<Integer> mIntegrationPointIsAbove = (Vector<Integer>) elm.getElementValues().get("mIntegrationPointIsAbove");
        if (!mIntegrationPointIsAbove.isEmpty()) {
          pointAbove = mIntegrationPointIsAbove.get(i);
          int poinAbove2 = pointAbove = this.geometryHandler.pointAbove(gPoint);
          if (pointAbove != poinAbove2) {
            pointAbove = poinAbove2;
            System.out.println("    pointIsAbove was corrected at IP " + i + ": " + " pointAbove: " + pointAbove + "   poinAbove2: " + poinAbove2);
          }
        } else {
          pointAbove = this.geometryHandler.pointAbove(gPoint);
        }
        dg.addMeshFreeValue("mGlobalIntegrationPointIsAbove", pointAbove);
        /*double x = point.getX();
        double y = point.getY();
        double z = point.getZ();
        System.out.println("    IP " + i + ": " + x + "  " + y + "  " + z + "  " + " pointAbove: " + pointAbove); */
        i++;
      }
    } 
  }

  /**
   * Returns the geometryHandler.
   * @return the geometryHandler
   */
  public DiscontinuityGeometryHandler3D getGeometryHandler() {
    return geometryHandler;
  }
  
  /**
   * Sets the geometryHandler.
   * @param geometryHandler the geometryHandler to set
   */
  public void setGeometryHandler(DiscontinuityGeometryHandler3D geometryHandler) {
    this.geometryHandler = geometryHandler;
  }

  /**
   * Returns the label.
   * @return the label.
   */
  public String getLabel() {
    return label;
  }
  
  /**
   * Sets the CellIdsForVtkOutput.
   * @param above the points above
   * @param cellIds the cell Ids to set
   * @param mTriangleAbove the mTriangleAbove
   * @param mConnectTriangle the mConnectTriangle
   */
  public void getCellIdsForVtkOutput(int above, Vector<Integer> cellIds, Vector<Integer> mTriangleAbove, Vector<IMatrix> mConnectTriangle) {
    if (above == -1) {
      this.getCellIdsForVtkOutput(cellIds, mConnectTriangle);
    } else {
      this.geometryHandler.getVectorIdsOfIntEntry(above, mTriangleAbove, cellIds);
    }
  }
  
  /**
   * Sets the CellIdsForVtkOutput.
   * @param cellIds the cell Ids to set
   * @param mConnectTriangle the mConnectTriangle
   */
  public void getCellIdsForVtkOutput(Vector<Integer> cellIds, Vector<IMatrix> mConnectTriangle) {
    int numberOfElements = mConnectTriangle.size();
    for (int cellId = 0; cellId < numberOfElements; cellId++) {
      cellIds.add(cellId);
    }
  }
  
  /**
   * Writes the vertex normal vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeVertexNormalVectorsToVtkFile(String filename, double scale) {
    
    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);
    
    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();
    
    ListIterator<Vertex> vertices = this.surfaceGeometry.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      double[] p = vertex.getCoords().toVector().toDoubleArray();
      double[] n = vertex.getNormalVector().toDoubleArray();
      double[] t = vertex.getTangentVector().toDoubleArray();
      double[] c = vertex.getConormalVector().toDoubleArray();

      // Generate a start point
      double[] startPoint = p;

      // Compute a basis
      double[] normalizedX = n;
      double[] normalizedY = t;
      double[] normalizedZ = c;

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);

      //Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();
      
      // Transform the polydata
      vtkTransformPolyDataFilter transformPd = new vtkTransformPolyDataFilter();
      transformPd.SetTransform(transform);
      transformPd.SetInputConnection(normalVector.GetOutputPort());
      transformPd.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPd.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPd.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  /**
   * Writes the vertex tip normal vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeVertexTipNormalVectorsToVtkFile(String filename, double scale) {
    
    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);
    
    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();
    
    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      if (!tipVertex.isOutsideBoundaries()) {
        double[] p = tipVertex.getCoords().toVector().toDoubleArray();
        double[] n = tipVertex.getNormalVector().toDoubleArray();
        double[] t = tipVertex.getTangentVector().toDoubleArray();
        double[] c = tipVertex.getConormalVector().toDoubleArray();

        

        // Generate a start point
        double[] startPoint = p;

        // Compute a basis
        double[] normalizedX = n;
        double[] normalizedY = t;
        double[] normalizedZ = c;

        // Create the direction cosine matrix
        vtkMatrix4x4 matrix = new vtkMatrix4x4();
        matrix.Identity();
        for (int i = 0; i < 3; i++) {
          matrix.SetElement(i, 0, normalizedX[i]);
          matrix.SetElement(i, 1, normalizedY[i]);
          matrix.SetElement(i, 2, normalizedZ[i]);
        }

        // Apply the transforms
        vtkTransform transform = new vtkTransform();
        transform.Translate(startPoint);
        transform.Concatenate(matrix);
        transform.Scale(scale, scale, scale);

        //Create an arrow.
        vtkArrowSource normalVector = new vtkArrowSource();
        
        // Transform the polydata
        vtkTransformPolyDataFilter transformPd = new vtkTransformPolyDataFilter();
        transformPd.SetTransform(transform);
        transformPd.SetInputConnection(normalVector.GetOutputPort());
        transformPd.Update();

        //Create a mapper and actor for the arrow
        vtkPolyDataMapper mapper = new vtkPolyDataMapper();
        mapper.SetInputData(transformPd.GetOutput());
        vtkActor actor = new vtkActor();
        actor.SetMapper(mapper); 

        // Adds actor to renderer, render window, and interactor
        renderer.AddActor(actor);
        renderWindow.AddRenderer(renderer);
        renderWindowInteractor.SetRenderWindow(renderWindow);

        // Join actors  
        appender.AddInputData(transformPd.GetOutput());
        appender.Update();

        // Add the actors to the scene
        writer.SetInputData(appender.GetOutput());
        writer.Update();
        writer.Write();
      }
    }
  }
  
  /**
   * Writes the vertex tip tangent vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeVertexTipTangentVectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      if (!tipVertex.isOutsideBoundaries()) {
        double[] p = tipVertex.getCoords().toVector().toDoubleArray();
        double[] n = tipVertex.getNormalVector().toDoubleArray();
        double[] t = tipVertex.getTangentVector().toDoubleArray();
        double[] c = tipVertex.getConormalVector().toDoubleArray();

        // Generate a start point
        double[] startPoint = p;

        // Compute a basis
        double[] normalizedX = t;
        double[] normalizedY = c;
        double[] normalizedZ = n;

        // Create the direction cosine matrix
        vtkMatrix4x4 matrix = new vtkMatrix4x4();
        matrix.Identity();
        for (int i = 0; i < 3; i++) {
          matrix.SetElement(i, 0, normalizedX[i]);
          matrix.SetElement(i, 1, normalizedY[i]);
          matrix.SetElement(i, 2, normalizedZ[i]);
        }

        // Apply the transforms
        vtkTransform transform = new vtkTransform();
        transform.Translate(startPoint);
        transform.Concatenate(matrix);
        transform.Scale(scale, scale, scale);

        //Create an arrow.
        vtkArrowSource normalVector = new vtkArrowSource();
        
        // Transform the polydata
        vtkTransformPolyDataFilter transformPd = new vtkTransformPolyDataFilter();
        transformPd.SetTransform(transform);
        transformPd.SetInputConnection(normalVector.GetOutputPort());
        transformPd.Update();

        //Create a mapper and actor for the arrow
        vtkPolyDataMapper mapper = new vtkPolyDataMapper();
        mapper.SetInputData(transformPd.GetOutput());
        vtkActor actor = new vtkActor();
        actor.SetMapper(mapper); 

        // Adds actor to renderer, render window, and interactor
        renderer.AddActor(actor);
        renderWindow.AddRenderer(renderer);
        renderWindowInteractor.SetRenderWindow(renderWindow);

        // Join actors  
        appender.AddInputData(transformPd.GetOutput());
        appender.Update();

        // Add the actors to the scene
        writer.SetInputData(appender.GetOutput());
        writer.Update();
        writer.Write();
      }
    }
  }
  
  /**
   * Writes the vertex tip conormal vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeVertexTipConormalVectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      if (!tipVertex.isOutsideBoundaries()) {
        double[] p = tipVertex.getCoords().toVector().toDoubleArray();
        double[] n = tipVertex.getNormalVector().toDoubleArray();
        double[] t = tipVertex.getTangentVector().toDoubleArray();
        double[] c = tipVertex.getConormalVector().toDoubleArray();

        // Generate a start point
        double[] startPoint = p;

        // Compute a basis
        double[] normalizedX = c;
        double[] normalizedY = n;
        double[] normalizedZ = t;

        // Create the direction cosine matrix
        vtkMatrix4x4 matrix = new vtkMatrix4x4();
        matrix.Identity();
        for (int i = 0; i < 3; i++) {
          matrix.SetElement(i, 0, normalizedX[i]);
          matrix.SetElement(i, 1, normalizedY[i]);
          matrix.SetElement(i, 2, normalizedZ[i]);
        }

        // Apply the transforms
        vtkTransform transform = new vtkTransform();
        transform.Translate(startPoint);
        transform.Concatenate(matrix);
        transform.Scale(scale, scale, scale);

        // Create an arrow.
        vtkArrowSource normalVector = new vtkArrowSource();
        
        // Transform the polydata
        vtkTransformPolyDataFilter transformPd = new vtkTransformPolyDataFilter();
        transformPd.SetTransform(transform);
        transformPd.SetInputConnection(normalVector.GetOutputPort());
        transformPd.Update();

        //Create a mapper and actor for the arrow
        vtkPolyDataMapper mapper = new vtkPolyDataMapper();
        mapper.SetInputData(transformPd.GetOutput());
        vtkActor actor = new vtkActor();
        actor.SetMapper(mapper); 

        // Adds actor to renderer, render window, and interactor
        renderer.AddActor(actor);
        renderWindow.AddRenderer(renderer);
        renderWindowInteractor.SetRenderWindow(renderWindow);

        // Join actors  
        appender.AddInputData(transformPd.GetOutput());
        appender.Update();

        // Add the actors to the scene
        writer.SetInputData(appender.GetOutput());
        writer.Update();
        writer.Write();
      }
    }
  }
  
  /**
   * Writes the vertex normal vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeVertexNormalVectorsToVtkFile2(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) { 
      // Compute a basis
      // The Z axis is an arbitrary vector cross X
      vtkMath math = new vtkMath();
      double[] arbitrary = new double[3];
      arbitrary[0] = math.Random(-10,10);
      arbitrary[1] = math.Random(-10,10);
      arbitrary[2] = math.Random(-10,10);
      
      Vertex tipVertex = tipVertices.next();
      double[] n = tipVertex.getNormalVector().toDoubleArray();
      double[] normalizedX = n;
      double[] normalizedZ = new double[3];
      math.Cross(normalizedX, arbitrary, normalizedZ);
      math.Normalize(normalizedZ);
      
      // The Y axis is Z cross X
      double[] normalizedY = new double[3];
      math.Cross(normalizedZ, normalizedX, normalizedY);

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }
      
      // Generate a start point
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] startPoint = p;

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);
      
      // Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();

      // Transform the polydata
      vtkTransformPolyDataFilter transformPd = new vtkTransformPolyDataFilter();
      transformPd.SetTransform(transform);
      transformPd.SetInputConnection(normalVector.GetOutputPort());
      transformPd.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPd.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPd.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  /**
   * Writes the facets normal vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeFacetsNormalVectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
    while (facets.hasNext()) {
      // Compute a basis
      // The Z axis is an arbitrary vector cross X
      vtkMath math = new vtkMath();
      double[] arbitrary = new double[3];
      arbitrary[0] = math.Random(-10,10);
      arbitrary[1] = math.Random(-10,10);
      arbitrary[2] = math.Random(-10,10);
      Facet facet = facets.next();
      double[] n = facet.getNormalVector().getVector();
      double[] normalizedX = n;
      double[] normalizedZ = new double[3];
      math.Cross(normalizedX, arbitrary, normalizedZ);
      math.Normalize(normalizedZ);
      
      // The Y axis is Z cross X
      double[] normalizedY = new double[3];
      math.Cross(normalizedZ, normalizedX, normalizedY);

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int i = 0; i < 3; i++) {
        matrix.SetElement(i, 0, normalizedX[i]);
        matrix.SetElement(i, 1, normalizedY[i]);
        matrix.SetElement(i, 2, normalizedZ[i]);
      }
      
      // Generate a start point
      double[] p = facet.getMyCentroid().getCoords();
      double[] startPoint = p;

      // Apply the transforms
      vtkTransform transform = new vtkTransform();
      transform.Translate(startPoint);
      transform.Concatenate(matrix);
      transform.Scale(scale, scale, scale);
      
      // Create an arrow.
      vtkArrowSource normalVector = new vtkArrowSource();

      // Transform the polydata
      vtkTransformPolyDataFilter transformPd = new vtkTransformPolyDataFilter();
      transformPd.SetTransform(transform);
      transformPd.SetInputConnection(normalVector.GetOutputPort());
      transformPd.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper = new vtkPolyDataMapper();
      mapper.SetInputData(transformPd.GetOutput());
      vtkActor actor = new vtkActor();
      actor.SetMapper(mapper); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPd.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  /**
   * Writes the vertex normal, tangent and conormal vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeVertexNormal3VectorsToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      double[] n = tipVertex.getNormalVector().toDoubleArray();
      double[] t = tipVertex.getTangentVector().toDoubleArray();
      double[] c = tipVertex.getConormalVector().toDoubleArray();

      // Compute a basis
      double[] normalizedX = n;
      double[] normalizedY = t;
      double[] normalizedZ = c;

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix1 = new vtkMatrix4x4();
      matrix1.Identity();
      for (int i = 0; i < 3; i++) {
        matrix1.SetElement(i, 0, normalizedX[i]);
        matrix1.SetElement(i, 1, normalizedY[i]);
        matrix1.SetElement(i, 2, normalizedZ[i]);
      }
      vtkMatrix4x4 matrix2 = new vtkMatrix4x4();
      matrix2.Identity();
      for (int i = 0; i < 3; i++) {
        matrix2.SetElement(i, 0, normalizedY[i]);
        matrix2.SetElement(i, 1, normalizedZ[i]);
        matrix2.SetElement(i, 2, normalizedX[i]);
      }
      vtkMatrix4x4 matrix3 = new vtkMatrix4x4();
      matrix3.Identity();
      for (int i = 0; i < 3; i++) {
        matrix3.SetElement(i, 0, normalizedZ[i]);
        matrix3.SetElement(i, 1, normalizedX[i]);
        matrix3.SetElement(i, 2, normalizedY[i]);
      }
      
      // Generate a start point
      double[] p = tipVertex.getCoords().toVector().toDoubleArray();
      double[] startPoint = p;

      // Apply the transforms
      vtkTransform transform1 = new vtkTransform();
      transform1.Translate(startPoint);
      transform1.Concatenate(matrix1);
      transform1.Scale(scale, scale, scale);
      vtkTransform transform2 = new vtkTransform();
      transform2.Translate(startPoint);
      transform2.Concatenate(matrix2);
      transform2.Scale(scale, scale, scale);
      vtkTransform transform3 = new vtkTransform();
      transform3.Translate(startPoint);
      transform3.Concatenate(matrix3);
      transform3.Scale(scale, scale, scale);
      
      // Create 3 arrows.
      // Transform the polydata
      vtkArrowSource normalVector = new vtkArrowSource();
      vtkTransformPolyDataFilter transformPD1 = new vtkTransformPolyDataFilter();
      transformPD1.SetTransform(transform1);
      transformPD1.SetInputConnection(normalVector.GetOutputPort());
      transformPD1.Update();
      vtkArrowSource tangentVector = new vtkArrowSource();
      vtkTransformPolyDataFilter transformPD2 = new vtkTransformPolyDataFilter();
      transformPD2.SetTransform(transform2);
      transformPD2.SetInputConnection(tangentVector.GetOutputPort());
      transformPD2.Update();
      vtkArrowSource conormalVector = new vtkArrowSource();
      vtkTransformPolyDataFilter transformPD3 = new vtkTransformPolyDataFilter();
      transformPD3.SetTransform(transform3);
      transformPD3.SetInputConnection(conormalVector.GetOutputPort());
      transformPD3.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper1 = new vtkPolyDataMapper();
      mapper1.SetInputData(transformPD1.GetOutput());
      vtkActor actor1 = new vtkActor();
      actor1.SetMapper(mapper1); 
      vtkPolyDataMapper mapper2 = new vtkPolyDataMapper();
      mapper2.SetInputData(transformPD2.GetOutput());
      vtkActor actor2 = new vtkActor();
      actor2.SetMapper(mapper2);
      vtkPolyDataMapper mapper3 = new vtkPolyDataMapper();
      mapper3.SetInputData(transformPD3.GetOutput());
      vtkActor actor3 = new vtkActor();
      actor3.SetMapper(mapper3);

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor1);
      renderer.AddActor(actor2);
      renderer.AddActor(actor3);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD1.GetOutput());
      appender.AddInputData(transformPD2.GetOutput());
      appender.AddInputData(transformPD3.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
  }
  
  /**
   * Writes the provided vertex points list to VTK file.
   * @param filename the VTK file name
   * @param pointsList the provided vertex points list
   */
  public void writeVertexPointToVtkFile(String filename, List<double[]> pointsList) {

    vtkPoints points = new vtkPoints();
    vtkCellArray vertices = new vtkCellArray();
    
    ListIterator<double[]> pointsIt = pointsList.listIterator();
    while (pointsIt.hasNext()) {
      // Generate a start point
      double[] startPoint = pointsIt.next();
      // Insert a point
      int id = points.InsertNextPoint(startPoint);
      vertices.InsertNextCell(1);
      vertices.InsertCellPoint(id);
    }
    vtkPolyData pointsPolydata  = new vtkPolyData();
    pointsPolydata.SetPoints(points);
    pointsPolydata.SetVerts(vertices);

    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);
    writer.SetInputData(pointsPolydata);
    writer.Update();
    writer.Write();
  }
  
  /**
   * Write the displacement jump vectors to VTK file.
   * @param filename the VTK file name
   * @param scale the scale to be applied
   */
  public void writeDisplacementJumpVectorToVtkFile(String filename, double scale) {

    vtkAppendPolyData appender = new vtkAppendPolyData();
    vtkPolyDataWriter writer = new vtkPolyDataWriter();
    writer.SetFileName(filename);

    // Create a renderer, render window, and interactor
    vtkRenderer renderer = new vtkRenderer();
    vtkRenderWindow renderWindow = new vtkRenderWindow();
    vtkRenderWindowInteractor renderWindowInteractor  = new vtkRenderWindowInteractor();

    for (int i = 0; i < this.displacementJumpList.size(); i++) {
      IVector dispJump = this.displacementJumpList.get(i);
      
      // Compute a basis
      // The Z axis is an arbitrary vector cross X
      vtkMath math = new vtkMath();
      double[] arbitrary = new double[3];
      arbitrary[0] = math.Random(-10,10);
      arbitrary[1] = math.Random(-10,10);
      arbitrary[2] = math.Random(-10,10);
      
      double norm = dispJump.norm();
      double[] n = dispJump.getVector();
      double[] normalizedX = n;
      math.Normalize(normalizedX);
      double[] normalizedZ = new double[3];
      math.Cross(normalizedX, arbitrary, normalizedZ);
      math.Normalize(normalizedZ);
      
      // The Y axis is Z cross X
      double[] normalizedY = new double[3];
      math.Cross(normalizedZ, normalizedX, normalizedY);

      // Create the direction cosine matrix
      vtkMatrix4x4 matrix = new vtkMatrix4x4();
      matrix.Identity();
      for (int j = 0; j < 3; j++) {
        matrix.SetElement(j, 0, normalizedX[j]);
        matrix.SetElement(j, 1, normalizedY[j]);
        matrix.SetElement(j, 2, normalizedZ[j]);
      }
      
      // Generate a start point
      double[] p = this.integrationPointsList.get(i).toVector().toDoubleArray();
      double[] startPoint = p;

      // Apply the transforms
      vtkTransform transform1 = new vtkTransform();
      transform1.Translate(startPoint);
      transform1.Concatenate(matrix);
      transform1.Scale(norm, norm, norm);
      
      // Create arrow.
      // Transform the polydata
      vtkArrowSource displacementVector = new vtkArrowSource();
      vtkTransformPolyDataFilter transformPD1 = new vtkTransformPolyDataFilter();
      transformPD1.SetTransform(transform1);
      transformPD1.SetInputConnection(displacementVector.GetOutputPort());
      transformPD1.Update();

      //Create a mapper and actor for the arrow
      vtkPolyDataMapper mapper1 = new vtkPolyDataMapper();
      mapper1.SetInputData(transformPD1.GetOutput());
      vtkActor actor1 = new vtkActor();
      actor1.SetMapper(mapper1); 

      // Adds actor to renderer, render window, and interactor
      renderer.AddActor(actor1);
      renderWindow.AddRenderer(renderer);
      renderWindowInteractor.SetRenderWindow(renderWindow);

      // Join actors  
      appender.AddInputData(transformPD1.GetOutput());
      appender.Update();

      // Add the actors to the scene
      writer.SetInputData(appender.GetOutput());
      writer.Update();
      writer.Write();
    }
    this.displacementJumpList.clear();
    this.integrationPointsList.clear();
  }

  /**
   * Returns the list of vertices located at the tip of this surface discontinuity.
   * @return the surfaceTip
   */
  public List<Vertex> getSurfaceTip() {
    return this.surfaceTip;
  }

  /**
   * Sets the list of vertices located at the tip of this surface discontinuity.
   * @param surfaceTip the surfaceTip to set
   */
  public void setSurfaceTip(List<Vertex> surfaceTip) {
    this.surfaceTip = surfaceTip;
  }

  /**
   * Returns the list of edges located at the tip of this surface discontinuity.
   * @return the surfaceTipEdges
   */
  public List<FacetEdge> getSurfaceTipEdges() {
    return surfaceTipEdges;
  }

  /**
   * Sets the list of edges located at the tip of this surface discontinuity.
   * @param surfaceTipEdges the surfaceTipEdges to set
   */
  public void setSurfaceTipEdges(List<FacetEdge> surfaceTipEdges) {
    this.surfaceTipEdges = surfaceTipEdges;
  }

  /**
   * Returns the provided List of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   * @return the provided List of the points used for DCM (Displacement Correlation Method) computations for each vertex located at the tip of this surface discontinuity.
   */
  public List<double[]> getVerticesDisplacementCorrelationMethodPoints() {
    return verticesDisplacementCorrelationMethodPoints;
  }
  
  /**
   * Sets the provided List of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   * @param verticesDisplacementCorrelationMethodPoints the provided List to set
   */
  public void setVerticesDisplacementCorrelationMethodPoints(List<double[]> verticesDisplacementCorrelationMethodPoints) {
    this.verticesDisplacementCorrelationMethodPoints = verticesDisplacementCorrelationMethodPoints;
  }

  /**
   * Adds the provided point to the list of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   * @param point The provided point to add
   */
  public void addVerticesDisplacementCorrelationMethodPoint(double[] point) {
    this.verticesDisplacementCorrelationMethodPoints.add(point);
  }
  
  /**
   * Clears the List of the points used for DCM (Displacement Correlation Method) computations for 
   * each vertex located at the tip of this surface discontinuity.
   */
  public void clearVerticesDisplacementCorrelationMethodPoints() {
    this.verticesDisplacementCorrelationMethodPoints.clear();
  }

  /**
   * Returns the coordinates of this surface discontinuity's tip vertices.
   * @return the coordinates of this surface discontinuity's tip vertices.
   */
  public List<double[]> getSurfaceTipVerticesCoords() {
    return surfaceTipVerticesCoords;
  }

  /**
   * Sets the coordinates of this surface discontinuity's tip vertices.
   * @param surfaceTipVerticesCoords the coordinates of this surface discontinuity's tip vertices to set
   */
  public void setSurfaceTipVerticesCoords(List<double[]> surfaceTipVerticesCoords) {
    this.surfaceTipVerticesCoords = surfaceTipVerticesCoords;
  }
  
  /**
   * Clears the list containing the coordinates of this surface discontinuity's tip vertices.
   */
  public void clearSurfaceTipVerticesCoords() {
    this.surfaceTipVerticesCoords.clear();
  }

  /**
   * Returns the list of DCM data, used for SIF computation, for each vertex belonging to the tip of this surface discontinuity.
   * @return the the list of DCM data, used for SIF computation, for each vertex belonging to the tip of this surface discontinuity
   */
  public Map<Integer, List<IPoint3d>> getDataPoints() {
    return dataPoints;
  }

  /**
   * Sets the list of DCM data, used for SIF computation, for each vertex belonging to the tip of this surface discontinuity.
   * @param dataPoints the dataPoints to set
   */
  public void setDataPoints(Map<Integer, List<IPoint3d>> dataPoints) {
    this.dataPoints = dataPoints;
  }
  
  /**
   * Adds DCM data, used for SIF computation, to the provided vertex belonging to the tip of this surface discontinuity.
   * @param vertexLabel the provided vertex label
   * @param dataPoint the DCM data point
   */
  public void addDataPoints(int vertexLabel, List<IPoint3d> dataPoint) {
    this.dataPoints.put(vertexLabel, dataPoint);
  }
  
  /**
   * Clears the list of DCM data, used for SIF computation, for each vertex belonging to the tip of this surface discontinuity.
   */
  public void clearDataPoints() {
    this.dataPoints.clear();
  }

  /**
   * Returns the list of the Stress Intensity Factors computed at the tip of this surface discontinuity.
   * @return the list of the Stress Intensity Factors computed at the tip of this surface discontinuity.
   */
  public Map<Vertex, double[]> getsIFsAtVertices() {
    return sIFsAtVertices;
  }
  
  /**
   * Clears the list of the Stress Intensity Factors computed at the tip of this surface discontinuity.
   */
  public void clearsIFsAtVertices() {
    sIFsAtVertices.clear();
  }

  /**
   * Option for using or discarding the elements enriched with branch functions on
   * DCM (Displacement Correlation Method) computations.
   * @return the discardBranchEnrichedElementsOnDCMComputations
   */
  public boolean isDiscardBranchEnrichedElementsOnDcmComputations() {
    return discardBranchEnrichedElementsOnDcmComputations;
  }

  /**
   * Option for using or discarding the elements enriched with branch functions on
   * DCM (Displacement Correlation Method) computations. The default value is false.
   * @param discardBranchEnrichedElementsOnDcmComputations the discardBranchEnrichedElementsOnDCMComputations to set
   */
  public void setDiscardBranchEnrichedElementsOnDcmComputations(boolean discardBranchEnrichedElementsOnDcmComputations) {
    this.discardBranchEnrichedElementsOnDcmComputations = discardBranchEnrichedElementsOnDcmComputations;
  }

  /**
   * Returns the 3D surface geometry of this surface discontinuity.
   * @return the surfaceGeometry
   */
  public Surface3d getSurfaceGeometry() {
    return surfaceGeometry;
  }

  /**
   * Sets the 3D surface geometry of this surface discontinuity.
   * @param surfaceGeometry the surfaceGeometry to set
   */
  public void setSurfaceGeometry(Surface3d surfaceGeometry) {
    this.surfaceGeometry = surfaceGeometry;
  }

  /**
   * Returns the path of the vtk file containing the initial surface discontinuity.
   * @return the initial surface discontinuity input file name
   */
  public String getInitialSurface() {
    return initialSurface;
  }
  
  /**
   * Sets the path of the vtk file containing the initial surface discontinuity.
   * @param initialSurface the initialSurface to set
   */
  public void setInitialSurface(String initialSurface) {
    this.initialSurface = initialSurface;
  }

  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation.
   * @param point The provided point on surface discontinuity.
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpAt(double[] point) {
    Element elm = this.getElementWhereDisplacementJumpOccurs(point);
    GFemElement element = (GFemElement) elm;
    
    double[] naturalCoords = element.getNaturalCoords(new IPoint3d(point)).getCoords();
    
    int pointIsAbove = 1;
    
    IMatrix shape = ((EnrichedShape3D) element.getShape()).getShapeFunction(naturalCoords, element, pointIsAbove);
    IMatrix n = element.getAnalysisModel().getStateVariablesOperator(null, shape, null);

    IVector variables = new IVector(n.getNumCol());
    IVector continuousVariables = new IVector(variables.getSize());
    IVector discontinuousVariables = new IVector(variables.getSize());
    continuousVariables.zero();
    discontinuousVariables.zero();
    int cont = 0;
    for (int i = 0; i < element.getIncidence().size(); i++) {
      for (int j = 0; j < element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
        variables.addElement(cont, element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        String dofLabel = element.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
        if (dofLabel.startsWith("D") || dofLabel.startsWith("Poly")) {
          continuousVariables.addElement(cont, element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        } else if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
          discontinuousVariables.addElement(cont, element.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        }
        cont++;
      }
    }

    //IVector displacement = n.mul(variables);
    //IVector continuousDisplacement = n.mul(continuousVariables);
    IVector discontinuousDisplacement = n.mul(discontinuousVariables);
    
    /*System.out.println("///////////////////////////////////////////////////////////////////////////////////////// ");
    System.out.println("===> Total displacement at point " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + displacement.toString());
    System.out.println("Continuous part of displacement at " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + continuousDisplacement.toString());
    System.out.println("Discontinuous part of displacement at " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + discontinuousDisplacement.toString());
    System.out.println("======> The displacement jump at " + point[0] + " "+ point[1] + " " + point[2] + " " + " = " + discontinuousDisplacement.toString());
    System.out.println("======> The point is above crack " + " = " + pointIsAbove);
    System.out.println("///////////////////////////////////////////////////////////////////////////////////////// ");*/
    
    return discontinuousDisplacement;
  }
  
  /**
   * Computes the global displacement jump vector at provided point on surface discontinuity using the GXFEM approximation.
   * The displacement jump is computed as the enriched part of displacement approximation.
   * @param point The provided point on surface discontinuity.
   * @param element The element that contains the provided point
   * @return The displacement jump vector at provided point.
   */
  public IVector getGlobalDisplacementJumpOnSurfaceDiscontinuity(double[] point, Element element) {
    if (element == null) {
      element = this.getElementWhereDisplacementJumpOccurs(point);
    }
    GFemElement elm = (GFemElement) element;
    double[] naturalCoords = elm.getNaturalCoords(new IPoint3d(point)).getCoords();
    int pointIsAbove = 1;
    IMatrix shape = ((EnrichedShape3D) element.getShape()).getShapeFunction(naturalCoords, element, pointIsAbove);
    IMatrix n = elm.getAnalysisModel().getStateVariablesOperator(null, shape, null);
    IVector variables = new IVector(n.getNumCol());
    IVector continuousVariables = new IVector(variables.getSize());
    IVector discontinuousVariables = new IVector(variables.getSize());
    continuousVariables.zero();
    discontinuousVariables.zero();
    int cont = 0;
    for (int i = 0; i < elm.getIncidence().size(); i++) {
      for (int j = 0; j < elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {
        variables.addElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        String dofLabel = elm.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS).getStringPointValue(j);
        if (dofLabel.startsWith("D") || dofLabel.startsWith("Poly")) {
          continuousVariables.addElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        } else if (dofLabel.startsWith("Branch") || dofLabel.startsWith("Sign")) {
          discontinuousVariables.addElement(cont, elm.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
        }
        cont++;
      }
    }

    /*IVector displacement = n.mul(variables);
    IVector continuousDisplacement = n.mul(continuousVariables);*/
    IVector discontinuousDisplacement = n.mul(discontinuousVariables);
    
    /*System.out.println("///////////////////////////////////////////////////////////////////////////////////////// ");
    System.out.println("===> Total displacement at point " + point[0] + " " + point[1] + " " + point[2] + " " + " = " + displacement.toString());
    System.out.println("Continuous part of displacement at " + point[0] + " " + point[1] + " " + point[2] + " " + " = " + continuousDisplacement.toString());
    System.out.println("Discontinuous part of displacement at " + point[0] + " " + point[1] + " " + point[2] + " " + " = " + discontinuousDisplacement.toString());
    System.out.println("======> The displacement jump at " + point[0] + " " + point[1] + " " + point[2] + " " + " = " + discontinuousDisplacement.toString());
    //System.out.println("======> The point is above crack " + " = " + pointIsAbove);
    System.out.println("///////////////////////////////////////////////////////////////////////////////////////// ");*/
    
    return discontinuousDisplacement;
  }

  /**
   * Returns the element where the displacement jump occurs.
   * @param point The provided point inside element where the displacement jump occurs.
   * @return The element where the displacement jump occurs.
   */
  public Element getElementWhereDisplacementJumpOccurs(double[] point) {
    Element solutionElement = null;
    List<Element> potentialElements = new ArrayList<Element>();
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      List<Element> neighbors = this.getNeighborsOf(elm);
      potentialElements.addAll(neighbors);
      potentialElements.add(elm);
    }
    Set<Element> hs = new HashSet<Element>();
    hs.addAll(potentialElements);
    potentialElements.clear();
    potentialElements.addAll(hs);
    
    ListIterator<Element> potElms = potentialElements.listIterator();
    boolean stop = false;
    while (potElms.hasNext() && !stop) {
      Element elm = potElms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        int separated = (int) elm.getElementValues("mTetrahedronIsSeparated");
        int partSeparated = (int) elm.getElementValues("mTetrahedronIsPartiallySeparated");
        if (separated == 1 || partSeparated == 1) {
          solutionElement = elm;
          stop = true;
        } 
      }
    }
    return solutionElement;
  }
  
  
  
  /**
   * Returns the list of neighbors of provided element.
   * @param elm The provided element.
   * @return the List of neighbors of provided element.
   */
  public List<Element> getNeighborsOf(Element elm) {
    List<Element> neighbors = new ArrayList<Element>();
    ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next().getNode();
      @SuppressWarnings("unchecked")
      List<Element> elmsList = ((List<Element>) node.getNodeValues().get("ELEMENTS_I_BELONG_TO"));
      ListIterator<Element> elms = elmsList.listIterator();
      while (elms.hasNext()) {
        Element elmNeighbor = elms.next();
        if (!neighbors.contains(elmNeighbor)) {
          neighbors.add(elmNeighbor);
        }
      }
    }
    if (neighbors.contains(elm)) {
      neighbors.remove(elm);
    }
    return neighbors;
  }
  
  /**
   * Test if the provided point is inside the provided tetrahedron.
   * @param point The provided point.
   * @param tetrahedron The provided tetrahedron.
   * @return True if the provided point is inside the provided tetrahedron and false if it isn't.
   */
  public boolean isInsideTetrahedron(double[] point, Element tetrahedron) {
    IMatrix jacobyMatrix = tetrahedron.getCartesianNodalCoordsMatrix();
    IVector vector = new IVector(4);
    vector.setAllElements(1.0); 
    IMatrix columnMatrix = new IMatrix(4, 1);
    columnMatrix.setColumn(0, vector);
    jacobyMatrix.followedByAtLeft(columnMatrix); 
    double j = jacobyMatrix.determinantLu();
    
    double x1 = tetrahedron.getIncidence().get(0).getNode().getX();
    double y1 = tetrahedron.getIncidence().get(0).getNode().getY();
    double z1 = tetrahedron.getIncidence().get(0).getNode().getZ();
    
    double x2 = tetrahedron.getIncidence().get(1).getNode().getX();
    double y2 = tetrahedron.getIncidence().get(1).getNode().getY();
    double z2 = tetrahedron.getIncidence().get(1).getNode().getZ();
    
    double x3 = tetrahedron.getIncidence().get(2).getNode().getX();
    double y3 = tetrahedron.getIncidence().get(2).getNode().getY();
    double z3 = tetrahedron.getIncidence().get(2).getNode().getZ();
    
    double x4 = tetrahedron.getIncidence().get(3).getNode().getX();
    double y4 = tetrahedron.getIncidence().get(3).getNode().getY();
    double z4 = tetrahedron.getIncidence().get(3).getNode().getZ();
    
    double[][] a1A = {{x2, y2, z2}, {x3, y3, z3}, {x4, y4, z4}};
    IMatrix a1M = new IMatrix(a1A);
    double a1 = (1 / j) * a1M.determinantLu();
    
    double[][] a2A = {{x1, y1, z1}, {x3, y3, z3}, {x4, y4, z4}};
    IMatrix a2M = new IMatrix(a2A);
    double a2 = (-1 / j) * a2M.determinantLu();
    
    double[][] a3A = {{x1, y1, z1}, {x2, y2, z2}, {x4, y4, z4}};
    IMatrix a3M = new IMatrix(a3A);
    double a3 = (1 / j) * a3M.determinantLu();
    
    double[][] a4A = {{x1, y1, z1}, {x2, y2, z2}, {x3, y3, z3}};
    IMatrix a4M = new IMatrix(a4A);
    double a4 = (-1 / j) * a4M.determinantLu();
    
    double[][] b1A = {{1, y2, z2}, {1, y3, z3}, {1, y4, z4}};
    IMatrix b1M = new IMatrix(b1A);
    double b1 = (-1 / j) * b1M.determinantLu();
    
    double[][] b2A = {{1, y1, z1}, {1, y3, z3}, {1, y4, z4}};
    IMatrix b2M = new IMatrix(b2A);
    double b2 = (1 / j) * b2M.determinantLu();
    
    double[][] b3A = {{1, y1, z1}, {1, y2, z2}, {1, y4, z4}};
    IMatrix b3M = new IMatrix(b3A);
    double b3 = (-1 / j) * b3M.determinantLu();
    
    double[][] b4A = {{1, y1, z1}, {1, y2, z2}, {1, y3, z3}};
    IMatrix b4M = new IMatrix(b4A);
    double b4 = (1 / j) * b4M.determinantLu();
    
    double[][] c1A = {{1, x2, z2}, {1, x3, z3}, {1, x4, z4}};
    IMatrix c1M = new IMatrix(c1A);
    double c1 = (1 / j) * c1M.determinantLu();
    
    double[][] c2A = {{1, x1, z1}, {1, x3, z3}, {1, x4, z4}};
    IMatrix c2M = new IMatrix(c2A);
    double c2 = (-1 / j) * c2M.determinantLu();
    
    double[][] c3A = {{1, x1, z1}, {1, x2, z2}, {1, x4, z4}};
    IMatrix c3M = new IMatrix(c3A);
    double c3 = (1 / j) * c3M.determinantLu();
    
    double[][] c4A = {{1, x1, z1}, {1, x2, z2}, {1, x3, z3}};
    IMatrix c4M = new IMatrix(c4A);
    double c4 = (-1 / j) * c4M.determinantLu();
    
    double[][] d1A = {{1, x2, y2}, {1, x3, y3}, {1, x4, y4}};
    IMatrix d1M = new IMatrix(d1A);
    double d1 = (-1 / j) * d1M.determinantLu();
    
    double[][] d2A = {{1, x1, y1}, {1, x3, y3}, {1, x4, y4}};
    IMatrix d2M = new IMatrix(d2A);
    double d2 = (1 / j) * d2M.determinantLu();
    
    double[][] d3A = {{1, x1, y1}, {1, x2, y2}, {1, x4, y4}};
    IMatrix d3M = new IMatrix(d3A);
    double d3 = (-1 / j) * d3M.determinantLu();
    
    double[][] d4A = {{1, x1, y1}, {1, x2, y2}, {1, x3, y3}};
    IMatrix d4M = new IMatrix(d4A);
    double d4 = (1 / j) * d4M.determinantLu();
    
    double x = point[0];
    double y = point[1];
    double z = point[2];
    
    double a = a1 + (b1 * x) + (c1 * y) + (d1 * z); 
    double b = a2 + (b2 * x) + (c2 * y) + (d2 * z);
    double c = a3 + (b3 * x) + (c3 * y) + (d3 * z);
    double d = a4 + (b4 * x) + (c4 * y) + (d4 * z);
    
    boolean isInside = false;
    
    if ((a >= 0 && a <= 1) && (b >= 0 && b <= 1) && (c >= 0 && c <= 1) && (d >= 0 && d <= 1)) {
      isInside = true;
    }
    
    return isInside;
  }
  
  /**
   * Test if the provided point is on the provided tetrahedron boundaries.
   * @param point The provided point.
   * @param tetrahedron The provided tetrahedron.
   * @return True if the provided point is on the provided tetrahedron boundaries and false if it isn't.
   */
  public boolean isOnTetrahedronBoundaries(double[] point, Element tetrahedron) {
    
    IPoint3d vCoords1 = tetrahedron.getIncidence().get(0).getNode().getPoint();
    Vertex vtx1 = new Vertex();
    vtx1.setLabel(0);
    vtx1.setCoords(vCoords1);
    
    IPoint3d vCoords2 = tetrahedron.getIncidence().get(1).getNode().getPoint();
    Vertex vtx2 = new Vertex();
    vtx2.setLabel(1);
    vtx2.setCoords(vCoords2);
    
    IPoint3d vCoords3 = tetrahedron.getIncidence().get(2).getNode().getPoint();
    Vertex vtx3 = new Vertex();
    vtx3.setLabel(2);
    vtx3.setCoords(vCoords3);
    
    IPoint3d vCoords4 = tetrahedron.getIncidence().get(3).getNode().getPoint();
    Vertex vtx4 = new Vertex();
    vtx4.setLabel(3);
    vtx4.setCoords(vCoords4);
    
    Facet facet1 = new Facet();
    facet1.setLabel(0);
    facet1.addVertex(vtx1);
    facet1.addVertex(vtx2);
    facet1.addVertex(vtx3);
    FacetEdge edge12 = new FacetEdge();
    edge12.addVertex(vtx1);
    edge12.addVertex(vtx2);
    FacetEdge edge23 = new FacetEdge();
    edge23.addVertex(vtx2);
    edge23.addVertex(vtx3);
    FacetEdge edge31 = new FacetEdge();
    edge31.addVertex(vtx3);
    edge31.addVertex(vtx1);
    facet1.addEdge(edge12);
    facet1.addEdge(edge23);
    facet1.addEdge(edge31);
    
    Facet facet2 = new Facet();
    facet2.setLabel(1);
    facet2.addVertex(vtx3);
    facet2.addVertex(vtx1);
    facet2.addVertex(vtx4);
    FacetEdge edge14 = new FacetEdge();
    edge14.addVertex(vtx1);
    edge14.addVertex(vtx4);
    FacetEdge edge43 = new FacetEdge();
    edge43.addVertex(vtx4);
    edge43.addVertex(vtx3);
    facet2.addEdge(edge31);
    facet2.addEdge(edge14);
    facet2.addEdge(edge43);
    
    Facet facet3 = new Facet();
    facet3.setLabel(2);
    facet3.addVertex(vtx1);
    facet3.addVertex(vtx2);
    facet3.addVertex(vtx4);
    FacetEdge edge24 = new FacetEdge();
    edge24.addVertex(vtx2);
    edge24.addVertex(vtx4);
    FacetEdge edge41 = new FacetEdge();
    edge41.addVertex(vtx4);
    edge41.addVertex(vtx1);
    facet3.addEdge(edge12);
    facet3.addEdge(edge24);
    facet3.addEdge(edge41);
    
    Facet facet4 = new Facet();
    facet4.setLabel(3);
    facet4.addVertex(vtx2);
    facet4.addVertex(vtx3);
    facet4.addVertex(vtx4);
    FacetEdge edge34 = new FacetEdge();
    edge34.addVertex(vtx3);
    edge34.addVertex(vtx4);
    FacetEdge edge42 = new FacetEdge();
    edge42.addVertex(vtx4);
    edge42.addVertex(vtx2);
    facet4.addEdge(edge23);
    facet4.addEdge(edge34);
    facet4.addEdge(edge42);
    
    boolean result = false;
    if (facet1.pointLiesInsideMe(point) || facet2.pointLiesInsideMe(point) 
        || facet3.pointLiesInsideMe(point) || facet4.pointLiesInsideMe(point)) {
      result = true;
    }
    
    //
    Element elm = tetrahedron;
    Point_3 currentPoint = new Point_3(point[0], point[1], point[2]);
    if (elm.getIncidence().size() == 4) {
      Point_3 p = new Point_3(elm.getIncidence().get(0).getX(), elm.getIncidence().get(0).getY(), elm.getIncidence().get(0).getZ());
      Point_3 q = new Point_3(elm.getIncidence().get(1).getX(), elm.getIncidence().get(1).getY(), elm.getIncidence().get(1).getZ());
      Point_3 r = new Point_3(elm.getIncidence().get(2).getX(), elm.getIncidence().get(2).getY(), elm.getIncidence().get(2).getZ());
      Point_3 s = new Point_3(elm.getIncidence().get(3).getX(), elm.getIncidence().get(3).getY(), elm.getIncidence().get(3).getZ());

      Polyhedron_3 tetra = new Polyhedron_3() ;
      tetra.make_tetrahedron(p, q, r, s);
      // constructs AABB tree
      Iterator<Polyhedron_3_Facet_handle> tetrahedronFacetsIt = tetra.facets();
      CGAL.AABB_tree.AABB_tree_Polyhedron_3_Facet_handle tree = new AABB_tree_Polyhedron_3_Facet_handle(tetrahedronFacetsIt);
      double tolerance = 1.0e-8;
      if (tree.squared_distance(currentPoint) <= tolerance && isInsideTetrahedron(point, elm)) {
        result = true;
      }
    }
    //
    return result;
  }
  
  /**
   * Test if the provided point is inside this surface discontinuity.
   * @param point The provided point.
   * @return True if the provided point is inside this surface discontinuity and false if it isn't.
   */
  public boolean pointLiesInsideMe(double[] point) {
    boolean result = false;
    ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
    while (facets.hasNext() && !result) {
      Facet facet = facets.next();
      if (facet.pointLiesInsideMe(point)) {
        result = true;
      }
    }
    return result;
  }
  
  /**
   * Test if the provided point is inside the dominion (tetrahedral mesh).
   * @param point The provided point.
   * @return True if the provided point is inside the dominion (tetrahedral mesh) and false if it isn't.
   */
  public boolean pointLiesInsideDominion(double[] point) {
    boolean result = false;
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext() && !result) {
      Element elm = elms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        result = true;
      }
    }
    return result;
  }
  
  /**
   * Test if the provided point is inside the dominion boundaries (tetrahedral mesh).
   * @param point The provided point.
   * @return True if the provided point is inside the dominion boundaries (tetrahedral mesh) and false if it isn't.
   */
  public boolean pointLiesInsideDominionBoundaries(double[] point) {
    boolean result = false;
    ListIterator<Element> elms = this.elements.listIterator();
    while (elms.hasNext() && !result) {
      Element elm = elms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        result = true;
      }
    }
    return result;
  }
  
  /**
   * Returns the element of the solid mesh that owns the provided point.
   * @param point The provided point.
   * @return The element of the solid mesh that owns the provided point.
   */
  public Element getElementThatOwnsPoint(double[] point) {
    Element element = null;
    boolean findElement = false;
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext() && !findElement) {
      Element elm = elms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
        findElement = true;
        element = elm;
      }
    }
    if (!findElement || element == null) {
      ListIterator<Element> elements = this.elements.listIterator();
      while (elements.hasNext() && !findElement) {
        Element elm = elements.next();
        if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm)) {
          findElement = true;
          element = elm;
        }
      }
    }
    return element;
  }
  
  /**
   * Returns the element(s) of the solid mesh that owns the provided point.
   * @param point The provided point.
   * @return The element(s) of the solid mesh that owns the provided point.
   */
  public List<Element> getElementsThatOwnsPoint(double[] point) {
    List<Element> elementList = new ArrayList<Element>();
    ListIterator<Element> elms = this.elemDiscontinuity.listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm) && !elementList.contains(elm)) {
        elementList.add(elm);
      }
    }
    if (elementList.isEmpty()) {
      ListIterator<Element> elements = this.elements.listIterator();
      while (elements.hasNext()) {
        Element elm = elements.next();
        if (this.isInsideTetrahedron(point, elm) || this.isOnTetrahedronBoundaries(point, elm) && !elementList.contains(elm)) {
          elementList.add(elm);
        }
      }
    }
    return elementList;
  }
  
  /**
   * Test if the provided point is inside any facet that belongs to this surface discontinuity
   * and returns the facet that contains the provided point.
   * @param point the provided point.
   * @return the facet that contains the provided point.
   */
  public Facet getFacetThatContainsPoint(double[] point) {
    Facet result = null;
    ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
    while (facets.hasNext() && result == null) {
      Facet facet = facets.next();
      if (facet.pointLiesInsideMe(point)) {
        result = facet;
      }
    }
    return result;
  }
  
  /**
   * Test if the provided point is inside any facet that belongs to provided list of facets
   * and returns the facets that contains the provided point.
   * @param facetsList the provided list of facets
   * @param point the provided point
   * @return the facets that contains the provided point.
   */
  public List<Facet> getFacetsThatContainsPoint(List<Facet> facetsList, double[] point) {
    List<Facet> result = new ArrayList<Facet>();
    ListIterator<Facet> facets = facetsList.listIterator();
    while (facets.hasNext()) {
      Facet facet = facets.next();
      if (facet.pointLiesInsideMe(point)) {
        result.add(facet);
      }
    }
    return result;
  }
  
  /**
   * Computes the Stress Intensity Factors at the tip of this Surface Discontinuity.
   * @return the Stress Intensity Factors computed at the tip of this Surface Discontinuity
   */
  public List<Double[]> computeSiFsAtSurfaceTip() {
    List<Double[]> sIFsAtVertices = new ArrayList<Double[]>();
    DisplacementCorrelationMethod dcm = new DisplacementCorrelationMethod();
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double longitudinalElasticityModulus = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double transverseElasticityModulus = (longitudinalElasticityModulus) / (2.0 * (1.0 + nu));
    dcm.setG(transverseElasticityModulus);
    dcm.setKapa(kapa);
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      ListIterator<Facet> myFacets = vertex.getFacetsIbelongTo().listIterator();
      double sumLength = 0;
      while (myFacets.hasNext()) {
        Facet facet = myFacets.next();
        sumLength = sumLength + Math.sqrt(facet.getMyArea());
      }
      double length = sumLength / vertex.getFacetsIbelongTo().size();
      IVector pt = vertex.getCoords().toVector();
      double ra = 0.3 * length;
      double rb = 2.0 * ra;
      dcm.setRa(ra);
      dcm.setRb(rb);
      IVector pa = vertex.getConormalVector().scaleVector(-ra);
      IVector pb = vertex.getConormalVector().scaleVector(-rb);
      double[] pga = pt.add2(pa).toDoubleArray();
      IVector globalDispJumpRa = this.getGlobalDisplacementJumpAt(pga);
      double[] pgb = pt.add2(pb).toDoubleArray();
      IVector globalDispJumpRb = this.getGlobalDisplacementJumpAt(pgb);
      
      IMatrix rotation = new IMatrix(3, 3);
      rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
      rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
      rotation.setRow(2, vertex.getTangentVector().toDoubleArray());
      
      IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
      IVector localDispJumpRb = rotation.mul(globalDispJumpRb);
      
      dcm.setU1ra(localDispJumpRa.getElement(0)); 
      dcm.setU2ra(localDispJumpRa.getElement(1));
      dcm.setU3ra(localDispJumpRa.getElement(2));
      
      dcm.setU1rb(localDispJumpRb.getElement(0)); 
      dcm.setU2rb(localDispJumpRb.getElement(1));
      dcm.setU3rb(localDispJumpRb.getElement(2));
      
      double k1 = dcm.getK1();
      double k2 = dcm.getK2();
      double k3 = dcm.getK3();
      
      Double[] sIFs = new Double[3];
      sIFs[0] = k1;
      sIFs[1] = k2;
      sIFs[2] = k3;
      sIFsAtVertices.add(sIFs);
    }
    return sIFsAtVertices;
  }
  
  /**
   * Computes the Stress Intensity Factors (SIFs) at each vertex located at this surface discontinuity tip. 
   */
  public void computeLinearLeastSquareSiFsAtNonPlanarSurfaceTip() {
    double nu = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.POISSON);
    double longitudinalElasticityModulus = this.elemDiscontinuity.get(0).getDegenerations().get(0).getMaterial().getMaterialValues(Material.ELASTICITY);
    double kapa = 3.0 - (4.0 * nu);
    double transverseElasticityModulus = (longitudinalElasticityModulus) / (2.0 * (1.0 + nu));
    IVector n1 = null;
    boolean n1IsFixed = false;
    if (this.globalCrackFrontTangentVector != null && this.globalCrackFrontTangentVector.length == 3) {
      n1 = new IVector(3);
      n1.setElement(0, this.globalCrackFrontTangentVector[0]);
      n1.setElement(1, this.globalCrackFrontTangentVector[1]);
      n1.setElement(2, this.globalCrackFrontTangentVector[2]);
      n1IsFixed = true;
    }
    ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if ((vertex.isInsideBoundaries() && !vertex.isOnBoundary()) || (vertex.isOnBoundary() && this.nStep == 0)) {
        ListIterator<Facet> facets = this.getSurfaceGeometry().getMyFacets().listIterator();
        while (facets.hasNext()) {
          Facet facet = facets.next();
          
          // Finds the intersection between two planes
          // Normal vector of plane 1: the tangent vector of vertex
          if (!n1IsFixed) {
            n1 = vertex.getTangentVector();
          }
          // Point on the plane 1: the vertex coordinates
          IPoint3d p1 = vertex.getCoords();
          // Creates a list of near intersection points between planes 1 and 2
          List<IPoint3d> nearIntersectionPoints = new ArrayList<IPoint3d>();
          ListIterator<FacetEdge> myEdges = facet.getMyEdges().listIterator();
          while (myEdges.hasNext()) {
            FacetEdge edge = myEdges.next();
            nearIntersectionPoints.addAll(edge.getAlignedPointsOnMe(5));
          }
          // Creates a list of points located inside of the current facet and on the intersection of planes 1 and 2
          ListIterator<IPoint3d> nearIntersectionPointsListIterator = nearIntersectionPoints.listIterator();
          while (nearIntersectionPointsListIterator.hasNext()) {
            IPoint3d nearPoint = nearIntersectionPointsListIterator.next();
            IPoint3d intersectionPoint = this.pointOnIntersectionOfTwoPlanes(p1, n1, facet, nearPoint);
            if (intersectionPoint != null) {
              vertex.addDcmPoints(intersectionPoint);
            }
          }
        } 
      }
    }
    int nVerticesForDCMComputation = 0;
    int nVerticesWithZeroDCMPoints = 0;
    List<Vertex> listOfVerticesWithNegativeSIF = new ArrayList<Vertex>();
    vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      if ((vertex.isInsideBoundaries() && !vertex.isOnBoundary()) || (vertex.isOnBoundary() && this.nStep == 0)) {
        nVerticesForDCMComputation++;
        DisplacementCorrelationMethodLinearLeastSquare dcm = new DisplacementCorrelationMethodLinearLeastSquare();
        dcm.setG(transverseElasticityModulus);
        dcm.setKapa(kapa);
        List<Double> raList = new ArrayList<Double>();
        Map<Double, IPoint3d> map = new HashMap<Double, IPoint3d>();
        List<IPoint3d> dataPoints = new ArrayList<IPoint3d>();
        IPoint3d p1 = vertex.getCoords();
        ListIterator<IPoint3d> dcmPoints = vertex.getDcmPoints().listIterator();
        while (dcmPoints.hasNext()) {
          IPoint3d dcmPoint = dcmPoints.next();
          double ra = p1.distance(dcmPoint);
          Double rA = Double.valueOf(ra); 
          raList.add(rA);
          map.put(rA, dcmPoint);
        }
        Set<Double> hs2 = new HashSet<Double>();
        hs2.addAll(raList);
        raList.clear();
        raList.addAll(hs2);
        Collections.sort(raList);
        if (raList.contains(Double.valueOf(0))) {
          raList.remove(0);
        }
        
        ListIterator<Double> raListIterator = raList.listIterator();
        List<Double> raListOnlySignEnriched = new ArrayList<Double>();
        List<Double> raListBranchEnrichedAndBlending = new ArrayList<Double>();
        while (raListIterator.hasNext()) {
          double ra = raListIterator.next();
          IPoint3d ptG = map.get(ra);
          double[] pga = ptG.getCoords();
          if (this.pointLiesInsideDominion(pga) && this.pointLiesInsideMe(pga)) {
            Element currentElmThatHasPga = this.getElementThatOwnsPoint(pga);
            boolean elmIsOnlySignEnriched = (Boolean) currentElmThatHasPga.getElementValues().get("ONLY_SIGN_ENRICHED");
            if (elmIsOnlySignEnriched) {
              raListOnlySignEnriched.add(ra);
            } else if (!elmIsOnlySignEnriched) {
              raListBranchEnrichedAndBlending.add(ra);
            }
          } 
        }
        List<Double> raTotalList = new ArrayList<Double>();
        if (this.isDiscardBranchEnrichedElementsOnDcmComputations() && raListOnlySignEnriched.size() >= 2) {
          raTotalList.addAll(raListOnlySignEnriched);
        } else {
          raTotalList.addAll(raListBranchEnrichedAndBlending);
          if (!raListOnlySignEnriched.isEmpty()) {
            raTotalList.addAll(raListOnlySignEnriched);
          }
        }
        double raInit = 0;
        double raFinal = Double.POSITIVE_INFINITY;
        //System.out.println("Number of DCM points in only sign enriched list : " + raListOnlySignEnriched.size());
        double surfaceLength = raList.get(raList.size() - 1);
        raInit = 0.67 * surfaceLength;
        raFinal = 0.99 * surfaceLength;
        ListIterator<Double> raTotalListIterator = raTotalList.listIterator();
        while (raTotalListIterator.hasNext()) {
          double raTotal = raTotalListIterator.next();
          if (raTotal >= raInit && raTotal <= raFinal) {
            IPoint3d ptG = map.get(raTotal);
            double[] pga = ptG.getCoords();
            dcm.addR(raTotal);
            this.addVerticesDisplacementCorrelationMethodPoint(pga); 
            Element currentElmThatHasPga = this.getElementThatOwnsPoint(pga);
            // test - 25/12/2020 - begin
            //IVector globalDispJumpRa = this.getGlobalDisplacementJumpOnSurfaceDiscontinuity(pga, currentElmThatHasPga);
            GFemElement elm = (GFemElement) currentElmThatHasPga;
            double[] naturalCoords = elm.getNaturalCoords(new IPoint3d(pga)).getCoords();
            IVector globalDispJumpRa;
            if (this.isCohesiveCrack()) {
              globalDispJumpRa = elm.getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuityForSIFsComputation(new IPoint3d(naturalCoords), raTotal, (int)this.getPhiCCWAboveFactor());
            } else {
              globalDispJumpRa = elm.getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(new IPoint3d(naturalCoords), raTotal, (int)this.getPhiCCWAboveFactor());
            }
            
            //IVector globalDispJumpRa1 = elm.getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuityForSIFsComputation(new IPoint3d(naturalCoords), raTotal, (int)this.getPhiCCWAboveFactor());
            //IVector globalDispJumpRa2 = elm.getGlobalDisplacementJumpOnCohesiveSurfaceDiscontinuity(new IPoint3d(naturalCoords), raTotal, (int)this.getPhiCCWAboveFactor());
            
            // test - 25/12/2020 - end
            Facet currentFacet = getFacetThatContainsPoint(pga);
            IVector currentFacetNormalVector = null;
            if (currentFacet != null) {
              currentFacetNormalVector = currentFacet.getNormalVector();
            } else {
              currentFacetNormalVector = vertex.getNormalVector();
            }
            if (globalDispJumpRa.dot(currentFacetNormalVector) < 0) {
              globalDispJumpRa.scale(-1.0);
              //System.out.println("======> The displacement jump at " + pga[0] + " " + pga[1] + " " + pga[2] + " " + " = " + globalDispJumpRa.toString() + " is opposed to normal direction and was multiplied by -1");
            }
            
            /*
             * if (globalDispJumpRa1.dot(currentFacetNormalVector) < 0) {
             * System.out.println("======> The displacement jump 1 at " + pga[0]
             * + " " + pga[1] + " " + pga[2] + " " + " = " +
             * globalDispJumpRa1.toString() +
             * " is opposed to normal direction"); } if
             * (globalDispJumpRa2.dot(currentFacetNormalVector) < 0) {
             * System.out.println("======> The displacement jump 2 at " + pga[0]
             * + " " + pga[1] + " " + pga[2] + " " + " = " +
             * globalDispJumpRa2.toString() +
             * " is opposed to normal direction"); }
             */
            
            IMatrix rotation = new IMatrix(3, 3);
            rotation.setRow(0, vertex.getConormalVector().toDoubleArray());
            rotation.setRow(1, vertex.getNormalVector().toDoubleArray());
            rotation.setRow(2, vertex.getTangentVector().toDoubleArray());
            IVector localDispJumpRa = rotation.mul(globalDispJumpRa);
            dcm.addU1r(localDispJumpRa.getElement(0));
            dcm.addU2r(localDispJumpRa.getElement(1));
            dcm.addU3r(localDispJumpRa.getElement(2));
            double y = Math.sqrt((2.0 * Math.PI) / raTotal) * ((transverseElasticityModulus) / (kapa + 1.0)) * localDispJumpRa.getElement(1);
            double x = raTotal;
            IPoint3d dataPoint = new IPoint3d();
            dataPoint.setX(x);
            dataPoint.setY(y);
            dataPoints.add(dataPoint);
          }
        } 
        if (!dataPoints.isEmpty()) {
          this.addDataPoints(Integer.valueOf(vertex.getLabel()), dataPoints);
        } else {
          System.out.println("Vertex " + vertex.getLabel() + " has no DCM points");
          nVerticesWithZeroDCMPoints++;
        }
        dcm.computeSiFs();
        double k1 = dcm.getK1();
        double k2 = dcm.getK2();
        double k3 = dcm.getK3();
        double[] sIFs = new double[3];
        sIFs[0] = k1;
        sIFs[1] = k2;
        sIFs[2] = k3;
        sIFsAtVertices.put(vertex, sIFs);
        vertex.clearDcmPoints();
        if (sIFs[0] < 0) {
          listOfVerticesWithNegativeSIF.add(vertex);
        }
      } else {
        double[] sIFs = new double[3];
        sIFs[0] = 0;
        sIFs[1] = 0;
        sIFs[2] = 0;
        sIFsAtVertices.put(vertex, sIFs);
      }
    }
    
    // if vertices has no DCM points, changes the method used for crack direction computation from SIFs to averaged stresses
    if (nVerticesWithZeroDCMPoints > 0 && nVerticesWithZeroDCMPoints > 0.5 * nVerticesForDCMComputation) {
      this.computeCrackDirectionUsingSiFs = false;
      System.out.println("Very few DCM points: the crack direction will be computed WITH averaged stresses");
    }
    
    // if a vertex has a negative SIF0, computes the averaged SIF0 and applies to it
    double totalSIF0 = 0;
    double totalSIF1 = 0;
    double totalSIF2 = 0;
    double averagedSIF0 = 0;
    double averagedSIF1 = 0;
    double averagedSIF2 = 0;
    int nOfVertices = 0;
    if (!listOfVerticesWithNegativeSIF.isEmpty()) {
      vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex currentTipVertex = vertices.next();
        if ((currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) || (currentTipVertex.isOnBoundary() && this.nStep == 0)) {
          if (!listOfVerticesWithNegativeSIF.contains(currentTipVertex)) {
            double[] sIFsAtVertex = sIFsAtVertices.get(currentTipVertex);
            double sIF0 = sIFsAtVertex[0];
            double sIF1 = sIFsAtVertex[1];
            double sIF2 = sIFsAtVertex[2];
            totalSIF0 += sIF0;
            totalSIF1 += sIF1;
            totalSIF2 += sIF2;
            nOfVertices++;
          }
        }
      }
      averagedSIF0 = totalSIF0 / nOfVertices;
      averagedSIF1 = totalSIF1 / nOfVertices;
      averagedSIF2 = totalSIF2 / nOfVertices;
      ListIterator<Vertex> verticesWithNegativeSIF = listOfVerticesWithNegativeSIF.listIterator();
      while (verticesWithNegativeSIF.hasNext()) {
        Vertex verticeWithNegativeSIF = verticesWithNegativeSIF.next();
        double[] sIFs = new double[3];
        sIFs[0] = averagedSIF0;
        sIFs[1] = averagedSIF1;
        sIFs[2] = averagedSIF2;
        sIFsAtVertices.put(verticeWithNegativeSIF, sIFs);
      }
    }
    
    List<Vertex> tipVertices = new ArrayList<Vertex>();
    tipVertices.addAll(this.getSurfaceTip());
    vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vtx = vertices.next();
      if (vtx.isOnBoundary()) {
        tipVertices.remove(vtx);
        Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
        while (neighbor.isOutsideBoundaries() || neighbor.isOnBoundary()) {
          tipVertices.remove(neighbor);
          neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
        }
        if (neighbor != null) {
          sIFsAtVertices.put(vtx, sIFsAtVertices.get(neighbor));
        }
      }
    }
    tipVertices.clear();
    tipVertices.addAll(this.getSurfaceTip());
    vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vtx = vertices.next();
      if (vtx.isOutsideBoundaries()) {
        tipVertices.remove(vtx);
        Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
        while (neighbor.isOutsideBoundaries()) {
          tipVertices.remove(neighbor);
          neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
        }
        sIFsAtVertices.put(vtx, sIFsAtVertices.get(neighbor));
      }
    }
    // Certifies that all crack tip vertices has a positive SIF0 
    vertices = this.getSurfaceTip().listIterator();
    while (vertices.hasNext()) {
      Vertex vtx = vertices.next();
      double[] sIFs = sIFsAtVertices.get(vtx);
      if (sIFs[0] <= 0) {
        double[] sIFsAvgd = new double[3];
        sIFsAvgd[0] = averagedSIF0;
        sIFsAvgd[1] = averagedSIF1;
        sIFsAvgd[2] = averagedSIF2;
        sIFsAtVertices.put(vtx, sIFsAvgd);
      }
    }
  }
  
  /**
   * Returns the volume of a provided linear tetrahedron (four-nodes tetrahedron).
   * @param tetra4 The provided linear tetrahedron (four-nodes tetrahedron).
   * @return The volume of a provided linear tetrahedron (four-nodes tetrahedron).
   */
  public double getVolumeOfTetra4(Element tetra4) {
    GFemElement element = (GFemElement) tetra4;
    
    IMatrix nodesCoords = element.getCartesianNodalCoordsMatrix();
    double x1 = nodesCoords.getElement(0, 0);
    double y1 = nodesCoords.getElement(0, 1);
    double z1 = nodesCoords.getElement(0, 2);
    double x2 = nodesCoords.getElement(1, 0);
    double y2 = nodesCoords.getElement(1, 1);
    double z2 = nodesCoords.getElement(1, 2);
    double x3 = nodesCoords.getElement(2, 0);
    double y3 = nodesCoords.getElement(2, 1);
    double z3 = nodesCoords.getElement(2, 2);
    double x4 = nodesCoords.getElement(3, 0);
    double y4 = nodesCoords.getElement(3, 1);
    double z4 = nodesCoords.getElement(3, 2);
    
    IMatrix j = new IMatrix(4, 4);
    j.setElement(0, 0, 1.0);
    j.setElement(1, 0, x1);
    j.setElement(2, 0, y1);
    j.setElement(3, 0, z1);
    
    j.setElement(0, 1, 1.0);
    j.setElement(1, 1, x2);
    j.setElement(2, 1, y2);
    j.setElement(3, 1, z2);
    
    j.setElement(0, 2, 1.0);
    j.setElement(1, 2, x3);
    j.setElement(2, 2, y3);
    j.setElement(3, 2, z3);
    
    j.setElement(0, 3, 1.0);
    j.setElement(1, 3, x4);
    j.setElement(2, 3, y4);
    j.setElement(3, 3, z4);
    
    double volume = (1.0 / 6.0) * j.determinantLu(); 
    
    return volume;
  }
  
  /**
   * Computes the resultant point located on the intersection of two provided planes. The provided planes are
   * defined by a point and a normal. The resultant point will be as near as possible of the provided point p0.
   * @param p1 The point located on the provided plane 1
   * @param n1 The normal of the provided plane 1
   * @param facet The provided plane 2 represented by a facet
   * @param p0 The provided point which is desired to be as near as possible of the resultant point.
   * @return The resultant point located on the intersection of two provided planes and near of the provided point p0.
   * @see "http://tbirdal.blogspot.com/2016/10/a-better-approach-to-plane-intersection.html"
   */
  public IPoint3d pointOnIntersectionOfTwoPlanes(IPoint3d p1, IVector n1, Facet facet, IPoint3d p0) {
    // Normal vector of plane 2: the normal vector of facet
    IVector n2 = facet.getNormalVector();
    // Point on the plane 2: the centroid of the facet
    IPoint3d p2 = facet.getMyCentroid();
    
    //Test if the planes are parallel or coincident
    IVector n1Normalized = new IVector(3);
    double length1 = n1.norm();
    if (length1 > 0) {
      n1Normalized.set(n1);
      n1Normalized.scale(1 / length1);
    }
    IVector n2Normalized = new IVector(3);
    double length2 = n2.norm();
    if (length2 > 0) {
      n2Normalized.set(n2);
      n2Normalized.scale(1 / length2);
    }
    
    double a1 = n1Normalized.getElement(0);
    double b1 = n1Normalized.getElement(1);
    double c1 = n1Normalized.getElement(2);
    
    double a2 = n2Normalized.getElement(0);
    double b2 = n2Normalized.getElement(1);
    double c2 = n2Normalized.getElement(2);
    
    IPoint3d pointResultant = null;
    
    double tolerance = 0.001;
    if (Math.abs(a1 - a2) < tolerance && Math.abs(b1 - b2) < tolerance && Math.abs(c1 - c2) < tolerance) {
      System.out.println("*** ERROR: The Planes are parallel or coincident!!! ***");
    } else {
      IMatrix m = new IMatrix(5,5);
      m.setZero();
      m.setElement(0, 0, 2.0);
      m.setElement(1, 1, 2.0);
      m.setElement(2, 2, 2.0);
      m.setElement(0, 3, n1.getElement(0));
      m.setElement(1, 3, n1.getElement(1));
      m.setElement(2, 3, n1.getElement(2));
      m.setElement(0, 4, n2.getElement(0));
      m.setElement(1, 4, n2.getElement(1));
      m.setElement(2, 4, n2.getElement(2));
      m.setElement(3, 0, n1.getElement(0));
      m.setElement(3, 1, n1.getElement(1));
      m.setElement(3, 2, n1.getElement(2));
      m.setElement(4, 0, n2.getElement(0));
      m.setElement(4, 1, n2.getElement(1));
      m.setElement(4, 2, n2.getElement(2));
      
      double v1 = 2.0 * p0.getX();
      double v2 = 2.0 * p0.getY();
      double v3 = 2.0 * p0.getZ();
      double v4 = p1.toVector().dot(n1);
      double v5 = p2.toVector().dot(n2);
      IVector v = new IVector(5);
      v.setElement(0, v1);
      v.setElement(1, v2);
      v.setElement(2, v3);
      v.setElement(3, v4);
      v.setElement(4, v5);
      
      LinearEquationSystems le = new LinearEquationSystems();
      le.setAMatrix(m);
      le.setBVector(v);
      le.setSolverType(Solver.getSolverType("Crout"));
      le.solveEquations();
      IVector result = le.getXVector();
      
      /*IMatrix aInverse = m.inverseJeigen();
      IVector result = aInverse.mul(v);*/
      
      double[] p = new double[3];
      p[0] = result.getElement(0);
      p[1] = result.getElement(1);
      p[2] = result.getElement(2);
      
      if (facet.pointHasCoordsBetweenMyCoords(p, 1.0e-4)) {
        pointResultant = new IPoint3d(p);
      }
    }
    
    return pointResultant;
  }

  /**
   * Returns the List of branch function enriched nodes to represent this discontinuity.
   * @return The List of branch function enriched nodes to represent this discontinuity.
   */
  public List<Node> getBranchFunctionEnrichedNodes() {
    return this.branchEnrichedNodes;
  }

  /**
   * Returns the List of sign function enriched nodes to represent this discontinuity.
   * @return The List of sign function enriched nodes to represent this discontinuity.
   */
  public List<Node> getSignFunctionEnrichedNodes() {
    return this.signEnrichedNodes;
  }

  /**
   * Returns the List of blend branch function enriched nodes to represent this discontinuity.
   * @return The List of blend branch function enriched nodes to represent this discontinuity.
   */
  public ArrayList<Node> getBlendBranchFunctionEnrichedNodes() {
    return blendBranchFunctionEnrichedNodes;
  }
  
  private double getRampFunctionForBranchBlending(Vector<Double> ShapeFunctionIn, Vector<Integer> mBranchEnrichedVertexIds) {
    double rampFunction = 0;
    for (int i = 0; i < mBranchEnrichedVertexIds.size(); i++) {
      int id = mBranchEnrichedVertexIds.get(i);
      rampFunction += ShapeFunctionIn.get(id);
    }
    if (rampFunction <= 1.0e-12) {
      rampFunction = 0;
    }
    return rampFunction;
  }
  
  /**
   * Writes the Stress Intensity Factors computed at this Surface Discontinuity tip on a text file.
   * @param filename The file name to be written 
   * @param load The load reference value
   */
  public void writeSifsFile(String filename, double load) {
    BufferedWriter bw = null;
    FileWriter fw = null;

    try {
      
      StringBuilder content = new StringBuilder();
      content.append("SIF's at surface discontinuity vertices:\r\n");
      DecimalFormat fmt1 = new DecimalFormat();
      fmt1.applyPattern("0.00");
      content.append("Load = ").append(fmt1.format(load)).append("\r\n");
      ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vertex = vertices.next();
        double[] sIFs = this.getsIFsAtVertices().get(vertex);
        content.append("VERTEX ").append(vertex.getLabel()).append(" - COORDS = ").append(fmt1.format(vertex.getCoords().getX())).append(" ");
        content.append(fmt1.format(vertex.getCoords().getY())).append(" ").append(fmt1.format(vertex.getCoords().getZ())).append(" - ");
        if (sIFs != null) {
          content.append("K_I = ").append(fmt1.format(sIFs[0])).append(" K_II = ").append(fmt1.format(sIFs[1])).append(" K_III = ").append(fmt1.format(sIFs[2]));
        } else {
          content.append("K_I = null").append(" K_II = null").append(" K_III = null");
        }
        content.append("\r\n");
      }
      
      double a1 = 0.5;
      double w1 = 1.0;
      double p = Math.abs(load);
      double l = 4.0;
      double b = 0.6;
      double sigma1 = (3.0 * p * l) / (2.0 * b * Math.pow(w1, 2.0));
      ThreePointBending sifCalc1 = new ThreePointBending();
      double analyticalKI1a = sifCalc1.getK1Guinea1998(a1, w1, p, l, b);
      double analyticalKI1b = sifCalc1.getK1(a1, w1, sigma1);
      
      content.append("\r\n");
      content.append("K_I analítico TPB1 = ").append(analyticalKI1a).append("\r\n");
      content.append("K_I analítico TPB2 = ").append(analyticalKI1b).append("\r\n");
      
      double a2 = 0.4;
      double w2 = 1.0;
      double sigma2 = 100.0;
      SingleEdgeNotchedTension sifCalc2 = new SingleEdgeNotchedTension();
      double analyticalKI2a = sifCalc2.getK1(a2, w2, sigma2);
      double analyticalKI2b = sifCalc2.getK1a(a2, w2, sigma2);
      
      content.append("\r\n");
      content.append("K_I analítico SENT1 = ").append(analyticalKI2a).append("\r\n");
      content.append("K_I analítico SENT2 = ").append(analyticalKI2b).append("\r\n");
      
      double a3 = 10.0;
      double w3 = 20.0;
      double loadCts = Math.abs(load);
      double thickness = 4.0;
      double sigma3 = loadCts / (thickness * w3);
      CompactTensionSpecimen sifCalc3 = new CompactTensionSpecimen();
      double analyticalKI3a = sifCalc3.getK1(a3, w3, sigma3);
      content.append("\r\n");
      content.append("K_I analítico CTS1 = ").append(analyticalKI3a).append("\r\n");
      double analyticalKI3b = sifCalc3.getK1(a3, w3, loadCts, thickness);
      content.append("K_I analítico CTS2 = ").append(analyticalKI3b).append("\r\n");
      double analyticalKI3c = sifCalc3.getK1Kudari(a3, w3, loadCts, thickness); 
      content.append("K_I analítico CTS3 = ").append(analyticalKI3c).append("\r\n");

      fw = new FileWriter(filename.toString());
      bw = new BufferedWriter(fw);
      bw.write(content.toString());

    } catch (IOException e) {

      e.printStackTrace();

    } finally {
      
      try {
        if (bw != null) {
          bw.close();
        } 

        if (fw != null) {
          fw.close();
        }
      } catch (IOException ex) {

        ex.printStackTrace();

      }

    }
  }
  
  private void writeVtkPolyDataToVtkFile(vtkPolyData mesh, String filename) {
    vtkUnstructuredGrid grid = new vtkUnstructuredGrid();
    grid.Allocate(1, 1);
    
    vtkPoints pointsMesh = mesh.GetPoints();
    int numberOfFaces = mesh.GetNumberOfCells();
    
    for (int j = 0; j < numberOfFaces; j++) {
      vtkIdList faceIndex = new vtkIdList();
      mesh.GetCellPoints(j, faceIndex);
      vtkTriangle tri = new vtkTriangle();
      for (int k = 0; k < 3; k++) {
        int vertexIndex = faceIndex.GetId(k);
        // Sets the id vtk triangles CCW 
        tri.GetPointIds().SetId(k, vertexIndex);
        
      }
      grid.InsertNextCell(tri.GetCellType(), tri.GetPointIds());
    }
    grid.SetPoints(pointsMesh);
    
    // Write file
    File file = new File(filename);
    if (file.exists()) {
      if (file.delete()) {
        System.out.println("File " + filename + " was successfuly deleted");
      } else {
        System.out.println("File " + filename + " wasn't deleted");
      }
    }
    vtkUnstructuredGridWriter writer = new vtkUnstructuredGridWriter();
    writer.SetFileName(filename);
    writer.SetInputData(grid);
    writer.Update();
    writer.Write();
  }
  
  private void writeSurface3dToVtkFile(Surface3d surface, String filename) {
    int numVertices = surface.getMyVertices().size();
    // vtk points
    vtkPoints points = new vtkPoints();
    points.SetNumberOfPoints(numVertices);
    
    ListIterator<Vertex> vertices = surface.getMyVertices().listIterator();
    while (vertices.hasNext()) {
      Vertex vertex = vertices.next();
      double x = vertex.getCoords().getX();
      double y = vertex.getCoords().getY();
      double z = vertex.getCoords().getZ();
      points.InsertPoint(vertex.getLabel(), x, y, z);
    }
    // vtkUnstructuredGrid
    vtkUnstructuredGrid grid = new vtkUnstructuredGrid();
    grid.Allocate(1, 1);
    
    ListIterator<Facet> facets = surface.getMyFacets().listIterator();
    while (facets.hasNext()) {
      Facet facet = facets.next();
      // Sets the id vtk triangles CCW 
      int vtx0Number = facet.getMyVertices().get(0).getLabel();
      int vtx1Number = facet.getMyVertices().get(1).getLabel();
      int vtx2Number = facet.getMyVertices().get(2).getLabel();
      vtkTriangle tri = new vtkTriangle();
      tri.GetPointIds().SetId(0, vtx0Number); 
      tri.GetPointIds().SetId(1, vtx1Number);
      tri.GetPointIds().SetId(2, vtx2Number);
      grid.InsertNextCell(tri.GetCellType(), tri.GetPointIds());
    }
    
    grid.SetPoints(points);
    
    // Write file
    File file = new File(filename);
    if (file.exists()) {
      if (file.delete()) {
        System.out.println("File " + filename + " was successfuly deleted");
      } else {
        System.out.println("File " + filename + " wasn't deleted");
      }
    }
    vtkUnstructuredGridWriter writer = new vtkUnstructuredGridWriter();
    writer.SetFileName(filename);
    writer.SetInputData(grid);
    writer.Update();
    writer.Write();
  }
  
  private void writePolyhedronToVtkFile(Polyhedron_3 poly, String filename, double shapeQualityReference) {
    int numVertices = (int) poly.size_of_vertices();
    // vtk points
    vtkPoints points = new vtkPoints();
    points.SetNumberOfPoints(numVertices);

    HashMap<String, Integer> vIndex = new HashMap<String, Integer>();

    Iterator<Polyhedron_3_Vertex_handle> itVtx = poly.vertices().iterator();
    Integer j = Integer.valueOf(0);
    while (itVtx.hasNext()) {
      Polyhedron_3_Vertex_handle vtx = itVtx.next();
      double x = vtx.point().x();
      double y = vtx.point().y();
      double z = vtx.point().z();
      points.InsertPoint(j, x, y, z);
      vIndex.put(vtx.point().toString(), j);
      j++;
    }
    vtkUnstructuredGrid grid = new vtkUnstructuredGrid();
    grid.Allocate(1, 1);
    Iterator<Polyhedron_3_Facet_handle> itFacets = poly.facets().iterator();
    int i = 0;
    while (itFacets.hasNext()) {
      Polyhedron_3_Facet_handle facet = itFacets.next();
      if (facet.is_triangle()) {
        Polyhedron_3_Halfedge_around_facet_circulator halfEdges = facet.facet_begin();
        Point_3 vtx0 = halfEdges.next().vertex().point();
        String vtx0Coords = vtx0.toString();
        int vtx0Number = vIndex.get(vtx0Coords);
        Point_3 vtx1 = halfEdges.next().vertex().point();
        String vtx1Coords = vtx1.toString();
        int vtx1Number = vIndex.get(vtx1Coords);
        Point_3 vtx2 = halfEdges.next().vertex().point();
        String vtx2Coords = vtx2.toString();
        int vtx2Number = vIndex.get(vtx2Coords);
        // Sets the id vtk triangles CCW 
        vtkTriangle tri = new vtkTriangle();
        tri.GetPointIds().SetId(0, vtx0Number); 
        tri.GetPointIds().SetId(1, vtx1Number);
        tri.GetPointIds().SetId(2, vtx2Number);
        
        boolean includeFacet = true;
        IVector normal = this.geometryHandler.triangleUnitNormal(vtx0, vtx1, vtx2);
        double angle = 0;
        if (i == 0) {
          normalRef.zero();
        } else {
          double a = normalRef.norm();
          double b = normal.norm();
          if (a * b > 0) {
            double cosAngle = (normalRef.dot(normal)) / (a * b);
            double cosAngleRounded = round(cosAngle, 1);
            angle = Math.acos(cosAngleRounded);
            if (-0.00001 <= angle && angle <= 0.00001) {
              angle = 0;
            }
          } else {
            System.out.println("Division by zero in computation of angle between vectors: verify it!!!");
          }
        }
        double maxAngle = Math.PI / 3.0;
        if (angle >= -0.00001 && angle <= maxAngle) {
          normalRef.set(normal);
        } else {
          includeFacet = false;
          System.out.println("Triangle " + vtx0Number + 1 + " " + vtx1Number + 1 + " " + vtx2Number + 1 + " excluded from polyhedron: angle out of range = " + Math.toDegrees(angle) + " degrees");
        }
        
        double l0 = Math.sqrt(CGAL_Kernel.squared_distance(vtx0, vtx1));
        double l1 = Math.sqrt(CGAL_Kernel.squared_distance(vtx1, vtx2));
        double l2 = Math.sqrt(CGAL_Kernel.squared_distance(vtx2, vtx0));
        Vector_3 u = vtx1.minus(vtx0);
        Vector_3 v = vtx2.minus(vtx1);
        Vector_3 crossProduct = CGAL_Kernel.cross_product(u, v);
        double area = 0.5 * Math.sqrt(crossProduct.squared_length());
        double shapeQuality = 4.0 * Math.sqrt(3) * area / (Math.pow(l0, 2.0) + Math.pow(l1, 2.0) + Math.pow(l2, 2.0));
        if (shapeQuality < shapeQualityReference) {
          includeFacet = false;
          System.out.println("Triangle " + vtx0Number + 1 + " " + vtx1Number + 1 + " " + vtx2Number + 1 + " excluded from polyhedron: poor shape quality = " + shapeQuality);
        }
        if (includeFacet) {
          grid.InsertNextCell(tri.GetCellType(), tri.GetPointIds());
        } 
        i++;
      } else {
        System.out.println("Not triangle");
      } 
    }
    grid.SetPoints(points);
    
    // Write file
    File file = new File(filename);
    if (file.exists()) {
      if (file.delete()) {
        System.out.println("File " + filename + " was successfuly deleted");
      } else {
        System.out.println("File " + filename + " wasn't deleted");
      }
    }
    vtkUnstructuredGridWriter writer = new vtkUnstructuredGridWriter();
    writer.SetFileName(filename);
    writer.SetInputData(grid);
    writer.Update();
    writer.Write();
  }
  
  private double getCrackDeflectionAnglePhi(double k1, double k2, double k3) {
    UnivariateFunction fct = new SchollmannFunction(k1, k2, k3);
    BrentSolver solver = new BrentSolver(1.0e-16);
    double phi = Double.NaN;
    try {
      //phi = solver.solve(100, fct, 0.0);
      phi = solver.solve(100, fct, -1.0 * Math.PI / 2.0, 1.0 * Math.PI / 2.0);
      //phi = solver.solve(100, fct, -1.0 * Math.PI / 2.4, Math.PI / 2.4);
    }
    catch (NoBracketingException e) {
      System.err.println("No bracketing exception error. Likely cause: No root in interval [-PI/2...PI/2]");
      System.err.println(e.getMessage());
      System.out.println("PHI is " + phi);
    }
    return phi;
  }
  
  /**
   * Schöllmann criterion for the prediction of crack direction in 3D problem.
   * @author Kelson Wolff & Roque Pitangueira
   * @see MATTHIAS SCHÖLLMANN, HANS A. RICHARD, GUNTER KULLMER and MARKUS FULLAND, A new criterion for the prediction of crack development in multiaxially loaded structures, International Journal of Fracture 117: 129–141, 2002.
   */
  private static class SchollmannFunction implements UnivariateFunction {
    private double k1;
    private double k2;
    private double k3;

    public SchollmannFunction(double k1, double k2, double k3) {
      this.k1 = k1;
      this.k2 = k2;
      this.k3 = k3;
    }
    
    public double value(double phi) {
      return -6.0 * k1 * Math.tan(phi / 2.0) - k2 * (6.0 - 12.0 * Math.pow(Math.tan(phi / 2.0), 2.0))
          + ((4.0 * k1 - 12.0 * k2 * Math.tan(phi / 2.0)) * (-6.0 * k1 * Math.tan(phi / 2.0) - k2 * (6.0 - 12.0 * Math.pow(Math.tan(phi / 2.0), 2.0)))
              - 32.0 * Math.pow(k3, 2.0) * Math.tan(phi / 2.0) * Math.pow(1.0 + Math.pow(Math.tan(phi / 2.0), 2.0), 2.0)) 
          * (Math.pow(Math.pow(4.0 * k1 - 12.0 * k2 * Math.tan(phi / 2.0), 2.0) + 64.0 * Math.pow(k3, 2.0) * Math.pow(1.0 + Math.pow(Math.tan(phi / 2.0), 2.0), 2.0), -0.5));
    }
    
  }
  
  private double getCrackDeflectionAnglePsi(double phi, double k1, double k2, double k3, double nu) {
    double psi = (1.0 / 2.0) * Math.atan((8.0 * k3 * Math.cos(phi / 2.0))
          / (k1 * ((3.0 - 8.0 * nu) * Math.cos(phi / 2.0) + Math.cos(3.0 * phi / 2.0)) 
              - k2 * ((3.0 - 8.0 * nu) * Math.sin(phi / 2.0) + 3.0 * Math.sin(3.0 * phi / 2.0))));
    if (Double.isNaN(psi)) {
      System.out.println("PSI is " + psi);
    }
    return psi;
  }
  
  /**
   * Computes the advance vector dj for each vertex at the tip of this surface discontinuity.
   * @param prescribedAdvance the prescribed surface discontinuity front advance
   */
  private void computeAdvanceVectors(double prescribedAdvance) {
    int nVerticesWithCrackDirectionVectorShifted = 0;
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      double deltaAj = prescribedAdvance;
      double wj = currentTipVertex.getVerticalDisplacementW();
      double phij = currentTipVertex.getCrackDeflectionAnglePhi();
      if (this.geometryHandler.treatGeometry1() || this.geometryHandler.treatGeometry2()) {
        // slightly adjust the crack propagation direction in order to solve the geometry problem
        phij = 1.05 * phij;
        System.out.println("The crack deflection angle was slightly adjusted!");
      }
      double dj1 = (deltaAj * Math.cos(phij)) -  (wj * Math.sin(phij));
      double dj2 = (deltaAj * Math.sin(phij)) +  (wj * Math.cos(phij));
      double dj3 = 0;
      IVector djLocal = new IVector(3);
      djLocal.setElement(0, dj1);
      djLocal.setElement(1, dj2);
      djLocal.setElement(2, dj3);
      IMatrix rotation = new IMatrix(3, 3);
      rotation.setColumn(0, currentTipVertex.getConormalVector());
      rotation.setColumn(1, currentTipVertex.getNormalVector());
      rotation.setColumn(2, currentTipVertex.getTangentVector());
      IVector crackDirectionVector = rotation.mul(djLocal);
      Vertex referenceVertex = this.surfaceGeometry.getReferenceVertexFromPreviousTip();
      IVector previousConormalDirectionVector;
      if (referenceVertex == null) {
        previousConormalDirectionVector = this.globalCrackFrontConormalVector;
      } else {
        previousConormalDirectionVector = referenceVertex.getConormalVector();
      }
      double testConormalDirectionVector = previousConormalDirectionVector.dot(crackDirectionVector);
      if (testConormalDirectionVector < 0) {
        crackDirectionVector = crackDirectionVector.scale2(-1.0);
        nVerticesWithCrackDirectionVectorShifted++;
      } 
      IVector providedCrackDirectionVector = new IVector(this.fixedCrackDirectionVector);
      if (!providedCrackDirectionVector.isZero(1.0e-8)) {
        crackDirectionVector = providedCrackDirectionVector;
      }
      currentTipVertex.setAdvanceVectorDj(crackDirectionVector);
      this.checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(currentTipVertex);
    }
    
    if (nVerticesWithCrackDirectionVectorShifted > 0) {
      System.out.println("The crack direction vector was multiplied by (-1) for " + nVerticesWithCrackDirectionVectorShifted + " vertices");
      System.out.println("The LEFM criterion with SIFs computation may be not suitable for crack direction computation");
    }
    
    if (applyAveragedAdvanceVector) {
      this.averagedAdvanceVector = averageAdvanceVectorForAllTipVertices();
    }
    currentTipVertices = this.getSurfaceTip().listIterator();
    boolean stop = false;
    while (currentTipVertices.hasNext() && !stop) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        this.surfaceGeometry.setReferenceVertexFromPreviousTip(currentTipVertex);
        stop = true;
      }
    }
  }
  
  private static class QuadraticDifferentiableFunction implements UnivariateDifferentiableFunction {
    private double a0;
    private double a1;
    private double a2;

    public QuadraticDifferentiableFunction(double a0, double a1, double a2) {
      this.a0 = a0;
      this.a1 = a1;
      this.a2 = a2;
    }
    
    public double value(double beta) {
      return (Math.pow(beta, 2) * a2) + (beta * a1) + a0;
    }

    public DerivativeStructure value(DerivativeStructure t) throws DimensionMismatchException {
      return t.pow(2.0).multiply(a2).add(t.multiply(a1).add(a0));
    }
    
  }
  
  private static class QuadraticFunction implements UnivariateFunction {
    private double a0;
    private double a1;
    private double a2;

    public QuadraticFunction(double a0, double a1, double a2) {
      this.a0 = a0;
      this.a1 = a1;
      this.a2 = a2;
    }
    
    public double value(double beta) {
      return (Math.pow(beta, 2) * a2) + (beta * a1) + a0;
    }
    
  }
  
  /**
   * Updates the position of each vertex located at crack tip creating a new set of tip vertices ahead of the former ones.
   * The Moving Least Squares Method is used to redistributing the new vertices computed and prevent vertex self-intersection.
   * @param nodes the provided list of current nodes/vertices located at crack tip
   */
  private void updateCrackFrontPosition(List<FemModel1DNode> nodes) {
    // creates new vertices from the updated coordinates of the current crack tip vertices
    int nVertices = nodes.size();
    if (this.nTipVertices == 0) {
      this.nTipVertices = nodes.size();
    } else if (nVertices != this.nTipVertices && !this.geometryHandler.treatGeometry2()) {
      nVertices = this.nTipVertices;
    }
    if (this.geometryHandler.treatGeometry2()) {
      nVertices = nVertices - 1;
    }
    List<IPoint3d> newVertices = new ArrayList<IPoint3d>();
    int numberOfOutsideVertices = 0;
    for (int i = 0; i < nodes.size(); i++) {
      Vertex currentVertex = nodes.get(i).getVertex();
      IVector p = currentVertex.getCoords().toVector();
      IVector dj = currentVertex.getAdvanceVectorDj();
      IVector newPosition = p.add2(dj);
      newVertices.add(new IPoint3d(newPosition.getElement(0), newPosition.getElement(1), newPosition.getElement(2)));
      if (currentVertex.isOutsideBoundaries()) {
        numberOfOutsideVertices++;
      }
    }
    
    Map<IPoint3d, Double> vtxAndS = new LinkedHashMap<IPoint3d, Double>();
    List<Double> currentS = new ArrayList<Double>();
    // "s" is the parametric coordinate system along the crack front
    double s = 0.0;
    vtxAndS.put(newVertices.get(0), 0.0);
    currentS.add(0.0);
    for (int i = 1; i < newVertices.size(); i++) {
      IPoint3d backVertex = newVertices.get(i - 1);
      IPoint3d currentVertex = newVertices.get(i);
      s = s + currentVertex.distance(backVertex);
      vtxAndS.put(currentVertex, s);
      currentS.add(s);
    }
    
    Map<Double, Double> sAndX = new LinkedHashMap<Double, Double>();
    Map<Double, Double> sAndY = new LinkedHashMap<Double, Double>();
    Map<Double, Double> sAndZ = new LinkedHashMap<Double, Double>();
    
    for (IPoint3d key : vtxAndS.keySet()) {
      IPoint3d point = key;
      sAndX.put(vtxAndS.get(key), point.getX());
      sAndY.put(vtxAndS.get(key), point.getY());
      sAndZ.put(vtxAndS.get(key), point.getZ());
    }

    // creates new parametric positions equally distributed along the new crack front
    List<Double> redistributedSAll = new ArrayList<Double>();
    if (nodes.size() >= 2) {
      double dist = s / (nVertices - 1);
      if (nVertices == 2) {
        if (this.offsetSurfaceDiscontinuity == true && numberOfOutsideVertices < 2) {
          redistributedSAll.add(-(0.5 * dist));
          redistributedSAll.add((0.5 * dist));
          redistributedSAll.add((1.5 * dist));
        } else {
          redistributedSAll.add((0.0 * dist));
          redistributedSAll.add((1.0 * dist));
        }
      } else if (nVertices == 3) {
        if (this.offsetSurfaceDiscontinuity == true && numberOfOutsideVertices < 2) {
          redistributedSAll.add(-(0.5 * dist));
          redistributedSAll.add((0.5 * dist));
          redistributedSAll.add((1.5 * dist));
          redistributedSAll.add((2.5 * dist));
        } else {
          redistributedSAll.add((0.0 * dist));
          redistributedSAll.add((1.0 * dist));
          redistributedSAll.add((2.0 * dist));
        }
      } else if (nVertices >= 4) {
        if (this.offsetSurfaceDiscontinuity == true && numberOfOutsideVertices <= 2) {
          redistributedSAll.add(-(0.5 * dist));
          redistributedSAll.add((0.5 * dist));
          double dist2 = (s - dist) / (nVertices - 3);
          double newS = 0.5 * dist;
          for (int i = 0; i < (nVertices - 3); i++) {
            newS = newS + (dist2);
            redistributedSAll.add(newS);
          }
          redistributedSAll.add(newS + dist);
        } else if (numberOfOutsideVertices >= 4) {
          redistributedSAll.add(0.5 * dist);
          double newS = 1.5 * dist;
          for (int i = 0; i < (nVertices - 3); i++) {
            redistributedSAll.add(newS);
            newS = newS + dist;
          }
          redistributedSAll.add(newS);
        } else {
          double newS = 0.0;
          for (int i = 0; i < nVertices; i++) {
            redistributedSAll.add(newS);
            newS = newS + dist;
          }
        }
      }
      // Applies moving least squares method for "X, Y, Z" coordinates
      MovingLeastSquaresApproximation approx = new MovingLeastSquaresApproximation();
      int numberOfTerms = 3;
      BasisFunction basisFct = new PolynomialsBasisFunction1D(numberOfTerms);
      WeightingFunction weightFct = new CubicSplineWeightingFunction1D();
      double beta = 2.4;
      double dmi = 10.0 * dist;
      weightFct.setInfluencingRadius(dmi);
      weightFct.setShapeParameter(beta);
      approx.setBasisFct(basisFct);
      approx.setWeightFct(weightFct);
      this.surfaceTipPointsAll.clear();
      if (!redistributedSAll.isEmpty()) {
        List<Point_3> newCrackFrontAll = new ArrayList<Point_3>();
        Map<Double, Double> resultX = approx.getApproximationFunction(redistributedSAll, sAndX);
        Map<Double, Double> resultY = approx.getApproximationFunction(redistributedSAll, sAndY);
        Map<Double, Double> resultZ = approx.getApproximationFunction(redistributedSAll, sAndZ);
        List<double[]> points = new ArrayList<double[]>();
        for (Double key : resultX.keySet()) {
          double x = resultX.get(key);
          double y = resultY.get(key);
          double z = resultZ.get(key);
          if (!Double.isNaN(x) && !Double.isNaN(y) && !Double.isNaN(z)) {
            Point_3 newPoint = new Point_3(x, y, z);
            newCrackFrontAll.add(newPoint);
            double[] point = new double[3];
            point[0] = x;
            point[1] = y;
            point[2] = z;
            points.add(point);
          }
        }
        if (!newCrackFrontAll.isEmpty()) {
          if (this.propagationCounter % 2 == 0) {
            this.setPointsInAscendingOrder(newCrackFrontAll);
          } else {
            this.setPointsInDescendingOrder(newCrackFrontAll);
          }
          this.surfaceTipPointsAll.addAll(newCrackFrontAll);
        }
        if (!points.isEmpty()) {
          this.surfaceTipVerticesCoords.clear();
          this.surfaceTipVerticesCoords.addAll(points);
        }
      }
    } else {
      System.out.println("Error in class SurfaceDiscontinuityByGfem, at method updateCrackFrontPosition:");
      System.out.println("The crack tip surface has less than 2 vertices, verify it!!!");
    }
  }
  
  /**
   * Checks if the crack has split the solid almost entirely. From the current crack tip vertices, simulates the advance 
   * of the current crack tip and verifies whether the crack tip will be kept inside the solid on the next crack tip advance.
   */
  private boolean checkIfCrackHasSplitSolidAlmostEntirely() {
    int nVertices = this.surfaceTip.size();
    int numberOfVerticesOutsideBoundaries = 0;
    for (int i = 0; i < nVertices; i++) {
      Vertex currentVertex = this.surfaceTip.get(i);
      boolean advancedVertexIsInsideDominion = currentVertex.willBeKeptInsideBoundariesAfterNextPropagation();
      if (!advancedVertexIsInsideDominion) {
        numberOfVerticesOutsideBoundaries++;
      }
    }
    return (numberOfVerticesOutsideBoundaries == nVertices);
  }
  
  /**
   * Check in advance if provided crack tip vertex will be kept inside solid boundaries (solid mesh).
   * @param currentVertex The provided crack tip vertex
   */
  private void checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(Vertex currentVertex) {
    IVector p = currentVertex.getCoords().toVector();
    IVector dj = currentVertex.getAdvanceVectorDj();
    IVector newPosition = p.add2(dj.scale2(2.0));
    boolean advancedVertexIsInsideDominion = pointLiesInsideDominionBoundaries(newPosition.getVector());
    currentVertex.setWillBeKeptInsideBoundariesAfterNextPropagation(advancedVertexIsInsideDominion);
  }
  
  /**
   * From the initial crack surface, get a prediction of the total crack length by extending the crack to the boundaries of the geometry of the solid.
   * @return a prediction of the total crack length
   */
  private double getPredictionOfTotalCrackLength() {
    // List of triangles from solid geometry
    Vector<Triangle_3> solidTriangles = this.getGeometryHandler().getM_objectTriangles();
    // A large line segment is extended in order to intersect the solid boundaries 
    Vertex refVertex = getReferenceVertexCloserToSurfaceTipCentroid();
    IVector conormal = refVertex.getConormalVector();
    IVector extendedVector = refVertex.getCoords().toVector().add2(conormal.scale2(100000.0));
    Point_3 initialPoint = new Point_3(refVertex.getCoords().getX(), refVertex.getCoords().getY(), refVertex.getCoords().getZ());
    Point_3 finalPoint = new Point_3(extendedVector.getElement(0), extendedVector.getElement(1), extendedVector.getElement(2));
    Segment_3 extendedSegment = new Segment_3(initialPoint, finalPoint);
    
    List<Point_3> intersectionPointsList = this.getGeometryHandler().getLineAndPlaneIntersectionPoints(extendedSegment, solidTriangles);
    double maxDistance = 0;
    ListIterator<Point_3> intersectionPoints = intersectionPointsList.listIterator();
    while (intersectionPoints.hasNext()) {
      Point_3 intersectionPoint = intersectionPoints.next();
      Segment_3 currentSegment = new Segment_3(initialPoint, intersectionPoint);
      double currentDistance = Math.sqrt(currentSegment.squared_length());
      if (currentDistance > maxDistance) {
        maxDistance = currentDistance;
      }
    }
    return maxDistance;
  }
  
  /**
   * Verifies the propagation criterion. The propagation criterion is reached when the maximum 
   * principal stress computed at all tip vertices is greater than or equal to the tensile strength of material. 
   * So, if the propagation criterion is reached, this method returns true, and returns false if the propagation 
   * criterion isn't reached.
   * @param ft the tensile strength of the material
   * @param currentCrackFrontAdvance the current crack front advance
   * @param propagation way out for external loop
   * @return true if the propagation criterion is reached and false if it isn't.
   * @throws Exception throws the exception
   */
  public boolean verifiesPropagationCriterion(double ft, double currentCrackFrontAdvance, boolean propagation) throws Exception {
    boolean result = false;
    if (this.isCohesiveCrack) {
      if (isCohesiveCrackLengthControl) {
        if (firstCohesivePropagationIsOver) {
          result = true;
        } else {
          result = verifiesPropagationCriterionAheadOfCrackFront2(ft, currentCrackFrontAdvance);
          //result = verifiesPropagationCriterionAheadOfCrackFront(ft, currentCrackFrontAdvance);
          if (this.cohesivePropagationWasStarted && result == false) {
            firstCohesivePropagationIsOver = true;
          } 
        } 
      } else {
        result = verifiesPropagationCriterionAheadOfCrackFront2(ft, currentCrackFrontAdvance);
      } 
    } else {
      result = verifiesPropagationCriterionAheadOfCrackFront(ft, currentCrackFrontAdvance);
      //result = verifiesPropagationCriterionAheadOfCrackFront2(ft, currentCrackFrontAdvance);
    }
    
    if (this.crackAlmostSplitTheSolid) {
      if (this.crackMustCompletelySplitTheSolid) {
        this.crackCompletelySplitTheSolid = true;
        propagation = false;
      } else {
        result = false;
      }
    }
    
    return result;
  }
  
  /**
   * Verifies the propagation criterion ahead of the crack front. The propagation criterion is reached when the maximum 
   * principal stress computed at all tip vertices is greater than or equal to the tensile strength of material. 
   * So, if the propagation criterion is reached, this method returns true, and returns false if the propagation 
   * criterion isn't reached.
   * @param ft the tensile strength of the material
   * @param currentCrackFrontAdvance the current crack froont advance
   * @return true if the propagation criterion is reached and false if it isn't.
   * @throws Exception throws the exception
   */
  private boolean verifiesPropagationCriterionAheadOfCrackFront(double ft, double currentCrackFrontAdvance) throws Exception {
    boolean result = false;
    List<double[]> iPointsList = new ArrayList<double[]>();
    double tensileStrength = ft;
    int numberOfTipVertices = 0;
    int numberOfTipVerticesThatReachedPropagationCriteria = 0;
    double sigma1 = 0;
    double sumSigma1 = 0;
    double weight = 0;
    double sumOfWeights = 0;
    Point_3 dgPoint = null;
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        Element elmThatOwnsVertex = this.getElementThatOwnsPoint(currentTipVertex.getCoords().getCoords());
        currentTipVertex.setElementThatOwnsMe(elmThatOwnsVertex.getLabel());
        Map<Element, List<Degeneration>> integrationPointsMap = getClosestIntegrationPointsAheadOfCrackTipVertex(currentTipVertex, currentCrackFrontAdvance);
        int countIntegrationPointsThatReachedPropagationCriteria = 0;
        if (!integrationPointsMap.isEmpty()) {
          //System.out.println("Crack tip vertex " + currentTipVertex.getLabel());
          //System.out.println("Tensile strength = " + Double.toString(tensileStrength));
          //System.out.println("======================================");
          for (Element elm : integrationPointsMap.keySet()) {
            ListIterator<Degeneration> dgns = integrationPointsMap.get(elm).listIterator();
            boolean stopDgns = false;
            while (dgns.hasNext() && !stopDgns) {
              Degeneration dg = dgns.next();
              IVector stresses = ((GFemElement) elm).getDegenerationDualInternalVariables(dg);
              IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
              IMatrix stressTensor3d = new IMatrix(3, 3);
              for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                  stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
                }
              }
              IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
              IMatrix principalStresses = eigenValues.getD();
              sigma1 = Double.NEGATIVE_INFINITY;
              for (int i = 0; i < principalStresses.getNumRow(); i++) {
                for (int j = 0; j < principalStresses.getNumCol(); j++) {
                  if (i == j) {
                    if (principalStresses.getElement(i, j) > sigma1) {
                      sigma1 = principalStresses.getElement(i, j);
                    }
                  }
                }
              }
              if (sigma1 >= tensileStrength) {
                countIntegrationPointsThatReachedPropagationCriteria++;
                stopDgns = true;
                //System.out.println("Crack tip vertex " + currentTipVertex.getLabel());
                //System.out.println("Maximum traction stress = " + Double.toString(sigma1));
                //System.out.println("Tensile strength = " + Double.toString(tensileStrength));
                //System.out.println("======================================");
              }
              //System.out.println("Maximum traction stress = " + Double.toString(sigma1));
              INaturalCoords nCoords = dg.getRepresentation().getNaturalcoords();
              IVector cCoords = elm.getCartesianPointCoords(nCoords.toDouble());
              iPointsList.add(cCoords.getVector());
              
              dgPoint = new Point_3(cCoords.getElement(0), cCoords.getElement(1), cCoords.getElement(2));
              weight = 1.0 / this.geometryHandler.getROfPoint(dgPoint);
            }
            sumSigma1 = sumSigma1 + (weight * sigma1);
            sumOfWeights = sumOfWeights + weight;
          }
          //System.out.println("======================================");
        }
        numberOfTipVertices++;
        if (countIntegrationPointsThatReachedPropagationCriteria > 0) {
          numberOfTipVerticesThatReachedPropagationCriteria++;
        } 
      }
    }
    if (numberOfTipVerticesThatReachedPropagationCriteria > 0) {
      System.out.println("number of tip vertices = " + numberOfTipVertices);
      System.out.println("number of tip vertices that reached propagation criterion = " + numberOfTipVerticesThatReachedPropagationCriteria);
    }
    double averagedSigma1 = 0.0;
    if (sumOfWeights > 0 && sumSigma1 != Double.NaN && sumOfWeights != Double.NaN) {
      averagedSigma1 = sumSigma1 / sumOfWeights;
    } 
    System.out.println("Averaged Maximum traction stress = " + averagedSigma1);
    result = averagedSigma1 >= 1.0 * tensileStrength || numberOfTipVerticesThatReachedPropagationCriteria >= (0.9 * numberOfTipVertices);
    //result = numberOfTipVerticesThatReachedPropagationCriteria > (0.5 * numberOfTipVertices);
    //result = numberOfTipVerticesThatReachedPropagationCriteria >= Math.round(0.5 * numberOfTipVertices);
    //result = numberOfTipVerticesThatReachedPropagationCriteria >= 1;

    if (result == true) {
      if (!iPointsList.isEmpty()) {
        this.setIntegrationPointsForCrackInitiation(iPointsList);
      }
    }
    return result;
  }
  
  /**
   * Verifies the propagation criterion ahead of the crack front. The propagation criterion is reached when the maximum 
   * principal stress computed at all tip vertices is greater than or equal to the tensile strength of material. 
   * So, if the propagation criterion is reached, this method returns true, and returns false if the propagation 
   * criterion isn't reached.
   * @param ft the tensile strength of the material
   * @param currentCrackFrontAdvance the current crack froont advance
   * @return true if the propagation criterion is reached and false if it isn't.
   * @throws Exception throws the exception
   */
  private boolean verifiesPropagationCriterionAheadOfCrackFront2(double ft, double currentCrackFrontAdvance) throws Exception {
    boolean result = false;
    List<double[]> iPointsList = new ArrayList<double[]>();
    double tensileStrength = ft;
    int numberOfTipVertices = 0;
    int numberOfTipVerticesThatReachedPropagationCriteria = 0;
    int numberOfCentralTipVerticesThatReachedPropagationCriteria = 0;
    double sigma1 = 0;
    double sumSigma1 = 0;
    double weight = 0;
    double sumOfWeights = 0;
    Point_3 dgPoint = null;
    boolean integrationPointsListIsEmpty = false;
    List<Vertex> centralVerticesList = this.getCentralVertices(this.getSurfaceTip());
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        Element elmThatOwnsVertex = this.getElementThatOwnsPoint(currentTipVertex.getCoords().getCoords());
        currentTipVertex.setElementThatOwnsMe(elmThatOwnsVertex.getLabel());
        Map<Element, List<Degeneration>> integrationPointsMap = getIntegrationPointsAheadOfCrackTipVertex(currentTipVertex, currentCrackFrontAdvance);
        int countIntegrationPointsThatReachedPropagationCriteria = 0;
        if (!integrationPointsMap.isEmpty()) {
          //System.out.println("Crack tip vertex " + currentTipVertex.getLabel());
          //System.out.println("Tensile strength = " + Double.toString(tensileStrength));
          //System.out.println("======================================");
          integrationPointsListIsEmpty = false;
          for (Element elm : integrationPointsMap.keySet()) {
            ListIterator<Degeneration> dgns = integrationPointsMap.get(elm).listIterator();
            boolean stopDgns = false;
            while (dgns.hasNext() && !stopDgns) {
              Degeneration dg = dgns.next();
              IVector stresses = ((GFemElement) elm).getDegenerationDualInternalVariables(dg);
              IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
              IMatrix stressTensor3d = new IMatrix(3, 3);
              for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                  stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
                }
              }
              IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
              IMatrix principalStresses = eigenValues.getD();
              sigma1 = Double.NEGATIVE_INFINITY;
              for (int i = 0; i < principalStresses.getNumRow(); i++) {
                for (int j = 0; j < principalStresses.getNumCol(); j++) {
                  if (i == j) {
                    if (principalStresses.getElement(i, j) > sigma1) {
                      sigma1 = principalStresses.getElement(i, j);
                    }
                  }
                }
              }
              if (sigma1 >= tensileStrength) {
                countIntegrationPointsThatReachedPropagationCriteria++;
                //stopDgns = true; 
              }
              //System.out.println("Maximum traction stress = " + Double.toString(sigma1));
              INaturalCoords nCoords = dg.getRepresentation().getNaturalcoords();
              IVector cCoords = elm.getCartesianPointCoords(nCoords.toDouble());
              iPointsList.add(cCoords.getVector());
              if (sigma1 > 0) {
                dgPoint = new Point_3(cCoords.getElement(0), cCoords.getElement(1), cCoords.getElement(2));
                weight = 1.0 / this.geometryHandler.getROfPoint(dgPoint);
                sumSigma1 = sumSigma1 + (weight * sigma1);
                sumOfWeights = sumOfWeights + weight;
              }
            }
          }
          //System.out.println("======================================");
        } else {
          integrationPointsListIsEmpty = true;
        }
        numberOfTipVertices++;
        if (countIntegrationPointsThatReachedPropagationCriteria > 0) {
          numberOfTipVerticesThatReachedPropagationCriteria++;
          if (!centralVerticesList.isEmpty()) {
            ListIterator<Vertex> centralVertices = centralVerticesList.listIterator();
            while (centralVertices.hasNext()) {
              Vertex centralVertex = centralVertices.next();
              if (currentTipVertex.equals(centralVertex)) {
                numberOfCentralTipVerticesThatReachedPropagationCriteria++;
              }
            }
          }
        } 
      }
    }
    if (numberOfTipVerticesThatReachedPropagationCriteria > 0) {
      System.out.println("number of tip vertices = " + numberOfTipVertices);
      System.out.println("number of tip vertices that reached propagation criterion = " + numberOfTipVerticesThatReachedPropagationCriteria);
    }
    double averagedSigma1 = 0.0;
    if (sumOfWeights > 0 && sumSigma1 != Double.NaN && sumOfWeights != Double.NaN) {
      averagedSigma1 = sumSigma1 / sumOfWeights;
    } 
    System.out.println("Averaged Maximum traction stress = " + averagedSigma1);
    if (this.cohesivePropagationWasStarted) {
      // L-shaped panel and SEN beam
      //result = averagedSigma1 >= 1.0 * tensileStrength && numberOfCentralTipVerticesThatReachedPropagationCriteria == centralVerticesList.size();
      //result = averagedSigma1 >= 1.0 * tensileStrength || numberOfCentralTipVerticesThatReachedPropagationCriteria == centralVerticesList.size();
      //result = averagedSigma1 >= 1.0 * tensileStrength || numberOfTipVerticesThatReachedPropagationCriteria >= (0.8 * numberOfTipVertices);
      //result = averagedSigma1 >= 0.95 * tensileStrength;
      //result = numberOfTipVerticesThatReachedPropagationCriteria > (0.5 * numberOfTipVertices);
      //result = numberOfTipVerticesThatReachedPropagationCriteria >= Math.round(0.5 * numberOfTipVertices);
      result = averagedSigma1 >= 1.0 * tensileStrength || numberOfTipVerticesThatReachedPropagationCriteria >= 1;
    } else {
      // L-shaped panel
      //result = numberOfTipVerticesThatReachedPropagationCriteria == numberOfTipVertices;
      // SEN beam
      //result = averagedSigma1 >= 1.5 * tensileStrength && numberOfTipVerticesThatReachedPropagationCriteria >= (0.75 * numberOfTipVertices);
      // others
      //result = numberOfTipVerticesThatReachedPropagationCriteria == numberOfTipVertices;
      //result = averagedSigma1 >= 1.0 * tensileStrength || numberOfCentralTipVerticesThatReachedPropagationCriteria == centralVerticesList.size();
      result = averagedSigma1 >= 0.95 * tensileStrength || numberOfTipVerticesThatReachedPropagationCriteria >= (0.8 * numberOfTipVertices);
    }

    if (integrationPointsListIsEmpty && this.crackMustCompletelySplitTheSolid) {
      result = true;
    }

    if (result == true) {
      if (!iPointsList.isEmpty()) {
        this.setIntegrationPointsForCrackInitiation(iPointsList);
      }
    }
    return result;
  }
  
  /**
   * Verifies the propagation criterion at crack front. The propagation criterion is reached when the maximum 
   * principal stress computed at all tip vertices is greater than or equal to the tensile strength of material. 
   * So, if the propagation criterion is reached, this method returns true, and returns false if the propagation 
   * criterion isn't reached.
   * @param ft the tensile strength of the material
   * @return true if the propagation criterion is reached and false if it isn't.
   * @throws Exception throws the exception
   */
  private boolean verifiesPropagationCriterionAtCrackFront(double ft) throws Exception {
    boolean result = false;
    List<double[]> iPointsList = new ArrayList<double[]>();
    if (this.isCohesiveCrack() && this.cohesivePropagationWasStarted) {
      result = true;
    } else {
      double tensileStrength = ft;
      int numberOfTipVertices = 0;
      int numberOfTipVerticesThatReachedPropagationCriteria = 0;
      ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
      while (currentTipVertices.hasNext()) {
        Vertex currentTipVertex = currentTipVertices.next();
        if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
          Element elmThatOwnsVertex = this.getElementThatOwnsPoint(currentTipVertex.getCoords().getCoords());
          currentTipVertex.setElementThatOwnsMe(elmThatOwnsVertex.getLabel());
          IPoint3d ptG = currentTipVertex.getCoords();
          double[] pga = ptG.getCoords();
          GFemElement elm = (GFemElement) elmThatOwnsVertex;
          double[] naturalCoords = elm.getNaturalCoords(new IPoint3d(pga)).getCoords();
          IVector stresses = elmThatOwnsVertex.getPointDualInternalVariables(naturalCoords);
          IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
          IMatrix stressTensor3d = new IMatrix(3, 3);
          for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
              stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
            }
          }
          IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
          IMatrix principalStresses = eigenValues.getD();
          double sigma1 = Double.NEGATIVE_INFINITY;
          for (int i = 0; i < principalStresses.getNumRow(); i++) {
            for (int j = 0; j < principalStresses.getNumCol(); j++) {
              if (i == j) {
                if (principalStresses.getElement(i, j) > sigma1) {
                  sigma1 = principalStresses.getElement(i, j);
                }
              }
            }
          }
          if (sigma1 >= tensileStrength) {
            numberOfTipVerticesThatReachedPropagationCriteria++;
          }
          iPointsList.add(pga);
          numberOfTipVertices++;
          System.out.println("Crack tip vertex " + currentTipVertex.getLabel());
          System.out.println("Maximum traction stress = " + Double.toString(sigma1));
          System.out.println("Tensile strength = " + Double.toString(tensileStrength));
          System.out.println("======================================");
        }
      }
      if (numberOfTipVerticesThatReachedPropagationCriteria > 0) {
        System.out.println("number of tip vertices = " + numberOfTipVertices);
        System.out.println("number of tip vertices that reached propagation criterion = " + numberOfTipVerticesThatReachedPropagationCriteria);
      }
      //result = numberOfTipVerticesThatReachedPropagationCriteria >= Math.round(0.5 * numberOfTipVertices); 
      result = numberOfTipVerticesThatReachedPropagationCriteria >= 1;
    }

    if (result == true) {
      if (!iPointsList.isEmpty()) {
        this.setIntegrationPointsForCrackInitiation(iPointsList);
      }
      if (this.isCohesiveCrack) {
        this.cohesivePropagationWasStarted = true;
      }
    }
    return result;
  }
  
  /**
   * Returns a list of integration points located ahead of the provided crack tip vertex and the element that owns the integration points.
   * @param crackTipVertex the provided crack tip vertex
   * @param currentCrackFrontAdvance the current crack front advance
   * @return a map containing a list of integration points located ahead of the provided crack tip vertex and the element that owns the integration points
   */
  private Map<Element, List<Degeneration>> getIntegrationPointsAheadOfCrackTipVertex(Vertex crackTipVertex, double currentCrackFrontAdvance) {
    Map<Element, List<Degeneration>> map = new HashMap<Element, List<Degeneration>>();
    double multFactor = 0.5;
    boolean stop = false;
    while (map.isEmpty() && !stop) {
      // plane 1
      IPoint3d pointPlane1 = crackTipVertex.getCoords(); 
      IVector normalPlane1 = crackTipVertex.getConormalVector().scale2(-1.0);
      //plane 2
      IVector p2 = crackTipVertex.getCoords().toVector();
      IVector dj2 = new IVector(3);
      dj2.set(crackTipVertex.getConormalVector());
      dj2.scale(currentCrackFrontAdvance);
      IVector refPosition2 = p2.add2(dj2.scale2(2.0 * multFactor));
      IPoint3d pointPlane2 = new IPoint3d(refPosition2.getVector());
      IVector normalPlane2 = crackTipVertex.getConormalVector();
      //plane 3
      IVector p3 = crackTipVertex.getCoords().toVector();
      IVector dj3 = new IVector(3);
      dj3.set(crackTipVertex.getNormalVector());
      dj3.scale(currentCrackFrontAdvance);
      IVector refPosition3 = p3.add2(dj3.scale2(-1.0 * multFactor));
      IPoint3d pointPlane3 = new IPoint3d(refPosition3.getVector());
      IVector normalPlane3 = crackTipVertex.getNormalVector().scale2(-1.0);
      //plane 4
      IVector p4 = crackTipVertex.getCoords().toVector();
      IVector dj4 = new IVector(3);
      dj4.set(crackTipVertex.getNormalVector());
      dj4.scale(currentCrackFrontAdvance);
      IVector refPosition4 = p4.add2(dj4.scale2(multFactor));
      IPoint3d pointPlane4 = new IPoint3d(refPosition4.getVector());
      IVector normalPlane4 = crackTipVertex.getNormalVector();
      
      IVector p = crackTipVertex.getCoords().toVector();
      IVector dj = new IVector(3);
      dj.set(crackTipVertex.getConormalVector());
      dj.scale(currentCrackFrontAdvance);
      IVector refPosition = p.add2(dj.scale2(multFactor));
      IPoint3d refPoint = new IPoint3d(refPosition.getVector());
      List<Degeneration> dgList = new ArrayList<Degeneration>();
      List<Element> elmsList = new ArrayList<Element>();
      Element elm = this.getElementThatOwnsPoint(refPoint.getCoords());
      if (elm == null) {
        stop = true;
      } else {
        elmsList.addAll(getNeighborsOf(elm));
        elmsList.add(0, elm);
      }
      boolean stopElms = false;
      ListIterator<Element> elms = elmsList.listIterator();
      while (elms.hasNext() && !stopElms) {
        Element el = elms.next();
        ListIterator<Degeneration> dgns = el.getDegenerations().listIterator();
        while (dgns.hasNext()) {
          Degeneration dg = (Degeneration) dgns.next(); 
          IPoint3d iPoint = dg.getRepresentation().getCartesianCoords();
          if (this.geometryHandler.pointIsInside4Planes(pointPlane1, normalPlane1, pointPlane2, normalPlane2, pointPlane3, normalPlane3, pointPlane4, normalPlane4, iPoint)) {
            dgList.add(dg);
          }
        }
        if (!dgList.isEmpty()) {
          map.put(el, dgList);
          stopElms = true;
        }
      }
      if (map.isEmpty()) {
        multFactor = multFactor * 2.0;
      }
    }
    return map;
  }
  
  /**
   * Returns a list of integration points located ahead of the provided crack tip vertex and the element that owns the integration points.
   * @param crackTipVertex the provided crack tip vertex
   * @param currentCrackFrontAdvance the current crack front advance
   * @return a map containing a list of integration points located ahead of the provided crack tip vertex and the element that owns the integration points
   */
  private Map<Element, List<Degeneration>> getClosestIntegrationPointsAheadOfCrackTipVertex(Vertex crackTipVertex, double currentCrackFrontAdvance) {
    Map<Element, List<Degeneration>> map = new HashMap<Element, List<Degeneration>>();
    double multFactor = 0.5;
    boolean stop = false;
    while (map.isEmpty() && !stop) {
      IVector p = crackTipVertex.getCoords().toVector();
      IVector dj = new IVector(3);
      dj.set(crackTipVertex.getConormalVector());
      dj.scale(currentCrackFrontAdvance);
      IVector refPosition = p.add2(dj.scale2(multFactor));
      IPoint3d refPoint = new IPoint3d(refPosition.getVector());
      double radius = multFactor * currentCrackFrontAdvance;
      List<Degeneration> dgList = new ArrayList<Degeneration>();
      List<Element> elmsList = new ArrayList<Element>();
      Element elm = this.getElementThatOwnsPoint(refPoint.getCoords());
      if (elm == null) {
        stop = true;
      } else {
        elmsList.addAll(getNeighborsOf(elm));
        elmsList.add(0, elm);
      }
      boolean stopElms = false;
      ListIterator<Element> elms = elmsList.listIterator();
      while (elms.hasNext() && !stopElms) {
        Element el = elms.next();
        ListIterator<Degeneration> dgns = el.getDegenerations().listIterator();
        while (dgns.hasNext()) {
          Degeneration dg = (Degeneration) dgns.next();
          //INaturalCoords nCoords = dg.getRepresentation().getNaturalcoords();
          //IVector cCoords = el.getCartesianPointCoords(nCoords.toDouble()); 
          IPoint3d iPoint = dg.getRepresentation().getCartesianCoords();
          if (this.geometryHandler.pointIsInsideSphere(iPoint, refPoint, radius) && 
              this.geometryHandler.pointIsAbovePlane(iPoint.getX(), iPoint.getY(), iPoint.getZ(), p.getVector(), crackTipVertex.getConormalVector().getVector())) {
            dgList.add(dg);
          }
        }
        if (!dgList.isEmpty()) {
          map.put(el, dgList);
          stopElms = true;
        }
      }
      if (map.isEmpty()) {
        multFactor = multFactor * 2.0;
      }
    }
    return map;
  }

  /**
   * Returns the path of the vtk file containing the partial surface discontinuity front updated after propagation
   * and located inside solid boundaries.
   * @return the partial surface discontinuity
   */
  public String getPartialSurfaceFrontInsideBoundaries() {
    return partialSurfaceFrontInsideBoundaries;
  }

  /**
   * Sets the path of the vtk file containing the partial surface discontinuity front updated after propagation
   * and located inside solid boundaries.
   * @param partialUpdatedSurface the partial surface discontinuity to set
   */
  public void setPartialSurfaceFrontInsideBoundaries(String partialUpdatedSurface) {
    this.partialSurfaceFrontInsideBoundaries = partialUpdatedSurface;
  }

  /**
   * Returns the path of the vtk file containing the partial surface discontinuity front updated after propagation
   * and located outside solid boundaries.
   * @return the partialSurfaceFrontOutsideBoundaries
   */
  public String getPartialSurfaceFrontOutsideBoundaries() {
    return partialSurfaceFrontOutsideBoundaries;
  }

  /**
   * Sets the path of the vtk file containing the partial surface discontinuity front updated after propagation
   * and located outside solid boundaries.
   * @param partialSurfaceFrontOutsideBoundaries the partialSurfaceFrontOutsideBoundaries to set
   */
  public void setPartialSurfaceFrontOutsideBoundaries(String partialSurfaceFrontOutsideBoundaries) {
    this.partialSurfaceFrontOutsideBoundaries = partialSurfaceFrontOutsideBoundaries;
  }

  /**
   * Returns the path of the vtk file containing the total surface discontinuity updated after propagation.
   * @return the totalUpdatedSurface
   */
  public String getTotalUpdatedSurfaceInsideBoundaries() {
    return totalUpdatedSurfaceInsideBoundaries;
  }

  /**
   * Sets the path of the vtk file containing the total surface discontinuity updated after propagation.
   * @param totalUpdatedSurface the totalUpdatedSurface to set
   */
  public void setTotalUpdatedSurfaceInsideBoundaries(String totalUpdatedSurface) {
    this.totalUpdatedSurfaceInsideBoundaries = totalUpdatedSurface;
  }

  /**
   * Returns the path of the vtk file containing the total surface discontinuity updated after propagation
   * and located outside solid boundaries.
   * @return the totalUpdatedSurfaceOutsideBoundaries
   */
  public String getTotalUpdatedSurfaceOutsideBoundaries() {
    return totalUpdatedSurfaceOutsideBoundaries;
  }

  /**
   * Sets the path of the vtk file containing the total surface discontinuity updated after propagation
   * and located outside solid boundaries.
   * @param totalUpdatedSurfaceOutsideBoundaries the totalUpdatedSurfaceOutsideBoundaries to set
   */
  public void setTotalUpdatedSurfaceOutsideBoundaries(String totalUpdatedSurfaceOutsideBoundaries) {
    this.totalUpdatedSurfaceOutsideBoundaries = totalUpdatedSurfaceOutsideBoundaries;
  }
  
  /**
   * Offsets the crack front surface in such a way that it keeps its boundaries outside the solid's boundaries.
   * This is needed when the surface's boundaries are located on solid's boundaries. The way to accomplish such task 
   * is by applying a SIF (Stress Intensity Factor) value to the vertices located outside of the solid domain.
   */
  private void offsetSurfaceDiscontinuityFront() {
    List<Vertex> surfaceTipVertices = new ArrayList<Vertex>();
    surfaceTipVertices.addAll(this.getSurfaceTip());
    List<Vertex> outsideVertices1 = new ArrayList<Vertex>();
    Vertex nearBoundaryVertex1 = null;
    ListIterator<Vertex> tipVertices = this.getSurfaceTip().listIterator();
    boolean stop = false;
    while (tipVertices.hasNext() && !stop) {
      Vertex tipVtx = tipVertices.next();
      if (tipVtx.isOutsideBoundaries()) {
        outsideVertices1.add(tipVtx);
        surfaceTipVertices.remove(tipVtx);
      } else if (tipVtx.isOnBoundary() || tipVtx.isInsideBoundaries()) {
        if (tipVtx.getCrackDeflectionAnglePhi() != 0 && tipVtx.getCrackDeflectionAnglePsi() != 0) {
          nearBoundaryVertex1 = tipVtx;
          stop = true;
        } else {
          outsideVertices1.add(tipVtx);
        }
        surfaceTipVertices.remove(tipVtx);
      }
    }
    
    stop = false;
    Vertex nearBoundaryVertex2 = null;
    List<Vertex> outsideVertices2 = new ArrayList<Vertex>();
    outsideVertices2.addAll(surfaceTipVertices);
    tipVertices = surfaceTipVertices.listIterator();
    while (tipVertices.hasNext() && !stop) {
      Vertex tipVtx = tipVertices.next();
      if (tipVtx.isInsideBoundaries() || tipVtx.isOnBoundary()) {
        outsideVertices2.remove(tipVtx);
      } else if (tipVtx.isOutsideBoundaries()) {
        nearBoundaryVertex2 = tipVertices.previous();
        if (nearBoundaryVertex2.getCrackDeflectionAnglePhi() == 0 && nearBoundaryVertex2.getCrackDeflectionAnglePsi() == 0) {
          nearBoundaryVertex2 = tipVertices.previous();
          outsideVertices2.add(nearBoundaryVertex2);
        }
        stop = true;
      }
    }
    
    tipVertices = outsideVertices1.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVtx = tipVertices.next();
      if (nearBoundaryVertex1 != null) {
        tipVtx.setNormalVector(nearBoundaryVertex1.getNormalVector());
        tipVtx.setTangentVector(nearBoundaryVertex1.getTangentVector());
        tipVtx.setConormalVector(nearBoundaryVertex1.getConormalVector());
        tipVtx.setCrackDeflectionAnglePhi(nearBoundaryVertex1.getCrackDeflectionAnglePhi());
        tipVtx.setCrackDeflectionAnglePsi(nearBoundaryVertex1.getCrackDeflectionAnglePsi());
      }
    }
    
    tipVertices = outsideVertices2.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVtx = tipVertices.next();
      if (nearBoundaryVertex2 != null) {
        tipVtx.setNormalVector(nearBoundaryVertex2.getNormalVector());
        tipVtx.setTangentVector(nearBoundaryVertex2.getTangentVector());
        tipVtx.setConormalVector(nearBoundaryVertex2.getConormalVector());
        tipVtx.setCrackDeflectionAnglePhi(nearBoundaryVertex2.getCrackDeflectionAnglePhi());
        tipVtx.setCrackDeflectionAnglePsi(nearBoundaryVertex2.getCrackDeflectionAnglePsi());
      }
    }
  }
  
  /**
   * Sets the provided list of points in ascending order.
   * @param listOfPoints the provided list of points
   */
  public void setPointsInAscendingOrder(List<Point_3> listOfPoints) {
    Point_3 endPoint1 = getReferencePointFurtherFromCentroid(listOfPoints);
    Point_3 endPoint2 = getPointFurtherFromProvidedPoint(endPoint1, listOfPoints);
    List<Point_3> endPoints = new ArrayList<Point_3>();
    endPoints.add(endPoint1);
    endPoints.add(endPoint2);
    double minX = Double.MAX_VALUE;
    double minY = Double.MAX_VALUE;
    double minZ = Double.MAX_VALUE;
    ListIterator<Point_3> endPointsIt = endPoints.listIterator();
    while (endPointsIt.hasNext()) {
      Point_3 endPoint = endPointsIt.next();
      if (endPoint.x() < minX) {
        minX = endPoint.x();
      }
      if (endPoint.y() < minY) {
        minY = endPoint.y();
      }
      if (endPoint.z() < minZ) {
        minZ = endPoint.z();
      }
    }
    double tolerance = 1.0e-5;
    Point_3 refPoint = new Point_3(-1.0e8, -1.0e8, -1.0e8);
    endPointsIt = endPoints.listIterator();
    while (endPointsIt.hasNext()) {
      Point_3 endPoint = endPointsIt.next();
      if (Math.abs(endPoint.x() - minX) < tolerance &&  Math.abs(endPoint.y() - minY) < tolerance && Math.abs(endPoint.z() - minZ) < tolerance) {
        refPoint = endPoint;
      } else if ((Math.abs(endPoint.x() - minX) < tolerance && Math.abs(endPoint.y() - minY) < tolerance) 
          || (Math.abs(endPoint.x() - minX) < tolerance && Math.abs(endPoint.z() - minZ) < tolerance) 
          || (Math.abs(endPoint.y() - minY) < tolerance && Math.abs(endPoint.z() - minZ) < tolerance)) {
        refPoint = endPoint;
      } 
    }
    
    Set<Point_3> points = new HashSet<Point_3>();
    points.addAll(listOfPoints);
    // distances
    final Map<Point_3, Double> distanceCache = new IdentityHashMap<Point_3, Double>();
    for (Point_3 point : points) {
      distanceCache.put(point, CGAL.Kernel.CGAL_Kernel.squared_distance(refPoint, point));
    }
    // sort
    List<Point_3> tmp = new ArrayList<Point_3>(points);
    Collections.sort(tmp, new Comparator<Point_3>() {
      @Override
      public int compare(Point_3 o1, Point_3 o2) {
        return Double.compare(distanceCache.get(o1),
            distanceCache.get(o2));
      }
    });
    listOfPoints.clear();
    listOfPoints.addAll(tmp);
  }
  
  /**
   * Sets the provided list of points in descending order.
   * @param listOfPoints the provided list of points
   */
  public void setPointsInDescendingOrder(List<Point_3> listOfPoints) {
    Point_3 endPoint1 = getReferencePointFurtherFromCentroid(listOfPoints);
    Point_3 endPoint2 = getPointFurtherFromProvidedPoint(endPoint1, listOfPoints);
    List<Point_3> endPoints = new ArrayList<Point_3>();
    endPoints.add(endPoint1);
    endPoints.add(endPoint2);
    double maxX = -1.0 * Double.MAX_VALUE;
    double maxY = -1.0 * Double.MAX_VALUE;
    double maxZ = -1.0 * Double.MAX_VALUE;
    ListIterator<Point_3> endPointsIt = endPoints.listIterator();
    while (endPointsIt.hasNext()) {
      Point_3 endPoint = endPointsIt.next();
      if (endPoint.x() > maxX) {
        maxX = endPoint.x();
      }
      if (endPoint.y() > maxY) {
        maxY = endPoint.y();
      }
      if (endPoint.z() > maxZ) {
        maxZ = endPoint.z();
      }
    }
    double tolerance = 1.0e-5;
    Point_3 refPoint = new Point_3(1.0e8, 1.0e8, 1.0e8);
    endPointsIt = endPoints.listIterator();
    while (endPointsIt.hasNext()) {
      Point_3 endPoint = endPointsIt.next();
      if (Math.abs(endPoint.x() - maxX) < tolerance &&  Math.abs(endPoint.y() - maxY) < tolerance && Math.abs(endPoint.z() - maxZ) < tolerance) {
        refPoint = endPoint;
      } else if ((Math.abs(endPoint.x() - maxX) < tolerance && Math.abs(endPoint.y() - maxY) < tolerance) 
          || (Math.abs(endPoint.x() - maxX) < tolerance && Math.abs(endPoint.z() - maxZ) < tolerance) 
          || (Math.abs(endPoint.y() - maxY) < tolerance && Math.abs(endPoint.z() - maxZ) < tolerance)) {
        refPoint = endPoint;
      } 
    }
    
    Set<Point_3> points = new HashSet<Point_3>();
    points.addAll(listOfPoints);
    // distances
    final Map<Point_3, Double> distanceCache = new IdentityHashMap<Point_3, Double>();
    for (Point_3 point : points) {
      distanceCache.put(point, CGAL.Kernel.CGAL_Kernel.squared_distance(refPoint, point));
    }
    // sort
    List<Point_3> tmp = new ArrayList<Point_3>(points);
    Collections.sort(tmp, new Comparator<Point_3>() {
      @Override
      public int compare(Point_3 o1, Point_3 o2) {
        return Double.compare(distanceCache.get(o1),
            distanceCache.get(o2));
      }
    });
    listOfPoints.clear();
    listOfPoints.addAll(tmp);
  }

  private void orderingSurfaceTipVertices() {
    Vertex refVtx = getReferenceVertexFarFromSurfaceTipCentroid();
    
    Set<Vertex> points = new HashSet<Vertex>();
    points.addAll(this.getSurfaceTip());
    // distances
    final Map<Vertex, Double> distanceCache = new IdentityHashMap<Vertex, Double>();
    for (Vertex point : points) {
      distanceCache.put(point, refVtx.getCoords().distance(point.getCoords()));
    }
    // sort
    List<Vertex> tmp = new ArrayList<Vertex>(points);
    Collections.sort(tmp, new Comparator<Vertex>() {
      @Override
      public int compare(Vertex o1, Vertex o2) {
        return Double.compare(distanceCache.get(o1),
            distanceCache.get(o2));
      }
    });
    this.surfaceTip.clear();
    this.surfaceTip.addAll(tmp);
    
    Set<FacetEdge> edges = new HashSet<FacetEdge>();
    edges.addAll(this.getSurfaceTipEdges());
    // distances
    final Map<FacetEdge, Double> distanceCacheEdges = new IdentityHashMap<FacetEdge, Double>();
    for (FacetEdge edge : edges) {
      ListIterator<Vertex> unorderedVertices = edge.getMyVertices().listIterator();
      double minorDist = Double.MAX_VALUE;
      while (unorderedVertices.hasNext()) {
        Vertex unordVertex = unorderedVertices.next();
        if (refVtx.getCoords().distance(unordVertex.getCoords()) < minorDist) {
          minorDist = refVtx.getCoords().distance(unordVertex.getCoords());
        }
      }
      distanceCacheEdges.put(edge, minorDist);
    }
    // sort
    List<FacetEdge> tmpEdges = new ArrayList<FacetEdge>(edges);
    Collections.sort(tmpEdges, new Comparator<FacetEdge>() {
      @Override
      public int compare(FacetEdge o1, FacetEdge o2) {
        return Double.compare(distanceCacheEdges.get(o1),
            distanceCacheEdges.get(o2));
      }
    });
    this.surfaceTipEdges.clear();
    this.surfaceTipEdges.addAll(tmpEdges);
  }
  
  /**
   * Returns the vertex located far from the centroid of the points belonging to the surface tip.
   * @return the vertex located at beginning/end of the aligned path formed by the surface tip vertices.
   */
  private Vertex getReferenceVertexFarFromSurfaceTipCentroid() {
    double x = 0;
    double y = 0;
    double z = 0;
    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      x = x + tipVertex.getCoords().getX();
      y = y + tipVertex.getCoords().getY();
      z = z + tipVertex.getCoords().getZ();
    }
    double xm = x / ((double) this.surfaceTip.size());
    double ym = y / ((double) this.surfaceTip.size());
    double zm = z / ((double) this.surfaceTip.size());
    double maxDist = 0;
    IPoint3d centroid = new IPoint3d(xm, ym, zm);
    Vertex result = null;
    tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      if (centroid.distance(tipVertex.getCoords()) > maxDist) {
        result = tipVertex;
        maxDist = centroid.distance(tipVertex.getCoords());
      }
    }
    return result;
  }
  
  /**
   * Returns the vertex located closer to the centroid of the points belonging to the surface tip.
   * @param providedCrackTipVertices the provided crack tip vertices
   * @return the vertex located at the center of the aligned path formed by the surface tip vertices.
   */
  private Vertex getReferenceVertexCloserToSurfaceTipCentroid(List<Vertex> providedCrackTipVertices) {
    double x = 0;
    double y = 0;
    double z = 0;
    ListIterator<Vertex> tipVertices = providedCrackTipVertices.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      x = x + tipVertex.getCoords().getX();
      y = y + tipVertex.getCoords().getY();
      z = z + tipVertex.getCoords().getZ();
    }
    double xm = x / ((double) providedCrackTipVertices.size());
    double ym = y / ((double) providedCrackTipVertices.size());
    double zm = z / ((double) providedCrackTipVertices.size());
    double maxDist = Double.MAX_VALUE;
    IPoint3d centroid = new IPoint3d(xm, ym, zm);
    Vertex result = null;
    if (providedCrackTipVertices.size() <= 2) {
      result = new Vertex();
      result.setCoords(centroid);
      result.setConormalVector(globalCrackFrontConormalVector);
    } else {
      tipVertices = providedCrackTipVertices.listIterator();
      while (tipVertices.hasNext()) {
        Vertex tipVertex = tipVertices.next();
        if (centroid.distance(tipVertex.getCoords()) < maxDist) {
          result = tipVertex;
          maxDist = centroid.distance(tipVertex.getCoords());
        }
      }
    }
    return result;
  }
  
  /**
   * Returns the vertex located closer to the centroid of the points belonging to the surface tip.
   * @return the vertex located at the center of the aligned path formed by the surface tip vertices.
   */
  private Vertex getReferenceVertexCloserToSurfaceTipCentroid() {
    double x = 0;
    double y = 0;
    double z = 0;
    ListIterator<Vertex> tipVertices = this.surfaceTip.listIterator();
    while (tipVertices.hasNext()) {
      Vertex tipVertex = tipVertices.next();
      x = x + tipVertex.getCoords().getX();
      y = y + tipVertex.getCoords().getY();
      z = z + tipVertex.getCoords().getZ();
    }
    double xm = x / ((double) this.surfaceTip.size());
    double ym = y / ((double) this.surfaceTip.size());
    double zm = z / ((double) this.surfaceTip.size());
    double maxDist = Double.MAX_VALUE;
    IPoint3d centroid = new IPoint3d(xm, ym, zm);
    Vertex result = null;
    if (this.surfaceTip.size() <= 2) {
      result = new Vertex();
      result.setCoords(centroid);
      result.setConormalVector(globalCrackFrontConormalVector);
    } else {
      tipVertices = this.surfaceTip.listIterator();
      while (tipVertices.hasNext()) {
        Vertex tipVertex = tipVertices.next();
        if (centroid.distance(tipVertex.getCoords()) < maxDist) {
          result = tipVertex;
          maxDist = centroid.distance(tipVertex.getCoords());
        }
      }
    }
    return result;
  }
  
  /**
   * Returns the reference point further from centroid of the provided list of points.
   * @param listOfPoints the provided list of points
   * @return the reference point further from centroid of the provided list of points
   */
  private Point_3 getReferencePointFurtherFromCentroid(List<Point_3> listOfPoints) {
    double x = 0;
    double y = 0;
    double z = 0;
    ListIterator<Point_3> points = listOfPoints.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      x = x + point.x();
      y = y + point.y();
      z = z + point.z();
    }
    double xm = x / ((double) listOfPoints.size());
    double ym = y / ((double) listOfPoints.size());
    double zm = z / ((double) listOfPoints.size());
    Point_3 centroid = new Point_3(xm, ym, zm);
    double maxDist = 0;
    Point_3 result = null;
    if (listOfPoints.size() == 1) {
      result = listOfPoints.get(0);
    } else {
      points = listOfPoints.listIterator();
      while (points.hasNext()) {
        Point_3 point = points.next();
        if (CGAL.Kernel.CGAL_Kernel.squared_distance(centroid, point) > maxDist) {
          result = point;
          maxDist = CGAL.Kernel.CGAL_Kernel.squared_distance(centroid, point);
        }
      }
    }
    return result;
  }
  
  /**
   * Returns the point of the provided list of points further from provided reference point.
   * @param pointRef the provided reference point
   * @param listOfPoints the provided list of points
   * @return the point of the provided list of points further from provided reference point
   */
  private Point_3 getPointFurtherFromProvidedPoint(Point_3 pointRef, List<Point_3> listOfPoints) {
    double maxDist = 0;
    Point_3 result = null;
    if (listOfPoints.size() == 1) {
      result = listOfPoints.get(0);
    } else {
      ListIterator<Point_3> points = listOfPoints.listIterator();
      while (points.hasNext()) {
        Point_3 point = points.next();
        if (CGAL.Kernel.CGAL_Kernel.squared_distance(pointRef, point) > maxDist) {
          result = point;
          maxDist = CGAL.Kernel.CGAL_Kernel.squared_distance(pointRef, point);
        }
      }
    }
    return result;
  }
  
  /**
   * Returns the vertex of the provided list of vertices nearest from provided reference vertex.
   * @param vertexRef the provided reference vertex
   * @param listOfVertices the provided list of vertices
   * @return the vertex of the provided list of vertices nearest from provided reference vertex
   */
  private Vertex getVertexNearestFromProvidedVertex(Vertex vertexRef, List<Vertex> listOfVertices) {
    double minDist = Double.MAX_VALUE;
    Point_3 pointRef = new Point_3(vertexRef.getCoords().getX(), vertexRef.getCoords().getY(), vertexRef.getCoords().getZ());
    Vertex result = null;
    if (listOfVertices.size() > 1) {
      ListIterator<Vertex> points = listOfVertices.listIterator();
      while (points.hasNext()) {
        Vertex point = points.next();
        double currentDist = CGAL.Kernel.CGAL_Kernel.squared_distance(pointRef, new Point_3(point.getCoords().getX(), point.getCoords().getY(), point.getCoords().getZ()));
        if (currentDist < minDist) {
          result = point;
          minDist = currentDist;
        }
      }
    }
    return result;
  }
  
  /**
   * Returns the vertex of the provided list of vertices nearest from provided reference vertex.
   * @param providedPoint the provided point
   * @param listOfVertices the provided list of vertices
   * @return the vertex of the provided list of vertices nearest from provided point
   */
  public Vertex getVertexNearestFromProvidedPoint(Point_3 providedPoint, List<Vertex> listOfVertices) {
    double minDist = Double.MAX_VALUE;
    Vertex result = null;
    if (listOfVertices.size() > 1) {
      ListIterator<Vertex> points = listOfVertices.listIterator();
      while (points.hasNext()) {
        Vertex point = points.next();
        double currentDist = CGAL.Kernel.CGAL_Kernel.squared_distance(providedPoint, new Point_3(point.getCoords().getX(), point.getCoords().getY(), point.getCoords().getZ()));
        if (currentDist < minDist) {
          result = point;
          minDist = currentDist;
        }
      }
    }
    return result;
  }
  
  private static List<Double> getOutliers(List<Double> input) {
    List<Double> output = new ArrayList<Double>();
    List<Double> data1 = new ArrayList<Double>();
    List<Double> data2 = new ArrayList<Double>();
    if (input.size() % 2 == 0) {
      data1 = input.subList(0, input.size() / 2);
      data2 = input.subList(input.size() / 2, input.size());
    } else {
      data1 = input.subList(0, input.size() / 2);
      data2 = input.subList(input.size() / 2 + 1, input.size());
    }
    double q1 = getMedian(data1);
    double q3 = getMedian(data2);
    double iqr = q3 - q1;
    double lowerFence = q1 - 1.5 * iqr;
    double upperFence = q3 + 1.5 * iqr;
    for (int i = 0; i < input.size(); i++) {
      if (input.get(i) < lowerFence || input.get(i) > upperFence) {
        output.add(input.get(i));
      }
    }
    return output;
  }

  private static double getMedian(List<Double> data) {
    if (data.size() % 2 == 0) {
      return (data.get(data.size() / 2) + data.get(data.size() / 2 - 1)) / 2;
    } else {
      return data.get(data.size() / 2);
    }

  }
  
  private static void removeOutliers(List<Point_3> newCrackTipPoints) {
    List<Double> xData = new ArrayList<Double>();
    List<Double> yData = new ArrayList<Double>();
    List<Double> zData = new ArrayList<Double>();
    List<Point_3> newCrackTipPointsCopy = new ArrayList<Point_3>();
    newCrackTipPointsCopy.addAll(newCrackTipPoints);
    ListIterator<Point_3> newCrackTipPointsCopyIterator = newCrackTipPointsCopy.listIterator();
    while (newCrackTipPointsCopyIterator.hasNext()) {
      Point_3 crackTipPoint = newCrackTipPointsCopyIterator.next();
      xData.add(crackTipPoint.x());
      yData.add(crackTipPoint.y());
      zData.add(crackTipPoint.z());
    }
    Collections.sort(xData);
    List<Double> xOutliers = getOutliers(xData);
    Collections.sort(yData);
    List<Double> yOutliers = getOutliers(yData);
    Collections.sort(zData);
    List<Double> zOutliers = getOutliers(zData);
    newCrackTipPointsCopyIterator = newCrackTipPointsCopy.listIterator();
    while (newCrackTipPointsCopyIterator.hasNext()) {
      Point_3 crackTipPoint = newCrackTipPointsCopyIterator.next();
      double x = crackTipPoint.x();
      double y = crackTipPoint.y();
      double z = crackTipPoint.z();
      if (xOutliers.contains(x) || yOutliers.contains(y) || zOutliers.contains(z)) {
        newCrackTipPoints.remove(crackTipPoint);
        System.out.println();
        System.out.println("The point " + crackTipPoint.toString() + " was classified as an outlier and was removed from crack tip points list");
      }
    }
  }
  
  /**
   * Calculates the signed area from a polygon with n vertices, where n >= 3.
   * @author Kelson Wolff
   *
   */
  public static class PolygonSignedArea {

    private double det(double[][] p) {
      return (p[0][0] * p[1][1] * p[2][2] + p[0][1] * p[1][2] * p[2][0] + p[0][2] * p[1][0] * p[2][1] 
          - p[0][2] * p[1][1] * p[2][0] - p[0][1] * p[1][0] * p[2][2] - p[0][0] * p[1][2] * p[2][1]);
    }

    /**
     * Returns the unit normal vector of plane defined by points a, b, and c.
     * @param a point a
     * @param b point b
     * @param c point c
     * @return the unit normal vector of plane defined by points a, b, and c
     */
    private double[] unitNormal(double[] a, double[] b, double[] c) {
      double[][] m1 = {{1.0, a[1], a[2]},
          {1.0, b[1], b[2]},
          {1.0, c[1], c[2]}};
      double[][] m2 = {{a[0], 1.0, a[2]},
          {b[0], 1.0, b[2]},
          {c[0], 1.0, c[2]}};
      double[][] m3 = {{a[0], a[1], 1.0},
          {b[0], b[1], 1.0},
          {c[0], c[1], 1.0}};
      double x = det(m1);
      double y = det(m2);
      double z = det(m3);
      double magnitude = Math.sqrt(Math.pow(x, 2.0) + Math.pow(y, 2.0) + Math.pow(z, 2.0));
      double[] result = {x / magnitude, y / magnitude, z / magnitude};
      return result;
    }

    private double dot(double[] a, double[] b) {
      return (a[0] * b[0] + a[1] * b[1] + a[2] * b[2]);
    }

    private double[] cross(double[] a, double[] b) {
      double x = a[1] * b[2] - a[2] * b[1];
      double y = a[2] * b[0] - a[0] * b[2];
      double z = a[0] * b[1] - a[1] * b[0];
      double[] result = {x, y, z};
      return result;
    }

    /**
     * Returns the area of the provided polygon.
     * @param poly the provided polygon
     * @return the area of the provided polygon
     */
    public double area(List<double[]> poly) {
      double result = 0;
      if (poly.size() < 3) {
        System.out.println("not a plane - no area");
        return 0;
      } else {
        double[] total = {0, 0, 0};
        for (int i = 0 ; i < poly.size(); i++) {
          double[] vi1 = poly.get(i);
          double[] vi2;
          double[] prod;
          if (i == poly.size() - 1) {
            vi2 = poly.get(0);
          } else {
            vi2 = poly.get(i + 1);
          }
          prod = cross(vi1, vi2);
          total[0] += prod[0];
          total[1] += prod[1];
          total[2] += prod[2];
          result = dot(total, unitNormal(poly.get(0), poly.get(1), poly.get(2)));
        }
        return (result / 2.0);
      }
    }
  }
  
  private void updateVerticesStatus() {
    Surface3d surfaceGeometry = this.getSurfaceGeometry();
    List<Vertex> vertices = surfaceGeometry.getMyVertices();
    List<Vertex> nonTipVertices = new ArrayList<Vertex>();
    nonTipVertices.addAll(vertices);
    List<Vertex> tipVertices = this.getSurfaceTip();
    if (!tipVertices.isEmpty()) {
      nonTipVertices.removeAll(tipVertices);
    }
    ListIterator<Vertex> vts = nonTipVertices.listIterator();
    while (vts.hasNext()) {
      Vertex vt = vts.next();
      vt.setTipVertex(false);
    }
  }
  
  /**
   * Remove the "points to remove" from provided list of points.
   * @param providedList the provided list of points
   * @param pointsToRemove the points to remove
   */
  private void removePointsFromList(List<Point_3> providedList, List<Point_3> pointsToRemove) {
    double tolerance = 0.001;
    List<Point_3> auxiliarList = new ArrayList<Point_3>();
    auxiliarList.addAll(providedList);
    ListIterator<Point_3> points = auxiliarList.listIterator();
    while (points.hasNext()) {
      Point_3 point = points.next();
      ListIterator<Point_3> pointsToRemoveIt = pointsToRemove.listIterator();
      while (pointsToRemoveIt.hasNext()) {
        Point_3 pointToRemove = pointsToRemoveIt.next();
        if (Math.abs(point.x() - pointToRemove.x()) < tolerance && Math.abs(point.y() - pointToRemove.y()) < tolerance
            && Math.abs(point.z() - pointToRemove.z()) < tolerance) {
          providedList.remove(point);
        }
      }
    }
  }
  
  private static double round(double value, int places) {
    if (places < 0) {
      throw new IllegalArgumentException();
    }

    BigDecimal bd = new BigDecimal(Double.toString(value));
    bd = bd.setScale(places, RoundingMode.HALF_UP);
    return bd.doubleValue();
  }

  /**
   * Returns the scale factor used to scale the displaced mesh.
   * @return the displacedMeshScaleFactor
   */
  public double getDisplacedMeshScaleFactor() {
    return displacedMeshScaleFactor;
  }
  
  /**
   * Returns the displacement for the provided point.
   * @param b global coordinates of the provided point
   * @param e1 is the element that owns the provided point
   * @param pointIsAbove the value for the provided point position: above or below the surface discontinuity 
   * @param r the radius, in local system of the surface discontinuity tip, measured from the provided point to the surface discontinuity tip.
   * @param phi the angle, in local system of the surface discontinuity tip, measured from the provided point to the surface discontinuity tip.
   * @return the displacement for the provided point
   */
  public IMatrix giveMeDisplacement(double[] b, Element e1, Integer pointIsAbove, double r, double phi) {
    double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1], b[2])).getCoords();
    double[] nodalDisplacementOnDouble = e1.getStateVariables();
    IMatrix shapeFunction = ((EnrichedShape3D) e1.getShape()).getShapeFunctionForDisplacedMesh(g, e1, pointIsAbove, r, phi);
    IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
    IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
    IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
    IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
    IVector displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    return displacement.toMatrix();
  }

  /**
   * Returns the list of the integration points used for crack initiation computations.
   * @return the integrationPointsForCrackInitiation
   */
  public List<double[]> getIntegrationPointsForCrackInitiation() {
    return integrationPointsForCrackInitiation;
  }

  /**
   * Sets the list of the integration points used for crack initiation computations.
   * @param integrationPointsForCrackInitiation the integrationPointsForCrackInitiation to set
   */
  public void setIntegrationPointsForCrackInitiation(List<double[]> integrationPointsForCrackInitiation) {
    this.integrationPointsForCrackInitiation = integrationPointsForCrackInitiation;
  }
  
  public List<double[]> getCohesiveCrackIntegrationPoints() {
    List<double[]> cohesiveIPsList = new ArrayList<double[]>();
    ListIterator<Element> elements = this.getElemDiscontinuity().listIterator();
    while (elements.hasNext()) {
      Element e = elements.next();
      ArrayList<String> keys = new ArrayList<String>();
      keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
      ListIterator<String> keysIt = keys.listIterator();
      while (keysIt.hasNext()) {
        String key = keysIt.next();
        ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(key).listIterator();
        while (gns.hasNext()) {
          Degeneration degeneration = gns.next();
          Representation representation = degeneration.getRepresentation();
          double[] iPCoords = new double[3];
          iPCoords[0] = representation.getCartesianCoords().getX();
          iPCoords[1] = representation.getCartesianCoords().getY();
          iPCoords[2] = representation.getCartesianCoords().getZ();
          cohesiveIPsList.add(iPCoords);
        }
      }
    }
    return cohesiveIPsList;
  }
  
  /**
   * Testing function.
   */
  @SuppressWarnings("unchecked")
  public void buildTrianglesInElementsForCrackSurfaceIntegration() {
    double tolerance = 1.0e-6;
    StringBuilder path = new StringBuilder(this.filePathFromPersistence);
    path.append("INTEGRATION_ON_CRACK").append(File.separator);
    File directory = new File(String.valueOf(path));
    if (!directory.exists()) {
      directory.mkdir();
    }
    ListIterator<Element> elements = this.elemDiscontinuity.listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int separated = (int) element.getElementValues("mTetrahedronIsSeparated");
      int partSeparated = (int) element.getElementValues("mTetrahedronIsPartiallySeparated");
      Vector<IMatrix> mPoints = (Vector<IMatrix>) element.getElementValues("mPoints");
      if (separated == 1 || partSeparated == 1) {
        List<Point_3> surfacePointsInsideElm = new ArrayList<Point_3>();
        double pX = Double.MAX_VALUE;
        double pY = Double.MAX_VALUE;
        double pZ = Double.MAX_VALUE;
        Point_3 refPoint = new Point_3(pX, pY, pZ);
        for (int i = 4; i < mPoints.size(); i++) {
          IMatrix point = mPoints.get(i);
          double x = point.getElement(0, 0);
          double y = point.getElement(1, 0);
          double z = point.getElement(2, 0);
          Point_3 cPoint = new Point_3(x, y, z);
          if (!cPoint.equals(refPoint)) {  
            refPoint = cPoint;
            surfacePointsInsideElm.add(cPoint);
          }
        }
        List<Point_3> surfacePointsInsideElmRef = new ArrayList<Point_3>();
        surfacePointsInsideElmRef.addAll(surfacePointsInsideElm);
        ListIterator<Point_3> it = surfacePointsInsideElm.listIterator(); 
        List<Point_3> surfacePointsInsideElmFinal = new ArrayList<Point_3>();
        surfacePointsInsideElmFinal.addAll(surfacePointsInsideElm);
        List<Point_3> surfacePointsToBeRemoved = new ArrayList<Point_3>();
        while (it.hasNext()) {
          Point_3 p = it.next();
          ListIterator<Point_3> itRef = surfacePointsInsideElmRef.listIterator();
          while (itRef.hasNext()) {
            Point_3 pRef = itRef.next();
            if (p.hashCode() != pRef.hashCode() && Math.abs(pRef.x() - p.x()) < tolerance 
                && Math.abs(pRef.y() - p.y()) < tolerance && Math.abs(pRef.z() - p.z()) < tolerance) {
              surfacePointsInsideElmFinal.remove(pRef);
              surfacePointsToBeRemoved.add(p);
            }
          }
          surfacePointsInsideElmRef.removeAll(surfacePointsToBeRemoved);
        }
        
        List<Point_3> surfacePointsInsideElmFinalTest = new ArrayList<Point_3>();
        surfacePointsInsideElmFinalTest.addAll(surfacePointsInsideElmFinal);
        
        /*Iterator<Point_3> pointIterator = surfacePointsInsideElmFinalTest.iterator();
        long nbOfneighbors = 5;
        CGAL.Point_set_processing_3.CGAL_Point_set_processing_3.jet_smooth_point_set(pointIterator, nbOfneighbors);
        double removedPercentage = 0.10;
        double epsilon = 0.5;
        CGAL.Point_set_processing_3.CGAL_Point_set_processing_3.random_simplify_point_set(pointIterator, removedPercentage);
        CGAL.Point_set_processing_3.CGAL_Point_set_processing_3.grid_simplify_point_set(pointIterator, epsilon);*/ 
        
        Polyhedron_3 crack = this.geometryHandler.advancingFrontSurfaceReconstruction(surfacePointsInsideElmFinalTest);
        Facet facet = this.getSurfaceGeometry().getMyFacets().get(0);
        double targetEdgeLength = 0.5 * Math.sqrt(facet.getMyArea());
        int nbIter = 4;
        this.geometryHandler.isotropicRemeshing(crack, targetEdgeLength, nbIter);
        
        if (crack.size_of_facets() > 0) {
          this.geometryHandler.loadSurface3dFromPolyhedron(this.surfaceAuxiliary, crack);
          this.geometryHandler.purgeFaultyTrianglesFromSurface3d(surfaceAuxiliary, 0, Math.PI / 2.4, null);
          this.surfaceAuxiliary.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
          this.surfaceAuxiliary.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
          StringBuilder fileName = new StringBuilder(path);
          fileName.append("Surface_Discontinuity-").append(element.getLabel()).append(".vtk");
          writeSurface3dToVtkFile(surfaceAuxiliary, fileName.toString());
        }
        
        /*List<double[]> listOfPoints1 = new ArrayList<double[]>();
        ListIterator<Point_3> itFinal1 = surfacePointsInsideElmFinalTest.listIterator();
        while (itFinal1.hasNext()) {
          Point_3 pFinal = itFinal1.next();
          double[] point = new double[3];
          point[0] = pFinal.x();
          point[1] = pFinal.y();
          point[2] = pFinal.z();
          listOfPoints1.add(point);
        }
        StringBuilder fileName2 = new StringBuilder(path);
        fileName2.append("Surface_Discontinuity_Points-").append(element.getLabel()).append(".vtk");
        this.writeVertexPointToVtkFile(fileName2.toString(), listOfPoints1);
        
        List<double[]> listOfPoints2 = new ArrayList<double[]>();
        ListIterator<Point_3> itFinal2 = surfacePointsInsideElmFinal.listIterator();
        while (itFinal2.hasNext()) {
          Point_3 pFinal = itFinal2.next();
          double[] point = new double[3];
          point[0] = pFinal.x();
          point[1] = pFinal.y();
          point[2] = pFinal.z();
          listOfPoints2.add(point);
        }
        StringBuilder fileName3 = new StringBuilder(path);
        fileName3.append("Surface_Discontinuity_Points_Original-").append(element.getLabel()).append(".vtk");
        this.writeVertexPointToVtkFile(fileName3.toString(), listOfPoints2);*/
      }
    }
  }
  
  /**
   * Builds the triangles used for cohesive crack surface integration. The triangles are
   * defined by the intersection of the provided mesh surface and the facets of the
   * solid's elements. Each solid's element knows which are its own triangles. 
   * @param meshSurface the provided mesh surface
   */
  public void buildTrianglesInElementsForCrackSurfaceIntegration(Polyhedron_3 meshSurface) {
    StringBuilder path = new StringBuilder(this.filePathFromPersistence);
    path.append("INTEGRATION_ON_CRACK").append(File.separator);
    File directory = new File(String.valueOf(path));
    if (!directory.exists()) {
      directory.mkdir();
    }
    ListIterator<Element> elements = this.elemDiscontinuity.listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      List<Point_3> surfacePointsInsideElement = this.geometryHandler.getSurfacePointsInsideElement(element, meshSurface);
      if (surfacePointsInsideElement.size() > 2) {
        Polyhedron_3 crackSurface = this.geometryHandler.advancingFrontSurfaceReconstruction(surfacePointsInsideElement);
        if (crackSurface.size_of_facets() > 0) {
          this.geometryHandler.loadSurface3dFromPolyhedron(this.surfaceAuxiliary, crackSurface);
          //this.geometryHandler.purgeFaultyTrianglesFromSurface3d(surfaceAuxiliary, 0, Math.PI / 2.4, null);
          this.surfaceAuxiliary.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
          this.surfaceAuxiliary.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
          StringBuilder fileName = new StringBuilder(path);
          fileName.append("Surface_Discontinuity-").append(element.getLabel()).append(".vtk");
          writeSurface3dToVtkFile(surfaceAuxiliary, fileName.toString());
        }
      } else if (surfacePointsInsideElement.size() > 0) {
        List<double[]> listOfPoints = new ArrayList<double[]>();
        ListIterator<Point_3> it = surfacePointsInsideElement.listIterator();
        while (it.hasNext()) {
          Point_3 pFinal = it.next();
          double[] point = new double[3];
          point[0] = pFinal.x();
          point[1] = pFinal.y();
          point[2] = pFinal.z();
          listOfPoints.add(point);
        }
        System.out.println("Element " + element.getLabel() + " has only " + surfacePointsInsideElement.size() + " crack surface points");
        StringBuilder fileName = new StringBuilder(path);
        fileName.append("Surface_Discontinuity_Points-").append(element.getLabel()).append(".vtk");
        this.writeVertexPointToVtkFile(fileName.toString(), listOfPoints);
      }
    }
  }
  
  /**
   * Builds the triangles used for cohesive crack surface integration. The triangles are
   * defined by the intersection of the provided mesh surface and the facets of the provided
   * solid's element. The provided solid's element knows which are its own triangles. These
   * triangles are stored in the provided geometric structure. 
   * @param meshSurface the provided mesh surface
   * @param element the provided solid's element 
   * @param triangles the provided geometric structure used to store the element's triangles 
   * @param crackTipVertices the provided crack tip vertices
   */
  public void buildTrianglesInElementForCrackSurfaceIntegration(Polyhedron_3 meshSurface, Element element, Surface3d triangles, List<Vertex> crackTipVertices) {
    List<Point_3> surfacePointsInsideElement = this.geometryHandler.getSurfacePointsInsideElement(element, meshSurface);
    if (surfacePointsInsideElement.size() > 2) {
      Polyhedron_3 crackSurface = this.geometryHandler.advancingFrontSurfaceReconstruction(surfacePointsInsideElement);
      if (crackSurface.size_of_facets() > 0) {
        this.geometryHandler.loadSurface3dFromPolyhedron(triangles, crackSurface, crackTipVertices);
        //this.geometryHandler.purgeFaultyTrianglesFromSurface3d(triangles, 0.2 , Math.PI / 2.4, null);
      }
    } 
  }

  /**
   * Sets the file path defined by Insane PersistenceAsVtk.
   * @param filePathFromPersistence the filePathFromPersistence to set
   */
  public void setFilePathFromPersistence(StringBuilder filePathFromPersistence) {
    this.filePathFromPersistence = filePathFromPersistence;
  }
  
  public StringBuilder getFilePathFromPersistence() {
    return this.filePathFromPersistence;
  }
   
  /**
   * For the provided crack tip vertex, return the weighted average eigen-vector obtained from average 
   * calculus of each eigen-vector inside the provided map of integration points. Only traction stresses 
   * are computed. If negative values of principal stresses at a gauss point is found then this stress 
   * tensor is not included in computation.
   * @param currentTipVertex The provided crack tip vertex 
   * @param elmThatOwnsVertex The provided element that owns the provided crack tip vertex
   * @param integrationPointsMap The provided map of integration points
   * @return The weighted average eigen-vector computed only at gauss points that yield traction in principal 
   * stress direction.
   */
  public IVector getWeightedAverageOfEigenVectors(Vertex currentTipVertex, Element elmThatOwnsVertex, 
      Map<Element, List<Degeneration>> integrationPointsMap) throws Exception {

    double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elmThatOwnsVertex), 1/3);    
    double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
    IPoint3d cTp = currentTipVertex.getCoords();
    double area = (Math.PI * Math.pow(declineL, 2)) / 4.0;
    double sumW = 0.0;
    if (!integrationPointsMap.isEmpty()) {
      for (Element elm : integrationPointsMap.keySet()) {
        ListIterator<Degeneration> dgns = integrationPointsMap.get(elm).listIterator();
        while (dgns.hasNext()) {
          Degeneration dg = (Degeneration) dgns.next();
          IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
          double w = getWeightedFunction(p, cTp, declineL);
          sumW = sumW + (w * area);
        }
      }
    }  
    
    IVector sumNormalVector = new IVector(3);
    sumNormalVector.zero();
    if (!integrationPointsMap.isEmpty()) {
      for (Element elm : integrationPointsMap.keySet()) {
        ListIterator<Degeneration> dgns = integrationPointsMap.get(elm).listIterator();
        while (dgns.hasNext()) {
          Degeneration dg = (Degeneration) dgns.next();
          IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
          double w = getWeightedFunction(p, cTp, declineL);
          w = w / sumW;
          IVector stresses = ((GFemElement) elm).getDegenerationDualInternalVariables(dg);
          IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
          IMatrix stressTensor3d = new IMatrix(3, 3);
          for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
              stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
            }
          }
          IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
          IMatrix principalStresses = eigenValues.getD();
          double sigma1 = Double.NEGATIVE_INFINITY;
          int a = 0;
          for (int i = 0; i < principalStresses.getNumRow(); i++) {
            for (int j = 0; j < principalStresses.getNumCol(); j++) {
              if (i == j) {
                if (principalStresses.getElement(i, j) > sigma1) {
                  sigma1 = principalStresses.getElement(i, j);
                  a = i;
                }
              }
            }
          }
          IMatrix eVectors = eigenValues.getV();
          IVector normalVector = new IVector(3);
          eVectors.getColumn(a, normalVector);
          normalVector.scale(w * area);
          sumNormalVector.add(normalVector);
        }
      }
    }  

    IVector weightedEigenVector = new IVector(3);
    for (int i = 0; i < 3; i++) {
      weightedEigenVector.setElement(i, sumNormalVector.getElement(i));
    }

    return weightedEigenVector;
  }
  
  /**
   * For each crack tip vertex, computes the crack direction vector obtained from average calculus of all eigen-vector relative to each gauss
   * point of each element close to crack tip point. Only traction stresses are computed. If negative values of
   * principal stresses at a gauss point is found then this stress tensor is not included in computation.
   * @param tensileStrengthFactor the tensile strength of the material
   * @param currentCrackFrontAdvance the current crack front advance
   */
  private int computeAdvanceVectorsByWeightedAverageOfEigenVectors(double tensileStrengthFactor, double currentCrackFrontAdvance) throws Exception {
    int numberOfDegenerations = 0;
    Map<Vertex,  Map<Element, List<Degeneration>>> verticesIntegrationPointsMap = new HashMap<Vertex,  Map<Element, List<Degeneration>>>();
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        Map<Element, List<Degeneration>> vertexIntegrationPointsMap = new HashMap<Element, List<Degeneration>>();
        Element el = this.getElementThatOwnsPoint(currentTipVertex.getCoords().getCoords());
        List<Element> elms = this.getNeighborsOf(el);
        if (!elms.contains(el)) {
          elms.add(el);
        }
        ListIterator<Element> elmsList = elms.listIterator();
        while(elmsList.hasNext()) {
          Element elm = elmsList.next();
          double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));
          double radius = 1.5 * typicalElementSize;
          List<Degeneration> degenerations = new ArrayList<Degeneration>();
          ListIterator<Degeneration> dgs = elm.getDegenerations().listIterator();
          while (dgs.hasNext()) {
            Degeneration dg = (Degeneration) dgs.next();
            IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
            IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), p.getElement(2));
            IPoint3d crackTipPoint = currentTipVertex.getCoords();
            double distanceCTipToGp = crackTipPoint.distance(gPoint);
            // test if degeneration point is ahead of the crack tip
            double pX = gPoint.getX();
            double pY = gPoint.getY();
            double pZ = gPoint.getZ();
            double[] cTipPoint = crackTipPoint.getCoords();
            double[] conormalCTipVector = currentTipVertex.getConormalVector().getVector(); 
            boolean gPointIsAheadOfCrackTipPoint = this.geometryHandler.pointIsAbovePlane(pX, pY, pZ, cTipPoint, conormalCTipVector); 
            //
            if (distanceCTipToGp <= radius && gPointIsAheadOfCrackTipPoint) {
              if (/*this.hasTractionPrincipalStress(elm, dg, tensileStrengthFactor) &&*/ !degenerations.contains(dg)) {
                degenerations.add(dg);
              }
            }
          }
          if (!degenerations.isEmpty() && !vertexIntegrationPointsMap.containsKey(elm)) {
            vertexIntegrationPointsMap.put(elm, degenerations);
            numberOfDegenerations = numberOfDegenerations + degenerations.size();
          }
        } 
        verticesIntegrationPointsMap.put(currentTipVertex, vertexIntegrationPointsMap);
      }
    }  
    
    if (!verticesIntegrationPointsMap.isEmpty() && numberOfDegenerations > 0) {
      for (Vertex vertex : verticesIntegrationPointsMap.keySet()) {
        IPoint3d cTp = vertex.getCoords();
        double sumW = 0.0;
        Map<Element, List<Degeneration>> vertexIntegrationPointsMap = verticesIntegrationPointsMap.get(vertex);
        if (!vertexIntegrationPointsMap.isEmpty()) {
          for (Element elm : vertexIntegrationPointsMap.keySet()) {
            double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));    
            double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
            double area = (Math.PI * Math.pow(declineL, 2.0)) / 4.0;
            ListIterator<Degeneration> dgns = vertexIntegrationPointsMap.get(elm).listIterator();
            while (dgns.hasNext()) {
              Degeneration dg = (Degeneration) dgns.next();
              IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
              double w = this.getWeightedFunction(p, cTp, declineL);
              sumW = sumW + (w * area);
            }
          }
        }
        vertexIntegrationPointsMap = verticesIntegrationPointsMap.get(vertex);
        if (!vertexIntegrationPointsMap.isEmpty()) {
          IVector sumNormalVector = new IVector(3);
          sumNormalVector.zero();
          for (Element elm : vertexIntegrationPointsMap.keySet()) {
            double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));    
            double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
            double area = (Math.PI * Math.pow(declineL, 2.0)) / 4.0;
            ListIterator<Degeneration> dgns = vertexIntegrationPointsMap.get(elm).listIterator();
            while (dgns.hasNext()) {
              Degeneration dg = (Degeneration) dgns.next();
              IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
              double w = this.getWeightedFunction(p, cTp, declineL);
              w = w / sumW;
              IVector stresses = ((GFemElement) elm).getDegenerationDualInternalVariables(dg);
              IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
              IMatrix stressTensor3d = new IMatrix(3, 3);
              for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                  stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
                }
              }
              IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
              IMatrix principalStresses = eigenValues.getD();
              double majorValue = Double.NEGATIVE_INFINITY;
              int a = 0;
              for (int i = 0; i < principalStresses.getNumRow(); i++) {
                for (int j = 0; j < principalStresses.getNumCol(); j++) {
                  if (i == j) {
                    if (principalStresses.getElement(i, j) > majorValue) {
                      majorValue = principalStresses.getElement(i, j);
                      a = i;
                    }
                  }
                }
              }
              IMatrix eVectors = eigenValues.getV();
              IVector normalVector = new IVector(3);
              eVectors.getColumn(a, normalVector);
              normalVector.scale(w * area);
              sumNormalVector.add(normalVector);
            }
          }
          IVector eigenVector = new IVector(3);
          for (int i = 0; i < 3; i++) {
            eigenVector.setElement(i, sumNormalVector.getElement(i));
          }
          double eigenVectorNorm = Math.sqrt(Math.pow(eigenVector.getElement(0), 2.0) + Math.pow(eigenVector.getElement(1), 2.0) + Math.pow(eigenVector.getElement(2), 2.0));
          IVector normalDirectionVector = eigenVector.scale2(1.0 / eigenVectorNorm);
          /*computation of the direction vector for the crack tip vertex j, based on the theory that crack extension 
          initiates in the plane perpendicular to the direction of greatest tension */
          IVector tangentDirectionVector = vertex.getTangentVector();
          IVector crackDirectionVector = normalDirectionVector.cross(tangentDirectionVector);
          Vertex referenceVertex = this.surfaceGeometry.getReferenceVertexFromPreviousTip();
          IVector previousConormalDirectionVector;
          if (referenceVertex == null) {
            previousConormalDirectionVector = this.globalCrackFrontConormalVector;
          } else {
            previousConormalDirectionVector = referenceVertex.getConormalVector();
          }
          double testConormalDirectionVector = previousConormalDirectionVector.dot(crackDirectionVector);
          if (testConormalDirectionVector < 0) {
            crackDirectionVector = tangentDirectionVector.cross(normalDirectionVector);
          }
          
          ////////////////////////////////////////////
          IVector providedCrackDirectionVector = new IVector(this.fixedCrackDirectionVector);
          if (!providedCrackDirectionVector.isZero(1.0e-8)) {
            crackDirectionVector = providedCrackDirectionVector;
            // ONLY FOR L-SHAPED PANEL EXAMPLE
            /*if (this.nStep > 5) {
              crackDirectionVector.setElement(0, 0.0);
              crackDirectionVector.setElement(1, 0.984807753012);
              crackDirectionVector.setElement(2, 0.173648177667);
            }
            if (this.nStep > 8) {
              crackDirectionVector.setElement(0, 0.0);
              crackDirectionVector.setElement(1, 1.0);
              crackDirectionVector.setElement(2, 0.0);
            } */
          } 
          //crackDirectionVector.setElement(0, 1.0);
          //crackDirectionVector.setElement(1, 0.0);
          //crackDirectionVector.setElement(2, 0.0);
          
          //crackDirectionVector.setElement(0, -0.13898863);
          //crackDirectionVector.setElement(1, 0.990294);
          //crackDirectionVector.setElement(2, 0.0);
          
          //crackDirectionVector.setElement(0, -0.13898863);
          //crackDirectionVector.setElement(1, 0.990294);
          //crackDirectionVector.setElement(2, 0.0);
          
          //crackDirectionVector.setElement(0, 0.0);
          //crackDirectionVector.setElement(1, 1.0);
          //crackDirectionVector.setElement(2, 0.0);
          
          //crackDirectionVector.setElement(0, 0.0);
          //crackDirectionVector.setElement(1, 0.96424);
          //crackDirectionVector.setElement(2, 0.265034);
          ////////////////////////////////////////////
          
          IVector djGlobal = new IVector(3);
          djGlobal.set(crackDirectionVector);
          djGlobal.scale(currentCrackFrontAdvance);
          vertex.setAdvanceVectorDj(djGlobal);
          this.checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(vertex);
        }
      }
    } 
    
    if (applyAveragedAdvanceVector) {
      this.averagedAdvanceVector = averageAdvanceVectorForAllTipVertices();
    }
    
    //System.out.println("Reference Vertex from previous crack tip: " + this.surfaceGeometry.getReferenceVertexFromPreviousTip().getLabel());
    
    if (numberOfDegenerations > 0) {
      List<Vertex> tipVertices = new ArrayList<Vertex>();
      tipVertices.addAll(this.getSurfaceTip());
      ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOnBoundary()) {
          tipVertices.remove(vtx);
          Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          while (neighbor != null && (neighbor.isOutsideBoundaries() || neighbor.isOnBoundary())) {
            tipVertices.remove(neighbor);
            neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          }
          if (neighbor != null) {
            vtx.setAdvanceVectorDj(neighbor.getAdvanceVectorDj());
          }
        }
      }
      tipVertices.clear();
      tipVertices.addAll(this.getSurfaceTip());
      vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOutsideBoundaries()) {
          tipVertices.remove(vtx);
          Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          while (neighbor != null && neighbor.isOutsideBoundaries()) {
            tipVertices.remove(neighbor);
            neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          }
          vtx.setAdvanceVectorDj(neighbor.getAdvanceVectorDj());
        }
      }
      
      currentTipVertices = this.getSurfaceTip().listIterator();
      boolean stop = false;
      while (currentTipVertices.hasNext()) {
        Vertex currentTipVertex = currentTipVertices.next();
        if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary() && !stop) {
          this.surfaceGeometry.setReferenceVertexFromPreviousTip(currentTipVertex);
          stop = true;
        }
      }
    }
    
    return numberOfDegenerations;
  }
  
  /**
   * For each crack tip vertex, computes the crack direction vector obtained from average calculus of all eigen-vector relative to each gauss
   * point of each element close to crack tip point. Only traction stresses are computed. If negative values of
   * principal stresses at a gauss point is found then this stress tensor is not included in computation.
   * @param tensileStrengthFactor the tensile strength of the material
   * @param currentCrackFrontAdvance the current crack front advance
   */
  private int computeAdvanceVectorsByWeightedAverageOfEigenVectors2(double tensileStrengthFactor, double currentCrackFrontAdvance) throws Exception {
    int numberOfDegenerations = 0;
    Map<Vertex,  Map<Element, List<Degeneration>>> verticesIntegrationPointsMap = new HashMap<Vertex,  Map<Element, List<Degeneration>>>();
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        Map<Element, List<Degeneration>> vertexIntegrationPointsMap = this.getIntegrationPointsAheadOfCrackTipVertex(currentTipVertex, currentCrackFrontAdvance);
        for (Element key: vertexIntegrationPointsMap.keySet()) {
          numberOfDegenerations = numberOfDegenerations + vertexIntegrationPointsMap.get(key).size();
        }
        verticesIntegrationPointsMap.put(currentTipVertex, vertexIntegrationPointsMap);
      }
    }  
    
    if (!verticesIntegrationPointsMap.isEmpty() && numberOfDegenerations > 0) {
      for (Vertex vertex : verticesIntegrationPointsMap.keySet()) {
        IPoint3d cTp = vertex.getCoords();
        double sumW = 0.0;
        Map<Element, List<Degeneration>> vertexIntegrationPointsMap = verticesIntegrationPointsMap.get(vertex);
        if (!vertexIntegrationPointsMap.isEmpty()) {
          for (Element elm : vertexIntegrationPointsMap.keySet()) {
            double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));    
            double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
            double area = (Math.PI * Math.pow(declineL, 2.0)) / 4.0;
            ListIterator<Degeneration> dgns = vertexIntegrationPointsMap.get(elm).listIterator();
            while (dgns.hasNext()) {
              Degeneration dg = (Degeneration) dgns.next();
              IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
              double w = this.getWeightedFunction(p, cTp, declineL);
              sumW = sumW + (w * area);
            }
          }
        }
        vertexIntegrationPointsMap = verticesIntegrationPointsMap.get(vertex);
        if (!vertexIntegrationPointsMap.isEmpty()) {
          IVector sumNormalVector = new IVector(3);
          sumNormalVector.zero();
          for (Element elm : vertexIntegrationPointsMap.keySet()) {
            double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));    
            double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
            double area = (Math.PI * Math.pow(declineL, 2.0)) / 4.0;
            ListIterator<Degeneration> dgns = vertexIntegrationPointsMap.get(elm).listIterator();
            while (dgns.hasNext()) {
              Degeneration dg = (Degeneration) dgns.next();
              IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
              double w = this.getWeightedFunction(p, cTp, declineL);
              w = w / sumW;
              IVector stresses = ((GFemElement) elm).getDegenerationDualInternalVariables(dg);
              IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
              IMatrix stressTensor3d = new IMatrix(3, 3);
              for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                  stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
                }
              }
              IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
              IMatrix principalStresses = eigenValues.getD();
              double majorValue = Double.NEGATIVE_INFINITY;
              int a = 0;
              for (int i = 0; i < principalStresses.getNumRow(); i++) {
                for (int j = 0; j < principalStresses.getNumCol(); j++) {
                  if (i == j) {
                    if (principalStresses.getElement(i, j) > majorValue) {
                      majorValue = principalStresses.getElement(i, j);
                      a = i;
                    }
                  }
                }
              }
              IMatrix eVectors = eigenValues.getV();
              IVector normalVector = new IVector(3);
              eVectors.getColumn(a, normalVector);
              normalVector.scale(w * area);
              sumNormalVector.add(normalVector);
            }
          }
          IVector eigenVector = new IVector(3);
          for (int i = 0; i < 3; i++) {
            eigenVector.setElement(i, sumNormalVector.getElement(i));
          }
          double eigenVectorNorm = Math.sqrt(Math.pow(eigenVector.getElement(0), 2.0) + Math.pow(eigenVector.getElement(1), 2.0) + Math.pow(eigenVector.getElement(2), 2.0));
          IVector normalDirectionVector = eigenVector.scale2(1.0 / eigenVectorNorm);
          /*computation of the direction vector for the crack tip vertex j, based on the theory that crack extension 
          initiates in the plane perpendicular to the direction of greatest tension */
          IVector tangentDirectionVector = vertex.getTangentVector();
          IVector crackDirectionVector = normalDirectionVector.cross(tangentDirectionVector);
          Vertex referenceVertex = this.surfaceGeometry.getReferenceVertexFromPreviousTip();
          IVector previousConormalDirectionVector;
          if (referenceVertex == null) {
            previousConormalDirectionVector = this.globalCrackFrontConormalVector;
          } else {
            previousConormalDirectionVector = referenceVertex.getConormalVector();
          }
          double testConormalDirectionVector = previousConormalDirectionVector.dot(crackDirectionVector);
          if (testConormalDirectionVector < 0) {
            crackDirectionVector = tangentDirectionVector.cross(normalDirectionVector);
          }
          
          IVector providedCrackDirectionVector = new IVector(this.fixedCrackDirectionVector);
          if (this.fixedCrackDirectionVector.length > 0 && !providedCrackDirectionVector.isZero(1.0e-8)) {
            crackDirectionVector = providedCrackDirectionVector;
          } 
          
          IVector djGlobal = new IVector(3);
          djGlobal.set(crackDirectionVector);
          djGlobal.scale(currentCrackFrontAdvance);
          vertex.setAdvanceVectorDj(djGlobal);
          this.checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(vertex);
        }
      }
    }
    
    if (applyAveragedAdvanceVector) {
      this.averagedAdvanceVector = averageAdvanceVectorForAllTipVertices();
    }
   
    //System.out.println("Reference Vertex from previous crack tip: " + this.surfaceGeometry.getReferenceVertexFromPreviousTip().getLabel());
    
    if (numberOfDegenerations > 0) {
      List<Vertex> tipVertices = new ArrayList<Vertex>();
      tipVertices.addAll(this.getSurfaceTip());
      ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOnBoundary()) {
          tipVertices.remove(vtx);
          Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          while (neighbor.isOutsideBoundaries() || neighbor.isOnBoundary()) {
            tipVertices.remove(neighbor);
            neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          }
          if (neighbor != null) {
            vtx.setAdvanceVectorDj(neighbor.getAdvanceVectorDj());
          }
        }
      }
      tipVertices.clear();
      tipVertices.addAll(this.getSurfaceTip());
      vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOutsideBoundaries()) {
          tipVertices.remove(vtx);
          Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          while (neighbor.isOutsideBoundaries()) {
            tipVertices.remove(neighbor);
            neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          }
          vtx.setAdvanceVectorDj(neighbor.getAdvanceVectorDj());
        }
      }
      
      currentTipVertices = this.getSurfaceTip().listIterator();
      boolean stop = false;
      while (currentTipVertices.hasNext()) {
        Vertex currentTipVertex = currentTipVertices.next();
        if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary() && !stop) {
          this.surfaceGeometry.setReferenceVertexFromPreviousTip(currentTipVertex);
          stop = true;
        }
      }
    }
    return numberOfDegenerations;
  }
  
  /**
   * For each crack tip vertex, computes the crack direction vector obtained from average calculus of all eigen-vector relative to each gauss
   * point of each element close to crack tip point. Only traction stresses are computed. If negative values of
   * principal stresses at a gauss point is found then this stress tensor is not included in computation.
   * @param tensileStrengthFactor the tensile strength of the material
   * @param currentCrackFrontAdvance the current crack front advance
   */
  private int computeAdvanceVectorsByWeightedAverageOfEigenVectors(double currentCrackFrontAdvance) throws Exception {
    int numberOfDegenerations = 0;
    Map<Vertex,  Map<Element, List<Degeneration>>> verticesIntegrationPointsMap = new HashMap<Vertex,  Map<Element, List<Degeneration>>>();
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        Map<Element, List<Degeneration>> vertexTractionIntegrationPointsMap = new HashMap<Element, List<Degeneration>>();
        Map<Element, List<Degeneration>> vertexIntegrationPointsMap = getClosestIntegrationPointsAheadOfCrackTipVertex(currentTipVertex, currentCrackFrontAdvance);
        for (Element elm : vertexIntegrationPointsMap.keySet()) {
          double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));
          double radius = 3.0 * typicalElementSize;
          List<Degeneration> degenerations = new ArrayList<Degeneration>();
          ListIterator<Degeneration> dgs = vertexIntegrationPointsMap.get(elm).listIterator();
          while (dgs.hasNext()) {
            Degeneration dg = (Degeneration) dgs.next();
            IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
            IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), p.getElement(2));
            IPoint3d crackTipPoint = currentTipVertex.getCoords();
            double distanceCTipToGp = crackTipPoint.distance(gPoint);
            // test if degeneration point is ahead of the crack tip
            double pX = gPoint.getX();
            double pY = gPoint.getY();
            double pZ = gPoint.getZ();
            double[] cTipPoint = crackTipPoint.getCoords();
            double[] conormalCTipVector = currentTipVertex.getConormalVector().getVector(); 
            boolean gPointIsAheadOfCrackTipPoint = this.geometryHandler.pointIsAbovePlane(pX, pY, pZ, cTipPoint, conormalCTipVector);
            //
            if (distanceCTipToGp <= radius && gPointIsAheadOfCrackTipPoint) {
              if (/*this.hasTractionPrincipalStress(elm, dg) &&*/ !degenerations.contains(dg)) {
                degenerations.add(dg);
              }
            }
          }
          if (!degenerations.isEmpty() && !vertexTractionIntegrationPointsMap.containsKey(elm)) {
            vertexTractionIntegrationPointsMap.put(elm, degenerations);
            numberOfDegenerations = numberOfDegenerations + degenerations.size();
          }
          if (degenerations.isEmpty()) {
            System.out.println();
            System.out.println("Vertex " + currentTipVertex.getLabel() + " has no degenerations for advance vectors computing");
            System.out.println();
          }
        } 
        verticesIntegrationPointsMap.put(currentTipVertex, vertexTractionIntegrationPointsMap);
      }
    }  
    
    if (!verticesIntegrationPointsMap.isEmpty() && numberOfDegenerations > 0) {
      for (Vertex vertex : verticesIntegrationPointsMap.keySet()) {
        IPoint3d cTp = vertex.getCoords();
        double sumW = 0.0;
        Map<Element, List<Degeneration>> vertexIntegrationPointsMap = verticesIntegrationPointsMap.get(vertex);
        if (!vertexIntegrationPointsMap.isEmpty()) {
          for (Element elm : vertexIntegrationPointsMap.keySet()) {
            double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));    
            double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
            double area = (Math.PI * Math.pow(declineL, 2.0)) / 4.0;
            ListIterator<Degeneration> dgns = vertexIntegrationPointsMap.get(elm).listIterator();
            while (dgns.hasNext()) {
              Degeneration dg = (Degeneration) dgns.next();
              IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
              double w = this.getWeightedFunction(p, cTp, declineL);
              sumW = sumW + (w * area);
            }
          }
        }
        vertexIntegrationPointsMap = verticesIntegrationPointsMap.get(vertex);
        if (!vertexIntegrationPointsMap.isEmpty()) {
          IVector sumNormalVector = new IVector(3);
          sumNormalVector.zero();
          for (Element elm : vertexIntegrationPointsMap.keySet()) {
            double typicalElementSize = Math.pow(this.getVolumeOfTetra4(elm), (1.0 / 3.0));    
            double declineL = 3.0 * typicalElementSize; //approximately three times the typical element size
            double area = (Math.PI * Math.pow(declineL, 2.0)) / 4.0;
            ListIterator<Degeneration> dgns = vertexIntegrationPointsMap.get(elm).listIterator();
            while (dgns.hasNext()) {
              Degeneration dg = (Degeneration) dgns.next();
              IVector p = elm.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
              double w = this.getWeightedFunction(p, cTp, declineL);
              w = w / sumW;
              IVector stresses = ((GFemElement) elm).getDegenerationDualInternalVariables(dg);
              IMatrix stressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
              IMatrix stressTensor3d = new IMatrix(3, 3);
              for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                  stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
                }
              }
              IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
              IMatrix principalStresses = eigenValues.getD();
              double majorValue = Double.NEGATIVE_INFINITY;
              int a = 0;
              for (int i = 0; i < principalStresses.getNumRow(); i++) {
                for (int j = 0; j < principalStresses.getNumCol(); j++) {
                  if (i == j) {
                    if (principalStresses.getElement(i, j) > majorValue) {
                      majorValue = principalStresses.getElement(i, j);
                      a = i;
                    }
                  }
                }
              }
              IMatrix eVectors = eigenValues.getV();
              IVector normalVector = new IVector(3);
              eVectors.getColumn(a, normalVector);
              normalVector.scale(w * area);
              sumNormalVector.add(normalVector);
            }
          }
          IVector eigenVector = new IVector(3);
          for (int i = 0; i < 3; i++) {
            eigenVector.setElement(i, sumNormalVector.getElement(i));
          }
          double eigenVectorNorm = Math.sqrt(Math.pow(eigenVector.getElement(0), 2.0) + Math.pow(eigenVector.getElement(1), 2.0) + Math.pow(eigenVector.getElement(2), 2.0));
          IVector normalDirectionVector = eigenVector.scale2(1.0 / eigenVectorNorm);
          /*computation of the direction vector for the crack tip vertex j, based on the theory that crack extension 
          initiates in the plane perpendicular to the direction of greatest tension */
          IVector tangentDirectionVector = vertex.getTangentVector();
          IVector crackDirectionVector = normalDirectionVector.cross(tangentDirectionVector);
          Vertex referenceVertex = this.surfaceGeometry.getReferenceVertexFromPreviousTip();
          IVector previousConormalDirectionVector;
          if (referenceVertex == null) {
            previousConormalDirectionVector = this.globalCrackFrontConormalVector;
          } else {
            previousConormalDirectionVector = referenceVertex.getConormalVector();
          }
          double testConormalDirectionVector = previousConormalDirectionVector.dot(crackDirectionVector);
          if (testConormalDirectionVector < 0) {
            crackDirectionVector = tangentDirectionVector.cross(normalDirectionVector);
          }
          IVector providedCrackDirectionVector = new IVector(this.fixedCrackDirectionVector);
          if (!providedCrackDirectionVector.isZero(1.0e-8)) {
            crackDirectionVector = providedCrackDirectionVector;
          } 
          IVector djGlobal = new IVector(3);
          djGlobal.set(crackDirectionVector);
          djGlobal.scale(currentCrackFrontAdvance);
          vertex.setAdvanceVectorDj(djGlobal);
          this.checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(vertex);
        }
      }
    } 
    
    //System.out.println("Reference Vertex from previous crack tip: " + this.surfaceGeometry.getReferenceVertexFromPreviousTip().getLabel());
    
    if (numberOfDegenerations > 0) {
      List<Vertex> tipVertices = new ArrayList<Vertex>();
      tipVertices.addAll(this.getSurfaceTip());
      ListIterator<Vertex> vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOnBoundary()) {
          tipVertices.remove(vtx);
          Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          while (neighbor.isOutsideBoundaries() || neighbor.isOnBoundary()) {
            tipVertices.remove(neighbor);
            neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          }
          if (neighbor != null) {
            vtx.setAdvanceVectorDj(neighbor.getAdvanceVectorDj());
          }
        }
      }
      tipVertices.clear();
      tipVertices.addAll(this.getSurfaceTip());
      vertices = this.getSurfaceTip().listIterator();
      while (vertices.hasNext()) {
        Vertex vtx = vertices.next();
        if (vtx.isOutsideBoundaries()) {
          tipVertices.remove(vtx);
          Vertex neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          while (neighbor.isOutsideBoundaries()) {
            tipVertices.remove(neighbor);
            neighbor = this.getVertexNearestFromProvidedVertex(vtx, tipVertices);
          }
          vtx.setAdvanceVectorDj(neighbor.getAdvanceVectorDj());
        }
      }
      
      currentTipVertices = this.getSurfaceTip().listIterator();
      boolean stop = false;
      while (currentTipVertices.hasNext()) {
        Vertex currentTipVertex = currentTipVertices.next();
        this.checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(currentTipVertex);
        if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary() && !stop) {
          this.surfaceGeometry.setReferenceVertexFromPreviousTip(currentTipVertex);
          stop = true;
        }
      }
    }
    return numberOfDegenerations;
  }
  
  /**
   * For each crack tip vertex, computes the crack advance by the provided crack direction vector and the current crack front advance. 
   * @param providedCrackDirectionVector the provided crack direction vector
   * @param currentCrackFrontAdvance the current crack front advance
   */
  private void computeAdvanceVectorsByProvidedCrackDirection(IVector providedCrackDirectionVector, double currentCrackFrontAdvance) {
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      IVector djGlobal = new IVector(3);
      djGlobal.set(providedCrackDirectionVector);
      djGlobal.scale(currentCrackFrontAdvance);
      currentTipVertex.setAdvanceVectorDj(djGlobal);
      this.checkIfAdvancedCrackTipVertexWillBeKeptInsideBoundaries(currentTipVertex);
    }  
  }
  
  private double getWeightedFunction(IVector gaussPoint, IPoint3d crackTipPoint, double declineL) {
    double x = gaussPoint.getElement(0);
    double y = gaussPoint.getElement(1);
    double z = gaussPoint.getElement(2);
    IPoint3d gPoint = new IPoint3d(x, y, z);
    double r = crackTipPoint.distance(gPoint);
    double w = (1.0 / (Math.pow((2.0 * Math.PI), (3.0 / 2.0)) * Math.pow(declineL, 3.0))) * (Math.exp(-1.0 * ((Math.pow(r, 2.0)) / (2.0 * (Math.pow(declineL, 2.0))))));
    return w;
  }
  
  /**
   * hasTractionPrincipalStress.
   * @param el element
   * @param dg dg
   * @param tensileStrengthFactor tensileStrengthFactor
   * @return true or false
   * @throws Exception e
   */
  private boolean hasTractionPrincipalStress(Element el, Degeneration dg, double tensileStrengthFactor) throws Exception {
    IVector stresses = ((GFemElement) el).getDegenerationDualInternalVariables(dg);
    IMatrix stressTensor = el.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
    IMatrix stressTensor3d = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
      }
    }
    IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
    IMatrix principalStresses = eigenValues.getD();
    int numberOfPositiveStresses = 0;
    boolean isOverTensileStrengthFactor = false;
    for (int i = 0; i < principalStresses.getNumRow(); i++) {
      for (int j = 0; j < principalStresses.getNumCol(); j++) {
        if (i == j) {
          if (principalStresses.getElement(i, j) > 0) {
            numberOfPositiveStresses++;
            if (principalStresses.getElement(i, j) >= tensileStrengthFactor) {
            isOverTensileStrengthFactor = true;
            }
          } 
        }
      }
    }

    boolean check;
    if (numberOfPositiveStresses > 0 && isOverTensileStrengthFactor) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }
  
  /**
   * hasTractionPrincipalStress.
   * @param el element
   * @param dg dg
   * @return true or false
   * @throws Exception e
   */
  private boolean hasTractionPrincipalStress(Element el, Degeneration dg) throws Exception {
    IVector stresses = ((GFemElement) el).getDegenerationDualInternalVariables(dg);
    IMatrix stressTensor = el.getAnalysisModel().getActiveDualInternalVariablesTensor(stresses);
    IMatrix stressTensor3d = new IMatrix(3, 3);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        stressTensor3d.setElement(i, j, stressTensor.getElement(i, j));
      }
    }
    IEigenvalueDecomposition eigenValues = new IEigenvalueDecomposition(stressTensor3d);
    IMatrix principalStresses = eigenValues.getD();
    int numberOfPositiveStresses = 0;
    for (int i = 0; i < principalStresses.getNumRow(); i++) {
      for (int j = 0; j < principalStresses.getNumCol(); j++) {
        if (i == j) {
          if (principalStresses.getElement(i, j) > 0) {
            numberOfPositiveStresses++;
          } 
        }
      }
    }

    boolean check;
    if (numberOfPositiveStresses > 0) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * Return true if the crack direction at crack tip vertices is computed by SIFs extraction.
   * @return true if the crack direction at crack tip vertices is computed by SIFs extraction
   */
  public boolean isComputeCrackDirectionUsingSiFs() {
    return computeCrackDirectionUsingSiFs;
  }

  /**
   * Return the step number from non linear analysis used to control the surface discontinuity updating.
   * @return the step number from non linear analysis used to control the surface discontinuity updating
   */
  public int getnStep() {
    return nStep;
  }
  
  /**
   * This method builds new integration points for the provided crack surface mesh in order to allow the 
   * computation of the cohesive forces over the surface.  
   * @param crackSurface the provided crack surface mesh
   * @param loop the number of propagation inside a step
   */
  public void buildInitialCohesiveCrack(Polyhedron_3 crackSurface) {
    StringBuilder sbBaseFileName = new StringBuilder(this.filePathFromPersistence);
    sbBaseFileName.append("SUBTRIANGLES_COHESIVE_CRACK_INTEGRATION").append(File.separator);
    File directory = new File(String.valueOf(sbBaseFileName));
    if (!directory.exists()) {
      directory.mkdir();
    }
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("000");
    
    ListIterator<Element> elements = this.elemDiscontinuity.listIterator();
    //ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      this.surfaceAuxiliary.clearAll();
      this.surfaceAuxiliary.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
      this.surfaceAuxiliary.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
      buildTrianglesInElementForCrackSurfaceIntegration(crackSurface, element, this.surfaceAuxiliary, this.surfaceTip);
      
      StringBuilder triangleFilename = new StringBuilder(sbBaseFileName);
      triangleFilename.append("subtriangles_for_Element-" + element.getLabel());
      triangleFilename.append("-step-" + String.valueOf(fmt.format(nStep)));
      triangleFilename.append("-loop-" + String.valueOf(fmt.format(0)));
      triangleFilename.append(".vtk");
      //writeSurface3dToVtkFile(this.surfaceAuxiliary, triangleFilename.toString());
      
      int k = 1;
      HashMap<String, ArrayList<Degeneration>> crackIntegrationPointsMap = ((GFemElement) element).getCracksIntegrationPoints();
      if (!crackIntegrationPointsMap.isEmpty()) {
        ArrayList<String> keys = new ArrayList<String>();
        keys.addAll(crackIntegrationPointsMap.keySet());
        for (int i = 0; i < keys.size(); i++) {
          List<Degeneration> dgsList = crackIntegrationPointsMap.get(keys.get(i));
          k = k + dgsList.size();
          /*ListIterator<Degeneration> dgs = dgsList.listIterator();
          while (dgs.hasNext()) {
            PrescribedDegeneration dg = (PrescribedDegeneration) dgs.next();
            double wc = dg.getMaterial().getMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING);
            double kappa = ((CohesiveCrackConstModel) dg.getRepresentation().getCm()).getKapa(dg.getRepresentation().getConstitutiveVariables());
            if (wc > 0 && kappa >= wc) {
              dg.addMeshFreeValue("IS_TRACTION_FREE", true);
            }
          } */
        }
      } 
      
      List<Degeneration> crackIntegrationPoints = new ArrayList<Degeneration>();
      double areaRef = this.surfaceGeometry.getMyFacets().get(0).getMyArea();
      ListIterator<Facet> triangles = this.surfaceAuxiliary.getMyFacets().listIterator();
      while(triangles.hasNext()) {
        Facet triangle = triangles.next();
        double areaTriangle = triangle.getMyArea();
        if (areaTriangle >= (0.0 / 100.0) * areaRef) {
          for (int i = 0; i < cohesiveCrackIntegrationOrder; i++) {
            Representation representation = new Representation();
            triangle.computeMyLocalVectors();
            set2dIntegrationPointIn3dDomain(triangle, element, i, representation, this.cohesiveCrack2DQuad, this.cohesiveCrack3DQuad, this.cohesiveCrackIntegrationOrder, this.cohesiveCrackShape);
            representation.setAnalysisModel(cohesiveCrackAnalysisModel);
            representation.setCm(cohesiveCrackConstitutiveModel);
            PrescribedDegeneration cohesiveCrackIntegrationPoint = new PrescribedDegeneration();
            cohesiveCrackIntegrationPoint.setRepresentation(representation);
            cohesiveCrackIntegrationPoint.setLabel("Element-" + element.getLabel() + "-step-" + String.valueOf(fmt.format(nStep)) + "-Crack_IP-" + String.valueOf(k));
            cohesiveCrackIntegrationPoint.setMaterial(cohesiveCrackMaterial);
            cohesiveCrackIntegrationPoint.init();
            // Setting of the triangular facet into the mesh free map of this integration point
            cohesiveCrackIntegrationPoint.addMeshFreeValue("DG_TRIANGULAR_FACET", triangle);
            //Boolean b = false;
            //cohesiveCrackIntegrationPoint.addMeshFreeValue("IS_TRACTION_FREE", b); 
            crackIntegrationPoints.add(cohesiveCrackIntegrationPoint);
            
            k++;
          }
        } else {
          System.out.println("Triangle area is very small!!! The cohesive crack triangle was discarded");
          System.out.println("Area of discarded triangle = " + areaTriangle);
        }
      }
      if (!crackIntegrationPoints.isEmpty()) {
        StringBuilder content = new StringBuilder();
        content.append("CRACK_SURFACE_IPs_OF_ELEMENT-").append(element.getLabel()).append("-Step-").append(fmt.format(nStep)).append("-loop-").append("000");
        String crackSurfaceIPsKey = new String(content.toString());
        ((GFemElement) element).addCohesiveCrackSurfaceIntegrationPoints(crackSurfaceIPsKey, crackIntegrationPoints);
        
        List<Point_3> crackTipPoints = this.geometryHandler.getCrackTipPointsInsideElement(element, getSurfaceTipEdges());
        if (!crackTipPoints.isEmpty()) {
          element.getElementValues().put("CRACK_TIP_POINTS", crackTipPoints);
        } else {
          System.out.println("Element " + element.getLabel() + " has no CRACK_TIP_POINTS");
        }
      }
    }
  }
  
  @SuppressWarnings("unchecked")
  public void buildCohesiveCrack(Polyhedron_3 crackSurface, int loop) {
    StringBuilder sbBaseFileName = new StringBuilder(this.filePathFromPersistence);
    sbBaseFileName.append("SUBTRIANGLES_COHESIVE_CRACK_INTEGRATION").append(File.separator);
    File directory = new File(String.valueOf(sbBaseFileName));
    if (!directory.exists()) {
      directory.mkdir();
    }
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("000");
    
    double totalAreaTriangles = 0;
    int nTriangles = 0;
    
    ListIterator<Element> elements = this.elemDiscontinuity.listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int k = 0;
      HashMap<String, ArrayList<Degeneration>> crackIntegrationPointsMap = ((GFemElement) element).getCracksIntegrationPoints();
      if (!crackIntegrationPointsMap.isEmpty()) {
        ArrayList<String> keys = new ArrayList<String>();
        keys.addAll(crackIntegrationPointsMap.keySet());
        for (int i = 0; i < keys.size(); i++) {
          List<Degeneration> dgsList = crackIntegrationPointsMap.get(keys.get(i));
          k = k + dgsList.size();
          /*ListIterator<Degeneration> dgs = dgsList.listIterator();
          while (dgs.hasNext()) {
            PrescribedDegeneration dg = (PrescribedDegeneration) dgs.next();
            double wc = dg.getMaterial().getMaterialValues(ConcreteCohesiveCrack.CRITICAL_OPENING);
            double kappa = ((CohesiveCrackConstModel) dg.getRepresentation().getCm()).getKapa(dg.getRepresentation().getConstitutiveVariables());
            if (wc > 0 && kappa >= wc) {
              dg.addMeshFreeValue("IS_TRACTION_FREE", true);
              //System.out.println(" DG " + dg.getLabel() + " IS TRACTION FREE!!! " + " KAPPA = " + kappa);
            } else {
              dg.addMeshFreeValue("IS_TRACTION_FREE", false);
            }
          } */
        }
      } 
      this.surfaceAuxiliary.clearAll();
      this.surfaceAuxiliary.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
      this.surfaceAuxiliary.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
      buildTrianglesInElementForCrackSurfaceIntegration(crackSurface, element, this.surfaceAuxiliary, this.surfaceTip);
      List<Degeneration> crackIntegrationPoints = new ArrayList<Degeneration>();
      
      ////////////////////////////////////////////////////////////////////////////////////////////////////////////// 
      if (!this.surfaceAuxiliary.getMyFacets().isEmpty()) {
        StringBuilder triangleFilename = new StringBuilder(sbBaseFileName);
        triangleFilename.append("subtriangles_for_Element-" + element.getLabel());
        triangleFilename.append("-step-" + String.valueOf(fmt.format(nStep)));
        triangleFilename.append("-loop-" + String.valueOf(fmt.format(loop)));
        triangleFilename.append(".vtk");
        writeSurface3dToVtkFile(this.surfaceAuxiliary, triangleFilename.toString());
      }
      //////////////////////////////////////////////////////////////////////////////////////////////////////////////
      
      
      /*System.out.println("=====================================================");
      System.out.print("NUMBER OF TRIANGLES IN ELEMENT " + element.getLabel() + " IN STEP " + this.nStep + " = ");
      System.out.println(this.surfaceAuxiliary.getMyFacets().size());
      System.out.println("=====================================================");*/
      double totalAreaTrianglesElm = 0;
      int nTrianglesElm = 0;
      ListIterator<Facet> triangles = this.surfaceAuxiliary.getMyFacets().listIterator();
      while(triangles.hasNext()) {
        Facet triangle = triangles.next();
        double areaTriangle = triangle.getMyArea();
        totalAreaTrianglesElm += areaTriangle;
        nTrianglesElm++;
      }
      //double areaRef = this.surfaceGeometry.getMyFacets().get(0).getMyArea();
      double areaRef = totalAreaTrianglesElm / nTrianglesElm;
      k++;
      triangles = this.surfaceAuxiliary.getMyFacets().listIterator();
      while(triangles.hasNext()) {
        Facet triangle = triangles.next();
        double areaTriangle = triangle.getMyArea();
        if (areaTriangle >= (0.0 / 100.0) * areaRef) {
          for (int i = 0; i < cohesiveCrackIntegrationOrder; i++) {
            Representation representation = new Representation();
            triangle.computeMyLocalVectors();
            set2dIntegrationPointIn3dDomain(triangle, element, i, representation, this.cohesiveCrack2DQuad, this.cohesiveCrack3DQuad, this.cohesiveCrackIntegrationOrder, this.cohesiveCrackShape);
            representation.setAnalysisModel(cohesiveCrackAnalysisModel);
            representation.setCm(cohesiveCrackConstitutiveModel);
            PrescribedDegeneration cohesiveCrackIntegrationPoint = new PrescribedDegeneration();
            cohesiveCrackIntegrationPoint.setRepresentation(representation);
            cohesiveCrackIntegrationPoint.setLabel("Element-" + element.getLabel() + "-step-" + String.valueOf(fmt.format(nStep)) + "-Crack_IP-" + String.valueOf(k));
            cohesiveCrackIntegrationPoint.setMaterial(cohesiveCrackMaterial);
            cohesiveCrackIntegrationPoint.init();
            // Setting of the triangular facet into the mesh free map of this integration point
            cohesiveCrackIntegrationPoint.addMeshFreeValue("DG_TRIANGULAR_FACET", triangle);
            //Boolean b = false;
            //cohesiveCrackIntegrationPoint.addMeshFreeValue("IS_TRACTION_FREE", b); 
            crackIntegrationPoints.add(cohesiveCrackIntegrationPoint);
            k++;
          }
        } else {
          System.out.println("Triangle area is very small!!! The cohesive crack triangle was discarded - the reference area is " + areaRef);
          System.out.println("Area of discarded triangle in element " + element.getLabel() + " = " + areaTriangle);
        }
      }
      if (!crackIntegrationPoints.isEmpty()) {
        StringBuilder content = new StringBuilder();
        content.append("CRACK_SURFACE_IPs_OF_ELEMENT-").append(element.getLabel()).append("-Step-").append(fmt.format(nStep)).append("-loop-").append(fmt.format(loop));
        String crackSurfaceIPsKey = new String(content.toString());
        ((GFemElement) element).addCohesiveCrackSurfaceIntegrationPoints(crackSurfaceIPsKey, crackIntegrationPoints); 
      }
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        ((List<Point_3>) element.getElementValues().get("CRACK_TIP_POINTS")).clear();
      }
      List<Point_3> crackTipPoints = this.geometryHandler.getCrackTipPointsInsideElement(element, getSurfaceTipEdges());
      if (!crackTipPoints.isEmpty()) {
        element.getElementValues().put("CRACK_TIP_POINTS", crackTipPoints);
      } else {
        //System.out.println("Element " + element.getLabel() + " has no CRACK_TIP_POINTS");
      } 
      nTriangles += nTrianglesElm;
      totalAreaTriangles += totalAreaTrianglesElm;
    }
    System.out.println("=====================================================");
    System.out.println("NUMBER OF TRIANGLES IN STEP " + nStep + " : " + nTriangles);
    System.out.println("CURRENT AREA FOR INTEGRAL OVER SURFACE = " + totalAreaTriangles);
    System.out.println("====================================================="); 
  }
  
  @SuppressWarnings("unchecked")
  public void buildInitialCohesiveCrack(Polyhedron_3 crackSurface, int loop) {
    StringBuilder sbBaseFileName = new StringBuilder(this.filePathFromPersistence);
    sbBaseFileName.append("SUBTRIANGLES_COHESIVE_CRACK_INTEGRATION").append(File.separator);
    File directory = new File(String.valueOf(sbBaseFileName));
    if (!directory.exists()) {
      directory.mkdir();
    }
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("000");
    
    double totalAreaTriangles = 0;
    int nTriangles = 0;
    
    ListIterator<Element> elements = this.elemDiscontinuity.listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      
      this.surfaceAuxiliary.clearAll();
      this.surfaceAuxiliary.setGlobalSurfaceNormalVector(this.globalCrackFrontNormalVector);
      this.surfaceAuxiliary.setGlobalSurfaceConormalVector(this.globalCrackFrontConormalVector);
      buildTrianglesInElementForCrackSurfaceIntegration(crackSurface, element, this.surfaceAuxiliary, this.surfaceTip);
      int k = 0;
      HashMap<String, ArrayList<Degeneration>> crackIntegrationPointsMap = ((GFemElement) element).getCracksIntegrationPoints();
      if (!crackIntegrationPointsMap.isEmpty()) {
        for (ArrayList<Degeneration> value : crackIntegrationPointsMap.values()) {
          k = k + value.size();
        }
      }
      List<Degeneration> crackIntegrationPoints = new ArrayList<Degeneration>();
      
      ////////////////////////////////////////////////////////////////////////////////////////////////////////////// 
      if (!this.surfaceAuxiliary.getMyFacets().isEmpty()) {
        StringBuilder triangleFilename = new StringBuilder(sbBaseFileName);
        triangleFilename.append("subtriangles_for_Element-" + element.getLabel());
        triangleFilename.append("-step-" + String.valueOf(fmt.format(nStep)));
        triangleFilename.append("-loop-" + String.valueOf(fmt.format(loop)));
        triangleFilename.append(".vtk");
        writeSurface3dToVtkFile(this.surfaceAuxiliary, triangleFilename.toString());
      }
      //////////////////////////////////////////////////////////////////////////////////////////////////////////////
      
      ListIterator<Facet> triangles = this.surfaceAuxiliary.getMyFacets().listIterator();
      while(triangles.hasNext()) {
        Facet triangle = triangles.next();
        double areaTriangle = triangle.getMyArea();
        totalAreaTriangles += areaTriangle;
        nTriangles++;
      }
      k++;
      triangles = this.surfaceAuxiliary.getMyFacets().listIterator();
      while(triangles.hasNext()) {
        Facet triangle = triangles.next();
        for (int i = 0; i < cohesiveCrackIntegrationOrder; i++) {
          Representation representation = new Representation();
          triangle.computeMyLocalVectors();
          set2dIntegrationPointIn3dDomain(triangle, element, i, representation, this.cohesiveCrack2DQuad, this.cohesiveCrack3DQuad, this.cohesiveCrackIntegrationOrder, this.cohesiveCrackShape);
          representation.setAnalysisModel(cohesiveCrackAnalysisModel);
          representation.setCm(cohesiveCrackConstitutiveModel);
          PrescribedDegeneration cohesiveCrackIntegrationPoint = new PrescribedDegeneration();
          cohesiveCrackIntegrationPoint.setRepresentation(representation);
          cohesiveCrackIntegrationPoint.setLabel("Element-" + element.getLabel() + "-step-" + String.valueOf(fmt.format(nStep)) + "-Crack_IP-" + String.valueOf(k));
          cohesiveCrackIntegrationPoint.setMaterial(cohesiveCrackMaterial);
          cohesiveCrackIntegrationPoint.init();
          // Setting of the triangular facet into the mesh free map of this integration point
          cohesiveCrackIntegrationPoint.addMeshFreeValue("DG_TRIANGULAR_FACET", triangle);
          //Boolean b = false;
          //cohesiveCrackIntegrationPoint.addMeshFreeValue("IS_TRACTION_FREE", b); 
          crackIntegrationPoints.add(cohesiveCrackIntegrationPoint);
          k++;
        }
      }
      if (!crackIntegrationPoints.isEmpty()) {
        StringBuilder content = new StringBuilder();
        content.append("CRACK_SURFACE_IPs_OF_ELEMENT-").append(element.getLabel()).append("-Step-").append(fmt.format(nStep)).append("-loop-").append(fmt.format(loop));
        String crackSurfaceIPsKey = new String(content.toString());
        ((GFemElement) element).addCohesiveCrackSurfaceIntegrationPoints(crackSurfaceIPsKey, crackIntegrationPoints); 
      }
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        ((List<Point_3>) element.getElementValues().get("CRACK_TIP_POINTS")).clear();
      }
      List<Point_3> crackTipPoints = this.geometryHandler.getCrackTipPointsInsideElement(element, getSurfaceTipEdges());
      if (!crackTipPoints.isEmpty()) {
        element.getElementValues().put("CRACK_TIP_POINTS", crackTipPoints);
      } else {
        //System.out.println("Element " + element.getLabel() + " has no CRACK_TIP_POINTS");
      } 
    }
    
    System.out.println("=====================================================");
    System.out.println("NUMBER OF TRIANGLES IN INITIAL NOTCH = " + nTriangles);
    System.out.println("INITIAL AREA FOR INTEGRAL OVER SURFACE = " + totalAreaTriangles);
    System.out.println("====================================================="); 
  }
  
  public void set2dIntegrationPointIn3dDomain(Facet triangle, Element e, int gpIndex, Representation representation, IntegrationPoint areaQuad, IntegrationPoint volQuad, int nPoints, Shape feInterpol) {
    IMatrix crackCoords = new IMatrix(3, 3);
    crackCoords.setElement(0, 0, triangle.getMyVertices().get(0).getCoords().getX()); // coordinates of first triangle's vertex
    crackCoords.setElement(0, 1, triangle.getMyVertices().get(0).getCoords().getY());
    crackCoords.setElement(0, 2, triangle.getMyVertices().get(0).getCoords().getZ());
    crackCoords.setElement(1, 0, triangle.getMyVertices().get(1).getCoords().getX()); // coordinates of second triangle's vertex
    crackCoords.setElement(1, 1, triangle.getMyVertices().get(1).getCoords().getY());
    crackCoords.setElement(1, 2, triangle.getMyVertices().get(1).getCoords().getZ());
    crackCoords.setElement(2, 0, triangle.getMyVertices().get(2).getCoords().getX()); // coordinates of third triangle's vertex
    crackCoords.setElement(2, 1, triangle.getMyVertices().get(2).getCoords().getY());
    crackCoords.setElement(2, 2, triangle.getMyVertices().get(2).getCoords().getZ());

    // get the gauss point coordinates for a Triangular Area Gauss Point defined in global coordinate system
    List<Double> gpCoordsList = new ArrayList<Double>();
    for (int j = 0; j < 2; j++) {
      double gpCoord = areaQuad.getCoord(nPoints - 1, ((2 * gpIndex) + j));
      gpCoordsList.add(gpCoord);
    }
    
    // transform this Gauss point to the global coord : \sum{N_i*x_i}
    double[] gpCoords = new double[2];
    for (int j = 0; j < 2; j++) {
      gpCoords[j] = gpCoordsList.get(j);
    }

    IVector ni = feInterpol.getShapeFunction(gpCoords, null);

    double xAux = 0.0;
    double yAux = 0.0;
    double zAux = 0.0;

    for (int k = 0; k < 3; k++) {
      double xCrackCoord = crackCoords.getElement(k, 0);
      double yCrackCoord = crackCoords.getElement(k, 1);
      double zCrackCoord = crackCoords.getElement(k, 2);
      xAux += ni.getElement(k) * xCrackCoord;
      yAux += ni.getElement(k) * yCrackCoord;
      zAux += ni.getElement(k) * zCrackCoord;
    }
    //Setting the cartesian coordinates of the integration point
    representation.setCartesianCoords(new IPoint3d(xAux, yAux, zAux));
    
    // transform the GP in global coords to local coords of parent plane (2D) element/ parent tetrahedron (3D) element
    IPoint3d newGlobalIP = new IPoint3d(xAux, yAux, zAux);
    IPoint3d newLocalIP = e.getNaturalCoords(newGlobalIP);
    double csi1 = newLocalIP.getX();
    double csi2 = newLocalIP.getY();
    double csi3 = newLocalIP.getZ();
    double csi4 = 1.0 - csi1 - csi2 - csi3;
    INaturalCoords nc = new INaturalCoords();
    nc.setCsi1(csi3);
    nc.setCsi2(csi4);
    nc.setCsi3(csi1);
    nc.setCsi4(csi2);
    representation.setNaturalcoords(nc);
    
    ////////////////////////////////////////////TEST - BEGIN
    // verification of local coords
    /*xAux = 0;
    yAux = 0;
    zAux = 0;
    IVector nElm = e.getShape().getShapeFunction(newLocalIP.getCoords(), nodesCoords);
    for (int k = 0; k < 4; k++) {
      double xCrackCoord = nodesCoords.getElement(k, 0);
      double yCrackCoord = nodesCoords.getElement(k, 1);
      double zCrackCoord = nodesCoords.getElement(k, 2);
      xAux += nElm.getElement(k) * xCrackCoord;
      yAux += nElm.getElement(k) * yCrackCoord;
      zAux += nElm.getElement(k) * zCrackCoord;
    }
    representation.setCartesianCoords(new IPoint3d(xAux, yAux, zAux)); */
    ////////////////////////////////////////////TEST - END - TEST OK!!!
    
    double gpWeight = areaQuad.getWeight(nPoints - 1, gpIndex);
    
    double area = triangle.getMyArea();
    double jac = 2.0 * area;
    double newWeight = 0.5 * jac * gpWeight;
    representation.setWeight(newWeight);
  }
  
  private void clearCrackTipInformationFromElementValues() {
    ListIterator<Element> elements = this.elements.listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        element.getElementValues().remove("CRACK_TIP_POINTS");
      }
      if (element.getElementValues().containsKey("CRACK_TIP_POINT_DISTANCE_FROM_CRACK_TIP_CENTROID")) {
        element.getElementValues().remove("CRACK_TIP_POINT_DISTANCE_FROM_CRACK_TIP_CENTROID");
      }
    }
  }

  /**
   * Return the current Polyhedron geometry of the cohesive crack front.
   * @return the current Polyhedron geometry of the cohesive crack front
   */
  public Polyhedron_3 getCurrentCrackFront() {
    return currentCrackFront;
  }

  /**
   * Return true if this Surface Discontinuity is a cohesive crack and false if it isn't.
   * @return true if this Surface Discontinuity is a cohesive crack and false if it isn't
   */
  public boolean isCohesiveCrack() {
    return isCohesiveCrack;
  }

  /**
   * Return the list of elements that interact with this discontinuity.
   * @return the list of elements that interact with this discontinuity
   */
  public ArrayList<Element> getElemDiscontinuity() {
    return elemDiscontinuity;
  }

  /**
   * Return the current Facet geometry of the cohesive crack front.
   * @return he current Facet geometry of the cohesive crack front
   */
  public List<Facet> getCurrentFacetsFront() {
    return currentFacetsFront;
  }

  /**
   * Return the FEM Model.
   * @return the FEM Model
   */
  public Model getModel() {
    return model;
  }

  /**
   * Return true if the nodal stresses vector is computed in multiple points of the
   * cohesive crack tip and false if the nodal stresses vector is computed in a single point.
   * @return the computeCohesiveCrackTipNodalStressesInMultiplePoints
   */
  public boolean isComputeCohesiveCrackTipNodalStressesInMultiplePoints() {
    return computeCohesiveCrackTipNodalStressesInMultiplePoints;
  }

  /**
   * Return the global normal vector applied as a reference to each surface triangle of this surface discontinuity for cohesive crack computation.
   * @return the global normal vector applied as a reference to each surface triangle of this surface discontinuity for cohesive crack computation.
   */
  public IVector getGlobalCrackFrontNormalVector() {
    return globalCrackFrontNormalVector;
  }

  /**
   * Return true if there was crack propagation and false if there wasn't.
   * @return true if there was crack propagation and false if there wasn't.
   */
  public boolean getThereWasCrackPropagation() {
    return thereWasCrackPropagation;
  }

  /**
   * Return true if there was crack propagation and false if there wasn't.
   * @param thereWasCrackPropagation the thereWasCrackPropagation to set
   */
  public void setThereWasCrackPropagation(boolean thereWasCrackPropagation) {
    this.thereWasCrackPropagation = thereWasCrackPropagation;
  }
  
  /**
   * Set the displaced points for each element (splitted or not by surface discontinuity) in order to allow the persistence of the displaced mesh
   */
  @SuppressWarnings("unchecked")
  private void setMeshDisplacedPoints() {
    ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();
      Vector<IMatrix> points = new Vector<IMatrix>();
      points.addAll(((Vector<IMatrix>)elm.getElementValues("mPoints")));
      Vector<Integer> pointIsAbove = (Vector<Integer>) elm.getElementValues("mPointIsAbove");
      Vector<Double> mPointsR = (Vector<Double>) elm.getElementValues("mPointsR");
      Vector<Double> mPointsPhi = (Vector<Double>) elm.getElementValues("mPointsPhi");
      ((Vector<IMatrix>)elm.getElementValues("mPointsDisplaced")).clear();
      for (int i = 0; i < points.size(); i++) {
        IMatrix initialPosition = points.get(i);   
        double r = mPointsR.get(i);
        double phi = mPointsPhi.get(i);
        int pointAbove = pointIsAbove.get(i);
        double[] pointGlobalCoords = {initialPosition.getElement(0, 0), initialPosition.getElement(1, 0), initialPosition.getElement(2, 0)};
        IMatrix pointDisplacement = this.giveMeDisplacement(pointGlobalCoords, elm, pointAbove, r, phi);
        IMatrix xDisplaced = initialPosition.add2(pointDisplacement.scale2(this.getDisplacedMeshScaleFactor()));
        ((Vector<IMatrix>)elm.getElementValues("mPointsDisplaced")).add(xDisplaced);
      }
      
      if (elm.getElementValues().containsKey("previous_mPointsDisplaced")) {
        ((Vector<IMatrix>) elm.getElementValues("previous_mPointsDisplaced")).clear();
        ((Vector<IMatrix>) elm.getElementValues("previous_mPointsDisplaced")).addAll((Vector<IMatrix>)elm.getElementValues("mPointsDisplaced"));
      } else {
        Vector<IMatrix> previous_mPointsDisplaced = new Vector<IMatrix>();
        previous_mPointsDisplaced.addAll((Vector<IMatrix>)elm.getElementValues("mPointsDisplaced"));
        elm.setElementValues("previous_mPointsDisplaced", previous_mPointsDisplaced);
      }
      
      if (elm.getElementValues().containsKey("previous_mTriangleAbove")) {
        ((Vector<Integer>) elm.getElementValues("previous_mTriangleAbove")).clear();
        ((Vector<Integer>) elm.getElementValues("previous_mTriangleAbove")).addAll(((Vector<Integer>) elm.getElementValues("mTriangleAbove")));
      } else {
        Vector<Integer> previous_mTriangleAbove = new Vector<Integer>();
        previous_mTriangleAbove.addAll(((Vector<Integer>) elm.getElementValues("mTriangleAbove")));
        elm.setElementValues("previous_mTriangleAbove", previous_mTriangleAbove);
      }
      
      if (elm.getElementValues().containsKey("previous_mConnectTriangle")) {
        ((Vector<IMatrix>) elm.getElementValues("previous_mConnectTriangle")).clear();
        ((Vector<IMatrix>) elm.getElementValues("previous_mConnectTriangle")).addAll((Vector<IMatrix>) elm.getElementValues("mConnectTriangle"));
      } else {
        Vector<IMatrix> previous_mConnectTriangle = new Vector<IMatrix>();
        previous_mConnectTriangle.addAll((Vector<IMatrix>) elm.getElementValues("mConnectTriangle"));
        elm.setElementValues("previous_mConnectTriangle", previous_mConnectTriangle);
      }
      
      if (elm.getElementValues().containsKey("previous_mPoints")) {
        ((Vector<IMatrix>) elm.getElementValues("previous_mPoints")).clear();
        ((Vector<IMatrix>) elm.getElementValues("previous_mPoints")).addAll((Vector<IMatrix>) elm.getElementValues("mPoints"));
      } else {
        Vector<IMatrix> previous_mPoints = new Vector<IMatrix>();
        previous_mPoints.addAll((Vector<IMatrix>) elm.getElementValues("mPoints"));
        elm.setElementValues("previous_mPoints", previous_mPoints);
      }
      
      if (elm.getElementValues().containsKey("previous_mTriangleInFaceId")) {
        ((Vector<Integer>) elm.getElementValues("previous_mTriangleInFaceId")).clear();
        ((Vector<Integer>) elm.getElementValues("previous_mTriangleInFaceId")).addAll((Vector<Integer>) elm.getElementValues("mTriangleInFaceId"));
      } else {
        Vector<Integer> previous_mTriangleInFaceId = new Vector<Integer>();
        previous_mTriangleInFaceId.addAll((Vector<Integer>) elm.getElementValues("mTriangleInFaceId"));
        elm.setElementValues("previous_mTriangleInFaceId", previous_mTriangleInFaceId);
      }
      
      int[][] previous_mNeighboursOfFaces = (int[][]) elm.getElementValues("mNeighboursOfFaces");
      elm.setElementValues("previous_mNeighboursOfFaces", previous_mNeighboursOfFaces);
      
      int previous_mTetrahedronIsSeparated = (int) elm.getElementValues("mTetrahedronIsSeparated");
      elm.setElementValues("previous_mTetrahedronIsSeparated", previous_mTetrahedronIsSeparated);
      
      int previous_mTetrahedronIsPartiallySeparated = (int) elm.getElementValues("mTetrahedronIsPartiallySeparated");
      elm.setElementValues("previous_mTetrahedronIsPartiallySeparated", previous_mTetrahedronIsPartiallySeparated); 
    }
  }

  /**
   * Return the multiplication factor (+1.0) or (-1.0) associated to the CCW phi orientation in regard to the Above or below position of a point.
   * @return the phiCCWAboveFactor
   */
  public double getPhiCCWAboveFactor() {
    return phiCCWAboveFactor;
  }

  /**
   * @return the displacementJumpList
   */
  public List<IVector> getDisplacementJumpList() {
    return displacementJumpList;
  }

  /**
   * @param displacementJumpList the displacementJumpList to set
   */
  public void addDisplacementJumpList(IVector displacementJump) {
    this.displacementJumpList.add(displacementJump);
  }

  /**
   * @return the integrationPointsList
   */
  public List<IPoint3d> getIntegrationPointsList() {
    return integrationPointsList;
  }

  /**
   * @param integrationPointsList the integrationPointsList to set
   */
  public void addIntegrationPointsList(IPoint3d integrationPoint) {
    this.integrationPointsList.add(integrationPoint);
  }
  
  /**
   * Return the scaling factor for a provided node. The scaling factor is computed as an element diameter, i.e.,
   * the largest distance between any two vertices of the largest element that shares the provided node. Tested only 
   * for tetrahedron element.
   * @param node the provided node
   * @return the scaling factor for the provided node
   */
  @SuppressWarnings("unchecked")
  private double getScalingFactor (Node node) {
    List<Element> elmsList = ((List<Element>) node.getNodeValues().get("ELEMENTS_I_BELONG_TO"));
    ListIterator<Element> elms = elmsList.listIterator();
    double hMax = -1.0;
    while (elms.hasNext()) {
      Element elmNeighbor = elms.next();
      double hMaxElm = -1.0;
      ArrayList<ElementNode> nodes = elmNeighbor.getIncidence();
      for (int i = 0; i < nodes.size() - 1; i++) {
        for (int j = i + 1; j < nodes.size(); j++) {
          double d = nodes.get(i).getNode().getPoint().distance(nodes.get(j).getNode().getPoint());
          if (d > hMaxElm) {
            hMaxElm = d;
          }
        }
      }
      if (hMaxElm > hMax) {
        hMax = hMaxElm;
      }
    }
    return hMax;
  }
  
  private List<Point_3> buildLastCrackTip(List<Point_3> crackTipPointsInside, List<Vertex> crackTipVerticesOutside) {
    if (!crackTipPointsInside.isEmpty()) {
      this.setPointsInAscendingOrder(crackTipPointsInside);
    }
    List<Point_3> crackTipPointsOutside = new ArrayList<Point_3>();
    ListIterator<Vertex> verticesIt = crackTipVerticesOutside.listIterator();
    while (verticesIt.hasNext()) {
      Vertex vtx = verticesIt.next();
      Point_3 point = new Point_3(vtx.getCoords().getX(), vtx.getCoords().getY(), vtx.getCoords().getZ());
      crackTipPointsOutside.add(point);
    }
    this.setPointsInAscendingOrder(crackTipPointsOutside);
    List<Point_3> lastCrackTipPoints = new ArrayList<Point_3>();
    Vector<Triangle_3> triangles = this.geometryHandler.getM_objectTriangles();
    int nPointsIn = crackTipPointsInside.size();
    int nPointsOut = crackTipPointsOutside.size();
    int nPoints0 = nPointsIn;
    int nPoints1 = nPointsOut;
    List<Point_3> crackTipPoints0 = crackTipPointsInside;
    List<Point_3> crackTipPoints1 = crackTipPointsOutside;
    if (nPointsIn == 0 && nPointsOut == 2) {
      Point_3 b0 = crackTipPoints1.get(0);
      Point_3 b1 = crackTipPoints1.get(1);
      Point_3 a0 = new Point_3((b0.x() + b1.x()) / 2.0, (b0.y() + b1.y()) / 2.0, (b0.z() + b1.z()) / 2.0);
      Segment_3 s0 = new Segment_3(a0, b0);
      Segment_3 s1 = new Segment_3(a0, b1);
      Point_3 intP1 = this.geometryHandler.getLineAndPlaneIntersectionPoint(s0, triangles, b0);
      Point_3 intP2 = this.geometryHandler.getLineAndPlaneIntersectionPoint(s1, triangles, b1);
      lastCrackTipPoints.add(intP1);
      lastCrackTipPoints.add(a0);
      lastCrackTipPoints.add(intP2);
      this.setPointsInAscendingOrder(lastCrackTipPoints);
    } else {
      if (nPointsIn != nPointsOut) {
        if (nPointsIn > nPointsOut) {
          nPoints0 = nPointsOut;
          nPoints1 = nPointsIn;
          crackTipPoints0 = crackTipPointsOutside;
          crackTipPoints1 = crackTipPointsInside;
        } 
        for (int i = 0; i < nPoints0; i++) {
          Point_3 a0 = crackTipPoints0.get(i);
          Point_3 b0 = null;
          Point_3 b1 = null;
          if ((i + 1) <= nPoints1) {
            b0 = crackTipPoints1.get(i); 
            b1 = crackTipPoints1.get(i + 1);
            Segment_3 s0 = new Segment_3(a0, b0);
            Segment_3 s1 = new Segment_3(a0, b1);
            Point_3 intP1 = this.geometryHandler.getLineAndPlaneIntersectionPoint(s0, triangles, b0);
            Point_3 intP2 = this.geometryHandler.getLineAndPlaneIntersectionPoint(s1, triangles, b1);
            if (intP1 != null && !lastCrackTipPoints.contains(intP1)) {
              lastCrackTipPoints.add(intP1);
            }
            if (intP2 != null && !lastCrackTipPoints.contains(intP2)) {
              lastCrackTipPoints.add(intP2);
            }
          } 
        }
      } else {
        for (int i = 0; i < nPoints0; i++) {
          Point_3 a0 = crackTipPoints0.get(i);
          Point_3 b0 = crackTipPoints1.get(i);
          Segment_3 s0 = new Segment_3(a0, b0);
          Point_3 intP1 = this.geometryHandler.getLineAndPlaneIntersectionPoint(s0, triangles, b0);
          if (intP1 != null && !lastCrackTipPoints.contains(intP1)) {
            lastCrackTipPoints.add(intP1);
          }
        } 
      }
      this.geometryHandler.removingDuplicatedPoints(lastCrackTipPoints, 1.0e-8);
    }
    
    Vector<Segment_3> lastCrackTipSegments = new Vector<Segment_3>();
    for (int i = 0; i < lastCrackTipPoints.size() - 1; i++) {
      Point_3 p1 = lastCrackTipPoints.get(i);
      Point_3 p2 = lastCrackTipPoints.get(i + 1);
      Segment_3 seg = new Segment_3(p1, p2);
      lastCrackTipSegments.add(seg);
    }
    this.geometryHandler.setM_cutBoundary(lastCrackTipSegments);
    return lastCrackTipPoints;
  }
  
  private IVector averageAdvanceVectorForAllTipVertices() {
    IVector averagedDjGlobal = new IVector(3);
    IVector averagedNormalVector = new IVector(3);
    averagedDjGlobal.setAllElements(0.0);
    int nVertices = 0;
    ListIterator<Vertex> currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
      if (currentTipVertex.isInsideBoundaries() && !currentTipVertex.isOnBoundary()) {
        IVector currentDjGlobal = currentTipVertex.getAdvanceVectorDj();
        averagedDjGlobal.set(averagedDjGlobal.add2(currentDjGlobal));
        IVector currentNormalVector = currentTipVertex.getNormalVector();
        averagedNormalVector.set(averagedNormalVector.add2(currentNormalVector));
        nVertices++;
      }
    }
    averagedDjGlobal.set(averagedDjGlobal.scale2(1.0 / (double) nVertices));
    averagedNormalVector.set(averagedNormalVector.scale2(1.0 / (double) nVertices));
    IVector orthoVector = averagedNormalVector.scaleVector(averagedDjGlobal.scaleVector(0.05).norm());
    
    boolean shiftAdvanceVector = false;

    currentTipVertices = this.getSurfaceTip().listIterator();
    while (currentTipVertices.hasNext()) {
      Vertex currentTipVertex = currentTipVertices.next();
        if (this.geometryHandler.treatGeometry2()) {
          averagedDjGlobal.set(averagedDjGlobal.add2(orthoVector));
          shiftAdvanceVector = true;
        }
        currentTipVertex.setAdvanceVectorDj(averagedDjGlobal);
        currentTipVertex.setAveragedPreviousAdvanceVectorDj(averagedDjGlobal);
    }
    if (shiftAdvanceVector) {
      System.out.println();
      System.out.println("The averaged Advance vector was shifted in an attempt to fix the geometry issue");
      System.out.println();
    }
    return averagedDjGlobal;
  }

  public boolean getCohesivePropagationWasStarted() {
    return cohesivePropagationWasStarted;
  }

  public boolean getGlobalDisplacementJumpSignalHasBeenChanged() {
    return globalDisplacementJumpSignalHasBeenChanged;
  }

  public void setGlobalDisplacementJumpSignalHasBeenChanged(boolean globalDisplacementJumpSignalHasBeenChanged) {
    this.globalDisplacementJumpSignalHasBeenChanged = globalDisplacementJumpSignalHasBeenChanged;
  }
  
  public void adjustCrackPropagationDirection() {
    
  }
  
  /**
   * Return the list of vertices located near the centroid of surface crack tip and far from boundaries of the cut solid
   * @param providedCrackTipVertices the provided crack tip vertices
   * @return The list of vertices located near the centroid of surface crack tip and far from boundaries of the cut solid.
   */
  public List<Vertex> getCentralVertices(List<Vertex> providedCrackTipVertices) {
    List<Vertex> centralVertices = new ArrayList<Vertex>();
    List<Vertex> cracktipVertices = new ArrayList<Vertex>();
    cracktipVertices.addAll(providedCrackTipVertices);
    int number = cracktipVertices.size();
    Vertex centralVertex1 = this.getReferenceVertexCloserToSurfaceTipCentroid(cracktipVertices);
    centralVertices.add(centralVertex1);
    if (number % 2 == 0) { // even number
      cracktipVertices.remove(centralVertex1);
      Vertex centralVertex2 = this.getReferenceVertexCloserToSurfaceTipCentroid(cracktipVertices);
      centralVertices.add(centralVertex2);
    }
    return centralVertices;
  }
  
}
  
  
