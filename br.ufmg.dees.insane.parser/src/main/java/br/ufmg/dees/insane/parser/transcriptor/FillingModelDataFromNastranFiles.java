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

package br.ufmg.dees.insane.parser.transcriptor;

import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.StringTokenizer;

/**
 * A class to fill the model from Nastran data file.
 * 
 * @author Frederico Mol
 * @since 15/05/2013
 */
public class FillingModelDataFromNastranFiles {

  /**
   * @param fi file reader
   * @return string.
   * @throws Exception e
   */
  private static String readLine(FileReader fi) throws Exception {
    try {
      String temp = "";
      int ret = 0;
      char tc;
      boolean achou = false;
      while ((!achou) && (ret != -1)) {
        ret = fi.read();
        if (ret != -1) {
          tc = (char) ret;
          if (tc == '\n') {
            achou = true;
          } else {
            temp += tc;
          }
        }
      }
      return temp;
    } catch (Exception e) {
      String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
      throw new Exception(msg);
    }
  }

  /**
   * @param fi file reader
   * @param s string
   * @return string
   */
  private static String findLineStartingWithString(FileReader fi, String s) {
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
   * @param fi file reader
   * @param md model
   */
  public static void readMaterial(FileReader fi, TranscriptionModel md) {

    MaterialTranscription[] mat = new MaterialTranscription[1];
    double ex = 0;
    double n = 0;
    double g = 0;

    String line = "";
    // line = findLineStartingWithString(fi, "MAT1");
    do {
      try {
        line = readLine(fi);
        if (line.startsWith("MAT1")) {

          StringTokenizer st = new StringTokenizer(line);
          @SuppressWarnings("unused")
          String i1 = st.nextToken().trim(); // MAT1
          @SuppressWarnings("unused")
          String i2 = st.nextToken().trim(); // ID
          String i3 = st.nextToken().trim(); // ELASTICITY MODULUS
          String i4 = st.nextToken().trim(); // POISSON

          ex = Double.parseDouble(i3);
          n = Double.parseDouble(i4);

        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    } while (!line.equalsIgnoreCase(""));

    g = ex / (2 * (1 + n));

    mat[0] = new MaterialTranscription(ex, n, g);

    md.setMaterials(mat);

  }

  /**
   * @param md model
   * @return array
   */
  public static SectionTranscription[] readSection(TranscriptionModel md) {
    SectionTranscription[] sec = new SectionTranscription[1];
    String s = "sec1";
    sec[0] = new SectionTranscription(s, md.getMaterials()[0]);

    return sec;
  }

  /**
   * @param fi file reader
   * @param md model
   * @param gL gl
   */
  public static void readNode(FileReader fi, TranscriptionModel md, int gL) {

    ArrayList<NodeTranscription> no = new ArrayList<NodeTranscription>();
    String line = "";
    // line = findLineStartingWithString(fi, "GRID");

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("GRID")) {
          StringTokenizer st = new StringTokenizer(line);

          st.nextToken().trim();
          String noid = st.nextToken().trim(); // node ID number
          @SuppressWarnings("unused")
          String cs = st.nextToken(); // node coordinate system
          String xArq = st.nextToken(); // node coordinate system
          String yArq = st.nextToken();
          String zArq = st.nextToken();

          double x = Double.parseDouble(xArq);
          double y = Double.parseDouble(yArq);
          double z = Double.parseDouble(zArq);
          NodeTranscription aux = new NodeTranscription(x, y, z, noid, gL);
          no.add(aux);

        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.startsWith("ENDDATA"));

    NodeTranscription[] noSet = new NodeTranscription[no.size()];
    for (int i = 0; i < no.size(); i++) {
      noSet[i] = no.get(i);
    }

    md.setNodes(noSet);
  }

  /**
   * @param md model.
   */
  public static void defElementsNodes(TranscriptionModel md) {
    NodeTranscription[] nos = md.getNodes();
    ElementTranscription[] elem = md.getElements();

    for (int i = 0; i < nos.length; i++) {
      ArrayList<ElementTranscription> elNo = new ArrayList<ElementTranscription>();
      for (int j = 0; j < elem.length; j++) {
        NodeTranscription[] inc = elem[j].getInc();
        for (int k = 0; k < inc.length; k++) {
          if (inc[k].getId().equalsIgnoreCase(nos[i].getId())) {
            elNo.add(elem[j]);
          }
        }
      }
      ElementTranscription[] elNoSet = new ElementTranscription[elNo.size()];
      for (int j = 0; j < elNo.size(); j++) {
        elNoSet[j] = elNo.get(j);
      }
      nos[i].setElem(elNoSet);
    }
  }

  /**
   * @param fi file reader
   * @param gL gl
   * @param md model
   */
  public static void readRestriction(FileReader fi, int gL, TranscriptionModel md) {
    findLineStartingWithString(fi, "     NODE");
    String line = "";
    do {
      try {
        line = readLine(fi);
        if (!line.startsWith("     NODE")) {
          StringTokenizer st = new StringTokenizer(line);
          int nt = st.countTokens();
          String id = "";

          if (nt == 4) {
            id = st.nextToken().trim();
            String label = st.nextToken().trim();

            switch (gL) {
            case 1:
              if (label.equalsIgnoreCase("UX")) {
                md.getNode(id).getRestrGL()[0] = true;
              }
              break;

            case 2:
              if (label.equalsIgnoreCase("UX")) {
                md.getNode(id).getRestrGL()[0] = true;
              } else if (label.equalsIgnoreCase("UY")) {
                md.getNode(id).getRestrGL()[1] = true;
              }
              break;

            case 3:
              if (label.equalsIgnoreCase("UX")) {
                md.getNode(id).getRestrGL()[0] = true;
              } else if (label.equalsIgnoreCase("UY")) {
                md.getNode(id).getRestrGL()[1] = true;
              } else if (label.equalsIgnoreCase("UZ")) {
                md.getNode(id).getRestrGL()[2] = true;
              }
              break;
            default:
              break;
            }
          }

        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

  }

  /**
   * @param fi file reader
   * @param md model
   * @param ref ref
   * @param s string
   */
  public static void readElement(FileReader fi, TranscriptionModel md, int ref, SectionTranscription s) {

    ArrayList<ElementTranscription> el = new ArrayList<ElementTranscription>();
    ElementTranscription aux = null;
    String classeE = null;
    String line = "";

    do {
      try {
        line = readLine(fi);
        if (line.startsWith("CQUAD4")) {

          StringTokenizer st = new StringTokenizer(line);

          @SuppressWarnings("unused")
          String i1 = st.nextToken().trim(); // CQUAD4
          String i2 = st.nextToken().trim(); // ELEMENT NUMBER
          @SuppressWarnings("unused")
          String i3 = st.nextToken().trim(); // ELEMENT PROPERTY ID NUMBER
          String no1 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 1
          String no2 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 2
          String no3 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 3
          String no4 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 4

          ArrayList<String> incNosArray = new ArrayList<String>();
          incNosArray.add(no1);
          incNosArray.add(no2);
          incNosArray.add(no3);
          incNosArray.add(no4);

          NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
          for (int i = 0; i < incNosArray.size(); i++) {
            incNos[i] = md.getNode(incNosArray.get(i));
          }

          classeE = "ParametricElement.QuadrilateralCell.Q4";
          String nome = i2;
          aux = new ElementTranscription(incNos, nome, classeE, s, md);
          el.add(aux);

        } else if (line.startsWith("CTRIA3")) {

          StringTokenizer st = new StringTokenizer(line);

          @SuppressWarnings("unused")
          String i1 = st.nextToken().trim(); // CTRIA3
          String i2 = st.nextToken().trim(); // ELEMENT NUMBER
          @SuppressWarnings("unused")
          String i3 = st.nextToken().trim(); // ELEMENT PROPERTY ID NUMBER
          String no1 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 1
          String no2 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 2
          String no3 = st.nextToken().trim(); // ELEMENT INCIDENCE NODE 3

          ArrayList<String> incNosArray = new ArrayList<String>();
          incNosArray.add(no1);
          incNosArray.add(no2);
          incNosArray.add(no3);

          NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
          for (int ii = 0; ii < incNosArray.size(); ii++) {
            incNos[ii] = md.getNode(incNosArray.get(ii));
          }

          classeE = "ParametricElement.Triangular.T3";
          String nome = i2;
          aux = new ElementTranscription(incNos, nome, classeE, s, md);
          el.add(aux);
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    ElementTranscription[] elSet = new ElementTranscription[el.size()];
    for (int i = 0; i < el.size(); i++) {
      elSet[i] = el.get(i);
    }

    md.setElements(elSet);
  }

  /**
   * @param fi file reader
   * @param md model
   * @return array.
   */
  public static int[] readElementType(FileReader fi, TranscriptionModel md) {
    int[] val = new int[2];

    int gL = 0;
    int ref = 0;

    String line = "";
    String analise = null;

    do {
      try {

        if (line.startsWith("CQUAD4")) {

          gL = 2; // plane analysis
          ref = 4;
          analise = "PlaneStressMfree";

        } else if (line.startsWith("CTRIA3")) {

          gL = 2;
          ref = 3;
          analise = "PlaneStress";
        }

        // if (gL == 3) {
        // analise = "Solid";
        // } else if (gL == 2 & analiseNum == 0) {

        // } else if (gL == 2 & analiseNum == 1) {
        // analise = "Axisymmetric";
        // } else if (gL == 2 & analiseNum == 2) {
        // analise = "PlaneStrainMfree";
        // }
        md.setAnalysis(analise);
        line = readLine(fi);

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    val[0] = gL;
    val[1] = ref;

    return val;
  }

}
