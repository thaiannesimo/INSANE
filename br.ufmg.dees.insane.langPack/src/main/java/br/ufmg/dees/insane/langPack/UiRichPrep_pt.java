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
		
		//Save properties file
		{"cmSavingFile", "Erro gravando arquivo"},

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
		{"uiParallel", "C�pias parallelas..."},
		{"uiMove", "Mover Arestas..."},
		{"uiMoveNodes", "Mover V�rtices..."},
		{"uiBreakAt", "Quebrar em..."},
		{"uiJoin", "Juntar duas arestas"},
		{"uiDivide", "Dividir..."},
		{"uiReflexion", "Espelhar..."},
		{"uiRotation", "Rotacionar..."},
		
		//Menu Inquiry
		{"uiMnuInquiry", "Investigar"},
		{"uiSelectElement", "Elemento Selecionado"},
		{"uiDistance", "Dist�ncia"},
		{"uiPlanarSubdivision", "Subdivis�o Planar..."},
		
		//Menu Window
		{"uiMnuWindow", "Janela"},
		{"uiCascade", "Cascata"},
		{"uiTile", "Lado a Lado"},

		// Menu Settings
		{"uiMnuSettings", "Atribuir"},
		{"uiToolBars", "Barras de Ferramentas"},
		{"uiGridSpacing", "Espa�amento da Grade"},
		{"uiDrawingArea", "�rea de desenho..." },
		{"uiVEF","V�rtices / Arestas / Faces..." },
		
		// Menu Draw
		{"uiMnuDraw", "Desenhar"},
		{"uiVertex", "V�rtice"},
		{"uiEdge", "Aresta"},
		{"uiFace", "Face"},
		{"uiRegion", "Regi�o"},
		{"uiPolyline", "MultiAresta"},
		{"uiRectangle", "Retangulo"},
		{"uiQuadraticCurve", "Curva Quadr�tica"},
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
		{"uiSelectByLine", "Atrav�s de uma Linha"},
		{"uiSelectByWindow", "Atrav�s de uma Janela"},
		{"uiSelectAllFaces", "Todas as Faces"},
		{"uiSelectAllEdges", "Todas as Arestas"},
		{"uiSelectAllVertex", "Todos os V�rtices"},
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
		{"uiExtents", "Extens�o"},
		{"uiAll", "Todos"},
		{"uiLast", "�ltimo"},
		{"uiRedraw", "Redesenha"},
		{"uiProjectionXY", "Proje��o no plano XY"},
		{"uiProjectionXZ", "Proje��o no plano XZ"},
		{"uiProjectionYZ", "Proje��o no plano YZ"},
		{"uiIsometricView", "Isom�trica"},
		{"uiRotateinXaxis", "Rota��o no eixo X"},
		{"uiRotateinYaxis", "Rota��o no eixo Y"},
		{"uiRotateinZaxis", "Rota��o no eixo Z"},
		{"uiTransfor", "Transforma��es..."},
		
//------------------------------------------------------------------------------
//                          Buttons
//------------------------------------------------------------------------------		
		
		// Buttons Ok / Cancel
		{"btnOk", "Aceitar"},
		{"btnCancel", "Cancelar"},
		{"btnClose", "Fechar"},

		//Modules buttons
		{"modGeometry", "Geometria"},
		{"modMesh", "Malha"},
		{"modProcessor", "Processador"},
		{"modPostProcessor", "P\u00f3s-Processador"},
		
//------------------------------------------------------------------------------
//                           Dialogs
//------------------------------------------------------------------------------
		
	    // Dialog messages
		{"dlgAlertMsg", "Mensagem de Alerta"},
		{"dlgErrorMsg", "Mensagem de Erro."},
		
		//Bug report dialog
		{"bug1", "Para fazer coment\u00e1rios e sugest\u00f5es ou relatar erros, por favor envie um e-mail para:"},
		{"bug2", "Relatar Erro INSANE"},
		
		//AboutDialog
		{"aboutClose", "Fechar"},
		{"aboutTitle", "Sobre o INSANE"},
		
		// Model Name Dialog
		{"dlgModelName_msg0", "Novo Modelo"},
		{"dlgModelName_msg1", "Modelo "},
		{"dlgModelName_msg2", "Nome:"},
		
		// Mirror Dialog
		{"dlgMirror_msg1", "Espelhar"},
		{"dlgMirror_msg2", "Posicionar espelho no eixo"},
		{"dlgMirror_msg3", "Apagar objetos selecionados."},
		{"dlgMirror_msg4", "Plano do Espelho"},
		{"dlgMirror_msg5", "Detalhes"},
		
		
		// Rotate Dialog
		{"dlgRotate_msg1", "Rotacionar"},
		{"dlgRotate_msg2", "�ngulo de rota��o:"},
		{"dlgRotate_msg3", "Apagar objetos selecionados."},
		{"dlgRotate_msg4", "Eixo de rota��o"},
		{"dlgRotate_msg5", "Detalhes"},
		{"dlgRotate_msg6", "O valor n�o � v�lido."},
		{"dlgRotate_msg7", "graus."},


		// ModelSelection Dialog
		{"dlgMdlSelect_msg1", "Modelos e Vistas"},
		{"dlgMdlSelect_msg2", "O modelo atual �  "},
		{"dlgMdlSelect_msg3", "Nova vista"},
		{"dlgMdlSelect_msg4", " Vistas"},
		{"dlgMdlSelect_msg5", "Uma vista"},
		{"dlgMdlSelect_msg6", "foi adicionada para o"},
		{"dlgMdlSelect_msg7", "Um modelo deve ser selecionado."},
		{"dlgMdlSelect_msg8", "Uma vista deve ser selecionada."},
		{"dlgMdlSelect_msg9", "A vista "},
		{"dlgMdlSelect_msg10", "foi trazida para frente."},
		{"dlgMdlSelect_msg11", "Renomear"},
		{"dlgMdlSelect_msg12", "para"},
		{"dlgMdlSelect_msg13", "Renomear a vista"},
		{"dlgMdlSelect_msg14", "foi renomeada para"},
		{"dlgMdlSelect_msg15", "O comando que renomeia a vista foi cancelado."},
		{"dlgMdlSelect_msg16", "foi removida do modelo"},
		{"dlgMdlSelect_msg17", "Todas as vistas do"},
		{"dlgMdlSelect_msg18", "foram fechadas."},
		{"dlgMdlSelect_msg19", " Modelos "},
		{"dlgMdlSelect_msg20", "Op��es"},
		{"dlgMdlSelect_btn1", "Nova Vista..."},
		{"dlgMdlSelect_btn2", "Para Frente"},
		{"dlgMdlSelect_btn3", "Renomear..."},
		{"dlgMdlSelect_btn4", "Fechar Vista"},
		{"dlgMdlSelect_btn5", "Fechar Todas"},
		{"dlgMdlSelect_btn6", "Fechar Modelo"},

//------------------------------------------------------------------------------
//                            Commands
//------------------------------------------------------------------------------
		
		// Command Draw Line
		{"cmdLine_msg0", "Desenhando M�ltiplas Arestas..."},
		{"cmdLine_msg1", "Desenhando Arestas..."},
		{"cmdLine_msg2", "Indique o primeiro v�rtice..."},
		{"cmdLine_msg3", "Indique o pr�ximo v�rtice..."},
		{"cmdLine_msg4", "Existente: "},
		{"cmdLine_msg5", "V�rtice adicionado em "},
		{"cmdLine_msg6", "Inserir v�rtice na aresta "},
		{"cmdLine_msg7", "Indique o segundo v�rtice: "},
		{"cmdLine_msg8", "O v�rtice deve ser diferente..."},
		{"cmdLine_msg9", "Imposs�vel. J� existe uma aresta entre estes v�rtices!"},
		
		// Command Draw Point
		{"cmdPoint_msg1", "Um v�rtice foi adicionado em:  "},
		{"cmdPoint_msg2", "Este v�rtice j� existe no modelo."},
		{"cmdPoint_msg3", "J� existe um v�rtice nesta posi��o."},
		{"cmdPoint_msg4", "Inserindo v�rtices... "},
		
		//Command Cancel
		{"cmdSelectRepeat_msg1", "[ bot�o esquerdo = Seleciona  /  bot�o direito = Repete o �ltimo comando ]."},
		{"cmdAddPtCancel_msg2",  "  [ bot�o esquerdo = Adiciona Ponto  /  bot�o direito = Cancela ]."},		
		
		//Command Draw Rectangle
		{"cmdRectangle_msg1", "Ret�ngulo: Primeiro Canto..."},
		{"cmdRectangle_msg2", "Ret�ngulo: Outro Canto (Bot�o Direito para Cancelar)."},
		
		//Command Draw Face
		{"cmdFace_msg1", "Face: Primeiro Canto..."},
		{"cmdFace_msg2", "Face: Outro Canto (Bot�o Direito para Cancelar)."},
		
		// Command Snap
		{"cmdSnap_msg1", "A captura foi ativada novamente."},
				
		// Command Select
		{"cmdSelect_msg0", "[ Bot�o Direito:  muda para o modo de sele��o por janela ]"},
		{"cmdSelect_msg1", "[ Bot�o Direito:  muda para o modo de sele��o individual ]"},
		{"cmdSelect_msg2", "Sele��o atrav�s de uma linha:  Indique o ponto inicial..."},
		{"cmdSelect_msg3", "Sele��o atrav�s de uma linha:  Indique o ponto final."},
		{"cmdSelect_msg4", " objetos foram selecionados."},
		{"cmdSelect_msg5", "A linha n�o intercepta nenhum elemento."},
		{"cmdSelect_msg6", "Sele��o por Janela:  Indique o primeiro canto..."},
		{"cmdSelect_msg7", "Sele��o por Janela:  Indique o outro canto."},
		{"cmdSelect_msg8", "Todos os elementos foram selecionados."},
		{"cmdSelect_msg9", "Todos as arestas foram selecionadas."},
		{"cmdSelect_msg10", "Todos as faces foram selecionadas."},
		{"cmdSelect_msg11", "Todos os v�rtices foram selecionados."},
		{"cmdSelect_msg12", "As sele��es foram removidas."},
		{"cmdSelect_msg13", "Selecione objetos:  "},
		
		// Command New
		{"cmdNew_msg1", "Um modelo  [ "},
		{"cmdNew_msg2", " ]  foi criado."},
		{"cmdNew_msg3", "Comando  'Novo Modelo'  cancelado."},
		

		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}