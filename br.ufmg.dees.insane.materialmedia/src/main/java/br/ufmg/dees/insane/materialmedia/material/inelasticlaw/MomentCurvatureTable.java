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

package br.ufmg.dees.insane.materialmedia.material.inelasticlaw;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing constitutiveModel for moment cuvature models.
 * 
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureTable implements MomentCurvatureLaw {

  private String label;
  private ArrayList<IPoint3d> mcNegativePointsList;
  private ArrayList<IPoint3d> mcPositivePointsList;

  /**
   * The default constructor.
   */
  public MomentCurvatureTable() {
    this.mcNegativePointsList = new ArrayList<IPoint3d>();
    this.mcPositivePointsList = new ArrayList<IPoint3d>();
  }

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getTangentModulus1(double c) {
    if (c >= 0.0) {
      IPoint3d p1 = new IPoint3d();
      IPoint3d p2 = new IPoint3d();
      for (int i = 0; i < mcPositivePointsList.size(); i++) {
        IPoint3d aux = mcPositivePointsList.get(i);
        if (c != 0.0) {
          if (aux.getX() >= c) {
            p1 = mcPositivePointsList.get(i - 1);
            p2 = mcPositivePointsList.get(i);
            break;
          }
        } else {
          p1 = mcPositivePointsList.get(0);
          p2 = mcPositivePointsList.get(1);
          break;
        }
      }

      double m1 = p1.getY();
      double m2 = p2.getY();
      double c1 = p1.getX();
      double c2 = p2.getX();

      double tangentModulus = ((m2 - m1) / (c2 - c1));

      return tangentModulus;
    } else {
      IPoint3d p1 = new IPoint3d();
      IPoint3d p2 = new IPoint3d();
      for (int i = 0; i < mcPositivePointsList.size(); i++) {
        IPoint3d aux = mcPositivePointsList.get(i);
        if (Math.abs(c) != 0.0) {
          if (aux.getX() >= Math.abs(c)) {
            p1 = mcPositivePointsList.get(i - 1);
            p2 = mcPositivePointsList.get(i);
            break;
          }
        } else {
          p1 = mcPositivePointsList.get(0);
          p2 = mcPositivePointsList.get(1);
          break;
        }
      }

      double m1 = p1.getY();
      double m2 = p2.getY();
      double c1 = p1.getX();
      double c2 = p2.getX();

      double tangentModulus = ((m2 - m1) / (c2 - c1));

      return tangentModulus;
    }

  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  public double getSecantModulus1(double c) {
    if (c >= 0.0) {
      IPoint3d p1 = new IPoint3d();
      IPoint3d p2 = new IPoint3d();

      for (int i = 0; i < mcPositivePointsList.size(); i++) {
        IPoint3d aux = mcPositivePointsList.get(i);
        if (c != 0.0) {
          if (c < aux.getX()) {
            p1 = mcPositivePointsList.get(i - 1);
            p2 = mcPositivePointsList.get(i);
            break;
          }
        } else {
          p1 = mcPositivePointsList.get(0);
          p2 = mcPositivePointsList.get(1);
          break;
        }

      }

      double m1 = p1.getY();
      double m2 = p2.getY();
      double c1 = p1.getX();
      double c2 = p2.getX();
      double secantModulus = 0.0;
      if (c != 0.0) {
        secantModulus = (((m2 - m1) * c + m1 * c2 - m2 * c1) / (c2 - c1)) / c;
      } else {
        secantModulus = (m2 / c2);
      }

      return secantModulus;
    } else {
      IPoint3d p1 = new IPoint3d();
      IPoint3d p2 = new IPoint3d();

      for (int i = 0; i < mcPositivePointsList.size(); i++) {
        IPoint3d aux = mcPositivePointsList.get(i);
        if (Math.abs(c) != 0.0) {
          if (Math.abs(c) < aux.getX()) {
            p1 = mcPositivePointsList.get(i - 1);
            p2 = mcPositivePointsList.get(i);
            break;
          }
        } else {
          p1 = mcPositivePointsList.get(0);
          p2 = mcPositivePointsList.get(1);
          break;
        }
      }

      double m1 = p1.getY();
      double m2 = p2.getY();
      double c1 = p1.getX();
      double c2 = p2.getX();
      double secantModulus = 0.0;
      if (Math.abs(c) != 0.0) {
        secantModulus = (((m2 - m1) * Math.abs(c) + m1 * c2 - m2 * c1) / (c2 - c1)) / Math.abs(c);
      } else {
        secantModulus = (m2 / c2);
      }

      return secantModulus;
    }
  };

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getTangentModulus(double c) {
    double tangentModulus = 0.0;
    if (c >= 0.0) {
      tangentModulus = this.getPositiveTangentModulus(c);
    } else {
      tangentModulus = this.getNegativeTangentModulus(c);
    }
    return tangentModulus;
  }

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getPositiveTangentModulus(double c) {
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();
    for (int i = 0; i < mcPositivePointsList.size(); i++) {
      IPoint3d aux = mcPositivePointsList.get(i);
      if (c != 0.0) {
        if (aux.getX() >= c) {
          p1 = mcPositivePointsList.get(i - 1);
          p2 = mcPositivePointsList.get(i);
          break;
        }
      } else {
        p1 = mcPositivePointsList.get(0);
        p2 = mcPositivePointsList.get(1);
        break;
      }
    }

    double m1 = p1.getY();
    double m2 = p2.getY();
    double c1 = p1.getX();
    double c2 = p2.getX();

    double tangentModulus = ((m2 - m1) / (c2 - c1));

    return tangentModulus;
  }

  /**
   * Returns the value of tangent modulus for a given slip.
   * 
   * @param c curvature
   * @return Tangent modulus
   */
  public double getNegativeTangentModulus(double c) {
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();
    for (int i = 0; i < mcNegativePointsList.size(); i++) {
      IPoint3d aux = mcNegativePointsList.get(i);
      if (Math.abs(c) != 0.0) {
        if (Math.abs(aux.getX()) >= Math.abs(c)) {
          p1 = mcNegativePointsList.get(i - 1);
          p2 = mcNegativePointsList.get(i);
          break;
        }
      } else {
        p1 = mcNegativePointsList.get(0);
        p2 = mcNegativePointsList.get(1);
        break;
      }
    }

    double m1 = p1.getY();
    double m2 = p2.getY();
    double c1 = p1.getX();
    double c2 = p2.getX();

    double tangentModulus = ((m2 - m1) / (c2 - c1));

    return tangentModulus;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  public double getSecantModulus(double c) {
    double secantModulus = 0.0;
    if (c >= 0.0) {
      secantModulus = this.getPositiveSecantModulus(c);
    } else {
      secantModulus = this.getNegativeSecantModulus(c);
    }
    return secantModulus;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  private double getPositiveSecantModulus(double c) {
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();

    for (int i = 0; i < mcPositivePointsList.size(); i++) {
      IPoint3d aux = mcPositivePointsList.get(i);
      if (c != 0.0) {
        if (c < aux.getX()) {
          p1 = mcPositivePointsList.get(i - 1);
          p2 = mcPositivePointsList.get(i);
          break;
        }
      } else {
        p1 = mcPositivePointsList.get(0);
        p2 = mcPositivePointsList.get(1);
        break;
      }

    }

    double m1 = p1.getY();
    double m2 = p2.getY();
    double c1 = p1.getX();
    double c2 = p2.getX();
    double secantModulus = 0.0;
    if (c != 0.0) {
      secantModulus = (((m2 - m1) * c + m1 * c2 - m2 * c1) / (c2 - c1)) / c;
    } else {
      secantModulus = (m2 / c2);
    }

    return secantModulus;
  }

  /**
   * Returns the value of secant modulus for a given slip.
   * 
   * @param c curvature
   * @return Secant modulus
   */
  private double getNegativeSecantModulus(double c) {
    IPoint3d p1 = new IPoint3d();
    IPoint3d p2 = new IPoint3d();

    for (int i = 0; i < mcNegativePointsList.size(); i++) {
      IPoint3d aux = mcNegativePointsList.get(i);
      if (Math.abs(c) != 0.0) {
        if (Math.abs(c) < Math.abs(aux.getX())) {
          p1 = mcNegativePointsList.get(i - 1);
          p2 = mcNegativePointsList.get(i);
          break;
        }
      } else {
        p1 = mcNegativePointsList.get(0);
        p2 = mcNegativePointsList.get(1);
        break;
      }

    }

    double m1 = Math.abs(p1.getY());
    double m2 = Math.abs(p2.getY());
    double c1 = Math.abs(p1.getX());
    double c2 = Math.abs(p2.getX());
    double secantModulus = 0.0;
    if (Math.abs(c) != 0.0) {
      secantModulus = (((m2 - m1) * Math.abs(c) + m1 * c2 - m2 * c1) / (c2 - c1)) / Math.abs(c);
    } else {
      secantModulus = (m2 / c2);
    }

    return secantModulus;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.inelasticlaw.MomentCurvatureLaw#getLabel()
   * @return label
   */
  public String getLabel() {
    return label;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.materialMedia.material.inelasticlaw.MomentCurvatureLaw#setLabel(java.lang.String)
   * @param label label
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} */
  public double getKappa0() {
    return 0.0;
  }

  /** {@inheritDoc} */
  public void setKappa0(double kappa0) {

  }

  /**
   * @return points lists
   */
  public ArrayList<IPoint3d> getMcNegativePointsList() {
    return mcNegativePointsList;
  }

  /**
   * @param mcNegativePointsList points list
   */
  public void setMcNegativePointsList(ArrayList<IPoint3d> mcNegativePointsList) {
    this.mcNegativePointsList = mcNegativePointsList;
  }

  /**
   * @return points lists
   */
  public ArrayList<IPoint3d> getMcPositivePointsList() {
    return mcPositivePointsList;
  }

  /**
   * @param mcPositivePointsList points list
   */
  public void setMcPositivePointsList(ArrayList<IPoint3d> mcPositivePointsList) {
    this.mcPositivePointsList = mcPositivePointsList;
  }

}
