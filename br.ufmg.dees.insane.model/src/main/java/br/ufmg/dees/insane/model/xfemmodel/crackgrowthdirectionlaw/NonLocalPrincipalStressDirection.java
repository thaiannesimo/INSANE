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

package br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.XfemPrescribedDegeneration;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * @author Kelson Wolff
 * 
 */
public class NonLocalPrincipalStressDirection extends CrackGrowthDirectionLaw {

  private static final long serialVersionUID = 1L;

  private double declineL;

  /**
   * 
   */
  public NonLocalPrincipalStressDirection() {
    // TODO Auto-generated constructor stub
  }

  /**
   * @return Returns the declineL.
   */
  public double getDeclineL() {
    return declineL;
  }

  /**
   * @param declineL The declineL to set.
   */
  public void setDeclineL(double declineL) {
    this.declineL = declineL;
  }

  /**
   * Gets the normal vector for a crack surface extended from the provided crack
   * tip point to the next element boundary.
   * 
   * @param elements The Neighbors of Element that contains the crack tip point.
   * @param crackTipPoint The crack tip point.
   * @param radius The radius for gauss point inclusion.
   * @param tensileStrengthFactor tensileStrengthFactor
   * @param cTip cTip
   * @return The crack surface normal vector.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IVector getDirection(List<XfemElement> elements, IPoint3d crackTipPoint, double radius,
      double tensileStrengthFactor, CrackTip cTip) throws Exception {
    return this.getWeightedAverageOfEigenVectors(elements, crackTipPoint, radius, tensileStrengthFactor, cTip);
  }

  /**
   * @param elements elements
   * @param crackTipPoint crackTipPoint
   * @param radius radius
   * @param tensileStrengthFactor tensileStrengthFactor
   * @param cTip cTip
   * @return vector
   * @throws Exception e
   */
  public IVector getInitialDirection(List<XfemElement> elements, IPoint3d crackTipPoint, double radius,
      double tensileStrengthFactor, CrackTip cTip) throws Exception {
    List<Degeneration> degenerations = new ArrayList<Degeneration>();
    ListIterator<XfemElement> elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distanceCTipToGP = crackTipPoint.distance(gPoint);
        if (distanceCTipToGP <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg, tensileStrengthFactor)) {
            if (!degenerations.contains(dg)) {
              degenerations.add(dg);
            }
          }
        }
      }
    }
    ListIterator<Degeneration> degenerationsIterator = degenerations.listIterator();
    while (degenerationsIterator.hasNext()) {
      Degeneration degeneration = degenerationsIterator.next();
      if (degeneration instanceof XfemPrescribedDegeneration) {
        ((XfemPrescribedDegeneration) degeneration).setPickedForCrackDirectionComputation(true);
      }
    }

    IPoint3d cTP = crackTipPoint;
    double area = (Math.PI * Math.pow(this.getDeclineL(), 2)) / 4.0;
    double sumW = 0.0;
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        if (((XfemPrescribedDegeneration) dg).isPickedForCrackDirectionComputation()) {
          double w = this.getWeightedFunction(p, cTP);
          sumW = sumW + (w * area);
        }
      }
    }

    IVector sumNormalVector = new IVector(2);
    sumNormalVector.zero();
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        if (((XfemPrescribedDegeneration) dg).isPickedForCrackDirectionComputation()) {
          double w = this.getWeightedFunction(p, cTP);
          w = w / sumW;
          IVector stress = el.getDegenerationDualInternalVariables(dg);
          IMatrix sigma = new IMatrix(2, 2);
          sigma.setElement(0, 0, stress.getElement(0));
          sigma.setElement(1, 1, stress.getElement(1));
          sigma.setElement(0, 1, stress.getElement(2));
          sigma.setElement(1, 0, stress.getElement(2));
          IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
          IMatrix eValues = direction.getD();
          double majorValue = 0.0;
          int a = 0;
          for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
              if (i == j) {
                if (eValues.getElement(i, j) > majorValue) {
                  majorValue = eValues.getElement(i, j);
                  a = i;
                }
              }
            }
          }
          IMatrix eVectors = direction.getV();
          IVector normalVector = new IVector(2);
          eVectors.getColumn(a, normalVector);
          normalVector.scale(w * area);
          sumNormalVector.add(normalVector);
          el.addOldDegenerations(dg);
        }
      }
    }
    IVector eigenVector = new IVector(2);
    for (int i = 0; i < 2; i++) {
      eigenVector.setElement(i, sumNormalVector.getElement(i));
    }

    return eigenVector;
  }

  /**
   * Gets the weighted average stress tensor obtained from average calculus of
   * all stress tensor relative to each gauss point of each element pertaining
   * to parameter elements.
   * 
   * @param elements The List containing an Element and all his neighbors.
   * @param crackTipPoint The crack tip point.
   * @param radius The radius for gauss point inclusion.
   * @return The weighted average stress tensor.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix getWeightedAverageOfStresses(List<XfemElement> elements, IPoint3d crackTipPoint, double radius)
      throws Exception {

    IPoint3d cTP = crackTipPoint;
    double area = (Math.PI * Math.pow(this.getDeclineL(), 2)) / 4.0;
    double sumW = 0.0;
    ListIterator<XfemElement> elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distance = crackTipPoint.distance(gPoint);
        if (distance <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel) {
            double w = this.getWeightedFunction(p, cTP);
            sumW = sumW + (w * area);
          }
        }
      }
    }

    IMatrix sumSigma = new IMatrix(2, 2);
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distance = crackTipPoint.distance(gPoint);
        if (distance <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel) {
            double w = this.getWeightedFunction(p, cTP);
            w = w / sumW;
            IVector stress = el.getDegenerationDualInternalVariables(dg);
            IMatrix sigma = new IMatrix(2, 2);
            sigma.setElement(0, 0, stress.getElement(0));
            sigma.setElement(1, 1, stress.getElement(1));
            sigma.setElement(0, 1, stress.getElement(2));
            sigma.setElement(1, 0, stress.getElement(2));
            sigma.scale(w * area);
            sumSigma.add(sigma);
          }
        }
      }
    }

    IMatrix stressTensor = new IMatrix(2, 2);
    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 2; j++) {
        stressTensor.setElement(i, j, sumSigma.getElement(i, j));
      }
    }

    return stressTensor;
  }

  /**
   * Gets the weighted average stress tensor obtained from average calculus of
   * all stress tensor relative to each gauss point of each element pertaining
   * to parameter elements. Only traction stresses are computed. If negative
   * values of principal stresses at a gauss point is found then this stress
   * tensor is not included in computation.
   * 
   * @param elements The List containing an Element and all his neighbors.
   * @param crackTipPoint The crack tip point.
   * @param radius The radius for gauss point inclusion.
   * @param tensileStrengthFactor tensileStrengthFactor
   * @return The weighted average stress tensor computed only at gauss points
   *         that yield traction in principal stress direction.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix getWeightedAverageOfStresses2(List<XfemElement> elements, IPoint3d crackTipPoint, double radius,
      double tensileStrengthFactor) throws Exception {
    IPoint3d cTP = crackTipPoint;
    double area = (Math.PI * Math.pow(this.getDeclineL(), 2)) / 4.0;
    double sumW = 0.0;
    ListIterator<XfemElement> elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distance = crackTipPoint.distance(gPoint);
        if (distance <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg, tensileStrengthFactor)) {
            double w = this.getWeightedFunction(p, cTP);
            sumW = sumW + (w * area);
          }
        }
      }
    }

    IMatrix sumSigma = new IMatrix(2, 2);
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distance = crackTipPoint.distance(gPoint);
        if (distance <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg, tensileStrengthFactor)) {
            double w = this.getWeightedFunction(p, cTP);
            w = w / sumW;
            IVector stress = el.getDegenerationDualInternalVariables(dg);
            IMatrix sigma = new IMatrix(2, 2);
            sigma.setElement(0, 0, stress.getElement(0));
            sigma.setElement(1, 1, stress.getElement(1));
            sigma.setElement(0, 1, stress.getElement(2));
            sigma.setElement(1, 0, stress.getElement(2));
            sigma.scale(w * area);
            sumSigma.add(sigma);
          }
        }
      }
    }

    IMatrix stressTensor = new IMatrix(2, 2);
    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 2; j++) {
        stressTensor.setElement(i, j, sumSigma.getElement(i, j));
      }
    }

    return stressTensor;
  }

  /**
   * Computes the weighted Function for each provided gauss point. The weighted
   * Function is a monotonic decreasing function of the distance between the
   * gauss point and the crack tip point. This method is used for compute the
   * crack growth direction in NonLocalPrincipalStressDirection class.
   * 
   * @param gaussPoint The gauss point.
   * @param crackTipPoint The crack tip point. with respect to distance between
   *          the gauss point and the crack tip point.
   * @return The weighted Function for each provided gauss point.
   */
  public double getWeightedFunction(IVector gaussPoint, IPoint3d crackTipPoint) {
    return 0.0;
  }

  @Override
  public double computeGrowthAngle(CrackTip aTip) {
    // TODO Auto-generated method stub
    return 0;
  }

  /**
   * @param elm element
   * @param dg dg
   * @param tensileStrengthFactor tensileStrengthFactor
   * @return true or false
   * @throws Exception e
   */
  private boolean hasTractionPrincipalStress(XfemElement elm, Degeneration dg, double tensileStrengthFactor)
      throws Exception {
    IVector stress = elm.getDegenerationDualInternalVariables(dg);
    IMatrix sigma = new IMatrix(2, 2);
    sigma.setElement(0, 0, stress.getElement(0));
    sigma.setElement(1, 1, stress.getElement(1));
    sigma.setElement(0, 1, stress.getElement(2));
    sigma.setElement(1, 0, stress.getElement(2));
    IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
    IMatrix eValues = direction.getD();
    int numberOfPositiveStresses = 0;
    boolean isOverTensileStrengthFactor = false;
    for (int i = 0; i < 2; i++) {
      for (int j = 0; j < 2; j++) {
        if (i == j) {
          if (eValues.getElement(i, j) > 0) {
            numberOfPositiveStresses++;
            if (eValues.getElement(i, j) >= tensileStrengthFactor) {
              isOverTensileStrengthFactor = true;
            }
          }
        }
      }
    }

    boolean check = false;
    if (numberOfPositiveStresses > 0 && isOverTensileStrengthFactor) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * Gets the weighted average eigen-vector obtained from average calculus of
   * all eigen-vector relative to each gauss point of each element pertaining to
   * parameter elements. Only traction stresses are computed. If negative values
   * of principal stresses at a gauss point is found then this stress tensor is
   * not included in computation.
   * 
   * @param elements The List containing an Element and all his neighbors.
   * @param crackTipPoint The crack tip point.
   * @param radius The radius for gauss point inclusion.
   * @param tensileStrengthFactor tensileStrengthFactor
   * @param cTip cTip
   * @return The weighted average eigen-vector computed only at gauss points
   *         that yield traction in principal stress direction.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IVector getWeightedAverageOfEigenVectors(List<XfemElement> elements, IPoint3d crackTipPoint, double radius,
      double tensileStrengthFactor, CrackTip cTip) throws Exception {
    List<Degeneration> degenerationsAboveCrack = new ArrayList<Degeneration>();
    List<Degeneration> degenerationsBelowCrack = new ArrayList<Degeneration>();
    List<Degeneration> degenerationsOnCrack = new ArrayList<Degeneration>();
    double[] m = new double[3];
    m[0] = cTip.getNormalCrackVector().getElement(0);
    m[1] = cTip.getNormalCrackVector().getElement(1);
    m[2] = cTip.getNormalCrackVector().getElement(2);
    double[] pCrack = new double[3];
    pCrack[0] = crackTipPoint.getX();
    pCrack[1] = crackTipPoint.getY();
    pCrack[2] = crackTipPoint.getZ();
    double px, py, pz;
    List<Degeneration> degenerations = new ArrayList<Degeneration>();
    double tolerance = 0.20 * radius;
    ListIterator<XfemElement> elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distanceCTipToGP = crackTipPoint.distance(gPoint);
        if (distanceCTipToGP <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg, tensileStrengthFactor)) {
            px = gPoint.getX();
            py = gPoint.getY();
            pz = gPoint.getZ();
            // On, Above, Below Test
            double onAboveBelowTest = m[0] * (px - pCrack[0]) + m[1] * (py - pCrack[1]) + m[2] * (pz - pCrack[2]);
            if (onAboveBelowTest > tolerance) {
              degenerationsAboveCrack.add(dg);
            } else if (onAboveBelowTest < tolerance) {
              degenerationsBelowCrack.add(dg);
            } else if (Math.abs(onAboveBelowTest) <= tolerance) {
              degenerationsOnCrack.add(dg);
            }
            if (!degenerations.contains(dg)) {
              degenerations.add(dg);
            }
          }
        }
      }
    }

    // int nAbove = degenerationsAboveCrack.size();
    // int nBelow = degenerationsBelowCrack.size();
    // int nOn = degenerationsOnCrack.size();
    // int n = degenerations.size();
    // if(n >= 2){
    // // if(nAbove == nBelow && nOn != 0){
    // // ListIterator<Degeneration> dgsOn =
    // degenerationsOnCrack.listIterator();
    // // while(dgsOn.hasNext()){
    // // Degeneration dgOn = dgsOn.next();
    // // if(degenerations.contains(dgOn))
    // // degenerations.remove(dgOn);
    // // }
    // // }
    // if(nOn != 0){
    // ListIterator<Degeneration> dgsAbove =
    // degenerationsAboveCrack.listIterator();
    // while(dgsAbove.hasNext()){
    // Degeneration dgAbove = dgsAbove.next();
    // if(degenerations.contains(dgAbove))
    // degenerations.remove(dgAbove);
    // }
    // ListIterator<Degeneration> dgsBelow =
    // degenerationsBelowCrack.listIterator();
    // while(dgsBelow.hasNext()){
    // Degeneration dgBelow = dgsBelow.next();
    // if(degenerations.contains(dgBelow))
    // degenerations.remove(dgBelow);
    // }
    // }
    // // else if(nAbove != nBelow){
    // // List<Degeneration> pickedDgList;
    // // if(nAbove > nBelow)
    // // pickedDgList = degenerationsAboveCrack;
    // // else
    // // pickedDgList = degenerationsBelowCrack;
    // // int i = 0;
    // // ListIterator<Degeneration> dgsAboveBelow =
    // pickedDgList.listIterator();
    // // while(dgsAboveBelow.hasNext() && i<(Math.abs(nAbove-nBelow))){
    // // Degeneration dgAboveBelow = dgsAboveBelow.next();
    // // if(degenerations.contains(dgAboveBelow)){
    // // degenerations.remove(dgAboveBelow);
    // // i++;
    // // }
    // // }
    // // if(nOn != 0){
    // // ListIterator<Degeneration> dgsOn =
    // degenerationsOnCrack.listIterator();
    // // while(dgsOn.hasNext()){
    // // Degeneration dgOn = dgsOn.next();
    // // if(degenerations.contains(dgOn))
    // // degenerations.remove(dgOn);
    // // }
    // // }
    // // }
    // else if(nAbove != nBelow && nOn == 0 && (nAbove != 0 && nBelow !=
    // 0)){
    // List<Degeneration> pickedDgList;
    // if(nAbove > nBelow)
    // pickedDgList = degenerationsAboveCrack;
    // else
    // pickedDgList = degenerationsBelowCrack;
    // int i = 0;
    // ListIterator<Degeneration> dgsAboveBelow =
    // pickedDgList.listIterator();
    // while(dgsAboveBelow.hasNext() && i<(Math.abs(nAbove-nBelow))){
    // Degeneration dgAboveBelow = dgsAboveBelow.next();
    // if(degenerations.contains(dgAboveBelow)){
    // degenerations.remove(dgAboveBelow);
    // i++;
    // }
    // }
    // }
    // }

    ListIterator<Degeneration> degenerationsIterator = degenerations.listIterator();
    while (degenerationsIterator.hasNext()) {
      Degeneration degeneration = degenerationsIterator.next();
      if (degeneration instanceof XfemPrescribedDegeneration) {
        ((XfemPrescribedDegeneration) degeneration).setPickedForCrackDirectionComputation(true);
      }
    }

    IPoint3d cTP = crackTipPoint;
    double area = (Math.PI * Math.pow(this.getDeclineL(), 2)) / 4.0;
    double sumW = 0.0;
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        if (((XfemPrescribedDegeneration) dg).isPickedForCrackDirectionComputation()) {
          double w = this.getWeightedFunction(p, cTP);
          sumW = sumW + (w * area);
        }
      }
    }

    IVector sumNormalVector = new IVector(2);
    sumNormalVector.zero();
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        if (((XfemPrescribedDegeneration) dg).isPickedForCrackDirectionComputation()) {
          double w = this.getWeightedFunction(p, cTP);
          w = w / sumW;
          IVector stress = el.getDegenerationDualInternalVariables(dg);
          IMatrix sigma = new IMatrix(2, 2);
          sigma.setElement(0, 0, stress.getElement(0));
          sigma.setElement(1, 1, stress.getElement(1));
          sigma.setElement(0, 1, stress.getElement(2));
          sigma.setElement(1, 0, stress.getElement(2));
          IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
          IMatrix eValues = direction.getD();
          double majorValue = 0.0;
          int a = 0;
          for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
              if (i == j) {
                if (eValues.getElement(i, j) > majorValue) {
                  majorValue = eValues.getElement(i, j);
                  a = i;
                }
              }
            }
          }
          IMatrix eVectors = direction.getV();
          IVector normalVector = new IVector(2);
          eVectors.getColumn(a, normalVector);
          normalVector.scale(w * area);
          sumNormalVector.add(normalVector);
          el.addOldDegenerations(dg);
        }
      }
    }
    IVector eigenVector = new IVector(2);
    for (int i = 0; i < 2; i++) {
      eigenVector.setElement(i, sumNormalVector.getElement(i));
    }

    return eigenVector;
  }

  /**
   * Gets the average eigen-vector obtained from calculus of all eigen-vector
   * relative to each gauss point of each element pertaining to parameter
   * elements. Only traction stresses are computed. If negative values of
   * principal stresses at a gauss point is found then this stress tensor is not
   * included in computation.
   * 
   * @param elements The List containing an Element and all his neighbors.
   * @param crackTipPoint The crack tip point.
   * @param radius The radius for gauss point inclusion.
   * @param tensileStrengthFactor tensileStrengthFactor
   * @return The average eigen-vector computed only at gauss points that yield
   *         traction in principal stress direction.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IVector getAverageOfEigenVectors(List<XfemElement> elements, IPoint3d crackTipPoint, double radius,
      double tensileStrengthFactor) throws Exception {
    double nPoints = 0.0;
    ListIterator<XfemElement> elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distance = crackTipPoint.distance(gPoint);
        if (distance <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg, tensileStrengthFactor)) {
            nPoints = nPoints + 1.0;
          }
        }
      }
    }

    IVector sumNormalVector = new IVector(2);
    sumNormalVector.zero();
    elms = elements.listIterator();
    while (elms.hasNext()) {
      XfemElement el = (XfemElement) elms.next();
      ListIterator<Degeneration> dgs = el.getDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dg = (Degeneration) dgs.next();
        IVector p = el.getCartesianPointCoords(dg.getRepresentation().getNaturalcoords().toDouble());
        IPoint3d gPoint = new IPoint3d(p.getElement(0), p.getElement(1), 0.0);
        double distance = crackTipPoint.distance(gPoint);
        if (distance <= radius) {
          ConstitutiveModel cm = dg.getRepresentation().getCm();
          if (cm instanceof LinearElasticConstModel && this.hasTractionPrincipalStress(el, dg, tensileStrengthFactor)) {
            IVector stress = el.getDegenerationDualInternalVariables(dg);
            IMatrix sigma = new IMatrix(2, 2);
            sigma.setElement(0, 0, stress.getElement(0));
            sigma.setElement(1, 1, stress.getElement(1));
            sigma.setElement(0, 1, stress.getElement(2));
            sigma.setElement(1, 0, stress.getElement(2));
            IEigenvalueDecomposition direction = new IEigenvalueDecomposition(sigma);
            IMatrix eValues = direction.getD();
            double majorValue = 0.0;
            int a = 0;
            for (int i = 0; i < 2; i++) {
              for (int j = 0; j < 2; j++) {
                if (i == j) {
                  if (eValues.getElement(i, j) > majorValue) {
                    majorValue = eValues.getElement(i, j);
                    a = i;
                  }
                }
              }
            }
            IMatrix eVectors = direction.getV();
            IVector normalVector = new IVector(2);
            eVectors.getColumn(a, normalVector);
            normalVector.scale(1.0 / nPoints);
            sumNormalVector.add(normalVector);
          }
        }
      }
    }
    IVector eigenVector = new IVector(2);
    for (int i = 0; i < 2; i++) {
      eigenVector.setElement(i, sumNormalVector.getElement(i));
    }

    return eigenVector;
  }

}
