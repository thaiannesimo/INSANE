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
 * Class containig localized settings for package br.dees.ufmg.insane.drawingAreaJOGL<br>
 * Default (english) version.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 19 mar 09
 */
public class DrawingAreaJOGL extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Dialogs

		// Commons
		{"dlgVertexID", "Vertex ID"},
		{"dlgCoordX", "Coordinate X"},
		{"dlgCoordX2", "Coord X"},
		{"dlgCoordY", "Coordinate Y"},
		{"dlgCoordY2", "Coord Y"},
		{"dlgCoordZ", "Coordinate Z"},
		{"dlgCoordZ2", "Coord Z"},
		{"dlgEdgeID", "Edge ID"},
		{"dlgFaceID", "Face ID"},

		{"dlgStart", "Start"},
		{"dlgEnd", "End"},
		{"dlgCenter", "Center"},

		{"dlgFill", "Fill polygon (make face)"},
		{"dlgExisting", "Use existing vertex"},
		{"dlgCreateNew", "Create new vertex"},
		{"dlgFit", "Fit the drawing automatically."},

		{"dlgApply", "Apply"},
		{"dlgAccept", "Accept"},
		{"dlgCancel", "Cancel"},
		{"dlgClose", "Close"},
		{"dlgNull", "null"},
		{"dlgSelect", "Select"},

		{"dlgVertexExists", "This vertex already exists!"},
		{"dlgEdgeExists", "This edge already exists!"},
		{"dlgFaceExists", "This face already exists!"},
		
		// Lock Z Dialog
		{"dlgLockZTitle", "Lock Z Coordinate"},
		{"dlgLockZPR", "Pick Reference"},
		{"dlgLockZUR", "Use Picked Reference"},

		// Break Edge Relative Dialog
		{"dlgBERTitle", "Break Edge Relative"},
		{"dlgBERPanelInfo", "Information"},
		{"dlgBERLenght", "Lenght"},
		{"dlgBERPanelFeat", "Features"},
		{"dlgBERRefV", "Reference vertex:"},
		{"dlgBERStart", "start"},
		{"dlgBEREnd", "end"},
		{"dlgBERDist", "Distance"},
		{"dlgBERHalf", "Half"},

		// Color Settings Dialog
		{"dlgCSTitle", "Color Settings"},
		{"dlgCSElements", "Elements"},
		{"dlgCSVertices", "Vertices"},
		{"dlgCSCtrl", "Control points"},
		{"dlgCSEdges", "Edges"},
		{"dlgCSFID", "Face's ID"},
		{"dlgCSDA", "Drawing area"},
		{"dlgCSGrid", "Grid"},
		{"dlgCSSelV", "Selected vertices"},
		{"dlgCSSelE", "Selected edges"},
		{"dlgCSSelF", "Selected faces"},

		// Configure Elements Dialog
		{"dlgCETitle", "Configure Elements"},
		{"dlgCEPanelVertices", "Vertices"},
		{"dlgCEVerticesColor", "Color"},
		{"dlgCEVerticesShow", "Show"},
		{"dlgCEVerticesID", "ID on"},
		{"dlgCEVerticesSelectable", "Selectable"},
		{"dlgCEVerticesFontSize", "Font size"},
		{"dlgCEVerticesMarkSize", "Mark size"},
		{"dlgCEVerticesShowCoords", "Show Coordinates"},
		{"dlgCEPanelEdges", "Edges"},
		{"dlgCEEdgesColor", "Color"},
		{"dlgCEEdgesShow", "Show"},
		{"dlgCEEdgesID", "ID on"},
		{"dlgCEEdgesSelectable", "Selectable"},
		{"dlgCEEdgesFontSize", "Font size"},
		{"dlgCEEdgesShowCtrl", "Show control points"},
		{"dlgCEPanelFaces", "Faces"},
		{"dlgCEFacesColor", "Color"},
		{"dlgCEFacesShow", "Show"},
		{"dlgCEFacesID", "ID on"},
		{"dlgCEFacesSelectable", "Selectable"},
		{"dlgCEFacesFontSize", "Font size"},
		{"dlgCEFacesFilling", "Filling"},
		{"dlgCEPanelAttributes", "Attributes"},
		{"dlgCEPanelNode", "Node"},
		{"dlgCEShowRestraints", "Show restraints"},
		{"dlgCEShowSprings", "Show springs"},
		{"dlgCEShowPreDisp", "Show pre-displacements"},
		{"dlgCEShowNodalLoads", "Show nodal loads"},
		{"dlgCEPanelElement", "Element"},
		{"dlgCEShowReleases", "Show releases"},
		{"dlgCEShowTemperature", "Show temperature changes"},
		{"dlgCEShowCrossSection", "Show cross section IDs"},
		{"dlgCEShowElementLoads", "Show element loads"},

		// Copy Object Dialog
		{"dlgCOTitle", "Copy Objects"},
		{"dlgCOPanelVertices", "Vertices to copy"},
		{"dlgCOPanelEdges", "Edges to copy"},
		{"dlgCOPanelFaces", "Faces to copy"},
		{"dlgCOPanelBase", "Base point"},
		{"dlgCOGetBasePoint", "Get base point"},
		{"dlgCOPanelFinal", "Final point"},
		{"dlgCOGetFinalPoint", "Get final point"},
		{"dlgCOExistingVertex", "Existing vertex"},
		{"dlgCONonExistingVertex", "Non-existing vertex"},
		{"dlgCOGetPointFromView", "Get point from view"},

		// Divide Edges Dialog
		{"dlgDETitle", "Divide Edges"},
		{"dlgDEPanelCharacteristics", "Characteristics"},
		{"dlgDEDivideIn", "Divide in"},
		{"dlgDESegments", "segments."},
		{"dlgDEOnlyNew", "Only insert new vertices."},
		{"dlgDEBreak", "Break on the intersections."},
		{"dlgDEMsg1", "ATTENTION: When breaking the original"},
		{"dlgDEMsg2", "edge this command creates straight edges"},
		{"dlgDEMsg3", "connecting its vertices."},
		
		// Draw Arc Dialog
		{"dlgDATitle", "Draw Arc"},
		{"dlgDAMakeCircularRegion", "Make circular region (closed polygon)"},
		{"dlgDAMsg1", "ATTENTION: The distances between the center and the start and end vertices must be equal!"},
		{"dlgDAMsg2", "                    Otherwise, use either the commands 'Draw Cubic Curve' or 'Draw Quadratic Curve'."},
		{"dlgDAMsgDist1", "Distance CENTER-START = "},
		{"dlgDAMsgDist2", "\nDistance CENTER-END = "},
		{"dlgDAMsgDist3", "\n\nThe distances between the pairs [center-start]\nand [center-end] are different!"},
		
		// Draw Circle Dialog
		{"dlgDCTitle", "Draw Circle"},
		{"dlgDCUseExisting", "Use an existing vertex as center."},
		{"dlgDCCreateNew", "Create a new vertex to use as center."},
		{"dlgDCPanelExisting", "Existing Vertex"},
		{"dlgDCPanelNew", "New Vertex"},
		{"dlgDCRay", "Ray size"},
		{"dlgDCEdgePosition", "Edge's Vertex Position"},
		{"dlgDCRight", "Right"},
		{"dlgDCLeft", "Left"},
		{"dlgDCUp", "Up"},
		{"dlgDCDown", "Down"},
		
		// Draw Cubic Curve Dialog
		{"dlgDCCTitle", "Draw Cubic Curve"},
		{"dlgDCCControl1", "Control 1"},
		{"dlgDCCControl2", "Control 2"},
		{"dlgDCCClosePoly", "Make circular region (closed polygon), using Control 1."},

		// Draw Edge Dialog
		{"dlgDEdTitle", "Draw Edge"},
		{"dlgDEPanelV1", "Vertex 1"},
		{"dlgDEPanelV2", "Vertex 2"},

		// Draw Circular Face Dialog (DrawFaceCirDialog)
		{"dlgDCFTitle", "Draw Circular Face"},

		// Draw Rectangular Face Dialog (DrawFaceRecDialog)
		{"dlgDRFTitle", "Draw Rectangular Face"},
		{"dlgDRFPanelV1", "Vertex 1 (center)"},
		{"dlgDRFPanelV2", "Vertex 2 (border)"},
		{"dlgDRFMsg", "ATTENTION: The vertices form the rectangle's diagonal."},
				
		
		// Draw Wall (DrawWallDialog)
		{"dlgDWTitle", "Draw Wall"},
		{"dlgDWMsg", "ATTENTION: The vertices form the diagonal of the wall."},
		{"dlgDWSub", "Subdivisions"},
		{"dlgDWHor", "Horizontal"},
		{"dlgDWVer", "Vertical"},
		{"dlgDWPanelV1", "Vertex 1"},
		{"dlgDWPanelV2", "Vertex 2"},
		
		// Draw Frame Wall (DrawFrameWallDialog)
		{"dlgDFWTitle", "Draw Frame Wall"},
		{"dlgDFWMsg", "ATTENTION: The vertices form the diagonal of the wall."},
		{"dlgDFWSub", "Subdivisions"},
		{"dlgDFWHor", "Horizontal"},
		{"dlgDFWVer", "Vertical"},
		{"dlgDFWPanelV1", "Vertex 1"},
		{"dlgDFWPanelV2", "Vertex 2"},

		//Draw Slab (DrawSlabDialog)
		{"dlgDSTitle", "Draw Slab"},
		{"dlgDSMsg", "ATTENTION: The vertices form the diagonal of the slab."},
		{"dlgDSSub", "Subdivisions"},
		{"dlgDSAxisX", "Axis X"},
		{"dlgDSAxisY", "Axis Y"},
		
		//Draw Frame Slab (DrawFrameSlabDialog)
		{"dlgDFSTitle", "Draw Frame Slab"},
		{"dlgDFSMsg", "ATTENTION: The vertices form the diagonal of the slab."},
		{"dlgDFSSub", "Subdivisions"},
		{"dlgDFSAxisX", "Axis X"},
		{"dlgDFSAxisY", "Axis Y"},

		//Draw Spherical Dome (DrawSphericalDomeDialog)
		{"dlgDSDTitle", "Draw Spherical Dome"},
		{"dlgDSDVertexCenter", "Vertex (center)"},
		{"dlgDSDRay", "Ray"},
		{"dlgDSDRaySize", "Size"},
		{"dlgDSDOrientation", "Orientation (axis Z)"},
		{"dlgDSDZPositive", "Z Positive"},
		{"dlgDSDZNegative", "Z Negative"},
		{"dlgDSDSub", "Subdivisions"},
		{"dlgDSDTrop", "Tropics"},
		{"dlgDSDMeridian", "Meridians"},
		{"dlgDSDError1", "ERROR: number format!"},
		{"dlgDSDError2", "\n\n1- The vertex coordinates and the ray must be real numbers."},
		{"dlgDSDError3", "\n2- The ray must be positive."},
		{"dlgDSDError4", "\n3- The subdivisions (tropics and meridians) must be" +
		" integers: tropics >= 0 and meridians >= 4."},
		
		//Draw Frame Spherical Dome (DrawFrameSphericalDomeDialog)
		{"dlgDFSDTitle", "Draw Frame Spherical Dome"},
		{"dlgDFSDVertexCenter", "Vertex (center)"},
		{"dlgDFSDRay", "Ray"},
		{"dlgDFSDRaySize", "Size"},
		{"dlgDFSDOrientation", "Orientation (axis Z)"},
		{"dlgDFSDZPositive", "Z Positive"},
		{"dlgDFSDZNegative", "Z Negative"},
		{"dlgDFSDSub", "Subdivisions"},
		{"dlgDFSDTrop", "Tropics"},
		{"dlgDFSDMeridian", "Meridians"},
		{"dlgDFSDError1", "ERROR: number format!"},
		{"dlgDFSDError2", "\n\n1- The vertex coordinates and the ray must be real numbers."},
		{"dlgDFSDError3", "\n2- The ray must be positive."},
		{"dlgDFSDError4", "\n3- The subdivisions (tropics and meridians) must be" +
		" integers: tropics >= 0 and meridians >= 4."},

		//Draw Plane Shell (DrawPlaneShellDialog)
		{"dlgDPSTitle", "Draw Plane Shell"},
		{"dlgDPSVertex1", "Vertex 1"},
		{"dlgDPSVertex2", "Vertex 2"},
		{"dlgDPSSubdivisions", "Subdivisions"},
		{"dlgDPSSubHor", "Horizontal"},
		{"dlgDPSSubVer", "Vertical"},
		{"dlgDPSSpace", "Space"},
		{"dlgDPSXY", "XY Plane"},
		{"dlgDPSYZ", "YZ Plane"},
		{"dlgDPSXZ", "XZ Plane"},
		{"dlgDPSError", "ERROR: number format!"},
		{"dlgDPSError1", "\n\n1- The vertex 1 and 2 coordinates must be real numbers."},
		{"dlgDPSError2", "\n2- The subdivisions (horizontal and vertical) must be " +
		"integers positives."},
		{"dlgDPSError3", "ERRO: is impossible to create, in this plane, a rectangle" +
		" whith the given vertexs."},
		
		//Draw Frame Plane Shell (DrawFramePlaneShellDialog)
		{"dlgDFPSTitle", "Draw Frame Plane Shell"},
		{"dlgDFPSVertex1", "Vertex 1"},
		{"dlgDFPSVertex2", "Vertex 2"},
		{"dlgDFPSSubdivisions", "Subdivisions"},
		{"dlgDFPSSubHor", "Horizontal"},
		{"dlgDFPSSubVer", "Vertical"},
		{"dlgDFPSSpace", "Space"},
		{"dlgDFPSXY", "XY Plane"},
		{"dlgDFPSYZ", "YZ Plane"},
		{"dlgDFPSXZ", "XZ Plane"},
		{"dlgDFPSError", "ERROR: number format!"},
		{"dlgDFPSError1", "\n\n1- The vertex 1 and 2 coordinates must be real numbers."},
		{"dlgDFPSError2", "\n2- The subdivisions (horizontal and vertical) must be " +
		"integers positives."},
		{"dlgDFPSError3", "ERRO: is impossible to create, in this plane, a rectangle" +
		" whith the given vertexs."},

		//Draw Cylindrical Shell (DrawCylindricalShell)
		{"dlgDCYSTitle", "Draw Cylindrical Shell"},
		{"dlgDCYSVertex", "Vertex (rotation axis)"},
		{"dlgDCYSSubdivisions", "Subdivisions"},
		{"dlgDCYSSubHor", "Horizontal"},
		{"dlgDCYSSubVer", "Vertical"},
		{"dlgDCYSDim", "Dimensions"},
		{"dlgDCYSAngle", "Angle (deg.)"},
		{"dlgDCYSAngleD", ""},
		{"dlgDCYSSize", "Size"}, 
		{"dlgDCYSRay", "Ray"},
		{"dlgDCYSError", "ERROR: number format!"},
		{"dlgDCYSError1", "\n\n1- The vertex coordinates and the ray must be real " +
		"numbers (ray > 0)."},
		{"dlgDCYSError2", "\n2- The subdivisions (horizontal and vertical) must be " +
		"integers positives."},
		{"dlgDCYSError3", "\n3- The angle and the size of the cylinder must be real" +
		" numbers (angle != 0  and  size > 0)."},
		
		//Draw Frame Cylindrical Shell (DrawFrameCylindricalShell)
		{"dlgDFCYSTitle", "Draw Frame Cylindrical Shell"},
		{"dlgDFCYSVertex", "Vertex (rotation axis)"},
		{"dlgDFCYSSubdivisions", "Subdivisions"},
		{"dlgDFCYSSubHor", "Horizontal"},
		{"dlgDFCYSSubVer", "Vertical"},
		{"dlgDFCYSDim", "Dimensions"},
		{"dlgDFCYSAngle", "Angle (deg.)"},
		{"dlgDFCYSAngleD", ""},
		{"dlgDFCYSSize", "Size"}, 
		{"dlgDFCYSRay", "Ray"},
		{"dlgDFCYSError", "ERROR: number format!"},
		{"dlgDFCYSError1", "\n\n1- The vertex coordinates and the ray must be real " +
		"numbers (ray > 0)."},
		{"dlgDFCYSError2", "\n2- The subdivisions (horizontal and vertical) must be " +
		"integers positives."},
		{"dlgDFCYSError3", "\n3- The angle and the size of the cylinder must be real" +
		" numbers (angle != 0  and  size > 0)."},

		//Draw Section (DrawSectionDialog) 
		{"dlgDSectionTitle", "Draw Section"},
		{"dlgDSectionVertex", "Vertex"},
		{"dlgDSectionDim", "Dimensions"},
		{"dlgDSectionLength", "Length"},
		{"dlgDSectionHeight", "Height"},
		{"dlgDSectionBreadth", "Breadth"},
		{"dlgDSectionModels", "Model"},
		{"dlgDSectionModelT", "T"},
		{"dlgDSectionModelI", "I"},
		{"dlgDSectionModelC", "C"},
		{"dlgDSectionModelL", "L"},
		{"dlgDSectionSub", "Subdivisions"},
		{"dlgDSectionError", "Error: data input."},
		{"dlgDSectionError2", "Error: the number of subdivisions on the field Breadth must be a" +
		" even integer."},

		//Draw Frame Section (DrawFrameSectionDialog) 
		{"dlgDFSectionTitle", "Draw Frame Section"},
		{"dlgDFSectionVertex", "Vertex"},
		{"dlgDFSectionDim", "Dimensions"},
		{"dlgDFSectionLength", "Length"},
		{"dlgDFSectionHeight", "Height"},
		{"dlgDFSectionBreadth", "Breadth"},
		{"dlgDFSectionModels", "Model"},
		{"dlgDFSectionModelT", "T"},
		{"dlgDFSectionModelI", "I"},
		{"dlgDFSectionModelC", "C"},
		{"dlgDFSectionModelL", "L"},
		{"dlgDFSectionSub", "Subdivisions"},
		{"dlgDFSectionError", "Error: data input."},
		{"dlgDFSectionError2", "Error: the number of subdivisions on the field Breadth must be a" +
		" even integer."},
		
		
		// Draw Multiline Dialog
		{"dlgDMTitle", "Draw Multiline"},
		{"dlgDMPanelVCoords", "Vertex Coords"},
		{"dlgDMAddV", "Add Vertex"},
		{"dlgDMClosePoly", "Close Poly"},
		{"dlgDMMakeFace", "Make Face"},
		{"dlgDMMsg", "There must be at least 3 edges to compose a face!"},

		// Draw Quad Dialog
		{"dlgDQCTitle", "Draw Quadratic Curve"},
		{"dlgDQCControl", "Control"},
		{"dlgDQCClosePoly", "Close polygon (using a straight edge)."},
		
		// Draw Rectangle Dialog
		{"dlgDRTitle", "Draw Rectangle"},

		// Draw Region Dialog
		{"dlgDReTitle", "Draw Region"},
		{"dlgDRePanelMethod", "Method to create face"},
		{"dlgDReMsg4", "OBS.: The face is created using only straight edges."},
		{"dlgDRePanelEdges", "Create by Edges"},
		{"dlgDReAddEdge", "+ Edge"},
		{"dlgDReClear", "Clear"},
		{"dlgDReFinish", "Finish!"},
		{"dlgDRePanelSelectedEdges", "Selected Edges"},
		{"dlgDRePanelVertex", "Create by Vertices"},
		{"dlgDReAddVertex", "+ Vertex"},
		{"dlgDRePanelSelectedVertices", "Selected Vertices"},
		{"dlgDReByEdges", "By edges"},
		{"dlgDReByVertices", "By vertices"},
		{"dlgDReMsg1", "ATTENTION: If you use the method 'Create by Vertices'"},
		{"dlgDReMsg2", "be sure that the vertices are selected in the correct"},
		{"dlgDReMsg3", "order (clockwise or counter-clockwise)."},
		{"dlgDReMsg4", "You must select a closed polygon to create a face!"},
		{"dlgDReMsg5", "You must select at least 3 vertices to compose a face!"},
		
		// Draw Vertex Dialog
		{"dlgDVTitle", "Draw Vertex"},
		{"dlgDVCoords", "Coordinates"},

		// Edge Info Dialog
		{"dlgEITitle", "Edge Info"},
		{"dlgEIPanelIFV", "Initial/Final Vertices"},
		{"dlgEIGetV", "get vertices"},
		{"dlgEIIniV", "Initial Vertex ID: "},
		{"dlgEIFinV", "Final Vertex ID: "},
		{"dlgEISwap", "swap vertices"},
		{"dlgEIFirstVID", "1st Vertex ID"},
		{"dlgEISecVID", "2nd Vertex ID"},
		{"dlgEIGetEID", "get edge ID"},
		
		// Face Info Dialog
		{"dlgFITitle", "Face Info"},
		{"dlgFIGetInfo", "Get Info"},
		{"dlgFIVertices", "Vertices"},
		{"dlgFIEdges", "Edges"},
		
		// Make Circular Hole Dialog
		{"dlgMCHTitle", "Draw Circular Hole"},
		{"dlgMCHFaceSelection", "Face Selection"},
		{"dlgMCHMsg", "You must select an existing face!"},
		
		// Make Polygonal Hole Dialog
		{"dlgMPHTitle", "Make Polygonal Hole"},
		{"dlgMPHOFace", "Original Face"},
		{"dlgMPHPolyVCoords", "Polygon Vertex Coordinates"},
		{"dlgMPHMakeHole", "Make Hole"},
		{"dlgMPHMsg", "There must be at least 3 edges to make the hole!"},
		
		// Make Rectangular Hole Dialog
		{"dlgMRHTitle", "Draw Rectangular Hole"},
		
		// Mirror Object Dialog
		{"dlgMOTitle", "Mirror Objects"},
		{"dlgMOPanelPlane", "Plane of the mirror"},
		{"dlgMOPositionZ", "Position of the mirror at axis Z ="},
		{"dlgMOPositionY", "Position of the mirror at axis Y ="},
		{"dlgMOPositionX", "Position of the mirror at axis X ="},
		{"dlgMOPanelDetails", "Details"},
		{"dlgMODelete", "Delete the original objects."},
		
		// Move Edge Dialog
		{"dlgMETitle", "Move Edges"},
		{"dlgMEMove", "Move"},
		
		// Move Object Dialog
		{"dlgMoObTitle", "Move Objects"},
		{"dlgMoObPanelV", "Vertices to Move"},
		{"dlgMoObPanelE", "Edges to Move"},
		{"dlgMoObPanelF", "Faces to Move"},
		
		// Move Vertex Dialog
		{"dlgMVTitle", "Move Vert."},
		
		// Objects Info Dialog
		{"dlgOITitle", "Objects Info"},
		{"dlgOINumberV", "Number of Vertices: "},
		{"dlgOINumberE", "Number of Edges: "},
		{"dlgOINumberF", "Number of Faces: "},
		{"dlgOIRefreshPanel", "Refresh Panel"},
		{"dlgOIRenumber", "Renumber Objects"},
		
		// Offset Object Dialog
		{"dlgOfOTitle", "Offset Objects"},
		{"dlgOfOPanelAxis", "Axis"},
		{"dlgOfONumberOfCopies", "Number of copies:"},
		{"dlgOfODistance", "Distance (+/-):"},
		
		// Remove Hole Dialog
		{"dlgRHTitle", "Remove Hole"},
		{"dlgRHHoles", "Holes"},
		{"dlgRHVertices", "Vertices"},
		{"dlgRHRemove", "Remove Selected Hole"},
		{"dlgRHLabelH", "Hole "},
		{"dlgRHLabelV", "Vertex "},

		// Remove Objects Dialog
		{"dlgROTitle", "Remove Objects"},
		{"dlgROVertex", "Vertex"},
		{"dlgRORemove", "Remove"},
		{"dlgROEdge", "Edge"},
		{"dlgROFace", "Face"},
		{"dlgRORemoveAll", "Remove all objects"},
		
		// Rotate Object Dialog
		{"dlgRotOTitle", "Rotate Objects"},
		{"dlgRotORotAxis", "Rotation Axis"},
		{"dlgRotOAxisPosition", "Axis Positions"},
		{"dlgRotORotAngle", "Rotation angle =                  degrees."},
		{"dlgRotOMakeCopies", "Make copies"},
		
		// Scale Objects Dialog
		{"dlgSOTitle", "Scale Objects"},
		{"dlgSOScaleFactor", "Scale Factor"},
		{"dlgSOUniform", "Uniform scale"},

		// Select By Name Dialog
		{"dlgSBNTitle", "Select by Name"},
		{"dlgSBNPanelObj", "Not selected"},
		{"dlgSBNPanelSel", "Selected"},
		{"dlgSBNPanelShow", "Show/Hide (on lists)"},
		{"dlgSBNCheckV", "Vertices"},
		{"dlgSBNCheckV_Ctrl", "Control points"},
		{"dlgSBNCheckE", "Edges"},
		{"dlgSBNCheckE_S", "Straight lines"},
		{"dlgSBNCheckE_C", "Circles"},
		{"dlgSBNCheckE_A", "Arcs"},
		{"dlgSBNCheckE_Q", "Quadratic curves"},
		{"dlgSBNCheckE_Cu", "Cubic curves"},
		{"dlgSBNCheckF_C", "Completes"},
		{"dlgSBNCheckF_W", "With hole"},
			
		// Settings Dialog
		{"dlgSTitle", "Settings"},
		{"dlgSApply", "Apply changes to all views"},
		{"dlgSGeneral" , "General"},
		{"dlgSShowV", "Show vertices"},
		{"dlgSShowE", "Show edges"},
		{"dlgSShowF", "Show faces"},
		{"dlgSSelecV", "Vertices selectable"},
		{"dlgSSelecE", "Edges selectable"},
		{"dlgSSelecF", "Faces selectable"},
		{"dlgSMarkSize", "Mark size:"},
		{"dlgSShowCoords", "Show coordinates"},
		{"dlgSColors", "Colors"},
		{"dlgSUnselected", "Unselected"},
		{"dlgSSelected", "Selected"},
		{"dlgSID", "Identification"},
		{"dlgSIDOnOff", "ID on / off"},
		{"dlgSFontSize", "Font size:"},
		{"dlgSFontS", "small"},
		{"dlgSFontR", "regular"},
		{"dlgSFontL", "large"},
		{"dlgSThickness", "Thickness:"},
		{"dlgSShowCtrl", "Show control points"},
		{"dlgSOpaqueColors", "Opaque colors"},
		{"dlgSTransparency", "Transparency:"},
		
		// Vertex Info Dialog
		{"dlgVITitle", "Vertex Info"},
		{"dlgVIGetCoords", "get coordinates"},
		{"dlgVIGetVID", "get vertex ID"},
		
		// Mouse Commands

		// Commons
		{"cmdRight", "Right click to end command."},
		{"cmdSelect", "Select some objects."},
		{"cmdOR", "[or] "},

		// Break Edge At Intersection Command
		{"cmdBEAIMsg1", "There is no insersection point."},
		{"cmdBEAIMsg2", "Select only two intersecting edges."},

		// Break Edge Relative Command
		{"cmdBERMsg1", "It's not possible to break curve edges."},
		{"cmdBERMsg2", "Select one edge."},
		{"cmdBERMsg3", "Select only one edge."},

		// Break Edge Using Vertex Command
		{"cmdBEUVMsg", "Select only one edge and one vertex."},

		// Copy Objects Mouse Command
		{"cmdCOMsg1", "Select the base point to copy."},
		{"cmdCOMsg2", "Select the final point to finish."},
		
		// Draw Arc Mouse Command
		{"cmdDAMsg1", "Select the arc's center point."},
		{"cmdDAMsg2", "Select the arc's initial point."},
		{"cmdDAMsg3", "Select the arc's final point to finish."},
		
		// Draw Circle Mouse Command
		{"cmdDCMsg1", "Select the circle's center point."},
		{"cmdDCMsg2", "Determine the circle's ray to finish."},

		// Draw Cubic Mouse Command
		{"cmdDCuMsg1", "Select the cubic's initial point."},
		{"cmdDCuMsg2", "Select the cubic's first control point."},
		{"cmdDCuMsg3", "Select the cubic's second control point."},
		{"cmdDCuMsg4", "Select the cubic's final point to finish."},

		// Draw Edge Mouse Command
		{"cmdDEMsg1", "Select the edge's initial point."},
		{"cmdDEMsg2", "Select the edge's final point to finish."},

		// Draw Face Circle Mouse Command
		{"cmdDFCMsg1", "Select the circular face's center point."},
		{"cmdDFCMsg2", "Determine the circular face's ray to finish."},

		// Draw Face Rectangle Mouse Command
		{"cmdDFRMsg1", "Select the rectangular face's initial point."},
		{"cmdDFRMsg2", "Select the rectangular face's final point to finish."},

		// Draw Multiline Mouse Command
		{"cmdDMMsg1", "Select the initial point."},
		{"cmdDMMsg2", "Select other points to continue the multiline."},

		// Draw Quad Mouse Command
		{"cmdDQMsg1", "Select the quad's initial point."},
		{"cmdDQMsg2", "Select the quad's control point."},
		{"cmdDQMsg3", "Select the quad's final point to finish."},

		// Draw Rectangle Mouse Command
		{"cmdDRMsg1", "Select the rectangle's initial point."},
		{"cmdDRMsg2", "Select the rectangle's final point to finish."},

		// Draw Region Selected Command
		{"cmdDReMsg1", "Error!!!"},
		{"cmdDReMsg2", "You must select a closed polygon to compose a face!"},
		{"cmdDReMsg3", "You must select at least 3 vertices to compose a face!"},

		// Draw Vertex Mouse Command
		{"cmdDVMsg", "Select a point to draw a vertex."},

		// Join Edges Command
		{"cmdJEMsg1", "The command cannot be executed due to one of the following problems:\n"},
		{"cmdJEMsg1_1", "1) The two selected edges do not have a common vertex;\n"},
		{"cmdJEMsg1_2", "2) The two selected edges have more than one common vertex on their ends or\n"},
		{"cmdJEMsg1_3", "3) The common vertex is not on the end of the edges."},
		{"cmdJEMsg2", "Select only two edges to join."},
		{"cmdJEMsg3", "Select two edges to join."},

		// Make Circular Hole Mouse Command
		{"cmdMCHMsg1", "Select a face to make the hole."},
		{"cmdMCHMsg2", "Select the circular hole's center point."},
		{"cmdMCHMsg3", "Determine the circular hole's ray to finish."},

		// Make Polygonal Hole Mouse Command
		{"cmdMPHMsg1", "Select a face to make the hole."},
		{"cmdMPHMsg2", "Select the polygonal hole's initial point."},
		{"cmdMPHMsg3", "Select other points to continue the polygon."},

		// Make Rectangular Hole Mouse Command
		{"cmdMRHMsg1", "Select a face to make the hole."},
		{"cmdMRHMsg2", "Select the rectanglular hole's initial point."},
		{"cmdMRHMsg3", "Select the rectanglular hole's final point to finish."},
		{"cmdMRHMsg4", "Select a face!"},

		// Move Objects Mouse Command
		{"cmdMOMsg1", "Select the base point to move."},
		{"cmdMOMsg2", "Select the final point to finish."},

		// Move Edge Command
		{"cmdMEMsg", "Select at least one edge."},
		
		// Move Vertex Command
		{"cmdMVMsg", "Select at least one vertex."},

		// Objects Info Selected Command
		{"cmdOIS1", "-- start --\n\n"},
		{"cmdOIS2", " selected object.\n\n"},
		{"cmdOIS3", " selected objects.\n\n"},
		{"cmdOIS4", "1 selected vertex, "},
		{"cmdOIS5", " selected vertices, "},
		{"cmdOIS6", "1 selected edge, and "},
		{"cmdOIS7", " selected edges, and "},
		{"cmdOIS8", "1 selected face.\n\n"},
		{"cmdOIS9", " selected faces.\n\n"},
		{"cmdOIS10", "Vertex "},
		{"cmdOIS11", " >> coords ( "},
		{"cmdOIS12", "Edge "},
		{"cmdOIS13", " >> vertex 1 (ID: "},
		{"cmdOIS14", "), vertex 2 (ID: "},
		{"cmdOIS15", ">> edges "},
		{"cmdOIS16", "/ vertices "},
		{"cmdOIS17", "-- finish --"},

		// Remove Objects Selected Command
		{"cmdROSMsg", "Objects removed."},

		// Scale Objects None Selected Command
		{"cmdSOMsg", "Select some edges/faces."},

		// Show Distance Between Vertices Command
		{"cmdSDMsg1", "Select two vertices."},
		{"cmdSDMsg2", "Distances ----> "},
		{"cmdSDMsg3", "Total distance between vertices: "},
		{"cmdSDMsg4", "Select only two vertices."},

	};

}
