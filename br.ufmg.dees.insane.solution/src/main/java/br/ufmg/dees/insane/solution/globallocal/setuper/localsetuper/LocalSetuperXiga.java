package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;
import br.ufmg.dees.insane.model.igamodel.node.IgaControlPoint;
import br.ufmg.dees.insane.model.igamodel.refinament.HRefinament2D;
import br.ufmg.dees.insane.model.igamodel.refinament.Mesh2D;
import br.ufmg.dees.insane.model.igamodel.refinament.PRefinamentB;
import br.ufmg.dees.insane.model.igamodel.shape.IgaShape;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis2D;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.model.xigamodel.problemdriver.XigaParametric;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class LocalSetuperXiga extends LocalSetuper {

  private Model model;
  private ArrayList<String> nodesToBeEnrichedHeaviside;
  private ArrayList<String> nodesToBeEnrichedCrack;

  @Override
  public void buildLocalProblem() {

    XigaModel localModel = new XigaModel();

    System.out.println("Building Local Problem..." + "\n");
    IPoint3d center = this.getGlobalLocalSimulationManager().getLocalProblemCenterPoint();
    double altura = this.getGlobalLocalSimulationManager().getLocalProblemHeight();
    double largura = this.getGlobalLocalSimulationManager().getLocalProblemWidth();

    ArrayList<Node> nodes = new ArrayList<Node>();

    for (int i = 0; i < 4; i++) {
      IgaControlPoint nodeAux = new IgaControlPoint();
      double x = 0;
      double y = 0;
      IPoint3d coord = new IPoint3d();

      switch (i) {
        case 0:

          x = center.getX() - largura / 2;
          y = center.getY() - altura / 2;
          coord.setX(x);
          coord.setY(y);
          coord.setZ(0);
          nodeAux.setPoint(coord);
          ((IgaControlPoint) nodeAux).setControlPointWeight(1);

          nodes.add(nodeAux);
          localModel.add(nodeAux);

          break;
        case 1:

          x = center.getX() + largura / 2;
          y = center.getY() - altura / 2;
          coord.setX(x);
          coord.setY(y);
          coord.setZ(0);
          nodeAux.setPoint(coord);
          ((IgaControlPoint) nodeAux).setControlPointWeight(1);

          nodes.add(nodeAux);
          localModel.add(nodeAux);

          break;

        case 2:
          x = center.getX() - largura / 2;
          y = center.getY() + altura / 2;
          coord.setX(x);
          coord.setY(y);
          coord.setZ(0);
          nodeAux.setPoint(coord);
          ((IgaControlPoint) nodeAux).setControlPointWeight(1);

          nodes.add(nodeAux);
          localModel.add(nodeAux);

          break;

        case 3:
          x = center.getX() + largura / 2;
          y = center.getY() + altura / 2;
          coord.setX(x);
          coord.setY(y);
          coord.setZ(0);
          nodeAux.setPoint(coord);
          ((IgaControlPoint) nodeAux).setControlPointWeight(1);

          nodes.add(nodeAux);
          localModel.add(nodeAux);
          break;

      }

    }

    int xDiv = 17;
    double xKnot = 0.0;

    IVector knotsToBeInsertedX = new IVector(xDiv);

    for (int i = 0; i < xDiv; i++) {

      xKnot = xKnot + (1.0 / (xDiv + 1));
      knotsToBeInsertedX.setElement(i, xKnot);

    }

    int yDiv = 14;
    double yKnot = 0.0;

    IVector knotsToBeInsertedY = new IVector(yDiv);

    for (int i = 0; i < yDiv; i++) {

      yKnot = yKnot + (1.0 / (yDiv + 1));
      knotsToBeInsertedY.setElement(i, yKnot);

    }

    localModel.setpRefinament(0);
    localModel.setPoly(1);
    localModel.setKnotsToBeInsertedX(knotsToBeInsertedX);
    localModel.setKnotsToBeInsertedY(knotsToBeInsertedY);

    IVector knotVector = new IVector(4);
    knotVector.setElement(0, 0);
    knotVector.setElement(1, 0);
    knotVector.setElement(2, 1);
    knotVector.setElement(3, 1);
    localModel.setKnotVectorX(knotVector);
    localModel.setKnotVectorY(knotVector);

    localModel.setLabel(simulationManager.getLocalLabel());
    localModel.setGlobalAnalysisModel(simulationManager.getLocalAnalysisModel());
    localModel.setProblemDriver(simulationManager.getLocalProblemDriver());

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

    ArrayList<Model> localModelsList = new ArrayList<Model>();
    localModelsList.add(localModel);
    simulationManager.getGlobalLocalDataManager().setLocalModelsList(localModelsList);

    this.fillRefinedModel();
    this.fillIgaElementsList();

    this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getLocalModelsList().get(0).setPenaltyParameter(simulationManager.getPenaltyParameter());

    System.out.println("\nNumber of local elements:  " + simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0).getNumberOfElements());

    // , simulationManager.getLocalMaterial(),
    // simulationManager.getLocalDegeneration(),
    // simulationManager.getLocalConstitutiveModel(),
    // simulationManager.getLocalLoadCombination(),
    // simulationManager.getLocalEnrichmentsList(),
    // simulationManager.getKappaParameter(),
    // simulationManager.getPenaltyParameter());

  }

  public void fillRefinedModel() {

    IgaModel model = (IgaModel) simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    PRefinamentB ref = new PRefinamentB();
    HRefinament2D refX = new HRefinament2D();
    HRefinament2D refY = new HRefinament2D();

    for (int round = 1; round <= 3; round++) {

      if (round == 1) {

        int t = ((IgaModel) model).getpRefinament();
        int p = ((IgaModel) model).getPoly();
        ArrayList<Node> controlPointListOld = ((IgaModel) model).getNodesList();

        IMatrix pW = new IMatrix(controlPointListOld.size(), 2);
        IVector weights = new IVector(controlPointListOld.size());

        for (int i = 0; i < controlPointListOld.size(); i++) {

          Node nodeAux = controlPointListOld.get(i);

          pW.setElement(i, 0, nodeAux.getX());
          pW.setElement(i, 1, nodeAux.getY());
          weights.setElement(i, ((IgaControlPoint) nodeAux).getControlPointWeight());

        }

        ref.setpW(pW);
        ref.setWeights(weights);
        ref.setU(((IgaModel) model).getKnotVectorX());
        ref.setT(t);
        ref.setP(p);

        ref.makePRefinamentB2D();

        System.out.println(ref.getqW());
        System.out.println(ref.getuH());
        System.out.println(ref.getWeightsNew());

      }
      if (round == 2) {

        int p = ((IgaModel) model).getPoly() + ((IgaModel) model).getpRefinament();
        int dir = 1;
        int dimension = 2;

        int end = ((IgaModel) model).getKnotsToBeInsertedX().getSize();

        for (int i = 0; i < end; i++) {
          if (i == 0) {
            IMatrix pW = new IMatrix(ref.getqW().getNumRow(), 2);
            pW.set(ref.getqW());

            IVector weights = new IVector(ref.getWeightsNew().getSize());
            weights.set(ref.getWeightsNew());

            IVector knotVectorOldX = new IVector(ref.getuH().getSize());
            knotVectorOldX.set(ref.getuH());

            IVector knotVectorOldY = new IVector(ref.getuH().getSize());
            knotVectorOldY.set(ref.getuH());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedX().getElement(i);

            refX.setDir(dir);
            refX.setDimension(dimension);
            refX.setPoly(p);
            refX.setCoordinates(pW);
            refX.setWeights(weights);
            refX.setKnotIns(knotIns);
            refX.setKnotVectorOldXi(knotVectorOldX);
            refX.setKnotVectorOldEta(knotVectorOldY);

            refX.makeHRefinament2D();
          } else {
            IMatrix pW = new IMatrix(refX.getControlPointsNew().getNumRow(), 2);
            pW.set(refX.getControlPointsNew());

            IVector weights = new IVector(refX.getWeightsNew().getSize());
            weights.set(refX.getWeightsNew());

            IVector knotVectorOldX = new IVector(refX.getKnotVectorNewXi().getSize());
            knotVectorOldX.set(refX.getKnotVectorNewXi());

            IVector knotVectorOldY = new IVector(refX.getKnotVectorNewEta().getSize());
            knotVectorOldY.set(refX.getKnotVectorNewEta());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedX().getElement(i);

            refX.setDir(dir);
            refX.setDimension(dimension);
            refX.setPoly(p);
            refX.setCoordinates(pW);
            refX.setWeights(weights);
            refX.setKnotIns(knotIns);
            refX.setKnotVectorOldXi(knotVectorOldX);
            refX.setKnotVectorOldEta(knotVectorOldY);

            refX.makeHRefinament2D();
          }
        }

      }

      if (round == 3) {

        int p = ((IgaModel) model).getPoly() + ((IgaModel) model).getpRefinament();
        int dir = 2;
        int dimension = 2;

        int end = ((IgaModel) model).getKnotsToBeInsertedY().getSize();

        for (int i = 0; i < end; i++) {
          if (i == 0) {
            IMatrix pW = new IMatrix(refX.getControlPointsNew().getNumRow(), 2);
            pW.set(refX.getControlPointsNew());

            IVector weights = new IVector(refX.getWeightsNew().getSize());
            weights.set(refX.getWeightsNew());

            IVector knotVectorOldX = new IVector(refX.getKnotVectorNewXi().getSize());
            knotVectorOldX.set(refX.getKnotVectorNewXi());

            IVector knotVectorOldY = new IVector(refX.getKnotVectorNewEta().getSize());
            knotVectorOldY.set(refX.getKnotVectorNewEta());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedY().getElement(i);

            refY.setDir(dir);
            refY.setDimension(dimension);
            refY.setPoly(p);
            refY.setCoordinates(pW);
            refY.setWeights(weights);
            refY.setKnotIns(knotIns);
            refY.setKnotVectorOldXi(knotVectorOldX);
            refY.setKnotVectorOldEta(knotVectorOldY);

            refY.makeHRefinament2D();
          } else {
            IMatrix pW = new IMatrix(refY.getControlPointsNew().getNumRow(), 2);
            pW.set(refY.getControlPointsNew());

            IVector weights = new IVector(refY.getWeightsNew().getSize());
            weights.set(refY.getWeightsNew());

            IVector knotVectorOldX = new IVector(refY.getKnotVectorNewXi().getSize());
            knotVectorOldX.set(refY.getKnotVectorNewXi());

            IVector knotVectorOldY = new IVector(refY.getKnotVectorNewEta().getSize());
            knotVectorOldY.set(refY.getKnotVectorNewEta());

            double knotIns = ((IgaModel) model).getKnotsToBeInsertedY().getElement(i);

            refY.setDir(dir);
            refY.setDimension(dimension);
            refY.setPoly(p);
            refY.setCoordinates(pW);
            refY.setWeights(weights);
            refY.setKnotIns(knotIns);
            refY.setKnotVectorOldXi(knotVectorOldX);
            refY.setKnotVectorOldEta(knotVectorOldY);

            refY.makeHRefinament2D();
          }
        }

      }

    }
    System.out.println("break");
    model.getNodesList().clear();

    IMatrix qW = refY.getControlPointsNew();
    IVector weightsNew = refY.getWeightsNew();

    for (int i = 0; i < qW.getNumRow(); i++) {
      IgaControlPoint aux = new IgaControlPoint();

      IPoint3d coord = new IPoint3d();
      coord.setX(qW.getElement(i, 0));
      coord.setY(qW.getElement(i, 1));
      coord.setZ(0);
      aux.setPoint(coord);

      aux.setControlPointWeight(weightsNew.getElement(i));

      int label = 1 + i;
      aux.setLabel(Integer.toString(label));

      StringPointValues spv = new StringPointValues();
      spv.addPointValue("Dx");
      spv.addPointValue("Dy");
      aux.setNodeValues(Node.DOF_LABELS, spv);

      BooleanPointValues bpv = new BooleanPointValues();
      bpv.addPointValue(false);
      bpv.addPointValue(false);
      aux.setNodeValues(Node.RESTRAINTS, bpv);

      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(0.4873713);
      aux.setNodeValues(Node.SCALING_FACTOR, dpv);

      model.add(aux);
    }

    int poly = ((IgaModel) model).getPoly() + ((IgaModel) model).getpRefinament();

    ((IgaModel) model).setKnotVectorX(refY.getKnotVectorNewXi());
    ((IgaModel) model).setKnotVectorY(refY.getKnotVectorNewEta());
    ((IgaModel) model).setPoly(poly);

    ((IgaModel) model).getExtractionOperatorBivariate();

    ArrayList<EnrichmentType> localEnrichmentsList = simulationManager.getLocalEnrichmentsList();

    if (localEnrichmentsList != null) {
      for (EnrichmentType enrichment : localEnrichmentsList) {
        ((XigaModel) model).add(enrichment);

      }
    }

    ArrayList<String> nodesToBeEnrichedHeaviside = new ArrayList<String>();
    ArrayList<String> nodesToBeEnrichedCrack = new ArrayList<String>();

    this.enrichedNodes2(model);
    nodesToBeEnrichedHeaviside = this.getNodesToBeEnrichedHeaviside();
    nodesToBeEnrichedCrack = this.getNodesToBeEnrichedCrack();

    /*
     * double scale = Math.pow(10, 5); double xLimitInf = Math.round((1.0 * 3 +
     * 1.0 / 3) * scale) / scale; double xLimitSup = Math.round((1.0 * 3 + 1.0 /
     * 3 * 2) * scale) / scale; double yLimitInf = Math.round((16.0 / 15.0 * 7.0
     * + 16.0 / 15.0 / 3.0) * scale) / scale; double yLimitSup =
     * Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0 * 2) * scale) / scale;
     * if (((XigaModel) model).getPoly() == 1) { for (int i = 0; i <
     * ((XigaModel) model).getNodesList().size(); i++) { Node nodeAux =
     * model.getNodesList().get(i); double xNodeAux = nodeAux.getPoint().getX();
     * double yNodeAux = nodeAux.getPoint().getY(); // if
     * (ComputationalGeometry.isPointInOrOnPolygon(pointAux, //
     * polygonVertices)) { if (xNodeAux >= xLimitInf && xNodeAux <= xLimitSup &&
     * yNodeAux >= yLimitInf && yNodeAux <= yLimitSup) {
     * nodesToBeEnrichedCrack.add(nodeAux.getLabel()); } } } else {
     * System.out.println("Tratar nos a serem enriquecidos p>1"); } xLimitInf =
     * 0; xLimitSup = Math.round((1.0 * 3 + 1.0 / 3 * 2) * scale) / scale;
     * yLimitInf = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0) * scale) /
     * scale; yLimitSup = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0 * 2)
     * * scale) / scale; if (((XigaModel) model).getPoly() == 1) { for (int i =
     * 0; i < ((XigaModel) model).getNodesList().size(); i++) { Node nodeAux =
     * model.getNodesList().get(i); double xNodeAux = nodeAux.getPoint().getX();
     * double yNodeAux = nodeAux.getPoint().getY(); if (xNodeAux >= xLimitInf &&
     * xNodeAux <= xLimitSup && yNodeAux >= yLimitInf && yNodeAux <= yLimitSup
     * && !nodesToBeEnrichedCrack.contains(nodeAux.getLabel())) {
     * nodesToBeEnrichedHeaviside.add(nodeAux.getLabel()); } } } else {
     * System.out.println("Tratar nos a serem enriquecidos p>1"); }
     * System.out.println("Number of local Nodes Enriched with Heaviside: " +
     * nodesToBeEnrichedHeaviside.size());
     * System.out.println("Number of local Nodes Enriched with Crack: " +
     * nodesToBeEnrichedCrack.size());
     */

    for (int i = 0; i < model.getNumberOfNodes(); i++) {
      ArrayList<EnrichmentType> enrichmentNodeList = new ArrayList<EnrichmentType>();
      Node aux = model.getNodesList().get(i);

      EnrichmentType enrichHeaviside = ((XigaModel) model).getEnrichmentType("Sign");
      EnrichmentType enrichCrackI = ((XigaModel) model).getEnrichmentType("crackI");
      EnrichmentType enrichCrackII = ((XigaModel) model).getEnrichmentType("crackII");
      EnrichmentType enrich = new PolynomialEnrichment();
      enrich.setLabel("Poly1");

      int numberOfNodesenrichHeaviside = nodesToBeEnrichedHeaviside.size();
      for (int l = 0; l < numberOfNodesenrichHeaviside; l++) {

        if (nodesToBeEnrichedHeaviside.get(l).equals(aux.getLabel())) {
          enrichmentNodeList.add(enrichHeaviside);

        }

      }

      int numberOfNodesenrichCrack = nodesToBeEnrichedCrack.size();
      for (int l = 0; l < numberOfNodesenrichCrack; l++) {

        if (nodesToBeEnrichedCrack.get(l).equals(aux.getLabel())) {
          enrichmentNodeList.add(enrichCrackI);
          enrichmentNodeList.add(enrichCrackII);

        }

      }

      boolean polyEnrichYesOrNo = false;
      int polyNumber = 2;

      if (polyEnrichYesOrNo && polyNumber == 1) {

        ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
        enrichmentParametersX.add(1);
        enrichmentParametersX.add(0);
        // enrichmentParametersX.add(2);
        // enrichmentParametersX.add(0);

        ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
        enrichmentParametersY.add(0);
        enrichmentParametersY.add(1);
        // enrichmentParametersY.add(0);
        // enrichmentParametersY.add(2);

        ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
        enrichmentParametersZ.add(0);
        enrichmentParametersZ.add(0);
        // enrichmentParametersZ.add(0);
        // enrichmentParametersZ.add(0);

        enrich.setEnrichmentParameterX(enrichmentParametersX);
        enrich.setEnrichmentParameterY(enrichmentParametersY);
        enrich.setEnrichmentParameterZ(enrichmentParametersZ);

        enrichmentNodeList.add(enrich);
      }
      if (polyEnrichYesOrNo && polyNumber == 2) {

        ArrayList<Integer> enrichmentParametersX = new ArrayList<Integer>();
        enrichmentParametersX.add(1);
        enrichmentParametersX.add(0);
        enrichmentParametersX.add(2);
        enrichmentParametersX.add(0);

        ArrayList<Integer> enrichmentParametersY = new ArrayList<Integer>();
        enrichmentParametersY.add(0);
        enrichmentParametersY.add(1);
        enrichmentParametersY.add(0);
        enrichmentParametersY.add(2);

        ArrayList<Integer> enrichmentParametersZ = new ArrayList<Integer>();
        enrichmentParametersZ.add(0);
        enrichmentParametersZ.add(0);
        enrichmentParametersZ.add(0);
        enrichmentParametersZ.add(0);

        enrich.setEnrichmentParameterX(enrichmentParametersX);
        enrich.setEnrichmentParameterY(enrichmentParametersY);
        enrich.setEnrichmentParameterZ(enrichmentParametersZ);

        enrichmentNodeList.add(enrich);
      }

      int size = 0;
      if (polyEnrichYesOrNo && polyNumber == 1) {
        size = enrichmentNodeList.size() + 1;
      } else if (polyEnrichYesOrNo && polyNumber == 2) {
        size = enrichmentNodeList.size() + 3;
      } else {
        size = enrichmentNodeList.size();
      }

      if (size == 0) {

      } else if (size == 1) {

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

      } else if (size == 2) {

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        spv.addPointValue("e3");
        spv.addPointValue("e4");
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

      } else if (size == 3) {

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        spv.addPointValue("e3");
        spv.addPointValue("e4");
        spv.addPointValue("e5");
        spv.addPointValue("e6");
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

      } else if (size == 4) {

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        spv.addPointValue("e3");
        spv.addPointValue("e4");
        spv.addPointValue("e5");
        spv.addPointValue("e6");
        spv.addPointValue("e7");
        spv.addPointValue("e8");
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

      } else if (size == 5) {

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        spv.addPointValue("e3");
        spv.addPointValue("e4");
        spv.addPointValue("e5");
        spv.addPointValue("e6");
        spv.addPointValue("e7");
        spv.addPointValue("e8");
        spv.addPointValue("e9");
        spv.addPointValue("e10");
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

      } else if (size == 6) {

        StringPointValues spv = new StringPointValues();
        spv.addPointValue("Dx");
        spv.addPointValue("Dy");
        spv.addPointValue("e1");
        spv.addPointValue("e2");
        spv.addPointValue("e3");
        spv.addPointValue("e4");
        spv.addPointValue("e5");
        spv.addPointValue("e6");
        spv.addPointValue("e7");
        spv.addPointValue("e8");
        spv.addPointValue("e9");
        spv.addPointValue("e10");
        spv.addPointValue("e11");
        spv.addPointValue("e12");
        model.getNodesList().get(i).setNodeValues(Node.DOF_LABELS, spv);

        BooleanPointValues bpv = new BooleanPointValues();
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        bpv.addPointValue(false);
        model.getNodesList().get(i).setNodeValues(Node.RESTRAINTS, bpv);

      } else {
        System.out.println("Tratar quantidade de DOFs em virtude do numero de enriquecimento");

      }

      model.getNodesList().get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrichmentNodeList);
    }

    this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getLocalModelsList().clear();
    this.getGlobalLocalSimulationManager().getGlobalLocalDataManager().getLocalModelsList().add(model);
  }

  public void fillLocalProblemHeds() {

    HalfEdgeDataStructure localProblemHeds = new HalfEdgeDataStructure();

    Model modelLocal = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

  }

  public void fillIgaElementsList() {

    IgaModel model = (IgaModel) simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    ArrayList<Node> controlPointListOld = ((IgaModel) model).getNodesList();

    IMatrix qW = new IMatrix(controlPointListOld.size(), 2);

    for (int i = 0; i < controlPointListOld.size(); i++) {

      Node nodeAux = controlPointListOld.get(i);

      qW.setElement(i, 0, nodeAux.getX());
      qW.setElement(i, 1, nodeAux.getY());
    }
    int poly = ((IgaModel) model).getPoly();

    Mesh2D mesh = new Mesh2D();
    mesh.setControlPointsNew(qW);
    mesh.setPoly(poly);
    mesh.setKnotVectorNewXi(((IgaModel) model).getKnotVectorX());
    mesh.setKnotVectorNewEta(((IgaModel) model).getKnotVectorY());

    int numElmX = (((IgaModel) model).getKnotVectorX().getSize() - poly - 1) - 1 * poly;
    int numElmY = (((IgaModel) model).getKnotVectorX().getSize() - poly - 1) - 1 * poly;

    IMatrix elementsIncidenceNew = new IMatrix(numElmX * numElmY, (poly + 1) * (poly + 1));

    elementsIncidenceNew = mesh.mountMesh();

    ProblemDriver problemDriver = simulationManager.getLocalProblemDriver();

    Shape shape;
    shape = new NurbsBasis2D();
    // shape.setOriginalShape(simulationManager.getGlobalAssembler().getModel().getShapesList().get(0).getOriginalShape());

    if (model instanceof IgaModel) {
      ((IgaShape) shape).setPoly(model.getPoly());
    }

    /*
     * if (problemDriver instanceof XigaParametric) { Shape oldShape = shape;
     * Shape newShape = new EnrichedShapeXiga();
     * newShape.setOriginalShape(oldShape); shape = newShape; }
     */

    int[] integrationOrder = { 4, 4, 0 };
    ConstitutiveModel constitutiveModel = simulationManager.getLocalConstitutiveModel();
    Degeneration degeneration = simulationManager.getLocalDegeneration();
    AnalysisModel analysisModel = simulationManager.getLocalAnalysisModel();

    String elmId = "ParametricElement.QuadrilateralIga";
    /*
     * if (model instanceof IgaModel) { if (model instanceof XigaModel) { String
     * elmIdAux = ((ParametricElement)
     * elmOld).getParametricElm().getClass().getSimpleName(); elmId =
     * "ParametricElement." + elmIdAux; } else { String elmIdAux =
     * ((ParametricElement) elmOld).getClass().getSimpleName(); elmId =
     * "ParametricElement." + elmIdAux; } }
     */

    model.getElementsList().clear();

    for (int i = 0; i < elementsIncidenceNew.getNumRow(); i++) {

      Element elm;
      elm = Element.createInstance(elmId);
      /*
       * if(model instanceof IgaModel) { if(model instanceof XigaModel) { }else
       * { QuadrilateralIga elm = new QuadrilateralIga(); } }
       */

      if (model.getProblemDriver() instanceof XigaParametric) {
        Element oldElm = elm;
        elm = new XigaElement();
        elm.setParametricElm(oldElm);
      }

      elm.setAnalysisModel(analysisModel);
      elm.setConstitutiveModel(constitutiveModel);
      elm.addDegeneration(degeneration);
      elm.setProblemDriver(problemDriver);
      elm.setShape(shape);
      ((ParametricElement) elm).setIntegrationOrder(integrationOrder);

      int number = 1 + i;
      String labelElm = "E" + Integer.toString(number);
      elm.setLabel(labelElm);

      for (int k = 0; k < elementsIncidenceNew.getNumCol(); k++) {

        int value = (int) (1 + elementsIncidenceNew.getElement(i, k));
        String node = Integer.toString(value);

        elm.addNode(model.getNode(node));
      }

      for (int num = 0; num < elm.getIncidence().size(); num++) {

        if (((XigaElement) elm).getIncidence().get(num).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size() != 0) {
          int[] integrationOrderEnrich = { 8, 8, 0 };
          ((ParametricElement) elm).setIntegrationOrder(integrationOrderEnrich);
          break;
        }
      }

      if (model instanceof IgaModel) {
        if (model instanceof XigaModel) {

          ((QuadrilateralIga) ((XigaElement) elm).getParametricElm()).createWeightElementVector();

          model.add(elm);
        } else {

          ((QuadrilateralIga) elm).createWeightElementVector();
          model.add(elm);
        }
      }

    }

    // ((IgaModel) model).getExtractionOperatorBivariate();

    if (model instanceof IgaModel) {

      for (int l = 0; l < model.getElementsList().size(); l++)

      {
        if (model.getElementsList().get(l) instanceof QuadrilateralIga || model.getElementsList().get(l).getParametricElm() instanceof QuadrilateralIga) {
          IMatrix cE = new IMatrix();
          cE = ((IgaModel) model).getcEs().get(l);

          if (model instanceof IgaModel) {
            if (model instanceof XigaModel) {

              ((QuadrilateralIga) ((IgaModel) model).getElementsList().get(l).getParametricElm()).setcE(cE);
            }
          } else
            ((QuadrilateralIga) ((IgaModel) model).getElementsList().get(l)).setcE(cE);

        }

      }
    }

    /*
     * for (int i = 0; i < model.getNumberOfElements(); i++) { Element a =
     * model.getElementsList().get(i);
     * simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0)
     * .getElementsList().add(a); }
     */

  }

  @Override
  public void setUpLocalProblem() {
    this.setGlobalElement();
    this.setBoundaryInformation();
    this.setLocalElementsStage2();

  }

  public void setBoundaryInformation() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {

        double[] xList = new double[4];
        double[] yList = new double[4];
        double[] degAux = new double[2];

        IMatrix cN2 = new IMatrix(4, 2);

        for (int count = 0; count < 4; count++) {

          switch (count) {
            case 0:
              degAux[0] = -1;
              degAux[1] = -1;
              break;

            case 1:
              degAux[0] = 1;
              degAux[1] = -1;
              break;

            case 2:
              degAux[0] = -1;
              degAux[1] = 1;
              break;

            case 3:
              degAux[0] = 1;
              degAux[1] = 1;
              break;
          }

          double[] naturalCoords = degAux;

          IMatrix cE = ((QuadrilateralIga) ((XigaElement) localElement).getParametricElm()).getcE();
          IVector wE = ((QuadrilateralIga) ((XigaElement) localElement).getParametricElm()).getWeightElement();

          // EnrichedShapeXiga shape = (EnrichedShapeXiga)
          // localElement.getShape();
          NurbsBasis2D shape = (NurbsBasis2D) localElement.getShape();

          IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();

          // IVector ShapeFunction =
          // shape.getOriginalShape().getShapeFunction(naturalCoords, cN, cE,
          // wE);
          IVector ShapeFunction = shape.getShapeFunction(naturalCoords, cN, cE, wE);

          double xAux = 0;
          double yAux = 0;

          for (int i = 0; i < localElement.getIncidence().size(); i++) {
            xAux = xAux + localElement.getIncidence().get(i).getX() * ShapeFunction.getElement(i);
            yAux = yAux + localElement.getIncidence().get(i).getY() * ShapeFunction.getElement(i);
          }

          xList[count] = xAux;
          yList[count] = yAux;

        }

        cN2.setColumn(0, xList);
        cN2.setColumn(1, yList);

        ArrayList<IPoint3d> edgesList = new ArrayList<IPoint3d>();

        for (int k = 0; k < 4; k++) {

          IPoint3d aux = new IPoint3d();
          // aux.setX(Math.round(cN2.getElement(k, 0)));
          // aux.setY(Math.round(cN2.getElement(k, 1)));
          aux.setX(cN2.getElement(k, 0));
          aux.setY(cN2.getElement(k, 1));
          edgesList.add(aux);

        }

        ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();

        for (int i = 0; i < 4; i++) {

          IPoint3d nodeAux1 = new IPoint3d();
          IPoint3d nodeAux2 = new IPoint3d();
          switch (i) {

            case 0:
              nodeAux1 = edgesList.get(0);
              nodeAux2 = edgesList.get(1);
              break;
            case 1:
              nodeAux1 = edgesList.get(2);
              nodeAux2 = edgesList.get(3);
              break;
            case 2:
              nodeAux1 = edgesList.get(0);
              nodeAux2 = edgesList.get(2);
              break;
            case 3:
              nodeAux1 = edgesList.get(1);
              nodeAux2 = edgesList.get(3);
              break;

          }

          // Inicial

          if (Math.abs(nodeAux1.getX() - 6) < 1e-5 && Math.abs(nodeAux2.getX() - 6) < 1e-5 || Math.abs(nodeAux1.getY() - 5.33333) < 1e-4 && Math.abs(nodeAux2.getY() - 5.33333) < 1e-4
              || Math.abs(nodeAux1.getY() - 10.66667) < 1e-4 && Math.abs(nodeAux2.getY() - 10.66667) < 1e-4) {
            boundaryInformation.add(simulationManager.getBoundaryInformationNumber());
          }

          // REF1

          /*
           * if (Math.abs(nodeAux1.getX() - 5.444) < 1e-2 &&
           * Math.abs(nodeAux2.getX() - 5.444) < 1e-2 ||
           * Math.abs(nodeAux1.getY() - 5.647) < 1e-5 &&
           * Math.abs(nodeAux2.getY() - 5.647) < 1e-5 ||
           * Math.abs(nodeAux1.getY() - 10.353) < 1e-5 &&
           * Math.abs(nodeAux2.getY() - 10.353) < 1e-5) {
           * boundaryInformation.add(simulationManager.
           * getBoundaryInformationNumber()); }
           */

          // REF2

          /*
           * if (Math.abs(nodeAux1.getX() - 5.09) < 1e-4 &&
           * Math.abs(nodeAux2.getX() - 5.09) < 1e-4 || Math.abs(nodeAux1.getY()
           * - 5.894737) < 1e-4 && Math.abs(nodeAux2.getY() - 5.894737) < 1e-4
           * || Math.abs(nodeAux1.getY() - 10.105263) < 1e-4 &&
           * Math.abs(nodeAux2.getY() - 10.105263) < 1e-4) {
           * boundaryInformation.add(simulationManager.
           * getBoundaryInformationNumber()); }
           */

          else {
            boundaryInformation.add(0);
          }
        }

        /*
         * ArrayList<Integer> boundaryInformation = new ArrayList<Integer>();
         * int poly = ((IgaModel) localModel).getPoly(); int size = poly * (poly
         * + 1); int jump = poly + 1; for (int i = 0; i < size; i++) { IPoint3d
         * nodeAux1 = localElement.getIncidence().get(i).getPoint(); IPoint3d
         * nodeAux2 = localElement.getIncidence().get(i + 1).getPoint(); if
         * (nodeAux1.getX() == 6 && nodeAux2.getX() == 6 || nodeAux1.getY() == 8
         * && nodeAux2.getY() == 8 || nodeAux1.getY() == 12 && nodeAux2.getY()
         * == 12) { boundaryInformation.add(simulationManager.
         * getBoundaryInformationNumber()); } else { boundaryInformation.add(0);
         * } }
         */

        /*
         * for (int i = 0; i < size; i++) { Node nodeAux1 =
         * localElement.getIncidence().get(i); Node nodeAux2 =
         * localElement.getIncidence().get(i + jump); if (nodeAux1.getX() == 6
         * && nodeAux2.getX() == 6 || nodeAux1.getY() == 8 && nodeAux2.getY() ==
         * 8 || nodeAux1.getY() == 12 && nodeAux2.getY() == 12) {
         * boundaryInformation.add(simulationManager.
         * getBoundaryInformationNumber()); } else { boundaryInformation.add(0);
         * } }
         */

        if (localElement.getLabel().equals("E1")) {
          System.out.println(boundaryInformation);
        }
        if (localElement.getLabel().equals("E21870")) {
          System.out.println(boundaryInformation);
        }

        localElement.setElementValues(GFemElement.BOUNDARY_INFORMATION, boundaryInformation);
      }
    }

  }

  public void setGlobalElement() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {
      for (Element localElement : localModel.getElementsList()) {

        for (Element globalElement : this.getGlobalElementsForLocalModel()) {
          int cont = 0;

          ArrayList<IPoint3d> globalElementVertices = globalElement.getVerticesXiga1();
          ArrayList<IPoint3d> localElementVertices = localElement.getVerticesXiga2();

          IPoint3d centroid = new IPoint3d();

          double x = ((localElementVertices.get(1).getX() - localElementVertices.get(0).getX()) / 2) + localElementVertices.get(0).getX();
          double y = ((localElementVertices.get(2).getY() - localElementVertices.get(0).getY()) / 2) + localElementVertices.get(0).getY();

          centroid.setX(x);
          centroid.setY(y);

          if (ComputationalGeometry.isPointInOrOnPolygon(centroid, globalElementVertices)) {
            localElement.setElementValues("GLOBAL_ELEMENT", globalElement);
            break;

          }

          /*
           * for (int i = 0; i < localElement.getVerticesXiga2().size(); i++) {
           * IPoint3d localVertex = localElement.getVerticesXiga2().get(i); //
           * localElement is not contained in globalElement if at least one //
           * vertex is outside the polygon defined by the globalElement //
           * vertices. // if //
           * (!ComputationalGeometry.isPointInOrOnPolygonByRayCast2(
           * globalElementVertices, // localVertex)) { if
           * (!ComputationalGeometry.isPointInOrOnPolygon(localVertex,
           * globalElementVertices)) { cont++; } } if (cont == 0) {
           * localElement.setElementValues("GLOBAL_ELEMENT", globalElement);
           * break; }
           */
        }

        /*
         * if(localElement.getElementValues("GLOBAL_ELEMENT")==null) {
         * System.out.println(localElement.getLabel()); }
         */

      }

    }
  }

  public void setLocalElementsStage2() {

    for (Model localModel : simulationManager.getGlobalLocalDataManager().getLocalModelsList()) {

      for (Element localElement : localModel.getElementsList()) {
        ArrayList<Element> localElements = new ArrayList<Element>();
        localElements.add(localElement);
        ((Element) localElement).setElementValues("LOCAL_ELEMENTS", localElements);
      }

    }

  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public ArrayList<IPoint3d> getLocalProblemPolygon() {

    ArrayList<IPoint3d> polygonVertices = new ArrayList<IPoint3d>();

    IPoint3d v1 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v2 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() - simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v3 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() + simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight() / 2.0, 0.0);
    IPoint3d v4 = new IPoint3d(simulationManager.getLocalProblemCenterPoint().getX() - simulationManager.getLocalProblemWidth() / 2.0,
        simulationManager.getLocalProblemCenterPoint().getY() + simulationManager.getLocalProblemHeight() / 2.0, 0.0);

    polygonVertices.add(v1);
    polygonVertices.add(v2);
    polygonVertices.add(v3);
    polygonVertices.add(v4);

    return polygonVertices;

  }

  public ArrayList<Element> getGlobalElementsForLocalModel() {

    ArrayList<Element> globalElementsForLocalModel = new ArrayList<Element>();

    /*
     * if (simulationManager.isAdaptiveLocalModel()) {
     * globalElementsForLocalModel =
     * this.getGlobalElementsForAdaptiveLocalModel(); } else {
     */
    ArrayList<IPoint3d> polygonVertices = this.getLocalProblemPolygon();

    ArrayList<Element> globalElements = simulationManager.getGlobalLocalDataManager().getAllGlobalElements();

    for (Element globalElement : globalElements) {

      double[] xList = new double[4];
      double[] yList = new double[4];
      double[] degAux = new double[2];

      IMatrix cN2 = new IMatrix(4, 2);

      for (int count = 0; count < 4; count++) {

        switch (count) {
          case 0:
            degAux[0] = -1;
            degAux[1] = -1;
            break;

          case 1:
            degAux[0] = 1;
            degAux[1] = -1;
            break;

          case 2:
            degAux[0] = 1;
            degAux[1] = 1;
            break;

          case 3:
            degAux[0] = -1;
            degAux[1] = 1;
            break;
        }

        double[] naturalCoords = degAux;

        IMatrix cE = ((QuadrilateralIga) ((XigaElement) globalElement).getParametricElm()).getcE();
        IVector wE = ((QuadrilateralIga) ((XigaElement) globalElement).getParametricElm()).getWeightElement();

        EnrichedShapeXiga shape = (EnrichedShapeXiga) globalElement.getShape();

        IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
        IVector ShapeFunction = shape.getOriginalShape().getShapeFunction(naturalCoords, cN, cE, wE);

        double xAux = 0;
        double yAux = 0;

        for (int i = 0; i < globalElement.getIncidence().size(); i++) {
          xAux = xAux + globalElement.getIncidence().get(i).getX() * ShapeFunction.getElement(i);
          yAux = yAux + globalElement.getIncidence().get(i).getY() * ShapeFunction.getElement(i);
        }

        xList[count] = xAux;
        yList[count] = yAux;

      }

      cN2.setColumn(0, xList);
      cN2.setColumn(1, yList);

      // for (int i = 0; i < cN2.getNumRow(); i++) {

      // If the element has at least one node inside the polygon, it is
      // added to globalElementsForLocalModel.

      // transformar

      IPoint3d centroid = new IPoint3d();

      double x = ((cN2.getElement(1, 0) - cN2.getElement(0, 0)) / 2) + cN2.getElement(0, 0);
      double y = ((cN2.getElement(2, 1) - cN2.getElement(0, 1)) / 2) + cN2.getElement(0, 1);

      centroid.setX(x);
      centroid.setY(y);

      /*
       * IPoint3d pointAux = new IPoint3d(); pointAux.setX(cN2.getElement(i,
       * 0)); pointAux.setY(cN2.getElement(i, 1)); pointAux.setZ(0);
       */

      // Node nodeAux = new Node();
      // nodeAux.setPoint(pointAux);

      // nodeAux.setX(cN2.getElement(i, 0));
      // nodeAux.setY(cN2.getElement(i, 1));

      // Mudei o método do Humberto (RayCasting) para o basico do Leandro

      if (ComputationalGeometry.isPointInPolygon(centroid, polygonVertices)) {
        globalElementsForLocalModel.add(globalElement);

      }

    }
    // }
    // }
    return globalElementsForLocalModel;

  }

  public void removeDegenerations() {
    Model localModel = simulationManager.getGlobalLocalDataManager().getLocalModelsList().get(0);

    for (Element localElement : localModel.getElementsList()) {

      ArrayList<Degeneration> degList = localElement.getDegenerations();
      Degeneration deg = degList.get(0);
      degList.clear();
      // The list will contain only one degeneration - to be cloned later in the
      // "init()" method of
      // GfemElement class.
      degList.add(deg);

    }
  }

  public void enrichedNodes(Model model) {
    ArrayList<String> nodesToBeEnrichedHeaviside = new ArrayList<String>();
    ArrayList<String> nodesToBeEnrichedCrack = new ArrayList<String>();

    double scale = Math.pow(10, 5);

    double xLimitInf = Math.round((1.0 * 3 + 1.0 / 3) * scale) / scale;
    double xLimitSup = Math.round((1.0 * 3 + 1.0 / 3 * 2) * scale) / scale;
    double yLimitInf = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0) * scale) / scale;
    double yLimitSup = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0 * 2) * scale) / scale;

    if (((XigaModel) model).getPoly() == 1) {

      for (int i = 0; i < ((XigaModel) model).getNodesList().size(); i++) {

        Node nodeAux = model.getNodesList().get(i);

        double xNodeAux = nodeAux.getPoint().getX();
        double yNodeAux = nodeAux.getPoint().getY();

        // if (ComputationalGeometry.isPointInOrOnPolygon(pointAux,
        // polygonVertices)) {
        if (xNodeAux >= xLimitInf && xNodeAux <= xLimitSup && yNodeAux >= yLimitInf && yNodeAux <= yLimitSup) {
          nodesToBeEnrichedCrack.add(nodeAux.getLabel());
        }

      }

    } else {
      System.out.println("Tratar nos a serem enriquecidos p>1");
    }

    xLimitInf = 0;
    xLimitSup = Math.round((1.0 * 3 + 1.0 / 3 * 2) * scale) / scale;
    yLimitInf = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0) * scale) / scale;
    yLimitSup = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0 * 2) * scale) / scale;

    if (((XigaModel) model).getPoly() == 1) {

      for (int i = 0; i < ((XigaModel) model).getNodesList().size(); i++) {

        Node nodeAux = model.getNodesList().get(i);

        double xNodeAux = nodeAux.getPoint().getX();
        double yNodeAux = nodeAux.getPoint().getY();

        if (xNodeAux >= xLimitInf && xNodeAux <= xLimitSup && yNodeAux >= yLimitInf && yNodeAux <= yLimitSup && !nodesToBeEnrichedCrack.contains(nodeAux.getLabel())) {
          nodesToBeEnrichedHeaviside.add(nodeAux.getLabel());
        }

      }

    } else {
      System.out.println("Tratar nos a serem enriquecidos p>1");
    }

    System.out.println("Number of local Nodes Enriched with Heaviside: " + nodesToBeEnrichedHeaviside.size());
    System.out.println("Number of local Nodes Enriched with Crack: " + nodesToBeEnrichedCrack.size());
    this.setNodesToBeEnrichedHeaviside(nodesToBeEnrichedHeaviside);
    this.setNodesToBeEnrichedCrack(nodesToBeEnrichedCrack);
  }

  public void enrichedNodes2(Model model) {
    ArrayList<String> nodesToBeEnrichedHeaviside = new ArrayList<String>();
    ArrayList<String> nodesToBeEnrichedCrack = new ArrayList<String>();

    double scale = Math.pow(10, 5);

    // R00
    double xLimitInf = 0;
    double xLimitSup = Math.round((1.0 * 3) * scale) / scale;
    double yLimitInf = Math.round(((16.0 / 15.0) * 7.0 + ((16.0 / 15.0) / 3.0) * 1) * scale) / scale;
    double yLimitSup = Math.round(((16.0 / 15.0) * 7.0 + ((16.0 / 15.0) / 3.0) * 2) * scale) / scale;

    // R01
    // double xLimitSup = Math.round((1.0 * 3 + (1.0 / 9) * 3) * scale) / scale;
    // double yLimitInf = Math.round(((16.0 / 15.0) * 7.0 + ((16.0 / 15.0) / 9)
    // * 4) * scale) / scale;
    // double yLimitSup = Math.round(((16.0 / 15.0) * 7.0 + ((16.0 / 15.0) / 9)
    // * 5) * scale) / scale;

    // R02
    // double xLimitSup = Math.round((1.0 * 3 + (1.0 / 27) * 12) * scale) /
    // scale;
    // double yLimitInf = Math.round(((16.0 / 15.0) * 7.0 + ((16.0 / 15.0) / 27)
    // * 13) * scale) / scale;
    // double yLimitSup = Math.round(((16.0 / 15.0) * 7.0 + ((16.0 / 15.0) / 27)
    // * 14) * scale) / scale;

    if (((XigaModel) model).getPoly() == 1) {

      for (int i = 0; i < ((XigaModel) model).getNodesList().size(); i++) {

        Node nodeAux = model.getNodesList().get(i);

        double xNodeAux = Math.round(nodeAux.getPoint().getX() * scale) / scale;
        double yNodeAux = Math.round(nodeAux.getPoint().getY() * scale) / scale;

        if (xNodeAux >= xLimitInf && xNodeAux <= xLimitSup && yNodeAux >= yLimitInf && yNodeAux <= yLimitSup) {
          nodesToBeEnrichedHeaviside.add(nodeAux.getLabel());
        }

      }

    } else {
      System.out.println("Tratar nos a serem enriquecidos p>1");
    }

    double radius = 0.2437;

    for (Node n : model.getNodesList()) {
      double xp = n.getX();
      double yp = n.getY();

      double lastPointX = 3.5;
      double lastPointY = 8.0;

      double rad = Math.sqrt(Math.pow((lastPointX - xp), 2) + Math.pow((lastPointY - yp), 2));

      if (rad <= radius) {
        if (!nodesToBeEnrichedHeaviside.contains(n.getLabel())) {
          nodesToBeEnrichedCrack.add(n.getLabel());
        }
      }

    }

    System.out.println("Number of local Nodes Enriched with Heaviside: " + nodesToBeEnrichedHeaviside.size());
    System.out.println("Number of local Nodes Enriched with Crack: " + nodesToBeEnrichedCrack.size());
    this.setNodesToBeEnrichedHeaviside(nodesToBeEnrichedHeaviside);
    this.setNodesToBeEnrichedCrack(nodesToBeEnrichedCrack);
  }

  public void enrichedNodes3(Model model) {
    ArrayList<String> nodesToBeEnrichedHeaviside = new ArrayList<String>();
    ArrayList<String> nodesToBeEnrichedCrack = new ArrayList<String>();

    nodesToBeEnrichedHeaviside.add("141");
    nodesToBeEnrichedHeaviside.add("142");
    nodesToBeEnrichedHeaviside.add("143");
    nodesToBeEnrichedHeaviside.add("144");
    nodesToBeEnrichedHeaviside.add("145");
    nodesToBeEnrichedHeaviside.add("146");
    nodesToBeEnrichedHeaviside.add("147");
    nodesToBeEnrichedHeaviside.add("148");
    nodesToBeEnrichedHeaviside.add("149");
    nodesToBeEnrichedHeaviside.add("150");

    nodesToBeEnrichedHeaviside.add("161");
    nodesToBeEnrichedHeaviside.add("162");
    nodesToBeEnrichedHeaviside.add("163");
    nodesToBeEnrichedHeaviside.add("164");
    nodesToBeEnrichedHeaviside.add("165");
    nodesToBeEnrichedHeaviside.add("166");
    nodesToBeEnrichedHeaviside.add("167");
    nodesToBeEnrichedHeaviside.add("168");
    nodesToBeEnrichedHeaviside.add("169");
    nodesToBeEnrichedHeaviside.add("170");

    nodesToBeEnrichedHeaviside.add("181");
    nodesToBeEnrichedHeaviside.add("182");
    nodesToBeEnrichedHeaviside.add("183");
    nodesToBeEnrichedHeaviside.add("184");
    nodesToBeEnrichedHeaviside.add("185");
    nodesToBeEnrichedHeaviside.add("186");
    nodesToBeEnrichedHeaviside.add("187");
    nodesToBeEnrichedHeaviside.add("188");
    nodesToBeEnrichedHeaviside.add("189");
    nodesToBeEnrichedHeaviside.add("190");

    nodesToBeEnrichedCrack.add("151");
    nodesToBeEnrichedCrack.add("152");
    nodesToBeEnrichedCrack.add("153");

    nodesToBeEnrichedCrack.add("171");
    nodesToBeEnrichedCrack.add("172");
    nodesToBeEnrichedCrack.add("173");

    nodesToBeEnrichedCrack.add("191");
    nodesToBeEnrichedCrack.add("192");
    nodesToBeEnrichedCrack.add("193");

    System.out.println("Number of local Nodes Enriched with Heaviside: " + nodesToBeEnrichedHeaviside.size());
    System.out.println("Number of local Nodes Enriched with Crack: " + nodesToBeEnrichedCrack.size());
    this.setNodesToBeEnrichedHeaviside(nodesToBeEnrichedHeaviside);
    this.setNodesToBeEnrichedCrack(nodesToBeEnrichedCrack);

  }

  public ArrayList<String> getNodesToBeEnrichedHeaviside() {
    return nodesToBeEnrichedHeaviside;
  }

  public void setNodesToBeEnrichedHeaviside(ArrayList<String> nodesToBeEnrichedHeaviside) {
    this.nodesToBeEnrichedHeaviside = nodesToBeEnrichedHeaviside;
  }

  public ArrayList<String> getNodesToBeEnrichedCrack() {
    return nodesToBeEnrichedCrack;
  }

  public void setNodesToBeEnrichedCrack(ArrayList<String> nodesToBeEnrichedCrack) {
    this.nodesToBeEnrichedCrack = nodesToBeEnrichedCrack;
  }

}
