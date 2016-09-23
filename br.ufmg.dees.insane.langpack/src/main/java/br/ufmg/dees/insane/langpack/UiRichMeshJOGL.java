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
package br.ufmg.dees.insane.langpack;

import java.util.ListResourceBundle;

/**
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.meshJOGL<br>
 * Default (english) version.
 * 
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 13 jan 10
 */
public class UiRichMeshJOGL extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Commands
		
		//ElementsAttributesCommand
		{"cmdElementAtt", "There are no edges to select!"},
					
		//NodeAttributesCommand
		{"cmdNodeAtt", "There are no vertices to select!"},
		
		//VerifyDataConsistence
		{"cmdVerifyDataOk", "The data is OK!"},
		{"cmdVerifyDataProblem", "There's a problem with the data!"},

		//Dialogs
		//ChooseCombinableDialog
		{"dlgCombinableWarning", "Choose another combinable type, the chosen one is not valid!"},
		
		//CreateNewConcLoadDialog
		{"dlgCNCLTitle", "Concentrated Load"},
		{"dlgCNCLWarning", "There is already another concentrated load with this name!"},
		
		//CreateNewLineLoadDialog
		{"dlgCNLLTitle", "Line Load"},
		{"dlgCNLLWarning", "There is already another line load with this name!"},
		
		//CreateNewAreaLoadDialog
		{"dlgCNALTitle", "Area Load"},
		{"dlgCNALWarning", "There is already another area load with this name!"},		
		
		//CreateNewLoadCombinationDialog
		{"dlgCNLCTitle", "Load Combination"},
		{"dlgCNLCNewCombination", "< New Combination >"},
		{"dlgCNLCNoLoadCasesToShow", "No load cases to show!"},
		{"dlgCNLCWarning", "There is already another combination with this name!"},

		//CreateNewLoadingAndLoadCaseDialog
		{"dlgCNLATitle", "Loading & Load Case"},
		{"dlgCNLANewLoadCase", "New Load Case:"},
		{"dlgCNLANoLoadCasesToShow", "No load cases to show!"},
		{"dlgCNLAScaleFactor", "Scale Factor"},		
		{"dlgCNLAWarning", "There is already another loading / load case with this name!"},
		
		//CreateNewLoadingDialog
		{"dlgCNLWarning", "There is already another loading with this name!"},
		
		//ElementsAttibutesDialog
		{"dlgElementAttTitle", "Element Attributes"},
		{"dlgElementAttDegeneration", "Degeneration"},
		{"dlgElementAttTemperature", "Temperature Changes"},
		{"dlgElementAttReleases", "Releases"},
		{"dlgElementAttPreStrains", "Pre-strains"},
		{"dlgElementAttInitial", "Initial Equivalent Nodal Forces"},
		{"dlgElementAttChooseDegeneration", "Choose the element's degeneration:"},
		{"dlgElementAttNoDegenerationsToSelect", "No degenerations to select!"},
		{"dlgElementAttTemperaturePosition", "Temperature Position"},
		{"dlgElementAttReleaseDirection", "Release Direction"},
		{"dlgElementAttPreStrainDirection", "Pre-strain Direction"},
		{"dlgElementAttInitialEquivalentLoads", "Initial Equivalent Loads"},
		{"dlgElementAttChooseCurrentLoading", "Choose the current loading"},
		{"dlgElementAttWarning", "Some values weren't correctly typed"},
		
		//LoadCaseDialog
		{"dlgLCAddLoading", "Add Loading"},
		{"dlgLCRemoveLoading", "Remove Loading"},
		{"dlgLCNoLoadCasesToShow", "No load cases to show!"},
		{"dlgLCScaleFactor", "Scale Factor"},

		//LoadCombinationDialog
		{"dlgLCombLoadCombination", "Load Combination"},
		{"dlgLCombCombinations", "Combinations"},
		{"dlgLCombLoadCasesInUse", "Load Cases in use"},
		{"dlgLCombLoadCasesNotInUse", "Load Cases not in use"},
		{"dlgLCombNewCombination", "< New Combination >"},
		{"dlgLCombNoLoadCasesToShow", "No loads cases to show"},
		
		//LoadingElementsConcentratedDialog
		{"dlgLECTitle", "Elements Concentrated Loads"},
		{"dlgLECChooseLoading", "Choose the current Loading"},
		{"dlgLECChooseConcLoad", "Choose the current concentrated load"},
		{"dlgLECWarning", "The distances entered are invalid!"},
		
		//LoadingElementsDistributedDialog
		{"dlgLEDTitle", "Elements Line Loads"},
		{"dlgLEDChooseLoading", "Choose the current Loading"},
		{"dlgLEDChooseLineLoad", "Choose the current line load"},
		{"dlgLEDWarning", "The distances entered are invalid!"},
		{"dlgLEDWarning2", "Some values weren't correctly entered!"},

		//LoadingElementsAreaDialog
		{"dlgLEATitle", "Elements Area Loads"},
		{"dlgLEAChooseLoading", "Choose the current Loading"},
		{"dlgLEAChooseAreaLoad", "Choose the current area load"},
		{"dlgLEAWarning", "The distances entered are invalid!"},		
		
		//LoadingNodesDialog
		{"dlgLNTitle", "Nodal Loads"},
		{"dlgLNChooseLoading", "Choose the current Loading"},
		{"dlgLNWarning", "Some values weren't correctly entered!"},
		
		//LoadNameDialog
		{"dlgLNameNewLoad", "New Load"},
		
		//ModelCrossSectionList
		{"dlgMCSLTitle", "Degeneration"},
		
		//NodeAttributesDialog
		{"dlgNodeAttTitle", "Node Attributes"},
		{"dlgNodeAttRestraintDirection", "Restraint Direction"},
		{"dlgNodeAttSpringDirection", "Spring Direction"},
		{"dlgNodeAttPreDispDirection", "Pre-displacement Direction"},
		{"dlgNodeAttMassDirection", "Mass Direction"},
		{"dlgNodeAttConstraintDirection", "Constraint Direction"},
		{"dlgNodeAttAngleDirection", "Angle Direction"},
		{"dlgNodeAttWarning", "Some values weren't correctly entered!"},
		{"dlgNodeAttEnrichmentType", "Enrichment Type"},	
		
		//Commons
		{"warning", "Warning"},
		{"file", "File"},
		{"doesntExist", "doesn't exist"},
		{"errorMessage", "Error Message"},
		{"openError", "Couldn't open file!"},
		{"fileOverrided", "A model with the same name was found and overrided!"},
		{"saveAs", "Save as"},
		{"exists", "exists"},
		{"replaceFile", "Do you want to replace it?"},
		{"saveError", "Couldn't save file!"},
		{"newLoading", "New Loading:"},
		{"loading", "Loading"},
		{"loadCase", "Load Case"},
		{"noLoadingsToShow", "No loadings to show!"},
		{"modify", "Modify"},
		{"accept", "Accept"},
		{"value", "Value"},
		{"valueI", "Value (Initial)"},
		{"valueF", "Value (Final)"},
		{"new", "new"},
		{"select", "Select"},
		{"update", "Update"},
		{"remove", "Remove"},
		{"add", "Add"},		
		{"length", "Length:"},
		{"dist", "Dist:"},
		{"loadDirection", "Load Direction"},
		{"distA", "Dist (A):"},
		{"distB", "Dist (B):"},
		{"valueA", "Value (A)"},
		{"valueB", "Value (B)"},
		{"close", "Close"}

	};

}
