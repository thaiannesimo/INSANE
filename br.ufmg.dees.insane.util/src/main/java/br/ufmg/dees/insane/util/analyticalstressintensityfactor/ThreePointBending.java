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
   * @param d The depth of the beam cross section
   * @param p The concentrated applied load
   * @param s The effective span between supports
   * @param b The width of the beam cross section
   * @return The stress intensity factor KI.
   * @see "Guinea, G.V., Pastor, J.Y., Planas, J. et al. International Journal of Fracture (1998) 89: 103." 
   * 'https://doi-org.ez27.periodicos.capes.gov.br/10.1023/A:1007498132504'
   */
  public double getK1Guinea1998(double a, double d, double p, double s, double b) {
    double m = (p * s) / 4.0;
    double sigma = (6.0 * m) / (b * Math.pow(d, 2.0));
    double alpha = a / d;
    double beta = s / d;
    double kI = sigma * Math.sqrt(d) * this.getKbeta(alpha, beta);
    return kI;
  }
  
  private double getKbeta(double alpha, double beta) {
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
   * @param w The depth of the beam cross section
   * @param sigma The uncracked body extreme fibre tensile stress (Sigma = 6*M/b * W^2 e M = (P*s)/4). Where M is the maximum bending moment, P the applied load, b is the width of the beam cross section and s the effective span between supports.
   * @return The stress intensity factor KI.
   */
  public double getK1(double a, double w, double sigma) {
    double kI = sigma * this.getZy(a, w) * Math.sqrt(a);
    return kI;
  }
  
  private double getV(double a, double w) {
    double v = 1.12078 - (3.68220 * (a / w)) + (11.95434 * Math.pow(((a / w)), 2.0))
        - (25.85210 * Math.pow(((a / w)), 3.0)) + (33.09762 * Math.pow(((a / w)), 4.0))
        - (22.4422 * Math.pow(((a / w)), 5.0)) + (6.17836 * Math.pow(((a / w)), 6.0));
    return v;
  }
  
  private double getZy(double a, double W) {
    double zy = 0;
    if ((a / W) < 0.651) {
      zy = this.getY6(a, W);
    } else if ((a / W) > 0.651) {
      zy = this.getZz() * this.getY2(a, W) * this.getY(a, W);
    }
    return zy;
  }
  
  private double getY(double a, double w) {
    double y = ((Math.sqrt(Math.PI) * (1.0 + (2.0 * (a / w)))) / (Math.pow((1.0 - (a / w)), (3.0 / 2.0)))) * this.getV(a, w);
    return y;
  }
  
  private double getY2(double a, double w) {
    double y2 = 1.0 - ((2.0 * (a / w)) * (0.6366 - (0.365 * (a / w)) + (0.0581 * Math.pow((a / w), 2.0))));
    return y2;    
  }
  
  private double getY6(double a, double w) {
    double y6 = 1.93 - (3.07 * (a / w)) + (14.53 * Math.pow((a / w), 2.0)) - (25.11 * Math.pow((a / w), 3.0)) + (25.8 * Math.pow((a / w), 4.0));
    return y6;
  }
  
  private double getZz() {
    double y6 = this.getY6(0.65, 1.0);
    double y2 = this.getY2(0.65, 1.0);
    double y = this.getY(0.65, 1.0);
    double zz = y6 / (y2 * y);
    return zz;
  }
  
  /**
   * Returns the mode I stress intensity factor (KI).
   * @param a The depth of the crack
   * @param w The height of the beam cross section
   * @param p The concentrated applied load
   * @param l The effective span between supports
   * @param b The width of the beam cross section
   * @return The stress intensity factor KI.
   */
  public double getK1Tada(double a, double w, double p, double l, double b) {
    double m = (p * l) / 4.0;
    double sigma = (6.0 * m) / (b * Math.pow(w, 2.0));
    double kI = sigma * Math.sqrt(Math.PI * a) * this.getF(a, w);
    return kI;
  }
  
  private double getF(double a, double w) {
    double ratioA = a / w;
    double f = (1.0 / Math.sqrt(Math.PI)) * ((1.99 - (ratioA * (1.0 - ratioA) * (2.15 - (3.93 * ratioA) + (2.7 * Math.pow(ratioA, 2.0))))) 
        / ((1.0 + (2.0 * ratioA)) * (Math.pow((1.0 - ratioA),(3.0 / 2.0)))));
    return f;
  }
}
