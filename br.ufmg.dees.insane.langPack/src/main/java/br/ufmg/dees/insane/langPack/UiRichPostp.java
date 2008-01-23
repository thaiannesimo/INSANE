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
		{"uiItemListData", "List Data"}
		
		












			
	
	}; // END OF LOCALIZED KEY/VALUE PAIRS

}
