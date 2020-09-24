package br.ufmg.dees.insane.model.igamodel.load;

import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.shape.L1;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.L4;
import br.ufmg.dees.insane.model.igamodel.shape.BernesteinBasis1D;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis1D;

public class ElementLineLoadIga extends ElementLineLoad {
	
	private static final long serialVersionUID = 1L;

	  /**
	   * Constructs a new ElementLoad.
	   */
	  public ElementLineLoadIga() {
	    super();
	  }

	  /**
	   * Constructs a new ElementLoad as a copy of the given one.
	   * @param el the ElementLoad to be copied
	   */
	  public ElementLineLoadIga(ElementLoad el) {
	    super(el);
	    this.initShape();
	  }


	  
	  /**
	   * Return the shape for line loads.
	   */
	  public void initShape() {
	    
		    this.setShape(new BernesteinBasis1D());

	  }
	

}
