package br.ufmg.dees.insane.parser.gmeshToXml;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.T3;

import java.util.ArrayList;
import java.util.StringTokenizer;

public class InsaneElement {
  
  Element elm;
  Shape shp;
  ConstitutiveModel cm;
  
	int label;
	InsaneNode[] incidence;
	ConstitutiveModelH constitutiveModelH;
	AnalysisModelH analysisModelH;
	ElementType elementType;
	String integrationOrder;
	String degeneration;
	String elmId;
	String shapeId;
	
	
	
	public InsaneElement(int label, GmshElement gmshElement, ConstitutiveModelH constitutiveModelH, AnalysisModelH analysisModelH) throws Exception{
		this.label = label;
		this.elmId = "ParametricElement.Triangular";
		shapeId = "T3";
		
		this.constitutiveModelH = constitutiveModelH;
		this.analysisModelH = analysisModelH;
		this.integrationOrder = gmshElement.getEntity().getElementType().getIntegrationOrder();
		this.elementType = gmshElement.getEntity().getElementType();
		setElementDegeneration(gmshElement);
		
		String anlModel = analysisModelH.getInsaneName();
		String cModel = constitutiveModelH.getInsaneName();
		elm = Element.createInstance(this.elmId);
		elm.setShape(new T3());
		elm.setLabel(Integer.toString(label));
		
    elm.setAnalysisModel(AnalysisModel.createInstance(anlModel));
    
    cm = ConstitutiveModel.createInstance(cModel, anlModel);
    elm.setConstitutiveModel(cm); 
	}
	
	 public InsaneElement(int label, GmshElement gmshElement, ConstitutiveModelH constitutiveModelH,
	     AnalysisModelH analysisModelH, ArrayList<Degeneration> Degenerations) throws Exception{
	   
	   
	    this.label = label;
	    this.elmId = "ParametricElement.Triangular";
	    shapeId = "T3";
	    
	     
	    this.constitutiveModelH = constitutiveModelH;
	    this.analysisModelH = analysisModelH;
	    this.integrationOrder = gmshElement.getEntity().getElementType().getIntegrationOrder();
	    this.elementType = gmshElement.getEntity().getElementType();
	    String degeneration = "";
	    
	    PhysicalName[] pnList = gmshElement.getEntity().getPhysicalNames();
	    boolean find = false;
	    for(int i = 0; i < pnList.length; i++) {
	      degeneration = pnList[i].getName();
	      if(degeneration.startsWith(Dictionary.DEGENERATION) && !find) {
	        find = true;
	        int initialIndex = degeneration.indexOf(":");
	        degeneration = degeneration.substring(initialIndex + 1).trim();
	        this.degeneration = degeneration;      
	      } else if (degeneration.startsWith(Dictionary.DEGENERATION) && find) {
	        throw new Exception();
	      }
	    }
	    
	    String anlModel = analysisModelH.getInsaneName();
	    String cModel = constitutiveModelH.getInsaneName();
	    elm = Element.createInstance(this.elmId);
	    elm.setShape(new T3());
	    elm.setLabel(Integer.toString(label));
	    
	    elm.setAnalysisModel(AnalysisModel.createInstance(anlModel));
	    
	    cm = ConstitutiveModel.createInstance(cModel, anlModel);
	    elm.setConstitutiveModel(cm); 
	    
	    for (Degeneration deg : Degenerations) {
        if (deg.getOriginalLabel().equals(degeneration)) {
          elm.addDegeneration(deg);
        }
      }
	    
	    String text = this.integrationOrder;
      StringTokenizer stk = new StringTokenizer(text, " ");
      int[] io = new int[stk.countTokens()];
      int i = 0;
      while (stk.hasMoreTokens()) {
        io[i] = Integer.parseInt(stk.nextToken());
        i++;
      }
	    ((ParametricElement) elm).setIntegrationOrder(io);

	  }
	
	private void setElementDegeneration(GmshElement gmshElement) throws Exception {
	  
		PhysicalName[] pnList = gmshElement.getEntity().getPhysicalNames();
		boolean find = false;
		for(int i = 0; i < pnList.length; i++) {
			String degeneration = pnList[i].getName();
			if(degeneration.startsWith(Dictionary.DEGENERATION) && !find) {
				find = true;
				int initialIndex = degeneration.indexOf(":");
				degeneration = degeneration.substring(initialIndex + 1).trim();
				this.degeneration = degeneration;	
				
			} else if (degeneration.startsWith(Dictionary.DEGENERATION) && find) {
				throw new Exception();
			}
		}
	}
	
	public String getInsaneClass() {
		return elementType.getInsaneElement();
	}
	
	public String getInsaneLabel() {
		return Integer.toString(label);
	}
	
	public String getInsaneIncidence() {
		String ans = "";
		for(int i = 0; i < incidence.length; i++) {
			ans += incidence[i].getLabel() + " ";
		}
		ans = ans.substring(0, ans.length() - 1);
		return ans;
	}
	
	public String getInsaneAnalysisModel() {
		return analysisModelH.getInsaneName();
	}
	
	public String getIntegrationOrder() {
		return integrationOrder;
	}
	
	public String getInsaneConstitutiveModel() {
		return constitutiveModelH.getInsaneName();
	}
	
	public String getDegeneration() {
		return degeneration;
	}

	public void setIncidence(InsaneNode[] incidence) {
		this.incidence = incidence;
	}

  public Element getElement() {
    // TODO Auto-generated method stub
    return elm;
  }
	
	
	

}
