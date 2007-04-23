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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.full<br>
 * Default (english) version.
 * 
 * @author Flavio
 * @since April 2007
 */
public class UiRichFull extends ListResourceBundle {
	
	/* (non-Javadoc)
	 * @see java.util.ListResourceBundle#getContents()
	 */
	protected Object[][] getContents() {
		return contents;
	}
	
	static final Object[][] contents = {
		
		// Insert key/value pairs here
		
		//Menu File
		{"mFile", "File"},
		{"mNew", "New"},
		{"mOpen", "Open"},
		{"mSave", "Save"},
		{"mSaveAs", "Save As"},
		{"mClose", "Close"},
		{"mPrint", "Print"},
		{"mExit", "Exit"},
	    
		//File menu mnemonics
		{"mneFile", "70"},
		{"mneNew", "78"},
		{"mneOpen", "79"},
		{"mneSave", "83"},
		{"mneSaveAs", "65"},
		{"mneClose", "67"},
		{"mnePrint", "80"},
		{"mneExit", "88"},

		//Menu Settings
		{"mSettings", "Settings"},
		{"mLanguageS", "Language"},

		//Menu Settings menmonics
		{"mneSettings", "83"},
		{"mneLanguageS", "76"},

		//Menu Help
		{"mHelp", "Help"},
		{"mHelpTopics", "Help Topics"},
		{"mBugReport", "Bug Report"},
		{"mAbout", "About"},

		//Menu Help mnemonics
		{"mneHelp", "72"},
		{"mneHelpTopics", "72"},
		{"mneBugReport", "66"},
		{"mneAbout", "65"},

		//File Toolbar
		{"tNew", "New Model"},
		{"tOpen", "Open Model"},
		{"tSave", "Save Model"},
		{"tSaveAs", "Save Model As"},
		{"tPrint", "Print the Canvas"},

		//GUI
		{"gCoords", "Coordinates"},
		{"gGrid", "Grid"},
		{"gSnap", "Snap"},
		{"gKeyboard", "Keyboard"},
		{"gNotFound", "not found."},

		//Modules buttons
		{"modGeometry", "Geometry"},
		{"modMesh", "Mesh"},
		{"modProcessor", "Processor"},
		{"modPostProcessor", "Post-Processor"},

		//Bug report dialog
		{"bug1", "For comments, feedback and bug reports, please send a mail to:"},
		{"bug2", "INSANE Bug Report"},

		//Save properties file
		{"cmSavingFile", "Error saving file"},
		
		//AboutDialog
		{"aboutClose", "Close"},
		{"aboutTitle", "About INSANE"},
		
		//Test Interfaces - TO BE DELETED
		{"uiTest01", "menu1A-EN"},
		{"uiTest02", "menu1B-EN"},
		{"uiTest03", "item1A-EN"},
		{"uiTest04", "item1B-EN"},
		{"uiTest05", "N1A-EN"},
		{"uiTest06", "N1B-EN"},
		{"uiTest07", "E1A-EN"},
		{"uiTest08", "E1B-EN"},
		{"uiTest09", "W1A-EN"},
		{"uiTest10", "W1B-EN"},
		{"uiTest11", "menu2A-EN"},
		{"uiTest12", "menu2B-EN"},
		{"uiTest13", "item2A-EN"},
		{"uiTest14", "item2B-EN"},
		{"uiTest15", "N2A-EN"},
		{"uiTest16", "E2A-EN"},
		{"uiTest17", "W2A-EN"},
		{"uiTest18", "Window"},
		
		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}