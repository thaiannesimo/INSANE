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

package br.ufmg.dees.insane.ui.rich.solution.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.full<br>
 * Default (English) version.
 * 
 * @author Flavio Fonseca
 * @since April 2008
 */
public class UiRichSolution extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      // General messages
      { "gmException", "An exception occurred during model analysis." },
      { "gmFile", "File" },
      { "gmDoesntExist", "doesn't exist." },
      { "gmError", "Error" },
      { "gmErrorOpen", "Couldn't open file." },
      { "gmThreadError", "Thread error" },

      // Solver interface
      { "siSolverTitle", "INSANE SOLVER" },
      { "siLoad", "Load" },
      { "siLoadFile", "Load file" },
      { "siSave", "Save" },
      { "siSaveTo", "Save to" },
      { "siSetFile", "Set file" },
      { "siSetPersistence", "Set persistence" },
      { "siBinary", "as binary object" },
      { "siXML", "XML persistence" },
      { "siSolve", "Solve" },
      { "siClose", "Close" },
      { "siStartSolve", "Start solve." },
      { "siSolvedIn", "Solved in" },
      { "siSeconds", "seconds." },
      { "siEndSolve", "End solve." },
      { "siMustSetFile", "You must set a file!" },

      // Step Writer
      { "swConsoleWriter", "Console writer" },
      { "swConsole", "Console" },
      { "swStepWriter", "Insane console step writer" },
      { "swStaticEqPath", "Static equilibrium path" },
      { "swSuccessSaved", "successfully saved." },
      { "swStep", "STEP" },
      { "swLoadFactor", "LOAD FACTOR" },
      { "swIteration", "ITERATION" },
      { "swError", "ERROR" },
      { "swConvergence", "CONVERGENCE" },
      { "swDynamicEqPath", "Dynamic equilibrium path" },
      { "swNonLinearDynamicEqPath", "Non-linear dynamic equilibrium path" },
      { "swLoadComb", "Load combination" },
      { "swNo", "Node" },
      { "swModalVibration", "Modal vibration" },
      { "swSolvingFor", "Solving for" },
      { "swVibrationModes", "vibration modes." },
      { "swSteadyState", "Steady state" },

      // Menu Solution
      { "uiMenuSolution", "Solution" },
      { "uiOpenLearn", "Open learn" },
      { "uiLoadSolver", "Load solver" },

      // END OF LOCALIZED KEY/VALUE PAIRS
  };

}
