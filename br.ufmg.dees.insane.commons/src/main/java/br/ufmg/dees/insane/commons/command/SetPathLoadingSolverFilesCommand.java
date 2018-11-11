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

package br.ufmg.dees.insane.commons.command;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import javax.swing.JFrame;

/**
 * SetPathLoadingSolverFiles Command.
 * @author Samuel Silva Penna
 * @since June 2014
 */
public class SetPathLoadingSolverFilesCommand implements Command {

  private String lastFolderPath;

  /**
   * Creates new GridCommand.
   * 
   * @param parent The parent JFrame
   */
  public SetPathLoadingSolverFilesCommand(JFrame parent) {

  }

  @Override
  public void execute() {
    this.savePropertiesFile();
  }

  @Override
  public void undo() {
  }

  @Override
  public void redo() {
  }

  /**
   * Save the file properties.
   */
  public void savePropertiesFile() {
    try {
      String userPath = System.getProperty("user.home");
      File insanePath = new File(userPath, ".insane");
      if (!insanePath.exists()) {
        insanePath.mkdir();
      }
      Properties properties = new Properties();
      properties.setProperty("SolverPath", lastFolderPath);
      File propertiesFile = new File(insanePath, "Insane.path2");
      properties.store(new FileOutputStream(propertiesFile), "#Insane path file");
    } catch (IOException e) {
      //does nothing
    }
  }

  /**
   * Returns lastFolderPath.
   * @return lastFolderPath
   */
  public String getLastFolderPath() {
    return lastFolderPath;
  }

  /**
   * Sets lastFolderPath.
   * @param lastFolderPath lastFolderPath
   */
  public void setLastFolderPath(String lastFolderPath) {
    this.lastFolderPath = lastFolderPath;
  }

}