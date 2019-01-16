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

package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactLinePlane;
import br.ufmg.dees.insane.analysismodel.ContactLineSolid;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialmedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.load.ElementInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation1D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A class representing a bar parametric element.
 * @author Marcelo Lucas, Roque Pitangueira
 * @since September 2004
 */

public class Bar extends ParametricElement {

  private static final long serialVersionUID = 1L;

  private double orientation = 0;

  /**
   * Returns the orientation.
   * @return the orientation
   */
  public double getOrientation() {
    return orientation;
  }

  /**
   * Sets the orientation.
   * @param orientation the orientation to set
   */
  public void setOrientation(double orientation) {
    this.orientation = orientation;
  }

  @Override
  public void addDegeneration(Degeneration dg) {
    if (dg instanceof PrescribedDegeneration) {
      try {
        this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else {
      Degeneration dgn = new CrossSection();
      dgn.setOriginalLabel(dg.getOriginalLabel());

      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    }
  }

  @Override
  public void initDegenerations() {
    int k = 1;
    IntegrationPoint ip = IntegrationPoint.createBarIntegrationPoints(this.getIntegrationPointType());
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      if (this.getIntegrationPointType() == 2) {
        nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 2, i));
        representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 2, i));
      } else {
        nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, i));
        representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
      }
      representation.setNaturalcoords(nc);
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      (this.getDegenerations().get(k - 1)).setRepresentation(representation);
      (this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
      k++;
    }
  }

  @Override
  public double getElmCoefficient() {
    return 1.0;
  }

  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
    LagrangeanExtrapolation1D extra = new LagrangeanExtrapolation1D(natCoords, value);
    IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), 0.0);
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }

  /**
   * Returns the given point in natural coordinates.
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    IMatrix cn = this.getCartesianNodalCoordsMatrix(); // Nodes Coordinates
    double stepXyz = aPoint.toVector().norm(); // Cartesian coordinates
    double stepRst = 0.0; // Natural coordinates
    double rstInc = 0.0; // Natural coordinates increment
    double[] stepRstArray = new double[1];

    double tol = 1.0e-8; // Tolerance for convergence
    int numberOfIterations = 100;
    for (int j = 0; j < numberOfIterations; j++) {
      stepRstArray[0] = stepRst;
      IMatrix dSdR = this.getShape().getDerivedShapeFunction(stepRstArray, cn);
      dSdR.mul(cn);
      IMatrix dSdRtranspose = new IMatrix(dSdR);
      dSdRtranspose.transpose();
      dSdR.mul(dSdRtranspose);
      double det = Math.sqrt(dSdR.getElement(0, 0));
      if (det == 0.0) {
        rstInc = 0.0;
      } else {
        double dRdS = 1.0 / det;
        stepRstArray[0] = stepRst;
        IVector iterationXyzArray = this.getCartesianPointCoords(stepRstArray);
        double iterationXyz = iterationXyzArray.norm();
        double xyzInc = stepXyz - iterationXyz;
        rstInc = dRdS * xyzInc;
        stepRst += rstInc;
        if (convergence(rstInc, stepRst, tol) && convergence(xyzInc, stepXyz, tol)) {
          break;
        }
      }
    }
    return (new IPoint3d(stepRst, 0.0, 0.0));
  }

  /**
   * convergence.
   * @param dV dv
   * @param v v
   * @param tol tol
   * @return convergence
   */
  private boolean convergence(double dV, double v, double tol) {
    return dV / v < tol;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof TimoshenkoSpaceFrame || am instanceof ContactLinePlane || am instanceof ContactLineSolid) {

      return true;
    }
    return false;
  }

  /**
   * getPointInternalVariables.
   * @see br.ufmg.dees.insane.model.femmodel.element.Element#getPointInternalVariables(br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
   * @param dg degeneration
   * @return internal variable vector.
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    AnalysisModel analysisModel = this.getAnalysisModel();
    Shape shape = this.getShape();
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix b = this.getCartesianNodalCoordsMatrix();
    IMatrix t;
    if (analysisModel instanceof ContactPointPlane) {
      double angle = this.getOrientation();
      t = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, b);
    } else {
      t = analysisModel.getTransformationMatrix(shape.getDerivedShapeFunction(a, b), b);
    }
    IMatrix matrixB;
    matrixB = analysisModel.getInternalVariablesOperator(shape.getDerivedShapeFunction(a, b), shape.getSecondDerivedShapeFunction(a, b), shape.getShapeFunction(a, b), b);
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector displ = new IVector(this.getStateVariables());
    IVector res = (matrixB.mul(t.mul(displ)));
    
    // Verify if there are initial strains to be subtracted:
    if (this.elementValuesContainsKey(ELEMENT_INITIAL_INTERNAL_VARIABLE)) {
      // prescribed initial strain fields
      ArrayList<ElementInitialStrainLoad> initialInternalVariables = (ArrayList<ElementInitialStrainLoad>) this.getElementValues().get(Element.ELEMENT_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementInitialStrainLoad> it = initialInternalVariables.iterator();
      while (it.hasNext()) {
        ElementInitialStrainLoad el = it.next();
        IVector initialInternalVar = el.getInitialStrainAtElementNaturalCoordinate(a, this, null);
        res.sub(initialInternalVar);
      }
    }

    if (this.elementValuesContainsKey(ELEMENT_TEMPERATURE_VARIATION)) {
      // strain fields due to temperature variation
      ArrayList<ElementTemperatureVariationLoad> temperatureVariation = (ArrayList<ElementTemperatureVariationLoad>) this.getElementValues().get(Element.ELEMENT_TEMPERATURE_VARIATION);
      Iterator<ElementTemperatureVariationLoad> iterator = temperatureVariation.iterator();
      while (iterator.hasNext()) {
        ElementTemperatureVariationLoad el = iterator.next();        
        IVector initialStrainTempVar = el.getInitialStrainAtElementNaturalCoordinate(a, this, dg);
        res.sub(initialStrainTempVar);
      }
    }
    return res;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub
  }

}