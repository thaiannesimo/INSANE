package br.ufmg.dees.insane.model.femModel.problemDriver;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.element.LinkElement;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Silvestre
 * @since June 2012
 * 
 */
public class SpringLink extends Link {

	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	public SpringLink() {

	}

	/**
	 * Returns the label of this ProblemDriver.
	 * 
	 * @return The label of this ProblemDriver.
	 */
	public String getLabel() {
		return "Spring Link";
	}

	/**
	 * Mounts the problem equation's matrix C in global system. Parameters: e
	 * The element for which the matrix will be mounted Returns: a matrix with
	 * the C values
	 */
	public IMatrix getC(Element e) throws Exception {
		IMatrix C = new IMatrix(3, 3);
		return C;
	}

	/**
	 * Returns the local  tangent stiffness. Parameters: e The element for which the
	 * matrix will be mounted Returns: a matrix with the C values
	 */
	public IMatrix getLocaltangentC(LinkElement e, double slipX, double slipY,
			double slipZ) {
		IMatrix c = new IMatrix(3, 3);
		double[] tgMod = e.getTangenteModulus(slipX, slipY, slipZ);
		c.setElement(0, 0, tgMod[0]);
		for (int i = 0; i < tgMod.length; i++) {
			c.setElement(i, i, tgMod[i]);
		}

		return c;
	}

	/**
	 * Returns the local  tangent stiffness. Parameters: e The element for which the
	 * matrix will be mounted Returns: a matrix with the C values
	 */
	public IMatrix getLocalSecantC(LinkElement e, double slipX, double slipY,
			double slipZ) {
		IMatrix c = new IMatrix(3, 3);
		double[] tgMod = e.getSecantModulus(slipX, slipY, slipZ);
		c.setElement(0, 0, tgMod[0]);
		for (int i = 0; i < tgMod.length; i++) {
			c.setElement(i, i, tgMod[i]);
		}

		return c;
	}
	
	
	/**
	 * Mounts the problem equation's matrix R. Parameters: e The element for
	 * which the matrix will be mounted Returns: a matrix with the R values
	 */
	public IVector getE(Element e) {
		IVector E = new IVector(3);
		return E;
	}

	/**
	 * ????
	 */

	public IMatrix getIncrementalC(Element e) throws Exception {
		IMatrix C = new IMatrix(3, 3);
		return C;
	}

	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * ???
	 */

}
