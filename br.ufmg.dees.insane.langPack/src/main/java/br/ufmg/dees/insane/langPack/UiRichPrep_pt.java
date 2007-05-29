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
		{"uiRegion", "Região"},
		{"uiPolyline", "MultiAresta"},
		{"uiRectangle", "Retangulo"},
		{"uiQuadraticCurve", "Curva Quadrática"},
		{"uiCubicCurve", "Curva Cubica"},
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
		{"uiSelectByWindow", "Através de uma Janela"},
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
		{"dlgModelName_msg0", "Novo Modelo"},
		{"dlgModelName_msg1", "Modelo"},
		{"dlgModelName_msg2", "Nome:"},
		{"dlgAlertMsg", "Mensagem de Alerta"},
		
		// Command Draw Line
		{"cmdLine_msg0", "Desenhando Múltiplas Arestas..."},
		{"cmdLine_msg1", "Desenhando Arestas..."},
		{"cmdLine_msg2", "Indique o primeiro vértice..."},
		{"cmdLine_msg3", "Indique o próximo vértice..."},
		{"cmdLine_msg4", "Existente: "},
		{"cmdLine_msg5", "Vértice adicionado em "},
		{"cmdLine_msg6", "Inserir vértice na aresta "},
		{"cmdLine_msg7", "Indique o segundo vértice: "},
		{"cmdLine_msg8", "O vértice deve ser diferente..."},
		{"cmdLine_msg9", "Impossível. Já existe uma aresta entre estes vértices!"},
		
		// Command Draw Point
		{"cmdPoint_msg1", "Um vértice foi adicionado em:  "},
		{"cmdPoint_msg2", "Este vértice já existe no modelo."},
		{"cmdPoint_msg3", "Já existe um vértice nesta posição."},
		{"cmdPoint_msg4", "Inserindo vértices... "},
		
		//Command Cancel
		{"cmdSelectRepeat_msg1", "[ botão esquerdo = Seleciona  /  botão direito = Repete o último comando ]."},
		{"cmdAddPtCancel_msg2",  "  [ botão esquerdo = Adiciona Ponto  /  botão direito = Cancela ]."},		
		
		//Command Draw Rectangle
		{"cmdRectangle_msg1", "Retângulo: Primeiro Canto..."},
		{"cmdRectangle_msg2", "Retângulo: Outro Canto (Botão Direito para Cancelar)."},
		
		//Command Draw Face
		{"cmdFace_msg1", "Face: Primeiro Canto..."},
		{"cmdFace_msg2", "Face: Outro Canto (Botão Direito para Cancelar)."},
		
		// Command Snap
		{"cmdSnap_msg1", "A captura foi ativada novamente."}
		
		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}