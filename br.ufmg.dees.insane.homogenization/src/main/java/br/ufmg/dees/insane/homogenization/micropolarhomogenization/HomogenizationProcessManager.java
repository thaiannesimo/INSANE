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

import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class HomogenizationProcessManager {
  
  private File csvFile;
  private String csvPath = System.getProperty("user.home");;
  final String NEW_LINE_SEPARATOR = "\n";
  final String COMMA_DELIMITER = ",";
  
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
  
  public void writeMatrixOnCsvFile(IMatrix matrix, int rveSize, ArrayList<String> constitutiveMatrixLabels) {
    FileWriter fileWriter;
    
    //Check if the csv file has already been created. If not, create one
    if (this.csvFile == null) {
      //TODO set the path
      this.csvFile = new File(this.csvPath + File.separator + "results.csv");

      try {

        //Initialization of the file writer
        fileWriter = new FileWriter(this.csvFile);

        //Setting the header of the file
        String header = "";
        header += "RVE size" + this.COMMA_DELIMITER;
        ListIterator<String> labels = constitutiveMatrixLabels.listIterator();
        String label;
        while (labels.hasNext()) {
          header += labels.next() + this.COMMA_DELIMITER;
        }
        header += this.NEW_LINE_SEPARATOR;

        //Append the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
    } //End of existence check
    
    try {

      DecimalFormat fmt = new DecimalFormat();
      DecimalFormatSymbols fsym = new DecimalFormatSymbols();
      fsym.setDecimalSeparator('.');
      fmt.setDecimalFormatSymbols(fsym);
      fmt.applyPattern("0.00000000000000E00");

      //Setting the file writer 
      fileWriter = new FileWriter(this.csvFile, true);
      
      //Appending the RVE size
      fileWriter.append(String.valueOf(fmt.format(rveSize)));
      fileWriter.append(this.COMMA_DELIMITER);
      for (int i = 0; i < matrix.getNumRow(); i++) {
        for (int j = 0; j < matrix.getNumCol() - 1; j++) {
          fileWriter.append(String.valueOf(fmt.format(matrix.getElement(i, j))));
          fileWriter.append(this.COMMA_DELIMITER);
        }
      }

      //TODO adjust the new line separator
      fileWriter.append(this.NEW_LINE_SEPARATOR);

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }
    
    
    
  }//End of writeMatrixOnCsvFile()
  

}
