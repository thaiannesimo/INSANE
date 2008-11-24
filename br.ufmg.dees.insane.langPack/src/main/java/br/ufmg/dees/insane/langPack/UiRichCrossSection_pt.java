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
		{"INSANECrossSectionTitle", "INSANE Se\u00e7\u00e3o Transversal "},
		{"INSANEDiscreteCrossSectionTitle", "INSANE Se\u00e7\u00e3o Transversal Discretizada "},
		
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
		{"textDiscretizeCrossSectionM", "Discretizar"},	
		{"textCrossSectionpropertiesM", "Propiedades"},	
		{"textChangeColorM", "Mudar Cor"},	

		//Menu Discrete Cross Section
		{"menuDiscreteCrossSection", "Se\u00e7\u00e3o Tranversal Discretizada"},
		{"textDiscreteCrossSectionPropertiesM", "Propriedades"},	
		{"textChooseCrossSectionMaterialsM", "Escolher Material"},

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

		//North tool bar (DiscreteCrossSectionInterface)
		{"toolTipDiscreteCrossSectionproperties", "Propiedades"},
		{"toolTipChooseCrossSectionMaterials", "Escolher Material"},
		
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
		{"dlgCSPTitle", "Propriedades"},
		{"dlgCSPPPanelArea","\u00c1rea"},
		{"dlgCSPPPanelInertia", "Momentos de In\u00e9rcia"},
		{"dlgCSPPPanelFormFactors","Fatores de Forma"},
		{"dlgCSPLLabelArea","\u00e1rea: "},
		{"dlgCSPBtnOk","OK"},

		//DiscreteCrossSectionPropertiesDialog
		{"dlgDCSPTitle", "Propriedades"},
		{"dlgDCSPPPanelArea","\u00c1rea"},
		{"dlgDCSPPPanelInertia", "Momentos de In\u00e9rcia"},
		{"dlgDCSPPPanelFormFactors","Fatores de Forma"},
		{"dlgDCSPLLabelArea","\u00e1rea: "},
		{"dlgDCSPBtnOk","OK"},
		
		//DiscretizeCrossSectionDialog
		{"dlgDCSTitle", "Discretizar Se\u00e7\u00e3o"},
		{"dlgDCSPPanel","N\u00famero de Divis\u00f5es"},
		{"dlgDCSLLabelX", "Divis\u00f5es do eixo x: "},
		{"dlgDCSLLabelY", "Divis\u00f5es do eixo y: "},
		{"dlgDCSLLabelZ", "Divis\u00f5es do eixo z: "},
		{"dlgDCSMBtnOk","OK"},
		{"dlgDCSBtnCancel","Cancel"},
		
		//DrawCBeamDialog
		{"dlgDCBTitle", "Desenhar Perfil C "},
		{"dlgDCBPPanel1", "Espessura"},
		{"dlgDCBPPanel2", "Comprimento"},
		{"dlgDCBLLabelFlangeThickness", "Mesa"},
		{"dlgDCBLLabelWebThickness", "Alma"},
		{"dlgDCBLLabelFlangeLength", "Mesa"},
		{"dlgDCBLLabelWebLength", "Alma"},
		{"dlgDCBBtnOk","OK"},
		{"dlgDCBBtnCancel","Cancel"},
		
		//DrawCircleDialog
		{"dlgDCTitle", "Desenhar C\u00edrculo"},
		{"dlgDCPPanel1","Ponto Central"},
		{"dlgDCLLabelRay", "Raio"},
		{"dlgDCBtnOk","OK"},
		{"dlgDCBtnCancel","Cancelar"},
		
		//DrawLBeamDialog
		{"dlgDLBTitle", "Desenhar Perfil L "},
		{"dlgDLBPPanel1","Espessura"},
		{"dlgDLBPPanel2", "Comprimento"},
		{"dlgDLBLLabelFlangeThickness", "Mesa"},
		{"dlgDLBLLabelWebThickness", "Alma"},
		{"dlgDLBLLabelFlangeLength", "Mesa"},
		{"dlgDLBLLabelWebLength", "Alma"},
		{"dlgDLBBtnOk", "OK"},
		{"dlgDLBBtnCancel", "Cancelar"},
		
		//DrawPolygonDialog
		{"dlgDPTitle", "Desenhar Pol\u00edgono"},
		{"dlgDPPPanel", "Coordenadas do ponto:"},
		{"dlgDPBtnAddPoint", "Adicionar Ponto"},
		{"dlgDPBtnOk", "OK"},
		{"dlgDPBtnCancel", "Cancelar"},
		
		//DrawRetangleDialog
		{"dlgDRTitle", "Draw Retangle"},
		{"dlgDRLLabelBase", "Base: "},
		{"dlgDRLLabelHeight", "Altura: "},
		{"dlgDRBtnOk","OK"},
		{"dlgDRBtnCancel","Cancelar"},
		
		//DrawTBeamDialog
		{"dlgDTBTitle", "Desenhar Perfil T "},
		{"dlgDTBPPanel1","Espessura"},
		{"dlgDTBPPanel2", "Comprimento"},
		{"dlgDTBLLabelFlangeThickness", "Mesa"},
		{"dlgDTBLLabelWebThickness", "Alma"},
		{"dlgDTBLLabelFlangeLength", "Mesa"},
		{"dlgDTBLLabelWebLength", "Alma"},
		{"dlgDTBBtnOk","OK"},
		{"dlgDTBBtnCancel","Cancelar"},

		//DrawUniversalBeamDialog
		{"dlgDUBTitle", "Desenhar Perfil I "},
		{"dlgDUBPPanel1", "Espessura"},
		{"dlgDUBPPanel2", "Comprimento"},
		{"dlgDUBLLabelFlangeThickness", "Mesa"},
		{"dlgDUBLLabelWebThickness", "Alma"},
		{"dlgDUBLLabelFlangeLength", "Mesa"},
		{"dlgDUBLLabelWebLength", "Alma"},
		{"dlgDUBBtnOk", "OK"},
		{"dlgDUBBtnCancel", "Cancelar"},
		
		//SetLimitsDialog
		{"dlgSLTitle", "Set Limits"},
		{"dlgSLPPanel","Novos Limites"},
		{"dlgSLLLabelX", "Limite x: "},
		{"dlgSLLLabelY", "Limite y: "},
		{"dlgSLLLabelZ", "Limite z: "},
		{"dlgSLBtnOk","OK"},
		{"dlgSLBtnCancel","Cancelar"},
		
		

	};

}
