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
public class UiRichPostp_pt extends ListResourceBundle {
	
	/** {@inheritDoc} */
	protected Object[][] getContents() {
		return CONTENTS;
	}
	
	static final Object[][] CONTENTS = {
		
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
        {"uiItemRedraw", "Redesenha"},
        {"uiItemMove", "Mover"},
        {"uiItemGlobalAxis", "Visualizar Eixos Globais"},
        {"uiItemLocalAxis", "Visualizar Eixos Locais"},

		// Menu Settings
		{"uiMenuSettings", "Atribuir"},
		{"uiItemGenSettings", "Atribui\u00e7\u00f5es Gerais"},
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
		
		  //Interface Buttons
		//NorthToollBar

		// Setting file tool bar
		{"fileToolBarName", "Arquivo"},
		{"toolTipOpen", "Abrir"},
		{"toolTipSave", "Salvar"},
		{"toolTipSaveAs", "Salvar como"},
		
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
		{"dlgOnNodes", "N\u00f3s"},	
		{"dlgOnDegeneration", "Degenera\u00e7\u00f5es"},	
		{"dlgNew", "Novo"},	
		{"dlgAdd", "Adicionar"},	
		{"dlgModify", "Modificar"},	
		{"dlgDelete", "Apagar"},	
		{"dlgViewSelection", "Ver Selec\u00e3o"},	
		{"dlgClearSelection", "Limpar Sele\u00e7\u00e3o"},	
		{"dlgOK1", "OK"},	
		{"dlgCancel1", "Cancela"},
		
		{"dlgError1", "Selecionar uma seq\u00fc\u00eancia!"},			
		{"dlgErrorMessage1", "Menssagem de Erro"},
		{"dlgError2", "O n\u00f3 indicado n\u00e3o existe"},			
		{"dlgErrorMessage2", "Menssagem de Erro"},
		{"dlgError3", "selecionar uma seq\u00fc\u00eancia"},			
		{"dlgErrorMessage3", "Menssagem de Erro"},
		
		
		
	}; // END OF LOCALIZED KEY/VALUE PAIRS
}
