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

import br.ufmg.dees.insane.model.mesostructuremodel.MesoModelTags;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;



public class HomogenizationProcessManager {

  private static File csvFile;
  private static String csvPath = System.getProperty("user.home") + File.separator + "homogenization-results";
  static final String NEW_LINE_SEPARATOR = "\n";
  static final String COMMA_DELIMITER = ",";

  /** Main method.
   * @param args -.
   * @throws Exception -. 
   */
  public static void main(String[] args) throws Exception {

    long startTime = System.currentTimeMillis();

    double[] rveSize = {120};


    String distributionType = MesoModelTags.CONTINUOUS;

    /*About the mappingType:
     * Transfinite1: Q4 elements mesh, with 1 integration point per element
     * Transfinite2: Q4 elements mesh, with 4 integration points per element
     * Random1: T3 elements mesh, with 1 integration point per element
     * Random2: T3 elements mesh, with 3 integration points per element
     *
     */
    String mappingType = "Transfinite2";
    
    String heterogeneityTreatment= "multiPhase";

    boolean evaluateMeshTypes = true;

    double[] elementSize = {10, 8, 6, 4, 2, 1, 0.5,
                            10, 8, 6, 4, 2, 1};
    /*
     * Complete ABNT sieve series:
     * 75.0, 63.0, 50.0, 37.5, 31.5, 25.0, 19.0, 12.5, 9.5, 6.3,
     * 4.75, 2.36, 1.18, 0.60, 0.30, 0.15
     */
     double minSieveSize = 6.3;
     double maxSieveSize = 19.0;

     double fullerExp = 0.5;
     double particleFraction = 0.2;

     double distributionFactor = 0.2;
     String particleType = MesoModelTags.SPHERICAL;

     double matrixE = 32000.0;
     double matrixNu = 0.2;

     double particlesE = 100000.0;
     double particlesNu = 0.2;

     for (int i = 0; i < rveSize.length; i++) {
       for (int j = 0; j < elementSize.length; j++) {

         if (evaluateMeshTypes == true) {

           if (j == 0 || j ==1 || j == 2 || j == 3 || j == 4 || j == 5 || j == 6) {
             mappingType = "Transfinite2";
           }

           else if (j == 7 || j == 8 || j == 9 || j == 10 || j == 11 || j == 12) {
             mappingType = "Random1";
           }
         }

         boolean generateParticles = true;

         if (j != 0) {
           generateParticles = false;
         } 


         PlaneRepresentativeVolumeElement planeRve = RveFactory.generateRve(rveSize[i], distributionType, mappingType, heterogeneityTreatment, minSieveSize, 
             maxSieveSize, elementSize[j], fullerExp, particleFraction, distributionFactor, particleType,
             matrixE, matrixNu, particlesE, particlesNu, generateParticles);

         IMatrix constitutiveMatrix = planeRve.getConstitutiveMatrix();

         System.out.println(constitutiveMatrix);

         HomogenizationProcessManager.writeMatrixOnCsvFile(constitutiveMatrix, rveSize[i], elementSize[j], mappingType, planeRve.getConstitutiveMatrixLabels());
       }
     }
     long endTime = System.currentTimeMillis();

     System.out.println("TOTAL RUNNING TIME " + (endTime - startTime) + " ms");
  }


  /** Method to write the Constitutive Matrix on a CSV File.
   */
  public static void writeMatrixOnCsvFile(IMatrix matrix,double rveSize, double elementSize, String mappingType, ArrayList<String> constitutiveMatrixLabels) {
    FileWriter fileWriter;

    //Check if the CSV file has already been created. If not, create one
    if (HomogenizationProcessManager.csvFile == null) {
      //TODO set the path
      HomogenizationProcessManager.csvFile = new File(HomogenizationProcessManager.csvPath + File.separator + "results.csv");

      try {

        //Initialization of the file writer
        fileWriter = new FileWriter(HomogenizationProcessManager.csvFile);

        //Setting the header of the file
        String header = "";
        header += "RVE size" + HomogenizationProcessManager.COMMA_DELIMITER;
        header += "Element size" + HomogenizationProcessManager.COMMA_DELIMITER;
        header += "Mesh Type" + HomogenizationProcessManager.COMMA_DELIMITER;
        //				header += "U0" + HomogenizationProcessManager.COMMA_DELIMITER;
        ListIterator<String> labels = constitutiveMatrixLabels.listIterator();

        while (labels.hasNext()) {
          header += labels.next() + HomogenizationProcessManager.COMMA_DELIMITER;
        }
        header += HomogenizationProcessManager.NEW_LINE_SEPARATOR;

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
      fileWriter = new FileWriter(HomogenizationProcessManager.csvFile, true);

      //Appending the RVE size
      fileWriter.append(String.valueOf(fmt.format(rveSize)));
      fileWriter.append(HomogenizationProcessManager.COMMA_DELIMITER);
      //Appending the element size
      fileWriter.append(String.valueOf(fmt.format(elementSize)));
      fileWriter.append(HomogenizationProcessManager.COMMA_DELIMITER);
      //Appending the mesh type
      fileWriter.append(mappingType);
      fileWriter.append(HomogenizationProcessManager.COMMA_DELIMITER);

      for (int i = 0; i < matrix.getNumRow(); i++) {
        for (int j = 0; j < matrix.getNumCol(); j++) {
          fileWriter.append(String.valueOf(fmt.format(matrix.getElement(i, j))));
          fileWriter.append(HomogenizationProcessManager.COMMA_DELIMITER);
        }
      }

      //TODO adjust the new line separator
      fileWriter.append(HomogenizationProcessManager.NEW_LINE_SEPARATOR);

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }



  } //End of writeMatrixOnCsvFile()


}
