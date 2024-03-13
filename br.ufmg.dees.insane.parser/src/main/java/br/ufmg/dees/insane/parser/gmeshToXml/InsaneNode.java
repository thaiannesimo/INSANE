package br.ufmg.dees.insane.parser.gmeshToXml;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.StringTokenizer;

public class InsaneNode {
	private int label;
	private double x;
	private double y;
	private double z;
	private String restraints;
	private String masterDofs;
	private String DOFLabels;
	private Node node;
	
	public InsaneNode() {
	  node = new Node();
		
	}
	
	public InsaneNode(int label, GmshNode gmshNode) throws Exception {
	  
	  node = new Node();  
	  node.setLabel(Integer.toString(label));
	  
		this.label = label;
		this.x = gmshNode.getX();
		this.y = gmshNode.getY();
		this.z = gmshNode.getZ();
		this.setNodeRestraint(gmshNode);
		this.setNodeMasterDofs(gmshNode);
		
		IPoint3d coord = new IPoint3d();
    coord.setX(gmshNode.getX());
    coord.setY(gmshNode.getY());
    coord.setZ(gmshNode.getZ());
    node.setPoint(coord);
		       
    // Restrições Nodais
    String text = this.getRestraints();
    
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
    
    if (!(this.getMasterDofs() == null)) {
      text = this.getMasterDofs();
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
    
	}
	
	public InsaneNode(int label, GmshNode gmshNode, AnalysisModelH analysisModelH) throws Exception {
		this(label, gmshNode);
		this.DOFLabels = analysisModelH.getDofLabels();
		
    String text = this.getDOFLabels();
    StringPointValues spv = new StringPointValues();
    StringTokenizer stk = new StringTokenizer(text, " ");
    int cont = stk.countTokens();
    for (int i = 0; i < cont; i++) {
      String s = stk.nextToken();
      spv.addPointValue(s);
    }
    this.node.setNodeValues(Node.DOF_LABELS, spv);
	}
	
	private void setNodeRestraint(GmshNode gmshNode) throws Exception {
		PhysicalName[] pnList = gmshNode.getEntity().getPhysicalNames();
		boolean find = false;
		for(int i = 0; i < pnList.length; i++) {
			String restraint = pnList[i].getName();
			if(restraint.startsWith(Dictionary.RESTRAINTS) && !find) {
				find = true;
				int initialIndex = restraint.indexOf(":");
				restraint = restraint.substring(initialIndex + 1).trim();
				this.restraints = restraint;
			} else if (restraint.startsWith(Dictionary.RESTRAINTS) && find) {
				throw new Exception();
			}
		}
		if(!find) {
			this.restraints = "false false false";
		}
	}
	
	private void setNodeMasterDofs(GmshNode gmshNode) throws Exception {
		PhysicalName[] pnList = gmshNode.getEntity().getPhysicalNames();
		boolean find = false;
		for(int i = 0; i < pnList.length; i++) {
			String masterDofs = pnList[i].getName();
			if(masterDofs.startsWith(Dictionary.MASTER_DOFS) && !find) {
				find = true;
				int initialIndex = masterDofs.indexOf(":");
				masterDofs = masterDofs.substring(initialIndex + 1).trim();
				this.masterDofs = masterDofs;
			} else if (masterDofs.startsWith(Dictionary.MASTER_DOFS) && find) {
				throw new Exception();
			}
		}
	}
	
	public String getXmlCoords() {
		return this.x + " " + this.y + " " + this.z;
	}
	
	public String getXmlLabel() {
		return Integer.toString(label);
	}
	
	public int getLabel() {
		return label;
	}
	public double getX() {
		return x;
	}
	public double getY() {
		return y;
	}
	public double getZ() {
		return z;
	}
	public String getRestraints() {
		return restraints;
	}
	public void setRestraints(String restraints) {
		this.restraints = restraints;
	}
	public String getMasterDofs() {
		return masterDofs;
	}
	public void setMasterDofs(String masterDofs) {
		this.masterDofs = masterDofs;
	}

	public String getDOFLabels() {
		return DOFLabels;
	}

	public void setDOFLabels(String dOFLabels) {
		DOFLabels = dOFLabels;
	}
	
	public String getLabelToString() {
		return String.valueOf(label);
	}

  /**
   * @return the node
   */
  public Node getNode() {
    return node;
  }

  /**
   * @param node the node to set
   */
  public void setNode(Node node) {
    this.node = node;
  }
	
}
