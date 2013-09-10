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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.full<br>
 * Portuguese version.
 * 
 * @author Flavio Fonseca
 * @since April 2008
 */
public class UiRichSolution_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here

		//General messages
		{"gmException", "Uma exce\u00e7\u00e3o ocorreu durente a an\u00e1lise do modelo."},
		{"gmFile", "O arquivo"},
		{"gmDoesntExist", "n\u00e3o existe."},
		{"gmError", "Erro"},
		{"gmErrorOpen", "N\u00e3o foi poss\u00edvel abrir o arquivo."},
		{"gmThreadError", "Erro de Thread"},
		
		// Solver interface
		{"siSolverTitle", "PROCESSADOR INSANE"},
		{"siLoad", "Carregar"},
		{"siLoadFile", "Carregar Arquivo"},
		{"siSave", "Salvar"},
		{"siSaveTo", "Salvar em"},
		{"siSetFile", "Definir Arquivo"},
		{"siSetPersistence", "Definir Persist\u00eancia"},
		{"siBinary", "Como Objeto Bin\u00e1rio"},
		{"siXML", "Persist\u00eancia XML"},
		{"siSolve", "Processar"},
		{"siClose", "Fechar"},
		{"siStartSolve", "Processamento iniciado."},
		{"siSolvedIn", "Processado em"},
		{"siSeconds", "segundos."},
		{"siEndSolve", "Processamento finalizado."},
		{"siMustSetFile", "Voc\u00ea deve definir um arquivo!"},
		
		//Step Writer
		{"swConsoleWriter", "Console"},
		{"swConsole", "Console"},
		{"swStepWriter", "Console Insane"},
		{"swStaticEqPath", "Trajet\u00f3ria de Equil\u00edbrio Est\u00e1tica"},
		{"swSuccessSaved", "foi salvo com sucesso."},
		{"swStep", "PASSO"},
		{"swLoadFactor", "FATOR DE CARGA"},
		{"swIteration", "ITERA\u00c7\u00c3O"},
		{"swError", "ERRO"},
		{"swConvergence", "CONVERG\u00caNCIA"},
		{"swDynamicEqPath", "Trajet\u00f3ria de Equil\u00edbrio Din\u00e2mica"},
		{"swNonLinearDynamicEqPath", "Trajet\u00f3ria de Equil\u00edbrio Din\u00e2mica N\u00e3o-Linear"},
		{"swLoadComb", "Combina\u00e7\u00e3o de Carga"},
		{"swNo", "N\u00ba"},
		{"swModalVibration", "Vibra\u00e7\u00e3o Modal"},
		{"swSolvingFor", "Processando para"},
		{"swVibrationModes", "modos de vibra\u00e7\u00e3o."},
		{"swSteadyState", "Estado Estacion\u00e1rio"},
		
		//Menu Solution
		{"uiMenuSolution", "Solu\u00e7\u00e3o"},
		{"uiOpenLearn", "Abrir Solu\u00e7\u00e3o Interativa"},
		{"uiLoadSolver", "Abrir Processador"}
		
		// END OF LOCALIZED KEY/VALUE PAIRS
	};

}
