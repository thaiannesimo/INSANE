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
 * Class containig localized settings for br.dees.ufmg.insane.ui.rich.full<br>
 * Portuguese version.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since April 2007
 */
public class UiRichFull_pt extends ListResourceBundle {

	/** {@inheritDoc} */
	@Override
	protected Object[][] getContents() {
		return CONTENTS;
	}

	static final Object[][] CONTENTS = {

		// Insert key/value pairs here

		//Menu File
		{"mFile", "Arquivo"},
		{"itmNew", "Novo"},
		{"mOpen", "Abrir"},
		{"itmOpen", "Abrir..."},
		{"itmOpenGeometry", "Abrir Geometria"},
		{"itmOpenMesh", "Abrir Malha"},
		{"itmOpenSolution", "Abrir Solu\u00e7\u00e3o"},
		{"itmOpenAttributes", "Abrir Atributos"},
		{"itmResults", "Abrir Resultados"},
		{"itmSave", "Salvar"},
		{"itmSaveAs", "Salvar como"},
		{"mImport", "Importar"},
		{"itmLearnSolutionXMLFiles", "Importar Solu\u00e7\u00e3o Learn XML"},
		{"itmFemBinFiles", "Importar FEM arquivos"},
		{"itmPostpXMLFiles", "Importar Postp XML"},
		{"mLoad", "Carregar"},
		{"itmLoadFemBinFiles", "Carregar FEM arquivos"},
		{"itmLoadPostpXMLFiles", "Carregar Postp XML"},
                {"itmOpenLinearAnalysisResults", "An\u00e1lise linear"},
		{"itmOpenNonLinearAnalysisResults", "An\u00e1lise n\u00e3o-linear"},
		{"itmOpenInfluenceLine", "Linha de influ\u00eancia"},
		{"itmOpenModalAnalysisResults", "An\u00e1lise modal"},
		{"itemAnsysToInsaneFiles", "Import ANSYS files"},
		{"itmGfemXMLFiles", "Importar atributos"},
		{"itemAnsysToInsaneFiles", "Importar arquivo do ANSYS"},
		{"itemAbaqusToInsaneFiles", "Importar arquivo do ABAQUS"},
        {"itemMeshlessnodes", "Importar arquivo NASTRAN para Meshless"},
		{"itmImportSettings", "Atribui\u00e7\u00e3o de importa\u00e7\u00e3o"},
		{"itmPostpModelList", "Modelos Postp"},
		{"itmClose", "Fechar"},
		{"itmExits", "Sair"},

		//Menu File mnemonics

		//Menu Help
		{"mHelp", "Ajuda"},
		{"mHelpTopics", "T\u00f3picos da Ajuda"},
		{"mLanguageS", "Idioma"},
		{"mBugReport", "Relatar Erro"},
		{"mAbout", "Sobre"},

		//Menu Help mnemonics
		{"mneHelp", "65"},
		{"mneHelpTopics", "84"},
		{"mneLanguageS", "73"},
		{"mneBugReport", "82"},
		{"mneAbout", "83"},

		//GUI
		{"gCoords", "Coordenadas"},
		{"gGrid", "Grade"},
		{"gSnap", "Captura"},
		{"gKeyboard", "Teclado"},
		{"gNotFound", "n\u00e3o encontrado."},
		
		//Menu View
		{"cmdZoomIn", "Zoom In executado."},
		{"cmdZoomOut", "Zoom Out executado."},

		//Modules buttons
		{"modGeometry", "Geometria"},
		{"modMesh", "Malha"},
		{"modProcessor", "Processador"},
		{"modPostProcessor", "P\u00f3s-Processador"},

		//Bug report dialog
		{"bug1", "Para fazer coment\u00e1rios e sugest\u00f5es ou relatar erros, por favor envie um e-mail para:"},
		{"bug2", "Relatar Erro INSANE"},

		//Save properties file
		{"cmSavingFile", "Erro gravando arquivo"},

		// Grid, Snap and Keyboard state buttons
		{"cmGrid1", "Grade desligada."},
		{"cmGrid2", "Grade ligada."},
		{"cmSnap1", "Captura desligada."},
		{"cmSnap2", "Captura ligada."},
		{"cmKeyboard1", "Teclado desligado"},
		{"cmKeyboard2", "Teclado ligado"},

		//AboutDialog
		{"aboutClose", "Fechar"},
		{"aboutTitle", "Sobre o INSANE"}

		// END OF LOCALIZED KEY/VALUE PAIRS
	};

}
