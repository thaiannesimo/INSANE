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
 * Default (English) version.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since April 2007
 */
public class UiRichFull extends ListResourceBundle {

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
      { "mFile", "File" },
      { "itmNew", "New" },
      { "mOpen", "Open" },
      { "itmOpen", "Open..." },
      { "itmOpenGeometry", "Open geometry" },
      { "itmOpenMesh", "Open mesh" },
      { "itmOpenSolution", "Open solution" },
      { "itmOpenAttributes", "Open attributes" },
      { "itmResults", "Open results" },
      { "itmSave", "Save" },
      { "itmSaveAs", "Save as" },
      { "mImport", "Import" },
      { "itmLearnSolutionXMLFiles", "Import learn solution XML" },
      { "itmFemBinFiles", "Import FEM file" },
      { "itmPostpXMLFiles", "Import postp XML" },
      { "mLoad", "Load" },
      { "itmLoadFemBinFiles", "Load FEM files" },
      { "itmLoadPostpXMLFiles", "Load postp XML" },
      { "itmGfemXMLFiles", "Import attributes" },
      { "itmOpenLinearAnalysisResults", "Linear analysis" },
      { "itmOpenNonLinearAnalysisResults", "Non-linear analysis" },
      { "itmOpenInfluenceLine", "Influence line" },
      { "itmOpenModalAnalysisResults", "Modal analysis" },
      { "itemAnsysToInsaneFiles", "Import ANSYS files" },
      { "itemAbaqusToInsaneFiles", "Import ABAQUS files" },
      { "itemMeshlessnodes", "Import NASTRAN to meshless" },
      { "itmImportSettings", "Import settings" },
      { "itmPostpModelList", "Postp models" },
      { "itmClose", "Close" },
      { "itmExits", "Exit" },

      // Menu File mnemonics

      // Menu Help
      { "mHelp", "Help" },
      { "mHelpTopics", "Help topics" },
      { "mLanguageS", "Language" },
      { "mBugReport", "Bug report" },
      { "mAbout", "About" },

      // Menu Help mnemonics
      { "mneHelp", "72" },
      { "mneHelpTopics", "72" },
      { "mneLanguageS", "76" },
      { "mneBugReport", "66" },
      { "mneAbout", "65" },

      // GUI
      { "gCoords", "Coordinates" },
      { "gGrid", "Grid" },
      { "gSnap", "Snap" },
      { "gKeyboard", "Keyboard" },
      { "gNotFound", "not found." },

      // Menu View
      { "cmdZoomIn", "Zoom in executed." },
      { "cmdZoomOut", "Zoom out executed." },

      // Modules buttons
      { "modGeometry", "Geometry" },
      { "modMesh", "Mesh" },
      { "modProcessor", "Processor" },
      { "modPostProcessor", "Post-processor" },

      // Bug report dialog
      { "bug1", "For comments, feedback and bug reports, please send a mail to:" },
      { "bug2", "INSANE bug report" },

      // Save properties file
      { "cmSavingFile", "Error saving file" },

      // Grid, Snap and Keyboard state buttons
      { "cmGrid1", "Grid off." },
      { "cmGrid2", "Grid on." },
      { "cmSnap1", "Snap off." },
      { "cmSnap2", "Snap on." },
      { "cmKeyboard1", "Keyboard off." },
      { "cmKeyboard2", "Keyboard on." },

      // AboutDialog
      { "aboutClose", "Close" },
      { "aboutTitle", "About INSANE" },

      // END OF LOCALIZED KEY/VALUE PAIRS
  };

}
