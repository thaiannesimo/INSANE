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

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a stress method to calculate SIF for LEFM.
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 * @see A comparison of stress intensity factors obtained through crack closure integral and other approaches using
 *      eXtended EFGM, Muthu et al, Comput Mech (2013) 52:587-605
 */
public class StressMethod {
  private Model model;
  private double thetaCrack;
  private IPoint3d crackTipPoint;
  ArrayList<Element> listOfCrackedElements;
  ArrayList<Element> listOfCrackTipElements;
  Element crackTipElement;
  //percentage of the element area
  double radius;
  double deltaTheta;
  
  public StressMethod (IPoint3d crackTip, double theta, ArrayList<Element> listOfCrackTipElements, Model model) { 
    this.crackTipPoint = crackTip;
    this.thetaCrack = theta;
    this.model = model;
    this.listOfCrackTipElements = listOfCrackTipElements;
  }
  
  public StressMethod (IPoint3d crackTip, double theta, ArrayList<Element> listOfCrackTipElements, Model model, double radiusMult, double deltaTheta) { 
    this.crackTipPoint = crackTip;
    this.thetaCrack = theta;
    this.model = model;
    this.listOfCrackTipElements = listOfCrackTipElements;
    this.radius = Math.sqrt(2* this.getMyArea(listOfCrackTipElements.get(0))) * radiusMult;
    this.deltaTheta = deltaTheta;
  }
  
  public Model getModel() {
    return model;
  }
  public void setModel(Model model) {
    this.model = model;
  }

  /**
   * A method to obtain the element(s) around the crack tip, except those elements that intersected completely by the
   * crack.
   * @return list of element(s)
   */
  public ArrayList<Element> getCrackTipElements() {
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ArrayList<Element> listOfElemAux = new ArrayList<Element>();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(this.crackTipPoint.getX(), this.crackTipPoint.getY()), element.getVertices())) {
        listOfElemAux.add(element);
      }
    }
    if (this.listOfCrackedElements.size() != 0) {
      for (int i = 0; i < listOfElemAux.size(); i++) {
        boolean elemIntersectedByCrack = false;
        for (int j = 0; j < this.listOfCrackedElements.size(); j++) {
          if (this.listOfCrackedElements.get(j).equals(listOfElemAux.get(i).getLabel())) {
            elemIntersectedByCrack = true;
          }
        }
        if(!elemIntersectedByCrack) {
          listOfElement.add(listOfElemAux.get(i));
        }
      }
    }
    return listOfElement;
  }
  
  /**
   * A method to obtain Sigma22(Sigma_yy) for each Gauss point of each element. 
   * @return list of doubles, first element of the inner array is the Sigma_yy, second one is r and third one is theta.
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getSigma22() throws Exception {
    ArrayList<ArrayList<Double>> sigma22 = new ArrayList<ArrayList<Double>>();
    double theta0 = this.thetaCrack;
    for (int i = 0; i < this.listOfCrackTipElements.size(); i++) {
      Element aux = this.listOfCrackTipElements.get(i);
      double[] crackTipNaturalCoords = {crackTipPoint.getX(), crackTipPoint.getY()};
      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) aux.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element element = le.next();
        ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
        while (gns.hasNext()) {
          ArrayList<Double> auxSigma = new ArrayList<Double>();
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          double[] natCoordsInCartesian = element.getCartesianPointCoords(naturalCoords).getVector();
          double r = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(0);
          double theta = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(1);
          theta = theta - theta0;
          if (theta > Math.PI) {
            theta = theta - 2 * Math.PI;
          } else if (theta < -Math.PI) {
            theta = theta + 2 * Math.PI;
          }
          
          boolean status = false;
          if (this.radius > 0) {
            if (r < this.radius) {
              status = true;
            }
          } else {
            status = true;
          }
          if ((theta <= this.deltaTheta && theta >= -this.deltaTheta) && status) {
            double sigma22temp = element.getPointDualInternalVariables(naturalCoords).getElement(1);
            //the first element is stress, the second one is the r and the third one is theta
            auxSigma.add(sigma22temp);
            auxSigma.add(r);
            auxSigma.add(theta);
            sigma22.add(auxSigma);
          }
        }
      }
    }
    return sigma22;
  }
  
  /**
   * A method to calculate modeI SIF from the Sigma_yy around the crack.
   * @return double KI
   * @throws Exception exception
   */
  public double getK1() throws Exception {
    ArrayList<ArrayList<Double>> sigma22 = this.getSigma22();
    double K1temp = 0;
    for (int i = 0; i < sigma22.size(); i++) {
      double aux = Math.cos(sigma22.get(i).get(2) / 2) * 
          (1 + (Math.sin(sigma22.get(i).get(2) / 2) * Math.sin(3 * sigma22.get(i).get(2) / 2)));
      K1temp += Math.sqrt(2 * Math.PI * sigma22.get(i).get(1)) * sigma22.get(i).get(0) / aux;
    }
    
    return K1temp / sigma22.size();
  }
  
  /**
   * A method to calculate modeI SIF from the M_yy around the crack for Mindlin-Reissner plate.
   * @return double KI
   * @throws Exception
   */
  public double getKiPlate() throws Exception {
    ArrayList<ArrayList<Double>> M22 = this.getSigma22();
    double K1temp = 0;
    for (int i = 0; i < M22.size(); i++) {
      double aux = Math.cos(M22.get(i).get(2) / 2) * (1 - (Math.sin(M22.get(i).get(2) / 2) * Math.sin(3 * M22.get(i).get(2) / 2)));
      K1temp += Math.sqrt(2 * M22.get(i).get(1)) * M22.get(i).get(0) / aux;
    }
    
    return K1temp / M22.size();
  }
  
  /**
   * A method to calculate modeI SIF from the Sigma_yy around the crack.
   * @return ArrayList<ArrayList<Double>> KI
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getK1array() throws Exception {
    ArrayList<ArrayList<Double>> K1 = new ArrayList<ArrayList<Double>>();
    ArrayList<ArrayList<Double>> sigma22 = this.getSigma22();
    double K1temp = 0;
    for (int i = 0; i < sigma22.size(); i++) {
      ArrayList<Double> array = new ArrayList<Double>();
      double aux = Math.cos(sigma22.get(i).get(2) / 2) * (1 + (Math.sin(sigma22.get(i).get(2) / 2) * Math.sin(3 * sigma22.get(i).get(2) / 2)));
      K1temp = Math.sqrt(2 * Math.PI * sigma22.get(i).get(1)) * sigma22.get(i).get(0) / aux;
      //add r
      array.add(sigma22.get(i).get(1));
      //add theta
      array.add(sigma22.get(i).get(2));
      array.add(K1temp);
      K1.add(array);
    }
    return K1;
  }
    
  /**
   * A method to obtain Sigma12(Tau_xy) for each Gauss point of each element. 
   * @return list of doubles, first element of the inner array is the Sigma_xy, second one is r and third one is theta.
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getSigma12() throws Exception {
    ArrayList<ArrayList<Double>> sigma12 = new ArrayList<ArrayList<Double>>();
    double theta0 = this.thetaCrack;
    for (int i = 0; i < this.listOfCrackTipElements.size(); i++) {
      Element aux = this.listOfCrackTipElements.get(i);
//        Element aux = this.crackTipElement;
      double[] crackTipNaturalCoords = {crackTipPoint.getX(), crackTipPoint.getY()};
      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) aux.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element element = le.next();
        ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
        while (gns.hasNext()) {
          ArrayList<Double> auxSigma = new ArrayList<Double>();
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          double[] natCoordsInCartesian = element.getCartesianPointCoords(naturalCoords).getVector();
          double r = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(0);
          double theta = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(1);
          theta = theta - theta0;
          if (theta > Math.PI) {
            theta = theta - 2 * Math.PI;
          } else if (theta < -Math.PI) {
            theta = theta + 2 * Math.PI;
          }
          
          boolean status = false;
          if (this.radius > 0) {
            if (r < this.radius) {
              status = true;
            }
          } else {
            status = true;
          }
          if ((theta <= this.deltaTheta && theta >= -this.deltaTheta) && status) {
            double sigma12temp = element.getPointDualInternalVariables(naturalCoords).getElement(2);
            //the first element is stress, the second one is the r and the third one is theta
            auxSigma.add(sigma12temp);
            auxSigma.add(r);
            auxSigma.add(theta);
            sigma12.add(auxSigma);
          }
        }
      }
    }
    return sigma12;
  }
  
  /**
   * A method to calculate modeII SIF from the Sigma_xy around the crack.
   * @return double KII
   * @throws Exception exception
   */
  public double getK2() throws Exception {
    double K2temp = 0;
    ArrayList<ArrayList<Double>> sigma12 = this.getSigma12();
    for (int i = 0; i < sigma12.size(); i++) {
      double aux = Math.cos(sigma12.get(i).get(2) / 2) * (1 - (Math.sin(sigma12.get(i).get(2) / 2) * Math.sin(3 * sigma12.get(i).get(2) / 2))); // for sigma_11
      K2temp += Math.sqrt(2 * Math.PI * sigma12.get(i).get(1)) * sigma12.get(i).get(0) / aux;
    }
    
    return K2temp / sigma12.size();
  }
  
  /**
   * A method to calculate modeII SIF from the M_xy around the crack for Mindlin-Reissner plate.
   * @return double KII
   * @throws Exception
   */
  public double getKiiPlate() throws Exception {
    double K2temp = 0;
    ArrayList<ArrayList<Double>> M12 = this.getSigma12();
    for (int i = 0; i < M12.size(); i++) {
      double aux = Math.cos(M12.get(i).get(2) / 2) * (1 - (Math.sin(M12.get(i).get(2) / 2) * Math.sin(3 * M12.get(i).get(2) / 2)));
      K2temp += Math.sqrt(2 * M12.get(i).get(1)) * M12.get(i).get(0) / aux;
    }
    
    return K2temp / M12.size();
  }
  
  /**
<<<<<<< HEAD
   * A method to calculate modeI SIF from the Sigma_xy around the crack.
   * @return ArrayList<ArrayList<Double>> KII
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getK2array() throws Exception {
    ArrayList<ArrayList<Double>> K2 = new ArrayList<ArrayList<Double>>();
    ArrayList<ArrayList<Double>> sigma12 = this.getSigma12();
    double K2temp = 0;
    for (int i = 0; i < sigma12.size(); i++) {
      ArrayList<Double> array = new ArrayList<Double>();
      double aux = Math.cos(sigma12.get(i).get(2) / 2) * 
          (1 + (Math.sin(sigma12.get(i).get(2) / 2) * Math.sin(3 * sigma12.get(i).get(2) / 2)));
      K2temp = Math.sqrt(2 * Math.PI * sigma12.get(i).get(1)) * sigma12.get(i).get(0) / aux;
      //add r
      array.add(sigma12.get(i).get(1));
      //add theta
      array.add(sigma12.get(i).get(2));
      array.add(K2temp);
      K2.add(array);
    }
    return K2;
  }
  
  /**
   * A method to obtain Q1 for each Gauss point of each element for Mindlin-Reissner plate.
   * @return list of doubles, first element of the inner array is the Q1, second one is r and third one is theta.
   * @throws Exception
   */
  public ArrayList<ArrayList<Double>> getQ1() throws Exception {
    ArrayList<ArrayList<Double>> Q1 = new ArrayList<ArrayList<Double>>();
    double theta0 = this.thetaCrack;
    for (int i = 0; i < this.listOfCrackTipElements.size(); i++) {
      Element aux = this.listOfCrackTipElements.get(i);
//        Element aux = this.crackTipElement;
//      int[] auxGauss = {15, 15};
//      ((ParametricElement) aux).setIntegrationOrder(auxGauss);
      double[] crackTipNaturalCoords = {crackTipPoint.getX(), crackTipPoint.getY()};
      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) aux.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {
        Element element = le.next();
        ListIterator<Degeneration> gns = element.getDegenerations().listIterator();
        while (gns.hasNext()) {
          ArrayList<Double> auxQ1 = new ArrayList<Double>();
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          double[] natCoordsInCartesian = element.getCartesianPointCoords(naturalCoords).getVector();
          double r = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(0);
          double theta = this.geometricProperties(crackTipNaturalCoords, natCoordsInCartesian).get(1);
          theta = theta - theta0;
          if (theta > Math.PI) {
            theta = theta - 2 * Math.PI;
          } else if (theta < -Math.PI) {
            theta = theta + 2 * Math.PI;
          }
          
          boolean status = false;
          if (this.radius > 0) {
            if (r < this.radius) {
              status = true;
            }
          } else {
            status = true;
          }
          if ((theta <= this.deltaTheta || theta >= -this.deltaTheta) && status) {
            double Q1temp = element.getPointDualInternalVariables(naturalCoords).getElement(3);
            //the first element is stress, the second one is the r and the third one is theta
            auxQ1.add(Q1temp);
            auxQ1.add(r);
            auxQ1.add(theta);
            Q1.add(auxQ1);
          }
        }
      }
    }
    return Q1;
  }
  
  /**
   * A method to calculate modeIII SIF from the Qx around the crack for Mindlin-Reissner plate.
   * @return double KIII
   * @throws Exception
   */
  public double getKiiiPlate() throws Exception {
    double K3temp = 0;
    ArrayList<ArrayList<Double>> Q1 = this.getQ1();
    for (int i = 0; i < Q1.size(); i++) {
      K3temp += -Math.sqrt(2 * Q1.get(i).get(1)) * Q1.get(i).get(0) / Math.sin(Q1.get(i).get(2) / 2);
    }
    return K3temp / Q1.size();
  }
  
  /**
   * return r & theta of a point in relation to the crack tip. 
   * @param coordinates coordinates.
   * @return list.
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

  public IPoint3d getCrackTipPoint() {
    return crackTipPoint;
  }

  public void setCrackTipPoint(IPoint3d crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  public ArrayList<Element> getListOfCrackedElements() {
    return listOfCrackedElements;
  }

  public void setListOfCrackedElements(ArrayList<Element> listOfCrackedElements) {
    this.listOfCrackedElements = listOfCrackedElements;
  }
}