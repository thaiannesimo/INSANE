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
import br.ufmg.dees.insane.analysismodel.CoRotPlaneFrameModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.problemdriver.CoRotEulerLinearAxialStrainPlaneFrame;
import br.ufmg.dees.insane.model.femmodel.problemdriver.CoRotEulerTotalAxialStrainPlaneFrame;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents a Frame Element prepared to deal with large displacements,
 * following the Co-Corotational framework. The QUADRANT_TRACKING variable is essential
 * to this framework and it is the main addition of this class to the previous Frame class.
 * 
 * @author Joao Felipe Melo and Roque Pitangueira
 * @since May 2017
 *
 */
public class CoRotFrameElement extends FrameElement {

  private static final long serialVersionUID = 1L;

  /** The key for actions at extremities. */
  public static final String QUADRANT_TRACKING = "QUADRANT_TRACKING";
  
  /**
   * Constructs a FrameElement.
   */
  public CoRotFrameElement() {
  }
  
  @Override
  public void update() {
  }
  
  /**
   * It initiates the variables in common with Bar plus the QUADRANT_TRACKING variable.
   */
  public void init() {
    super.init();
    this.setInitialQuadrantTracking();
  }

  /**
   * Returns the initial X-projection of the element.
   * @return lox 
   */
  private double getL0X() {
    IMatrix coordGlobal = this.getCartesianNodalCoordsMatrix();
    double lox = (coordGlobal.getElement(1, 0) - coordGlobal.getElement(0, 0));
    return lox;
  }

  /**
   * Returns the initial Y-projection of the element.
   * @return loy
   */
  private double getL0Y() {
    IMatrix coordGlobal = this.getCartesianNodalCoordsMatrix();
    double loy = (coordGlobal.getElement(1, 1) - coordGlobal.getElement(0, 1));
    return loy;
  }

  /**
   * returns the initial lenght of the element.
   * @return lo
   */
  public double getL0() {
    double lox = this.getL0X();
    double loy = this.getL0Y();
    double l0 = Math.pow((lox * lox) + (loy * loy), 0.5);
    return l0;
  }

  /**
   * Returns the actual length of the element.
   * @return l
   */
  public double getL() {
    IMatrix displacement = this.getCartesianNodalDisplacementsMatrix();
    double auxL1 = Math
        .pow(this.getL0X() + displacement.getElement(1, 0) - displacement.getElement(0, 0), 2);
    double auxL2 = Math
        .pow(this.getL0Y() + displacement.getElement(1, 1) - displacement.getElement(0, 1), 2);
    double l = Math.pow(auxL1 + auxL2, 0.5);
    return l;
  }

  /**
   * Returns the initial global angle of the element.
   * @return alfa initial
   */
  public double getAlfaZero() {
    double lox = this.getL0X();
    double loy = this.getL0Y();
    double lo = Math.pow((lox * lox) + (loy * loy), 0.5);

    double ao = Math.acos(lox / lo);  
    
    if (lo == 0.0) {
      ao = 0.0;
    }
    if (lo == 0.0) {
      ao = 0.0;
    }
    if (lox > 0.0) {
      if (loy * lox < 0.0) {
        ao = -ao;
      }
    } else if (lox < 0.0) {
      if (loy * lox > 0.0) {
        ao = -ao;
      }
    } else if (lox == 0.0) {
      if (loy <= 0.0) {
        ao = (-Math.PI) / 2.0;
      }
    }     
    return ao;
  }
  
  /**
   * Returns the global angle of the element.
   * @return alfa
   */
  public double getAlfa() {
    IMatrix displacement = this.getCartesianNodalDisplacementsMatrix();
    double lx = this.getL0X() + displacement.getElement(1, 0) - displacement.getElement(0, 0);
    double ly = this.getL0Y() + displacement.getElement(1, 1) - displacement.getElement(0, 1);
    double l = Math.pow((lx * lx) + (ly * ly), 0.5);

    double angle = Math.acos(lx / l); 
    
    if (l == 0.0) {
      angle = 0.0;
    }
    if (l == 0.0) {
      angle = 0.0;
    }
    if (lx > 0.0) {
      if (ly * lx < 0.0) {
        angle = -angle;
      }
    } else if (lx < 0.0) {
      if (ly * lx > 0.0) {
        angle = -angle;
      }
    } else if (lx == 0.0) {
      if (ly <= 0.0) {
        angle = (-Math.PI) / 2.0;
      }
    } 
    
    double corrector = this.getAngleCorrector(angle);
    
    double correctedAngle = angle + corrector;
    
    return correctedAngle;
  }
  
  /**
   * Returns the trigonometric quadrant of the angle informed. 
   * @param angle angle in radians
   * @return the angle's quadrant (1, 2, 3 or 4)
   */
  public double getAngleQuadrant(double angle) {
    
    double cos = Math.cos(angle);
    double sin = Math.sin(angle);
    
    double quadrant = 0;
    
    if (cos >= 0) {
      if (sin >= 0) {
        quadrant = 1;
      } else {
        quadrant = 4;
      }
    } else {
      if (sin >= 0) {
        quadrant = 2;
      } else {
        quadrant = 3;
      }
    }
    
    return quadrant;
  }
  
  /**
   * Sets the value of the QUADRANT_TRACKING vector.
   * @param a the angle in radians
   */
  public void setQuadrantTracking(double a) {
    
    double actualQuadrant = this.getAngleQuadrant(a + 0.0);
    IVector quadrants = this.getQuadrantTracking();
    double previousQuadrant = 1; 
    
    int i = 0;
    while (i != 50) {
      previousQuadrant = quadrants.getElement(i);
      if (previousQuadrant != 0) {
        i = i + 1;
      }
      if (previousQuadrant == 0) {
        if (quadrants.getElement(i - 1) != actualQuadrant) {
          quadrants.setElement(i, actualQuadrant);            
        }
        
        i = 50;
      }
    }
    this.setElementValues(CoRotFrameElement.QUADRANT_TRACKING, quadrants);
  }
  
  /**
   * Sets the the first value of the QUADRANT_TRACKING variable based on
   * the initial angle of the element.
   */
  public void setInitialQuadrantTracking() {
    
    IMatrix posicaoInicial = this.getCartesianNodalCoordsMatrix();
    double x1 = posicaoInicial.getElement(0, 0);
    double x2 = posicaoInicial.getElement(1, 0);
    double z1 = posicaoInicial.getElement(0, 1);
    double z2 = posicaoInicial.getElement(1, 1);
    
    double lx = x2 - x1;
    double ly = z2 - z1;
    
    double l = Math.pow(lx * lx + ly * ly, 0.5);
    
    double initialAngle = Math.acos(lx / l);
    
    if (l == 0.0) {
      initialAngle = 0.0;
    }
    if (l == 0.0) {
      initialAngle = 0.0;
    }
    if (lx > 0.0) {
      if (ly * lx < 0.0) {
        initialAngle = -initialAngle;
      }
    } else if (lx < 0.0) {
      if (ly * lx > 0.0) {
        initialAngle = -initialAngle;
      }
    } else if (lx == 0.0) {
      if (ly <= 0.0) {
        initialAngle = (-Math.PI) / 2.0;
      }
    } 
    
    double initialQuadrant = 1;
    
    if (initialAngle > Math.PI / 2) {
      initialQuadrant = 2;
    }
    
    if (initialAngle < 0) {
      initialQuadrant = 4;
      if (initialAngle < Math.PI / 2) {
        initialQuadrant = 3;
      }
    }
    
    /** The size of 50 for the QUADRANT_TRACKING vector is arbitrary.
     * there is no restriction in enlarging it, if needed.*/
    IVector quadrants = new IVector(50);
    
    quadrants.setElement(0, initialQuadrant);
    
    this.setElementValues(CoRotFrameElement.QUADRANT_TRACKING, quadrants);
  }
  
  /**
   * Returns the quadrant tracking vector of the element.
   * @return Quadrant Tracking vector
   */
  public IVector getQuadrantTracking() {
    return (IVector) this.getElementValues(CoRotFrameElement.QUADRANT_TRACKING);
  }

  /**
   * Returns a vector with the rotations measured from the co-rotated configuration.
   * @return returns the rotations of the nodes from the co-rotated configuration
   */
  public IVector getCoRotatedRotations() {
    
    IMatrix u = this.getCartesianNodalDisplacementsMatrix();
    
    double alfa = this.getAlfa();
    double alfaZero = this.getAlfaZero();
    
    IVector coRotatedRotations = new IVector(2);

    coRotatedRotations.setElement(0, u.getElement(0, 2) - (alfa - alfaZero));
    coRotatedRotations.setElement(1, u.getElement(1, 2) - (alfa - alfaZero));
    
    return coRotatedRotations;
  }
    
  /**
   * Returns the angle corrector.
   * @param a angle in radians
   * @return corrector may be 0, -2*PI or +2*PI
   */
  public double getAngleCorrector(double a) {
    
    this.setQuadrantTracking(a);
    
    double corrector = 0;

    IVector quadrants = this.getQuadrantTracking();
    
    IVector pair = new IVector(2);
    
    double direction = 0;
    
    for (int i = 0; i < quadrants.getSize() - 1; i++) {
      
      pair.setElement(0, quadrants.getElement(i));
      pair.setElement(1, quadrants.getElement(i + 1));
      
      if (pair.getElement(0) == 2 & pair.getElement(1) == 3) {
        
        if (direction == 0) {
          direction = 1;
        } 
        if (direction == 1) {
          corrector = corrector + 2 * Math.PI;
        }
        if (direction == 2) {
          corrector = 0;
        }
      }
      
      if (pair.getElement(0) == 3 & pair.getElement(1) == 2) {

        if (direction == 0) {
          direction = 2;
        }
        if (direction == 2) {
          corrector = corrector - 2 * Math.PI;
        }
        if (direction == 1) {
          corrector = 0;
        }
      }
    }
    return corrector;
  }

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param dg The Degeneration located in the point.
   * @return The IVector containing the Internal Variables in a provided point
   */
  public IVector getPointInternalVariables(Degeneration dg) {   

    AnalysisModel am = this.getAnalysisModel();
    IMatrix u = this.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = this.getCartesianNodalCoordsMatrix();
    double nc = dg.getRepresentation().getNaturalcoords().getCsi1();
    IVector coRotRot = this.getCoRotatedRotations();
    
    IVector v = ((CoRotPlaneFrameModel) am).getInternalVariablesVector(u, cn, nc, coRotRot);
    
    return v;
  }

  /**
   * Return the IMatrix containing the Internal Variables in all element nodes. 
   * This method places all Internal Variables at each node in one column of output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in all element nodes.
   */
  public IMatrix getNodalPointInternalVariables() {

    AnalysisModel am = this.getAnalysisModel();
    
    IMatrix u = this.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = this.getCartesianNodalCoordsMatrix();
    IVector coRotRot = this.getCoRotatedRotations();
    
    IMatrix intVariables = new IMatrix(2, 2);
    
    IVector nodesPosition = new IVector(2);
    nodesPosition.setElement(0, -1);
    nodesPosition.setElement(1, 1);
    
    for (int i = 0; i < nodesPosition.getSize(); i++) {
      IVector v = ((CoRotPlaneFrameModel) am)
          .getInternalVariablesVector(u, cn, nodesPosition.getElement(i), coRotRot);
    
      intVariables.setColumn(i, v);
    }
    return intVariables;
  }
  
  @Override
  public IMatrix getNodalPointDualInternalVariables() throws Exception {

    IVector initialForces = new IVector(6);
    
    if (this.getProblemDriver() 
        instanceof CoRotEulerTotalAxialStrainPlaneFrame) {
      initialForces = ((CoRotEulerTotalAxialStrainPlaneFrame)
          this.getProblemDriver()).getF(this);
    }
    
    if (this.getProblemDriver() 
        instanceof CoRotEulerLinearAxialStrainPlaneFrame) {
      initialForces = ((CoRotEulerLinearAxialStrainPlaneFrame)
          this.getProblemDriver()).getF(this);
    }
    
    IMatrix forces = new IMatrix(2, 2);
    
    forces.setElement(0, 0, initialForces.getElement(0));
    forces.setElement(1, 0, initialForces.getElement(2));
    forces.setElement(0, 1, initialForces.getElement(3));
    forces.setElement(1, 1, initialForces.getElement(5));
    return forces;
  }
}