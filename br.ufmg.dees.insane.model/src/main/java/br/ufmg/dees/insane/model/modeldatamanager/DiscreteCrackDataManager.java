package br.ufmg.dees.insane.model.modeldatamanager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.DiscreteCrack;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.UnidimensionalCohesiveElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/** This class is responsible for the inclusion of discrete cracks into a mesh 
 * @author livia
 * @since 05/04/2023
 */
public class DiscreteCrackDataManager extends ModelDataManager implements Cloneable {

	 /**
	   * 
	   */
	  private static final long serialVersionUID = 1L;

	  private ArrayList<UnidimensionalCohesiveElement> elementList = new ArrayList<UnidimensionalCohesiveElement>();
	  private ArrayList<Element> elementErosionVerificationList = new ArrayList<Element>();

	  private int nodalCont = 0;
	  private int elementCont = 0;
	  //Esta lista contem os nos da ponta da trinca. Pode abranger multiplas fretes de trinca
	  private ArrayList<Node> crackNodes = new ArrayList<Node>();
	  private ArrayList<ElementNode> newNodes = new ArrayList<ElementNode>();

	  //A lista crackNodesPath é para as isofaixas. A lista inclui os nós originais e as copias
	  private ArrayList<Node> crackNodesPath = new ArrayList<Node>();
	  //A lista crackPath é para a trajetoria da trinca. A lista inclui somente os nós originais
	  private ArrayList<Node> crackPath = new ArrayList<Node>();

	  private ArrayList<Node> newNodelsList = new ArrayList<Node>();

	  private ArrayList<ElementNode> secondDuplicationList = new ArrayList<ElementNode>();

	  private boolean singleCrack = true;

	  private ElementNode maxDmgElmNode;
	  
	  private ElementNode maxPfElmNode;


	  private ArrayList<String> nucleationNode;

	  private ArrayList<Element> nodalCloudRedefinition = new ArrayList<Element>();
	  private ArrayList<Element> nodalNewCloudRedefinition = new ArrayList<Element>();

	  private IMatrix transformation;

	  private double[] referenceAngle = { 90.0 };
	  private boolean[] first = { true }; // variavel de controle para inicializacao do referenceAngle

	  private Node[] previousCrackTipsNodes;
	  private Node[] currentCrackTipsNodes;
	  private Node[] nextCrackTipsNodes;
	  
	  private boolean singleCrackBegin = false;
	  
	  /**
	   * This boolean reports whether a node is restricted or not.
	   */
	    boolean restrainedNode = false;
	  
	  /**
	   * The constructor of this class.
	   */
	  public DiscreteCrackDataManager() {

	  }

	  /** Constructor of this class
	   * @param model 
	   */
	  public DiscreteCrackDataManager(Model model) {
	    this.setModel(model);
	  }

	  
	@Override
	public void init() {
	    this.nucleationNode = ((DiscreteCrack) this.getModel()).getNucleationNode();
	    
	    nodalCont = this.getModel().getNodesList().size();
	    elementCont = this.getModel().getElementsList().size();

	    previousCrackTipsNodes = new Node[nucleationNode.size()];
	    currentCrackTipsNodes = new Node[nucleationNode.size()];
	    nextCrackTipsNodes = new Node[nucleationNode.size()];

	    referenceAngle = new double[nucleationNode.size()];
	    first = new boolean[nucleationNode.size()];
	    for (int i = 0; i < first.length; i++) {
	      first[i] = true;
	    }
		
	}
	
  public void compute() throws Exception {
    if (singleCrack) {
      // verificacao com 1 frente de trinca
      crackNodes = new ArrayList();
      boolean isCracked = this.nucleation();
      if (isCracked) {
        this.nodalDuplicationA(crackNodes); // single crack
      }
    }

  }
	  
	  
	  public boolean nucleation() throws Exception {
		  boolean isCrack = false;
		  if(((DiscreteCrack) this.getModel()).getNucleationCriteria() == 1) {
			  isCrack = this.nucleationByDamage();
		  } else if(((DiscreteCrack) this.getModel()).getNucleationCriteria() == 2) {
			  isCrack = this.nucleationByPhaseField();
		  }
		  return isCrack;
	  }
	  /**
	   * This method check if the observed nodes is cracked and in case of crack add the cracked node in the crackNodesList
	   * 
	   * @return
	 * @throws Exception 
	   */
    public boolean nucleationByDamage() throws CloneNotSupportedException {
      boolean isCrack = false;
      // if the nucleation node is not informed, we analyze all the node list
      if (((DiscreteCrack) this.getModel()).getNucleationNode().isEmpty()) {
        ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
        while (nodeList.hasNext()) {
          // current node
          Node referenceNode = nodeList.next();
          // Verifying if the node is restrained or not
          this.checkingRestraints(referenceNode);
          // the single crack begin or not
          if (this.isSingleCrackBegin()) {
            break;
          }
          // if the current node is not restrained
          if (this.isRestrainedNode() == false) {
            // Evaluating the duplication process
            @SuppressWarnings("unchecked")
            ArrayList<Element> nodalCloud = (ArrayList<Element>) referenceNode.getNodeValues().get(Node.ELEMENTS_CLOUD);
            for (int i = 0; i < nodalCloud.size(); i++) {
              Element e = nodalCloud.get(i);
              ElementNode elmNode = e.getNode(referenceNode.getLabel());
              if (elmNode != null) {
                PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
                // updating the nodal degeneration
                dg.update();
                // boolean crack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.IS_CRACK); //livia test
                boolean crack = false;
                double damage = (Double) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
                double crackLimitValue = ((DiscreteCrack) this.getModel()).getCrackLimitValue();
                if (damage >= crackLimitValue) {
                  crack = true;
                }
                if (crack) {
                  ((DiscreteCrack) this.getModel()).getNucleationNode().add(referenceNode.getLabel());
                  this.setSingleCrackBegin(crack);
                  if (!crackNodes.contains(referenceNode)) {
                    this.crackNodes.add(referenceNode);
                  }
                }
              }
            }
          }
        }

        previousCrackTipsNodes = new Node[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
        currentCrackTipsNodes = new Node[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
        nextCrackTipsNodes = new Node[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
        referenceAngle = new double[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
        first = new boolean[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
	    for (int i = 0; i < first.length; i++) {
		      first[i] = true;
		    }
        
	  	      
		    } else {
		    for (int k = 0; k < ((DiscreteCrack) this.getModel()).getNucleationNode().size(); k++) {
			      Node node = this.getModel().getNode(((DiscreteCrack) this.getModel()).getNucleationNode().get(k));
			      String nucleationNodeLabel = ((DiscreteCrack) this.getModel()).getNucleationNode().get(k);
			      @SuppressWarnings("unchecked")
			      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
			      for (int i = 0; i < nodalCloud.size(); i++) {
			        Element e = nodalCloud.get(i);
			        ElementNode elmNode = e.getNode(nucleationNodeLabel);
			        if (elmNode != null) {
			          PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
			          //boolean crack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.IS_CRACK);
			          boolean crack = false;
			          double damage = (Double) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
			          double crackLimitValue = ((DiscreteCrack) this.getModel()).getCrackLimitValue();
			          if (damage >= crackLimitValue) {
			        	  crack = true;
			          }
			          if (crack) {
			            if (!crackNodes.contains(node)) {
			              this.crackNodes.add(node);
			            }
			          }
			        }
			      }
			    }
		    }
	    

	    // for (int k = 0; k < secondDuplicationList.size(); k++) {
	    // Node node = secondDuplicationList.get(k);
	    // String nucleationNodeLabel = node.getLabel();
	    // @SuppressWarnings("unchecked")
	    // ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	    // for (int i = 0; i < nodalCloud.size(); i++) {
	    // Element e = nodalCloud.get(i);
	    // ElementNode elmNode = e.getNode(nucleationNodeLabel);
	    // if (elmNode != null) {
	    // PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	    // boolean crack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SECOND_DUPLICATION);
	    // if (crack) {
	    // if (!crackNodes.contains(node)) {
	    // crackNodes.add(node);
	    // node.getNodeValues().put("Duplicated2", false);
	    // }
	    // }
	    // }
	    // }
	    // }

	    if (!crackNodes.isEmpty()) {
	      isCrack = true;
	    }
	    return isCrack;
	  }
	  
	  
	  /**
	   * This method check if the observed nodes is cracked and in case of crack add the cracked node in the crackNodesList
	   * 
	   * @return
	 * @throws Exception 
	   */
	  public boolean nucleationByPhaseField() throws Exception {
	    boolean isCrack = false;
	    /*for (int k = 0; k < nucleationNode.size(); k++) {
	      Node node = this.getModel().getNode(nucleationNode.get(k));
	      String nucleationNodeLabel = nucleationNode.get(k);*/

	    if (((DiscreteCrack) this.getModel()).getNucleationNode().isEmpty()) {
  	      ListIterator<Node> nodeList = this.getModel().getNodesList().listIterator();
  	      while (nodeList.hasNext()) {
  	        //current node
  	        Node referenceNode = nodeList.next();
  	        //Verifying if the node is restrained or not
  	        this.checkingRestraints(referenceNode);
  	        if(this.isSingleCrackBegin()) {
  	          break;
  	        }
  	        if(this.isRestrainedNode() == false) {
  	          //Evaluating the duplication process  
  		        double phaseField = referenceNode.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0); 
  		        double crackLimitValue = ((DiscreteCrack) this.getModel()).getCrackLimitValue();
  		        boolean crack = false;
  		        if (phaseField >= crackLimitValue) {
  		        	crack = true;
  		        	((DiscreteCrack) this.getModel()).getNucleationNode().add(referenceNode.getLabel());
  		        	previousCrackTipsNodes = new Node[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
  		        	currentCrackTipsNodes = new Node[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
  		        	nextCrackTipsNodes = new Node[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
  		        	referenceAngle = new double[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
  		        	first = new boolean[((DiscreteCrack) this.getModel()).getNucleationNode().size()];
  		  	    for (int i = 0; i < first.length; i++) {
  			      first[i] = true;
  			    }
  		        	this.setSingleCrackBegin(crack);
  		        }
  		          if (crack) {
  		            if (!crackNodes.contains(referenceNode)) {
  		              this.crackNodes.add(referenceNode);
  		            }
  		          }
  	        }
  	      }
	    } else {
	    for (int k = 0; k < ((DiscreteCrack) this.getModel()).getNucleationNode().size(); k++) {
	      Node node = this.getModel().getNode(((DiscreteCrack) this.getModel()).getNucleationNode().get(k));
	      String nucleationNodeLabel = ((DiscreteCrack) this.getModel()).getNucleationNode().get(k);
	      @SuppressWarnings("unchecked")
	      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	      for (int i = 0; i < nodalCloud.size(); i++) {
	        Element e = nodalCloud.get(i);
	        ElementNode elmNode = e.getNode(nucleationNodeLabel);
	        if (elmNode != null) {
	        double phaseField = (Double) elmNode.getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0); 
	        double crackLimitValue = ((DiscreteCrack) this.getModel()).getCrackLimitValue();
	        boolean crack = false;
	        if (phaseField >= crackLimitValue) {
	        	crack = true;
	        }
	          if (crack) {
	            if (!crackNodes.contains(node)) {
	              this.crackNodes.add(node);
	            }
	          }
	        }
	      }
	    }
	    }
	    if (!crackNodes.isEmpty()) {
	      isCrack = true;
	    }
	    return isCrack;
	  }

	  @SuppressWarnings("unchecked")
	  public void nodalDuplicationA(ArrayList<Node> crackNodes) throws Exception {
	    // Percorre a lista de nos trincados (crackNodes)
	    Iterator<Node> iterator = crackNodes.iterator();
	    int aux_cont = 0;
	    while (iterator.hasNext()) {
	      Node node = iterator.next();
	      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	      ElementNode newElmNode = null;
	      ElementNode originalElmNode = null;
	      // buscando na nuvem do no o ElementNode que sera duplicado
	      Iterator<Element> it = nodalCloud.iterator();
	      while (it.hasNext()) {
	        Element element = it.next();
	         //setting the current element in a list which contains all the elements with duplicate nodes
	         if(((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().contains(element) == false) {
	        	((DiscreteCrack) this.getModel()).getWithDuplicateNodeElementList().add(element);
	         }   
	        originalElmNode = element.getNode(node.getLabel());
	        // Duplicando o no
	        if (originalElmNode != null && originalElmNode.getNode().getLabel().equals(node.getLabel())) {
	          if (!node.nodeValuesContainsKey("Duplicated") || !(boolean) node.getNodeValues().get("Duplicated")) {
	            nodalCont += 1;
	            String newlabel = String.valueOf(nodalCont);
	            newElmNode = nodalCopy(originalElmNode, newlabel);
	            addNewNodeInModel(newElmNode.getNode());
	            
	            originalElmNode.getNode().getNodeValues().put(Node.CRACK_PATH, 1.0);
	            newElmNode.getNode().getNodeValues().put(Node.CRACK_PATH, 1.0);

	            newElmNode.getNode().getNodeValues().put("Duplicated", true);
	            originalElmNode.getNode().getNodeValues().put("Duplicated", true);

	            if (newElmNode != null) {
	              currentCrackTipsNodes[aux_cont] = originalElmNode;
	              nextNodeDuplicate(newElmNode, originalElmNode, aux_cont);
	            }
//
//	            if (!secondDuplicationList.contains(newElmNode)) {
//	              secondDuplicationList.add(originalElmNode);
//	              secondDuplicationList.add(newElmNode);
//	            }
//
//	            // Inserindo elementos coesivos
//	            if (cohesion) {
//	              elementCont += 1;
//	              int nlabelCohesiveElm = elementCont;
//	              String labelCohesiveElm = String.valueOf(nlabelCohesiveElm);
//	              insertCohesiveElm(newElmNode, originalElmNode, labelCohesiveElm);
//	            }
	            crackPath.add(originalElmNode.getNode());
	            crackNodesPath.add(originalElmNode.getNode());
	            crackNodesPath.add(newElmNode.getNode());
	          } 
//	          else if (node.nodeValuesContainsKey("Duplicated2") && !(boolean) node.getNodeValues().get("Duplicated2")) {
//	            nodalCont += 1;
//	            String newlabel = String.valueOf(nodalCont);
//	            newElmNode = nodalCopy(originalElmNode, newlabel);
//	            addNewNodeInModel(newElmNode.getNode());
//
//	            newElmNode.getNode().getNodeValues().put("Duplicated", true);
//	            originalElmNode.getNode().getNodeValues().put("Duplicated", true);
//	          }
	        }

	        if (newElmNode != null) {
//	          if (!node.nodeValuesContainsKey("Duplicated2")) {
	            incidenceRedefinition(element, newElmNode, originalElmNode, this.previousCrackTipsNodes[aux_cont], this.currentCrackTipsNodes[aux_cont], this.nextCrackTipsNodes[aux_cont]);
//	          }
//	          else {
//	            incidenceRedefinition2(element, newElmNode, originalElmNode, aux_cont);
//	          }
	        }

//	        // adicionando o elemento para a lista de verifica��o da eros�o
//	        if (!elementErosionVerificationList.contains(element)) {
//	          elementErosionVerificationList.add(element);
//	        }
	      }

	      this.previousCrackTipsNodes[aux_cont] = originalElmNode;
	      this.currentCrackTipsNodes[aux_cont] = this.nextCrackTipsNodes[aux_cont];

	      if (newElmNode != null) {
	      // redefinicao das nuvens
		  this.boundaryElementsEvaluation(originalElmNode, newElmNode);
		  if(this.getIncidenceNodes(nodalCloudRedefinition.get(0)).contains(node)) {
			  node.setNodeValues(Node.ELEMENTS_CLOUD, nodalCloudRedefinition);  
			  newElmNode.getNode().setNodeValues(Node.ELEMENTS_CLOUD, nodalNewCloudRedefinition);    
		  } else if (this.getIncidenceNodes(nodalNewCloudRedefinition.get(0)).contains(node)) {
			  newElmNode.getNode().setNodeValues(Node.ELEMENTS_CLOUD, nodalCloudRedefinition);  
			  node.setNodeValues(Node.ELEMENTS_CLOUD, nodalNewCloudRedefinition);  
		  }
		  
		  
	      cloudRedefinition(nodalCloudRedefinition, node); //avaliar esse método
	      cloudRedefinition(nodalNewCloudRedefinition, newElmNode.getNode());//avaliar esse método
	      }
	      
	      nodalCloudRedefinition = new ArrayList<Element>();
	      nodalNewCloudRedefinition = new ArrayList<Element>();

	      aux_cont += 1;
	    }
//	    nodesListRedefinition();
	  }
	  
//	  public void secondDuplication(ArrayList<Node> crackNodes) throws Exception {//rebatizar
//		  ElementNode original = this.getSecondDuplicationList().get(0); //isso deve ser alterado para casos com mais de uma trinca
//		  ElementNode copy = this.getSecondDuplicationList().get(1); //isso deve ser alterado para casos com mais de uma trinca
//		  int aux = 0;
//		  @SuppressWarnings("unchecked")
//		ArrayList<Element> originalElmList = (ArrayList<Element>) original.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);
//		  @SuppressWarnings("unchecked")
//		ArrayList<Element> copyElmList = (ArrayList<Element>) copy.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);
//		  Node commonNode = null;
//		  for(int i = 0; i < originalElmList.size(); i++) {
//			  Element originalCurrentElm = originalElmList.get(i);
//			  ArrayList<ElementNode> originalIncidence = originalCurrentElm.getIncidence();
//			  for(int j = 0; j < copyElmList.size(); j++) {
//				  Element copyCurrentElm = copyElmList.get(j);
//				  ArrayList<ElementNode> copyIncidence = copyCurrentElm.getIncidence();
//				  aux = 0;
//				  for(int k = 0; k < originalIncidence.size(); k++) {
//					  ElementNode currenteOriginalIncidenceNode = originalIncidence.get(k);
//					  for(int l = 0; l < copyIncidence.size(); l++) {
//						  ElementNode currentCopyIncidenceNode = copyIncidence.get(l);
//						  if(currenteOriginalIncidenceNode.getNode() == currentCopyIncidenceNode.getNode()) {
//							  aux = aux + 1;
//							  commonNode = currenteOriginalIncidenceNode.getNode();
//						  }
//					  }
//				  }
//				  // if there is only one node in common between one element from the original node incidence
//				  //and one element from the new node incidence and this node is not the next node, it must soffer duplication
//				  if (aux == 1 && commonNode != nextCrackTipsNodes[0]) {  //isso deve ser alterado para casos com mais de uma trinca
//					  ArrayList<Node> commonNodeArray = new ArrayList<Node>();
//					  commonNodeArray.add(commonNode);
//					  this.secondNodalDuplication(commonNodeArray, crackNodes);
//				  }
//			  }
//		  } 
//	  }
//	  
//	  @SuppressWarnings("unchecked")
//	public void secondNodalDuplication (ArrayList<Node> commonNodeArray, ArrayList<Node> crackNodes) throws Exception {//rebatizar
//		    // Percorre a lista de n�s trincados (crackNodes)
//		    Iterator<Node> iterator = commonNodeArray.iterator();
//		    int aux_cont = 0;
//		    while (iterator.hasNext()) {
//		      Node node = iterator.next();
//		      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//		      ElementNode newElmNode = null;
//		      ElementNode originalElmNode = null;
//		      // buscando na nuvem do n� o ElementNode que ser� duplicado
//		      Iterator<Element> it = nodalCloud.iterator();
//		      while (it.hasNext()) {
//		        Element element = it.next();
//		        originalElmNode = element.getNode(node.getLabel());
//		        // Duplicando o n�
//		        if (originalElmNode != null && originalElmNode.getNode().getLabel().equals(node.getLabel())) {
//		          if (!node.nodeValuesContainsKey("Duplicated") || !(boolean) node.getNodeValues().get("Duplicated")) {
//		            nodalCont += 1;
//		            String newlabel = String.valueOf(nodalCont);
//		            newElmNode = nodalCopy(originalElmNode, newlabel);
//		            addNewNodeInModel(newElmNode.getNode());
//
//		            newElmNode.getNode().getNodeValues().put("Duplicated", true);
//		            originalElmNode.getNode().getNodeValues().put("Duplicated", true);
//		            
//		            if (newElmNode != null) {
//			              this.informedNextNodeDuplicate(crackNodes.get(aux_cont), commonNodeArray.get(aux_cont));
//			            }
//
//		            crackPath.add(originalElmNode.getNode());
//		            crackNodesPath.add(originalElmNode.getNode());
//		            crackNodesPath.add(newElmNode.getNode());
//		          }
//		        }
//		        
//		        if (newElmNode != null) {
//			          if (!node.nodeValuesContainsKey("Duplicated2")) {
//			        	  Node testNode = null;
//			            incidenceRedefinition(element, newElmNode, originalElmNode, testNode, originalElmNode, crackNodes.get(aux_cont));
//			          } else {
//			            incidenceRedefinition2(element, newElmNode, originalElmNode, aux_cont);
//			          }
//			        }
//
//		        // adicionando o elemento para a lista de verifica��o da eros�o
//		        if (!elementErosionVerificationList.contains(element)) {
//		          elementErosionVerificationList.add(element);
//		        }
//		      }
//
//		      // redefini��o das nuvens
//		      cloudRedefinition(nodalCloudRedefinition, node);
//		      cloudRedefinition(nodalNewCloudRedefinition, newElmNode.getNode());
//
//		      nodalCloudRedefinition = new ArrayList<Element>();
//		      nodalNewCloudRedefinition = new ArrayList<Element>();
//
//		      aux_cont += 1;
//		    }
//		    nodesListRedefinition();
//		  }

	  // identifica o proximo no a ser duplicado
	  @SuppressWarnings("unchecked")
	  public void nextNodeDuplicate(ElementNode newElmNode, ElementNode originalElmNode, int index) {
	    ArrayList<Element> nodalCloud = (ArrayList<Element>) newElmNode.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);

	    // definindo a matriz de transformacao
	    IMatrix rotationMatrix = null;
	    // direcao de propagacao segundo a matriz de transformacao (modelo constitutivo)
	    if (((DiscreteCrack) this.getModel()).getPropagDirection() == 1) {
	      rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, newElmNode);
	    }
	    // direcao de propagacao do dano com base no no vizinho de maior dano
	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 2) {
	      rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, originalElmNode, index);
	    }
	    // dire��o de propagacao do dano com base no no vizinho de maior tensao principal
	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 3) {
	      rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, newElmNode, index);
	    }
	    // direcao de propagacao do dano com base na direcao principal
	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 4) {
	      rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, newElmNode);
	    } 
	    // direcao de propagacao com base no no vizinho de maior PF
	    else if(((DiscreteCrack) this.getModel()).getPropagDirection() == 5) {
	      rotationMatrix = getPropagationDirectionByMaxPF(nodalCloud, originalElmNode, index);
	    } else {
	      rotationMatrix = new IMatrix(3, 3);
	      rotationMatrix.setIdentity();
	    }

	    Node nextNode = null;

	    if (((DiscreteCrack) this.getModel()).getPropagDirection() == 1 || ((DiscreteCrack) this.getModel()).getPropagDirection() == 4) {
	      double sen_aux = rotationMatrix.getElement(0, 1);
	      double cos_aux = rotationMatrix.getElement(0, 0);

	      double angle_aux = this.getAngle(sen_aux, cos_aux);
	      System.out.println("angle_aux: " + angle_aux);

	      // somando 90 graus para obter direcao da ponta da trinca
	      double sen_ref = cos_aux;
	      double cos_ref = -sen_aux;

	      double angle_ref = this.getAngle(sen_ref, cos_ref);

	      System.out.println("angle_ref: " + angle_ref + " Reference sin: " + sen_ref + "Reference cos: " + cos_ref);

	      double dif_sen = 1.0;
	      double dif_cos = 1.0;
	      double dif_angle = 360.0;

	      nextNode = null;

	      ArrayList<ElementNode> conectedNodes = getConnectedNodes(nodalCloud, originalElmNode);
	      // Percorre os nos do elemento
	      for (int j = 0; j < conectedNodes.size(); j++) {
	        ElementNode n = conectedNodes.get(j);
	        String label = n.getLabel();

	        if (!label.equals(originalElmNode.getLabel())) {
	          if (!label.equals(newElmNode.getNode().getLabel())) {

	            double deltaX = n.getX() - originalElmNode.getX();
	            double deltaY = n.getY() - originalElmNode.getY();
	            double h = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
	            double sen = deltaY / h;
	            double cos = deltaX / h;
	            double angle = this.getAngle(deltaY, deltaX);
	            System.out.println("Node " + n.getLabel() + " sin: " + sen + "cos: " + cos + " angle:" + angle);

	            if (Math.abs(cos - cos_ref) < Math.abs(dif_cos) && Math.abs(sen - sen_ref) < Math.abs(dif_sen) && Math.abs(angle - angle_ref) < Math.abs(dif_angle)) {
	              nextNode = n;
	              dif_sen = sen - sen_ref;
	              dif_cos = cos - cos_ref;
	              dif_angle = angle - angle_ref;
	              System.out.println("dif_sin: " + dif_sen + " dif_cos: " + dif_cos + " dif_angle: " + dif_angle);
	            }
	            // else {
	            // if (nextNode == null) {
	            // nextNode = maxDmgElmNode.getNode();
	            // }
	            // }
	          }
	        }
	      }

	    } else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 2 || ((DiscreteCrack) this.getModel()).getPropagDirection() == 3) {
	      nextNode = maxDmgElmNode.getNode();
	    }
	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 5) {
		      nextNode = this.getMaxPfElmNode().getNode();
		    }

	    int cont = 0;
	    for (int i = 0; i < nucleationNode.size(); i++) {
	      if (nucleationNode.get(i).equals(originalElmNode.getLabel())) {
	        cont = i;
	      }
	    }

	    nucleationNode.set(cont, nextNode.getLabel()); 
	    nextNode.setAngle(cont);;

	    // Setar aqui a matriz de transformacao baseada nos nos
	    // Setar tambem a matriz previous e current

	    double dx = nextNode.getX() - originalElmNode.getX();
	    double dy = nextNode.getY() - originalElmNode.getY();

	    double angle = this.getAngle(dy, dx);
	    double rad = angle * Math.PI / 180.0;

	    double s = Math.sin(rad);
	    double c = Math.cos(rad);

	    IMatrix transformation = new IMatrix(3, 3);
	    transformation.setElement(0, 0, c);
	    transformation.setElement(0, 1, s);
	    transformation.setElement(1, 0, -s);
	    transformation.setElement(1, 1, c);
	    transformation.setElement(2, 2, 1.0);
	    this.transformation = transformation;
	    
	    this.nextCrackTipsNodes[index] = nextNode;

	    System.out.println("Next node to duplicate: " + nextNode.getLabel());
	  }
	  
//    public void informedNextNodeDuplicate(Node nextNode, Node nodeSubjectToSecondDuplication) {
//      double dx = nextNode.getX() - nodeSubjectToSecondDuplication.getX();
//      double dy = nextNode.getY() - nodeSubjectToSecondDuplication.getY();
//
//      double angle = this.getAngle(dy, dx);
//      double rad = angle * Math.PI / 180.0;
//
//      double s = Math.sin(rad);
//      double c = Math.cos(rad);
//
//      IMatrix transformation = new IMatrix(3, 3);
//      transformation.setElement(0, 0, c);
//      transformation.setElement(0, 1, s);
//      transformation.setElement(1, 0, -s);
//      transformation.setElement(1, 1, c);
//      transformation.setElement(2, 2, 1.0);
//      this.transformation = transformation;
//    }

	  @SuppressWarnings("unlikely-arg-type")
	  private ArrayList<ElementNode> getConnectedNodes(ArrayList<Element> nodalCloud, ElementNode originalElmNode) {
	    ArrayList<ElementNode> conectedNodes = new ArrayList<ElementNode>();
	    for (int i = 0; i < nodalCloud.size(); i++) {
	      Element elm = nodalCloud.get(i);
	      ArrayList<ElementNode> incidence = elm.getIncidence();
	      int size = incidence.size();
	      int indexON = incidence.indexOf(originalElmNode);
	      ElementNode prevN = null;
	      ElementNode nextN = null;
	      if (indexON == 0) {
	        prevN = incidence.get(size - 1);
	        nextN = incidence.get(indexON + 1);
	      } else if (indexON == (size - 1)) {
	        prevN = incidence.get(indexON - 1);
	        nextN = incidence.get(0);
	      } else {
	        prevN = incidence.get(indexON - 1);
	        nextN = incidence.get(indexON + 1);
	      }

	      if (!conectedNodes.contains(prevN)) {
	        conectedNodes.add(prevN);
	      }
	      if (!conectedNodes.contains(nextN)) {
	        conectedNodes.add(nextN);
	      }
	    }

	    return conectedNodes;
	  }

	  private void incidenceRedefinition(Element element, ElementNode newElmNode, ElementNode originalElmNode, Node previousCrakcTip, Node curretCrakcTip, Node nextCrakcTip) {
	    ArrayList<ElementNode> incidence = element.getIncidence();

	    // Redefinindo a incidencia apos a duplica��o
	    // calculando as coordenadas do baricentro do elemento
	    // ------------------------------------------------------------------
	    double cx = 0.0;
	    double cy = 0.0;
	    double cz = 0.0;
	    for (int i = 0; i < incidence.size(); i++) {
	      cx = incidence.get(i).getPoint().getX() + cx;
	      cy = incidence.get(i).getPoint().getY() + cy;
	      cz = incidence.get(i).getPoint().getZ() + cz;
	    }
	    cx = cx / incidence.size();
	    cy = cy / incidence.size();
	    cz = cz / incidence.size();
	    IVector centroidCoords = new IVector(3);
	    centroidCoords.setElement(0, cx);
	    centroidCoords.setElement(1, cy);
	    centroidCoords.setElement(2, cz);
	    // ------------------------------------------------------------------

	    IVector centroidCoordsRot = getRotatedCoordinates(originalElmNode.getNode().getPoint().toVector(), centroidCoords, transformation);
	    IVector nodeCoordsRot = getRotatedCoordinates(originalElmNode.getNode().getPoint().toVector(), newElmNode.getNode().getPoint().toVector(), transformation);

	    double cx_rot = centroidCoordsRot.getElement(0);
	    double cy_rot = centroidCoordsRot.getElement(1);
	    double coordX_node = nodeCoordsRot.getElement(0);
	    double coordY_node = nodeCoordsRot.getElement(1);

	    if (cx_rot < coordX_node && previousCrakcTip != null) {
	      centroidCoordsRot = getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(), centroidCoords, getRotationMatrix(previousCrakcTip, curretCrakcTip));
	      cx_rot = centroidCoordsRot.getElement(0);
	      cy_rot = centroidCoordsRot.getElement(1);
	    } else {

	    }

	    if (cy_rot > coordY_node) {
	      // remove da incidencia do elemento o n� original e adiciona o novo n�
	      element.setChangeNode(originalElmNode, newElmNode);
	      nodalCloudRedefinition.add(element);
	    } else {
	      nodalNewCloudRedefinition.add(element);
	    }

	  }
	  
	  public void boundaryElementsEvaluation(ElementNode originalElmNode, ElementNode newElmNode) {
		  
		  Iterator<Element> itNodalCloudRedefinition = nodalCloudRedefinition.iterator();
		  boolean cloudElementBoundary = false;
		  Element boundaryElement1 = null;
		  while(itNodalCloudRedefinition.hasNext()) {
			  Element e = itNodalCloudRedefinition.next();
			  if(cloudElementBoundary && e.isBoundaryElement()) {
				  if((this.getIncidenceNodes(e)).contains(nextCrackTipsNodes[0])){//funciona só para uma trinca
					
					 int indexOriginalNode = this.getIncidencePosition(boundaryElement1, originalElmNode); 
					 nodalCloudRedefinition.remove(boundaryElement1);
					 boundaryElement1.getIncidence().set(indexOriginalNode, newElmNode);
					 
					 int indexNewNode = this.getIncidencePosition(e, newElmNode);
					 nodalNewCloudRedefinition.add(boundaryElement1);
					 e.getIncidence().set(indexNewNode, originalElmNode);
					 
					 break;  
					 
					  } else {
						  
				  int indexOriginalNode = this.getIncidencePosition(e, originalElmNode);		  
				  nodalCloudRedefinition.remove(e);
				  e.getIncidence().set(indexOriginalNode, newElmNode);
				  
				  nodalNewCloudRedefinition.add(e);
				  int indexNewNode = this.getIncidencePosition(boundaryElement1, newElmNode);
				  boundaryElement1.getIncidence().set(indexNewNode, originalElmNode);
				  break;
					  }
			  }
			  if(e.isBoundaryElement()) {
				  cloudElementBoundary = true;
				  boundaryElement1 = e;
			  }

		  }
		  
		  Iterator<Element> itNewNodalCloudRedefinition = nodalNewCloudRedefinition.iterator();
		  boolean newCloudElementBoundary = false;
		  Element newBoundaryElement1 = null;
		  while(itNewNodalCloudRedefinition.hasNext()) {
			  Element e = itNewNodalCloudRedefinition.next();
			  if(newCloudElementBoundary && e.isBoundaryElement()) {
				  if((this.getIncidenceNodes(e)).contains(nextCrackTipsNodes[0])){//funciona só para uma trinca
					
					nodalNewCloudRedefinition.remove(newBoundaryElement1);
					int indexNewNode = this.getIncidencePosition(newBoundaryElement1, newElmNode);
					newBoundaryElement1.getIncidence().set(indexNewNode, newElmNode);
						 
					nodalCloudRedefinition.add(newBoundaryElement1);
					int indexOriginalNode = this.getIncidencePosition(e, originalElmNode);
					e.getIncidence().set(indexOriginalNode, originalElmNode);
						 
						 break; 
				  } else {
					  
					  nodalNewCloudRedefinition.remove(e);
						int indexNewNode = this.getIncidencePosition(e, newElmNode);
						e.getIncidence().set(indexNewNode, newElmNode);
							 
						nodalCloudRedefinition.add(e);
						int indexOriginalNode = this.getIncidencePosition(newBoundaryElement1, originalElmNode);
						newBoundaryElement1.getIncidence().set(indexOriginalNode, originalElmNode);
				  break;
				  }
			  }
			  if(e.isBoundaryElement()) {
				  newCloudElementBoundary = true;
				  newBoundaryElement1 = e;
			  }

		  }
	  }

	  private IMatrix getRotationMatrix(Node previousNode, Node curretNode) {
	    double dx = curretNode.getX() - previousNode.getX();
	    double dy = curretNode.getY() - previousNode.getY();

	    double angle = this.getAngle(dy, dx);
	    double rad = -angle * Math.PI / 180.0;

	    double s = Math.sin(rad);
	    double c = Math.cos(rad);

	    IMatrix rotation = new IMatrix(3, 3);
	    rotation.setElement(0, 0, c);
	    rotation.setElement(0, 1, -s);
	    rotation.setElement(1, 0, s);
	    rotation.setElement(1, 1, c);
	    rotation.setElement(2, 2, 1.0);

	    return rotation;
	  }

//	  private void incidenceRedefinition2(Element element, ElementNode newElmNode, ElementNode originalElmNode, int index) {
//	    ArrayList<ElementNode> incidence = element.getIncidence();
//
//	    // Redefinindo a incidencia apos a duplica��o
//
//	    // calculando as coordenadas do baricentro do elemento
//	    ///////////////////////////////////////////////////////////////////////////
//	    double cx = 0.0;
//	    double cy = 0.0;
//	    double cz = 0.0;
//	    for (int i = 0; i < incidence.size(); i++) {
//	      cx = incidence.get(i).getPoint().getX() + cx;
//	      cy = incidence.get(i).getPoint().getY() + cy;
//	      cz = incidence.get(i).getPoint().getZ() + cz;
//	    }
//	    cx = cx / incidence.size();
//	    cy = cy / incidence.size();
//	    cz = cz / incidence.size();
//	    IVector centroidCoords = new IVector(3);
//	    centroidCoords.setElement(0, cx);
//	    centroidCoords.setElement(1, cy);
//	    centroidCoords.setElement(2, cz);
//	    ///////////////////////////////////////////////////////////////////////////
//
//	    // definindo a matriz de transforma��o
//	    IMatrix rotationMatrix = null;
//	    ArrayList<Element> nodalCloud = (ArrayList<Element>) originalElmNode.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);
//	    // dire��o de propaga��o segundo a matriz de transforma��o (modelo
//	    // constitutivo)
//	    if (((DiscreteCrack) this.getModel()).getPropagDirection() == 1) { // deBorst - melhor resultado
//	      rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, originalElmNode);
//	    }
//	    // dire��o de propaga��o do dano com base no n� vizinho de maior dano
//	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 2) { // deVree; deBorst
//	      rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, originalElmNode, index);
//	    }
//	    // dire��o de propaga��o do dano com base no n� vizinho de maior tens�o
//	    // principal
//	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 3) { // esse aqui esta em avaliacao
//	      rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, originalElmNode, index);
//	    }
//	    // dire��o de propaga��o do dano com base na dire��o principal
//	    else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 4) { // esse aqui esta em avaliacao
//	      rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, originalElmNode);
//	    }
//	    transformation = rotationMatrix;
//
//	    // IVector centroidCoordsRot =
//	    // getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(),
//	    // centroidCoords, rotationMatrix);
//	    // IVector nodeCoordsRot =
//	    // getRotatedCoordinates(newElmNode.getNode().getPoint().toVector(),
//	    // newElmNode.getNode().getPoint().toVector(), rotationMatrix);
//
//	    double cx_rot = centroidCoords.getElement(0);
//	    double coordX_node = newElmNode.getNode().getPoint().getX();
//
//	    if (cx_rot > coordX_node) {
//	      // remove da incidencia do elemento o n� original e adiciona o novo n�
//	      element.setChangeNode(originalElmNode, newElmNode);
//	      nodalCloudRedefinition.add(element);
//	    } else {
//	      nodalNewCloudRedefinition.add(element);
//	    }
//
//	  }

	  @SuppressWarnings("unchecked")
	  private void cloudRedefinition(ArrayList<Element> elmcloudredef, Node node) {
	    /*ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	    for (int i = 0; i < elmcloudredef.size(); i++) {
	      Element aux = elmcloudredef.get(i);
	      if (cloud.contains(aux)) {
	        cloud.remove(aux);
	      }
	    }*/

	    // verifica se ap�s a redefini��o da nuvem o n� ficou sem elementos asoociados a ele.
	    // neste caso o n� n�o tem incidencia em elemento nenhum da malha e deve ser removido do modelo
	    if (((ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD)).isEmpty()) {
	    	this.getModel().getNodesList().remove(node);
	    }

	    /*if (((ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD)).isEmpty()) {
	      // this.getNodesList().remove(node);
	    	this.getModel().remove(node);

	    }*/

	  }

//	  @SuppressWarnings("unchecked")
//	  private void removeElementFromCloud(Node node, Element element) {
//	    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	    nodalCloud.remove(element);
//	  }
//
//	  @SuppressWarnings("unchecked")
//	  private void addElementInCloud(ElementNode elmNode, Element element) {
//	    @SuppressWarnings("unchecked")
//	    ArrayList<Element> nodalCloud = (ArrayList<Element>) elmNode.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);
//	    nodalCloud.add(element);
//	  }

	  private void addNewNodeInModel(Node node) {
	    if (!contains(newNodelsList, node)) {
	    	this.getModel().getNodesList().add(node);
	      newNodelsList.add(node);
	    }
	  }

//	  @SuppressWarnings("unchecked")
//	  private void nodesListRedefinition() {
	    // for (int i = 0; i < crackNodes.size(); i++) {
	    // Node node = crackNodes.get(i);
	    // if (((ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD)).isEmpty()) {
	    // this.getNodesList().remove(node);
	    // }
	    // }
	    // for (int i = 0; i < newNodelsList.size(); i++) {
	    // Node node = newNodelsList.get(i);
	    // if (((ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD)).isEmpty()) {
	    // this.getNodesList().remove(node);
	    // }
	    // }
	    //
	    // for (int i = 0; i < crackNodesPath.size(); i++) {
	    // Node node = crackNodesPath.get(i);
	    // if (((ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD)).isEmpty()) {
	    // this.getNodesList().remove(node);
	    // }
	    // }
//	  }


//	  // percorre a lista de nos do modelo e adiciona os nos trincados a
//	  // crackNodes
//	  private ArrayList<Node> nodalCrackDefinition() {
//
//	    ArrayList<Node> crackNodes = new ArrayList<Node>();
//	    boolean aux1 = false;
//
//	    Iterator<Node> iterator = this.getModel().getNodesList().iterator();
//	    while (iterator.hasNext()) {
//	      Node node = iterator.next();
//	      node.getNodeValues().put("IsGrowth", false);
//	      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	      boolean isCrack = false;
//
//	      for (int i = 0; i < nodalCloud.size(); i++) {
//	        Element e = nodalCloud.get(i);
//	        ArrayList<ElementNode> elmNodesList = e.getIncidence();
//	        for (int j = 0; j < elmNodesList.size(); j++) {
//	          ElementNode elmNode = elmNodesList.get(j);
//	          if (elmNode.getNode() == node) {
//	            PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
//	            //isCrack = (Boolean) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.IS_CRACK);
//		          double damage = (Double) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
//		          double crackLimitValue = ((DiscreteCrack) this.getModel()).getCrackLimitValue();
//		          if (damage >= crackLimitValue) {
//		        	  isCrack = true;
//		          }
//	            boolean isRestricted = false;
//	            for (int m = 0; m < node.getNumberOfDegreesOfFreedom(); m++) {
//	              if (node.nodeValuesContainsKey(Node.RESTRAINTS) && node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(m) == true) {
//	                isRestricted = true;
//	              }
//	            }
//
//	            if (isCrack && !isRestricted && nodalCloud.size() > 1 && (!node.nodeValuesContainsKey("Duplicated"))) {
//	              for (int k = 0; k < crackNodes.size(); k++) {
//	                if (crackNodes.get(k) == node) {
//	                  aux1 = true;
//	                }
//	              }
//
//	              if (!aux1) {
//	                crackNodes.add(node);
//	                IVector principalD = (IVector) dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");
//	                node.getNodeValues().put("PrincipalDirection", principalD);
//	              }
//	            }
//
//	            // break;
//	          }
//	        }
//	      }
//
//	    }
//	    return crackNodes;
//	  }

//	  @SuppressWarnings("unchecked")
//	public void nodalDuplication(ArrayList<Node> crackNodes) throws Exception {
//	    int nNewLabel = nodalCont;
//	    int nlabelCohesiveElm = elementCont;
//	    ArrayList<Node> newNodelsList = new ArrayList<Node>();
//	    boolean nextNodeDefined = false;
//
//	    // Percorre a lista de n�s trincados (crackNodes)
//	    Iterator<Node> iterator2 = crackNodes.iterator();
//
//	    int aux_cont = 0;
//
//	    while (iterator2.hasNext()) {
//
//	      Node node = iterator2.next();
//	      ElementNode newElmnode = null;
//
//	      ArrayList<Element> cloudRedefinition = new ArrayList<Element>();
//	      ArrayList<Element> newCloudRedefinition = new ArrayList<Element>();
//	      ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//
//	      Iterator<Element> it = nodalCloud.iterator();
//	      while (it.hasNext()) {
//	        Element element = it.next();
//	        ArrayList<ElementNode> incidence = element.getIncidence();
//
//	        int index = 0;
//
//	        for (int k = 0; k < incidence.size(); k++) {
//	          ElementNode elmNode = incidence.get(k);
//	          if (elmNode.getNode() == node) {
//	            index = k;
//	            break;
//	          }
//	        }
//
//	        ElementNode aux = incidence.get(index);
//
//	        if (!node.nodeValuesContainsKey("Duplicated") || !(boolean) node.getNodeValues().get("Duplicated")) {
//	          nodalCont += 1;
//	          nNewLabel = nodalCont;
//	          String newlabel = String.valueOf(nNewLabel);
//
//	          newElmnode = nodalCopy(aux, newlabel);
//	          newElmnode.getNode().getNodeValues().put("Duplicated", true);
//	          aux.getNode().getNodeValues().put("Duplicated", true);
//
//	          if (cohesion) {
//	            elementCont += 1;
//	            nlabelCohesiveElm = elementCont;
//	            String labelCohesiveElm = String.valueOf(nlabelCohesiveElm);
//	            insertCohesiveElm(newElmnode, aux, labelCohesiveElm);
//	          }
//
//	          System.out.println("Duplicated node: " + aux.getNode().getLabel() + " New node: " + newElmnode.getNode().getLabel());
//	        }
//
//	        double cx = 0.0;
//	        double cy = 0.0;
//	        double cz = 0.0;
//
//	        for (int i = 0; i < incidence.size(); i++) {
//	          cx = incidence.get(i).getPoint().getX() + cx;
//	          cy = incidence.get(i).getPoint().getY() + cy;
//	          cz = incidence.get(i).getPoint().getZ() + cz;
//	        }
//
//	        cx = cx / incidence.size();
//	        cy = cy / incidence.size();
//	        cz = cz / incidence.size();
//
//	        IVector centroidCoords = new IVector(3);
//	        centroidCoords.setElement(0, cx);
//	        centroidCoords.setElement(1, cy);
//	        centroidCoords.setElement(2, cz);
//
//	        IMatrix rotationMatrix = null;
//
//	        // dire��o de propaga��o segundo a matriz de transforma��o (modelo
//	        // constitutivo)
//	        if (((DiscreteCrack) this.getModel()).getPropagDirection() == 1) {
//	          rotationMatrix = getPropagationDirectionByTransformationMatrix(nodalCloud, aux);
//	        }
//	        // dire��o de propaga��o do dano com base no n� vizinho de maior dano
//	        else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 2) {
//	          rotationMatrix = getPropagationDirectionByMaxDamage(nodalCloud, aux, 0);
//	        }
//	        // dire��o de propaga��o do dano com base no n� vizinho de maior tens�o
//	        // principal
//	        else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 3) {
//	          rotationMatrix = getPropagationDirectionByMaxStress(nodalCloud, aux, 0);
//	        }
//	        // dire��o de propaga��o do dano com base na dire��o principal
//	        else if (((DiscreteCrack) this.getModel()).getPropagDirection() == 4) {
//	          rotationMatrix = getPropagationDirectionByPrincipalDirection(nodalCloud, aux);
//	        }
//
//	        IVector centroidCoordsRot = getRotatedCoordinates(centroidCoords, rotationMatrix);
//	        IVector nodeCoordsRot = getRotatedCoordinates(aux.getNode().getPoint().toVector(), rotationMatrix);
//
//	        double cx_rot = centroidCoordsRot.getElement(0);
//	        double coordX_node = nodeCoordsRot.getElement(0);
//
//	        if (cx_rot > coordX_node) {
//	          // if (cx > node.getPoint().getX()) {
//	          element.setNewNode(newElmnode, index);
//	          if (!contains(newNodelsList, newElmnode.getNode())) {
//	            newNodelsList.add(newElmnode.getNode());
//	          }
//	          cloudRedefinition.add(element);
//
//	          if (!elementErosionVerificationList.contains(element)) {
//	            elementErosionVerificationList.add(element);
//	          }
//
//	        } else if (cx_rot < coordX_node) {
//	          // } else if (cx < node.getPoint().getX()) {
//	          newCloudRedefinition.add(element);
//	          if (!elementErosionVerificationList.contains(element)) {
//	            elementErosionVerificationList.add(element);
//	          }
//	        }
//
//	      }
//	      // fim: percorre os elementos da nuvem do n�
//
//	      if (singleCrack && !nextNodeDefined) {
//	        nextNodeDefined = true;
//	      }
//	      newNodes.add(newElmnode);
//
//	      // redefini��o das nuvens
//	      ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	      for (int i = 0; i < cloudRedefinition.size(); i++) {
//	        Element aux = cloudRedefinition.get(i);
//	        if (cloud.contains(aux)) {
//	          cloud.remove(aux);
//	        }
//
//	        if (((ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD)).isEmpty()) {
//	        	this.getModel().getNodesList().remove(node);
//	        }
//
//	      }
//
//	      if (newElmnode != null) {
//	        ArrayList<Element> newCloud = (ArrayList<Element>) newElmnode.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);
//	        for (int i = 0; i < newCloudRedefinition.size(); i++) {
//	          Element aux = newCloudRedefinition.get(i);
//	          if (newCloud.contains(aux)) {
//	            newCloud.remove(aux);
//	          }
//	        }
//	      }
//	    }
//
//	    // adicionando os novos n�s no modelo
//	    for (int i = 0; i < newNodelsList.size(); i++) {
//	    this.getModel().getNodesList().add(newNodelsList.get(i));
//	      crackNodes.add(newNodelsList.get(i));
//	    }
//	  }
//
//	  // calcula a eros�o com base na deforma��o m�xima
//	  @SuppressWarnings("unchecked")
//	public void computeElementErosionByMaxStrain() {
//
//	    ArrayList<Element> aux_list = new ArrayList<Element>();
//	    for (int i = 0; i < elementErosionVerificationList.size(); i++) {
//	      Element elm = elementErosionVerificationList.get(i);
//	      System.out.println("Element:" + elm.getLabel());
//	      // boolean erosion = true;
//	      ArrayList<ElementNode> incidence = elm.getIncidence();
//	      boolean erosion = false;
//	      double m = 0.0;
//	      int size = incidence.size();
//	      for (int j = 0; j < incidence.size(); j++) {
//	        ElementNode elmNode = incidence.get(j);
//	        double first_invariant = (double) ((PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION)).getRepresentation()
//	            .getConstitutiveVariables(SlfCmBrittleCrackFilter.FIRST_INVARIANT);
//	        m = m + first_invariant;
//	      }
//	      m = m / size;
//
//	      System.out.println(m);
//
//	      if (m > maxStrainErosion) {
//	        erosion = true;
//	      }
//
//	      ArrayList<Node> removeNodeList = new ArrayList<Node>();
//	      if (erosion) {
//	        // remove o elemento por erosao
//	        // ----------------------------------------
//	        System.out.println("Removing element:" + elm.getLabel());
//	        this.getModel().getElementsList().remove(elm);
//	        aux_list.add(elm);
//	        // ----------------------------------------
//
//	        // redefine a nuvem dos n�s que ficaram
//	        // --------------------------------------------------------------
//	        for (int k = 0; k < incidence.size(); k++) {
//	          Node n = incidence.get(k).getNode();
//	          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	          nodalCloud.remove(elm);
//	        }
//
//	        // verifica se os n�s associados ao elemento que foi erodido
//	        // permaneceram ou deve ser removidos tamb�m
//	        // --------------------------------------------------------------
//	        for (int k = 0; k < incidence.size(); k++) {
//	          Node n = incidence.get(k).getNode();
//	          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	          if (nodalCloud.size() < 1) {
//	            removeNodeList.add(n);
//	          }
//	        }
//	        // --------------------------------------------------------------
//
//	      }
//
//	      // --------------------------------------------------------------
//	      // remove os n�s "soltos" (n�s sem elemento)
//	      for (int k = 0; k < removeNodeList.size(); k++) {
//	        System.out.println("Removing node:" + removeNodeList.get(k).getLabel());
//	        this.getModel().getNodesList().remove(removeNodeList.get(k));
//	      }
//
//	      for (int i1 = 0; i1 < this.getModel().getNodesList().size(); i1++) {
//	        Node node = this.getModel().getNodesList().get(i1);
//	        ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	        if (cloud.isEmpty()) {
//	          System.out.println("Removing node:" + node.getLabel());
//	          this.getModel().getNodesList().remove(node);
//	        }
//	      }
//	      // --------------------------------------------------------------
//
//	    }
//
//	    for (int i = 0; i < aux_list.size(); i++) {
//	      elementErosionVerificationList.remove(aux_list.get(i));
//	    }
//
//	    aux_list = new ArrayList<Element>();
//
//	  }
//
//	  // calcula a eros�o com base no dano m�ximo
//	  @SuppressWarnings("unchecked")
//	public void computeElementErosionByMaxDamage() {
//
//	    ArrayList<Element> aux_list = new ArrayList<Element>();
//
//	    for (int i = 0; i < elementErosionVerificationList.size(); i++) {
//	      Element elm = elementErosionVerificationList.get(i);
//	      System.out.println("Element:" + elm.getLabel());
//	      //boolean erosion = true;
//	      boolean erosion = false;
//	      ArrayList<ElementNode> incidence = elm.getIncidence();
//	      for (int j = 0; j < incidence.size(); j++) {
//	        ElementNode elmNode = incidence.get(j);
//	        double d = (double) ((PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION)).getRepresentation().getConstitutiveVariables(UnifiedConstitutiveModelFilter.DAMAGE_CRACK);
//	        //boolean aux = (boolean) ((PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION)).getRepresentation().getConstitutiveVariables(SlfCmBrittleCrackFilter.IS_EROSION);
//	        double dLimit = ((DiscreteCrack) this.getModel()).getMaxDamageErosion();
//	        //if (!aux) {
//	        if (d >= dLimit) {
//	          erosion = true;
//
//	        }
//	        System.out.println("Node:" + elmNode.getNode().getLabel() + " Damage:" + d);
//	      }
//
//	      ArrayList<Node> removeNodeList = new ArrayList<Node>();
//	      if (erosion) {
//	        // remove o elemento por erosao
//	        // ----------------------------------------
//	        System.out.println("Removing element:" + elm.getLabel());
//
//	        this.getModel().getElementsList().remove(elm);
//
//	        aux_list.add(elm);
//	        // elementErosionVerificationList.remove(elm);
//	        // ----------------------------------------
//
//	        // redefine a nuvem dos n�s que ficaram
//	        // --------------------------------------------------------------
//	        for (int k = 0; k < incidence.size(); k++) {
//	          Node n = incidence.get(k).getNode();
//	          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	          // nodalCloud.remove(elm);
//	          int aux_size = nodalCloud.size();
//	          for (int m = 0; m < aux_size; m++) {
//	            if (nodalCloud.get(m).equals(elm)) {
//	              nodalCloud.remove(m);
//	              break;
//	            }
//	          }
//
//	          // this.removeElementFromCloud(n, elm);
//	        }
//
//	        // verifica se os n�s associados ao elemento que foi erodido
//	        // permaneceram ou deve ser removidos tamb�m
//	        // --------------------------------------------------------------
//	        for (int k = 0; k < incidence.size(); k++) {
//	          Node n = incidence.get(k).getNode();
//
//	          if (n.getLabel().equals("118")) {
//	            int a = 0;
//	          }
//
//	          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	          if (nodalCloud.size() < 1) {
//	            removeNodeList.add(n);
//	          }
//	        }
//	        // --------------------------------------------------------------
//
//	      }
//
//	      // --------------------------------------------------------------
//	      // remove os n�s "soltos" (n�s sem elemento)
//	      for (int k = 0; k < removeNodeList.size(); k++) {
//	        System.out.println("Removing node:" + removeNodeList.get(k).getLabel());
//	        if (removeNodeList.get(k).getLabel().equals("118")) {
//	          int a = 0;
//	        }
//	        this.getModel().getNodesList().remove(removeNodeList.get(k));
//	      }
//
//	      for (int i1 = 0; i1 < this.getModel().getNodesList().size(); i1++) {
//	        Node node = this.getModel().getNodesList().get(i1);
//	        ArrayList<Element> cloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	        if (cloud.isEmpty()) {
//	          System.out.println("Removing node:" + node.getLabel());
//	          if (node.getLabel().equals("118")) {
//	            int a = 0;
//	          }
//	          this.getModel().getNodesList().remove(node);
//	        }
//	      }
//	      // --------------------------------------------------------------
//
//	    }
//
//	    for (int i = 0; i < aux_list.size(); i++) {
//	      elementErosionVerificationList.remove(aux_list.get(i));
//	    }
//
//	    aux_list = new ArrayList<Element>();
//
//	  }
//
//	  // calcula a eros�o de elementos "pendurados por um �nico n�"
//	  @SuppressWarnings("unchecked")
//	public void computeElementErosion2() {
//
//	    ArrayList<Element> aux_list = new ArrayList<Element>();
//
//	    for (int i = 0; i < elementErosionVerificationList.size(); i++) {
//	      Element elm = elementErosionVerificationList.get(i);
//	      ArrayList<ElementNode> incidence = elm.getIncidence();
//
//	      int cont = 0;
//	      for (int k = 0; k < incidence.size(); k++) {
//	        Node n = incidence.get(k).getNode();
//	        ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	        if (nodalCloud.size() == 1) {
//	          cont += 1;
//	        }
//
//	      }
//
//	      ArrayList<Node> removeNodeList = new ArrayList<Node>();
//
//	      if (cont >= (incidence.size() - 1)) {
//	        System.out.println("Removing element:" + elm.getLabel());
//	        this.getModel().getElementsList().remove(elm);
//	        aux_list.add(elm);
//
//	        // redefine a nuvem dos n�s que ficaram
//	        // --------------------------------------------------------------
//	        for (int k = 0; k < incidence.size(); k++) {
//
//	          Node n = incidence.get(k).getNode();
//	          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	          nodalCloud.remove(elm);
//	        }
//
//	        // verifica se os n�s associados ao elemento que foi erodido
//	        // permaneceram ou deve ser removido tamb�m
//	        // --------------------------------------------------------------
//	        for (int k = 0; k < incidence.size(); k++) {
//	          Node n = incidence.get(k).getNode();
//	          ArrayList<Element> nodalCloud = (ArrayList<Element>) n.getNodeValues().get(Node.ELEMENTS_CLOUD);
//	          if (nodalCloud.size() < 1) {
//	            removeNodeList.add(n);
//	          }
//	        }
//	        // --------------------------------------------------------------
//
//	      }
//
//	      // remove os n�s "soltos" (n�s sem elemento)
//	      for (int k = 0; k < removeNodeList.size(); k++) {
//	        System.out.println("Removing node:" + removeNodeList.get(k).getLabel());
//	        this.getModel().getNodesList().remove(removeNodeList.get(k));
//	      }
//
//	    }
//
//	    for (int i = 0; i < aux_list.size(); i++) {
//	      elementErosionVerificationList.remove(aux_list.get(i));
//	    }
//
//	    aux_list = new ArrayList<Element>();
//
//	  }

	  // calcula a matriz de rota��o para propaga��o da trinca segundo a
	  // o dano m�ximo 
	  private IMatrix getPropagationDirectionByMaxDamage(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
	    maxDmgElmNode = getMaxDamageElmNode(nodalCloud, originalElmNode, index);

	    double deltaX = maxDmgElmNode.getNode().getX() - originalElmNode.getNode().getX();
	    double deltaY = maxDmgElmNode.getNode().getY() - originalElmNode.getNode().getY();

	    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
	    double sen = deltaY / h;
	    double cos = deltaX / h;

	    System.out.println("\nSin: " + sen + " Cos: " + cos);

	    IMatrix rotationMatrix = new IMatrix(3, 3);
	    rotationMatrix.setElement(0, 0, cos);
	    rotationMatrix.setElement(0, 1, sen);
	    rotationMatrix.setElement(1, 0, -sen);
	    rotationMatrix.setElement(1, 1, cos);
	    rotationMatrix.setElement(2, 2, 1.0);

	    return rotationMatrix;
	  }
	  
	  // calcula a matriz de rota��o para propaga��o da trinca segundo a
	  // o PF m�ximo 
	  private IMatrix getPropagationDirectionByMaxPF(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
	    this.setMaxPfElmNode(getMaxPfElmNode(nodalCloud, originalElmNode, index));

	    double deltaX = this.getMaxPfElmNode().getNode().getX() - originalElmNode.getNode().getX();
	    double deltaY = this.getMaxPfElmNode().getNode().getY() - originalElmNode.getNode().getY();

	    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
	    double sen = deltaY / h;
	    double cos = deltaX / h;

	    System.out.println("\nSin: " + sen + " Cos: " + cos);

	    IMatrix rotationMatrix = new IMatrix(3, 3);
	    rotationMatrix.setElement(0, 0, cos);
	    rotationMatrix.setElement(0, 1, sen);
	    rotationMatrix.setElement(1, 0, -sen);
	    rotationMatrix.setElement(1, 1, cos);
	    rotationMatrix.setElement(2, 2, 1.0);

	    return rotationMatrix;
	  }

	  // calcula a matriz de rota��o para propaga��o da trinca segundo a
	  // o n� vizinho de maior dano
	  private IMatrix getPropagationDirectionByMaxStress(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
	    maxDmgElmNode = getMaxStressElmNode(nodalCloud, originalElmNode, index);

	    double deltaX = maxDmgElmNode.getNode().getX() - originalElmNode.getNode().getX();
	    double deltaY = maxDmgElmNode.getNode().getY() - originalElmNode.getNode().getY();

	    double h = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
	    double sen = deltaY / h;
	    double cos = deltaX / h;

	    System.out.println("\nSin: " + sen + " Cos: " + cos);

	    IMatrix rotationMatrix = new IMatrix(3, 3);
	    rotationMatrix.setElement(0, 0, cos);
	    rotationMatrix.setElement(0, 1, sen);
	    rotationMatrix.setElement(1, 0, -sen);
	    rotationMatrix.setElement(1, 1, cos);
	    rotationMatrix.setElement(2, 2, 1.0);

	    return rotationMatrix;
	  }

	  // calcula a matriz de rota��o para de propaga��o da trinca segundo a
	  // dire��o principal
	  private IMatrix getPropagationDirectionByPrincipalDirection(ArrayList<Element> nodalCloud, ElementNode elmNode) {
	    PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	    IVector principalD = (IVector) dg.getRepresentation().getConstitutiveVariables().get("PrincipalDirection");

	    double senAux = principalD.getElement(0);
	    double cosAux = principalD.getElement(1);

	    double sen = -cosAux;
	    double cos = senAux;

	    IMatrix rotationMatrix = new IMatrix(3, 3);
	    rotationMatrix.setElement(0, 0, cos);
	    rotationMatrix.setElement(0, 1, sen);
	    rotationMatrix.setElement(1, 0, -sen);
	    rotationMatrix.setElement(1, 1, cos);
	    rotationMatrix.setElement(2, 2, 1.0);

	    return rotationMatrix;
	  }

	  // calcula a matriz de tranforma��o para de propaga��o da trinca segundo a
	  // o n� vizinho de maior tens�o principal
	  private IMatrix getPropagationDirectionByTransformationMatrix(ArrayList<Element> nodalCloud, ElementNode elmNode) {
	    PrescribedDegeneration dg = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	    IVector direction = (IVector) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DIRECTION_COSINES);

	    double senAux = direction.getElement(1);
	    double cosAux = direction.getElement(0);

	    // double sen = -cosAux;
	    // double cos = senAux;
	    double sen = -senAux;
	    double cos = cosAux;

	    System.out.println("\nSin: " + sen + " Cos: " + cos);

	    IMatrix rotationMatrix = new IMatrix(3, 3);
	    rotationMatrix.setElement(0, 0, cos);
	    rotationMatrix.setElement(0, 1, sen);
	    rotationMatrix.setElement(1, 0, -sen);
	    rotationMatrix.setElement(1, 1, cos);
	    rotationMatrix.setElement(2, 2, 1.0);

	    return rotationMatrix;
	  }

	  @SuppressWarnings("unchecked")
	  private ElementNode getMaxDamageElmNode(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
	    System.out.println("Crack tip: " + originalElmNode.getNode().getLabel());
	    double d = 0.0;
	    double aux_angle = 0;
	    ElementNode node_direction = null;

	    ArrayList<ElementNode> connectedNodes = this.getConnectedNodes(nodalCloud, originalElmNode);
	    for (int j = 0; j < connectedNodes.size(); j++) {
	      ElementNode node = connectedNodes.get(j);
	      
	      double d_aux = this.getNodalDamageMax(node);
	      System.out.println("Node: " + node.getNode().getLabel() + " Damage: " + d_aux);

	      if (node.getLabel().equals("400")) {
	        int i = 0;
	      }

	      double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
	      double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
	      double angle = getAngle(deltaY, deltaX);
	      double deltaAngle = 90.0;

	      double teta = 0.0;
	      
	      if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	      if (first[index]) {
	        referenceAngle[index] = angle;
	        teta = referenceAngle[index];
	      } else {
	        teta = referenceAngle[index];
	      }
	      }

	      // rever estas compara��es pois teta-deltaangle pode ser negativo
	      // deve-se fazer a compara��o em rela��o a limite superiro teta1 = teta+ deltaangle
	      // e limite inferiro teta2 = teta + deltaangle

	      // os teta 1 e teta 2 devem verificar todas aspossibilidades de valores de angulos, positivos e negativos
	      // e em caso de angulos negativos deve-se converter para angulos positivos.
	      double teta1 = teta + deltaAngle;
	      if (teta1 > 360) {
	        teta1 = teta1 - 360.0;
	      }
	      double teta2 = teta - deltaAngle;
	      if (teta2 < 0) {
	        teta2 = teta2 + 360.0;
	      }



	      // Defini��o do n� de maior dano
	      // if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	      // d = d_aux;
	      // node_direction = node;
	      // aux_angle = angle;
	      // }

	      // propagacao 1o quadrante
	      if ((angle >= 0.0 && angle < 90.0)) {
	        if ((angle >= 0 && angle <= teta1) || (angle >= teta2 && angle <= 360.0)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	      // propagacao 2o quadrante
	      if ((angle >= 90.0 && angle < 180.0)) {
	        if ((angle >= teta2 && angle <= teta1)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	      // propagacao 3o quadrante (igual ao 2o)
	      if ((angle >= 180.0 && angle < 270.0)) {
	        if ((angle > teta2 && angle < teta1)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	      // propagacao 4o quadrante
	      if ((angle >= 270.0 && angle < 360.0)) {
	        if ((angle >= teta2 && angle <= 360.0) || (angle >= 0 && angle <= 90.0) && (angle <= teta1)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	    }

	    System.out.println("New crack tip: " + node_direction.getNode().getLabel() + " Damage: " + d);
	    
	    if (first[index]) {
	      first[index] = false;
	    }

	    referenceAngle[index] = aux_angle;

	    System.out.println("\nMaximum damage node: " + node_direction.getNode().getLabel() + " coord_x:" + node_direction.getPoint().getX() + " coord_y:" + node_direction.getPoint().getY());
	    System.out.println("Deltay: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()));
	    System.out.println("Deltax: " + (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));
	    System.out.println("Deltay/Deltax: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()) / (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));

	    return node_direction;
	  }
	  
	  @SuppressWarnings("unchecked")
	  private ElementNode getMaxPfElmNode(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
	    System.out.println("Crack tip: " + originalElmNode.getNode().getLabel());
	    double d = 0.0;
	    double aux_angle = 0;
	    ElementNode node_direction = null;

	    ArrayList<ElementNode> connectedNodes = this.getConnectedNodes(nodalCloud, originalElmNode);
	    for (int j = 0; j < connectedNodes.size(); j++) {
	      ElementNode node = connectedNodes.get(j);

	      double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
	      double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
	      double angle = getAngle(deltaY, deltaX);
	      double deltaAngle = 90.0;

	      double teta = 0.0;

	      if (first[index]) {
	        referenceAngle[index] = angle;
	        teta = referenceAngle[index];
	      } else {
	        teta = referenceAngle[index];
	      }

	      // rever estas compara��es pois teta-deltaangle pode ser negativo
	      // deve-se fazer a compara��o em rela��o a limite superiro teta1 = teta+ deltaangle
	      // e limite inferiro teta2 = teta + deltaangle

	      // os teta 1 e teta 2 devem verificar todas aspossibilidades de valores de angulos, positivos e negativos
	      // e em caso de angulos negativos deve-se converter para angulos positivos.
	      double teta1 = teta + deltaAngle;
	      if (teta1 > 360) {
	        teta1 = teta1 - 360.0;
	      }
	      double teta2 = teta - deltaAngle;
	      if (teta2 < 0) {
	        teta2 = teta2 + 360.0;
	      }

	      double d_aux = this.getNodalPfMax(node);
	      System.out.println("Node: " + node.getNode().getLabel() + " Phase-field: " + d_aux);

	      // Defini��o do n� de maior dano
	      // if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	      // d = d_aux;
	      // node_direction = node;
	      // aux_angle = angle;
	      // }

	      // propagacao 1o quadrante
	      if ((angle >= 0.0 && angle < 90.0)) {
	        if ((angle >= 0 && angle <= teta1) || (angle >= teta2 && angle <= 360.0)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	      // propagacao 2o quadrante
	      if ((angle >= 90.0 && angle < 180.0)) {
	        if ((angle >= teta2 && angle <= teta1)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	      // propagacao 3o quadrante (igual ao 2o)
	      if ((angle >= 180.0 && angle < 270.0)) {
	        if ((angle > teta2 && angle < teta1)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	      // propagacao 4o quadrante
	      if ((angle >= 270.0 && angle < 360.0)) {
	        if ((angle >= teta2 && angle <= 360.0) || (angle >= 0 && angle <= 90.0) && (angle <= teta1)) {
	          // Defini��o do n� de maior dano
	          if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	            d = d_aux;
	            node_direction = node;
	            aux_angle = angle;
	          }
	        }
	      }

	    }

	    System.out.println("New crack tip " + node_direction.getNode().getLabel() + " Phase-field: " + d);
	    
	    if (first[index]) {
	      first[index] = false;
	    }

	    referenceAngle[index] = aux_angle;

	    System.out.println("\nMaximum phase-field: " + node_direction.getNode().getLabel() + " coord_x:" + node_direction.getPoint().getX() + " coord_y:" + node_direction.getPoint().getY());
	    System.out.println("Deltay: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()));
	    System.out.println("Deltax: " + (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));
	    System.out.println("Deltay/Deltax: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()) / (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));

	    return node_direction;
	  }

	  @SuppressWarnings("unchecked")
	  private double getNodalDamageAverage(ElementNode elmNode) {
	    Node node = elmNode.getNode();
	    int n_cont = 0;
	    double d_total = 0;
	    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	    for (int i = 0; i < nodalCloud.size(); i++) {
	      Element elm = nodalCloud.get(i);
	      ElementNode en = elm.getNode(node.getLabel());
	      PrescribedDegeneration dg = (PrescribedDegeneration) en.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	      d_total += ((double) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));
	      n_cont++;
	    }
	    double d_average = ((double) (d_total / n_cont));
	    return d_average;
	  }

	  @SuppressWarnings("unchecked")
	  private double getNodalDamageMax(ElementNode elmNode) {
	    Node node = elmNode.getNode();
	    double d_max = 0;
	    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	    for (int i = 0; i < nodalCloud.size(); i++) {
	      Element elm = nodalCloud.get(i);
	      ElementNode en = elm.getNode(node.getLabel());
	      PrescribedDegeneration dg = (PrescribedDegeneration) en.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	      double d_aux = ((double) dg.getRepresentation().getConstitutiveVariables().get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));
	      if (d_aux > d_max) {
	        d_max = d_aux;
	      }
	    }
	    return d_max;
	  }
	  
	  @SuppressWarnings("unchecked")
	  private double getNodalPfMax(ElementNode elmNode) {
	    Node node = elmNode.getNode();
	    double phaseField_max = 0.0;
	    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	    for (int i = 0; i < nodalCloud.size(); i++) {
	      Element elm = nodalCloud.get(i);
	      ElementNode en = elm.getNode(node.getLabel());
	      double phaseField_aux = (Double) elmNode.getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0); 
	      if (phaseField_aux > phaseField_max) {
	    	  phaseField_max = phaseField_aux;
	      }
	    }
	    return phaseField_max;
	  }

	  private IVector getRotatedCoordinates(IVector refCoords, IVector coords, IMatrix rotationMatrix) {
	    // translacao em rela��o ao n� de referencia que � o duplicado
	    double ax = coords.getElement(0) - refCoords.getElement(0);
	    double ay = coords.getElement(1) - refCoords.getElement(1);
	    double az = coords.getElement(2) - refCoords.getElement(2);

	    IVector coordsTranlated = new IVector(3);
	    coordsTranlated.setElement(0, ax);
	    coordsTranlated.setElement(1, ay);
	    coordsTranlated.setElement(2, az);

	    double angle = this.getAngle(rotationMatrix.getElement(0, 1), rotationMatrix.getElement(0, 0));
	    double rad = -angle * Math.PI / 180.0;
	    double s = Math.sin(rad);
	    double c = Math.cos(rad);

	    IMatrix rotation = new IMatrix(3, 3);
	    rotation.setElement(0, 0, c);
	    rotation.setElement(0, 1, -s);
	    rotation.setElement(1, 0, s);
	    rotation.setElement(1, 1, c);
	    rotation.setElement(2, 2, 1.0);

	    IVector localCoords = rotation.mul(coordsTranlated);
	    return localCoords;
	  }

	  private double getAngle(double deltaY, double deltaX) {
	    double angle = 0.0;
	    if (deltaX >= 0 && deltaY >= 0) {
	      angle = Math.atan(deltaY / deltaX);
	    } else if (deltaX <= 0 && deltaY >= 0) {
	      angle = Math.PI - Math.abs(Math.atan(deltaY / deltaX));
	      // angle = ath.abs(Math.atan(deltaY / deltaX)) + Math.PI; livia
	    } else if (deltaX <= 0 && deltaY <= 0) {
	      angle = Math.abs(Math.atan(deltaY / deltaX)) + Math.PI;
	    } else if (deltaX >= 0 && deltaY <= 0) {
	      angle = Math.atan(deltaY / deltaX) + 2.0 * Math.PI;
	      ;
	    }
	    return angle * 180.0 / Math.PI;
	  }

	  private ElementNode getMaxStressElmNode(ArrayList<Element> nodalCloud, ElementNode originalElmNode, int index) {
	    System.out.println("Crack tip: " + originalElmNode.getNode().getLabel());
	    double s = 0.0;
	    double aux_angle = 0;
	    ElementNode node_direction = null;

	    ArrayList<ElementNode> connectedNodes = this.getConnectedNodes(nodalCloud, originalElmNode);
	    for (int j = 0; j < connectedNodes.size(); j++) {
	      ElementNode node = connectedNodes.get(j);

	      double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
	      double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
	      double angle = getAngle(deltaY, deltaX);
	      double deltaAngle = 90.0;

	      if (first[index]) {
	        referenceAngle[index] = angle;
	        first[index] = false;
	      }

	      if ((angle > (referenceAngle[index] - deltaAngle) && angle < (referenceAngle[index] + deltaAngle))) {
	       
	        double s_aux = this.getNodalStressAverage(node);

	        System.out.println("Node: " + node.getNode().getLabel() + " Stress: " + s_aux);

	        // Defini��o do n� de maior dano
	        if (s_aux > s && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	          s = s_aux;
	          node_direction = node;
	          aux_angle = angle;

	        }
	      }
	    }

	    // }

	    // if(node_direction==null) {
	    // for (int i = 0; i < nodalCloud.size(); i++) {
	    // Element elm = nodalCloud.get(i);
	    //
	    // System.out.println("Elemento: " + elm.getLabel());
	    //
	    // // Percorre os n�s do elemento
	    // for (int j = 0; j < elm.getIncidence().size(); j++) {
	    // ElementNode node = elm.getIncidence().get(j);
	    // PrescribedDegeneration dg = (PrescribedDegeneration) node.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	    //
	    // double deltaY = (node.getPoint().getY() - originalElmNode.getPoint().getY());
	    // double deltaX = (node.getPoint().getX() - originalElmNode.getPoint().getX());
	    // // double angle = Math.atan2(deltaY, deltaX);
	    // double angle = getAngle(deltaY, deltaX);
	    // double ref = 120.0;
	    //
	    // if(first[index]) {
	    // referenceAngle[index] = angle;
	    // first[index] = false;
	    // }
	    //
	    // if (angle > (referenceAngle[index] - ref) && angle < (referenceAngle[index] + ref)) {
	    //
	    // //double d_aux = (double) dg.getRepresentation().getConstitutiveVariables().get(SlfCmBrittleCrackFilter.SDAMAGE);
	    // double d_aux = this.getNodalDamageAverage(node);
	    //
	    // String label = node.getNode().getLabel();
	    // String lb2 = originalElmNode.getNode().getLabel();
	    // System.out.println("N�: " + node.getNode().getLabel() + " Dano: " + d_aux);
	    //
	    // // Defini��o do n� de maior dano
	    // if (d_aux > d && !node.getNode().getLabel().equals(originalElmNode.getNode().getLabel()) && !node.nodeValuesContainsKey("Duplicated")) {
	    // d = d_aux;
	    // node_direction = node;
	    // aux_angle = angle;
	    // }
	    // }
	    // }
	    // }
	    // }

	    referenceAngle[index] = aux_angle;

	    System.out.println("\nMaximum damage node: " + node_direction.getNode().getLabel() + " coord_x:" + node_direction.getPoint().getX() + " coord_y:" + node_direction.getPoint().getY());
	    System.out.println("Deltay: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()));
	    System.out.println("Deltax: " + (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));
	    System.out.println("Deltay/Deltax: " + (node_direction.getPoint().getY() - originalElmNode.getPoint().getY()) / (node_direction.getPoint().getX() - originalElmNode.getPoint().getX()));

	    return node_direction;

	  }

	  private double getNodalStressAverage(ElementNode elmNode) {
	    Node node = elmNode.getNode();
	    int n_cont = 0;
	    double s_total = 0;

	    ArrayList<Element> nodalCloud = (ArrayList<Element>) node.getNodeValues().get(Node.ELEMENTS_CLOUD);
	    for (int i = 0; i < nodalCloud.size(); i++) {
	      Element elm = nodalCloud.get(i);
	      ElementNode en = elm.getNode(node.getLabel());
	      PrescribedDegeneration dg = (PrescribedDegeneration) en.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	      s_total += ((double) dg.getRepresentation().getConstitutiveVariables().get("PRINCIPAL_STRESS"));
	      n_cont++;
	    }

	    double s_average = ((double) (s_total / n_cont));

	    return s_average;
	  }

	  private boolean contains(ArrayList<Node> list, Node node) {
	    boolean contains = false;
	    for (int i = 0; i < list.size(); i++) {
	      Node aux = list.get(i);
	      if (aux.getLabel().equals(node.getLabel())) {
	        contains = true;
	        break;
	      }
	    }
	    return contains;
	  }

	  @SuppressWarnings("unchecked")
	public ElementNode nodalCopy(ElementNode elmNode, String newlabel) throws CloneNotSupportedException {

	    double x = elmNode.getNode().getPoint().getX();
	    double y = elmNode.getNode().getPoint().getY();
	    double z = elmNode.getNode().getPoint().getZ();
	    IPoint3d coord = new IPoint3d(x, y, z);

	    // clonagem do Node
	    Node newNode = new Node();
	    newNode.setPoint(coord);
	    newNode.setLabel(newlabel);

	    if (elmNode.getNode().getAngle() != 0.0) {
	      newNode.setAngle(elmNode.getAngle());
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.PRE_STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.PRE_STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.PRE_STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.DOF_LABELS) != null) {
	      StringPointValues spv = (StringPointValues) elmNode.getNode().getNodeValues().get(Node.DOF_LABELS);
	      StringPointValues spvClone = (StringPointValues) spv.clone();
	      newNode.setNodeValues(Node.DOF_LABELS, spvClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_A) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_A);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.COEFFICIENTS_A, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_B) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_B);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.COEFFICIENTS_B, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_C) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.COEFFICIENTS_C);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.COEFFICIENTS_C, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.DERIVED_STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.DERIVED_STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.DERIVED_STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD) != null) {
	      ArrayList<Element> newCloud = new ArrayList<Element>();
	      ArrayList<Element> cloud = (ArrayList<Element>) elmNode.getNode().getNodeValues().get(Node.ELEMENTS_CLOUD);
	      for (int i = 0; i < cloud.size(); i++) {
	        newCloud.add(cloud.get(i));
	      }
	      newNode.getNodeValues().put(Node.ELEMENTS_CLOUD, newCloud);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.DUAL_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.DUAL_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.DUAL_VARIABLE, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.EQUATIONS) != null) {
	      IntPointValues ipv = (IntPointValues) elmNode.getNode().getNodeValues().get(Node.EQUATIONS);
	      IntPointValues ipvClone = (IntPointValues) ipv.clone();
	      newNode.setNodeValues(Node.EQUATIONS, ipvClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.RESTRAINTS) != null) {
	      BooleanPointValues bpv = (BooleanPointValues) elmNode.getNode().getNodeValues().get(Node.RESTRAINTS);
	      BooleanPointValues bpvClone = (BooleanPointValues) bpv.clone();
	      newNode.setNodeValues(Node.RESTRAINTS, bpvClone);
	    }
	    if (elmNode.getNode().getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getNode().getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newNode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, auxClone);
	    }

	    // clonagem do ElementNode
	    ElementNode newElmnode = new ElementNode();
	    newElmnode.setNode(newNode);
	    newElmnode.setPoint(coord);
	    newElmnode.setLabel(newlabel);

	    if (elmNode.getAngle() != 0.0) {
	      newElmnode.setAngle(elmNode.getAngle());
	    }
	    if (elmNode.getElementNodeValues().get(Node.PRE_STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.PRE_STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.PRE_STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.DOF_LABELS) != null) {
	      StringPointValues spv = (StringPointValues) elmNode.getElementNodeValues().get(Node.DOF_LABELS);
	      StringPointValues spvClone = (StringPointValues) spv.clone();
	      newElmnode.setElementNodeValues(Node.DOF_LABELS, spvClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.COEFFICIENTS_A) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.COEFFICIENTS_A);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.COEFFICIENTS_A, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.COEFFICIENTS_B) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.COEFFICIENTS_B);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.COEFFICIENTS_B, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.COEFFICIENTS_C) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.COEFFICIENTS_C);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.COEFFICIENTS_C, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.DERIVED_STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.DERIVED_STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.DERIVED_STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.DUAL_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.DUAL_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.DUAL_VARIABLE, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.EQUATIONS) != null) {
	      IntPointValues ipv = (IntPointValues) elmNode.getElementNodeValues().get(Node.EQUATIONS);
	      IntPointValues ipvClone = (IntPointValues) ipv.clone();
	      newElmnode.setElementNodeValues(Node.EQUATIONS, ipvClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.RESTRAINTS) != null) {
	      BooleanPointValues bpv = (BooleanPointValues) elmNode.getElementNodeValues().get(Node.RESTRAINTS);
	      BooleanPointValues bpvClone = (BooleanPointValues) bpv.clone();
	      newElmnode.setElementNodeValues(Node.RESTRAINTS, bpvClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE) != null) {
	      DoublePointValues aux = (DoublePointValues) elmNode.getElementNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE);
	      DoublePointValues auxClone = (DoublePointValues) aux.clone();
	      newElmnode.setElementNodeValues(Node.UNKNOWN_DUAL_VARIABLE, auxClone);
	    }
	    if (elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION) != null) {
	      PrescribedDegeneration newNodalDgn = new PrescribedDegeneration();
	      PrescribedDegeneration nodalDgn = (PrescribedDegeneration) elmNode.getElementNodeValues().get(Node.NODAL_DEGENERATION);
	      newNodalDgn = (PrescribedDegeneration) nodalDgn.clone();
	      newElmnode.getElementNodeValues().put(Node.NODAL_DEGENERATION, newNodalDgn);
	    }
	    
	 // Creating the additional keys from Phase-field problems
	    if(elmNode.getNode().getNodeValues(Node.ADDITIONAL_RESTRAINTS) != null) {
	      BooleanPointValues additionalRestrains = new BooleanPointValues((BooleanPointValues) elmNode.getNode().getNodeValues(Node.ADDITIONAL_RESTRAINTS));
	      newElmnode.getNode().setNodeValues(Node.ADDITIONAL_RESTRAINTS, additionalRestrains);
	      DoublePointValues additionalPreStateVar = new DoublePointValues((DoublePointValues) elmNode.getNode().getNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE));
	      newElmnode.getNode().setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, additionalPreStateVar);
	      DoublePointValues additionalStateVar = new DoublePointValues((DoublePointValues) elmNode.getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE));
	      newElmnode.getNode().setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, additionalStateVar);
	      StringPointValues additionalDofLabels = new StringPointValues((StringPointValues) elmNode.getNode().getNodeValues(Node.ADDITIONAL_DOF_LABELS));
	      newElmnode.getNode().setNodeValues(Node.ADDITIONAL_DOF_LABELS, additionalDofLabels);
	      IntPointValues additionalEquations = new IntPointValues((IntPointValues) elmNode.getNode().getNodeValues(Node.ADDITIONAL_EQUATIONS));
	      newElmnode.getNode().setNodeValues(Node.ADDITIONAL_EQUATIONS,  additionalEquations);
	    }

	    newElmnode.setDofLables((StringPointValues) elmNode.getDofLables().clone());
	    newElmnode.setGlobalDofIndexes((IntPointValues) elmNode.getGlobalDofIndexes().clone());

	    return newElmnode;
	  }

//	  public void insertCohesiveElm(ElementNode newElmNode, ElementNode elmNode, String labelCohesiveElm) throws Exception {
//
//	    UnidimensionalCohesiveElement cohesiveElm = new UnidimensionalCohesiveElement();
//
//	    // inserindo shape
//	    L2 shp = new L2();
//	    cohesiveElm.setShape(shp);
//
//	    // inserindo ProblemDriver
//	    cohesiveElm.setMyProblemDriver(this.getModel().getProblemDriver());
//
//	    // d�vida IntegrationPointType(0)
//	    cohesiveElm.setIntegrationPointType(0);
//
//	    // label
//	    cohesiveElm.setLabel(labelCohesiveElm);
//
//	    CohesiveCrackUnidimensionalConstitutiveModel constmodel = new CohesiveCrackUnidimensionalConstitutiveModel();
//	    cohesiveElm.setConstitutiveModel(constmodel);
//
//	    // Line2D aModel = new Line2D();
//	    ContactPointPlane aModel = new ContactPointPlane();
//	    cohesiveElm.setAnalysisModel(aModel);
//
//	    String aGlobalModel = this.getModel().getAnalysisModelsList().get(0).getLabel();
//	    cohesiveElm.setGlobalAnalysisModel(this.getModel().getAnalysisModel(aGlobalModel));
//
//	    // ArrayList<ElementNode> incidence = new ArrayList();
//	    // incidence.add(elmNode);
//	    // incidence.add(newElmNode);
//	    // cohesiveElm.setIncidence(incidence);
//
//	    cohesiveElm.addNode(elmNode.getNode());
//	    cohesiveElm.addNode(newElmNode.getNode());
//
//	    // CohesiveLawHillerborgEs cohesiveLaw = new CohesiveLawHillerborgEs();
//	    // cohesiveLaw.setFt(3.5);
//	    // cohesiveLaw.setGf(0.07);
//	    // cohesiveLaw.setWe(0.0);
//	    // cohesiveLaw.setWc(0.1);
//	    // CohesiveMaterial material = new CohesiveMaterial();
//	    /// material.setCohesiveLawI(cohesiveLaw);
//	    CohesiveMaterial material = (CohesiveMaterial) this.getCohesiveMaterial();
//
//	    // degenera��o
//	    PrescribedDegeneration dgn = new PrescribedDegeneration();
//	    double area = material.getMaterialValues().get(CohesiveMaterial.AF);
//	    dgn.setArea(area);
//	    dgn.setMaterial(material);
//
//	    cohesiveElm.addDegeneration(dgn);
//
//	    cohesiveElm.init();
//
//	    Iterator<ElementNode> iterator = cohesiveElm.getIncidence().iterator();
//	    while (iterator.hasNext()) {
//	      ElementNode elmNode1 = iterator.next();
//	      IPoint3d naturalCoordsC = cohesiveElm.getNaturalCoords(elmNode1.getPoint());
//	      double[] coords = naturalCoordsC.getCoords();
//	      PrescribedDegeneration degeneration = new PrescribedDegeneration();
//	      Representation representation = new Representation();
//	      INaturalCoords nc = new INaturalCoords();
//	      nc.setCsi1(coords[0]);
//	      nc.setCsi2(coords[1]);
//	      representation.setNaturalcoords(nc);
//	      representation.setCartesianCoords(new IPoint3d(elmNode1.getPoint().getCoords()));
//	      representation.setAnalysisModel(cohesiveElm.getAnalysisModel());
//	      representation.setCm(cohesiveElm.getConstitutiveModel());
//	      degeneration.setRepresentation(representation);
//	      degeneration.setMaterial(cohesiveElm.getDegenerations().get(0).getMaterial());
//	      degeneration.setLabel("ND-" + elmNode1.getLabel());
//	      elmNode1.getElementNodeValues().put(Node.NODAL_DEGENERATION, degeneration);
//	    }
//
//	    this.getModel().getElementsList().add(cohesiveElm);
//	    elementList.add(cohesiveElm);
//
//	    // IVector f = cohesiveElm.getF();
//	    // f.scale(-1.0);
//	    //
//	    // // adicionando a for�a coesiva do n� j� existente ao modelo
//	    // FemLoading load_1 = new FemLoading();
//	    // load_1.setLabel("CohesiveLoad-" + labelCohesiveElm);
//	    //
//	    // DoublePointValues dpv1 = new DoublePointValues();
//	    // dpv1.addPointValue(f.getElement(0));
//	    // dpv1.addPointValue(f.getElement(1));
//	    // load_1.setNodalValues(elmNode.getNode(), dpv1);
//	    // this.add(load_1);
//	    //
//	    // LoadCase loadCase_1 = new LoadCase();
//	    // loadCase_1.setLabel("CohesiveLoad-" + labelCohesiveElm);
//	    // loadCase_1.setIsIncremental(false);
//	    //
//	    // // adicionando a for�a coesiva do novo n� ao modelo
//	    // FemLoading load_2 = new FemLoading();
//	    // load_2.setLabel("CohesiveLoad_NewNode" + labelCohesiveElm);
//	    //
//	    // DoublePointValues dpv2 = new DoublePointValues();
//	    // dpv2.addPointValue(f.getElement(2));
//	    // dpv2.addPointValue(f.getElement(3));
//	    // load_2.setNodalValues(newElmNode.getNode(), dpv2);
//	    // this.add(load_2);
//	    //
//	    // LoadCase loadCase_2 = new LoadCase();
//	    // loadCase_2.setLabel("CohesiveLoad_NewNode" + labelCohesiveElm);
//	    // loadCase_2.setIsIncremental(false);
//	    //
//	    // ScalarFunction aux = this.getScalarFunctionsList().get(0);
//	    // loadCase_1.setScalarFunction(aux);
//	    // loadCase_2.setScalarFunction(aux);
//	    //
//	    // this.getLoadCombinationsList().get(0).add(loadCase_1);
//	    // this.getLoadCombinationsList().get(0).add(loadCase_2);
//	    //
//	    // FemLoading[] cohesiveForce = new FemLoading[2];
//	    // cohesiveForce[0] = load_1;
//	    // cohesiveForce[1] = load_2;
//	    // cohesiveElm.setCohesiveForce(cohesiveForce);
//
//	  }
//
//	  private Material getCohesiveMaterial() {
//	    CohesiveMaterial mat = null;
//	    for (int i = 0; i < this.getModel().getMaterialsList().size(); i++) {
//	      Material aux = this.getModel().getMaterialsList().get(i);
//	      if (aux instanceof CohesiveMaterial) {
//	        mat = (CohesiveMaterial) aux;
//	        break;
//	      }
//	    }
//	    return mat;
//	  }
	  
	  /** This method evaluates if the reference node is restrained or not
	   * @param referenceNode reference node
	   */
	  public void checkingRestraints(Node referenceNode) {
	    // set restrained as false
	    this.setRestrainedNode(false);
	    //checking for nodal restriction (Restrained nodes must not be duplicated)
	    ArrayList<Boolean> nodeRestrains = referenceNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
	    for (int index = 0; index < nodeRestrains.size(); index++) {
	        boolean restrain = nodeRestrains.get(index);
	        if (restrain == true) {
	          //if one of the degrees of freedom of the current node is true, this node is restrained (true)
	          this.setRestrainedNode(true);
	        }
	    }
	  }
	  
	  
	  /** This method informs the index of a node in the element incidence
	   * @param element current element
	   * @param node node which is necessary to know the position in the incidence
	   * @return position position of the node in the incidence of the element
	   */
	  public int getIncidencePosition(Element element, Node node) {
	    int position = 0;
	    int i = 0;
	    //evaluating the nodes in the incidence of an element
	    ListIterator<ElementNode> elementNodes = element.getIncidence().listIterator();
	    while (elementNodes.hasNext()) {
	      //current node
	      Node currentNode = elementNodes.next().getNode();
	      //if the current node is equal to the reference node
	      if(currentNode.getLabel().equals(node.getLabel())) {
	        position = i;
	        break;
	      }
	      //if the current node is different to the reference node
	      i = i + 1;
	    }
	    //return the position of the reference node in the current element
	    return position;
	  }

	public ElementNode getMaxPfElmNode() {
		return maxPfElmNode;
	}

	public void setMaxPfElmNode(ElementNode maxPfElmNode) {
		this.maxPfElmNode = maxPfElmNode;
	}
	
	  public boolean isRestrainedNode() {
		 return restrainedNode;
	  }
		  
     public void setRestrainedNode(boolean restrainedNode) {
	    this.restrainedNode = restrainedNode;
	} 

     public boolean isSingleCrackBegin() {
     return singleCrackBegin;
     }

    public void setSingleCrackBegin(boolean singleCrackBegin) {
     this.singleCrackBegin = singleCrackBegin;
    }

	public ArrayList<ElementNode> getSecondDuplicationList() {
		return secondDuplicationList;
	}

	public void setSecondDuplicationList(ArrayList<ElementNode> secondDuplicationList) {
		this.secondDuplicationList = secondDuplicationList;
	}

  public ArrayList<Node> getCrackPath() {
    return crackPath;
  }

  public void setCrackPath(ArrayList<Node> crackPath) {
    this.crackPath = crackPath;
  }
  
  public ArrayList<Node> getIncidenceNodes(Element element){
	  
	ArrayList<Node> incidenceNodes = new ArrayList<Node>(element.getIncidence().size());
	ArrayList<ElementNode> incidenceElmNodes = element.getIncidence();
	Iterator<ElementNode> iterator = incidenceElmNodes.iterator();
	
	while(iterator.hasNext()) {
		ElementNode elmNode = iterator.next();
		Node node = elmNode.getNode();
		incidenceNodes.add(node);
	}
	
	return incidenceNodes;
	  
  }
	  
}
