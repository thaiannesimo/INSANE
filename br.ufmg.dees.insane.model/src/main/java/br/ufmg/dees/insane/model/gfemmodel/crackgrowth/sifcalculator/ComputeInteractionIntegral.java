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

package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class to compute Interaction integral, I, aiming to calculate mode i & ii
 * SIF.
 * 
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 * @see An extended finite element library, Bordas et al., Int. J. Numer. Meth.
 *      Engng, 2006; n.2, pp. 1-33
 * @see Also, An Object-Oriented approach to the XFEM with Applications to
 *      Fracture Mechanics, Nguyen Vinh Phu, 2005
 */
public class ComputeInteractionIntegral {
  private Model model;
  private CrackData crackData;
  
  public ComputeInteractionIntegral () {
  }
  
  public ComputeInteractionIntegral (Model model, CrackData crackData) {
    this.model = model;
    this.crackData = crackData;
  }
  

  /**
   * compute the interaction integral for SIF calculation. Steps: 1- detection
   * of the elements on which we integrate 2- loop over these elements 3- loop
   * over Gauss points 4- computation of stress, strain in "LOCAL COORDINATES"!
   * 5- computation of the auxilliary fields: AuxStress and AuxEps and
   * AuxGradDisp 6- computation of I1 (for K_I) and I2 (For K_II)
   * 
   * @throws Exception
   */
  public ArrayList<Double> getInteractionIntegral() throws Exception {
    ArrayList<Double> InteractionIntegral = new ArrayList<Double>();
    double[] I = { 0, 0 };
    double dqdx1, dqdx2;
    // inclination angle and rotation matrix
    IMatrix r = new IMatrix(2, 2);
    double alpha = this.getCrackData().getCrackDirectionAngle();
    r.setElement(0, 0, Math.cos(alpha));
    r.setElement(0, 1, Math.sin(alpha));
    r.setElement(1, 0, -Math.sin(alpha));
    r.setElement(1, 1, Math.cos(alpha));

    IMatrix rTranspose = r.transpose3();

    // LOOP ON ELEMENTS IN THE INTEGRATION DOMAIN
    // radius of interaction integral domain
    double radius = this.crackData.getIntegralRadiusMultiplier() * Math.sqrt(this.getMyArea(this.getCrackTipElement()));
    ListIterator<Element> elements = this.getElementsIntIntegral(radius).listIterator();
    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    while (elements.hasNext()) {
      Element element = elements.next();
      ArrayList<Double> q = new ArrayList<Double>();
      for (int i = 0; i < element.getIncidence().size(); i++) {
        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();
        double rad = Math.sqrt(Math.pow((crackTipPoint.get(0) - xp), 2) + Math.pow((crackTipPoint.get(1) - yp), 2));
        if (rad <= radius) {
          q.add(1.0);
        } else {
          q.add(0.0);
        }
      }

      // Displacement
      IVector dispVector = new IVector(element.getStateVariables());
      // Loop over Element Gauss points
      ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
      // number of Gauss points in each element
      Shape shape = element.getShape();
      IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix origDerivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN);

        // calculating jacobian
        int jacobianNumRows = origDerivedShapeFunction.getNumRow();
        int jacobianNumCol = cN.getNumCol();
        IMatrix jacobian = new IMatrix(jacobianNumRows, jacobianNumCol);
        jacobian.mul(origDerivedShapeFunction, cN);

        // inverse of jacobian
        IMatrix j1 = new IMatrix(jacobianNumRows, jacobianNumCol);
        j1.setElement(0, 0, jacobian.getElement(1, 1));
        j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
        j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
        j1.setElement(1, 1, jacobian.getElement(0, 0));
        j1.transpose();
        j1.setScale(1.0 / jacobian.determinantLU());

        // calculating PUGlobalDerived
        IMatrix puGlobalDerivedShapeFunc = new IMatrix(2, origDerivedShapeFunction.getNumCol());
        puGlobalDerivedShapeFunc.mul(j1, origDerivedShapeFunction);

        IMatrix dU1dx = new IMatrix(2, 2);
        // Converting displacement vector to a matrix
        IMatrix disp = new IMatrix(4, 2);
        for (int j = 0; j < disp.getNumRow(); j++) {
          disp.setElement(j, 0, dispVector.getElement(2 * j));
          disp.setElement(j, 1, dispVector.getElement(2 * j + 1));
        }
        dU1dx.mul(puGlobalDerivedShapeFunc, disp);// dU1dx(1, 1) is du1/dx,
                                                  // dU1dx(1, 2) is du1/dy,
        // dU1dx(2, 1) is du2/dx, dU1dx(2, 2) is du2/dy

        // COMPUTE DERIVATIVES OF WEIGHT FUNCTION Q
        double dqdx = 0.0;
        double dqdy = 0.0;
        for (int i = 0; i < element.getIncidence().size(); i++) {
          dqdx += puGlobalDerivedShapeFunc.getElement(0, i) * q.get(i); // derivative
                                                                        // of q
                                                                        // w.r.t
                                                                        // global
                                                                        // x
          dqdy += puGlobalDerivedShapeFunc.getElement(1, i) * q.get(i); // derivative
                                                                        // of q
                                                                        // w.r.t
                                                                        // global
                                                                        // y
        }
        dqdx1 = dqdx * Math.cos(alpha) + dqdy * Math.sin(alpha);
        dqdx2 = -dqdx * Math.sin(alpha) + dqdy * Math.cos(alpha);

        // COMPUTE THE STRESS OF ELEM AT GAUSS POINT GP
        // IVector epsilon =
        // element.getPointInternalVariables(degeneration);//matrixB.mul(disp);
        IVector sigma = element.getPointDualInternalVariables(naturalCoords);// .getC().mul(epsilon);

        // TRANSFORM THESE TERMS OF STATE (1) TO LOCAL CRACK TIP COORDINATE
        // SYSTEM
        // using formula : (rot_matrix)*H*(rot_matrix)'
        IMatrix rdu1dx = r.mul2(dU1dx);
        IMatrix LocalGradDisp = rdu1dx.mul2(rTranspose);

        IVector LocalSigma = new IVector(3);
        double C2T = Math.cos(2 * alpha);
        double S2T = Math.sin(2 * alpha);

        LocalSigma.setElement(0, 0.5 * (sigma.getElement(0) + sigma.getElement(1))
            + 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T + sigma.getElement(2) * S2T);
        LocalSigma.setElement(1, 0.5 * (sigma.getElement(0) + sigma.getElement(1))
            - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * C2T - sigma.getElement(2) * S2T);
        LocalSigma.setElement(2, sigma.getElement(2) * C2T - 0.5 * (sigma.getElement(0) - sigma.getElement(1)) * S2T);

        // COMPUTATION OF COMPONENTS OF THE AUXILIARY FIELD
        IVector AuxEps = new IVector(3);
        IVector AuxStress = new IVector(3);
        IMatrix AuxGradDisp = new IMatrix(2, 2);

        // loop on modes
        for (int k = 0; k < crackData.getCrackModes().length; k++) {
          AuxEps = this.getAuxEps(element, naturalCoords, crackData.getCrackModes()[k]);
          AuxStress = this.getAuxStress(element, naturalCoords, crackData.getCrackModes()[k]);
          AuxGradDisp = this.getAuxGradDisp(element, naturalCoords, crackData.getCrackModes()[k]);

          // compute the interaction strain energy W(1,2)=
          // sigma_{ij}*epsilon_{ij}
          double W = LocalSigma.getElement(0) * AuxEps.getElement(0)
              + 2 * LocalSigma.getElement(2) * AuxEps.getElement(2) + LocalSigma.getElement(1) * AuxEps.getElement(1);
          // computing terms in the interaction integral ...
          double I1 = (LocalSigma.getElement(0) * AuxGradDisp.getElement(0, 0)
              + LocalSigma.getElement(2) * AuxGradDisp.getElement(1, 0)) * dqdx1
              + (LocalSigma.getElement(2) * AuxGradDisp.getElement(0, 0)
                  + LocalSigma.getElement(1) * AuxGradDisp.getElement(1, 0)) * dqdx2;

          double I2 = (AuxStress.getElement(0) * LocalGradDisp.getElement(0, 0)
              + AuxStress.getElement(2) * LocalGradDisp.getElement(1, 0)) * dqdx1
              + (AuxStress.getElement(2) * LocalGradDisp.getElement(0, 0)
                  + AuxStress.getElement(1) * LocalGradDisp.getElement(1, 0)) * dqdx2;

          I[k] += (I1 + I2 - W * dqdx1) * degeneration.getRepresentation().getWeight() * jacobian.determinantLU();
        }
      }

    } // end of loop over elements over integration circle
    for (int i = 0; i < I.length; i++) {
      InteractionIntegral.add(I[i]);
    }
    return InteractionIntegral;
  }

  public IVector getAuxEps(Element e, double[] g, int n) {
    IVector auxEpsilon = new IVector(3);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double[] crackTipCoords = { crackData.getCrackTipPoint().get(0), crackData.getCrackTipPoint().get(1) };
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.getCrackData().getCrackDirectionAngle();
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }
    double SQR = Math.sqrt(r);
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = CT;
    double drdy = ST;
    double dtdx = -ST / r;
    double dtdy = CT / r;
    // the Kolosov coefficient
    double K = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      K = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      K = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));

    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr, du1dt, du2dr, du2dt;
    if (n == 1) {
      // mode I
      du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
      du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);

      du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
      du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);

      // compute strain vector of auxiliary field
      auxEpsilon.setElement(0, du1dr * drdx + du1dt * dtdx); // epsilon_xx
      auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
      auxEpsilon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epsilon_xy

    } else if (n == 2) {
      // mode II
      du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
      du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);

      du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
      du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);

      // compute strain vector of auxiliary field
      auxEpsilon.setElement(0, du1dr * drdx + du1dt * dtdx); // epsilon_xx
      auxEpsilon.setElement(1, du2dr * drdy + du2dt * dtdy); // epsilon_yy
      auxEpsilon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epsilon_xy
    }

    return auxEpsilon;
  }

  public IVector getAuxStress(Element e, double[] g, int n) {
    IVector auxStress = new IVector(3);
    double[] crackTipCoords = { crackData.getCrackTipPoint().get(0), crackData.getCrackTipPoint().get(1) };
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.getCrackData().getCrackDirectionAngle();
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);
    double C3T2 = Math.cos(3 * theta / 2);
    double S3T2 = Math.sin(3 * theta / 2);

    double FACStress = 1 / (Math.sqrt(2 * (Math.PI) * r));

    if (n == 1) {
      // mode I
      // compute stress vector
      auxStress.setElement(0, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xx
      auxStress.setElement(1, FACStress * CT2 * (1. + ST2 * S3T2)); // sigma_yy
      auxStress.setElement(2, FACStress * ST2 * CT2 * C3T2); // sigma_xy

    } else if (n == 2) {
      // mode II
      auxStress.setElement(0, -FACStress * ST2 * (2. + CT2 * C3T2)); // sigma_xx
      auxStress.setElement(1, FACStress * ST2 * CT2 * C3T2); // sigma_yy
      auxStress.setElement(2, FACStress * CT2 * (1. - ST2 * S3T2)); // sigma_xy
    }

    return auxStress;
  }

  public IMatrix getAuxGradDisp(Element e, double[] g, int n) {
    IMatrix auxGradDips = new IMatrix(2, 2);
    double E = this.getModel().getMaterialsList().get(0).getMaterialValues("Elasticity".toUpperCase());
    double nu = this.getModel().getMaterialsList().get(0).getMaterialValues("POISSON");
    double[] crackTipCoords = { crackData.getCrackTipPoint().get(0), crackData.getCrackTipPoint().get(1) };
    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();
    double r = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(0);
    double theta = this.geometricProperties(crackTipCoords, natCoordsInCartesian).get(1);
    theta = theta - this.getCrackData().getCrackDirectionAngle();
    if (theta > Math.PI) {
      theta = theta - 2 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2 * Math.PI;
    }

    double SQR = Math.sqrt(r);
    double CT = Math.cos(theta);
    double ST = Math.sin(theta);
    double CT2 = Math.cos(theta / 2);
    double ST2 = Math.sin(theta / 2);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = CT;
    double drdy = ST;
    double dtdx = -ST / r;
    double dtdy = CT / r;
    // the Kolosov coefficient
    double K = 0;
    if (e.getAnalysisModel() instanceof PlaneStress) {
      K = (3 - nu) / (1 + nu);
    } else if (e.getAnalysisModel() instanceof PlaneStrain) {
      K = 3 - 4 * nu;
    }
    double mu = E / (2 * (1 + nu));

    double FACDisp = Math.sqrt(1 / (2 * Math.PI)) / (2 * mu);

    double du1dr, du1dt, du2dr, du2dt;
    if (n == 1) {
      // mode I
      du1dr = FACDisp * 0.5 / SQR * CT2 * (K - CT);
      du1dt = FACDisp * SQR * (-0.5 * ST2 * (K - CT) + CT2 * ST);

      du2dr = FACDisp * 0.5 / SQR * ST2 * (K - CT);
      du2dt = FACDisp * SQR * (0.5 * CT2 * (K - CT) + ST2 * ST);

      // compute derivative of displacement field of auxiliary field
      auxGradDips.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDips.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDips.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDips.setElement(1, 1, du2dr * drdy + du2dt * dtdy);

    } else if (n == 2) {
      // mode II
      du1dr = FACDisp * 0.5 / SQR * ST2 * (K + 2 + CT);
      du1dt = FACDisp * SQR * (0.5 * CT2 * (K + 2 + CT) - ST2 * ST);

      du2dr = -FACDisp * 0.5 * (1 / SQR) * CT2 * (K - 2 + CT);
      du2dt = -FACDisp * SQR * (-0.5 * ST2 * (K - 2 + CT) - CT2 * ST);

      // compute derivative of displacement field of auxiliary field
      auxGradDips.setElement(0, 0, du1dr * drdx + du1dt * dtdx);
      auxGradDips.setElement(0, 1, du1dr * drdy + du1dt * dtdy);
      auxGradDips.setElement(1, 0, du2dr * drdx + du2dt * dtdx);
      auxGradDips.setElement(1, 1, du2dr * drdy + du2dt * dtdy);
    }
    return auxGradDips;
  }

  /**
   * A method to obtain the elements in circle for Interaction integral.
   * 
   * @return list of element(s)
   */
  public ArrayList<Element> getElementsIntIntegral(double radius) {
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int nodeInsideCnt = 0;
      boolean elemOverCircle = false;
      for (int i = 0; i < element.getIncidence().size(); i++) {
        double xp = element.getIncidence().get(i).getX();
        double yp = element.getIncidence().get(i).getY();
        double rad = Math.sqrt(Math.pow((crackTipPoint.get(0) - xp), 2) + Math.pow((crackTipPoint.get(1) - yp), 2));
        if (rad <= radius) {
          elemOverCircle = true;
          if (rad < radius) {
            nodeInsideCnt++;
          }
        }
      }
      if (nodeInsideCnt > 0 && elemOverCircle && nodeInsideCnt < 4) {
        listOfElement.add(element);
      }
    }
    return listOfElement;
  }

  /**
   * A method to find an element that has the crackTip point.
   * 
   * @return element crackTipElement
   */
  public Element getCrackTipElement() {
    Element crackTipElem = null;
    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(crackTipPoint.get(0), crackTipPoint.get(1)),
          element.getVertices())) {
        boolean loopStop = false;
        for (int i = 0; i < this.getCrackData().getElemIntersectedByCrack().size(); i++) {
          if (!this.getCrackData().getElemIntersectedByCrack().get(i).equals(element.getLabel())) {
            crackTipElem = element;
            loopStop = true;
            break;
          }
        }
        if (loopStop) {
          break;
        }
      }
    }
    return crackTipElem;
  }

  /**
   * return r & theta of a point in relation to the crack tip.
   * 
   * @param coordinates coordinates.
   * @return list.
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
          theta = 2 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx == 0) {
        if (ly < 0) {
          theta = 3 * Math.PI / 2; // third quadrant
        }
      }
    }

    // storing r and theta at ArrayList
    ArrayList<Double> geoProp = new ArrayList<Double>();
    geoProp.add(r);
    geoProp.add(theta);

    return geoProp;
  }

  /**
   * Gets the area of the Element.
   * 
   * @return Returns the area of this Element.
   */
  public double getMyArea(Element e) {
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

    return area;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public CrackData getCrackData() {
    return this.crackData;
  }

  public void setCrackData(CrackData crackData) {
    this.crackData = crackData;
  }
}