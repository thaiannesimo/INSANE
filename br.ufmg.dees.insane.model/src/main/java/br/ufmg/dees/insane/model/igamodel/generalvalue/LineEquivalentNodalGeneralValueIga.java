package br.ufmg.dees.insane.model.igamodel.generalvalue;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ListIterator;

public class LineEquivalentNodalGeneralValueIga extends EquivalentNodalGeneralValueIga {
  
  public LineEquivalentNodalGeneralValueIga(Element element, ElementValue value) {
    super(element, value);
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
