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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.prep<br>
 * Default (english) version.
 * 
 * @author Reginaldo
 * @since 04/08/2007
 * @version 18/01/2008
 */
public class UiRichPostp extends ListResourceBundle {

	/** {@inheritDoc} */
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here
        
        //Menu File
		{"uiMenuFile", "File"},
		{"uiItemNew", "New"},
		{"uiItemOpen", "Open..."},
		{"uiItemSave", "Save..."},
		{"uiItemSave As", "Save As..."},
		{"uiItemClose", "Close"},
		{"uiItemExit", "Exit"},

		// Menu View
		{"uiMenuView", "View"},
		{"uiItemModelSelection", "Model Selection"},
		{"uiItemDisplay", "Display"},
       
        {"uiMenuZoom", "Zoom"},
        {"uiItemWindow", "Zoom window"},
        {"uiItemZoomIn", "Zoom in"},
        {"uiItemZoomOut", "Zoom out"},
        {"uiItemZoomExtends",  "Zoom extends"},
        {"uiItemZoomAll", "Zoom all"},
        {"uiItemLastZoom", "Zoom previous"},
        {"uiItemRedraw", "Redraw"},
        {"uiItemMove", "Move"},
        {"uiItemGlobalAxis", "View Global Axis"},
        {"uiItemLocalAxis", "View Local Axis"},

		// Menu Settings
		{"uiMenuSettings", "Settings"},
		{"uiItemGenSettings", "General Settings"},
		{"uiItemFaceSettings", "Face Settings"},
		{"uiItemEdgeSettings", "Edge Settings"},
		{"uiItemVertexSettings", "Vertex Settings"},
		{"uiItemScaleColorsSettings", "Scale Colors Settings"},

		// Menu View Results
		{"uiMenuResults", "Results"},
		{"uiMenuNodalResults", "Nodal Results"},
		{"uiItemNodalContours", "Nodal Contours"},
		{"uiItemNodalEigenvalues", "Compose Eigenvalues Results"},
		{"uiItemNodalVector", "Compose Vectors Results"},
		
		{"uiMenuElementResults", "Element Results"},
		{"uiItemElementContours", "Element Contours"},
		{"uiItemElementEigenvalues", "Compose Eigenvalues Results"},
		{"uiElementVector", "Compose Vectors Results"},
		{"uiItemDiscontinuous", "Element Discontinuous Results"},
		
		{"uiItemGraph", "Add Graphic"},
		{"uiItemMeshState", "Mesh State"},
		{"uiItemInformation", "Information"},
		
		// Menu Report
		{"uiMenuReport", "Report"},
		{"uiItemJPEG", "JPEG Image"},
		{"uiItemPNG", "PNG Image"},
		{"uiItemPS", "PostScript"},
		{"uiItemXML", "XML File"},
		{"uiItemListData", "List Data"},
		
        
        //Interface Buttons
		//NorthToollBar
		
		// Setting file tool bar
		{"fileToolBarName", "File"},
		{"toolTipOpen", "Open"},
		{"toolTipSave", "Save"},
		{"toolTipSaveAs", "Save As"},
		
		//Setting resultsToolBar
		{"resultsToolBarName", "Results"},
		{"toolTipNodalResults", "Nodal Results"},
		{"toolTipElementResults", "Element Results"},
		{"toolTipMeshState", "Mesh State"},
		{"toolTipAddGraph", "Add Graphic"},
		{"toolTipInformation", "Information"},

		// Setting stepModeBar tool bar
		{"stepModeToolBarName", "Step"},
		{"toolTipPreviousStep", "Previous Step"},
		{"toolTipCurrentStep", "Current Step"},
		{"toolTipNextStep", "Next Step"},
		{"toolTipGoToStep", "Go to Step"},
		{"toolTipSetStep", "Set Step"},
		{"toolTipStart", "Start"},
		{"toolTipStop", "Stop"},
		

        //WestToolBar
		
		//Select Tool Bar
		{"selectToolBarName", ""},
		{"toolTipSelect", "Select"},
		{"toolTipSelectNodes", "Select only nodes"},
		{"toolTipSelectElements", "Select only elements"},
		{"toolTipSelectDegenerations", "Select only degenerations"},
		{"toolTipClearSelection", "Clear Selection"},

		//Setting Show toolbar
		{"showToolBarName", ""},
		{"toolTipShowNodes", "Show Nodes"},
		{"toolTipShowElements", "Show Elements"},
		{"toolTipShowDegenerations", "Show Degenerations"},
		
		
		//EastToolBar
		
		//Zoom Tool Bar
		{"zoomToolBarName", ""},
		{"toolTipRedraw", "Redraw"},
		{"toolTipZoomWindow", "Zoom Window"},
		{"toolTipZoomIn", "Zoom In"},
		{"toolTipZoomOut", "Zoom Out"},
		{"toolTipZoomAll", "Zoom All"},
		{"toolTipFit", "Fit"},
		{"toolTipZoomPrevious", "Last Zoom"},

		// Setting the PlanBar
		{"viewToolBarName", ""},
		{"toolTipXYPlane", "Projection in XY Plane"},
		{"toolTipXZPlane", "Projection in XZ Plane"},
		{"toolTipYZPlane", "Projection in YZ Plane"},
		{"toolTipPerspectiveSE", "SE Perspective"},
		{"toolTipPerspectiveSW", "SW Perspective"},
		{"toolTipPerspective", "Perspective"},
		{"toolTipRotationX", "Rotation in X axis"},
		{"toolTipRotationY", "Rotation in Y axis"},
		{"toolTipRotationZ", "Rotation in Z axis"},
		{"angleJLabel", "Angle:"},
		{"toolTipAngleStep", "Angle Step"},

		// Setting tool bar
		
		{"mouseToolBar", ""},
		{"toolTipScale", "Scale"},
		{"toolTipSpin", "Spin"},
		{"toolTipRotate", "Rotate"},
		{"toolTipMove", "Move"},
		
		
		//Dialogs
		
		//AddGraphicDialog
        {"dlgAddGraphicTitle", "Add Graphic"},	
		{"dlgNodeLabel", "Node Label"},	
		{"dlgXAxisValue", "X Axis Value"},	
		{"dlgYAxisValue", "Y Axis Value"},	
		{"dlgSequenceTitle", "Sequence Title"},	
		{"dlgOnNodes", "On nodes"},	
		{"dlgOnDegeneration", "On Degeneration"},	
		{"dlgNew", "New"},	
		{"dlgAdd", "Add"},	
		{"dlgModify", "Modify"},	
		{"dlgDelete", "Delete"},	
		{"dlgViewSelection", "View Selection"},	
		{"dlgClearSelection", "Clear Selection"},	
		{"dlgOK1", "    OK    "},	
		{"dlgCancel1", "Cancel"},
		
		{"dlgError1", "Select only one sequence!"},			
		{"dlgErrorMessage1", "Error Message"},
		{"dlgError2", "The Node don't exist"},			
		{"dlgErrorMessage2", "Error Message"},
		{"dlgError3", "Select a sequence"},			
		{"dlgErrorMessage3", "Error Message"},
		
		
		
		
		
	
	}; // END OF LOCALIZED KEY/VALUE PAIRS

}
