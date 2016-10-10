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

package br.ufmg.dees.insane.langpack;

import java.util.ListResourceBundle;

/**
 * Class containing localized settings for package
 * br.dees.ufmg.insane.ui.rich.meshJOGL<br>
 * Portuguese version.
 * 
 * @author Carlos Henrique Belem Vilela
 * @since 13 January 10
 */
public class UiRichMeshJOGL_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Commands

      // ElementsAttributesCommand
      { "cmdElementAtt", "Não existe nenhuma aresta!" },

      // NodeAttributesCommand
      { "cmdNodeAtt", "Não existe nenhum vértice!" },

      // VerifyDataConsistence
      { "cmdVerifyDataOk", "Os dados estão corretos!" },
      { "cmdVerifyDataProblem", "Os dados estão incorretos!" },

      // Dialogs
      // ChooseCombinableDialog
      { "dlgCombinableWarning", "Escolha outro tipo de \"combinable\", o escolhido não é válido!" },

      // CreateNewConcLoadDialog
      { "dlgCNCLTitle", "Carga concentrada" },
      { "dlgCNCLWarning", "Uma carga concentrada com o mesmo nome já existe!" },

      // CreateNewLineLoadDialog
      { "dlgCNLLTitle", "Carga Linear" },
      { "dlgCNLLWarning", "Uma carga linear com o mesmo nome já existe!" },

      // CreateNewAreaLoadDialog
      { "dlgCNALTitle", "Carga de área" },
      { "dlgCNALWarning", "Uma carga de área com o mesmo nome já existe!" },

      // CreateNewLoadCombinationDialog
      { "dlgCNLCTitle", "Combinação de cargas" },
      { "dlgCNLCNewCombination", "< Nova combinação >" },
      { "dlgCNLCNoLoadCasesToShow", "Nenhum caso de carga para mostrar!" },
      { "dlgCNLCWarning", "Uma combinação de carga com o mesmo nome já existe!" },

      // CreateNewLoadingAndLoadCaseDialog
      { "dlgCNLATitle", "Carregamento e caso de carga" },
      { "dlgCNLANewLoadCase", "Novo caso de carga:" },
      { "dlgCNLANoLoadCasesToShow", "Nenhum caso de carga para mostrar!" },
      { "dlgCNLAScaleFactor", "Fator de escala" },
      { "dlgCNLAWarning", "Um carregamento / caso de carga com o mesmo nome já existe!" },

      // CreateNewLoadingDialog
      { "dlgCNLWarning", "Um carregamento com o mesmo nome já existe!" },

      // ElementsAttibutesDialog
      { "dlgElementAttTitle", "Atributos dos elementos" },
      { "dlgElementAttDegeneration", "Degeneração" },
      { "dlgElementAttTemperature", "Variações de temperatura" },
      { "dlgElementAttReleases", "Liberações" },
      { "dlgElementAttPreStrains", "Deformações prévias" },
      { "dlgElementAttInitial", "Carregamento nodal inicial equivalente" },
      { "dlgElementAttChooseDegeneration", "Escolha a degeneração do elemento:" },
      { "dlgElementAttNoDegenerationsToSelect", "Nenhuma degeneração para mostrar!" },
      { "dlgElementAttTemperaturePosition", "Posição da variação" },
      { "dlgElementAttReleaseDirection", "Direção da liberação" },
      { "dlgElementAttPreStrainDirection", "Direção da deformação prévia" },
      { "dlgElementAttInitialEquivalentLoads", "Carregamento nodal inicial equivalente" },
      { "dlgElementAttChooseCurrentLoading", "Escolha o carregamento corrente" },
      { "dlgElementAttWarning", "Alguns valores não foram digitados corretamente. " },

      // LoadCaseDialog
      { "dlgLCAddLoading", "Adicionar Carregamento" },
      { "dlgLCRemoveLoading", "Remover Carregamento" },
      { "dlgLCNoLoadCasesToShow", "Nenhum caso de carga para mostrar!" },
      { "dlgLCScaleFactor", "Fator de escala" },

      // LoadCombinationDialog
      { "dlgLCombLoadCombination", "Combinação de carga" },
      { "dlgLCombCombinations", "Combinações" },
      { "dlgLCombLoadCasesInUse", "Casos de carga utilizados" },
      { "dlgLCombLoadCasesNotInUse", "Casos de carga não utilizados" },
      { "dlgLCombNewCombination", "< Nova combinação >" },
      { "dlgLCombNoLoadCasesToShow", "Nenhum caso de carga para mostrar!" },

      // LoadingElementsConcentratedDialog
      { "dlgLECTitle", "Carga concentrada no Elemento" },
      { "dlgLECChooseLoading", "Escolha o carregamento corrente" },
      { "dlgLECChooseConcLoad", "Escolha a carga concentrada corrente" },
      { "dlgLECWarning", "As distâncias são inválidas!" },

      // LoadingElementsDistributedDialog
      { "dlgLEDTitle", "Carga distribuída no elemento" },
      { "dlgLEDChooseLoading", "Escolha o carregamento corrente" },
      { "dlgLEDChooseLineLoad", "Escolha a carga distribuída corrente" },
      { "dlgLEDWarning", "As distâncias são inválidas!" },
      { "dlgLEDWarning2", "Alguns valores não estão corretos!" },

      // LoadingElementsAreaDialog
      { "dlgLEATitle", "Carga de área no elemento" },
      { "dlgLEAChooseLoading", "Escolha o carregamento corrente" },
      { "dlgLEAChooseAreaLoad", "Escolha a carga de área corrente" },
      { "dlgLEAWarning", "As distâncias são inválidas!" },

      // LoadingNodesDialog
      { "dlgLNTitle", "Carga Nodal" },
      { "dlgLNChooseLoading", "Escolha o carregamento corrente" },
      { "dlgLNWarning", "Alguns valores não estão corretos!" },

      // LoadNameDialog
      { "dlgLNameNewLoad", "Nova carga" },

      // ModelCrossSectionList
      { "dlgMCSLTitle", "Degeneração" },

      // NodeAttributesDialog
      { "dlgNodeAttTitle", "Atributos dos nós" },
      { "dlgNodeAttRestraintDirection", "Direção da restrição" },
      { "dlgNodeAttSpringDirection", "Direção da mola" },
      { "dlgNodeAttPreDispDirection", "Dir. do pré-deslocamento" },
      { "dlgNodeAttMassDirection", "Direção da massa" },
      { "dlgNodeAttConstraintDirection", "Direção da restrição" },
      { "dlgNodeAttAngleDirection", "Direção do ângulo" },
      { "dlgNodeAttWarning", "Alguns valores não estão corretos!" },
      { "dlgNodeAttEnrichmentType", "Tipos de enriquecimento" },

      // Commons
      { "warning", "Atenção" },
      { "file", "Arquivo" },
      { "doesntExist", "não existe" },
      { "errorMessage", "Mensagem de erro" },
      { "openError", "Não é possível abrir o arquivo!" },
      { "fileOverrided", "Um modelo com mesmo nome foi encontrado e substituído!" },
      { "saveAs", "Salvar como" },
      { "exists", "existe" },
      { "replaceFile", "Quer substituí-lo?" },
      { "saveError", "Não é possível salvar o arquivo!" },
      { "newLoading", "Novo carregamento:" },
      { "loading", "Carregamento" },
      { "loadCase", "Caso de carga" },
      { "noLoadingsToShow", "Nenhum carregamento para mostrar!" },
      { "modify", "Modificar" },
      { "accept", "Aceitar" },
      { "value", "Valor" },
      { "valueI", "Valor (inicial)" },
      { "valueF", "Valor (final)" },
      { "new", "novo" },
      { "select", "Selecionar" },
      { "update", "Atualizar" },
      { "remove", "Remover" },
      { "add", "Adicionar" },
      { "length", "Comprimento:" },
      { "dist", "Dist:" },
      { "loadDirection", "Direção da carga" },
      { "distA", "Dist (A):" },
      { "distB", "Dist (B):" },
      { "valueA", "Valor (A)" },
      { "valueB", "Valor (B)" },
      { "close", "Fechar" }

  };

}
