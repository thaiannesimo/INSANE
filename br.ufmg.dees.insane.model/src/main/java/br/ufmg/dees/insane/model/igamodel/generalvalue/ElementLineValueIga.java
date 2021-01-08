package br.ufmg.dees.insane.model.igamodel.generalvalue;

import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.igamodel.shape.BernesteinBasis1D;

public class ElementLineValueIga extends ElementLineValue {
  
  /**
   * Constructs a new ElementLoad.
   */
  public ElementLineValueIga() {
    super();
  }

  /**
   * Constructs a new ElementLoad as a copy of the given one.
   * @param el the ElementLoad to be copied
   */
  public ElementLineValueIga(ElementValue el) {
    super(el);
    this.initShape();
  }


  
  /**
   * Return the shape for line loads.
   */
  public void initShape() {
    
      this.setShape(new BernesteinBasis1D());
      System.out.println("Arrumar poly");
      ((BernesteinBasis1D)this.getShape()).setPoly(1);

  }

}
