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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.prostp<br>
 * Default (english) version.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 18/01/2008
 */
public class UiRichPostp extends ListResourceBundle {

	/** {@inheritDoc} */
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here
        
		{"postProcessor", "Post-Processor"},
		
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
        
        {"uiItemShowSelection", "Show only the selected"},
        {"uiItemHideSelection", "Hide the selected"},
        {"uiItemShowAll", "Show all"},
        {"uiItemProjectionXY", "Projection in plane XY"},
        {"uiItemProjectionYZ", "Projection in plane YZ"},
        {"uiItemProjectionXZ", "Projection in plane XZ"},
        {"uiItemPerspectiveSE", "SE Perspective"},
        {"uiItemPerspectiveSW", "SW Perspective"},
        {"uiItemPerspective", "Perspective"},
        {"uiItemRotationX", "Rotation in X axis"},
        {"uiItemRotationY", "Rotation in Y axis"},
        {"uiItemRotationZ", "Rotation in Z axis"},

        {"uiItemMove", "Move"},
        {"uiItemGlobalAxis", "View Global Axis"},
        {"uiItemLocalAxis", "View Local Axis"},

		// Menu Settings
		{"uiMenuSettings", "Settings"},
		{"uiItemGenSettings", "General Settings"},
		{"uiItemLimitsSettings", "Drawing area"},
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
		
		// Menu Window
		{"uiMenuWindow", "Window"},
		{"uiItemCascade", "Cascade"},
		{"uiItemTile", "Tile"},
        
        //Interface Buttons
		//NorthToollBar
		
		// Setting file tool bar
		{"fileToolBarName", "File"},
		{"toolTipOpen", "Open"},
		{"toolTipSave", "Save"},
		{"toolTipSaveAs", "Save As"},
		{"toolTipModelselection", "Model Selection"},
		
		// Setting tool bar
		{"settingsToolBarName", "Settings"},
		{"toolTipGenSettings", "General Settings"},
		{"toolTipFaceSettings", "Face Settings"},
		{"toolTipEdgesSettings", "Edges Settings"},
		{"toolTipVertexSettings", "Vertex Settings"},
		{"toolTipScaleColorsSettings", "Scale Colors Settings"},
		{"toolTipLimitsSettings", "Drawing Area Settings"},
		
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
		{"dlgSequencesList", "Sequences List"},
		{"dlgCreateSequence", "Create Sequence"},
		{"dlgSequence", "Sequence"},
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
		{"dlgStep", "Step"},
		
		{"dlgError1", "Select only one sequence!"},			
		{"dlgErrorMessage1", "Error Message"},
		{"dlgError2", "The Node doesn't exist"},			
		{"dlgErrorMessage2", "Error Message"},
		{"dlgError3", "Select a sequence"},
		{"dlgErrorMessage3", "Error Message"},
		{"dlgError5", "Please, specify a sequence title."},
		
		//ColorsPalette32ChooserDialog
		{"dlgColorsPalette32Title", "Colors Palette Chooser"},
		{"dlgOK2", "    OK    "},
		{"dlgCancel2",  "Cancel"},
		{"dlgFull32PaletteCheckBox", "Full Palette"},
		{"dlgRWB32PaletteCheckBox", "RWB Palette"},
		{"dlgGray32PaletteCheckBox", "Gray Palette"},
		
		//ColorsPalette8ChooserDialog
		{"dlgColorsPalette8Title", "Colors Palette Chooser"},
		{"dlgOK3", "    OK    "},
		{"dlgCancel3",  "Cancel"},
		{"dlgFull8PaletteCheckBox", "Full Palette"},
		{"dlgRWB8PaletteCheckBox", "RWB Palette"},
		{"dlgGray8PaletteCheckBox", "Gray Palette"},
		
		//ContoursDiscontinuousElementResultsDialog
		{"dlgDiscElementResultsTitle", "Contour Selection"},
		{"dlgOK4", "    OK    "},
		{"dlgCancel4",  "Cancel"},
		{"dlgDiscValueSelection", "Value Selection"},
		{"dlgDiscCopy", ">> Copy >>"},
		{"dlgDiscPalette", "Palette"},
		{"dlgDiscView", "View"},
		{"dlgDiscMessage", "You must select a value!"},
		{"dlgDiscWarning", "Warning"},
		{"dlgDiscOpenInNewWindow", "Open in a new window"},
		{"dlgDiscValue", "Value:"},
		{"dlgDiscPrecision", "Precision:"},
		
		
		//ContoursElementResultsSelectionDialog
		{"dlgElementResultsTitle", "Contour Selection"},
		{"dlgOK5", "    OK    "},
		{"dlgCancel5",  "Cancel"},
		{"dlgElementResultsValueSelection", "Value Selection"},
		{"dlgElementResultsCopy", ">> Copy >>"},
		{"dlgElementResultsPalette", "Palette"},
		{"dlgElementResultsView", "View"},
		{"dlgElementResultsMessage", "You must select a value!"},
		{"dlgElementResultsGaussValues", "From Gauss values"},
		{"dlgElementResultsGaussNodalValues", "From Gauss e nodals values"},
		{"dlgElementResultsNodalValues", "From nodals values"},
		{"dlgElementResultsWarning", "Warning"},
		{"dlgElementResultsOpenInNewWindow", "Open in a new window"},
		{"dlgElementResultsValue", "Value:"},
		{"dlgElementResultsPrecision", "Precision:"},
		
		//ContoursNodalResultsSelectionDialog
		{"dlgNodalResultsTitle", "Contour Selection"},
		{"dlgOK6", "    OK    "},
		{"dlgCancel6",  "Cancel"},
		{"dlgNodalResultsValueSelection", "Value Selection"},
		{"dlgNodalResultsCopy", ">> Copy >>"},
		{"dlgNodalResultsPalette", "Palette"},
		{"dlgNodalResultsView", "View"},
		{"dlgNodalResultsMessage", "You must select a value!"},
		{"dlgNodalResultsNodalValues", "From nodals values"},
		{"dlgNodalResultsWarning", "Warning"},
		{"dlgNodalResultsOpenInNewWindow", "Open in a new window"},
		{"dlgNodalResultsValue", "Value:"},
		{"dlgNodalResultsPrecision", "Precision:"},
		
		//LoadingDialog
		{"dlgLoadingFilesLoaded", "File Loaded"},
		{"dlgLoadingTitle", "Loading..."},		
		
		//InformationDialog
		{"dlgInformationTitle", "Information"},
		{ "dlgInformationText",
					"\n************************************************************************" + " \n\n                                          Nothing was selected! \n\n" + "************************************************************************ \n\n" + "                             If you want to check some information, \n" + "                                              select an entity!" },
		
		{"dlgInformationWarning", "Warning!"},
		{"dlgInformationClose", "Close"},
		
		//MeshStateListDialog
		{"dlgMeshStateTitle", "Mesh State"},
		{"dlgOK7", "    OK    "},
		{"dlgCancel7",  "Cancel"},
		{"dlgMeshStateCopy", ">> Copy >>"},
		{"dlgMeshStateScale", "Scales"},
		{"dlgMeshStateView", "View"},
		{"dlgMeshStateLabelX", "      X:  "},
		{"dlgMeshStateLabelY", "      Y:  "},
		{"dlgMeshStateLabelZ", "      Z:  "},
		{"dlgMeshStateOpenInNewWindow", "Open in a new window"},
		{"dlgMeshStateScaleSettings", "  Scale Settings: "},
		{"dlgMeshStateViewMS", "  View Mesh State: "},
		
		//MeshStateScaleDialog
		{"dlgMeshStateScaleTitle", "Mesh State Scale"},
		{"dlgOK8", "    OK    "},
		{"dlgCancel8",  "Cancel"},
		{"dlgMeshStateScaleBorder", "Scale"},
		{"dlgMeshStateScaleXScale", " X scale:"},
		{"dlgMeshStateScaleYScale", " Y scale:"},
		{"dlgMeshStateScaleZScale", " Z scale:"},
		
		//ModelSelectionDialog
		{"dlgModelSelectionTitle", "Model Selection"},
		{"dlgModelSelectionBorder", "Selection list"},
		{"dlgModelSelectionView", "View"},
		{"dlgModelSelectionClose", "Close"},
		{"dlgModelSelectionDelete", "Delete"},
		{"dlgError4", "You must select a model!"},			
		{"dlgErrorMessage4", "Error Message"},
		
		//TranslationDialog
		{"dlgTranslationTitle", "Move"},
		{"dlgTranslationUp", "Up"},		
		{"dlgTranslationDown", "Down"},
		{"dlgTranslationLeft", "Left"},
		{"dlgTranslationRight", "Right"},
		{"dlgTranslationRestore", "Restore"},
		{"dlgTranslationClose", "Close"},
		{"dlgTranslationSetTranslation", "Set translation:"},
		{"dlgTranslationSetScale", "Set scale"},
		
		//VerticesSettingsDialog
		{"dlgVerticesSettingsTitle", "Vertices Settings"},
		{"dlgVerticesSettingsBorder1", "Label Settings"},
		{"dlgVerticesSettingsFont", "Font"},
		{"dlgVerticesSettingsSize", "Size"},
		{"dlgVerticesSettingsPlain", "Plain"},
		{"dlgVerticesSettingsItalic", "Italic"},
		{"dlgVerticesSettingsBold", "Bold"},
		{"dlgVerticesSettingsLabelOn", "Label On"},
		{"dlgVerticesSettingsLabelOff", "Label Off"},
		{"dlgVerticesSettingsCoordsOn", "Coords On"},
		{"dlgVerticesSettingsCoordsOff", "Coords Off"},
		{"dlgVerticesSettingsChoose", "Choose"},
		{"dlgVerticesSettingsLabelColor", "Label Color"},
		{"dlgVerticesSettingsBorder2", "Vertice Settings"},
		{"dlgVerticesSettingsMarkSize", "Mark Size"},
		{"dlgVerticesSettingsVerticesColor", "Vertices Color"},
		{"dlgVerticesSettingsBorder3", "State Settings"},
		{"dlgVerticesSettingsChoose", "Choose"},
		{"dlgVerticesSettingsVerticesStateColor", "Vertices Color"},
		{"dlgVerticesSettingsModifyAll", "Modify All Windows"},
		{"dlgVerticesSettingsModifySelected", "Modify Selected Window"},
		{"dlgVerticesSettingsView", "View"},
		{"dlgOK9", "OK"},
		{"dlgCancel9", "Cancel"},
		
		//DisplayDialog
		{"dlgDisplayTitle", "Display - "},
		{"dlgDisplayBorder", "Set display"},
		{"dlgDisplayMesh", "Mesh"},
		{"dlgDisplayMeshOnOff", "Mesh On/Off"},
		{"dlgDisplayMeshStateOnOff", "Mesh state On/Off"},
		{"dlgDisplayNodesDegenerationBorder", "Nodes and degenerations"},
		{"dlgDisplayNodesOnOff", "Nodes On/Off"},
		{"dlgDisplayNodeLabelsOnOff", "Node labels On/Off"},
		{"dlgDisplayNodeCoordsOnOff", "Node coords. On/Off"},
		{"dlgDisplayNodesStateOnOff", "State On/Off"},
		{"dlgDisplayGaussMarksOnOff", "Gauss marks On/Off"},
		{"dlgDisplayElementsBorder", "Elements"},
		{"dlgDisplayElementLabelsOnOff", "Element labels On/Off"},
		{"dlgDisplayFillOnOff", "Fill On/Off"},
		{"dlgDisplayElementStateOnOff", "State On/Off"},
		{"dlgDisplayResultsBorder", "Results"},
		{"dlgDisplayMeshContoursOnOff", "Mesh contours On/Off"},
		{"dlgDisplayMeshStateContoursOnOff", "Mesh state contours On/Off"},
		{"dlgDisplayDiscontinuosContoursOnOff", "Discontinuos contours On/Off"},
		{"dlgDisplayScaleOnOff", "Scale On/Off"},
		{"dlgDisplayDiagramsOnOff", "Diagrams On/Off"},
		{"dlgDisplayAttributesBorder", "Attributes"},
		{"dlgDisplayNodalLoadsOnOff", "Nodal loads On/Off"},
		{"dlgDisplayElementLoadsOnOff", "Element loads On/Off"},
		{"dlgDisplayRestraintsOnOff", "Restraints On/Off"},
		{"dlgDisplayRestraintsStateOnOff", "Restraints state On/Off"},
		{"dlgDisplayView", "View"},
			
		//EdgesSttingsDialog
		{"dlgEdgesSettingsTitle", "Edges Settings Dialog"},
		{"dlgEdgesSettingsLabelBorder", "Label Settings"},
		{"dlgEdgesSettingsSize", "Size"},
		{"dlgEdgesSettingsFont", "Font"},
		{"dlgEdgesSettingsStylePlain", "Plain"},
		{"dlgEdgesSettingsStyleItalic", "Italic"},
		{"dlgEdgesSettingsStyleBold", "Bold"},
		{"dlgEdgesSettingsLabelOn", "Label On"},
		{"dlgEdgesSettingsLabelOff", "Label Off"},
		{"dlgEdgesSettingsChoose", "Choose"},
		{"dlgEdgesSettingsLabelColor", "Label color"},
		{"dlgEdgesSettingsEdgesBorder", "Edges Settings"},
		{"dlgEdgesSettingsEdgesColor", "Edges color"},
		{"dlgEdgesSettingsLineWidth", "Line width"},
		{"dlgEdgesSettingsEdgesStateBorder", "Edges State"},
		{"dlgEdgesSettingsStateColor", "State color"},
		{"dlgEdgesSettingsStateWidth", "Line width"},
		{"dlgEdgesSettingsModifyAll", "Modify all windows"},
		{"dlgEdgesSettingsModifySelected", "Modify seleced window"},
		{"dlgEdgesSettingsOK", "OK"},
		{"dlgEdgesSettingsCancel", "Cancel"},
		{"dlgEdgesSettingsView", "View"},
		{"dlgEdgesSettingsChooseLabelColor", "Choose label color"},
		
		//FaceSettingsDialog
		{"dlgFaceSettingsTitle", "Face Settings"},
		{"dlgFaceSettingsLabelBorder", "Label Settings"},
		{"dlgFaceSettingsFont", "Font"},
		{"dlgFaceSettingsSize", "Size"},
		{"dlgFaceSettingsStylePlain", "Plain"},
		{"dlgFaceSettingsStyleItalic", "Italic"},
		{"dlgFaceSettingsStyleBold", "Bold"},
		{"dlgFaceSettingsLabelOn", "Label on"},
		{"dlgFaceSettingsLabelOff", "Label off"},
		{"dlgFaceSettingsChoose", "Choose"},
		{"dlgFaceSettingsLabelColor", "Label color"},
		{"dlgFaceSettingsFaceBorder", "Face Settings"},
		{"dlgFaceSettingsFillType", "Fill type"},
		{"dlgFaceSettingsIntensity", "Intensity"},
		{"dlgFaceSettingsFaceColor", "Face color"},
		{"dlgFaceSettingsStateBorder", "State Settings"},
		{"dlgFaceSettingsStateColor", "State color"},
		{"dlgFaceSettingsView", "View"},
		{"dlgFaceSettingsCancel", "Cancel"},
		{"dlgFaceSettingsOK", "OK"},
		{"dlgFaceSettingsModifyAll", "Modify all windows"},
		{"dlgFaceSettingsModifySelected", "Modify selected window"},
		{"dlgFaceSettingsChooseLabelColor", "Choose label color"},
		
		//Import Setting Dialog
		{"dlgImportSettingsTitle", "Import Settings"},
		{"dlgImportSettingsCancel", "Cancel"},
		{"dlgImportSettingsOK", "OK"},
		{"dlgImportSettingsBorder", "Settings"},
		{"dlgImportSettingsIV", "Internal Variables"},
		{"dlgImportSettingsIDV", "Internal Dual Variables"},
		{"dlgImportSettingsEIV", "Extrapolated Internal Variables"},
		{"dlgImportSettingsEIDV", "Extrapolated Internal Dual Variables"}
		
	}; // END OF LOCALIZED KEY/VALUE PAIRS

}
