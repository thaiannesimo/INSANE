package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Iterator;
import java.util.ListIterator;

public class PhysicallyNonLinearDiscreteCrack extends PhysicallyNonLinear{
  
  private static final long serialVersionUID = 1L;
  
  public String getLabel() {
    return "PhysicallyNonLinearDiscreteCrack";
  }

  public IVector getF(Element e) throws Exception {
    IVector internalForce = super.getF(e);

    Iterator<ElementNode> iterator = e.getIncidence().iterator();

    while (iterator.hasNext()) {
      ElementNode aPoint = iterator.next();
      IPoint3d naturalCoordsC = e.getNaturalCoords(aPoint);
      double[] coords = naturalCoordsC.getCoords();
      IVector strain = e.getPointInternalVariables(coords);
      PrescribedDegeneration dgn = (PrescribedDegeneration) aPoint.getNodeValues().get(Node.NODAL_DEGENERATION);
      dgn.setMaterial(e.getDegenerations().get(0).getMaterial());
      
      IVector stress = ((ParametricElement) e).getDegenerationDualInternalVariables(dgn);
    }

    return internalForce;

  }
  
}
