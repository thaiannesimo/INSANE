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
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.prostp<br>
 * Default (English) version.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 18/01/2008
 */
public class UiRichPostp extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      { "postProcessor", "Post-processor" },

      // Menu File
      { "uiMenuFile", "File" },
      { "uiItemNew", "New" },
      { "uiItemOpen", "Open..." },
      { "uiItemSave", "Save..." },
      { "uiItemSave As", "Save as..." },
      { "uiItemClose", "Close" },
      { "uiItemExit", "Exit" },

      // Menu View
      { "uiMenuView", "View" },
      { "uiItemModelSelection", "Model selection" },
      { "uiItemDisplay", "Display" },

      { "uiMenuZoom", "Zoom" },
      { "uiItemWindow", "Zoom window" },
      { "uiItemZoomIn", "Zoom in" },
      { "uiItemZoomOut", "Zoom out" },
      { "uiItemZoomExtends", "Zoom extents" },
      { "uiItemZoomAll", "Zoom all" },
      { "uiItemLastZoom", "Zoom previous" },
      { "uiItemRedraw", "Redraw" },

      { "uiItemShowSelection", "Show only the selected" },
      { "uiItemHideSelection", "Hide the selected" },
      { "uiItemShowAll", "Show all" },
      { "uiItemProjectionXY", "Projection in plane XY" },
      { "uiItemProjectionYZ", "Projection in plane YZ" },
      { "uiItemProjectionXZ", "Projection in plane XZ" },
      { "uiItemPerspectiveSE", "SE perspective" },
      { "uiItemPerspectiveSW", "SW perspective" },
      { "uiItemPerspective", "Perspective" },
      { "uiItemRotationX", "Rotation in X axis" },
      { "uiItemRotationY", "Rotation in Y axis" },
      { "uiItemRotationZ", "Rotation in Z axis" },

      { "uiItemMove", "Move" },
      { "uiItemGlobalAxis", "View global axis" },
      { "uiItemLocalAxis", "View local axis" },

      // Menu Settings
      { "uiMenuSettings", "Settings" },
      { "uiItemGenSettings", "General settings" },
      { "uiItemLimitsSettings", "Drawing area" },
      { "uiItemFaceSettings", "Face settings" },
      { "uiItemEdgeSettings", "Edge settings" },
      { "uiItemVertexSettings", "Vertex settings" },
      { "uiItemScaleColorsSettings", "Scale colors settings" },

      // Menu View Results
      { "uiMenuResults", "Results" },
      { "uiMenuNodalResults", "Nodal results" },
      { "uiItemNodalContours", "Nodal contours" },
      { "uiItemNodalEigenvalues", "Compose eigenvalues results" },
      { "uiItemNodalVector", "Compose vectors results" },

      { "uiMenuElementResults", "Element results" },
      { "uiItemElementContours", "Element contours" },
      { "uiItemElementEigenvalues", "Compose eigenvalues results" },
      { "uiElementVector", "Compose vectors results" },
      { "uiItemDiscontinuous", "Element discontinuous results" },

      { "uiItemGraph", "Add graphic" },
      { "uiItemMeshState", "Mesh state" },
      { "uiItemInformation", "Information" },

      // Menu Report
      { "uiMenuReport", "Report" },
      { "uiItemJPEG", "JPEG image" },
      { "uiItemPNG", "PNG image" },
      { "uiItemPS", "PostScript" },
      { "uiItemXML", "XML file" },
      { "uiItemListData", "List data" },

      // Menu Window
      { "uiMenuWindow", "Window" },
      { "uiItemCascade", "Cascade" },
      { "uiItemTile", "Tile" },

      // Interface Buttons
      // NorthToollBar

      // Setting file tool bar
      { "fileToolBarName", "File" },
      { "toolTipOpen", "Open" },
      { "toolTipSave", "Save" },
      { "toolTipSaveAs", "Save as" },
      { "toolTipModelselection", "Model selection" },

      // Setting tool bar
      { "settingsToolBarName", "Settings" },
      { "toolTipGenSettings", "General settings" },
      { "toolTipFaceSettings", "Face settings" },
      { "toolTipEdgesSettings", "Edges settings" },
      { "toolTipVertexSettings", "Vertex settings" },
      { "toolTipScaleColorsSettings", "Scale colors settings" },
      { "toolTipLimitsSettings", "Drawing area settings" },

      // Setting resultsToolBar
      { "resultsToolBarName", "Results" },
      { "toolTipNodalResults", "Nodal results" },
      { "toolTipElementResults", "Element results" },
      { "toolTipMeshState", "Mesh state" },
      { "toolTipAddGraph", "Add graphic" },
      { "toolTipInformation", "Information" },

      // Setting stepModeBar tool bar
      { "stepModeToolBarName", "Step" },
      { "toolTipPreviousStep", "Previous step" },
      { "toolTipCurrentStep", "Current step" },
      { "toolTipNextStep", "Next step" },
      { "toolTipGoToStep", "Go to step" },
      { "toolTipSetStep", "Set step" },
      { "toolTipStart", "Start" },
      { "toolTipStop", "Stop" },

      // WestToolBar

      // Select Tool Bar
      { "selectToolBarName", "" },
      { "toolTipSelect", "Select" },
      { "toolTipSelectNodes", "Select only nodes" },
      { "toolTipSelectElements", "Select only elements" },
      { "toolTipSelectDegenerations", "Select only degenerations" },
      { "toolTipClearSelection", "Clear Selection" },

      // Setting Show toolbar
      { "showToolBarName", "" },
      { "toolTipShowNodes", "Show nodes" },
      { "toolTipShowElements", "Show elements" },
      { "toolTipShowDegenerations", "Show degenerations" },

      // EastToolBar

      // Zoom Tool Bar
      { "zoomToolBarName", "" },
      { "toolTipRedraw", "Redraw" },
      { "toolTipZoomWindow", "Zoom window" },
      { "toolTipZoomIn", "Zoom in" },
      { "toolTipZoomOut", "Zoom out" },
      { "toolTipZoomAll", "Zoom all" },
      { "toolTipFit", "Fit" },
      { "toolTipZoomPrevious", "Last zoom" },

      // Setting the PlanBar
      { "viewToolBarName", "" },
      { "toolTipXYPlane", "Projection in XY plane" },
      { "toolTipXZPlane", "Projection in XZ plane" },
      { "toolTipYZPlane", "Projection in YZ plane" },
      { "toolTipPerspectiveSE", "SE perspective" },
      { "toolTipPerspectiveSW", "SW perspective" },
      { "toolTipPerspective", "Perspective" },
      { "toolTipRotationX", "Rotation in X axis" },
      { "toolTipRotationY", "Rotation in Y axis" },
      { "toolTipRotationZ", "Rotation in Z axis" },
      { "angleJLabel", "Angle:" },
      { "toolTipAngleStep", "Angle step" },

      // Setting tool bar

      { "mouseToolBar", "" },
      { "toolTipScale", "Scale" },
      { "toolTipSpin", "Spin" },
      { "toolTipRotate", "Rotate" },
      { "toolTipMove", "Move" },

      // Dialogs

      // AddGraphicDialog
      { "dlgAddGraphicTitle", "Add graphic" },
      { "dlgNodeLabel", "Node label" },
      { "dlgXAxisValue", "X axis value" },
      { "dlgYAxisValue", "Y axis value" },
      { "dlgSequenceTitle", "Sequence title" },
      { "dlgSequencesList", "Sequences list" },
      { "dlgCreateSequence", "Create sequence" },
      { "dlgSequence", "Sequence" },
      { "dlgOnNodes", "On nodes" },
      { "dlgOnDegeneration", "On Degeneration" },
      { "dlgNew", "New" },
      { "dlgAdd", "Add" },
      { "dlgModify", "Modify" },
      { "dlgDelete", "Delete" },
      { "dlgViewSelection", "View selection" },
      { "dlgClearSelection", "Clear selection" },
      { "dlgOK1", "    OK    " },
      { "dlgCancel1", "Cancel" },
      { "dlgStep", "Step" },

      { "dlgError1", "Select only one sequence!" },
      { "dlgErrorMessage1", "Error message" },
      { "dlgError2", "The node doesn't exist" },
      { "dlgErrorMessage2", "Error message" },
      { "dlgError3", "Select a sequence" },
      { "dlgErrorMessage3", "Error Message" },
      { "dlgError5", "Please, specify a sequence title." },

      // ColorsPalette32ChooserDialog
      { "dlgColorsPalette32Title", "Colors palette chooser" },
      { "dlgOK2", "    OK    " },
      { "dlgCancel2", "Cancel" },
      { "dlgFull32PaletteCheckBox", "Full palette" },
      { "dlgRWB32PaletteCheckBox", "RWB palette" },
      { "dlgGray32PaletteCheckBox", "Gray palette" },

      // ColorsPalette8ChooserDialog
      { "dlgColorsPalette8Title", "Colors palette chooser" },
      { "dlgOK3", "    OK    " },
      { "dlgCancel3", "Cancel" },
      { "dlgFull8PaletteCheckBox", "Full palette" },
      { "dlgRWB8PaletteCheckBox", "RWB palette" },
      { "dlgGray8PaletteCheckBox", "Gray palette" },

      // ContoursDiscontinuousElementResultsDialog
      { "dlgDiscElementResultsTitle", "Contour selection" },
      { "dlgOK4", "    OK    " },
      { "dlgCancel4", "Cancel" },
      { "dlgDiscValueSelection", "Value selection" },
      { "dlgDiscCopy", ">> Copy >>" },
      { "dlgDiscPalette", "Palette" },
      { "dlgDiscView", "View" },
      { "dlgDiscMessage", "You must select a value!" },
      { "dlgDiscWarning", "Warning" },
      { "dlgDiscOpenInNewWindow", "Open in a new window" },
      { "dlgDiscValue", "Value:" },
      { "dlgDiscPrecision", "Precision:" },

      // ContoursElementResultsSelectionDialog
      { "dlgElementResultsTitle", "Contour selection" },
      { "dlgOK5", "    OK    " },
      { "dlgCancel5", "Cancel" },
      { "dlgElementResultsValueSelection", "Value selection" },
      { "dlgElementResultsCopy", ">> Copy >>" },
      { "dlgElementResultsPalette", "Palette" },
      { "dlgElementResultsView", "View" },
      { "dlgElementResultsMessage", "You must select a value!" },
      { "dlgElementResultsGaussValues", "From Gauss values" },
      { "dlgElementResultsGaussNodalValues", "From Gauss e nodals values" },
      { "dlgElementResultsNodalValues", "From nodals values" },
      { "dlgElementResultsWarning", "Warning" },
      { "dlgElementResultsOpenInNewWindow", "Open in a new window" },
      { "dlgElementResultsValue", "Value:" },
      { "dlgElementResultsPrecision", "Precision:" },

      // ContoursNodalResultsSelectionDialog
      { "dlgNodalResultsTitle", "Contour selection" },
      { "dlgOK6", "    OK    " },
      { "dlgCancel6", "Cancel" },
      { "dlgNodalResultsValueSelection", "Value selection" },
      { "dlgNodalResultsCopy", ">> Copy >>" },
      { "dlgNodalResultsPalette", "Palette" },
      { "dlgNodalResultsView", "View" },
      { "dlgNodalResultsMessage", "You must select a value!" },
      { "dlgNodalResultsNodalValues", "From nodals values" },
      { "dlgNodalResultsWarning", "Warning" },
      { "dlgNodalResultsOpenInNewWindow", "Open in a new window" },
      { "dlgNodalResultsValue", "Value:" },
      { "dlgNodalResultsPrecision", "Precision:" },

      // LoadingDialog
      { "dlgLoadingFilesLoaded", "File loaded" },
      { "dlgLoadingTitle", "Loading..." },

      // InformationDialog
      { "dlgInformationTitle", "Information" },
      { "dlgInformationText",
          "\n************************************************************************"
              + " \n\n                                          Nothing was selected! \n\n"
              + "************************************************************************ \n\n"
              + "                             If you want to check some information, \n"
              + "                                              select an entity!" },

      { "dlgInformationWarning", "Warning!" },
      { "dlgInformationClose", "Close" },

      // MeshStateListDialog
      { "dlgMeshStateTitle", "Mesh State" },
      { "dlgOK7", "    OK    " },
      { "dlgCancel7", "Cancel" },
      { "dlgMeshStateCopy", ">> Copy >>" },
      { "dlgMeshStateScale", "Scales" },
      { "dlgMeshStateView", "View" },
      { "dlgMeshStateLabelX", "      X:  " },
      { "dlgMeshStateLabelY", "      Y:  " },
      { "dlgMeshStateLabelZ", "      Z:  " },
      { "dlgMeshStateOpenInNewWindow", "Open in a new window" },
      { "dlgMeshStateScaleSettings", "  Scale settings: " },
      { "dlgMeshStateViewMS", "  View mesh state: " },

      // MeshStateScaleDialog
      { "dlgMeshStateScaleTitle", "Mesh state scale" },
      { "dlgOK8", "    OK    " },
      { "dlgCancel8", "Cancel" },
      { "dlgMeshStateScaleBorder", "Scale" },
      { "dlgMeshStateScaleXScale", " X scale:" },
      { "dlgMeshStateScaleYScale", " Y scale:" },
      { "dlgMeshStateScaleZScale", " Z scale:" },

      // ModelSelectionDialog
      { "dlgModelSelectionTitle", "Model selection" },
      { "dlgModelSelectionBorder", "Selection list" },
      { "dlgModelSelectionView", "View" },
      { "dlgModelSelectionClose", "Close" },
      { "dlgModelSelectionDelete", "Delete" },
      { "dlgError4", "You must select a model!" },
      { "dlgErrorMessage4", "Error message" },

      // TranslationDialog
      { "dlgTranslationTitle", "Move" },
      { "dlgTranslationUp", "Up" },
      { "dlgTranslationDown", "Down" },
      { "dlgTranslationLeft", "Left" },
      { "dlgTranslationRight", "Right" },
      { "dlgTranslationRestore", "Restore" },
      { "dlgTranslationClose", "Close" },
      { "dlgTranslationSetTranslation", "Set translation:" },
      { "dlgTranslationSetScale", "Set scale" },

      // VerticesSettingsDialog
      { "dlgVerticesSettingsTitle", "Vertices settings" },
      { "dlgVerticesSettingsBorder1", "Label settings" },
      { "dlgVerticesSettingsFont", "Font" },
      { "dlgVerticesSettingsSize", "Size" },
      { "dlgVerticesSettingsPlain", "Plain" },
      { "dlgVerticesSettingsItalic", "Italic" },
      { "dlgVerticesSettingsBold", "Bold" },
      { "dlgVerticesSettingsLabelOn", "Label on" },
      { "dlgVerticesSettingsLabelOff", "Label off" },
      { "dlgVerticesSettingsCoordsOn", "Coords on" },
      { "dlgVerticesSettingsCoordsOff", "Coords off" },
      { "dlgVerticesSettingsChoose", "Choose" },
      { "dlgVerticesSettingsLabelColor", "Label color" },
      { "dlgVerticesSettingsBorder2", "Vertice settings" },
      { "dlgVerticesSettingsMarkSize", "Mark size" },
      { "dlgVerticesSettingsVerticesColor", "Vertices color" },
      { "dlgVerticesSettingsBorder3", "State settings" },
      { "dlgVerticesSettingsChoose", "Choose" },
      { "dlgVerticesSettingsVerticesStateColor", "Vertices color" },
      { "dlgVerticesSettingsModifyAll", "Modify all windows" },
      { "dlgVerticesSettingsModifySelected", "Modify selected window" },
      { "dlgVerticesSettingsView", "View" },
      { "dlgOK9", "OK" }, { "dlgCancel9", "Cancel" },

      // DisplayDialog
      { "dlgDisplayTitle", "Display - " },
      { "dlgDisplayBorder", "Set display" },
      { "dlgDisplayMesh", "Mesh" },
      { "dlgDisplayMeshOnOff", "Mesh on/off" },
      { "dlgDisplayMeshStateOnOff", "Mesh state on/off" },
      { "dlgDisplayNodesDegenerationBorder", "Nodes and degenerations" },
      { "dlgDisplayNodesOnOff", "Nodes on/off" },
      { "dlgDisplayNodeLabelsOnOff", "Node labels on/off" },
      { "dlgDisplayNodeCoordsOnOff", "Node coords. on/off" },
      { "dlgDisplayNodesStateOnOff", "State on/off" },
      { "dlgDisplayGaussMarksOnOff", "Gauss marks on/off" },
      { "dlgDisplayElementsBorder", "Elements" },
      { "dlgDisplayElementLabelsOnOff", "Element labels on/off" },
      { "dlgDisplayFillOnOff", "Fill on/off" },
      { "dlgDisplayElementStateOnOff", "State on/off" },
      { "dlgDisplayResultsBorder", "Results" },
      { "dlgDisplayMeshContoursOnOff", "Mesh contours on/off" },
      { "dlgDisplayMeshStateContoursOnOff", "Mesh state contours on/off" },
      { "dlgDisplayDiscontinuosContoursOnOff", "Discontinuos contours on/off" },
      { "dlgDisplayScaleOnOff", "Scale on/off" },
      { "dlgDisplayDiagramsOnOff", "Diagrams on/off" },
      { "dlgDisplayAttributesBorder", "Attributes" },
      { "dlgDisplayNodalLoadsOnOff", "Nodal loads on/off" },
      { "dlgDisplayElementLoadsOnOff", "Element loads on/off" },
      { "dlgDisplayRestraintsOnOff", "Restraints on/off" },
      { "dlgDisplayRestraintsStateOnOff", "Restraints state on/off" },
      { "dlgDisplayView", "View" },

      // EdgesSttingsDialog
      { "dlgEdgesSettingsTitle", "Edges settings dialog" },
      { "dlgEdgesSettingsLabelBorder", "Label settings" },
      { "dlgEdgesSettingsSize", "Size" },
      { "dlgEdgesSettingsFont", "Font" },
      { "dlgEdgesSettingsStylePlain", "Plain" },
      { "dlgEdgesSettingsStyleItalic", "Italic" },
      { "dlgEdgesSettingsStyleBold", "Bold" },
      { "dlgEdgesSettingsLabelOn", "Label on" },
      { "dlgEdgesSettingsLabelOff", "Label off" },
      { "dlgEdgesSettingsChoose", "Choose" },
      { "dlgEdgesSettingsLabelColor", "Label color" },
      { "dlgEdgesSettingsEdgesBorder", "Edges Settings" },
      { "dlgEdgesSettingsEdgesColor", "Edges color" },
      { "dlgEdgesSettingsLineWidth", "Line width" },
      { "dlgEdgesSettingsEdgesStateBorder", "Edges state" },
      { "dlgEdgesSettingsStateColor", "State color" },
      { "dlgEdgesSettingsStateWidth", "Line width" },
      { "dlgEdgesSettingsModifyAll", "Modify all windows" },
      { "dlgEdgesSettingsModifySelected", "Modify seleced window" },
      { "dlgEdgesSettingsOK", "OK" },
      { "dlgEdgesSettingsCancel", "Cancel" },
      { "dlgEdgesSettingsView", "View" },
      { "dlgEdgesSettingsChooseLabelColor", "Choose label color" },

      // FaceSettingsDialog
      { "dlgFaceSettingsTitle", "Face settings" },
      { "dlgFaceSettingsLabelBorder", "Label settings" },
      { "dlgFaceSettingsFont", "Font" },
      { "dlgFaceSettingsSize", "Size" },
      { "dlgFaceSettingsStylePlain", "Plain" },
      { "dlgFaceSettingsStyleItalic", "Italic" },
      { "dlgFaceSettingsStyleBold", "Bold" },
      { "dlgFaceSettingsLabelOn", "Label on" },
      { "dlgFaceSettingsLabelOff", "Label off" },
      { "dlgFaceSettingsChoose", "Choose" },
      { "dlgFaceSettingsLabelColor", "Label color" },
      { "dlgFaceSettingsFaceBorder", "Face settings" },
      { "dlgFaceSettingsFillType", "Fill type" },
      { "dlgFaceSettingsIntensity", "Intensity" },
      { "dlgFaceSettingsFaceColor", "Face color" },
      { "dlgFaceSettingsStateBorder", "State settings" },
      { "dlgFaceSettingsStateColor", "State color" },
      { "dlgFaceSettingsView", "View" },
      { "dlgFaceSettingsCancel", "Cancel" },
      { "dlgFaceSettingsOK", "OK" },
      { "dlgFaceSettingsModifyAll", "Modify all windows" },
      { "dlgFaceSettingsModifySelected", "Modify selected window" },
      { "dlgFaceSettingsChooseLabelColor", "Choose label color" },

      // Import Setting Dialog
      { "dlgImportSettingsTitle", "Import settings" },
      { "dlgImportSettingsCancel", "Cancel" },
      { "dlgImportSettingsOK", "OK" },
      { "dlgImportSettingsBorder", "Settings" },
      { "dlgImportSettingsIV", "Internal variables" },
      { "dlgImportSettingsIDV", "Internal dual variables" },
      { "dlgImportSettingsEIV", "Extrapolated internal variables" },
      { "dlgImportSettingsEIDV", "Extrapolated internal dual variables" }

  }; // END OF LOCALIZED KEY/VALUE PAIRS

}
