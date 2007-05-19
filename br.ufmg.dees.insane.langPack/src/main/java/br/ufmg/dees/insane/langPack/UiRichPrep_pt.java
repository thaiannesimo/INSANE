/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2007
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
 * @since 15/05/2007
 */
public class UiRichPrep_pt extends ListResourceBundle {
	
	/* (non-Javadoc)
	 * @see java.util.ListResourceBundle#getContents()
	 */
	protected Object[][] getContents() {
		return contents;
	}
	
	static final Object[][] contents = {
		
		// Insert key/value pairs here
		
		//Menu Help
		{"mHelp", "Ajuda"},
		{"mHelpTopics", "T\u00f3picos da Ajuda"},
		{"mLanguageS", "Idioma"},
		{"mBugReport", "Relatar Erro"},
		{"mAbout", "Sobre"},

		//Menu Help mnemonics
		{"mneHelp", "65"},
		{"mneHelpTopics", "84"},
		{"mneLanguageS", "73"},
		{"mneBugReport", "82"},
		{"mneAbout", "83"},

		//GUI
		{"gCoords", "Coordenadas"},
		{"gGrid", "Grade"},
		{"gSnap", "Alinhar \u00e0 grade"},
		{"gKeyboard", "Teclado"},
		{"gNotFound", "n\u00e3o encontrado."},

		//Modules buttons
		{"modGeometry", "Geometria"},
		{"modMesh", "Malha"},
		{"modProcessor", "Processador"},
		{"modPostProcessor", "P\u00f3s-Processador"},

		//Bug report dialog
		{"bug1", "Para fazer coment\u00e1rios e sugest\u00f5es ou relatar erros, por favor envie um e-mail para:"},
		{"bug2", "Relatar Erro INSANE"},

		//Save properties file
		{"cmSavingFile", "Erro gravando arquivo"},

		//AboutDialog
		{"aboutClose", "Fechar"},
		{"aboutTitle", "Sobre o INSANE"},
		
		//Menu File
		{"uiMnuFile", "Arquivo"},
		{"uiItemNew", "Novo"},
		{"uiOpen", "Abrir..."},
		{"uiSave", "Salvar..."},
		{"uiSave As", "Salvar Como..."},
		{"uiClose", "Fechar"},
		{"uiPrint", "Imprimir..."},
		{"uiExit", "Sair"},
		
		//Menu Modify
		{"uiMnuModify", "Modificar"},
		{"uiParallel", "Cópias parallelas..."},
		{"uiMove", "Mover Arestas..."},
		{"uiMoveNodes", "Mover Vértices..."},
		{"uiBreakAt", "Quebrar em..."},
		{"uiJoin", "Juntar duas arestas"},
		{"uiDivide", "Dividir..."},
		
		//Menu Inquiry
		{"uiMnuInquiry", "Investigar"},
		{"uiSelectElement", "Elemento Selecionado"},
		{"uiDistance", "Distância"},
		{"uiPlanarSubdivision", "Subdivisão Planar..."},
		
		//Menu Window
		{"uiMnuWindow", "Janela"},
		{"uiCascade", "Cascata"},
		{"uiTile", "Lado a Lado"},

		// Menu Settings
		{"uiMnuSettings", "Atribuir"},
		{"uiToolBars", "Barras de Ferramentas"},
		{"uiGridSpacing", "Espaçamento da Grade"},
		{"uiDrawingArea", "Área de desenho..." },
		{"uiVEF","Vértices / Arestas / Faces..." },
		
		// Menu Draw
		{"uiMnuDraw", "Desenhar"},
		{"uiVertex", "Vértice"},
		{"uiEdge", "Aresta"},
		{"uiFace", "Face"},
		{"uiPolyline", "MultiAresta"},
		{"uiQuadraticCurve", "Curva Quadrática"},
		{"uiCubicCurve", "uiCurva Cubica"},
		{"uiFrame", "Quadro 2d / 3d..."},
		
		// Menu Edit
		{"uiMnuEdit", "Editar"},
		{"uiUndo", "Desfazer"},
		{"uiRedo", "Refazer"},
		{"uiCut", "Cortar"},
		{"uiCopy", "Copiar"},
		{"uiPaste", "Colar"},
		{"uiErase", "Apagar"},
		
		// Menu Select
		{"uiMnuSelect", "Selecionar"},
		{"uiSelect", "Um por um"},
		{"uiSelectByLine", "Através de uma Linha"},
		{"uiSelectAllFaces", "Todas as Faces"},
		{"uiSelectAllEdges", "Todas as Arestas"},
		{"uiSelectAllVertex", "Todos os Vértices"},
		{"uiSelectAll", "Todos os elementos"},
		{"uiUnselectAll", "Desmarcar Todos"},
		
		
		// Menu View
		{"uiMnuView", "Vista"},
		{"uiAddView", "Adiciona uma vista"},
		{"uiModelsAndViews", "Modelos e Vistas..."},
		{"uiShowSelected", "Mostra os Elementos Selecionados"},
		{"uiHideSelected", "Esconde os Elementos Selecionados"},
		{"uiShowAll", "Mostra Todos"},
		{"uiWindow", "Janela"},
		{"uiIn", "Mais"},
		{"uiOut", "Menos"},
		{"uiExtents", "Extensão"},
		{"uiAll", "Todos"},
		{"uiLast", "Último"},
		{"uiRedraw", "Redesenha"},
		{"uiProjectionXY", "Projeção no plano XY"},
		{"uiProjectionXZ", "Projeção no plano XZ"},
		{"uiProjectionYZ", "Projeção no plano YZ"},
		{"uiIsometricView", "Isométrica"},
		{"uiRotateinXaxis", "Rotação no eixo X"},
		{"uiRotateinYaxis", "Rotação no eixo Y"},
		{"uiRotateinZaxis", "Rotação no eixo Z"},
		{"uiTransfor", "Transformações..."},
		
		// Dialog Model Name
		{"dlgModelName", "Nome:"},
		{"dlgAlertMsg", "Mensagem de Alerta"},
		
		// Command Draw Edge
		{"cmdLine_msg1", "Comando Desenha Aresta..."},
		{"cmdLine_msg2", "Indique o primeiro ponto..."},
		{"cmdLine_msg3", "  [ botão esquerdo = Adiciona Ponto  /  botão direito = Cancela ]."},
		{"cmdLine_msg4", "Ponto existente  "},
		{"cmdLine_msg5", "Novo Ponto"},
		{"cmdLine_msg6", "Inserir um vértice na aresta "},
		{"cmdLine_msg7", "Indique o segundo ponto: "},
		{"cmdLine_msg8", "O ponto deve ser diferente..."},
		{"cmdLine_msg9", "Impossível. Já existe uma aresta entre estes vértices!"},
				
		
		
		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}