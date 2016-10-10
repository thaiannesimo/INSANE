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
 * br.dees.ufmg.insane.ui.rich.crossSection<br>
 * Default (English) version.
 * 
 * @author Debora Cordeiro
 * @since November 2008
 */
public class UiRichCrossSection extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here
      { "INSANECrossSectionTitle", "INSANE cross section " },
      { "INSANEDiscreteCrossSectionTitle", "INSANE discrete cross section " },
      // Interface Buttons

      // Menu File
      { "uiMenuFile", "File" },
      { "uiItemNew", "New" },
      { "uiItemOpen", "Open" },
      { "uiItemSave", "Save" },
      { "uiItemSave As", "Save as" },
      { "uiItemClose", "Close" },
      { "uiItemExit", "Exit" },

      // Menus
      // Menu Draw
      { "menuDraw", "Draw" },
      { "textDrawRectangleM", "Draw rectangle" },
      { "textDrawPolygonM", "Draw polygon" },
      { "textDrawCircleM", "Draw circle" },
      { "textDrawUniversalBeamM", "Draw universal beam" },
      { "textDrawTBeamM", "Draw T beam" },
      { "textDrawLBeamM", "Draw L beam" },
      { "textDrawCBeamM", "Draw C beam" },
      { "textDrawPolygonMCommandM", "Draw polygon" },
      { "textDrawCircleMCommandM", "Draw circle" },
      { "textDrawRectangleMCommandM", "Draw rectangle" },
      { "textBtnVertexM", "Draw vertex" },
      { "textBtnEdgeM", "Draw edge" },
      { "textBtnMultilineM", "Draw multiline" },
      { "textBtnQuadCurveM", "Draw quadratic curve" },
      { "textBtnCubicCurveM", "Draw cubic curve" },
      { "textBtnArcM", "Draw arc" },
      { "textBtnMakeCrossSectionM", "Make face" },
      { "makeHole", "Make hole" },
      { "makeCircularHole", "Make circular hole" },
      { "makeRectangularHole", "Make rectangular hole" },
      { "removeHole", "Remove hole" },

      // Menu Cross Section
      { "menuCrossSection", "Cross section" },
      { "textSetLimitsM", "Set limits" },
      { "textFitLimitsM", "Fit limits" },
      { "textDiscretizeCrossSectionM", "Discretize" },
      { "textCrossSectionpropertiesM", "Properties" },
      { "textChangeColorM", "Change color" },
      { "textVerifyCS", "Verify model" },
      { "textExport", "Export model" },

      // Menu Discrete Cross Section
      { "menuDiscreteCrossSection", "Discrete cross section" },
      { "textDiscreteCrossSectionPropertiesM", "Properties" },
      { "textChooseCrossSectionMaterialsM", "Choose material" },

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
      { "lockZ", "Lock Z coordinate" },

      // Tool bars
      // NorthToollBar

      // file tool bar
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
      { "toolTipColorsSettings", "Colors settings" },
      { "toolTipLimitsSettings", "Limits settings" },

      // North tool bar
      { "toolTipSetLimits", "Set limits" },
      { "toolTipFitLimits", "Fit limits" },
      { "toolTipCrossSectionproperties", "Cross section properties" },
      { "toolTipDiscretizeCrossSection", "Discretize cross section" },
      { "toolTipChangeColor", "Change color" },
      { "toolTipChooseFacesMaterial", "Choose material" },
      { "tooltipVerifyCS", "Verify if the model is valid" },
      { "textCreateMaterial", "Create material" },

      // draw Tool Bar
      { "toolTipDrawRectangle", "Draw rectangle" },
      { "toolTipDrawPolygon", "Draw polygon" },
      { "toolTipDrawCircle", "Draw circle" },
      { "toolTipDrawUniversalBeam", "Draw universal beam" },
      { "toolTipDrawTBeam", "Draw T beam" },
      { "toolTipDrawLBeam", "Draw L beam" },
      { "toolTipDrawCBeam", "Draw C beam" },
      { "toolTipDrawPolygonMCommand", "Draw polygon" },
      { "toolTipDrawCircleMCommand", "Draw circle" },
      { "toolTipDrawRectangleMCommand", "Draw rectangle" },
      { "toolTipBtnVertex", "Draw vertex" },
      { "toolTipBtnEdge", "Draw edge" },
      { "toolTipBtnMultiline", "Draw multiline" },
      { "toolTipBtnQuadCurve", "Draw quadratic curve" },
      { "toolTipBtnCubicCurve", "Draw cubic curve" },
      { "toolTipBtnArc", "Draw arc" },
      { "toolTipBtnMakeCrossSection", "Make face" },

      // North tool bar (DiscreteCrossSectionInterface)
      { "toolTipDiscreteCrossSectionproperties", "Properties" },
      { "toolTipChooseCrossSectionMaterials", "Choose material" },
      { "toolTipShowMaterialInfo", "Show material information" },
      { "toolTipShowMaterialPointsLabel", "Show material points labels" },

      // WestToolBar

      // Select Tool Bar
      { "selectToolBarName", "Select" },
      { "toolTipSelect", "Select" },
      { "toolTipSelectWindow", "Select window" },
      { "toolTipSelectVertex", "Select only vertices" },
      { "toolTipSelectEdge", "Select only edges" },
      { "toolTipSelectFace", "Select only faces" },
      { "toolTipAllVerticesSelect", "Select all vertices" },
      { "toolTipAllEdgesSelect", "Select all edges" },
      { "toolTipAllFacesSelect", "Select all faces" },
      { "toolTipSelectAll", "Select all" },
      { "toolTipClearSelection", "Clear selection" },
      { "toolTipDelete", "Delete" },

      // Show toolbar
      { "showToolBarName", "" },
      { "menuShowHideName", "Show / hide" },
      { "toolTipShowVertices", "Show vertices" },
      { "toolTipShowEdges", "Show edges" },
      { "toolTipShowFaces", "Show faces" },
      { "toolTipShowVerticesCoords", "Show vertices coordinates" },
      { "toolTipShowVerticesLabel", "Show vertices label" },
      { "toolTipShowEdgesLabel", "Show edges label" },
      { "toolTipShowFacesLabel", "Show faces label" },
      { "toolTipShowSelection", "Show selection" },
      { "toolTipHideSelection", "Hide selection" },
      { "toolTipShowAll", "Show all" },
      { "toolTipShowDefaut", "Show default" },
      { "toolTipShowMatPointsCoords", "Show material points coordinates" },
      { "toolTipShowMatPointsLabel", "Show material points label" },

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
      { "toolTipXYPlane", "Projection in XY Plane" },
      { "toolTipXZPlane", "Projection in XZ Plane" },
      { "toolTipYZPlane", "Projection in YZ Plane" },
      { "toolTipPerspectiveSE", "SE Perspective" },
      { "toolTipPerspectiveSW", "SW Perspective" },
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
      // ChangeColorDialog
      { "dlgCCTitle", "Color settings" },
      { "dlgCCPanel", "Elements" },
      { "dlgCCLabelLine", "Line" },
      { "dlgCCLabelBody", "Body" },

      // ChooseFacesMaterialDialog
      { "dlgCFMTitle", "Choose material" },
      { "dlgCFMPFaces", "Faces" },
      { "dlgCFMBtnSelect", "Select" },
      { "dlgCFMPMaterials", "Materials" },
      { "dlgCFMBtnApply", "Apply" },
      { "dlgCFMBtnOk", "OK" },
      { "dlgCFMBtnCancel", "Cancel" },
      { "dlgCFMBtbCreateMaterial", "New" },
      { "dlgCFMBtbColor", "Color" },

      { "dlgShowMatInfoTitle", "Material information" },
      { "dlgShowMatInfo", "Points with the given material:" },
      { "dlgShowMatInfoSee", "See info" },

      // ChooseCrossSectionMaterialDialog
      { "dlgCCSMTitle", "Choose material" },
      { "dlgCCSMPPoints", "Points" },
      { "dlgCCSMBtnSelect", "Select" },
      { "dlgCCSMPMaterials", "Materials" },
      { "dlgCCSMBPP", "Pick points" },
      { "dlgCCSMBtnApply", "Apply" },
      { "dlgCCSMBtnOk", "OK" },
      { "dlgCCSMBtnCancel", "Cancel" },

      // CrossSectionPropertiesDialog
      { "dlgCSPTitle", "Properties" },
      { "dlgCSPPPanelArea", "Area" },
      { "dlgCSPPPanelInertia", "Moments of inertia" },
      { "dlgCSPPPanelFormFactors", "Form factors" },
      { "dlgCSPLLabelArea", "Area: " },
      { "dlgCSPBtnOk", "OK" },
      { "dlgCSPCentroid", "Centroid: " },
      { "dlgCSPCentroidals", "II) centroidals" },
      { "dlgCSPInertia", "Moments of inertia towards axis" },

      // DiscreteCrossSectionPropertiesDialog
      { "dlgDCSPTitle", "Properties" },
      { "dlgDCSPPPanelArea", "Area" },
      { "dlgDCSPPPanelInertia", "Moments of inertia" },
      { "dlgDCSPPPanelFormFactors", "Form factors" },
      { "dlgDCSPLLabelArea", "Area: " },
      { "dlgDCSPBtnOk", "OK" },

      // DiscretizeCrossSectionDialog
      { "dlgDCSTitle", "Discretize cross section" },
      { "dlgDCSPPanel", "Number of divisions" },
      { "dlgDCSLLabelX", "Divisions of axis x: " },
      { "dlgDCSLLabelY", "Divisions of axis y: " },
      { "dlgDCSLLabelZ", "Divisions of axis z: " },
      { "dlgDCSBtnOk", "OK" },
      { "dlgDCSBtnCancel", "Cancel" },

      // DrawCBeamDialog
      { "dlgDCBTitle", "Draw C-beam" },
      { "dlgDCBPPanel1", "Thickness" },
      { "dlgDCBPPanel2", "Length" },
      { "dlgDCBLLabelFlangeThickness", "Flange" },
      { "dlgDCBLLabelWebThickness", "Web" },
      { "dlgDCBLLabelFlangeLength", "Flange" },
      { "dlgDCBLLabelWebLength", "Web" },
      { "dlgDCBBtnOk", "OK" },
      { "dlgDCBBtnCancel", "Cancel" },

      // DrawCircleDialog
      { "dlgDCTitle", "Draw circle" },
      { "dlgDCPPanel1", "Center point" },
      { "dlgDCLLabelRay", "Ray" },
      { "dlgDCBtnOk", "OK" },
      { "dlgDCBtnCancel", "Cancel" },

      // DrawLBeamDialog
      { "dlgDLBTitle", "Draw L-beam" },
      { "dlgDLBPPanel1", "Thickness" },
      { "dlgDLBPPanel2", "Length" },
      { "dlgDLBLLabelFlangeThickness", "Flange" },
      { "dlgDLBLLabelWebThickness", "Web" },
      { "dlgDLBLLabelFlangeLength", "Flange" },
      { "dlgDLBLLabelWebLength", "Web" },
      { "dlgDLBBtnOk", "OK" },
      { "dlgDLBBtnCancel", "Cancel" },

      // DrawPolygonDialog
      { "dlgDPTitle", "Draw polygon" },
      { "dlgDPPPanel", "Point coordinates" },
      { "dlgDPBtnAddPoint", "Add point" },
      { "dlgDPBtnOk", "OK" },
      { "dlgDPBtnCancel", "Cancel" },

      // DrawRetangleDialog
      { "dlgDRTitle", "Draw rectangle" },
      { "dlgDRLLabelBase", "Base: " },
      { "dlgDRLLabelHeight", "Height: " },
      { "dlgDRBtnOk", "OK" },
      { "dlgDRBtnCancel", "Cancel" },

      // DrawTBeamDialog
      { "dlgDTBTitle", "Draw T-beam" },
      { "dlgDTBPPanel1", "Thickness" },
      { "dlgDTBPPanel2", "Length" },
      { "dlgDTBLLabelFlangeThickness", "Flange" },
      { "dlgDTBLLabelWebThickness", "Web" },
      { "dlgDTBLLabelFlangeLength", "Flange" },
      { "dlgDTBLLabelWebLength", "Web" },
      { "dlgDTBBtnOk", "OK" },
      { "dlgDTBBtnCancel", "Cancel" },

      // DrawUniversalBeamDialog
      { "dlgDUBTitle", "Draw universal beam" },
      { "dlgDUBPPanel1", "Thickness" },
      { "dlgDUBPPanel2", "Length" },
      { "dlgDUBLLabelFlangeThickness", "Flange" },
      { "dlgDUBLLabelWebThickness", "Web" },
      { "dlgDUBLLabelFlangeLength", "Flange" },
      { "dlgDUBLLabelWebLength", "Web" },
      { "dlgDUBBtnOk", "OK" },
      { "dlgDUBBtnCancel", "Cancel" },

      // SetLimitsDialog
      { "dlgSLTitle", "Set limits" },
      { "dlgSLPPanel", "New limits" },
      { "dlgSLLLabelX", "Limit x: " },
      { "dlgSLLLabelY", "Limit y: " },
      { "dlgSLLLabelZ", "Limit z: " },
      { "dlgSLBtnOk", "OK" },
      { "dlgSLBtnCancel", "Cancel" },

      // Warnings
      { "discretizeWarning", "The model doesn't contain a face." + "\n" },
      { "discretizeWarningTitle", "Invalid model" },
      { "discretizeWarningTitle2", "Valid model" },
      { "intersectionWarning1", "This cross section has areas intersecting each other." + "\n" },
      { "intersectionWarning2", "This cross section doesn't have areas intersecting each other." 
        + "\n" },
      { "intersectionWarning3", "This cross section's faces don't have vertices in common." 
        + "\n" },
      { "intersectionWarning4", "This cross section's faces have vertices in common." + "\n" },

  };

}
