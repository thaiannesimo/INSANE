package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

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

  private boolean recoveredStressesSifs = false;

  // ## END ATTRIBUTES #

  /**
   * The class constructor.
   */
  public NewStressIntensityFactors(IPoint3d crackTip, double theta, double integrationRadius, int[] fracModes, Model model) {
    System.out.println("New SIFs: - crack tip = " + crackTip.getX());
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

    double[] interactionIntegralAux = { 0, 0 };

    double radius = this.getRadius();

    // System.out.println("\n\n ******* RADIUS = " + radius);

    ArrayList<Element> integrationElements = this.getIntegrationElements(radius);

    // LOOP OVER INTEGRATION ELEMENTS
    for (Element element : integrationElements) {
      // double kElement = 0.0;

      ListIterator<Element> le = ((ArrayList<Element>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();

      while (le.hasNext()) {
        element = le.next();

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
            auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(element, naturalCoords, this.fractureModes[k]);

            // Computing the interaction strain energy W(1,2)=
            // sigma_{ij}*epslon_{ij}
            double w = sigmaCrackTipSystem.getElement(0) * auxEpslonState2.getElement(0) + 2.0 * sigmaCrackTipSystem.getElement(2) * auxEpslonState2.getElement(2)
                + sigmaCrackTipSystem.getElement(1) * auxEpslonState2.getElement(1);

            // double w = sigmaCrackTipSystem.getElement(0) *
            // auxEpslonState2.getElement(0) + sigmaCrackTipSystem.getElement(2)
            // * auxEpslonState2.getElement(2);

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
            if (element.isRedefined()) {
              jac = 1.0;
            }

            // Final expression of the Interaction Integral
            interactionIntegralAux[k] += (i1 + i2 - w * dqCrackTipSystem.getElement(0)) * degeneration.getRepresentation().getWeight() * jac;
          }
        }
        // kElement = this.getKi(element, 1);
        // kElement = kElement * 2.0 / this.getElasticModule();
        // kI += kElement;
      }

      // end of loop over integration elements
    }

    // Calculating SIFs

    double e = this.getElasticModule();

    ArrayList<Double> stressIntensityFactors = new ArrayList<Double>();

    for (int i = 0; i < interactionIntegralAux.length; i++) {

      // K_I
      if (i == 0) {
        stressIntensityFactors.add(e * interactionIntegralAux[0] / 2.0);
      }
      // K_II
      else if (i == 1) {
        stressIntensityFactors.add(e * interactionIntegralAux[1] / 2.0);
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

    // Aqui usamos o elemento filho, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - this.thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);

    // Derivatives of r and theta with respect to crack tip coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    // double e = this.getElasticModule();
    double e = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);

    // The Kolosov coefficient
    double k = 0.0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3.0 - poisson) / (1.0 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3.0 - 4.0 * poisson;
    }
    double mu = e / (2.0 * (1.0 + poisson));

    double constant = Math.sqrt(1.0 / (2.0 * Math.PI)) / (2.0 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 - 1.0);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4.0 * sinT2 * sinT2 - 2.0 * cosT2 * cosT2 + 1.0);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2.0 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4.0 * sinT2 * sinT2 + 2.0 * cosT2 * cosT2 + 1.0);

      du2dr = -constant * 0.5 * (1.0 / sqr) * cosT2 * (k - 2.0 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 + 1.0);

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

    // Aqui usamos o elemento local, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - this.thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    // double e = this.getElasticModule();
    double e = this.getModel().getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);

    // the Kolosov coefficient
    double k = 0.0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3.0 - nu) / (1.0 + nu);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3.0 - 4.0 * nu;
    }
    double mu = e / (2.0 * (1 + nu));

    double constant = Math.sqrt(1.0 / (2.0 * Math.PI)) / (2.0 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 - 1.0);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4.0 * sinT2 * sinT2 - 2.0 * cosT2 * cosT2 + 1.0);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2.0 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4.0 * sinT2 * sinT2 + 2.0 * cosT2 * cosT2 + 1.0);

      du2dr = -constant * 0.5 * (1.0 / sqr) * cosT2 * (k - 2.0 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 + 1.0);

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
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);
    double cos3T2 = Math.cos(3 * theta / 2.0);
    double sin3T2 = Math.sin(3 * theta / 2.0);

    double constant = 1.0 / (Math.sqrt(2.0 * (Math.PI) * r));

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

    double temp = Math.pow(lx, 2.0) + Math.pow(ly, 2.0);
    r = Math.sqrt(temp);

    if (r == 0.0) {
      theta = 0.0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0.0) {
        if (ly * lx < 0.0) {
          theta = 2.0 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx < 0.0) {
        if (ly * lx > 0.0) {
          theta = 2.0 * Math.PI - theta; // third quadrant pi +theta? GMF
          // 15/10/2020
        }
      } else if (lx == 0.0) {
        if (ly < 0.0) {
          theta = 3.0 * Math.PI / 2.0; // third quadrant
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

    // System.out.println("\nIntegration elements - NEWSIFS");

    // ArrayList<Element> integrationElements = new ArrayList<Element>();
    ArrayList<Element> integrationElements2 = new ArrayList<Element>();

    for (Element element : this.model.getElementsList()) {

      int cont = 0;

      for (int i = 0; i < element.getIncidence().size(); i++) {

        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();

        double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2.0) + Math.pow((this.crackTipPoint.getY() - yp), 2.0));

        if (rad <= radius) {
          cont++;

          // if (!integrationElements.contains(element)) {
          // integrationElements.add(element);
          // }

        }
      }

      if (cont > 0 && cont != element.getIncidence().size()) {

        if (!integrationElements2.contains(element)) {
          integrationElements2.add(element);
        }
        // System.out.println(element.getLabel());
      }
    }
    return integrationElements2;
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

    // Element e = this.getCrackTipElement();
    Element e = this.getModel().getElementsList().get(0);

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

    double area = Math.abs(principalDiagonal - secondaryDiagonal) / 2.0;

    double diameter = Math.sqrt(area);

    double radius = diameter * this.getIntegRadius();

    // Teste Rafael:
    // double radius = ((GFemModel) this.model).getRadiusSifs();

    return radius;
  }

  /**
   * Returns the elastic module corrected for the current analysis model.
   * 
   * @author Mohammad Malekan
   * @return The elastic module.
   */
  public double getElasticModule() {

    double e = 0.0;

    if (this.getModel().getElementsList().get(0).getAnalysisModel() instanceof GFemPlaneStrain) {

      e = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase())
          / (1.0 - Math.pow(this.getModel().getElementsList().get(0).getDegenerations().get(0).getMaterial().getMaterialValues("POISSON"), 2.0));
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

    IVector displ = null;

    // Deslocamentos nodais do elemento global:

    if (((GFemElement) elm).isStep3()) {
      Element globalElement = (Element) ((GFemElement) elm).getElementValues(GFemElement.GLOBAL_ELEMENT);
      displ = new IVector(globalElement.getStateVariables());
//       System.out.println("\n STEP 3");

    } else {
      displ = new IVector(elm.getStateVariables());
    }

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm);

//    boolean stop = false;
//    if (elm.getLabel().equals("28")) {
//      stop = true;
//    }
//
//    IMatrix rotationMatrix = new IMatrix(2, 2);
//
//    double theta = this.getThetaCrack();
//
//    rotationMatrix.setElement(0, 0, Math.cos(theta));
//    rotationMatrix.setElement(0, 1, Math.sin(theta));
//    rotationMatrix.setElement(1, 0, -Math.sin(theta));
//    rotationMatrix.setElement(1, 1, Math.cos(theta));
//
//    IMatrix dGrot = new IMatrix(dG.getNumRow(), dG.getNumCol());
//    IMatrix matrixB2 = new IMatrix(4, dG.getNumCol() * 2);
//    for (int i = 0; i < dG.getNumCol(); i++) {
//
//      double duDx = dG.getElement(0, i);
//      double dvDx = dG.getElement(1, i);
//      double duDy = dG.getElement(2, i);
//      double dvDy = dG.getElement(3, i);
//
//      IVector nU = new IVector(2);
//      nU.setElement(0, duDx);
//      nU.setElement(1, duDy);
//
//      IVector nV = new IVector(2);
//      nV.setElement(0, dvDx);
//      nV.setElement(1, dvDy);
//
//      IVector nUrot = rotationMatrix.mul(nU);
//      IVector nVrot = rotationMatrix.mul(nV);
//
//      dGrot.setElement(0, i, nUrot.getElement(0));
//      dGrot.setElement(1, i, nVrot.getElement(0));
//      dGrot.setElement(2, i, nUrot.getElement(1));
//      dGrot.setElement(3, i, nVrot.getElement(1));
//
//      matrixB2.setElement(0, (2 * i), dGrot.getElement(0, i)); // du/dx
//      matrixB2.setElement(1, ((2 * i) + 1), dGrot.getElement(1, i)); // dv/dx
//      matrixB2.setElement(2, ((2 * i)), dGrot.getElement(2, i)); // du/dy
//      matrixB2.setElement(3, ((2 * i) + 1), dGrot.getElement(3, i)); // dy/dy
//
//    }
//
//    IMatrix r = new IMatrix(2 * dG.getNumCol(), 2 * dG.getNumCol());
//    for (int i = 0; i < dG.getNumCol(); i++) {
//      r.setElement(2 * i, 2 * i, Math.cos(theta));
//      r.setElement(2 * i, 2 * i + 1, Math.sin(theta));
//      r.setElement(2 * i + 1, 2 * i, -Math.sin(theta));
//      r.setElement(2 * i + 1, 2 * i + 1, Math.cos(theta));
//    }
//
//    matrixB2.mul(r);
//
//    IVector x = matrixB2.mul(displ);

    // antigo---------------

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(dG, elm.getCartesianNodalCoordsMatrix());

    // DG matrix (considering enrichment)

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

//    if (Math.abs(x.getElement(0) - dispDerivativesLocalMatrix.getElement(0, 0)) > 1E-10) {
////      System.out.println("Elemento " + elm.getLabel() + " Diferença nas derivadas!");
////      System.out.println( x);
////      System.out.println(dispDerivativesLocalMatrix);
//
//    }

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

    Element localElement = element;

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    if (((GFemElement) element).isStep3()) {
      Element globalElement = (Element) ((GFemElement) localElement).getElementValues(GFemElement.GLOBAL_ELEMENT);
      element = globalElement;

    }

    ArrayList<Double> q = new ArrayList<Double>();

    // Aqui, coordenadas nodais do elemento global: usar element
    for (int i = 0; i < element.getIncidence().size(); i++) {

      // Definition of the weight function q:

      double xp = element.getIncidence().get(i).getX();
      double yp = element.getIncidence().get(i).getY();

      double rad = Math.sqrt(Math.pow((this.crackTipPoint.getX() - xp), 2.0) + Math.pow((this.crackTipPoint.getY() - yp), 2.0));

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

    // Aqui: monta dL e dG de original shape funcion - usar o global (element),
    // pois n�o
    // envolve enriquecimento.

    // Calculating the local derivatives:

    EnrichedShape shape = (EnrichedShape) element.getShape();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Cuidado apenas com as coordenadas do ponto de gauss: naturais do elemento
    // global
    if (((GFemElement) localElement).isStep3()) {
      IVector cartesianCoords = localElement.getCartesianPointCoords(naturalCoords);
      // Natural coords in the global element:
      naturalCoords = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
    }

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

  /**
   * Returns a vector containing the values of the stress field computed in the
   * Gauss point.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the stresses will be evaluated.
   * @param deg The degeneration for witch the stresses will be evaluated.
   * @return IVector
   */
  public IVector getStressState1(Element element, Degeneration deg) {

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();
    IVector cartesianCoords = element.getCartesianPointCoords(naturalCoords);

    IVector sigma = null;

    if (this.isRecoveredStressesSifs()) {

      // Tens�es recuperadas: se for no problema global, passar elemento global
      // com coordenadas naturais do global:

      if (((GFemElement) element).isStep3()) {
        Element globalElement = (Element) ((GFemElement) element).getElementValues(GFemElement.GLOBAL_ELEMENT);
        naturalCoords = globalElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
        element = globalElement;
      }

      sigma = ((GFemElement) element).getRecoveredStressesAtGaussPoint(naturalCoords, cartesianCoords);
    }

    else {
      try {
        // C�lculo de tens�es no problema global enriquecido: chamar usando o
        // elemento filho, com o ponto de gauss do filho:

        // if (((GFemModel) this.getModel()).isDualProblem()) {
        // sigma = ((GFemElement)
        // element).getPointDualInternalVariablesDualEnriched(naturalCoords);
        // }
        //
        // else {
        sigma = element.getPointDualInternalVariables(naturalCoords);
        // }

      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    boolean stop = false;

    if (element.getLabel().equals("28")) {
      stop = true;
    }

    IVector sigmaCrackTipSystem = new IVector(3);
    double cos2T = Math.cos(2.0 * thetaCrack);
    double sin2T = Math.sin(2.0 * thetaCrack);

    // Rotation to local crack tip system:

    sigmaCrackTipSystem.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) + 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * cos2T + sigma.getElement(2) * sin2T);

    sigmaCrackTipSystem.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1)) - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * cos2T - sigma.getElement(2) * sin2T);

    sigmaCrackTipSystem.setElement(2, sigma.getElement(2) * cos2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * sin2T);

//    
//    Element globalElement = null;
//    if (((GFemElement) element).isStep3()) {
//      globalElement = (Element) ((GFemElement) element).getElementValues(GFemElement.GLOBAL_ELEMENT);
//    } else {
//      globalElement = element;
//    }
//    IMatrix cN = globalElement.getLocalCartesianNodalCoordsMatrix();
//
//    IMatrix dG = ((EnrichedShape) element.getShape()).getDerivedShapeFunction(naturalCoords, element);
//
//    double theta = this.getThetaCrack();
//
//    IMatrix rotationMatrix = new IMatrix(2, 2);
//    rotationMatrix.setElement(0, 0, Math.cos(theta));
//    rotationMatrix.setElement(0, 1, Math.sin(theta));
//    rotationMatrix.setElement(1, 0, -1.0 * Math.sin(theta));
//    rotationMatrix.setElement(1, 1, Math.cos(theta));
//
//    IMatrix rotatedDg = new IMatrix(dG.getNumRow(), dG.getNumCol());
//    IMatrix rotatedMatrixB = new IMatrix(4, dG.getNumCol() * 2);
//    for (int i = 0; i < dG.getNumCol(); i++) {
//
//      double duDx = dG.getElement(0, i);
//      double dvDx = dG.getElement(1, i);
//      double duDy = dG.getElement(2, i);
//      double dvDy = dG.getElement(3, i);
//
//      IVector nU = new IVector(2);
//      nU.setElement(0, duDx);
//      nU.setElement(1, duDy);
//
//      IVector nV = new IVector(2);
//      nV.setElement(0, dvDx);
//      nV.setElement(1, dvDy);
//
//      IVector nUrot = rotationMatrix.mul(nU);
//      IVector nVrot = rotationMatrix.mul(nV);
//
//      rotatedDg.setElement(0, i, nUrot.getElement(0));
//      rotatedDg.setElement(1, i, nVrot.getElement(0));
//      rotatedDg.setElement(2, i, nUrot.getElement(1));
//      rotatedDg.setElement(3, i, nVrot.getElement(1));
//    }
//
//    IMatrix secondDerivedShapeFunction = element.getShape().getSecondDerivedShapeFunction(naturalCoords, cN);
//    IMatrix shapeFunction = ((EnrichedShape) element.getShape()).getShapeFunction(naturalCoords, element);
//    // só usa dG e o número de colunas de cN:
//    rotatedMatrixB = ((GFemAnalysisModel) element.getAnalysisModel()).getInternalVariablesOperator(rotatedDg, secondDerivedShapeFunction, shapeFunction, cN);
//    rotatedMatrixB = element.getDegenerations().get(0).internalVariableOperatorModifier(rotatedMatrixB);
//
//    IMatrix matrixD = null;
//    try {
//      matrixD = deg.mountC();
//    } catch (Exception e3) {
//      // TODO Auto-generated catch block
//      e3.printStackTrace();
//    }
//    // IMatrix dB = new IMatrix(matrixD.getNumRow(),
//    // rotatedMatrixB.getNumCol());
//    // dB.mul(matrixD, rotatedMatrixB);
//
//    IMatrix rotationMatrix2 = new IMatrix(2 * dG.getNumCol(), 2 * dG.getNumCol());
//    for (int i = 0; i < dG.getNumCol(); i++) {
//      rotationMatrix2.setElement(2 * i, 2 * i, Math.cos(theta));
//      rotationMatrix2.setElement(2 * i, 2 * i + 1, Math.sin(theta));
//      rotationMatrix2.setElement(2 * i + 1, 2 * i, -1.0 * Math.sin(theta));
//      rotationMatrix2.setElement(2 * i + 1, 2 * i + 1, Math.cos(theta));
//    }
//
//    // dB.mul(rotationMatrix2);
//    // dB.transpose();
//
//    IVector displ = new IVector(globalElement.getStateVariables());
//    IVector rotDispl = rotationMatrix2.mul(displ);
//
//    IVector aux = rotatedMatrixB.mul(rotDispl);
//
//    IVector sig2 = matrixD.mul(aux);
//
//    if (Math.abs(sig2.getElement(0) - sigmaCrackTipSystem.getElement(0)) > 1e-10) {
//      System.out.println("\n Elemento " + element.getLabel() + " diferença nas tensões");
//      System.out.println("via dB: " + sig2);
//      System.out.println("via tensoes: " + sigmaCrackTipSystem);
//
//    }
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

  public boolean isRecoveredStressesSifs() {
    return recoveredStressesSifs;
  }

  public void setRecoveredStressesSifs(boolean recoveredStressesSifs) {
    this.recoveredStressesSifs = recoveredStressesSifs;
  }

  public double getKi(Element element, int fractureMode) {
    double kI = 0.0;

    ListIterator<Element> le = ((ArrayList<Element>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {
      Element localElement = le.next();
      ListIterator<Degeneration> gns = localElement.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) localElement.getAnalysisModel();
      // EnrichedShape shape = (EnrichedShape) element.getShape();
      EnrichedShape shapeSon = (EnrichedShape) localElement.getShape();

      IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();

      // Loop over integration points:
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) The terms from the auxiliary field:
        IVector auxEpslonState2 = this.getAuxEpslonState2(localElement, naturalCoords, fractureMode); // eps_11;
        // eps_22;
        // eps_12
        IVector auxStressState2 = this.getAuxStressState2(localElement, naturalCoords, fractureMode);// sig_11;
        // sig_22;
        // sig_12
        IMatrix auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(localElement, naturalCoords, fractureMode); // [u,x1
        // u,x2];
        // [v,x1
        // v,x2]

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ_2(localElement, degeneration); // q,x1;
        // q,x2

        IVector aux1 = new IVector(3);

        aux1.setElement(0, auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(0));
        aux1.setElement(1, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(1));
        aux1.setElement(2, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(0) + auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(1));

        IVector aux2 = new IVector(3);

        aux2.setElement(0, -1.0 * auxEpslonState2.getElement(0) * dqCrackTipSystem.getElement(0));
        aux2.setElement(1, -1.0 * auxEpslonState2.getElement(1) * dqCrackTipSystem.getElement(0));
        aux2.setElement(2, -2.0 * auxEpslonState2.getElement(2) * dqCrackTipSystem.getElement(0));

        IVector eps_zero = aux1.add2(aux2);

        IVector b = new IVector(2);

        b.setElement(0, auxStressState2.getElement(0) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(2) * dqCrackTipSystem.getElement(1));
        b.setElement(1, auxStressState2.getElement(2) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(1) * dqCrackTipSystem.getElement(1));

        // 2) The terms from the shape functions:

        // 2-a) (DB)^T

        IMatrix matrixB;
        IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(naturalCoords, localElement);
        IMatrix secondDerivedShapeFunction = localElement.getShape().getSecondDerivedShapeFunction(naturalCoords, cN);
        IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(naturalCoords, localElement);
        matrixB = ((GFemAnalysisModel) localElement.getAnalysisModel()).getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cN);
        matrixB = localElement.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

        IMatrix matrixD = null;
        try {
          matrixD = degeneration.mountC();
        } catch (Exception e3) {
          // TODO Auto-generated catch block
          e3.printStackTrace();
        }
        IMatrix BTranspD = new IMatrix(matrixB.getNumCol(), matrixD.getNumCol());
        BTranspD.mulTransposeLeft(matrixB, matrixD);
        // dBTransp.mul(matrixC, matrixB);
        // dBTransp.transpose();

        // 2-b) LN

        // IMatrix lNtransp = this.getlN(matrixB);

        IMatrix lNtransp = this.getlN(localElement, degeneration);

        lNtransp.transpose();

        // 3) Multiplying the terms from the auxiliary field and the shape
        // functions:

        IVector e1 = BTranspD.mul(eps_zero);

        IVector e2 = lNtransp.mul(b);

        IVector e = e1.add2(e2);

        IVector displ = new IVector(element.getStateVariables());
        double k = e.dot(displ);

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cN);
        if (localElement.isRedefined()) {
          jac = 1.0;
        }
        double coeff = localElement.getElmCoefficient();

        // Computing vector e in the current integration point:
        k = k * weight * jac * integrationFactor * coeff;

        // E*/2:

        double e_modified = this.getElasticModule(localElement);
        k = k * (e_modified / 2.0);

        kI += k;

      }
    }

    return kI;

  }

  public double getElasticModule(Element localElement) {

    double e_modified = 0.0;

    double e = (double) ((GFemElement) localElement).getElementValues(GFemElement.MATERIAL_E);
    double poisson = (double) ((GFemElement) localElement).getElementValues(GFemElement.MATERIAL_POISSON);

    if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {

      e_modified = e / (1.0 - poisson * poisson);
    } else {
      e_modified = e;
    }

    return e_modified;
  }

  public IMatrix getlN(IMatrix matrixB) {

    IMatrix lN = new IMatrix(2, matrixB.getNumCol());
    lN.setZero();

    // Setting the first row:
    IVector firstRow = matrixB.getRowInVectorForm(0);
    double[] firstRowArray = firstRow.getVector();
    lN.setRow(0, firstRowArray);

    // Setting the second row

    for (int i = 0; i < matrixB.getNumCol() - 1; i++) {
      double aux = matrixB.getElement(0, i);
      lN.setElement(1, (i + 1), aux);

    }

    return lN;
  }

  public IMatrix getlN(Element element, Degeneration deg) {

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) element.getShape()).getDerivedShapeFunction(naturalCoords, element);

    // DG matrix (considering enrichment)

    int nGl = dG.getNumCol();

    IMatrix matrixB = new IMatrix(4, nGl * 2);

    for (int i = 0; i < nGl; i++) {
      matrixB.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dG.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dG.getElement(3, i)); // dy/dy
    }

    IMatrix lN = new IMatrix(2, matrixB.getNumCol());
    lN.setRow(0, matrixB.getRowInVectorForm(0));
    lN.setRow(1, matrixB.getRowInVectorForm(1));

    return lN;
  }

  public IMatrix getDisplacementsDerivativesState1_2(Element elm, Degeneration dg) {

    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();

    IVector displ = null;

    // Deslocamentos nodais do elemento global:
    if (((GFemElement) elm).isStep3()) {
      Element globalElement = (Element) ((GFemElement) elm).getElementValues(GFemElement.GLOBAL_ELEMENT);
      displ = new IVector(globalElement.getStateVariables());

    } else {
      displ = new IVector(elm.getStateVariables());
    }

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm);

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(dG, elm.getCartesianNodalCoordsMatrix());

    // DG matrix (considering enrichment)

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

    // The rotation matrix:
    IMatrix rotationMatrix = new IMatrix(2, 2);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) elm).getElementValues(GFemElement.CRACK);

    double theta = crack.getLastTheta0();

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    IMatrix aux = rotationMatrix.mul2(dispDerivativesGlobalMatrix);
    IMatrix dispDerivativesLocalMatrix = aux.mul2(rotationMatrix.transpose3());

    return dispDerivativesLocalMatrix;
  }

  // /**
  // * Returns the rotation matrix between the local crack tip system (x1, x2)
  // and
  // * the global coordinates system (X, Y).
  // *
  // * @author Gabriela Fonseca
  // * @return The rotation Matrix.
  // */
  // public IMatrix getRotationMatrix() {
  //
  // IMatrix rotationMatrix = new IMatrix(2, 2);
  //
  // Model globalModel =
  // this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
  // NewLefmCrackGrowthByGfem crack = ((GFemModel)
  // globalModel).getDiscontinuitiesNewLefmCrack().get(0);
  //
  // double theta = crack.getLastTheta0();
  //
  // // Alterar para o angulo correto da trinca:
  //
  // rotationMatrix.setElement(0, 0, Math.cos(theta));
  // rotationMatrix.setElement(0, 1, Math.sin(theta));
  // rotationMatrix.setElement(1, 0, -Math.sin(theta));
  // rotationMatrix.setElement(1, 1, Math.cos(theta));
  //
  // return rotationMatrix;
  // }

  public IVector getAuxEpslonState2_2(Element element, double[] g, int n) {

    IVector auxEpslon = new IVector(3);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double poisson = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_POISSON);

    double[] crackTipCoords = crack.getLastPoint().getCoords();

    // Aqui usamos o elemento filho, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);

    // Derivatives of r and theta with respect to crack tip coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    // double e = this.getElasticModule();
    double e = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_E);

    // The Kolosov coefficient
    double k = 0.0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3.0 - poisson) / (1.0 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3.0 - 4.0 * poisson;
    }
    double mu = e / (2.0 * (1.0 + poisson));

    double constant = Math.sqrt(1.0 / (2.0 * Math.PI)) / (2.0 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 - 1);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4.0 * sinT2 * sinT2 - 2.0 * cosT2 * cosT2 + 1);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2.0 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4.0 * sinT2 * sinT2 + 2.0 * cosT2 * cosT2 + 1);

      du2dr = -constant * 0.5 * (1 / sqr) * cosT2 * (k - 2.0 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 + 1);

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
  public IMatrix getAuxGradDisplacementsState2_2(Element element, double[] g, int n) {

    IMatrix auxGradDisplacements = new IMatrix(2, 2);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double poisson = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_POISSON);

    double[] crackTipCoords = { crack.getLastPoint().getX(), crack.getLastPoint().getY() };

    // Aqui usamos o elemento local, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    double e = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_E);

    // the Kolosov coefficient
    double k = 0.0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3.0 - poisson) / (1.0 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3.0 - 4.0 * poisson;
    }
    double mu = e / (2.0 * (1.0 + poisson));

    double constant = Math.sqrt(1.0 / (2.0 * Math.PI)) / (2.0 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 - 1);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4.0 * sinT2 * sinT2 - 2.0 * cosT2 * cosT2 + 1);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);// du_dx
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);// du_dy
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);// dv_dx
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);// dv_dy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2.0 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4.0 * sinT2 * sinT2 + 2.0 * cosT2 * cosT2 + 1);

      du2dr = -constant * 0.5 * (1 / sqr) * cosT2 * (k - 2.0 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 + 1);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);  // du_dx
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);// du_dy
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);// dv_dx
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);// dv_dy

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
  public IVector getAuxStressState2_2(Element e, double[] g, int n) {

    IVector auxStress = new IVector(3);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) e).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double[] crackTipCoords = { crack.getLastPoint().getX(), crack.getLastPoint().getY() };

    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);
    double cos3T2 = Math.cos(3 * theta / 2.0);
    double sin3T2 = Math.sin(3 * theta / 2.0);

    double constant = 1.0 / (Math.sqrt(2.0 * (Math.PI) * r));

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
  public ArrayList<Double> geometricProperties_2(double[] crackTip, double[] coordinates) {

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

    double temp = Math.pow(lx, 2.0) + Math.pow(ly, 2.0);
    r = Math.sqrt(temp);

    if (r == 0.0) {
      theta = 0.0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0.0) {
        if (ly * lx < 0.0) {
          theta = 2.0 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx < 0.0) {
        if (ly * lx > 0.0) {
          theta = 2.0 * Math.PI - theta; // third quadrant pi +theta? GMF
          // 15/10/2020
        }
      } else if (lx == 0.0) {
        if (ly < 0.0) {
          theta = 3.0 * Math.PI / 2.0; // third quadrant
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
   * Returns the IVector containing the local derivatives (with respect to crack
   * tip coordinate system) of the weight function q. This function is taken to
   * have a value of unity for all nodes within the circle defined by the radius
   * of the interaction integral and zero on the outer contour.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the q function is calculated.
   * @return IVector
   */
  public IVector getdQ_2(Element element, Degeneration deg) {

    Element localElement = element;

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    if (((GFemElement) element).isStep3()) {
      Element globalElement = (Element) ((GFemElement) localElement).getElementValues(GFemElement.GLOBAL_ELEMENT);
      element = globalElement;

    }

    double radius = this.getRadius();

    ArrayList<Double> q = new ArrayList<Double>();

    // Aqui, coordenadas nodais do elemento global: usar element
    for (int i = 0; i < element.getIncidence().size(); i++) {

      // Definition of the weight function q:

      double xp = element.getIncidence().get(i).getX();
      double yp = element.getIncidence().get(i).getY();

      IPoint3d crackTipPoint = ((NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK)).getLastPoint();

      double rad = Math.sqrt(Math.pow((crackTipPoint.getX() - xp), 2.0) + Math.pow((crackTipPoint.getY() - yp), 2.0));

      if (rad <= radius) {
        q.add(1.0);

      } else {
        q.add(0.0);
      }
    }

    IVector qNodalVector = new IVector(q.size());
    for (int i = 0; i < q.size(); i++) {
      qNodalVector.setElement(i, q.get(i));

    }

    // Aqui: monta dL e dG de original shape funcion - usar o global (element),
    // pois n�o
    // envolve enriquecimento.

    // Calculating the local derivatives:

    EnrichedShape shape = (EnrichedShape) element.getShape();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Cuidado apenas com as coordenadas do ponto de gauss: naturais do elemento
    // global
    if (((GFemElement) element).isStep3()) {
      IVector cartesianCoords = localElement.getCartesianPointCoords(naturalCoords);
      // Natural coords in the global element:
      naturalCoords = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
    }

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

    // The rotation matrix:
    IMatrix rotationMatrix = new IMatrix(2, 2);

    double theta = ((NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK)).getLastTheta0();

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    // Rotation matrix - crack tip coordinate system:
    IVector dqCrackTipSystem = rotationMatrix.mul(dq);

    return dqCrackTipSystem;
  }

  // ## END GETTERS AND SETTERS ##

} // end class
