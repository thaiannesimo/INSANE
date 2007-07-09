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
	
	/**
	 * 
	 */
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
		{"uiParallel", "Cópias parallelas..."},
		{"uiMove", "Mover Arestas..."},
		{"uiMoveNodes", "Mover Vértices..."},
		{"uiBreakAt", "Quebrar em..."},
		{"uiJoin", "Juntar duas arestas"},
		{"uiDivide", "Dividir..."},
		{"uiReflexion", "Espelhar..."},
		{"uiRotation", "Rotacionar..."},
		{"uiScale", "Escalar..."},
		{"uiRegion", "Criar Região"},
		{"uiMakeHole", "Inserir furo"},
		{"uiMakeHoleCir", "Inserir furo circular"},
		{"uiRemoveHole", "Remover furo"},
		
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
		{"uiShowAxis", "Eixos XYZ..."},
		{"uiToolBars", "Barras de Ferramentas"},
		{"uiGridSpacing", "Grade..."},
		{"uiDrawingArea", "Área de desenho..." },
		{"uiVEF","Vértices / Arestas / Faces..." },
		{"uiColors", "Cores..."},
		
		// Menu Draw
		{"uiMnuDraw", "Desenhar"},
		{"uiVertex", "Ponto"},
		{"uiEdge", "Linha"},
		{"uiFace", "Face Poligonal"},
		{"uiFaceC", "Face Circular"},
		{"uiPolyline", "MultiLinha"},
		{"uiRectangle", "Retângulo"},
		{"uiQuadraticCurve", "Curva Quadrática"},
		{"uiCubicCurve", "Curva Cúbica"},
		{"uiCircle", "Círculo"},
		{"uiArc", "Arco (Centro, Início, Fim)"},
		{"uiFrame", "Quadro 2d / 3d..."},
		
		// Menu Edit
		{"uiMnuEdit", "Editar"},
		{"uiUndo", "Desfazer"},
		{"uiRedo", "Refazer"},
		{"uiCut", "Cortar"},
		{"uiCopy", "Copiar"},
		{"uiPaste", "Colar"},
		{"uiErase", "Apagar"},
		{"uiCancel", "Cancelar"},
		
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
		{"uiShowAll", "Mostra Todos os Elementos"},
		{"uiWindow", "Aproximar com Janela"},
		{"uiIn", "Aproximar Mais"},
		{"uiOut", "Afastar"},
		{"uiExtents", "Enquadrar nos extremos"},
		{"uiAll", "Enquadrar nos limites"},
		{"uiLast", "Última aproximação"},
		{"uiRedraw", "Redesenha"},
		{"uiProjectionXY", "Projeção no plano XY"},
		{"uiProjectionXZ", "Projeção no plano XZ"},
		{"uiProjectionYZ", "Projeção no plano YZ"},
		{"uiIsometricView", "Perspectiva"},
		{"uiRotateinXaxis", "Rotação no eixo X"},
		{"uiRotateinYaxis", "Rotação no eixo Y"},
		{"uiRotateinZaxis", "Rotação no eixo Z"},
		{"uiTransfor", "Transformações..."},
		{"uiAngIncr", "Incremento do ângulo"},
		
//------------------------------------------------------------------------------
//                          Buttons
//------------------------------------------------------------------------------		
		
		// Buttons Ok / Cancel
		{"btnOk", "Aceitar"},
		{"btnCancel", "Cancelar"},
		{"btnClose", "Fechar"},
		{"btnExample", "Exemplo"},
		{"btnChangeColor", "Alterar..."},

		//Modules buttons
		{"modGeometry", "Geometria"},
		{"modMesh", "Malha"},
		{"modProcessor", "Processador"},
		{"modPostProcessor", "P\u00f3s-Processador"},
		
//------------------------------------------------------------------------------
//                           Dialogs
//------------------------------------------------------------------------------
		
	    // Dialog messages
		{"dlgAlertMsg1", "Mensagem de Alerta"},
		{"dlgAlertMsg2", "Um valor não é válido. Verifique!"},
		{"dlgErrorMsg", "Mensagem de Erro."},
		{"dlgInfoMsg", "Informação"},
		{"dlgSelectMsg", "Selecione alguns elementos."},
		{"dlgSelectFace", "Selecione duas faces para criar um furo."},
		{"dlgSelectHole", "Selecione o furo a ser removido."},
		{"dlgExistFace", "Já existe uma face ou furo dentro desta região."},
		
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
		{"dlgRotate_msg2", "Ângulo de rotação:"},
		{"dlgRotate_msg3", "Apagar objetos selecionados."},
		{"dlgRotate_msg4", "Eixo de rotação"},
		{"dlgRotate_msg5", "Posição do eixo"},
		{"dlgRotate_msg6", "Detalhes"},
		{"dlgRotate_msg7", "graus"},
		
		// Scale Dialog
		{"dlgScale_msg1", "Escalar"},
		{"dlgScale_msg2", "Fator de escala"},
		{"dlgScale_msg3", "Ponto base"},
		{"dlgScale_msg4", "Escala Uniforme"},

		// ModelSelection Dialog
		{"dlgMdlSelect_msg1", "Modelos e Vistas"},
		{"dlgMdlSelect_msg2", "O modelo atual é  "},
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
		{"dlgMdlSelect_msg20", "Opções"},
		{"dlgMdlSelect_btn1", "Nova Vista..."},
		{"dlgMdlSelect_btn2", "Para Frente"},
		{"dlgMdlSelect_btn3", "Renomear..."},
		{"dlgMdlSelect_btn4", "Fechar Vista"},
		{"dlgMdlSelect_btn5", "Fechar Todas"},
		{"dlgMdlSelect_btn6", "Fechar Modelo"},
		
		
		// FrameGenerator Dialog
		{"dlgFrameGen_msg1", "Desenha um quadro 2D / 3D"},
		{"dlgFrameGen_msg2", "Número de Colunas"},
		{"dlgFrameGen_msg3", "Número de Níveis"},
		{"dlgFrameGen_msg4", "Número de planos Z"},
		{"dlgFrameGen_msg5", "Largura"},
		{"dlgFrameGen_msg6", "Altura"},
		{"dlgFrameGen_msg7", "Profundidade"},
		{"dlgFrameGen_msg8", "Características"},
		{"dlgFrameGen_msg9", "Posicionar em"},
		{"dlgFrameGen_msg10", ""},
		{"dlgFrameGen_msg11", ""},
		
		
		// LimitsSetting Dialog
		{"dlgLimDialog_msg0", "Área de Desenho"},
		{"dlgLimDialog_msg1", "Dimensões dos Limites"},
		{"dlgLimDialog_msg2", "X inicial"},
		{"dlgLimDialog_msg3", "Y inicial"},
		{"dlgLimDialog_msg4", "Largura"},
		{"dlgLimDialog_msg5", "Altura"},
		{"dlgLimDialog_msg6", "Cores"},
		{"dlgLimDialog_msg7", "Grade"},
		{"dlgLimDialog_msg8", "Fundo"},
		
		
		// Grid Dialog
		{"dlgGrid_msg1", "Grid"},
		{"dlgGrid_msg2", "Dimensões do grid"},
		{"dlgGrid_msg3", "Cor"},
		{"dlgGrid_msg4", "Largura"},
		{"dlgGrid_msg5", "Altura"},
		
		
		// Axis Dialog
		{"dlgAxis_msg1", "Eixos XYZ"},
		{"dlgAxis_msg2", "Visível"},
		{"dlgAxis_msg3", "Posição"},
		{"dlgAxis_msg4", "No baricentro do modelo"},
		{"dlgAxis_msg5", "Tamanho"},
		{"dlgAxis_msg6", "Características"},
		
		
		// Colors Dialog
		{"dlgColors_msg1", "Atribuição de Cores"},
		{"dlgColors_msg2",  "Cores"},
		{"dlgColors_msg3",  "Elementos"},
		{"dlgColors_msg4",  " Vértices"},
		{"dlgColors_msg5",  " Pontos de Controle"},
		{"dlgColors_msg6",  " Arestas"},
		{"dlgColors_msg7",  " Faces"},
		{"dlgColors_msg8",  " Id Faces"},
		{"dlgColors_msg9",  " Área de desenho"},
		{"dlgColors_msg10", " Grade"},
		
		
//------------------------------------------------------------------------------
//                            Commands
//------------------------------------------------------------------------------
		
		// Command Draw Line / Polyline
		{"cmdLine_msg0", "Desenhando Múltiplas Arestas..."},
		{"cmdLine_msg1", "Desenhando Arestas..."},
		{"cmdLine_msg2", "Indique o primeiro vértice..."},
		{"cmdLine_msg3", "Indique o próximo vértice."},
		{"cmdLine_msg4", "Existente: "},
		{"cmdLine_msg5", "Vértice adicionado em "},
		{"cmdLine_msg6", "Inserir vértice na aresta "},
		{"cmdLine_msg7", "Indique o segundo vértice: "},
		{"cmdLine_msg8", "O vértice deve ser diferente..."},
		{"cmdLine_msg9", "Já existe uma aresta entre estes vértices!"},
		{"cmdLine_msg10", "Total de arestas existentes: "},
		{"cmdLine_msg11", "Já existe uma curva com esses vértices e pontos de controle!"},
		
		
		// Command Draw Circle
		{"cmdCircle_msg1", "Indique o centro do círculo ou [ botão direito para finalizar ]."},
		{"cmdCircle_msg2", "Indique o raio."},
		{"cmdCircle_msg3", "Já existe um círculo nesta posição."},
		{"cmdCircle_msg4", "Os pontos para centro e raio devem ser diferentes."},
		
		
		// Command Draw Arc
		{"cmdArc_msg1", "Indique o centro do arco ou [ botão direito para finalizar ]"},
		{"cmdArc_msg2", "Indique o ponto de partida..."},
		{"cmdArc_msg3", "Indique o ponto de chegada."},
		{"cmdArc_msg4", "Já existe um arco nesta posição."},
		{"cmdArc_msg5", "Os pontos para centro, início e fim devem ser diferentes."},
		
		
		// Command Draw QuadraticCurve
		{"cmdQuadCurve_msg1", "Indique o primeiro ponto ou [ botão direito para finalizar ]."},
		{"cmdQuadCurve_msg2", "Indique um ponto de controle."},
		{"cmdQuadCurve_msg3", "Indique o ponto final."},
		{"cmdQuadCurve_msg4", "Os pontos inicial e final devem ser diferentes."},
		
		
		// Command Draw CubicCurve
		{"cmdCubicCurve_msg1", "Indique o primeiro ponto ou [ botão direito para finalizar ]."},
		{"cmdCubicCurve_msg2", "Indique o primeiro ponto de controle."},
		{"cmdCubicCurve_msg3", "Indique o segundo ponto de controle."},
		{"cmdCubicCurve_msg4", "Indique o ponto final."},
		{"cmdCubicCurve_msg5", "Os pontos inicial e final devem ser diferentes."},
		
		
		// Command Draw Point
		{"cmdPoint_msg1", "Um vértice foi adicionado em:  "},
		{"cmdPoint_msg2", "Este vértice já existe no modelo."},
		{"cmdPoint_msg3", "Já existe um vértice nesta posição."},
		{"cmdPoint_msg4", "Inserindo vértices... "},
		
		
		//Command Cancel
		{"cmdCancel_msg1", "Comando:"},
		{"cmdAddPtCancel_msg2",  "  [ botão esquerdo = Adiciona Ponto  /  botão direito = Cancela ]."},		
		
		
		//Command Draw Rectangle
		{"cmdRectangle_msg1", "Retângulo: Primeiro Canto..."},
		{"cmdRectangle_msg2", "Retângulo: Outro Canto (Botão Direito para Cancelar)."},
		{"cmdRectangle_msg3", "Já existe uma aresta nesta posição."},
		
		
		//Command Draw Face
		{"cmdFace_msg1", "Face: Primeiro Canto..."},
		{"cmdFace_msg2", "Face: Outro Canto (Botão Direito para Cancelar)."},
		
		
		// Command Snap
		{"cmdSnap_msg1", "A captura foi ativada novamente."},
				
		
		// Command Select
		{"cmdSelect_msg0", "[ Botão Direito = seleção por janela ]"},
		{"cmdSelect_msg1", "[ Botão Direito = seleção individual ]"},
		{"cmdSelect_msg2", "Seleção através de uma linha:  Indique o ponto inicial..."},
		{"cmdSelect_msg3", "Seleção através de uma linha:  Indique o ponto final."},
		{"cmdSelect_msg4", " objetos foram selecionados."},
		{"cmdSelect_msg5", "A linha não intercepta nenhum elemento."},
		{"cmdSelect_msg6", "Seleção por Janela:  Indique o primeiro canto..."},
		{"cmdSelect_msg7", "Seleção por Janela:  Indique o outro canto."},
		{"cmdSelect_msg8", "Todos os elementos foram selecionados."},
		{"cmdSelect_msg9", "Todos as arestas foram selecionadas."},
		{"cmdSelect_msg10", "Todos as faces foram selecionadas."},
		{"cmdSelect_msg11", "Todos os vértices foram selecionados."},
		{"cmdSelect_msg12", "As seleções foram removidas."},
		{"cmdSelect_msg13", "Selecione objetos:  "},
		{"cmdSelect_msg14", " selecionado(s)"},
		{"cmdSelect_msg15", "Selecione as arestas que definem o contorno do furo..."},
		{"cmdSelect_msg16", "[ Botão Direito = cria furo ]."},
		
		
		// Command New
		{"cmdNew_msg1", "Um modelo  [ "},
		{"cmdNew_msg2", " ]  foi criado."},
		{"cmdNew_msg3", "Comando  'Novo Modelo'  cancelado."},
		
		
		// Command Distance
		{"cmdDistance_msg1", "Distância >> Indique o primeiro ponto:  "},
		{"cmdDistance_msg2", "Distância >> Indique o segundo ponto:  "},
		{"cmdDistance_msg3", "O ponto deve ser diferente..."},
		{"cmdDistance_msg4", "Distância = "},
		{"cmdDistance_msg5", "Ponto:  "},
		
		
		// Command Inquiry
		{"cmdInquiry_msg1", "Vértice "},
		{"cmdInquiry_msg2", "Aresta "},
		{"cmdInquiry_msg3", "Face"},
		{"cmdInquiry_msg4", "Comprimento = "},
		{"cmdInquiry_msg5", "Investigando < "},
		{"cmdInquiry_msg6", " > elementos:"},		

		
		// Command Redraw
		{"cmdRedraw_msg1", "Comando: Redesenha."},
		
		
		// Command MakeHole
		{"cmdMakeHole_msg0", "Instruções:" + "\n1- Selecione a face onde o furo será criado. " 
			                 + "\n2- Selecione as arestas que definem o contorno do furo." 
			                 + "\n3- Após a seleção, use o botão direito para finalizar."},
		{"cmdMakeHole_msg1", "Selecione a face onde o furo será criado..."},
		{"cmdMakeHole_msg2", "Selecione as arestas que definem o contorno do furo..."},
		{"cmdMakeHole_msg3", "O furo foi criado."},
		{"cmdMakeHole_msg4", "A seleção não define um poligono fechado. Selecione as arestas no sentido horário ou anti-horário."},
		{"cmdMakeHole_msg5", "Selecione pelo menos 2 objetos."},
		{"cmdMakeHole_msg6", "O objeto selecionado não é uma face."},
		{"cmdMakeHole_msg7", "O furo foi removido."},
		{"cmdMakeHole_msg8", "Desenhe o furo circular."},
		{"cmdMakeHole_msg9", "Instruções:" + "\n1- Selecione a face onde o furo será criado. " 
            + "\n2- Desenhe o furo circular." 
            + "\n3- Após a seleção, use o botão direito para finalizar."},
		
		
		// Command RemoveHole
		{"cmdRemoveHole_msg0", "Dê um clique dentro do furo."},
		{"cmdRemoveHole_msg1", "Furo Removido "},
		{"cmdRemoveHole_msg2", "A região indicada não representa um furo."},
		
		
		// 
		

		

		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}