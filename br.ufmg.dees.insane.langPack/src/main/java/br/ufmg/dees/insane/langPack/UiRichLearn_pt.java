package br.ufmg.dees.insane.langPack;


import java.util.ListResourceBundle;

/**
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.learn
 * Default (english) version.
 * 
 * @author Fernández, Luiz
 * @since 06/03/2007
 */
public class UiRichLearn_pt extends ListResourceBundle {
	
	/* (non-Javadoc)
	 * @see java.util.ListResourceBundle#getContents()
	 */
	protected Object[][] getContents() {
		return contents;
	}
	
	static final Object[][] contents = {

		
// ****************************************************************************
//			                    Menus
// ****************************************************************************

		// Menu Edit
		{"uiMenuEdit", "Editar"},
		{"uiItemUndo", "Desfazer"},
		{"uiItemRedo", "Refazer"},
		{"uiItemCut", "Recortar"},
		{"uiItemCopy", "Copiar"},
		{"uiItemPaste", "Colar"},
		{"uiItemSelectAll", "Selecionar Tudo"},
		{"uiItemDelete", "Deletar"},
		
		// Menu View
		{"uiMenuView", "Zoom"},
		{"uiItemWindow", "Janela"},
		{"uiItemZoomIn", "Mais Zoom"},
		{"uiItemZoomOut", "Menos Zoom"},
		{"uiItemExtents", "Extensão"},
		{"uiItemAll", "Tudo"},
		{"uiItemLastZoom", "Último Zoom"},
		{"uiItemRedraw", "Redesenhar"},
		
		// Menu Settings
		{"uiMenuSettings", "Atribuir"},
		{"uiItemSettings", "Atribuir"},
		{"uiItemGenSettings", "Geral"},
		{"uiItemLimSettings", "Limites"},
		{"uiItemGridSettings", "Grade"},
		{"uiItemScaSettings", "Escala"},
		
		// Menu Interactive Processor
		{"uiMenuInteractiveProc", "Interativo"},
		
		// Menu Equations
		{"uiMenuEquations", "Equações"},
		{"uiItemAutoEquations", "Equações Automáticas"},
		{"uiItemShowSelEquations", "Mostrar Equações Selecionadas"},
		{"uiItemNBNEquations", "Equações Nó Por Nó"},
		{"uiItemEquationsHelp", "Ajuda Equações"},
		
		// Menu Displacements
		{"uiMenuDisplacements", "Deslocamentos"},
		{"uiItemMatricialShape", "Matriz Função de Forma"},
		{"uiItemGetU", "Matriz U"},
		{"uiItemDisplacementsHelp", "Ajuda Deslocamentos"},
		
		// Menu Strain X Displacements
		{"uiMenuStrainXDisplacements", "Deformação X Deslocamentos"},
		{"uiItemBMatrix", "Matriz B"},
		{"uiItemGetStrain", "Ver Deformação"},
		{"uiItemStrainXDisplacementsHelp", "Ajuda Deformação X Deslocamentos"},
		
		// Menu Stress X Strain
		{"uiMenuStressXStrain", "Tensão X Deformação"},
		{"uiItemCMatrix", "Matriz C"},
		{"uiItemGetStress", "Ver Tensão"},
		{"uiItemStressXStrainHelp", "Atuda Tensão X Deformação"},
		
		// Menu Element Equilibrium
		{"uiMenuElementEquilibrium", "Equilíbrio do Elemento"},
		{"uiItemElementEquilibrium", "Equilíbrio do Elemento"},
		{"uiItemCompleteStiffness", "Matriz de Rididez"},
		{"uiItemReducedStiffness", "Matriz de Rididez Reduzida"},
		{"uiItemCompleteForces", "Vetor de Forças"},
		{"uiItemReducedForces", "Vetor de Forças Reduzido"},
		{"uiItemElementEquilibriumHelp", "Ajuda Equilíbrio do Elemento"},
		
		// Menu Model Equilibrium
		{"uiMenuModelEquilibrium", "Equilíbrio do Modelo"},
		{"uiItemModelEquilibrium", "Equilíbrio do Modelo"},
		{"uiItemModelStiffness", "Matriz de Rigidez"},
		{"uiItemModelReducedStiffness", "Matriz de Rigidez Reduzida"},
		{"uiItemModelForces", "Vetor de Forças"},
		{"uiItemModelReducedForces", "Vetor de Forças Reduzido"},
		{"uiItemModelNodalForces", "Forças Nodais"},
		{"uiItemModelReducedNodalForces", "Vetor de Forças Nodais Reduzido"},
		{"uiItemModelEquilibriumHelp", "Ajuda Equilíbrio do Modelo"},
		
	    // Menu Model Solution
		{"uiMenuModelSolution", "Solução do Modelo"},
		{"uiItemGetSolution", "Ver Solução"},
		{"uiItemModelSolutionHelp", "Ajuda Solução do Modelo"},
		
		// Menu Element Solution
		{"uiMenuElementSolution", "Solução do Elemento"},
		{"uiItemElementStress", "Tensão no Elemento"},
		{"uiItemElementStrain", "Deformação no Elemento"},
		{"uiItemElementDisplacements", "Deslocamento no Elemento"},
		{"uiItemElementSolutionHelp", "Ajuda Solução do Elemento"},
		
// ****************************************************************************
//							ToolBars 
// ****************************************************************************	

			
		// File ToolBar
		{"uiToolBarFile", "Arquivo"},
		{"uiBtnOpen", "Abrir Modelo"},
		{"uiBtnSave", "Salvar Modelo"},
		{"uiBtnSaveAs", "Salvar Modelo Como"},
		{"uiBtnPrint", "Imprimir"},
		
		// Edit ToolBar
		{"uiToolBarEdit", "Editar"},
		{"uiBtnUndo", "Desfazer"},
		{"uiBtnRedo", "Refazer"},
		{"uiBtnCut", "Recortar"},
		{"uiBtnCopy", "Copiar"},
		{"uiBtnPaste", "Colar"},
		{"uiBtnDelete", "Apagar"},
		
		// Zoom ToolBar
		{"uiToolBarZoom", "Zoom"},
		{"uiBtnZoom", "Janela"},
		{"uiBtnZoomIn", "Mais Zoom"},
		{"uiBtnZoomOut", "Menos Zoom"},
		{"uiBtnZoomAll", "Tudo"},
		{"uiBtnFit", "Extensão"},
		{"uiBtnZoomPrevious", "Último Zoom"},
		{"uiBtnRedraw", "Redesenhar"},
		
		
// ****************************************************************************
//								Commands
// ****************************************************************************
		
		
		// Equations Commands
		{"uiCmdAutomaticEquations", "Equações automaticamente numeradas."},
		{"uiCmdShowSelectedEquations", "Selecione as equações a serem mostradas e [ botão direito ] para executar."},
		{"uiCmdNodeByNodeEquations", "Selecione as equações na ordem a serem numeradas e [ botão direito ] para executar."},

		
// ****************************************************************************
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoSelectedNodes", "Nenhum nó foi selecionado."},
		{"uiMsgCommand", "Command: "},
		
		
	};
	
}