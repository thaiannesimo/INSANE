package br.ufmg.dees.insane.model.gfemmodel.newgeneralvalue;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with a dual value prescribed in a line
 * of an element.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira modified by Larissa Novelli
 * @since May 2011
 */
public class NewLineEquivalentNodalGeneralValue extends NewEquivalentNodalGeneralValue {

  /**
   * The constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in a line of the element
   */
  public NewLineEquivalentNodalGeneralValue(Element element, ElementValue load) {
    super(element, load);
  }

  @Override
  public double getTransformationFactor(double[] naturalCoords) {

    PointValue pf;
    IMatrix aux;
    IVector n = new IVector(this.getElmValue().getPointValuesList().size());
    IVector x = new IVector(this.getElmValue().getPointValuesList().size());
    IVector y = new IVector(this.getElmValue().getPointValuesList().size());
    IVector z = new IVector(this.getElmValue().getPointValuesList().size());

    n.zero();
    aux = (this.getElmValue().getShape()).getDerivedShapeFunction(naturalCoords, null);
    aux.getRow(0, n);
    ListIterator<PointValue> pfs = this.getElmValue().getPointValuesList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      x.setElement(i, ((pf.getCoord()).getX()));
      y.setElement(i, ((pf.getCoord()).getY()));
      z.setElement(i, ((pf.getCoord()).getZ()));
      i++;
    }
    double delX = n.dot(x); // n x x
    double delY = n.dot(y); // n x y
    double delZ = n.dot(z); // n x z

    return (Math.sqrt((delX * delX) + (delY * delY) + (delZ * delZ)));
  }

}
