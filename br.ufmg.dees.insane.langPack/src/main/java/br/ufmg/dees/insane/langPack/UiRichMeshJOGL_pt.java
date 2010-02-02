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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.meshJOGL<br>
 * Portuguese version.
 * 
 * @author Vilela, Carlos Henrique Belem
 * @since 13 jan 10
 */
public class UiRichMeshJOGL_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Commands
		
		//ElementsAttributesCommand
		{"cmdElementAtt", "N\ufffdo existe nenhuma aresta!"},
					
		//NodeAttributesCommand
		{"cmdNodeAtt", "N\ufffdo existe nenhum v\ufffdrtice!"},

		//VerifyDataConsistence
		{"cmdVerifyDataOk", "Os dados est\ufffdo corretos!"},
		{"cmdVerifyDataProblem", "Os dados est\ufffdo incorretos!"},

		//Dialogs
		//ChooseCombinableDialog
		{"dlgCombinableWarning", "Escolha outro tipo de combinable, o escolhido n\ufffdo \ufffd v\ufffdlido!"},
		
		//CreateNewConcLoadDialog
		{"dlgCNCLTitle", "Carga Concentrada"},
		{"dlgCNCLWarning", "Uma carga concentrada com o mesmo nome j\ufffd existe!"},
		
		//CreateNewLineLoadDialog
		{"dlgCNLLTitle", "Carga Linear"},
		{"dlgCNLLWarning", "Uma carga linear com o mesmo nome j\ufffd existe!"},

		//CreateNewLoadCombinationDialog
		{"dlgCNLCTitle", "Combina\ufffd\ufffdo de Cargas"},
		{"dlgCNLCNewCombination", "< Nova Combina\ufffd\ufffdo >"},
		{"dlgCNLCNoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		{"dlgCNLCWarning", "Uma combina\ufffd\ufffdo de carga com o mesmo nome j\ufffd existe!"},
		
		//CreateNewLoadingAndLoadCaseDialog
		{"dlgCNLATitle", "Carregamento e Caso de Carga"},
		{"dlgCNLANewLoadCase", "Novo Caso de Carga:"},
		{"dlgCNLANoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		{"dlgCNLAScaleFactor", "Fator de Escala"},		
		{"dlgCNLAWarning", "Um carregamento / caso de carga com o mesmo nome j\ufffd existe!"},
		
		//CreateNewLoadingDialog
		{"dlgCNLWarning", "Um carregamento com o mesmo nome j\ufffd existe!"},
		
		//ElementsAttibutesDialog
		{"dlgElementAttDegeneration", "Degenera\ufffd\ufffdo"},
		{"dlgElementAttTemperature", "Mundan\ufffdas de Temperatura"},
		{"dlgElementAttReleases", "Libera\ufffd\ufffdes"},
		{"dlgElementAttPreStrains", "Deforma\ufffd\ufffdes pr\ufffdvias"},
		{"dlgElementAttInitial", "Carregamento nodal inicial equivalente"},
		{"dlgElementAttChooseDegeneration", "Escolha a degenera\ufffd\ufffdo do elemento:"},
		{"dlgElementAttNoDegenerationsToSelect", "Nenhuma degenera\ufffd\ufffdo para mostrar!"},
		{"dlgElementAttTemperaturePosition", "Posi\ufffd\ufffdo da Varia\ufffd\ufffdo"},
		{"dlgElementAttReleaseDirection", "Dire\ufffd\ufffdo da Libera\ufffd\ufffdo"},
		{"dlgElementAttPreStrainDirection", "Dire\ufffd\ufffdo da Deforma\ufffd\ufffdo Pr\ufffdvia"},
		{"dlgElementAttInitialEquivalentLoads", "Carregamento nodal inicial equivalente"},
		{"dlgElementAttChooseCurrentLoading", "Escolha o carregamento corrente"},
		{"dlgElementAttWarning", "Alguns valores n\ufffdo foram digitados corretamente. "},
		
		//LoadCaseDialog
		{"dlgLCAddLoading", "Adicionar Carregamento"},
		{"dlgLCRemoveLoading", "Remover Carregamento"},
		{"dlgLCNoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		{"dlgLCScaleFactor", "Fator de Escala"},
		
		//LoadCombinationDialog
		{"dlgLCombLoadCombination", "Combina\ufffd\ufffdo de Carga"},
		{"dlgLCombCombinations", "Combina\ufffd\ufffdes"},
		{"dlgLCombLoadCasesInUse", "Casos de Carga utilizados"},
		{"dlgLCombLoadCasesNotInUse", "Casos de Carga n\ufffdo utilizados"},
		{"dlgLCombNewCombination", "< Nova Combina\ufffd\ufffdo >"},
		{"dlgLCombNoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		
		//LoadingElementsConcentratedDialog
		{"dlgLECTitle", "Carga Concentrada no Elemento"},
		{"dlgLECChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLECChooseConcLoad", "Escolha a carga concentrada corrente"},
		{"dlgLECWarning", "As dst\ufffdncias s\ufffdo inv\ufffdlidas!"},
		
		//LoadingElementsDistributedDialog
		{"dlgLEDTitle", "Carga Distribu\ufffdda no Elemento"},
		{"dlgLEDChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLEDChooseLineLoad", "Escolha a carga distribu\ufffdda corrente"},
		{"dlgLEDWarning", "As dist\ufffdncias s\ufffdo inv\ufffdlidas!"},
		{"dlgLEDWarning2", "Alguns valores n\ufffdo est\ufffdo corretos!"},
		
		//LoadingNodesDialog
		{"dlgLNTitle", "Carga Nodal"},
		{"dlgLNChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLNWarning", "Alguns valores n\ufffdo est\ufffdo corretos!"},
		
		//LoadNameDialog
		{"dlgLNameNewLoad", "Nova Carga"},

		//ModelCrossSectionList
		{"dlgMCSLTitle", "Degenera\ufffd\ufffdo"},
		
		//NodeAttributesDialog
		{"dlgNodeAttRestraintDirection", "Dire\ufffd\ufffdo da Restri\ufffd\ufffdo"},
		{"dlgNodeAttSpringDirection", "Dire\ufffd\ufffdo da Mola"},
		{"dlgNodeAttPreDispDirection", "Dir. do Pr\ufffd-deslocamento"},
		{"dlgNodeAttMassDirection", "Dore\ufffd\ufffdo da Massa"},
		{"dlgNodeAttConstraintDirection", "Dire\ufffd\ufffdo da Constri\ufffd\ufffdo"},
		{"dlgNodeAttAngleDirection", "Dire\ufffd\ufffdo do \ufffdngulo"},
		{"dlgNodeAttWarning", "Alguns valores n\ufffdo est\ufffdo corretos!"},	
		
		//Commons
		{"warning", "Aten\ufffd\ufffdo"},
		{"file", "Arquivo"},
		{"doesntExist", "n\ufffdo existe"},
		{"errorMessage", "Mensagem de Erro"},
		{"openError", "N\ufffdo \ufffd poss\ufffdvel abrir o arquivo!"},
		{"fileOverrided", "Um modelo com mesmo nome foi encontrado e substitu\ufffddo!"},
		{"saveAs", "Salvar como"},
		{"exists", "existe"},
		{"replaceFile", "Quer substitu\ufffd-lo?"},
		{"saveError", "N\ufffdo \ufffd poss\ufffdvel salvar o arquivo!"},
		{"newLoading", "Novo Carregamento:"},
		{"loading", "Carregamento"},
		{"loadCase", "Caso de Carga"},
		{"noLoadingsToShow", "Nenhum carregamento para mostrar!"},
		{"modify", "Modificar"},
		{"accept", "Aceitar"},
		{"value", "Valor"},
		{"valueI", "Valor (Inicial)"},
		{"valueF", "Valor (Final)"},
		{"new", "novo"},
		{"select", "Selecionar"},
		{"update", "Atualizar"},
		{"remove", "Remover"},
		{"add", "Adicionar"},		
		{"length", "Comprimento:"},
		{"dist", "Dist:"},
		{"loadDirection", "Dire\ufffd\ufffdo da Carga"},
		{"distA", "Dist (A):"},
		{"distB", "Dist (B):"},
		{"valueA", "Valor (A)"},
		{"valueB", "Valor (B)"},
		{"close", "Fechar"}
	
	};

}
