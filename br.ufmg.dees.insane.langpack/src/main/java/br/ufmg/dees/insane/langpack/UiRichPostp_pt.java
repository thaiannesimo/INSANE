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
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.prostp<br>
 * Default (English) version.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 18/01/2008
 */
public class UiRichPostp_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      { "postProcessor", "Pós-processador" },

      // Menu File
      { "uiMenuFile", "Arquivo" },
      { "uiItemNew", "Novo" },
      { "uiItemOpen", "Abrir..." },
      { "uiItemSave", "Salvar..." },
      { "uiItemSave As", "Salvar como..." },
      { "uiItemClose", "Fechar" },
      { "uiItemExit", "Sair" },

      // Menu View
      { "uiMenuView", "Vista" },
      { "uiItemModelSelection", "Seleção de modelo" },
      { "uiItemDisplay", "Visualizar" },

      { "uiMenuZoom", "Aproximar" },
      { "uiItemWindow", "Aproximar com janela" },
      { "uiItemZoomIn", "Aproximar mais" },
      { "uiItemZoomOut", "Afastar" },
      { "uiItemZoomExtends", "Enquadrar nos extremos" },
      { "uiItemZoomAll", "Enquadrar nos limites" },
      { "uiItemLastZoom", "Última aproximação" },
      { "uiItemRedraw", "Redesenhar" },

      { "uiItemShowSelection", "Mostrar apenas os selecionados" },
      { "uiItemHideSelection", "Esconder os selecionados" },
      { "uiItemShowAll", "Mostrar todos" },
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
      { "uiMenuSettings", "Atribuir" },
      { "uiItemGenSettings", "Atribuições gerais" },
      { "uiItemLimitsSettings", "Área de desenho" },
      { "uiItemFaceSettings", "Atribuições de faces" },
      { "uiItemEdgeSettings", "Atribuições de arestas" },
      { "uiItemVertexSettings", "Atribuições de véertices" },
      { "uiItemScaleColorsSettings", "Atribuições da escala de cores" },

      // Menu View Results
      { "uiMenuResults", "Resultados" },
      { "uiMenuNodalResults", "Resultados nodais" },
      { "uiItemNodalContours", "Contornos de valores" },
      { "uiItemNodalEigenvalues", "Composição de autovalores" },
      { "uiItemNodalVector", "Composição de vetores" },

      { "uiMenuElementResults", "Resultados nos elementos" },
      { "uiItemElementContours", "Contornos de valores" },
      { "uiItemElementEigenvalues", "Composição de autovalores " },
      { "uiElementVector", "Composição de vetores" },
      { "uiItemDiscontinuous", "Resultados descontínuos" },

      { "uiItemGraph", "Adicionar gráfico" },
      { "uiItemMeshState", "Estado da malha" },
      { "uiItemInformation", "Informação" },

      // Menu Report
      { "uiMenuReport", "Relatório" },
      { "uiItemJPEG", "Imagem JPEG" },
      { "uiItemPNG", "Imagem PNG" },
      { "uiItemPS", "PostScript" },
      { "uiItemXML", "Arquivo XML" },
      { "uiItemListData", "Lista de dados" },

      // Menu Window
      { "uiMenuWindow", "Janela" },
      { "uiItemCascade", "Cascata" },
      { "uiItemTile", "Lado a lado" },

      // Interface Buttons
      // NorthToollBar

      // Setting file tool bar
      { "fileToolBarName", "Arquivo" },
      { "toolTipOpen", "Abrir" },
      { "toolTipSave", "Salvar" },
      { "toolTipSaveAs", "Salvar como" },
      { "toolTipModelselection", "Seleçã de modelos" },

      // Setting tool bar
      { "settingsToolBarName", "Atribuições" },
      { "toolTipGenSettings", "Atribuições gerais" },
      { "toolTipFaceSettings", "Atribuições de faces" },
      { "toolTipEdgesSettings", "Atribuições de arestas" },
      { "toolTipVertexSettings", "Atribuições de vértices" },
      { "toolTipScaleColorsSettings", "Atribuições de escala de cores" },
      { "toolTipLimitsSettings", "Atribuições da área de desenho" },

      // Setting resultsToolBar
      { "resultsToolBarName", "Resultados" },
      { "toolTipNodalResults", "Resultados nodais" },
      { "toolTipElementResults", "Resultados nos elementos" },
      { "toolTipMeshState", "Estado da Malha" },
      { "toolTipAddGraph", "Adicionar Gráfico" },
      { "toolTipInformation", "Informação" },

      // Setting stepModeBar tool bar
      { "stepModeToolBarName", "Passo" },
      { "toolTipPreviousStep", "Passo anterior" },
      { "toolTipCurrentStep", "Passo atual" },
      { "toolTipNextStep", "Proximo passo" },
      { "toolTipGoToStep", "Ir para o passo" },
      { "toolTipSetStep", "Atribuir passo" },
      { "toolTipStart", "Iniciar" },
      { "toolTipStop", "Parar" },

      // WestToolBar

      // Select Tool Bar
      { "selectToolBarName", "" },
      { "toolTipSelect", "Selecionar" },
      { "toolTipSelectNodes", "Selecionar apenas nós" },
      { "toolTipSelectElements", "Selecionar apenas elementos" },
      { "toolTipSelectDegenerations", "Selecionar apenas degenerações" },
      { "toolTipClearSelection", "Limpar seleção" },

      // Setting Show toolbar
      { "showToolBarName", "" },
      { "toolTipShowNodes", "Mostrar nós" },
      { "toolTipShowElements", "Mostrar elementos" },
      { "toolTipShowDegenerations", "Mostrar degenerações" },

      // EastToolBar

      // Zoom Tool Bar
      { "zoomToolBarName", "" },
      { "toolTipRedraw", "Redesenhar" },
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

      // AddGraphicDialog
      { "dlgAddGraphicTitle", "Adicionar gráfico" },
      { "dlgNodeLabel", "Indentificador do nó" },
      { "dlgXAxisValue", "Valor do eixo X" },
      { "dlgYAxisValue", "Valor do eixo Y" },
      { "dlgSequenceTitle", "Título da sequência" },
      { "dlgSequencesList", "Lista de sequências" },
      { "dlgCreateSequence", "Criar sequência" },
      { "dlgSequence", "Sequência" },
      { "dlgOnNodes", "Nós" },
      { "dlgOnDegeneration", "Degenerações" },
      { "dlgNew", "Novo" }, { "dlgAdd", "Adicionar" },
      { "dlgModify", "Modificar" },
      { "dlgDelete", "Apagar" },
      { "dlgViewSelection", "Ver seleção" },
      { "dlgClearSelection", "Limpar seleção" },
      { "dlgOK1", "OK" },
      { "dlgCancel1", "Cancelar" },
      { "dlgStep", "Passo" },

      { "dlgError1", "Selecionar uma sequência!" },
      { "dlgErrorMessage1", "Menssagem de Erro" },
      { "dlgError2", "O nó indicado não existe" },
      { "dlgErrorMessage2", "Menssagem de Erro" },
      { "dlgError3", "selecionar uma sequência" },
      { "dlgErrorMessage3", "Menssagem de Erro" },
      { "dlgError5", "Por favor, especifique um título para a sequência." },

      // ColorsPalette32ChooserDialog
      { "dlgColorsPalette32Title", "Seleção de paleta de cores" },
      { "dlgOK2", "    OK    " },
      { "dlgCancel2", "Cancelar" },
      { "dlgFull32PaletteCheckBox", "Paleta completa" },
      { "dlgRWB32PaletteCheckBox", "Paleta RWB" },
      { "dlgGray32PaletteCheckBox", "Paleta cinza" },

      // ColorsPalette8ChooserDialog
      { "dlgColorsPalette8Title", "Seleção de paleta de cores" },
      { "dlgOK3", "    OK    " },
      { "dlgCancel3", "Cancelar" },
      { "dlgFull8PaletteCheckBox", "Paleta completa" },
      { "dlgRWB8PaletteCheckBox", "Paleta RWB" },
      { "dlgGray8PaletteCheckBox", "Paleta cinza" },

      // ContoursDiscontinuousElementResults
      { "dlgDiscElementResultsTitle", "Seleção de contorno" },
      { "dlgOK4", "    OK    " },
      { "dlgCancel4", "Cancelar" },
      { "dlgDiscValueSelection", "Seleção de valor" },
      { "dlgDiscCopy", ">> Copiar >>" },
      { "dlgDiscPalette", "Paleta" }, { "dlgDiscView", "Ver" },
      { "dlgDiscMessage", "Você deve selecionar um valor!" },
      { "dlgDiscWarning", "Aviso" },
      { "dlgDiscOpenInNewWindow", "Abrir em uma nova janela" },
      { "dlgDiscValue", "Valor:" },
      { "dlgDiscPrecision", "Precisão:" },

      // ContoursElementResultsSelectionDialog
      { "dlgElementResultsTitle", "Seleção de contorno" },
      { "dlgOK5", "    OK    " },
      { "dlgCancel5", "Cancelar" },
      { "dlgElementResultsValueSelection", "Seleção de valor" },
      { "dlgElementResultsCopy", ">> Copiar >>" },
      { "dlgElementResultsPalette", "Paleta" },
      { "dlgElementResultsView", "Ver" },
      { "dlgElementResultsMessage", "Você deve selecionar um valor!" },
      { "dlgElementResultsGaussValues", "A partir dos valores de Gauss" },
      { "dlgElementResultsGaussNodalValues", "A partir dos valores nodais e Gauss" },
      { "dlgElementResultsNodalValues", "A partir dos valores nodais" },
      { "dlgElementResultsWarning", "Aviso" },
      { "dlgElementResultsOpenInNewWindow", "Abrir em uma nova janela" },
      { "dlgElementResultsValue", "Valor:" },
      { "dlgElementResultsPrecision", "Precisão:" },

      // ContoursNodalResultsSelectionDialog
      { "dlgNodalResultsTitle", "Seleção de contorno" },
      { "dlgOK6", "    OK    " },
      { "dlgCancel6", "Cancelar" },
      { "dlgNodalResultsValueSelection", "Seleção de valor" },
      { "dlgNodalResultsCopy", ">> Copiar >>" },
      { "dlgNodalResultsPalette", "Paleta" },
      { "dlgNodalResultsView", "Ver" },
      { "dlgNodalResultsMessage", "Você deve selecionar um valor!" },
      { "dlgNodalResultsNodalValues", "Você deve selecionar um valor!" },
      { "dlgNodalResultsWarning", "Aviso" },
      { "dlgNodalResultsOpenInNewWindow", "Abrir em uma nova janela" },
      { "dlgNodalResultsValue", "Valor:" },
      { "dlgNodalResultsPrecision", "Precisão:" },

      // LoadingDialog
      { "dlgLoadingFilesLoaded", "Arquivos carregados" },
      { "dlgLoadingTitle", "Carregando..." },

      // InformationDialog
      { "dlgInformationTitle", "Informação" },
      { "dlgInformationText",
          "\n************************************************************************"
              + " \n\n                                          Nada foi selecionado! \n\n"
              + "************************************************************************ \n\n"
              + "                             Para verificar alguma informação, \n"
              + "                                              selecione uma entidade!" },

      { "dlgInformationWarning", "Aviso!" },
      { "dlgInformationClose", "Fechar" },

      // MeshStateListDialog
      { "dlgMeshStateTitle", "Estado da Malha" },
      { "dlgOK7", "    OK    " },
      { "dlgCancel7", "Cancelar" },
      { "dlgMeshStateCopy", ">> Copiar >>" },
      { "dlgMeshStateScale", "Escalas" },
      { "dlgMeshStateView", "Ver" },
      { "dlgMeshStateLabelX", "      X:  " },
      { "dlgMeshStateLabelY", "      Y:  " },
      { "dlgMeshStateLabelZ", "      Z:  " },
      { "dlgMeshStateOpenInNewWindow", "Abrir em uma nova janela" },
      { "dlgMeshStateScaleSettings", "  Atribuição de escala: " },
      { "dlgMeshStateViewMS", "  Ver estado da malha: " },

      // MeshStateScaleDialog
      { "dlgMeshStateScaleTitle", "Escale do estado da malha" },
      { "dlgOK8", "    OK    " },
      { "dlgCancel8", "Cancelar" },
      { "dlgMeshStateScaleBorder", "Escala" },
      { "dlgMeshStateScaleXScale", " escala X:" },
      { "dlgMeshStateScaleYScale", " escala Y:" },
      { "dlgMeshStateScaleZScale", " escala Z:" },

      // ModelSelectionDialog
      { "dlgModelSelectionTitle", "Seleção de modelos" },
      { "dlgModelSelectionBorder", "Lista de seleção" },
      { "dlgModelSelectionView", "Ver" },
      { "dlgModelSelectionClose", "Fechar" },
      { "dlgModelSelectionDelete", "Apagar" },
      { "dlgError4", "Você deve selecionar um modelo!" },
      { "dlgErrorMessage4", "Menssagem de erro" },

      // TranslationDialog
      { "dlgTranslationTitle", "Mover" },
      { "dlgTranslationUp", "Acima" },
      { "dlgTranslationDown", "Abaixo" },
      { "dlgTranslationLeft", "Esquerda" },
      { "dlgTranslationRight", "Direita" },
      { "dlgTranslationRestore", "Restaurar" },
      { "dlgTranslationClose", "Fechar" },
      { "dlgTranslationSetTranslation", "Atribuir translação:" },
      { "dlgTranslationSetScale", "Atribuir escala" },

      // VerticesSettingsDialog
      { "dlgVerticesSettingsTitle", "Configuração de vértices" },
      { "dlgVerticesSettingsBorder1", "Atribuições da fonte" },
      { "dlgVerticesSettingsFont", "Fonte" },
      { "dlgVerticesSettingsSize", "Tamanho" },
      { "dlgVerticesSettingsPlain", "Normal" },
      { "dlgVerticesSettingsItalic", "Itálico" },
      { "dlgVerticesSettingsBold", "Negrito" },
      { "dlgVerticesSettingsLabelOn", "ID. ligar" },
      { "dlgVerticesSettingsLabel Off", "ID. desligar" },
      { "dlgVerticesSettingsCoordsOn", "Coords. ligar" },
      { "dlgVerticesSettingsCoordsOff", "Coords. desligar" },
      { "dlgVerticesSettingsChoose", "Escolher" },
      { "dlgVerticesSettingsLabelColor", "Cor do ID." },
      { "dlgVerticesSettingsBorder2", "Atribuição dos vértices" },
      { "dlgVerticesSettingsMarkSize", "Tamanho da marca" },
      { "dlgVerticesSettingsVerticesColor", "Cor do vértice" },
      { "dlgVerticesSettingsBorder3", "Atribuição do estado" },
      { "dlgVerticesSettingsVerticesStateColor", "Cor do vértice" },
      { "dlgVerticesSettingsModifyAll", "Modificar todas as janelas" },
      { "dlgVerticesSettingsModifySelected", "Modificar janela selecionada" },
      { "dlgVerticesSettingsView", "Ver" },
      { "dlgOK9", "OK" },
      { "dlgCancel9", "Cancelar" },

      // DisplayDialog
      { "dlgDisplayTitle", "Exibir - " },
      { "dlgDisplayBorder", "Atribuir exibição" },
      { "dlgDisplayMesh", "Malha" },
      { "dlgDisplayMeshOnOff", "Malha ligado/desligado" },
      { "dlgDisplayMeshStateOnOff", "Estado da malha ligado/desligado" },
      { "dlgDisplayNodesDegenerationBorder", "Nós e degenerações" },
      { "dlgDisplayNodesOnOff", "Nós ligado/desligado" },
      { "dlgDisplayNodeLabelsOnOff", "ID. dos nós ligado/desligado" },
      { "dlgDisplayNodeCoordsOnOff", "Coords. dos nós ligado/desligado" },
      { "dlgDisplayNodesStateOnOff", "Estado ligado/desligado" },
      { "dlgDisplayGaussMarksOnOff", "Marcas de Gauss ligado/desligado" },
      { "dlgDisplayElementsBorder", "Elementos" },
      { "dlgDisplayElementLabelsOnOff", "Id. dos elementos ligado/desligado" },
      { "dlgDisplayFillOnOff", "Preenchimento ligado/desligado" },
      { "dlgDisplayElementStateOnOff", "Estado ligado/desligado" },
      { "dlgDisplayResultsBorder", "Resultados" },
      { "dlgDisplayMeshContoursOnOff", "Contornos na malha ligado/desligado" },
      { "dlgDisplayMeshStateContoursOnOff", "Contornos no estado da malha ligado/desligado" },
      { "dlgDisplayDiscontinuosContoursOnOff", "Descontínuos ligado/desligado" },
      { "dlgDisplayScaleOnOff", "Escala ligado/desligado" },
      { "dlgDisplayDiagramsOnOff", "Diagramas ligado/desligado" },
      { "dlgDisplayAttributesBorder", "Atributos" },
      { "dlgDisplayNodalLoadsOnOff", "Cargas nodais ligado/desligado" },
      { "dlgDisplayElementLoadsOnOff", "Cargas nos elementos ligado/desligado" },
      { "dlgDisplayRestraintsOnOff", "Restrições ligado/desligado" },
      { "dlgDisplayRestraintsStateOnOff", "Restrições no estado da malha ligado/desligado" },
      { "dlgDisplayView", "Ver" },

      // EdgesSttingsDialog
      { "dlgEdgesSettingsTitle", "Configuração de arestas - " },
      { "dlgEdgesSettingsLabelBorder", "Atribuição de ID." },
      { "dlgEdgesSettingsSize", "Tamanho" },
      { "dlgEdgesSettingsFont", "Fonte" },
      { "dlgEdgesSettingsStylePlain", "Normal" },
      { "dlgEdgesSettingsStyleItalic", "Itálico" },
      { "dlgEdgesSettingsStyleBold", "Negrito" },
      { "dlgEdgesSettingsLabelOn", "ID. ligado" },
      { "dlgEdgesSettingsLabelOff", "ID. desligado" },
      { "dlgEdgesSettingsChoose", "Escolher" },
      { "dlgEdgesSettingsLabelColor", "Cor de ID." },
      { "dlgEdgesSettingsEdgesBorder", "Atribuição de arestas" },
      { "dlgEdgesSettingsEdgesColor", "Cor" },
      { "dlgEdgesSettingsLineWidth", "Espessura" },
      { "dlgEdgesSettingsEdgesStateBorder", "Estado das arestas" },
      { "dlgEdgesSettingsStateColor", "Cor" },
      { "dlgEdgesSettingsStateWidth", "Espessura" },
      { "dlgEdgesSettingsModifyAll", "Modificar todas as janelas" },
      { "dlgEdgesSettingsModifySelected", "Modificar janela selecionada" },
      { "dlgEdgesSettingsOK", "OK" },
      { "dlgEdgesSettingsCancel", "Cancelar" },
      { "dlgEdgesSettingsView", "Ver" },
      { "dlgEdgesSettingsChooseLabelColor", "Escolher cor" },

      // FaceSettingsDialog
      { "dlgFaceSettingsTitle", "Configuração de faces - " },
      { "dlgFaceSettingsLabelBorder", "Atribuição de ID." },
      { "dlgFaceSettingsFont", "Fonte" },
      { "dlgFaceSettingsSize", "Tamanho" },
      { "dlgFaceSettingsStylePlain", "Normal" },
      { "dlgFaceSettingsStyleItalic", "Itálico" },
      { "dlgFaceSettingsStyleBold", "Negrito" },
      { "dlgFaceSettingsLabelOn", "ID. ligado" },
      { "dlgFaceSettingsLabelOff", "ID. desligado" },
      { "dlgFaceSettingsChoose", "Escolher" },
      { "dlgFaceSettingsLabelColor", "Cor do ID." },
      { "dlgFaceSettingsFaceBorder", "Atribuição de faces" },
      { "dlgFaceSettingsFillType", "Preenchimento" },
      { "dlgFaceSettingsIntensity", "Intensidade" },
      { "dlgFaceSettingsFaceColor", "Cor da face" },
      { "dlgFaceSettingsStateBorder", "Estado das faces" },
      { "dlgFaceSettingsStateColor", "Cor do estado" },
      { "dlgFaceSettingsView", "Ver" },
      { "dlgFaceSettingsCancel", "Cancelar" },
      { "dlgFaceSettingsOK", "OK" },
      { "dlgFaceSettingsModifyAll", "Modificar todas as janelas" },
      { "dlgFaceSettingsModifySelected", "Modificar janelas selecionadas" },
      { "dlgFaceSettingsChooseLabelColor", "Escolher cor" },

      // Import Setting Dialog
      { "dlgImportSettingsTitle", "Atributos de importação" },
      { "dlgImportSettingsCancel", "Cancelar" },
      { "dlgImportSettingsOK", "OK" },
      { "dlgImportSettingsBorder", "Configurações" },
      { "dlgImportSettingsIV", "Variáveis internas" },
      { "dlgImportSettingsIDV", "Variáveis internas duais" },
      { "dlgImportSettingsEIV", "Variáveis internas extrapoladas" },
      { "dlgImportSettingsEIDV", "Variáveis internas extrapoladas duais" }

  }; // END OF LOCALIZED KEY/VALUE PAIRS
}
