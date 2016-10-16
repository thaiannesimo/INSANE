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

package br.ufmg.dees.insane.commons.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.prep<br>
 * Default (English) version.
 */
public class UiRichPrep extends ListResourceBundle {

  /** 
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      { "geometry", "Geometry" },
      { "mesh", "Mesh" },
      { "attributes", "Attributes" },

      // Menu Help
      { "mHelp", "Help" },
      { "mHelpTopics", "Help topics" },
      { "mLanguageS", "Language" },
      { "mBugReport", "Bug report" },
      { "mAbout", "About" },

      // Menu Help mnemonics
      { "mneHelp", "72" },
      { "mneHelpTopics", "72" },
      { "mneLanguageS", "76" },
      { "mneBugReport", "66" },
      { "mneAbout", "65" },

      // GUI
      { "gCoords", "Coordinates" },
      { "gGrid", "Grid" },
      { "gSnap", "Snap" },
      { "gKeyboard", "Keyboard" },
      { "gNotFound", "not found." },
      { "gIntFrameGeo", "Geometry:  " },
      { "gIntFrameMesh", "Mesh:  " },
      { "gWaitMessage", "Wait..." },
      { "uiShowAxisCoords", "Show axis" },

      // Save properties file
      { "cmSavingFile", "Error saving file" },

      // Menu File
      { "uiMnuFile", "File" },
      { "uiItemNew", "New" },
      { "uiOpen", "Open" },
      { "uiSave", "Save" },
      { "uiSave As", "Save as" },
      { "uiClose", "Close" },
      { "uiPrint", "Print" },
      { "uiExit", "Exit" },

      // Menu Modify
      { "uiMnuModify", "Modify" },
      { "uiParallel", "Copy in 3D" },
      { "uiCopyObj", "Copy" },
      { "uiMoveObj", "Move" },
      { "uiMove", "Move edges" },
      { "uiMoveNodes", "Move vertex" },
      { "uiJoin", "Join two edges" },
      { "uiReflexion", "Reflexion" },
      { "uiRotation", "Rotation" },
      { "uiScale", "Scale" },
      { "uiStretch", "Stretch / move" },
      { "uiRegion", "Make region" },
      { "uiMakeHole", "Insert poligonal hole" },
      { "uiMakeHoleCir", "Insert circular hole" },
      { "uiMakeHoleRet", "Inserir retangular hole" },
      { "uiRemoveHole", "Remove hole" },
      { "uiDivide", "Divide in N parts" },
      { "uiIsoMapping", "Isoparametric mapping by dividing the edge" },
      { "uiDivideFrame", "Divide frame element" },
      { "uiDivideBoundary", "Divide element boundary" },
      { "uiBreak", "Break at indicated position" },

      // Menu Model
      { "uiModel", "Model" },
      { "uiModel_DataStructute", "List the data structure (V, E, F)" },
      { "uiModel_CheckDate", "Verify the date consistence" },
      { "uiModel_BuiltFEM", "Build the finite elements model" },
      { "uiModel_ExportFEM", "Export the finite elements model" },

      // Menu Mesh
      { "uiMesh", "Mesh" },
      { "uiMesh_SetAttributes", "Define analysis model and attributes..." },
      { "uiMesh_MkMesh", "Make mesh (automatic boundaries)" },
      { "uiMesh_MkBoundary", "Define boundary to region" },
      { "uiMesh_DelBoundary", "Remove boundary from region" },
      { "uiMesh_MkRegion2", "Map. Transfinite lofting" },
      { "uiMesh_MkRegion3", "Map. Transfinite trilinear" },
      { "uiMesh_MkRegion4", "Map. Transfinite bilinear" },
      { "uiMesh_L2ToL3OrL4", "Transform L2 to L3/L4..." },
      { "uiMeshTriangulate", "Triangulate a region" },
      { "uiRemoveElem", "Remove node or element" },

      // Menu Node
      { "uiFem_Node", "Node" },
      { "uiFem_NodeAtt", "Node attributes..." },
      { "uiFem_Restraints", "Restraints" },
      { "uiFem_PreDisplac", "Pre-displacements" },
      { "uiFem_Spring", "Springs" },

      // Menu Element
      { "uiFem_Element", "Element" },
      { "uiFem_MaterialList", "Define material list..." },
      { "uiFem_EnrichmentList", "Set list enrichment..." },
      { "uiFem_SectionList", "Define section list..." },
      { "uiFem_EndReleases", "End releases" },
      { "uiFem_TempChanges", "Temperature changes" },
      { "uiFem_PreStrains", "Pre-strains" },
      { "uiFem_IniEquiNodeForces", "Initial equivalent nodal forces" },
      { "uiFem_ElasticConnec", "Elastic connections" },
      { "uiFem_ElemAtt", "Element attributes..." },

      // Menu Load
      { "uiFem_Load", "Loads" },
      { "uiFem_Combin", "Define loadings and combinations..." },
      { "uiFem_NForces", "Apply concentrated loads at node" },
      { "uiFem_ECForces", "Apply concentrated loads at frame elements" },
      { "uiFem_PECForces", "Apply concentrated loads at edge of plane elements" },
      { "uiFem_EDForces", "Apply line loads at frame elements" },
      { "uiFem_PEDForces", "Apply line loads at edge of plane elements" },
      { "uiFem_EPlnLoad", "Apply line loads at plane elements" },
      { "uiFem_ESForces", "Apply area loads at plane elements" },
      { "uiFem_EPtForces", "Apply concentrated loads inside of plane elements" },

      // Menu Break
      { "uiMnuBreak", "Break" },
      { "uiBreakAt", "the edge at vertex indicated." },
      { "uiBreakRelative", "the edge at indicated position..." },
      { "uiBreakAtLineInters", "at intersection of two edges." },

      // Menu Inquiry
      { "uiMnuInquiry", "Inquiry" },
      { "uiDistance", "Verify distance between vertices" },
      { "uiSelectElement", "Information about the selected object" },
      { "uiPlanarSubdivision", "List the model's data..." },

      // Menu Window
      { "uiMnuWindow", "Window" },
      { "uiCascade", "Cascade" },
      { "uiTile", "Tile" },

      // Menu Settings
      { "uiMnuSettings", "Settings" },
      { "uiShowAxis", "XYZ axis" },
      { "uiToolBars", "Toolbars" },
      { "uiGridSpacing", "Grid" },
      { "uiDrawingArea", "Drawing area" },
      { "uiVEF", "Vertex / edge / face" },
      { "uiFVEF", "Vertex / edge" },
      { "uiColors", "Colors" },

      // Menu Draw
      { "uiMnuDraw", "Draw" },
      { "uiBuildUpStructures", "Structures" },
      { "uiVertex", "Point" },
      { "uiEdge", "Line" },
      { "uiFace", "Retangular region" },
      { "uiFaceC", "Circular region" },
      { "uiPolyline", "Polyline" },
      { "uiRectangle", "Rectangle" },
      { "uiQuadraticCurve", "Quadratic curve" },
      { "uiCubicCurve", "Cubic curve" },
      { "uiL3Curve", "L3 curve" },
      { "uiL4Curve", "L4 curve" },
      { "uiCircle", "Circle" },
      { "uiArc", "Arc (center, start, end" },
      { "uiZPlane", "Lock Z = " },
      { "uiWall", "Wall" },
      { "uiSlab", "Slab" },
      { "uiSphericalD", "Spherical dome" },
      { "uiPlaneShell", "Plane shell" },
      { "uiCylindricalShell", "Cylindrical shell" },
      { "uiSection", "Section" },
      { "uiFWall", "Frame wall" },
      { "uiFSlab", "Frame slab" },
      { "uiFSphericalD", "Frame spherical dome" },
      { "uiFPlaneShell", "Frame plane shell" },
      { "uiFCylindricalShell", "Frame cylindrical shell" },
      { "uiFSection", "Frame section" },
      { "uiPFrame", "Plane frame" },
      { "uiSFrame", "Space frame" },
      { "uiGrid", "Grid" },
      { "uiBeam", "Beam" },
      { "uiPTruss", "Pratt truss" },
      { "uiRPTruss", "Rectangular Pratt truss" },
      { "uiHTruss", "Howe truss" },
      { "uiRHTruss", "Rectangular Howe truss" },

      // Menu Edit
      { "uiMnuEdit", "Edit" },
      { "uiUndo", "Undo" },
      { "uiRedo", "Redo" },
      { "uiCut", "Cut" },
      { "uiCopy", "Copy" },
      { "uiPaste", "Paste" },
      { "uiErase", "Erase" },
      { "uiCancel", "Cancel" },

      // Menu Select
      { "uiMnuSelect", "Select" },
      { "uiSelect", "One by one" },
      { "uiSelectBoundary", "Select boundary" },
      { "uiSelectByLine", "Select by line" },
      { "uiSelectByWindow", "Select by window" },
      { "uiSelectByName", "Select by name" },
      { "uiSelectAllFaces", "Select all regions" },
      { "uiSelectAllEdges", "Select all Edges" },
      { "uiSelectAllVertex", "Select all vertex" },
      { "uiSelectAllNodes", "All nodes" },
      { "uiSelectAllBarElem", "All frame elements" },
      { "uiSelectAllParElem", "All plane elements." },
      { "uiSelectAllBoundary", "All boundaries" },
      { "uiSelectAll", "Select all" },
      { "uiUnselectAll", "Remove selection" },

      // Menu View
      { "uiMnuView", "View" },
      { "uiAddView", "Add a view" },
      { "uiModelsAndViews", "Models and views..." },
      { "uiShowSelected", "Show only the selected" },
      { "uiHideSelected", "Hide the selected" },
      { "uiShowAll", "Show all" },
      { "uiPan", "Pan" },
      { "uiWindow", "Zoom window" },
      { "uiIn", "Zoom in" },
      { "uiOut", "Zoom out" },
      { "uiExtents", "Zoom extents" },
      { "uiAll", "Zoom all" },
      { "uiLast", "Zoom previous" },
      { "uiRedraw", "Redraw" },
      { "uiProjectionXY", "Projection in XY plane" },
      { "uiProjectionXZ", "Projection in XZ plane" },
      { "uiProjectionYZ", "Projection in YZ plane" },
      { "uiIsometricSWView", "SW perspective" },
      { "uiIsometricSEView", "SE perspective" },
      { "uiRotateinXaxis", "Rotate in X axis" },
      { "uiRotateinYaxis", "Rotate in Y axis" },
      { "uiRotateinZaxis", "Rotate in Z axis" },
      { "uiTransfor", "Transformations..." },
      { "uiAngIncr", "Angle increment" },
      { "uiViewScale", "Scale" },
      { "uiViewSpin", "Rotate at XY plane" },
      { "uiViewRotation", "Rotation" },

      // ToolBars
      { "uiFileToolBar", "File" },
      { "uiSelectToolBar", "Selection" },
      { "uiZoomToolBar", "Zoom" },
      { "uiViewToolBar", "View" },
      { "uiDrawToolBar", "Draw" },
      { "uiModifyToolBar", "Modify" },
      { "uiInquiryToolBar", "Inquiry" },
      { "uiSettingsToolBar", "Settings" },
      { "uiWorkPlaneToolBar", "Work plane" },
      { "uiSecMatToolBar", "Sections/materials" },

      // ToolBars Show
      { "uiShowNodeLabels", "Show the nodes id." },
      { "uiShowNodeCoords", "Show the nodes coordinates." },
      { "uiShowElementCoords", "Show the elements id." },
      { "uiShowSectionId", "Show the cross sections id." },

      // Builded-Up Show
      { "uiBuildedUpStructures", "Built-up structures" },
      { "uiBeam", "Beam" },
      { "uiFrame", "Frame" },
      { "uiTruss", "Truss" },
      { "uiGrid", "Grid" },

      // ------------------------------------------------------------------------------
      // Buttons
      // ------------------------------------------------------------------------------

      // Buttons Ok / Cancel
      { "btnOk", "Ok" },
      { "btnCancel", "Cancel" },
      { "btnApply", "Apply" },
      { "btnUpdate", "Update" },
      { "btnClose", "Close" },
      { "btnExample", "Example" },
      { "btnChangeColor", "Change..." },
      { "btnNew", "New..." },
      { "btnModify", "Modify..." },
      { "btnRemove", "Remove" },
      { "btnRemove...", "Remove..." },
      { "btnRemovePtLoad", "Remove point load" },
      { "btnAdd", "Add" },
      { "btnAdd...", "Add..." },
      { "btnAddPtLoad", "Add point load" },
      { "btnCoords...", "X,Y,Z..." },
      { "btnClearLoads...", "Clear..." },

      // Modules buttons
      { "modGeometry", "Geometry" },
      { "modMesh", "Mesh" },
      { "modProcessor", "Processor" },
      { "modPostProcessor", "Post-processor" },

      // ------------------------------------------------------------------------------
      // Dialogs
      // ------------------------------------------------------------------------------

      // Dialog messages
      { "dlgAlertMsg1", "Alert message" },
      { "dlgAlertMsg2", "A value is not valid. Verify!" },
      { "dlgAlertMsg3", "Alert message : Set the path!" },
      { "dlgErrorMsg", "Error message." },
      { "dlgInfoMsg", "Information" },
      { "dlgSelectMsg", "Select any elements." },
      { "dlgSelectNode", "Select any nodes." },
      { "dlgSelectFramedEl", "Select any framed elements." },
      { "dlgSelectEl", "Select framed elements." },
      { "dlgSelectPlaneEl", "Select any plane elements." },
      { "dlgSelect1PlaneEl", "Select only one plane element." },
      { "dlgSelectFace", "Select two faces to make a hole." },
      { "dlgSelectHole", "Select the hole that will be removed." },
      { "dlgExistFace", "Already exist a face or hole inside this bondary." },
      { "dlgSelectEdge", "Select one edge to divide." },

      { "NotImplemented", "It's not implemented yet." },

      // Bug report dialog
      { "bug1", "For comments, feedback and bug reports, please send a mail to:" },
      { "bug2", "INSANE bug report" },

      // AboutDialog
      { "aboutClose", "Close" },
      { "aboutTitle", "About INSANE" },

      // Dialog Model Name
      { "dlgModelName_msg0", "New folder and new geometric model" },
      { "dlgModelName_msg1", "Model " },
      { "dlgModelName_msg2", "Name" },
      { "dlgModelName_msg3", "Already exist a model with this name." },
      { "dlgModelName_msg4", "Mesh " },
      { "dlgModelName_msg5", "Unnamed" },

      // Mirror Dialog
      { "dlgMirror_msg1", "Mirror" },
      { "dlgMirror_msg2", "Position the mirror at axis" },
      { "dlgMirror_msg3", "Delete the original objects." },
      { "dlgMirror_msg4", "Plane of the mirror" },
      { "dlgMirror_msg5", "Details" },

      // Work Plane Dialog
      { "dlgWorkPlane_msg1", "Drawing plane" },
      { "dlgWorkPlane_msg2", "Put the plane at" },
      { "dlgWorkPlane_msg3", "Drawing at plane" },
      { "dlgWorkPlane_msg4", "Details" },

      // Rotate Dialog
      { "dlgRotate_msg1", "Rotation" },
      { "dlgRotate_msg2", "Rotation angle:" },
      { "dlgRotate_msg3", "Delete the original objects." },
      { "dlgRotate_msg4", "Rotate axis" },
      { "dlgRotate_msg5", "Axis position" },
      { "dlgRotate_msg6", "Details" },
      { "dlgRotate_msg7", "degrees" },

      // Scale Dialog
      { "dlgScale_msg1", "Scale" },
      { "dlgScale_msg2", "Scale factor" },
      { "dlgScale_msg3", "Base point" },
      { "dlgScale_msg4", "Uniform scale" },

      // ModelSelection Dialog
      { "dlgMdlSelect_msg1", "Models and views" },
      { "dlgMdlSelect_msg2", "The current model is  " },
      { "dlgMdlSelect_msg3", "New view" },
      { "dlgMdlSelect_msg4", " views" },
      { "dlgMdlSelect_msg5", "One view" },
      { "dlgMdlSelect_msg6", "was added to" },
      { "dlgMdlSelect_msg7", "A model must be selected." },
      { "dlgMdlSelect_msg8", "A view must be selected." },
      { "dlgMdlSelect_msg9", "The view " },
      { "dlgMdlSelect_msg10", "was brought to front." },
      { "dlgMdlSelect_msg11", "Rename" },
      { "dlgMdlSelect_msg12", "to" },
      { "dlgMdlSelect_msg13", "Rename the view" },
      { "dlgMdlSelect_msg14", "was renamed to" },
      { "dlgMdlSelect_msg15", "The command that renames the view was canceled." },
      { "dlgMdlSelect_msg16", "was removed from model" },
      { "dlgMdlSelect_msg17", "All views from" },
      { "dlgMdlSelect_msg18", "was closed." },
      { "dlgMdlSelect_msg19", " models " },
      { "dlgMdlSelect_msg20", "options" },
      { "dlgMdlSelect_btn1", "New view..." },
      { "dlgMdlSelect_btn2", "Bring to front" },
      { "dlgMdlSelect_btn3", "Rename..." },
      { "dlgMdlSelect_btn4", "Close view" },
      { "dlgMdlSelect_btn5", "Close all" },
      { "dlgMdlSelect_btn6", "Close model" },
      { "dlgMdlSelect_btn7", "New model..." },

      // BeamGenerator Dialog
      { "dlgBeamGen_msg1", "Beam generator" },
      { "dlgBeamGen_msg2", "Base point" },
      { "dlgBeamGen_msg3", "Base point ID" },
      { "dlgBeamGen_msg4", "Coord X" },
      { "dlgBeamGen_msg5", "Coord Y" },
      { "dlgBeamGen_msg6", "Coord Z" },
      { "dlgBeamGen_msg7", "Length" },
      { "dlgBeamGen_msg8", "Openings number" },
      { "dlgBeamGen_msg9", "Base point" },
      { "dlgBeamGen_msg10", "Base point ID" },
      { "dlgBeamGen_msg11", "Features" },

      // FrameGenerator Dialog
      { "dlgFrameGen_msg1", "Frame generator" },
      { "dlgFrameGen_msg2", "Number of columns" },
      { "dlgFrameGen_msg3", "Number of levels" },
      { "dlgFrameGen_msg4", "Number of Z planes" },
      { "dlgFrameGen_msg5", "Width" },
      { "dlgFrameGen_msg6", "Height" },
      { "dlgFrameGen_msg7", "Deep" },
      { "dlgFrameGen_msg8", "Features" },
      { "dlgFrameGen_msg9", "Start at" },
      { "dlgFrameGen_msg10", "Plane frame" },
      { "dlgFrameGen_msg11", "Space frame" },
      { "dlgFrameGen_msg12", "Example" },

      // GridGenerator Dialog
      { "dlgGridGen_msg1", "Grid fenerator" },
      { "dlgGridGen_msg2", "divide at" },
      { "dlgGridGen_msg3", "divide at" },
      { "dlgGridGen_msg4", "Lx" },
      { "dlgGridGen_msg5", "Lz" },
      { "dlgGridGen_msg6", "Features" },
      { "dlgGridGen_msg7", "Start at" },
      { "dlgGridGen_msg8", "parts.  Esp X =" },
      { "dlgGridGen_msg9", "parts.  Esp Z =" },
      { "dlgGridGen_msg10", "Make regions between edges." },
      { "dlgGridGen_msg11", "Update esp." },
      { "dlgGridGen_msg12", "Open grid" },
      { "dlgGridGen_msg13", "Closed grid" },

      // TrussGenerator Dialog
      { "dlgTrussGen_msg1", "Truss generator" },
      { "dlgTrussGen_msg2", "Number of panels" },
      { "dlgTrussGen_msg3", "Panel width" },
      { "dlgTrussGen_msg4", "Panel height" },
      { "dlgTrussGen_msg5", "Warren truss" },
      { "dlgTrussGen_msg6", "Features" },
      { "dlgTrussGen_msg7", "Start at" },
      { "dlgTrussGen_msg8", "Triangular" },
      { "dlgTrussGen_msg9", "Retangular" },
      { "dlgTrussGen_msg10", "Howe truss" },
      { "dlgTrussGen_msg11", "Pratt truss" },

      // LimitsSetting Dialog
      { "dlgLimDialog_msg0", "Drawing area" },
      { "dlgLimDialog_msg1", "Limits of the drawing" },
      { "dlgLimDialog_msg2", "X start" },
      { "dlgLimDialog_msg3", "Y start" },
      { "dlgLimDialog_msg4", "Width" },
      { "dlgLimDialog_msg5", "Height" },
      { "dlgLimDialog_msg6", "Colors" },
      { "dlgLimDialog_msg7", "Grid" },
      { "dlgLimDialog_msg8", "Background" },

      // Grid Dialog
      { "dlgGrid_msg1", "Grid" },
      { "dlgGrid_msg2", "Grid dimension" },
      { "dlgGrid_msg3", "Color" },
      { "dlgGrid_msg4", "Width" },
      { "dlgGrid_msg5", "Height" },

      // Axis Dialog
      { "dlgAxis_msg1", "Axis XYZ" },
      { "dlgAxis_msg2", "Visible" },
      { "dlgAxis_msg3", "Position" },
      { "dlgAxis_msg4", "At model's baricenter" },
      { "dlgAxis_msg5", "Size" },
      { "dlgAxis_msg6", "Features" },

      // Colors Dialog
      { "dlgColors_msg1", "Colors settings" },
      { "dlgColors_msg2", "Colors" },
      { "dlgColors_msg3", "Elements" },
      { "dlgColors_msg4", " vertex" },
      { "dlgColors_msg5", " control points" },
      { "dlgColors_msg6", " edges" },
      { "dlgColors_msg7", " closed faces" },
      { "dlgColors_msg8", " Id faces" },
      { "dlgColors_msg9", " drawing area" },
      { "dlgColors_msg10", " grid" },
      { "dlgColors_msg11", " selections" },
      { "dlgColors_msg12", " open faces" },

      // BreakAt Dialog
      { "dlgBreakAt_msg0", "Break at edge " },
      { "dlgBreakAt_msg1", "Insert" },
      { "dlgBreakAt_msg2", "Information" },
      { "dlgBreakAt_msg3", "Features" },
      { "dlgBreakAt_msg4", "Lenght" },
      { "dlgBreakAt_msg5", "Start" },
      { "dlgBreakAt_msg6", "End" },
      { "dlgBreakAt_msg7", "Distance" },
      { "dlgBreakAt_msg8", "Half" },
      { "dlgBreakAt_msg9", "Reference" },
      { "dlgBreakAt_msg10", "Start vertex" },
      { "dlgBreakAt_msg11", "End vertex" },
      { "dlgBreakAt_msg12", "Relative distance > edge's lenght." },
      { "dlgBreakAt_msg13", "The value in not valid. Verify." },
      { "dlgBreakAt_msg14", "The edge was broken." },
      { "dlgBreakAt_msg15", "Select the edge to break." },
      { "dlgBreakAt_msg16", "Break this edge at intersection." },
      { "dlgBreakAt_msg17", "Select the edge to break and a vertex over it." },

      // OffSet Dialog
      { "dlgOffSet_msg1", "Offset" },
      { "dlgOffSet_msg2", "Distance (+/-)" },
      { "dlgOffSet_msg3", "Num. of copies" },
      { "dlgOffSet_msg4", "Features" },
      { "dlgOffSet_msg5", "Offset:  axis [ " },
      { "dlgOffSet_msg6", " ]  /  distance [ " },
      { "dlgOffSet_msg7", "vertex overlap edges." },
      { "dlgOffSet_msg8", "Axis" },

      // Divide Dialog
      { "dlgDivide_msg1", "Divide" },
      { "dlgDivide_msg2", "Segments" },
      { "dlgDivide_msg3", "Divide into" },
      { "dlgDivide_msg4", "Features" },
      { "dlgDivide_msg5", "Only insert vertex" },
      { "dlgDivide_msg6", "Break at intersections" },
      { "dlgDivide_msg7", "The value is not an integer." },

      // DivideInL3OrL4 Dialog
      { "dlgL3OrL4_msg1", "Tranform L2" },
      { "dlgL3OrL4_msg2", "New element" },
      { "dlgL3OrL4_msg3", "with 3 nodes" },
      { "dlgL3OrL4_msg4", "with 4 nodes" },
      { "dlgL3OrL4_msg5", "The selected element isn't L2!" },

      // Draw Circle Dialog
      { "dlgCircle_msg1", "Circle" },
      { "dlgCircle_msg2", "Radius =" },
      { "dlgCircle_msg3", "Dimension" },

      // Draw Rectangle Dialog
      { "dlgRectangle_msg1", "Rectangle" },
      { "dlgRectangle_msg2", "Dimension" },
      { "dlgRectangle_msg3", "Width" },
      { "dlgRectangle_msg4", "   height" },

      // Analisys Model Dialog
      { "dlgAnalysis_msg0", "Analysis model" },
      { "dlgAnalysis_msg1", "Beam" },
      { "dlgAnalysis_msg2", "Plane frame" },
      { "dlgAnalysis_msg3", "Plane truss" },
      { "dlgAnalysis_msg4", "Grid" },
      { "dlgAnalysis_msg5", "Space frame" },
      { "dlgAnalysis_msg6", "Space truss" },
      { "dlgAnalysis_msg7", "Plane stress" },
      { "dlgAnalysis_msg8", "Plane strain" },
      { "dlgAnalysis_msg9", "Axisymmetric" },
      { "dlgAnalysis_msg10", "Euler space frame" },
      { "dlgAnalysis_msg11", "Timoshenko space frame" },
      { "dlgAnalysis_msg12", "Reissner Mindlin thick plate" },
      { "dlgAnalysis_msg13", "Reissner Mindlin thin plate with reduced integration" },
      { "dlgAnalysis_msg14", "Reissner Mindlin thin plate with selected integration" },
      { "dlgAnalysis_msg15", "Reissner Mindlin thin plate with substitutive shear strain" },
      { "dlgAnalysis_msg16", "Reissner Mindlin thin plate with heterosis" },
      { "dlgAnalysis_msg17", "Reissner Mindlin thin plate with heterosis and reduced integration" },
      { "dlgAnalysis_msg18", "Kirchhoff thin plate with MZC element and numerical integration" },
      { "dlgAnalysis_msg19", "Kirchhoff thin plate with MZC and analytical integration" },
      { "dlgAnalysis_msg20", "Kirchhoff thin plate with BFS element and numerical integration" },
      { "dlgAnalysis_msg21", "Kirchhoff thin plate with BFS element and analyticall integration" },
      { "dlgAnalysis_msg22", "Kirchhoff thin plate with CKZ element and numerical integration" },
      { "dlgAnalysis_msg23", "Kirchhoff thin plate with CKZ element and analyticall integration" },
      { "dlgAnalysis_msg24", "Kirchhoff thin plate with Cowper element and numerical integration" },
      { "dlgAnalysis_msg25", "Kirchhoff thin plate with Cowper element and"
        + " analytical integration" },
      { "dlgAnalysis_msg26", "1D straight line" },
      { "dlgAnalysis_msg27", "2D straight line" },
      { "dlgAnalysis_msg28", "3D straight line" },
      { "dlgAnalysis_msg29", "Solid" },
      { "dlgAnalysis_msg30", "Micropolar continua plane stress" },
      { "dlgAnalysis_msg31", "Micropolar continua plane strain" },

      { "dlgAnalysis_msg1001", "Timoshenko space frame + Reissner Mindlin thick plate" },
      { "dlgAnalysis_msg1002", "Euler space frame + Kirchhoff thin plate with MZC element" },
      { "dlgAnalysis_msg1003", "Plane frame + Plane stress" },

      { "dlgAnalysis_msg99", "For the analysis model: " },
      { "dlgAnalysis_msg100", "\nit's not possible to combine elements." },
      { "dlgAnalysis_msg101", "\n\nRemove the frame elements." },
      { "dlgAnalysis_msg102", "\n\nRemove the plane elements." },
      { "dlgAnalysis_msg103", "\nthe Model needs to have frame and plane elements." },

      { "dlgAnalysis_msg104", "The elements found in the mesh aren't " 
        + "\nvalid to this analysis model." },

      { "dlgAnalysis_msg105",
          "\n\nChoose another analysis model or remake the mesh" 
        + "\nwith elements of the type: " },

      { "dlgAnalysis_msg201", "Elements group" },
      { "dlgAnalysis_msg202", "Framed elements" },
      { "dlgAnalysis_msg203", "Reissner Mindlin plates" },
      { "dlgAnalysis_msg204", "Kirchhoff plates" },
      { "dlgAnalysis_msg205", "Plane elements" },
      { "dlgAnalysis_msg206", "Unidimensional elements" },
      { "dlgAnalysis_msg207", "Combined elements" },

      { "dlgAnalysis_msg301", "Analysis type" },
      { "dlgAnalysis_msg302", "Verify solution x analysis model" },

      { "dlgAnalysis_msg401", "Element analysis model" },

      // Vertex, Edge, Face Dialog
      { "dlgVEF_msg0", "Element settings" },
      { "dlgVEF_msg1", "Vertex / nodes" },
      { "dlgVEF_msg2", "Edges / frame" },
      { "dlgVEF_msg3", "Faces / elem." },
      { "dlgVEF_msg4", "Id on" },
      { "dlgVEF_msg5", "Show coords" },
      { "dlgVEF_msg6", "Selectable" },
      { "dlgVEF_msg7", "Show control points" },
      { "dlgVEF_msg8", "None" },
      { "dlgVEF_msg9", "Transparent" },
      { "dlgVEF_msg10", "Opaque" },
      { "dlgVEF_msg11", "Fonte size" },
      { "dlgVEF_msg12", "Mark size" },
      { "dlgVEF_msg13", "Fill Type" },
      { "dlgVEF_msg14", "Color of the vertex / nodes" },
      { "dlgVEF_msg15", "Color of the edes / frames" },
      { "dlgVEF_msg16", "Color of the faces / elements" },
      { "dlgVEF_msg17", "Any font size is not valid. Verify." },
      { "dlgVEF_msg18", "Increments" },

      // Node Attributes Dialog
      { "dlgNodeAttr_msg0", "Node attributes" },
      { "dlgNodeAttr_msg1", "Restraints" },
      { "dlgNodeAttr_msg2", "Spring" },
      { "dlgNodeAttr_msg3", "Mass" },
      { "dlgNodeAttr_msg4", "Constraints" },
      { "dlgNodeAttr_msg5", "Pre-displacements" },
      { "dlgNodeAttr_msg6", "Angle" },
      { "dlgNodeAttr_msg7", "Restraints displacement at X direction" },
      { "dlgNodeAttr_msg8", "Restraints displacement at Y direction" },
      { "dlgNodeAttr_msg9", "Restraints displacement at Z direction" },
      { "dlgNodeAttr_msg10", "Restraints rotation around X axis" },
      { "dlgNodeAttr_msg11", "Restraints rotation around Y axis" },
      { "dlgNodeAttr_msg12", "Restraints rotation around Z axis" },
      { "dlgNodeAttr_msg13", "Kx:  spring translation at X" },
      { "dlgNodeAttr_msg14", "Ky:  spring translation at Y" },
      { "dlgNodeAttr_msg15", "Kz:  spring translation at Z" },
      { "dlgNodeAttr_msg16", "Krx:  spring rotation at X" },
      { "dlgNodeAttr_msg17", "Kry:  spring rotation at Y" },
      { "dlgNodeAttr_msg18", "Krz:  spring rotation at Z" },
      { "dlgNodeAttr_msg19", "Dx:  displacement X" },
      { "dlgNodeAttr_msg20", "Dy:  displacement Y" },
      { "dlgNodeAttr_msg21", "Dz:  displacement Z" },
      { "dlgNodeAttr_msg22", "Rx: rotation em X" },
      { "dlgNodeAttr_msg23", "Ry: rotation em Y" },
      { "dlgNodeAttr_msg24", "Rz: rotation em Z" },
      { "dlgNodeAttr_msg25", "Msx:  direction X" },
      { "dlgNodeAttr_msg26", "Msy:  direction Y" },
      { "dlgNodeAttr_msg27", "Msz:  direction Z" },
      { "dlgNodeAttr_msg28", "Msrx: rotation at X" },
      { "dlgNodeAttr_msg29", "Msry: rotation at Y" },
      { "dlgNodeAttr_msg30", "Msrz: rotation at Z" },
      { "dlgNodeAttr_msg31", "Cx:  direction X" },
      { "dlgNodeAttr_msg32", "Cy:  direction Y" },
      { "dlgNodeAttr_msg33", "Cz:  direction Z" },
      { "dlgNodeAttr_msg34", "Crx: rotation at X" },
      { "dlgNodeAttr_msg35", "Cry: rotation at Y" },
      { "dlgNodeAttr_msg36", "Crz: rotation at Z" },
      { "dlgNodeAttr_msg37", "x / X: angle between axis local x and global X" },
      { "dlgNodeAttr_msg38", "y / Y: angle between axis local y and global Y" },
      { "dlgNodeAttr_msg39", "z / Z: angle between axis local z and global Z" },
      { "dlgNodeAttr_msg40", "Wxx: bend at X" },
      { "dlgNodeAttr_msg41", "Wxy: twisting bend" },
      { "dlgNodeAttr_msg42", "Wyy: bend at Y" },
      { "dlgNodeAttr_msg43", "Bends" },
      { "dlgNodeAttr_msg44", "Enrichment" },

      // Cross Section Dialog
      { "dlgCrossSec_msg0", "Cross section" },
      { "dlgCrossSec_msg1", "Section list" },
      { "dlgCrossSec_msg2", "Properties" },
      { "dlgCrossSec_msg3", "Options" },
      { "dlgCrossSec_msg4", "Name" },
      { "dlgCrossSec_msg5", "Section" },
      { "dlgCrossSec_msg6", "Remove the section: " },
      { "dlgCrossSec_msg7", "New section" },
      { "dlgCrossSec_msg8", "A section with this name already exists." },
      { "dlgCrossSec_msg9", "Type" },
      { "dlgCrossSec_msg10", "Generic" },
      { "dlgCrossSec_msg11", "Rectangular" },
      { "dlgCrossSec_msg12", "Discrete" },
      { "dlgCrossSec_msg13", "Thickness" },
      { "dlgCrossSec_msg14", "Layers" },
      { "dlgCrossSec_msg15", "Options" },
      { "dlgCrossSec_msg16", "Generic section." },
      { "dlgCrossSec_msg17", "Retangular section ( b, h = ? )" },
      { "dlgCrossSec_msg18", "Circular section ( R = ? )" },
      { "dlgCrossSec_msg19", "Shape I ( bf, tf, h, tw = ? )" },
      { "dlgCrossSec_msg20", "Section generate by an editor." },
      { "dlgCrossSec_msg21", "Section with only one layer ( t = ? )." },
      { "dlgCrossSec_msg22", "Section with more layers ( t = t1+t2+...tn )." },
      { "dlgCrossSec_msg23", "Dimensions" },
      { "dlgCrossSec_msg24", "Circular" },
      { "dlgCrossSec_msg25", "Shape I" },
      { "dlgCrossSec_msg26", "None" },
      { "dlgCrossSec_msg27", "Name on" },
      { "dlgCrossSec_msg28", "The list of sections was brought up to date." },
      { "dlgCrossSec_msg29", "Microplane section" },
      { "dlgCrossSec_msg30", "Microplane" },
      { "dlgCrossSec_msg31", "This section is being used, can not be removed!" },

      // Section Generic Dialog
      { "dlgSecGeneric_msg1", "Section area" },
      { "dlgSecGeneric_msg2", "Torsion moment of inertia ( Ix )" },
      { "dlgSecGeneric_msg3", "Bending moment of inertia ( Iy )" },
      { "dlgSecGeneric_msg4", "Bending moment of inertia ( Iz )" },
      { "dlgSecGeneric_msg5", "Height of section" },
      { "dlgSecGeneric_msg6", "Form factor related to Y" },
      { "dlgSecGeneric_msg7", "Form factor related to Z" },

      // Section Thickness Dialog
      { "dlgSecThickness_msg1", "Thickness" },

      // Section Microplane Dialog
      { "dlgSecMicroplane_msg1", "Num microplanes" },
      { "dlgSecMicroplane_msg2", "Radius" },
      { "dlgSecMicroplane_msg3", "Thickness" },

      // Section Layers Dialog
      { "dlgSecLayers_msg1", "L" },
      { "dlgSecLayers_msg2", "Layers" },
      { "dlgSecLayers_msg3", "Choose..." },

      // Material Dialog
      { "dlgMaterial_msg0", "Material" },
      { "dlgMaterial_msg1", "Material media" },
      { "dlgMaterial_msg2", "Included in model" },
      { "dlgMaterial_msg3", "Properties" },
      { "dlgMaterial_msg4", "Options" },
      { "dlgMaterial_msg5", "Description" },
      { "dlgMaterial_msg6", "Value" },
      { "dlgMaterial_msg7", "Remove the material:  " },
      { "dlgMaterial_msg8", "New material" },
      { "dlgMaterial_msg9", "Name" },
      { "dlgMaterial_msg10", "A material with this name already exist." },
      { "dlgMaterial_msg11", "This field needs a real number." },
      { "dlgMaterial_msg12", "Not defined yet." },
      { "dlgMaterial_msg13", "The materials wasn't defined yet!" },
      { "dlgMaterial_msg14", "This material is being used, can not be removed!" },
      { "dlgMaterial_msg15", "None" },

      // Description of non-local enrichment functions
      { "dlgNonLocalFunction_msg0", "Static non-linear functions" },
      { "dlgNonLocalFunction_msg1", "Functions media" },
      { "dlgNonLocalFunction_msg2", "Included in model" },
      { "dlgNonLocalFunction_msg3", "Properties" },
      { "dlgNonLocalFunction_msg4", "Options" },
      { "dlgNonLocalFunction_msg5", "Description" },
      { "dlgNonLocalFunction_msg6", "Value" },
      { "dlgNonLocalFunction_msg7", "Remove the function  " },
      { "dlNonLocalFunction_msg8", "New function" },
      { "dlgNonLocalFunction_msg9", "Function Label" },
      { "dlgNonLocalFunction_msg10", "A function with this name already exists." },
      { "dlgvNonLocalFunction_msg11", "This field needs a real number." },
      { "dlgNonLocalFunction_msg12", "Not defined yet." },
      { "dlgNonLocalFunction_msg13", "The function wasn't defined yet!" },
      { "dlgNonLocalFunction_msg14", "This function is being used, can not be removed!" },
      { "dlgNonLocalFunction_msg15", "None" },

      // Enrichment Dialog
      { "dlgEnrichment_msg0", "Polynomial" },
      { "dlgEnrichment_msg1", "Global-local" },
      { "dlgEnrichment_msg2", "Crack" },
      { "dlgEnrichment_msg3", "Set enrichment" },
      { "dlgEnrichment_msg4", "Types of enrichment" },
      { "dlgEnrichment_msg5", "Monomials" },
      { "dlgEnrichment_msg6", "Number of monomials:" },
      { "dlgEnrichment_msg7", "Enter a valid number." },

      // Loading Dialog
      { "dlgLoading_msg0", "Loading and combination" },
      { "dlgLoading_msg1", "Name/description" },
      { "dlgLoading_msg2", "Choose..." },
      { "dlgLoading_msg3", "Options" },
      { "dlgLoading_msg4", "Remove loading:  " },
      { "dlgLoading_msg5", "<< None >>" },
      { "dlgLoading_msg6", "Self weight" },
      { "dlgLoading_msg7", "Permanent" },
      { "dlgLoading_msg8", "Live load" },
      { "dlgLoading_msg9", "Wind" },
      { "dlgLoading_msg10", "Dynamic" },
      { "dlgLoading_msg11", "Earthquake" },
      { "dlgLoading_msg12", "Snow" },
      { "dlgLoading_msg13", "Other" },
      { "dlgLoading_msg14", "Combination" },
      { "dlgLoading_msg15", "New combination" },
      { "dlgLoading_msg16", "Name" },
      { "dlgLoading_msg17", "Comb " },
      { "dlgLoading_msg18", "Already exist a combination with this name." },
      { "dlgLoading_msg19", "Remove combination:  " },
      { "dlgLoading_msg20", "Load cases of the selected combination" },
      { "dlgLoading_msg21", "Case" },
      { "dlgLoading_msg22", "Load case" },
      { "dlgLoading_msg23", "Combination / load case" },
      { "dlgLoading_msg24", "Function type" },
      { "dlgLoading_msg25", "Constant" },
      { "dlgLoading_msg26", "Harmonic" },
      { "dlgLoading_msg27", "Ramp" },
      { "dlgLoading_msg28", "Step" },
      { "dlgLoading_msg29", "Amplitude" },
      { "dlgLoading_msg30", "Duration" },
      { "dlgLoading_msg31", "End amplitude" },
      { "dlgLoading_msg32", "Frequency" },
      { "dlgLoading_msg33", "Period" },
      { "dlgLoading_msg34", "Phase angle" },
      { "dlgLoading_msg35", "Scalar function" },
      { "dlgLoading_msg36", "Incremental loading" },
      { "dlgLoading_msg37", "Choose a name!" },
      { "dlgLoading_msg38", "Change selected case..." },
      { "dlgLoading_msg39", "The loading was not defined." },
      { "dlgLoading_msg40", "Start" },
      { "dlgLoading_msg41", "End" },

      // Nodal Loads Dialog
      { "dlgNodalLoads_msg0", "Loadings at node." },
      { "dlgNodalLoads_msg1", "Loading" },
      { "dlgNodalLoads_msg3", "Remove loads of all loadings?" },

      // Element Point Loads Dialog
      { "dlgElPtLoads_msg0", "Point loads at element" },
      { "dlgElPtLoads_msg1", "Point load by loading." },
      { "dlgElPtLoads_msg2", "Point loads to the selected loading" },
      { "dlgElPtLoads_msg3", "Example" },
      { "dlgElPtLoads_msg4", "Select one load at table." },
      { "dlgElPtLoads_msg5", "The specified point is not in the element plane." },
      { "dlgElPtLoads_msg5", "Attention: verify the coordinates!" },
      { "dlgElPtLoads_msg6", "Represents" },
      { "dlgElPtLoads_msg7", "Show the coordinates under the load." },
      { "dlgElPtLoads_msg8", "\nThe point [" },
      { "dlgElPtLoads_msg9", "] is out of the element boundary." },

      // Element Line Loads Dialog
      { "dlgElLineLoads_msg0", "Line loads at element" },
      { "dlgElLineLoads_msg1", "Line loads by loadings" },
      { "dlgElLineLoads_msg2", "Point loads to the selected line loading" },
      { "dlgElLineLoads_msg3", "Example" },
      { "dlgElLineLoads_msg4", "Select one load at table." },
      { "dlgElLineLoads_msg5", "Line loads." },
      { "dlgElLineLoads_msg6", "Elem ref: " },
      { "dlgElLineLoads_msg7", "- line load # " },
      { "dlgElLineLoads_msg8", "Segment: " },
      { "dlgElLineLoads_msg9", "On boundary" },

      // Element Area Loads Dialog
      { "dlgElAreaLoads_msg0", "Area loads at element" },
      { "dlgElAreaLoads_msg1", "Area loads by loadings" },
      { "dlgElAreaLoads_msg2", "Point loads to the selected area loading" },
      { "dlgElAreaLoads_msg3", "Example" },
      { "dlgElAreaLoads_msg4", "Select one load at table." },
      { "dlgElAreaLoads_msg5", "Area loads" },
      { "dlgElAreaLoads_msg6", "Elem ref: " },
      { "dlgElAreaLoads_msg7", "- area load # " },
      { "dlgElAreaLoads_msg8", "Uniform" },

      // ReferencePoint Dialog
      { "dlgRefPoint_msg1", "Application point" },
      { "dlgRefPoint_msg2", "Information" },
      { "dlgRefPoint_msg3", "Features" },
      { "dlgRefPoint_msg4", "Lenght" },
      { "dlgRefPoint_msg5", "Start" },
      { "dlgRefPoint_msg6", "End" },
      { "dlgRefPoint_msg7", "Distance" },
      { "dlgRefPoint_msg8", "Half" },
      { "dlgRefPoint_msg9", "Reference" },
      { "dlgRefPoint_msg10", "Start node" },
      { "dlgRefPoint_msg11", "End node" },
      { "dlgRefPoint_msg12", "Relative distance > edge's lenght." },
      { "dlgRefPoint_msg13", "The value in not valid. Verify." },

      // Bean Generator Dialog
      { "dlgBeanGenerator_msg0", "Continuous beam generator." },
      { "dlgBeanGenerator_msg1", "Example" },
      { "dlgBeanGenerator_msg2", "Bay dimensions" },
      { "dlgBeanGenerator_msg3", "Add bay" },
      { "dlgBeanGenerator_msg4", "Remove bay" },
      { "dlgBeanGenerator_msg5", "Length" },
      { "dlgBeanGenerator_msg6", "The beam's geometry has been generated." },

      // Make Boundary Dialog
      { "dlgMakeBoundary_msg0", "Boundary definition" },
      { "dlgMakeBoundary_msg1", "Representation" },
      { "dlgMakeBoundary_msg2", "The boundary will be represented only by this point." },
      { "dlgMakeBoundary_msg3", "The boundary start and finish at this point (cycle)." },

      // Processor Dialog
      { "dlgProcessor_msg0", "Solver" },
      { "dlgProcessor_msg1", "Analysis type" },
      { "dlgProcessor_msg2", "Processor type" },
      { "dlgProcessor_msg3", "Automatic" },
      { "dlgProcessor_msg4", "Interactive" },
      { "dlgProcessor_msg5", "Persistence modes" },
      { "dlgProcessor_msg6", "The finite elements model wasn't generated." },
      { "dlgProcessor_msg7", "Binary file" },
      { "dlgProcessor_msg8", "XML file" },
      { "dlgProcessor_msg9", "The model was solved." },
      { "dlgProcessor_msg10", "Save the model before solver." },
      { "dlgProcessor_msg11", "Remote" },
      { "dlgProcessor_msg12", "The parameters of the solution were not defined yet." },
      { "cmdVerifyDataProblem", "There's a problem with the data!" },
      { "warning", "Warning" },

      // Processor Dialog Solution List
      { "dlgSolution_msg0", " Solution type" },

      { "dlgSolution_msg1", "Linear static analysis" },
      { "dlgSolution_msg2", "Physically non-linear static analysis" },
      { "dlgSolution_msg3", "Geometrically non-linear static analysis (TL)" },
      { "dlgSolution_msg4", "Geometrically non-linear static analysis (UL)" },
      { "dlgSolution_msg5", "Dynamic linear analysis" },
      { "dlgSolution_msg50", "Dynamic geometrically non-linear analysis" },
      { "dlgSolution_msg51", "Geometrically non-linear static analysis (Frame)" },

      { "dlgSolution_msg6", "Load control" },
      { "dlgSolution_msg7", "Direct displacement control" },
      { "dlgSolution_msg8", "Generalized displacement control" },
      { "dlgSolution_msg9", "Orthogonal residue control" },
      { "dlgSolution_msg10", "Work control" },
      { "dlgSolution_msg11", "Cilindrical arc length control" },
      { "dlgSolution_msg12", "Initially orthogonal arc length control" },
      { "dlgSolution_msg13", "Iterativelly orthogonal arc length control" },
      { "dlgSolution_msg14", "Modal vibration" },
      { "dlgSolution_msg15", "Displacement superposition" },
      { "dlgSolution_msg16", "Aceleration superposition" },
      { "dlgSolution_msg17", "Newmark-β" },
      { "dlgSolution_msg18", "Wilson-θ" },
      { "dlgSolution_msg19", "Central difference" },

      { "dlgSolution_msg20", "Step" },
      { "dlgSolution_msg21", "Standard Newton-Raphson" },
      { "dlgSolution_msg22", "Modified Newton-Raphson" },
      { "dlgSolution_msg23", "Orthogonal residue standard Newton-Raphson" },

      { "dlgSolution_msg24", "Damping type" },
      { "dlgSolution_msg25", "prescribed" },
      { "dlgSolution_msg26", "material" },
      { "dlgSolution_msg27", "Rayleigh" },

      { "dlgSolution_msg28", "Modal problem" },
      { "dlgSolution_msg29", "Inverse iteration" },
      { "dlgSolution_msg30", "Subspace iteration" },

      { "dlgSolution_msg31", "Direction control" },
      { "dlgSolution_msg32", "Direction X" },
      { "dlgSolution_msg33", "Direction Y" },
      { "dlgSolution_msg34", "Direction Z" },

      { "dlgSolution_msg201", "End time" },
      { "dlgSolution_msg202", "Time step length" },
      { "dlgSolution_msg203", "Precision" },
      { "dlgSolution_msg204", "Number Of modes" },
      { "dlgSolution_msg205", "α" }, // alpha
      { "dlgSolution_msg206", "β" }, // beta
      { "dlgSolution_msg207", "θ" }, // theta
      { "dlgSolution_msg208", "γ" }, // gamma
      { "dlgSolution_msg209", "Num. max. steps" },
      { "dlgSolution_msg210", "Num. max. iterations" },
      { "dlgSolution_msg211", "Tolerance" },
      { "dlgSolution_msg212", "Load factor" },
      { "dlgSolution_msg213", "Node control" },
      { "dlgSolution_msg214", "Actual delta time" },
      { "dlgSolution_msg215", "Arc length" },
      { "dlgSolution_msg216", "λ" }, // lambda
      { "dlgSolution_msg217", "q" },

      { "dlgSolution_msg218", "Convergence type" },
      { "dlgSolution_msg219", "Force" },
      { "dlgSolution_msg220", "Displacement" },
      { "dlgSolution_msg221", "Force and displacement" },

      { "dlgSolution_msg000", "Modal damping vector" },
      { "dlgSolution_msg000", "Convergence type" },
      { "dlgSolution_msg000", "Displacement max." },

      { "dlgSolution_msg222", "Print step increment" },

      { "dlgSolution_msg101", "Arc length control" },
      { "dlgSolution_msg102", "Frequencies and vibration modes" },
      { "dlgSolution_msg103", "Time history" },
      { "dlgSolution_msg104", "Parameters" },

      { "dlgSolution_msg301", "This solution type is not possible" 
        + "\nwith the chosen analysis model." },

      { "dlgSolution_msg302", "The solution is possible." 
        + "\nVerify parameters to define." },

      { "dlgSolution_msg303", "The combination [ " },
      { "dlgSolution_msg304", " ] has not incremental load." },
      { "dlgSolution_msg305", "Verify at the history the combination without incremental load." },

      // Framed Solver type
      { "dlgSolverType_0", "Solver type" },
      { "dlgSolverType_1", "Cholesky method" },
      { "dlgSolverType_2", "Conjugate gradients method" },
      { "dlgSolverType_3", "GFEM procedure" },

      // Framed Attributes Dialog
      { "dlgFramedAttr_msg0", "Attributes to frame elements" },
      { "dlgFramedAttr_msg1", "Ts: Temperature at superior fiber" },
      { "dlgFramedAttr_msg2", "Tn: Temperature at neutral fiber" },
      { "dlgFramedAttr_msg3", "Ti: Temperature at inferior fiber" },
      { "dlgFramedAttr_msg4", "Initial node" },
      { "dlgFramedAttr_msg5", "Final node" },
      { "dlgFramedAttr_msg6", "Image" },
      { "dlgFramedAttr_msg7", "Loading" },
      { "dlgFramedAttr_msg8", "Temperature variation" },

      // Isoparametric Mesh Dialog
      { "dlgIsoMapping_msg0", "Generate isoparametric mesh" },
      { "dlgIsoMapping_msg1", "Divide edge in" },
      { "dlgIsoMapping_msg2", "parts." },
      { "dlgClose", "Close" },

      // ------------------------------------------------------------------------------
      // Commands
      // ------------------------------------------------------------------------------

      // Command Draw Line / Polyline
      { "cmdLine_msg0", "Drawing Polyedges..." },
      { "cmdLine_msg1", "Drawing edges..." },
      { "cmdLine_msg2", "Especify the first vertex..." },
      { "cmdLine_msg3", "Especify the next vertex." },
      { "cmdLine_msg4", "Exist: " },
      { "cmdLine_msg5", "Vertex added at " },
      { "cmdLine_msg6", "Insert vertex at edge " },
      { "cmdLine_msg7", "Especify the second vertex: " },
      { "cmdLine_msg8", "The vertex must be diferent..." },
      { "cmdLine_msg9", "Already exists a edge between this vertex!" },
      { "cmdLine_msg10", "Total of existent edges: " },
      { "cmdLine_msg11", "Already exists a curve with this vertex and control points!" },

      // Command Draw Circle
      { "cmdCircle_msg1", "Draw circle: specify the center of the circle "
        + "or [ right-click to end ]." },
      { "cmdCircle_msg2", "Draw circle: specify the radius." },
      { "cmdCircle_msg3", "Draw circle: already exist a circle in this position." },
      { "cmdCircle_msg4", "Draw circle: the points for center and radius must be diferent." },

      // Command Draw Arc
      { "cmdArc_msg1", "Draw arc: specify the center point or [ right-click to end ]." },
      { "cmdArc_msg2", "Draw arc: specify the start point..." },
      { "cmdArc_msg3", "Draw arc: specify the end point (counter-clockwise)." },
      { "cmdArc_msg4", "Draw arc: already exist an arc in this position." },
      { "cmdArc_msg5", "Draw arc: the points to center, start and end must be diferent." },

      // Command Draw QuadraticCurve
      { "cmdQuadCurve_msg1", "Draw quadratic curve: specify the start point or"
        + " [ right-click to end ]." },
      { "cmdQuadCurve_msg2", "Draw quadratic curve: specify the control point..." },
      { "cmdQuadCurve_msg3", "Draw quadratic curve: specify the end point." },
      { "cmdQuadCurve_msg4", "Draw quadratic curve: the initial and final points "
        + "must be diferent." },

      // Command Draw CubicCurve
      { "cmdCubicCurve_msg1", "Draw cubic curve: specify the start point "
        + "or [ right-click to end ]." },
      { "cmdCubicCurve_msg2", "Draw cubic curve: specify the first control point..." },
      { "cmdCubicCurve_msg3", "Draw cubic curve: specify the second control point..." },
      { "cmdCubicCurve_msg4", "Draw cubic curve: specify the end point." },
      { "cmdCubicCurve_msg5", "Draw cubic curve: the initial and final points must be diferent." },

      // Command Draw Point
      { "cmdPoint_msg1", "Draw vertex: one vertex was added at:  " },
      { "cmdPoint_msg2", "Draw vertex: this vertex already exist in the model." },
      { "cmdPoint_msg3", "Draw vertex: already exist a vertex in this position." },
      { "cmdPoint_msg4", "Draw vertex: insert a vertex at... " },

      // Command Cancel
      { "cmdCancel_msg1", "Command:" },
      { "cmdCancel_msg2", "Command canceled." },
      { "cmdAddPtCancel_msg2", "  [ left button = Add Point  /  right button = Cancel ]." },

      // Command Draw Rectangle
      { "cmdRectangle_msg1", "Rectangle: first Corner..." },
      { "cmdRectangle_msg2", "Rectangle: other corner (right-click to cancel)." },
      { "cmdRectangle_msg3", "Already exist a edge at this position." },

      // Command Draw Face
      { "cmdFace_msg1", "Face: first corner..." },
      { "cmdFace_msg2", "Face: other corner (right-click to cancel)." },
      { "cmdFace_msg3", "The selected edges doesn't form a closed polygon." },
      { "cmdFace_msg4", "Select the edges in a sequence clockwise or counter-clockwise." },
      { "cmdFace_msg5", "Select at least 3 edges." },
      { "cmdFace_msg6", "One region was created." },

      // Command Snap
      { "cmdSnap_msg1", "The snap was activated again." },

      // Command Select
      { "cmdSelect_msg0", "[ right button = selection by window. ]" },
      { "cmdSelect_msg1", "[ right button = single selection ]" },
      { "cmdSelect_msg2", "Select by line:  give the start point..." },
      { "cmdSelect_msg3", "Select by line:  give the end point." },
      { "cmdSelect_msg4", " objects was selected." },
      { "cmdSelect_msg5", "The line doesn't cross any element." },
      { "cmdSelect_msg6", "Select by window:  give the first corner..." },
      { "cmdSelect_msg7", "Select by window:  give the other corner." },
      { "cmdSelect_msg8", "All elements were selected." },
      { "cmdSelect_msg9", "All edges were selected." },
      { "cmdSelect_msg10", "All faces were selected." },
      { "cmdSelect_msg11", "All vertex were selected." },
      { "cmdSelect_msg12", "The selections were removed." },
      { "cmdSelect_msg13", "Select objects:  " },
      { "cmdSelect_msg14", " selected)" },
      { "cmdSelect_msg15", "Select the edges that forms the bounds of the hole..." },
      { "cmdSelect_msg16", "[ right button = make hole ]." },
      { "cmdSelect_msg17", "Select objets before apply the command." },
      { "cmdSelect_msg18", "Select some vertex..." },
      { "cmdSelect_msg19", "Select some edges..." },
      { "cmdSelect_msg20", "Select only vertex" },
      { "cmdSelect_msg21", "Select only edge" },
      { "cmdSelect_msg22", "Select only region" },
      { "cmdSelect_msg23", "Select only node" },
      { "cmdSelect_msg24", "Select only frame element" },
      { "cmdSelect_msg25", "Select only plane element" },
      { "cmdSelect_msg26", "Divide at N parts.\nSelect only plane elements." },
      { "cmdSelect_msg27", "All boundaries were selected." },
      { "cmdSelect_msg28",
          "To define a boundary, select one region and any of its vertices.\n\n"
              + "The choose of the vertices can be made by the following ways:\n\n"
              + "a) Select < only one vertex > to define a cyclical boundary (it begins and \n"
              + "finishes at the same vertex) or to define a boundary represented only by it;\n\n"
              + "b) Select < two vertices >: one to define the start and another to the end;\n\n"
              + "c) Select < one by one > in a counter-clockwise orientation.\n\n"
              + "By selecting only the region, the boundary will be represented by its center.\n\n"
              + "The boundaries will be used for the transfinite mapping: \n\n"
              + "a) Lofting:   possible after defined two boundaries;\n"
              + "b) Trilinear: possible after defined three boundaries;\n"
              + "c) Bilinear:  possible after defined four boundaries." },
      { "cmdSelect_msg29", "Select only boundary." },
      { "cmdSelect_msg30", "Divide at N parts.\nSelect only frame element." },
      { "cmdSelect_msg31", "There aren't selected objects." },
      { "cmdSelect_msg32", "Select one region for mapping." },
      { "cmdSelect_msg33", "Select one region for triangulation." },
      { "cmdSelect_msg34",
          "Select one Triangular or Quadrilateral region" 
            + "\nthat has at least one vertex by side." },
      { "cmdSelect_msg35", "Select one T3 or Q4 element for triangulation." },
      { "cmdSelect_msg36", "[ right button = remove all selection. ]" },

      // Command Triangulate
      { "cmdTriang_msg1", "The selected region was triangulated." },

      // Command New
      { "cmdNew_msg1", "A model  [ " },
      { "cmdNew_msg2", " ]  was created." },
      { "cmdNew_msg3", "Command  'New Model'  canceled." },

      // Command Distance
      { "cmdDistance_msg1", "Distance >> specify the first point:  " },
      { "cmdDistance_msg2", "Distance >> specify the second point:  " },
      { "cmdDistance_msg3", "The point must be diferent..." },
      { "cmdDistance_msg4", "Distance = " },
      { "cmdDistance_msg5", "Point:  " },

      // Command Inquiry
      { "cmdInquiry_msg1", "v" },
      { "cmdInquiry_msg2", "Edge " },
      { "cmdInquiry_msg3", "Face " },
      { "cmdInquiry_msg4", "  lenght = " },
      { "cmdInquiry_msg5", "Inquiring < " },
      { "cmdInquiry_msg6", " > elements:" },
      { "cmdInquiry_msg7", "  /  radius = " },
      { "cmdInquiry_msg8", "  /  start angle= " },
      { "cmdInquiry_msg9", "  /  end angle = " },
      { "cmdInquiry_msg10", "Quadratic curve." },
      { "cmdInquiry_msg11", "Cubic curve." },
      { "cmdInquiry_msg12", "Circle: " },
      { "cmdInquiry_msg13", "Arc: " },
      { "cmdInquiry_msg14", "Line: " },
      { "cmdInquiry_msg15", "  center: " },

      // Command Redraw
      { "cmdRedraw_msg1", "Command: redraw." },

      // Command MakeHole
      { "cmdMakeHole_msg0",
        "Instruction:" + "\n1- Select a face where the hole will be created."
          + "\n2- Select the edges that define the hole boundary."
          + "\n3- After selection, right-click to finish." },
      { "cmdMakeHole_msg1", "Select a face where the hole will be created..." },
      { "cmdMakeHole_msg2", "Select the edges that forms the bounds of the hole..." },
      { "cmdMakeHole_msg3", "The hole was created." },
      { "cmdMakeHole_msg4",
          "The selection doesn't define a closed polygon. "
          + "Select edges at clockwise or counterclockwise sequence)." },
      { "cmdMakeHole_msg5", "Select at least 2 objects." },
      { "cmdMakeHole_msg6", "The selected object is not a face." },
      { "cmdMakeHole_msg7", "The hole was removed." },
      { "cmdMakeHole_msg8", "Draw the circular hole." },
      { "cmdMakeHole_msg9",
          "Instruction:" 
            + "\n1- Select a face where the hole will be created."
            + "\n2- Specify the center and radius of the circle." },
      { "cmdMakeHole_msg10",
          "Instruction:" 
          + "\n1- Select a face where the hole will be created."
          + "\n2- Specify the rectangle." },
      { "cmdMakeHole_msg11", "Rectangular hole: specify the first corner or"
          + " [ right button to exit]." },
      { "cmdMakeHole_msg12", "Rectangular hole: specify the other corner." },
      { "cmdMakeHole_msg13", "Circular hole: specify the center or [ right-click to end ]." },
      { "cmdMakeHole_msg14", "Circular hole: specify the radius." },

      // Command RemoveHole
      { "cmdRemoveHole_msg0", "Click inside the hole or [ right-click to exit]." },
      { "cmdRemoveHole_msg1", "The hole was removed." },
      { "cmdRemoveHole_msg2", "The indicated region doesn't represents a hole." },

      // Draw Frame
      { "cmdDrawFrame_msg1", "Frame drew: columns= " },
      { "cmdDrawFrame_msg2", "  Levels= " },
      { "cmdDrawFrame_msg3", "  Z planes = " },
      { "cmdDrawFrame_msg4", "  Width= " },
      { "cmdDrawFrame_msg5", "  Height= " },
      { "cmdDrawFrame_msg6", "  Deep= " },
      { "cmdDrawFrame_msg7", "Edges are overlaping (at all: " },
      { "cmdDrawFrame_msg8", " ) and won't be generated." },

      // Command Draw Grid
      { "cmdDrawGrid_msg1", "Grid drew: Lx = " },
      { "cmdDrawGrid_msg2", "  Lz = " },
      { "cmdDrawGrid_msg3", "  eX = " },
      { "cmdDrawGrid_msg4", "  eZ = " },

      // Command Open
      { "cmdOpen_msg1", "File opened:  " },
      { "cmdOpen_msg2", "The file" },
      { "cmdOpen_msg3", "is already open." },
      { "cmdOpen_msg4", "The file can't be opened." },
      { "cmdOpen_msg5", "doesn't exist." },

      // Command Close
      { "cmdClose_msg1", "The model " },

      // Command Pan
      { "cmdPan_msg1", "Pan: click and move [ right-click to cancel ]." },

      // Command Stretch
      { "cmdStretch_msg0", "Stretch / move: select one edge [ right-click to cancel ]." },
      { "cmdStretch_msg1", "Stretch / move: specify a base point "
        + "(at edge or a vertex or another point)..." },
      { "cmdStretch_msg2", "Stretch / move: move and specify the destination point." },

      // Command CopyObj
      { "cmdCopyObj_msg0", "Copy: Specify a base point [ right-click to cancel ]." },
      { "cmdCopyObj_msg1", "Copy: Move and specify the destination point "
        + "[ right-click to cancel ]." },

      // Command MoveObj
      { "cmdMoveObj_msg0", "Move: Specify a base point [ right button to cancel ]." },
      { "cmdMoveObj_msg0", "Move: Move and specify the destination point "
        + "[ right-click to cancel ]." },

      // Command SetWorkPlane
      { "cmdSetWorkPlane_msg1", "Plane" },

      // Command Break
      { "cmdBreak_msg0", "Select two edes that intersect themselves." },
      { "cmdBreak_msg1", "The selected edges are parallel." },
      { "cmdBreak_msg2", "The selected edges are coincident." },
      { "cmdBreak_msg3", "The intersection of this edges is at point: " },
      { "cmdBreak_msg4", "It's not possible to break curve edges." },
      { "cmdBreak_msg5", "The break at intersection is only valid to edges without curve." },
      { "cmdBreak_msg6", "The selected element is not a L2." },

      // Command Move Vertex / Edge
      { "cmdMove_msg1", "the vertex " },
      { "cmdMove_msg2", "can't be moved. Already exists another with the same coordinates." },
      { "cmdMove_msg3", "Move command undone." },
      { "cmdMove_msg4", "Displacements used >>" },
      { "cmdMove_msg5", "Move vertex" },
      { "cmdMove_msg6", "Move edges" },

      // Command TransformToFemModel
      { "cmdTransfTo_msg1", "The mesh was been trasformed into a finite elements model." },
      { "cmdTransfTo_msg2", "Now define attibutes to the elements." },
      { "cmdTransfTo_msg3", "The finite elements model has been removed." },
      { "cmdTransfTo_msg4", "Now the mesh can be edited again." },
      { "cmdTransfTo_msg5", "Use the command [ mesh >> transform to FEM... ]." },

      // Command SetAttributesToMesh
      { "cmdSetAttributesTo_msg1", "The mesh is prepared to receive attributes." },
      { "cmdSetAttributesTo_msg2", "The attributes definition has been canceled." },
      { "cmdSetAttributesTo_msg3", "Now the mesh can be edited again." },
      { "cmdSetAttributesTo_msg4", "Use the command [ mesh >> define attributes... ]." },
      { "cmdSetAttributesTo_msg5", "Verify the curves that wasn't discribed yet." },
      { "cmdSetAttributesTo_msg6", "The regions wasn't discreted yet." },

      // Command Divide
      { "cmdDivide_msg1", "The edge was divided into [ " },
      { "cmdDivide_msg2", " ] parts." },
      { "cmdDivide_msg3", " new vertex was inserted on the edge." },
      { "cmdDivide_msg4", "The element " },
      { "cmdDivide_msg5",
          " is a L2 element and make boundary with a plane element."
          + "\nFirst, use the command [divide frame element]." },

      // Command Show/Hide
      { "cmdShow_msg1", "All elements are visible now." },
      { "cmdShow_msg2", "All elements have been set to invisible." },
      { "cmdShow_msg3", "All elements have been set to visible." },

      // ParserGeoToMesh
      { "cmdParserGM_msg0", "Parser: geometry / mesh" },
      { "cmdParserGM_msg1", "Geometric model date" },
      { "cmdParserGM_msg2", "Vertex = " },
      { "cmdParserGM_msg3", "Edges = " },
      { "cmdParserGM_msg4", "Regions = " },
      { "cmdParserGM_msg5", "Mesh composition" },
      { "cmdParserGM_msg6", "Use only frame elements" },
      { "cmdParserGM_msg7", "Use only plane elements" },
      { "cmdParserGM_msg8", "Combine elements: frame + plane" },
      { "cmdParserGM_msg9", "First you must use the DIVIDE command over the circles." },

      // MakeBoundary
      { "cmdMakeBoundary_msg0", "Select a boundary." },
      { "cmdMakeBoundary_msg1", "A boundary was created with the vertices: | " },
      { "cmdMakeBoundary_msg2", "A boundary was removed." },
      { "cmdMakeBoundary_msg3", "The boundaries are defined. Make the mapping." },
      { "cmdMakeBoundary_msg4", "The boundary [" },
      { "cmdMakeBoundary_msg5", "] isn't a component of this region." },
      { "cmdMakeBoundary_msg6", "The boundaries division aren't consistent." },
      { "cmdMakeBoundary_msg7", "B1 different of B3  or  B2 different of B4." },
      { "cmdMakeBoundary_msg8", "B" },
      { "cmdMakeBoundary_msg9", " point(s)." },
      { "cmdMakeBoundary_msg10", "F1 is different to F2." },
      { "cmdMakeBoundary_msg11", "F1 is different to F2 and to F3." },
      { "cmdMakeBoundary_msg12", "The element [ " },
      { "cmdMakeBoundary_msg13", " ] isn't a good choice. \nUse the undo command." },

      // Make Region
      { "cmdMakeRegion_msg0", "Mapping" },
      { "cmdMakeRegion_msg1", "A lofting region was mapped with elements " },
      { "cmdMakeRegion_msg2", "A trilinear region was mapped with elements " },
      { "cmdMakeRegion_msg3", "A bilinear region was mapped with elements " },
      { "cmdMakeRegion_msg4", "Shape of the element" },
      { "cmdMakeRegion_msg5", "Transversal direction" },
      { "cmdMakeRegion_msg6", "Number of elements" },
      { "cmdMakeRegion_msg7", "Linear divisor" },
      { "cmdMakeRegion_msg8", "Image" },
      { "cmdMakeRegion_msg9", "The mesh has been generated!" 
        + "\nThe selected object isn't a region." },

      // SaveAs
      { "cmdSaveAsTitle", "Save as" },
      { "cmdSaveAsWarning", "Warning" },
      { "cmdSaveAsWarning1", "The file \"" },
      { "cmdSaveAsWarning2", "\" already exists." },
      { "cmdSaveAsWarning3", "\nDo you want to replace it?" },
      { "cmdSaveAsSavedFile", "File saved" },

      // OpenFrameGeoCommand
      { "cmdOpenFrameWarning", "Error" },
      { "cmdOpenFrameWarning1", "The file \"" },
      { "cmdOpenFrameWarning2", "\" doesn't exist." },
      { "cmdOpenFrameWarning3", "Could not open file." },

      // NewStartMenuDialog
      { "dlgNSMDTitle", "New project" },

      // Check Model
      { "cmdCheckModel_msg1", "\nVerifying model data:" },
      { "cmdCheckModel_msg2", "Model data:  errors found = [ " },
      { "cmdCheckModel_msg3", " ]. \nVerify error report through the history." },
      { "cmdCheckModel_msg4", "Model data are correct!" },
      { "cmdCheckModel_msg5", "Mesh model ok.  Generating FEM model..." },

      // CloseFrameGeoCommand
      { "cmdCloseFrameGeoTitle", "Close" },
      { "cmdCloseFrameGeoMessage", "Do you want to save the model before closing?" },

      // ExitGeoFrameCommand
      { "cmdExitGeoFrameTitle", "Exit" },
      { "cmdExitGeoFrameMessage", "Do you want to save the model before exiting?" },

      // ------------------------------------------------------------------------------
      // Commands to FEM Model
      // ------------------------------------------------------------------------------

      // NodalAttributes
      { "cmdNodalAttributes_msg1", "Setting attributes to nodes..." },
      { "cmdNodalAttributes_msg2", "Some restraints has been apllied." },
      { "cmdNodalAttributes_msg3", "Some springs has been defined." },
      { "cmdNodalAttributes_msg4", "Load apllied." },
      { "cmdNodalAttributes_msg5", "Some displacements has been defined." },
      { "cmdNodalAttributes_msg6", "Node attributes canceled." },

      // ElementAttributes
      { "cmdElemAttributes_msg0", "Element attributes" },
      { "cmdElemAttributes_msg1", "Defining attributes to elements..." },
      { "cmdElemAttributes_msg2", "Loading applied." },
      { "cmdElemAttributes_msg3", "Attributes defined to any elements." },
      { "cmdElemAttributes_msg4", "Element" },
      { "cmdElemAttributes_msg5", "Section Type" },
      { "cmdElemAttributes_msg6", "Section material" },
      { "cmdElemAttributes_msg7", "Analysis model" },
      { "cmdElemAttributes_msg8", "Defined by layer" },
      { "cmdElemAttributes_msg9", "Cross sections wasn't defined in the model yet." },
      { "cmdElemAttributes_msg10", "Constitutive model" },
      { "cmdElemAttributes_msg11", "Temperature changes" },
      { "cmdElemAttributes_msg12", "End releases" },
      { "cmdElemAttributes_msg13", "Pre-strains" },
      { "cmdElemAttributes_msg14", "Initial equivalent nodal forces" },
      { "cmdElemAttributes_msg15", "Integration order" }, 
      { "cmdElemAttributes_msg16", "Automatic" },
      { "cmdElemAttributes_msg17", "Linear" },
      { "cmdElemAttributes_msg18", "Quadratic" },
      { "cmdElemAttributes_msg19", "Cubic" },
      { "cmdElemAttributes_msg20", "Quartic" },
      { "cmdElemAttributes_msg21", "Problem driver" },

      // Make FemModelCommand
      { "cmdMakeFEM_msg1", "The finite elements model was created." 
        + "\nTo solution, press the button [PROCESSOR]." },
      { "cmdMakeFEM_msg2", "INSANE isn't able to process " 
        + "\nmodels with combined elements." },
      { "dlgMaterial_msg0", "Material" },
      { "dlgFunction_msg1", "Functions media" },
      { "dlgFunction_msg2", "Included in model" },
      { "dlgMaterial_msg3", "Properties" },
      { "dlgMaterial_msg4", "Options" },
      { "dlgFunction_msg5", "Static distribution Functions" },
      { "dlgMaterial_msg6", "Value" },
      { "dlgMaterial_msg7", "Remove the material:  " },
      { "dlgMaterial_msg8", "New material" },
      { "dlgMaterial_msg9", "Name" },
      { "dlgMaterial_msg10", "A material with this name already exists." },
      { "dlgMaterial_msg11", "This field needs a real number." },
      { "dlgMaterial_msg12", "Not defined yet." },
      { "dlgMaterial_msg13", "The materials weren't defined yet!" },
      { "dlgMaterial_msg14", "This material is being used, can not be removed!" },
      { "dlgMaterial_msg15", "None" },

      // ------------------------------------------------------------------------------
      // END OF LOCALIZED KEY/VALUE PAIRS
  };

}
