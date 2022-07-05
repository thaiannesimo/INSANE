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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class LocalSetuperXiga extends LocalSetuper {

  private Model model;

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

    IVector knotsToBeInsertedX = new IVector(8);
    knotsToBeInsertedX.setElement(0, 0.1111);
    knotsToBeInsertedX.setElement(1, 0.2222);
    knotsToBeInsertedX.setElement(2, 0.3333);
    knotsToBeInsertedX.setElement(3, 0.4444);
    knotsToBeInsertedX.setElement(4, 0.5555);
    knotsToBeInsertedX.setElement(5, 0.6666);
    knotsToBeInsertedX.setElement(6, 0.7777);
    knotsToBeInsertedX.setElement(7, 0.8888);

    /*
     * IVector knotsToBeInsertedY = new IVector(7);
     * knotsToBeInsertedY.setElement(0, 0.125); knotsToBeInsertedY.setElement(1,
     * 0.25); knotsToBeInsertedY.setElement(2, 0.375);
     * knotsToBeInsertedY.setElement(3, 0.5); knotsToBeInsertedY.setElement(4,
     * 0.625); knotsToBeInsertedY.setElement(5, 0.75);
     * knotsToBeInsertedY.setElement(6, 0.875);
     */ // Modelo real

    IVector knotsToBeInsertedY = knotsToBeInsertedX;

    // localModel.setpRefinament(2); Modelo real
    localModel.setpRefinament(2);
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

    /*
     * ArrayList<IPoint3d> polygonVertices = new ArrayList<IPoint3d>(); IPoint3d
     * x1 = new IPoint3d(5.9, 8, 0); IPoint3d x2 = new IPoint3d(10, 8, 0);
     * IPoint3d y1 = new IPoint3d(5.9, 12, 0); IPoint3d y2 = new IPoint3d(10,
     * 12, 0); polygonVertices.add(x1); polygonVertices.add(x2);
     * polygonVertices.add(y2); polygonVertices.add(y1); int numberOfLocalNodes
     * = model.getNumberOfNodes(); for (int k = 0; k < numberOfLocalNodes; k++)
     * { Node aux = model.getNodesList().get(k); if
     * (ComputationalGeometry.isPointInOrOnPolygon(aux.getPoint(),
     * polygonVertices)) { if (!nodesToBeEnriched.contains(aux.getLabel())) {
     * nodesToBeEnriched.add(aux.getLabel()); } } }
     * System.out.println("Number of local Nodes Enriched: "+
     * nodesToBeEnriched.size());
     */ // Modelo real
    
    //Nodes To Be enriched p=1
    
   /* nodesToBeEnrichedHeaviside.add("48");
    nodesToBeEnrichedHeaviside.add("49");
    nodesToBeEnrichedHeaviside.add("50");
    nodesToBeEnrichedHeaviside.add("58");
    nodesToBeEnrichedHeaviside.add("59");
    nodesToBeEnrichedHeaviside.add("60");
    
    for(int count=0; count<100;count++) {
      
      int number = count+1;
      if(number==48 || number==49 || number==50 || number==58 || number==59 || number==60) {
       
      } else {
        nodesToBeEnrichedCrack.add(String.valueOf((count+1)));
      }
    }*/

    /*nodesToBeEnrichedHeaviside.add("48");
    nodesToBeEnrichedHeaviside.add("49");
    nodesToBeEnrichedHeaviside.add("50");
    nodesToBeEnrichedHeaviside.add("58");
    nodesToBeEnrichedHeaviside.add("59");
    nodesToBeEnrichedHeaviside.add("60");
    
    nodesToBeEnrichedCrack.add("46");
    nodesToBeEnrichedCrack.add("47");
    nodesToBeEnrichedCrack.add("56");
    nodesToBeEnrichedCrack.add("57");*/
    
    //Mais um Layer
    /*nodesToBeEnrichedCrack.add("35");
    nodesToBeEnrichedCrack.add("36");
    nodesToBeEnrichedCrack.add("37");
    nodesToBeEnrichedHeaviside.add("38");
    nodesToBeEnrichedHeaviside.add("39");
    nodesToBeEnrichedHeaviside.add("40");
    
    nodesToBeEnrichedCrack.add("45");
    nodesToBeEnrichedCrack.add("55");
    
    nodesToBeEnrichedCrack.add("65");
    nodesToBeEnrichedCrack.add("66");
    nodesToBeEnrichedCrack.add("67");
    nodesToBeEnrichedHeaviside.add("68");
    nodesToBeEnrichedHeaviside.add("69");
    nodesToBeEnrichedHeaviside.add("70");*/
    
    
    //Nodes To Be enriched p=2
    
    /*nodesToBeEnrichedHeaviside.add("53");
    nodesToBeEnrichedHeaviside.add("54");
    nodesToBeEnrichedHeaviside.add("55");
    nodesToBeEnrichedHeaviside.add("64");
    nodesToBeEnrichedHeaviside.add("65");
    nodesToBeEnrichedHeaviside.add("66");
    nodesToBeEnrichedHeaviside.add("75");
    nodesToBeEnrichedHeaviside.add("76");
    nodesToBeEnrichedHeaviside.add("77");
    
    for(int count=0; count<121;count++) {
      
      int number = count+1;
      if(number==53 || number==54 || number==55 || number==64 || number==65 || number==66 || number==75 || number==76 || number==77) {
       
      } else {
        nodesToBeEnrichedCrack.add(String.valueOf((count+1)));
    }
    }*/
    
    /*nodesToBeEnrichedCrack.add("50");
    nodesToBeEnrichedCrack.add("51");
    nodesToBeEnrichedCrack.add("52");
    nodesToBeEnrichedHeaviside.add("53");
    nodesToBeEnrichedHeaviside.add("54");
    nodesToBeEnrichedHeaviside.add("55");
    
    nodesToBeEnrichedCrack.add("61");
    nodesToBeEnrichedCrack.add("62");
    nodesToBeEnrichedCrack.add("63");
    nodesToBeEnrichedHeaviside.add("64");
    nodesToBeEnrichedHeaviside.add("65");
    nodesToBeEnrichedHeaviside.add("66");
    
    nodesToBeEnrichedCrack.add("72");
    nodesToBeEnrichedCrack.add("73");
    nodesToBeEnrichedCrack.add("74");
    nodesToBeEnrichedHeaviside.add("75");
    nodesToBeEnrichedHeaviside.add("76");
    nodesToBeEnrichedHeaviside.add("77");*/
    
    //Mais um layer
    
    /*nodesToBeEnrichedCrack.add("49");
    nodesToBeEnrichedCrack.add("60");
    nodesToBeEnrichedCrack.add("71");
    
    nodesToBeEnrichedCrack.add("38");
    nodesToBeEnrichedCrack.add("39");
    nodesToBeEnrichedCrack.add("40");
    nodesToBeEnrichedCrack.add("41");
    nodesToBeEnrichedHeaviside.add("42");
    nodesToBeEnrichedHeaviside.add("43");
    nodesToBeEnrichedHeaviside.add("44");
    
    nodesToBeEnrichedCrack.add("82");
    nodesToBeEnrichedCrack.add("83");
    nodesToBeEnrichedCrack.add("84");
    nodesToBeEnrichedCrack.add("85");
    nodesToBeEnrichedHeaviside.add("86");
    nodesToBeEnrichedHeaviside.add("87");
    nodesToBeEnrichedHeaviside.add("88");*/
    
   //Nodes To Be enriched p=3
    
    /*nodesToBeEnrichedHeaviside.add("58");
    nodesToBeEnrichedHeaviside.add("59");
    nodesToBeEnrichedHeaviside.add("60");
    nodesToBeEnrichedHeaviside.add("70");
    nodesToBeEnrichedHeaviside.add("71");
    nodesToBeEnrichedHeaviside.add("72");
    nodesToBeEnrichedHeaviside.add("82");
    nodesToBeEnrichedHeaviside.add("83");
    nodesToBeEnrichedHeaviside.add("84");
    nodesToBeEnrichedHeaviside.add("94");
    nodesToBeEnrichedHeaviside.add("95");
    nodesToBeEnrichedHeaviside.add("96");
    
for(int count=0; count<144;count++) {
      
      int number = count+1;
      if(number==58 || number==59 || number==60 || number==70 || number==71 || number==72 || number==82 || number==83 || number==84 || number==94 || number==95 || number==96) {
       
      } else {
        nodesToBeEnrichedCrack.add(String.valueOf((count+1)));
    }
    }*/
    
    nodesToBeEnrichedCrack.add("54");
    nodesToBeEnrichedCrack.add("55");
    nodesToBeEnrichedCrack.add("56");
    nodesToBeEnrichedCrack.add("57");
    nodesToBeEnrichedHeaviside.add("58");
    nodesToBeEnrichedHeaviside.add("59");
    nodesToBeEnrichedHeaviside.add("60");
    
    nodesToBeEnrichedCrack.add("66");
    nodesToBeEnrichedCrack.add("67");
    nodesToBeEnrichedCrack.add("68");
    nodesToBeEnrichedCrack.add("69");
    nodesToBeEnrichedHeaviside.add("70");
    nodesToBeEnrichedHeaviside.add("71");
    nodesToBeEnrichedHeaviside.add("72");
    
    nodesToBeEnrichedCrack.add("78");
    nodesToBeEnrichedCrack.add("79");
    nodesToBeEnrichedCrack.add("80");
    nodesToBeEnrichedCrack.add("81");
    nodesToBeEnrichedHeaviside.add("82");
    nodesToBeEnrichedHeaviside.add("83");
    nodesToBeEnrichedHeaviside.add("84");
    
    nodesToBeEnrichedCrack.add("90");
    nodesToBeEnrichedCrack.add("91");
    nodesToBeEnrichedCrack.add("92");
    nodesToBeEnrichedCrack.add("93");
    nodesToBeEnrichedHeaviside.add("94");
    nodesToBeEnrichedHeaviside.add("95");
    nodesToBeEnrichedHeaviside.add("96");
    
    //Mais um layer
    
    /*nodesToBeEnrichedCrack.add("53");
    nodesToBeEnrichedCrack.add("65");
    nodesToBeEnrichedCrack.add("77");
    nodesToBeEnrichedCrack.add("89");
    
    nodesToBeEnrichedCrack.add("41");
    nodesToBeEnrichedCrack.add("42");
    nodesToBeEnrichedCrack.add("43");
    nodesToBeEnrichedCrack.add("44");
    nodesToBeEnrichedCrack.add("45");
    nodesToBeEnrichedHeaviside.add("46");
    nodesToBeEnrichedHeaviside.add("47");
    nodesToBeEnrichedHeaviside.add("48");
    
    nodesToBeEnrichedCrack.add("101");
    nodesToBeEnrichedCrack.add("102");
    nodesToBeEnrichedCrack.add("103");
    nodesToBeEnrichedCrack.add("104");
    nodesToBeEnrichedCrack.add("105");
    nodesToBeEnrichedHeaviside.add("106");
    nodesToBeEnrichedHeaviside.add("107");
    nodesToBeEnrichedHeaviside.add("108");*/

    System.out.println("Number of local Nodes Enriched with Heaviside: " + nodesToBeEnrichedHeaviside.size());
    System.out.println("Number of local Nodes Enriched with Crack: " + nodesToBeEnrichedCrack.size());

    for (int i = 0; i < model.getNumberOfNodes(); i++) {
      ArrayList<EnrichmentType> enrichmentNodeList = new ArrayList<EnrichmentType>();
      Node aux = model.getNodesList().get(i);

      EnrichmentType enrichHeaviside = ((XigaModel) model).getEnrichmentType("Sign");
      EnrichmentType enrichCrackI = ((XigaModel) model).getEnrichmentType("crackI");
      EnrichmentType enrichCrackII = ((XigaModel) model).getEnrichmentType("crackII");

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

      if (enrichmentNodeList.size() == 0) {

      } else if (enrichmentNodeList.size() == 1) {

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

      } else if (enrichmentNodeList.size() == 2) {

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

      } else if (enrichmentNodeList.size() == 3) {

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

      } else if (enrichmentNodeList.size() == 4) {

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

    int[] integrationOrder = { 12, 12, 0 };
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
          int[] integrationOrderEnrich = { 12, 12, 0 };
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
          // if (nodeAux1.getX() == 5 && nodeAux2.getX() == 5 || nodeAux1.getY()
          // == 7.2727 && nodeAux2.getY() == 7.4242 || nodeAux1.getY() ==
          // 12.7272 && nodeAux2.getY() == 12.7272) {

          if (Math.abs(nodeAux1.getX() - 5) < 1e-5 && Math.abs(nodeAux2.getX() - 5) < 1e-5 || Math.abs(nodeAux1.getY() - 7.272727) < 1e-5 && Math.abs(nodeAux2.getY() - 7.272727) < 1e-5
              || Math.abs(nodeAux1.getY() - 12.727272) < 1e-5 && Math.abs(nodeAux2.getY() - 12.727272) < 1e-5) {
            boundaryInformation.add(simulationManager.getBoundaryInformationNumber());

          } else {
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
  
}
