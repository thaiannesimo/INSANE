package br.ufmg.dees.insane.model.igamodel.load;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class EquivalentNodalValueIga extends EquivalentNodalValue {
	
	public EquivalentNodalValueIga(Element element, ElementLoad load) 
	{
	   super(element,load);
	}
	
	@Override
	public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
	    IMatrix cN = null;
	    IMatrix cE = ((QuadrilateralIga)this.getElement()).getcE();
	    IVector wE = ((QuadrilateralIga) this.getElement()).getWeightElement();
	    
	    IMatrix localDerivates = this.getElement().getShape().getDerivedShapeFunction(naturalCoords, cN,cE,wE);
	    IVector shape = this.getElement().getShape().getShapeFunction(naturalCoords, cN, cE, wE);
	    IMatrix n = this.getElement().getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
	    return n;
	  }

}
