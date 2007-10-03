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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.imodal.IModal;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing a modal solution.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */
public abstract class ModalSuperposition extends DynamicEquilibriumPath {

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

	/**The time integration order of this solution.*/
	protected byte integrationOrder;

	/**The Jacobian of this solution.*/
	protected IVector jacobianVector;

	/**The force at the end of the integration step.*/
	protected IVector endF;

	/**The status of the modal solution of a time integration.*/
	protected boolean solveModalProblem = true;
	
	/**The number of integration steps.*/
	protected int integrationSteps;
	
	/**The number of integration points.*/
	protected int numOfIntegrationPoints;
	
	/**
	 * @return the numOfIntegrationPoints
	 */
	public int getNumOfIntegrationPoints() {
		return numOfIntegrationPoints;
	}

	/**
	 * @param numOfIntegrationPoints the numOfIntegrationPoints to set
	 */
	public void setNumOfIntegrationPoints(int numOfIntegrationPoints) {
		this.numOfIntegrationPoints = numOfIntegrationPoints;
	}

	/**
	 * @return the integrationSteps
	 */
	public int getIntegrationSteps() {
		return integrationSteps;
	}

	/**
	 * @param integrationSteps the integrationSteps to set
	 */
	public void setIntegrationSteps(int integrationSteps) {
		this.integrationSteps = integrationSteps;
	}

	/** 
	 * Solves the static problems of the driver.
	 */
	public void initialAcceleration() {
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
		
		this.timeIntegrationSteps(this.getGlobalEndTime());
		
		IMatrix aux = new IMatrix(assembler.getSizeOfXu(), this.getIntegrationOrder());
		IVector aux1 = new IVector(assembler.getSizeOfXu());
		
		cuu = assembler.getCuu();
		auu = assembler.getAuu();
		
		//initializes the displacements
		this.x = assembler.getXp();
		//initializes the velocities
		this.derivedX = assembler.getDerivedXp();
						
		assembler.update();

		for(currentStep=1; currentStep<=numMaxSteps; currentStep++) {
			
			this.updateTimeVectors(this.stepTimeVector());
			//aux.set(this.reducedNodalForceMatrix(this.getTimeVector()));
			//aux.add(this.reducedEquivalentForceMatrix(this.getTimeVector()));
			//aux.add(this.reducedPreDisplacementEquivalentForceMatrix(this.getTimeVector()));
			this.forces = aux;
			
			//aux1.set(this.reducedNodalForceVector(this.getEndTime()));
			//aux1.add(this.reducedEquivalentForceVector(this.getEndTime()));
			//aux1.add(this.reducedPreDisplacementEquivalentForceVector(this.getEndTime()));
			this.setEndForce(aux1);
			
			this.kinematicSolver();
			
			assembler.setXu(x);
			assembler.setDerivedXu(derivedX);
			assembler.setSecondDerivedXu(secondDerivedX);

			assembler.update();
		}
	}	
	
	/**
	 * Calculates the solution of the modal problem of this fem model.
	 * The natural frequencies and damped natural frequencies are obtained here.
	 */
	public void kinematicSolver() {
		myModal.setModalProblem(cuu, auu);
		myModal.modalSolver();
		omega = new IVector(myModal.getEigenValues());
		omegad = new IVector(myModal.getEigenValues());
		principalDampVector = new IVector(xi);
		for (int i=0; i<myModal.getNumOfModes(); i++)
		{
			omega.setElement(i, Math.sqrt(omega.getElement(i)));
			omegad.setElement(i, omega.getElement(i)*Math.sqrt(1-Math.pow(xi.getElement(i), 2)));
			principalDampVector.setElement(i, 2*omega.getElement(i)*principalDampVector.getElement(i));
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
	public void duhamel() {

		/*Creates an instance of the Integrationpoint.*/
		GaussPoint intPoint = new GaussPoint();

		//weight, variable time, temporary variables to store the integrals
		double w, tau, intgl1, intgl2;
		//delta time
		double d = endTime-initialTime;

		intgl1=intgl2=0;

		int nem =myModal.getNumOfModes()-myModal.getNumOfNullEigenValues(); 

		//Calculates modal values.
		IVector ipd = new IVector(principalDisplacements);
		IVector ipv = new IVector(principalVelocities);
		IMatrix pf = new IMatrix(this.principalDirectionProjector(forces));
		IVector epf = new IVector(this.principalDirectionProjector(endF));

		for (int i=0, j = myModal.getNumOfNullEigenValues(); i<nem; i++, j++) {			
			intgl1=intgl2=0;
			for (int k=0; k<integrationOrder; k++) {
				tau=timeVector.getElement(k)-initialTime;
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
	public void rigidBodyIntegral() {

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
				principalDisplacements.setElement(i,principalDisplacements.getElement(i)+(endTime-initialTime)*
						ipv.getElement(i)+ipd.getElement(j));
			}
		}
	}

	/**
	 * Obtains the projection of the vector in the principal directions.
	 * @return the projection of the given vector in the principal directions.
	 * @param the vectors to be projected.
	 */
	public IVector principalDirectionProjector(IVector vector) {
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
	public IMatrix principalDirectionProjector(IMatrix vectors) {
		IMatrix aux = new IMatrix(myModal.getNumOfModes(), vectors.getNumCol());
		aux.mulTransposeLeft(myModal.getEigenVectors(), vectors);
		return aux;
	}

	/**
	 * Obtains the projection of the vector in the principal directions.
	 * @return the projection of the given vector in the principal directions.
	 * @param the vectors to be projected.
	 */
	public IVector globalToPrincipal(IVector vector) {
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
	public IVector globalDirectionProjector(IVector vector) {
		IVector aux = new IVector(myModal.getEigenVectors().getNumRow());
		aux.mul(myModal.getEigenVectors(), vector);
		return aux;
	}

	/**
	 * Obtains the projection of a principal vector gathered in a matrix in the global directions.
	 * @return vectors the projection of the given principal vectors in the global directions.
	 * @param vectors the principal vectors to be projected.
	 */
	public IMatrix globalDirectionProjector(IMatrix vectors) {
		IMatrix aux = new IMatrix(myModal.getEigenVectors().getNumRow(), vectors.getNumCol());
		aux.mul(myModal.getEigenVectors(), vectors);
		return aux;
	}

	/** 
	 * Returns the modal problem of this solution.
	 * @return myModal the modal problem of this solution.
	 */
	public IModal getModalProblem() {
		return myModal;
	}

	/** 
	 * Sets the modal problem of this solution.
	 * @param aux The modal problem to be set for this solution.
	 */
	public void setModalProblem(IModal aux) {
		myModal = aux;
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

	public void updateForcesMatrix(IMatrix aux)	{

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
	public void updateTimeVectors(IVector time) {
		IVector pc = new IVector(integrationOrder);		//polinomial coeficients that generates the time vector
		IntegrationPoint ip = new GaussPoint();			//the integration point
		IVector dpc = new IVector(integrationOrder-1);	//the polinomial coeficients of the derivated time vector polinomial	
		IVector aux = new IVector(integrationOrder); 	//auxiliary temporary variable.

		initialTime=time.getElement(0);
		endTime=time.getElement(integrationOrder-1);

		//Calculates the time at the gauss points
		for(int i=0; i<integrationOrder; i++) {
			aux.setElement(i, ip.getCoord(integrationOrder-1, i));
		}

		pc.set(time.polynomialCoeficients());
		time.set(aux);
		timeVector = new IVector(pc.polynomialEvaluation(time));

		//Calculates the time jacobian at gauss points
		for(int i=0; i<integrationOrder-1; i++)
			dpc.setElement(i,pc.getElement(i+1)*(i+1));
		jacobianVector = new IVector(dpc.polynomialEvaluation(timeVector));
	}

	/** 
	 * Sets the time IVector of this Solution.
	 * @param tes The time at the end of this integration step
	 * @param dt the delta in time.
	 */
	public void updateTimeVectors(double tes, double dt) {
		timeVector = new IVector(integrationOrder);
		jacobianVector = new IVector(integrationOrder);

		IntegrationPoint aux4 = new GaussPoint();

		double a=dt/2;
		double b=(2*tes+dt)/2;

		for(int i=0; i<integrationOrder; i++) {
			timeVector.setElement(i, a*aux4.getCoord(integrationOrder, i)+b);
			jacobianVector.setElement(i, a);
		}	
	}

	/**
	 * Calculates the number of integration steps of this driver.
	 */
	public void timeIntegrationSteps() {
		integrationSteps = Math.round(this.getNumOfIntegrationPoints()/this.getIntegrationOrder());
		if(Math.IEEEremainder(this.getNumOfIntegrationPoints()-1, this.getIntegrationOrder()-1)<this.getIntegrationOrder()/2)
			integrationSteps++;
	}
	

	/**
	 * Calculates the number of integration steps of this driver.
	 * @param get the global end time.
	 */
	public void timeIntegrationSteps(double get) {
		integrationSteps = (int)Math.round(get/this.getTimeStepLength());
		if(Math.IEEEremainder(get, this.getTimeStepLength())>1e-6)
			integrationSteps++;

		actualDeltaTime = get/integrationSteps;		
	}

	/**
	 * Calculates the time vector for the current integration step.
	 * @return time this step time vector.
	 */
	public IVector stepTimeVector() {
		double io = this.getIntegrationOrder();
		IVector time = new IVector(this.getIntegrationOrder());

		for(int i=0; i<this.getIntegrationOrder(); i++)
			time.setElement(i, actualDeltaTime*(currentStep-1+i/(io-1)));

		return time;
	}

	/**
	 * Returns the time vector of the current integration step.
	 * @return the time vector of the current integration step.
	 */
	public IVector integrationTimeVector() {
		IVector aux1 = new IVector(this.getIntegrationOrder());

		for(int i=0; i<this.getIntegrationOrder(); i++) {
			if(currentStep==integrationSteps)
				aux1.setElement(this.getIntegrationOrder()-i, this.getTimeVector().getElement(this.getNumOfIntegrationPoints()-1-i));
			else
				aux1.setElement(i, this.getTimeVector().getElement((currentStep-1)*(this.getIntegrationOrder()-1)+i));
		}
		
		return aux1;
	}

	/**
	 * Returns the jacobian IVector of this Solution.
	 * @return jacobianVector the of this Solution.
	 */
	public IVector getJacobianVector() {
		return jacobianVector;
	}

	/**
	 * Returns the integration order of this solution.
	 * @return integrationOrder of this solution.
	 */
	public byte getIntegrationOrder() {
		return integrationOrder;
	}

	/**
	 * Sets the integration order of this solution.
	 * @param aux the integration order to be set for this solution.
	 */
	public void setIntegrationOrder(byte aux) {
		integrationOrder=aux;
	}

	/**
	 * Returns endF, the force at the end of the integration step.
	 * @return endF of this solution.
	 */
	public IVector getEndForce() {
		return endF;
	}

	/**
	 * Sets endF, the force at the end of the integration step.
	 * @param aux the value to be set for the endF of this integration step.
	 */
	public void setEndForce(IVector aux) {
		endF=aux;
	}

}