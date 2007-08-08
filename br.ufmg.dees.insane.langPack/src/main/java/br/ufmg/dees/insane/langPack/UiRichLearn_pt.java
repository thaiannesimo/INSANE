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
		{"uiItemExtents", "Extens\u00e3o"},
		{"uiItemAll", "Tudo"},
		{"uiItemLastZoom", "\u00daltimo Zoom"},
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
		{"uiMenuEquations", "Equa\ufffd\ufffdes"},
		{"uiItemAutoEquations", "Equa\ufffd\ufffdes Autom\ufffdticas"},
		{"uiItemShowSelEquations", "Mostrar Equa\ufffd\ufffdes Selecionadas"},
		{"uiItemNBNEquations", "Equa\ufffd\ufffdes N\ufffd Por N\ufffd"},
		{"uiItemEquationsHelp", "Ajuda Equa\ufffd\ufffdes"},
		
		// Menu Displacements
		{"uiMenuDisplacements", "Deslocamentos"},
		{"uiItemMatricialShape", "Matriz Fun\ufffd\ufffdo de Forma"},
		{"uiItemGetU", "Matriz U"},
		{"uiItemDisplacementsHelp", "Ajuda Deslocamentos"},
		
		// Menu Strain X Displacements
		{"uiMenuStrainXDisplacements", "Deforma\ufffd\ufffdo X Deslocamentos"},
		{"uiItemBMatrix", "Matriz B"},
		{"uiItemGetStrain", "Ver Deforma\ufffd\ufffdo"},
		{"uiItemStrainXDisplacementsHelp", "Ajuda Deforma\ufffd\ufffdo X Deslocamentos"},
		
		// Menu Stress X Strain
		{"uiMenuStressXStrain", "Tens\ufffdo X Deforma\ufffd\ufffdo"},
		{"uiItemCMatrix", "Matriz C"},
		{"uiItemGetStress", "Ver Tens\ufffdo"},
		{"uiItemStressXStrainHelp", "Atuda Tens\ufffdo X Deforma\ufffd\ufffdo"},
		
		// Menu Element Equilibrium
		{"uiMenuElementEquilibrium", "Equil\ufffdbrio do Elemento"},
		{"uiItemElementEquilibrium", "Equil\ufffdbrio do Elemento"},
		{"uiItemCompleteStiffness", "Matriz de Rididez"},
		{"uiItemReducedStiffness", "Matriz de Rididez Reduzida"},
		{"uiItemCompleteForces", "Vetor de For\ufffdas"},
		{"uiItemReducedForces", "Vetor de For\ufffdas Reduzido"},
		{"uiItemElementEquilibriumHelp", "Ajuda Equil\ufffdbrio do Elemento"},
		
		// Menu Model Equilibrium
		{"uiMenuModelEquilibrium", "Equil\ufffdbrio do Modelo"},
		{"uiItemModelEquilibrium", "Equil\ufffdbrio do Modelo"},
		{"uiItemModelStiffness", "Matriz de Rigidez"},
		{"uiItemModelReducedStiffness", "Matriz de Rigidez Reduzida"},
		{"uiItemModelForces", "Vetor de For\ufffdas"},
		{"uiItemModelReducedForces", "Vetor de For\ufffdas Reduzido"},
		{"uiItemModelNodalForces", "For\ufffdas Nodais"},
		{"uiItemModelReducedNodalForces", "Vetor de For\ufffdas Nodais Reduzido"},
		{"uiItemModelEquilibriumHelp", "Ajuda Equil\ufffdbrio do Modelo"},
		
	    // Menu Model Solution
		{"uiMenuModelSolution", "Solu\ufffd\ufffdo do Modelo"},
		{"uiItemGetSolution", "Ver Solu\ufffd\ufffdo"},
		{"uiItemModelSolutionHelp", "Ajuda Solu\ufffd\ufffdo do Modelo"},
		
		// Menu Element Solution
		{"uiMenuElementSolution", "Solu\ufffd\ufffdo do Elemento"},
		{"uiItemElementStress", "Tens\ufffdo no Elemento"},
		{"uiItemElementStrain", "Deforma\ufffd\ufffdo no Elemento"},
		{"uiItemElementDisplacements", "Deslocamento no Elemento"},
		{"uiItemElementSolutionHelp", "Ajuda Solu\ufffd\ufffdo do Elemento"},
		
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
		{"uiBtnFit", "Extens\ufffdo"},
		{"uiBtnZoomPrevious", "\ufffdltimo Zoom"},
		{"uiBtnRedraw", "Redesenhar"},
		
		
// ****************************************************************************
//								Commands
// ****************************************************************************
		
		
		// Equations Commands
		{"uiCmdAutomaticEquations", "Equa\ufffd\ufffdes automaticamente numeradas."},
		{"uiCmdShowSelectedEquations", "Selecione as equa\ufffd\ufffdes a serem mostradas e [ bot\ufffdo direito ] para executar."},
		{"uiCmdNodeByNodeEquations", "Selecione as equa\ufffd\ufffdes na ordem a serem numeradas e [ bot\ufffdo direito ] para executar."},

		
// ****************************************************************************
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoSelectedNodes", "Nenhum n\ufffd foi selecionado."},
		{"uiMsgCommand", "Command: "},
		
		
	};
	
}
