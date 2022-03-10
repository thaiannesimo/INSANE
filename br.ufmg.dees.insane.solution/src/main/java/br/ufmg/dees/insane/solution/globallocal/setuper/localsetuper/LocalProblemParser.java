package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class creates an adaptive Local GFEM Model from its
 * HalfEdgeDataStructure. The properties of the model are filled with attributes
 * from the class LocalSetuperGFem.
 * <p>
 * *NOTE*: If you want to enrich the local problem, all the nodes will be
 * enriched with the same enrichment function. So far only polynomial enrichment
 * is expected.
 * <p>
 * *NOTE*: The local adaptive model will not be subject to any load present in
 * the global model.
 * <p>
 * *NOTE*: Works only for two-dimensional problems.
 * 
 * @author Gabriela Fonseca
 */

public class LocalProblemParser {

  /**
   * Default constructor.
   */
  public LocalProblemParser() {

  }

  // # BEGIN METHODS #

  /**
   * Builds a GFEM adaptive Local Model.
   * 
   * @author Gabriela Fonseca
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localLabel The label of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localProblemDriver The ProblemDriver of the adaptive local model.
   * @param localMaterial The Material of the adaptive local model.
   * @param localDegeneration The Degeneration of the adaptive local model.
   * @param localConstitutiveModel The Constitutive Model of the adaptive local
   *          model.
   * @param localLoadCombination The LoadCombination of the adaptive local
   *          model.
   * @param localEnrichmentsList The enrichment list of the adaptive local
   *          model.
   * @return A local Model.
   */
  public static GFemModel translateMeshToModel(HalfEdgeDataStructure localHeds, String localLabel, AnalysisModel localAnalysisModel, ProblemDriver localProblemDriver, Material localMaterial,
      Degeneration localDegeneration, ConstitutiveModel localConstitutiveModel, LoadCombination localLoadCombination, ArrayList<EnrichmentType> localEnrichmentsList, double kappaParameter,
      boolean isKappaCalculation, boolean lins2019, boolean transferExactStresses) {

    GFemModel localModel = fillNodesAndElementsList(localHeds, localAnalysisModel, localProblemDriver, localDegeneration, localConstitutiveModel, localEnrichmentsList, kappaParameter, lins2019,
        isKappaCalculation, transferExactStresses);

    localModel.setLabel(localLabel);

    localModel.setGlobalAnalysisModel(localAnalysisModel);

    localModel.add(localAnalysisModel);

    localModel.setProblemDriver(localProblemDriver);

    localModel.add(localMaterial);

    localModel.add(localDegeneration);

    localModel.add(localConstitutiveModel);

    localModel.setKappaCalculation(isKappaCalculation);

    if (localEnrichmentsList != null) {
      for (EnrichmentType enrichment : localEnrichmentsList) {
        localModel.add(enrichment);

      }
    }

    // Creating a null load for the local model

    FemLoading load = new FemLoading();
    load.setLabel("L1");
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

    localModel.add(load);
    localModel.add(lcomb);

    return localModel;
  }

  /**
   * Returns a local Model with its list of Nodes and Elements filled.
   * 
   * @author Gabriela Fonseca - based on PlaneStaticAnalysis class (Parser
   *         package).
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localEnrichmentsList The enrichment list of the adaptive local
   *          model.
   * @return A local Model.
   */
  public static GFemModel fillNodesAndElementsList(HalfEdgeDataStructure localHeds, AnalysisModel localAnalysisModel, ProblemDriver localProblemDriver, Degeneration localDegeneration,
      ConstitutiveModel localConstitutiveModel, ArrayList<EnrichmentType> localEnrichmentsList, double kappaParameter, boolean lins2019, Boolean isKappaCalculation, Boolean transferExactStresses) {

    GFemModel localModel = new GFemModel();

    // Fills the nodes list

    ArrayList<String> dofLabels = localAnalysisModel.getDofLabels().getPointValue();

    for (int i = 0; i < localHeds.getVerticesList().size(); i++) {
      Vertex vertex = localHeds.getVerticesList().get(i);
      Node node = new Node();

      node.setLabel(vertex.getId());
      node.setPoint(vertex.getCoords());

      StringPointValues spvDofLabels = new StringPointValues();
      spvDofLabels.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());

      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(vertex.getCoords());

      for (int j = 0; j < dofLabels.size(); j++) {

        spvDofLabels.addPointValue(dofLabels.get(j));
        try {
          restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dofLabels.get(j)));
        } catch (NullPointerException e) {
          restraints.addPointValue(false);
        }

        try {
          preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dofLabels.get(j)));
        } catch (NullPointerException e) {
          preDisplacements.addPointValue(0.0);
        }

      }

      // Scaling factor:
      DoublePointValues dpv = new DoublePointValues();
      double h = 0.0;
      for (int j = 0; j < localHeds.getFacesList().size(); j++) {
        Face face = localHeds.getFacesList().get(j);
        if (face.contains(vertex)) {
          for (int k = 0; k < face.getLoopList().get(0).getHalfEdgeList().size(); k++) {
            double dist = vertex.distanceTo(face.getLoopList().get(0).getHalfEdgeList().get(k).getVertex());
            if (dist > h) {
              h = dist;
            }
          }
        }
      }

      dpv.addPointValue(h);
      node.setNodeValues(Node.SCALING_FACTOR, dpv);

      // EnrichmentType - Only one enrichment type for all nodes!

      node.setNodeValues(Node.ENRICHMENT_TYPE, localEnrichmentsList);

      if (!localEnrichmentsList.isEmpty()) {

        EnrichmentType enrichment;
        try {
          enrichment = localEnrichmentsList.get(0);
        } catch (Exception e) {
          enrichment = null;
        }

        if (enrichment instanceof PolynomialEnrichment) {
          
          node.setPolynomialOrder(1);

          ArrayList<String> enrichmentDofLabels = new ArrayList<String>();
          enrichmentDofLabels.addAll(dofLabels);

          // creates additional degrees of freedom
          for (int j = 0; j < dofLabels.size() * ((PolynomialEnrichment) enrichment).getEnrichmentParametersX().size(); j++) {
            enrichmentDofLabels.add("e" + (j + 1));
          }

          StringPointValues newSpvDofLabels = new StringPointValues();
          for (int j = 0; j < enrichmentDofLabels.size(); j++) {
            newSpvDofLabels.addPointValue(enrichmentDofLabels.get(j));

            try {
              restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + enrichmentDofLabels.get(j)));
            } catch (NullPointerException e) {
              restraints.addPointValue(false);
            }

            try {
              preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + enrichmentDofLabels.get(j)));
            } catch (NullPointerException e) {
              preDisplacements.addPointValue(0.0);
            }
          }

          node.setNodeValues(Node.DOF_LABELS, newSpvDofLabels);
        }
      }

      else {
        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);

      node.setAngle(0.0);

      localModel.add(node);

    }

    // Fills the elements list

    Shape shape;

    ArrayList<Vertex> incidence = new ArrayList<Vertex>();

    for (int i = 0; i < localHeds.getFacesList().size(); i++) {

      ArrayList<ElementLoad> elemDualVariablesList = new ArrayList<ElementLoad>();

      Face face = localHeds.getFacesList().get(i);
      ParametricElement element = null;

      if (face.getLoopList().get(0).getHalfEdgeList().size() == 3) {
        element = new Triangular();
        shape = new T3();
        element.setShape(shape);

        int[] defaultIntegrationOrder = element.getShape().getDerivedIntegrationOrder();
        int[] integrationOrder = new int[3];

        if (localEnrichmentsList != null) {
          for (int j = 0; j < defaultIntegrationOrder.length; j++) {
            integrationOrder[j] = 2 * defaultIntegrationOrder[j] + 1;
          }
        } else {
          integrationOrder[0] = defaultIntegrationOrder[0];
          integrationOrder[1] = 0;
          integrationOrder[2] = 0;

        }

        element.setIntegrationOrder(integrationOrder);

      } else {
        element = new Quadrilateral();
        shape = new Q4();
        element.setShape(shape);
        int[] defaultIntegrationOrder = element.getShape().getDerivedIntegrationOrder();
        int[] integrationOrder = new int[3];

        if (localEnrichmentsList != null) {
          for (int j = 0; j < defaultIntegrationOrder.length; j++) {
            integrationOrder[j] = 2 * defaultIntegrationOrder[j];
          }
        } else {
          integrationOrder[0] = defaultIntegrationOrder[0];
          integrationOrder[1] = defaultIntegrationOrder[0];
          integrationOrder[2] = 0;

        }
        
        integrationOrder[0] = 4;
        integrationOrder[1] = 4;
        integrationOrder[2] = 0;

//         if (lins2019) {
//         integrationOrder[0] = 8;
//         integrationOrder[1] = 8;
//         integrationOrder[2] = 0;
//         }
         
       

        element.setIntegrationOrder(integrationOrder);
      }

      element.setLabel(face.getId());
      element.setAnalysisModel(localAnalysisModel);
      element.setMyProblemDriver(localProblemDriver);
      element.setConstitutiveModel(localConstitutiveModel);
      element.addDegeneration(localDegeneration);

      // if (!isKappaCalculation) {
      // element.setElementValues(GFemElement.KAPPA_PARAMETER, kappaParameter);
      // }

      incidence.clear();
      HalfEdge halfEdge;
      for (int j = 0; j < face.getLoopList().get(0).getHalfEdgeList().size(); j++) {
        halfEdge = face.getLoopList().get(0).getHalfEdgeList().get(j);
        incidence.add(halfEdge.getVertex());
        incidence.addAll(halfEdge.getInternalVertices());
      }
      incidence.addAll(face.getInternalVertices());

      ArrayList<ElementNode> elementNodesList = new ArrayList<ElementNode>();
      for (int j = 0; j < incidence.size(); j++) {

        ElementNode elementNode = new ElementNode();
        elementNode.setNode(localModel.getNode(incidence.get(j).getId()));
        elementNode.setAngle(0.0);
        elementNodesList.add(elementNode);
      }

      element.setIncidence(elementNodesList);

      if (lins2019) {
        if (!transferExactStresses) {

          // Asymptotic Problem

          // Se o elemento tiver aresta em x=0,0: criar pointLoads com os nós
          // dessa
          // aresta
          IPoint3d point1 = new IPoint3d();
          IPoint3d point2 = new IPoint3d();

          int cont = 0;
          boolean boundaryElement = false;
          for (int a = 0; a < element.getIncidence().size(); a++) {
            IPoint3d n = element.getIncidence().get(a).getNode().getPoint();

            if (n.getX() < 1e-6) {

              if (cont == 0) {
                point1 = n;
                cont++;
              } else {
                point2 = n;
                boundaryElement = true;
                break;

              }

            }

          }

          if (boundaryElement) {

            DoublePointValues dpv = new DoublePointValues();
            dpv.addDoublePointValue(0, 0.0);
            dpv.addDoublePointValue(1, 0.0);

            PointLoad pLoad1 = new PointLoad();
            pLoad1.setCoord(point1);
            pLoad1.addLoad(dpv);

            PointLoad pLoad2 = new PointLoad();
            pLoad2.setCoord(point2);
            pLoad2.addLoad(dpv);

            ArrayList<ElementLoad> dualVariables = new ArrayList<ElementLoad>();

            ElementLineLoad elLoad = new ElementLineLoad();
            elLoad.setFunction(new L2());
            elLoad.add(pLoad1);
            elLoad.add(pLoad2);

            dualVariables.add(elLoad);

            element.setElementValues(Element.LINE_DUAL_VARIABLE, dualVariables);
            // int[] integrationOrderCrack = { 8, 8, 0 };
            // ((ParametricElement)
            // element).setIntegrationOrder(integrationOrderCrack);
          }

        } else if (transferExactStresses) {
          // System.out.println("Face " + i);
          // checar se pertence ao contorno local

          LinkedList<Edge> localElementEdges = localHeds.getEdges(localHeds.getFacesList().get(i));

          for (Edge localEdge : localElementEdges) {

            // Select the local edges outside the global boundary:

            Boolean isLocalBoundaryEdge = false;
            for (int j = 0; j < localEdge.getHalfEdgesList().size(); j++) {
              HalfEdge hEdge = localEdge.getHalfEdgesList().get(j);
              Loop loop = hEdge.getLoop();
              if (loop == null) {
                isLocalBoundaryEdge = true;
                break;
              }
            }

            if (isLocalBoundaryEdge) {
              Vertex vStart = localEdge.getVStart();
              Vertex vEnd = localEdge.getVEnd();

              IPoint3d point1 = vStart.getCoords();
              IPoint3d point2 = vEnd.getCoords();
              // System.out.println(point1.getX() + ", " + point1.getY());
              // System.out.println(point2.getX() + ", " + point2.getY());

              DoublePointValues dpv = new DoublePointValues();
              dpv.addDoublePointValue(0, 0.0);
              dpv.addDoublePointValue(1, 0.0);

              PointLoad pLoad1 = new PointLoad();
              pLoad1.setCoord(point1);
              pLoad1.addLoad(dpv);

              PointLoad pLoad2 = new PointLoad();
              pLoad2.setCoord(point2);
              pLoad2.addLoad(dpv);

              ElementLineLoad elLoad = new ElementLineLoad();
              // colocar varias ElementLineLoad e setar uma unica
              // ArrayList<ElementLoad> dualVariables
              elLoad.setFunction(new L2());
              elLoad.add(pLoad1);
              elLoad.add(pLoad2);

              elemDualVariablesList.add(elLoad);

              // System.out.println("1 load");
            }
          }
          element.setElementValues(Element.LINE_DUAL_VARIABLE, elemDualVariablesList);
          int[] integrationOrderCrack = { 8, 8, 0 };
          ((ParametricElement) element).setIntegrationOrder(integrationOrderCrack);

        }
      }

      // Parametric Element inside GFemElement
      GFemElement elm = new GFemElement();
      elm.setParametricElm(element);
      localModel.add(elm);

    }

    return localModel;
  }

  /// # END METHODS #

} // end class
