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
 * br.dees.ufmg.insane.ui.rich.full<br>
 * Portuguese version.
 * 
 * @author Flavio Fonseca
 * @since April 2008
 */
public class UiRichSolution_pt extends ListResourceBundle {

  /**
   * {@inheritDoc}.
   **/
  @Override
  protected Object[][] getContents() {
    return CONTENTS;
  }

  static final Object[][] CONTENTS = {

      // Insert key/value pairs here

      // General messages
      { "gmException", "Uma exceção ocorreu durente a análise do modelo." },
      { "gmFile", "O arquivo" },
      { "gmDoesntExist", "não existe." },
      { "gmError", "Erro" },
      { "gmErrorOpen", "Não foi possével abrir o arquivo." },
      { "gmThreadError", "Erro de thread" },

      // Solver interface
      { "siSolverTitle", "PROCESSADOR INSANE" },
      { "siLoad", "Carregar" },
      { "siLoadFile", "Carregar arquivo" },
      { "siSave", "Salvar" },
      { "siSaveTo", "Salvar em" },
      { "siSetFile", "Definir arquivo" },
      { "siSetPersistence", "Definir persistência" },
      { "siBinary", "como objeto binário" },
      { "siXML", "Persistência XML" },
      { "siSolve", "Processar" },
      { "siClose", "Fechar" },
      { "siStartSolve", "Processamento iniciado." },
      { "siSolvedIn", "Processado em" },
      { "siSeconds", "segundos." },
      { "siEndSolve", "Processamento finalizado." },
      { "siMustSetFile", "Você deve definir um arquivo!" },

      // Step Writer
      { "swConsoleWriter", "Console" },
      { "swConsole", "Console" },
      { "swStepWriter", "Console Insane" },
      { "swStaticEqPath", "Trajetéria de equilíbrio estática" },
      { "swSuccessSaved", "foi salvo com sucesso." },
      { "swStep", "PASSO" },
      { "swLoadFactor", "FATOR DE CARGA" },
      { "swIteration", "ITERAÇÃO" },
      { "swError", "ERRO" },
      { "swConvergence", "CONVERGÊNCIA" },
      { "swDynamicEqPath", "Trajetória de equilíbrio dinâmica" },
      { "swNonLinearDynamicEqPath", "Trajetória de equilíbrio dinâmica não-linear" },
      { "swLoadComb", "Combinação de carga" },
      { "swNo", "Nó" },
      { "swModalVibration", "Vibração modal" },
      { "swSolvingFor", "Processando para" },
      { "swVibrationModes", "modos de vibração." },
      { "swSteadyState", "Estado estacionário" },

      // Menu Solution
      { "uiMenuSolution", "Solução" },
      { "uiOpenLearn", "Abrir solução interativa" },
      { "uiLoadSolver", "Abrir processador" }

      // END OF LOCALIZED KEY/VALUE PAIRS
  };

}
