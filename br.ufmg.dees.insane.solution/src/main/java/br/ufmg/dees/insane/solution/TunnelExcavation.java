/**
 * 
 */
package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.BfsKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CkzKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.CowperKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.Heterosis;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.MzcKirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Loop;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

/**
 * @author
 */
@SuppressWarnings("deprecation")
public class TunnelExcavation extends Solution implements Observer, Serializable {
	private Assembler assembler;
	private LoadCombination loadCombination;
	private ValueCombination restraintCombination;

	SteadyState steadyStateSolver;
	String excavationId = "ExcavationRegion";
	ArrayList<Double> lambdas;
	HalfEdgeDataStructure masterHEDS = new HalfEdgeDataStructure();
	ArrayList<String> excavationDegenerationLabels = new ArrayList<>();
	int numberOfExcavationsRegions;
	HashMap<String, HalfEdgeDataStructure> mapHEDS;
	int currentRegion = 0;
	int currentLoadFactor = 0;
	boolean isNewRegion = false;
	HashMap<String, IVector> nodalBoundaryForces;


	@Override
	public Assembler getAssembler() {
		return this.assembler;
	}

	@Override

	public void setAssembler(Assembler asb) {
		this.assembler = asb;
		this.excavationProcessPreparation();
		// asb.init();
	}

	/**
	 * Returns keys.
	 * 
	 * @return keys
	 */
	public String[] getKeys() {
		String[] keys = new String[1];
		keys[0] = "Not Supported";
		return keys;
	}

	@SuppressWarnings("serial")
	@Override
	public void execute() throws Exception {
		if (this.currentRegion == 0 && this.currentLoadFactor == 0 && (!this.isNewRegion)) {
			this.steadyStateSolver = new SteadyState();
			this.steadyStateSolver.setSolverType(this.getSolverType());
			this.steadyStateSolver.setAssembler(this.assembler);
			this.steadyStateSolver.setLoadCombination(this.loadCombination);
			this.steadyStateSolver.execute();
			this.isNewRegion = true;
			return;
		} 

		if (isNewRegion) {
			this.currentRegion++;

			//Removing the elements
			String excavationRegionId = "ExcavationRegion." + this.currentRegion;
			this.nodalBoundaryForces = TunnelExcavation.nodalBoundaryForces(
					this.mapHEDS.get(excavationRegionId), this.getAssembler());
			this.getAssembler().getModel().getElementsList().removeIf(
					e -> e.getDegenerations().get(0).getOriginalLabel().equals(excavationRegionId));
			
			//Remove the nodes that are not connected to any element
			this.removeNodes();

			//Getting the nodal forces on the boundary of the excavation region
			FemLoading substitutionLoad = TunnelExcavation.nodalForcesAsFemLoading(
					nodalBoundaryForces, this.getAssembler(), (-1));
			substitutionLoad.setLabel("nloading" + this.currentRegion);
			this.getAssembler().getModel().getLoadingList().add(substitutionLoad);
			LoadCase loadCase = new LoadCase();
			loadCase.setLabel(substitutionLoad.getLabel());
			loadCase.setIsIncremental(false);
			loadCase.setScalarFunction(this.getAssembler().getModel().getScalarFunctionsList().get(0));
			//Adding the load case into the load combinations
			for (int i = 0; i < this.lambdas.size(); i++) {
				this.assembler.getModel().getLoadCombinationsList().get(
						this.currentRegion + i).add(loadCase);
			}
			this.isNewRegion = false;
			
			//Init the assembler
//			this.assembler.init();
			
			this.assembler.numberEquations();
			
		} 
		
		if (!isNewRegion && this.currentLoadFactor < this.lambdas.size()) {
			
			double lambda = this.lambdas.get(this.currentLoadFactor);
			this.currentLoadFactor++;
			
			FemLoading reductionLoad = TunnelExcavation.nodalForcesAsFemLoading(
					this.nodalBoundaryForces, this.getAssembler(), (1)*lambda);
			reductionLoad.setLabel(
					"aloading-region" + this.currentRegion + "-lf-" + this.currentLoadFactor);
			this.getAssembler().getModel().getLoadingList().add(reductionLoad);
			LoadCase reductionLoadLC = new LoadCase();
			reductionLoadLC.setLabel(reductionLoad.getLabel());
			//aLoadCase.setLoading(al);
			reductionLoadLC.setIsIncremental(false);
			reductionLoadLC.setScalarFunction(this.getAssembler().getModel().getScalarFunctionsList().get(0));
			reductionLoadLC.setLabel(reductionLoad.getLabel());
			//Add the load case to a load combination
			this.assembler.getModel().getLoadCombinationsList().get(
					this.currentRegion + this.currentLoadFactor - 1).add(reductionLoadLC);
			
			//Run the steady state analysis
			this.steadyStateSolver.setLoadCombination(this.loadCombination);
			this.steadyStateSolver.execute();
			
		} else {
			this.isNewRegion = true;
			this.currentLoadFactor = 0;
		}
		

//		if (numberOfExcavationsRegions < 1) {
//			System.out.println("No excavation regions were identified ");
//		} else {
//			for (int i = 1; i <= numberOfExcavationsRegions; i++) {
//				String excavationRegionId = "ExcavationRegion." + i;
//				HashMap<String, IVector> nodalBoundaryForces = nodalBoundaryForces(mapHEDS.get(excavationRegionId), this.getAssembler());
//				this.getAssembler().getModel().getElementsList().removeIf(e -> e.getDegenerations().get(0).getOriginalLabel().equals(excavationRegionId));
//
//				for (Node node : this.getAssembler().getModel().getNodesList()) {
//					DoublePointValues pv = new DoublePointValues();
//					pv.addPointValue(0.0);
//					pv.addPointValue(0.0);
//					node.setNodeValues(Node.DUAL_VARIABLE, pv);
//					DoublePointValues stateVar = new DoublePointValues();
//					stateVar.addPointValue(0.0);
//					stateVar.addPointValue(0.0);
//					node.setNodeValues(Node.STATE_VARIABLE, stateVar);
//					DoublePointValues unknowDualVar = new DoublePointValues();
//					unknowDualVar.addPointValue(0.0);
//					unknowDualVar.addPointValue(0.0);
//					node.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, unknowDualVar);
//				}
//				for (Element element : this.getAssembler().getModel().getElementsList()) {
//					for (Degeneration dg : element.getDegenerations()) {
//						dg.init();
//					}
//				}
//
//				FemLoading load = nodalForcesAsFemLoading(nodalBoundaryForces, this.getAssembler(), (-1));
//				load.setLabel("nloading" + i);
//				this.getAssembler().getModel().getLoadingList().add(load);
//				LoadCase loadCase = new LoadCase();
//				loadCase.setLabel(load.getLabel());
//				//Loading l = nodalForcesAsLoading(nodalBoundaryForces, as, (-1));
//				//l.setId(load.getLabel());
//				//loadCase.setLoading(l);
//				loadCase.setIsIncremental(false);
//				loadCase.setScalarFunction(this.getAssembler().getModel().getScalarFunctionsList().get(0));
//				loadCase.setLabel(load.getLabel());
//				//        new_load_com.add(loadCase);
//
//				for (double lambda : lambdas) {
//
//					LoadCombination new_load_com = new LoadCombination();
//					for (LoadCase lc : this.loadCombination.getLoadCasesList()) {
//						new_load_com.add(lc);
//					}
//					new_load_com.add(loadCase);
//
//					FemLoading aload = nodalForcesAsFemLoading(nodalBoundaryForces, this.getAssembler(), (1)*lambda);
//					aload.setLabel("aloading" + i);
//					this.getAssembler().getModel().getLoadingList().removeIf(x -> x.getLabel().equals(aload.getLabel()));
//					this.getAssembler().getModel().getLoadingList().add(aload);
//					LoadCase aLoadCase = new LoadCase();
//					//Loading al = nodalForcesAsLoading(nodalBoundaryForces, as, (1)*lambda);
//					//al.setId(aload.getLabel());
//					aLoadCase.setLabel(aload.getLabel());
//					//aLoadCase.setLoading(al);
//					aLoadCase.setIsIncremental(false);
//					aLoadCase.setScalarFunction(this.getAssembler().getModel().getScalarFunctionsList().get(0));
//					aLoadCase.setLabel(aload.getLabel());
//					new_load_com.getLoadCasesList().removeIf(x -> x.getLabel().equals(aLoadCase.getLabel()));
//					new_load_com.add(aLoadCase);
//					this.getAssembler().getModel().getLoadCombinationsList().add(new_load_com);
//					//          SteadyState ss = new SteadyState();
//					//          ss.setSolverType(this.getSolverType());
//					//          Assembler as2 = new FemAssemblerSparse();
//					//          as2.setModel(as.getModel());
//					//          ss.setAssembler(as2);
//					//          new_load_com.setLabel("LoadCombination - ExcavationRegion: " + i + " - Lambda: " + lambda);
//					//          ss.setLoadCombination(new_load_com);
//					//          ss.execute();
//					//          Assembler as2 = new FemAssemblerSparse();
//					//          as2.setModel(as.getModel());
//					//          s.setAssembler(as2);
//					s.getAssembler().setSizeOfXp(0);
//					s.getAssembler().setSizeOfXu(0);
//					s.getAssembler().init();
//					new_load_com.setLabel("LoadCombination - ExcavationRegion: " + i + " - Lambda: " + lambda);
//					s.setLoadCombination(new_load_com);
//					s.execute();
//				}
//			}
//		}
	}

	private void removeNodes() {
		
		ArrayList<Node> nodesToBeRemoved = new ArrayList<Node>();
		
		for (int nodeIndex = 0; nodeIndex < this.assembler.getModel().getNodesList().size(); 
				nodeIndex++) {
			
			Node node = this.assembler.getModel().getNodesList().get(nodeIndex);
			
			boolean toBeRemoved = true;
			
			//Loop over the elements to check if there is at least one element containing the 
			//current node
			elementsLoop :
			for (Element element : this.assembler.getModel().getElementsList()) {
				for (ElementNode elmNode : element.getIncidence()) {
					if (elmNode.getLabel().equals(node.getLabel())) {
						toBeRemoved = false;
						break elementsLoop;
					}
				}
			}//End loop over the elements
			
			if (toBeRemoved) {
				nodesToBeRemoved.add(node);
			}
			
		}//End loop over the nodes
		
		//Remove the nodes
		for (Node node : nodesToBeRemoved) {
			this.assembler.getModel().getNodesList().remove(node);
		}
		
	}

	private void excavationProcessPreparation() {

		//Initialisation of the load factors
		this.lambdas = new ArrayList<Double>();
		lambdas.add(0.0);
		lambdas.add(0.25);
		lambdas.add(0.5);
		lambdas.add(0.75);
		lambdas.add(1.0);

		/**
		 * fills the HEDS by reading the elements present in assembler
		 */
		for (Element element : this.assembler.getModel().getElementsList()) {
			br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid solid = 
					new br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid(element.getLabel());
			solid.setValue("Degeneration", element.getDegenerations().get(0).getOriginalLabel());
			solid.setValue("Element", element);
			LinkedList<Vertex> elementVerticesList = new LinkedList<>();

			// preenche a lista com as degenerações presentes no modelo
			String did = element.getDegenerations().get(0).getOriginalLabel();
			if (did.contains("ExcavationRegion.")) {
				if (stringCheckerInArrayList(this.excavationDegenerationLabels, did) == false) {
					this.excavationDegenerationLabels.add(did);
				}
			}

			for (ElementNode node : element.getIncidence()) {
				Vertex v = new Vertex();
				v.setId(node.getLabel());
				v.setCoords(node.getCoords());
				if (this.masterHEDS.checkVertexByLabel(v, this.masterHEDS.getVerticesList())) {
					elementVerticesList.add(this.masterHEDS.searchVertexByLabel(
							v, this.masterHEDS.getVerticesList()));
				} else {
					elementVerticesList.add(v);
				}
			}
			this.masterHEDS.fillModelFromAFace(elementVerticesList, element.getLabel(), solid);
			this.masterHEDS.getSolidsList().add(solid);
		}

		this.numberOfExcavationsRegions = TunnelExcavation.quantifyStringsContaining(
				this.excavationDegenerationLabels, "ExcavationRegion.");

		this.mapHEDS = TunnelExcavation.mapHEDSCreator(
				this.excavationDegenerationLabels, this.masterHEDS);

		//Get the load cases of the initial load combination
		ArrayList<LoadCase> initialLoadCases = this.assembler.getModel()
				.getLoadCombinationsList().get(0).getLoadCasesList();
			
		//Set the loading combinations
		for (double lambda : this.lambdas) {
			for (String erl : this.excavationDegenerationLabels) {
				LoadCombination loadCombination = new LoadCombination(); 
				loadCombination.setLabel("LC-" + erl + "-" + lambda);
				
				//Add the initial load cases to the current load combination
				for (LoadCase lc : initialLoadCases) {
					loadCombination.add(lc);
				}
				
				//Add the current load combination to the model
				this.assembler.getModel().add(loadCombination);
			}
		}
	}

	/**
	 * Cria um hashmap contendo uma HEDS para cada String da lista
	 * 
	 * @param ArrayList<String>
	 * @return HashMap <String, HalfEdgeDataStructure>
	 */
	private static HashMap<String, HalfEdgeDataStructure> mapHEDSCreator(ArrayList<String> degenerationLabels, HalfEdgeDataStructure baseHEDS) {
		HashMap<String, HalfEdgeDataStructure> mapHEDS = new HashMap<>();
		HashMap<String, LinkedList<String>> mapDLFacesToRemove = identifyFacesToRemove(baseHEDS, degenerationLabels);
		for (String dl : degenerationLabels) {
			mapHEDS.put(dl, baseHEDS.clone());
			mapHEDS.get(dl).setId(dl);
			for (String faceId : mapDLFacesToRemove.get(dl)) {
				mapHEDS.get(dl).removeFace(faceId);
			}
		}
		// identify outer vertices and outer faces at each one of HEDS
		for (String dl : degenerationLabels) {
			for (Face face : mapHEDS.get(dl).getFacesList()) {
				boolean isOuterFace = false;
				LinkedList<Vertex> outerVertices = new LinkedList<>();
				for (Loop loop : face.getLoopList()) {
					for (HalfEdge halfEdge : loop.getHalfEdgeList()) {
						if (halfEdge.isOuter()) {
							isOuterFace = true;
							if (!outerVertices.contains(halfEdge.getEdge().getVStart())) {
								outerVertices.add(halfEdge.getEdge().getVStart());
							}
							if (!outerVertices.contains(halfEdge.getEdge().getVEnd())) {
								outerVertices.add(halfEdge.getEdge().getVEnd());
							}
						}
					}
				}
				face.setValue("isOuterFace", isOuterFace);
				face.setValue("outerVertices", outerVertices);
			}
		}
		return mapHEDS;
	}

	/**
	 * Identifica as faces para serem removidas de uma HEDS com base na
	 * degeneração
	 * 
	 * @param h
	 * @param dl
	 * @return
	 */
	private static HashMap<String, LinkedList<String>> identifyFacesToRemove(HalfEdgeDataStructure h, ArrayList<String> dl) {
		HashMap<String, LinkedList<String>> facesToRemove = new HashMap<>();
		for (String deg : dl) {
			facesToRemove.put(deg, new LinkedList<String>());
		}
		for (br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid solid : h.getSolidsList()) {
			String solidDL = (String) solid.getValue("Degeneration");
			for (String dlid : dl) {
				if (!solidDL.equals(dlid)) {
					for (Face solidFace : solid.getFacesList()) {
						facesToRemove.get(dlid).add(solidFace.getId());
					}
				}

			}
		}
		return facesToRemove;
	}

	/**
	 * Cria um HashMap realizando o somatório das forças nodas das bordas de
	 * região alocados em vetores Fx,Fy cujas chaves são a identificação do
	 * vértice
	 * 
	 * @param regionHEDS
	 * @param assembler
	 * @return
	 * @throws Exception
	 */
	private static HashMap<String, IVector> nodalBoundaryForces(HalfEdgeDataStructure regionHEDS, Assembler assembler) throws Exception {
		HashMap<String, IVector> nodalForcesSomatory = new HashMap<>();
		for (Face face : regionHEDS.getFacesList()) {
			if ((boolean) face.getValue("isOuterFace") == true) {
				Element element = assembler.getModel().getElement(face.getId());
				HashMap<String, IVector> nodalForces = mapCreatorNodalElementForces(element);
				for (Vertex vertex : extractedOuterVertices(face)) {
					if (nodalForcesSomatory.containsKey(vertex.getId())) {
						nodalForcesSomatory.get(vertex.getId()).add(nodalForces.get(vertex.getId()));
					} else {
						nodalForcesSomatory.put(vertex.getId(), nodalForces.get(vertex.getId()));
					}
				}
			}
		}

		return nodalForcesSomatory;
	}

	@SuppressWarnings("unchecked")
	private static LinkedList<Vertex> extractedOuterVertices(Face face) {
		LinkedList<Vertex> value = (LinkedList<Vertex>) face.getValue("outerVertices");
		return value;
	}

	/**
	 * Cria um hashmap contendo o vetor de forças de um nó do elemento cuja chava
	 * é a identificação do nó
	 * 
	 * @param element
	 * @return
	 * @throws Exception
	 */
	private static HashMap<String, IVector> mapCreatorNodalElementForces(Element element) throws Exception {
		HashMap<String, IVector> nodalForcesMap = new HashMap<String, IVector>();
		IVector f = element.getF();
		ArrayList<ElementNode> nodes = element.getIncidence();
		for (ElementNode node : nodes) {
			int i = nodes.indexOf(node) * 2;
			IVector nf = f.getVector(i, 2);
			nodalForcesMap.put(node.getLabel(), new IVector(nf));
		}
		return nodalForcesMap;
	}

	/**
	 * Contabiliza quantas Strings da lista de caracteres têm determinada
	 * sequência de caracteres
	 * 
	 * @param al
	 * @param st
	 * @return
	 */
	private static int quantifyStringsContaining(ArrayList<String> al, String st) {
		int number = 0;
		for (String s : al) {
			if (s.contains(st)) {
				number++;
			}
		}
		return number;
	}

	/**
	 * Transforma um HashMap de String, IVector em carregamento
	 * 
	 * @param
	 */
	private static FemLoading nodalForcesAsFemLoading(HashMap<String, IVector> nodalBoundaryForces, Assembler as, double scalar) {
		FemLoading load = new FemLoading();
		for (String boundaryVertexLabel : nodalBoundaryForces.keySet()) {
			DoublePointValues dpv = new DoublePointValues();
			double[] bnf = nodalBoundaryForces.get(boundaryVertexLabel).toDoubleArray();
			ArrayList<Double> nf = new ArrayList<>();
			for (int i = 0; i < bnf.length; i++) {
				nf.add(bnf[i] * scalar);
			}
			dpv.setPointValueAsDouble(nf);
			load.setNodalValues(as.getModel().getNode(boundaryVertexLabel), dpv);
		}
		return load;
	}

	private static Loading nodalForcesAsLoading(HashMap<String, IVector> nodalBoundaryForces, Assembler as, double scalar) {
		Loading load = new Loading();
		HashMap<String, DoublePointValues> nfd = new HashMap<>();
		for (String boundaryVertexLabel : nodalBoundaryForces.keySet()) {
			DoublePointValues dpv = new DoublePointValues();
			double[] bnf = nodalBoundaryForces.get(boundaryVertexLabel).toDoubleArray();
			ArrayList<Double> nf = new ArrayList<>();
			for (int i = 0; i < bnf.length; i++) {
				nf.add(bnf[i] * scalar);
			}
			dpv.setPointValueAsDouble(nf);
			nfd.put(as.getModel().getNode(boundaryVertexLabel).getLabel(), dpv);
		}
		load.setNodalLoads(nfd);
		return load;
	}

	/**
	 * Returns false if the proposed id for the vertex is not contained in the
	 * array
	 */
	private static boolean idCheckerInVertexArrayList(LinkedList<Vertex> arrayToAnalyze, String idProposal) {
		int v = 0;
		for (int i = 0; i < arrayToAnalyze.size(); i++) {
			if (arrayToAnalyze.get(i).getId().equals(idProposal)) {
				v = v + 1;
			}
		}
		if (v != 0) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Returns false if the proposed id for the edge is not contained in the
	 * ArrayList<Edge>.
	 */
	private static boolean idCheckerInEdgesArrayList(ArrayList<Edge> arrayToAnalyze, String idProposal) {
		int v = 0;
		for (int i = 0; i < arrayToAnalyze.size(); i++) {
			if (arrayToAnalyze.get(i).getId().equals(idProposal)) {
				v = v + 1;
			}
		}
		if (v != 0) {
			return true;
		} else {
			return false;
		}
	}

	private static boolean stringCheckerInArrayList(ArrayList<String> arrayToAnalyze, String idProposal) {
		int v = 0;
		for (int i = 0; i < arrayToAnalyze.size(); i++) {
			if (arrayToAnalyze.get(i).equals(idProposal)) {
				v = v + 1;
			}
		}
		if (v != 0) {
			return true;
		} else {
			return false;
		}
	}

	private static Vertex setVertex(Vertex v) {
		return v;
	}

	// generates the degeneration labels array
	private static ArrayList<String> degenarationLabelsArray(Assembler assembler) {
		ArrayList<String> arrayToBeFilled = new ArrayList<String>();
		for (Element el : assembler.getModel().getElementsList()) {
			String did = el.getDegenerations().get(0).getOriginalLabel();
			if (stringCheckerInArrayList(arrayToBeFilled, did) == false) {
				arrayToBeFilled.add(did);
			}
		}
		return arrayToBeFilled;
	}

	private void orderVertices(Vertex vI, Vertex vF) {
		if (vI.getCoords().getY() > vF.getCoords().getY()) {
			Vertex jk = vI;
			vI = vF;
			vF = jk;
			jk = null;
		} else if (vI.getCoords().getY() == vF.getCoords().getY()) {
			if (vI.getCoords().getX() > vF.getCoords().getX()) {
				Vertex jk = vI;
				vI = vF;
				vF = jk;
				jk = null;
			}
		}
		vI = setVertex(vI);
		vF = setVertex(vF);
	}

	@Override
	public LoadCombination getLoadCombination() {
		return loadCombination;
	}

	@Override
	public ValueCombination getRestraintCombination() {
		return restraintCombination;
	}

	@Override
	public void setLoadCombination(LoadCombination lc) {
		this.getAssembler().getModel().setCurrentLoadCombination(lc.getLabel());
		this.loadCombination = lc;
	}

	@Override
	public void setRestraintCombination(ValueCombination lc) {
		((GFemModel) this.getAssembler().getModel()).setCurrentRestraintCombination(lc.getLabel());
		this.restraintCombination = lc;
	}

	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Axisymmetric || am instanceof Beam || am instanceof BfsKirchhoffPlate || am instanceof CkzKirchhoffPlate || am instanceof CowperKirchhoffPlate || am instanceof EulerSpaceFrame
				|| am instanceof Grid || am instanceof Heterosis || am instanceof Line1D || am instanceof Line2D || am instanceof Line3D || am instanceof MzcKirchhoffPlate || am instanceof PlaneFrame
				|| am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof ReissnerMindlinPlate
				|| am instanceof Solid || am instanceof SpaceFrame || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame) {
			return true;
		}
		return false;
	}

	@Override
	public void update(Observable o, Object arg) {
		// TODO Auto-generated method stub

	}

	/**
	 * @Override public LoadCombination getLoadCombination() { // TODO
	 *           Auto-generated method stub return null; }
	 * @Override public ValueCombination getRestraintCombination() { // TODO
	 *           Auto-generated method stub return null; }
	 * @Override public void setLoadCombination(LoadCombination loadCombination) {
	 *           // TODO Auto-generated method stub }
	 * @Override public void setRestraintCombination(ValueCombination rc) { //
	 *           TODO Auto-generated method stub }
	 * @Override public boolean isCombinable(AnalysisModel am) { // TODO
	 *           Auto-generated method stub return true; }
	 */
}