/**
 * 
 */
package br.ufmg.dees.insane.util.eigenvaluesolver;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

/**
 * @author lapo
 *
 */
public class TestInverseIteration {

	//The mass matrix
	private IMatrix massMatrix;

	//The stiffness matrix
	private IMatrix stiffnessMatrix;
	
	//The modal solver
	private InverseIteration modalSolver;
	
	//The tollerance
	private double tollerance = 1.0E-8;

	/**
	 * @throws java.lang.Exception
	 */
	@Before
	public void setUp() throws Exception {
		//Setting the stiffness matrix
		this.stiffnessMatrix = new IMatrix(3, 3);
		this.stiffnessMatrix.setElement(0, 0, 2.0);
		this.stiffnessMatrix.setElement(0, 1, -1.0);
		this.stiffnessMatrix.setElement(0, 2, 0.0);

		this.stiffnessMatrix.setElement(1, 0, -1.0);
		this.stiffnessMatrix.setElement(1, 1, 2.0);
		this.stiffnessMatrix.setElement(1, 2, -1.0);

		this.stiffnessMatrix.setElement(2, 0, 0.0);
		this.stiffnessMatrix.setElement(2, 1, -1.0);
		this.stiffnessMatrix.setElement(2, 2, 2.0);

		//Setting the mass matrix
		this.massMatrix = new IMatrix(3, 3);
		this.massMatrix.setElement(0, 0, 1.0);
		this.massMatrix.setElement(0, 1, 0.0);
		this.massMatrix.setElement(0, 2, 0.0);

		this.massMatrix.setElement(1, 0, 0.0);
		this.massMatrix.setElement(1, 1, 1.0);
		this.massMatrix.setElement(1, 2, 0.0);

		this.massMatrix.setElement(2, 0, 0.0);
		this.massMatrix.setElement(2, 1, 0.0);
		this.massMatrix.setElement(2, 2, 1.0);
		
		//Initialization of the modal solver
		this.modalSolver = new InverseIteration();
		this.modalSolver.setModalProblem(this.stiffnessMatrix, this.massMatrix);
		this.modalSolver.setNumOfModes(3);
		this.modalSolver.setPrecision(1.0E-8);
		this.modalSolver.setSolverType(SolverType.Crout);
	}

	/**
	 * Test method for {@link br.ufmg.dees.insane.util.eigenvaluesolver.InverseIteration#modalSolver()}.
	 */
	@Test
	public void testModalSolver() {
		
		this.modalSolver.modalSolver();
		
		IVector naturalFrequencies = new IVector(modalSolver.getEigenValues());
		
		assertEquals(0.585786437626905, naturalFrequencies.getElement(0), this.tollerance);
		assertEquals(2.0, naturalFrequencies.getElement(1), this.tollerance);
		assertEquals(3.414213562373095, naturalFrequencies.getElement(2), this.tollerance);
		
		System.out.println(naturalFrequencies);
	}

}
