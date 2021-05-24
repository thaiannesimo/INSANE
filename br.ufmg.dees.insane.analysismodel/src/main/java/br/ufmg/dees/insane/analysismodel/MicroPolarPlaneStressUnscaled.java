/**
 * 
 */
package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing an analysis model for a micropolar continuum
 * in a plane-stress state. This class is different from the 
 * {@link MicroPolarPlaneStress} class because here the internal 
 * bending length is embedded in the constitutive operator, i.e. 
 * the couple-stresses and the curvatures are not scaled by the 
 * internal bending length.
 * 
 * @author Lapo Gori
 * @since May 2021
 */
public class MicroPolarPlaneStressUnscaled extends MicroPolarPlane {

	private static final long serialVersionUID = 1L;

	public MicroPolarPlaneStressUnscaled() {}

	@Override
	public String getLabel() {
		return "MicroPolarPlaneStressUnscaled";
	}

	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = { "Strain_gxx", "Strain_gxy", 
				"Strain_gyx", "Strain_gyy", 
				"Strain_gxz", "Strain_gyz" };
		return dLabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "Stress_Sxx", "Stress_Sxy", 
				"Stress_Syx", "Stress_Syy", 
				"Stress_Sxz", "Stress_Syz" };
		return dLabels;
	}

	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(6, (3 * nNos));
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (3 * i), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 2), -n.getElement(i));
			b.setElement(2, (3 * i), dG.getElement(1, i));
			b.setElement(2, ((3 * i) + 2), n.getElement(i));
			b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
			b.setElement(4, ((3 * i) + 2), dG.getElement(0, i));
			b.setElement(5, ((3 * i) + 2), dG.getElement(1, i));
		}
		return b;
	}

	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		return e;
	}

	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(6, 6);
		double g = e.getElement(3, 3);
		double elast = e.getElement(0, 0);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		double lb = e.getElement(3, 0);

		d.setElement(0, 0, (elast / (1.0 - ni * ni)));
		d.setElement(0, 3, (elast * ni / (1.0 - ni * ni)));
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, (elast * ni / (1.0 - ni * ni)));
		d.setElement(3, 3, (elast / (1.0 - ni * ni)));
		d.setElement(4, 4, 2.0 * g * lb * lb);
		d.setElement(5, 5, 2.0 * g * lb * lb);
		return d;
	}

	//////////////////////////////////////////////////////////////////////////////////////
	/*
	 * Methods that guarantee the communication with the constitutive models framework
	 */
	//////////////////////////////////////////////////////////////////////////////////////

	// Constitutive Operators

	/**
	 * Returns the fourth-order tensor with dimension 6 that performs the operation <br>
	 * | sxx sxy 0 0 0     0 |       | exx exy 0  0 0   0 | <br>
	 * | syx syy 0 0 0     0 |       | eyx eyy 0  0 0   0 | <br>
	 * | 0    0  0 0 0     0 |   = E | 0    0 ezz 0 0   0 | <br>
	 * | 0    0  0 0 0    mxz|       | 0    0  0  0 0  kxz| <br>
	 * | 0    0  0 0 0    myz|       | 0    0  0 0  0  kyz| <br>
	 * | 0    0  0 0 0     0 |       | 0    0  0 0  0   0 | <br>
	 * 
	 * The only non-zero components of
	 * this tensor are: 
	 * <ul>
	 *     <li>E1111 = E/(1-v^2)</li>
	 *     <li>E1122 = Ev/(1-v^2)</li>
	 *     <li>E2211 = Ev/(1-v^2)</li>
	 *     <li>E2222 = E/(1-v^2)</li>
	 *     <li>E1212 = G + Gc</li>
	 *     <li>E1221 = G - Gc</li>
	 *     <li>E2112 = G - Gc</li>
	 *     <li>E2121 = G + Gc</li>
	 *     <li> E4646 = 2G Lb^2</li>
	 *     <li>E5656 = 2G Lb^2</li>
	 * </ul>   
	 */
	@Override
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {

		Tensor s = new Tensor(4, 6);

		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double gc = e.getElement(3, 1);
		double lb = e.getElement(3, 0);

		double k = el / (1.0 - v * v);

		s.setValue(1, 1, 1, 1, k);
		s.setValue(1, 1, 2, 2, k * v);
		s.setValue(2, 2, 1, 1, k * v);
		s.setValue(2, 2, 2, 2, k);
		s.setValue(1, 2, 1, 2, g + gc);
		s.setValue(1, 2, 2, 1, g - gc);
		s.setValue(2, 1, 1, 2, g - gc);
		s.setValue(2, 1, 2, 1, g + gc);
		s.setValue(4, 6, 4, 6, 2.0 * g * lb * lb);
		s.setValue(5, 6, 5, 6, 2.0 * g * lb * lb);

		return s;
	}

	/**
	 * For n = 1 returns the fourth-order tensor A with dimension 3 that performs the operation <br>
	 * | sxx sxy 0 |     | exx exy   0 | <br>
	 * | syx syy 0 | = A | eyx eyy   0 | <br>
	 * |  0   0  0 |     |  0   0  ezz | <br>
	 * with non-zero components 
	 * <ul>
	 *     <li>A1111 = E/(1-v^2)</li>
	 *     <li>A1122 = Ev/(1-v^2)</li>
	 *     <li>A2211 = Ev/(1-v^2)</li>
	 *     <li>A2222 = E/(1-v^2)</li>
	 *     <li>A1212 = G + Gc</li>
	 *     <li>A1221 = G - Gc</li>
	 *     <li>A2112 = G - Gc</li>
	 *     <li>A2121 = G + Gc</li>
	 * </ul>
	 * For n = 2 it returns the fourth-order tensor C with dimension 3 that performs the operation <br>
	 * | 0 0 mxz|     | 0 0 kxz| <br>
	 * | 0 0 myz| = C | 0 0 kyz|<br>
	 * | 0 0  0 |     | 0 0  0 | <br>
	 * with non-zero components 
	 * <ul>
	 *     <li>C1313 = 2G Lb^2</li>
	 *     <li>C2323 = 2G Lb^2</li>
	 * </ul> 
	 */
	@Override
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e, int n) {



		Tensor tn = new Tensor(4, 3);

		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double gc = e.getElement(3, 1);
		double lb = e.getElement(3, 0);

		double k = el / (1.0 - v * v);

		switch (n) {
		case 1:
			tn.setValue(1, 1, 1, 1, k);
			tn.setValue(1, 1, 2, 2, k * v);
			tn.setValue(2, 2, 1, 1, k * v);
			tn.setValue(2, 2, 2, 2, k);
			tn.setValue(1, 2, 1, 2, g + gc);
			tn.setValue(1, 2, 2, 1, g - gc);
			tn.setValue(2, 1, 1, 2, g - gc);
			tn.setValue(2, 1, 2, 1, g + gc);
			break;

		case 2:
			tn.setValue(1, 3, 1, 3, 2.0 * g * lb * lb);
			tn.setValue(2, 3, 2, 3, 2.0 * g * lb * lb);
			break;

		default:
			break;
		}

		return tn;
	}

	/**
	 * Returns the compliance matrix that performs the following operation: <br>
	 * | exx |   | 1/E      0             0       -v/E      0            0      | | sxx | <br>
	 * | exy |   |  0 (G+a)/(4G Gc) -(G-a)/(4G Gc)  0       0            0      | | sxy | <br>
	 * | eyx | = |  0 -(G-a)/(4G Gc) (G+a)/(4G Gc)  0       0            0      | | syx | <br>
	 * | eyy |   |-v/E      0             0        1/E      0            0      | | syy | <br>
	 * | kxz |   |  0       0             0         0   1/(2G Lb^2)      0      | | mxz | <br>
	 * | kyz |   |  0       0             0         0       0       1/(2G Lb^2) | | myz | <br>
	 */
	@Override
	public IMatrix getCompliance(IMatrix e) {

		IMatrix c = new IMatrix(6, 6);

		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double gc = e.getElement(3, 1);
		double lb = e.getElement(3, 0);

		double k = 1.0 / el;

		c.setElement(0, 0, k);
		c.setElement(0, 3, -v * k);
		c.setElement(1, 1, (g + gc) / (4.0 * g * gc));
		c.setElement(1, 2, -(g - gc) / (4.0 * g * gc));
		c.setElement(2, 1, -(g - gc) / (4.0 * g * gc));
		c.setElement(2, 2, (g + gc) / (4.0 * g * gc));
		c.setElement(3, 0, -v * k);
		c.setElement(3, 3, k);
		c.setElement(4, 4, 1.0 / (2.0 * g * lb * lb));
		c.setElement(5, 5, 1.0 / (2.0 * g * lb * lb));

		return c;
	}

	/**
	 * For n = 1, it returns the compliance matrix that performs the following operation: <br> 
	 * | exx |   | 1/E      0              0        -v/E | | sxx | <br> 
	 * | exy |   |  0  (G+a)/(4G Gc) -(G-a)/(4G Gc)   0  | | sxy | <br> 
	 * | eyx | = |  0  -(G-a)/(4G Gc) (G+a)/(4G Gc)   0  | | syx | <br> 
	 * | eyy |   |-v/E      0              0         1/E | | syy | <br> 
	 * For n = 2, it returns the compliance matrix that performs the following operation: <br>
	 * | kxz | | 1/(2G Lb^2)       0     | | mxz |
	 * | kyz | |      0      1/(2G Lb^2) | | myz |
	 */
	@Override
	public IMatrix getCompliance(IMatrix e, int n) {

		IMatrix c;

		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double gc = e.getElement(3, 1);
		double lb = e.getElement(3, 0);

		double k = 1.0 / el;

		switch (n) {
		case 1:
			c = new IMatrix(4, 4);
			c.setElement(0, 0, k);
			c.setElement(0, 3, -v * k);
			c.setElement(1, 1, (g + gc) / (4.0 * g * gc));
			c.setElement(1, 2, -(g - gc) / (4.0 * g * gc));
			c.setElement(2, 1, -(g - gc) / (4.0 * g * gc));
			c.setElement(2, 2, (g + gc) / (4.0 * g * gc));
			c.setElement(3, 0, -v * k);
			c.setElement(3, 3, k);
			break;

		case 2:
			c = new IMatrix(2, 2);
			c.setElement(0, 0, 1.0 / (2.0 * g * lb * lb));
			c.setElement(1, 1, 1.0 / (2.0 * g * lb * lb));
			break;

		default:
			break;
		}

		return null;
	}

	/**
	 * Returns the compliance tensor, i.e. the tensor that performs the operation: <br>
	 * | exx exy  0  0 0  0 |     | sxx sxy 0 0 0  0 | <br>
	 * | eyx eyy  0  0 0  0 |     | syx syy 0 0 0  0 | <br>
	 * |  0   0  ezz 0 0  0 | = C |  0   0  0 0 0  0 | <br>
	 * |  0   0   0  0 0 kxz|     |  0   0  0 0 0 mxz| <br>
	 * |  0   0   0  0 0 kyz|     |  0   0  0 0 0 myz| <br>
	 * |  0   0   0  0 0  0 |     |  0   0  0 0 0  0 | <br>
	 * The only non-zero components of this tensor are: 
	 * <ul>
	 *     <li>C1111 = 1/E</li>
	 *     <li>C1122 = -v/E</li>
	 *     <li>C2211 = -v/E</li>
	 *     <li>C2222 = 1/E</li>
	 *     <li>C1212 = (G + Gc)/(4G Gc)</li>
	 *     <li>C1221 = - (G - Gc)/(4G Gc)</li>
	 *     <li>C2112 = - (G - Gc)/(4G Gc)</li>
	 *     <li>C2121 = (G + Gc)/(4G Gc)</li>
	 *     <li>C4646 = 1/(2G Lb^2)</li>
	 *     <li>C5656 = 1/(2G Lb^2)</li>
	 * </ul>
	 * //TODO See if ezz must be considered C3311 = -v/E ??? C3322 = -v/E ???
	 */
	@Override
	public Tensor getComplianceTensor(IMatrix e) {


		Tensor c = new Tensor(4, 6);

		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double gc = e.getElement(3, 1);
		double lb = e.getElement(3, 0);

		double k = 1.0 / el;

		c.setValue(1, 1, 1, 1, k);
		c.setValue(1, 1, 2, 2, -k * v);
		c.setValue(2, 2, 1, 1, -k * v);
		c.setValue(2, 2, 2, 2, k);
		c.setValue(1, 2, 1, 2, (g + gc) / (4.0 * g * gc));
		c.setValue(1, 2, 2, 1, -(g - gc) / (4.0 * g * gc));
		c.setValue(2, 1, 1, 2, -(g - gc) / (4.0 * g * gc));
		c.setValue(2, 1, 2, 1, (g + gc) / (4.0 * g * gc));
		c.setValue(4, 6, 4, 6, 1.0 / (2.0 * g * lb * lb));
		c.setValue(5, 6, 5, 6, 1.0 / (2.0 * g * lb * lb));

		// c.setValue(3, 3, 1, 1, -k * v); //???
		// c.setValue(3, 3, 2, 2, -k * v); //???

		return c;
	}

	@Override
	public IMatrix getComplianceTensor(IMatrix e, int n) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	// Tensors and Vectors of Internal Variables

	/**
	 * Returns the 6 x 6 matrix: <br> 
	 * | exx exy 0 0 0  0 | <br>
	 * | eyx eyy 0 0 0  0 | <br>
	 * |  0   0  0 0 0  0 | <br>
	 * |  0   0  0 0 0 kxz| <br>
	 * |  0   0  0 0 0 kyz| <br>
	 * |  0   0  0 0 0  0 | <br>
	 * taking he values from the vector:<br>
	 * [exx exy eyx eyy kxz kyz]
	 */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {

		IMatrix tn = new IMatrix(6, 6);

		tn.setElement(0, 0, a.getElement(0)); // exx
		tn.setElement(0, 1, a.getElement(1)); // exy
		tn.setElement(1, 0, a.getElement(2)); // eyx
		tn.setElement(1, 1, a.getElement(3)); // eyy

		tn.setElement(3, 5, a.getElement(4)); // kxz
		tn.setElement(4, 5, a.getElement(5)); // kyz

		return tn;

	}

	/**
	 * For n = 1, expands the vector <br>
	 * [exx exy eyx eyy] <br>
	 * to the 3x3 matrix<br>
	 * | exx exy 0 | <br>
	 * | eyx eyy 0 | <br>
	 * |  0   0  0 |<br>
	 * representing the strain tensor gamma. For n = 2, expands the vector<br> 
	 * [kxz kyz] <br>
	 * to the 3x3 matrix <br> 
	 * | 0 0 kxz| <br>
	 * | 0 0 kyz| <br>
	 * | 0 0  0 | <br>
	 * representing the micro-curvature tensor kappa.
	 */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a, int n) {

		IMatrix tn = new IMatrix(3, 3);

		if (n == 1) {

			tn.setElement(0, 0, a.getElement(0)); // exx
			tn.setElement(0, 1, a.getElement(1)); // exy
			tn.setElement(1, 0, a.getElement(2)); // eyx
			tn.setElement(1, 1, a.getElement(3)); // eyy

		} else if (n == 2) {

			tn.setElement(0, 2, a.getElement(0)); // kxz
			tn.setElement(1, 2, a.getElement(1)); // kyz 
		}

		return tn;

	}

	/**
	 * Returns the vector <br>
	 * [exx exy eyx eyy kxz kyz] <br>
	 * taking the values from the 6 x 6 matrix <br>
	 * | exx exy 0 0 0  0 | <br>
	 * | eyx eyy 0 0 0  0 | <br>
	 * |  0   0  0 0 0  0 | <br>
	 * |  0   0  0 0 0 kxz| <br>
	 * |  0   0  0 0 0 kyz| <br>
	 * |  0   0  0 0 0  0 |
	 */
	@Override
	public IVector getActiveInternalVariablesVector(IMatrix a) {

		IVector vec = new IVector(6);

		vec.setElement(0, a.getElement(0, 0)); // exx
		vec.setElement(1, a.getElement(0, 1)); // exy
		vec.setElement(2, a.getElement(1, 0)); // eyx
		vec.setElement(3, a.getElement(1, 1)); // eyy

		vec.setElement(4, a.getElement(3, 5)); // kxz Lf
		vec.setElement(5, a.getElement(4, 5)); // kyz Lf

		return vec;
	}

	/**
	 * For n = 1, returns the vector <br>
	 * [exx exy eyx eyy] <br>
	 * associated to the 3x3 matrix <br>
	 * | exx exy 0 | <br>
	 * | eyx eyy 0 | <br>
	 * |  0   0  0 | <br>
	 * representing the strain tensor gamma. For n = 2, returns the vector <br>
	 * [kxz kyz] <br>
	 * associated to the 3x3 matrix <br>
	 * | 0 0 kxz| <br>
	 * | 0 0 kyz| <br>
	 * | 0 0  0 | <br>
	 * representing the micro-curvature tensor kappa.
	 */
	@Override
	public IVector getActiveInternalVariablesVector(IMatrix a, int n) {


		IVector vec = null;

		if (n == 1) {

			vec = new IVector(4);

			vec.setElement(0, a.getElement(0, 0)); // exx
			vec.setElement(1, a.getElement(0, 1)); // exy
			vec.setElement(2, a.getElement(1, 0)); // eyx
			vec.setElement(3, a.getElement(1, 1)); // eyy

		} else if (n == 2) {

			vec = new IVector(2);

			vec.setElement(0, a.getElement(0, 2)); // kxz
			vec.setElement(1, a.getElement(1, 2)); // kyz
		}

		return vec;
	}

	/**
	 * Returns the 6 x 6 matrix <br>
	 * | exx exy  0  0 0  0 | <br>
	 * | eyx eyy  0  0 0  0 | <br>
	 * |  0   0  ezz 0 0  0 | <br>
	 * |  0   0   0  0 0 kxz| <br>
	 * |  0   0   0  0 0 kyz| <br>
	 * |  0   0   0  0 0  0 | <br>
	 * taking the values from the vector <br>
	 * [exx exy eyx eyy kxz kyz] <br>
	 * where the term ezz is calculated as <br>
	 * v * (exx + eyy) / (v - 1)
	 */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {

		IMatrix tn = new IMatrix(6, 6);

		tn.setElement(0, 0, a.getElement(0)); // exx
		tn.setElement(0, 1, a.getElement(1)); // exy
		tn.setElement(1, 0, a.getElement(2)); // eyx
		tn.setElement(1, 1, a.getElement(3)); // eyy

		double poisson = b.getElement(0, 1);
		double aux = poisson * (a.getElement(0) + a.getElement(3)) / (poisson - 1.0);
		tn.setElement(2, 2, aux); // ezz

		tn.setElement(3, 5, a.getElement(4)); // kxz
		tn.setElement(4, 5, a.getElement(5)); // kyz

		return tn;

	}

	/**
	 * For n = 1, it returns the 3 x 3 matrix <br>
	 * | exx exy  0 | <br>
	 * | eyx eyy  0 | <br>
	 * |  0   0  ezz| <br>
	 * taking he values from the vector <br>
	 * [exx exy eyx eyy kxz kyz] <br>
	 * where the term ezz is calculated as <br>
	 * v * (exx + eyy) / (v - 1) <br>
	 * For n = 2, it returns the 3 x 3 matrix <br>
	 * | 0 0 kxz| <br>
	 * | 0 0 kyz| <br>
	 * | 0 0  0 | <br>
	 * taking the values from the vector <br>
	 * [exx exy eyx eyy kxz kyz]
	 */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b, int n) {

		IMatrix tn = new IMatrix(3, 3);

		switch (n) {
		case 1:
			tn.setElement(0, 0, a.getElement(0)); // exx
			tn.setElement(0, 1, a.getElement(1)); // exy
			tn.setElement(1, 0, a.getElement(2)); // eyx
			tn.setElement(1, 1, a.getElement(3)); // eyy

			double poisson = b.getElement(0, 1);
			double aux = poisson * (a.getElement(0) + a.getElement(3)) / (poisson - 1.0);
			tn.setElement(2, 2, aux); // ezz
			break;

		case 2:
			tn.setElement(0, 2, a.getElement(4)); // kxz 
			tn.setElement(1, 2, a.getElement(5)); // kyz 
			break;

		default:
			break;
		}
		return null;
	}

	/**
	 * Returns the vector <br>
	 * [sxx sxy syx syy mxz myz] <br>
	 * taking the values from the 6 x 6 matrix <br>
	 * | sxx sxy 0 0 0  0 | <br>
	 * | syx syy 0 0 0  0 | <br>
	 * |  0   0  0 0 0  0 | <br>
	 * |  0   0  0 0 0 mxz| <br>
	 * |  0   0  0 0 0 myz| <br>
	 * |  0   0  0 0 0  0 |
	 */
	@Override
	public IVector getActiveDualInternalVariablesVector(IMatrix a) {

		IVector vec = new IVector(6);

		vec.setElement(0, a.getElement(0, 0)); // sxx
		vec.setElement(1, a.getElement(0, 1)); // sxy
		vec.setElement(2, a.getElement(1, 0)); // syx
		vec.setElement(3, a.getElement(1, 1)); // syy

		vec.setElement(4, a.getElement(3, 5)); // mxz 
		vec.setElement(5, a.getElement(4, 5)); // myz 

		return vec;
	}

	/**
	 * Reduce a fourth-order tensor with dimension equal to 6 to a 6 x 6 matrix, 
	 * compatible with the format <br>
	 * | sxx |          | exx | <br>
	 * | sxy |          | exy | <br>
	 * | syx | = Matrix | eyx | <br>
	 * | syy |          | eyy | <br>
	 * | mxz |          | kxz | <br>
	 * | myz |          | kxz |
	 */
	@Override
	public IMatrix reduceToMatrix(Tensor tn) {


		IMatrix s = new IMatrix(6, 6);

		// sxx
		s.setElement(0, 0, tn.getValue(1, 1, 1, 1));
		s.setElement(0, 1, tn.getValue(1, 1, 1, 2));
		s.setElement(0, 2, tn.getValue(1, 1, 2, 1));
		s.setElement(0, 3, tn.getValue(1, 1, 2, 2));
		s.setElement(0, 4, tn.getValue(1, 1, 4, 6));
		s.setElement(0, 5, tn.getValue(1, 1, 5, 6));

		// sxy
		s.setElement(1, 0, tn.getValue(1, 2, 1, 1));
		s.setElement(1, 1, tn.getValue(1, 2, 1, 2));
		s.setElement(1, 2, tn.getValue(1, 2, 2, 1));
		s.setElement(1, 3, tn.getValue(1, 2, 2, 2));
		s.setElement(1, 4, tn.getValue(1, 2, 4, 6));
		s.setElement(1, 5, tn.getValue(1, 2, 5, 6));

		// syx
		s.setElement(2, 0, tn.getValue(2, 1, 1, 1));
		s.setElement(2, 1, tn.getValue(2, 1, 1, 2));
		s.setElement(2, 2, tn.getValue(2, 1, 2, 1));
		s.setElement(2, 3, tn.getValue(2, 1, 2, 2));
		s.setElement(2, 4, tn.getValue(2, 1, 4, 6));
		s.setElement(2, 5, tn.getValue(2, 1, 5, 6));

		// syy
		s.setElement(3, 0, tn.getValue(2, 2, 1, 1));
		s.setElement(3, 1, tn.getValue(2, 2, 1, 2));
		s.setElement(3, 2, tn.getValue(2, 2, 2, 1));
		s.setElement(3, 3, tn.getValue(2, 2, 2, 2));
		s.setElement(3, 4, tn.getValue(2, 2, 4, 6));
		s.setElement(3, 5, tn.getValue(2, 2, 5, 6));

		// mxz
		s.setElement(4, 0, tn.getValue(4, 6, 1, 1));
		s.setElement(4, 1, tn.getValue(4, 6, 1, 2));
		s.setElement(4, 2, tn.getValue(4, 6, 2, 1));
		s.setElement(4, 3, tn.getValue(4, 6, 2, 2));
		s.setElement(4, 4, tn.getValue(4, 6, 4, 6));
		s.setElement(4, 5, tn.getValue(4, 6, 5, 6));

		// myz
		s.setElement(5, 0, tn.getValue(5, 6, 1, 1));
		s.setElement(5, 1, tn.getValue(5, 6, 1, 2));
		s.setElement(5, 2, tn.getValue(5, 6, 2, 1));
		s.setElement(5, 3, tn.getValue(5, 6, 2, 2));
		s.setElement(5, 4, tn.getValue(5, 6, 4, 6));
		s.setElement(5, 5, tn.getValue(5, 6, 5, 6));

		return s;
	}

	@Override
	public IMatrix reduceToMatrix(Tensor tn, int n) {
		// TODO
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors) {
		// TODO
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors, int n) {
		// TODO
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors) {
		// TODO
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors, int n) {
		// TODO
		throw new UnsupportedOperationException("Operation not supported");
	}

}
