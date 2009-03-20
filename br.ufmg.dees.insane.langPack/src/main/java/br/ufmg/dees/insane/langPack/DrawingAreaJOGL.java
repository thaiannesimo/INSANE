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

		{"dlgApply", "Apply"},
		{"dlgAccept", "Accept"},
		{"dlgCancel", "Cancel"},
		{"dlgClose", "Close"},
		{"dlgNull", "null"},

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

		// Copy Object Dialog
		{"dlgCOTitle", "Copy Objects"},
		{"dlgCOPanelVertices", "Vertices to copy"},
		{"dlgCOPanelEdges", "Edges to copy"},
		{"dlgCOPanelFaces", "Faces to copy"},
		{"dlgCOSelect", "Select"},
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
		{"dlgDEMsg1", "ATTENTION: This command creates only"},
		{"dlgDEMsg2", "sraight new edges, using the initial and final"},
		{"dlgDEMsg3", "vertices of the original edge."},
		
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
		{"dlgDCCClosePoly", "Make circular region (closed polygon), using Control 1"},

		// Draw Edge Dialog
		{"dlgDETitle", "Draw Edge"},
		{"dlgDEPanelV1", "Vertex 1"},
		{"dlgDEPanelV2", "Vertex 2"},


	};

}
