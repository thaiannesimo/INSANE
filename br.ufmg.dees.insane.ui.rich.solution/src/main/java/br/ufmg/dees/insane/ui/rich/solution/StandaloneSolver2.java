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

package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.RandomDegenerationModel;
import br.ufmg.dees.insane.model.mesostructuremodel.RandomParticleDistributionModel;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.Particle;
import br.ufmg.dees.insane.model.mesostructuremodel.particles.SphericalParticle;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.Iterator;
import java.util.StringTokenizer;

/**
 * This class is a stand-alone solver (don't use the Graphical User Interface)
 * which can perform multiple runs at once, i.e., go through a bunch of input
 * files stored in a given directory and solve all of them, without the need of
 * the user to explicitly choose the files one-by-one.
 * 
 * @author Humberto Monteiro
 *
 */
public class StandaloneSolver2 {

  // --------------------------------------------------------------------------------

  /**
   * Root directory where Insane simulations are stored. CHOOSE YOUR ROOT INSANE
   * DIRECTORY. FOR CONVENIENCE AND GENERALIZATION THE FOLLOWING DIRECTORY IS
   * SET.
   */
  // public static final String ROOT_PATH = System.getProperty("user.home") +
  // File.separator + "InsaneSimulations" + File.separator +
  // "TesteSimplificado";
  public static final String ROOT_PATH = System.getProperty("user.home") + File.separator + "InsaneSimulations";

  /**
   * Directory in which the models are stored. CHOOSE WHERE YOUR INPUT FILES
   * ARE, CHANGING THE FOLLOWING STRING.
   */
  public static final String SUB_PATH = File.separator + "";

  // --------------------------------------------------------------------------------

  /**
   * A stand-alone solver (don't use the User Interface) for multiple runs. *
   */
  public static void main(String[] args) {

    System.out.println("START!");
    long startTime = System.currentTimeMillis();

    // Getting input file
    File dir = new File(ROOT_PATH + SUB_PATH);
    // File dir = new File("/PastaLocal/Humberto/InsaneSimulations");

    if (dir.isDirectory()) {
      File[] files = getInputFiles(dir);

      for (int i = 0; i < files.length; i++) {
        File file = files[i];

        if (file.isFile()) {
          System.out.println("\n--------------------------------------------------");
          System.out.println("\nStart MODEL No_" + (i + 1) + ": " + file.getName());
          long startTimeRun = System.currentTimeMillis();

          // Setting file to persistence
          PersistenceAsXml p = new PersistenceAsXml();
          p.setPath(dir.getAbsolutePath());
          p.setSubPath(file.getName().replace(".xml", ""));
          p.setFileName(file.getName().replace(".xml", ""));

          // Filling Insane from file
          System.out.println("\nFilling INSANE from file...");
          try {
            p.fillInsaneFromFile(file.getPath());
          } catch (Exception e) {
            e.printStackTrace();
          }

          // Solving
          try {
            Assembler a = Assembler.AssemblerFactory.createInstance(p.getModel(), p.getSolution().getSolverType(), p.getSolution().getClass().getSimpleName());
           // Assembler a = null;
            
          /*  
            if (p.getModel() instanceof FemModel
                || ((RandomParticleDistributionModel) p.getModel()).getNumericalModel() instanceof FemModel) {
              if (p.getSolution().getSolverType() == 9) {
                a = new FemAssemblerSkyline();
              } else if (p.getSolution().getSolverType() == 100) {
                a = new FemAssemblerFlameMatrix();
              } else if (p.getSolution().getSolverType() == 200) {
                a = new FemAssemblerSparse();
              } else {
                a = new FemAssembler();
              }
            }*/

            // Initializing persistence; conversation between assembler, model
            // and solution
            p.setId("Main");
            p.init();

            if (p.getModel() instanceof RandomParticleDistributionModel) {
              ((RandomParticleDistributionModel) p.getModel()).initDataManager();
              // ((RandomParticleDistributionModel)
              // p.getModel()).setupNumericalModel();
              ((RandomParticleDistributionModel) p.getModel()).mirror();
              a.setModel(((RandomParticleDistributionModel) p.getModel()).getNumericalModel());
              ((RandomParticleDistributionModel) p.getModel()).getNumericalModel().addObserver(p);

            } else { // original
              a.setModel(p.getModel());
              p.getModel().addObserver(p);
            }

            p.getSolution().setAssembler(a);

            // chamar setuper aqui (após o
            // setAssembler->assembler.init->model.init->elem.init (cria
            // degenearacoes)
            // Setting up the numerical model
            // RandomParticleDistributionModel
            if (p.getModel() instanceof RandomParticleDistributionModel) {
              System.out.println("\nSetuping numerical model with particles info...");
              // testParticleListFixed(p, dir);

              ((RandomParticleDistributionModel) p.getModel()).setUpNumericalModel();
              // printParticlesListInFile(dir, file.getName().replace(".xml",
              // ""), p);
              a.numberEquations(); // !!! THIS NEED TO BE DONE, BECAUSE THE NEW
                                   // MESH DO HASN'T BEEN NUMBERED !!! - HM

            }

            if (p.getModel() instanceof RandomDegenerationModel) {
              ((RandomDegenerationModel) p.getModel()).setUp();
            }

            // Setting loads
            System.out.println("\nSetting loads...");
            // Iterator<LoadCombination> it =
            // p.getModel().getLoadCombinationsList().iterator();
            Iterator<LoadCombination> it = ((RandomParticleDistributionModel) p.getModel()).getLoadCombinationsList()
                .iterator();
            while (it.hasNext()) {
              LoadCombination loadCombination = it.next();
              p.getSolution().setLoadCombination(loadCombination);
            }

            // Executing solution
            System.out.println("\nSolving...");
            try {
              p.getSolution().execute();
            } catch (Exception e) {
              e.printStackTrace();
            }
            long endTimeRun = System.currentTimeMillis();
            System.out.println("\nEnd Run No_" + (i + 1) + ": " + (endTimeRun - startTimeRun) + " ms");

          } catch (Exception e) {
            e.printStackTrace();
          }

          long endTime = System.currentTimeMillis();
          System.out.println("\nDONE! " + (endTime - startTime) + " ms");

        } // end if isFile

      } // end for Files

    } // end isDirectory

  } // end main

  /**
   * Gets all the .xml files inside a given directory.
   * 
   * @param dir A directory.
   * @return An array of .xml files inside dir.
   */
  public static File[] getInputFiles(File dir) {
    return dir.listFiles(new FilenameFilter() {
      @Override
      public boolean accept(File dir, String name) {
        
        return name.toLowerCase().endsWith(".xml");
      }
    });
  }

  /**
   * Gets all the .m files inside a given directory.
   * 
   * @param dir A directory.
   * @return An array of .xml files inside dir.
   */
  public static File[] getMatlabFiles(File dir) {
    return dir.listFiles(new FilenameFilter() {
      @Override
      public boolean accept(File dir, String name) {
        return name.toLowerCase().endsWith(".m");
      }
    });
  }

  /**
   * Create a .m file to be used to plot the particle distribution in
   * MATLAB/OCTAVE.
   * 
   * @param dir The root directory of the Insane input file.
   * @param name The Insane input file name.
   * @param p The Persistence.
   */
  public static void printParticlesListInFile(File dir, String name, PersistenceAsXml p) {

    try {
      File outFile = new File(dir + File.separator + name + "_PARTICLES" + ".m");

      // If file doesn't exists, then create it
      if (!outFile.exists()) {
        outFile.createNewFile();
      }
      // Writing output file
      FileWriter fw = new FileWriter(outFile.getAbsoluteFile(), true);
      BufferedWriter bw = new BufferedWriter(fw);
      String print = ((ParticleDataManager) p.getDataManager()).getPlaceProcessSummary();
      bw.write(print);
      System.out.println("\nParticles list printed in " + outFile.getPath());

      bw.close();

    } catch (IOException e) {
      System.out.println("Error printing particles list");
      e.printStackTrace();
    }

  }

  /**
   * Method to use a prescribed particle distribution already made in a matlab sort of file.
   * @param p the persistence current
   * @param dir the file that should be read.
   * @throws IOException
   */
  public static void testParticleListFixed(PersistenceAsXml p, File dir) throws IOException {
    ((ParticleDataManager) p.getDataManager()).getParticleList().clear();
    File[] fileM = getMatlabFiles(dir);
    FileReader re;
    try {
      re = new FileReader(fileM[0]);
      BufferedReader bf = new BufferedReader(re);
      String line = null;
      line = bf.readLine();
      boolean stop = false;
      while (!line.isEmpty() && stop == false) {
        line = bf.readLine();
        if (line.contains("p=[")) {
          while (!line.contains("]")) {
            line = bf.readLine();
            StringTokenizer stk = new StringTokenizer(line);
            double coordx = Double.parseDouble(stk.nextToken());
            double coordY = Double.parseDouble(stk.nextToken());
            double radio;
            String aux = stk.nextToken();
            if (aux.contains("];")) {
              StringTokenizer stk2 = new StringTokenizer(aux, "]");

              radio = Double.parseDouble(stk2.nextToken());
              stop = true;
            } else {
              radio = Double.parseDouble(aux);
            }

            ((ParticleDataManager) p.getDataManager()).getParticleList()
                .add(new SphericalParticle(new IPoint3d(coordx, coordY, 0), radio));
            System.out.println(" trocou particulas ");
          }
        }
      }

    } catch (FileNotFoundException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

  }

} // end class
