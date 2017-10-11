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

package br.ufmg.dees.insane.util.io;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.PrintStream;

/**
 * Class for manage i/o files.
 * 
 * @author Samuel
 *
 */
public class InputOutputFiles {

  /**
   * Returns the reader.
   * @param file file to be read
   * @return reader
   */
  public static FileReader getReader(String file) {
    FileReader reader = null;
    try {
      reader = new FileReader(file);
    } catch (Exception e) {
      //does nothing
    }
    return reader;
  }

  /**
   * Reads a line.
   * @param fi file reader
   * @return line
   * @throws Exception e
   */
  public static String readLine(FileReader fi) throws Exception {
    try {
      String temp = "";
      int ret = 0;
      char tc;
      boolean found = false;
      while ((!found) && (ret != -1)) {
        ret = fi.read();
        if (ret != -1) {
          tc = (char) ret;
          if (tc == '\n') {
            found = true;
          } else {
            temp += tc;
          }
        }
      }
      return temp;
    } catch (Exception e) {
      String msg = "ERROR IN READING DATA: class: ReadDataFileCommad.java project:xyzPlot\n" + e.getMessage();
      throw new Exception(msg);
    }
  }

  /**
   * @param fi
   *          file reader
   * @param s
   *          tag ex: %BEGIN_DATA or %END_DATA ...
   * @return the line
   */
  public static String findLineStartingWithString(FileReader fi, String s) {
    String temp = "";
    do {
      try {
        temp = readLine(fi);
      } catch (Exception e) {
        return null;
      }
    } while (!temp.startsWith(s));
    return temp;
  }

  /**
   * @param file
   *          output file (parentPath + File.separator + fileName + extension)
   * @param extension
   *          extension
   * @return printer
   */
  public static PrintStream getPrinter(String file, String extension) {
    File outputFile = new File(file + extension);
    // Creation of output data stream
    DataOutputStream fo = null;
    try {
      fo = new DataOutputStream(new FileOutputStream(outputFile));
    } catch (FileNotFoundException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    // Creation of the output print stream
    PrintStream printer = new PrintStream(fo);
    return printer;
  }

}
