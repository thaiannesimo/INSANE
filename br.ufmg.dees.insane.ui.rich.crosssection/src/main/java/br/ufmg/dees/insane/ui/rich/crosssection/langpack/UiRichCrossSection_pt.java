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

package br.ufmg.dees.insane.ui.rich.crosssection.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.crossSection<br>
 * Default (English) version.
 * 
 * @author Debora Cordeiro
 * @since November 2008
 */
public class UiRichCrossSection_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here
      { "INSANECrossSectionTitle", "INSANE seção transversal " },
      { "INSANEDiscreteCrossSectionTitle", "INSANE seção transversal discretizada " },

      // Interface Buttons

      // Menu File
      { "uiMenuFile", "Arquivo" },
      { "uiItemNew", "Novo" },
      { "uiItemOpen", "Abrir" },
      { "uiItemSave", "Salvar" },
      { "uiItemSaveAs", "Salvar como" },
      { "uiItemClose", "Fechar" },
      { "uiItemExit", "Sair" },

      // Menus
      // Menu Draw
      { "menuDraw", "Desenhar" },
      { "textDrawRectangleM", "Desenhar retângulo" },
      { "textDrawPolygonM", "Desenhar polígono" },
      { "textDrawCircleM", "Desenhar círculo" },
      { "textDrawUniversalBeamM", "Desenhar perfil I" },
      { "textDrawTBeamM", "Desenhar perfil T " },
      { "textDrawLBeamM", "Desenhar perfil L " }, { "textDrawCBeamM", "Desenhar perfil C " },
      { "textDrawPolygonMCommandM", "Desenhar polígono" },
      { "textDrawCircleMCommandM", "Desenhar círculo" },
      { "textDrawRectangleMCommandM", "Desenhar retângulo" },
      { "textBtnVertexM", "Desenhar vértice" },
      { "textBtnEdgeM", "Desenhar aresta" },
      { "textBtnMultilineM", "Desenhar arestas" },
      { "textBtnQuadCurveM", "Desenhar curva quadrática" },
      { "textBtnCubicCurveM", "Desenhar curva cúbica" },
      { "textBtnArcM", "Desenhar arco" },
      { "textBtnMakeCrossSectionM", "Desenhar face" },

      // Menu Cross Section
      { "menuCrossSection", "Seção tranversal" },
      { "textSetLimitsM", "Definir limites" },
      { "textFitLimitsM", "Enquadrar limites" },
      { "textDiscretizeCrossSectionM", "Discretizar" },
      { "textCrossSectionpropertiesM", "Propiedades" },
      { "textChangeColorM", "Configurar cor" },
      { "textCreateMaterial", "Criar material" },
      { "textVerifyCS", "Verificar modelo" },
      { "textExport", "Exportar modelo" },

      // Menu Discrete Cross Section
      { "menuDiscreteCrossSection", "Seção tranversal discretizada" },
      { "textDiscreteCrossSectionPropertiesM", "Propriedades" },
      { "textChooseCrossSectionMaterialsM", "Escolher material" },

      // Menu View
      { "uiMenuView", "Vista" },
      { "uiItemModelSelection", "Seleção de modelo" },
      { "uiItemDisplay", "Visualizar" },

      { "uiMenuZoom", "Aproximar" },
      { "uiItemWindow", "Aproximar com janela" },
      { "uiItemZoomIn", "Aproximar" },
      { "uiItemZoomOut", "Afastar" },
      { "uiItemZoomExtends", "Enquadrar nos extremos" },
      { "uiItemZoomAll", "Enquadrar nos limites" },
      { "uiItemLastZoom", "Última aproximação" },
      { "uiItemRedraw", "Redesenhar" },

      { "uiItemProjectionXY", "Projeção no plano XY" },
      { "uiItemProjectionYZ", "Projeção no plano YZ" },
      { "uiItemProjectionXZ", "Projeção no plano XZ" },
      { "uiItemPerspectiveSE", "Perspectiva SE" },
      { "uiItemPerspectiveSW", "Perspectiva SW" },
      { "uiItemPerspective", "Perspectiva" },
      { "uiItemRotationX", "Rotação no eixo X" },
      { "uiItemRotationY", "Rotação no eixo Y" },
      { "uiItemRotationZ", "Rotação no eixoZ" },

      { "uiItemMove", "Mover" },
      { "uiItemGlobalAxis", "Visualizar eixos globais" },
      { "uiItemLocalAxis", "Visualizar eixos locais" },

      // Menu Settings
      { "uiMenuSettings", "Configurar" },
      { "uiItemGenSettings", "Configurações gerais" },
      { "uiItemLimitsSettings", "Configurar limites" },
      { "uiItemFaceSettings", "Configurações de faces" },
      { "uiItemEdgeSettings", "Configurações de arestas" },
      { "uiItemVertexSettings", "Configurações de vértices" },
      { "uiItemColorsSettings", "Configurações de cores" },
      { "lockZ", "Fixar coordenada Z" },

      // Tool bars
      // NorthToollBar

      // file tool bar
      { "toolTipOpen", "Abrir" },
      { "toolTipSave", "Salvar" },
      { "toolTipSaveAs", "Salvar como" },
      { "toolTipModelselection", "Selecionar modelo" },

      // Setting file tool bar
      { "fileToolBarName", "Arquivo" },
      { "toolTipOpen", "Abrir" },
      { "toolTipSave", "Salvar" },
      { "toolTipSaveAs", "Salvar como" },
      { "toolTipModelselection", "Seleção de modelos" },

      // Setting tool bar
      { "settingsToolBarName", "Atribuições" },
      { "toolTipGenSettings", "Atribuições gerais" },
      { "toolTipFaceSettings", "Atribuições de faces" },
      { "toolTipEdgesSettings", "Atribuições de arestas" },
      { "toolTipVertexSettings", "Atribuições de vértices" },
      { "toolTipScaleColorsSettings", "Atribuições de escala de cores" },
      { "toolTipLimitsSettings", "Configurar limites" },

      // North tool bar
      { "toolTipSetLimits", "Definir limites" },
      { "toolTipFitLimits", "Enquadrar limites" },
      { "toolTipCrossSectionproperties", "Propriedades" },
      { "toolTipDiscretizeCrossSection", "Discretizar" },
      { "toolTipChangeColor", "Mudar cor" },
      { "toolTipChooseFacesMaterial", "Escolher material" },
      { "tooltipVerifyCS", "Verificar se o modelo é válido" },

      // draw Tool Bar
      { "toolTipDrawRectangle", "Desenhar retângulo" },
      { "toolTipDrawPolygon", "Desenhar polígono" },
      { "toolTipDrawCircle", "Desenhar círculo" },
      { "toolTipDrawUniversalBeam", "Desenhar perfil I" },
      { "toolTipDrawTBeam", "Desenhar perfil T " },
      { "toolTipDrawLBeam", "Desenhar perfil L " },
      { "toolTipDrawCBeam", "Desenhar perfil C " },
      { "toolTipDrawPolygonMCommand", "Desenhar polígono" },
      { "toolTipDrawCircleMCommand", "Desenhar círculo" },
      { "toolTipDrawRectangleMCommand", "Desenhar retângulo" },
      { "toolTipBtnVertex", "Desenhar vértice" },
      { "toolTipBtnEdge", "Desenhar aresta" },
      { "toolTipBtnMultiline", "Desenhar arestas" },
      { "toolTipBtnQuadCurve", "Desenhar curva quadrática" },
      { "toolTipBtnCubicCurve", "Desenhar curva cúbica" },
      { "toolTipBtnArc", "Desenhar arco" },
      { "toolTipBtnMakeCrossSection", "Desenhar face" },
      { "makeHole", "Desenhar buraco" },
      { "makeCircularHole", "Desenhar buraco circular" },
      { "makeRectangularHole", "Desenhar buraco retangular" },
      { "removeHole", "Remover buraco" },

      // North tool bar (DiscreteCrossSectionInterface)
      { "toolTipDiscreteCrossSectionproperties", "Propriedades" },
      { "toolTipChooseCrossSectionMaterials", "Escolher material" },
      { "toolTipShowMaterialInfo", "Mostrar informações dos materiais" },
      { "toolTipShowMaterialPointsLabel", "Mostrar nome dos pontos materiais" },

      // WestToolBar

      // Select Tool Bar /menuSelect
      { "selectToolBarName", "Selecionar" },
      { "toolTipSelect", "Selecionar" },
      { "toolTipSelectWindow", "Selecionar por janela" },
      { "toolTipSelectVertex", "Selecionar apenas vértices" },
      { "toolTipSelectEdge", "Selecionar apenas arestas" },
      { "toolTipSelectFace", "Selecionar apenas faces" },
      { "toolTipAllVerticesSelect", "Selecionar vértices" },
      { "toolTipAllEdgesSelect", "Selecionar arestas" },
      { "toolTipAllFacesSelect", "Selecionar faces" },
      { "toolTipSelectAll", "Selecionar tudo" },
      { "toolTipClearSelection", "Limpar seleção" },
      { "toolTipDelete", "Apagar" },

      // Show toolbar/ menuShowHide
      { "showToolBarName", "" },
      { "menuShowHideName", "Mostrar / esconder" },
      { "toolTipShowVertices", "Mostrar vértices" },
      { "toolTipShowEdges", "Mostrar arestas" },
      { "toolTipShowFaces", "Mostrar faces" },
      { "toolTipShowVerticesCoords", "Mostrar coordenadas dos vértices" },
      { "toolTipShowVerticesLabel", "Mostrar nome dos vértices" },
      { "toolTipShowEdgesLabel", "Mostrar nome das arestas" },
      { "toolTipShowFacesLabel", "Mostrar nome das faces" },
      { "toolTipShowSelection", "Mostrar seleção" },
      { "toolTipHideSelection", "Esconder seleção" },
      { "toolTipShowAll", "Mostrar todos" },
      { "toolTipShowDefaut", "Mostrar default" },
      { "toolTipShowMatPointsCoords", "Mostrar coordenadas dos pontos materiais" },
      { "toolTipShowMatPointsLabel", "Mostrar nomes dos pontos materiais" },

      // EastToolBar

      // Zoom Tool Bar
      { "zoomToolBarName", "" }, { "toolTipRedraw", "Redesenhar" },
      { "toolTipZoomWindow", "Aproximar com janela" },
      { "toolTipZoomIn", "Aproximar mais" },
      { "toolTipZoomOut", "Afastar" },
      { "toolTipZoomAll", "Enquadrar nos limites" },
      { "toolTipFit", "Enquadrar nos extremos" },
      { "toolTipZoomPrevious", "Última aproximação" },

      // Setting the PlanBar
      { "viewToolBarName", "" },
      { "toolTipXYPlane", "Projeção no plano XY" },
      { "toolTipXZPlane", "Projeção no plano XZ" },
      { "toolTipYZPlane", "Projeção no plano YZ" },
      { "toolTipPerspectiveSE", "Perspective SE" },
      { "toolTipPerspectiveSW", "Perspectiva SW" },
      { "toolTipPerspective", "Perspectiva" },
      { "toolTipRotationX", "Rotação no eixo X" },
      { "toolTipRotationY", "Rotação no eixo Y" },
      { "toolTipRotationZ", "Rotação no eixo Z" },
      { "angleJLabel", "Ângulo:" },
      { "toolTipAngleStep", "Incremento do ângulo" },

      // Setting tool bar

      { "mouseToolBar", "" },
      { "toolTipScale", "Escala" },
      { "toolTipSpin", "Girar" },
      { "toolTipRotate", "Rotacionar" },
      { "toolTipMove", "Mover" },

      // Dialogs
      // ChangeColorDialog
      { "dlgCCTitle", "Definições de cor" },
      { "dlgCCPanel", "Elementos" },
      { "dlgCCLabelLine", "Linha" },
      { "dlgCCLabelBody", "Corpo" },

      // ChooseFacesMaterialDialog
      { "dlgCFMTitle", "Escolher Material" },
      { "dlgCFMPFaces", "Faces" },
      { "dlgCFMBtnSelect", "Selecionar" },
      { "dlgCFMPMaterials", "Materiais" },
      { "dlgCFMBtnApply", "Aplicar" },
      { "dlgCFMBtnOk", "OK" },
      { "dlgCFMBtnCancel", "Cancelar" },
      { "dlgCFMBtbCreateMaterial", "Novo" },
      { "dlgCFMBtbColor", "Cor" },

      // ChooseCrossSectionMaterialDialog
      { "dlgCCSMTitle", "Escolher material" },
      { "dlgCCSMPPoints", "Pontos" },
      { "dlgCCSMBtnSelect", "Selecionar" },
      { "dlgCCSMPMaterials", "Materiais" },
      { "dlgCCSMBPP", "Escolher pontos" },
      { "dlgCCSMBtnApply", "Aplicar" },
      { "dlgCCSMBtnOk", "OK" },
      { "dlgCCSMBtnCancel", "Cancelar" },
      { "dlgCSPCentroid", "Centroide: " },
      { "dlgCSPCentroidals", "II) centroidais" },
      { "dlgCSPInertia", "Momentos de inércia em relação aos eixos:" },

      // CrossSectionPropertiesDialog
      { "dlgCSPTitle", "Propriedades" },
      { "dlgCSPPPanelArea", "Área" },
      { "dlgCSPPPanelInertia", "Momentos de inércia" },
      { "dlgCSPPPanelFormFactors", "Fatores de forma" },
      { "dlgCSPLLabelArea", "Área: " },
      { "dlgCSPBtnOk", "OK" },
      { "dlgShowMatInfoTitle", "Informações" },
      { "dlgShowMatInfo", "Pontos com o material:" },
      { "dlgShowMatInfoSee", "Ver info" },

      // DiscreteCrossSectionPropertiesDialog
      { "dlgDCSPTitle", "Propriedades" },
      { "dlgDCSPPPanelArea", "Área" },
      { "dlgDCSPPPanelInertia", "Momentos de inércia" },
      { "dlgDCSPPPanelFormFactors", "Fatores de forma" },
      { "dlgDCSPLLabelArea", "Área: " },
      { "dlgDCSPBtnOk", "OK" },

      // DiscretizeCrossSectionDialog
      { "dlgDCSTitle", "Discretizar seção" },
      { "dlgDCSPPanel", "Número de divisões" },
      { "dlgDCSLLabelX", "Divisões do eixo x: " },
      { "dlgDCSLLabelY", "Divisões do eixo y: " },
      { "dlgDCSLLabelZ", "Divisões do eixo z: " },
      { "dlgDCSMBtnOk", "OK" }, { "dlgDCSBtnCancel", "Cancelar" },

      // DrawCBeamDialog
      { "dlgDCBTitle", "Desenhar perfil C " },
      { "dlgDCBPPanel1", "Espessura" },
      { "dlgDCBPPanel2", "Comprimento" },
      { "dlgDCBLLabelFlangeThickness", "Mesa" },
      { "dlgDCBLLabelWebThickness", "Alma" },
      { "dlgDCBLLabelFlangeLength", "Mesa" },
      { "dlgDCBLLabelWebLength", "Alma" },
      { "dlgDCBBtnOk", "OK" },
      { "dlgDCBBtnCancel", "Cancelar" },

      // DrawCircleDialog
      { "dlgDCTitle", "Desenhar círculo" },
      { "dlgDCPPanel1", "Ponto central" },
      { "dlgDCLLabelRay", "Raio" },
      { "dlgDCBtnOk", "OK" },
      { "dlgDCBtnCancel", "Cancelar" },

      // DrawLBeamDialog
      { "dlgDLBTitle", "Desenhar perfil L " },
      { "dlgDLBPPanel1", "Espessura" },
      { "dlgDLBPPanel2", "Comprimento" },
      { "dlgDLBLLabelFlangeThickness", "Mesa" },
      { "dlgDLBLLabelWebThickness", "Alma" },
      { "dlgDLBLLabelFlangeLength", "Mesa" },
      { "dlgDLBLLabelWebLength", "Alma" },
      { "dlgDLBBtnOk", "OK" },
      { "dlgDLBBtnCancel", "Cancelar" },

      // DrawPolygonDialog
      { "dlgDPTitle", "Desenhar polígono" },
      { "dlgDPPPanel", "Coordenadas do ponto:" },
      { "dlgDPBtnAddPoint", "Adicionar Ponto" },
      { "dlgDPBtnOk", "OK" },
      { "dlgDPBtnCancel", "Cancelar" },

      // DrawRetangleDialog
      { "dlgDRTitle", "Desenhar retângulo" },
      { "dlgDRLLabelBase", "Base: " },
      { "dlgDRLLabelHeight", "Altura: " },
      { "dlgDRBtnOk", "OK" },
      { "dlgDRBtnCancel", "Cancelar" },

      // DrawTBeamDialog
      { "dlgDTBTitle", "Desenhar perfil T " },
      { "dlgDTBPPanel1", "Espessura" },
      { "dlgDTBPPanel2", "Comprimento" },
      { "dlgDTBLLabelFlangeThickness", "Mesa" },
      { "dlgDTBLLabelWebThickness", "Alma" },
      { "dlgDTBLLabelFlangeLength", "Mesa" },
      { "dlgDTBLLabelWebLength", "Alma" },
      { "dlgDTBBtnOk", "OK" },
      { "dlgDTBBtnCancel", "Cancelar" },

      // DrawUniversalBeamDialog
      { "dlgDUBTitle", "Desenhar perfil I " },
      { "dlgDUBPPanel1", "Espessura" },
      { "dlgDUBPPanel2", "Comprimento" },
      { "dlgDUBLLabelFlangeThickness", "Mesa" },
      { "dlgDUBLLabelWebThickness", "Alma" },
      { "dlgDUBLLabelFlangeLength", "Mesa" },
      { "dlgDUBLLabelWebLength", "Alma" },
      { "dlgDUBBtnOk", "OK" },
      { "dlgDUBBtnCancel", "Cancelar" },

      // SetLimitsDialog
      { "dlgSLTitle", "Configurar limites" },
      { "dlgSLPPanel", "Novos limites" },
      { "dlgSLLLabelX", "Limite x: " },
      { "dlgSLLLabelY", "Limite y: " },
      { "dlgSLLLabelZ", "Limite z: " },
      { "dlgSLBtnOk", "OK" },
      { "dlgSLBtnCancel", "Cancelar" },

      // Warnings
      { "discretizeWarning", "O modelo não contém uma face." + "\n" },
      { "discretizeWarningTitle", "Modelo inválido" },
      { "discretizeWarningTitle2", "Modelo válido" },
      { "intersectionWarning1", "O modelo possui áreas que se intersectam." + "\n" },
      { "intersectionWarning2", "O modelo não possui áreas que se intersectam." + "\n" },
      { "intersectionWarning3", "As faces dessa seção não possuem vértices em comum." + "\n" },
      { "intersectionWarning4", "As faces dessa seção possuem vértices em comum." + "\n" },

  };

}
