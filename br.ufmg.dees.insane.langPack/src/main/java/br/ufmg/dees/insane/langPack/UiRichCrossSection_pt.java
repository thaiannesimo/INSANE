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
 * Class containig localized settings for package
 * br.dees.ufmg.insane.ui.rich.crossSection<br>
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
			{ "INSANECrossSectionTitle", "INSANE Se\u00e7\u00e3o Transversal " },
			{ "INSANEDiscreteCrossSectionTitle", "INSANE Se\u00e7\u00e3o Transversal Discretizada " },

			// Interface Buttons

			// Menu File
			{ "uiMenuFile", "Arquivo" },
			{ "uiItemNew", "Novo" },
			{ "uiItemOpen", "Abrir" },
			{ "uiItemSave", "Salvar" },
			{ "uiItemSave As", "Salvar Como" },
			{ "uiItemClose", "Fechar" },
			{ "uiItemExit", "Sair" },

			// Menus
			// Menu Draw
			{ "menuDraw", "Desenhar" },
			{ "textDrawRectangleM", "Desenhar Rect\u00e2ngulo" },
			{ "textDrawPolygonM", "Desenhar Pol\u00edgono" },
			{ "textDrawCircleM", "Desenhar C\u00edrculo" },
			{ "textDrawUniversalBeamM", "Desenhar Perfil I" },
			{ "textDrawTBeamM", "Desenhar Perfil T " },
			{ "textDrawLBeamM", "Desenhar Perfil L " },
			{ "textDrawCBeamM", "Desenhar Perfil C " },
			{ "textDrawPolygonMCommandM", "Desenhar Pol\u00edgono" },
			{ "textDrawCircleMCommandM", "Desenhar C\u00edrculo" },
			{ "textDrawRectangleMCommandM", "Desenhar Rect\u00e2ngulo" },
			{ "textBtnVertexM", "Desenhar V\u00e9rtice" },
			{ "textBtnEdgeM", "Desenhar Aresta" },
			{ "textBtnMultilineM", "Desenhar arestas" },
			{ "textBtnQuadCurveM", "Desenhar Curve Quadr\u00e1tica" },
			{ "textBtnCubicCurveM", "Desenhar Curva C\u00fabica" },
			{ "textBtnArcM", "Desenhar Arco" },
			{ "textBtnMakeCrossSectionM", "Desenhar Face" },

			// Menu Cross Section
			{ "menuCrossSection", "Se\u00e7\u00e3o Tranversal" },
			{ "textSetLimitsM", "Definir Limites" },
			{ "textFitLimitsM", "Enquadrar Limites" },
			{ "textDiscretizeCrossSectionM", "Discretizar" },
			{ "textCrossSectionpropertiesM", "Propiedades" },
			{ "textChangeColorM", "Configurar Cor" },
			{ "textCreateMaterial", "Criar material" },
			{ "textVerifyCS", "Verificar modelo" },
			{ "textExport", "Exportar modelo" },

			// Menu Discrete Cross Section
			{ "menuDiscreteCrossSection", "Se\u00e7\u00e3o Tranversal Discretizada" },
			{ "textDiscreteCrossSectionPropertiesM", "Propriedades" },
			{ "textChooseCrossSectionMaterialsM", "Escolher Material" },

			// Menu View
			{ "uiMenuView", "Vista" },
			{ "uiItemModelSelection", "Sele\u00e7\u00e3o de Modelo" },
			{ "uiItemDisplay", "Visualizar" },

			{ "uiMenuZoom", "Aproximar" },
			{ "uiItemWindow", "Aproximar com janela" },
			{ "uiItemZoomIn", "Aproximar" },
			{ "uiItemZoomOut", "Afastar" },
			{ "uiItemZoomExtends", "Enquadrar nos extremos" },
			{ "uiItemZoomAll", "Enquadrar nos limites" },
			{ "uiItemLastZoom", "\u00daltima aproxima\u00e7\u00e3o" },
			{ "uiItemRedraw", "Redesenhar" },

			{ "uiItemProjectionXY", "Proje\u00e7\u00e3o no plano XY" },
			{ "uiItemProjectionYZ", "Proje\u00e7\u00e3o no plano YZ" },
			{ "uiItemProjectionXZ", "Proje\u00e7\u00e3o no plano XZ" },
			{ "uiItemPerspectiveSE", "Perspectiva SE" },
			{ "uiItemPerspectiveSW", "Perspectiva SW" },
			{ "uiItemPerspective", "Perspectiva" },
			{ "uiItemRotationX", "Rota\u00e7\u00e3o no eixo X" },
			{ "uiItemRotationY", "Rota\u00e7\u00e3o no eixo Y" },
			{ "uiItemRotationZ", "Rota\u00e7\u00e3o no eixoZ" },

			{ "uiItemMove", "Mover" },
			{ "uiItemGlobalAxis", "Visualizar Eixos Globais" },
			{ "uiItemLocalAxis", "Visualizar Eixos Locais" },

			// Menu Settings
			{ "uiMenuSettings", "Configurar" },
			{ "uiItemGenSettings", "Configura\u00e7\u00f5es Gerais" },
			{ "uiItemLimitsSettings", "Configurar limites" },
			{ "uiItemFaceSettings", "Configura\u00e7\u00f5es de Faces" },
			{ "uiItemEdgeSettings", "Configura\u00e7\u00f5es de Arestas" },
			{ "uiItemVertexSettings", "Configura\u00e7\u00f5es de Vertices" },
			{ "uiItemColorsSettings", "Configura\u00e7\u00f5es de Cores" },
			{ "lockZ", "Fixar coordenada Z" },

			// Tool bars
			// NorthToollBar

			// file tool bar
			{ "toolTipOpen", "Abrir" },
			{ "toolTipSave", "Salvar" },
			{ "toolTipSaveAs", "Salvar Como" },
			{ "toolTipModelselection", "Selecionar Modelo" },

			// Setting file tool bar
			{ "fileToolBarName", "Arquivo" },
			{ "toolTipOpen", "Abrir" },
			{ "toolTipSave", "Salvar" },
			{ "toolTipSaveAs", "Salvar como" },
			{ "toolTipModelselection", "Sele\u00e7\u00e3o de Modelos" },

			// Setting tool bar
			{ "settingsToolBarName", "Atribui\u00e7\u00f5es" },
			{ "toolTipGenSettings", "Atribui\u00e7\u00f5es gerais" },
			{ "toolTipFaceSettings", "Atribui\u00e7\u00f5es de faces" },
			{ "toolTipEdgesSettings", "Atribui\u00e7\u00f5es de arestas" },
			{ "toolTipVertexSettings", "Atribui\u00e7\u00f5es de vertices" },
			{ "toolTipScaleColorsSettings", "Atribui\u00e7\u00f5es de escala de cores" },
			{ "toolTipLimitsSettings", "Configurar Limites" },

			// North tool bar
			{ "toolTipSetLimits", "Definir Limites" },
			{ "toolTipFitLimits", "Enquadrar Limites" },
			{ "toolTipCrossSectionproperties", "Propriedades" },
			{ "toolTipDiscretizeCrossSection", "Discretizar" },
			{ "toolTipChangeColor", "Mudar Cor" },
			{ "toolTipChooseFacesMaterial", "Escolher Material" },
			{ "tooltipVerifyCS", "Verificar se o modelo \u00e9 v\u00e1lido" },

			// draw Tool Bar
			{ "toolTipDrawRectangle", "Desenhar Ret\u00e2ngulo" }, { "toolTipDrawPolygon", "Desenhar Pol\u00edgono" }, { "toolTipDrawCircle", "Desenhar C\u00edrculo" }, { "toolTipDrawUniversalBeam", "Desenhar Perfil I" }, { "toolTipDrawTBeam", "Desenhar Perfil T " }, { "toolTipDrawLBeam", "Desenhar Perfil L " },
			{ "toolTipDrawCBeam", "Desenhar Perfil C " },
			{ "toolTipDrawPolygonMCommand", "Desenhar Pol\u00edgono" },
			{ "toolTipDrawCircleMCommand", "Desenhar C\u00edrculo" },
			{ "toolTipDrawRectangleMCommand", "Desenhar Rect\u00e2ngulo" },
			{ "toolTipBtnVertex", "Desenhar V\u00e9rtice" },
			{ "toolTipBtnEdge", "Desenhar Aresta" },
			{ "toolTipBtnMultiline", "Desenhar arestas" },
			{ "toolTipBtnQuadCurve", "Desenhar Curve Quadr\u00e1tica" },
			{ "toolTipBtnCubicCurve", "Desenhar Curva C\u00fabica" },
			{ "toolTipBtnArc", "Desenhar Arco" },
			{ "toolTipBtnMakeCrossSection", "Desenhar Face" },
			{ "makeHole", "Desenhar Buraco" },
			{ "makeCircularHole", "Desenhar Buraco Circular" },
			{ "makeRectangularHole", "Desenhar Buraco Retangular" },
			{ "removeHole", "Remover Buraco" },

			// North tool bar (DiscreteCrossSectionInterface)
			{ "toolTipDiscreteCrossSectionproperties", "Propriedades" },
			{ "toolTipChooseCrossSectionMaterials", "Escolher Material" },
			{ "toolTipShowMaterialInfo", "Mostrar informa\u00e7\u00f5es dos materiais" },
			{ "toolTipShowMaterialPointsLabel", "Mostrar nome dos pontos materiais" },

			// WestToolBar

			// Select Tool Bar /menuSelect
			{ "selectToolBarName", "Selecionar" }, { "toolTipSelect", "Selecionar" }, { "toolTipSelectWindow", "Selecionar por janela" }, { "toolTipSelectVertex", "Selecionar apenas v\u00e9rtices" }, { "toolTipSelectEdge", "Selecionar apenas arestas" }, { "toolTipSelectFace", "Selecionar apenas faces" }, { "toolTipAllVerticesSelect", "Selecionar V\u00e9rtices" },
			{ "toolTipAllEdgesSelect", "Selecionar Arestas" },
			{ "toolTipAllFacesSelect", "Selecionar Faces" },
			{ "toolTipSelectAll", "Selecionar Tudo" },
			{ "toolTipClearSelection", "Limpar Sele\u00e7\u00e3o" },
			{ "toolTipDelete", "Apagar" },

			// Show toolbar/ menuShowHide
			{ "showToolBarName", "" }, { "menuShowHideName", "Mostrar/ Esconder" }, { "toolTipShowVertices", "Mostrar v\u00e9rtices" }, { "toolTipShowEdges", "Mostrar arestas" }, { "toolTipShowFaces", "Mostrar faces" }, { "toolTipShowVerticesCoords", "Mostrar Coordenadas dos v\u00e9rtices" }, { "toolTipShowVerticesLabel", "Mostrar nome dos v\u00e9rtices" },
			{ "toolTipShowEdgesLabel", "Mostrar nome das arestas" }, { "toolTipShowFacesLabel", "Mostrar nome das faces" },
			{ "toolTipShowSelection", "Mostrar Sele\u00e7\u00e3o" },
			{ "toolTipHideSelection", "Esconder Sele\u00e7\u00e3o" },
			{ "toolTipShowAll", "Mostrar todos" },
			{ "toolTipShowDefaut", "Mostrar Defaut" },
			{ "toolTipShowMatPointsCoords", "Mostrar Coordenadas dos Pontos Materiais" },
			{ "toolTipShowMatPointsLabel", "Mostrar Nome dos Pontos Materiais" },

			// EastToolBar

			// Zoom Tool Bar
			{ "zoomToolBarName", "" }, { "toolTipRedraw", "Redesenhar" }, { "toolTipZoomWindow", "Aproximar com janela" }, { "toolTipZoomIn", "Aproximar mais" }, { "toolTipZoomOut", "Afastar" }, { "toolTipZoomAll", "Enquadrar nos limites" },
			{ "toolTipFit", "Enquadrar nos extremos" },
			{ "toolTipZoomPrevious", "\u00daltima aproxima\u00e7\u00e3o" },

			// Setting the PlanBar
			{ "viewToolBarName", "" }, { "toolTipXYPlane", "Proje\u00e7\u00e3o no plano XY" }, { "toolTipXZPlane", "Proje\u00e7\u00e3o no plano XZ" }, { "toolTipYZPlane", "Proje\u00e7\u00e3o no plano YZ" }, { "toolTipPerspectiveSE", "Perspective SE" }, { "toolTipPerspectiveSW", "Perspectiva SW" }, { "toolTipPerspective", "Perspectiva" }, { "toolTipRotationX", "Rota\u00e7\u00e3o no eixo X" },
			{ "toolTipRotationY", "Rota\u00e7\u00e3o no eixo Y" }, { "toolTipRotationZ", "Rota\u00e7\u00e3o no eixo Z" }, { "angleJLabel", "Angulo:" },
			{ "toolTipAngleStep", "Incremento do \u00e2ngulo" },

			// Setting tool bar

			{ "mouseToolBar", "" }, { "toolTipScale", "Escala" },
			{ "toolTipSpin", "Girar" },
			{ "toolTipRotate", "Rotacionar" },
			{ "toolTipMove", "Mover" },

			// Dialogs
			// ChangeColorDialog
			{ "dlgCCTitle", "Color Settings" }, { "dlgCCPanel", "Elementos" }, { "dlgCCLabelLine", "Linha" },
			{ "dlgCCLabelBody", "Corpo" },

			// ChooseFacesMaterialDialog
			{ "dlgCFMTitle", "Escolher Material" }, { "dlgCFMPFaces", "Faces" }, { "dlgCFMBtnSelect", "Selecionar" }, { "dlgCFMPMaterials", "Materiais" }, { "dlgCFMBtnApply", "Aplicar" }, { "dlgCFMBtnOk", "OK" }, { "dlgCFMBtnCancel", "Cancelar" }, { "dlgCFMBtbCreateMaterial", "Novo" },
			{ "dlgCFMBtbColor", "Cor" },

			// ChooseCrossSectionMaterialDialog
			{ "dlgCCSMTitle", "Escolher Material" }, { "dlgCCSMPPoints", "Pontos" }, { "dlgCCSMBtnSelect", "Selecionar" }, { "dlgCCSMPMaterials", "Materiais" }, { "dlgCCSMBPP", "Escolher Pontos" }, { "dlgCCSMBtnApply", "Aplicar" }, { "dlgCCSMBtnOk", "OK" }, { "dlgCCSMBtnCancel", "Cancelar" }, { "dlgCSPCentroid", "Centr\u00f3ide: " }, { "dlgCSPCentroidals", "II) centroidais" },
			{ "dlgCSPInertia", "Momentos de In\u00e9rcia em rela\u00e7\u00e3o aos eixos:" },

			// CrossSectionPropertiesDialog
			{ "dlgCSPTitle", "Propriedades" }, { "dlgCSPPPanelArea", "\u00c1rea" }, { "dlgCSPPPanelInertia", "Momentos de In\u00e9rcia" }, { "dlgCSPPPanelFormFactors", "Fatores de Forma" }, { "dlgCSPLLabelArea", "\u00e1rea: " }, { "dlgCSPBtnOk", "OK" }, { "dlgShowMatInfoTitle", "Informa\u00e7\u00f5es" }, { "dlgShowMatInfo", "Pontos com o material:" }, { "dlgShowMatInfoSee", "Ver Info" },

			// DiscreteCrossSectionPropertiesDialog
			{ "dlgDCSPTitle", "Propriedades" }, { "dlgDCSPPPanelArea", "\u00c1rea" }, { "dlgDCSPPPanelInertia", "Momentos de In\u00e9rcia" }, { "dlgDCSPPPanelFormFactors", "Fatores de Forma" }, { "dlgDCSPLLabelArea", "\u00e1rea: " }, { "dlgDCSPBtnOk", "OK" },

			// DiscretizeCrossSectionDialog
			{ "dlgDCSTitle", "Discretizar Se\u00e7\u00e3o" }, { "dlgDCSPPanel", "N\u00famero de Divis\u00f5es" }, { "dlgDCSLLabelX", "Divis\u00f5es do eixo x: " }, { "dlgDCSLLabelY", "Divis\u00f5es do eixo y: " }, { "dlgDCSLLabelZ", "Divis\u00f5es do eixo z: " }, { "dlgDCSMBtnOk", "OK" }, { "dlgDCSBtnCancel", "Cancel" },

			// DrawCBeamDialog
			{ "dlgDCBTitle", "Desenhar Perfil C " }, { "dlgDCBPPanel1", "Espessura" }, { "dlgDCBPPanel2", "Comprimento" }, { "dlgDCBLLabelFlangeThickness", "Mesa" }, { "dlgDCBLLabelWebThickness", "Alma" }, { "dlgDCBLLabelFlangeLength", "Mesa" }, { "dlgDCBLLabelWebLength", "Alma" }, { "dlgDCBBtnOk", "OK" }, { "dlgDCBBtnCancel", "Cancel" },

			// DrawCircleDialog
			{ "dlgDCTitle", "Desenhar C\u00edrculo" }, { "dlgDCPPanel1", "Ponto Central" }, { "dlgDCLLabelRay", "Raio" }, { "dlgDCBtnOk", "OK" }, { "dlgDCBtnCancel", "Cancelar" },

			// DrawLBeamDialog
			{ "dlgDLBTitle", "Desenhar Perfil L " }, { "dlgDLBPPanel1", "Espessura" }, { "dlgDLBPPanel2", "Comprimento" }, { "dlgDLBLLabelFlangeThickness", "Mesa" }, { "dlgDLBLLabelWebThickness", "Alma" }, { "dlgDLBLLabelFlangeLength", "Mesa" }, { "dlgDLBLLabelWebLength", "Alma" }, { "dlgDLBBtnOk", "OK" }, { "dlgDLBBtnCancel", "Cancelar" },

			// DrawPolygonDialog
			{ "dlgDPTitle", "Desenhar Pol\u00edgono" }, { "dlgDPPPanel", "Coordenadas do ponto:" }, { "dlgDPBtnAddPoint", "Adicionar Ponto" }, { "dlgDPBtnOk", "OK" }, { "dlgDPBtnCancel", "Cancelar" },

			// DrawRetangleDialog
			{ "dlgDRTitle", "Draw Retangle" }, { "dlgDRLLabelBase", "Base: " }, { "dlgDRLLabelHeight", "Altura: " }, { "dlgDRBtnOk", "OK" }, { "dlgDRBtnCancel", "Cancelar" },

			// DrawTBeamDialog
			{ "dlgDTBTitle", "Desenhar Perfil T " }, { "dlgDTBPPanel1", "Espessura" }, { "dlgDTBPPanel2", "Comprimento" }, { "dlgDTBLLabelFlangeThickness", "Mesa" }, { "dlgDTBLLabelWebThickness", "Alma" }, { "dlgDTBLLabelFlangeLength", "Mesa" }, { "dlgDTBLLabelWebLength", "Alma" }, { "dlgDTBBtnOk", "OK" }, { "dlgDTBBtnCancel", "Cancelar" },

			// DrawUniversalBeamDialog
			{ "dlgDUBTitle", "Desenhar Perfil I " }, { "dlgDUBPPanel1", "Espessura" }, { "dlgDUBPPanel2", "Comprimento" }, { "dlgDUBLLabelFlangeThickness", "Mesa" }, { "dlgDUBLLabelWebThickness", "Alma" }, { "dlgDUBLLabelFlangeLength", "Mesa" }, { "dlgDUBLLabelWebLength", "Alma" }, { "dlgDUBBtnOk", "OK" }, { "dlgDUBBtnCancel", "Cancelar" },

			// SetLimitsDialog
			{ "dlgSLTitle", "Configurar Limites" }, { "dlgSLPPanel", "Novos Limites" }, { "dlgSLLLabelX", "Limite x: " }, { "dlgSLLLabelY", "Limite y: " }, { "dlgSLLLabelZ", "Limite z: " }, { "dlgSLBtnOk", "OK" }, { "dlgSLBtnCancel", "Cancelar" },

			// Warnings
			{ "discretizeWarning", "O modelo n\u00e3o cont\u00e9m uma face." + "\n"}, 
			{ "discretizeWarningTitle", "Modelo Inv\u00e1lido" }, 
			{ "discretizeWarningTitle2", "Modelo V\u00e1lido" }, 
			{ "intersectionWarning1", "O modelo possui \u00e1reas que se intersectam." + "\n"},
			{ "intersectionWarning2", "O modelo n\u00e3o possui \u00e1reas que se intersectam." + "\n" },
			{ "intersectionWarning3", "As faces dessa se\u00e7\u00e3o n\u00e3o possuem v\u00e9rtices em comum." + "\n"}, 
			{ "intersectionWarning4", "As faces dessa se\u00e7\u00e3o possuem v\u00e9rtices em comum." + "\n" },

	};

}

