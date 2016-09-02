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
 * Class containig localized settings for package
 * br.dees.ufmg.insane.ui.rich.prep<br>
 * Default (english) version.
 */
public class UiRichPrep extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

			// Insert key/value pairs here

			{"geometry", "Geometry"},			
			{"mesh", "Mesh"},
			{"attributes", "Attributes"},		
		
			// Menu Help
			{ "mHelp", "Help" },
			{ "mHelpTopics", "Help Topics" },
			{ "mLanguageS", "Language" },
			{ "mBugReport", "Bug Report" },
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
			{ "uiShowAxisCoords", "Show Axis" },

			// Save properties file
			{ "cmSavingFile", "Error saving file" },

			// Menu File
			{ "uiMnuFile", "File" },
			{ "uiItemNew", "New" },
			{ "uiOpen", "Open" },
			{ "uiSave", "Save" },
			{ "uiSave As", "Save As" },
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
			{ "uiStretch", "Stretch / Move" },
			{ "uiRegion", "Make Region" },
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
			{ "uiModel_BuiltFEM", "Build the Finite Elements Model" },
			{ "uiModel_ExportFEM", "Export the Finite Elements Model" },

			// Menu Mesh
			{ "uiMesh", "Mesh" },
			{ "uiMesh_SetAttributes", "Define analysis model and attributes..." },
			{ "uiMesh_MkMesh", "Make mesh (automatic boundaries)" },
			{ "uiMesh_MkBoundary", "Define boundary to region" },
			{ "uiMesh_DelBoundary", "Remove boundary from region" },
			{ "uiMesh_MkRegion2", "Map. Transfinite Lofting" },
			{ "uiMesh_MkRegion3", "Map. Transfinite Trilinear" },
			{ "uiMesh_MkRegion4", "Map. Transfinite Bilinear" },
			{ "uiMesh_L2ToL3OrL4", "Transform. L2 at L3/L4..." },
			{ "uiMeshTriangulate", "Triangulate a region" },
			{ "uiRemoveElem", "Remove node or element" },

			// Menu Node
			{ "uiFem_Node", "Node" },
			{ "uiFem_NodeAtt", "Node Attributes..." },
			{ "uiFem_Restraints", "Restraints" },
			{ "uiFem_PreDisplac", "Pre-Displacements" },
			{ "uiFem_Spring", "Springs" },

			// Menu Element
			{ "uiFem_Element", "Element" },
			{ "uiFem_MaterialList", "Define material list..." },
			{ "uiFem_EnrichmentList", "Set list enrichment..." },
			{ "uiFem_SectionList", "Define section list..." },
			{ "uiFem_EndReleases", "End Releases" },
			{ "uiFem_TempChanges", "Temperature Changes" },
			{ "uiFem_PreStrains", "Pre-Strains" },
			{ "uiFem_IniEquiNodeForces", "Initial Equivalent Nodal Forces" },
			{ "uiFem_ElasticConnec", "Elastic Connections" },
			{ "uiFem_ElemAtt", "Element Attributes..." },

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
			{ "uiShowAxis", "XYZ Axis" },
			{ "uiToolBars", "ToolBars" },
			{ "uiGridSpacing", "Grid" },
			{ "uiDrawingArea", "Drawing area" },
			{ "uiVEF", "Vertex / Edge / Face" },
			{ "uiFVEF", "Vertex / Edge" },
			{ "uiColors", "Colors" },

			// Menu Draw
			{ "uiMnuDraw", "Draw" },
			{ "uiBuildUpStructures", "Structures" },
			{ "uiVertex", "Point" },
			{ "uiEdge", "Line" },
			{ "uiFace", "Retangular region" },
			{ "uiFaceC", "Circular region" },
			{ "uiPolyline", "PolyLine" },
			{ "uiRectangle", "Rectangle" },
			{ "uiQuadraticCurve", "Quadratic Curve" },
			{ "uiCubicCurve", "Cubic Curve" },
			{ "uiL3Curve", "L3 Curve" },
			{ "uiL4Curve", "L4 Curve" },
			{ "uiCircle", "Circle" },
			{ "uiArc", "Arc (Center, Start, End" },
			{ "uiZPlane", "Lock Z= " },
			{ "uiWall", "Wall" },
			{ "uiSlab", "Slab" },
			{ "uiSphericalD", "Spherical Dome" },
			{ "uiPlaneShell", "Plane Shell" },
			{ "uiCylindricalShell", "Cylindrical Shell" },
			{ "uiSection", "Section" },
			{ "uiFWall", "Frame Wall" },
			{ "uiFSlab", "Frame Slab" },
			{ "uiFSphericalD", "Frame Spherical Dome" },
			{ "uiFPlaneShell", "Frame Plane Shell" },
			{ "uiFCylindricalShell", "Frame Cylindrical Shell" },
			{ "uiFSection", "Frame Section" },
			{ "uiPFrame", "Plane Frame" },
			{ "uiSFrame", "Space Frame" },
			{ "uiGrid", "Grid" },
			{ "uiBeam", "Beam" },
			{ "uiPTruss", "Pratt Truss" },
			{ "uiRPTruss", "Rectangular Pratt Truss" },
			{ "uiHTruss", "Howe Truss" },
			{ "uiRHTruss", "Rectangular Howe Truss" },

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
			{ "uiUnselectAll", "Remove Selection" },

			// Menu View
			{ "uiMnuView", "View" },
			{ "uiAddView", "Add a View" },
			{ "uiModelsAndViews", "Models and Views..." },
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
			{ "uiIsometricSWView", "SW Perspective" },
			{ "uiIsometricSEView", "SE Perspective" },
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
			{ "uiWorkPlaneToolBar", "Work Plane" },
			{ "uiSecMatToolBar", "Sections/Materials" },

			// ToolBars Show
			{ "uiShowNodeLabels", "Show the nodes id." },
			{ "uiShowNodeCoords", "Show the nodes coordinates." },
			{ "uiShowElementCoords", "Show the elements id." },
			{ "uiShowSectionId", "Show the cross sections id." },

			// Builded-Up Show
			{ "uiBuildedUpStructures", "Builded-up Structures" },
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
			{ "modPostProcessor", "Post-Processor" },

			// ------------------------------------------------------------------------------
			// Dialogs
			// ------------------------------------------------------------------------------

			// Dialog messages
			{ "dlgAlertMsg1", "Alert Message" },
			{ "dlgAlertMsg2", "A value is not valid. Verify!" },
			{ "dlgAlertMsg3", "Alert Message : Set the path!" },
			{ "dlgErrorMsg", "Error Message." },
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
			{ "dlgSelectEdge", "Select one edge to divide." }, //INCLUSÃO


			{ "NotImplemented", "It's not implemented yet." },

			// Bug report dialog
			{ "bug1", "For comments, feedback and bug reports, please send a mail to:" },
			{ "bug2", "INSANE Bug Report" },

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
			{ "dlgMirror_msg4", "Plane of the Mirror" },
			{ "dlgMirror_msg5", "Details" },

			// Work Plane Dialog
			{ "dlgWorkPlane_msg1", "Drawing Plane" },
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
			{ "dlgScale_msg1", "Escale" },
			{ "dlgScale_msg2", "Scale factor" },
			{ "dlgScale_msg3", "Base point" },
			{ "dlgScale_msg4", "Uniform Scale" },

			// ModelSelection Dialog
			{ "dlgMdlSelect_msg1", "Models and Views" },
			{ "dlgMdlSelect_msg2", "The current model is  " },
			{ "dlgMdlSelect_msg3", "New View" },
			{ "dlgMdlSelect_msg4", " Views" },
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
			{ "dlgMdlSelect_msg19", " Models " },
			{ "dlgMdlSelect_msg20", "Options" },
			{ "dlgMdlSelect_btn1", "New View..." },
			{ "dlgMdlSelect_btn2", "Bring to Front" },
			{ "dlgMdlSelect_btn3", "Rename..." },
			{ "dlgMdlSelect_btn4", "Close View" },
			{ "dlgMdlSelect_btn5", "Close All" },
			{ "dlgMdlSelect_btn6", "Close Model" },
			{ "dlgMdlSelect_btn7", "New Modelo..." },

			// BeamGenerator Dialog
			{ "dlgBeamGen_msg1", "Beam Generator" },
			{ "dlgBeamGen_msg2", "Base Point" },
			{ "dlgBeamGen_msg3", "Base Point ID" },
			{ "dlgBeamGen_msg4", "Coord X" },
			{ "dlgBeamGen_msg5", "Coord Y" },
			{ "dlgBeamGen_msg6", "Coord Z" },
			{ "dlgBeamGen_msg7", "Length" },
			{ "dlgBeamGen_msg8", "Openings Number" },
			{ "dlgBeamGen_msg9", "Base Point" },
			{ "dlgBeamGen_msg10", "Base Point ID" },
			{ "dlgBeamGen_msg11", "Features" },

			// FrameGenerator Dialog
			{ "dlgFrameGen_msg1", "Frame Generator" },
			{ "dlgFrameGen_msg2", "Number of Columns" },
			{ "dlgFrameGen_msg3", "Number of Levels" },
			{ "dlgFrameGen_msg4", "Number of Z Planes" },
			{ "dlgFrameGen_msg5", "Width" },
			{ "dlgFrameGen_msg6", "Height" },
			{ "dlgFrameGen_msg7", "Deep" },
			{ "dlgFrameGen_msg8", "Features" },
			{ "dlgFrameGen_msg9", "Start At" },
			{ "dlgFrameGen_msg10", "Plane Frame" },
			{ "dlgFrameGen_msg11", "Space Frame" },
			{ "dlgFrameGen_msg12", "Example" },

			// GridGenerator Dialog
			{ "dlgGridGen_msg1", "Grid Generator" },
			{ "dlgGridGen_msg2", "divide at" },
			{ "dlgGridGen_msg3", "divide at" },
			{ "dlgGridGen_msg4", "Lx" },
			{ "dlgGridGen_msg5", "Lz" },
			{ "dlgGridGen_msg6", "Features" },
			{ "dlgGridGen_msg7", "Start At" },
			{ "dlgGridGen_msg8", "parts.  Esp X =" },
			{ "dlgGridGen_msg9", "parts.  Esp Z =" },
			{ "dlgGridGen_msg10", "Make regions between edges." },
			{ "dlgGridGen_msg11", "Update Esp." },
			{ "dlgGridGen_msg12", "Open Grid" },
			{ "dlgGridGen_msg13", "Closed Grid" },

			// TrussGenerator Dialog
			{ "dlgTrussGen_msg1", "Truss Generator" },
			{ "dlgTrussGen_msg2", "Number of Panels" },
			{ "dlgTrussGen_msg3", "Panel Width" },
			{ "dlgTrussGen_msg4", "Panel Height" },
			{ "dlgTrussGen_msg5", "Warren Truss" },
			{ "dlgTrussGen_msg6", "Features" },
			{ "dlgTrussGen_msg7", "Start At" },
			{ "dlgTrussGen_msg8", "Triangular" },
			{ "dlgTrussGen_msg9", "Retangular" },
			{ "dlgTrussGen_msg10", "Howe Truss" },
			{ "dlgTrussGen_msg11", "Pratt Truss" },

			// LimitsSetting Dialog
			{ "dlgLimDialog_msg0", "Drawing Area" },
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
			{ "dlgColors_msg1", "Colors Settings" },
			{ "dlgColors_msg2", "Colors" },
			{ "dlgColors_msg3", "Elements" },
			{ "dlgColors_msg4", " Vertex" },
			{ "dlgColors_msg5", " Control Points" },
			{ "dlgColors_msg6", " Edges" },
			{ "dlgColors_msg7", " Closed Faces" },
			{ "dlgColors_msg8", " Id Faces" },
			{ "dlgColors_msg9", " Drawing Area" },
			{ "dlgColors_msg10", " Grid" },
			{ "dlgColors_msg11", " Selections" },
			{ "dlgColors_msg12", " Open Faces" },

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
			{ "dlgBreakAt_msg10", "Start Vertex" },
			{ "dlgBreakAt_msg11", "End Vertex" },
			{ "dlgBreakAt_msg12", "Relative distance > edge's lenght." },
			{ "dlgBreakAt_msg13", "The value in not valid. Verify." },
			{ "dlgBreakAt_msg14", "The edge was broken." },
			{ "dlgBreakAt_msg15", "Select the edge to break." },
			{ "dlgBreakAt_msg16", "Break this edge at intersection." },
			{ "dlgBreakAt_msg17", "Select the edge to break and a vertex over it." },

			// OffSet Dialog
			{ "dlgOffSet_msg1", "Offset" },
			{ "dlgOffSet_msg2", "Distance (+/-)" },
			{ "dlgOffSet_msg3", "Num. de copies" },
			{ "dlgOffSet_msg4", "Features" },
			{ "dlgOffSet_msg5", "Offset:  Axis [ " },
			{ "dlgOffSet_msg6", " ]  /  Distance [ " },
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
			{ "dlgL3OrL4_msg5", "The selected element isn't a L2!" },

			// Draw Circle Dialog
			{ "dlgCircle_msg1", "Circle" },
			{ "dlgCircle_msg2", "Radius =" },
			{ "dlgCircle_msg3", "Dimension" },

			// Draw Rectangle Dialog
			{ "dlgRectangle_msg1", "Rectangle" },
			{ "dlgRectangle_msg2", "Dimension" },
			{ "dlgRectangle_msg3", "Width" },
			{ "dlgRectangle_msg4", "   Height" },

			// Analisys Model Dialog
			{ "dlgAnalysis_msg0", "Analysis Model" },
			{ "dlgAnalysis_msg1", "Beam" },
			{ "dlgAnalysis_msg2", "Plane Frame" },
			{ "dlgAnalysis_msg3", "Plane Truss" },
			{ "dlgAnalysis_msg4", "Grid" },
			{ "dlgAnalysis_msg5", "Space Frame" },
			{ "dlgAnalysis_msg6", "Space Truss" },
			{ "dlgAnalysis_msg7", "Plane Stress" },
			{ "dlgAnalysis_msg8", "Plane Strain" },
			{ "dlgAnalysis_msg9", "Axisymmetric" },
			{ "dlgAnalysis_msg10", "Euler Space Frame" },
			{ "dlgAnalysis_msg11", "Timoshenko Space Frame" },
			{ "dlgAnalysis_msg12", "Reissner Mindlin Thick Plate" },
			{ "dlgAnalysis_msg13", "Reissner Mindlin Thin Plate with Reduced Integration" },
			{ "dlgAnalysis_msg14", "Reissner Mindlin Thin Plate with Selected Integration" },
			{ "dlgAnalysis_msg15", "Reissner Mindlin Thin Plate with Substitutive Shear Strain" },
			{ "dlgAnalysis_msg16", "Reissner Mindlin Thin Plate with Heterosis" },
			{ "dlgAnalysis_msg17", "Reissner Mindlin Thin Plate with Heterosis and Reduced Integration" },
			{ "dlgAnalysis_msg18", "Kirchhoff Thin Plate with MZC element and Numerical Integration" },
			{ "dlgAnalysis_msg19", "Kirchhoff Thin Plate with MZC and Analyticall Integration" },
			{ "dlgAnalysis_msg20", "Kirchhoff Thin Plate with BFS element and Numerical Integration" },
			{ "dlgAnalysis_msg21", "Kirchhoff Thin Plate with BFS element and Analyticall Integration" },
			{ "dlgAnalysis_msg22", "Kirchhoff Thin Plate with CKZ element and Numerical Integration" },
			{ "dlgAnalysis_msg23", "Kirchhoff Thin Plate with CKZ element and Analyticall Integration" },
			{ "dlgAnalysis_msg24", "Kirchhoff Thin Plate with Cowper element and Numerical Integration" },
			{ "dlgAnalysis_msg25", "Kirchhoff Thin Plate with Cowper element and Analyticall Integration" },
			{ "dlgAnalysis_msg26", "1D Straight Line" },
			{ "dlgAnalysis_msg27", "2D Straight Line" },
			{ "dlgAnalysis_msg28", "3D Straight Line" },
			{ "dlgAnalysis_msg29", "Solid" },
			{ "dlgAnalysis_msg30", "Micropolar Continua Plane Stress" },
			{ "dlgAnalysis_msg31", "Micropolar Continua Plane Strain" },

			{ "dlgAnalysis_msg1001", "Timoshenko Space Frame + Reissner Mindlin Thick Plate" },
			{ "dlgAnalysis_msg1002", "Euler Space Frame + Kirchhoff Thin Plate with MZC Element" },
			{ "dlgAnalysis_msg1003", "Plane Frame + Plane Stress" },

			{ "dlgAnalysis_msg99", "For the Analysis Model: " },
			{ "dlgAnalysis_msg100", "\nit's not possible to combine elements." },
			{ "dlgAnalysis_msg101", "\n\nRemove the framed elements." },
			{ "dlgAnalysis_msg102", "\n\nRemove the plane elements." },
			{ "dlgAnalysis_msg103", "\nthe Model needs to have frame and plane elements." },

			{ "dlgAnalysis_msg104", "The elements found in the mesh aren't " + "\nvalid to this Analysis Model." },

			{ "dlgAnalysis_msg105", "\n\nChoose another Analysis Model or remake the mesh" + "\nwith elements of the type: " },

			{ "dlgAnalysis_msg201", "Elements Group" },
			{ "dlgAnalysis_msg202", "Framed Elements" },
			{ "dlgAnalysis_msg203", "Reissner Mindlin Plates" },
			{ "dlgAnalysis_msg204", "Kirchhoff Plates" },
			{ "dlgAnalysis_msg205", "Plane Elements" },
			{ "dlgAnalysis_msg206", "Unidimensional Elements" },
			{ "dlgAnalysis_msg207", "Combined Elements" },

			{ "dlgAnalysis_msg301", "Analysis Type" },
			{ "dlgAnalysis_msg302", "Verify  Solution x Analysis Model" },

			{ "dlgAnalysis_msg401", "Element Analysis Model" },

			// Vertex, Edge, Face Dialog
			{ "dlgVEF_msg0", "Element Settings" },
			{ "dlgVEF_msg1", "Vertex / Nodes" },
			{ "dlgVEF_msg2", "Edges / Frame" },
			{ "dlgVEF_msg3", "Faces / Elem." },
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
			{ "dlgVEF_msg14", "Color of the Vertex / Nodes" },
			{ "dlgVEF_msg15", "Color of the Edes / Frames" },
			{ "dlgVEF_msg16", "Color of the Faces / Elements" },
			{ "dlgVEF_msg17", "Any font size is not valid. Verify." },
			{ "dlgVEF_msg18", "Increments" },

			// Node Attributes Dialog
			{ "dlgNodeAttr_msg0", "Node Attributes" },
			{ "dlgNodeAttr_msg1", "Restraints" },
			{ "dlgNodeAttr_msg2", "Spring" },
			{ "dlgNodeAttr_msg3", "Mass" },
			{ "dlgNodeAttr_msg4", "Constraints" },
			{ "dlgNodeAttr_msg5", "Pre Displacements" },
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
			{ "dlgNodeAttr_msg37", "x / X: angle between axis local x and Global X" },
			{ "dlgNodeAttr_msg38", "y / Y: angle between axis local y and Global Y" },
			{ "dlgNodeAttr_msg39", "z / Z: angle between axis local z and Global Z" },
			{ "dlgNodeAttr_msg40", "Wxx: bend at X" },
			{ "dlgNodeAttr_msg41", "Wxy: twisting bend" },
			{ "dlgNodeAttr_msg42", "Wyy: bend at Y" },
			{ "dlgNodeAttr_msg43", "Bends" },
			{ "dlgNodeAttr_msg44", "Enrichment" },

			// Cross Section Dialog
			{ "dlgCrossSec_msg0", "Cross Section" },
			{ "dlgCrossSec_msg1", "Section List" },
			{ "dlgCrossSec_msg2", "Properties" },
			{ "dlgCrossSec_msg3", "Options" },
			{ "dlgCrossSec_msg4", "Name" },
			{ "dlgCrossSec_msg5", "Section" },
			{ "dlgCrossSec_msg6", "Remove the section:  " },
			{ "dlgCrossSec_msg7", "New section" },
			{ "dlgCrossSec_msg8", "Already exist a section with this name." },
			{ "dlgCrossSec_msg9", "Type" },
			{ "dlgCrossSec_msg10", "Generic" },
			{ "dlgCrossSec_msg11", "Rectangular" },
			{ "dlgCrossSec_msg12", "Discrete" },
			{ "dlgCrossSec_msg13", "Thickness" },
			{ "dlgCrossSec_msg14", "Layers" },
			{ "dlgCrossSec_msg15", "Options" },
			{ "dlgCrossSec_msg16", "Generic section." },
			{ "dlgCrossSec_msg17", "Retangular section ( b e h = ? )" },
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
			{ "dlgSecGeneric_msg1", "Section Area" },
			{ "dlgSecGeneric_msg2", "Torsion's moment of inertia ( Ix )" },
			{ "dlgSecGeneric_msg3", "Bend's moment of inertia ( Iy )" },
			{ "dlgSecGeneric_msg4", "Bend's moment of inertia ( Iz )" },
			{ "dlgSecGeneric_msg5", "Height of section" },
			{ "dlgSecGeneric_msg6", "Form factor related to Y" },
			{ "dlgSecGeneric_msg7", "Form factor related to Z" },

			// Section Thickness Dialog
			{ "dlgSecThickness_msg1", "Thickness" },

			// Section Microplane Dialog
			{ "dlgSecMicroplane_msg1", "Num Microplanes" },
			{ "dlgSecMicroplane_msg2", "Radius" },
			{ "dlgSecMicroplane_msg3", "Thickness" },

			// Section Layers Dialog
			{ "dlgSecLayers_msg1", "L" },
			{ "dlgSecLayers_msg2", "Layers" },
			{ "dlgSecLayers_msg3", "Choose..." },

			// Material Dialog
			{ "dlgMaterial_msg0", "Material" },
			{ "dlgMaterial_msg1", "Material Media" },
			{ "dlgMaterial_msg2", "Included in Model" },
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

			
			
			// Descricao das funcoes de enriquecimento nao locais
			{ "dlgNonLocalFunction_msg0", "Statics Non Linear Functions" },
			{ "dlgNonLocalFunction_msg1", "Functions Media" },
			{ "dlgNonLocalFunction_msg2", "Included in Model" },
			{ "dlgNonLocalFunction_msg3", "Properties" },
			{ "dlgNonLocalFunction_msg4", "Options" },
			{ "dlgNonLocalFunction_msg5", "Description" },
			{ "dlgNonLocalFunction_msg6", "Value" },
			{ "dlgNonLocalFunction_msg7", "Remove the function  " },
			{ "dlNonLocalFunction_msg8", "New function" },
			{ "dlgNonLocalFunction_msg9", "Function Label" },
			{ "dlgNonLocalFunction_msg10", "A function with this name already exist." },
			{ "dlgvNonLocalFunction_msg11", "This field needs a real number." },
			{ "dlgNonLocalFunction_msg12", "Not defined yet." },
			{ "dlgNonLocalFunction_msg13", "The function wasn't defined yet!" },
			{ "dlgNonLocalFunction_msg14", "This function is being used, can not be removed!" },
			{ "dlgNonLocalFunction_msg15", "None" },
			
			
			// Enrichment Dialog
			{ "dlgEnrichment_msg0", "Polynomial" },
			{ "dlgEnrichment_msg1", "Global-Local" },
			{ "dlgEnrichment_msg2", "Crack" },
			{ "dlgEnrichment_msg3", "Set enrichment" },
			{ "dlgEnrichment_msg4", "Types of enrichment" },
			{ "dlgEnrichment_msg5", "Monomials" },
			{ "dlgEnrichment_msg6", "Number of monomials:" },
			{ "dlgEnrichment_msg7", "Enter a valid number." },

			// Loading Dialog
			{ "dlgLoading_msg0", "Loading and Combination" },
			{ "dlgLoading_msg1", "Name/Description" },
			{ "dlgLoading_msg2", "Choose..." },
			{ "dlgLoading_msg3", "Options" },
			{ "dlgLoading_msg4", "Remove loading:  " },
			{ "dlgLoading_msg5", "<< None >>" },
			{ "dlgLoading_msg6", "Self weight" },
			{ "dlgLoading_msg7", "Permanent" },
			{ "dlgLoading_msg8", "Overload" },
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
			{ "dlgLoading_msg22", "Load Case" },
			{ "dlgLoading_msg23", "Combination / Load Case" },
			{ "dlgLoading_msg24", "Function Type" },
			{ "dlgLoading_msg25", "Constant" },
			{ "dlgLoading_msg26", "Harmonic" },
			{ "dlgLoading_msg27", "Ramp" },
			{ "dlgLoading_msg28", "Step" },
			{ "dlgLoading_msg29", "Amplitude" },
			{ "dlgLoading_msg30", "Duration" },
			{ "dlgLoading_msg31", "End amplitude" },
			{ "dlgLoading_msg32", "Frequency" },
			{ "dlgLoading_msg33", "Period" },
			{ "dlgLoading_msg34", "Phase Angle" },
			{ "dlgLoading_msg35", "Scalar Function" },
			{ "dlgLoading_msg36", "Incremental loading" },
			{ "dlgLoading_msg37", "Choose a name!" },
			{ "dlgLoading_msg38", "Change selected case..." },
			{ "dlgLoading_msg39", "The loadings wasn't defined yet." },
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
			{ "dlgElLineLoads_msg7", "- line load n\u00ba " },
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
			{ "dlgElAreaLoads_msg7", "- area load n\u00ba " },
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
			{ "dlgBeanGenerator_msg0", "Continuous Bean Generator." },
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
			{ "dlgProcessor_msg1", "Analysis Type" },
			{ "dlgProcessor_msg2", "Processor type" },
			{ "dlgProcessor_msg3", "Automatic" },
			{ "dlgProcessor_msg4", "Interactive" },
			{ "dlgProcessor_msg5", "Persistence Modes" },
			{ "dlgProcessor_msg6", "The Finite Elements Model wasn't generated yet." },
			{ "dlgProcessor_msg7", "Binary file" },
			{ "dlgProcessor_msg8", "XML file" },
			{ "dlgProcessor_msg9", "The model was solved." },
			{ "dlgProcessor_msg10", "Save the model before solver." },
			{ "dlgProcessor_msg11", "Remote" },
			{ "dlgProcessor_msg12", "The parameters of the solution were not defined yet." },
			{"cmdVerifyDataProblem", "There's a problem with the data!"},
			{"warning", "Warning"},

			// Processor Dialog Solution List
			{ "dlgSolution_msg0", " Solution Type" },

			{ "dlgSolution_msg1", "Linear Static Analysis" },
			{ "dlgSolution_msg2", "Physically Non-Linear Static Analysis" },
			{ "dlgSolution_msg3", "Geometrically Non-Linear Static Analysis (TL)" },
			{ "dlgSolution_msg4", "Geometrically Non-Linear Static Analysis (UL)" },
			{ "dlgSolution_msg5", "Dynamic Linear Analysis" },
			{ "dlgSolution_msg50", "Dynamic Geometrically Non-Linear Analysis" },
			{ "dlgSolution_msg51", "Geometrically Non-Linear Static Analysis (Frame)" },

			{ "dlgSolution_msg6", "Load Control" },
			{ "dlgSolution_msg7", "Direct Displacement Control" },
			{ "dlgSolution_msg8", "Generalized Displacement Control" },
			{ "dlgSolution_msg9", "Orthogonal Residue Control" },
			{ "dlgSolution_msg10", "Work Control" },
			{ "dlgSolution_msg11", "Cilindrical Arc Length Control" },
			{ "dlgSolution_msg12", "Initially Orthogonal Arc Length Control" },
			{ "dlgSolution_msg13", "Iterativelly Orthogonal Arc Length Control" },
			{ "dlgSolution_msg14", "Modal Vibration" },
			{ "dlgSolution_msg15", "Displacement Superposition" },
			{ "dlgSolution_msg16", "Aceleration Superposition" },
			{ "dlgSolution_msg17", "Newmark-\u03b2" },
			{ "dlgSolution_msg18", "Wilson-\u03b8" },
			{ "dlgSolution_msg19", "Central Difference" },

			{ "dlgSolution_msg20", "Step" },
			{ "dlgSolution_msg21", "Standard Newton Raphson" },
			{ "dlgSolution_msg22", "Modified Newton Raphson" },
			{ "dlgSolution_msg23", "Orthogonal Residue Standard Newton Raphson" },

			{ "dlgSolution_msg24", "Damping Type" },
			{ "dlgSolution_msg25", "prescribed" },
			{ "dlgSolution_msg26", "material" },
			{ "dlgSolution_msg27", "rayleigh" },

			{ "dlgSolution_msg28", "Modal Problem" },
			{ "dlgSolution_msg29", "Inverse Iteration" },
			{ "dlgSolution_msg30", "Subspace Iteration" },

			{ "dlgSolution_msg31", "Direction Control" },
			{ "dlgSolution_msg32", "Direction X" },
			{ "dlgSolution_msg33", "Direction Y" },
			{ "dlgSolution_msg34", "Direction Z" },

			{ "dlgSolution_msg201", "End Time" },
			{ "dlgSolution_msg202", "Time Step Length" },
			{ "dlgSolution_msg203", "Precision" },
			{ "dlgSolution_msg204", "Number Of Modes" },
			{ "dlgSolution_msg205", "\u03b1" }, // alpha
			{ "dlgSolution_msg206", "\u03b2" }, // beta
			{ "dlgSolution_msg207", "\u03b8" }, // theta
			{ "dlgSolution_msg208", "\u03b3" }, // gamma
			{ "dlgSolution_msg209", "Num Max Steps" },
			{ "dlgSolution_msg210", "Num Max Iterations" },
			{ "dlgSolution_msg211", "Tolerance" },
			{ "dlgSolution_msg212", "Load Factor" },
			{ "dlgSolution_msg213", "Node Control" },
			{ "dlgSolution_msg214", "ActualDeltaTime" },
			{ "dlgSolution_msg215", "Arc Length" },
			{ "dlgSolution_msg216", "\u03bb" }, // lambda
			{ "dlgSolution_msg217", "q" },

			{ "dlgSolution_msg218", "Convergence Type" },
			{ "dlgSolution_msg219", "Force" },
			{ "dlgSolution_msg220", "Displacement" },
			{ "dlgSolution_msg221", "Force and Displacement" },

			{ "dlgSolution_msg000", "Modal Damping Vector" },
			{ "dlgSolution_msg000", "Convergence Type" },
			{ "dlgSolution_msg000", "Displacement Max" },

			{ "dlgSolution_msg222", "Print Step Increment" },

			{ "dlgSolution_msg101", "Arc Length Control" },
			{ "dlgSolution_msg102", "Frequencies and Vibration Modes" },
			{ "dlgSolution_msg103", "Time History" },
			{ "dlgSolution_msg104", "Parameters" },

			{ "dlgSolution_msg301", "This Solution Type is not possible" + "\nto the chosen Analysis Model." },

			{ "dlgSolution_msg302", "The solution is possible." + "\nVerify parameters to define." },

			{ "dlgSolution_msg303", "The combination [ " },
			{ "dlgSolution_msg304", " ] has not incremental load." },
			{ "dlgSolution_msg305", "Verify at the history the combination without incremental load." },

			// Framed Solver type
			{ "dlgSolverType_0", "Solver Type" },
			{ "dlgSolverType_1", "Cholesky Method" },
			{ "dlgSolverType_2", "Conjugate Gradients Method" },
			{ "dlgSolverType_3", "GFEM Procedure" },

			// Framed Attributes Dialog
			{ "dlgFramedAttr_msg0", "Attributes to frame elements" },
			{ "dlgFramedAttr_msg1", "Ts: Temperature at superior fiber" },
			{ "dlgFramedAttr_msg2", "Tn: Temperature at neutral fiber" },
			{ "dlgFramedAttr_msg3", "Ti: Temperature at inferior fiber" },
			{ "dlgFramedAttr_msg4", "Initial Node" },
			{ "dlgFramedAttr_msg5", "Final Node" },
			{ "dlgFramedAttr_msg6", "Image" },
			{ "dlgFramedAttr_msg7", "Loading" },
			{ "dlgFramedAttr_msg8", "Temperature variation" },
			
			//Isoparametric Mesh Dialog
			{ "dlgIsoMapping_msg0", "Generate Isoparametric Mesh" },       //INCLUSÃO
			{ "dlgIsoMapping_msg1", "Divide edge in" },
			{ "dlgIsoMapping_msg2", "parts." },
			{ "dlgClose", "Close" },


			// ------------------------------------------------------------------------------
			// Commands
			// ------------------------------------------------------------------------------

			// Command Draw Line / Polyline
			{ "cmdLine_msg0", "Drawing PolyEdges..." },
			{ "cmdLine_msg1", "Drawing Edges..." },
			{ "cmdLine_msg2", "Especify the first vertex..." },
			{ "cmdLine_msg3", "Especify the next vertex." },
			{ "cmdLine_msg4", "Exist: " },
			{ "cmdLine_msg5", "Vertex added at " },
			{ "cmdLine_msg6", "Insert vertex at edge " },
			{ "cmdLine_msg7", "Especify the second vertex: " },
			{ "cmdLine_msg8", "The vertex must be diferent..." },
			{ "cmdLine_msg9", "Already exist a edge between this vertex!" },
			{ "cmdLine_msg10", "Total of the existent edges: " },
			{ "cmdLine_msg11", "Already exist a curve with this vertex and control points!" },

			// Command Draw Circle
			{ "cmdCircle_msg1", "Draw Circle: Specify the center of the circle  or [ right button to end ]." },
			{ "cmdCircle_msg2", "Draw Circle: Specify the radius." },
			{ "cmdCircle_msg3", "Draw Circle: Already exist a circle in this position." },
			{ "cmdCircle_msg4", "Draw Circle: The points for center and radius must be diferent." },

			// Command Draw Arc
			{ "cmdArc_msg1", "Draw Arc: Specify the center point or [ right button to end ]." },
			{ "cmdArc_msg2", "Draw Arc: Specify the start point..." },
			{ "cmdArc_msg3", "Draw Arc: Specify the end point (counter-clockwise)." },
			{ "cmdArc_msg4", "Draw Arc: Already exist an arc in this position." },
			{ "cmdArc_msg5", "Draw Arc: The points to center, start and end must be diferent." },

			// Command Draw QuadraticCurve
			{ "cmdQuadCurve_msg1", "Draw Quadratic Curve: Specify the start point or [ right button to end ]." },
			{ "cmdQuadCurve_msg2", "Draw Quadratic Curve: Specify the control point..." },
			{ "cmdQuadCurve_msg3", "Draw Quadratic Curve: Specify the end point." },
			{ "cmdQuadCurve_msg4", "Draw Quadratic Curve: The initial and final points must be diferent." },

			// Command Draw CubicCurve
			{ "cmdCubicCurve_msg1", "Draw Cubic Curve: Specify the start point or [ right button to end ]." },
			{ "cmdCubicCurve_msg2", "Draw Cubic Curve: Specify the first control point..." },
			{ "cmdCubicCurve_msg3", "Draw Cubic Curve: Specify the second control point..." },
			{ "cmdCubicCurve_msg4", "Draw Cubic Curve: Specify the end point." },
			{ "cmdCubicCurve_msg5", "Draw Cubic Curve: The initial and final points must be diferent." },

			// Command Draw Point
			{ "cmdPoint_msg1", "Draw Vertex: one vertex was added at:  " },
			{ "cmdPoint_msg2", "Draw Vertex: This vertex already exist in the model." },
			{ "cmdPoint_msg3", "Draw Vertex: Already exist a vertex in this position." },
			{ "cmdPoint_msg4", "Draw Vertex: Insert a vertex at... " },

			// Command Cancel
			{ "cmdCancel_msg1", "Command:" },
			{ "cmdCancel_msg2", "Command canceled." },
			{ "cmdAddPtCancel_msg2", "  [ left button = Add Point  /  right button = Cancel ]." },

			// Command Draw Rectangle
			{ "cmdRectangle_msg1", "Rectangle: First Corner..." },
			{ "cmdRectangle_msg2", "Rectangle: Other Corner (Right Button to Cancel)." },
			{ "cmdRectangle_msg3", "Already exist a edge at this position." },

			// Command Draw Face
			{ "cmdFace_msg1", "Face: First Corner..." },
			{ "cmdFace_msg2", "Face: Other Corner (Right Button to Cancel)." },
			{ "cmdFace_msg3", "The selected edges doesn't form a closed polygon." },
			{ "cmdFace_msg4", "Select the edges in a sequence clockwise or counter-clockwise." },
			{ "cmdFace_msg5", "Select at least 3 edges." },
			{ "cmdFace_msg6", "One region was created." },

			// Command Snap
			{ "cmdSnap_msg1", "The Snap was activated again." },

			// Command Select
			{ "cmdSelect_msg0", "[ Right Button = selection by window. ]" },
			{ "cmdSelect_msg1", "[ Right Button = single selection ]" },
			{ "cmdSelect_msg2", "Select by line:  Give the start point..." },
			{ "cmdSelect_msg3", "Select by line:  Give the end point." },
			{ "cmdSelect_msg4", " objects was selected." },
			{ "cmdSelect_msg5", "The line don't cross any element." },
			{ "cmdSelect_msg6", "Select by window:  Give the first corner..." },
			{ "cmdSelect_msg7", "Select by window:  Give the other corner." },
			{ "cmdSelect_msg8", "All elements were selected." },
			{ "cmdSelect_msg9", "All edges were selected." },
			{ "cmdSelect_msg10", "All faces were selected." },
			{ "cmdSelect_msg11", "All vertex were selected." },
			{ "cmdSelect_msg12", "The selections were removed." },
			{ "cmdSelect_msg13", "Select objects:  " },
			{ "cmdSelect_msg14", " selected)" },
			{ "cmdSelect_msg15", "Select the edges that forms the bounds of the hole..." },
			{ "cmdSelect_msg16", "[ Right Button = make hole ]." },
			{ "cmdSelect_msg17", "Select objets before apply the command." },
			{ "cmdSelect_msg18", "Select some vertex..." },
			{ "cmdSelect_msg19", "Select some edges..." },
			{ "cmdSelect_msg20", "Select only Vertex" },
			{ "cmdSelect_msg21", "Select only Edge" },
			{ "cmdSelect_msg22", "Select only Region" },
			{ "cmdSelect_msg23", "Select only Node" },
			{ "cmdSelect_msg24", "Select only Frame Element" },
			{ "cmdSelect_msg25", "Select only Plane Element" },
			{ "cmdSelect_msg26", "Divide at N parts.\nSelect only plane elements." },
			{ "cmdSelect_msg27", "All boundaries were selected." },
			{
					"cmdSelect_msg28",
					"To define a boundary, select one region and any of its vertices.\n\n" + "The choose of the vertices can be made by the following ways:\n\n" + "a) Select < only one vertex > to define a cyclical boundary (it begins and \n" + "finished at the same vertex) or to define a boundary represented only by it;\n\n"
							+ "b) Select < two vertices >: one to define the start and another to the end;\n\n" + "c) Select < one by one > in a counter-clockwise orientation.\n\n" + "Selecting only the region, the boundary will be represented by its center.\n\n\n" + "The boundaries will be used for the Transfinite Mapping: \n\n" + "a) Lofting:   possible after defined two boundaries;\n"
							+ "b) Trilinear: possible after defined three boundaries;\n" + "c) Bilinear:  possible after defined four boundaries." },
			{ "cmdSelect_msg29", "Select only boundary." },
			{ "cmdSelect_msg30", "Divide at N parts.\nSelect only frame element." },
			{ "cmdSelect_msg31", "There aren't selected objects." },
			{ "cmdSelect_msg32", "Select one region for mapping." },
			{ "cmdSelect_msg33", "Select one region for triangulation." },
			{ "cmdSelect_msg34", "Select one Triangular or Quadrilateral region" + "\nthat has at least one vertex by side." },
			{ "cmdSelect_msg35", "Select one T3 or Q4 element for triangulation." },
			{ "cmdSelect_msg36", "[ Right Button = Remove all selection. ]" },

			// Command Triangulate
			{ "cmdTriang_msg1", "The selected region was triangulated." },

			// Command New
			{ "cmdNew_msg1", "A model  [ " },
			{ "cmdNew_msg2", " ]  was created." },
			{ "cmdNew_msg3", "Command  'New Model'  canceled." },

			// Command Distance
			{ "cmdDistance_msg1", "Distance >> Especify the first point:  " },
			{ "cmdDistance_msg2", "Distance >> Especify the second point:  " },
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
			{ "cmdRedraw_msg1", "Command: Redraw." },

			// Command MakeHole
			{ "cmdMakeHole_msg0", "Instruction:" + "\n1- Select a face where the hole will be created." + "\n2- Select the edges that defines the bounds of the hole." + "\n3- After selection, use the right button to finish." },
			{ "cmdMakeHole_msg1", "Select a face where the hole will be created..." },
			{ "cmdMakeHole_msg2", "Select the edges that forms the bounds of the hole..." },
			{ "cmdMakeHole_msg3", "The hole was maked." },
			{ "cmdMakeHole_msg4", "The selection don't define a closed polygon. Select edges at sequence clockwise or counterclockwise)." },
			{ "cmdMakeHole_msg5", "Select at least 2 objects." },
			{ "cmdMakeHole_msg6", "The selected object is not a face." },
			{ "cmdMakeHole_msg7", "The hole was removed." },
			{ "cmdMakeHole_msg8", "Draw the circular hole." },
			{ "cmdMakeHole_msg9", "Instruction:" + "\n1- Select a face where the hole will be created." + "\n2- Specify the center and radius of the circle." },
			{ "cmdMakeHole_msg10", "Instruction:" + "\n1- Select a face where the hole will be created." + "\n2- Specify the rectangle." },
			{ "cmdMakeHole_msg11", "Rectangular Hole: specify the first corner or [ right button to exit]." },
			{ "cmdMakeHole_msg12", "Rectangular Hole: specify the other corner." },
			{ "cmdMakeHole_msg13", "Circular Hole: specify the center or [ right button to end ]." },
			{ "cmdMakeHole_msg14", "Circular Hole: specify the radius." },

			// Command RemoveHole
			{ "cmdRemoveHole_msg0", "Give a click inside the hole or [ right button to exit]." },
			{ "cmdRemoveHole_msg1", "The hole was removed." },
			{ "cmdRemoveHole_msg2", "The indicated region don't represents a hole." },

			// Draw Frame
			{ "cmdDrawFrame_msg1", "Frame drawed: Columns= " },
			{ "cmdDrawFrame_msg2", "  Levels= " },
			{ "cmdDrawFrame_msg3", "  Z Planes = " },
			{ "cmdDrawFrame_msg4", "  Width= " },
			{ "cmdDrawFrame_msg5", "  Height= " },
			{ "cmdDrawFrame_msg6", "  Deep= " },
			{ "cmdDrawFrame_msg7", "Edges are overlaping (at all: " },
			{ "cmdDrawFrame_msg8", " ) and won't be generated." },

			// Command Draw Grid
			{ "cmdDrawGrid_msg1", "Grid drawed: Lx = " },
			{ "cmdDrawGrid_msg2", "  Lz = " },
			{ "cmdDrawGrid_msg3", "  eX = " },
			{ "cmdDrawGrid_msg4", "  eZ = " },

			// Command Open
			{ "cmdOpen_msg1", "File opened:  " },
			{ "cmdOpen_msg2", "The file" },
			{ "cmdOpen_msg3", "already is open." },
			{ "cmdOpen_msg4", "The file cant't be opened." },
			{ "cmdOpen_msg5", "dont't exist." },

			// Command Close
			{ "cmdClose_msg1", "The model " },

			// Command Pan
			{ "cmdPan_msg1", "Pan: click and move [ right button to cancel ]." },

			// Command Stretch
			{ "cmdStretch_msg0", "Stretch / Move:  Select one edge [ right button to cancel ]." },
			{ "cmdStretch_msg1", "Stretch / Move:  Specify a base point (at edge or a vertex or another point)..." },
			{ "cmdStretch_msg2", "Stretch / Move:  Move and specify the destination point." },

			// Command CopyObj
			{ "cmdCopyObj_msg0", "Copy:  Specify a base point [ right button to cancel ]." },
			{ "cmdCopyObj_msg1", "Copy:  Move and specify the destination point [ right button to cancel ]." },

			// Command MoveObj
			{ "cmdMoveObj_msg0", "Move:  Specify a base point [ right button to cancel ]." },
			{ "cmdMoveObj_msg0", "Move:  Move and specify the destination point [ right button to cancel ]." },

			// Command SetWorkPlane
			{ "cmdSetWorkPlane_msg1", "Plane" },

			// Command Break
			{ "cmdBreak_msg0", "Select two edes that intersection themselves." },
			{ "cmdBreak_msg1", "The selected edges are parallel." },
			{ "cmdBreak_msg2", "The selected edges are coincident." },
			{ "cmdBreak_msg3", "The intersection of this edges is at point: " },
			{ "cmdBreak_msg4", "It's not possible to break curve edges." },
			{ "cmdBreak_msg5", "The break at intersection is only valid to edges without curve." },
			{ "cmdBreak_msg6", "The selected element is not a L2." },

			// Command Move Vertex / Edge
			{ "cmdMove_msg1", "the vertex " },
			{ "cmdMove_msg2", "can't be moved. Already exist another with the same coordinates." },
			{ "cmdMove_msg3", "Comando Mover desfeito." },
			{ "cmdMove_msg4", "Displacements used >>" },
			{ "cmdMove_msg5", "Move Vertex" },
			{ "cmdMove_msg6", "Move Edges" },

			// Command TransformToFemModel
			{ "cmdTransfTo_msg1", "The mesh has been trasformed into a Finite Elements Model." },
			{ "cmdTransfTo_msg2", "Now define attibutes to the elements." },
			{ "cmdTransfTo_msg3", "The Finite Elements Model has been removed." },
			{ "cmdTransfTo_msg4", "Now the mesh can be edited again." },
			{ "cmdTransfTo_msg5", "Use the command [ Mesh >> Transform to FEM... ]." },

			// Command SetAttributesToMesh
			{ "cmdSetAttributesTo_msg1", "The mesh is prepared to receive attributes." },
			{ "cmdSetAttributesTo_msg2", "The attributes definition has been canceled." },
			{ "cmdSetAttributesTo_msg3", "Now the mesh can be edited again." },
			{ "cmdSetAttributesTo_msg4", "Use the command [ Mesh >> Define attributes... ]." },
			{ "cmdSetAttributesTo_msg5", "Verify the curves that wasn't discribed yet." },
			{ "cmdSetAttributesTo_msg6", "The regions wasn't discreted yet." },

			// Command Divide
			{ "cmdDivide_msg1", "The edge was divided into [ " },
			{ "cmdDivide_msg2", " ] parts." },
			{ "cmdDivide_msg3", " new vertex was inserted on the edge." },
			{ "cmdDivide_msg4", "The element " },
			{ "cmdDivide_msg5", " is a L2 element and make boundary with a plane element." + "\nFirst, use the command [Divide framed element]." },

			// Command Show/Hide
			{ "cmdShow_msg1", "All elements are visible now." },
			{ "cmdShow_msg2", "Any elements has been setted to invisible." },
			{ "cmdShow_msg3", "Any elements has been setted to visible." },

			// ParserGeoToMesh
			{ "cmdParserGM_msg0", "Parser: Geometry / Mesh" }, { "cmdParserGM_msg1", "Geometric Model Date" }, { "cmdParserGM_msg2", "Vertex = " }, { "cmdParserGM_msg3", "Edges = " }, { "cmdParserGM_msg4", "Regions = " },
			{ "cmdParserGM_msg5", "Mesh composition" },
			{ "cmdParserGM_msg6", "Use only framed elements" },
			{ "cmdParserGM_msg7", "Use only plane elements" },
			{ "cmdParserGM_msg8", "Combine elements: framed + plane" },
			{ "cmdParserGM_msg9", "First you must use the DIVIDE command over the circles." },

			// MakeBoundary
			{ "cmdMakeBoundary_msg0", "Select a boundary." }, { "cmdMakeBoundary_msg1", "A boundary was created with the vertices: | " }, { "cmdMakeBoundary_msg2", "A boundary was removed." }, { "cmdMakeBoundary_msg3", "The boundaries are defined. Make the mapping." }, { "cmdMakeBoundary_msg4", "The boundary [" }, { "cmdMakeBoundary_msg5", "] isn't a component of this region." },
			{ "cmdMakeBoundary_msg6", "The boundaries division aren't consistent." }, { "cmdMakeBoundary_msg7", "B1 different of B3  ou  B2 different of B4." }, { "cmdMakeBoundary_msg8", "B" }, { "cmdMakeBoundary_msg9", " point(s)." }, { "cmdMakeBoundary_msg10", "F1 different of F2." },
			{ "cmdMakeBoundary_msg11", "F1 different of F2 and of F3." },
			{ "cmdMakeBoundary_msg12", "The element [ " },
			{ "cmdMakeBoundary_msg13", " ] isn't a good choice. \nUse the Undo command." },

			// Make Region
			{ "cmdMakeRegion_msg0", "Mapping" }, { "cmdMakeRegion_msg1", "A Lofting region was mapped with elements " }, { "cmdMakeRegion_msg2", "A Trilinear region was mapped with elements " }, { "cmdMakeRegion_msg3", "A Bilinear region was mapped with elements " }, { "cmdMakeRegion_msg4", "Shape of the element" }, { "cmdMakeRegion_msg5", "Transversal direction" },
			{ "cmdMakeRegion_msg6", "Number of elements" }, { "cmdMakeRegion_msg7", "Linear divisor" }, { "cmdMakeRegion_msg8", "Image" },
			{ "cmdMakeRegion_msg9", "The mesh has been generated!" + "\nThe selected object isn't a region." },

			// SaveAs
			{ "cmdSaveAsTitle", "Save as" }, { "cmdSaveAsWarning", "Warning" }, { "cmdSaveAsWarning1", "The file \"" },
			{ "cmdSaveAsWarning2", "\" already exists." },
			{ "cmdSaveAsWarning3", "\nDo you want to replace it?" },
			{ "cmdSaveAsSavedFile", "Saved file" },

			// OpenFrameGeoCommand
			{ "cmdOpenFrameWarning", "Error" },
			{ "cmdOpenFrameWarning1", "The file \"" },
			{ "cmdOpenFrameWarning2", "\" doesn't exist." },
			{ "cmdOpenFrameWarning3", "Could not open file." },

			// NewStartMenuDialog
			{ "dlgNSMDTitle", "New Project" },

			// Check Model
			{ "cmdCheckModel_msg1", "\nVerifying the model data:" },
			{ "cmdCheckModel_msg2", "Model's data:  errors found = [ " },
			{ "cmdCheckModel_msg3", " ]. \nVerify the error report through the history." },
			{ "cmdCheckModel_msg4", "The model's data are correct!" },
			{ "cmdCheckModel_msg5", "MeshModel ok.  Generating the FemModel..." },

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
			{ "cmdNodalAttributes_msg1", "Setting attributes to nodes..." }, { "cmdNodalAttributes_msg2", "Some restraints has been apllied." }, { "cmdNodalAttributes_msg3", "Some springs has been defined." }, { "cmdNodalAttributes_msg4", "Load apllied." }, { "cmdNodalAttributes_msg5", "Some displacements has been defined." },
			{ "cmdNodalAttributes_msg6", "Node attributes canceled." },

			// ElementAttributes
			{ "cmdElemAttributes_msg0", "Element Attributes" }, { "cmdElemAttributes_msg1", "Defining attributes to elements..." }, { "cmdElemAttributes_msg2", "Loading applied." }, { "cmdElemAttributes_msg3", "Attributes defined to any elements." }, { "cmdElemAttributes_msg4", "Element" }, { "cmdElemAttributes_msg5", "Section Type" }, { "cmdElemAttributes_msg6", "Section Material" },
			{ "cmdElemAttributes_msg7", "Analysis Model" }, { "cmdElemAttributes_msg8", "Defined by layer" }, { "cmdElemAttributes_msg9", "Cross sections wasn't defined in the model yet." }, { "cmdElemAttributes_msg10", "Constitutive Model" }, { "cmdElemAttributes_msg11", "Temperature changes" }, { "cmdElemAttributes_msg12", "End releases" }, { "cmdElemAttributes_msg13", "Pre-Strains" },
			{ "cmdElemAttributes_msg14", "Initial equivalent nodal forces" }, { "cmdElemAttributes_msg15", "Integration Order" }, { "cmdElemAttributes_msg16", "Automatic" }, { "cmdElemAttributes_msg17", "Linear" }, { "cmdElemAttributes_msg18", "Quadratic" }, { "cmdElemAttributes_msg19", "Cubic" }, { "cmdElemAttributes_msg20", "Quartic" }, { "cmdElemAttributes_msg21", "Problem Driver" },

			// Make FemModelCommand
			{ "cmdMakeFEM_msg1", "The Finite Elements Model was created." + "\nTo solution, press the button [PROCESSOR]." }, { "cmdMakeFEM_msg2", "The INSANE isn't able to process " + "\nmodels with combined elements." },
			{ "dlgMaterial_msg0", "Material" },
			{ "dlgFunction_msg1", "Functions Media" },
			{ "dlgFunction_msg2", "Included in Model" },
			{ "dlgMaterial_msg3", "Properties" },
			{ "dlgMaterial_msg4", "Options" },
			{ "dlgFunction_msg5", "Static distribution Functions" },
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
			
	// ------------------------------------------------------------------------------
	// END OF LOCALIZED KEY/VALUE PAIRS
	};

}
