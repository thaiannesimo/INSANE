package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class to compute Interaction Integral, I, aiming to calculate mode I & II SIF for planes stress
 * and plane strain problems.
 * 
 * @see A Finite Element Method for Crack Growth Without Remeshing (Moes, Dolbow and Belytschko
 *      (1999)).
 * 
 * @author Mohammad Malekan and Gabriela Fonseca
 *
 */
public class NewStressIntensityFactors {

  // ## BEGIN ATTRIBUTES #

  /** The model of this discontinuity. */
  private Model model;

  /** The angle of the crack tip with respect to global X axis. */
  private double thetaCrack;

  /** The crack tip point. */
  private IPoint3d crackTipPoint;

  /** The multiplier (defined by user) used to compute the interaction integral radius. */
  private double integRadius;

  /**
   * The fracture modes of the analysis (1 for Mode I, 2 for Mode II, 3 for Mode III, 4 for modes I
   * and II).
   */
  private int[] fractureModes;

  // ## END ATTRIBUTES #

  /**
   * The class constructor.
   */
  public NewStressIntensityFactors(IPoint3d crackTip, double theta, double integrationRadius, int[] fracModes,
      Model model) {
    this.crackTipPoint = crackTip;
    this.thetaCrack = theta;
    this.integRadius = integrationRadius;
    this.fractureModes = fracModes;
    this.model = model;
  }

  // ## BEGIN CLASS METHODS #

  /**
   * Computes the Interaction Integral for SIF calculation.
   * 
   * @see Equation (41) from A Finite Element Method for Crack Growth Without Remeshing (Moes,
   *      Dolbow and Belytschko (1999)).
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * 
   * @throws Exception
   */
  public ArrayList<Double> getInteractionIntegral() throws Exception {

    double[] interactionIntegralAux = { 0, 0};

    double radius = this.integRadius * this.getRadius();

    ArrayList<Element> integrationElements = this.getIntegrationElements(radius);

    // LOOP OVER INTEGRATION ELEMENTS
    for (Element element : integrationElements) {

      // LOOP OVER GAUSS POINTS
      for (Degeneration degeneration : element.getDegenerations()) {

        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(element, degeneration);

        // Displacements derivatives from State 1
        IMatrix dispDerivativesLocalMatrix = this.getDisplacementsDerivativesState1(element, degeneration);
        double dUdx1 = dispDerivativesLocalMatrix.getElement(0, 0);
        double dVdx1 = dispDerivativesLocalMatrix.getElement(0, 1);

        // Stress field from State 1
        IVector sigmaCrackTipSystem = this.getStressState1(element, degeneration);

        // Components from the auxiliary field - State 2:
        IVector auxEpslonState2 = new IVector(3);
        IVector auxStressState2 = new IVector(3);
        IMatrix auxGradDisplacementsState2 = new IMatrix(2, 2);

        // Loop over fracture modes
        for (int k = 0; k < this.fractureModes.length; k++) {
          auxEpslonState2 = this.getAuxEpslonState2(element, naturalCoords, this.fractureModes[k]);
          auxStressState2 = this.getAuxStressState2(element, naturalCoords, this.fractureModes[k]);
          auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(element, naturalCoords,
              this.fractureModes[k]);

          // Computing the interaction strain energy W(1,2)= sigma_{ij}*epslon_{ij}
          double w = sigmaCrackTipSystem.getElement(0) * auxEpslonState2.getElement(0)
              + 2 * sigmaCrackTipSystem.getElement(2) * auxEpslonState2.getElement(2)
              + sigmaCrackTipSystem.getElement(1) * auxEpslonState2.getElement(1);

          // Computing terms in the interaction integral I1
          double i1 = (sigmaCrackTipSystem.getElement(0) * auxGradDisplacementsState2.getElement(0, 0)
              + sigmaCrackTipSystem.getElement(2) * auxGradDisplacementsState2.getElement(1, 0))
              * dqCrackTipSystem.getElement(0)
              + (sigmaCrackTipSystem.getElement(2) * auxGradDisplacementsState2.getElement(0, 0)
                  + sigmaCrackTipSystem.getElement(1) * auxGradDisplacementsState2.getElement(1, 0))
                  * dqCrackTipSystem.getElement(1);

          // Computing terms in the interaction integral I2
          double i2 = (auxStressState2.getElement(0) * dUdx1 + auxStressState2.getElement(2) * dVdx1)
              * dqCrackTipSystem.getElement(0)
              + (auxStressState2.getElement(2) * dUdx1 + auxStressState2.getElement(1) * dVdx1)
                  * dqCrackTipSystem.getElement(1);

          // Calculating the jacobian for the numerical integration
          IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
          double jac = element.getAnalysisModel().getJacobianTransformation(
              element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, cN), cN);

          // Final expression of the Interaction Integral
          interactionIntegralAux[k] += (i1 + i2 - w * dqCrackTipSystem.getElement(0))
              * degeneration.getRepresentation().getWeight() * jac;
        }
      }

    } // end of loop over integration elements

    // Calculating SIFs

    double E = this.getElasticModule();
    
    ArrayList<Double> stressIntensityFactors = new ArrayList<Double>();

    for (int i = 0; i < interactionIntegralAux.length; i++) {

      // K_I
      if (i == 0) {
        stressIntensityFactors.add(E * interactionIntegralAux[0] / 2);
      }
      // K_II
      else if (i == 1) {
        stressIntensityFactors.add(E * interactionIntegralAux[1] / 2);
      }
    }
    return stressIntensityFactors;
  }
  
  /**
   * Computes the Interaction Integral for SIF calculation.
   * 
   * @see Equation (41) from A Finite Element Method for Crack Growth Without Remeshing (Moes,
   *      Dolbow and Belytschko (1999)).
   * 
   * @author Mohammad Malekan and Gabriela Fonseca
   * @throws Exception
   */
  public ArrayList<Double> getInteractionIntegralPlate() throws Exception {

    double[] interactionIntegralAux = { 0, 0, 0};

    double radius = this.integRadius * this.getRadius();

    ArrayList<Element> integrationElements = this.getIntegrationElements(radius);

    // LOOP OVER INTEGRATION ELEMENTS
    for (Element element : integrationElements) {

      // LOOP OVER GAUSS POINTS
      for (Degeneration degeneration : element.getDegenerations()) {

        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        
        double[] q = new double[4];
        for (int i = 0; i < element.getIncidence().size(); i++) {

          // Definition of the weight function q:
          double xp = element.getIncidence().get(i).getX();
          double yp = element.getIncidence().get(i).getY();

          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));

          if (rad <= this.getRadius()) {
            q[i] = 1.0;

          } else {
            q[i] = 0.0;
          }
        }
        // COMPUTE WEIGHT FUNCTION Q FOR GAUSS POINT
        IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
        IVector origShapeFunc = ((EnrichedShape) element.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cN);
        double qValue = 0.0; 
        for (int i = 0; i < element.getIncidence().size(); i++) {
          qValue += origShapeFunc.getElement(i) * q[i];
        }

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(element, degeneration);

        // Displacements derivatives from State 1
        IMatrix dispDerivativesLocalMatrix = this.getDisplacementsDerivativesState1Plate(element, degeneration);
        double dUdx1 = dispDerivativesLocalMatrix.getElement(0, 0);
        double dVdx1 = dispDerivativesLocalMatrix.getElement(0, 1);

        // Stress field from State 1
        IVector LocalSigma = this.getStressState1(element, degeneration);
        
        // Calculating the jacobian for the numerical integration
        double jac = element.getAnalysisModel().getJacobianTransformation(
            element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, cN), cN);

        // Components from the auxiliary fields
        IVector AuxEps = new IVector(5);
        IVector AuxBending = new IVector(3);
        IVector AuxShear = new IVector(2);
        IMatrix AuxGradDispPlate = new IMatrix(3, 2);

        // Loop over fracture modes
        for (int k = 0; k < this.fractureModes.length; k++) {
          if (k < 2) {
            AuxEps = this.getAuxEpsPlate(element, naturalCoords, this.fractureModes[k]);
            AuxBending = this.getAuxBendingPlate(element, naturalCoords, this.fractureModes[k]);
            AuxShear = this.getAuxShearPlate(element, naturalCoords, this.fractureModes[k]);
            AuxGradDispPlate = this.getAuxGradDispPlate(element, naturalCoords, this.fractureModes[k]);
  
            // compute the interaction strain energy W_int= M*epsilon_b + Q.epsilon_s   
            double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + 
                LocalSigma.getElement(1) * AuxEps.getElement(1) + LocalSigma.getElement(3) * AuxEps.getElement(3) + 
                LocalSigma.getElement(4) * AuxEps.getElement(4);
            
            // computing terms in the interaction integral ...
            double I1 = (LocalSigma.getElement(0) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(2) * AuxGradDispPlate.getElement(2, 0)) * dqCrackTipSystem.getElement(0) + 
                (LocalSigma.getElement(2) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(1) * AuxGradDispPlate.getElement(2, 0)) * dqCrackTipSystem.getElement(1);
  
            double I2 = (AuxBending.getElement(0) * dVdx1 + AuxBending.getElement(2) * dVdx1) * dqCrackTipSystem.getElement(0) +
                  (AuxBending.getElement(2) * dVdx1 + AuxBending.getElement(1) * dVdx1) * dqCrackTipSystem.getElement(1);
            
            double I3 = (LocalSigma.getElement(3) * AuxGradDispPlate.getElement(1, 0) + LocalSigma.getElement(4) * AuxGradDispPlate.getElement(2, 0)) * qValue;
            
            interactionIntegralAux[k] += (I1 + I2 - W * dqCrackTipSystem.getElement(0) + I3) * degeneration.getRepresentation().getWeight() * jac;
            
          } else if (k == 2) {
            AuxEps = this.getAuxEpsPlate(element, naturalCoords, 3);
            AuxShear = this.getAuxShearPlate(element, naturalCoords, 3);
            AuxGradDispPlate = this.getAuxGradDispPlate(element, naturalCoords, 3);
  
            // compute the interaction strain energy W_int= M*epsilon_b + Q.epsilon_s   
            double W = LocalSigma.getElement(0) * AuxEps.getElement(0) + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + 
                LocalSigma.getElement(1) * AuxEps.getElement(1) + LocalSigma.getElement(3) * AuxEps.getElement(3) + 
                LocalSigma.getElement(4) * AuxEps.getElement(4);
            
            // computing terms in the interaction integral ...
            double I1 = (LocalSigma.getElement(3) * AuxGradDispPlate.getElement(0, 0) + 
                AuxShear.getElement(0) * dUdx1) * dqCrackTipSystem.getElement(0);
  
            double I2 = (LocalSigma.getElement(4) * AuxGradDispPlate.getElement(0, 0) + 
                AuxShear.getElement(1) * dUdx1) * dqCrackTipSystem.getElement(1);
            
            double I3 = (AuxShear.getElement(0) * dVdx1 + AuxShear.getElement(1) * dVdx1) * qValue;;
            
            interactionIntegralAux[2] += (I1 + I2 - W * dqCrackTipSystem.getElement(0) - I3) * degeneration.getRepresentation().getWeight() * jac;
          } 
        }
      }

    } // end of loop over integration elements

    // Calculating SIFs

    double E = this.getElasticModule();
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double thickness = this.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
    // Shear modulus
    double mu = E / (2 * (1 + nu));
    
    ArrayList<Double> stressIntensityFactors = new ArrayList<Double>();

    for (int i = 0; i < interactionIntegralAux.length; i++) {

      // K_I
      if (i == 0) {
        stressIntensityFactors.add(E * Math.pow(thickness, 3) * interactionIntegralAux[0] / (24 * Math.PI));
      }
      // K_II
      else if (i == 1) {
        stressIntensityFactors.add(E * Math.pow(thickness, 3) * interactionIntegralAux[1] / (24 * Math.PI));
      }
      // K_II
      else if (i == 3) {
        stressIntensityFactors.add(10 * mu * thickness * interactionIntegralAux[2] / (12 * Math.PI));
      }
    }
    return stressIntensityFactors;
  }

  /**
   * Returns the IVector containing the deformation components from State 2.
   * 
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param e The element for witch the deformation components are evaluated.
   * @param g The natural coordinates of the gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * 
   * @return IVector
   */
  public IVector getAuxEpslonState2(Element e, double[] g, int n) {

    IVector auxEpslon = new IVector(3);

    double E = this.getElasticModule();

    double poisson = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.POISSON);

    double[] crackTipCoords = { this.crackTipPoint.getX(), this.crackTipPoint.getY() };

    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2);
    double sinT2 = Math.sin(theta / 2);

    // Derivatives of r and theta with respect to crack tip coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    // The Kolosov coefficient
    double k = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      k = (3 - poisson) / (1 + poisson);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      k = 3 - 4 * poisson;
    }
    double mu = E / (2 * (1 + poisson));

    double constant = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 - 1);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4 * sinT2 * sinT2 - 2 * cosT2 * cosT2 + 1);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4 * sinT2 * sinT2 + 2 * cosT2 * cosT2 + 1);

      du2dr = -constant * 0.5 * (1 / sqr) * cosT2 * (k - 2 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 + 1);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    }

    return auxEpslon;
  }

  /**
   * Returns the IMatrix containing the displacements derivatives from State 2.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * 
   * @param e The element for witch the displacements derivatives are evaluated.
   * @param g The natural coordinates of the gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * 
   * @return IMatrix
   */
  public IMatrix getAuxGradDisplacementsState2(Element e, double[] g, int n) {

    IMatrix auxGradDisplacements = new IMatrix(2, 2);

    double E = this.getElasticModule();

    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");

    double[] crackTipCoords = { this.crackTipPoint.getX(), this.crackTipPoint.getY() };

    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - this.thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2);
    double sinT2 = Math.sin(theta / 2);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    // the Kolosov coefficient
    double k = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      k = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      k = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));

    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = FACDisp * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = FACDisp * sqr * -0.5 * sinT2 * (k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 - 1);

      du2dr = FACDisp * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = FACDisp * sqr * 0.5 * cosT2 * (k + 4 * sinT2 * sinT2 - 2 * cosT2 * cosT2 + 1);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    } else if (n == 2) {
      // Mode II
      du1dr = FACDisp * 0.5 / sqr * sinT2 * (k + 2 + cosT);
      du1dt = FACDisp * sqr * 0.5 * cosT2 * (k - 4 * sinT2 * sinT2 + 2 * cosT2 * cosT2 + 1);

      du2dr = -FACDisp * 0.5 * (1 / sqr) * cosT2 * (k - 2 + cosT);
      du2dt = -FACDisp * sqr * 0.5 * sinT2 * (-k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 + 1);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    }
    return auxGradDisplacements;
  }

  /**
   * Returns the IVector containing the stress field from State 2.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca 
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * 
   * @param e The element for witch the stress field is evaluated.
   * @param g The natural coordinates of the Gauss point. 
   * @param n Integer that represents the fracture mode (1 or 2).
   * 
   * @return IVector
   */
  public IVector getAuxStressState2(Element e, double[] g, int n) {

    IVector auxStress = new IVector(3);

    double[] crackTipCoords = { this.crackTipPoint.getX(), this.crackTipPoint.getY() };

    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - this.thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double cosT2 = Math.cos(theta / 2);
    double sinT2 = Math.sin(theta / 2);
    double cos3T2 = Math.cos(3 * theta / 2);
    double sin3T2 = Math.sin(3 * theta / 2);

    double constant = 1 / (Math.sqrt(2 * (Math.PI) * r));

    if (n == 1) {
      // Mode I

      // Compute stress vector - State 2
      auxStress.setElement(0, constant * cosT2 * (1.0 - sinT2 * sin3T2)); // sigma_xx
      auxStress.setElement(1, constant * cosT2 * (1.0 + sinT2 * sin3T2)); // sigma_yy
      auxStress.setElement(2, constant * sinT2 * cosT2 * cos3T2); // sigma_xy

    } else if (n == 2) {
      // Mode II

      // Compute stress vector - State 2
      auxStress.setElement(0, -constant * sinT2 * (2.0 + cosT2 * cos3T2)); // sigma_xx
      auxStress.setElement(1, constant * sinT2 * cosT2 * cos3T2); // sigma_yy
      auxStress.setElement(2, constant * cosT2 * (1.0 - sinT2 * sin3T2)); // sigma_xy

    }

    return auxStress;
  }
  
  /**
   * Method to calculate auxiliary strain fields for Mindlin-Reissner plate.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxEpsPlate(Element e, double[] g, int n) {
    
    IVector auxEpsilonPlate = new IVector(5);
    
    double E = this.getElasticModule();
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double thickness = this.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
    
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    
    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);
    double r = geometricProperties.get(0);
    double theta = geometricProperties.get(1);
    
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQ2R = Math.sqrt(2 * r);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
  
    // Shear modulus
    double mu = E / (2 * (1 + nu));
  
//    double constant = 12 * (1 - Math.pow(nu, 2)) / (E * Math.pow(thickness, 3));
//    double determinant = (1 - nu) * (1 - Math.pow(nu, 2));
    
    double invDeter = 12 / (E * Math.pow(thickness, 3) * (1 - nu));
    double a11 = invDeter * (1 - nu);
    double a12 = invDeter * (nu - 1);
    double a13 = 0;
    double a21 = invDeter * (nu * (nu - 1));
    double a22 = invDeter * (1 - nu);
    double a23 = 0;
    double a31 = 0;
    double a32 = 0;
    double a33 = invDeter * (1 - Math.pow(nu, 2));
    
    // moments
    double M11;
    double M22;
    double M12;
    //shear fields
    double Q1;
    double Q2;
    if (n == 1) {
      // mode I
      M11 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M22 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M12 = ST2 * CT2 * C3T2 / SQ2R;
      Q1 = 0;
      Q2 = 0;
  
      // compute strain vector of auxiliary field
      auxEpsilonPlate.setElement(0, a11 * M11 + a12 * M22 + a13 * M12); // epsilonB_11
      auxEpsilonPlate.setElement(1, a21 * M11 + a22 * M22 + a23 * M12); // epsilonB_22
      auxEpsilonPlate.setElement(2, a31 * M11 + a32 * M22 + a33 * M12); // epsilonB_12
      auxEpsilonPlate.setElement(3, 0); // epsilonS_1
      auxEpsilonPlate.setElement(4, 0); // epsilonS_2
  
    } else if (n == 2) {
      // mode II
      M11 = -ST2 * (2 + CT2 * C3T2) / SQ2R;
      M22 = -ST2 * CT2 * C3T2 / SQ2R;
      M12 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      Q1 = 0;
      Q2 = 0;
  
      // compute strain vector of auxiliary field
      auxEpsilonPlate.setElement(0, a11 * M11 + a12 * M22 + a13 * M12); // epsilonB_11
      auxEpsilonPlate.setElement(1, a21 * M11 + a22 * M22 + a23 * M12); // epsilonB_22
      auxEpsilonPlate.setElement(2, a31 * M11 + a32 * M22 + a33 * M12); // epsilonB_12
      auxEpsilonPlate.setElement(3, 0); // epsilonS_1
      auxEpsilonPlate.setElement(4, 0); // epsilonS_2
      
    } else if (n == 3) {
      // mode III
      M11 = 0;
      M22 = 0;
      M12 = 0;
      Q1 = -ST2 / SQ2R;
      Q2 = CT2 / SQ2R;
      //correction factor
      double k = 5/6;
      // compute strain vector of auxiliary field
      auxEpsilonPlate.setElement(0, 0); // epsilonB_11
      auxEpsilonPlate.setElement(1, 0); // epsilonB_22
      auxEpsilonPlate.setElement(2, 0); // epsilonB_12
      auxEpsilonPlate.setElement(3, Q1 / (mu * k * thickness)); // epsilonS_1
      auxEpsilonPlate.setElement(4, Q2 / (mu * k * thickness)); // epsilonS_2
    }
  
    return auxEpsilonPlate;
  }
  
  /**
   * Method to calculate auxiliary bending for Mindlin-Reissner plate.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxBendingPlate(Element e, double[] g, int n) {
    
    IVector auxBendingPlate = new IVector(3);
    
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    
    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);
    double r = geometricProperties.get(0);
    double theta = geometricProperties.get(1);
    
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQ2R = Math.sqrt(2 * r);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
    
    // moments
    double M11;
    double M22;
    double M12;
    
    if (n == 1) {
      // mode I
      M11 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M22 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      M12 = ST2 * CT2 * C3T2 / SQ2R;
  
      // compute bending vector of auxiliary field
      auxBendingPlate.setElement(0, M11); // M_11
      auxBendingPlate.setElement(1, M22); // M_22
      auxBendingPlate.setElement(2, M12); // M_12
  
    } else if (n == 2) {
      // mode II
      M11 = -ST2 * (2 + CT2 * C3T2) / SQ2R;
      M22 = -ST2 * CT2 * C3T2 / SQ2R;
      M12 = CT2 * (1 - ST2 * S3T2) / SQ2R;
      
      // compute bending vector of auxiliary field
      auxBendingPlate.setElement(0, M11); // M_11
      auxBendingPlate.setElement(1, M22); // M_22
      auxBendingPlate.setElement(2, M12); // M_12
      
    } else if (n == 3) {
      // mode III
      M11 = 0;
      M22 = 0;
      M12 = 0;
      
      // compute bending vector of auxiliary field
      auxBendingPlate.setElement(0, M11); // M_11
      auxBendingPlate.setElement(1, M22); // M_22
      auxBendingPlate.setElement(2, M12); // M_12
    }
  
    return auxBendingPlate;
  }
  
  /**
   * Method to calculate auxiliary shear fields for Mindlin-Reissner plate.
   * @param e Element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IVector getAuxShearPlate(Element e, double[] g, int n) {
    
    IVector auxShearPlate = new IVector(2);
    
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    
    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);
    double r = geometricProperties.get(0);
    double theta = geometricProperties.get(1);
    
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double SQ2R = Math.sqrt(2 * r);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    
    //shear fields
    double Q1;
    double Q2;
    if (n == 1) {
      // mode I
      Q1 = 0;
      Q2 = 0;
      
      // compute shear vector of auxiliary field
      auxShearPlate.setElement(0, Q1); // Q_1
      auxShearPlate.setElement(1, Q2); // Q_2
  
    } else if (n == 2) {
      // mode II
      Q1 = 0;
      Q2 = 0;
  
      // compute shear vector of auxiliary field
      auxShearPlate.setElement(0, Q1); // Q_1
      auxShearPlate.setElement(1, Q2); // Q_2
      
    } else if (n == 3) {
      // mode III
      Q1 = -ST2 / SQ2R;
      Q2 = CT2 / SQ2R;
  
      // compute shear vector of auxiliary field
      auxShearPlate.setElement(0, Q1); // Q_1
      auxShearPlate.setElement(1, Q2); // Q_2
    }
  
    return auxShearPlate;
  }
  
  /**
   * Method to calculate auxiliary displacement gradient for Mindlin-Reissner plate.
   * @param e element
   * @param g Gauss point
   * @param n Mode number
   * @return
   */
  public IMatrix getAuxGradDispPlate(Element e, double[] g, int n) {
    
    IMatrix auxGradDipsPlate = new IMatrix(3, 2);
    
    double E = this.getElasticModule();
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double thickness = this.getModel().getDegenerationsList().get(0).getGeometricProperties().getThickness();
    
    double[] crackTipCoords = {this.crackTipPoint.getX(), this.crackTipPoint.getY()};
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    
    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);
    double r = geometricProperties.get(0);
    double theta = geometricProperties.get(1);
    
    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);
    double SQ2R = Math.sqrt(2 * r);
  
    // derivatives of r and theta w.r.t local coordinate system
    double drdxL = CT;
    double drdyL = ST;
    double dtdxL = -ST / r;
    double dtdyL = CT / r;
  
    // derivatives of local x and y w.r.t global coordinate system
    double dxdX = Math.cos(this.thetaCrack);
    double dxdY = Math.sin(this.thetaCrack);
    double dydX = -Math.sin(this.thetaCrack);
    double dydY = Math.cos(this.thetaCrack);
    
    // derivatives of r and theta w.r.t global coordinate system
    double drdx = drdxL * dxdX + drdyL * dydX;
    double drdy = drdxL * dxdY + drdyL * dydY;
    double dtdx = dtdxL * dxdX + dtdyL * dydX;
    double dtdy = dtdxL * dxdY + dtdyL * dydY;
  
    // Shear modulus
    double mu = E / (2 * (1 + nu));
    //multiplier
    double constant = E * Math.pow(thickness, 3);
  
    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;
    double du3dr;
    double du3dt;
    
    if (n == 1) {
      // mode I
      du1dr = 9 * SQ2R * ((7 + nu) * C3T2 / 3 - (1 - nu) * CT2) / constant;
      du1dt = 6 * SQ2R * r * ((-7 - nu) * S3T2 / 2 + (1 - nu) * ST2 / 2) / constant;
  
      du2dr = 6 * CT2 * (4 - (1 + nu) * (1 + CT)) / (constant * SQ2R);
      du2dt = 6 * SQ2R * ((-ST2 * (4 - (1 + nu) * (1 + CT)) / 2) + CT2 * (4 - (1 + nu) * (1 - ST))) / constant;
      
      du3dr = 6 * (4 * ST2 - (1 + nu) * (CT2 * ST)) / (constant * SQ2R);
      du3dt = 6 * SQ2R * (2 * CT2 - (1 + nu) * (-ST2 * ST / 2 + CT2 * CT)) / constant;
  
      // compute derivative of displacement field of auxiliary field
      auxGradDipsPlate.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDipsPlate.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDipsPlate.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDipsPlate.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
      auxGradDipsPlate.setElement(2, 0, du3dr * drdx + du3dt * dtdx);
      auxGradDipsPlate.setElement(2, 1, du3dr * drdy + du3dt * dtdy);
  
    } else if (n == 2) {
      // mode II
      du1dr = 9 * SQ2R * ((-5 - 3 * nu) * S3T2 / 3 + (1 - nu) * ST2) / constant;
      du1dt = 6 * SQ2R * r * ((-5 - 3 * nu) * C3T2 / 2 + (1 - nu) * CT2 / 2) / constant;
  
      du2dr = 6 * ST2 * (4 + (1 + nu) * (1 + CT)) / (constant * SQ2R);
      du2dt = 6 * SQ2R * ((CT2 * (4 + (1 + nu) * (1 + CT)) / 2) + ST2 * (4 + (1 + nu) * (1 - ST))) / constant;
      
      du3dr = 6 * (-2 * CT2 * (1 - nu) + (1 + nu) * ST2 * ST) / (constant * SQ2R);
      du3dt = 6 * SQ2R * (ST2 * (1 - nu) + (1 + nu) * (CT2 * ST / 2 + ST2 * CT)) / constant;
  
      // compute derivative of displacement field of auxiliary field
      auxGradDipsPlate.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDipsPlate.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDipsPlate.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDipsPlate.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
      auxGradDipsPlate.setElement(2, 0, du3dr * drdx + du3dt * dtdx);
      auxGradDipsPlate.setElement(2, 1, du3dr * drdy + du3dt * dtdy);
      
    } else if (n == 3) {
      // mode III
      du1dr = 6 * ST2 / (5 * thickness * mu * SQ2R);
      du1dt = 6 * SQ2R * CT2 / (2 * 5 * thickness * mu);
  
      du2dr = 9 * SQ2R * 8 * (-ST2 - (1 - 3 * nu) * CT2 * CT) / (15 * constant);
      du2dt = 6 * SQ2R * r * 8 * (-CT2 / 2 - (1 + 3 * nu) * (-ST2 * ST / 2 + CT2 * CT)) / (15 * constant);
      
      du3dr = 9 * SQ2R * 8 * CT2 * (1 + (1 + 3 * nu) * CT) / (15 * constant);
      du3dt = 6 * SQ2R * r * 8 * (-ST2  * (1 + (1 + 3 * nu) * CT) / 2 + CT2 * (1 - (1 + 3 * nu) * ST)) / (15 * constant);
  
      // compute derivative of displacement field of auxiliary field
      auxGradDipsPlate.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDipsPlate.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDipsPlate.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDipsPlate.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
      auxGradDipsPlate.setElement(2, 0, du3dr * drdx + du3dt * dtdx);
      auxGradDipsPlate.setElement(2, 1, du3dr * drdy + du3dt * dtdy);
    }
    
    return auxGradDipsPlate;
  }

  /**
   * Return r & theta of a point in relation to the crack tip coordinate system.
   * 
   * @author Phillipe Alves - modified by Gabriela Fonseca
   * @param coordinates Cartesian coordinates of the point.
   * @return ArrayList<Double> (r is the first term and theta is the second).
   */
  public ArrayList<Double> geometricProperties(double[] crackTip, double[] coordinates) {

    double r;
    double theta;

    double a = coordinates[0];
    double b = coordinates[1];

    double lx, ly;

    double x0 = crackTip[0];
    double y0 = crackTip[1];

    lx = a - x0;
    ly = b - y0;

    double temp = Math.pow(lx, 2) + Math.pow(ly, 2);
    r = Math.sqrt(temp);

    if (r == 0) {
      theta = 0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0) {
        if (ly * lx < 0) {
          theta = 2 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx < 0) {
        if (ly * lx > 0) {
          theta = 2 * Math.PI - theta; // third quadrant
        }
      } else if (lx == 0) {
        if (ly < 0) {
          theta = 3 * Math.PI / 2; // third quadrant
        }
      }
    }

    // Storing r and theta at ArrayList
    ArrayList<Double> geoProp = new ArrayList<Double>();
    geoProp.add(r);
    geoProp.add(theta);

    return geoProp;
  }

  /**
   * Returns the elements selected to compute the Interaction Integral. These elements are the ones
   * inside the circle defined by the radius.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param radius the interaction integral radius
   * 
   * @return ArrayList<Element>
   */
  public ArrayList<Element> getIntegrationElements(double radius) {

    ArrayList<Element> integrationElements = new ArrayList<Element>();

    for (Element element : this.model.getElementsList()) {

      for (int i = 0; i < element.getIncidence().size(); i++) {

        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();

        double rad = Math
            .sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));

        if (rad <= radius) {
          integrationElements.add(element);
          break;
        }
      }
    }
    return integrationElements;
  }

  /**
   * Returns the element that contains the crack tip point.
   * 
   * @author Mohammad Malekan
   * @return The crack tip element.
   */
  public Element getCrackTipElement() {

    Element crackTipElement = null;

    ListIterator<Element> elements = this.model.getElementsList().listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(this.crackTipPoint.getX(), this.crackTipPoint.getY()),
          element.getVertices())) {
        crackTipElement = element;
        break;
      }
    }
    return crackTipElement;
  }

  /**
   * Returns the diameter of the element, defined as the square root of the area.
   * 
   * @author Gabriela Fonseca
   * @return the diameter of the element.
   */
  public double getRadius() {

    Element e = this.getCrackTipElement();

    ArrayList<ElementLine> elemEdges = e.getShape().getLines(e.getIncidence());

    IMatrix coordsVertices = new IMatrix(elemEdges.size() + 1, 2);

    for (int i = 0; i < elemEdges.size(); i++) {
      coordsVertices.addElement(i, 0, elemEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, elemEdges.get(i).getNodes().get(0).getY());
    }

    coordsVertices.addElement(elemEdges.size(), 0, elemEdges.get(0).getNodes().get(0).getX());

    coordsVertices.addElement(elemEdges.size(), 1, elemEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;

    double secondaryDiagonal = 0.0;

    for (int i = 0; i < elemEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secondaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secondaryDiagonal) / 2;

    double diameter = Math.sqrt(area);

    double radius = diameter * this.getIntegRadius();

    return radius;
  }

  /**
   * Returns the elastic module corrected for the current analysis model.
   * 
   * @author Mohammad Malekan
   * 
   * @return double
   */
  public double getElasticModule() {

    double e = 0;

    if (this.getModel().getElementsList().get(0).getAnalysisModel() instanceof GFemPlaneStrain) {
      e = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase()) / (1 - Math.pow(
          this.getModel().getElementsList().get(0).getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"),
          2));
    } else {
      e = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    }

    return e;
  }

  /**
   * Returns the IMatrix containing the displacement derivatives from State 1 with respect to crack
   * tip local coordinate system.
   * 
   * @author Gabriela Fonseca
   * @param elm The element for witch the displacement derivatives are evaluated.
   * @param dg The degeneration for witch the displacement derivatives are evaluated.
   * 
   * @return IMatrix
   */
  public IMatrix getDisplacementsDerivativesState1(Element elm, Degeneration dg) {

    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();

    IVector displ = new IVector(elm.getStateVariables());

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(
        ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm),
        elm.getCartesianNodalCoordsMatrix());

    IMatrix dG = ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm);

    int nGl = dG.getNumCol();

    IMatrix matrixB = new IMatrix(4, nGl * 2);

    for (int i = 0; i < nGl; i++) {
      matrixB.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dG.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dG.getElement(3, i)); // dy/dy
    }

    IVector dispDerivativesGlobalVector = matrixB.mul(t.mul(displ));

    // Transforming the displacements derivatives into a matrix

    double duDx = dispDerivativesGlobalVector.getElement(0);
    double dvDx = dispDerivativesGlobalVector.getElement(1);
    double duDy = dispDerivativesGlobalVector.getElement(2);
    double dvDy = dispDerivativesGlobalVector.getElement(3);

    IMatrix dispDerivativesGlobalMatrix = new IMatrix(2, 2);
    dispDerivativesGlobalMatrix.setElement(0, 0, duDx);
    dispDerivativesGlobalMatrix.setElement(0, 1, dvDx);
    dispDerivativesGlobalMatrix.setElement(1, 0, duDy);
    dispDerivativesGlobalMatrix.setElement(1, 1, dvDy);

    // Rotation to crack tip local coordinate system

    IMatrix aux = this.getRotationMatrix().mul2(dispDerivativesGlobalMatrix);
    IMatrix dispDerivativesLocalMatrix = aux.mul2(this.getRotationMatrix().transpose3());

    return dispDerivativesLocalMatrix;
  }
  
  /**
   * Returns the IMatrix containing the displacement derivatives from State 1 with respect to crack
   * tip local coordinate system.
   * 
   * @author Gabriela Fonseca and Mohammad Malekan
   * @param elm The element for witch the displacement derivatives are evaluated.
   * @param dg The degeneration for witch the displacement derivatives are evaluated.
   * 
   * @return IMatrix
   */
  public IMatrix getDisplacementsDerivativesState1Plate(Element elm, Degeneration dg) {

    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();

    IVector displ = new IVector(elm.getStateVariables());

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(
        ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm),
        elm.getCartesianNodalCoordsMatrix());
    
    IMatrix cN = elm.getLocalCartesianNodalCoordsMatrix();
    IMatrix origDerivedShapeFunction = ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, cN);
    IMatrix shapeFunc = ((EnrichedShape) elm.getShape()).getShapeFunction(naturalCoords, elm);
    IMatrix dG =  ((GFemAnalysisModel) elm.getAnalysisModel()).getStateVariablesOperator(origDerivedShapeFunction, shapeFunc);

    int nGl = dG.getNumCol();

    IMatrix matrixB = new IMatrix(4, nGl * 2);

    for (int i = 0; i < nGl; i++) {
      matrixB.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dG.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dG.getElement(3, i)); // dy/dy
    }

    IVector dispDerivativesGlobalVector = matrixB.mul(t.mul(displ));

    // Transforming the displacements derivatives into a matrix

    double duDx = dispDerivativesGlobalVector.getElement(0);
    double dvDx = dispDerivativesGlobalVector.getElement(1);
    double duDy = dispDerivativesGlobalVector.getElement(2);
    double dvDy = dispDerivativesGlobalVector.getElement(3);
    double dwDx = dispDerivativesGlobalVector.getElement(4);
    double dwDy = dispDerivativesGlobalVector.getElement(5);

    IMatrix dispDerivativesGlobalMatrix = new IMatrix(2, 3);
    dispDerivativesGlobalMatrix.setElement(0, 0, duDx);
    dispDerivativesGlobalMatrix.setElement(0, 1, dvDx);
    dispDerivativesGlobalMatrix.setElement(1, 0, duDy);
    dispDerivativesGlobalMatrix.setElement(1, 1, dvDy);
    dispDerivativesGlobalMatrix.setElement(0, 2, dwDx);
    dispDerivativesGlobalMatrix.setElement(1, 2, dwDy);

    // Rotation to crack tip local coordinate system

    IMatrix aux = this.getRotationMatrixPlate().mul2(dispDerivativesGlobalMatrix);
    IMatrix dispDerivativesLocalMatrix = aux.mul2(this.getRotationMatrixPlate().transpose3());

    return dispDerivativesLocalMatrix;
  }

  /**
   * Returns the rotation matrix between the local crack tip system (x1, x2) and the global
   * coordinates system (X, Y).
   * 
   * @author Gabriela Fonseca
   * @return The rotation Matrix.
   */
  public IMatrix getRotationMatrix() {

    IMatrix rotationMatrix = new IMatrix(2, 2);

    rotationMatrix.setElement(0, 0, Math.cos(this.thetaCrack));
    rotationMatrix.setElement(0, 1, Math.sin(this.thetaCrack));
    rotationMatrix.setElement(1, 0, -Math.sin(this.thetaCrack));
    rotationMatrix.setElement(1, 1, Math.cos(this.thetaCrack));

    return rotationMatrix;
  }
  
  /**
   * 
   * @return
   */
  public IMatrix getRotationMatrixPlate() {

    IMatrix rotationMatrix = new IMatrix(3, 3);

    double alpha = this.thetaCrack;
    
    rotationMatrix.setElement(0, 0, Math.pow(Math.cos(alpha), 2));
    rotationMatrix.setElement(0, 1, Math.pow(Math.sin(alpha), 2));
    rotationMatrix.setElement(0, 2, 2 * Math.sin(alpha) * Math.sin(alpha));
    rotationMatrix.setElement(1, 0, Math.pow(Math.sin(alpha), 2)); 
    rotationMatrix.setElement(1, 1, Math.pow(Math.cos(alpha), 2));
    rotationMatrix.setElement(1, 2, -2 * Math.sin(alpha) * Math.sin(alpha));
    rotationMatrix.setElement(2, 0, -Math.sin(alpha) * Math.sin(alpha));
    rotationMatrix.setElement(2, 1, Math.sin(alpha) * Math.sin(alpha));
    rotationMatrix.setElement(2, 2, Math.pow(Math.cos(alpha), 2) - Math.pow(Math.sin(alpha), 2));

    return rotationMatrix;
  }

  /**
   * Returns the IVector containing the local derivatives (with respect to crack tip coordinate
   * system) of the weight function q. This function is taken to have a value of unity for all nodes
   * within the circle defined by the radius of the interaction integral and zero on the outer
   * contour.
   * 
   * @author Gabriela Fonseca
   * 
   * @param element The element for witch the q function is calculated
   * 
   * @return IVector
   */
  public IVector getdQ(Element element, Degeneration deg) {

    double[] q = new double[4];

    for (int i = 0; i < element.getIncidence().size(); i++) {

      // Definition of the weight function q:

      double xp = element.getIncidence().get(i).getX();
      double yp = element.getIncidence().get(i).getY();

      double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));

      if (rad <= this.getRadius()) {
        q[i] = 1.0;

      } else {
        q[i] = 0.0;
      }
    }

    IVector qNodalVector = new IVector(q);

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    EnrichedShape shape = (EnrichedShape) element.getShape();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Local Derivatives - DL Matrix
    IMatrix puLocalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);

    // Jacobian Matrix
    IMatrix jacobian = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN.getNumCol());
    jacobian.mul(puLocalDerivedShapeFunction, cN);

    // Inverse of Jacobian
    IMatrix j1 = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN.getNumCol());
    j1.setElement(0, 0, jacobian.getElement(1, 1));
    j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
    j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
    j1.setElement(1, 1, jacobian.getElement(0, 0));
    j1.transpose();
    j1.setScale(1.0 / jacobian.determinantLu());

    // Global Derivatives - DG Matrix
    IMatrix puGlobalDerivedShapeFunc = new IMatrix(cN.getNumCol(), puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunc.mul(j1, puLocalDerivedShapeFunction);

    // Weight function derivatives
    IVector dq = puGlobalDerivedShapeFunc.mul(qNodalVector);

    IVector dqCrackTipSystem;
    
    // Rotation matrix - crack tip coordinate system:
    if (element.getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
      dqCrackTipSystem = this.getRotationMatrixPlate().mul(dq);
    } else {
      dqCrackTipSystem = this.getRotationMatrix().mul(dq);
    }

    return dqCrackTipSystem;
  }

  /**
   * Returns a IVector containing the values of the stress field computed in the Gauss point.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the stresses will be evaluated.
   * @param deg The degeneration for witch the stresses will be evaluated.
   *
   * @return IVector
   * @throws Exception
   */
  public IVector getStressState1(Element element, Degeneration deg) throws Exception {

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();
    // COMPUTE THE STRESS OF ELEM AT GAUSS POINT
    IVector sigma = element.getPointDualInternalVariables(naturalCoords);
    IVector sigmaCrackTipSystem = new IVector(3);
    double cos2T = Math.cos(2 * thetaCrack);
    double sin2T = Math.sin(2 * thetaCrack);

    // Rotation to local crack tip system

    sigmaCrackTipSystem.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1))
        + 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * cos2T + sigma.getElement(2) * sin2T);

    sigmaCrackTipSystem.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1))
        - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * cos2T - sigma.getElement(2) * sin2T);

    sigmaCrackTipSystem.setElement(2,
        sigma.getElement(2) * cos2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * sin2T);

    return sigmaCrackTipSystem;
  }

  // ## BEGIN GETTERS AND SETTERS ##

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public double getThetaCrack() {
    return thetaCrack;
  }

  public void setThetaCrack(double thetaCrack) {
    this.thetaCrack = thetaCrack;
  }

  public IPoint3d getCrackTipPoint() {
    return crackTipPoint;
  }

  public void setCrackTipPoint(IPoint3d crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  public double getIntegRadius() {
    return integRadius;
  }

  public void setIntegRadius(double integRadius) {
    this.integRadius = integRadius;
  }

  public int[] getFractureModes() {
    return fractureModes;
  }

  public void setFractureModes(int[] fractureModes) {
    this.fractureModes = fractureModes;
  }

  // ## END GETTERS AND SETTERS ##

} // end class
