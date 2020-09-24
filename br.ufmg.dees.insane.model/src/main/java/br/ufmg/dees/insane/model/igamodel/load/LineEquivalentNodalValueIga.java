package br.ufmg.dees.insane.model.igamodel.load;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

public class LineEquivalentNodalValueIga extends EquivalentNodalValueIga {
	
	  public LineEquivalentNodalValueIga(Element element, ElementLoad load) {
		    super(element, load);
		  }
	  
	  @Override
	  public double getTransformationFactor(double[] naturalCoords) {

	    PointLoad pf;
	    IMatrix aux;
	    IVector n = new IVector(this.getElmLoad().getPointLoadsList().size());
	    IVector x = new IVector(this.getElmLoad().getPointLoadsList().size());
	    IVector y = new IVector(this.getElmLoad().getPointLoadsList().size());
	    IVector z = new IVector(this.getElmLoad().getPointLoadsList().size());

	    n.zero();
	    aux = (this.getElmLoad().getShape()).getDerivedShapeFunction(naturalCoords, null);
	    aux.getRow(0, n);
	    ListIterator<PointLoad> pfs = this.getElmLoad().getPointLoadsList().listIterator();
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
