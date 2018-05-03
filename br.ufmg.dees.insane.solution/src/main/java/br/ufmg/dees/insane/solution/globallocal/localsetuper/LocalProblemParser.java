package br.ufmg.dees.insane.solution.globallocal.localsetuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

/**
 * This class creates a Local GFEM Model from its HalfEdgeDataStructure. The properties of the model
 * are filled with attributes from the class LocalSetuperGFem.
 * 
 * @author Gabriela Fonseca
 *
 */

public class LocalProblemParser {

  /**
   * Default constructor.
   */
  public LocalProblemParser() {

  }

  /**
   * Builds a GFEM Local Model.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localLabel The label of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localProblemDriver The ProblemDriver of the adaptive local model.
   * @param localMaterial The Material of the adaptive local model.
   * @param localDegeneration The Degeneration of the adaptive local model.
   * @param localConstitutiveModel The Constitutive Model of the adaptive local model.
   * @param localLoadCombination The LoadCombination of the adaptive local model.
   * @param localEnrichmentsList The enrichment list of the adaptive local model.
   * 
   * @return A local Model.
   */
  public static GFemModel buildFemModel(HalfEdgeDataStructure localHeds, String localLabel,
      AnalysisModel localAnalysisModel, ProblemDriver localProblemDriver, Material localMaterial,
      Degeneration localDegeneration, ConstitutiveModel localConstitutiveModel, LoadCombination localLoadCombination,
      ArrayList<EnrichmentType> localEnrichmentsList) {

    GFemModel model = new GFemModel();

    model.setLabel(localLabel);

    model.setGlobalAnalysisModel(localAnalysisModel);

    model.add(localAnalysisModel);

    model.setProblemDriver(localProblemDriver);

    model.add(localMaterial);

    model.add(localDegeneration);

    model.add(localConstitutiveModel);

    model.add(localLoadCombination);

    if (localEnrichmentsList != null) {
      for (EnrichmentType enrichment : localEnrichmentsList) {
        model.add(enrichment);

      }
    }

    // NodesList
    for (Node node : fillNodesList(localHeds, localAnalysisModel, localEnrichmentsList)) {
      model.add(node);

    }

    // ElementsList
    for (Element element : fillElementsList(localHeds, localAnalysisModel, localProblemDriver, localDegeneration,
        localConstitutiveModel, localEnrichmentsList)) {
      model.add(element);
    }

    return model;
  }

  /**
   * Returns the list of Nodes of the adaptive local Model.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localEnrichmentsList The enrichment list of the adaptive local model.
   * 
   * @return A list of Nodes.
   */
  public static ArrayList<Node> fillNodesList(HalfEdgeDataStructure localHeds, AnalysisModel localAnalysisModel,
      ArrayList<EnrichmentType> localEnrichmentsList) {

    ArrayList<Node> nodesList = new ArrayList<Node>();

    ArrayList<String> dofLabels = localAnalysisModel.getDofLabels().getPointValue();

    for (int i = 0; i < localHeds.getVerticesList().size(); i++) {
      Vertex vertex = localHeds.getVerticesList().get(i);
      Node node = new Node();

      node.setLabel(vertex.getId());
      node.setPoint(vertex.getCoords());

      BooleanPointValues restraints = new BooleanPointValues();
      restraints.setPoint(vertex.getCoords());

      DoublePointValues preDisplacements = new DoublePointValues();
      preDisplacements.setPoint(vertex.getCoords());

      for (int j = 0; j < dofLabels.size(); j++) {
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

      // EnrichmentType
      if (localEnrichmentsList != null) {

        for (EnrichmentType enrichmentType : localEnrichmentsList) {
          node.setNodeValues(Node.ENRICHMENT_TYPE, enrichmentType);

        }
        EnrichmentType enrichment;
        try {
          enrichment = localEnrichmentsList.get(0);
        } catch (Exception e) {
          enrichment = null;
        }

        // Scaling factor
        DoublePointValues dpv = new DoublePointValues();
        double h = 0.0;
        if (enrichment instanceof PolynomialEnrichment) {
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
        } else {
          h = 1.0;
        }
        dpv.addPointValue(h);
        node.setNodeValues(Node.SCALING_FACTOR, dpv);

        ArrayList<String> enrichmentDofLabels = new ArrayList<String>();
        enrichmentDofLabels.addAll(dofLabels);

        if (enrichment instanceof PolynomialEnrichment) {

          for (int j = 0; j < dofLabels.size()
              * ((PolynomialEnrichment) enrichment).getEnrichmentParametersX().size(); j++) {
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
            preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + enrichmentDofLabels.get(j)));
          } catch (NullPointerException e) {
            preDisplacements.addPointValue(0.0);
          }
        }

        node.setNodeValues(Node.DOF_LABELS, spvDofLabels);
      } else {
        node.setNodeValues(Node.DOF_LABELS, dofLabels);
      }

      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);

      node.setAngle(0.0);

      nodesList.add(node);

    }

    return nodesList;

  }

  /**
   * Returns the list of Nodes of the adaptive local Model.
   * 
   * @author Gabriela Fonseca
   * 
   * @param localHeds The HalfEdgeDataStructure of the adaptive local model.
   * @param localAnalysisModel The AnalysisModel of the adaptive local model.
   * @param localProblemDriver The ProblemDriver of the adaptive local model.
   * @param localDegeneration The Degeneration of the adaptive local model.
   * @param localConstitutiveModel The ConstitutiveModel of the adaptive local model.
   * @param localEnrichmentsList The enrichment list of the adaptive local model.
   * 
   * @return A list of Elements.
   */
  public static ArrayList<Element> fillElementsList(HalfEdgeDataStructure localHeds, AnalysisModel localAnalysisModel,
      ProblemDriver localProblemDriver, Degeneration localDegeneration, ConstitutiveModel localConstitutiveModel,
      ArrayList<EnrichmentType> localEnrichmentsList) {

    ArrayList<Element> elementsList = new ArrayList<Element>();

    Shape shape;

    ArrayList<Vertex> incidence = new ArrayList<Vertex>();

    for (int i = 0; i < localHeds.getFacesList().size(); i++) {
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
          integrationOrder[1] = defaultIntegrationOrder[1];
          integrationOrder[2] = 0;

        }

        element.setIntegrationOrder(integrationOrder);
      }

      element.setLabel(face.getId());
      element.setAnalysisModel(localAnalysisModel);
      element.setMyProblemDriver(localProblemDriver);
      element.setConstitutiveModel(localConstitutiveModel);
      element.addDegeneration(localDegeneration);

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
        ArrayList<Node> nodesList = fillNodesList(localHeds, localAnalysisModel, localEnrichmentsList);
        elementNode.setNode(getNodeFromNodesList(nodesList, incidence.get(j).getId()));
        elementNode.setAngle(0.0);
        elementNodesList.add(elementNode);
      }

      element.setIncidence(elementNodesList);
      elementsList.add(element);

      // Elemento paramétrico dentro de GFemElement. Manter?
      // Element oldElm = elm;
      // elm = new GFemElement();
      // elm.setParametricElm(oldElm);
    }

    return elementsList;

  }

  /**
   * Returns the Node specified by its label.
   * 
   * @author Gabriela Fonseca
   * 
   * @param nodesList A list of Nodes
   * @param id The specified label.
   * 
   * @return A Node.
   */
  public static Node getNodeFromNodesList(ArrayList<Node> nodesList, String id) {
    Node auxNode = null;
    for (Node node : nodesList) {
      String nodeId = node.getLabel();
      if (nodeId.equals(id)) {
        auxNode = node;
      }

    }
    return auxNode;
  }

}
