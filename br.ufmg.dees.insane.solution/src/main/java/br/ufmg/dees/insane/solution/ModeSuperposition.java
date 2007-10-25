/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.solution;

import java.util.Iterator;

import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.imodal.IIIModal;
import br.ufmg.dees.insane.util.imodal.IModal;
import br.ufmg.dees.insane.util.imodal.ISIModal;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing a modal solution.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */
public abstract class ModeSuperposition extends DynamicEquilibriumPath implements ModalSolution{

	private static final long serialVersionUID = 1L;

	/**The modal problem of this solution.*/
	protected IModal myModal;

	/**The modal problem of this solution used for reactions calculus.*/
	protected IModal myModal2;
	
	/**The principal displacements of this solution.*/
	protected IVector principalDisplacements;

	/**The principal accelerations of this solution.*/
	protected IVector principalAccelerations;

	/**The principal velocities of this soluiton.*/
	protected IVector principalVelocities;

	/**The damped natural frequencies of this solution.*/
	protected IVector omega;

	/**The damped omega of this solution.*/
	protected IVector omegad;

	/**The damp factor of this solution.*/
	protected IVector xi;

	/** The Damp Vector of this solution.*/
	protected IVector principalDampVector;

	/** The time integration vector of this solution.*/
	protected IVector timeIntegrationVector;

	/**
	 * The time integration order of this solution.<br>
	 * The value integrationOrder = 4 is said to be enough.<br>
	 * (It can be modified in the future)
	 */
	protected final byte integrationOrder = 4;

	/**The Jacobian of this solution.*/
	protected IVector jacobianVector;

	/**The force at the end of the integration step.*/
	protected IVector endForces;

	/**The status of the modal solution of a time integration.*/
	protected boolean solveModalProblem = true;

	/**The number of integration points.*/
	protected int numOfIntegrationPoints;
	
	//Matrices used
	private IMatrix cp;
	private IMatrix bp;
	private IMatrix ap;

	@Override
	public void execute() throws Exception{
		if (assembler.getSizeOfXu()!=0)	{

			cuu = assembler.getCuu();
			auu = assembler.getAuu();

			System.out.println("Solving for Load Combination "+ loadCombination.getLabel());

			//initializes the displacements and velocities
			assembler.setXp();
			assembler.setDerivedXp();
			this.x = assembler.getXu();
			this.derivedX = assembler.getDerivedXu();

			this.forces = new IMatrix(assembler.getSizeOfXu(), this.integrationOrder);

			//Solves the modal problem if not yet solved
			if(solveModalProblem) {
				this.modalSolver();
				this.initialAcceleration();
				assembler.setSecondDerivedXu(this.secondDerivedX);
				solveModalProblem=false;
				
				if (myModal instanceof IIIModal) {
					myModal2 = new IIIModal();
				} else if (myModal instanceof ISIModal) {
					myModal2 = new ISIModal();
				}
				myModal2.setNumOfModes(myModal.getNumOfModes());
				myModal2.setPrecision(myModal.getPrecision());
				myModal2.setModalProblem(assembler.getApp(), assembler.getCpp());
				myModal2.modalSolver();
			}
			
			//Persisting initial conditions
			this.currentStep = 0;
			timeVector[0] = 0.0;
			timeVector[1] = 0.0;
			assembler.update();
			this.hasChanged();
			this.setChanged();
			this.notifyObservers(this);

			this.timeIntegrationSteps(this.getEndTime());

			IVector aux = new IVector(assembler.getSizeOfXu());
			
			//Setting matrices used in reactions calculus
			cp = reactionsGlobalToPrincipal(assembler.getCpp());
			ap = new IMatrix(myModal2.getNumOfModes(), myModal2.getNumOfModes());
			ap.setIdentity();
			bp = new IMatrix(myModal2.getNumOfModes(), myModal2.getNumOfModes());
			for (int i=0; i<myModal2.getNumOfModes(); i++) {
				bp.setElement(i, i, principalDampVector.getElement(i));
			}
			
			for(currentStep=1; currentStep<=numMaxSteps; currentStep++) {

				this.updateTimeVectors(this.stepTimeVector());

				this.x = new IVector(assembler.getSizeOfXu());
				this.derivedX = new IVector(assembler.getSizeOfXu());
				this.secondDerivedX = new IVector(assembler.getSizeOfXu());

				//creating forces matrix
				for (int i=0; i<this.timeIntegrationVector.getSize(); i++) {
					assembler.initLoading();
					assembler.addLoading(loadCombination, timeIntegrationVector.getElement(i));
					aux = assembler.getNp();
					aux.add(assembler.getEp());
					aux.add(this.getPrescribedStateVarEqForces());
					this.forces.setColumn(i, aux);
				}

				aux = assembler.getNp();
				aux.add(assembler.getEp());
				aux.add(this.getPrescribedStateVarEqForces());
				this.endForces = aux;

				this.kinematicSolver();

				assembler.setXu(x);
				assembler.setDerivedXu(derivedX);
				assembler.setSecondDerivedXu(secondDerivedX);
				
				this.staticSolver();
				
				assembler.update();
				this.hasChanged();
				this.setChanged();
				this.notifyObservers(this);
			}
		}
		else {
			Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
			while (it.hasNext()){
				//TODO
			}
		}

	}

	/**
	 * Calculates the solution of the kinematic problem of this fem model.
	 */
	protected abstract void kinematicSolver();
	
	/**
	 * Calculates the solution of the modal problem of this fem model.
	 * The natural frequencies and damped natural frequencies are obtained here.
	 */
	protected void modalSolver() {
		myModal.setModalProblem(cuu, auu);
		myModal.modalSolver();
		omega = new IVector(myModal.getEigenValues());
		omegad = new IVector(myModal.getEigenValues());
		principalDampVector = new IVector(myModal.getNumOfModes());
		
		if (this.dampingType.equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
			for (int i=0; i<myModal.getNumOfModes(); i++) {
				omega.setElement(i, Math.sqrt(omega.getElement(i)));
				omegad.setElement(i, omega.getElement(i)*Math.sqrt(1-Math.pow(xi.getElement(i), 2)));
				principalDampVector.setElement(i, 2*omega.getElement(i)*xi.getElement(i));
			}
			
		}
		else if (this.dampingType.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
			buu = this.getRayleighDampingMatrix();
			xi = new IVector(myModal.getNumOfModes());
			for (int i=0; i<buu.getNumRow(); i++) {
				omega.setElement(i, Math.sqrt(omega.getElement(i)));
				principalDampVector.setElement(i, buu.getElement(i, i));
				xi.setElement(i, principalDampVector.getElement(i)/(2*omega.getElement(i)));
				omegad.setElement(i, omega.getElement(i)*Math.sqrt(1-Math.pow(xi.getElement(i), 2)));
			}
		}
	}
		
	@Override
	protected IMatrix getRayleighDampingMatrix() {
		IMatrix aux = new IMatrix(auu.getNumRow(), auu.getNumCol());
		aux.setIdentity();
		aux.scale(this.rayleighCoefficientA);
		IMatrix aux1 = this.globalToPrincipal(cuu);
		aux1.scale(this.rayleighCoefficientB);
		aux.add(aux1);
		return aux;
	}
	
	/** 
	 * Solves the static problems of the driver.
	 */
	protected void initialAcceleration() {
		//Initializes the principal values.
		principalDisplacements = new IVector(this.globalToPrincipal(x));
		principalVelocities = new IVector(this.globalToPrincipal(derivedX));
		principalAccelerations = new IVector(principalDirectionProjector(forces.getColumn(0)));

		IVector aux = new IVector(principalAccelerations.getSize());
		for(int i=0; i<myModal.getNumOfModes(); i++) {
			aux.setElement(i, -principalVelocities.getElement(i)*principalDampVector.getElement(i)-
					Math.pow(2,omega.getElement(i))*principalDisplacements.getElement(i));
		}
		principalAccelerations.sub(aux);
		secondDerivedX = new IVector(globalDirectionProjector(principalAccelerations));
	}
	
	/** 
	 * Returns the damped frequencies IVector of this Solution.
	 * @return omegad the IVector of this Solution.
	 */
	public IVector getOmegad() {
		return omegad;
	}

	/** 
	 * Sets the damped frequencies IVector of this Solution.
	 * @param aux The damped frequencies IVector to be set for this Solution.
	 */
	public void setOmegad(IVector aux) {
		omegad.set(aux);
	}

	/** 
	 * Returns the damp factor IVector of this Solution.
	 * @return xi the damp factor IVector of this Solution.
	 */
	public IVector getXi() {
		return xi;
	}

	/** 
	 * Sets the damp factor IVector of this Solution.
	 * @param aux The damp factor IVector to be set for this Solution.
	 */
	public void setXi(IVector aux) {
		xi = new IVector(aux);
	}

	/**
	 * Gets the Solution's Natural Frequencies.
	 * @return omega the natural frequencies vector of this solution.
	 */
	public IVector getNaturalFrequencies() {
		return omega;
	}

	/**
	 * Integrates the principal displacements.
	 * Calculates the Duhamel's integral per Gauss quadrature.
	 */
	protected void duhamel() {

		//Creates an instance of the Integrationpoint.
		GaussPoint intPoint = new GaussPoint();

		//weight, variable time, temporary variables to store the integrals
		double w, tau, intgl1, intgl2;
		double d = this.timeVector[1] - this.timeVector[0];

		intgl1=intgl2=0;

		int nem =myModal.getNumOfModes()-myModal.getNumOfNullEigenValues(); 

		//Calculates modal values.
		IVector ipd = new IVector(principalDisplacements);
		IVector ipv = new IVector(principalVelocities);
		IMatrix pf = new IMatrix(this.principalDirectionProjector(forces));
		IVector epf = new IVector(this.principalDirectionProjector(endForces));

		for (int i=0, j = myModal.getNumOfNullEigenValues(); i<nem; i++, j++) {			
			intgl1=intgl2=0;
			for (int k=0; k<integrationOrder; k++) {
				tau=timeIntegrationVector.getElement(k)-this.timeVector[0];
				w = intPoint.getWeight(integrationOrder-1, k);

				intgl1=pf.getElement(j, k)*Math.exp(-xi.getElement(j)*omega.getElement(j)*(d-tau))*
				Math.sin(omegad.getElement(j)*(d-tau))*jacobianVector.getElement(k)*w+intgl1;

				intgl2=pf.getElement(j, k)*Math.exp(-xi.getElement(j)*omega.getElement(j)*(d-tau))*
				(-xi.getElement(j)*omega.getElement(j)*Math.sin(omegad.getElement(j)*(d-tau))+
						omegad.getElement(j)*Math.cos(omegad.getElement(j)*(d-tau)))*jacobianVector.getElement(k)*w+intgl2;
			}

			principalDisplacements.setElement(j, intgl1/omegad.getElement(j)+ipd.getElement(j)*Math.exp(-xi.getElement(j)*
					omega.getElement(j)*d)*Math.cos(omegad.getElement(j)*d)+1/omegad.getElement(j)*(ipv.getElement(j)+
							xi.getElement(j)*omega.getElement(j)*ipd.getElement(j))*Math.exp(-xi.getElement(j)*omega.getElement(j)*d)*
							Math.sin(omegad.getElement(j)*d));

			principalVelocities.setElement(j, intgl2/omegad.getElement(j)+Math.exp(-xi.getElement(j)*omega.getElement(j)*d)*
					(-ipd.getElement(j)*(xi.getElement(j)*omega.getElement(j)*Math.cos(omegad.getElement(j)*d)+omegad.getElement(j)*
							Math.sin(omegad.getElement(j)*d))+1/omegad.getElement(j)*(ipv.getElement(j)+xi.getElement(j)*omega.getElement(j)*
									ipd.getElement(j))*(-xi.getElement(j)*omega.getElement(j)*Math.sin(omegad.getElement(j)*d)+
											omegad.getElement(j)*Math.cos(omegad.getElement(j)*d))));

			principalAccelerations.setElement(j, epf.getElement(j)-Math.pow(omega.getElement(j),2)*principalDisplacements.getElement(j)-
					2*xi.getElement(j)*omega.getElement(j)*principalVelocities.getElement(j));
		}
	}

	/**
	 * Integrates the principal displacements associated with rigid body motion.
	 */
	protected void rigidBodyIntegral() {

		//Creates an instance of the Integrationpoint
		GaussPoint intPoint1 = new GaussPoint();
		GaussPoint intPoint2 = new GaussPoint();

		//Initializes the inital principal values.
		IVector ipd = new IVector(principalDisplacements);
		IVector ipv = new IVector(principalVelocities);
		IMatrix pf = new IMatrix(this.principalDirectionProjector(forces));

		for(int i=0; i<myModal.getNumOfNullEigenValues(); i++) {
			for(int j=0; j<integrationOrder; j++) {
				for(int k=0; k<integrationOrder; k++) {
					principalDisplacements.setElement(i, intPoint1.getWeight(integrationOrder, j)*intPoint2.getWeight(integrationOrder, k)*pf.getElement(i,k)*
							jacobianVector.getElement(j)*jacobianVector.getElement(k)+principalDisplacements.getElement(i));
				}
				principalDisplacements.setElement(i,principalDisplacements.getElement(i)+(this.timeVector[1]-this.timeVector[0])*
						ipv.getElement(i)+ipd.getElement(j));
			}
		}
	}

	/**
	 * Obtains the projection of the vector in the principal directions.
	 * @return the projection of the given vector in the principal directions.
	 * @param the vectors to be projected.
	 */
	protected IVector principalDirectionProjector(IVector vector) {
		IMatrix aux1 = new IMatrix(myModal.getEigenVectors());
		IVector aux2 = new IVector(myModal.getEigenVectors().getNumCol());

		aux1.transpose();
		aux2.mul(aux1, vector);
		return aux2;
	}

	/**
	 * Obtains the projection of the vector gathered in a matrix in the principal directions.
	 * @return aux the projection of the given vector in the principal directions.
	 * @param the vectors to be projected.
	 */
	protected IMatrix principalDirectionProjector(IMatrix vectors) {
		IMatrix aux = new IMatrix(myModal.getNumOfModes(), vectors.getNumCol());
		aux.mulTransposeLeft(myModal.getEigenVectors(), vectors);
		return aux;
	}

	/**
	 * Obtains the projection of the vector in the principal directions.
	 * @return the projection of the given vector in the principal directions.
	 * @param the vectors to be projected.
	 */
	protected IVector globalToPrincipal(IVector vector) {
		int size = myModal.getNumOfModes();
		IVector xp = new IVector(size);

		for(int i=0; i<size; i++)
			xp.setElement(i, (myModal.getEigenVectors().getColumn(i).dot(vector))/
					myModal.getEigenVectors().getColumn(i).dot(myModal.getEigenVectors().getColumn(i)));

		return xp;
	}
	
	/**
	 * Diagonalizes the given matrix to the global directions.
	 * @return the given matrix diagonalized to the global directions
	 * @param the matrix to be diagonalized.
	 */
	protected IMatrix globalToPrincipal(IMatrix matrix) {
		IMatrix aux = new IMatrix(myModal.getNumOfModes(), matrix.getNumCol());
		aux.mulTransposeLeft(myModal.getEigenVectors(), matrix);
		IMatrix aux1 = new IMatrix(myModal.getNumOfModes(), myModal.getNumOfModes());
		aux1.mul(aux, myModal.getEigenVectors());
		return aux1;
	}
	
	/**
	 * Obtains the projection of the vector in the reactions principal directions.
	 * @return the projection of the given vector in the reactions principal directions.
	 * @param the vectors to be projected.
	 */
	protected IVector reactionsGlobalToPrincipal(IVector vector) {
		int size = myModal2.getNumOfModes();
		IVector xp = new IVector(size);

		for(int i=0; i<size; i++)
			xp.setElement(i, (myModal2.getEigenVectors().getColumn(i).dot(vector))/
					myModal2.getEigenVectors().getColumn(i).dot(myModal2.getEigenVectors().getColumn(i)));

		return xp;
	}
	
	/**
	 * Diagonalizes the given matrix to the reactions global directions.
	 * @return the given matrix diagonalized to the reactions global directions
	 * @param the matrix to be diagonalized.
	 */
	protected IMatrix reactionsGlobalToPrincipal(IMatrix matrix) {
		IMatrix aux = new IMatrix(myModal2.getNumOfModes(), matrix.getNumCol());
		aux.mulTransposeLeft(myModal2.getEigenVectors(), matrix);
		IMatrix aux1 = new IMatrix(myModal2.getNumOfModes(), myModal2.getNumOfModes());
		aux1.mul(aux, myModal2.getEigenVectors());
		return aux1;
	}
	
	/**
	 * Obtains the projection of a principal vector in the reactions global directions.
	 * @return aux the projection of the given principal vector in the reactions global directions.
	 * @param vector which is to be projected in the reactions global direction.
	 */
	protected IVector reactionsGlobalDirectionProjector(IVector vector) {
		IVector aux = new IVector(myModal2.getEigenVectors().getNumRow());
		aux.mul(myModal2.getEigenVectors(), vector);
		return aux;
	}
	
	/**
	 * Obtains the projection of a principal vector in the global directions.
	 * @return aux the projection of the given principal vector in the global directions.
	 * @param vector which is to be projected in the global direction.
	 */
	protected IVector globalDirectionProjector(IVector vector) {
		IVector aux = new IVector(myModal.getEigenVectors().getNumRow());
		aux.mul(myModal.getEigenVectors(), vector);
		return aux;
	}

	/**
	 * Obtains the projection of a principal vector gathered in a matrix in the global directions.
	 * @return vectors the projection of the given principal vectors in the global directions.
	 * @param vectors the principal vectors to be projected.
	 */
	protected IMatrix globalDirectionProjector(IMatrix vectors) {
		IMatrix aux = new IMatrix(myModal.getEigenVectors().getNumRow(), vectors.getNumCol());
		aux.mul(myModal.getEigenVectors(), vectors);
		return aux;
	}

	/** 
	 * Returns the principal damp IVector of this Solution.
	 * @return principalDampVector the of this Solution.
	 */
	public IVector getPrincipalDampVector() {
		return principalDampVector;
	}

	/** 
	 * Sets the principal damp IVector of this Solution.
	 * @param aux The principal damp IVector to be set for this Solution.
	 */
	public void setPrincipalDampVector(IVector aux) {
		principalDampVector = new IVector(aux);
	}

	protected void updateForcesMatrix(IMatrix aux)	{

		//auxiliary temporary variables.
		IVector aux1 = new IVector(integrationOrder);
		IntegrationPoint aux2 = new GaussPoint();
		IVector aux3 = new IVector(integrationOrder);

		for(int j=0; j<integrationOrder; j++) {
			aux3.set(aux.getColumn(j+1));

			//Calculates the force at the gauss points
			for(int i=0; i<integrationOrder; i++) {
				aux1.setElement(i, aux2.getCoord(integrationOrder, i));
			}

			aux3.set(aux3.polynomialCoeficients());
			aux.setColumn(j, aux1.polynomialEvaluation(aux3));
		}
		forces = new IMatrix(aux);
	}

	/** 
	 * Sets the time IVector of this Solution.
	 * @param aux The time IVector to be set for this Solution.
	 */
	protected void updateTimeVectors(IVector time) {
		IVector pc = new IVector(integrationOrder);		//polinomial coeficients that generates the time vector
		IntegrationPoint ip = new GaussPoint();			//the integration point
		IVector dpc = new IVector(integrationOrder-1);	//the polinomial coeficients of the derivated time vector polinomial	
		IVector aux = new IVector(integrationOrder); 	//auxiliary temporary variable.

		this.timeVector[0] = time.getElement(0);
		this.timeVector[1] = time.getElement(time.getSize()-1);

		//Calculates the time at the gauss points
		for(int i=0; i<integrationOrder; i++) {
			aux.setElement(i, ip.getCoord(integrationOrder-1, i));
		}

		pc.set(time.polynomialCoeficients());
		time.set(aux);
		timeIntegrationVector = new IVector(pc.polynomialEvaluation(time));

		//Calculates the time jacobian at gauss points
		for(int i=0; i<integrationOrder-1; i++)
			dpc.setElement(i,pc.getElement(i+1)*(i+1));
		jacobianVector = new IVector(dpc.polynomialEvaluation(timeIntegrationVector));
	}

	/**
	 * Calculates the number of integration steps of this driver.
	 */
	protected void timeIntegrationSteps() {
		this.numMaxSteps = Math.round(this.numOfIntegrationPoints/this.integrationOrder);
		if(Math.IEEEremainder(this.numOfIntegrationPoints-1, this.integrationOrder-1)<this.integrationOrder/2)
			this.numMaxSteps++;
	}

	/**
	 * Calculates the number of integration steps of this driver.
	 * @param get the global end time.
	 */
	protected void timeIntegrationSteps(double get) {
		this.numMaxSteps = (int)Math.round(get/this.getTimeStepLength());
		if(Math.IEEEremainder(get, this.getTimeStepLength())>1e-6)
			this.numMaxSteps++;

		actualDeltaTime = get/this.numMaxSteps;
	}

	/**
	 * Calculates the time vector for the current integration step.
	 * @return time this step time vector.
	 */
	protected IVector stepTimeVector() {
		double io = this.integrationOrder;
		IVector time = new IVector(this.integrationOrder);

		for(int i=0; i<this.integrationOrder; i++)
			time.setElement(i, actualDeltaTime*(currentStep-1+i/(io-1)));

		return time;
	}

	/**
	 * Returns the time vector of the current integration step.
	 * @return the time vector of the current integration step.
	 */
	protected IVector integrationTimeVector() {
		IVector aux1 = new IVector(this.integrationOrder);

		for(int i=0; i<this.integrationOrder; i++) {
			if(currentStep==this.numMaxSteps)
				aux1.setElement(this.integrationOrder-i, this.timeIntegrationVector.getElement(this.numOfIntegrationPoints-1-i));
			else
				aux1.setElement(i, this.timeIntegrationVector.getElement((currentStep-1)*(this.integrationOrder-1)+i));
		}

		return aux1;
	}

	/**
	 * Calculates the solution of the static problem of this fem model.
	 */
	public void staticSolver() throws Exception{
		IVector f = new IVector(myModal.getNumOfModes());
		
		IVector reactionsPrincipalDisplacements = new IVector(this.reactionsGlobalToPrincipal(x));
		IVector reactionsPrincipalVelocities = new IVector(this.reactionsGlobalToPrincipal(derivedX));
		IVector reactionsPrincipalAccelerations = new IVector(this.reactionsGlobalToPrincipal(secondDerivedX));
		
		f.mul(ap, reactionsPrincipalAccelerations);
		f.add(bp.mul(reactionsPrincipalVelocities));
		f.add(cp.mul(reactionsPrincipalDisplacements));
		
		IVector f2 = new IVector(reactionsGlobalDirectionProjector(f));
		
		f2.sub(assembler.getNu());
		f2.sub(assembler.getEu());
		f2.sub(this.getReactionsPrescribedStateVarEqForces());
		
		assembler.setNu(f2);
		assembler.setXp();
	}

	@Override
	public IModal getModalSolver() {
		return myModal;
	}

	@Override
	public void setModalSolver(IModal aux) {
		myModal = aux;
	}

	@Override
	public int getNumberOfModes() {
		return myModal.getNumOfModes();
	}

	@Override
	public double getPrecision() {
		return myModal.getPrecision();
	}

	@Override
	public void setNumberOfModes(int numberOfModes) {
		myModal.setNumOfModes(numberOfModes);		
	}

	@Override
	public void setPrecision(double precision) {
		myModal.setPrecision(precision);
	}

}