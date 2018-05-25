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

package br.ufmg.dees.insane.util.analyticalstressintensityfactor;

/**
 * A class that computes stress intensity factor for three point bending case with (s/W = 4),
 * where s is the the effective span between supports and W is the height of the beam cross section.
 * @author Kelson Wolff & Roque Pitangueira
 * @since November 2017
 *
 */
public class ThreePointBending extends StressIntensityFactorAnalyticalCalculator {
  
  /**
   * Returns the mode I stress intensity factor (KI)
   * for the three point bending test.
   * This method is valid for any crack length and for 
   * any span-to-depth ratio larger than 2.5.
   * @param a The depth of the crack
   * @param D The depth of the beam cross section
   * @param P The concentrated applied load
   * @param S The effective span between supports
   * @param b The width of the beam cross section
   * @return The stress intensity factor KI.
   * @see Guinea, G.V., Pastor, J.Y., Planas, J. et al. 
   * International Journal of Fracture (1998) 89: 103. 
   * https://doi-org.ez27.periodicos.capes.gov.br/10.1023/A:1007498132504
   */
  public double getKIGuinea1998(double a, double D, double P, double S, double b) {
    double M = (P * S) / 4.0;
    double sigma = (6.0 * M) / (b * Math.pow(D, 2.0));
    double alpha = a / D;
    double beta = S / D;
    double kI = sigma * Math.sqrt(D) * this.kBeta(alpha, beta);
    return kI;
  }
  
  private double kBeta(double alpha, double beta) {
    double p4 = 1.9 + (0.41 * alpha) + (0.51 * Math.pow(alpha, 2.0)) - (0.17 * Math.pow(alpha, 3.0));
    double poo = 1.99 + (0.83 * alpha) - (0.31 * Math.pow(alpha, 2.0)) + (0.14 * Math.pow(alpha, 3.0));
    double kB = ((Math.sqrt(alpha)) / ((Math.pow(1.0 - alpha, 3.0 / 2.0)) * (1.0 +  (3.0 * alpha)))) 
        * (poo + ((4.0 / beta) * (p4 - poo)));
    return kB;
  }
  
  /**
   * Returns the mode I stress intensity factor (KI)
   * for the three point bending test.
   * This method is valid for any crack length and only 
   * for a span-to-depth ratio equals 4.0.
   * @param a The depth of the crack
   * @param W The depth of the beam cross section
   * @param sigma The uncracked body extreme fibre tensile stress (Sigma = 6*M/b * W^2 e M = (P*s)/4).
   * Where M is the maximum bending moment, P the applied load, b is the width of the beam cross section
   * and s the effective span between supports.
   * @return The stress intensity factor KI.
   */
  public double getKI(double a, double W, double sigma) {
    double kI = sigma * this.ZY(a, W) * Math.sqrt(a);
    return kI;
  }
  
  private double V(double a, double W) {
    double v = 1.12078 - (3.68220 * (a / W)) + (11.95434 * Math.pow(((a / W)), 2.0))
        - (25.85210 * Math.pow(((a / W)), 3.0)) + (33.09762 * Math.pow(((a / W)), 4.0))
        - (22.4422 * Math.pow(((a / W)), 5.0)) + (6.17836 * Math.pow(((a / W)), 6.0));
    return v;
  }
  
  private double ZY(double a, double W) {
    double zy = 0;
    if ((a / W) < 0.651) {
      zy = this.Y6(a, W);
    } else if ((a / W) > 0.651) {
      zy = this.ZZ() * this.Y2(a, W) * this.Y(a, W);
    }
    return zy;
  }
  
  private double Y(double a, double W) {
    double y = ((Math.sqrt(Math.PI) * (1.0 + (2.0 * (a / W)))) / (Math.pow((1.0 - (a / W)), (3.0 / 2.0)))) * this.V(a, W);
    return y;
  }
  
  private double Y2(double a, double W) {
    double y2 = 1.0 - ((2.0 * (a / W)) * (0.6366 - (0.365 * (a / W)) + (0.0581 * Math.pow((a / W), 2.0))));
    return y2;    
  }
  
  private double Y6(double a, double W) {
    double y6 = 1.93 - (3.07 * (a / W)) + (14.53 * Math.pow((a / W), 2.0)) - (25.11 * Math.pow((a / W), 3.0)) + (25.8 * Math.pow((a / W), 4.0));
    return y6;
  }
  
  private double ZZ() {
    double y6 = this.Y6(0.65, 1.0);
    double y2 = this.Y2(0.65, 1.0);
    double y = this.Y(0.65, 1.0);
    double zz = y6 / (y2 * y);
    return zz;
  }
  
  /**
   * Returns the mode I stress intensity factor (KI).
   * @param a The depth of the crack
   * @param W The height of the beam cross section
   * @param P The concentrated applied load
   * @param L The effective span between supports
   * @param b The width of the beam cross section
   * @return The stress intensity factor KI.
   */
  public double getKITada(double a, double W, double P, double L, double b) {
    double M = (P * L) / 4.0;
    double sigma = (6.0 * M) / (b * Math.pow(W, 2.0));
    double kI = sigma * Math.sqrt(Math.PI * a) * this.f(a, W);
    return kI;
  }
  
  private double f(double a, double W) {
    double A = a / W;
    double f = (1.0 / Math.sqrt(Math.PI)) * ( (1.99 - (A * (1.0 - A) * (2.15 - (3.93 * A) + (2.7 * Math.pow(A, 2.0))))) 
        / ((1.0 + (2.0 * A)) * (Math.pow((1.0 - A),(3.0 / 2.0)))));
    return f;
  }
}
