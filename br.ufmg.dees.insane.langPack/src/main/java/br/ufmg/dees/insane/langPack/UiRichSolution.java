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
package br.ufmg.dees.insane.langPack;

import java.util.ListResourceBundle;

/**
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.full<br>
 * Default (english) version.
 * 
 * @author Flavio Fonseca
 * @since April 2008
 */
public class UiRichSolution extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here

		//General messages
		{"gmException", "An exception occurred during model analysis."},
		{"gmFile", "File"},
		{"gmDoesntExist", "doesn't exist."},
		{"gmError", "Error"},
		{"gmErrorOpen", "Couldn't open file."},
		{"gmThreadError", "Thread error"},
		
		// Solver interface
		{"siSolverTitle", "INSANE SOLVER"},
		{"siLoad", "Load"},
		{"siLoadFile", "Load File"},
		{"siSave", "Save"},
		{"siSaveTo", "Save To"},
		{"siSetFile", "Set File"},
		{"siSetPersistence", "Set Persistence"},
		{"siBinary", "as Binary Object"},
		{"siXML", "XML persistence"},
		{"siSolve", "Solve"},
		{"siClose", "Close"},
		{"siStartSolve", "Start solve."},
		{"siSolvedIn", "Solved in"},
		{"siSeconds", "seconds."},
		{"siEndSolve", "End solve."},
		{"siMustSetFile", "You must set a file!"},
		
		//Step Writer
		{"swConsoleWriter", "Console Writer"},
		{"swConsole", "Console"},
		{"swStepWriter", "Insane Console Step Writer"},
		{"swStaticEqPath", "Static Equilibrium Path"},
		{"swSuccessSaved", "successfully saved."},
		{"swStep", "STEP"},
		{"swLoadFactor", "LOAD FACTOR"},
		{"swIteration", "ITERATION"},
		{"swError", "ERROR"},
		{"swConvergence", "CONVERGENCE"},
		{"swDynamicEqPath", "Dynamic Equilibrium Path"},
		{"swNonLinearDynamicEqPath", "Non-Linear Dynamic Equilibrium Path"},
		{"swLoadComb", "Load Combination"},
		{"swNo", "N\u00ba"},
		{"swModalVibration", "Modal Vibration"},
		{"swSolvingFor", "Solving for"},
		{"swVibrationModes", "vibration modes."},
		{"swSteadyState", "Steady State"},
		
		//Menu Solution
		{"uiMenuSolution", "Solution"},
		{"uiOpenLearn", "Open Learn"},
		{"uiLoadSolver", "Load Solver"},
				
		// END OF LOCALIZED KEY/VALUE PAIRS
	};

}
