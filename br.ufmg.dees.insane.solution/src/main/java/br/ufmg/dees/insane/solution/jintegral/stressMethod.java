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

package br.ufmg.dees.insane.solution.jintegral;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a stress method to calculate SIF for LEFM. Ref. A
 * comparison of stress intensity factors obtained through crack closure
 * integral and other approaches using eXtended EFGM, Muthu et al, Comput Mech
 * (2013) 52:587-605
 * 
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 */
public class stressMethod {
  // private int crackMode;
  // private double analyticKI;
  // private double analyticKII;
  private Model model;
  private ComputationalGeometry geometry;
  // private ArrayList<Double> crackTipPoint = new ArrayList<Double>();
  // private J_integralPath j_IntegralPath;
  private crackData crackData;

  public crackData getCrackData() {
    return crackData;
  }

  public void setCrackData(crackData crackData) {
    this.crackData = crackData;
  }

  // public J_integralPath getJ_IntegralPath() {
  // return j_IntegralPath;
  // }
  // public void setJ_IntegralPath(J_integralPath j_IntegralPath) {
  // this.j_IntegralPath = j_IntegralPath;
  // }

  // public int getCrackMode() {
  // return crackMode;
  // }
  // public void setCrackMode(int crackMode) {
  // this.crackMode = crackMode;
  // }
  //
  // public double getAnalyticKI() {
  // return analyticKI;
  // }
  // public void setAnalyticKI(double analyticKI) {
  // this.analyticKI = analyticKI;
  // }
  //
  // public double getAnalyticKII() {
  // return analyticKII;
  // }
  // public void setAnalyticKII(double analyticKII) {
  // this.analyticKII = analyticKII;
  // }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  // public ArrayList<Double> getCrackTipPoint() {
  // return crackTipPoint;
  // }
  // public void setCrackTipPoint(ArrayList<Double> crackTipPoint) {
  // this.crackTipPoint = crackTipPoint;
  // }

  /**
   * A method to obtain the element(s) around the crack tip.
   * 
   * @return list of element(s)
   */
  public ArrayList<Element> getCrackTipElements() {
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    // boolean crackTipInsideOfElement = false;
    while (elements.hasNext()) {
      // while (!crackTipInsideOfElement) {
      Element element = elements.next();
      boolean elemIntersectedByCrack = false;
      for (int j = 0; j < this.getCrackData().getElemIntersectedByCrack().size(); j++) {
        if (this.getCrackData().getElemIntersectedByCrack().get(j).equals(element.getLabel())) {
          elemIntersectedByCrack = false;
          break;
        } else {
          elemIntersectedByCrack = true;
        }
      }
      if (elemIntersectedByCrack) {
        boolean isCrackTipInsideOfElement = false;
        for (int i = 0; i < element.getIncidence().size(); i++) {
          if (crackTipPoint.get(0) == element.getIncidence().get(i).getX()
              && crackTipPoint.get(1) == element.getIncidence().get(i).getY()) {
            listOfElement.add(element);
            // System.out.println("The crack tip is align on the node " +
            // element.getIncidence().get(i).getLabel() + " of element " +
            // element.getLabel());
            isCrackTipInsideOfElement = false;
            break;
          } else {
            isCrackTipInsideOfElement = true;
          }
        }
        if (isCrackTipInsideOfElement) {
          double[] xpElem = new double[element.getIncidence().size()];
          double[] ypElem = new double[element.getIncidence().size()];
          for (int i = 0; i < element.getIncidence().size(); i++) {
            xpElem[i] = element.getIncidence().get(i).getX();
            ypElem[i] = element.getIncidence().get(i).getY();
          }
          // check if crack tip is lying in the element
          geometry = new ComputationalGeometry();
          if (geometry.pointInPolygon(xpElem, ypElem, crackTipPoint.get(0), crackTipPoint.get(1))) {
            // System.out.println("The crack tip is inside of the element " +
            // element.getLabel());
          }
        }
      }

      // double[] xpElem = new double[element.getIncidence().size()];
      // double[] ypElem = new double[element.getIncidence().size()];
      // for (int i = 0; i < element.getIncidence().size(); i++) {
      // xpElem[i] = element.getIncidence().get(i).getX();
      // ypElem[i] = element.getIncidence().get(i).getY();
      // }
      // // check if crack tip is lying in the element
      // geometry = new ComputationalGeometry();
      // if (geometry.pointInPolygon(xpElem, ypElem, crackTipPoint.get(0),
      // crackTipPoint.get(1))) {
      // crackTipInsideOfElement = true;
      // for (int i = 0; i < element.getIncidence().size(); i++) {
      //
      // if (crackTipPoint.get(0) == element.getIncidence().get(i).getX()
      // && crackTipPoint.get(1) == element.getIncidence().get(i).getY()) {
      // crackTipInsideOfElement = false;
      // listOfElement.add(element);
      //
      // }
      // }
      // if (crackTipInsideOfElement) {
      // listOfElement.add(element);
      // break;
      // }
      // }
      // }
    }
    return listOfElement;
  }

  /**
   * A method to obtain Sigma22(Sigma_yy) for each Gauss point of each element.
   * 
   * @return list of doubles, first element of the inner array is the Sigma_yy,
   *         second one is r and third one is theta.
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getSigma22() throws Exception {
    ArrayList<ArrayList<Double>> sigma22 = new ArrayList<ArrayList<Double>>();
    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    double theta0 = this.getCrackData().getCrackDirectionAngle();
    for (int i = 0; i < this.getCrackTipElements().size(); i++) {
      Element aux = this.getCrackTipElements().get(i);
      // double[] crackTipNaturalCoords = aux.getNaturalCoords(new
      // IPoint3d(this.getCrackTipPoint().get(0),
      // this.getCrackTipPoint().get(1))).getCoords();
      double[] crackTipNaturalCoords = { crackTipPoint.get(0), crackTipPoint.get(1) };
      ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
      while (gns.hasNext()) {
        ArrayList<Double> auxSigma = new ArrayList<Double>();
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        double[] natCoordsInCartesian = aux.getCartesianPointCoords(naturalCoords).getVector();
        // double r = this.geometricProperties(crackTipNaturalCoords,
        // naturalCoords).get(0);
        // double theta = this.geometricProperties(crackTipNaturalCoords,
        // naturalCoords).get(1);
        double r = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(0);
        double theta = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(1);
        theta = theta - theta0;
        if (theta > Math.PI) {
          theta = theta - 2 * Math.PI;
        } else if (theta < -Math.PI) {
          theta = theta + 2 * Math.PI;
        }
        double sigma22temp = aux.getPointDualInternalVariables(naturalCoords).getElement(1);
        // the first element is stress, the second one is the r and the third
        // one is theta
        auxSigma.add(sigma22temp);
        auxSigma.add(r);
        auxSigma.add(theta);
        sigma22.add(auxSigma);
      }
    }
    return sigma22;
  }

  /**
   * A method to calculate modeI SIF from the Sigma_yy around the crack.
   * 
   * @return double KI
   * @throws Exception
   */
  public double getKI() throws Exception {
    double KItemp = 0;
    for (int i = 0; i < this.getSigma22().size(); i++) {
      double aux = Math.cos(this.getSigma22().get(i).get(2) / 2)
          * (1 + (Math.sin(this.getSigma22().get(i).get(2) / 2)
              * Math.sin(3 * this.getSigma22().get(i).get(2) / 2)));
      KItemp += Math.sqrt(2 * Math.PI * this.getSigma22().get(i).get(1))
          * this.getSigma22().get(i).get(0) / aux;
    }

    return KItemp / this.getSigma22().size();
  }

  /**
   * A method to obtain Sigma12(Tau_xy) for each Gauss point of each element.
   * 
   * @return list of doubles, first element of the inner array is the Sigma_xy,
   *         second one is r and third one is theta.
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getSigma12() throws Exception {
    ArrayList<ArrayList<Double>> sigma12 = new ArrayList<ArrayList<Double>>();
    ArrayList<Double> crackTipPoint = this.getCrackData().getCrackTipPoint();
    for (int i = 0; i < this.getCrackTipElements().size(); i++) {
      Element aux = this.getCrackTipElements().get(i);
      // double[] crackTipNaturalCoords = aux.getNaturalCoords(new
      // IPoint3d(this.getCrackTipPoint().get(0),
      // this.getCrackTipPoint().get(1))).getCoords();
      double[] crackTipNaturalCoords = { crackTipPoint.get(0), crackTipPoint.get(1) };
      ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
      while (gns.hasNext()) {
        ArrayList<Double> auxSigma = new ArrayList<Double>();
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        double[] natCoordsInCartesian = aux.getCartesianPointCoords(naturalCoords).getVector();
        // double r = this.geometricProperties(crackTipNaturalCoords,
        // naturalCoords).get(0);
        // double theta = this.geometricProperties(crackTipNaturalCoords,
        // naturalCoords).get(1);
        double r = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(0);
        double theta = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(1);
        IVector abc = aux.getPointDualInternalVariables(naturalCoords);
        double sigma12temp = abc.getVector()[2];
        // the first element is stress, the second one is the r and the third
        // one is theta
        auxSigma.add(sigma12temp);
        auxSigma.add(r);
        auxSigma.add(theta);
        sigma12.add(auxSigma);
      }
    }
    return sigma12;
  }

  /**
   * A method to calculate modeII SIF from the Sigma_xy around the crack.
   * 
   * @return double KII
   * @throws Exception
   */
  public double getKII() throws Exception {
    double KIItemp = 0;
    for (int i = 0; i < this.getSigma12().size(); i++) {
      double aux = Math.cos(this.getSigma12().get(i).get(2) / 2)
          * (1 - (Math.sin(this.getSigma12().get(i).get(2) / 2)
              * Math.sin(3 * this.getSigma12().get(i).get(2) / 2)));
      KIItemp += Math.sqrt(2 * Math.PI * this.getSigma12().get(i).get(1))
          * this.getSigma12().get(i).get(0) / aux;
    }

    return KIItemp / this.getSigma12().size();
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
   * Test if a point is in a polygon.
   * 
   * @param xp x coordinates of polygon
   * @param yp y coordinates of polygon
   * @param x x coordinate of point
   * @param y y coordinate of point
   * @return true or false
   */
  public boolean pointInPolygon1(double[] xp, double[] yp, double x, double y) {
    int i, j = xp.length - 1;
    boolean result = false;

    for (i = 0; i < xp.length; i++) {
      if ((((yp[i] < y) && (y <= yp[j])) || ((yp[j] < y) && (y <= yp[i])))
          && ((xp[i] <= x) || xp[j] <= x)) {
        if ((xp[i] + (y - yp[i]) / (yp[j] - yp[i]) * (xp[j] - xp[i])) < x) {
          result = !result;
        }
      }
      j = i;
    }
    return result;
  }
}