/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2007
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
 * Class containig localized settings for br.dees.ufmg.insane.ui.rich.full<br>
 * Portuguese version.
 * 
 * @author Flavio
 * @since April 2007
 */
public class UiRichFull_pt extends ListResourceBundle {
	
	/* (non-Javadoc)
	 * @see java.util.ListResourceBundle#getContents()
	 */
	protected Object[][] getContents() {
		return contents;
	}
	
	static final Object[][] contents = {
		
		// Insert key/value pairs here
		
		//Menu File
		{"mFile", "Arquivo"},
		{"mNew", "Novo"},
		{"mOpen", "Abrir"},
		{"mSave", "Salvar"},
		{"mSaveAs", "Salvar Como"},
		{"mClose", "Fechar"},
		{"mPrint", "Imprimir"},
		{"mExit", "Sair"},
	    		
		//File menu mnemonics
		{"mneFile", "65"},
		{"mneNew", "78"},
		{"mneOpen", "65"},
		{"mneSave", "83"},
		{"mneSaveAs", "67"},
		{"mneClose", "70"},
		{"mnePrint", "73"},
		{"mneExit", "82"},
		
		//Menu Settings
		{"mSettings", "Configurar"},
		{"mLanguageS", "Idioma"},

		//Menu Settings menmonics
		{"mneSettings", "67"},
		{"mneLanguageS", "73"},

		//Menu Help
		{"mHelp", "Ajuda"},
		{"mHelpTopics", "T\u00f3picos da Ajuda"},
		{"mBugReport", "Relatar Erro"},
		{"mAbout", "Sobre"},

		//Menu Help mnemonics
		{"mneHelp", "65"},
		{"mneHelpTopics", "84"},
		{"mneBugReport", "82"},
		{"mneAbout", "83"},

		//File Toolbar
		{"tNew", "Novo Modelo"},
		{"tOpen", "Abrir Modelo"},
		{"tSave", "Salvar Modelo"},
		{"tSaveAs", "Salvar Modelo Como"},
		{"tPrint", "Imprimir a \u00c1rea de Desenho"},

		//GUI
		{"gCoords", "Coordenadas"},
		{"gGrid", "Grade"},
		{"gSnap", "Alinhar \u00e0 grade"},
		{"gKeyboard", "Teclado"},
		{"gNotFound", "n\u00e3o encontrado."},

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

		//AboutDialog
		{"aboutClose", "Fechar"},
		{"aboutTitle", "Sobre o INSANE"},
		
		//Test Interfaces - TO BE DELETED
		{"uiTest01", "menu1A-PT"},
		{"uiTest02", "menu1B-PT"},
		{"uiTest03", "item1A-PT"},
		{"uiTest04", "item1B-PT"},
		{"uiTest05", "N1A-PT"},
		{"uiTest06", "N1B-PT"},
		{"uiTest07", "E1A-PT"},
		{"uiTest08", "E1B-PT"},
		{"uiTest09", "W1A-PT"},
		{"uiTest10", "W1B-PT"},
		{"uiTest11", "menu2A-PT"},
		{"uiTest12", "menu2B-PT"},
		{"uiTest13", "item2A-PT"},
		{"uiTest14", "item2B-PT"},
		{"uiTest15", "N2A-PT"},
		{"uiTest16", "E2A-PT"},
		{"uiTest17", "W2A-PT"},
		{"uiTest18", "Janela"},
		
		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}
