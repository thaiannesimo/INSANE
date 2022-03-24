package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.problemdriver.RmThinPlateSubstituteShearStrain;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis2D;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class to compute Interaction Integral, I, aiming to calculate mode I & II
 * SIF for planes stress and plane strain problems.
 * 
 * @see A Finite Element Method for Crack Growth Without Remeshing (Moes, Dolbow
 *      and Belytschko (1999)).
 * @author Gabriela Fonseca - based on StressIntensityFactors class from
 *         Mohammad Malekan.
 */
public class NewStressIntensityFactors {

  // ## BEGIN ATTRIBUTES #

  /** The model of this discontinuity. */
  private Model model;

  /** The angle of the crack tip with respect to global X axis. */
  private double thetaCrack;

  /** The crack tip point. */
  private IPoint3d crackTipPoint;

  /**
   * The multiplier (defined by user) used to compute the interaction integral
   * radius.
   */
  private double integRadius;

  /**
   * The fracture modes of the analysis (1 for Mode I, 2 for Mode II, 3 for Mode
   * III, 4 for modes I and II).
   */
  private int[] fractureModes;

  // ## END ATTRIBUTES #

  /**
   * The class constructor.
   */
  public NewStressIntensityFactors(IPoint3d crackTip, double theta, double integrationRadius, int[] fracModes, Model model) {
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
   * @see Equation (41) from A Finite Element Method for Crack Growth Without
   *      Remeshing (Moes, Dolbow and Belytschko (1999)).
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   */
  public ArrayList<Double> getInteractionIntegral() {

    if (this.getModel() instanceof XigaModel) {

      double[] interactionIntegralAux = { 0, 0 };

      double radius = this.getRadius();

      ArrayList<Element> integrationElements = this.getIntegrationElements(radius);

      // LOOP OVER INTEGRATION ELEMENTS
      for (Element element : integrationElements) {

        // double[] contri = { 0, 0 };

        IMatrix cE = ((QuadrilateralIga) ((XigaElement) element).getParametricElm()).getcE();
        IVector wE = ((QuadrilateralIga) ((XigaElement) element).getParametricElm()).getWeightElement();

        // LOOP OVER GAUSS POINTS
        for (Degeneration degeneration : element.getDegenerations()) {

          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Derivatives of weight function q
          IVector dqCrackTipSystem = this.getdQ(element, degeneration);

          if (element.getDegenerations().get(0) == degeneration) {

            System.out.println("dq do Elemento " + element.getLabel() + " :");
            System.out.println(dqCrackTipSystem);
          }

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
            auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(element, naturalCoords, this.fractureModes[k]);

            // Computing the interaction strain energy W(1,2)=
            // sigma_{ij}*epslon_{ij}
            double w = sigmaCrackTipSystem.getElement(0) * auxEpslonState2.getElement(0) + 2 * sigmaCrackTipSystem.getElement(2) * auxEpslonState2.getElement(2)
                + sigmaCrackTipSystem.getElement(1) * auxEpslonState2.getElement(1);

            // Computing terms in the interaction integral I1
            double i1 = (sigmaCrackTipSystem.getElement(0) * auxGradDisplacementsState2.getElement(0, 0) + sigmaCrackTipSystem.getElement(2) * auxGradDisplacementsState2.getElement(1, 0))
                * dqCrackTipSystem.getElement(0)
                + (sigmaCrackTipSystem.getElement(2) * auxGradDisplacementsState2.getElement(0, 0) + sigmaCrackTipSystem.getElement(1) * auxGradDisplacementsState2.getElement(1, 0))
                    * dqCrackTipSystem.getElement(1);

            // Computing terms in the interaction integral I2
            double i2 = (auxStressState2.getElement(0) * dUdx1 + auxStressState2.getElement(2) * dVdx1) * dqCrackTipSystem.getElement(0)
                + (auxStressState2.getElement(2) * dUdx1 + auxStressState2.getElement(1) * dVdx1) * dqCrackTipSystem.getElement(1);

            // Calculating the jacobian for the numerical integration
            IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
            double jac = element.getAnalysisModel().getJacobianTransformation(element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, cN, cE, wE), cN);

            // Final expression of the Interaction Integral
            interactionIntegralAux[k] += (i1 + i2 - w * dqCrackTipSystem.getElement(0)) * degeneration.getRepresentation().getWeight() * jac;

            // contri[k] += (i1 + i2 - w * dqCrackTipSystem.getElement(0)) *
            // degeneration.getRepresentation().getWeight() * jac;

          }
        }

        // System.out.println("Elemento " + element.getLabel());
        // System.out.println(contri[0]);

      } // end of loop over integration elements

      // Calculating SIFs

      double e = this.getElasticModule();

      ArrayList<Double> stressIntensityFactors = new ArrayList<Double>();

      for (int i = 0; i < interactionIntegralAux.length; i++) {

        // K_I
        if (i == 0) {
          stressIntensityFactors.add(e * interactionIntegralAux[0] / 2);
        }
        // K_II
        else if (i == 1) {
          stressIntensityFactors.add(e * interactionIntegralAux[1] / 2);
        }
      }
      return stressIntensityFactors;

    } else {

      double[] interactionIntegralAux = { 0, 0 };

      double radius = this.getRadius();

      ArrayList<Element> integrationElements = this.getIntegrationElements(radius);

      // LOOP OVER INTEGRATION ELEMENTS
      for (Element element : integrationElements) {

        double[] contri = { 0, 0 };

        // LOOP OVER GAUSS POINTS
        for (Degeneration degeneration : element.getDegenerations()) {

          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Derivatives of weight function q
          IVector dqCrackTipSystem = this.getdQ(element, degeneration);

          if (element.getDegenerations().get(0) == degeneration) {

            System.out.println("dq do Elemento " + element.getLabel() + " :");
            System.out.println(dqCrackTipSystem);
          }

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
            auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(element, naturalCoords, this.fractureModes[k]);

            // Computing the interaction strain energy W(1,2)=
            // sigma_{ij}*epslon_{ij}
            double w = sigmaCrackTipSystem.getElement(0) * auxEpslonState2.getElement(0) + 2 * sigmaCrackTipSystem.getElement(2) * auxEpslonState2.getElement(2)
                + sigmaCrackTipSystem.getElement(1) * auxEpslonState2.getElement(1);

            // Computing terms in the interaction integral I1
            double i1 = (sigmaCrackTipSystem.getElement(0) * auxGradDisplacementsState2.getElement(0, 0) + sigmaCrackTipSystem.getElement(2) * auxGradDisplacementsState2.getElement(1, 0))
                * dqCrackTipSystem.getElement(0)
                + (sigmaCrackTipSystem.getElement(2) * auxGradDisplacementsState2.getElement(0, 0) + sigmaCrackTipSystem.getElement(1) * auxGradDisplacementsState2.getElement(1, 0))
                    * dqCrackTipSystem.getElement(1);

            // Computing terms in the interaction integral I2
            double i2 = (auxStressState2.getElement(0) * dUdx1 + auxStressState2.getElement(2) * dVdx1) * dqCrackTipSystem.getElement(0)
                + (auxStressState2.getElement(2) * dUdx1 + auxStressState2.getElement(1) * dVdx1) * dqCrackTipSystem.getElement(1);

            // Calculating the jacobian for the numerical integration
            IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
            double jac = element.getAnalysisModel().getJacobianTransformation(element.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoords, cN), cN);

            // Final expression of the Interaction Integral
            interactionIntegralAux[k] += (i1 + i2 - w * dqCrackTipSystem.getElement(0)) * degeneration.getRepresentation().getWeight() * jac;

            // contri[k] += (i1 + i2 - w * dqCrackTipSystem.getElement(0)) *
            // degeneration.getRepresentation().getWeight() * jac;

          }
        }
        // System.out.println("Elemento " + element.getLabel());
        // System.out.println(contri[0]);
      } // end of loop over integration elements

      // Calculating SIFs

      double e = this.getElasticModule();

      ArrayList<Double> stressIntensityFactors = new ArrayList<Double>();

      for (int i = 0; i < interactionIntegralAux.length; i++) {

        // K_I
        if (i == 0) {
          stressIntensityFactors.add(e * interactionIntegralAux[0] / 2);
        }
        // K_II
        else if (i == 1) {
          stressIntensityFactors.add(e * interactionIntegralAux[1] / 2);
        }
      }
      return stressIntensityFactors;
    }
  }

  /**
   * Returns the IVector containing the deformation components from State 2.
   * 
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param element The element for witch the deformation componentes are
   *          evaluated.
   * @param g The natural coordinates of the gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * @return IVector
   */
  public IVector getAuxEpslonState2(Element element, double[] g, int n) {

    IVector auxEpslon = new IVector(3);

    double poisson = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.POISSON);

    double[] crackTipCoords = { this.crackTipPoint.getX(), this.crackTipPoint.getY() };

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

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

    // double e = this.getElasticModule();
    double e = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);

    // The Kolosov coefficient
    double k = 0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3 - poisson) / (1 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3 - 4 * poisson;
    }
    double mu = e / (2 * (1 + poisson));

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
   * @param element The element for witch the displacements derivatives are
   *          evaluated.
   * @param g The natural coordinates of the gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * @return IMatrix
   */
  public IMatrix getAuxGradDisplacementsState2(Element element, double[] g, int n) {

    IMatrix auxGradDisplacements = new IMatrix(2, 2);

    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");

    double[] crackTipCoords = { this.crackTipPoint.getX(), this.crackTipPoint.getY() };

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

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

    // double e = this.getElasticModule();
    double e = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);

    // the Kolosov coefficient
    double k = 0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3 - nu) / (1 + nu);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3 - 4 * nu;
    }
    double mu = e / (2 * (1 + nu));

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

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4 * sinT2 * sinT2 + 2 * cosT2 * cosT2 + 1);

      du2dr = -constant * 0.5 * (1 / sqr) * cosT2 * (k - 2 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2 * sinT2 * sinT2 - 4 * cosT2 * cosT2 + 1);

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
   * @param e The element for witch the stress field is evaluated.
   * @param g The natural coordinates of the Gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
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

    double lx;
    double ly;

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
   * Returns the elements selected to compute the Interaction Integral. These
   * elements are the ones inside the circle defined by the radius.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param radius the interaction integral radius
   * @return The elements to compute the Interaction Integral.
   */
  public ArrayList<Element> getIntegrationElements(double radius) {

    ArrayList<Element> integrationElements = new ArrayList<Element>();

    if (this.model instanceof XigaModel) {

      // integrationElements.add(this.model.getElementsList().get(34));
      // integrationElements.add(this.model.getElementsList().get(35));
      // integrationElements.add(this.model.getElementsList().get(27));
      // integrationElements.add(this.model.getElementsList().get(28));
      // integrationElements.add(this.model.getElementsList().get(29));
      // integrationElements.add(this.model.getElementsList().get(33));
      // integrationElements.add(this.model.getElementsList().get(39));
      // integrationElements.add(this.model.getElementsList().get(40));
      // integrationElements.add(this.model.getElementsList().get(41));

      /*
       * integrationElements.add(this.model.getElementsList().get(18));
       * integrationElements.add(this.model.getElementsList().get(19));
       * integrationElements.add(this.model.getElementsList().get(22));
       * integrationElements.add(this.model.getElementsList().get(23));
       * integrationElements.add(this.model.getElementsList().get(24));
       * integrationElements.add(this.model.getElementsList().get(27));
       * integrationElements.add(this.model.getElementsList().get(28));
       * integrationElements.add(this.model.getElementsList().get(29));
       * integrationElements.add(this.model.getElementsList().get(33));
       * integrationElements.add(this.model.getElementsList().get(34));
       */

      integrationElements.add(this.model.getElementsList().get(13));
      integrationElements.add(this.model.getElementsList().get(14));
      integrationElements.add(this.model.getElementsList().get(17));
      integrationElements.add(this.model.getElementsList().get(18));
      integrationElements.add(this.model.getElementsList().get(19));
      integrationElements.add(this.model.getElementsList().get(21));
      integrationElements.add(this.model.getElementsList().get(22));
      integrationElements.add(this.model.getElementsList().get(23));
      integrationElements.add(this.model.getElementsList().get(24));
      integrationElements.add(this.model.getElementsList().get(26));
      integrationElements.add(this.model.getElementsList().get(27));
      integrationElements.add(this.model.getElementsList().get(28));
      integrationElements.add(this.model.getElementsList().get(29));
      integrationElements.add(this.model.getElementsList().get(32));
      integrationElements.add(this.model.getElementsList().get(33));
      integrationElements.add(this.model.getElementsList().get(34));
      integrationElements.add(this.model.getElementsList().get(38));
      integrationElements.add(this.model.getElementsList().get(39));

      /*
       * integrationElements.add(this.model.getElementsList().get(8));
       * integrationElements.add(this.model.getElementsList().get(9));
       * integrationElements.add(this.model.getElementsList().get(12));
       * integrationElements.add(this.model.getElementsList().get(13));
       * integrationElements.add(this.model.getElementsList().get(14));
       * integrationElements.add(this.model.getElementsList().get(16));
       * integrationElements.add(this.model.getElementsList().get(17));
       * integrationElements.add(this.model.getElementsList().get(18));
       * integrationElements.add(this.model.getElementsList().get(19));
       * integrationElements.add(this.model.getElementsList().get(20));
       * integrationElements.add(this.model.getElementsList().get(21));
       * integrationElements.add(this.model.getElementsList().get(22));
       * integrationElements.add(this.model.getElementsList().get(23));
       * integrationElements.add(this.model.getElementsList().get(24));
       * integrationElements.add(this.model.getElementsList().get(25));
       * integrationElements.add(this.model.getElementsList().get(26));
       * integrationElements.add(this.model.getElementsList().get(27));
       * integrationElements.add(this.model.getElementsList().get(28));
       * integrationElements.add(this.model.getElementsList().get(29));
       * integrationElements.add(this.model.getElementsList().get(31));
       * integrationElements.add(this.model.getElementsList().get(32));
       * integrationElements.add(this.model.getElementsList().get(33));
       * integrationElements.add(this.model.getElementsList().get(34));
       * integrationElements.add(this.model.getElementsList().get(37));
       * integrationElements.add(this.model.getElementsList().get(38));
       * integrationElements.add(this.model.getElementsList().get(39));
       * integrationElements.add(this.model.getElementsList().get(43));
       * integrationElements.add(this.model.getElementsList().get(44));
       */

      /*
       * integrationElements.add(this.model.getElementsList().get(3));
       * integrationElements.add(this.model.getElementsList().get(4));
       * integrationElements.add(this.model.getElementsList().get(7));
       * integrationElements.add(this.model.getElementsList().get(8));
       * integrationElements.add(this.model.getElementsList().get(9));
       * integrationElements.add(this.model.getElementsList().get(11));
       * integrationElements.add(this.model.getElementsList().get(12));
       * integrationElements.add(this.model.getElementsList().get(13));
       * integrationElements.add(this.model.getElementsList().get(14));
       * integrationElements.add(this.model.getElementsList().get(15));
       * integrationElements.add(this.model.getElementsList().get(16));
       * integrationElements.add(this.model.getElementsList().get(17));
       * integrationElements.add(this.model.getElementsList().get(18));
       * integrationElements.add(this.model.getElementsList().get(19));
       * integrationElements.add(this.model.getElementsList().get(20));
       * integrationElements.add(this.model.getElementsList().get(21));
       * integrationElements.add(this.model.getElementsList().get(22));
       * integrationElements.add(this.model.getElementsList().get(23));
       * integrationElements.add(this.model.getElementsList().get(24));
       * integrationElements.add(this.model.getElementsList().get(25));
       * integrationElements.add(this.model.getElementsList().get(26));
       * integrationElements.add(this.model.getElementsList().get(27));
       * integrationElements.add(this.model.getElementsList().get(28));
       * integrationElements.add(this.model.getElementsList().get(29));
       * integrationElements.add(this.model.getElementsList().get(30));
       * integrationElements.add(this.model.getElementsList().get(31));
       * integrationElements.add(this.model.getElementsList().get(32));
       * integrationElements.add(this.model.getElementsList().get(33));
       * integrationElements.add(this.model.getElementsList().get(34));
       * integrationElements.add(this.model.getElementsList().get(36));
       * integrationElements.add(this.model.getElementsList().get(37));
       * integrationElements.add(this.model.getElementsList().get(38));
       * integrationElements.add(this.model.getElementsList().get(39));
       * integrationElements.add(this.model.getElementsList().get(42));
       * integrationElements.add(this.model.getElementsList().get(43));
       * integrationElements.add(this.model.getElementsList().get(44));
       * integrationElements.add(this.model.getElementsList().get(48));
       * integrationElements.add(this.model.getElementsList().get(49));
       */

    } else {

      for (Element element : this.model.getElementsList()) {

        for (int i = 0; i < element.getIncidence().size(); i++) {

          double xp = element.getIncidence().get(i).getX();
          double yp = element.getIncidence().get(i).getY();

          double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));

          if (rad <= radius) {
            integrationElements.add(element);
            break;
          }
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
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(this.crackTipPoint.getX(), this.crackTipPoint.getY()), element.getVertices())) {
        crackTipElement = element;
        break;
      }
    }
    return crackTipElement;
  }

  /**
   * Returns the radius used to select the elements for the Interaction
   * Integral.
   * <p>
   * The radius is defined as the diameter of the crack tip element (square root
   * of the area) multiplied by the "Interaction Integral radius multiplier"
   * (factor defined by the user).
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @return The radius for the Interaction Integral.
   */
  public double getRadius() {

    if (this.getModel() instanceof XigaModel) {

      double radius = 2 * this.getIntegRadius();
      return radius;
    }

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
   * @return The elastic module.
   */
  public double getElasticModule() {

    double e = 0;

    if (this.getModel().getElementsList().get(0).getAnalysisModel() instanceof GFemPlaneStrain) {

      e = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase())
          / (1 - Math.pow(this.getModel().getElementsList().get(0).getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"), 2));
    } else {
      e = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    }

    return e;
  }

  /**
   * Returns the IMatrix containing the displacement derivatives from State 1
   * with respect to crack tip local coordinate system.
   * 
   * @author Gabriela Fonseca
   * @param elm The element for witch the displacement derivatives are
   *          evaluated.
   * @param dg The degeneration for witch the displacement derivatives are
   *          evaluated.
   * @return IMatrix
   */
  public IMatrix getDisplacementsDerivativesState1(Element elm, Degeneration dg) {

    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();

    IVector displ = new IVector(elm.getStateVariables());

    /*
     * if (this.getModel() instanceof XigaModel) { IVector displAux = new
     * IVector(elm.getStateVariables()); int poly = ((XigaModel)
     * this.getModel()).getPoly(); IVector displAuxTotal = new
     * IVector(displAux.getSize()); // double[] DisplxList = new double[(poly +
     * 1) * (poly + 1)]; // double[] DisplyList = new double[(poly + 1) * (poly
     * + 1)]; double[] degAux = new double[2]; for (int count = 0; count < (poly
     * + 1) * (poly + 1); count++) { if (poly == 1) { switch (count) { case 0:
     * degAux[0] = -1; degAux[1] = -1; break; case 1: degAux[0] = 1; degAux[1] =
     * -1; break; case 2: degAux[0] = -1; degAux[1] = 1; break; case 3:
     * degAux[0] = 1; degAux[1] = 1; break; } } if (poly == 2) { switch (count)
     * { case 0: degAux[0] = -1; degAux[1] = -1; break; case 1: degAux[0] = 0;
     * degAux[1] = -1; break; case 2: degAux[0] = 1; degAux[1] = -1; break; case
     * 3: degAux[0] = -1; degAux[1] = 0; break; case 4: degAux[0] = 0; degAux[1]
     * = 0; break; case 5: degAux[0] = 1; degAux[1] = 0; break; case 6:
     * degAux[0] = -1; degAux[1] = 1; break; case 7: degAux[0] = 0; degAux[1] =
     * 1; break; case 8: degAux[0] = 1; degAux[1] = 1; break; } } if (poly == 3)
     * { switch (count) { case 0: degAux[0] = -1; degAux[1] = -1; break; case 1:
     * degAux[0] = -0.3333; degAux[1] = -1; break; case 2: degAux[0] = 0.3333;
     * degAux[1] = -1; break; case 3: degAux[0] = 1; degAux[1] = -1; break; case
     * 4: degAux[0] = -1; degAux[1] = -0.3333; break; case 5: degAux[0] =
     * -0.3333; degAux[1] = -0.3333; break; case 6: degAux[0] = 0.3333;
     * degAux[1] = -0.3333; break; case 7: degAux[0] = 1; degAux[1] = -0.3333;
     * break; case 8: degAux[0] = -1; degAux[1] = 0.3333; break; case 9:
     * degAux[0] = -0.3333; degAux[1] = 0.3333; break; case 10: degAux[0] =
     * 0.3333; degAux[1] = 0.3333; break; case 11: degAux[0] = 1; degAux[1] =
     * 0.3333; break; case 12: degAux[0] = -1; degAux[1] = 1; break; case 13:
     * degAux[0] = -0.3333; degAux[1] = 1; break; case 14: degAux[0] = 0.3333;
     * degAux[1] = 1; break; case 15: degAux[0] = 1; degAux[1] = 1; break; } }
     * double[] naturalCoordsAux = degAux; //IMatrix cE = ((QuadrilateralIga)
     * ((XigaElement) elm).getParametricElm()).getcE(); //IVector wE =
     * ((QuadrilateralIga) ((XigaElement)
     * elm).getParametricElm()).getWeightElement(); //EnrichedShapeXiga shape =
     * (EnrichedShapeXiga) elm.getShape(); IMatrix cN =
     * elm.getLocalCartesianNodalCoordsMatrix(); IMatrix shapeFunction =
     * ((EnrichedShapeXiga) elm.getShape()).getShapeFunction(naturalCoordsAux,
     * elm); //IMatrix nFinal = new IMatrix(3, elm.getNumberOfDegreesOfFreedom()
     * / 3); int tamanho = displ.getSize() / 2; IMatrix dis2 = new IMatrix(2,
     * tamanho); for (int k = 0; k < tamanho; k++) { dis2.setElement(0, k,
     * displ.getElement(2 * k)); dis2.setElement(1, k, displ.getElement(2 * k +
     * 1)); } IVector nEmX = shapeFunction.getRowInVectorForm(0); IVector
     * deslocU = dis2.getRowInVectorForm(0); double nXdU = nEmX.dot(deslocU);
     * IVector nEmY = shapeFunction.getRowInVectorForm(1); IVector deslocV =
     * dis2.getRowInVectorForm(1); double nYdV = nEmY.dot(deslocV); double
     * deslocxAux = 0; double deslocyAux = 0; for (int i = 0; i <
     * elm.getIncidence().size(); i++) { deslocxAux = deslocxAux +
     * displAux.getElement((i * 2)) * shapeFunction.getElement(i); deslocyAux =
     * deslocyAux + displAux.getElement((i * 2 + 1)) *
     * shapeFunction.getElement(i); } displAuxTotal.setElement((count * 2),
     * nXdU); displAuxTotal.setElement((count * 2 + 1), nYdV); } displ.zero();
     * displ=displAuxTotal; }
     */

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm), elm.getCartesianNodalCoordsMatrix());

    // DG matrix (considering enrichment)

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
   * Returns the rotation matrix between the local crack tip system (x1, x2) and
   * the global coordinates system (X, Y).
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
   * Returns the IVector containing the local derivatives (with respect to crack
   * tip coordinate system) of the weight function q. This function is taken to
   * have a value of unity for all nodes within the circle defined by the radius
   * of the interaction integral and zero on the outer contour.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the q function is calculated.
   * @return IVector
   */
  public IVector getdQ(Element element, Degeneration deg) {

    if (this.getModel() instanceof XigaModel) {

      // int poly = ((XigaModel) this.getModel()).getPoly();

      ArrayList<Double> q = new ArrayList<Double>();

      // double[] xList = new double[(poly + 1) * (poly + 1)];
      double[] xList = new double[4];
      // double[] yList = new double[(poly + 1) * (poly + 1)];
      double[] yList = new double[4];
      double[] degAux = new double[2];

      // for (int count = 0; count < (poly + 1) * (poly + 1); count++) {

      IMatrix cN2 = new IMatrix(4, 2);

      for (int count = 0; count < 4; count++) {

        // if (poly == 1) {

        switch (count) {
          case 0:
            degAux[0] = -1;
            degAux[1] = -1;
            break;

          case 1:
            degAux[0] = 1;
            degAux[1] = -1;
            break;

          case 2:
            degAux[0] = -1;
            degAux[1] = 1;
            break;

          case 3:
            degAux[0] = 1;
            degAux[1] = 1;
            break;
        }

        double[] naturalCoords = degAux;

        IMatrix cE = ((QuadrilateralIga) ((XigaElement) element).getParametricElm()).getcE();
        IVector wE = ((QuadrilateralIga) ((XigaElement) element).getParametricElm()).getWeightElement();

        EnrichedShapeXiga shape = (EnrichedShapeXiga) element.getShape();

        IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
        IVector ShapeFunction = shape.getOriginalShape().getShapeFunction(naturalCoords, cN, cE, wE);

        double xAux = 0;
        double yAux = 0;

        for (int i = 0; i < element.getIncidence().size(); i++) {
          xAux = xAux + element.getIncidence().get(i).getX() * ShapeFunction.getElement(i);
          yAux = yAux + element.getIncidence().get(i).getY() * ShapeFunction.getElement(i);
        }

        xList[count] = xAux;
        yList[count] = yAux;

      }

      cN2.setColumn(0, xList);
      cN2.setColumn(1, yList);

      // for (int i = 0; i < (poly + 1) * (poly + 1); i++) {

      for (int i = 0; i < 4; i++) {
        // Definition of the weight function q:

        // double xp = element.getIncidence().get(i).getX();
        // double yp = element.getIncidence().get(i).getY();

        double xp = xList[i];
        double yp = yList[i];

        double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));

        if (rad <= this.getRadius()) {
          q.add(1.0);

        } else {
          q.add(0.0);
        }
      }

      IVector qNodalVector = new IVector(q.size());
      for (int i = 0; i < q.size(); i++) {
        qNodalVector.setElement(i, q.get(i));

      }

      // Calculating the local derivatives:

      double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

      // IMatrix cE = ((QuadrilateralIga) ((XigaElement)
      // element).getParametricElm()).getcE();
      // IVector wE = ((QuadrilateralIga) ((XigaElement)
      // element).getParametricElm()).getWeightElement();

      IMatrix cE = new IMatrix(4, 4);
      cE.setZero();
      cE.setElement(0, 0, 1);
      cE.setElement(1, 1, 1);
      cE.setElement(2, 2, 1);
      cE.setElement(3, 3, 1);

      IVector wE = new IVector(4);
      wE.setElement(0, 1);
      wE.setElement(1, 1);
      wE.setElement(2, 1);
      wE.setElement(3, 1);

      // EnrichedShapeXiga shape = (EnrichedShapeXiga) element.getShape();

      NurbsBasis2D shape = new NurbsBasis2D();
      shape.setPoly(1);

      // IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

      // Local Derivatives - DL Matrix
      IMatrix puLocalDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN2, cE, wE);

      // IMatrix puLocalDerivedShapeFunction =
      // shape.getDerivedShapeFunction(naturalCoords, cN2);

      // Jacobian Matrix
      IMatrix jacobian = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN2.getNumCol());
      jacobian.mul(puLocalDerivedShapeFunction, cN2);

      // Inverse of Jacobian
      IMatrix j1 = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN2.getNumCol());
      j1.setElement(0, 0, jacobian.getElement(1, 1));
      j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
      j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
      j1.setElement(1, 1, jacobian.getElement(0, 0));
      j1.transpose();
      j1.setScale(1.0 / jacobian.determinantLu());

      // Global Derivatives - DG Matrix
      IMatrix puGlobalDerivedShapeFunc = new IMatrix(cN2.getNumCol(), puLocalDerivedShapeFunction.getNumCol());
      puGlobalDerivedShapeFunc.mul(j1, puLocalDerivedShapeFunction);

      // Weight function derivatives
      IVector dq = puGlobalDerivedShapeFunc.mul(qNodalVector);

      // Rotation matrix - crack tip coordinate system:
      IVector dqCrackTipSystem = this.getRotationMatrix().mul(dq);

      return dqCrackTipSystem;

    } else {

      ArrayList<Double> q = new ArrayList<Double>();

      for (int i = 0; i < element.getIncidence().size(); i++) {

        // Definition of the weight function q:

        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();

        double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2) + Math.pow((this.crackTipPoint.getY() - yp), 2));

        if (rad <= this.getRadius()) {
          q.add(1.0);

        } else {
          q.add(0.0);
        }
      }

      IVector qNodalVector = new IVector(q.size());
      for (int i = 0; i < q.size(); i++) {
        qNodalVector.setElement(i, q.get(i));

      }

      // Calculating the local derivatives:

      double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

      EnrichedShape shape;

      if (this.getModel() instanceof XigaModel) {
        shape = (EnrichedShapeXiga) element.getShape();
      } else {

        shape = (EnrichedShape) element.getShape();
      }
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

      // Rotation matrix - crack tip coordinate system:
      IVector dqCrackTipSystem = this.getRotationMatrix().mul(dq);

      return dqCrackTipSystem;
    }
  }

  /**
   * Returns a IVector containing the values of the stress field computed in the
   * Gauss point.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the stresses will be evaluated.
   * @param deg The degeneration for witch the stresses will be evaluated.
   * @return IVector
   */
  public IVector getStressState1(Element element, Degeneration deg) {

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    IVector sigma = null;
    ;

    try {
      sigma = element.getPointDualInternalVariables(naturalCoords);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    IVector sigmaCrackTipSystem = new IVector(3);
    double cos2T = Math.cos(2 * thetaCrack);
    double sin2T = Math.sin(2 * thetaCrack);

    // Rotation to local crack tip system:

    sigmaCrackTipSystem.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * cos2T + sigma.getElement(2) * sin2T);

    sigmaCrackTipSystem.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * cos2T - sigma.getElement(2) * sin2T);

    sigmaCrackTipSystem.setElement(2, sigma.getElement(2) * cos2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * sin2T);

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
