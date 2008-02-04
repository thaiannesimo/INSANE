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
* Class containig localized settings for package br.dees.ufmg.insane.ui.rich.learn 
* Default (english) version. 
* 
* @author Fernandez, Luiz 
* @since 06/03/2007 
*/ 
public class UiRichLearn extends ListResourceBundle { 

	/** {@inheritDoc} */
	protected Object[][] getContents() { 
		return CONTENTS; 
	} 
 
	static final Object[][] CONTENTS = { 
	 
	 
// **************************************************************************** 
// 									Menus 
// **************************************************************************** 
		 
		// Menu Edit 
		{"uiMenuEdit", "Edit"}, 
		{"uiItemUndo", "Undo"}, 
		{"uiItemRedo", "Redo"}, 
		{"uiItemCut", "Cut"}, 
		{"uiItemCopy", "Copy"}, 
		{"uiItemPaste", "Paste"}, 
		{"uiItemSelectAll", "Select All"}, 
		{"uiItemDelete", "Delete"}, 
		 
		// Menu View 
		{"uiMenuView", "View"}, 
		{"uiItemWindow", "Window"}, 
		{"uiItemZoomIn", "Zoom In"}, 
		{"uiItemZoomOut", "Zoom Out"}, 
		{"uiItemExtents", "Extents"}, 
		{"uiItemAll", "Zoom All"}, 
		{"uiItemLastZoom", "Last Zoom"}, 
		{"uiItemRedraw", "Redraw"}, 
		{"uiItemSettings", "Settings"}, 
		 
		// Menu Interactive Processor 
		{"uiMenuInteractiveProc", "Interactive"}, 
		 
		// Menu Equations 
		{"uiMenuEquations", "Equations"}, 
		{"uiItemAutoEquations", "Automatic Equations"}, 
		{"uiItemShowSelEquations", "Show Selected Equations"}, 
		{"uiItemNBNEquations", "Node by Node Equations"}, 
		 
		// Menu Displacements 
		{"uiMenuDisplacements", "Displacements"}, 
		{"uiItemMatricialShape", "Matricial Shape"}, 
		{"uiItemGetU", "Matrix U"}, 
		 
		// Menu Strain X Displacements 
		{"uiMenuStrainXDisplacements", "Strain X Displacements"}, 
		{"uiItemBMatrix", "Matrix B"}, 
		{"uiItemGetStrain", "Get Strain"}, 
		 
		// Menu Stress X Strain 
		{"uiMenuStressXStrain", "Stress X Strain"}, 
		{"uiItemCMatrix", "Matrix C"}, 
		{"uiItemGetStress", "Get Stress"}, 
		 
		// Menu Element Equilibrium 
		{"uiMenuElementEquilibrium", "Element Equilibrium"}, 
		{"uiItemElementEquilibrium", "Element Equilibrium"}, 
		{"uiItemCompleteStiffness", "Complete Stiffness"}, 
		{"uiItemReducedStiffness", "Reduced Stiffness"}, 
		{"uiItemCompleteForces", "Complete Forces"}, 
		{"uiItemReducedForces", "Reduced Forces"}, 
		{"uiItemTransformationMatrix", "Transformation Matrix"}, 
		{"uiItemLocalStiffness", "Local Stiffness Matrix"},
		
		// Menu Model Equilibrium 
		{"uiMenuModelEquilibrium", "Model Equilibrium"}, 
		{"uiItemModelEquilibrium", "Model Equilibrium"}, 
		{"uiItemModelStiffness", "Stiffness"}, 
		{"uiItemModelReducedStiffness", "Reduced Stiffness"}, 
		{"uiItemModelForces", "Forces"}, 
		{"uiItemModelReducedForces", "Reduced Forces"}, 
		{"uiItemModelNodalForces", "Nodal Forces"}, 
		{"uiItemModelReducedNodalForces", "Reduced Nodal Forces"}, 
		 
		// Menu Learn 
		{"uiLearnToolBar", "Learn"}, 
		{"uiBtnEquations", "Equations"}, 
		{"uiBtnElement", "Element"}, 
		{"uiBtnModel", "Model"}, 
		{"uiBtnSolution", "Solution"}, 
		{"uiBtnHelp", "Help"}, 
		
		// Menu Window 
		{"uiMenuWindow", "Window"}, 
		{"uiItemCascade", "Cascade"}, 
		{"uiItemTile", "Tile"}, 
		
		
// **************************************************************************** 
// 									ToolBars 
// **************************************************************************** 
 
		 
		// File ToolBar 
		{"uiFileToolBar", "File"}, 
		{"uiBtnOpen", "Open Model"}, 
		{"uiBtnSave", "Save Model"}, 
		{"uiBtnSaveAs", "Save Model As"}, 
		{"uiBtnPrint", "Print"}, 
		 
		// Edit ToolBar 
		{"uiEditToolBar", "Edit"}, 
		{"uiBtnUndo", "Undo"}, 
		{"uiBtnRedo", "Redo"}, 
		{"uiBtnCut", "Cut"}, 
		{"uiBtnCopy", "Copy"}, 
		{"uiBtnPaste", "Paste"}, 
		{"uiBtnDelete", "Delete"}, 
		 
		// Zoom ToolBar 
		{"uiZoomToolBar", "Zoom"}, 
		{"uiBtnZoom", "Zoom Window"}, 
		{"uiBtnZoomIn", "Zoom In"}, 
		{"uiBtnZoomOut", "Zoom Out"}, 
		{"uiBtnZoomAll", "Zoom All"}, 
		{"uiBtnFit", "Zoom Extents"}, 
		{"uiBtnZoomPrevious", "Zoom Last"}, 
		{"uiBtnRedraw", "Redraw All"}, 
		 

// ****************************************************************************
//       						Commands
// ****************************************************************************
		
		
		// Equations Commands
		{"uiCmdAutomaticEquations", "Equations automatic numbered."},
		{"uiCmdShowSelectedEquations", "Select the equations to be shown and [ right button ] to execute."},
		{"uiCmdNodeByNodeEquations", "Select the equations to be numbered and [ right button ] to execute."},
		
		// Displacements Commands
		{"uiCmdMatricialShape", "Select the element to display it's matricial shape and [ right button ] to execute."},


// ****************************************************************************
//								Buttons
// ****************************************************************************


		{"btnOk", "Ok"},
		{"btnCancel", "Cancel"},	
		{"btnApply", "Apply"},
		{"btnAdd", "Adicionar"},
		
			
// ****************************************************************************
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoPointsOnSelectedElements", "There where no points on any selected elements."},
		{"uiMsgNoSelectedElements", "There are no selected elements."},
		{"uiMsgNoSelectedNodes", "There are no selected nodes."},
		{"uiMsgCommand", "Command: "},
			
		{"uiMsgEquation", "Equation"},
		{"uiMsgOfTheElement", "of the element"},
		{"uiMsgStiffnessMatrix", "Stiffness Matrix"},
		{"uiMsgForcesVector", "Forces Vector"},
		{"uiMsgDisplacementsVector", "Displacements Vector"},
		{"uiMsgModel", "Model"},
		{"uiMsgError", "It's not possible to display this matrix.\nTry to generate report."}, 
		{"uiMsgElement", "Element"},
		{"uiMsgNode", "Node"},
		{"uiMsgGauss", "Gauss"},
		{"uiMsgPoint", "Point"},	
		
		{"uiMsg1Report", "To generate the report the problem must be solved first."},
		{"uiMsg2Report", "Do you want to solve it anyway?"},
		{"uiTitleReport", "Report Warning!!!"},
		
		{"uiMsgProcessing", "Processing... please wait."},
		{"uiMsgSolution1", "It took "},
		{"uiMsgSolution2", " milliseconds to process."},
				
// ****************************************************************************
//								Dialogs
// ****************************************************************************
		
		// Open Learn Dialog
		{"uiMsgOpenLearn", "INSANE-Learn Warning!"},
		{"uiMsg1OpenLearn", "INSANE-Learn was designed to solve only Steady State problems."},
		{"uiMsg2OpenLearn", "This is a "},
		{"uiMsg3OpenLearn", " problem."},
		{"uiMsg4OpenLearn", "Would you like to continue anyway?"},

		{"uiBMatrixDialog", "B Matrix"},
		{"uiDMatrixDialog", "D Matrix"},
		{"uiStrainDialog", "\u03B5 = B * d"},
		{"uiStressDialog", "\u03c3 = D * B * d"},
		{"uiUDialog", "U = N * d "},
		{"uiElementCompleteForcesDialog", "Complete Total Forces Vector"},
		{"uiElementCompleteNodalForcesDialog", "Complete Nodal Forces Vector"},
		{"uiElementCompleteEquivalentNodalForcesDialog", "Complete Nodal Equivalent Forces Vector"},
		{"uiElementCompleteStiffnessDialog", "Element Complete Stiffness"},
		{"uiElementEquilibriumDialog", "p = k * d - fe"},
		{"uiElementReducedForcesDialog", "Reduced Forces Vector"},
		{"uiElementReducedNodalForcesDialog", "Reduced Nodal Forces Vector"},
		{"uiElementReducedEquivalentNodalForcesDialog", "Reduced Nodal Equivalent Forces Vector"},
		{"uiElementReducedStiffnessDialog", "Element Reduced Stiffness Matrix"},
		{"uiFrameElementLocalStiffnessDialog", "Element Local Stiffness"},
		{"uiFrameElementTransformationMatrixDialog", "Element Transformation Matrix"},
		{"uiMatricialShapeDialog", "Matricial Shape"},
		{"uiModelCompleteForcesDialog", "Model Complete Forces Vector"},
		{"uiErrorDialog", "Out Of Memory Error"},
		{"uiModelCompleteStiffnessDialog", "Model Complete Stiffness Matrix"},
		{"uiModelReducedForcesDialog", "Model Reduced Forces Vector"},
		{"uiModelCompleteNodalForcesDialog", "Model Complete Nodal Forces Vector"},
		{"uiModelEquilibriumDialog", "p = k * d - fe"},
		{"uiModelReducedNodalForcesDialog", "Model Reduced Nodal Forces Vector"},
		{"uiModelReducedStiffnessDialog", "Model Reduced Stiffness Matrix"},
		
		{"uiElementMassMatrixDialog", "Mass Matrix"},
		{"uiElementDampingMatrixDialog", "Damping Matrix"},
		

		//Settings Dialog
		{"uiComposersSettingsDialog", "View"},
		{"uiGridSettingsDialog", "Grid"},
		{"uiNodesSettingsDialog", "Nodes"},
		{"uiGaussSettingsDialog", "Gauss"},
		{"uiPointsSettingsDialog", "Points"},
		{"uiElementsSettingsDialog", "Elements"},
		{"uiEquationsSettingsDialog", "Equations"},
		{"uiNodalLoadSettingsDialog", "Nodal Load"},
		{"uiElementLoadSettingsDialog", "Element Load"},
		
		//Composers Settings Panel
		{"uiNodesComposersSettings", "View Nodes (On)"},
		{"uiGaussComposersSettings", "View Gauss (On)"},
		{"uiPointsComposersSettings", "View Points (On)"},
		{"uiElementsComposersSettings", "View Elements (On)"},
		{"uiEquationsComposersSettings", "View Equations (On)"},
		{"uiRestraintsComposersSettings", "View Restraints (On)"},
		{"uiAxisComposersSettings", "View Axis XYZ (On)"},
		{"uiNodalLoadsComposersSettings", "View Nodal Loads (On)"},
		{"uiElementLoadsComposersSettings", "View Element Loads (On)"},

		//Label Settings Panel
		{"uilabelLabelSettings", "Label"},
		{"uiFontLabelSettings", "Font"},
		{"uiSizeLabelSettings", "Size"},
		{"uiPlainLabelSettings", "Plain"},
		{"uiBoldLabelSettings", "Bold"},
		{"uiItalicLabelSettings", "Italic"},
		{"uiLabelOnLabelSettings", "Label On"},
		{"uiColorLabelSettings", "Colos"},
		{"uiChooseLabelColorLabelSettings", "Choose Label's Color"},
		
		//Equations Settings Panel
		{"uiRxColorEquationsSettings", "Choose Rx Color"},
		{"uiRyColorEquationsSettings", "Choose Ry Color"},
		{"uiRzColorEquationsSettings", "Choose Rz Color"},
		{"uiMxColorEquationsSettings", "Choose Mx Color"},
		{"uiMyColorEquationsSettings", "Choose My Color"},
		{"uiMzColorEquationsSettings", "Choose Mz Color"},
		
		//Element Load Panel
		{"uiElementLoadSettings", "Load"},
		{"uiAreaElementLoadSettings", "Area"},
		{"uiLineElementLoadSettings", "Line"},
		{"uiVolumeElementLoadSettings", "Volume"},
		{"uiPointElementLoadSettings", "Point"},
		{"uiAreaColorSettings", "Choose Area Load Color"},
		{"uiLineColorSettings", "Choose Line Load Color"},
		{"uiVolumeColorSettings", "Choose Volume Load Color"},
		{"uiPointColorSettings", "Choose Point Load Color"},
		
		//Add New Point
		{"uiNewPoint", "New"},
		{"uiLastCoordPoint", "Last Coord.: "},
		{"uiPoint", "Point"},
		{"uiValidPoint", "Enter a valid coordinate."},
		
		//Report Dialog
		{"uiDialogReport", "Report Dialog"},
		{"uiHideReport", "Hide"},
		{"uiShowReport", "Show"},
		{"uiReport", "Report"},
		{"uiNodeEquationsReport", "Node Equations"},
		{"uiDisplacementsReport", "Displacements"},
		{"uiStrainReport", "Strain"},
		{"uiStressReport", "Stress"},
		{"uiShapeFunctionsReport", "Shape Function"},
		{"uiDerivedShapeFunctionsReport", "Derived Shape Function"},
		{"uiConstitutiveReport", "Constitutive Matrix"},
		{"uiNodalLoadsReport", "Nodal Loads"},
		{"uiEquivalentNodalLoadsReport", "Equivalent Nodal Loads"},
		{"uiTotalNodalLoadReport", "Total Nodal Loads"},
		{"uiTransformationReport", "Transformation Matrix"},
		{"uiLocalStiffnessReport", "Local Stiffness Matrix"},
		{"uiElementStiffnessReport", "Stiffness Matrix"},
		{"uiElementEquilibriumReport", "Element Equilibrium"},
		{"uiModelReport", "Model"},
		{"uiModelStiffnessReport", "Model Stiffness Matrix"},
		{"uiModelEquilibriumReport", "Model Equilibrium"},
	};
	
}
