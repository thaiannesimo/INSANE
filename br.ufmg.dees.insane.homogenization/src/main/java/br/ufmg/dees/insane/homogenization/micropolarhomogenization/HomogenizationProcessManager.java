/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de
 * Engenharia Departamento de Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website :
 * http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 2 of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 59 Temple
 * Place - Suite 330, Boston, MA 02111-1307, USA.
 */

package br.ufmg.dees.insane.homogenization.micropolarhomogenization;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

public class HomogenizationProcessManager {
  
  /** Main method.
   * @param args -.
   */
  public static void main(String[] args) {
    
    double rveSize = 0.1;
    String distributionType = "Continuous";
    double minSieveSize = 0.02;
    double maxSieveSize = 0.05;
    double fullerExp = 4.0;
    double particleFraction = 0.3;
    double distributionFactor = 0.0;
    String particleType = "SphericalParticle";
    double matrixE = 2.0E8;
    double matrixNu = 0.2;
    double particlesE = 4.0E8;
    double particlesNu = 0.3;
    
    RveFactory rveFactory = new RveFactory();
    
    PlaneRepresentativeVolumeElement planeRve = rveFactory.generateRve(rveSize, distributionType, minSieveSize, 
        maxSieveSize, fullerExp, particleFraction, distributionFactor, particleType,
        matrixE, matrixNu, particlesE, particlesNu);
    
    IMatrix constitutiveMatrix = planeRve.getConstitutiveMatrix();
    
    System.out.println(constitutiveMatrix);
    
  }
  
  public void writeMatrixOnCsvFile(IMatrix matrix) {
    //TODO
  }
  

}
