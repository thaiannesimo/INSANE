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
 * br.dees.ufmg.insane.drawingAreaJOGL<br>
 * Default (English) version.
 * 
 * @author Carlos Henrique Belem Vilela
 * @since 19 March 09
 */
public class DrawingAreaJOGL extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Dialogs

      // Commons
      { "dlgVertexID", "Vertex ID" },
      { "dlgCoordX", "Coord. X" },
      { "dlgCoordX2", "X coord." },
      { "dlgCoordY", "Coord. Y" },
      { "dlgCoordY2", "Y coord." },
      { "dlgCoordZ", "Coord. Z" },
      { "dlgCoordZ2", "Z coord." },
      { "dlgEdgeID", "Edge ID" },
      { "dlgFaceID", "Face ID" },

      { "dlgStart", "Start" },
      { "dlgEnd", "End" },
      { "dlgCenter", "Center" },

      { "dlgFill", "Fill polygon (make face)" },
      { "dlgExisting", "Use existing vertex" },
      { "dlgExisting2", "Existing vertex" },
      { "dlgCreateNew", "Create new vertex" },
      { "dlgFit", "Fit the drawing automatically." },

      { "dlgApply", "Apply" },
      { "dlgAccept", "Accept" },
      { "dlgCancel", "Cancel" },
      { "dlgClose", "Close" },
      { "dlgNull", "null" }, { "dlgSelect", "Select" },

      { "dlgVertexExists", "This vertex already exists!" },
      { "dlgEdgeExists", "This edge already exists!" },
      { "dlgFaceExists", "This face already exists!" },

      // Lock Z Dialog
      { "dlgLockZTitle", "Lock Z coordinate" },
      { "dlgLockZPR", "Pick reference" },
      { "dlgLockZUR", "Use picked reference" },

      // Break Edge Relative Dialog
      { "dlgBERTitle", "Break edge relative" },
      { "dlgBERPanelInfo", "Information" },
      { "dlgBERLenght", "Lenght" },
      { "dlgBERPanelFeat", "Features" },
      { "dlgBERRefV", "Reference vertex:" },
      { "dlgBERStart", "Start" },
      { "dlgBEREnd", "End" },
      { "dlgBERDist", "Distance" },
      { "dlgBERHalf", "Half" },

      // Select Vertex
      { "dlgSVDTitle", "Select vertex" },
      { "dlgSVDMessage1", "These vertices were selected: " },
      { "dlgSVDMessage2", " Choose one to continue " },

      // Color Settings Dialog
      { "dlgCSTitle", "Color settings" },
      { "dlgCSElements", "Elements" },
      { "dlgCSVertices", "Vertices" },
      { "dlgCSCtrl", "Control points" },
      { "dlgCSEdges", "Edges" },
      { "dlgCSFID", "Face's ID" },
      { "dlgCSDA", "Drawing area" },
      { "dlgCSGrid", "Grid" },
      { "dlgCSSelV", "Selected vertices" },
      { "dlgCSSelE", "Selected edges" },
      { "dlgCSSelF", "Selected faces" },

      // Configure Elements Dialog
      { "dlgCETitle", "Configure elements" },
      { "dlgCEPanelVertices", "Vertices" },
      { "dlgCEVerticesColor", "Color" },
      { "dlgCEVerticesShow", "Show" },
      { "dlgCEVerticesID", "ID on" },
      { "dlgCEVerticesSelectable", "Selectable" },
      { "dlgCEVerticesFontSize", "Font size" },
      { "dlgCEVerticesMarkSize", "Mark size" },
      { "dlgCEVerticesShowCoords", "Show coordinates" },
      { "dlgCEPanelEdges", "Edges" },
      { "dlgCEEdgesColor", "Color" },
      { "dlgCEEdgesShow", "Show" },
      { "dlgCEEdgesID", "ID on" },
      { "dlgCEEdgesSelectable", "Selectable" },
      { "dlgCEEdgesFontSize", "Font size" },
      { "dlgCEEdgesShowCtrl", "Show control points" },
      { "dlgCEPanelFaces", "Faces" },
      { "dlgCEFacesColor", "Color" },
      { "dlgCEFacesShow", "Show" },
      { "dlgCEFacesID", "ID on" },
      { "dlgCEFacesSelectable", "Selectable" },
      { "dlgCEFacesFontSize", "Font size" },
      { "dlgCEFacesFilling", "Filling" },
      { "dlgCEPanelAttributes", "Attributes" },
      { "dlgCEPanelNode", "Node" },
      { "dlgCEShowRestraints", "Show restraints" },
      { "dlgCEShowSprings", "Show springs" },
      { "dlgCEShowPreDisp", "Show pre-displacements" },
      { "dlgCEShowNodalLoads", "Show nodal loads" },
      { "dlgCEPanelElement", "Element" },
      { "dlgCEShowReleases", "Show releases" },
      { "dlgCEShowTemperature", "Show temperature changes" },
      { "dlgCEShowCrossSection", "Show cross section IDs" },
      { "dlgCEShowElementLoads", "Show element loads" },

      // Copy Object Dialog
      { "dlgCOTitle", "Copy objects" },
      { "dlgCOPanelVertices", "Vertices to copy" },
      { "dlgCOPanelEdges", "Edges to copy" },
      { "dlgCOPanelFaces", "Faces to copy" },
      { "dlgCOPanelBase", "Base point" },
      { "dlgCOGetBasePoint", "Get base point" },
      { "dlgCOPanelFinal", "Final point" },
      { "dlgCOGetFinalPoint", "Get final point" },
      { "dlgCOExistingVertex", "Existing vertex" },
      { "dlgCONonExistingVertex", "Non-existing vertex" },
      { "dlgCOGetPointFromView", "Get point from view" },
      { "dlgCOError", "Error in data input" },
      { "dlgCOError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgCOError2", "\n2- The ID of the vertices must be valid." },
      { "dlgCOError3", "The vertices must be different." },
      { "dlgCOError4", "There is no object selected." },

      // Divide Edges Dialog
      { "dlgDETitle", "Divide edges" },
      { "dlgDEPanelCharacteristics", "Characteristics" },
      { "dlgDEDivideIn", "Divide in" },
      { "dlgDESegments", "segments." },
      { "dlgDEOnlyNew", "Only insert new vertices." },
      { "dlgDEBreak", "Break on the intersections." },
      { "dlgDEMsg1", "ATTENTION: When breaking the original" },
      { "dlgDEMsg2", "edge this command creates straight edges" },
      { "dlgDEMsg3", "connecting its vertices." },
      { "dlgDEError", "Error in data input" },
      { "dlgDEError1", "The number of segments must be a positive integer number" },

      // Draw Arc Dialog
      { "dlgDATitle", "Draw arc" },
      { "dlgDAMakeCircularRegion", "Make circular region (closed polygon)" },
      { "dlgDAMsg1", "ATTENTION: The distances between the center and the start and "
        + "end vertices must be" },
      { "dlgDAMsg2", "equals. If not, use either the commands 'Draw cubic curve' or "
        + "'Draw quadratic curve'." },
      { "dlgDAError", "Error in data input" },
      { "dlgDAError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgDAError2", "\n2- The vertex ID must be valid." },
      { "dlgDAError3", "The vertices must be differents." },
      { "dlgDAMsgDist1", "\nDistance CENTER-START = " },
      { "dlgDAMsgDist2", "\nDistance CENTER-END = " },
      { "dlgDAMsgDist3", "The distances between the pairs [center-start] and [center-end]"
        + " are differents:" },

      // Draw Circle Dialog
      { "dlgDCTitle", "Draw circle" },
      { "dlgDCUseExisting", "Use an existing vertex" },
      { "dlgDCVertexID", "Vertex ID" },
      { "dlgDCCreateNew", "Create a new vertex" },
      { "dlgDCPanelExisting", "Existing vertex" },
      { "dlgDCPanelNew", "New vertex" },
      { "dlgDCRay", "Ray size" },
      { "dlgDCEdgePosition", "Edge's vertex position" },
      { "dlgDCRight", "Right" },
      { "dlgDCLeft", "Left" },
      { "dlgDCUp", "Up" },
      { "dlgDCDown", "Down" },
      { "dlgDCError", "Error in data input" },
      { "dlgDCError2", "\n2- The coordinates of the vertices must be real numbers." },
      { "dlgDCError1", "1- The ray must be a positive real number;" },
      { "dlgDCError3", "\n2- The vertex ID must be valid." },

      // Draw Cubic Curve Dialog
      { "dlgDCCTitle", "Draw cubic curve" },
      { "dlgDCCControl1", "Control 1" },
      { "dlgDCCControl2", "Control 2" },
      { "dlgDCCClosePoly", "Make circular region (closed polygon), using control 1." },
      { "dlgDCCError", "Error in data input" },
      { "dlgDCCError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgDCCError2", "\n2- The ID of the vertices must be valids;" },
      { "dlgDCCError3", "\n3- The vertices must be differents." },

      // Draw L3 Curve Dialog
      { "dlgDL3CTitle", "Draw L3 curve" },

      // Draw L4 Curve Dialog
      { "dlgDL4CTitle", "Draw L4 curve" },

      // Draw Edge Dialog
      { "dlgDEdTitle", "Draw Edge" },
      { "dlgDEPanelV1", "Vertex 1" },
      { "dlgDEPanelV2", "Vertex 2" },
      { "dlgDEdError", "Error in data input" },
      { "dlgDEdError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgDEdError2", "\n2- The ID of the vertices must be valids." },
      { "dlgDEdError3", "The vertices are equals" },

      // Draw Circular Face Dialog (DrawFaceCirDialog)
      { "dlgDCFTitle", "Draw circular face" },

      // Draw Rectangular Face Dialog (DrawFaceRecDialog)
      { "dlgDRFTitle", "Draw rectangular face" },
      { "dlgDRFPanelV1", "Vertex 1 (center)" },
      { "dlgDRFPanelV2", "Vertex 2 (border)" },
      { "dlgDRFMsg", "ATTENTION: The vertices form the rectangle's diagonal." },

      // Draw Wall (DrawWallDialog)
      { "dlgDWTitle", "Draw wall" },
      { "dlgDWMsg", "ATTENTION: The vertices form the diagonal of the wall." },
      { "dlgDWSub", "Subdivisions" },
      { "dlgDWHor", "Horizontal" },
      { "dlgDWVer", "Vertical" },
      { "dlgDWPanelV1", "Vertex 1" },
      { "dlgDWPanelV2", "Vertex 2" },

      // Draw Frame Wall (DrawFrameWallDialog)
      { "dlgDFWTitle", "Draw frame wall" },
      { "dlgDFWMsg", "ATTENTION: The vertices form the diagonal of the wall." },
      { "dlgDFWSub", "Subdivisions" },
      { "dlgDFWHor", "Horizontal" },
      { "dlgDFWVer", "Vertical" },
      { "dlgDFWPanelV1", "Vertex 1" },
      { "dlgDFWPanelV2", "Vertex 2" },

      // Draw Slab (DrawSlabDialog)
      { "dlgDSTitle", "Draw slab" },
      { "dlgDSMsg", "ATTENTION: The vertices form the diagonal of the slab." },
      { "dlgDSSub", "Subdivisions" },
      { "dlgDSAxisX", "Axis X" },
      { "dlgDSAxisY", "Axis Y" },

      // Draw Frame Slab (DrawFrameSlabDialog)
      { "dlgDFSTitle", "Draw frame slab" },
      { "dlgDFSMsg", "ATTENTION: The vertices form the diagonal of the slab." },
      { "dlgDFSSub", "Subdivisions" },
      { "dlgDFSAxisX", "Axis X" },
      { "dlgDFSAxisY", "Axis Y" },

      // Draw Spherical Dome (DrawSphericalDomeDialog)
      { "dlgDSDTitle", "Draw spherical dome" },
      { "dlgDSDVertexCenter", "Vertex (center)" },
      { "dlgDSDRay", "Ray" },
      { "dlgDSDRaySize", "Size" },
      { "dlgDSDOrientation", "Orientation (axis Z)" },
      { "dlgDSDZPositive", "Z positive" },
      { "dlgDSDZNegative", "Z negative" },
      { "dlgDSDSub", "Subdivisions" },
      { "dlgDSDTrop", "Tropics" },
      { "dlgDSDMeridian", "Meridians" },
      { "dlgDSDError1", "ERROR: number format!" },
      { "dlgDSDError2", "1- The coordinates of the vertex and the ray must be real numbers." },
      { "dlgDSDError3", "\n2- The ray must be a positive real number." },
      { "dlgDSDError4", "\n3- The subdivisions (tropics and meridians) must be" 
        + " integers: tropics >= 0 and meridians >= 4." },

      // Draw Frame Spherical Dome (DrawFrameSphericalDomeDialog)
      { "dlgDFSDTitle", "Draw frame spherical dome" },
      { "dlgDFSDVertexCenter", "Vertex (center)" },
      { "dlgDFSDRay", "Ray" },
      { "dlgDFSDRaySize", "Size" },
      { "dlgDFSDOrientation", "Orientation (axis Z)" },
      { "dlgDFSDZPositive", "Z positive" },
      { "dlgDFSDZNegative", "Z negative" },
      { "dlgDFSDDim", "Angular dimensions" },
      { "dlgDFSDHor", "Horizontal" },
      { "dlgDFSDVer", "Vertical" },
      { "dlgDFSDSub", "Subdivisions" },
      { "dlgDFSDTrop", "Tropics" },
      { "dlgDFSDMeridian", "Meridians" },
      { "dlgDFSDError1", "ERROR: number format!" },
      { "dlgDFSDError2", "1- The coordinates of the vertex and the ray must be real numbers;" },
      { "dlgDFSDError3", "\n2- The ray must be positive;" },
      { "dlgDFSDError4", "\n3- The angular dimensions (horizontal and vertical) "
        + "must be real numbers (0 < horizontal <= 360) \n    and (0 < vertical <= 90);" },
      { "dlgDFSDError5", "\n4- The subdivisions (tropics and meridians) must be" 
          + " integers (tropics >= 1 and meridians >= 3)." },
      { "dlgDSDWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Plane Shell (DrawPlaneShellDialog)
      { "dlgDPSTitle", "Draw plane shell" },
      { "dlgDPSVertex1", "Vertex 1" },
      { "dlgDPSVertex2", "Vertex 2" },
      { "dlgDPSSubdivisions", "Subdivisions" },
      { "dlgDPSSubHor", "Horizontal" },
      { "dlgDPSSubVer", "Vertical" },
      { "dlgDPSSpace", "Space" },
      { "dlgDPSXY", "XY plane" },
      { "dlgDPSYZ", "YZ plane" },
      { "dlgDPSXZ", "XZ plane" },
      { "dlgDPSError", "ERROR: number format!" },
      { "dlgDPSError1", "\n\n1- The coordinates of the vertices 1 and 2 must be real numbers." },
      { "dlgDPSError2", "\n2- The subdivisions (horizontal and vertical) must be " 
        + "integers positives." },
      { "dlgDPSError3", "ERROR: it is impossible to create, in this plane, a rectangle" 
        + " whith the given vertexs." },

      // Draw Frame Plane Shell (DrawFramePlaneShellDialog)
      { "dlgDFPSTitle", "Draw frame plane shell" },
      { "dlgDFPSVertex1", "Vertex 1" },
      { "dlgDFPSVertex2", "Vertex 2" },
      { "dlgDFPSSubdivisions", "Subdivisions" },
      { "dlgDFPSSubHor", "Horizontal" },
      { "dlgDFPSSubVer", "Vertical" },
      { "dlgDFPSSpace", "Space" },
      { "dlgDFPSXY", "XY plane" },
      { "dlgDFPSYZ", "YZ plane" },
      { "dlgDFPSXZ", "XZ plane" },
      { "dlgDFPSError", "ERROR: number format!" },
      { "dlgDFPSError1", "\n\n1- The coordinates of the vertices 1 and 2 must be real numbers." },
      { "dlgDFPSError2", "\n2- The subdivisions (horizontal and vertical) must be " 
        + "integers positives." },
      { "dlgDFPSError3", "ERROR: it is impossible to create, in this plane, a rectangle" 
        + " whith the given vertexs." },

      // Draw Cylindrical Shell (DrawCylindricalShell)
      { "dlgDCYSTitle", "Draw cylindrical shell" },
      { "dlgDCYSVertex", "Vertex (rotation axis)" },
      { "dlgDCYSSubdivisions", "Subdivisions" },
      { "dlgDCYSSubHor", "Horizontal" },
      { "dlgDCYSSubVer", "Vertical" },
      { "dlgDCYSDim", "Dimensions" },
      { "dlgDCYSAngle", "Angle (deg.)" },
      { "dlgDCYSAngleD", "°" },
      { "dlgDCYSSize", "Size" },
      { "dlgDCYSRay", "Ray" },
      { "dlgDCYSError", "ERROR: number format!" },
      { "dlgDCYSError1", "\n\n1- The coordinates of the vertex and the ray must be real " 
        + "numbers (ray > 0)." },
      { "dlgDCYSError2", "\n2- The subdivisions (horizontal and vertical) must be " 
        + "integers positives." },
      { "dlgDCYSError3", "\n3- The angle and the size of the cylinder must be real" 
        + " numbers (angle ≠ 0  and  size > 0)." },

      // Draw Frame Cylindrical Shell (DrawFrameCylindricalShell)
      { "dlgDFCYSTitle", "Draw frame cylinder" },
      { "dlgDFCYSVertex", "Vertex (rotation axis)" },
      { "dlgDFCYSSubdivisions", "Subdivisions" },
      { "dlgDFCYSSubHor", "Horizontal" },
      { "dlgDFCYSSubVer", "Vertical" },
      { "dlgDFCYSDim", "Dimensions" },
      { "dlgDFCYSAngle", "Angle (deg.)" },
      { "dlgDFCYSAngleD", "°" },
      { "dlgDFCYSSize", "Size" },
      { "dlgDFCYSRay", "Ray" },
      { "dlgDFCYSError", "Error in data input" },
      { "dlgDFCYSError1", "1- The coordinates of the vertex and the ray must be real " 
        + "numbers (ray > 0);" },
      { "dlgDFCYSError2", "\n2- The subdivisions (horizontal and vertical) must be " 
        + "integers positives (vertical >= 3);" },
      { "dlgDFCYSError3", "\n3- The angle and the size of the cylinder must be real" 
        + " numbers (angle ≠ 0  and  size > 0)." },
      { "dlgDCYSWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Section (DrawSectionDialog)
      { "dlgDSectionTitle", "Draw section" },
      { "dlgDSectionVertex", "Vertex" },
      { "dlgDSectionDim", "Dimensions" },
      { "dlgDSectionLength", "Length" },
      { "dlgDSectionHeight", "Height" },
      { "dlgDSectionBreadth", "Breadth" },
      { "dlgDSectionModels", "Model" },
      { "dlgDSectionModelT", "T" },
      { "dlgDSectionModelI", "I" },
      { "dlgDSectionModelC", "C" },
      { "dlgDSectionModelL", "L" },
      { "dlgDSectionSub", "Subdivisions" },
      { "dlgDSectionError", "Error: data input." },
      { "dlgDSectionError2", "Error: the number of subdivisions on the field Breadth must be an" 
        + " even integer." },

      // Draw Frame Section (DrawFrameSectionDialog)
      { "dlgDFSectionTitle", "Draw frame section" },
      { "dlgDFSectionVertex", "Vertex" },
      { "dlgDFSectionDim", "Dimensions" },
      { "dlgDFSectionLength", "Length" },
      { "dlgDFSectionHeight", "Height" },
      { "dlgDFSectionBreadth", "Breadth" },
      { "dlgDFSectionModels", "Model" },
      { "dlgDFSectionModelT", "T" },
      { "dlgDFSectionModelI", "I" },
      { "dlgDFSectionModelC", "C" },
      { "dlgDFSectionModelL", "L" },
      { "dlgDFSectionSub", "Subdivisions" },
      { "dlgDFSectionError", "Error: data input." },
      { "dlgDFSectionError2", "Error: the number of subdivisions on the field Breadth must be an" 
        + " even integer." },

      // Draw Plane Frame Dialog (DrawPlaneFrameDialog)
      { "dlgDPFrameTitle", "Draw plane frame" },
      { "dlgDPFVertex", "Vertex" },
      { "dlgPFPanelDist", "Distances" },
      { "dlgDPFHor", "Horizontal" },
      { "dlgDPFVer", "Vertical" },
      { "dlgPFSub", "Subdivisions" },
      { "dlgPFError", "Error in data input" },
      { "dlgPFError1", "1- The coordinates of the vertex must be real numbers;" },
      { "dlgPFError2", "\n2- The distances (horizontal and vertical) must be" 
        + " positive real numbers;" },
      { "dlgPFError3", "\n3- The subdivisions (horizontal and vertical) must be" 
        + "positive integers." },
      { "dlgDPFWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Space Frame Dialog (DrawSpaceFrameDialog)
      { "dlgDSFrameTitle", "Draw space frame" },
      { "dlgDSFVertex", "Vertex" },
      { "dlgPSPanelDist", "Distances" },
      { "dlgDSFX", "dx" },
      { "dlgDSFY", "dy" },
      { "dlgDSFZ", "dz" },
      { "dlgSFSub", "Subdivisions according to the axis" },
      { "dlgDSFAX", "X" },
      { "dlgDSFAY", "Y" },
      { "dlgDSFAZ", "Z" },
      { "dlgSFError", "Error in data input" },
      { "dlgSFError1", "1- The coordinates of the vertex must be real numbers;" },
      { "dlgSFError2", "\n2- The distances (dx, dx and dz) must be positive real numbers;" },
      { "dlgSFError3", "\n3- The subdivisions (axis X, Y and Z) must be positive integers." },
      { "dlgSPFWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Grid Dialog (DrawGridDialog)
      { "dlgDGridTitle", "Draw grid" },
      { "dlgDGVertex", "Vertex" },
      { "dlgDGPanelDist", "Distances" },
      { "dlgDGDistHor", "dx" },
      { "dlgDGDistVer", "dz" },
      { "dlgDGSub", "Subdivisions" },
      { "dlgDGHor", "X" },
      { "dlgDGVer", "Z" },
      { "dlgDGError", "Error in data input" },
      { "dlgDGError1", "1- The coordinates of the vertex must be real numbers;" },
      { "dlgDGError2", "\n2- The distances (dx and dz) must be positive real numbers;" },
      { "dlgDGError3", "\n3- The subdivisions (axes X and Z) must be positive integers." },
      { "dlgDGWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Beam Dialog (DrawBeamDialog)
      { "dlgDBeamTitle", "Draw beam" },
      { "dlgDBVertex", "Vertex" },
      { "dlgDBPanelDetails", "Details" },
      { "dlgDBLength", "Length" },
      { "dlgDBSub", "Subdivisions" },
      { "dlgDBSpan", "Span" },
      { "dlgDBSameSpans", "Same spans" },
      { "dlgDBDifferentSpans", "Different spans" },
      { "dlgDBAdd", "Add span" },
      { "dlgDBError", "Error in data input" },
      { "dlgDBError1", "1- The coordinates of the vertex must be real numbers;" },
      { "dlgDBError2", "\n2- The length must be a real positive number;" },
      { "dlgDBError3", "\n3- The number of subdivisions must be a positive integer." },
      { "dlgDBError4", "\n2- The span must be a positive real number." },
      { "dlgDBWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Truss
      { "dlgDPTTitle", "Draw Pratt truss" },
      { "dlgDRPTTitle", "Draw rectangular Pratt truss" },
      { "dlgDHTTitle", "Draw Howe truss" },
      { "dlgDRHTTitle", "Draw rectangular Howe truss" },
      { "dlgDPTVertex", "Vertex" },
      { "dlgDPTPanelDetails", "Details" },
      { "dlgDPTLength", "Length" },
      { "dlgDPTSub", "Subdivisions" },
      { "dlgDPTHeight", "Height" },
      { "dlgDPTError", "Error in data input" },
      { "dlgDPTError1", "1- The coordinates of the vertex must be real numbers;" },
      { "dlgDPTError2", "\n2- The length and the height must be real positive numbers;" },
      { "dlgDPTError3", "\n3- The number of subdivisions must be a positive even integer." },
      { "dlgDPTWMsg", "ATTENTION: this shortcut will erase all the current geometry" },

      // Draw Multiline Dialog
      { "dlgDMTitle", "Draw multiline" },
      { "dlgDMPanelVCoords", "Vertex coords" },
      { "dlgDMAddV", "Add vertex" },
      { "dlgDMClosePoly", "Close polyline" },
      { "dlgDMMakeFace", "Make dace" },
      { "dlgDMMsg", "There must be at least 3 edges to compose a face!" },
      { "dlgDMError", "Error in data input" },
      { "dlgDMError1", "The coordinates of the vertex must be real numbers" },

      // Draw Quad Dialog
      { "dlgDQCTitle", "Draw quadratic curve" },
      { "dlgDQCControl", "Control" },
      { "dlgDQCID", "Vertex ID" },
      { "dlgDQCX", "X coord." },
      { "dlgDQCY", "Y coord." },
      { "dlgDQCZ", "Z coord." },
      { "dlgDQCClosePoly", "Close polygon (using a straight edge)" },
      { "dlgDQDExisting", "Existing vertex" },
      { "dlgDQError", "Error in data input" },
      { "dlgDQError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgDQError2", "\n2- The ID of the vertices must be valids;" },
      { "dlgDQError3", "\n3- The vertices must be differents." },

      // Draw Rectangle Dialog
      { "dlgDRTitle", "Draw rectangle" },
      { "dlgDRError", "Error in data input" },
      { "dlgDRError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgDRError2", "\n2- The ID of the vertices must be valids." },
      { "dlgDRError3", "It's impossible to creat a rectangle in the fundamentals planes with" 
        + " these vertices." },

      // Draw Region Dialog
      { "dlgDReTitle", "Draw region" },
      { "dlgDRePanelMethod", "Method to create face" },
      { "dlgDReMsg4", "OBS.: The face is created using only straight edges." },
      { "dlgDRePanelEdges", "Create by edges" },
      { "dlgDReAddEdge", "+ edge" },
      { "dlgDReClear", "Clear" },
      { "dlgDReFinish", "Finish!" },
      { "dlgDRePanelSelectedEdges", "Selected edges" },
      { "dlgDRePanelVertex", "Create by vertices" },
      { "dlgDReAddVertex", "+ vertex" },
      { "dlgDRePanelSelectedVertices", "Selected vertices" },
      { "dlgDReByEdges", "By edges" },
      { "dlgDReByVertices", "By vertices" },
      { "dlgDReMsg1", "ATTENTION: If you use the method 'Create by vertices'" },
      { "dlgDReMsg2", "be sure that the vertices are selected in the correct" },
      { "dlgDReMsg3", "order (clockwise or counter-clockwise)." },
      { "dlgDReMsg4", "You must select a closed polygon to create a face!" },
      { "dlgDReMsg5", "You must select at least 3 vertices to compose a face!" },

      // Draw Vertex Dialog
      { "dlgDVTitle", "Draw vertex" },
      { "dlgDVCoords", "Coordinates" },
      { "dlgDVError", "Error in data input" },
      { "dlgDVError1", "The coordinates of the vertex must be real numbers" },

      // Edge Info Dialog
      { "dlgEITitle", "Edge Info" },
      { "dlgEIPanelIFV", "Initial/final vertices" },
      { "dlgEIGetV", "Get vertices" },
      { "dlgEIIniV", "Initial vertex ID: " },
      { "dlgEIFinV", "Final vertex ID: " },
      { "dlgEISwap", "Swap vertices" },
      { "dlgEIFirstVID", "1st vertex ID" },
      { "dlgEISecVID", "2nd vertex ID" },
      { "dlgEIGetEID", "Get edge ID" },
      { "dlgEIError", "Error in data input" },
      { "dlgEIError1", "Invalid ID." },

      // Face Info Dialog
      { "dlgFITitle", "Face info" },
      { "dlgFIGetInfo", "Get info" },
      { "dlgFIVertices", "Vertices" },
      { "dlgFIEdges", "Edges" },

      // Make Circular Hole Dialog
      { "dlgMCHTitle", "Draw circular hole" },
      { "dlgMCHFaceSelection", "Face Selection" },
      { "dlgMCHMsg", "You must select an existing face!" },

      // Make Polygonal Hole Dialog
      { "dlgMPHTitle", "Make polygonal hole" },
      { "dlgMPHOFace", "Original face" },
      { "dlgMPHPolyVCoords", "Polygon vertex coordinates" },
      { "dlgMPHMakeHole", "Make hole" },
      { "dlgMPHMsg", "There must be at least 3 edges to make the hole!" },

      // Make Rectangular Hole Dialog
      { "dlgMRHTitle", "Draw rectangular hole" },

      // Mirror Object Dialog
      { "dlgMOTitle", "Mirror objects" },
      { "dlgMOPanelPlane", "Plane of the mirror" },
      { "dlgMOPositionZ", "Position of the mirror at axis Z =" },
      { "dlgMOPositionY", "Position of the mirror at axis Y =" },
      { "dlgMOPositionX", "Position of the mirror at axis X =" },
      { "dlgMOPanelDetails", "Details" },
      { "dlgMODelete", "Delete the original objects." },
      { "dlgMOError", "Error in the data input" },
      { "dlgMOError1", "The position must be a real number." },
      { "dlgMOError2", "You must discretize the arc to mirror it." },

      // Move Edge Dialog
      { "dlgMETitle", "Move edges" },
      { "dlgMEMove", "Move" },
      { "dlgMEError", "Error in data input" },
      { "dlgMEError1", "The deltas must be real numbers." },
      { "dlgMEError2", "At least one of the deltas must be different from zero." },

      // Move Object Dialog
      { "dlgMoObTitle", "Move objects" },
      { "dlgMoObPanelV", "Vertices to move" },
      { "dlgMoObPanelE", "Edges to move" },
      { "dlgMoObPanelF", "Faces to move" },
      { "dlgMoObError", "Error in data input" },
      { "dlgMoObError1", "1- The coordinates of the vertices must be real numbers;" },
      { "dlgMoObError2", "\n2- The ID of the vertices must be valids." },
      { "dlgMoObError3", "The vertices must be differents." },
      { "dlgMoObError4", "There is no object selected." },

      // Move Vertex Dialog
      { "dlgMVTitle", "Move vertex" },
      { "dlgMVError", "Error in data input" },
      { "dlgMVError1", "The deltas must be real numbers." },
      { "dlgMVError2", "At least one of the deltas must be different from zero." },

      // Objects Info Dialog
      { "dlgOITitle", "Objects info" },
      { "dlgOINumberV", "Number of vertices: " },
      { "dlgOINumberE", "Number of edges: " },
      { "dlgOINumberF", "Number of faces: " },
      { "dlgOIRefreshPanel", "Refresh panel" },
      { "dlgOIRenumber", "Renumber objects" },

      // Offset Object Dialog
      { "dlgOfOTitle", "Offset objects" },
      { "dlgOfOPanelAxis", "Axis" },
      { "dlgOfONumberOfCopies", "Number of copies:" },
      { "dlgOfODistance", "Distance (+/-):" },
      { "dlgOfOError", "Error in the data input" },
      { "dlgOfOError1", "1- The number of copies must be a positive integer;" },
      { "dlgOfOError2", "\n2- The distance must be a real number." },

      // Remove Hole Dialog
      { "dlgRHTitle", "Remove hole" },
      { "dlgRHHoles", "Holes" },
      { "dlgRHVertices", "Vertices" },
      { "dlgRHRemove", "Remove selected hole" },
      { "dlgRHLabelH", "Hole " },
      { "dlgRHLabelV", "Vertex " },

      // Remove Objects Dialog
      { "dlgROTitle", "Remove objects" },
      { "dlgROVertex", "Vertex" },
      { "dlgRORemove", "Remove" },
      { "dlgROEdge", "Edge" },
      { "dlgROFace", "Face" },
      { "dlgRORemoveAll", "Remove all" },
      { "dlgROError", "Error in data input" },
      { "dlgROError1", "Invalid ID" },

      // Rotate Object Dialog
      { "dlgRotOTitle", "Rotate objects" },
      { "dlgRotORotAxis", "Rotation axis" },
      { "dlgRotOAxisPosition", "Axis positions" },
      { "dlgRotORotAngle", "Rotation angle (degrees)" },
      { "dlgRotOMakeCopies", "Make copies" },
      { "dlgRotOError", "Error in data input" },
      { "dlgRotOError1", "1- The coordinates must be real numbers;" },
      { "dlgRotOError2", "\n2- The angle must be different from zero." },

      // Scale Objects Dialog
      { "dlgSOTitle", "Scale objects" },
      { "dlgSOScaleFactor", "Scale factor" },
      { "dlgSOUniform", "Uniform scale" },
      { "dlgSOError", "Error in data input" },
      { "dlgSOError1", "1- The scales must be positive real numbers;" },
      { "dlgSOError2", "\n2- The coordinates of the base point must be real numbers." },

      // Select By Name Dialog
      { "dlgSBNTitle", "Select by name" },
      { "dlgSBNPanelObj", "Not selected" },
      { "dlgSBNPanelSel", "Selected" },
      { "dlgSBNPanelShow", "Show/hide (on lists)" },
      { "dlgSBNCheckV", "Vertices" },
      { "dlgSBNCheckV_Ctrl", "Control points" },
      { "dlgSBNCheckE", "Edges" },
      { "dlgSBNCheckE_S", "Straight lines" },
      { "dlgSBNCheckE_C", "Circles" },
      { "dlgSBNCheckE_A", "Arcs" },
      { "dlgSBNCheckE_Q", "Quadratic curves" },
      { "dlgSBNCheckE_Cu", "Cubic curves" },
      { "dlgSBNCheckF_C", "Completes" },
      { "dlgSBNCheckF_W", "With hole" },

      // Settings Dialog
      { "dlgSTitle", "Settings" },
      { "dlgSApply", "Apply changes to all views" },
      { "dlgSGeneral", "General" },
      { "dlgSShowV", "Show vertices" },
      { "dlgSShowE", "Show edges" },
      { "dlgSShowF", "Show faces" },
      { "dlgSSelecV", "Vertices selectable" },
      { "dlgSSelecE", "Edges selectable" },
      { "dlgSSelecF", "Faces selectable" },
      { "dlgSMarkSize", "Mark size:" },
      { "dlgSShowCoords", "Show coordinates" },
      { "dlgSColors", "Colors" },
      { "dlgSUnselected", "Unselected" },
      { "dlgSSelected", "Selected" },
      { "dlgSID", "Identification" },
      { "dlgSIDOnOff", "ID on/off" },
      { "dlgSFontSize", "Font size:" },
      { "dlgSFontS", "small" },
      { "dlgSFontR", "regular" },
      { "dlgSFontL", "large" },
      { "dlgSThickness", "Thickness:" },
      { "dlgSShowCtrl", "Show control points" },
      { "dlgSOpaqueColors", "Opaque colors" },
      { "dlgSTransparency", "Transparency:" },

      // Vertex Info Dialog
      { "dlgVITitle", "Vertex Info" },
      { "dlgVIGetCoords", "Get coord." },
      { "dlgVIGetVID", "Get ID" },
      { "dlgVIError", "Error in data input" },
      { "dlgVIError1", "Invalid ID." },
      { "dlgVIError2", "Invalid coordinates." },

      // Mouse Commands

      // Commons
      { "cmdRight", "Right click to end command." },
      { "cmdSelect", "Select some objects." },
      { "cmdOR", "[or] " },

      // Break Edge At Intersection Command
      { "cmdBEAIMsg1", "There is no insersection point." },
      { "cmdBEAIMsg2", "Select only two intersecting edges." },

      // Break Edge Relative Command
      { "cmdBERMsg1", "It's not possible to break curve edges." },
      { "cmdBERMsg2", "Select one edge." },
      { "cmdBERMsg3", "Select only one edge." },
      { "cmdBERError", "Error in data input" },
      { "cmdBERError1", "The distance must be a real number between zero " 
        + "and the length of the bar." },

      // Break Edge Using Vertex Command
      { "cmdBEUVMsg", "Select only one edge and one vertex." },

      // Copy Objects Mouse Command
      { "cmdCOMsg1", "Select the base point to copy." },
      { "cmdCOMsg2", "Select the final point to finish." },

      // Draw Arc Mouse Command
      { "cmdDAMsg1", "Select the arc's center point." },
      { "cmdDAMsg2", "Select the arc's initial point." },
      { "cmdDAMsg3", "Select the arc's final point to finish." },

      // Draw Circle Mouse Command
      { "cmdDCMsg1", "Select the circle's center point." },
      { "cmdDCMsg2", "Determine the circle's ray to finish." },

      // Draw Cubic Mouse Command
      { "cmdDCuMsg1", "Select the cubic's initial point." },
      { "cmdDCuMsg2", "Select the cubic's first control point." },
      { "cmdDCuMsg3", "Select the cubic's second control point." },
      { "cmdDCuMsg4", "Select the cubic's final point to finish." },

      // Draw Edge Mouse Command
      { "cmdDEMsg1", "Select the edge's initial point." },
      { "cmdDEMsg2", "Select the edge's final point to finish." },

      // Draw Face Circle Mouse Command
      { "cmdDFCMsg1", "Select the circular face's center point." },
      { "cmdDFCMsg2", "Determine the circular face's ray to finish." },

      // Draw Face Rectangle Mouse Command
      { "cmdDFRMsg1", "Select the rectangular face's initial point." },
      { "cmdDFRMsg2", "Select the rectangular face's final point to finish." },

      // Draw Multiline Mouse Command
      { "cmdDMMsg1", "Select the initial point." },
      { "cmdDMMsg2", "Select other points to continue the multiline." },

      // Draw Quad Mouse Command
      { "cmdDQMsg1", "Select the quad's initial point." },
      { "cmdDQMsg2", "Select the quad's control point." },
      { "cmdDQMsg3", "Select the quad's final point to finish." },

      // Draw Rectangle Mouse Command
      { "cmdDRMsg1", "Select the rectangle's initial point." },
      { "cmdDRMsg2", "Select the rectangle's final point to finish." },

      // Draw Region Selected Command
      { "cmdDReMsg1", "Error!!!" },
      { "cmdDReMsg2", "You must select a closed polygon to compose a face!" },
      { "cmdDReMsg3", "You must select at least 3 vertices to compose a face!" },

      // Draw Vertex Mouse Command
      { "cmdDVMsg", "Select a point to draw a vertex." },

      // Join Edges Command
      { "cmdJEMsg1", "The command cannot be executed due to one of the following problems:\n" },
      { "cmdJEMsg1_1", "1) The two selected edges do not have a common vertex;\n" },
      { "cmdJEMsg1_2", "2) The two selected edges have more than one common vertex on their ends "
        + "or\n" },
      { "cmdJEMsg1_3", "3) The common vertex is not on the end of the edges." },
      { "cmdJEMsg2", "Select only two edges to join." },
      { "cmdJEMsg3", "Select two edges to join." },

      // Make Circular Hole Mouse Command
      { "cmdMCHMsg1", "Select a face to make the hole." },
      { "cmdMCHMsg2", "Select the circular hole's center point." },
      { "cmdMCHMsg3", "Determine the circular hole's ray to finish." },

      // Make Polygonal Hole Mouse Command
      { "cmdMPHMsg1", "Select a face to make the hole." },
      { "cmdMPHMsg2", "Select the polygonal hole's initial point." },
      { "cmdMPHMsg3", "Select other points to continue the polygon." },

      // Make Rectangular Hole Mouse Command
      { "cmdMRHMsg1", "Select a face to make the hole." },
      { "cmdMRHMsg2", "Select the rectanglular hole's initial point." },
      { "cmdMRHMsg3", "Select the rectanglular hole's final point to finish." },
      { "cmdMRHMsg4", "Select a face!" },

      // Move Objects Mouse Command
      { "cmdMOMsg1", "Select the base point to move." },
      { "cmdMOMsg2", "Select the final point to finish." },

      // Move Edge Command
      { "cmdMEMsg", "Select at least one edge." },

      // Move Vertex Command
      { "cmdMVMsg", "Select at least one vertex." },

      // Objects Info Selected Command
      { "cmdOIS1", "-- start --\n\n" },
      { "cmdOIS2", " selected object.\n\n" },
      { "cmdOIS3", " selected objects.\n\n" },
      { "cmdOIS4", "1 selected vertex, " },
      { "cmdOIS5", " selected vertices, " },
      { "cmdOIS6", "1 selected edge" },
      { "cmdOIS7", " selected edges" },
      { "cmdOIS8", ", and 1 selected face.\n\n" },
      { "cmdOIS9", ", and  selected faces.\n\n" },
      { "cmdOIS10", "Vertex " },
      { "cmdOIS11", " >> coords ( " },
      { "cmdOIS12", "Edge " },
      { "cmdOIS13", " >> vertex 1 (ID: " },
      { "cmdOIS14", "), vertex 2 (ID: " },
      { "cmdOIS15", ">> edges " },
      { "cmdOIS16", "/ vertices " },
      { "cmdOIS17", "-- finish --" },

      // Remove Objects Selected Command
      { "cmdROSMsg", "Objects removed." },

      // Scale Objects None Selected Command
      { "cmdSOMsg", "Select some edges." },
      { "cmdSOMsg2", "It's not possible to divide curve edges." },

      // Show Distance Between Vertices Command
      { "cmdSDMsg1", "Select two vertices." },
      { "cmdSDMsg2", "Distances ----> " },
      { "cmdSDMsg3", "Total distance between vertices: " },
      { "cmdSDMsg4", "Select only two vertices." },

      // Isoparametric mapping by dividing the edge
      { "cmdIsoMappMsg", "Select one edge." }, };

}
