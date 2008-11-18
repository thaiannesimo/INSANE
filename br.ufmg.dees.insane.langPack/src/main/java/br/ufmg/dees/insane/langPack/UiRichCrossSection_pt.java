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
public class UiRichCrossSection_pt extends ListResourceBundle {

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
		{"menuDraw", "Desenhar"},
		{"textDrawRectangleM", "Desenhar Rect\u00e2ngulo"},
		{"textDrawPolygonM", "Desenhar Pol\u00edgono"},		
		{"textDrawCircleM", "Desenhar C\u00edrculo"},	
		{"textDrawUniversalBeamM", "Desenhar Perfil I"},	
		{"textDrawTBeamM", "Desenhar Perfil T "},
		{"textDrawLBeamM", "Desenhar Perfil L "},
		{"textDrawCBeamM", "Desenhar Perfil C "},
		
		//Menu Cross Section
		{"menuCrossSection", "Se\u00e7\u00e3o Tranversal"},
		{"textSetLimitsM", "Definir Limites"},
		{"textFitLimitsM", "Enquadrar Limites"},
		{"textCrossSectionpropertiesM", "Propiedades"},	
		{"textDiscretizeCrossSectionM", "Discretizar"},	
		{"textChangeColorM", "Mudar Cor"},	

		//Tool bars		
		//NorthToollBar

		//file tool bar
		{"toolTipOpen", "Abrir"},
		{"toolTipSave", "Salvar"},
		{"toolTipSaveAs", "Salvar Como"},
		{"toolTipModelselection", "Selecionar Modelo"},
		
		//North tool bar
		{"toolTipSetLimits", "Definir Limites"},
		{"toolTipFitLimits", "Enquadrar Limites"},
		{"toolTipCrossSectionproperties", "Propiedades"},	
		{"toolTipDiscretizeCrossSection", "Discretizar"},	
		{"toolTipChangeColor", "Mudar Cor"},			
		
		//draw Tool Bar
		{"toolTipDrawRectangle", "Desenhar Rect\u00e2ngulo"},		
		{"toolTipDrawPolygon", "Desenhar Pol\u00edgono"},		
		{"toolTipDrawCircle", "Desenhar C\u00edrculo"},	
		{"toolTipDrawUniversalBeam", "Desenhar Perfil I"},	
		{"toolTipDrawTBeam", "Desenhar Perfil T "},
		{"toolTipDrawLBeam", "Desenhar Perfil L "},
		{"toolTipDrawCBeam", "Desenhar Perfil C "},
		
		//Dialogs
		//ChangeColorDialog	
		{"dlgCCTitle", "Color Settings"},
		{"dlgCCPanel","Elementos"},
		{"dlgCCLabelLine", "Linha"},
		{"dlgCCLabelBody", "Corpo"},
		
		//ChooseCrossSectionMaterialDialog
		{"dlgCCSMTitle", "Escolher Material"},
		{"dlgCCSMPPoints","Pontos"},
		{"dlgCCSMBtnSelect", "Selecionar"},
		{"dlgCCSMPMaterials","Materiais"},
		{"dlgCCSMBtnApply","Aplicar"},
		{"dlgCCSMBtnOk","OK"},
		{"dlgCCSMBtnCancel","Cancelar"},
		
		//CrossSectionPropertiesDialog
		{"dglCSPTitle", "Propriedades"},
		{"dlgCSPPPanelArea","\u00c1rea"},
		{"dlgCSPPPanelInertia", "Momentos de In\u00e9rcia"},
		{"dlgCSPPPanelFormFactors","Fatores de Forma"},
		{"dlgCSPLLabelArea","\u00e1rea: "},
		{"dlgCCSMBtnOk","OK"},

		//DiscreteCrossSectionPropertiesDialog
		{"dglDCSPTitle", "Propriedades"},
		{"dlgDCSPPPanelArea","\u00c1rea"},
		{"dlgDCSPPPanelInertia", "Momentos de In\u00e9rcia"},
		{"dlgDCSPPPanelFormFactors","Fatores de Forma"},
		{"dlgDCSPLLabelArea","\u00e1rea: "},
		{"dlgDCSPMBtnOk","OK"},
		
		//DiscretizeCrossSectionDialog
		{"dglDCSTitle", "Discretizar Se\u00e7\u00e3o"},
		{"dlgDCSPPanel","N\u00famero de Divis\u00f5es"},
		{"dlgDCSPLLabelX", "Divis\u00f5es do eixo x: "},
		{"dlgDCSPLLabelY", "Divis\u00f5es do eixo y: "},
		{"dlgDCSPLLabelZ", "Divis\u00f5es do eixo z: "},
		{"dlgDCCSMBtnOk","OK"},
		{"dlgDCSBtnCancel","Cancel"},
		
		//DrawCBeamDialog
		{"dglDCBTitle", "Desenhar Perfil C "},
		{"dlgDCBPPanel1","Espessura"},
		{"dlgDCBPPanel2", "Comprimento"},
		{"dlgDCBLLabelFlangeThickness", "Mesa"},
		{"dlgDCBLLabelWebThickness", "Alma"},
		{"dlgDCBLLabelFlangeLenght", "Mesa"},
		{"dlgDCBLLabelWebLenght", "Alma"},
		{"dlgDCBSMBtnOk","OK"},
		{"dlgDCBBtnCancel","Cancel"},
		
		//DrawCircleDialog
		{"dglDCTitle", "Desenhar C\u00edrculo"},
		{"dlgDCPPanel1","Ponto Central"},
		{"dlgDCLLabelRay", "Raio"},
		{"dlgDCSMBtnOk","OK"},
		{"dlgDCBtnCancel","Cancelar"},
		
		//DrawLBeamDialog
		{"dglDLBTitle", "Desenhar Perfil L "},
		{"dlgDLBPPanel1","Espessura"},
		{"dlgDLBPPanel2", "Comprimento"},
		{"dlgDLBLLabelFlangeThickness", "Mesa"},
		{"dlgDLBLLabelWebThickness", "Alma"},
		{"dlgDLBLLabelFlangeLenght", "Mesa"},
		{"dlgDLBLLabelWebLenght", "Alma"},
		{"dlgDLBBtnOk","OK"},
		{"dlgDLBBtnCancel","Cancelar"},
		
		//DrawPolygonDialog
		{"dglDPTitle", "Desenhar Pol\u00edgono"},
		{"dlgDPPPanel", "Coordenadas do ponto:"},
		{"dlgDPBtnAddPoint","Adicionar Ponto"},
		{"dlgDPBtnOk","OK"},
		{"dlgDPBtnCancel","Cancelar"},
		
		//DrawRetangleDialog
		{"dglDRTitle", "Draw Retangle"},
		{"dlgDRLLabelBase", "Base: "},
		{"dlgDRLLabelHeight", "Altura: "},
		{"dlgDRBtnOk","OK"},
		{"dlgDRBtnCancel","Cancelar"},
		
		//DrawTBeamDialog
		{"dglDTBTitle", "Desenhar Perfil T "},
		{"dlgDTBPPanel1","Espessura"},
		{"dlgDTBPPanel2", "Comprimento"},
		{"dlgDTBLLabelFlangeThickness", "Mesa"},
		{"dlgDTBLLabelWebThickness", "Alma"},
		{"dlgDTBLLabelFlangeLenght", "Mesa"},
		{"dlgDTBLLabelWebLenght", "Alma"},
		{"dlgDTBBtnOk","OK"},
		{"dlgDTBBtnCancel","Cancelar"},

		//DrawUniversalBeamDialog
		{"dglDUBTitle", "Desenhar Perfil I "},
		{"dlgDUBPPanel1","Espessura"},
		{"dlgDUBPPanel2", "Comprimento"},
		{"dlgDUBLLabelFlangeThickness", "Mesa"},
		{"dlgDUBLLabelWebThickness", "Alma"},
		{"dlgDUBLLabelFlangeLenght", "Mesa"},
		{"dlgDUBLLabelWebLenght", "Alma"},
		{"dlgDUBBtnOk","OK"},
		{"dlgDUBBtnCancel","Cancelar"},
		
		

	};

}
