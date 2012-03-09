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
* Class containig localized settings for package br.dees.ufmg.insane.ui.rich.learn 
* Default (english) version. 
* 
* @author Fernandez, Luiz 
* @since 06/03/2007 
*/ 
public class UiRichLearn_pt extends ListResourceBundle { 

	/** {@inheritDoc} */
	protected Object[][] getContents() { 
		return CONTENTS; 
	} 
 
	static final Object[][] CONTENTS = { 
	 
	 
// **************************************************************************** 
// 								Menus // ToolBars
// **************************************************************************** 
		 
		// Menu Zoom 
		{"uiMenuView", "Zoom"}, 
		{"uiItemWindow", "Janela"}, 
		{"uiItemZoomIn", "Mais Zoom"}, 
		{"uiItemZoomOut", "Menos Zoom"}, 
		{"uiItemExtents", "Extens\u00e3o"}, 
		{"uiItemAll", "Tudo"}, 
		{"uiItemLastZoom", "\u00daltimo Zoom"}, 
		{"uiItemRedraw", "Redesenhar"}, 
		 
		 
		// Menu Select
		{"uiMenuSelection", "Selecionar"}, 
		{"uiItemSelByWindow", "Por Janela"}, 
		{"uiItemSelAllNodes", "Todos os N\u00f3s"}, 
		{"uiItemSelAllInternalPoints", "Todos os Pontos Internos"}, 
		{"uiItemSelAllElements", "Todos os Elementos"}, 
		{"uiItemSelAll", "Selecionar Tudo"}, 
		{"uiItemRemoveSel", "Deselecionar Tudo"}, 
		 
		// Menu Interactive Processor 
		{"uiMenuInteractiveProc", "Interativo"}, 
		{"uiItemSolution", "Solu\u00e7\u00e3o"}, 
		{"uiItemReport", "Relatorio"}, 
		 
		// Menu Equations 
		{"uiMenuEquations", "Equa\u00e7\u00f5es"}, 
		{"uiItemAutoEquations", "Equa\u00e7\u00f5es Automaticas"}, 
		{"uiItemNBNEquations", "Equa\u00e7\u00f5es n\u00f3 a n\u00f3"}, 
		 
		// Menu Elements 
		{"uiMenuElements", "Elementos"}, 
		{"uiItemMatricialShape", "Fun\u00e7\u00f5es de Forma"}, 
		{"uiItemGetU", "Deslocamentos"}, 
		{"uiItemBMatrix", "Derivadas das Fun\u00e7\u00f5es de Forma"}, 
		{"uiItemGetStrain", "Deforma\u00e7\u00f5es"}, 
		{"uiItemCMatrix", "Matriz Constitutiva"}, 
		{"uiItemGetStress", "Tens\u00e3o"}, 
		{"uiItemCompleteStiffness", "Matriz de Rigidez Completa"}, 
		{"uiItemReducedStiffness", "Matriz de Rigidez Reduzida"}, 
		{"uiItemCompleteEquivalentNodalForces", "For\u00e7as Nodais Equivalentes"}, 
		{"uiItemReducedEquivalentNodalForces", "For\u00e7as Nodais Equivalentes Reduzidas"}, 
		{"uiItemCompleteNodalForces", "For\u00e7as Nodais"}, 
		{"uiItemReducedNodalForces", "For\u00e7as Nodais Reduzidas"}, 
		{"uiItemElementEquilibrium", "Equilibrio do Elemento"}, 
		
		{"uiItemTransformationMatrix", "Matriz de Transforma\u00e7\u00e3o"}, 
		{"uiItemLocalCompleteEquivalentNodalForces", "For\u00e7as Nodais Equivalentes no Sistema Local"}, 
		{"uiItemLocalCompleteNodalForces", "For\u00e7as Nodais no Sistema Local"}, 
		{"uiItemLocalDisplacements", "Deslocamentos no Sistema Local"}, 
		{"uiItemLocalStiffness", "Matriz de Rigidez Local"},
		{"uiItemLocalEquilibrium", "Equilibrio Local do Elemento"}, 
		
		// Menu Model 
		{"uiMenuModel", "Modelo"}, 
		{"uiItemModelStiffness", "Matriz de Rigidez Completa"}, 
		{"uiItemModelReducedStiffness", "Matriz de Rigidez Completa Reduzida"}, 
		{"uiItemModelEquivalentNodalForces", "For\u00e7as Nodais Equivalentes"}, 
		{"uiItemModelEquivalentNodalReducedForces", "For\u00e7as Nodais Equivalentes Reduzidas"}, 
		{"uiItemModelNodalForces", "For\u00e7as Nodais"}, 
		{"uiItemModelReducedNodalForces", "For\u00e7as Nodais Reduzidas"}, 
		{"uiItemModelEquilibriumFull", "Equilibrio do Modelo (K*d = P - Fe)"}, 
		{"uiItemModelEquilibriumRed", "Equilibrio do Modelo (Kred*d = Pred - Fe-red)"}, 
		{"uiItemModelEquilibrium", "Equilibrio do Modelo (P = K*d - Fe)"}, 
		 
		// Menu Window 
		{"uiMenuWindow", "Janela"}, 
		{"uiItemCascade", "Cascata"}, 
		{"uiItemTile", "Lado a Lado"}, 
		 
		// ToolBar File
		{"uiBtnOpen", "Abrir Modelo"}, 
		{"uiBtnSave", "Salvar Modelo"}, 
		{"uiBtnSaveAs", "Salvar Modelo Como..."}, 
		{"uiBtnUndo", "Desfazer"}, 
		{"uiBtnRedo", "Refazer"}, 
		{"uiBtnSetting", "Configura\u00e7\u00f5es"}, 
		 
		// ToolBar Learn 
		{"uiBtnHelp", "Ajuda"}, 
		
		// ToolBar Natural Coords 
		{"uiBtnNaturalCoords", "Coordenadas Naturais"}, 
		
		// ToolBar Points
		{"uiBtnAddPoint", "Adicionar Ponto"}, 
		{"uiBtnAddBarPoint", "Adicionar Ponto a Uma Barra"},
		{"uiBtnRemovePoint", "Remover Ponto"}, 
		
		// ToolBar Select
		{"uiBtnSelPoints", "Selecionar Pontos"}, 
		{"uiBtnSelElements", "Selecionar Elementos"}, 
		
		// ToolBar Load Combination
		{"uiBtnLoadCombination", "Combina\u00e7\u00f5es de Carregamento"}, 
		
		// ToolBar Zoom
		{"uiBtnZoom", "Janela"}, 
		{"uiBtnZoomIn", "Mais Zoom"}, 
		{"uiBtnZoomOut", "Menos Zoom"}, 
		{"uiBtnZoomAll", "Tudo"}, 
		{"uiBtnFit", "Extens\u00e3o"}, 
		{"uiBtnZoomPrevious", "\u00daltimo Zoom"}, 
		{"uiBtnRedraw", "Redesenhar"}, 
		 
		// ToolBar Projection
		{"uiProjectionXY", "Proje\u00e7\u00e3o no Plano XY"},
		{"uiProjectionYZ", "Proje\u00e7\u00e3o no Plano YZ"},
		{"uiProjectionXZ", "Proje\u00e7\u00e3o no Plano XZ"},
		{"uiIsometricSEView", "Perspectiva SE"},
		{"uiIsometricSWView", "Perspectiva SW"},
		{"uiAngIncr", "Angulo de Incremento"},
		{"uiRotateinXaxis", "Rotacionar em torno de X"},
		{"uiRotateinYaxis", "Rotacionar em torno de Y"},
		{"uiRotateinZaxis", "Rotacionar em torno de Z"},
		
		// ToolBar View
		{"uiPan", "Mover Janela"},
		{"uiScale", "Escala"},
		{"uiRotatePlaneXY", "Rotacionar em torno do plano XY"},
		{"uiRotate", "Rotacionar"},

// ****************************************************************************
//								Commands
// ****************************************************************************
		
		
		// Equations Commands
		{"uiCmdAutomaticEquations", "Equa\u00e7\u00f5es automaticamente numeradas."},
		{"uiCmdShowSelectedEquations", "Selecione as equa\u00e7\u00f5es a serem mostradas e [ bot\u00e3o direito ] para executar."},
		{"uiCmdNodeByNodeEquations", "Selecione as equa\u00e7\u00f5es na ordem a serem numeradas e [ bot\u00e3o direito ] para executar."},
		
		// Displacements Commands
		{"uiCmdMatricialShape", "Selecione o elemento para exibir sua matriz de fun\u00e7\u00e3o de forma e [ bot\u00e3o direito ] para executar."},
		
			
// ****************************************************************************
//								Buttons
// ****************************************************************************


		{"btnOk", "Aceitar"},
		{"btnCancel", "Cancelar"},	
		{"btnApply", "Aplicar"},
		{"btnAdd", "Add"},
		
		
// ****************************************************************************
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoPointsOnSelectedElements", "N\u00e3o existem pontos em nenhum dos elementos selecionados."},
		{"uiMsgNoSelectedElements", "Nenhum elemento foi selecionado."},
		{"uiMsgNoSelectedNodes", "Nenhum n\u00f3 foi selecionado."},
		{"uiMsgCommand", "Comando: "},
		
		{"uiMsgEquation", "Equa\u00e7\u00e3o"},
		{"uiMsgOfTheElement", "do elemento"},
		{"uiMsgStiffnessMatrix", "Matriz de Rigidez"},
		{"uiMsgForcesVector", "Vetor de For\u00e7a"},
		{"uiMsgDisplacementsVector", "Vetor de Deslocamentos"},
		{"uiMsgModel", "Modelo"},
		{"uiMsgError", "N\u00e3o \u00e9 poss\u00edvel exibir a matriz.\nTente gerar o relat\u00f3rio."}, 
		{"uiMsgElement", "Elemento"},
		{"uiMsgNode", "N\u00f3"},
		{"uiMsgGauss", "Gauss"},
		{"uiMsgPoint", "Ponto"},	
		
		{"uiMsg1Report", "Para gerar o relat\u00f3rio o problema deve ter sido solucionado."},
		{"uiMsg2Report", "Resolver o problema?"},
		{"uiTitleReport", "Alerta Relat\u00f3rio!!!"},
		
		{"uiMsgProcessing", "Processando... por favor, espere."},
		{"uiMsgSolution1", "Foram necess\u00e1rios "},
		{"uiMsgSolution2", " milisegundos para processar."},
		
		{"uiMsgSelectFirstPoint", "Selecione o primeiro n\u00f3..."},
		{"uiMsgSelectSecondPoint", "Selecione o segundo n\u00f3..."},
		
// ****************************************************************************
//								Dialogs
// ****************************************************************************
		
		// Open Learn Dialog
		{"uiMsgOpenLearn", "INSANE-Learn Aviso!"},
		{"uiMsg1OpenLearn", "INSANE-Learn foi desenvolvido para solucionar problemas de Steady State."},
		{"uiMsg2OpenLearn", "Esse problema \u00e9 do tipo "},
		{"uiMsg3OpenLearn", "."},
		{"uiMsg4OpenLearn", "Deseja continuar mesmo assim?"},
		
		
		{"uiBMatrixDialog", "Matriz B"},
		{"uiDMatrixDialog", "Matriz D"},
		{"uiStrainDialog", "\u03B5 = B * d"},
		{"uiStressDialog", "\u03c3 = D * B * d"},
		{"uiUDialog", "U = N * d "},
		{"uiElementCompleteForcesDialog", "Vetor de For\u00e7as Totais Completo"},
		{"uiElementCompleteNodalForcesDialog", "Vetor de For\u00e7as Nodais Completo"},
		{"uiElementCompleteEquivalentNodalForcesDialog", "Vetor de For\u00e7as Nodais Equivalente Completo"},
		{"uiElementCompleteStiffnessDialog", "Matriz de Rigidez Completa do Elemento"},
		{"uiElementEquilibriumDialog", "p = k * d - fe"},
		{"uiElementReducedForcesDialog", "Vetor de For\u00e7as Reduzido"},
		{"uiElementReducedNodalForcesDialog", "Vetor de For\u00e7as Nodais Reduzido"},
		{"uiElementReducedEquivalentNodalForcesDialog", "Vetor de For\u00e7as Nodais Equivalente Reduzido"},
		{"uiElementReducedStiffnessDialog", "Matriz de Rigidez Reduzida"},
		{"uiFrameElementLocalStiffnessDialog", "Matriz de Rigidez Local"},
		{"uiFrameElementTransformationMatrixDialog", "Matriz de Transforma\u00e7\u00e3o do Elemento"},
		{"uiMatricialShapeDialog", "Matriz das Fun\u00e7\u00f5es de Forma"},
		{"uiModelCompleteForcesDialog", "Vetor de For\u00e7as Completo do Modelo"},
		{"uiErrorDialog", "Erro - Sem Mem\u00f3ria Dispon\u00edvel"},
		{"uiModelCompleteStiffnessDialog", "Matriz de Rigidez Completa do Modelo"},
		{"uiModelReducedForcesDialog", "Vetor de For\u00e7as Reduzido do Modelo"},
		{"uiModelCompleteNodalForcesDialog", "Vetor de For\u00e7as Nodais Completo do Modelo"},
		{"uiModelEquilibriumDialog", "P = K * d - Feq"},
		{"uiModelEquilibriumFullDialog", "K * d = P - Feq"},
		{"uiModelEquilibriumRedDialog", "Kred * d = Pred - Feq-red"},
		{"uiModelReducedNodalForcesDialog", "Vetor de For\u00e7as Nodais Reduzido do Modelo"},
		{"uiModelReducedStiffnessDialog", "Matriz de Rigidez Reduzida do Modelo"},
		{"uiElementLocalDisplacementsDialog", "Deslocamentos no Sistema Local"},
		{"uiElementCompleteLocalNodalForcesDialog", "For\u00e7as Nodais no Sistema Local"},
		{"uiElementCompleteLocalEquivalentNodalForcesDialog", "For\u00e7as Nodais Equivalente no Sistema Local"},
		{"uiElementLocalEquilibriumDialog", "Equilibrio Local do Elemento"},		
		
		//Settings Dialog
		{"uiComposersSettingsDialog", "Vista"},
		{"uiGridSettingsDialog", "Grid"},
		{"uiNodesSettingsDialog", "N\u00f3s"},
		{"uiGaussSettingsDialog", "Gauss"},
		{"uiPointsSettingsDialog", "Pontos"},
		{"uiElementsSettingsDialog", "Elementos"},
		{"uiEquationsSettingsDialog", "Equa\u00e7\u00f5es"},
		{"uiNodalLoadSettingsDialog", "Carreg. Nodal"},
		{"uiElementLoadSettingsDialog", "Carreg. Elemento"},
		
		//Composers Settings Panel
		{"uiNodesComposersSettings", "Ver N\u00f3s (Ligado)"},
		{"uiGaussComposersSettings", "Ver Gauss (Ligado)"},
		{"uiPointsComposersSettings", "Ver Pontos (Ligado)"},
		{"uiElementsComposersSettings", "Ver Elementos (Ligado)"},
		{"uiEquationsComposersSettings", "Ver Equa\u00e7\u00f5es (Ligado)"},
		{"uiRestraintsComposersSettings", "Ver Restri\u00e7\u00f5es (Ligado)"},
		{"uiAxisComposersSettings", "Ver Eixos XYZ (Ligado)"},
		{"uiNodalLoadsComposersSettings", "Ver Carregamento Nodal (Ligado)"},
		{"uiElementLoadsComposersSettings", "Ver Carregamento no Elemento (Ligado)"},
		
		//Label Settings Panel
		{"uilabelLabelSettings", "Nome"},
		{"uiFontLabelSettings", "Fonte"},
		{"uiSizeLabelSettings", "Tam."},
		{"uiPlainLabelSettings", "Plano"},
		{"uiBoldLabelSettings", "Negrito"},
		{"uiItalicLabelSettings", "It\u00e1lico"},
		{"uiLabelOnLabelSettings", "Nome Ligado"},
		{"uiColorLabelSettings", "Cor"},
		{"uiChooseLabelColorLabelSettings", "Escolha a Cor do Nome"},
		
		//Equations Settings Panel
		{"uiRxColorEquationsSettings", "Escolha a Cor de Rx"},
		{"uiRyColorEquationsSettings", "Escolha a Cor de Ry"},
		{"uiRzColorEquationsSettings", "Escolha a Cor de Rz"},
		{"uiMxColorEquationsSettings", "Escolha a Cor de Mx"},
		{"uiMyColorEquationsSettings", "Escolha a Cor de My"},
		{"uiMzColorEquationsSettings", "Escolha a Cor de Mz"},
		
		//Element Load Panel
		{"uiElementLoadSettings", "Carreg."},
		{"uiAreaElementLoadSettings", "\u00c0rea"},
		{"uiLineElementLoadSettings", "Linha"},
		{"uiVolumeElementLoadSettings", "Volume"},
		{"uiPointElementLoadSettings", "Pontual"},
		{"uiAreaColorSettings", "Escolha a Cor do Carregamento de \u00c1rea"},
		{"uiLineColorSettings", "Escolha a Cor do Carregamento de Linha"},
		{"uiVolumeColorSettings", "Escolha a Cor do Carregamento de Volume"},
		{"uiPointColorSettings", "Escolha a Cor do Carregamento Pontual"},
		
		//Add New Point
		{"uiNewPoint", "Novo"},
		{"uiLastCoordPoint", "\u00daltima Coord. :"},
		{"uiPoint", "Ponto"},
		{"uiValidPoint", "Entre uma coordenada v\u00e1lida."},
		
		//Report Dialog
		{"uiDialogReport", "Di\u00e1logo do Relat\u00f3rio"},
		{"uiHideReport", "Esconder"},
		{"uiShowReport", "Mostrar"},
		{"uiReport", "Relat\u00f3rio"},
		{"uiNodeEquationsReport", "Equa\u00e7\u00f5es dos n\u00f3s"},
		{"uiDisplacementsReport", "Deslocamentos"},
		{"uiStrainReport", "Deforma\u00e7\u00e3o"},
		{"uiStressReport", "Tens\u00e3o"},
		{"uiShapeFunctionsReport", "Fun\u00e7\u00f5es de forma"},
		{"uiDerivedShapeFunctionsReport", "Deriv. das fun\u00e7\u00f5es de forma"},
		{"uiConstitutiveReport", "Matriz constitutiva"},
		{"uiNodalLoadsReport", "For\u00e7as nodais"},
		{"uiEquivalentNodalLoadsReport", "For\u00e7as nodais equivalentes"},
		{"uiTotalNodalLoadReport", "For\u00e7as totais nodais"},
		{"uiTransformationReport", "Matriz de transforma\u00e7\u00e3o"},
		{"uiLocalStiffnessReport", "Matriz de rigidez local"},
		{"uiElementStiffnessReport", "Matriz de rigidez global"},
		{"uiElementEquilibriumReport", "Equil\u00edbrio do elemento"},
		{"uiModelReport", "Modelo"},
		{"uiModelStiffnessReport", "Matriz de rigidez do modelo"},
		{"uiModelEquilibriumReport", "Equil\u00edbrio do modelo"},
		
		//Distance Dialog
		{"uiMsgDistance", "Dist\u00e2ncia"},
		{"uiMsgEnterTheDistance", "Entre com o valor da dist\u00e2ncia do primeiro n\u00f3:"},
	};
}
