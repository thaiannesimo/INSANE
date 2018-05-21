package br.ufmg.dees.insane.model.mesostructuremodel.setuper;

import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.ConstrainedDelaunay;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.Frame;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.LinearCubic1DCart;
import br.ufmg.dees.insane.model.mesh.Mesh;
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
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;
import java.util.LinkedList;

public class LatticeModelTreatTypeSetuper implements Setuper {

  private double elementSize;
  private ArrayList<Vertex> particleVerticesList = new ArrayList<Vertex>();
  Mesh mesh;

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
  public HalfEdgeDataStructure generateMeshAsConform(ModelDataManager dataManager) {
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

  /**
   * A Method to generate a conform mesh with small element size A method to
   * generate the mesh. CONFORM MESH
   */
  public void generateMesh(ModelDataManager dataManager) {
    Boundary boundary = new Boundary(((ParticleDataManager) dataManager).getHalfEdgeDataStructure());
    elementSize = this.smallestSizeParameter(dataManager);
    boundary.divideBoundary(elementSize);
    Cavendish cavendish = new Cavendish(elementSize, boundary);
    cavendish.fillNodes();
    cavendish.fillHeds();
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
    LinkedList<Vertex> inverted = new LinkedList<Vertex>();

    int i = cavendish.getNewDataStructure().getVerticesList().size() - 1;
    do {
      inverted.add(cavendish.getNewDataStructure().getVerticesList().get(i));
      i += -1;
    } while (i >= 0);

    double tol = elementSize * 0.000000001;
    ConstrainedDelaunay delaunay = new ConstrainedDelaunay(inverted);
    delaunay.setTolerance(tol);
    delaunay.compute();

    delaunay.applyBoundaryRestrictions(boundary);
    HalfEdgeDataStructure newDataStructure = delaunay.fillHalfEdge();
    ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().setEdgesList(newDataStructure.getEdgesList());
    ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().setVerticesList(newDataStructure.getVerticesList());
    // System.out.println(newDataStructure.getSummary());
  }

  /**
   * Mesh LESS REFINED A method to generate the mesh connecting the centers of
   * this particles that already came in the ParticleDataManager half edge data
   * Structure.
   */
  public void generateMeshParticleCenters(ModelDataManager dataManager) {
    Boundary boundary = new Boundary(((ParticleDataManager) dataManager).getHalfEdgeDataStructure());
    // Sera que nao divide os graos tambem ou enetende que é boundary e o que é
    // grao
    elementSize = this.bigestSizeParameter(dataManager);
    boundary.divideBoundary(elementSize);
    // Adding the particles centers inside the Half Edge Data Structure in the
    // vertices list.
    for (int j = 0; j < ((ParticleDataManager) dataManager).getParticleList().size(); j++) {
      Vertex vertice = new Vertex((" " + j),
          ((ParticleDataManager) dataManager).getParticleList().get(j).getPosition());
      ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getVerticesList().add(vertice);
    }
    // this.fillHedsSWithParticleCentersData(dataManager);
    LinkedList<Vertex> particleCentersVertexList = new LinkedList<Vertex>();
    particleCentersVertexList = ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getVerticesList();
    // particleCentersVertexList.addAll(boundary.getOriginalDataStructure().getVerticesList());
    // Adding the divided boundary vertex to the vertices list of this data
    // strucutere
    for (int i = 0; i < boundary.getNewDataStructure().getVerticesList().size(); i++) {
      particleCentersVertexList.add(boundary.getNewDataStructure().getVerticesList().get(i));
    }
    // int numbParticles = particleCentersVertexList.size();
    Delaunay delaunay = new Delaunay(particleCentersVertexList);
    // delaunay.setTolerance(tol);
    delaunay.compute();
    // delaunay.applyBoundaryRestrictions(boundary);
    HalfEdgeDataStructure newDataStructure = delaunay.fillHalfEdge();
    // Coping the new data structure on data MAneger half edge.
    ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().setEdgesList(newDataStructure.getEdgesList());
    ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().setVerticesList(newDataStructure.getVerticesList());
    // System.out.println(" sobre Dealaunay numero de faces " +
    // delaunay.getHalfEdge().getNumberOfFaces());
    // System.out.println(" sobre Dealaunay sumario " +
    // delaunay.getHalfEdge().getSummary());
    System.out.println(" Saída da MALHA SIMPLES");
    System.out.println(((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getEdgesSummary());
  }

  /**
   * Method that fills the halfedgeStrcture from the points generated from
   * particles.
   * 
   * @param dataManager this model data manager
   */
  public void fillHedsSWithParticleData(ModelDataManager dataManager) {
    // HalfEdgeDataStructure adicionalVertex = new HalfEdgeDataStructure();
    ArrayList<Vertex> verticesParticles = this.divideAllParticles(dataManager);
    for (int j = 0; j < verticesParticles.size(); j++) {
      ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().addVertex(verticesParticles.get(j));
      // System.out.println(" Vertice das particulas " +
      // verticesParticles.get(j).getId());
    }
    System.out
        .println(" sumario da Heads" + ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getSummary());
  }

  /**
   * Method that fills the halfedgeStrcture from the points generated from
   * particles.
   * 
   * @param dataManager the model data manager of this model
   */
  public void fillHedsSWithParticleCentersData(ModelDataManager dataManager) {
    for (int j = 0; j < ((ParticleDataManager) dataManager).getParticleList().size(); j++) {
      Vertex vertice = new Vertex((" " + j),
          ((ParticleDataManager) dataManager).getParticleList().get(j).getPosition());
      ((ParticleDataManager) dataManager).getHalfEdgeDataStructure().getVerticesList().add(vertice);
    }
  }

  /**
   * Method that divide only one particle in nDiv vertex in the particle
   * boundary.
   * 
   * @param particle this particle
   * @param nDiv number of divisions
   * @return list of vertex that will be used to discretize all problem
   *         analyzed.
   * @author Marcella
   */
  public ArrayList<Vertex> divideParticle(Particle particle, int nDiv) {
    ArrayList<IPoint3d> discreteParticlePoints = particle.getDiscretizedShape(nDiv, false, 6);
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    for (int i = 0; i < discreteParticlePoints.size(); i++) {
      Vertex vertex = new Vertex(i + "", discreteParticlePoints.get(i));
      discreteParticleVertices.add(vertex);
    }
    return discreteParticleVertices;
  }

  /**
   * Method to catch the smallest radius of a particle and than set it in the
   * element size to generate mesh for example.
   * 
   * @param dataManager this model data Manaeger
   * @return the smallest radius particle
   * @author Marcella
   */
  public double smallestSizeParameter(ModelDataManager dataManager) {
    ArrayList<Particle> particleList = ((ParticleDataManager) dataManager).getParticleList();
    // double[] particleRadioList = new double[particleList.size()];
    double minDist = 0;
    int i = particleList.size() - 1;
    minDist = ((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension();
    // for (int i = 0; i < particleList.size(); i++) {
    // particleRadioList[i] = ((ParticleDataManager)
    // dataManager).getParticleList().get(i).getCharacteristicDimension();
    // for (int j = 0; j < i; j++) {
    // minDist = Math.min(particleRadioList[i], particleRadioList[j]);
    // }
    // }
    this.elementSize = minDist;
    System.out.println(" Menor particula " + minDist);
    return minDist;
  }

  /**
   * Method to return the biggest radio of a particle.
   * 
   * @param dataManager the data manager of this model
   * @return biggest radio
   */
  public double bigestSizeParameter(ModelDataManager dataManager) {
    // ArrayList<Particle> particleList = ((ParticleDataManager)
    // dataManager).getParticleList();
    double maxDist = ((ParticleDataManager) dataManager).getParticleList().get(0).getCharacteristicDimension();
    this.elementSize = maxDist;
    System.out.println(" Maior particula " + maxDist);
    return maxDist;
  }

  /**
   * Method that divide all particles genereted based on the minimium
   * characteristic size.
   * 
   * @param dataManager
   * @return ArrayList<Vertex>divideAllParticles filled with the vertex that are
   *         in the particles boundary.
   */
  public ArrayList<Vertex> divideAllParticles(ModelDataManager dataManager) {
    ArrayList<Vertex> discreteParticleVertices = new ArrayList<Vertex>();
    ArrayList<Vertex> discreteAllParticlesVertices = new ArrayList<Vertex>();
    int numbParticles = ((ParticleDataManager) dataManager).getParticleList().size();
    int count = 0;
    for (int i = 0; i < numbParticles; i++) {
      int numberDivSmallestParticle = 6;
      int div = numberDivSmallestParticle
          * (int) Math.round(((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension()
              / this.smallestSizeParameter(dataManager));
      discreteParticleVertices = this.divideParticle(((ParticleDataManager) dataManager).getParticleList().get(i), div);
      for (Vertex vertex : discreteParticleVertices) {
        System.out.println("\nDiscretized Particle");
        System.out.println(vertex.getCoords().getX() + "; " + vertex.getCoords().getY());
      }
      count = count + div;
      System.out.println(" Lista da Particula " + i);
      System.out.println(" Dividida em " + div);
      System.out.println(" raio particula atual "
          + ((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension());
      System.out.println(" raio particula menor " + this.smallestSizeParameter(dataManager));
      System.out.println(" razão dos raios  "
          + (((ParticleDataManager) dataManager).getParticleList().get(i).getCharacteristicDimension()
              / this.smallestSizeParameter(dataManager)));
      for (Vertex vertex : discreteParticleVertices) {
        discreteAllParticlesVertices.add(vertex);
        // System.out.println(" posição" + vertex + " pontos com coordenadas " +
        // vertex.getCoords().getX() + " e y = " + vertex.getCoords().getY());
      }
      // for (int j = i * discreteParticleVertices.size(); j < (i + 1) * div; j
      // ++ ) {
      // discreteAllParticlesVertices.addAll(j, discreteParticleVertices);
      // }
    }
    System.out.println(" count vale " + count);
    return discreteAllParticlesVertices;
  }

  /**
   * Translates the HEDS object (mesh) to a Model object. Creat a lattice of
   * frame Element type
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

    // Starting Nodes from Vertices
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

    // Creating the elements (from edges)
    ArrayList<Vertex> auxIncidence = new ArrayList<Vertex>();
    for (Edge edge : mesh.getEdgesList()) {
      FrameElement element = new FrameElement();
      // Setting label
      element.setLabel(edge.getId());

      // Set analysis model
      // PLANE FRAME
      element.setAnalysisModel(new PlaneFrame());
      // PLANE FRAME
      element.setGlobalAnalysisModel(new PlaneFrame());

      // Set problem driver as FRAME
      Frame pd = new Frame();
      element.setProblemDriver(pd);

      // Set constitutive model
      element.setConstitutiveModel(numericalModel.getElementsList().get(0).getConstitutiveModel());

      // Set default degeneration
      element.addDegeneration((Degeneration) numericalModel.getDegenerationsList().get(0));

      // Set shape
      element.setShape(new L2());

      auxIncidence.clear();
      // HalfEdge halfEdge;

      // Starting Elements from Edges
      // creating the elements

      // // initial incidence node
      ElementNode enStart = new ElementNode();
      for (int i = 0; i < nodeList.size(); i++) {
        if (edge.getVStart().getCoords().equals(nodeList.get(i).getPoint())) {
          enStart.setNode(nodeList.get(i));
        }
      }

      // DoublePointValues preDisplacements = new DoublePointValues();
      // preDisplacements.setPoint(auxIncidence.get(j).getCoords());
      // enStart.setAngle(0);
      // enStart.setDofLables(numericalModel.getNode(0)
      // ;numericalModel.getNode(edge.getVStart().getCoords().getX() ,
      // edge.getVStart().getCoords().getY()).getD);
      //
      BooleanPointValues releasesI = new BooleanPointValues();
      releasesI.setPoint(edge.getVStart().getCoords());
      //
      DoublePointValues preDisplacementsI = new DoublePointValues();
      preDisplacementsI.setPoint(edge.getVStart().getCoords());

      //
      // // final incidence node
      ElementNode enEnd = new ElementNode();
      for (int i = 0; i < nodeList.size(); i++) {
        if (edge.getVEnd().getCoords().equals(nodeList.get(i).getPoint())) {
          enEnd.setNode(nodeList.get(i));
        }
      }

      //
      BooleanPointValues releasesF = new BooleanPointValues();
      releasesF.setPoint(edge.getVEnd().getCoords());
      //
      DoublePointValues preDisplacementsF = new DoublePointValues();
      preDisplacementsF.setPoint(edge.getVStart().getCoords());

      //
      ArrayList<ElementNode> list = new ArrayList<ElementNode>();
      list.add(enStart);
      list.add(enEnd);

      element.setIncidence(list);
      elementList.add(element);
      // numericalModel.add(element);
      // Restraint and loadings

    }
    numericalModel.getNodesList().clear();
    numericalModel.getElementsList().clear();

    numericalModel.getNodesList().addAll(nodeList);
    numericalModel.getElementsList().addAll(elementList);
    // Restraints
    // Loadings
    FemLoading load = new FemLoading();
    load.setLabel("load");
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1.0);
    dpv.addPointValue(0.0);
    int numb = numericalModel.getNodesList().size() - 1;
    load.setNodalValues(numericalModel.getNodesList().get(numb), dpv);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    numericalModel.getLoadingList().add(load);
    numericalModel.getLoadCombinationsList().add(lcomb);

    System.out.println(" Gerou modelo :");
    System.out.println("Numero de nós = " + numericalModel.getNodesList().size());
    System.out.println(" elemento tipo " + numericalModel.getElementsList().size());
  }

  /**
   * Translates the HEDS object (mesh) to a Model object. Creat a lattice of
   * frame Element type
   * 
   * @author Humberto Monteiro & Marcella Andrade
   * 
   * @param mesh The new mesh.
   * @param numericalModel The original model.
   * @param dataManager The Particle Data Manager.
   */
  public void translateMeshToModelPlaneTruss(HalfEdgeDataStructure mesh, Model numericalModel,
      ModelDataManager dataManager) {
    // Creating new informations of analysis to make a plan be a frame
    PlaneTruss planetruss = new PlaneTruss();
    Frame pd = new Frame();
    numericalModel.setGlobalAnalysisModel(new PlaneTruss());
    numericalModel.getAnalysisModelsList().clear();
    numericalModel.add(planetruss);
    // Changing the problem driver
    numericalModel.setProblemDriver(pd);
    // Naming model
    numericalModel.setLabel("Lattice Model");

    // Some local attributes
    ArrayList<Node> nodeList = new ArrayList<Node>();
    ArrayList<Element> elementList = new ArrayList<Element>();
    // Creat the Dx and Dy of all nodes, based on the first node.
    PointValues dofLabels = numericalModel.getNodesList().get(0).getNodeValues(Node.DOF_LABELS);
    String dofForElemenent = numericalModel.getNodesList().get(0).DOF_LABELS;
    StringPointValues dof = new StringPointValues();
    dof.addPointValue(dofForElemenent);
    // Starting Nodes from Vertices
    for (Vertex vertex : mesh.getVerticesList()) {
      // New node and set id and coordinates
      Node newNode = new Node();
      // String label = .substring(1);
      // Need to be refator to label nodes corectly
      // newNode.setLabel(vertex.getId());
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
      IntPointValues equations = new IntPointValues();
      DoublePointValues stateVar = new DoublePointValues();
      DoublePointValues unknowDualVar = new DoublePointValues();
      // Setting default values
      for (int i = 0; i < dofLabels.getSize(); i++) {
        restraints.addPointValue(false);
        springs.addPointValue(0.0);
        preDisplacements.addPointValue(0.0);
        equations.addPointValue(0);
        unknowDualVar.addPointValue(0.0);
        // stateVariable.addPointValue(0.00);;
        stateVar.addPointValue(0.0);
      }
      // Setting values to node map
      newNode.setNodeValues(Node.DOF_LABELS, dofLabels); // THIS IS THE
      // EXCEPTION REASON!!! - HM
      newNode.setNodeValues(Node.RESTRAINTS, restraints);
      newNode.setNodeValues(Node.COEFFICIENTS_C, springs);
      newNode.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
      newNode.setNodeValues(Node.EQUATIONS, equations);
      newNode.setNodeValues(Node.STATE_VARIABLE, stateVar);
      newNode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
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
    // Re labeling the nodes with label i +1
    for (int i = 0; i < nodeList.size(); i++) {
      nodeList.get(i).setLabel(Integer.valueOf(i + 1).toString());
    }
    // Creating the elements (from edges)
    ArrayList<Vertex> auxIncidence = new ArrayList<Vertex>();

    for (Edge edge : mesh.getEdgesList()) {
      FrameElement element = new FrameElement();
      // Bar element = new Bar();
      // Setting label
      element.setLabel(edge.getId());

      // Set analysis model
      element.setAnalysisModel(planetruss);
      element.setGlobalAnalysisModel(planetruss);

      // Set problem driver

      element.setProblemDriver(pd);

      // Set constitutive model
      element.setConstitutiveModel(numericalModel.getElementsList().get(0).getConstitutiveModel());

      // Set default degeneration
      element.addDegeneration((Degeneration) numericalModel.getDegenerationsList().get(0));

      // PrescribedDegeneration prescribedDegeneration = new
      // PrescribedDegeneration();
      // prescribedDegeneration.setIx(numericalModel.getDegenerationsList().get(0).getGeometricProperties().getThickness());
      // prescribedDegeneration.setIy(numericalModel.getDegenerationsList().get(0).getGeometricProperties().getInertiaY());
      // prescribedDegeneration.setIz(numericalModel.getDegenerationsList().get(0).getGeometricProperties().getInertiaZ());
      // prescribedDegeneration.setArea(numericalModel.getDegenerationsList().get(0).getGeometricProperties().getArea());
      // element.addDegeneration(prescribedDegeneration);
      // Set shape
      element.setShape(new LinearCubic1DCart());

      auxIncidence.clear();
      // HalfEdge halfEdge;

      // Starting Elements from Edges
      // creating the elements

      // // initial incidence node
      ElementNode enStart = new ElementNode();
      for (int j = 0; j < nodeList.size(); j++) {
        if (edge.getVStart().getCoords().equals(nodeList.get(j).getPoint())) {
          enStart.setNode(nodeList.get(j));
          enStart.setElementNodeValues(nodeList.get(j).getNodeValues());
          // enStart.setDofLables((StringPointValues)
          // nodeList.get(j).getNodeValues().get("DOF_LABELS"));
          enStart.setNodeValues(nodeList.get(j).getNodeValues());
          // ((DoublePointValues)
          // nodeList.get(j).getNodeValues().get("STATE_VARIABLE"));
          enStart.setLabel(nodeList.get(j).getLabel());
        }
      }
      BooleanPointValues releasesI = new BooleanPointValues();
      releasesI.setPoint(edge.getVStart().getCoords());
      //
      DoublePointValues preDisplacementsI = new DoublePointValues();
      preDisplacementsI.setPoint(edge.getVStart().getCoords());

      //
      // // final incidence node
      ElementNode enEnd = new ElementNode();
      for (int i = 0; i < nodeList.size(); i++) {
        if (edge.getVEnd().getCoords().equals(nodeList.get(i).getPoint())) {
          enEnd.setNode(nodeList.get(i));
          enEnd.setNodeValues(nodeList.get(i).getNodeValues());
          enEnd.setElementNodeValues(nodeList.get(i).getNodeValues());
          // enEnd.setDofLables((StringPointValues)
          // nodeList.get(i).getNodeValues().get("DOF_LABELS"));
          // enEnd.setDofLables((StringPointValues)
          // nodeList.get(i).getNodeValues().get("STATE_VARIABLE"));
          // enEnd.setLabel(nodeList.get(i).getLabel());
        }
      }

      //
      // BooleanPointValues releasesF = new BooleanPointValues();
      // releasesF.setPoint(edge.getVEnd().getCoords());
      // //
      // DoublePointValues preDisplacementsF = new DoublePointValues();
      // preDisplacementsF.setPoint(edge.getVStart().getCoords());
      //
      // for (int j = 0; j < dofLabels.getSize(); j++) {
      // try {
      // releasesI.addPointValue((Boolean) edge.getValue("RELEASE-" +
      // dofLabels.getIntPointValue(j) + "-I"));
      // } catch (NullPointerException e) {
      // releasesI.addPointValue(false);
      // }
      //
      // try {
      // releasesF.addPointValue((Boolean) edge.getValue("RELEASE-" +
      // dofLabels.getIntPointValue(j) + "-F"));
      // } catch (NullPointerException e) {
      // releasesF.addPointValue(false);
      // }
      //
      // try {
      // preDisplacementsI
      // .addPointValue((Double) edge.getVStart().getValue("PREDISPLACEMENT-" +
      // dofLabels.getIntPointValue(j)));
      // } catch (NullPointerException e) {
      // preDisplacementsI.addPointValue(0.0);
      // }
      //
      // try {
      // preDisplacementsF
      // .addPointValue((Double) edge.getVEnd().getValue("PREDISPLACEMENT-" +
      // dofLabels.getIntPointValue(j)));
      // } catch (NullPointerException e) {
      // preDisplacementsF.addPointValue(0.0);
      // }
      // }
      //
      // enStart.getElementNodeValues().put(ElementNode.LIBERATIONS, releasesI);
      // enEnd.getElementNodeValues().put(ElementNode.LIBERATIONS, releasesF);
      //
      // enStart.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE,
      // preDisplacementsI);
      // enEnd.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE,
      // preDisplacementsF);
      //
      ArrayList<ElementNode> list = new ArrayList<ElementNode>();
      list.add(enStart);
      list.add(enEnd);
      element.setProblemDriver(pd);
      element.setIncidence(list);
      element.setNode(enStart, 0);
      element.setNode(enEnd, 1);

      // Trying to fill the getDofLabels of all elements nodes.
      // ArrayList<StringPointValues> nodalDoflabels =
      // element.getAnalysisModel()
      // .getDofLabels(element.getIncidence().size());
      // ListIterator<ElementNode> nodes =
      // element.getIncidence().listIterator();
      // int i = 0;
      // StringPointValues oldDofs = new StringPointValues();
      // StringPointValues newDofs = new StringPointValues();
      // while (nodes.hasNext()) {
      // ElementNode node = nodes.next();
      // newDofs = nodalDoflabels.get(i);
      // node.setDofLables(newDofs);
      // if (node.getNodeValues(Node.DOF_LABELS) == null) {
      // element.getNode(i).init(newDofs);
      // } else {
      // oldDofs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
      // if (newDofs.getSize() > oldDofs.getSize()) {
      // element.getNode(i).init(newDofs);
      // } else { // gfem
      // element.getNode(i).init(oldDofs); // gfem
      // }
      // }
      // i++;
      // }
      elementList.add(element);
      // numericalModel.add(element);
      // Restraint and loadings

    }
    // for (int e = 0; e < elementList.size(); e++) {
    //
    // int[] equations = new
    // int[elementList.get(e).getNumberOfDegreesOfFreedom()];
    // ElementNode nodes[] = { elementList.get(e).getNode(0),
    // elementList.get(e).getNode(1) };
    // int i = 0;
    // for (ElementNode node : nodes) {
    // int nDof = node.getDofLables().getSize();
    // for (int j = 0; j < nDof; j++) {
    // if (nDof == elementList.get(e).getAnalysisModel().getNumberOfDof(1)) {
    // equations[j + i] = node.getNodeValues(Node.EQUATIONS)
    // .getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
    // } else {
    // equations[j + i] =
    // node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
    // }
    //
    // }
    // i += nDof;
    // IntPointValues numbofD = new IntPointValues();
    // numbofD.addPointValue(i);
    // node.setGlobalDofIndexes(numbofD);
    // }
    //
    // }

    numericalModel.getNodesList().clear();
    numericalModel.getElementsList().clear();

    numericalModel.getNodesList().addAll(nodeList);
    numericalModel.getElementsList().addAll(elementList);
    // Restraints
    // Loadings
    FemLoading load = new FemLoading();
    load.setLabel("load");
    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1.0);
    dpv.addPointValue(0.0);
    int numb = numericalModel.getNodesList().size() - 1;
    load.setNodalValues(numericalModel.getNodesList().get(numb), dpv);

    ScalarFunction sf = new ConstantFunction();
    sf.setLabel("sf");
    sf.setAmplitude(1.0);

    LoadCase lcase = new LoadCase();
    lcase.setLabel(load.getLabel());
    lcase.setScalarFunction(sf);
    lcase.setIsIncremental(false);

    LoadCombination lcomb = new LoadCombination();
    lcomb.setLabel("lcomb");
    lcomb.add(lcase);

    numericalModel.getLoadingList().add(load);
    numericalModel.getLoadCombinationsList().add(lcomb);

    System.out.println(" Gerou modelo :");
    System.out.println("Numero de nós = " + numericalModel.getNodesList().size());
    System.out.println(" elemento tipo " + numericalModel.getElementsList().size());
  }

  /**
   * Sets DOF labels.
   */
  public void setDofLabels() {

  }

  // TODO !!! TREAT LOADINGS PROPERLY, I.E., CHECK THE LINE IN WHICH THE LOAD
  // IS APPLIED ON THE INPUTED MODEL AND THEN CREATING THE NODALLOADS ON THE
  // NEW MESH !!! (obs: the persistence will need to handle the new loading for
  // the output print) - HM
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
        System.out.println("Passou aqui! LATTICEMeshApproach");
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

  @Override
  public void setUp(Model model, ModelDataManager dataManager) {
    // Filling halfEdgeDataStructure with the boundary around particles already
    // divided
    // fillHedsSWithParticleData(dataManager);
    // Filling half edfe dara structure of the particle data manager its self
    // thats why it a void method.
    // fillHedsSWithParticleCentersData(dataManager);
    // divideAllParticles(dataManager);
    // Generate Mesh with particle centers and divided boundary Only
    generateMeshParticleCenters(dataManager);
    this.translateMeshToModelPlaneTruss(((ParticleDataManager) dataManager).getHalfEdgeDataStructure(), model,
        dataManager);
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

      System.out.println(" Passo pela mudanca de degeneracao");
      System.out.println(" Modelo" + model.getLabel());
      System.out.println(" Elementos " + model.getElementsList().get(0).getLabel());
      System.out.println(" Half Edge do Data Manager ");
      for (int i = 0; i < model.getElementsList().size(); i++) {
        System.out.println(" Elemento " + model.getElementsList().get(i).getLabel() + " com degeneração ");
        // System.out.println(model.getElementsList().get(i).getDegenerations().get(0));

      }
    }

  }

}
