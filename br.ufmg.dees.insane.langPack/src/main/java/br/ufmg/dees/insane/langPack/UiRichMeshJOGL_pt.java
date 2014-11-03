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
		{"cmdElementAtt", "N\u00e3o existe nenhuma aresta!"},
					
		//NodeAttributesCommand
		{"cmdNodeAtt", "N\u00e3o existe nenhum v\u00e9rtice!"},

		//VerifyDataConsistence
		{"cmdVerifyDataOk", "Os dados est\u00e3o corretos!"},
		{"cmdVerifyDataProblem", "Os dados est\u00e3o incorretos!"},

		//Dialogs
		//ChooseCombinableDialog
		{"dlgCombinableWarning", "Escolha outro tipo de combinable, o escolhido n\u00e3o \u00e9 v\u00e1lido!"},
		
		//CreateNewConcLoadDialog
		{"dlgCNCLTitle", "Carga Concentrada"},
		{"dlgCNCLWarning", "Uma carga concentrada com o mesmo nome j\u00e1 existe!"},
		
		//CreateNewLineLoadDialog
		{"dlgCNLLTitle", "Carga Linear"},
		{"dlgCNLLWarning", "Uma carga linear com o mesmo nome j\u00e1 existe!"},
			
		//CreateNewAreaLoadDialog
		{"dlgCNALTitle", "Carga de \u00e1rea"},
		{"dlgCNALWarning", "Uma carga de \u00e1rea com o mesmo nome j\u00e1 existe!"},		

		//CreateNewLoadCombinationDialog
		{"dlgCNLCTitle", "Combina\u00e7\u00e3o de Cargas"},
		{"dlgCNLCNewCombination", "< Nova Combina\u00e7\u00e3o >"},
		{"dlgCNLCNoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		{"dlgCNLCWarning", "Uma combina\u00e7\u00e3o de carga com o mesmo nome j\u00e1 existe!"},
		
		//CreateNewLoadingAndLoadCaseDialog
		{"dlgCNLATitle", "Carregamento e Caso de Carga"},
		{"dlgCNLANewLoadCase", "Novo Caso de Carga:"},
		{"dlgCNLANoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		{"dlgCNLAScaleFactor", "Fator de Escala"},		
		{"dlgCNLAWarning", "Um carregamento / caso de carga com o mesmo nome j\u00e1 existe!"},
		
		//CreateNewLoadingDialog
		{"dlgCNLWarning", "Um carregamento com o mesmo nome j\u00e1 existe!"},
		
		//ElementsAttibutesDialog
		{"dlgElementAttTitle", "Atributos dos Elementos"},
		{"dlgElementAttDegeneration", "Degenera\u00e7\u00e3o"},
		{"dlgElementAttTemperature", "Mundan\u00e7as de Temperatura"},
		{"dlgElementAttReleases", "Libera\u00e7\u00f5es"},
		{"dlgElementAttPreStrains", "Deforma\u00e7\u00f5es pr\u00e9vias"},
		{"dlgElementAttInitial", "Carregamento nodal inicial equivalente"},
		{"dlgElementAttChooseDegeneration", "Escolha a degenera\u00e7\u00e3o do elemento:"},
		{"dlgElementAttNoDegenerationsToSelect", "Nenhuma degenera\u00e7\u00e3o para mostrar!"},
		{"dlgElementAttTemperaturePosition", "Posi\u00e7\u00e3o da Varia\u00e7\u00e3o"},
		{"dlgElementAttReleaseDirection", "Dire\u00e7\u00e3o da Libera\u00e7\u00e3o"},
		{"dlgElementAttPreStrainDirection", "Dire\u00e7\u00e3o da Deforma\u00e7\u00e3o Pr\u00e9via"},
		{"dlgElementAttInitialEquivalentLoads", "Carregamento nodal inicial equivalente"},
		{"dlgElementAttChooseCurrentLoading", "Escolha o carregamento corrente"},
		{"dlgElementAttWarning", "Alguns valores n\u00e3o foram digitados corretamente. "},
		
		//LoadCaseDialog
		{"dlgLCAddLoading", "Adicionar Carregamento"},
		{"dlgLCRemoveLoading", "Remover Carregamento"},
		{"dlgLCNoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		{"dlgLCScaleFactor", "Fator de Escala"},
		
		//LoadCombinationDialog
		{"dlgLCombLoadCombination", "Combina\u00e7\u00e3o de Carga"},
		{"dlgLCombCombinations", "Combina\u00e7\u00f5es"},
		{"dlgLCombLoadCasesInUse", "Casos de Carga utilizados"},
		{"dlgLCombLoadCasesNotInUse", "Casos de Carga n\u00e3o utilizados"},
		{"dlgLCombNewCombination", "< Nova Combina\u00e7\u00e3o >"},
		{"dlgLCombNoLoadCasesToShow", "Nenhum caso de carga para mostrar!"},
		
		//LoadingElementsConcentratedDialog
		{"dlgLECTitle", "Carga Concentrada no Elemento"},
		{"dlgLECChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLECChooseConcLoad", "Escolha a carga concentrada corrente"},
		{"dlgLECWarning", "As dist\u00e2ncias s\u00e3o inv\u00e1lidas!"},
		
		//LoadingElementsDistributedDialog
		{"dlgLEDTitle", "Carga Distribu\u00edda no Elemento"},
		{"dlgLEDChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLEDChooseLineLoad", "Escolha a carga distribu\u00edda corrente"},
		{"dlgLEDWarning", "As dist\u00e2ncias s\u00e3o inv\u00e1lidas!"},
		{"dlgLEDWarning2", "Alguns valores n\u00e3o est\u00e3o corretos!"},
		
		//LoadingElementsAreaDialog
		{"dlgLEATitle", "Carga de \u00e1rea no Elemento"},
		{"dlgLEAChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLEAChooseAreaLoad", "Escolha a carga de \u00e1rea corrente"},
		{"dlgLEAWarning", "As dist\u00e2ncias s\u00e3o inv\u00e1lidas!"},
		
		//LoadingNodesDialog
		{"dlgLNTitle", "Carga Nodal"},
		{"dlgLNChooseLoading", "Escolha o carregamento corrente"},
		{"dlgLNWarning", "Alguns valores n\u00e3o est\u00e3o corretos!"},
		
		//LoadNameDialog
		{"dlgLNameNewLoad", "Nova Carga"},

		//ModelCrossSectionList
		{"dlgMCSLTitle", "Degenera\u00e7\u00e3o"},
		
		//NodeAttributesDialog
		{"dlgNodeAttTitle", "Atributos dos N\u00f3s"},
		{"dlgNodeAttRestraintDirection", "Dire\u00e7\u00e3o da Restri\u00e7\u00e3o"},
		{"dlgNodeAttSpringDirection", "Dire\u00e7\u00e3o da Mola"},
		{"dlgNodeAttPreDispDirection", "Dir. do Pr\u00e9-deslocamento"},
		{"dlgNodeAttMassDirection", "Dore\u00e7\u00e3o da Massa"},
		{"dlgNodeAttConstraintDirection", "Dire\u00e7\u00e3o da Constri\u00e7\u00e3o"},
		{"dlgNodeAttAngleDirection", "Dire\u00e7\u00e3o do \u00c2ngulo"},
		{"dlgNodeAttWarning", "Alguns valores n\u00e3o est\u00e3o corretos!"},
		{"dlgNodeAttEnrichmentType", "Tipos de Enriquecimento"},
		
		//Commons
		{"warning", "Aten\u00e7\u00e3o"},
		{"file", "Arquivo"},
		{"doesntExist", "n\u00e3o existe"},
		{"errorMessage", "Mensagem de Erro"},
		{"openError", "N\u00e3o \u00e9 poss\u00edvel abrir o arquivo!"},
		{"fileOverrided", "Um modelo com mesmo nome foi encontrado e substitu\u00eddo!"},
		{"saveAs", "Salvar como"},
		{"exists", "existe"},
		{"replaceFile", "Quer substitu\u00ed-lo?"},
		{"saveError", "N\u00e3o \u00e9 poss\u00edvel salvar o arquivo!"},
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
		{"loadDirection", "Dire\u00e7\u00e3o da Carga"},
		{"distA", "Dist (A):"},
		{"distB", "Dist (B):"},
		{"valueA", "Valor (A)"},
		{"valueB", "Valor (B)"},
		{"close", "Fechar"}
	
	};

}
