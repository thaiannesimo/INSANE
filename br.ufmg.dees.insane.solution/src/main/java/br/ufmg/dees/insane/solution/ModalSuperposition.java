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
import br.ufmg.dees.insane.util.SingularMatrixException;
import br.ufmg.dees.insane.util.imodal.IModal;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing a modal solution.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */
public abstract class ModalSuperposition extends DynamicEquilibriumPath implements ModalSolution{

	private static final long serialVersionUID = 1L;

	/**The modal problem of this solution.*/
	protected IModal myModal;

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
		
	/**
	 * @return the numOfIntegrationPoints
	 */
	/*	public int getNumOfIntegrationPoints() {
		return numOfIntegrationPoints;
	}
	 */
	/**
	 * @param numOfIntegrationPoints the numOfIntegrationPoints to set
	 */
	/*	public void setNumOfIntegrationPoints(int numOfIntegrationPoints) {
		this.numOfIntegrationPoints = numOfIntegrationPoints;
	}
	 */
	/**
	 * @return the integrationSteps
	 */
	/*	public int getIntegrationSteps() {
		return integrationSteps;
	}
	 */
	/**
	 * @param integrationSteps the integrationSteps to set
	 */
	/*	public void setIntegrationSteps(int integrationSteps) {
		this.integrationSteps = integrationSteps;
	}*/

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

	@Override
	public void execute() throws Exception{

		try	{
			if (assembler.getSizeOfXu()!=0)	{

				cuu = assembler.getCuu();
				auu = assembler.getAuu();
								
				Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
				while (it.hasNext()){
					LoadCombination lcomb = it.next();
					System.out.println("Solving for Load Combination "+lcomb.getLabel());

					this.timeIntegrationSteps(this.getEndTime());
					
					this.forces = new IMatrix(assembler.getSizeOfXu(), this.integrationOrder);
					IVector aux = new IVector(assembler.getSizeOfXu());
					
					//initializes the displacements
					//this.x = assembler.getXp();
					this.x = assembler.getXu();
					//initializes the velocities
					//this.derivedX = assembler.getDerivedXp();
					this.derivedX = assembler.getDerivedXu();

					//assembler.update();

					for(currentStep=1; currentStep<=numMaxSteps; currentStep++) {

						this.updateTimeVectors(this.stepTimeVector());
						
						//creating forces matrix
						for (int i=0; i<this.timeIntegrationVector.getSize(); i++) {
							assembler.initLoading();
							assembler.addLoading(lcomb, timeIntegrationVector.getElement(i));
							aux = assembler.getNp();
							aux.add(assembler.getEp());
							//TODO adicionar forcas nodais equivalente a
							//aceleracoes, velocidades e deslocamentos iniciais 
							this.forces.setColumn(i, aux);
						}
						
						aux = assembler.getNp();
						aux.add(assembler.getEp());
						//TODO adicionar forcas nodais equivalente a
						//aceleracoes, velocidades e deslocamentos iniciais
						this.endForces = aux;
						
						this.kinematicSolver();
						
						assembler.setXu(x);
						assembler.setDerivedXu(derivedX);
						assembler.setSecondDerivedXu(secondDerivedX);

						assembler.update();
						this.hasChanged();
						this.setChanged();
						this.notifyObservers(this);
					}
				}
			}
			else {
				Iterator<LoadCombination> it = this.assembler.getModel().getLoadCombinationsList().iterator();
				while (it.hasNext()){
					//TODO
				}
			}

		} 
		catch (SingularMatrixException e) {
			throw (e);
		} 
		catch (Exception e1) {
			System.out.println("An exception occured during model analysis.");
			System.out.println(e1.getClass());
		}
	}	

	/**
	 * Calculates the solution of the modal problem of this fem model.
	 * The natural frequencies and damped natural frequencies are obtained here.
	 */
	protected void kinematicSolver() {
		myModal.setModalProblem(cuu, auu);
		myModal.modalSolver();
		this.calculateXi();
		omega = new IVector(myModal.getEigenValues());
		omegad = new IVector(myModal.getEigenValues());
		principalDampVector = new IVector(xi);
		for (int i=0; i<myModal.getNumOfModes(); i++) {
			omega.setElement(i, Math.sqrt(omega.getElement(i)));
			omegad.setElement(i, omega.getElement(i)*Math.sqrt(1-Math.pow(xi.getElement(i), 2)));
			principalDampVector.setElement(i, 2*omega.getElement(i)*principalDampVector.getElement(i));
		}
	}

	/**
	 * Creates damping matrix accordingly to damping type
	 */
	protected void calculateXi() {
		if (this.dampingType.equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
			//xi has been already set by persistence
		} 
		else if (this.dampingType.equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
			buu = new IMatrix(auu);
			buu.scale(this.rayleighCoefficientA);
			IMatrix aux = cuu;
			aux.scale(this.rayleighCoefficientB);
			buu.add(aux);
			buu = this.principalDirectionProjector(buu);
			xi = new IVector(buu.getNumRow());
			for (int i=0; i<buu.getNumRow(); i++) {
				xi.setElement(i, buu.getElement(i, i));
			}	
		}
		else {
			xi = new IVector(this.myModal.getNumOfModes());
		}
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

		/*Creates an instance of the Integrationpoint.*/
		GaussPoint intPoint = new GaussPoint();

		//weight, variable time, temporary variables to store the integrals
		double w, tau, intgl1, intgl2;
		//delta time
		double d = this.timeVector.getElement(1)-this.timeVector.getElement(0);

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
				tau=timeIntegrationVector.getElement(k)-this.timeVector.getElement(0);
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
				principalDisplacements.setElement(i,principalDisplacements.getElement(i)+(this.timeVector.getElement(1)-this.timeVector.getElement(0))*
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

		this.timeVector.setElement(0, time.getElement(0));
		this.timeVector.setElement(1, time.getElement(time.getSize()-1));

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
	 * Sets the time IVector of this Solution.
	 * @param tes The time at the end of this integration step
	 * @param dt the delta in time.
	 */
	/*	public void updateTimeIntegrationVectors(double tes, double dt) {
		timeIntegrationVector = new IVector(integrationOrder);
		jacobianVector = new IVector(integrationOrder);

		IntegrationPoint aux4 = new GaussPoint();

		double a=dt/2;
		double b=(2*tes+dt)/2;

		for(int i=0; i<integrationOrder; i++) {
			timeIntegrationVector.setElement(i, a*aux4.getCoord(integrationOrder, i)+b);
			jacobianVector.setElement(i, a);
		}	
	}*/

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
	 * Returns the jacobian IVector of this Solution.
	 * @return jacobianVector the of this Solution.
	 */
	/*	public IVector getJacobianVector() {
		return jacobianVector;
	}*/

	/**
	 * Returns the integration order of this solution.
	 * @return integrationOrder of this solution.
	 */
	/*	public byte getIntegrationOrder() {
		return integrationOrder;
	}*/

	/**
	 * Returns endF, the force at the end of the integration step.
	 * @return endF of this solution.
	 */
	/*	public IVector getEndForce() {
		return endF;
	}*/

	/**
	 * Sets endF, the force at the end of the integration step.
	 * @param aux the value to be set for the endF of this integration step.
	 */
	/*	public void setEndForce(IVector aux) {
		endF=aux;
	}*/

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