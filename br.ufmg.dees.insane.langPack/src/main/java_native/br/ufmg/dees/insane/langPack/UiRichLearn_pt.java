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
		{"uiMenuEquations", "Equa��es"},
		{"uiItemAutoEquations", "Equa��es Autom�ticas"},
		{"uiItemShowSelEquations", "Mostrar Equa��es Selecionadas"},
		{"uiItemNBNEquations", "Equa��es N� Por N�"},
		{"uiItemEquationsHelp", "Ajuda Equa��es"},
		
		// Menu Displacements
		{"uiMenuDisplacements", "Deslocamentos"},
		{"uiItemMatricialShape", "Matriz Fun��o de Forma"},
		{"uiItemGetU", "Matriz U"},
		{"uiItemDisplacementsHelp", "Ajuda Deslocamentos"},
		
		// Menu Strain X Displacements
		{"uiMenuStrainXDisplacements", "Deforma��o X Deslocamentos"},
		{"uiItemBMatrix", "Matriz B"},
		{"uiItemGetStrain", "Ver Deforma��o"},
		{"uiItemStrainXDisplacementsHelp", "Ajuda Deforma��o X Deslocamentos"},
		
		// Menu Stress X Strain
		{"uiMenuStressXStrain", "Tens�o X Deforma��o"},
		{"uiItemCMatrix", "Matriz C"},
		{"uiItemGetStress", "Ver Tens�o"},
		{"uiItemStressXStrainHelp", "Atuda Tens�o X Deforma��o"},
		
		// Menu Element Equilibrium
		{"uiMenuElementEquilibrium", "Equil�brio do Elemento"},
		{"uiItemElementEquilibrium", "Equil�brio do Elemento"},
		{"uiItemCompleteStiffness", "Matriz de Rididez"},
		{"uiItemReducedStiffness", "Matriz de Rididez Reduzida"},
		{"uiItemCompleteForces", "Vetor de For�as"},
		{"uiItemReducedForces", "Vetor de For�as Reduzido"},
		{"uiItemElementEquilibriumHelp", "Ajuda Equil�brio do Elemento"},
		
		// Menu Model Equilibrium
		{"uiMenuModelEquilibrium", "Equil�brio do Modelo"},
		{"uiItemModelEquilibrium", "Equil�brio do Modelo"},
		{"uiItemModelStiffness", "Matriz de Rigidez"},
		{"uiItemModelReducedStiffness", "Matriz de Rigidez Reduzida"},
		{"uiItemModelForces", "Vetor de For�as"},
		{"uiItemModelReducedForces", "Vetor de For�as Reduzido"},
		{"uiItemModelNodalForces", "For�as Nodais"},
		{"uiItemModelReducedNodalForces", "Vetor de For�as Nodais Reduzido"},
		{"uiItemModelEquilibriumHelp", "Ajuda Equil�brio do Modelo"},
		
	    // Menu Model Solution
		{"uiMenuModelSolution", "Solu��o do Modelo"},
		{"uiItemGetSolution", "Ver Solu��o"},
		{"uiItemModelSolutionHelp", "Ajuda Solu��o do Modelo"},
		
		// Menu Element Solution
		{"uiMenuElementSolution", "Solu��o do Elemento"},
		{"uiItemElementStress", "Tens�o no Elemento"},
		{"uiItemElementStrain", "Deforma��o no Elemento"},
		{"uiItemElementDisplacements", "Deslocamento no Elemento"},
		{"uiItemElementSolutionHelp", "Ajuda Solu��o do Elemento"},
		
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
		{"uiBtnFit", "Extens�o"},
		{"uiBtnZoomPrevious", "�ltimo Zoom"},
		{"uiBtnRedraw", "Redesenhar"},
		
		
// ****************************************************************************
//								Commands
// ****************************************************************************
		
		
		// Equations Commands
		{"uiCmdAutomaticEquations", "Equa��es automaticamente numeradas."},
		{"uiCmdShowSelectedEquations", "Selecione as equa��es a serem mostradas e [ bot�o direito ] para executar."},
		{"uiCmdNodeByNodeEquations", "Selecione as equa��es na ordem a serem numeradas e [ bot�o direito ] para executar."},

		
// ****************************************************************************
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoSelectedNodes", "Nenhum n� foi selecionado."},
		{"uiMsgCommand", "Command: "},
		
		
	};
	
}