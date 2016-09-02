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

import br.ufmg.dees.insane.util.eigenvaluesolver.EigenvalueSolver;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;

import java.util.Iterator;

/**
 * A class representing a modal solution.
 * 
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified April 2014
 */
public abstract class ModeSuperposition extends DynamicEquilibriumPath implements ModalSolution {

  private static final long serialVersionUID = 1L;

  /** The modal problem of this solution. */
  private EigenvalueSolver myModal;

  /** The principal displacements of this solution. */
  private IVector principalDisplacements;

  /** The principal accelerations of this solution. */
  private IVector principalAccelerations;

  /** The principal velocities of this soluiton. */
  private IVector principalVelocities;

  /** The damped natural frequencies of this solution. */
  private IVector omega;

  /** The damped omega of this solution. */
  private IVector omegad;

  /** The damp factor of this solution. */
  private IVector xi;

  /** The Damp Vector of this solution. */
  private IVector principalDampVector;

  /** The time integration vector of this solution. */
  private IVector timeIntegrationVector;

  /**
   * The time integration order of this solution.<br>
   * The value integrationOrder = 4 is said to be enough.<br>
   * (It can be modified in the future)
   */
  private final byte integrationOrder = 4;

  /** The Jacobian of this solution. */
  private IVector jacobianVector;

  /** The force at the end of the integration step. */
  private IVector endForces;

  /** The status of the modal solution of a time integration. */
  private boolean solveModalProblem = true;

  /** The number of integration points. */
  private int numOfIntegrationPoints;

  /** {@inheritDoc} */
  @Override
  public void execute() throws Exception {
    if (this.getAssembler().getSizeOfXu() != 0) {

      this.setCuu(this.getAssembler().getCuu());
      this.setAuu(this.getAssembler().getAuu());
      this.setCpu(this.getAssembler().getCpu());

      System.out.println("Solving for Load Combination " + this.getLoadCombination().getLabel());

      // initializes the displacements and velocities
      this.getAssembler().setXp();
      this.getAssembler().setDerivedXp();
      this.setX(this.getAssembler().getXu());
      this.setDerivedX(this.getAssembler().getDerivedXu());

      this.setForces(new IMatrix(this.getAssembler().getSizeOfXu(), this.integrationOrder));

      // Solves the modal problem if not yet solved
      if (solveModalProblem) {
        this.modalSolver();
        this.initialAcceleration();
        this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());
        solveModalProblem = false;
      }

      // Persisting initial conditions
      this.setCurrentStep(0);
      this.getTimeVector()[0] = 0.0;
      this.getTimeVector()[1] = 0.0;
      this.getAssembler().initLoading();
      this.getAssembler().addLoading(this.getLoadCombination(), this.getTimeVector()[0]);
      this.getAssembler().update();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers(this);

      this.timeIntegrationSteps(this.getEndTime());

      IVector aux = new IVector(this.getAssembler().getSizeOfXu());

      for (this.setCurrentStep(1); this.getCurrentStep() <= this.getNumMaxSteps(); this
          .setCurrentStep(this.getCurrentStep() + 1)) {

        this.updateTimeVectors(this.stepTimeVector());

        this.setX(new IVector(this.getAssembler().getSizeOfXu()));
        this.setDerivedX(new IVector(this.getAssembler().getSizeOfXu()));
        this.setSecondDerivedX(new IVector(this.getAssembler().getSizeOfXu()));

        // creating forces matrix
        for (int i = 0; i < this.timeIntegrationVector.getSize(); i++) {
          this.getAssembler().initLoading();
          this.getAssembler().addLoading(this.getLoadCombination(),
              timeIntegrationVector.getElement(i));
          aux = this.getAssembler().getNp();
          aux.add(this.getAssembler().getEp());
          aux.add(this.getPrescribedStateVarEqForces());
          this.getForces().setColumn(i, aux);
        }

        aux = this.getAssembler().getNp();
        aux.add(this.getAssembler().getEp());
        aux.add(this.getPrescribedStateVarEqForces());
        this.endForces = aux;

        this.kinematicSolver();

        this.getAssembler().setXu(this.getX());
        this.getAssembler().setDerivedXu(this.getDerivedX());
        this.getAssembler().setSecondDerivedXu(this.getSecondDerivedX());

        this.staticSolver();

        this.getAssembler().update();
        this.hasChanged();
        this.setChanged();
        this.notifyObservers(this);
      }
    } else {
      Iterator<LoadCombination> it = this.getAssembler().getModel().getLoadCombinationsList()
          .iterator();
      while (it.hasNext()) {
        // TODO
      }
    }

  }

  /**
   * Calculates the solution of the kinematic problem of this fem model.
   */
  protected abstract void kinematicSolver();

  /**
   * Calculates the solution of the modal problem of this fem model. The natural
   * frequencies and damped natural frequencies are obtained here.
   */
  protected void modalSolver() {
    myModal.setModalProblem(this.getCuu(), this.getAuu());
    myModal.setSolverType(this.getSolverType());
    myModal.modalSolver();
    omega = new IVector(myModal.getEigenValues());
    omegad = new IVector(myModal.getEigenValues());
    principalDampVector = new IVector(myModal.getNumOfModes());

    if (this.getDampingType().equals(DynamicEquilibriumPath.PRESCRIBED_DAMPING)) {
      for (int i = 0; i < myModal.getNumOfModes(); i++) {
        omega.setElement(i, Math.sqrt(omega.getElement(i)));
        omegad.setElement(i, omega.getElement(i) * Math.sqrt(1 - Math.pow(xi.getElement(i), 2)));
        principalDampVector.setElement(i, 2 * omega.getElement(i) * xi.getElement(i));
      }

    } else if (this.getDampingType().equals(DynamicEquilibriumPath.RAYLEIGH_DAMPING)) {
      this.setBuu(this.getRayleighDampingMatrix());
      xi = new IVector(myModal.getNumOfModes());
      for (int i = 0; i < this.getBuu().getNumRow(); i++) {
        omega.setElement(i, Math.sqrt(omega.getElement(i)));
        principalDampVector.setElement(i, this.getBuu().getElement(i, i));
        xi.setElement(i, principalDampVector.getElement(i) / (2 * omega.getElement(i)));
        omegad.setElement(i, omega.getElement(i) * Math.sqrt(1 - Math.pow(xi.getElement(i), 2)));
      }
    }
  }

  /** {@inheritDoc} */
  @Override
  protected IMatrix getRayleighDampingMatrix() {
    IMatrix aux = new IMatrix(this.getAuu().getNumRow(), this.getAuu().getNumCol());
    aux.setIdentity();
    aux.scale(this.getRayleighCoefficientA());
    IMatrix aux1 = this.globalToPrincipal(this.getCuu());
    aux1.scale(this.getRayleighCoefficientB());
    aux.add(aux1);
    return aux;
  }

  /**
   * Solves the static problems of the driver.
   */
  protected void initialAcceleration() {
    // Initializes the principal values.
    principalDisplacements = new IVector(this.globalToPrincipal(this.getX()));
    principalVelocities = new IVector(this.globalToPrincipal(this.getDerivedX()));
    principalAccelerations = new IVector(
        principalDirectionProjector(this.getForces().getColumn(0)));

    IVector aux = new IVector(principalAccelerations.getSize());
    for (int i = 0; i < myModal.getNumOfModes(); i++) {
      aux.setElement(i, -principalVelocities.getElement(i) * principalDampVector.getElement(i)
          - Math.pow(2, omega.getElement(i)) * principalDisplacements.getElement(i));
    }
    principalAccelerations.sub(aux);
    this.setSecondDerivedX(new IVector(globalDirectionProjector(principalAccelerations)));
  }

  /**
   * Returns the damped frequencies IVector of this Solution.
   * 
   * @return omegad the IVector of this Solution.
   */
  public IVector getOmegad() {
    return omegad;
  }

  /**
   * Sets the damped frequencies IVector of this Solution.
   * 
   * @param aux The damped frequencies IVector to be set for this Solution.
   */
  public void setOmegad(IVector aux) {
    omegad.set(aux);
  }

  /**
   * Returns the damp factor IVector of this Solution.
   * 
   * @return xi the damp factor IVector of this Solution.
   */
  public IVector getXi() {
    return xi;
  }

  /**
   * Sets the damp factor IVector of this Solution.
   * 
   * @param aux The damp factor IVector to be set for this Solution.
   */
  public void setXi(IVector aux) {
    xi = new IVector(aux);
  }

  /**
   * Gets the Solution's Natural Frequencies.
   * 
   * @return omega the natural frequencies vector of this solution.
   */
  public IVector getNaturalFrequencies() {
    return omega;
  }

  /**
   * Integrates the principal displacements. Calculates the Duhamel's integral
   * per Gauss quadrature.
   */
  protected void duhamel() {

    // Creates an instance of the Integrationpoint.
    GaussPoint intPoint = new GaussPoint();

    // weight, variable time, temporary variables to store the integrals
    double w, tau, intgl1, intgl2;
    double d = this.getTimeVector()[1] - this.getTimeVector()[0];

    intgl1 = 0;
    intgl2 = 0;

    int nem = myModal.getNumOfModes() - myModal.getNumOfNullEigenValues();

    // Calculates modal values.
    IVector ipd = new IVector(principalDisplacements);
    IVector ipv = new IVector(principalVelocities);
    IMatrix pf = new IMatrix(this.principalDirectionProjector(this.getForces()));
    IVector epf = new IVector(this.principalDirectionProjector(endForces));

    for (int i = 0, j = myModal.getNumOfNullEigenValues(); i < nem; i++, j++) {
      intgl1 = 0;
      intgl2 = 0;
      for (int k = 0; k < integrationOrder; k++) {
        tau = timeIntegrationVector.getElement(k) - this.getTimeVector()[0];
        w = intPoint.getWeight(integrationOrder - 1, k);

        intgl1 = pf.getElement(j, k) * Math.exp(-xi.getElement(j) * omega.getElement(j) * (d - tau))
            * Math.sin(omegad.getElement(j) * (d - tau)) * jacobianVector.getElement(k) * w
            + intgl1;

        intgl2 = pf.getElement(j, k) * Math.exp(-xi.getElement(j) * omega.getElement(j) * (d - tau))
            * (-xi.getElement(j) * omega.getElement(j) * Math.sin(omegad.getElement(j) * (d - tau))
                + omegad.getElement(j) * Math.cos(omegad.getElement(j) * (d - tau)))
            * jacobianVector.getElement(k) * w + intgl2;
      }

      principalDisplacements.setElement(j,
          intgl1 / omegad.getElement(j)
              + ipd.getElement(j) * Math.exp(-xi.getElement(j) * omega.getElement(j) * d)
                  * Math.cos(omegad.getElement(j) * d)
              + 1 / omegad.getElement(j)
                  * (ipv.getElement(j) + xi.getElement(j) * omega.getElement(j) * ipd.getElement(j))
                  * Math.exp(-xi.getElement(j) * omega.getElement(j) * d)
                  * Math.sin(omegad.getElement(j) * d));

      principalVelocities.setElement(j, intgl2 / omegad.getElement(j)
          + Math.exp(-xi.getElement(j) * omega.getElement(j) * d) * (-ipd.getElement(j)
              * (xi.getElement(j) * omega.getElement(j) * Math.cos(omegad.getElement(j) * d)
                  + omegad.getElement(j) * Math.sin(omegad.getElement(j) * d))
              + 1 / omegad.getElement(j)
                  * (ipv.getElement(j) + xi.getElement(j) * omega.getElement(j) * ipd.getElement(j))
                  * (-xi.getElement(j) * omega.getElement(j) * Math.sin(omegad.getElement(j) * d)
                      + omegad.getElement(j) * Math.cos(omegad.getElement(j) * d))));

      principalAccelerations.setElement(j,
          epf.getElement(j)
              - Math.pow(omega.getElement(j), 2) * principalDisplacements.getElement(j)
              - 2 * xi.getElement(j) * omega.getElement(j) * principalVelocities.getElement(j));
    }
  }

  /**
   * Integrates the principal displacements associated with rigid body motion.
   */
  protected void rigidBodyIntegral() {

    // Creates an instance of the Integrationpoint
    GaussPoint intPoint1 = new GaussPoint();
    GaussPoint intPoint2 = new GaussPoint();

    // Initializes the inital principal values.
    IVector ipd = new IVector(principalDisplacements);
    IVector ipv = new IVector(principalVelocities);
    IMatrix pf = new IMatrix(this.principalDirectionProjector(this.getForces()));

    for (int i = 0; i < myModal.getNumOfNullEigenValues(); i++) {
      for (int j = 0; j < integrationOrder; j++) {
        for (int k = 0; k < integrationOrder; k++) {
          principalDisplacements.setElement(i,
              intPoint1.getWeight(integrationOrder, j) * intPoint2.getWeight(integrationOrder, k)
                  * pf.getElement(i, k) * jacobianVector.getElement(j)
                  * jacobianVector.getElement(k) + principalDisplacements.getElement(i));
        }
        principalDisplacements.setElement(i,
            principalDisplacements.getElement(i)
                + (this.getTimeVector()[1] - this.getTimeVector()[0]) * ipv.getElement(i)
                + ipd.getElement(j));
      }
    }
  }

  /**
   * Obtains the projection of the vector in the principal directions.
   * 
   * @return the projection of the given vector in the principal directions.
   * @param vector the vectors to be projected.
   */
  protected IVector principalDirectionProjector(IVector vector) {
    IMatrix aux1 = new IMatrix(myModal.getEigenVectors());
    IVector aux2 = new IVector(myModal.getEigenVectors().getNumCol());

    aux1.transpose();
    aux2.mul(aux1, vector);
    return aux2;
  }

  /**
   * Obtains the projection of the vector gathered in a matrix in the principal
   * directions.
   * 
   * @return aux the projection of the given vector in the principal directions.
   * @param vectors the vectors to be projected.
   */
  protected IMatrix principalDirectionProjector(IMatrix vectors) {
    IMatrix aux = new IMatrix(myModal.getNumOfModes(), vectors.getNumCol());
    aux.mulTransposeLeft(myModal.getEigenVectors(), vectors);
    return aux;
  }

  /**
   * Obtains the projection of the vector in the principal directions.
   * 
   * @return the projection of the given vector in the principal directions.
   * @param vector the vectors to be projected.
   */
  protected IVector globalToPrincipal(IVector vector) {
    int size = myModal.getNumOfModes();
    IVector xp = new IVector(size);

    for (int i = 0; i < size; i++) {
      xp.setElement(i, (myModal.getEigenVectors().getColumn(i).dot(vector))
          / myModal.getEigenVectors().getColumn(i).dot(myModal.getEigenVectors().getColumn(i)));
    }

    return xp;
  }

  /**
   * Diagonalizes the given matrix to the global directions.
   * 
   * @return the given matrix diagonalized to the global directions
   * @param matrix the matrix to be diagonalized.
   */
  protected IMatrix globalToPrincipal(IMatrix matrix) {
    IMatrix aux = new IMatrix(myModal.getNumOfModes(), matrix.getNumCol());
    aux.mulTransposeLeft(myModal.getEigenVectors(), matrix);
    IMatrix aux1 = new IMatrix(myModal.getNumOfModes(), myModal.getNumOfModes());
    aux1.mul(aux, myModal.getEigenVectors());
    return aux1;
  }

  /**
   * Obtains the projection of a principal vector in the global directions.
   * 
   * @return aux the projection of the given principal vector in the global
   *         directions.
   * @param vector which is to be projected in the global direction.
   */
  protected IVector globalDirectionProjector(IVector vector) {
    IVector aux = new IVector(myModal.getEigenVectors().getNumRow());
    aux.mul(myModal.getEigenVectors(), vector);
    return aux;
  }

  /**
   * Obtains the projection of a principal vector gathered in a matrix in the
   * global directions.
   * 
   * @return vectors the projection of the given principal vectors in the global
   *         directions.
   * @param vectors the principal vectors to be projected.
   */
  protected IMatrix globalDirectionProjector(IMatrix vectors) {
    IMatrix aux = new IMatrix(myModal.getEigenVectors().getNumRow(), vectors.getNumCol());
    aux.mul(myModal.getEigenVectors(), vectors);
    return aux;
  }

  /**
   * Returns the principal damp IVector of this Solution.
   * 
   * @return principalDampVector the of this Solution.
   */
  public IVector getPrincipalDampVector() {
    return principalDampVector;
  }

  /**
   * Sets the principal damp IVector of this Solution.
   * 
   * @param aux The principal damp IVector to be set for this Solution.
   */
  public void setPrincipalDampVector(IVector aux) {
    principalDampVector = new IVector(aux);
  }

  /**
   * Updates the force matrix.
   * 
   * @param aux a matrix
   */
  protected void updateForcesMatrix(IMatrix aux) {

    // auxiliary temporary variables.
    IVector aux1 = new IVector(integrationOrder);
    IntegrationPoint aux2 = new GaussPoint();
    IVector aux3 = new IVector(integrationOrder);

    for (int j = 0; j < integrationOrder; j++) {
      aux3.set(aux.getColumn(j + 1));

      // Calculates the force at the gauss points
      for (int i = 0; i < integrationOrder; i++) {
        aux1.setElement(i, aux2.getCoord(integrationOrder, i));
      }

      aux3.set(aux3.polynomialCoeficients());
      aux.setColumn(j, aux1.polynomialEvaluation(aux3));
    }
    this.setForces(new IMatrix(aux));
  }

  /**
   * Sets the time IVector of this Solution.
   * 
   * @param time The time IVector to be set for this Solution.
   */
  protected void updateTimeVectors(IVector time) {
    IVector pc = new IVector(integrationOrder); // polinomial coeficients that
                                                // generates the time vector
    IntegrationPoint ip = new GaussPoint(); // the integration point
    IVector dpc = new IVector(integrationOrder - 1); // the polinomial
                                                     // coeficients of the
                                                     // derivated time vector
                                                     // polinomial
    IVector aux = new IVector(integrationOrder); // auxiliary temporary
                                                 // variable.

    this.getTimeVector()[0] = time.getElement(0);
    this.getTimeVector()[1] = time.getElement(time.getSize() - 1);

    // Calculates the time at the gauss points
    for (int i = 0; i < integrationOrder; i++) {
      aux.setElement(i, ip.getCoord(integrationOrder - 1, i));
    }

    pc.set(time.polynomialCoeficients());
    time.set(aux);
    timeIntegrationVector = new IVector(pc.polynomialEvaluation(time));

    // Calculates the time jacobian at gauss points
    for (int i = 0; i < integrationOrder - 1; i++) {
      dpc.setElement(i, pc.getElement(i + 1) * (i + 1));
    }
    jacobianVector = new IVector(dpc.polynomialEvaluation(timeIntegrationVector));
  }

  /**
   * Calculates the number of integration steps of this driver.
   */
  protected void timeIntegrationSteps() {
    this.setNumMaxSteps(Math.round(this.numOfIntegrationPoints / this.integrationOrder));
    if (Math.IEEEremainder(this.numOfIntegrationPoints - 1,
        this.integrationOrder - 1) < this.integrationOrder / 2) {
      this.setNumMaxSteps(this.getNumMaxSteps() + 1);
    }
  }

  /**
   * Calculates the number of integration steps of this driver.
   * 
   * @param get the global end time.
   */
  protected void timeIntegrationSteps(double get) {
    this.setNumMaxSteps((int) Math.round(get / this.getTimeStepLength()));
    if (Math.IEEEremainder(get, this.getTimeStepLength()) > 1e-6) {
      this.setNumMaxSteps(this.getNumMaxSteps() + 1);
    }
    this.setActualDeltaTime(get / this.getNumMaxSteps());
  }

  /**
   * Calculates the time vector for the current integration step.
   * 
   * @return time this step time vector.
   */
  protected IVector stepTimeVector() {
    double io = this.integrationOrder;
    IVector time = new IVector(this.integrationOrder);

    for (int i = 0; i < this.integrationOrder; i++) {
      time.setElement(i, this.getActualDeltaTime() * (this.getCurrentStep() - 1 + i / (io - 1)));
    }
    return time;
  }

  /**
   * Returns the time vector of the current integration step.
   * 
   * @return the time vector of the current integration step.
   */
  protected IVector integrationTimeVector() {
    IVector aux1 = new IVector(this.integrationOrder);

    for (int i = 0; i < this.integrationOrder; i++) {
      if (this.getCurrentStep() == this.getNumMaxSteps()) {
        aux1.setElement(this.integrationOrder - i,
            this.timeIntegrationVector.getElement(this.numOfIntegrationPoints - 1 - i));
      } else {
        aux1.setElement(i, this.timeIntegrationVector
            .getElement((this.getCurrentStep() - 1) * (this.integrationOrder - 1) + i));
      }
    }

    return aux1;
  }

  /** {@inheritDoc} */

  public EigenvalueSolver getModalSolver() {
    return myModal;
  }

  /** {@inheritDoc} */

  public void setModalSolver(EigenvalueSolver aux) {
    myModal = aux;
  }

  /** {@inheritDoc} */

  public int getNumberOfModes() {
    return myModal.getNumOfModes();
  }

  /** {@inheritDoc} */

  public double getPrecision() {
    return myModal.getPrecision();
  }

  /** {@inheritDoc} */

  public void setNumberOfModes(int numberOfModes) {
    myModal.setNumOfModes(numberOfModes);
  }

  /** {@inheritDoc} */

  public void setPrecision(double precision) {
    myModal.setPrecision(precision);
  }

  /**
   * @return the myModal
   */
  public EigenvalueSolver getMyModal() {
    return myModal;
  }

  /**
   * @param myModal the myModal to set
   */
  public void setMyModal(EigenvalueSolver myModal) {
    this.myModal = myModal;
  }

  /**
   * @return the principalDisplacements
   */
  public IVector getPrincipalDisplacements() {
    return principalDisplacements;
  }

  /**
   * @param principalDisplacements the principalDisplacements to set
   */
  public void setPrincipalDisplacements(IVector principalDisplacements) {
    this.principalDisplacements = principalDisplacements;
  }

  /**
   * @return the principalAccelerations
   */
  public IVector getPrincipalAccelerations() {
    return principalAccelerations;
  }

  /**
   * @param principalAccelerations the principalAccelerations to set
   */
  public void setPrincipalAccelerations(IVector principalAccelerations) {
    this.principalAccelerations = principalAccelerations;
  }

  /**
   * @return the principalVelocities
   */
  public IVector getPrincipalVelocities() {
    return principalVelocities;
  }

  /**
   * @param principalVelocities the principalVelocities to set
   */
  public void setPrincipalVelocities(IVector principalVelocities) {
    this.principalVelocities = principalVelocities;
  }

  /**
   * @return the omega
   */
  public IVector getOmega() {
    return omega;
  }

  /**
   * @param omega the omega to set
   */
  public void setOmega(IVector omega) {
    this.omega = omega;
  }

  /**
   * @return the timeIntegrationVector
   */
  public IVector getTimeIntegrationVector() {
    return timeIntegrationVector;
  }

  /**
   * @param timeIntegrationVector the timeIntegrationVector to set
   */
  public void setTimeIntegrationVector(IVector timeIntegrationVector) {
    this.timeIntegrationVector = timeIntegrationVector;
  }

  /**
   * @return the jacobianVector
   */
  public IVector getJacobianVector() {
    return jacobianVector;
  }

  /**
   * @param jacobianVector the jacobianVector to set
   */
  public void setJacobianVector(IVector jacobianVector) {
    this.jacobianVector = jacobianVector;
  }

  /**
   * @return the endForces
   */
  public IVector getEndForces() {
    return endForces;
  }

  /**
   * @param endForces the endForces to set
   */
  public void setEndForces(IVector endForces) {
    this.endForces = endForces;
  }

  /**
   * @return the solveModalProblem
   */
  public boolean isSolveModalProblem() {
    return solveModalProblem;
  }

  /**
   * @param solveModalProblem the solveModalProblem to set
   */
  public void setSolveModalProblem(boolean solveModalProblem) {
    this.solveModalProblem = solveModalProblem;
  }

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
   * @return the integrationOrder
   */
  public byte getIntegrationOrder() {
    return integrationOrder;
  }

}
