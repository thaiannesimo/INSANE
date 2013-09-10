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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.prostp<br>
 * Default (english) version.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since 18/01/2008
 */
public class UiRichPostp_pt extends ListResourceBundle {
	
	/** {@inheritDoc} */
	protected Object[][] getContents() {
		return CONTENTS;
	}
	
	static final Object[][] CONTENTS = {
		
		// Insert key/value pairs here
		
		{"postProcessor", "P\u00f3s-Processador"},
		
		//Menu File
		{"uiMenuFile", "File"},
		{"uiItemNew", "New"},
		{"uiItemOpen", "Open..."},
		{"uiItemSave", "Save..."},
		{"uiItemSave As", "Save As..."},
		{"uiItemClose", "Close"},
		{"uiItemExit", "Exit"},
		
		// Menu View
		{"uiMenuView", "Vista"},
		{"uiItemModelSelection", "Sele\u00e7\u00e3o de Modelo"},
		{"uiItemDisplay", "Visualizar"},
       
        {"uiMenuZoom", "Aproximar"},
        {"uiItemWindow", "Aproximar com janela"},
        {"uiItemZoomIn", "Aproximar mais"},
        {"uiItemZoomOut", "Afastar"},
        {"uiItemZoomExtends", "Enquadrar nos extremos"},
        {"uiItemZoomAll", "Enquadrar nos limites"},
        {"uiItemLastZoom", "\u00daltima aproxima\u00e7\u00e3o"},
        {"uiItemRedraw", "Redesenhar"},
        
        {"uiItemShowSelection", "Mostrar apenas os selecionados"},
        {"uiItemHideSelection", "Esconder os selecionados"},
        {"uiItemShowAll", "Mostrar todos"},
        {"uiItemProjectionXY", "Proje\u00e7\u00e3o no plano XY"},
        {"uiItemProjectionYZ", "Proje\u00e7\u00e3o no plano YZ"},
        {"uiItemProjectionXZ", "Proje\u00e7\u00e3o no plano XZ"},
        {"uiItemPerspectiveSE", "Perspectiva SE"},
        {"uiItemPerspectiveSW", "Perspectiva SW"},
        {"uiItemPerspective", "Perspectiva"},
        {"uiItemRotationX", "Rota\u00e7\u00e3o no eixo X"},
        {"uiItemRotationY", "Rota\u00e7\u00e3o no eixo Y"},
        {"uiItemRotationZ", "Rota\u00e7\u00e3o no eixoZ"},
        
        {"uiItemMove", "Mover"},
        {"uiItemGlobalAxis", "Visualizar Eixos Globais"},
        {"uiItemLocalAxis", "Visualizar Eixos Locais"},

		// Menu Settings
		{"uiMenuSettings", "Atribuir"},
		{"uiItemGenSettings", "Atribui\u00e7\u00f5es Gerais"},
		{"uiItemLimitsSettings", "Area de desenho"},
		{"uiItemFaceSettings", "Atribui\u00e7\u00f5es de Faces"},
		{"uiItemEdgeSettings", "Atribui\u00e7\u00f5es de Arestas"},
		{"uiItemVertexSettings", "Atribui\u00e7\u00f5es de Vertices"},
		{"uiItemScaleColorsSettings", "Atribui\u00e7\u00f5es da Escala de Cores"},
		

		// Menu View Results
		{"uiMenuResults", "Resultados"},
		{"uiMenuNodalResults", "Resultados Nodais"},
		{"uiItemNodalContours", "Contornos de valores"},
		{"uiItemNodalEigenvalues", "Composi\u00e7\u00e3o de Autovalores"},
		{"uiItemNodalVector", "Composi\u00e7\u00e3o de Vetores"},
		
		{"uiMenuElementResults", "Resultados nos Elementos"},
		{"uiItemElementContours", "Contornos de Valores"},
		{"uiItemElementEigenvalues", "Composi\u00e7\u00e3o de Autovalores "},
		{"uiElementVector", "Composi\u00e7\u00e3o de Vetores"},
		{"uiItemDiscontinuous", "Resultados Descont\u00ednos"},
		
		{"uiItemGraph", "Adicionar Gr\u00e1fico"},
		{"uiItemMeshState", "Estado da Malha"},
		{"uiItemInformation", "Informa\u00e7\u00e3o"},

		// Menu Report
		{"uiMenuReport", "Relat\u00f3rio"},
		{"uiItemJPEG", "Imagem JPEG"},
		{"uiItemPNG", "Imagem PNG"},
		{"uiItemPS", "PostScript"},
		{"uiItemXML", "Arquivo XML"},
		{"uiItemListData", "Lista de Dados"},
		
		// Menu Window
		{"uiMenuWindow", "Janela"},
		{"uiItemCascade", "Cascata"},
		{"uiItemTile", "Lado a lado"},
		
		  //Interface Buttons
		//NorthToollBar

		// Setting file tool bar
		{"fileToolBarName", "Arquivo"},
		{"toolTipOpen", "Abrir"},
		{"toolTipSave", "Salvar"},
		{"toolTipSaveAs", "Salvar como"},
		{"toolTipModelselection", "Sele\u00e7\u00e3o de Modelos"},
		
		// Setting tool bar
		{"settingsToolBarName", "Atribui\u00e7\u00f5es"},
		{"toolTipGenSettings", "Atribui\u00e7\u00f5es gerais"},
		{"toolTipFaceSettings", "Atribui\u00e7\u00f5es de faces"},
		{"toolTipEdgesSettings", "Atribui\u00e7\u00f5es de arestas"},
		{"toolTipVertexSettings", "Atribui\u00e7\u00f5es de vertices"},
		{"toolTipScaleColorsSettings", "Atribui\u00e7\u00f5es de escala de cores"},
		{"toolTipLimitsSettings", "Atribui\u00e7\u00f5es da \u00e1rea de desenho"},
		
		//Setting resultsToolBar
		{"resultsToolBarName", "Resultados"},
		{"toolTipNodalResults", "Resultados Nodais"},
		{"toolTipElementResults", "Resultados nos Elementos"},
		{"toolTipMeshState", "Estado da Malha"},
		{"toolTipAddGraph", "Adicionar Gr\u00e1fico"},
		{"toolTipInformation", "Informa\u00e7\u00e3o"},

		// Setting stepModeBar tool bar
		{"stepModeToolBarName", "Passo"},
		{"toolTipPreviousStep", "Passo anterior"},
		{"toolTipCurrentStep", "Passo atual"},
		{"toolTipNextStep", "Proximo Passo"},
		{"toolTipGoToStep", "Ir para o passo"},
		{"toolTipSetStep", "Atribuir passo"},
		{"toolTipStart", "Iniciar"},
		{"toolTipStop", "Parar"},
		

        //WestToolBar
		
		//Select Tool Bar
		{"selectToolBarName", ""},
		{"toolTipSelect", "Selecionar"},
		{"toolTipSelectNodes", "Selecionar apenas n\u00f3s"},
		{"toolTipSelectElements", "Selecionar apenas elementos"},
		{"toolTipSelectDegenerations", "Selecionar apenas degenera\u00e7\u00f5es"},
		{"toolTipClearSelection", "Limpar Sele\u00e7\u00e3o"},

		//Setting Show toolbar
		{"showToolBarName", ""},
		{"toolTipShowNodes", "Mostrar n\u00f3s"},
		{"toolTipShowElements", "Mostrar elementos"},
		{"toolTipShowDegenerations", "Mostrar degenera\u00e7\u00f5es"},
		
		//EastToolBar
		
		//Zoom Tool Bar
		{"zoomToolBarName", ""},
		{"toolTipRedraw", "Redesenhar"},
		{"toolTipZoomWindow", "Aproximar com janela"},
		{"toolTipZoomIn", "Aproximar mais"},
		{"toolTipZoomOut", "Afastar"},
		{"toolTipZoomAll", "Enquadrar nos limites"},
		{"toolTipFit", "Enquadrar nos extremos"},
		{"toolTipZoomPrevious", "\u00daltima aproxima\u00e7\u00e3o"},

		// Setting the PlanBar
		{"viewToolBarName", ""},
		{"toolTipXYPlane", "Proje\u00e7\u00e3o no plano XY"},
		{"toolTipXZPlane", "Proje\u00e7\u00e3o no plano XZ"},
		{"toolTipYZPlane", "Proje\u00e7\u00e3o no plano YZ"},
		{"toolTipPerspectiveSE", "Perspective SE"},
		{"toolTipPerspectiveSW", "Perspectiva SW"},
		{"toolTipPerspective", "Perspectiva"},
		{"toolTipRotationX", "Rota\u00e7\u00e3o no eixo X"},
		{"toolTipRotationY", "Rota\u00e7\u00e3o no eixo Y"},
		{"toolTipRotationZ", "Rota\u00e7\u00e3o no eixo Z"},
		{"angleJLabel", "Angulo:"},
		{"toolTipAngleStep", "Incremento do angulo"},

		// Setting tool bar
		
		{"mouseToolBar", ""},
		{"toolTipScale", "Escala"},
		{"toolTipSpin", "Girar"},
		{"toolTipRotate", "Rotacionar"},
		{"toolTipMove", "Mover"},
		
		//Dialogs
		
		//AddGraphicDialog
        {"dlgAddGraphicTitle", "Adicionar Gr\u00e1fico"},	
		{"dlgNodeLabel", "Indentificador do n\u00f3"},	
		{"dlgXAxisValue", "Valor do eixo X"},	
		{"dlgYAxisValue", "Valor do eixo Y"},	
		{"dlgSequenceTitle", "T\u00edtulo da Seq\u00fc\u00eancia"},
		{"dlgSequencesList", "Lista de Seq\u00fc\u00eancias"},
		{"dlgCreateSequence", "Criar Seq\u00fc\u00eancia"},
		{"dlgSequence", "Seq\u00fc\u00eancia"},
		{"dlgOnNodes", "N\u00f3s"},	
		{"dlgOnDegeneration", "Degenera\u00e7\u00f5es"},	
		{"dlgNew", "Novo"},	
		{"dlgAdd", "Adicionar"},	
		{"dlgModify", "Modificar"},	
		{"dlgDelete", "Apagar"},	
		{"dlgViewSelection", "Ver Selec\u00e3o"},	
		{"dlgClearSelection", "Limpar Sele\u00e7\u00e3o"},	
		{"dlgOK1", "OK"},	
		{"dlgCancel1", "Cancelar"},
		{"dlgStep", "Passo"},
		
		{"dlgError1", "Selecionar uma seq\u00fc\u00eancia!"},			
		{"dlgErrorMessage1", "Menssagem de Erro"},
		{"dlgError2", "O n\u00f3 indicado n\u00e3o existe"},			
		{"dlgErrorMessage2", "Menssagem de Erro"},
		{"dlgError3", "selecionar uma seq\u00fc\u00eancia"},			
		{"dlgErrorMessage3", "Menssagem de Erro"},
		{"dlgError5", "Por favor, especifique um t\u00edtulo para a seq\u00fc\u00eancia."},
		
		//ColorsPalette32ChooserDialog
		{"dlgColorsPalette32Title", "Sele\u00e7\u00e3o de Paleta de Cores"},
		{"dlgOK2", "    OK    "},
		{"dlgCancel2",  "Cancelar"},
		{"dlgFull32PaletteCheckBox", "Paleta Completa"},
		{"dlgRWB32PaletteCheckBox", "Paleta RWB"},
		{"dlgGray32PaletteCheckBox", "Paleta Cinza"},
		
		//ColorsPalette8ChooserDialog
		{"dlgColorsPalette8Title", "Sele\u00e7\u00e3o de Paleta de Cores"},
		{"dlgOK3", "    OK    "},
		{"dlgCancel3",  "Cancelar"},
		{"dlgFull8PaletteCheckBox", "Paleta Completa"},
		{"dlgRWB8PaletteCheckBox", "Paleta RWB"},
		{"dlgGray8PaletteCheckBox", "Paleta Cinza"},
		
		//ContoursDiscontinuousElementResults
		{"dlgDiscElementResultsTitle", "Sele\u00e7\u00e3o de contorno"},
		{"dlgOK4", "    OK    "},
		{"dlgCancel4",  "Cancelar"},
		{"dlgDiscValueSelection", "Sele\u00e7\u00e3o de valor"},
		{"dlgDiscCopy", ">> Copiar >>"},
		{"dlgDiscPalette", "Paleta"},
		{"dlgDiscView", "Ver"},
		{"dlgDiscMessage", "Voc\u00ea deve selecionar um valor!"},
		{"dlgDiscWarning", "Aviso"},
		{"dlgDiscOpenInNewWindow", "Abrir em uma nova janela"},
		{"dlgDiscValue", "Valor:"},
		{"dlgDiscPrecision", "Precis\u00e3o:"},
		
		//ContoursElementResultsSelectionDialog
		{"dlgElementResultsTitle", "Sele\u00e7\u00e3o de contorno"},
		{"dlgOK5", "    OK    "},
		{"dlgCancel5",  "Cancelar"},
		{"dlgElementResultsValueSelection", "Sele\u00e7\u00e3o de valor"},
		{"dlgElementResultsCopy", ">> Copiar >>"},
		{"dlgElementResultsPalette",  "Paleta"},
		{"dlgElementResultsView", "Ver"},
		{"dlgElementResultsMessage", "Voc\u00ea deve selecionar um valor!"},
		{"dlgElementResultsGaussValues", "A partir dos valores de Gauss"},
		{"dlgElementResultsGaussNodalValues", "A partir dos valores nodais e Gauss"},
		{"dlgElementResultsNodalValues", "A partir dos valores nodais"},
		{"dlgElementResultsWarning", "Aviso"},
		{"dlgElementResultsOpenInNewWindow", "Abrir em uma nova janela"},
		{"dlgElementResultsValue", "Valor:"},
		{"dlgElementResultsPrecision", "Precis\u00e3o:"},
		
		//ContoursNodalResultsSelectionDialog
		{"dlgNodalResultsTitle", "Sele\u00e7\u00e3o de contorno"},
		{"dlgOK6", "    OK    "},
		{"dlgCancel6",  "Cancelar"},
		{"dlgNodalResultsValueSelection", "Sele\u00e7\u00e3o de valor"},
		{"dlgNodalResultsCopy", ">> Copiar >>"},
		{"dlgNodalResultsPalette", "Paleta"},
		{"dlgNodalResultsView", "Ver"},
		{"dlgNodalResultsMessage", "You must select a value!"},
		{"dlgNodalResultsNodalValues", "Voc\u00ea deve selecionar um valor!"},
		{"dlgNodalResultsWarning", "Aviso"},
		{"dlgNodalResultsOpenInNewWindow", "Abrir em uma nova janela"},
		{"dlgNodalResultsValue", "Valor:"},
		{"dlgNodalResultsPrecision", "Precis\u00e3o:"},
		
		//LoadingDialog
		{"dlgLoadingFilesLoaded", "Arquivos carregados"},
		{"dlgLoadingTitle", "Carregando..."},	
		
		//LoadingDialog
		{"dlgLoadingFilesLoaded", "File Loaded"},
		{"dlgLoadingTitle", "Loading..."},		
		
		//InformationDialog
		{"dlgInformationTitle", "Informa\u00e7\u00e3o"},
		{
					"dlgInformationText",
					"\n************************************************************************" + " \n\n                                          Nada foi selecionado! \n\n" + "************************************************************************ \n\n" + "                             Para checar alguma Informa\u00e7\u00e3o, \n"
							+ "                                              selecione uma entidade!" },
		
		{"dlgInformationWarning", "Aviso!"},
		{"dlgInformationClose", "Fechar"},
		
		{"dlgMeshStateTitle", "Mesh State"},
		{"dlgMeshStateCopy", ">> Copy >>"},
		{"dlgMeshStateScale", "Scales"},
		{"dlgMeshStateView", "View"},
		{"dlgMeshStateLabelX", "      X:  "},
		{"dlgMeshStateLabelY", "      Y:  "},
		{"dlgMeshStateLabelZ", "      Z:  "},
		{"dlgMeshStateOpenInNewWindow", "Open in a new window"},
		{"dlgMeshStateScaleSettings", "  Scale Settings: "},
		{"dlgMeshStateViewMS", "  View Mesh State: "},
		
		//MeshStateListDialog
		{"dlgMeshStateTitle", "Estado da Malha"},
		{"dlgOK7", "    OK    "},
		{"dlgCancel7",  "Cancelar"},
		{"dlgMeshStateCopy", ">> Copiar >>"},
		{"dlgMeshStateScale", "Escalas"},
		{"dlgMeshStateView", "Ver"},
		{"dlgMeshStateLabelX", "      X:  "},
		{"dlgMeshStateLabelY", "      Y:  "},
		{"dlgMeshStateLabelZ", "      Z:  "},
		{"dlgMeshStateOpenInNewWindow", "Abrir em uma nova janela"},
		{"dlgMeshStateScaleSettings", "  Atribui\u00e7\u00e3o de escala: "},
		{"dlgMeshStateViewMS", "  Ver estado da malha: "},
		
		//MeshStateScaleDialog
		{"dlgMeshStateScaleTitle", "Escale do estado da malha"},
		{"dlgOK8", "    OK    "},
		{"dlgCancel8",  "Cancelar"},
		{"dlgMeshStateScaleBorder", "Escala"},
		{"dlgMeshStateScaleXScale", " escala X:"},
		{"dlgMeshStateScaleYScale", " escala Y:"},
		{"dlgMeshStateScaleZScale", " escala Z:"},
		
		//ModelSelectionDialog
		{"dlgModelSelectionTitle", "Sele\u00e7\u00e3o de Modelos"},
		{"dlgModelSelectionBorder", "Lista de sele\u00e7\u00e3o"},
		{"dlgModelSelectionView", "Ver"},
		{"dlgModelSelectionClose", "Fechar"},
		{"dlgModelSelectionDelete", "Apagar"},
		{"dlgError4", "Voc\u00ea deve selecionar um modelo!"},			
		{"dlgErrorMessage4", "Menssagem de erro"},
		
		//TranslationDialog
		{"dlgTranslationTitle", "Mover"},
		{"dlgTranslationUp", "Acima"},		
		{"dlgTranslationDown", "Abaixo"},
		{"dlgTranslationLeft", "Esquerda"},
		{"dlgTranslationRight", "Direita"},
		{"dlgTranslationRestore", "Restaurar"},
		{"dlgTranslationClose", "Fechar"},
		{"dlgTranslationSetTranslation", "Atribuir transla\u00e7\u00e3o:"},
		{"dlgTranslationSetScale", "Atribuir escala"},
		
		//VerticesSettingsDialog
		{"dlgVerticesSettingsTitle", "Configura\u00e7\u00e3o de Vertices"},
		{"dlgVerticesSettingsBorder1", "Atribui\u00e7\u00f5es da Fonte"},
		{"dlgVerticesSettingsFont", "Fonte"},
		{"dlgVerticesSettingsSize", "Tamanho"},
		{"dlgVerticesSettingsPlain", "Normal"},
		{"dlgVerticesSettingsItalic", "Italico"},
		{"dlgVerticesSettingsBold", "Negrito"},
		{"dlgVerticesSettingsLabelOn", "ID ligar"},
		{"dlgVerticesSettingsLabel Off", "ID desligar"},
		{"dlgVerticesSettingsCoordsOn", "Coords ligar"},
		{"dlgVerticesSettingsCoordsOff", "Coords desligar"},
		{"dlgVerticesSettingsChoose", "Escolher"},
		{"dlgVerticesSettingsLabelColor", "Cor do ID"},
		{"dlgVerticesSettingsBorder2", "Atribui\u00e7\u00e3o dos Vertices"},
		{"dlgVerticesSettingsMarkSize", "Tamanho da Marca"},
		{"dlgVerticesSettingsVerticesColor", "Cor do Vertice"},
		{"dlgVerticesSettingsBorder3", "Atribui\u00e7\u00e3o do Estado"},
		{"dlgVerticesSettingsVerticesStateColor", "Cor do Vertice"},
		{"dlgVerticesSettingsModifyAll", "Modificar Todas as Janelas"},
		{"dlgVerticesSettingsModifySelected", "Modificar Janela Selecionada"},
		{"dlgVerticesSettingsView", "Ver"},
		{"dlgOK9", "OK"},
		{"dlgCancel9", "Cancelar"},
		
		//DisplayDialog
		{"dlgDisplayTitle", "Exibir - "},
		{"dlgDisplayBorder", "Atribuir exibi\u00e7\u00e3o"},
		{"dlgDisplayMesh", "Malha"},
		{"dlgDisplayMeshOnOff", "Malha ligado/desligado"},
		{"dlgDisplayMeshStateOnOff", "Estado da malha ligado/desligado"},
		{"dlgDisplayNodesDegenerationBorder", "N\u00f3s e Degenera\u00e7\u00f5es"},
		{"dlgDisplayNodesOnOff", "N\u00f3s ligado/desligado"},
		{"dlgDisplayNodeLabelsOnOff", "Id. dos n\u00f3s ligado/desligado"},
		{"dlgDisplayNodeCoordsOnOff", "Coords. dos n\u00f3s ligado/desligado"},
		{"dlgDisplayNodesStateOnOff", "Estado ligado/desligado"},
		{"dlgDisplayGaussMarksOnOff", "Marcas de Gauss ligado/desligado"},
		{"dlgDisplayElementsBorder", "Elementos"},
		{"dlgDisplayElementLabelsOnOff", "Id. dos elementos ligado/desligado"},
		{"dlgDisplayFillOnOff", "Preenchimento ligado/desligado"},
		{"dlgDisplayElementStateOnOff", "Estado ligado/desligado"},
		{"dlgDisplayResultsBorder", "Resultados"},
		{"dlgDisplayMeshContoursOnOff", "Contornos na malha ligado/desligado"},
		{"dlgDisplayMeshStateContoursOnOff", "Contornos no estado da malha ligado/desligado"},
		{"dlgDisplayDiscontinuosContoursOnOff", "Descont\u00ednos ligado/desligado"},
		{"dlgDisplayScaleOnOff", "Escala ligado/desligado"},
		{"dlgDisplayDiagramsOnOff", "Diagramas ligado/desligado"},
		{"dlgDisplayAttributesBorder", "Atributos"},
		{"dlgDisplayNodalLoadsOnOff", "Cargas nodais ligado/desligado"},
		{"dlgDisplayElementLoadsOnOff", "Cargas nos elementos ligado/desligado"},
		{"dlgDisplayRestraintsOnOff", "Restri\u00e7\u00f5es ligado/desligado"},
		{"dlgDisplayRestraintsStateOnOff", "Restri\u00e7\u00f5es no estado da malha ligado/desligado"},
		{"dlgDisplayView", "Ver"},
				
		//EdgesSttingsDialog
		{"dlgEdgesSettingsTitle", "Configura\u00e7\u00e3o de Arestas - "},
		{"dlgEdgesSettingsLabelBorder", "Atribui\u00e7\u00e3o de id."},
		{"dlgEdgesSettingsSize", "Tamanho"},
		{"dlgEdgesSettingsFont", "Fonte"},
		{"dlgEdgesSettingsStylePlain", "Normal"},
		{"dlgEdgesSettingsStyleItalic", "Italico"},
		{"dlgEdgesSettingsStyleBold", "Negrito"},
		{"dlgEdgesSettingsLabelOn", "Id. ligado"},
		{"dlgEdgesSettingsLabelOff", "Id. desligado"},
		{"dlgEdgesSettingsChoose", "Escolher"},
		{"dlgEdgesSettingsLabelColor", "Cor de id."},
		{"dlgEdgesSettingsEdgesBorder", "Atribui\u00e7\u00e3o de arestas"},
		{"dlgEdgesSettingsEdgesColor", "Cor"},
		{"dlgEdgesSettingsLineWidth", "Espessura"},
		{"dlgEdgesSettingsEdgesStateBorder", "Estado das Arestas"},
		{"dlgEdgesSettingsStateColor", "Cor"},
		{"dlgEdgesSettingsStateWidth", "Espessura"},
		{"dlgEdgesSettingsModifyAll", "Modificar todas as janelas"},
		{"dlgEdgesSettingsModifySelected", "Modificar janela selecionada"},
		{"dlgEdgesSettingsOK", "OK"},
		{"dlgEdgesSettingsCancel", "Cancelar"},
		{"dlgEdgesSettingsView", "Ver"},
		{"dlgEdgesSettingsChooseLabelColor", "Escolher cor"},		
				
		//FaceSettingsDialog
		{"dlgFaceSettingsTitle", "Configura\u00e7\u00e3o de faces - "},
		{"dlgFaceSettingsLabelBorder", "Atribui\u00e7\u00e3o de id."},
		{"dlgFaceSettingsFont", "Fonte"},
		{"dlgFaceSettingsSize", "Tamanho"},
		{"dlgFaceSettingsStylePlain", "Normal"},
		{"dlgFaceSettingsStyleItalic", "Italico"},
		{"dlgFaceSettingsStyleBold", "Negrito"},
		{"dlgFaceSettingsLabelOn", "Id. ligado"},
		{"dlgFaceSettingsLabelOff", "Id. desligado"},
		{"dlgFaceSettingsChoose", "Escolher"},
		{"dlgFaceSettingsLabelColor", "Cor do id."},
		{"dlgFaceSettingsFaceBorder", "Atribui\u00e7\u00e3o de faces"},
		{"dlgFaceSettingsFillType", "Preenchimento"},
		{"dlgFaceSettingsIntensity", "Intensidade"},
		{"dlgFaceSettingsFaceColor", "Cor da face"},
		{"dlgFaceSettingsStateBorder", "Estado das faces"},
		{"dlgFaceSettingsStateColor", "Cor do estado"},
		{"dlgFaceSettingsView", "Ver"},
		{"dlgFaceSettingsCancel", "Cancelar"},
		{"dlgFaceSettingsOK", "OK"},
		{"dlgFaceSettingsModifyAll", "Modificar todas as janelas"},
		{"dlgFaceSettingsModifySelected", "Modificar janelas selecionadas"},
		{"dlgFaceSettingsChooseLabelColor", "Escolher cor"},
				
		//Import Setting Dialog
		{"dlgImportSettingsTitle", "Atributos de Importa\u00e7\u00e3o"},
		{"dlgImportSettingsCancel", "Cancelar"},
		{"dlgImportSettingsOK", "OK"},
		{"dlgImportSettingsBorder", "Configura\u00e7\u00f5es"},
		{"dlgImportSettingsIV", "Vari\u00e1veis internas"},
		{"dlgImportSettingsIDV", "Vari\u00e1veis internas duais"},
		{"dlgImportSettingsEIV", "Vari\u00e1veis internas extrapoladas"},
		{"dlgImportSettingsEIDV", "Vari\u00e1veis internas extrapoladas duais"}
				
	}; // END OF LOCALIZED KEY/VALUE PAIRS
}
