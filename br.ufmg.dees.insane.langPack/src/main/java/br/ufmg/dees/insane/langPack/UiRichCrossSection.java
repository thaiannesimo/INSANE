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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.crossSection<br>
 * Default (english) version.
 * 
 * @author Debora Cordeiro
 * @since November 2008
 */
public class UiRichCrossSection extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here
		
		//Interface Buttons

		//Menus
		//Menu Draw
		{"menuDraw", "Draw"},
		{"textDrawRectangleM", "Draw Rectangle"},		
		{"textDrawPolygonM", "Draw Polygon"},		
		{"textDrawCircleM", "Draw Circle"},	
		{"textDrawUniversalBeamM", "Draw Universal Beam"},	
		{"textDrawTBeamM", "Draw T Beam"},
		{"textDrawLBeamM", "Draw L Beam"},
		{"textDrawCBeamM", "Draw C Beam"},

		{"textSetLimitsM", "Set Limits"},
		{"textFitLimitsM", "Fit Limits"},
		{"textCrossSectionpropertiesM", "Properties"},	
		{"textDiscretizeCrossSectionM", "Discretize"},	
		{"textChangeColorM", "Change Color"},	

		//Menu Cross Section
		{"menuCrossSection", "CrossSection"},
		{"textSetLimitsM", "Set Limits"},
		{"textFitLimitsM", "Fit Limits"},
		{"textCrossSectionpropertiesM", "Properties"},	
		{"textCrossSectionpropertiesM", "Discretize"},	
		{"textChangeColorM", "Change Color"},	
	
		//Tool bars		
		//NorthToollBar

		//file tool bar
		{"toolTipOpen", "Open"},
		{"toolTipSave", "Save"},
		{"toolTipSaveAs", "Save As"},
		{"toolTipModelselection", "Model Selection"},
		
		//North tool bar
		{"toolTipSetLimits", "Set Limits"},
		{"toolTipFitLimits", "Fit Limits"},
		{"toolTipCrossSectionproperties", "Cross section properties"},	
		{"toolTipDiscretizeCrossSection", "Discretize cross section"},	
		{"toolTipChangeColor", "ChangeColor"},			
		
		//draw Tool Bar
		{"toolTipDrawRectangle", "Draw Rectangle"},		
		{"toolTipDrawPolygon", "Draw Polygon"},		
		{"toolTipDrawCircle", "Draw Circle"},	
		{"toolTipDrawUniversalBeam", "Draw Universal Beam"},	
		{"toolTipDrawTBeam", "Draw T Beam"},
		{"toolTipDrawLBeam", "Draw L Beam"},
		{"toolTipDrawCBeam", "Draw C Beam"},
		
		//Dialogs
		//ChangeColorDialog	
		{"dlgCCTitle", "Color Settings"},
		{"dlgCCPanel","Elements"},
		{"dlgCCLabelLine", "Line"},
		{"dlgCCLabelBody", "Body"},
		
		//ChooseCrossSectionMaterialDialog
		{"dlgCCSMTitle", "Choose Material"},
		{"dlgCCSMPPoints","Points"},
		{"dlgCCSMBtnSelect", "Select"},
		{"dlgCCSMPMaterials","Materials"},
		{"dlgCCSMBtnApply","Apply"},
		{"dlgCCSMBtnOk","OK"},
		{"dlgCCSMBtnCancel","Cancel"},
		
		//CrossSectionPropertiesDialog
		{"dglCSPTitle", "Properties"},
		{"dlgCSPPPanelArea","Area"},
		{"dlgCSPPPanelInertia", "Moments of Inertia"},
		{"dlgCSPPPanelFormFactors","Form Factors"},
		{"dlgCSPLLabelArea","area: "},
		{"dlgCCSMBtnOk","OK"},

		//DiscreteCrossSectionPropertiesDialog
		{"dglDCSPTitle", "Properties"},
		{"dlgDCSPPPanelArea","Area"},
		{"dlgDCSPPPanelInertia", "Moments of Inertia"},
		{"dlgDCSPPPanelFormFactors","Form Factors"},
		{"dlgDCSPLLabelArea","area: "},
		{"dlgDCSPMBtnOk","OK"},
		
		//DiscretizeCrossSectionDialog
		{"dglDCSTitle", "Discretize Cross Section"},
		{"dlgDCSPPanel","Number of divisions"},
		{"dlgDCSPLLabelX", "Divisions of axis x: "},
		{"dlgDCSPLLabelY", "Divisions of axis y: "},
		{"dlgDCSPLLabelZ", "Divisions of axis z: "},
		{"dlgDCCSMBtnOk","OK"},
		{"dlgDCSBtnCancel","Cancel"},
		
		//DrawCBeamDialog
		{"dglDCBTitle", "Draw C-Beam"},
		{"dlgDCBPPanel1","Thickness"},
		{"dlgDCBPPanel2", "Length"},
		{"dlgDCBLLabelFlangeThickness", "Flange"},
		{"dlgDCBLLabelWebThickness", "Web"},
		{"dlgDCBLLabelFlangeLenght", "Flange"},
		{"dlgDCBLLabelWebLenght", "Web"},
		{"dlgDCBSMBtnOk","OK"},
		{"dlgDCBBtnCancel","Cancel"},
		
		//DrawCircleDialog
		{"dglDCTitle", "Draw Circle"},
		{"dlgDCPPanel1","Center Point"},
		{"dlgDCLLabelRay", "Ray"},
		{"dlgDCSMBtnOk","OK"},
		{"dlgDCBtnCancel","Cancel"},
		
		//DrawLBeamDialog
		{"dglDLBTitle", "Draw L-Beam"},
		{"dlgDLBPPanel1","Thickness"},
		{"dlgDLBPPanel2", "Length"},
		{"dlgDLBLLabelFlangeThickness", "Flange"},
		{"dlgDLBLLabelWebThickness", "Web"},
		{"dlgDLBLLabelFlangeLenght", "Flange"},
		{"dlgDLBLLabelWebLenght", "Web"},
		{"dlgDLBBtnOk","OK"},
		{"dlgDLBBtnCancel","Cancel"},
		
		//DrawPolygonDialog
		{"dglDPTitle", "Draw Polygon"},
		{"dlgDPPPanel", "Point's Coordinates"},
		{"dlgDPBtnAddPoint","Add Point"},
		{"dlgDPBtnOk","OK"},
		{"dlgDPBtnCancel","Cancel"},
		
		//DrawRetangleDialog
		{"dglDRTitle", "Draw Retangle"},
		{"dlgDRLLabelBase", "Base: "},
		{"dlgDRLLabelHeight", "Height: "},
		{"dlgDRBtnOk","OK"},
		{"dlgDRBtnCancel","Cancel"},
		
		//DrawTBeamDialog
		{"dglDTBTitle", "Draw T-Beam"},
		{"dlgDTBPPanel1","Thickness"},
		{"dlgDTBPPanel2", "Length"},
		{"dlgDTBLLabelFlangeThickness", "Flange"},
		{"dlgDTBLLabelWebThickness", "Web"},
		{"dlgDTBLLabelFlangeLenght", "Flange"},
		{"dlgDTBLLabelWebLenght", "Web"},
		{"dlgDTBBtnOk","OK"},
		{"dlgDTBBtnCancel","Cancel"},

		//DrawUniversalBeamDialog
		{"dglDUBTitle", "Draw Universal Beam"},
		{"dlgDUBPPanel1","Thickness"},
		{"dlgDUBPPanel2", "Length"},
		{"dlgDUBLLabelFlangeThickness", "Flange"},
		{"dlgDUBLLabelWebThickness", "Web"},
		{"dlgDUBLLabelFlangeLenght", "Flange"},
		{"dlgDUBLLabelWebLenght", "Web"},
		{"dlgDUBBtnOk","OK"},
		{"dlgDUBBtnCancel","Cancel"},
		
		

	};

}
