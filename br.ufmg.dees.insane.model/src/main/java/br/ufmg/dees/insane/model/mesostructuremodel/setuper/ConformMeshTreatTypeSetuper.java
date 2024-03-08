package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.mesh.nodegeneration.Cavendish;
import br.ufmg.dees.insane.model.mesh.nodegeneration.RandomMesh;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.IrregularParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.modeldatamanager.ModelDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.IPolygon;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Set;

/**
 * This class represents the following numerical treatment type of random
 * particles distribution geometries:
 * 
 * <p>(1) CONFORM MESH: After a specific routine had generated the particles,
 * another routine re-meshes the inputed model and establish a conform
 * triangular (and random) mesh within the domain.
 * 
 * <p>*NOTE 1*: The current implementation has a <b>BIG LIMITATION</b>:
 * 
 * <p>[a] a single (average) element size (tied to the minimum particle charact.
 * size);
 * 
 * <p>[b] the maximum particle size must be, at the most, three times greater
 * than the minimum particle size [maxSieveSize <= 3 * minSieveSize]; i.e., the
 * grading curve must be formed by only four consecutive grading segments.
 * 
 * @author Humberto Monteiro
 *
 */
public class ConformMeshTreatTypeSetuper implements HeterogeneitySetuper {

  private double elementSize;

  private ArrayList<Vertex> particleVerticesList = new ArrayList<Vertex>();

  @Override
  public void setUp(Model model, ModelDataManager dataManager) {
    // Dividing particles boundary to generate mesh
    this.divideAllParticles(dataManager);

    // Generating new mesh
    HalfEdgeDataStructure mesh = this.generateMesh(dataManager);

    // Translate the previous mesh to model
    this.translateMeshToModel(mesh, model, dataManager);

    // Changing elements degeneration
    // Picking elements
    for (Element element : model.getElementsList()) {
      ArrayList<ElementNode> elementNodes = element.getIncidence();
      ArrayList<IPoint3d> elementVertices = new ArrayList<IPoint3d>();

      for (ElementNode elementNode : elementNodes) {
        IPoint3d vertice = elementNode.getPoint();
        elementVertices.add(vertice);
      }

      IPoint3d barycentre = ComputationalGeometry.barycentre2(elementVertices).getCoords();

      // Changing particle degeneration
      changeParticleDegenerationInSinglephaseElementApproach(model, (ParticleDataManager) dataManager, element,
          barycentre);

      // Inits the element (the elements of the new mesh need to be
      // "re-init'ed")
      element.init(); // !!! THIS IS THE INIT() WE NEED - HM !!!
    }
  }

  /**
   * Divides a particle boundary in nDiv vertices.
   * 
   * @author Marcella Andrade & Humberto Monteiro
   * 
   * @param particle A particle.
   * @param nDiv The number of points on the particle boundary.
   * @param needExtraLayer A boolean which indicates whether the particle needs
   *        a extra layer o discrete points inside the particle or just points
   *        on the boundary.
   * @param controlParameter A control parameter to calculate the number of
   *        extra layers.
   * @return A list of Vertex objects representing the points in the boundary.
   */
  public ArrayList<IPoint3d> divideParticle(Particle particle, int nDiv, boolean needExtraLayer, int controlParameter) {
    ArrayList<IPoint3d> discreteParticlePoints = particle.getDiscretizedShape(nDiv, needExtraLayer, controlParameter);
    return discreteParticlePoints;
  }

  /**
   * Method that divide all the particles genereted by data manager based on the
   * minimium characteristic size ('radius' of the smaller particle).
   * 
   * <p>NR = R/r * nr
   * 
   * <p>in which, 'NR' is the number of divisions of a current particle; 'R' is
   * the current particle radius; 'r' is the minimum particle radius e 'nr' is
   * number of divisions of the smaller particle (THIS 'nr' NUMBER IS HARDCODED
   * HERE! We assume that the smaller particle boundary should be divided into
   * aprox. 6 to 8 parts parts).
   * 
   * <p>*NOTE 1*: this method makes sense for spherical particles; for irregular
   * ones it returns the discretized shape (i.e., the particles corner points).
   * 
   * <p>*NOTE 2*: although the number of interior points for each particle is
   * somehow calculated and fixed by the routine, the consecutive triangulation
   * process may generate some unwanted points inside the particle (but the
   * tests didn't show any particle shape loss so far).
   * 
   * @author Marcella Andrade & Humberto Monteiro
   * 
   * @param dataManager A ParticleDataManager.
   */
  public void divideAllParticles(ModelDataManager dataManager) {
    ArrayList<IPoint3d> allDiscreteParticlesPoints = new ArrayList<IPoint3d>();
    int numbParticles = ((ParticleDataManager) dataManager).getParticleList().size();
    // Dividing the particles
    for (int i = 0; i < numbParticles; i++) {
      // # HARDCODED PARAMETER # - The number of divisions of the smallest
      // particle
      int numberDivSmallestParticle = 8;
      int nDiv = numberDivSmallestParticle
          * (int) Math.round(((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension()
              / this.smallestSizeParameter(dataManager));
      /*
       * If the current particle is '2x bigger' than the smaller, it'll need
       * additional points inside of itself, so the triangulation
       * "won't generate" (for the most part) unwanted points inside the
       * particle and the particle form will be kept.
       */
      boolean needExtraLayer = false;
      if (nDiv >= 2 * numberDivSmallestParticle) {
        needExtraLayer = true;
      }
      ArrayList<IPoint3d> discreteParticlePoints = new ArrayList<IPoint3d>();
      discreteParticlePoints = this.divideParticle(((ParticleDataManager) dataManager).getParticleList().get(i), nDiv,
          needExtraLayer, numberDivSmallestParticle);
      allDiscreteParticlesPoints.addAll(discreteParticlePoints);
    }
    // Adding all the discretized vertices in a unique list
    for (int i = 0; i < allDiscreteParticlesPoints.size(); i++) {
      Vertex vertex = new Vertex("p" + (i + 1), allDiscreteParticlesPoints.get(i));
      this.particleVerticesList.add(vertex);
    }
  }

  /**
   * Method to catch the smallest radius of a particle and than set it in the
   * element size to generate mesh.
   * 
   * @author Marcella Andrade
   * 
   * @param dataManager A model data manager.
   * @return The smallest particle radius.
   */
  public double smallestSizeParameter(ModelDataManager dataManager) {
    ArrayList<Particle> particleList = ((ParticleDataManager) dataManager).getParticleList();
    double[] particleRadioList = new double[particleList.size()];
    double minDist = 0;
    // Getting the minimum particle radius
    for (int i = 0; i < particleList.size(); i++) {
      particleRadioList[i] = ((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension();
      for (int j = 0; j < i; j++) {
        minDist = Math.min(particleRadioList[i], particleRadioList[j]);
      }
    }
    this.elementSize = minDist;
    return minDist;
  }

  /**
   * Generates a random mesh with triangular elements conforming to the domain
   * geometry and to the particles boundary.
   * 
   * <p>This method is similar to {@link RandomMesh#generateMesh()}.
   * 
   * @see RandomMesh
   * 
   * @author Humberto Monteiro & Marcella Andrade
   * 
   * @param dataManager A {@link ParticleDataManager}.
   * @return A mesh in {@link HalfEdgeDataStructure}.
   */
  public HalfEdgeDataStructure generateMesh(ModelDataManager dataManager) {
    System.out.println("\nGenerating mesh...");
    // Tic-
    long start = System.currentTimeMillis();

    // TODO !!! CHANGE THE INPUT HEDS HERE (INSTEAD OF PICKING THE ORIGINAL
    // HEDS,
    // GETTING THE BOUNDARY OF THE HEDS AND THEN PERFORM THE DIVISIONS,
    // CAVENDISH
    // AND TRIANGULATION) !!! - HM

    // Creating a Boundary object based on the input Model HEDS (stored in PDM)
    Boundary boundary = new Boundary(((ParticleDataManager) dataManager).getHalfEdgeDataStructure());

    // Setting the element size to the minimum particle charact. dimension
    this.elementSize = this.smallestSizeParameter(dataManager);

    // Dividing the boundary of the domain
    boundary.divideBoundary(this.elementSize);

    /*
     * Adding the particles vertices to the HEDS of the Boundary object (this
     * prevents the Cavendish of generating random points too close to the
     * particles discretization)
     */
    boundary.getNewDataStructure().getVerticesList().addAll(this.particleVerticesList);

    // Creating a Cavendish and generating random vertices all over the domain
    Cavendish cavendish = new Cavendish(this.elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHeds();

    /*
     * Checking if Cavendish has generated vertices inside some particle; if so,
     * remove it (this prevents the loss of the particle geometry)
     */
    LinkedList<Vertex> verticesList = cavendish.getNewDataStructure().getVerticesList();
    for (int i = 0; i < verticesList.size(); i++) {
      for (Particle particle : ((ParticleDataManager) dataManager).getParticleList()) {
        boolean isInside = ComputationalGeometry.isPointInCircle(verticesList.get(i).getCoords(),
            particle.getPosition(), particle.getCharacteristicDimension());
        if (isInside) {
          cavendish.getNewDataStructure().getVerticesList().remove(verticesList.get(i));
        }
      }
    }

    // Adding the particles discretization (vertices) to the HEDS again (as they
    // were removed previously)
    cavendish.getNewDataStructure().getVerticesList().addAll(this.particleVerticesList);

    // Performing Constrained Delaunay triangulation
    LinkedList<Vertex> inverted = new LinkedList<Vertex>();
    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    double tol = this.elementSize * 1E-9;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();
    delaunay.applyBoundaryRestrictions(boundary);

    // The mesh
    HalfEdgeDataStructure mesh = delaunay.fillHalfEdge();

    // Re-labeling vertices
    for (int j = 0; j < mesh.getVerticesList().size(); j++) {
      mesh.getVerticesList().get(j).setId(j + "");
    }

    System.out.println(mesh.getEdgesSummary());
    System.out.println(mesh.getSummary());

    // -Tac
    long end = System.currentTimeMillis();

    System.out.println("\nMesh generation took " + (end - start) + " ms");

    return mesh;
  }

  // TODO !!! ORGANIZE AND REVIEW THE FOLLOWING METHOD !!! - HM

  /**
   * Translates the HEDS object (mesh) to a Model object.
   * 
   * @author Humberto Monteiro & Marcella Andrade
   * 
   * @param mesh The new mesh.
   * @param numericalModel The original model.
   * @param dataManager The Particle Data Manager.
   */
  public void translateMeshToModel(HalfEdgeDataStructure mesh, Model numericalModel, ModelDataManager dataManager) {
    // Some local attributes
    ArrayList<Node> nodeList = new ArrayList<Node>();
    ArrayList<Element> elementList = new ArrayList<Element>();
    PointValues dofLabels = numericalModel.getNodesList().get(0).getNodeValues(Node.DOF_LABELS);

    // Creating nodes (from vertices)
    for (Vertex vertex : mesh.getVerticesList()) {
      // New node and set id and coordinates
      Node newNode = new Node();
      newNode.setLabel(vertex.getId());
      newNode.setPoint(vertex.getCoords());

      // Creating default node map
      // Restraints
      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(newNode.getPoint());
      // 'Springs'
      DoublePointValues springs = new DoublePointValues();
      springs.setPoint(newNode.getPoint());
      // Prescribed displacements
      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(newNode.getPoint());
      // Setting default values
      for (int i = 0; i < dofLabels.getSize(); i++) {
        restraints.addPointValue(false);
        springs.addPointValue(0.0);
        preDisplacements.addPointValue(0.0);
      }
      // Setting values to node map
      // newNode.setNodeValues(Node.DOF_LABELS, dofLabels); // THIS IS THE
      // EXCEPTION REASON!!! - HM
      newNode.setNodeValues(Node.RESTRAINTS, restraints);
      newNode.setNodeValues(Node.COEFFICIENTS_C, springs);
      newNode.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
      newNode.setAngle(0.0);

      // If new mesh node has the same coords. of inputed model, copy the
      // inputed map
      for (Node oldNode : numericalModel.getNodesList()) {
        if (newNode.getPoint().equals(oldNode.getPoint())) {
          newNode.setNodeValues(oldNode.getNodeValues());
        }
      }
      // Adding nodes to a list
      nodeList.add(newNode);
    }

    // Creating the elements (from faces)
    ArrayList<Vertex> auxIncidence = new ArrayList<Vertex>();
    for (Face face : mesh.getFacesList()) {
      // Instantiating the element
      ParametricElement element = new Triangular();

      // Setting label
      element.setLabel(face.getId());

      // Set analysis model
      element.setAnalysisModel(numericalModel.getGlobalAnalysisModel());
      element.setGlobalAnalysisModel(numericalModel.getGlobalAnalysisModel());

      // Set problem driver
      element.setProblemDriver(numericalModel.getProblemDriver());

      // Set shape
      element.setShape(new T3());

      // Set integration order
      int[] io = { 3, 0, 0 };
      element.setIntegrationOrder(io);

      // Set constitutive model
      element.setConstitutiveModel(numericalModel.getElementsList().get(0).getConstitutiveModel());

      // Set default degeneration
      element.addDegeneration((Degeneration) numericalModel.getDegenerationsList().get(0));

      auxIncidence.clear();
      HalfEdge halfEdge;
      for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++) {
        halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(j);
        auxIncidence.add(halfEdge.getVertex());
        auxIncidence.addAll(halfEdge.getInternalVertices());
      }
      auxIncidence.addAll(face.getInternalVertices());

      ArrayList<ElementNode> elementIncidence = new ArrayList<ElementNode>();
      for (int j = 0; j < auxIncidence.size(); j++) {
        ElementNode elementNode = new ElementNode();
        elementNode.setNode(nodeList.get(Integer.parseInt(auxIncidence.get(j).getId())));

        DoublePointValues preDisplacements = new DoublePointValues();
        preDisplacements.setPoint(auxIncidence.get(j).getCoords());

        for (int k = 0; k < dofLabels.getSize(); k++) {
          preDisplacements.addPointValue(0.0);
        }

        elementNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacements);
        // elementNode.setAngle(0.0);
        elementIncidence.add(elementNode);
      }

      element.setIncidence(elementIncidence);
      elementList.add(element);
    }

    // TODO !!! TREAT LOADINGS PROPERLY, I.E., CHECK THE LINE IN WHICH THE LOAD
    // IS APPLIED ON THE INPUTED MODEL AND THEN CREATING THE NODALLOADS ON THE
    // NEW MESH !!! (obs: the persistence will need to handle the new loading
    // for
    // the output print) - HM

    // Loadings
    HashMap<Element, ArrayList<ElementLoad>> newLoadList = new HashMap<Element, ArrayList<ElementLoad>>();
    LoadCombination loadCombinationNew = new LoadCombination();
    ArrayList<FemLoading> newFemLoadList = new ArrayList();
    if (numericalModel.getLoadCombinationsList() != null) {
      int numbCom = numericalModel.getLoadCombinationsList().size();
      for (int i = 0; i < numbCom; i++) {
        String comblabel = numericalModel.getLoadCombinationsList().get(i).getLabel();
        ArrayList<LoadCase> loadCases = numericalModel.getLoadCombinationsList().get(i).getLoadCasesList();
        for (int j = 0; j < loadCases.size(); j++) {
          // This string has to have the same label of the loading label of
          // numerical model
          String caseLabel = loadCases.get(j).getLabel();
          loadCases.get(j).getLoading();
          // String ScalarFunctionLAbel =
          // loadCases.get(j).getScalarFunction().getLabel();
          for (int k = 0; k < numericalModel.getLoadingList().size(); k++) {
            FemLoading loadCurrent = numericalModel.getLoadingList().get(k);
            loadCurrent.getElmLineLoads().keySet();
            // String LoadingLabelCurrent = LoadCurrent.getLabel();
            Set<Element> elementLabels = loadCurrent.getElmLineLoads().keySet();
            // Object[] elementsLabelsInArray = elementLabels.toArray();
            // elementsLabelsInArray.
            Element elLoaded = elementLabels.iterator().next();
            ArrayList<ElementNode> elIncidence = elLoaded.getIncidence();

            for (int inc = 0; inc < elIncidence.size(); inc++) {
              double[] coord = elIncidence.get(inc).getCoords();
              for (int n = 0; n < nodeList.size(); n++) {

                for (int el = 0; el < elementList.size(); el++) {
                  ArrayList<ElementNode> incOfNewElemnt = elementList.get(el).getIncidence();
                  ArrayList<ElementLoad> newElementLoadList = new ArrayList<ElementLoad>();
                  for (int incNew = 0; incNew < incOfNewElemnt.size(); incNew++) {
                    if (incOfNewElemnt.get(incNew).getCoords().equals(coord)) {
                      FemLoading femLoadNew = new FemLoading();
                      ElementLineLoad newLineLoad = new ElementLineLoad();
                      femLoadNew.setLabel(caseLabel + " Novo" + el);
                      PointLoad ptLoad = new PointLoad();
                      ptLoad.setCoord(incOfNewElemnt.get(incNew).getPoint());
                      DoublePointValues dpv = new DoublePointValues();
                      PointValues nodeValues = incOfNewElemnt.get(inc).getNode()
                          .getNodeValues(ElementNode.STATE_VARIABLE);
                      double loadLine = nodeValues.getDoublePointValue().get(0);
                      dpv.addPointValue(loadLine);
                      dpv.setPoint(incOfNewElemnt.get(inc).getNode().getPoint());
                      ptLoad.setLoad(dpv);
                      newLineLoad.add(ptLoad);
                      newLineLoad.initShape();
                      femLoadNew.addLineLoad(elementList.get(el), newLineLoad);
                      // LoadNew.addLineLoad(elementList.get(el),
                      // LoadCurrent.getElmLineLoad(elLoaded).get(0));
                      newElementLoadList.add(newLineLoad);
                      newFemLoadList.add(femLoadNew);
                      newLoadList.get(elementList.get(el)).addAll(newElementLoadList);
                      newLoadList.put(elementList.get(el), loadCurrent.getElmLineLoad(elLoaded));

                      LoadCase lcNew = new LoadCase();
                      lcNew.setLabel(caseLabel + " Novo" + el);
                      lcNew.setScalarFunction(numericalModel.getLoadCombinationsList().get(i).getLoadCasesList().get(0)
                          .getScalarFunction());
                      lcNew.setIsIncremental(
                          numericalModel.getLoadCombinationsList().get(i).getLoadCasesList().get(0).isIncremental());
                      loadCombinationNew.add(lcNew);

                    }
                  }

                }
              }
            }

          }
        }

      }
    }

    numericalModel.getNodesList().clear();
    numericalModel.getElementsList().clear();

    numericalModel.getNodesList().addAll(nodeList);
    numericalModel.getElementsList().addAll(elementList);
    System.out.println(" Load list before changing");
    System.out.println(numericalModel.getLoadingList().get(0).toString());
    numericalModel.getLoadingList().clear();

    for (int i = 0; i < newFemLoadList.size(); i++) {
      numericalModel.getLoadingList().set(i, newFemLoadList.get(i));
      // numericalModel.getLoadingList().add(newFemLoadList.get(i));
    }
    System.out.println(" Load list after changing");
    System.out.println(numericalModel.getLoadingList().get(0).toString());

    numericalModel.getLoadCombinationsList().clear();
    numericalModel.getLoadCombinationsList().add(loadCombinationNew);
    // FemLoading load = new FemLoading();
    // load.setLabel("load");
    // DoublePointValues dpv = new DoublePointValues();
    // dpv.addPointValue(1.0);
    // dpv.addPointValue(0.0);
    // int numb = numericalModel.getNodesList().size() - 1;
    // load.setNodalValues(numericalModel.getNodesList().get(numb), dpv);
    // // load.setNodalValues(numericalModel.getNodesList().get(4), dpv);
    //
    // ScalarFunction sf = new ConstantFunction();
    // sf.setLabel("sf");
    // sf.setAmplitude(1.0);
    //
    // LoadCase lcase = new LoadCase();
    // lcase.setLabel(load.getLabel());
    // lcase.setScalarFunction(sf);
    // lcase.setIsIncremental(false);
    //
    // LoadCombination lcomb = new LoadCombination();
    // lcomb.setLabel("lcomb");
    // lcomb.add(lcase);
    //
    // numericalModel.getLoadingList().add(load);
    // numericalModel.getLoadCombinationsList().add(lcomb);

  } // end generate mesh

  /**
   * Checks whether the element barycentre is inside a particle or not; if it
   * is, replaces the inputed degeneration by the one related to the particle.
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   * 
   * @see NonConformMeshSinglephaseElementTreatTypeSetuper
   * 
   * @author Humberto Monteiro
   *
   * @param numericalModel The numerical model used to solve the problem.
   * @param dataManager The particle data manager with the particles info.
   * @param element The current element in
   *        #{@link ConformMeshTreatTypeSetuper#setUp(Model, ModelDataManager)}.
   * @param barycentre The current element barycentre.
   * 
   */
  private void changeParticleDegenerationInSinglephaseElementApproach(Model numericalModel,
      ParticleDataManager dataManager, Element element, IPoint3d barycentre) {
    for (Particle particle : dataManager.getParticleList()) {

      boolean isInsideParticle = false;

      isInsideParticle = isInsideParticle(barycentre, particle);

      if (isInsideParticle) {
        System.out.println("Passou aqui! setUpConformMeshApproach");
        // The elm dgns will be changed, so...
        element.setHasChangedDegeneration(true);

        // Removing the inputed element degeneration
        element.getDegenerations().clear();

        // Getting the particle dgn name from the 'dataManager'; 2nd label
        String partDgnLabel = dataManager.getDegenerationLabels().get(1);

        // Getting the particle degeneration object from 'numericalModel'
        Degeneration partDgn = numericalModel.getDegeneration(partDgnLabel);

        // Replacing the inputed default degeneration by the correct dgn.
        element.addDegeneration(partDgn);

      } // end if isInsideParticle

    } // end for each particle

  } // end changeParticleDegenerationInPixelApproach

  /**
   * Checks whether a point is inside a particle or not.
   * 
   * <p>"Auxiliary method extracted just for better reading of the code."
   * 
   * @author Humberto Monteiro
   * 
   * @param point A point.
   * @param particle A particle
   * @return true, if it is or false, otherwise.
   * 
   */
  private boolean isInsideParticle(IPoint3d point, Particle particle) {
    boolean isInsideParticle = false;

    if (particle instanceof SphericalParticle) {
      isInsideParticle = ComputationalGeometry.isPointInOrOnCircle(point, particle.getPosition(),
          particle.getCharacteristicDimension());
    }

    if (particle instanceof IrregularParticle) {
      isInsideParticle = ComputationalGeometry
          .isPointInPolygonByRayCast2(((IPolygon) particle.getShape()).getPointsList(), point);
    }
    return isInsideParticle;
  }

  public double getElementSize() {
    return elementSize;
  }

  public void setElementSize(double elementSize) {
    this.elementSize = elementSize;
  }

} // end class
