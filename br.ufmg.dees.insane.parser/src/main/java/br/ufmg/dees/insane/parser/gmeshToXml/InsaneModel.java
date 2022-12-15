package br.ufmg.dees.insane.parser.gmeshToXml;


import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;
import java.util.ListIterator;

public class InsaneModel {
	private ArrayList<InsaneNode> nodeList = new ArrayList<>();
	private ArrayList<Node> insane_nodeList = new ArrayList<>();
	private ArrayList<Element> insane_elementList = new ArrayList<>();
	private ArrayList<Degeneration> Degenerations = new ArrayList<Degeneration>();
	
	private ArrayList<InsaneElement> elementList = new ArrayList<>();
	private ArrayList<NodeLoad> loadList = new ArrayList<>();
	private IterativeStrategy iterativeStrategy;
	
	private AnalysisModelH analysisModelH;
	private ConstitutiveModelH constitutiveModel;
	
	public InsaneModel() {
		
	}
	

	public ArrayList<InsaneNode> getNodeList() {
		return nodeList;
	}

	public void setNodeList(ArrayList<InsaneNode> nodeList) {
		this.nodeList = nodeList;
	}

	public ArrayList<InsaneElement> getElementList() {
		return elementList;
	}

	public void setElementList(ArrayList<InsaneElement> elementList) {
		this.elementList = elementList;
	}

	public AnalysisModelH getAnalysisModel() {
		return analysisModelH;
	}

	public void setAnalysisModel(AnalysisModelH analysisModelH) {
		this.analysisModelH = analysisModelH;
	}

	public ConstitutiveModelH getConstitutiveModel() {
		return constitutiveModel;
	}

	public void setConstitutiveModel(ConstitutiveModelH constitutiveModel) {
		this.constitutiveModel = constitutiveModel;
	}

	public ArrayList<NodeLoad> getLoadList() {
		return loadList;
	}


	public IterativeStrategy getIterativeStrategy() {
		return iterativeStrategy;
	}


	public void setIterativeStrategy(IterativeStrategy iterativeStrategy) {
		this.iterativeStrategy = iterativeStrategy;
	}


  public ArrayList<Node> getInsaneNodeList() {
    // TODO Auto-generated method stub
    return this.insane_nodeList;
  }


  public ArrayList<Element> getInaneElementList() {
    // TODO Auto-generated method stub
    return insane_elementList;
  }
	
  public Node getNode(String a) {

      Node node;
      ListIterator<Node> nds = insane_nodeList.listIterator();
      while (nds.hasNext()) {
        node = nds.next();
        if (node.getLabel().equals(a)) {
          return (node);
        }
      }

    return (null);
  }

  /**
   * @return the degenerations
   */
  public ArrayList<Degeneration> getDegenerations() {
    return Degenerations;
  }


  /**
   * @param degenerations the degenerations to set
   */
  public void setDegenerations(ArrayList<Degeneration> degenerations) {
    Degenerations = degenerations;
  }
	
	
	
	

}
