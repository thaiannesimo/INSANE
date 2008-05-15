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
// 								Menus // ToolBars
// **************************************************************************** 
		 
		// Menu Zoom 
		{"uiMenuView", "View"}, 
		{"uiItemWindow", "Window"}, 
		{"uiItemZoomIn", "Zoom In"}, 
		{"uiItemZoomOut", "Zoom Out"}, 
		{"uiItemExtents", "Extents"}, 
		{"uiItemAll", "Zoom All"}, 
		{"uiItemLastZoom", "Last Zoom"}, 
		{"uiItemRedraw", "Redraw"}, 
		{"uiItemSettings", "Settings"}, 
		 
		// Menu Select
		{"uiMenuSelection", "Select"}, 
		{"uiItemSelByWindow", "By Window"}, 
		{"uiItemSelAllNodes", "All Nodes"}, 
		{"uiItemSelAllInternalPoints", "All Internal Points"}, 
		{"uiItemSelAllElements", "All Elements"}, 
		{"uiItemSelAll", "Select All"}, 
		{"uiItemRemoveSel", "Deselect all"}, 
		 
		// Menu Interactive Processor 
		{"uiMenuInteractiveProc", "Interactive"}, 
		{"uiItemSolution", "Solution"}, 
		{"uiItemReport", "Report"}, 
		 
		// Menu Equations 
		{"uiMenuEquations", "Equations"}, 
		{"uiItemAutoEquations", "Automatic Equations"}, 
		{"uiItemNBNEquations", "Node by Node Equations"}, 
		 
		// Menu Elements 
		{"uiMenuElements", "Elements"}, 
		{"uiItemMatricialShape", "Shape Function"}, 
		{"uiItemGetU", "Displacement"}, 
		{"uiItemBMatrix", "Derived Shape Function"}, 
		{"uiItemGetStrain", "Strain"}, 
		{"uiItemCMatrix", "Constitutive Matrix"}, 
		{"uiItemGetStress", "Stress"}, 
		{"uiItemCompleteStiffness", "Complete Stiffness"}, 
		{"uiItemReducedStiffness", "Reduced Stiffness"}, 
		{"uiItemCompleteEquivalentNodalForces", "Complete Equivalent Nodal Forces"}, 
		{"uiItemReducedEquivalentNodalForces", "Reduced Equivalent Nodal Forces"}, 
		{"uiItemCompleteNodalForces", "Complete Nodal Forces"}, 
		{"uiItemReducedNodalForces", "Reduced Nodal Forces"}, 
		{"uiItemElementEquilibrium", "Element Equilibrium"}, 
		
		{"uiItemTransformationMatrix", "Transformation Matrix"}, 
		{"uiItemLocalCompleteEquivalentNodalForces", "Local Equivalent Nodal Forces"}, 
		{"uiItemLocalCompleteNodalForces", "Local Nodal Forces"}, 
		{"uiItemLocalDisplacements", "Local Displacements"}, 
		{"uiItemLocalStiffness", "Local Stiffness"},
		{"uiItemLocalEquilibrium", "Local Element Equilibrium"}, 
		
		// Menu Model 
		{"uiMenuModel", "Model"}, 
		{"uiItemModelStiffness", "Complete Stiffness"}, 
		{"uiItemModelReducedStiffness", "Reduced Stiffness"}, 
		{"uiItemModelEquivalentNodalForces", "Complete Equivalent Nodal Forces"}, 
		{"uiItemModelEquivalentNodalReducedForces", "Reduced Equivalent Nodal Forces"}, 
		{"uiItemModelNodalForces", "Complete Nodal Forces"}, 
		{"uiItemModelReducedNodalForces", "Reduced Nodal Forces"}, 
		{"uiItemModelEquilibriumFull", "Model Equilibrium (K*d = P - Fe)"}, 
		{"uiItemModelEquilibriumRed", "Model Equilibrium (Kred*d = Pred - Fe-red)"}, 
		{"uiItemModelEquilibrium", "Model Equilibrium (P = K*d - Fe)"}, 
		 
		// Menu Window 
		{"uiMenuWindow", "Window"}, 
		{"uiItemCascade", "Cascade"}, 
		{"uiItemTile", "Tile"}, 
		 
		// ToolBar File
		{"uiBtnOpen", "Open Model"}, 
		{"uiBtnSave", "Save Model"}, 
		{"uiBtnSaveAs", "Save Model As..."}, 
		{"uiBtnUndo", "Undo"}, 
		{"uiBtnRedo", "Redo"}, 
		{"uiBtnSetting", "Settings"}, 
		 
		// ToolBar Learn 
		{"uiBtnHelp", "Help"}, 
		
		// ToolBar Natural Coords 
		{"uiBtnNaturalCoords", "Natural Coordinates"}, 
		
		// ToolBar Points
		{"uiBtnAddPoint", "Add Point"}, 
		{"uiBtnAddBarPoint", "Add Point to a Bar"},
		{"uiBtnRemovePoint", "Remove Point"}, 
		
		// ToolBar Select
		{"uiBtnSelPoints", "Select Point"}, 
		{"uiBtnSelElements", "Select Elements"}, 
		
		// ToolBar Load Combination
		{"uiBtnLoadCombination", "Load Combination"}, 
		
		// ToolBar Zoom
		{"uiBtnZoom", "Zoom Window"}, 
		{"uiBtnZoomIn", "Zoom In"}, 
		{"uiBtnZoomOut", "Zoom Out"}, 
		{"uiBtnZoomAll", "Zoom All"}, 
		{"uiBtnFit", "Zoom Extents"}, 
		{"uiBtnZoomPrevious", "Zoom Last"}, 
		{"uiBtnRedraw", "Redraw All"}, 
		 
		// ToolBar Projection
		{"uiProjectionXY", "Projection in XY plane"},
		{"uiProjectionYZ", "Projection in YZ plane"},
		{"uiProjectionXZ", "Projection in XZ plane"},
		{"uiIsometricSEView", "SE Perspective"},
		{"uiIsometricSWView", "SW Perspective"},
		{"uiAngIncr", "Angle increment"},
		{"uiRotateinXaxis", "Rotate in X axis"},
		{"uiRotateinYaxis", "Rotate in Y axis"},
		{"uiRotateinZaxis", "Rotate in Z axis"},
		
		// ToolBar View
		{"uiPan", "Pan"},
		{"uiScale", "Scale"},
		{"uiRotatePlaneXY", "Rotate in Plane XY"},
		{"uiRotate", "Rotate"},
		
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
		{"btnAdd", "Add"},
			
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
		
		{"uiMsgSelectFirstPoint", "Select first node..."},
		{"uiMsgSelectSecondPoint", "Select second node..."},
				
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
		{"uiModelEquilibriumDialog", "P = K * d - Feq"},
		{"uiModelEquilibriumFullDialog", "K * d = P - Feq"},
		{"uiModelEquilibriumRedDialog", "Kred * d = Pred - Feq-red"},
		{"uiModelReducedNodalForcesDialog", "Model Reduced Nodal Forces Vector"},
		{"uiModelReducedStiffnessDialog", "Model Reduced Stiffness Matrix"},
		{"uiElementLocalDisplacementsDialog", "Local Displacements"},
		{"uiElementCompleteLocalNodalForcesDialog", "Local Nodal Forces Vector"},
		{"uiElementCompleteLocalEquivalentNodalForcesDialog", "Local Nodal Equivalent Forces Vector"},
		{"uiElementLocalEquilibriumDialog", "Local Element Equilibrium"},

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
		
		//Distance Dialog
		{"uiMsgDistance", "Distance"},
		{"uiMsgEnterTheDistance", "Enter the distance from the first node:"},
	};

}
