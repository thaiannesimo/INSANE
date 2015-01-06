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
 * Portuguese version.
 *
 */
public class UiRichPrep_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here

		{"geometry", "Geometria"},	
		{"mesh", "Malha"},
		{"attributes", "Atributos"},			
		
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
		{"gIntFrameGeo", "Geometria:  "},
		{"gIntFrameMesh", "Malha:  "},
		{"gWaitMessage", "Aguarde..."},
		{ "uiShowAxisCoords", "Mostrar Eixos" },

		//Save properties file
		{"cmSavingFile", "Erro gravando arquivo"},


		//Menu File
		{"uiMnuFile", "Arquivo"},
		{"uiItemNew", "Novo"},
		{"uiOpen", "Abrir"},
		{"uiSave", "Salvar"},
		{"uiSave As", "Salvar Como"},
		{"uiClose", "Fechar"},
		{"uiPrint", "Imprimir"},
		{"uiExit", "Sair"},

		//Menu Modify
		{"uiMnuModify", "Modificar"},
		{"uiParallel", "Copiar em 3D"},
		{"uiCopyObj", "Copiar"},
		{"uiMoveObj", "Mover"},
		{"uiMove", "Mover arestas"},
		{"uiMoveNodes", "Mover v\u00e9rtices"},
		{"uiJoin", "Juntar duas arestas"},
		{"uiReflexion", "Espelhar"},
		{"uiRotation", "Rotacionar"},
		{"uiScale", "Escalonar"},
		{"uiStretch", "Esticar / Mover"},
		{"uiRegion", "Criar Regi\u00e3o"},
		{"uiMakeHole", "Inserir furo poligonal"},
		{"uiMakeHoleCir", "Inserir furo circular"},
		{"uiMakeHoleRet", "Inserir furo retangular"},
		{"uiRemoveHole", "Remover furo"},
		{"uiDivide", "Dividir em N partes"},
		{"uiIsoMapping", "Mapeamento isoparamétrico pela divisão da aresta"},
		{"uiDivideFrame", "Dividir elemento de barra"},
		{"uiDivideBoundary", "Dividir contorno de elemento"},
		{"uiBreak", "Quebrar na posi\u00e7\u00e3o indicada"},

		// Menu Model
		{"uiModel", "Modelo"},
		{"uiModel_DataStructute", "Listar a estrutura de dados (V, A, F)"},
		{"uiModel_CheckDate",     "Verificar a consist\u00eancia dos dados"},
		{"uiModel_BuiltFEM",      "Construir o Modelo de Elementos Finitos"},
		{"uiModel_ExportFEM",     "Exportar o Modelo de Elementos Finitos"},


		// Menu Mesh
		{"uiMesh", "Malha"},
		{"uiMesh_SetAttributes", "Definir modelo de an\u00e1lise e atributos..."},
		{"uiMesh_MkMesh", "Gerar malha (fronteiras autom\u00e1ticas)"},
		{"uiMesh_MkBoundary", "Definir fronteira para regi\u00e3o"},
		{"uiMesh_DelBoundary", "Remover fronteira da regi\u00e3o"},
		{"uiMesh_MkRegion2", "Map. Transfinito Lofting"},
		{"uiMesh_MkRegion3", "Map. Transfinito Trilinear"},
		{"uiMesh_MkRegion4", "Map. Transfinito Bilinear"},
		{"uiMesh_L2ToL3OrL4", "Transform. L2 em L3/L4..."},
		{"uiMeshTriangulate", "Dividir regi\u00e3o em tri\u00e2ngulos."},
		{"uiRemoveElem", "Remover n\u00f3 ou elemento"},


		// Menu Node
		{"uiFem_Node", "N\u00f3"},
		{"uiFem_NodeAtt", "Atributos dos n\u00f3s..."},
		{"uiFem_Restraints", "Restri\u00e7\u00f5es..."},
		{"uiFem_PreDisplac", "Deslocamentos pr\u00e9-definidos..."},
		{"uiFem_Spring", "Molas..."},


		// Menu Element
		{"uiFem_Element", "Elemento"},
		{"uiFem_MaterialList", "Definir lista de materiais..."},
		{"uiFem_SectionList", "Definir lista de se\u00e7\u00f5es..."},
		{"uiFem_EndReleases", "Libera\u00e7\u00f5es nas extremidades..."},
		{"uiFem_TempChanges", "Varia\u00e7\u00e3o de temperatura..."},
		{"uiFem_PreStrains",  "Deforma\u00e7\u00f5es pr\u00e9-definidas..."},
		{"uiFem_IniEquiNodeForces", "For\u00e7a nodal equivalente inicial..."},
		{"uiFem_ElasticConnec", "Conec\u00e7\u00f5es el\u00e1ticas..."},
		{"uiFem_ElemAtt", "Atributos do elemento..."},


		// Menu Load
		{"uiFem_Load", "Cargas"},
		{"uiFem_Combin",   "Definir carregamentos e combina\u00e7\u00f5es..."},
		{"uiFem_NForces",  "Aplicar cargas concentradas no n\u00f3"},
		{"uiFem_ECForces", "Aplicar cargas concentradas em elementos de barra"},
		{"uiFem_PECForces", "Aplicar cargas concentradas em arestas de elementos planos"},		
		{"uiFem_EDForces", "Aplicar cargas de linha em elementos de barra"},
		{"uiFem_PEDForces", "Aplicar cargas de linha em arestas de elementos planos"},
		{"uiFem_EPlnLoad", "Aplicar cargas de linha em elementos planos"},
		{"uiFem_ESForces", "Aplicar cargas de \u00e1rea em elementos planos"},
		{"uiFem_EPtForces", "Aplicar cargas concentradas no interior de elementos planos"},

		// Menu Break
		{"uiMnuBreak", "Quebrar"},
		{"uiBreakAt", "a aresta no v\u00e9rtice indicado."},
		{"uiBreakRelative", "a aresta na posi\u00e7\u00e3o indicada..."},
		{"uiBreakAtLineInters", "na interse\u00e7\u00e3o de duas arestas."},

		//Menu Inquiry
		{"uiMnuInquiry", "Investigar"},
		{"uiDistance", "Verificar dist\u00e2ncia entre v\u00e9rtices"},
		{"uiSelectElement", "Informa\u00e7\u00f5es sobre o objeto selecionado"},
		{"uiPlanarSubdivision", "Listar dados do modelo..."},

		//Menu Window
		{"uiMnuWindow", "Janela"},
		{"uiCascade", "Cascata"},
		{"uiTile", "Lado a Lado"},

		// Menu Settings
		{"uiMnuSettings", "Atribuir"},
		{"uiShowAxis", "Eixos XYZ"},
		{"uiToolBars", "Barras de Ferramentas"},
		{"uiGridSpacing", "Grade"},
		{"uiDrawingArea", "\u00c1rea de desenho" },
		{"uiVEF", "V\u00e9rtices / Arestas / Faces" },
		{"uiFVEF", "V\u00e9rtices / Arestas" },
		{"uiColors", "Cores"},

		// Menu Draw
		{"uiMnuDraw", "Desenhar"},
		{"uiBuildUpStructures", "Estruturas"},
		{"uiVertex", "Ponto"},
		{"uiEdge", "Linha"},
		{"uiFace", "Regi\u00e3o Retangular"},
		{"uiFaceC", "Regi\u00e3o Circular"},
		{"uiPolyline", "MultiLinha"},
		{"uiRectangle", "Ret\u00e2ngulo"},
		{"uiQuadraticCurve", "Curva Quadr\u00e1tica"},
		{"uiCubicCurve", "Curva C\u00fabica"},
		{"uiL3Curve", "Curva L3"},
		{"uiL4Curve", "Curva L4"},
		{"uiCircle", "C\u00edrculo"},
		{"uiArc", "Arco (Centro, In\u00edcio, Fim)"},
		{"uiFSphericalD", "Domo Esf\u00e9rico Reticulado"},
		{"uiFCylindricalShell", "Cil\u00edndro Reticulado"},
		{"uiBeam", "Viga"},
		{"uiGrid", "Grelha"},
		{"uiZPlane", "Fixar Z= "},
		{"uiPFrame", "P\u00f3rtico Plano"},
		{"uiSFrame", "P\u00f3rtico Espacial"},
		{"uiPTruss", "Treli\u00e7a Pratt"},
		{"uiRPTruss", "Treli\u00e7a Pratt Retangular"},
		{"uiHTruss", "Treli\u00e7a Howe"},
		{"uiRHTruss", "Treli\u00e7a Howe Retangular"},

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
		{"uiSelectBoundary", "Selecionar fronteira"},
		{"uiSelectByLine", "Atrav\u00e9s de uma linha"},
		{"uiSelectByWindow", "Atrav\u00e9s de uma janela"},
		{"uiSelectByName", "Atrav\u00e9s do nome"},
		{"uiSelectAllFaces", "Todas as regi\u00f5es"},
		{"uiSelectAllEdges", "Todas as arestas"},
		{"uiSelectAllVertex", "Todos os v\u00e9rtices"},
		{"uiSelectAllNodes", "Todos os n\u00f3s"},
		{"uiSelectAllBarElem", "Todos os elem. de barra"},
		{"uiSelectAllParElem", "Todos os elem. planos"},
		{"uiSelectAllBoundary", "Todas as fronteiras"},
		{"uiSelectAll", "Todos os elementos"},
		{"uiUnselectAll", "Remove sele\u00e7\u00e3o"},

		// Menu View
		{"uiMnuView", "Vista"},
		{"uiAddView", "Adiciona uma vista"},
		{"uiModelsAndViews", "Modelos e Vistas..."},
		{"uiShowSelected", "Mostrar apenas os selecionados"},
		{"uiHideSelected", "Esconde os selecionados"},
		{"uiShowAll", "Mostra todos"},
		{"uiPan", "Mover"},
		{"uiWindow", "Aproximar com janela"},
		{"uiIn", "Aproximar mais"},
		{"uiOut", "Afastar"},
		{"uiExtents", "Enquadrar nos extremos"},
		{"uiAll", "Enquadrar nos limites"},
		{"uiLast", "\u00daltima aproxima\u00e7\u00e3o"},
		{"uiRedraw", "Redesenha"},
		{"uiProjectionXY", "Proje\u00e7\u00e3o no plano XY"},
		{"uiProjectionXZ", "Proje\u00e7\u00e3o no plano XZ"},
		{"uiProjectionYZ", "Proje\u00e7\u00e3o no plano YZ"},
		{"uiIsometricSWView", "Perspectiva SW"},
		{"uiIsometricSEView", "Perspectiva SE"},
		{"uiRotateinXaxis", "Rota\u00e7\u00e3o no eixo X"},
		{"uiRotateinYaxis", "Rota\u00e7\u00e3o no eixo Y"},
		{"uiRotateinZaxis", "Rota\u00e7\u00e3o no eixo Z"},
		{"uiTransfor", "Transforma\u00e7\u00f5es..."},
		{"uiAngIncr", "Incremento do \u00e2ngulo"},
		{"uiViewScale", "Escalonar"},
		{"uiViewSpin", "Rotacionar no plano XY"},
		{"uiViewRotation", "Rotacionar"},


		// ToolBars
		{"uiFileToolBar", "Arquivo"},
		{"uiSelectToolBar", "Sele\u00e7\u00e3o"},
		{"uiZoomToolBar", "Ampliar"},
		{"uiViewToolBar", "Vista"},
		{"uiDrawToolBar", "Desenho"},
		{"uiModifyToolBar", "Modificar"},
		{"uiInquiryToolBar", "Investigar"},
		{"uiSettingsToolBar", "Atribuir"},
		{"uiWorkPlaneToolBar", "Plano de Trabalho"},
		{"uiSecMatToolBar", "Se\u00e7\u00f5es/Materiais"},


		// ToolBars Show
		{"uiShowNodeLabels", "Mostrar identificador dos n\u00f3s."},
		{"uiShowNodeCoords", "Mostrar coordenadas dos n\u00f3s."},
		{"uiShowElementCoords", "Mostrar identificador dos elementos."},
		{"uiShowAxisCoords", "Mostrar eixo local do elemento."},
		{"uiShowSectionId", "Mostrar identificador das se\u00e7\u00f5es transversais."},


		//------------------------------------------------------------------------------
		//                          Buttons
		//------------------------------------------------------------------------------		

		// Buttons Ok / Cancel
		{"btnOk", "Aceitar"},
		{"btnCancel", "Cancelar"},
		{"btnApply", "Aplicar"},
		{"btnUpdate", "Atualizar"},
		{"btnClose", "Fechar"},
		{"btnExample", "Exemplo"},
		{"btnChangeColor", "Alterar..."},
		{"btnNew", "Novo..."},
		{"btnModify", "Modificar..."},
		{"btnRemove", "Remover"},
		{"btnRemove...", "Remover..."},
		{"btnRemovePtLoad", "Remover carga pontual"},
		{"btnAdd", "Adicionar"},
		{"btnAdd...", "Adicionar..."},
		{"btnAddPtLoad", "Adicionar carga pontual"},
		{"btnCoords...", "X,Y,Z..."},
		{"btnClearLoads...", "Limpar..."},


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
		{"dlgAlertMsg2", "Um valor n\u00e3o \u00e9 v\u00e1lido. Verifique!"},
		{"dlgErrorMsg", "Mensagem de Erro"},
		{"dlgInfoMsg", "Informa\u00e7\u00e3o"},
		{"dlgSelectMsg", "Selecione alguns elementos."},
		{"dlgSelectFramedEl", "Selecione alguns elementos de barra."},
		{"dlgSelectEl", "Selecione elementos de barra."},
		{"dlgSelectPlaneEl", "Selecione alguns elementos planos."},
		{"dlgSelect1PlaneEl", "Selecione apenas um elemento plano."},
		{"dlgSelectNode", "Selecione alguns n\u00f3s."},
		{"dlgSelectFace", "Selecione duas faces para criar um furo."},
		{"dlgSelectHole", "Selecione o furo a ser removido."},
		{"dlgExistFace", "J\u00e1 existe uma face ou furo dentro desta regi\u00e3o."},

		{"NotImplemented", "Este recurso ainda n\u00e3o foi implementado."},
		{"dlgExistModel", "Um modelo com o mesmo nome j\u00e1 est\u00e1 aberto!"},
		{"dlgSelectEdge", "Selecione a aresta a ser dividida." }, //INCLUSÃO

		//Bug report dialog
		{"bug1", "Para fazer coment\u00e1rios e sugest\u00f5es ou relatar erros, por favor envie um e-mail para:"},
		{"bug2", "Relatar Erro INSANE"},

		//AboutDialog
		{"aboutClose", "Fechar"},
		{"aboutTitle", "Sobre o INSANE"},

		// Dialog NewStartMenuDialog
		{"dlgNSMDTitle", "Novo Projeto"},

		// Model Name Dialog
		{"dlgModelName_msg0", "Nova pasta e novo modelo geom\u00e9trico"},
		{"dlgModelName_msg1", "Modelo "},
		{"dlgModelName_msg2", "Nome"},
		{"dlgModelName_msg3", "J\u00e1 existe um modelo com este nome."},
		{"dlgModelName_msg4", "Malha "},
		{"dlgModelName_msg5", "Sem Nome"},
		{"dlgModelName_msg6", "O arquivo n\u00e3o pode ser aberto como modelo reticulado."},
		{"dlgModelName_msg7", "O arquivo j\u00e1 existe."},

		// Mirror Dialog
		{"dlgMirror_msg1", "Espelhar"},
		{"dlgMirror_msg2", "Posicionar espelho no eixo"},
		{"dlgMirror_msg3", "Apagar objetos selecionados."},
		{"dlgMirror_msg4", "Plano do Espelho"},
		{"dlgMirror_msg5", "Detalhes"},


		// Work Plane Dialog
		{"dlgWorkPlane_msg1", "Plano de Desenho"},
		{"dlgWorkPlane_msg2", "Posicionar o plano em"},
		{"dlgWorkPlane_msg3", "Desenhar no plano"},
		{"dlgWorkPlane_msg4", "Detalhes"},


		// Rotate Dialog
		{"dlgRotate_msg1", "Rotacionar"},
		{"dlgRotate_msg2", "\u00c2ngulo de rota\u00e7\u00e3o:"},
		{"dlgRotate_msg3", "Apagar objetos selecionados."},
		{"dlgRotate_msg4", "Eixo de rota\u00e7\u00e3o"},
		{"dlgRotate_msg5", "Posi\u00e7\u00e3o do eixo"},
		{"dlgRotate_msg6", "Detalhes"},
		{"dlgRotate_msg7", "graus"},

		// Scale Dialog
		{"dlgScale_msg1", "Escalar"},
		{"dlgScale_msg2", "Fator de escala"},
		{"dlgScale_msg3", "Ponto base"},
		{"dlgScale_msg4", "Escala Uniforme"},

		// ModelSelection Dialog
		{"dlgMdlSelect_msg1", "Modelos e Vistas"},
		{"dlgMdlSelect_msg2", "O modelo atual \u00e9  "},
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
		{"dlgMdlSelect_msg20", "Op\u00e7\u00f5es"},
		{"dlgMdlSelect_btn1", "Nova Vista..."},
		{"dlgMdlSelect_btn2", "Para Frente"},
		{"dlgMdlSelect_btn3", "Renomear..."},
		{"dlgMdlSelect_btn4", "Fechar Vista"},
		{"dlgMdlSelect_btn5", "Fechar Todas"},
		{"dlgMdlSelect_btn6", "Fechar Modelo"},
		{"dlgMdlSelect_btn7", "Novo Modelo..."},


		// FrameGenerator Dialog
		{"dlgFrameGen_msg1", "Gerador de P\u00f3rtico"},
		{"dlgFrameGen_msg2", "N\u00famero de Colunas"},
		{"dlgFrameGen_msg3", "N\u00famero de N\u00edveis"},
		{"dlgFrameGen_msg4", "N\u00famero de planos Z"},
		{"dlgFrameGen_msg5", "Largura"},
		{"dlgFrameGen_msg6", "Altura"},
		{"dlgFrameGen_msg7", "Profundidade"},
		{"dlgFrameGen_msg8", "Caracter\u00edsticas"},
		{"dlgFrameGen_msg9", "Posicionar em"},
		{"dlgFrameGen_msg10", "P\u00f3rtico Plano"},
		{"dlgFrameGen_msg11", "P\u00f3rtico Espacial"},
		{"dlgFrameGen_msg12", "Exemplo"},


		// GridGenerator Dialog
		{"dlgGridGen_msg1", "Desenha uma grelha"},
		{"dlgGridGen_msg2", "dividir em"},
		{"dlgGridGen_msg3", "dividir em"},
		{"dlgGridGen_msg4", "Lx"},
		{"dlgGridGen_msg5", "Lz"},
		{"dlgGridGen_msg6", "Caracter\u00edsticas"},
		{"dlgGridGen_msg7", "Posicionar em"},
		{"dlgGridGen_msg8", "partes.  Esp X ="},
		{"dlgGridGen_msg9", "partes.  Esp Z ="},
		{"dlgGridGen_msg10", "Criar regi\u00f5es entre arestas."},
		{"dlgGridGen_msg11", "Atualizar Esp."},


		// LimitsSetting Dialog
		{"dlgLimDialog_msg0", "\u00c1rea de Desenho"},
		{"dlgLimDialog_msg1", "Limites do desenho"},
		{"dlgLimDialog_msg2", "X inicial"},
		{"dlgLimDialog_msg3", "Y inicial"},
		{"dlgLimDialog_msg4", "Largura"},
		{"dlgLimDialog_msg5", "Altura"},
		{"dlgLimDialog_msg6", "Cores"},
		{"dlgLimDialog_msg7", "Grade"},
		{"dlgLimDialog_msg8", "Fundo"},


		// Grid Dialog
		{"dlgGrid_msg1", "Grade"},
		{"dlgGrid_msg2", "Dimens\u00f5es da grade"},
		{"dlgGrid_msg3", "Cor"},
		{"dlgGrid_msg4", "Largura"},
		{"dlgGrid_msg5", "Altura"},


		// Axis Dialog
		{"dlgAxis_msg1", "Eixos XYZ"},
		{"dlgAxis_msg2", "Vis\u00edvel"},
		{"dlgAxis_msg3", "Posi\u00e7\u00e3o"},
		{"dlgAxis_msg4", "No baricentro do modelo"},
		{"dlgAxis_msg5", "Tamanho"},
		{"dlgAxis_msg6", "Caracter\u00edsticas"},


		// Colors Dialog
		{"dlgColors_msg1", "Atribui\u00e7\u00e3o de Cores"},
		{"dlgColors_msg2",  "Cores"},
		{"dlgColors_msg3",  "Elementos"},
		{"dlgColors_msg4",  " V\u00e9rtices"},
		{"dlgColors_msg5",  " Pontos de Controle"},
		{"dlgColors_msg6",  " Arestas"},
		{"dlgColors_msg7",  " Faces Fechadas"},
		{"dlgColors_msg8",  " Id Faces"},
		{"dlgColors_msg9",  " \u00c1rea de desenho"},
		{"dlgColors_msg10", " Grade"},
		{"dlgColors_msg11", " Sele\u00e7\u00f5es"},
		{"dlgColors_msg12", " Faces Abertas"},


		// BreakAt Dialog
		{"dlgBreakAt_msg0", "Quebrar a aresta "},
		{"dlgBreakAt_msg1", "Inserir"},
		{"dlgBreakAt_msg2", "Informa\u00e7\u00f5es"},
		{"dlgBreakAt_msg3", "Caracter\u00edsticas"},
		{"dlgBreakAt_msg4", "Comprimento"},
		{"dlgBreakAt_msg5", "In\u00edcio"},
		{"dlgBreakAt_msg6", "Fim"},
		{"dlgBreakAt_msg7", "Dist\u00e2ncia"},
		{"dlgBreakAt_msg8", "Meio"},
		{"dlgBreakAt_msg9", "Refer\u00eancia"},
		{"dlgBreakAt_msg10", "V\u00e9rtice Inicial"},
		{"dlgBreakAt_msg11", "V\u00e9rtice Final"},
		{"dlgBreakAt_msg12", "Dist\u00e2ncia relativa > comprimento da aresta."},
		{"dlgBreakAt_msg13", "O valor n\u00e3o \u00e9 v\u00e1lido. Verifique."},
		{"dlgBreakAt_msg14", "A aresta foi quebrada."},
		{"dlgBreakAt_msg15", "Selecione a aresta a ser quebrada."},
		{"dlgBreakAt_msg16", "Quebrar esta aresta na interse\u00e7\u00e3o."},
		{"dlgBreakAt_msg17", "Selecione a aresta a ser quebrada e um v\u00e9rtice sobre a mesma."},

		// OffSet Dialog
		{"dlgOffSet_msg1", "C\u00f3pia Paralela"},
		{"dlgOffSet_msg2", "Dist\u00e2ncia (+/-)"},
		{"dlgOffSet_msg3", "Num. de c\u00f3pias"},
		{"dlgOffSet_msg4", "Caracter\u00edsticas"},
		{"dlgOffSet_msg5", "C\u00f3pia paralela:  Eixo [ " },
		{"dlgOffSet_msg6", " ]  /  Dist\u00e2ncia [ " },
		{"dlgOffSet_msg7", "v\u00e9rtices sobrepostos em arestas."},
		{"dlgOffSet_msg8", "Eixo"},


		// Divide Dialog
		{"dlgDivide_msg1", "Dividir"},
		{"dlgDivide_msg2", "Segmentos"},
		{"dlgDivide_msg3", "Dividir em"},
		{"dlgDivide_msg4", "Caracter\u00edsticas"},
		{"dlgDivide_msg5", "Apenas inserir v\u00e9rtices"},
		{"dlgDivide_msg6", "Quebrar nas interse\u00e7\u00f5es"},
		{"dlgDivide_msg7", "O valor n\u00e3o \u00e9 um inteiro."},


		// DivideInL3OrL4 Dialog
		{"dlgL3OrL4_msg1", "Tranformar L2"},
		{"dlgL3OrL4_msg2", "Novo elemento"},
		{"dlgL3OrL4_msg3", "com 3 n\u00f3s"},
		{"dlgL3OrL4_msg4", "com 4 n\u00f3s"},
		{"dlgL3OrL4_msg5", "O elemento selecionado n\u00e3o \u00e9 um L2!"},


		// Draw Circle Dialog
		{"dlgCircle_msg1", "C\u00edrculo"},
		{"dlgCircle_msg2", "Raio ="},
		{"dlgCircle_msg3", "Dimens\u00e3o"},


		// Draw Rectangle Dialog
		{"dlgRectangle_msg1", "Ret\u00e2ngulo"},
		{"dlgRectangle_msg2", "Dimens\u00f5es"},
		{"dlgRectangle_msg3", "Largura"},
		{"dlgRectangle_msg4", "   Altura"},


		// Analisys Model Dialog
		{"dlgAnalysis_msg0", "Modelo de An\u00e1lise"},
		{"dlgAnalysis_msg1", "Viga"},
		{"dlgAnalysis_msg2", "P\u00f3rtico Plano"},
		{"dlgAnalysis_msg3", "Treli\u00e7a Plana"},
		{"dlgAnalysis_msg4", "Grelha"},
		{"dlgAnalysis_msg5", "P\u00f3rtico Espacial"},
		{"dlgAnalysis_msg6", "Treli\u00e7a Espacial"},
		{"dlgAnalysis_msg7", "Estado Plano de Tens\u00e3o"},
		{"dlgAnalysis_msg8", "Estado Plano de Deforma\u00e7\u00e3o"},
		{"dlgAnalysis_msg9", "Axisim\u00e9trico"},
		{"dlgAnalysis_msg10", "P\u00f3rtico Espacial de Euler"},
		{"dlgAnalysis_msg11", "P\u00f3rtico Espacial de Timoshenko"},
		{"dlgAnalysis_msg12", "Placa Espessa de Reissner Mindlin "},
		{"dlgAnalysis_msg13", "Placa Fina de Reissner Mindlin com Integra\u00e7\u00e3o Reduzida"},
		{"dlgAnalysis_msg14", "Placa Fina de Reissner Mindlin com Integra\u00e7\u00e3o Seletiva"},
		{"dlgAnalysis_msg15", "Placa Fina de Reissner Mindlin com Deforma\u00e7\u00e3o de Cisalhamento Imposta"},
		{"dlgAnalysis_msg16", "Placa Fina de Reissner Mindlin com Heterosis"},
		{"dlgAnalysis_msg17", "Placa Fina de Reissner Mindlin com Heterosis e Integra\u00e7\u00e3o Reduzida"},
		{"dlgAnalysis_msg18", "Placa Fina de Kirchhoff com elemento MZC e Integra\u00e7\u00e3o Num\u00e9rica"},
		{"dlgAnalysis_msg19", "Placa Fina de Kirchhoff com elemento MZC e Integra\u00e7\u00e3o Anal\u00edtica"},
		{"dlgAnalysis_msg20", "Placa Fina de Kirchhoff com elemento BFS e Integra\u00e7\u00e3o Num\u00e9rica"},
		{"dlgAnalysis_msg21", "Placa Fina de Kirchhoff com elemento BFS e Integra\u00e7\u00e3o Anal\u00edtica"},
		{"dlgAnalysis_msg22", "Placa Fina de Kirchhoff com elemento CKZ e Integra\u00e7\u00e3o Num\u00e9rica"},
		{"dlgAnalysis_msg23", "Placa Fina de Kirchhoff com elemento CKZ e Integra\u00e7\u00e3o Anal\u00edtica"},
		{"dlgAnalysis_msg24", "Placa Fina de Kirchhoff com elemento Cowper e Integra\u00e7\u00e3o Num\u00e9rica"},
		{"dlgAnalysis_msg25", "Placa Fina de Kirchhoff com elemento Cowper e Integra\u00e7\u00e3o Anal\u00edtica"},
		{"dlgAnalysis_msg26", "Linha Reta 1D"},
		{"dlgAnalysis_msg27", "Linha Reta 2D"},
		{"dlgAnalysis_msg28", "Linha Reta 3D"},
		{"dlgAnalysis_msg29", "S\u00f3lido"},
		{"dlgAnalysis_msg30", "Estado Plano de Tens\u00e3o em Meio Cont\u00ednuo Micropolar"},
		{"dlgAnalysis_msg31", "Estado Plano de Deforma\u00e7\u00e3o em Meio Cont\u00ednuo Micropolar"},

		{"dlgAnalysis_msg1001", "P\u00f3rtico Espacial de Timoshenko + Placa Espessa de Reissner Mindlin"},
		{"dlgAnalysis_msg1002", "P\u00f3rtico Espacial de Euler + Placa Fina de Kirchhoff com elemento MZC"},
		{"dlgAnalysis_msg1003", "P\u00f3rtico Plano + Estado Plano de Tens\u00e3o"},

		{"dlgAnalysis_msg99", "Para o modelo de an\u00e1lise: "},
		{"dlgAnalysis_msg100", "\nn\u00e3o \u00e9 poss\u00edvel combinar elementos."},
		{"dlgAnalysis_msg101", "\n\nRemova os elementos de barra."},
		{"dlgAnalysis_msg102", "\n\nRemova os elementos planos."},
		{"dlgAnalysis_msg103", "\no Modelo precisa ter elementos de barra e elementos planos."},

		{"dlgAnalysis_msg104", "Os elementos encontrados na malha n\u00e3o s\u00e3o"
				+ "\nv\u00e1lidos para esse Modelo de An\u00e1lise."},

				{"dlgAnalysis_msg105", "\n\nEscolha outro Modelo de An\u00e1lise ou refa\u00e7a a malha"
						+ "\ncom elementos do tipo: "}, 

						{"dlgAnalysis_msg201", "Grupo de elementos"},
						{"dlgAnalysis_msg202", "Elementos de Barra"},
						{"dlgAnalysis_msg203", "Placas de Reissner Mindlin"},
						{"dlgAnalysis_msg204", "Placas de Kirchhoff"},
						{"dlgAnalysis_msg205", "Elementos Planos"},
						{"dlgAnalysis_msg206", "Elementos Unidimensionais"},
						{"dlgAnalysis_msg207", "Elementos Combinados"},

						{"dlgAnalysis_msg301", "Tipos de An\u00e1lise"},
						{"dlgAnalysis_msg302", "Verificar  Solu\u00e7\u00e3o x Modelo de An\u00e1lise"},

						{"dlgAnalysis_msg401", "Modelo de An\u00e1lise do Elemento"},



						// Vertex, Edge, Face Dialog
						{"dlgVEF_msg0", "Configura\u00e7\u00e3o dos elementos"},
						{"dlgVEF_msg1", "V\u00e9rtices / N\u00f3s"},
						{"dlgVEF_msg2", "Arestas / Barras"},
						{"dlgVEF_msg3", "Faces / Elem."},
						{"dlgVEF_msg4", "Id ligado"},
						{"dlgVEF_msg5", "Mostrar coordenadas"},
						{"dlgVEF_msg6", "Selecion\u00e1vel"},
						{"dlgVEF_msg7", "Mostrar pts de controle"},
						{"dlgVEF_msg8", "Nenhum"},
						{"dlgVEF_msg9", "Transparente"},
						{"dlgVEF_msg10", "Opaco"},
						{"dlgVEF_msg11", "Tam. Fonte"},
						{"dlgVEF_msg12", "Tam. Marca"},
						{"dlgVEF_msg13", "Preenchim."},
						{"dlgVEF_msg14", "Cor dos V\u00e9rtices / N\u00f3s"},
						{"dlgVEF_msg15", "Cor das Arestas / Barras"},
						{"dlgVEF_msg16", "Cor das Faces / Elementos"},
						{"dlgVEF_msg17", "Algum tamanho de fonte n\u00e3o \u00e9 v\u00e1lido. Verifique."},
						{"dlgVEF_msg18", "Incrementos"},

						// Node Attributes Dialog
						{"dlgNodeAttr_msg0", "Atributos dos N\u00f3s"},
						{"dlgNodeAttr_msg1", "Restri\u00e7\u00f5es"},
						{"dlgNodeAttr_msg2", "Mola"},
						{"dlgNodeAttr_msg3", "Massa"},
						{"dlgNodeAttr_msg4", "Amortecimento"},
						{"dlgNodeAttr_msg5", "Desloc Prescritos"},
						{"dlgNodeAttr_msg6", "\u00c2ngulo"},
						{"dlgNodeAttr_msg7", "Impedir deslocamento na dire\u00e7\u00e3o do eixo X"},
						{"dlgNodeAttr_msg8", "Impedir deslocamento na dire\u00e7\u00e3o do eixo Y"},
						{"dlgNodeAttr_msg9", "Impedir deslocamento na dire\u00e7\u00e3o do eixo Z"},
						{"dlgNodeAttr_msg10", "Impedir rota\u00e7\u00e3o em torno do eixo X"},
						{"dlgNodeAttr_msg11", "Impedir rota\u00e7\u00e3o em torno do eixo Y"},
						{"dlgNodeAttr_msg12", "Impedir rota\u00e7\u00e3o em torno do eixo Z"},
						{"dlgNodeAttr_msg13", "Kx:  coef. de mola \u00e0 transla\u00e7\u00e3o em X"},
						{"dlgNodeAttr_msg14", "Ky:  coef. de mola \u00e0 transla\u00e7\u00e3o em Y"},
						{"dlgNodeAttr_msg15", "Kz:  coef. de mola \u00e0 transla\u00e7\u00e3o em Z"},
						{"dlgNodeAttr_msg16", "Krx:  coef. de mola \u00e0 rota\u00e7\u00e3o em X"},
						{"dlgNodeAttr_msg17", "Kry:  coef. de mola \u00e0 rota\u00e7\u00e3o em Y"},
						{"dlgNodeAttr_msg18", "Krz:  coef. de mola \u00e0 rota\u00e7\u00e3o em Z"},
						{"dlgNodeAttr_msg19", "Dx:  deslocamento X"},
						{"dlgNodeAttr_msg20", "Dy:  deslocamento Y"},
						{"dlgNodeAttr_msg21", "Dz:  deslocamento Z"},
						{"dlgNodeAttr_msg22", "Rx: rota\u00e7\u00e3o em X"},
						{"dlgNodeAttr_msg23", "Ry: rota\u00e7\u00e3o em Y"},
						{"dlgNodeAttr_msg24", "Rz: rota\u00e7\u00e3o em Z"},
						{"dlgNodeAttr_msg25", "Msx:  dire\u00e7\u00e3o X"},
						{"dlgNodeAttr_msg26", "Msy:  dire\u00e7\u00e3o Y"},
						{"dlgNodeAttr_msg27", "Msz:  dire\u00e7\u00e3o Z"},
						{"dlgNodeAttr_msg28", "Msrx: rota\u00e7\u00e3o em X"},
						{"dlgNodeAttr_msg29", "Msry: rota\u00e7\u00e3o em Y"},
						{"dlgNodeAttr_msg30", "Msrz: rota\u00e7\u00e3o em Z"},
						{"dlgNodeAttr_msg31", "Cx:  dire\u00e7\u00e3o X"},
						{"dlgNodeAttr_msg32", "Cy:  dire\u00e7\u00e3o Y"},
						{"dlgNodeAttr_msg33", "Cz:  dire\u00e7\u00e3o Z"},
						{"dlgNodeAttr_msg34", "Crx: rota\u00e7\u00e3o em X"},
						{"dlgNodeAttr_msg35", "Cry: rota\u00e7\u00e3o em Y"},
						{"dlgNodeAttr_msg36", "Crz: rota\u00e7\u00e3o em Z"},
						{"dlgNodeAttr_msg37", "x / X: \u00e2ngulo entre eixo x local e X Global"},
						{"dlgNodeAttr_msg38", "y / Y: \u00e2ngulo entre eixo y local e Y Global"},
						{"dlgNodeAttr_msg39", "z / Z: \u00e2ngulo entre eixo z local e Z Global"},
						{"dlgNodeAttr_msg40", "Wxx: curvatura em X"},
						{"dlgNodeAttr_msg41", "Wxy: curvatura de tor\u00e7\u00e3o"},
						{"dlgNodeAttr_msg42", "Wyy: curvatura em Y"},
						{"dlgNodeAttr_msg43", "Curvaturas"},


						// Cross Section Dialog
						{"dlgCrossSec_msg0", "Se\u00e7\u00e3o Transversal"},
						{"dlgCrossSec_msg1", "Lista de Se\u00e7\u00f5es"},
						{"dlgCrossSec_msg2", "Propriedades"},
						{"dlgCrossSec_msg3", "Op\u00e7\u00f5es"},
						{"dlgCrossSec_msg4", "Nome"},
						{"dlgCrossSec_msg5", "Se\u00e7\u00e3o"},
						{"dlgCrossSec_msg6", "Remover a se\u00e7\u00e3o:  "},
						{"dlgCrossSec_msg7", "Nova se\u00e7\u00e3o"},
						{"dlgCrossSec_msg8", "J\u00e1 existe uma se\u00e7\u00e3o com este nome."},
						{"dlgCrossSec_msg9", "Tipo"},
						{"dlgCrossSec_msg10", "Gen\u00e9rica"},
						{"dlgCrossSec_msg11", "Retangular"},
						{"dlgCrossSec_msg12", "Discreta"},
						{"dlgCrossSec_msg13", "Espessura"},
						{"dlgCrossSec_msg14", "Camadas"},
						{"dlgCrossSec_msg15", "Op\u00e7\u00f5es"},
						{"dlgCrossSec_msg16", "Se\u00e7\u00e3o gen\u00e9rica."},
						{"dlgCrossSec_msg17", "Se\u00e7\u00e3o ret\u00e2ngular ( b e h = ? )"},
						{"dlgCrossSec_msg18", "Se\u00e7\u00e3o circular ( R = ? )"},
						{"dlgCrossSec_msg19", "Se\u00e7\u00e3o tipo I ( bf, tf, d, tw = ? )"},
						{"dlgCrossSec_msg20", "Se\u00e7\u00e3o gerada atrav\u00e9s de um editor."},
						{"dlgCrossSec_msg21", "Se\u00e7\u00e3o com apenas uma camada ( t = ? )."},
						{"dlgCrossSec_msg22", "Se\u00e7\u00e3o com v\u00e1rias camadas ( t = t1+t2+...tn )."},
						{"dlgCrossSec_msg23", "Dimens\u00f5es"},
						{"dlgCrossSec_msg24", "Circular"},
						{"dlgCrossSec_msg25", "Perfil I"},
						{"dlgCrossSec_msg26", "Nenhuma"},
						{"dlgCrossSec_msg27", "Nome ligado"},
						{"dlgCrossSec_msg28", "A lista de se\u00e7\u00f5es foi atualizada."},
						{"dlgCrossSec_msg29", "Se\u00e7\u00e3o para microplanos"},
						{"dlgCrossSec_msg30", "Microplanos"},




						// Section Generic Dialog
						{"dlgSecGeneric_msg1", "Area da se\u00e7\u00e3o"},
						{"dlgSecGeneric_msg2", "Mom. de In\u00e9rcia \u00e0 tors\u00e3o ( Ix )"},
						{"dlgSecGeneric_msg3", "Mom. de In\u00e9rcia \u00e0 flex\u00e3o y ( Iy )"},
						{"dlgSecGeneric_msg4", "Mom. de In\u00e9rcia \u00e0 flex\u00e3o z ( Iz )"},
						{"dlgSecGeneric_msg5", "Altura da se\u00e7\u00e3o"},
						{"dlgSecGeneric_msg6", "Fator de forma Y"},
						{"dlgSecGeneric_msg7", "Fator de forma Z"},


						// Section Thickness Dialog
						{"dlgSecThickness_msg1", "Espessura"},


						// Section Microplane Dialog
						{"dlgSecMicroplane_msg1", "Num Microplanos"},
						{"dlgSecMicroplane_msg2", "Raio"},
						{"dlgSecMicroplane_msg3", "Espessura"},


						// Section Layers Dialog
						{"dlgSecLayers_msg1", "C"},
						{"dlgSecLayers_msg2", "Camadas"},
						{"dlgSecLayers_msg3", "Escolha..."},


						// Material Dialog
						{"dlgMaterial_msg0", "Material"},
						{"dlgMaterial_msg1", "Meio material"},
						{"dlgMaterial_msg2", "Inclu\u00eddo no modelo"},
						{"dlgMaterial_msg3", "Propriedades"},
						{"dlgMaterial_msg4", "Op\u00e7\u00f5es"},
						{"dlgMaterial_msg5", "Descri\u00e7\u00e3o"},
						{"dlgMaterial_msg6", "Valor"},
						{"dlgMaterial_msg7", "Remover o material:  "},
						{"dlgMaterial_msg8", "Novo material"},
						{"dlgMaterial_msg9", "Nome"},
						{"dlgMaterial_msg10", "J\u00e1 existe um material com este nome."},
						{"dlgMaterial_msg11", "Esse campo precisa de um n\u00famero real."},
						{"dlgMaterial_msg12", "Ainda n\u00e3o definidos."},
						{"dlgMaterial_msg13", "Os materiais ainda n\u00e3o foram definidos!"},
						{"dlgMaterial_msg14", "Este material est\u00e1 definido em algumas se\u00e7\u00f5es."},
						{"dlgMaterial_msg15", "Nenhum"},


						// Loading Dialog
						{"dlgLoading_msg0", "Carregamentos e Combina\u00e7\u00f5es"},
						{"dlgLoading_msg1", "Nome/Descri\u00e7\u00e3o"},
						{"dlgLoading_msg2", "Escolha..."},
						{"dlgLoading_msg3", "Op\u00e7\u00f5es"},
						{"dlgLoading_msg4", "Remover carregamento:  "},
						{"dlgLoading_msg5", "<< Nenhum >>"},
						{"dlgLoading_msg6", "Peso Pr\u00f3prio"},
						{"dlgLoading_msg7", "Permanente"},
						{"dlgLoading_msg8", "Sobrecarga"},
						{"dlgLoading_msg9", "Vento"},
						{"dlgLoading_msg10", "Din\u00e1mico"},
						{"dlgLoading_msg11", "Terremoto"},
						{"dlgLoading_msg12", "Neve"},
						{"dlgLoading_msg13", "Outro"},
						{"dlgLoading_msg14", "Combina\u00e7\u00f5es"},
						{"dlgLoading_msg15", "Nova combina\u00e7\u00e3o"},
						{"dlgLoading_msg16", "Nome"},
						{"dlgLoading_msg17", "Comb "},
						{"dlgLoading_msg18", "J\u00e1 existe uma combina\u00e7\u00e3o com este nome."},
						{"dlgLoading_msg19", "Remover combina\u00e7\u00e3o:  "},
						{"dlgLoading_msg20", "Casos de carga da combina\u00e7\u00e3o selecionada"},
						{"dlgLoading_msg21", "Caso"},
						{"dlgLoading_msg22", "Caso de carga"},
						{"dlgLoading_msg23", "Combina\u00e7\u00e3o / Caso de Carga"},
						{"dlgLoading_msg24", "Tipo de fun\u00e7\u00e3o"},
						{"dlgLoading_msg25", "Constante"},
						{"dlgLoading_msg26", "Harm\u00f3nica"},
						{"dlgLoading_msg27", "Rampa"},
						{"dlgLoading_msg28", "Passo"},
						{"dlgLoading_msg29", "Amplitude"},
						{"dlgLoading_msg30", "Dura\u00e7\u00e3o"},
						{"dlgLoading_msg31", "Amplitude final"},
						{"dlgLoading_msg32", "Frequ\u00eancia"},
						{"dlgLoading_msg33", "Per\u00edodo"},
						{"dlgLoading_msg34", "\u00c2ngulo da fase"},
						{"dlgLoading_msg35", "Fun\u00e7\u00e3o Escalar"},
						{"dlgLoading_msg36", "Carregamento incremental"},
						{"dlgLoading_msg37", "Escolha um nome!"},
						{"dlgLoading_msg38", "Modificar caso selecionado..."},
						{"dlgLoading_msg39", "Os carregamentos ainda n\u00e3o foram definidos."},
						{"dlgLoading_msg40", "In\u00edcio"},
						{"dlgLoading_msg41", "Fim"},


						// Nodal Loads Dialog
						{"dlgNodalLoads_msg0", "Carregamentos no n\u00f3."},
						{"dlgNodalLoads_msg1", "Carregamento"},
						{"dlgNodalLoads_msg3", "Remover cargas de todos os carregamentos?"},


						// Element Point Loads Dialog
						{"dlgElPtLoads_msg0", "Cargas pontuais no elemento"},
						{"dlgElPtLoads_msg1", "Pontos de carga por carregamento"},
						{"dlgElPtLoads_msg2", "Cargas pontuais para o carregamento selecionado"},
						{"dlgElPtLoads_msg3", "Exemplo"},
						{"dlgElPtLoads_msg4", "Selecione uma carga na tabela."},
						{"dlgElPtLoads_msg5", "Aten\u00e7\u00e3o: verifique as coordenadas!"},
						{"dlgElPtLoads_msg6", "Representa\u00e7\u00e3o"},
						{"dlgElPtLoads_msg7", "Mostrar as coordenadas sob a carga."},
						{"dlgElPtLoads_msg8", "\nO ponto ["},
						{"dlgElPtLoads_msg9", "] est\u00e1 fora do elemento."},


						// Element Line Loads Dialog
						{"dlgElLineLoads_msg0", "Cargas lineares no elemento"},
						{"dlgElLineLoads_msg1", "Cargas de linha por carregamento"},
						{"dlgElLineLoads_msg2", "Cargas pontuais para a carga de linha selecionada"},
						{"dlgElLineLoads_msg3", "Exemplo"},
						{"dlgElLineLoads_msg4", "Selecione um ponto na tabela."},
						{"dlgElLineLoads_msg5", "Cargas de linha."},
						{"dlgElLineLoads_msg6", "Elem ref: "},
						{"dlgElLineLoads_msg7", "- carga de linha n\u00ba "},
						{"dlgElLineLoads_msg8", "Segmento: "},
						{"dlgElLineLoads_msg9", "No contorno"},


						// Element Area Loads Dialog
						{"dlgElAreaLoads_msg0", "Cargas de \u00e1rea no elemento"},
						{"dlgElAreaLoads_msg1", "Cargas de \u00e1rea por carregamento"},
						{"dlgElAreaLoads_msg2", "Cargas pontuais para a carga de \u00e1rea selecionada"},
						{"dlgElAreaLoads_msg3", "Exemplo"},
						{"dlgElAreaLoads_msg4", "Selecione um ponto na tabela."},
						{"dlgElAreaLoads_msg5", "Cargas de \u00e1rea"},
						{"dlgElAreaLoads_msg6", "Elem ref: "},
						{"dlgElAreaLoads_msg7", "- carga de \u00e1rea n\u00ba "},
						{"dlgElAreaLoads_msg8", "Uniforme"},


						// ReferencePoint Dialog
						{"dlgRefPoint_msg1", "Ponto de aplica\u00e7\u00e3o"},
						{"dlgRefPoint_msg2", "Informa\u00e7\u00f5es"},
						{"dlgRefPoint_msg3", "Caracter\u00edsticas"},
						{"dlgRefPoint_msg4", "Comprimento"},
						{"dlgRefPoint_msg5", "In\u00edcio"},
						{"dlgRefPoint_msg6", "Fim"},
						{"dlgRefPoint_msg7", "Dist\u00e2ncia"},
						{"dlgRefPoint_msg8", "Meio"},
						{"dlgRefPoint_msg9", "Refer\u00eancia"},
						{"dlgRefPoint_msg10", "N\u00f3 Inicial"},
						{"dlgRefPoint_msg11", "N\u00f3 Final"},
						{"dlgRefPoint_msg12", "Dist\u00e2ncia relativa > comprimento do elemento."},
						{"dlgRefPoint_msg13", "O valor n\u00e3o \u00e9 v\u00e1lido. Verifique."},


						// Bean Generator Dialog
						{"dlgBeanGenerator_msg0", "Gerador de Viga Cont\u00ednua."},
						{"dlgBeanGenerator_msg1", "Exemplo"},
						{"dlgBeanGenerator_msg2", "Dimens\u00e3o dos v\u00e3os"},
						{"dlgBeanGenerator_msg3", "Adicionar v\u00e3o"},
						{"dlgBeanGenerator_msg4", "Remover v\u00e3o"},
						{"dlgBeanGenerator_msg5", "Compr"},
						{"dlgBeanGenerator_msg6", "A geometria de uma viga foi gerada."},


						// Make Boundary Dialog
						{"dlgMakeBoundary_msg0", "Defini\u00e7\u00e3o de fronteira"},
						{"dlgMakeBoundary_msg1", "Representa\u00e7\u00e3o"},
						{"dlgMakeBoundary_msg2", "A fronteira ser\u00e1 representada apenas por este ponto."},
						{"dlgMakeBoundary_msg3", "A fronteira come\u00e7a e termina neste ponto (uma volta)."},


						// Processor Dialog
						{"dlgProcessor_msg0", "Processador"},
						{"dlgProcessor_msg1", "Tipo de An\u00e1lise"},
						{"dlgProcessor_msg2", "Tipo de processador"},
						{"dlgProcessor_msg3", "Autom\u00e1tico"},
						{"dlgProcessor_msg4", "Interativo"},
						{"dlgProcessor_msg5", "Modos de Persistencia"},
						{"dlgProcessor_msg6", "O Modelo de Elementos Finitos ainda n\u00e3o foi gerado."},
						{"dlgProcessor_msg7", "Arquivo Binario"},
						{"dlgProcessor_msg8", "Arquivo XML"},
						{"dlgProcessor_msg9", "O modelo foi solucionado."},
						{"dlgProcessor_msg10", "Salve o modelo antes de processar."},
						{"dlgProcessor_msg11", "Remoto"},
						{"dlgProcessor_msg12", "Os par\u00e2metros da solução ainda n\u00e3o foram definidos."},
						{"cmdVerifyDataProblem", "Os dados est\u00e3o incorretos!"},
						{"warning", "Aten\u00e7\u00e3o"},
						

						// Processor Dialog Solution List
						{"dlgSolution_msg0", "Tipo de Solu\u00e7\u00e3o"},

						{"dlgSolution_msg1", "An\u00e1lise Linear Est\u00e1tica"},
						{"dlgSolution_msg2", "An\u00e1lise Fisicamente N\u00e3o-Linear"},
						{"dlgSolution_msg3", "An\u00e1lise Geometricamente N\u00e3o-Linear (LT)"},
						{"dlgSolution_msg4", "An\u00e1lise Geometricamente N\u00e3o-Linear (LA)"},
						{"dlgSolution_msg5", "An\u00e1lise Din\u00e2mica Linear"},
						{"dlgSolution_msg50", "An\u00e1lise Din\u00e2mica Geometricamente N\u00e3o-Linear"},
						{"dlgSolution_msg51", "An\u00e1lise Din\u00e2mica Geometricamente N\u00e3o-Linear (Barras)"},

						{"dlgSolution_msg6",  "Controle de Carga"},
						{"dlgSolution_msg7",  "Controle Direto de Deslocamento"},
						{"dlgSolution_msg8",  "Controle de Deslocamento Generalizado"},
						{"dlgSolution_msg9",  "Controle de Res\u00edduo Ortogonal"},
						{"dlgSolution_msg10", "Controle por Trabalho"},
						{"dlgSolution_msg11", "Controle de Comprimento de Arco Cil\u00edndrico"},
						{"dlgSolution_msg12", "Controle de Comprimento de Arco Ortogonal \u00e0 Tangente Inicial"},
						{"dlgSolution_msg13", "Controle de Comprimento de Arco Ortogonal \u00e0 Tangente Anterior"},
						{"dlgSolution_msg14", "Vibra\u00e7\u00e3o Modal"},
						{"dlgSolution_msg15", "Superposi\u00e7\u00e3o de Deslocamentos"},
						{"dlgSolution_msg16", "Superposi\u00e7\u00e3o de Acelera\u00e7\u00f5es"},
						{"dlgSolution_msg17", "Newmark-\u03b2"},
						{"dlgSolution_msg18", "Wilson-\u03b8"},
						{"dlgSolution_msg19", "Diferen\u00e7a Central"},

						{"dlgSolution_msg20", "Passo"},
						{"dlgSolution_msg21", "Newton-Raphson Padr\u00e3o"},
						{"dlgSolution_msg22", "Newton-Raphson Modificado"},
						{"dlgSolution_msg23", "Newton-Raphson Padr\u00e3o - Res\u00edduo Ortogonal"},

						{"dlgSolution_msg24", "Tipo de Amortecimento"},
						{"dlgSolution_msg25", "Prescrito"},
						{"dlgSolution_msg26", "Material"},
						{"dlgSolution_msg27", "Rayleigh"},

						{"dlgSolution_msg28", "Problema Modal"},
						{"dlgSolution_msg29", "Itera\u00e7\u00e3o Inversa"},
						{"dlgSolution_msg30", "Itera\u00e7\u00e3o no Subespa\u00e7o"},

						{"dlgSolution_msg31", "Dire\u00e7\u00e3o de Controle"},
						{"dlgSolution_msg32", "Dire\u00e7\u00e3o X"},
						{"dlgSolution_msg33", "Dire\u00e7\u00e3o Y"},
						{"dlgSolution_msg34", "Dire\u00e7\u00e3o Z"},

						{"dlgSolution_msg201", "Tempo Final"},
						{"dlgSolution_msg202", "Dura\u00e7\u00e3o do Passo de Tempo"},
						{"dlgSolution_msg203", "Precis\u00e3o"},
						{"dlgSolution_msg204", "N\u00famero de Modos"},
						{"dlgSolution_msg205", "\u03b1"}, //alpha
						{"dlgSolution_msg206", "\u03b2"}, //beta
						{"dlgSolution_msg207", "\u03b8"},  //theta
						{"dlgSolution_msg208", "\u03b3"}, //gamma

						{"dlgSolution_msg209", "N\u00famero M\u00e1ximo de Passos"},
						{"dlgSolution_msg210", "N\u00famero M\u00e1ximo de Itera\u00e7\u00f5es"},
						{"dlgSolution_msg211", "Toler\u00e2ncia"},
						{"dlgSolution_msg212", "Fator de Carga"},
						{"dlgSolution_msg213", "N\u00f3 Controlado"},
						{"dlgSolution_msg214", "Passo de Tempo Atual"},
						{"dlgSolution_msg215", "Comprimento de Arco"},
						{"dlgSolution_msg216", "\u03bb"}, //lambda
						{"dlgSolution_msg217", "q"},

						{"dlgSolution_msg218", "Tipo de Converg\u00eancia"},
						{"dlgSolution_msg219", "For\u00e7a"},
						{"dlgSolution_msg220", "Deslocamento"},
						{"dlgSolution_msg221", "For\u00e7a e Deslocamento"},

						{"dlgSolution_msg222", "Incr no Passo da C\u00f3pia"},


						{"dlgSolution_msg000", "Vetor de Amortecimento Modal"},
						{"dlgSolution_msg000", "Tipo de Converg\u00eancia"},
						{"dlgSolution_msg000", "Deslocamento M\u00e1ximo"},

						{"dlgSolution_msg101", "Controle de Comprimento de Arco"},
						{"dlgSolution_msg102", "Freq\u00fc\u00eancias e Modos de Vibra\u00e7\u00e3o"},
						{"dlgSolution_msg103", "Hist\u00f3rico"},
						{"dlgSolution_msg104", "Par\u00e2metros"},

						{"dlgSolution_msg301", "Esse Tipo de Solu\u00e7\u00e3o n\u00e3o \u00e9 poss\u00edvel" 
								+ "\npara o Modelo de An\u00e1lise adotado."},

								{"dlgSolution_msg302", "A solu\u00e7\u00e3o \u00e9 poss\u00edvel." 
										+ "\nVerifique parametros a definir."},   

										{"dlgSolution_msg303", "A combina\u00e7\u00e3o [ "}, 
										{"dlgSolution_msg304", " ] n\u00e3o possui carregamento incremental."}, 
										{"dlgSolution_msg305", "Verifique no hist\u00f3rico as combina\u00e7\u00f5es sem carregamento incremental."},


										// Framed Solver type
										{"dlgSolverType_0", "Tipo de Solucionador"},
										{"dlgSolverType_1", "M\u00e9todo de Cholesky"},
										{"dlgSolverType_2", "M\u00e9todo dos Gradientes Conjugados"},
										{"dlgSolverType_3", "Procedimento para MEFG"},

										// Framed Attributes Dialog
										{"dlgFramedAttr_msg0", "Atributos para elementos de barra"},
										{"dlgFramedAttr_msg1", "Ts: Temperatura na fibra superior"},
										{"dlgFramedAttr_msg2", "Tn: Temperatura na fibra neutra"},
										{"dlgFramedAttr_msg3", "Ti: Temperatura na fibra inferior"},
										{"dlgFramedAttr_msg4", "N\u00f3 Inicial"},
										{"dlgFramedAttr_msg5", "N\u00f3 Final"},
										{"dlgFramedAttr_msg6", "Imagem"},
										{"dlgFramedAttr_msg7", "Carregamento"},
										{"dlgFramedAttr_msg8", "Varia\u00e7\u00e3o de temperatura"},
										
										//Isoparametric Mesh Dialog
										{ "dlgIsoMapping_msg0", "Gerar malha isoparamétrica" },       //INCLUSÃO
										{ "dlgIsoMapping_msg1", "Dividir aresta em" },
										{ "dlgIsoMapping_msg2", "partes." },
										{ "dlgClose", "Fechar" },
										
										//------------------------------------------------------------------------------
										//                            Commands
										//------------------------------------------------------------------------------

										// Command Draw Line / Polyline
										{"cmdLine_msg0", "Desenhando M\u00faltiplas Arestas..."},
										{"cmdLine_msg1", "Desenhando Arestas..."},
										{"cmdLine_msg2", "Indique o primeiro v\u00e9rtice..."},
										{"cmdLine_msg3", "Indique o pr\u00f3ximo v\u00e9rtice."},
										{"cmdLine_msg4", "Existente: "},
										{"cmdLine_msg5", "V\u00e9rtice adicionado em "},
										{"cmdLine_msg6", "Inserir v\u00e9rtice na aresta "},
										{"cmdLine_msg7", "Indique o segundo v\u00e9rtice: "},
										{"cmdLine_msg8", "O v\u00e9rtice deve ser diferente..."},
										{"cmdLine_msg9", "J\u00e1 existe uma aresta entre estes v\u00e9rtices!"},
										{"cmdLine_msg10", "Total de arestas existentes: "},
										{"cmdLine_msg11", "J\u00e1 existe uma curva com esses v\u00e9rtices e pontos de controle!"},


										// Command Draw Circle
										{"cmdCircle_msg1", "Desenhar Circulo: Indique o centro do c\u00edrculo ou [ bot\u00e3o direito para finalizar ]."},
										{"cmdCircle_msg2", "Desenhar Circulo: Indique o raio."},
										{"cmdCircle_msg3", "Desenhar Circulo: J\u00e1 existe um c\u00edrculo nesta posi\u00e7\u00e3o."},
										{"cmdCircle_msg4", "Desenhar Circulo: Os pontos para centro e raio devem ser diferentes."},


										// Command Draw Arc
										{"cmdArc_msg1", "Desenhar Arco: Indique o centro do arco ou [ bot\u00e3o direito para finalizar ]"},
										{"cmdArc_msg2", "Desenhar Arco: Indique o ponto de partida..."},
										{"cmdArc_msg3", "Desenhar Arco: Indique o ponto de chegada (anti-hor\u00e1rio)."},
										{"cmdArc_msg4", "Desenhar Arco: J\u00e1 existe um arco nesta posi\u00e7\u00e3o."},
										{"cmdArc_msg5", "Desenhar Arco: Os pontos para centro, in\u00edcio e fim devem ser diferentes."},


										// Command Draw QuadraticCurve
										{"cmdQuadCurve_msg1", "Desenhar Curva Quadr\u00e1tica: Indique o primeiro ponto ou [ bot\u00e3o direito para finalizar ]."},
										{"cmdQuadCurve_msg2", "Desenhar Curva Quadr\u00e1tica: Indique um ponto de controle."},
										{"cmdQuadCurve_msg3", "Desenhar Curva Quadr\u00e1tica: Indique o ponto final."},
										{"cmdQuadCurve_msg4", "Desenhar Curva Quadr\u00e1tica: Os pontos inicial e final devem ser diferentes."},


										// Command Draw CubicCurve
										{"cmdCubicCurve_msg1", "Desenhar Curva C\u00fabica: Indique o primeiro ponto ou [ bot\u00e3o direito para finalizar ]."},
										{"cmdCubicCurve_msg2", "Desenhar Curva C\u00fabica: Indique o primeiro ponto de controle."},
										{"cmdCubicCurve_msg3", "Desenhar Curva C\u00fabica: Indique o segundo ponto de controle."},
										{"cmdCubicCurve_msg4", "Desenhar Curva C\u00fabica: Indique o ponto final."},
										{"cmdCubicCurve_msg5", "Desenhar Curva C\u00fabica: Os pontos inicial e final devem ser diferentes."},


										// Command Draw Point
										{"cmdPoint_msg1", "Desenhar V\u00e9rtice: um v\u00e9rtice foi adicionado em:  "},
										{"cmdPoint_msg2", "Desenhar V\u00e9rtice: Este v\u00e9rtice j\u00e1 existe no modelo."},
										{"cmdPoint_msg3", "Desenhar V\u00e9rtice: J\u00e1 existe um v\u00e9rtice nesta posi\u00e7\u00e3o."},
										{"cmdPoint_msg4", "Desenhar V\u00e9rtice: Inserindo v\u00e9rtices... "},


										//Command Cancel
										{"cmdCancel_msg1", "Comando:"},
										{"cmdCancel_msg2", "Comando cancelado."},
										{"cmdAddPtCancel_msg2",  "  [ bot\u00e3o esquerdo = Adiciona Ponto  /  bot\u00e3o direito = Cancela ]."},		


										//Command Draw Rectangle
										{"cmdRectangle_msg1", "Ret\u00e2ngulo: Primeiro Canto..."},
										{"cmdRectangle_msg2", "Ret\u00e2ngulo: Outro Canto (Bot\u00e3o Direito para Cancelar)."},
										{"cmdRectangle_msg3", "J\u00e1 existe uma aresta nesta posi\u00e7\u00e3o."},


										//Command Draw Face / Draw Region
										{"cmdFace_msg1", "Face: Primeiro Canto..."},
										{"cmdFace_msg2", "Face: Outro Canto (Bot\u00e3o Direito para Cancelar)."},
										{"cmdFace_msg3", "As arestas selecionadas n\u00e3o formam um pol\u00edgono fechado."},
										{"cmdFace_msg4", "Selecione as arestas numa sequ\u00eancia hor\u00e1ria ou anti-hor\u00e1ria."},
										{"cmdFace_msg5", "Selecione pelo menos 3 arestas."},
										{"cmdFace_msg6", "Uma regi\u00e3o foi criada."},

										// Command Snap
										{"cmdSnap_msg1", "A captura foi ativada novamente."},


										// Command Select
										{"cmdSelect_msg0", "[ Bot\u00e3o Direito = sele\u00e7\u00e3o por janela ]"},
										{"cmdSelect_msg1", "[ Bot\u00e3o Direito = sele\u00e7\u00e3o individual ]"},
										{"cmdSelect_msg2", "Sele\u00e7\u00e3o atrav\u00e9s de uma linha:  Indique o ponto inicial..."},
										{"cmdSelect_msg3", "Sele\u00e7\u00e3o atrav\u00e9s de uma linha:  Indique o ponto final."},
										{"cmdSelect_msg4", " objetos foram selecionados."},
										{"cmdSelect_msg5", "A linha n\u00e3o intercepta nenhum elemento."},
										{"cmdSelect_msg6", "Sele\u00e7\u00e3o por Janela:  Indique o primeiro canto..."},
										{"cmdSelect_msg7", "Sele\u00e7\u00e3o por Janela:  Indique o outro canto."},
										{"cmdSelect_msg8", "Todos os elementos foram selecionados."},
										{"cmdSelect_msg9", "Todas as arestas foram selecionadas."},
										{"cmdSelect_msg10", "Todas as faces foram selecionadas."},
										{"cmdSelect_msg11", "Todos os v\u00e9rtices foram selecionados."},
										{"cmdSelect_msg12", "As sele\u00e7\u00f5es foram removidas."},
										{"cmdSelect_msg13", "Selecione objetos:  "},
										{"cmdSelect_msg14", " selecionado(s)"},
										{"cmdSelect_msg15", "Selecione as arestas que definem o contorno do furo..."},
										{"cmdSelect_msg16", "[ Bot\u00e3o Direito = cria furo ]."},
										{"cmdSelect_msg17", "Selecione objetos antes de aplicar o comando."},
										{"cmdSelect_msg18", "Selecione alguns v\u00e9rtices..."},
										{"cmdSelect_msg19", "Selecione algumas arestas..."},
										{"cmdSelect_msg20", "Selecionar apenas V\u00e9rtice"},
										{"cmdSelect_msg21", "Selecionar apenas Aresta"},
										{"cmdSelect_msg22", "Selecionar apenas Regi\u00e3o"},
										{"cmdSelect_msg23", "Selecionar apenas N\u00f3"},
										{"cmdSelect_msg24", "Selecionar apenas Elemento de Barra"},
										{"cmdSelect_msg25", "Selecionar apenas Elemento Plano"},
										{"cmdSelect_msg26", "Dividir em N partes.\nSelecione apenas elementos planos."},
										{"cmdSelect_msg27", "Todas as fronteiras foram selecionadas."},
										{"cmdSelect_msg28", "Para definir uma fronteira, selecione uma regi\u00e3o e alguns dos seus v\u00e9rtices.\n\n"
												+ "A escolha dos v\u00e9rtices pode ser feita das seguintes maneiras:\n\n"
												+ "a) Selecione < apenas um v\u00e9rtice > para definir uma fronteira c\u00edclica (ela come\u00e7a e \n"
												+ "termina no mesmo v\u00e9rtice) ou para definir uma fronteira representada apenas por ele;\n\n"
												+ "b) Selecione < dois v\u00e9rtices >: um para definir o in\u00edcio e outro para o final;\n\n"
												+ "c) Selecione < um a um > no sentido anti-hor\u00e1rio.\n\n"
												+ "Selecionando apenas a regi\u00e3o, a fronteira ser\u00e1 representada pelo centro da mesma.\n\n\n"
												+ "As fronteiras ser\u00e3o utilizadas para o Mapeamento Transfinito: \n\n"
												+ "a) Lofting:   poss\u00edvel ap\u00f3s a defini\u00e7\u00e3o de duas fronteiras;\n"
												+ "b) Trilinear: poss\u00edvel ap\u00f3s a defini\u00e7\u00e3o de tr\u00eas fronteiras;\n"
												+ "c) Bilinear:  poss\u00edvel ap\u00f3s a defini\u00e7\u00e3o de quatro fronteiras."},							
												{"cmdSelect_msg29", "Selecionar apenas fronteira."},
												{"cmdSelect_msg30", "Dividir em N partes.\nSelecione apenas elementos de barra."},
												{"cmdSelect_msg31", "N\u00e3o existem objetos selecionados."},
												{"cmdSelect_msg32", "Selecione uma regi\u00e3o para o mapeamento."},
												{"cmdSelect_msg33", "Selecione uma regi\u00e3o para a triangula\u00e7\u00e3o."},
												{"cmdSelect_msg34", "Selecione uma regi\u00e3o Triangular ou Quadrilateral"
														+ "\n que possua pelo menos um v\u00e9rtice por lado."},
														{"cmdSelect_msg35", "Selecione um elemento do tipo T3 ou Q4 para triangula\u00e7\u00e3o."},
														{"cmdSelect_msg36", "[ Bot\u00e3o Direito = Remove todos objetos selecionados. ]"},


														// Command Triangulate
														{"cmdTriang_msg1", "A regi\u00e3o selecionada foi triagulada."},


														// Command New
														{"cmdNew_msg1", "Um modelo  [ "},
														{"cmdNew_msg2", " ]  foi criado."},
														{"cmdNew_msg3", "Comando  'Novo Modelo'  cancelado."},



														// Command Distance
														{"cmdDistance_msg1", "Dist\u00e2ncia >> Indique o primeiro ponto:  "},
														{"cmdDistance_msg2", "Dist\u00e2ncia >> Indique o segundo ponto:  "},
														{"cmdDistance_msg3", "O ponto deve ser diferente..."},
														{"cmdDistance_msg4", "Dist\u00e2ncia = "},
														{"cmdDistance_msg5", "Ponto:  "},


														// Command Inquiry
														{"cmdInquiry_msg1", "v"},
														{"cmdInquiry_msg2", "Aresta "},
														{"cmdInquiry_msg3", "Face "},
														{"cmdInquiry_msg4", "  compr. = "},
														{"cmdInquiry_msg5", "Investigando < "},
														{"cmdInquiry_msg6", " > elementos:"},
														{"cmdInquiry_msg7", "  /  raio = "},
														{"cmdInquiry_msg8", "  /  \u00e2ngulo inicial = "},
														{"cmdInquiry_msg9", "  /  \u00e2ngulo final = "},
														{"cmdInquiry_msg10", "Curva quadr\u00e1tica."},
														{"cmdInquiry_msg11", "Curva c\u00fabica."},
														{"cmdInquiry_msg12", "C\u00edrculo: "},
														{"cmdInquiry_msg13", "Arco: "},
														{"cmdInquiry_msg14", "Linha: "},
														{"cmdInquiry_msg15", "  centro: "},


														// Command Redraw
														{"cmdRedraw_msg1", "Comando: Redesenha."},


														// Command MakeHole
														{"cmdMakeHole_msg0", "Instru\u00e7\u00f5es:" + "\n1- Selecione a face onde o furo ser\u00e1 criado. " 
																+ "\n2- Selecione as arestas que definem o contorno do furo." 
																+ "\n3- Ap\u00f3s a sele\u00e7\u00e3o, use o bot\u00e3o direito para finalizar."},
																{"cmdMakeHole_msg1", "Selecione a face onde o furo ser\u00e1 criado..."},
																{"cmdMakeHole_msg2", "Selecione as arestas que definem o contorno do furo..."},
																{"cmdMakeHole_msg3", "O furo foi criado."},
																{"cmdMakeHole_msg4", "A sele\u00e7\u00e3o n\u00e3o define um poligono fechado. Selecione as arestas no sentido hor\u00e1rio ou anti-hor\u00e1rio."},
																{"cmdMakeHole_msg5", "Selecione pelo menos 2 objetos."},
																{"cmdMakeHole_msg6", "O objeto selecionado n\u00e3o \u00e9 uma face."},
																{"cmdMakeHole_msg7", "O furo foi removido."},
																{"cmdMakeHole_msg8", "Desenhe o furo circular..."},
																{"cmdMakeHole_msg9", "Instru\u00e7\u00f5es:" + "\n1- Selecione a face onde o furo ser\u00e1 criado. " 
																		+ "\n2- Indique o centro e raio do c\u00edrculo."},    
																		{"cmdMakeHole_msg10", "Instru\u00e7\u00f5es:" + "\n1- Selecione a face onde o furo ser\u00e1 criado. " 
																				+ "\n2- Desenhe o ret\u00e2ngulo."},
																				{"cmdMakeHole_msg11", "Desenhe o furo retangular..."},
																				{"cmdMakeHole_msg12", "Furo Retangular: indique um canto ou [ bot\u00e3o direito para sair]. "},
																				{"cmdMakeHole_msg13", "Furo Retangular: indique o outro canto."},
																				{"cmdMakeHole_msg14", "Furo Circular: indique o centro ou [ bot\u00e3o direito para finalizar ]."},
																				{"cmdMakeHole_msg15", "Furo Circular: indique o raio."},



																				// Command RemoveHole
																				{"cmdRemoveHole_msg0", "D\u00ea um clique dentro do furo ou [ bot\u00e3o direito para sair]."},
																				{"cmdRemoveHole_msg1", "Furo Removido "},
																				{"cmdRemoveHole_msg2", "A regi\u00e3o indicada n\u00e3o representa um furo."},


																				// Command Draw Frame
																				{"cmdDrawFrame_msg1", "Quadro desenhado: Colunas= " },
																				{"cmdDrawFrame_msg2", "  N\u00edveis= "},
																				{"cmdDrawFrame_msg3", "  Planos Z = "},
																				{"cmdDrawFrame_msg4", "  Largura= "},
																				{"cmdDrawFrame_msg5", "  Altura= "},
																				{"cmdDrawFrame_msg6", "  Profundidade= "},
																				{"cmdDrawFrame_msg7", "Arestas est\u00e3o se sobrepondo (ao todo: "},
																				{"cmdDrawFrame_msg8", " ) e n\u00e3o ser\u00e3o geradas."},


																				// Command Draw Grid
																				{"cmdDrawGrid_msg1", "Grelha desenhada: Lx = " },
																				{"cmdDrawGrid_msg2", "  Lz = " },
																				{"cmdDrawGrid_msg3", "  eX = " },
																				{"cmdDrawGrid_msg4", "  eZ = " },


																				// Command Open
																				{"cmdOpen_msg1", "Arquivo aberto:  "},
																				{"cmdOpen_msg2", "O arquivo"},
																				{"cmdOpen_msg3", "j\u00e1 est\u00e1 aberto."},
																				{"cmdOpen_msg4", "O arquivo n\u00e3o pode ser aberto."},
																				{"cmdOpen_msg5", "n\u00e3o existe."},

																				// Command Close
																				{"cmdClose_msg1", "O modelo "},
																				{"cmdClose_msg2", "foi fechado. "},

																				// Command Pan
																				{"cmdPan_msg1", "Mover vista: clique e arraste [ bot\u00e3o direito para cancelar ]."},


																				// Command Stretch
																				{"cmdStretch_msg0", "Esticar / Mover:  Selecione uma aresta [ bot\u00e3o direito para cancelar ]."},
																				{"cmdStretch_msg1", "Esticar / Mover:  Indique um ponto base (na aresta ou um v\u00e9rtice ou outro ponto)..."},
																				{"cmdStretch_msg2", "Esticar / Mover:  Mova e indique o ponto de destino."},


																				// Command CopyObj
																				{"cmdCopyObj_msg0", "Copiar:  Indique um ponto base [ bot\u00e3o direito para cancelar ]."},
																				{"cmdCopyObj_msg1", "Copiar:  Mova e indique o ponto de destino [ bot\u00e3o direito para cancelar ]."},


																				// Command MoveObj
																				{"cmdMoveObj_msg0", "Mover:  Indique um ponto base [ bot\u00e3o direito para cancelar ]."},
																				{"cmdMoveObj_msg1", "Mover:  Mova e indique o ponto de destino [ bot\u00e3o direito para cancelar ]."},


																				// Command SetWorkPlane
																				{"cmdSetWorkPlane_msg1", "Plano"},


																				// Command Break
																				{"cmdBreak_msg0", "Selecione duas arestas que se interceptam."},
																				{"cmdBreak_msg1", "As arestas selecionadas s\u00e3o parallelas."},
																				{"cmdBreak_msg2", "As arestas selecionadas s\u00e3o coincidentes."},
																				{"cmdBreak_msg3", "A interse\u00e7\u00e3o destas arestas est\u00e1 no ponto: "},
																				{"cmdBreak_msg4", "N\u00e3o \u00e9 poss\u00edvel quebrar arestas curvas."},
																				{"cmdBreak_msg5", "A quebra na interse\u00e7\u00e3o vale somente para arestas sem curva."},
																				{"cmdBreak_msg6", "O elemento selecionado n\u00e3o \u00e9 um L2."},


																				// Command Move Vertex
																				{"cmdMove_msg1", "O v\u00e9rtice "},
																				{"cmdMove_msg2", "n\u00e3o pode ser movido. J\u00e1 existe outro com as mesmas coordenadas."},
																				{"cmdMove_msg3", "Comando Mover desfeito."},
																				{"cmdMove_msg4", "Deslocamentos adotados >>"},
																				{"cmdMove_msg5", "Mover V\u00e9rtices"},
																				{"cmdMove_msg6", "Mover Arestas"},


																				// Command TransformToFemModel
																				{"cmdTransfTo_msg1", "A malha foi transformada em um Modelo de Elementos Finitos."},
																				{"cmdTransfTo_msg2", "Agora defina atributos para os elementos."},
																				{"cmdTransfTo_msg3", "O Modelo de Elementos Finitos foi removido."},
																				{"cmdTransfTo_msg4", "Agora a malha pode ser editada novamente."},
																				{"cmdTransfTo_msg5", "Use o comando [ Malha >> Transformar para FEM... ]."},


																				// Command SetAttributesToMesh
																				{"cmdSetAttributesTo_msg1", "A malha est\u00e1 pronta para receber atributos."},
																				{"cmdSetAttributesTo_msg2", "A defini\u00e7\u00e3o dos atributos foi cancelada."},
																				{"cmdSetAttributesTo_msg3", "Agora a malha pode ser editada novamente."},
																				{"cmdSetAttributesTo_msg4", "Use o comando [ Malha >> Definir attributos... ]."},
																				{"cmdSetAttributesTo_msg5", "Verifique as curvas que ainda n\u00e3o foram discretizadas."},
																				{"cmdSetAttributesTo_msg6", "As regi\u00f5es ainda n\u00e3o foram discretizadas."},


																				// Command Divide
																				{"cmdDivide_msg1", "A aresta foi dividida em [ "},
																				{"cmdDivide_msg2", " ] partes."},
																				{"cmdDivide_msg3", " novos v\u00e9rtices foram inseridos sobre a aresta."},
																				{"cmdDivide_msg4", "O elemento " },
																				{"cmdDivide_msg5", " \u00e9 do tipo L2 e faz fronteira com um elemento plano."
																						+ "\nPrimeiro, use o comando [Dividir elemento de barra]."},


																						// Command Show/Hide
																						{"cmdShow_msg1", "Todos os elementos est\u00e3o vis\u00edveis agora."},
																						{"cmdShow_msg2", "Alguns elementos foram definidos como invis\u00edveis."},
																						{"cmdShow_msg3", "Alguns elementos foram definidos como vis\u00edveis."},


																						// ParserGeoToMesh
																						{"cmdParserGM_msg0", "Parser: Geometria / Malha"},
																						{"cmdParserGM_msg1", "Dados do modelo geom\u00e9trico"},
																						{"cmdParserGM_msg2", "V\u00e9rtices = "},
																						{"cmdParserGM_msg3", "Arestas = "},
																						{"cmdParserGM_msg4", "Regi\u00f5es = "},
																						{"cmdParserGM_msg5", "Composi\u00e7\u00e3o da malha"},
																						{"cmdParserGM_msg6", "Utilizar apenas elementos de barras"},
																						{"cmdParserGM_msg7", "Utilizar apenas elementos planos"},
																						{"cmdParserGM_msg8", "Combinar elementos: barras + planos"},
																						{"cmdParserGM_msg9", "Primeiro voc\u00ea deve usar o comando DIVIDE sobre os c\u00edrculos."},

																						// MakeBoundary
																						{"cmdMakeBoundary_msg0", "Selecione uma fronteira."},
																						{"cmdMakeBoundary_msg1", "Uma nova fronteira foi criada com os v\u00e9rtices: | "},
																						{"cmdMakeBoundary_msg2", "Uma fronteira foi removida."},
																						{"cmdMakeBoundary_msg3", "As fronteiras est\u00e3o definidas. Fa\u00e7a o mapeamento."},
																						{"cmdMakeBoundary_msg4", "A fronteira ["},
																						{"cmdMakeBoundary_msg5", "] n\u00e3o pertence a esta regi\u00e3o."},
																						{"cmdMakeBoundary_msg6", "A divis\u00e3o das fronteiras n\u00e3o est\u00e1 consistente."},
																						{"cmdMakeBoundary_msg7", "F1 diferente de F3  ou  F2 diferente de F4."},
																						{"cmdMakeBoundary_msg8", "F"},
																						{"cmdMakeBoundary_msg9", " ponto(s)."},
																						{"cmdMakeBoundary_msg10", "F1 diferente de F2."},
																						{"cmdMakeBoundary_msg11", "F1 diferente de F2 e de F3."},
																						{"cmdMakeBoundary_msg12", "O elemento [  "},
																						{"cmdMakeBoundary_msg13", " ] n\u00e3o \u00e9 uma boa escolha.\nUse o comando Desfazer."},

																						// Make Region
																						{"cmdMakeRegion_msg0", "Mapeamento"},
																						{"cmdMakeRegion_msg1", "Uma regi\u00e3o Lofting foi mapeada com elementos "},
																						{"cmdMakeRegion_msg2", "Uma regi\u00e3o Trilinear foi mapeada com elementos "},
																						{"cmdMakeRegion_msg3", "Uma regi\u00e3o Bilinear foi mapeada com elementos "},
																						{"cmdMakeRegion_msg4", "Forma do elemento"},
																						{"cmdMakeRegion_msg5", "Dire\u00e7\u00e3o transversal"},
																						{"cmdMakeRegion_msg6", "N\u00famero de elementos"},
																						{"cmdMakeRegion_msg7", "Divisor linear"},
																						{"cmdMakeRegion_msg8", "Imagem"},
																						{"cmdMakeRegion_msg9", "A malha j\u00e1 foi gerada!" 
																								+ "\nO objeto selecionado n\u00e3o \u00e9 uma regi\u00e3o."},
																								
																								//SaveAs
																								{"cmdSaveAsTitle", "Salvar como"},
																								{"cmdSaveAsWarning", "ATEN\u00c7\u00c3O"},
																								{"cmdSaveAsWarning1", "O arquivo \""},
																								{"cmdSaveAsWarning2", "\" j\u00e1 existe."},
																								{"cmdSaveAsWarning3", "\nDeseja substitui-lo?"},
																								{"cmdSaveAsSavedFile", "Arquivo salvo"},
																								
																								// CloseFrameGeoCommand
																								{"cmdCloseFrameGeoTitle", "Fechar"},
																								{"cmdCloseFrameGeoMessage", "Salvar o modelo antes de fechar?"},
																								
																								//ExitGeoFrameCommand
																								{"cmdExitGeoFrameTitle", "Sair"},
																								{"cmdExitGeoFrameMessage", "Salvar o modelo antes de sair?"},
																								
																								//SaveAs
																								{"cmdSaveSavedFile", "Arquivo salvo"},
																								
																								//OpenFrameGeoCommand
																								{"cmdOpenFrameWarning", "Erro"},
																								{"cmdOpenFrameWarning1", "O arquivo \""},
																								{"cmdOpenFrameWarning2", "\" n\u00e3o existe."},
																								{"cmdOpenFrameWarning3", "N\u00e3o \u00e9 poss\u00edvel abrir o arquivo."},


//NewStartMenuDialog
{"dlgNSMDTitle", "New Projet"},

																								// Check Model
																								{"cmdCheckModel_msg1", "\nVerificando os dados do modelo:"},
																								{"cmdCheckModel_msg2", "Dados do modelo:  erros encontrados = [ "},
																								{"cmdCheckModel_msg3", " ]. \nVerifique o relat\u00f3rio de erros atrav\u00e9s do hist\u00f3rico."},
																								{"cmdCheckModel_msg4", "Os dados do modelo est\u00e3o corretos!"},
																								{"cmdCheckModel_msg5", "MeshModel ok.  Gerando o FemModel..."},

																								//------------------------------------------------------------------------------
																								//                  Commands to FEM Model
																								//------------------------------------------------------------------------------

																								// NodalAttributes
																								{"cmdNodalAttributes_msg1", "Definindo atributos para os n\u00f3s..."},
																								{"cmdNodalAttributes_msg2", "Algumas restri\u00e7\u00f5es foram aplicadas."},
																								{"cmdNodalAttributes_msg3", "Algumas molas foram definidas."},
																								{"cmdNodalAttributes_msg4", "Carregamento aplicado."},
																								{"cmdNodalAttributes_msg5", "Alguns deslocamentos foram impostos."},
																								{"cmdNodalAttributes_msg6", "Atributos para os n\u00f3s cancelado"},

																								// ElementAttributes
																								{"cmdElemAttributes_msg0", "Atributos do Elemento"},
																								{"cmdElemAttributes_msg1", "Definindo atributos para os elementos..."},
																								{"cmdElemAttributes_msg2", "Carregamento aplicado."},
																								{"cmdElemAttributes_msg3", "Atributos definidos para alguns elementos."},
																								{"cmdElemAttributes_msg4", "Elemento"},
																								{"cmdElemAttributes_msg5", "Tipo de Se\u00e7\u00e3o"},
																								{"cmdElemAttributes_msg6", "Material da se\u00e7\u00e3o"},
																								{"cmdElemAttributes_msg7", "Modelo de An\u00e1lise"},
																								{"cmdElemAttributes_msg8", "Definido por camada"},
																								{"cmdElemAttributes_msg9", "Se\u00e7\u00f5es transversais ainda n\u00e3o foram definidas no modelo."},
																								{"cmdElemAttributes_msg10", "Modelo Constitutivo"},
																								{"cmdElemAttributes_msg11", "Varia\u00e7\u00e3o de temperatura"},
																								{"cmdElemAttributes_msg12", "Libera\u00e7\u00e3o nas extremidades"},
																								{"cmdElemAttributes_msg13", "Deforma\u00e7\u00f5es prescritas"},
																								{"cmdElemAttributes_msg14", "For\u00e7a nodal equivalente"},
																								{"cmdElemAttributes_msg15", "Ordem de Integra\u00e7\u00e3o"},
																								{"cmdElemAttributes_msg16", "Autom\u00e1tica"},
																								{"cmdElemAttributes_msg17", "Linear"},
																								{"cmdElemAttributes_msg18", "Quadr\u00e1tica"},
																								{"cmdElemAttributes_msg19", "C\u00fabica"},
																								{"cmdElemAttributes_msg20", "Qu\u00e1rtica"},
																								{"cmdElemAttributes_msg21", "Controlador do Problema"},


																								// Make FemModelCommand
																								{"cmdMakeFEM_msg1", "O Modelo de Elementos Finitos foi criado." 
																										+ "\nPara solucionar, pressione o bot\u00e3o [PROCESSADOR]."},
																										{"cmdMakeFEM_msg2", "O INSANE n\u00e3o est\u00e1 habilitado para processar"
																												+ "\nmodelos com elementos combinados."},	            


																												//------------------------------------------------------------------------------				
																												// END OF LOCALIZED KEY/VALUE PAIRS
	};
}
