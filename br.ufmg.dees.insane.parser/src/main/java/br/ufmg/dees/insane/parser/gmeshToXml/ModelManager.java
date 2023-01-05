package br.ufmg.dees.insane.parser.gmeshToXml;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.Solution.SolutionFactory;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.solveradapter.FemSolverAdapter;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;


public class ModelManager {
	private String geoFilePath;
	private String mshFilePath;
	
	private GmshModel gmshModel;
	private InsaneModel insaneModel;
  private Model model = new FemModel();
  private Solution solution;
  private ArrayList<Degeneration> degenerations;
  private HashMap<Integer, Integer> nodeLabelInInsane = new HashMap<Integer, Integer>();
  private ArrayList<Material> materials;
  private SetUpXMLFile setup;

	public ModelManager(String geoFilePath, SetUpXMLFile setup) {
		this.geoFilePath = geoFilePath;
		this.mshFilePath = geoFilePath.replace(".geo", ".msh");
		insaneModel = new InsaneModel();
		this.setup = setup;
	}
	
	public void createMshFile() {
	    try {
	    	ProcessBuilder processBuilder = new ProcessBuilder();
			processBuilder.command("cmd", "/c", "gmsh \"" + geoFilePath + "\" -2");
			Process process = processBuilder.start();
			process.waitFor();
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
	}

	public void fillGmshModel() {
		try {
			gmshModel = new GmshModel();
			BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(mshFilePath)));
			this.fillGmshPhysicalNames(bufferedReader);
			this.fillGmshEntities(bufferedReader);
			this.fillGmshNodes(bufferedReader);
			this.fillElements(bufferedReader);

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void fillInsaneModel() {
	  this.fillProblemDriver();
	  this.fillGlobalAnalysisModel();
	  this.fillInsaneModelMaterials();
	  this.fillInsaneModelDegeneration();
		this.fillInsaneNodeList();
		this.fillInsaneElementList();
		this.fillInsaneLoadList();
		this.fillIterativeStrategy();
		
	}
	


  private void fillGlobalAnalysisModel() {

    model.setGlobalAnalysisModel(AnalysisModel.createInstance(setup.getGlobalAnalysisModel()));
  }

  /**
	 * Fills the PhysicalName of GmshModel list from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 */
	private void fillGmshPhysicalNames(BufferedReader br) {
		try {

			Reader.findLineThatStartsWith(br, "$PhysicalNames");
			int numPhysicalNames;
			numPhysicalNames = Integer.parseInt(br.readLine());
			for (int i = 0; i < numPhysicalNames; i++) {
				String[] split = br.readLine().split(" ", 3);
				int dimension = Integer.parseInt(split[0]);
				int physicalTag = Integer.parseInt(split[1]);
				String name = split[2].replace("\"", "");
				PhysicalName pn = new PhysicalName(dimension, physicalTag, name);
				gmshModel.setPhysicalNameByTag(physicalTag, pn);
			}

		} catch (NumberFormatException | IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Fills the Entities of GmshModel list from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 */
	private void fillGmshEntities(BufferedReader br) {
		try {

			Reader.findLineThatStartsWith(br, "$Entities");
			String[] split;
			split = br.readLine().split(" ");
			gmshModel.setPoints(new GmshPoint[Integer.parseInt(split[0])]);
			gmshModel.setCurves(new GmshCurve[Integer.parseInt(split[1])]);
			gmshModel.setSurfaces(new GmshSurface[Integer.parseInt(split[2])]);
			gmshModel.setVolumes(new GmshVolume[Integer.parseInt(split[3])]);
			fillGmshPoints(br);
			fillGmshCurves(br);
			fillGmshSurface(br);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Fills the Point list of GmshModel from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 * @throws Exception
	 */
	private void fillGmshPoints(BufferedReader br) {
		try {

			GmshPoint[] gmshPoints = gmshModel.getPoints();
			for (int i = 0; i < gmshPoints.length; i++) {
				String[] split;
				split = br.readLine().split(" ");
				int tag = Integer.parseInt(split[0]);
				double x = Double.parseDouble(split[1]);
				double y = Double.parseDouble(split[2]);
				double z = Double.parseDouble(split[3]);
				PhysicalName[] pn = new PhysicalName[Integer.parseInt(split[4])];
				for (int j = 0; j < pn.length; j++) {
					int physicalTag = Integer.parseInt(split[5 + j]);
					pn[j] = gmshModel.getPhysicalNameByTag(physicalTag);
				}
				GmshPoint p = new GmshPoint(tag, x, y, z, pn);
				gmshPoints[tag - 1] = p;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Fills the Curve list of GmshModel from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 * @throws Exception
	 */
	private void fillGmshCurves(BufferedReader br) {
		try {

			GmshCurve[] gmshCurves = gmshModel.getCurves();
			for (int i = 0; i < gmshCurves.length; i++) {
				String[] split = br.readLine().split(" ");
				int tag = Integer.parseInt(split[0]);
				double minX = Double.parseDouble(split[1]);
				double minY = Double.parseDouble(split[2]);
				double minZ = Double.parseDouble(split[3]);
				double maxX = Double.parseDouble(split[4]);
				double maxY = Double.parseDouble(split[5]);
				double maxZ = Double.parseDouble(split[6]);
				PhysicalName[] pn = new PhysicalName[Integer.parseInt(split[7])];
				for (int j = 0; j < pn.length; j++) {
					int physicalTag = Integer.parseInt(split[8 + j]);
					pn[j] = gmshModel.getPhysicalNameByTag(physicalTag);
				}
				GmshPoint[] p = new GmshPoint[Integer.parseInt(split[8 + pn.length])];
				for (int j = 0; j < p.length; j++) {
					int pointTag = Math.abs(Integer.parseInt(split[9 + pn.length + j]));
					p[j] = gmshModel.getPoint(pointTag - 1);
				}
				GmshCurve c = new GmshCurve(tag, minX, minY, minZ, maxX, maxY, maxZ, p, pn);
				gmshCurves[tag - 1] = c;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Fills the Surface list of GmshModel from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 */
	private void fillGmshSurface(BufferedReader br) {
		try {

			GmshSurface[] gmshSurfs = gmshModel.getSurfaces();
			for (int i = 0; i < gmshSurfs.length; i++) {
				String[] split = br.readLine().split(" ");
				int tag = Integer.parseInt(split[0]);
				double minX = Double.parseDouble(split[1]);
				double minY = Double.parseDouble(split[2]);
				double minZ = Double.parseDouble(split[3]);
				double maxX = Double.parseDouble(split[4]);
				double maxY = Double.parseDouble(split[5]);
				double maxZ = Double.parseDouble(split[6]);
				PhysicalName[] pn = new PhysicalName[Integer.parseInt(split[7])];
				for (int j = 0; j < pn.length; j++) {
					int physicalTag = Integer.parseInt(split[8 + j]);
					pn[j] = gmshModel.getPhysicalNameByTag(physicalTag);
				}
				GmshCurve[] c = new GmshCurve[Integer.parseInt(split[8 + pn.length])];
				for (int j = 0; j < c.length; j++) {
					int curveTag = Math.abs(Integer.parseInt(split[9 + pn.length + j]));
					c[j] = gmshModel.getCurve(curveTag - 1);
				}
				GmshSurface s = new GmshSurface(tag, minX, minY, minZ, maxX, maxY, maxZ, pn, c);
				gmshSurfs[tag - 1] = s;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Fills the Nodes list of GmshModel from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 */
	private void fillGmshNodes(BufferedReader br) {
		try {

			Reader.findLineThatStartsWith(br, "$Nodes");
			String[] split;
			split = br.readLine().split(" ");
			int numEntityBlocks = Integer.parseInt(split[0]);
			int numNodes = Integer.parseInt(split[1]);
			gmshModel.setNodes(new GmshNode[numNodes]);
			// int minNodeTag = Integer.parseInt(split[2]);
			// int maxNodeTag = Integer.parseInt(split[3]);
			for (int i = 0; i < numEntityBlocks; i++) {
				split = br.readLine().split(" ");
				int entityDim = Integer.parseInt(split[0]);
				int entityTag = Integer.parseInt(split[1]);
				Entity entity = gmshModel.getEntity(entityDim, entityTag);
				// int parametric = Integer.parseInt(split[2]);
				int numNodesInBlock = Integer.parseInt(split[3]);
				entity.setNodeList(new GmshNode[numNodesInBlock]);
				int[] nodeTags = new int[numNodesInBlock];
				for (int j = 0; j < numNodesInBlock; j++) {
					nodeTags[j] = Integer.parseInt(br.readLine());
				}
				for (int j = 0; j < numNodesInBlock; j++) {
					split = br.readLine().split(" ");
					double x = Double.parseDouble(split[0]);
					double y = Double.parseDouble(split[1]);
					double z = Double.parseDouble(split[2]);
					GmshNode node = new GmshNode(entity, nodeTags[j], x, y, z);
					entity.setNode(j, node);
					gmshModel.setNode(nodeTags[j] - 1, node);
				}
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Fills the Elements from msh file.
	 * 
	 * @param br The buffered reader of the msh file.
	 */
	private void fillElements(BufferedReader br) {
		try {

			Reader.findLineThatStartsWith(br, "$Elements");
			
			String[] split = br.readLine().split(" ");
			
			int numEntityBlocks = Integer.parseInt(split[0]);
			int numElements = Integer.parseInt(split[1]);
			
			gmshModel.setElements(new GmshElement[numElements]);
			
			// int minElementTag = Integer.parseInt(split[2]);
			// int maxElementTag = Integer.parseInt(split[3]);
			for (int i = 0; i < numEntityBlocks; i++) {
			  
				split = br.readLine().split(" ");
				int entityDim = Integer.parseInt(split[0]);
				int entityTag = Integer.parseInt(split[1]);
				Entity entity = gmshModel.getEntity(entityDim, entityTag);
				ElementType elmType = ElementType.BY_TAG.get(Integer.parseInt(split[2]));
				entity.setElementType(elmType);
				int numElementsInBlock = Integer.parseInt(split[3]);
				entity.setElementList(new GmshElement[numElementsInBlock]);
				for (int j = 0; j < numElementsInBlock; j++) {
					split = br.readLine().split(" ");
					int elmTag = Integer.parseInt(split[0]);
					GmshElement elm = new GmshElement(elmTag, elmType.getNumberOfNodes());
					for (int k = 0; k < elmType.getNumberOfNodes(); k++) {
						int nodeTag = Integer.parseInt(split[k + 1]);
						GmshNode node = gmshModel.getNode(nodeTag - 1);
						elm.setNode(k, node);
					}
					elm.setEntity(entity);
					entity.setElement(j, elm);
					gmshModel.setElement(elmTag - 1, elm);
				}
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void fillInsaneNodeList() {
		try {

			GmshNode[] gmshNodes = gmshModel.getNodes();
			int nodeLabel = 1;
			for (int i = 0; i < gmshNodes.length; i++) {
				
			  GmshNode gmshNode = gmshNodes[i];
				model.add(getInsaneNode(nodeLabel, gmshNode));
				fillNodesMap(nodeLabel, gmshNode.getTag());
				nodeLabel += 1;
				
				// Apagar		 		
				// InsaneNode node = new InsaneNode(nodeLabel, gmshNode, insaneModel.getAnalysisModel());
				// insaneModel.getNodeList().add(node);
				// insaneModel.getInsaneNodeList().add(node.getNode());
				// model.add(node.getNode());
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	private Node getInsaneNode(int label, GmshNode gmshNode) throws Exception {
	  
	  Node node = new Node();  
    node.setLabel(Integer.toString(label));
    
    IPoint3d coord = new IPoint3d();
    coord.setX(gmshNode.getX());
    coord.setY(gmshNode.getY());
    coord.setZ(gmshNode.getZ());
    node.setPoint(coord);
           
    // Restrições Nodais
    String text = getNodeRestraints(gmshNode);
    
    BooleanPointValues bpv = new BooleanPointValues();
    StringTokenizer stk = new StringTokenizer(text, " ");
    
    int cont = stk.countTokens();
    for (int i = 0; i < cont; i++) {
      if (stk.nextToken().toLowerCase().equals("true")) {
        bpv.addPointValue(true);
      } else {
        bpv.addPointValue(false);
      }
    }
    
    node.setNodeValues(Node.RESTRAINTS, bpv);
    
    text = getNodeMasterDofs(gmshNode);
    
    if (!(text == null)) {

      StringPointValues spv = new StringPointValues();
      stk = new StringTokenizer(text, " ");
      cont = stk.countTokens();
      String tokenValue;
      for (int i = 0; i < cont; i++) {
        tokenValue = stk.nextToken();
        spv.addPointValue(tokenValue);
      }
      node.setNodeValues(Node.MASTER_SLAVE_DOF, spv);
    } // end of Read "<MasterDOFs ...>"
	  

	    int DOFLabels = 1;
	    
	    text = "Dx Dy PF";
	    StringPointValues spv = new StringPointValues();
	    stk = new StringTokenizer(text, " ");
	    
	    cont = stk.countTokens();
	    for (int i = 0; i < cont; i++) {
	      String s = stk.nextToken();
	      spv.addPointValue(s);
	    }
	    node.setNodeValues(Node.DOF_LABELS, spv);
	  
    return node;
	  
	}
	
	 private String getNodeRestraints(GmshNode gmshNode) throws Exception {
	   
	    PhysicalName[] pnList = gmshNode.getEntity().getPhysicalNames();
	    String restraints="";
	    
	    boolean find = false;
	    
	    for(int i = 0; i < pnList.length; i++) {
	      
	      String restraint = pnList[i].getName();
	      
	      if(restraint.startsWith(Dictionary.RESTRAINTS) && !find) {
	        find = true;
	        int initialIndex = restraint.indexOf(":");
	        restraint = restraint.substring(initialIndex + 1).trim();
	        restraints = restraint;
	      } else if (restraint.startsWith(Dictionary.RESTRAINTS) && find) {
	        throw new Exception();
	      }
	    }
	    if(!find) {
	      restraints = "false false false";
	    }
	    return restraints; 
	  }
	 
	  private String getNodeMasterDofs(GmshNode gmshNode) throws Exception {
	    
	    PhysicalName[] pnList = gmshNode.getEntity().getPhysicalNames();
	    String mDofs  = null;
	    
	    boolean find = false;
	    
	    for(int i = 0; i < pnList.length; i++) {
	      
	      String masterDofs = pnList[i].getName();
	      if(masterDofs.startsWith(Dictionary.MASTER_DOFS) && !find) {
	        find = true;
	        int initialIndex = masterDofs.indexOf(":");
	        masterDofs = masterDofs.substring(initialIndex + 1).trim();
	        mDofs = masterDofs;
	      } else if (masterDofs.startsWith(Dictionary.MASTER_DOFS) && find) {
	        throw new Exception();
	      }
	    }
	    return mDofs;
	  }
	
	 private void fillInsaneElementList() {
	   
	    try {

	      GmshElement[] gmshElms = gmshModel.getElements();
	      int cont = 1;
	      
	      for (int i = 0; i < gmshElms.length; i++) {
	        
	        GmshElement gmshElm = gmshElms[i];
	        
	        if (!gmshElm.getEntity().getElementType().getInsaneElement().isEmpty()) {
	                 
	          Element el = getInsaneElement(Integer.toString(cont), gmshElm);
	          model.add(el);
	          cont+=1;
	          
	        }
	      }

	    } catch (Exception e) {
	      e.printStackTrace();
	    }
	  }

	private Element getInsaneElement(String label, GmshElement gmshElm) throws Exception {
	  
	  ConstitutiveModel cm;
	  Element el = Element.createInstance("ParametricElement.Triangular");
	  Shape shp;
	  
	  String anlModel =setup.getAnalysisModel();
	  String shapeId = "T3";
	  
    if (model.getShape(shapeId) == null) {
      shp = Shape.createInstance(shapeId);
      model.add(shp);
    }
    
    el.setLabel(label);
    el.setShape(model.getShape(shapeId));
    el.setMyProblemDriver(model.getProblemDriver());
    el.setAnalysisModel(model.getGlobalAnalysisModel());
    
    cm = model.getConstitutiveModel(setup.getConstitutiveModel());
    
    if (cm != null) {
      el.setConstitutiveModel(cm);
    } else {
      cm = ConstitutiveModel.createInstance(setup.getConstitutiveModel(), anlModel);
      model.add(cm);
      el.setConstitutiveModel(cm);
    }
    
    setElementIntegrationOrder(el, gmshElm);
    setElementIncidence(el, gmshElm);
    setElementDegeneration(el, gmshElm);
    
	  return el;
	}
	
	
	private void setElementIntegrationOrder(Element el, GmshElement gmshElement) {
	  
	  String text  = gmshElement.getEntity().getElementType().getIntegrationOrder();
    StringTokenizer stk = new StringTokenizer(text, " ");
    int[] io = new int[stk.countTokens()];
    int i = 0;
    while (stk.hasMoreTokens()) {
      io[i] = Integer.parseInt(stk.nextToken());
      i++;
    }
    ((ParametricElement) el).setIntegrationOrder(io);
	}
	
	
	private void setElementIncidence(Element el, GmshElement gmshElement) {
	  
		GmshNode[] gmshIncidence = gmshElement.getNodes();
		
		for (int i = 0; i < gmshIncidence.length; i++) {
			int gmshIncidenceTag = gmshIncidence[i].getTag();
			el.addNode(model.getNode(Integer.toString(getInsaneNodeLabel(gmshIncidenceTag))));
		}
	}
	
	private void setElementDegeneration(Element el, GmshElement gmshElement) throws Exception {
	  
    String degeneration = "";
    
    PhysicalName[] pnList = gmshElement.getEntity().getPhysicalNames();
    boolean find = false;
    for(int i = 0; i < pnList.length; i++) {
      degeneration = pnList[i].getName();
      if(degeneration.startsWith(Dictionary.DEGENERATION) && !find) {
        find = true;
        int initialIndex = degeneration.indexOf(":");
        degeneration = degeneration.substring(initialIndex + 1).trim();  
        el.addDegeneration(model.getDegeneration(degeneration));
      } else if (degeneration.startsWith(Dictionary.DEGENERATION) && find) {
        throw new Exception();
      }
    }
	}
	 private void fillProblemDriver() {
	    // TODO Auto-generated method stub
	    model.setProblemDriver(ProblemDriver.createInstance(setup.getProblemDriver()));
	  }
	 
	private void fillInsaneLoadList() {
	  
		GmshPoint[] pointList = gmshModel.getPoints();
		FemLoading load;
    Node node;
    Element elm;
    LoadCombination loadComb;
    ScalarFunction scalarFunction;
    LoadCase loadCas;
    PointLoad ptLoad;
    ElementLoad elmLoad;

		for (int i = 0; i < pointList.length; i++) {
		  
			GmshPoint point = pointList[i];
			PhysicalName[] pn = point.getPhysicalNames();
			
			for (int j = 0; j < pn.length; j++) {
			  
				String name = pn[j].getName();
				boolean find = false;
				
				if(name.startsWith(Dictionary.NODE_LOAD) && !find) {
				  
          int initialIndex = name.indexOf(":");
          String loadG = name.substring(initialIndex + 1).trim();
				  int insaneNodeLabel = this.getInsaneNodeLabel(point.getTag());
					find = true;
					load = new FemLoading();
					load.setLabel("Loanding1");
					node = model.getNode(Integer.toString(insaneNodeLabel));
					
          StringTokenizer stk = new StringTokenizer(loadG, " ");
          DoublePointValues dpv = new DoublePointValues();
          int cont = stk.countTokens();
          for (int k = 0; k < cont; k++) {
            dpv.addPointValue(Double.parseDouble(stk.nextToken()));
          }
					
					load.setNodalValues(node, dpv);
					model.add(load);
				}
			}
		}
		
		scalarFunction = new ConstantFunction();
		scalarFunction.setLabel("Function-1.0");
		scalarFunction.setAmplitude(1.0);
		model.add(scalarFunction);
		
		loadComb = new LoadCombination();
		loadComb.setLabel("LoadCombination1");
		loadCas = new LoadCase();
		loadCas.setLabel("Loanding1");
    loadCas.setIsIncremental(true);
    loadCas.setScalarFunction(model.getScalarFunction("Function-1.0"));
    loadComb.add(loadCas);
    model.add(loadComb);
		
	}
	
	private void fillIterativeStrategy() {
	  
	  GmshPoint[] pointList = gmshModel.getPoints();
    Step step;
    IterativeStrategy is;
    int insaneNodeLabel=1;
    double loadFactor=1;
    int directionControl=1;
    // Encontrando o nó de controle
    for (int i = 0; i < pointList.length; i++) {
      
      GmshPoint point = pointList[i];
      PhysicalName[] pn = point.getPhysicalNames();
      
      for (int j = 0; j < pn.length; j++) {
        
        String name = pn[j].getName();
        boolean find = false;
        if(name.startsWith(Dictionary.NODE_CONTROL) && !find) {
          
          find = true;
          int initialIndex = name.indexOf(":");
          String values = name.substring(initialIndex + 1).trim();
          String split[] = values.split(" ");
          
          insaneNodeLabel = this.getInsaneNodeLabel(point.getTag());
          loadFactor = Double.parseDouble(split[1]);
          
          if (split[0].equals("x")) {
            directionControl=1;
          } else {
            directionControl=2;
          }
            
        }
      }
    }
         
   // Definindo o Solucionador
   try {
     
     solution = SolutionFactory.createInstance(setup.getSolution());
    
    // Configurando número de passos
    ((EquilibriumPath) solution).setNumMaxSteps(setup.getNumMaxSteps());
    
    // Configurando o tipo de solver
    SolverType solverType = Solver.getSolverType(setup.getSolverType());
    solution.setSolverType(solverType);
    
    // Configurando o "Step"
    step = new PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver();
    step.setSolverAdapter(new FemSolverAdapter());
    step.setNumMaxIterations(setup.getNumMaxIterations());
    step.setTolerance(setup.getGlobalTolerance());
    step.setConvType(Byte.parseByte(Integer.toString(setup.getIntConvergenceType())));
    step.setEquilibriumType(Byte.parseByte(Integer.toString(setup.getEquilibriumType())));
    ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).setGlobalTolerance(setup.getGlobalTolerance());
    ((StaticEquilibriumPath) solution).setStep(step);
    
    // Iterative Strategy
    is = new DisplacementControl();
    ((DisplacementControl) is).setNodeControl(Integer.toString(insaneNodeLabel));
    ((DisplacementControl) is).setDirectionControl(directionControl);
    is.setLoadFactor(loadFactor);
    IterativeStrategy[] isVector = {is};
    ((StaticEquilibriumPath) solution).setIterativeStrategy(isVector);

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
	}

	private void fillNodesMap(int insaneLabel, int gmshTag) {
		this.nodeLabelInInsane.put(gmshTag, insaneLabel);
	}

	private int getInsaneNodeLabel(int gmshLabel) {
		return this.nodeLabelInInsane.get(gmshLabel);
	}

	public Model getInsaneModel() {
		return model;
	}

	public String getGeoFilePath() {
		return geoFilePath;
	}

	
	public String getMshFilePath() {
		return mshFilePath;
	}

	public GmshModel getGmshModel() {
		return gmshModel;
	}
	
	public void setInsaneDegenerationList(ArrayList<Degeneration> degenerations) {
	  this.degenerations = degenerations;
  }

  public void fillInsaneModelDegeneration() {
    for (Degeneration degeneration : degenerations) {
      model.add(degeneration);
    }
  }
  
  public void fillInsaneModelMaterials() {
    for (Material material : materials) {
      model.add(material);
    }
  }

  public void setInsaneMaterialList(ArrayList<Material> materials) {
    this.materials = materials;
  }

  /**
   * @return the materials
   */
  public ArrayList<Material> getMaterials() {
    return materials;
  }
	
  //Return the Solution 
  public Solution getSolution() {
    return solution;
  }
    
 
}
