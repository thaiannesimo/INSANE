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

package br.ufmg.dees.insane.persistence.pdfreport.framed;

/**
 * A class to create a pdf report file from a INSANE xml file for a plane frame model.
 * @author Pitangueira, Roque Luiz.
 * @since 21.05.2011
 */
public class PlaneFramePdfReport extends FramedModelPdfReport {

  /**
   * Constructs an instance of PDFReport for a plane frame model and initializes the xml root and name space.
   * @param xmlFile The xml file name
   * @param pdfFile The report pdf file
   */
  public PlaneFramePdfReport(String xmlFile, String pdfFile) {
    super(xmlFile, pdfFile);
  }

  /**
   * Constructs an instance of PDFReport for plane frame model and initializes the xml root and name space.
   * @param xmlFile The xml file name
   */
  public PlaneFramePdfReport(String xmlFile) {
    super(xmlFile);
  }

  @Override
  public String[] getDisplacementLabels() {
    String[] s = new String[3];
    s[0] = "Dx";
    s[1] = "Dx";
    s[2] = "Rz";
    return s;
  }

  @Override
  public String[] getForceLabels() {
    String[] s = new String[3];
    s[0] = "Fx";
    s[1] = "Fy";
    s[2] = "Mz";
    return s;
  }

  @Override
  public String[] getSectionLabels() {
    String[] s = new String[2];
    s[0] = "Area";
    s[1] = "Iz";
    return s;
  }

}
