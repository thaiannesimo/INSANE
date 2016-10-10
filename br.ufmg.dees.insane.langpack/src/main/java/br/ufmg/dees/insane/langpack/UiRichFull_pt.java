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
 * Class containing localized settings for br.dees.ufmg.insane.ui.rich.full<br>
 * Portuguese version.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since April 2007
 */
public class UiRichFull_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      // Menu File
      { "mFile", "Arquivo" },
      { "itmNew", "Novo" },
      { "mOpen", "Abrir" },
      { "itmOpen", "Abrir..." },
      { "itmOpenGeometry", "Abrir Geometria" },
      { "itmOpenMesh", "Abrir Malha" },
      { "itmOpenSolution", "Abrir solução" },
      { "itmOpenAttributes", "Abrir atributos" },
      { "itmResults", "Abrir resultados" },
      { "itmSave", "Salvar" },
      { "itmSaveAs", "Salvar como" },
      { "mImport", "Importar" },
      { "itmLearnSolutionXMLFiles", "Importar solução Learn XML" },
      { "itmFemBinFiles", "Importar arquivos FEM" },
      { "itmPostpXMLFiles", "Importar XML postp" },
      { "mLoad", "Carregar" },
      { "itmLoadFemBinFiles", "Carregar arquivos FEM" },
      { "itmLoadPostpXMLFiles", "Carregar XML postp" },
      { "itmOpenLinearAnalysisResults", "Análise linear" },
      { "itmOpenNonLinearAnalysisResults", "Análise não-linear" },
      { "itmOpenInfluenceLine", "Linha de influência" },
      { "itmOpenModalAnalysisResults", "Análise modal" },
      { "itemAnsysToInsaneFiles", "Importar arquivo do ANSYS" },
      { "itmGfemXMLFiles", "Importar atributos" },
      { "itemAnsysToInsaneFiles", "Importar arquivo do ANSYS" },
      { "itemAbaqusToInsaneFiles", "Importar arquivo do ABAQUS" },
      { "itemMeshlessnodes", "Importar arquivo NASTRAN para meshless" },
      { "itmImportSettings", "Atribuição de importação" },
      { "itmPostpModelList", "Modelos postp" },
      { "itmClose", "Fechar" }, { "itmExits", "Sair" },

      // Menu File mnemonics

      // Menu Help
      { "mHelp", "Ajuda" },
      { "mHelpTopics", "Tópicos da ajuda" },
      { "mLanguageS", "Idioma" },
      { "mBugReport", "Relatar erro" },
      { "mAbout", "Sobre" },

      // Menu Help mnemonics
      { "mneHelp", "65" },
      { "mneHelpTopics", "84" },
      { "mneLanguageS", "73" },
      { "mneBugReport", "82" },
      { "mneAbout", "83" },

      // GUI
      { "gCoords", "Coordenadas" },
      { "gGrid", "Grade" },
      { "gSnap", "Captura" },
      { "gKeyboard", "Teclado" },
      { "gNotFound", "não encontrado." },

      // Menu View
      { "cmdZoomIn", "Zoom in executado." },
      { "cmdZoomOut", "Zoom out executado." },

      // Modules buttons
      { "modGeometry", "Geometria" },
      { "modMesh", "Malha" },
      { "modProcessor", "Processador" },
      { "modPostProcessor", "Pós-processador" },

      // Bug report dialog
      { "bug1", "Para fazer comentários e sugestões ou relatar erros, "
        + "por favor envie um e-mail para:" },
      { "bug2", "Relatar Erro INSANE" },

      // Save properties file
      { "cmSavingFile", "Erro gravando arquivo" },

      // Grid, Snap and Keyboard state buttons
      { "cmGrid1", "Grade desligada." },
      { "cmGrid2", "Grade ligada." },
      { "cmSnap1", "Captura desligada." },
      { "cmSnap2", "Captura ligada." },
      { "cmKeyboard1", "Teclado desligado" },
      { "cmKeyboard2", "Teclado ligado" },

      // AboutDialog
      { "aboutClose", "Fechar" }, { "aboutTitle", "Sobre o INSANE" }

      // END OF LOCALIZED KEY/VALUE PAIRS
  };

}
