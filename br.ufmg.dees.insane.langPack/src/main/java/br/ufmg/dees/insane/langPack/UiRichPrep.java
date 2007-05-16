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
 * Class containig localized settings for package br.dees.ufmg.insane.ui.rich.prep<br>
 * Default (english) version.
 * 
 * @author Reginaldo
 * @since 15/05/2007
 */
public class UiRichPrep extends ListResourceBundle {
	
	/* (non-Javadoc)
	 * @see java.util.ListResourceBundle#getContents()
	 */
	protected Object[][] getContents() {
		return contents;
	}
	
	static final Object[][] contents = {
		
		// Insert key/value pairs here
		
		//Menu Help
		{"mHelp", "Help"},
		{"mHelpTopics", "Help Topics"},
		{"mLanguageS", "Language"},
		{"mBugReport", "Bug Report"},
		{"mAbout", "About"},

		//Menu Help mnemonics
		{"mneHelp", "72"},
		{"mneHelpTopics", "72"},
		{"mneLanguageS", "76"},
		{"mneBugReport", "66"},
		{"mneAbout", "65"},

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
		
		//Menu File
		{"uiMnuFile", "File"},
		{"uiItemNew", "New"},
		{"uiOpen", "Open..."},
		{"uiSave", "Save..."},
		{"uiSave As", "Save As..."},
		{"uiClose", "Close"},
		{"uiPrint", "Print..."},
		{"uiExit", "Exit"},
		
		//Menu Geometry
		{"uiMnuGeometry", "Geometry"},
		{"uiParallel", "Parallel Copies..."},
		{"uiMove", "Move Edges..."},
		{"uiMoveNodes", "Move Vertex..."},
		{"uiBreakAt", "Break at..."},
		{"uiJoin", "Join Two Edges"},
		{"uiDivide", "Divide..."},

		
		// END OF LOCALIZED KEY/VALUE PAIRS
	};
	
}