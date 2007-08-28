package br.ufmg.dees.insane.langPack; 
 
 
import java.util.ListResourceBundle; 
 
/** 
* Class containig localized settings for package br.dees.ufmg.insane.ui.rich.learn 
* Default (english) version. 
* 
* @author Fern\ufffdndez, Luiz 
* @since 06/03/2007 
*/ 
public class UiRichLearn extends ListResourceBundle { 
 
	/* (non-Javadoc) 
	* @see java.util.ListResourceBundle#getContents() 
	*/ 
	protected Object[][] getContents() { 
		return contents; 
	} 
 
	static final Object[][] contents = { 
	 
	 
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
		 
		// Menu Settings 
		{"uiMenuSettings", "Settings"}, 
		{"uiItemSettings", "Settings"}, 
		{"uiItemGenSettings", "General Settings"}, 
		{"uiItemLimSettings", "Limits Settings"}, 
		{"uiItemGridSettings", "Grid Settings"}, 
		{"uiItemScaSettings", "Scales Settings"}, 
		 
		// Menu Interactive Processor 
		{"uiMenuInteractiveProc", "Interactive"}, 
		 
		// Menu Equations 
		{"uiMenuEquations", "Equations"}, 
		{"uiItemAutoEquations", "Automatic Equations"}, 
		{"uiItemShowSelEquations", "Show Selected Equations"}, 
		{"uiItemNBNEquations", "Node by Node Equations"}, 
		{"uiItemEquationsHelp", "Equations Help"}, 
		 
		// Menu Displacements 
		{"uiMenuDisplacements", "Displacements"}, 
		{"uiItemMatricialShape", "Matricial Shape"}, 
		{"uiItemGetU", "Matrix U"}, 
		{"uiItemDisplacementsHelp", "Displacements Help"}, 
		 
		// Menu Strain X Displacements 
		{"uiMenuStrainXDisplacements", "Strain X Displacements"}, 
		{"uiItemBMatrix", "Matrix B"}, 
		{"uiItemGetStrain", "Get Strain"}, 
		{"uiItemStrainXDisplacementsHelp", "Strain X Displacements Help"}, 
		 
		// Menu Stress X Strain 
		{"uiMenuStressXStrain", "Stress X Strain"}, 
		{"uiItemCMatrix", "Matrix C"}, 
		{"uiItemGetStress", "Get Stress"}, 
		{"uiItemStressXStrainHelp", "Stress X Strain Help"}, 
		 
		// Menu Element Equilibrium 
		{"uiMenuElementEquilibrium", "Element Equilibrium"}, 
		{"uiItemElementEquilibrium", "Element Equilibrium"}, 
		{"uiItemCompleteStiffness", "Complete Stiffness"}, 
		{"uiItemReducedStiffness", "Reduced Stiffness"}, 
		{"uiItemCompleteForces", "Complete Forces"}, 
		{"uiItemReducedForces", "Reduced Forces"}, 
		{"uiItemElementEquilibriumHelp", "Element Equilibrium Help"}, 
		 
		// Menu Model Equilibrium 
		{"uiMenuModelEquilibrium", "Model Equilibrium"}, 
		{"uiItemModelEquilibrium", "Model Equilibrium"}, 
		{"uiItemModelStiffness", "Stiffness"}, 
		{"uiItemModelReducedStiffness", "Reduced Stiffness"}, 
		{"uiItemModelForces", "Forces"}, 
		{"uiItemModelReducedForces", "Reduced Forces"}, 
		{"uiItemModelNodalForces", "Nodal Forces"}, 
		{"uiItemModelReducedNodalForces", "Reduced Nodal Forces"}, 
		{"uiItemModelEquilibriumHelp", "Model Equilibrium Help"}, 
		 
		// Menu Model Solution 
		{"uiMenuModelSolution", "Model Solution"}, 
		{"uiItemGetSolution", "Get Solution"}, 
		{"uiItemModelSolutionHelp", "Model Solution Help"}, 
		 
		// Menu Element Solution 
		{"uiMenuElementSolution", "Element Solution"}, 
		{"uiItemElementStress", "Element Stress"}, 
		{"uiItemElementStrain", "Element Strain"}, 
		{"uiItemElementDisplacements", "Element Displacements"}, 
		{"uiItemElementSolutionHelp", "Element Solution Help"}, 
			 
			 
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
		 
		// Interactive Processor ToolBar 
		{"uiInteractiveProcToolBar", "Interactive Processor"}, 
		{"uiBtnEquations", "Equations"}, 
		{"uiBtnDisplacements", "Displacements"}, 
		{"uiBtnStrainXDisplacements", "Strain X Displacements"}, 
		{"uiBtnStressXStrain", "Stress X Strain"}, 
		{"uiBtnElementEquilibrium", "Element Equilibrium"}, 
		{"uiBtnModelEquilibrium", "Model Equilibrium"}, 
		{"uiBtnModelSolution", "Model Solution"}, 
		{"uiBtnElementSolution", "Element Solution"}, 
		 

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
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoSelectedElements", "There are no selected elements."},
		{"uiMsgNoSelectedNodes", "There are no selected nodes."},
		{"uiMsgCommand", "Command: "},
			
			
// ****************************************************************************
//								Dialogs
// ****************************************************************************

		
		{"uiElement", "Element"},
		{"uiIntegrationPoint", "Integration Point"},
		
		// Matricial Shape Dialog
		{"uiMatricialShape", "Matricial Shape"},
		

	};
	
}
