package br.ufmg.dees.insane.langPack; 
 
 
import java.util.ListResourceBundle; 
 
/** 
* Class containig localized settings for package br.dees.ufmg.insane.ui.rich.learn 
* Default (english) version. 
* 
* @author Fern\ufffdndez, Luiz 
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
// 										Menus 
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
		{"uiItemExtents", "Extens\ufffdo"}, 
		{"uiItemAll", "Tudo"}, 
		{"uiItemLastZoom", "\ufffdltimo Zoom"}, 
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
		{"uiItemNBNEquations", "Equa\ufffd\ufffdes N\ufffd a N\ufffd"}, 
		 
		// Menu Displacements 
		{"uiMenuDisplacements", "Deslocamentos"}, 
		{"uiItemMatricialShape", "Matriz Fun\ufffd\ufffdo de Forma"}, 
		{"uiItemGetU", "Matriz U"}, 
		 
		// Menu Strain X Displacements 
		{"uiMenuStrainXDisplacements", "Deforma\ufffd\ufffdo X Deslocamentos"}, 
		{"uiItemBMatrix", "Matriz B"}, 
		{"uiItemGetStrain", "Ver Deforma\ufffd\ufffdo"}, 
		 
		// Menu Stress X Strain 
		{"uiMenuStressXStrain", "Tens\ufffdo X Deforma\ufffd\ufffdo"}, 
		{"uiItemCMatrix", "Matriz C"}, 
		{"uiItemGetStress", "Ver Tens\ufffdo"}, 
		 
		// Menu Element Equilibrium 
		{"uiMenuElementEquilibrium", "Equil\ufffdbrio do Elemento"}, 
		{"uiItemElementEquilibrium", "Equil\ufffdbrio do Elemento"}, 
		{"uiItemCompleteStiffness", "Matriz de Rididez"}, 
		{"uiItemReducedStiffness", "Matriz de Rididez Reduzida"}, 
		{"uiItemCompleteForces", "Vetor de For\ufffdas"}, 
		{"uiItemReducedForces", "Vetor de For\ufffdas Reduzido"}, 
		 
		// Menu Model Equilibrium 
		{"uiMenuModelEquilibrium", "Equil\ufffdbrio do Modelo"}, 
		{"uiItemModelEquilibrium", "Equil\ufffdbrio do Modelo"}, 
		{"uiItemModelStiffness", "Matriz de Rigidez"}, 
		{"uiItemModelReducedStiffness", "Matriz de Rigidez Reduzida"}, 
		{"uiItemModelForces", "Vetor de For\ufffdas"}, 
		{"uiItemModelReducedForces", "Vetor de For\ufffdas Reduzido"}, 
		{"uiItemModelNodalForces", "For\ufffdas Nodais"}, 
		{"uiItemModelReducedNodalForces", "Vetor de For\ufffdas Nodais Reduzido"}, 
		 
		 // Menu Learn 
		{"uiLearnToolBar", "Learn"}, 
		{"uiBtnEquations", "Equa\ufffd\ufffdes"}, 
		{"uiBtnElement", "Elemento"}, 
		{"uiBtnModel", "Modelo"}, 
		{"uiBtnSolution", "Solu\ufffd\ufffdo"}, 
		{"uiBtnHelp", "Ajuda"}, 
		 
// **************************************************************************** 
// 								ToolBars 
// **************************************************************************** 
		 
		 
		// File ToolBar 
		{"uiFileToolBar", "Arquivo"}, 
		{"uiBtnOpen", "Abrir Modelo"}, 
		{"uiBtnSave", "Salvar Modelo"}, 
		{"uiBtnSaveAs", "Salvar Modelo Como"}, 
		{"uiBtnPrint", "Imprimir"}, 
		 
		// Edit ToolBar 
		{"uiEditToolBar", "Editar"}, 
		{"uiBtnUndo", "Desfazer"}, 
		{"uiBtnRedo", "Refazer"}, 
		{"uiBtnCut", "Recortar"}, 
		{"uiBtnCopy", "Copiar"}, 
		{"uiBtnPaste", "Colar"}, 
		{"uiBtnDelete", "Apagar"}, 
		 
		// Zoom ToolBar 
		{"uiZoomToolBar", "Zoom"}, 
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
		
		// Displacements Commands
		{"uiCmdMatricialShape", "Selecione o elemento para exibir sua matriz de fun\ufffd\ufffdo de forma e [ bot\ufffdo direito ] para executar."},
			
			
// ****************************************************************************
//								Messages
// ****************************************************************************
		
		
		{"uiMsgNoSelectedElements", "Nenhum elemento foi selecionado."},
		{"uiMsgNoSelectedNodes", "Nenhum n\ufffd foi selecionado."},
		{"uiMsgCommand", "Comando: "},
		
		
// ****************************************************************************
//								Dialogs
// ****************************************************************************

		
		{"uiElement", "Elemento"},
		{"uiIntegrationPoint", "Ponto de Integra\ufffd\ufffdo"},
		
		// Matricial Shape Dialog
		{"uiMatricialShape", "Matriz Fun\ufffd\ufffdo de Forma"},
		
		
	};
	
}
