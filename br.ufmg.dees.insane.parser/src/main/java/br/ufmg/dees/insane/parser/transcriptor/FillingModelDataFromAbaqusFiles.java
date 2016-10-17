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
import br.ufmg.dees.insane.parser.transcriptor.modeldata.ElementTypeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modeldata.TranscriptionModel;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.StringTokenizer;

/**
 * A class to fill the model data file of ABAQUS.
 * 
 * @author Mohammad Malekan
 * @since January, 2015
 */
public class FillingModelDataFromAbaqusFiles {

  public static int probDim = 0;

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
      String msg = "ERROE IN FILE READING!!!\n" + e.getMessage();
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
    String[] varArq = new String[3];

    findLineStartingWithString(fi, " MATERIAL NUMBER");
    String line = "";

    for (int i = 0; i < 2; i++) {

      try {
        line = readLine(fi);
        StringTokenizer st = new StringTokenizer(line);
        int nt = st.countTokens();
        if (nt == 3) {
          for (int j = 0; j < 3; j++) {
            varArq[j] = st.nextToken();
          }

          if (i == 0) {
            ex = Double.parseDouble(varArq[2]);
          } else if (i == 1) {
            n = Double.parseDouble(varArq[2]);
          }

        }

      } catch (Exception e) {
        e.printStackTrace();
      }
    }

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
    findLineStartingWithString(fi, "   NODE");
    String line = "";

    do {
      try {
        line = readLine(fi);
        if (!line.startsWith("   NODE")) {
          StringTokenizer st = new StringTokenizer(line);
          int nt = st.countTokens();
          if (nt == 4) {
            String idArq = st.nextToken().trim();
            String xArq = st.nextToken();
            String yArq = st.nextToken();
            String zArq = st.nextToken();

            double x = Double.parseDouble(xArq);
            double y = Double.parseDouble(yArq);
            double z = Double.parseDouble(zArq);

            String nome = idArq;
            NodeTranscription aux = new NodeTranscription(x, y, z, nome, gL);

            no.add(aux);
          }
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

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
    findLineStartingWithString(fi, "  NODE");
    String line = "";
    do {
      try {
        line = readLine(fi);
        if (!line.startsWith("  NODE")) {
          StringTokenizer st = new StringTokenizer(line);
          int nt = st.countTokens();
          String id = "";

          if (nt == 3) {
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
   * @param s srting
   */
  public static void readElement(FileReader fi, TranscriptionModel md, int ref, SectionTranscription s) {
    ArrayList<ElementTranscription> el = new ArrayList<ElementTranscription>();
    ElementTranscription aux = null;
    String[] qV = new String[4];
    String[] oitoLUm = new String[8];
    String[] oitoLDois = new String[8];
    String[] ultQDez = new String[2];
    String[] ultQVinte = new String[4];
    String classeE = null;

    findLineStartingWithString(fi, "   ELEM");
    String line = "";

    do {
      try {
        line = readLine(fi);

        if (!line.startsWith("   ELEM")) {
          StringTokenizer st = new StringTokenizer(line);
          int nt = st.countTokens();

          switch (ref) {
          case 1:
            if (nt == 12) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[8];
              for (int i = 0; i < qN.length; i++) {
                qN[i] = st.nextToken();
              }

              ArrayList<String> incNosArray = new ArrayList<String>();
              incNosArray.add(qN[0]);
              boolean verifique = false;
              for (int i = 1; i < qN.length; i++) {
                for (int j = 0; j < incNosArray.size(); j++) {
                  if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
                    verifique = true;
                  } else {
                    verifique = false;
                    j = incNosArray.size() - 1;
                  }
                }
                if (verifique) {
                  incNosArray.add(qN[i]);
                }
              }

              NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
              for (int i = 0; i < incNosArray.size(); i++) {
                incNos[i] = md.getNode(incNosArray.get(i));
              }

              if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D8")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D8R")) && incNos.length == 8) {
                classeE = "ParametricElement.Hexahedral.H8";
              } else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SC8R") && incNos.length == 8) {
                classeE = "ParametricElement.Hexahedral.H8";
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);
            } else if (nt == 8) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[4];
              for (int i = 0; i < qN.length; i++) {
                qN[i] = st.nextToken();
              }

              ArrayList<String> incNosArray = new ArrayList<String>();
              incNosArray.add(qN[0]);
              boolean verifique = false;
              for (int i = 1; i < qN.length; i++) {
                for (int j = 0; j < incNosArray.size(); j++) {
                  if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
                    verifique = true;
                  } else {
                    verifique = false;
                    j = incNosArray.size() - 1;
                  }
                }
                if (verifique) {
                  incNosArray.add(qN[i]);
                }
              }

              NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
              for (int i = 0; i < incNosArray.size(); i++) {
                incNos[i] = md.getNode(incNosArray.get(i));
              }

              if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D4") && incNos.length == 4) {
                classeE = "ParametricElement.Tetrahedral.Tetra4";
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);
            }
            break;
          case 2:
            if (nt == 24) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[20];
              NodeTranscription[] incA = new NodeTranscription[20];
              for (int i = 0; i < ultQVinte.length; i++) {
                ultQVinte[i] = st.nextToken();
              }
              for (int i = 0; i < oitoLUm.length; i++) {
                qN[i] = oitoLUm[i];
              }
              for (int i = 0; i < oitoLDois.length; i++) {
                qN[i + oitoLUm.length] = oitoLDois[i];
              }
              for (int i = 0; i < ultQVinte.length; i++) {
                qN[i + oitoLUm.length + oitoLDois.length] = ultQVinte[i];
              }

              if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D20")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D20R")) {
                classeE = "ParametricElement.Hexahedral.H20";
                for (int i = 0; i < 20; i++) {
                  incA[i] = md.getNode(qN[i]);
                }
              }

              NodeTranscription[] incNos = { incA[3], incA[10], incA[2], incA[18], incA[6], incA[14], incA[7], incA[19],
                  incA[11], incA[9], incA[13], incA[15], incA[0], incA[8], incA[1], incA[17], incA[5], incA[12],
                  incA[4], incA[16] };

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);
            }
            break;
          case 3:
            if (nt == 14) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }
              for (int i = 0; i < oitoLUm.length; i++) {
                oitoLUm[i] = st.nextToken();
              }

              String[] qN = new String[10];
              NodeTranscription[] incNos = new NodeTranscription[10];
              for (int i = 0; i < ultQDez.length; i++) {
                ultQDez[i] = st.nextToken();
              }
              for (int i = 0; i < oitoLUm.length; i++) {
                qN[i] = oitoLUm[i];
              }
              for (int i = 0; i < ultQDez.length; i++) {
                qN[i + oitoLUm.length] = ultQDez[i];
              }
              for (int i = 0; i < qN.length; i++) {
                incNos[i] = md.getNode(qN[i]);
              }

              if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D10")) {
                classeE = "ParametricElement.Tetrahedral.Tetra10";
                for (int i = 0; i < 10; i++) {
                  incNos[i] = md.getNode(qN[i]);
                }
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);

              // } else if (nt == 10) {
              //
              // for (int i = 0; i < qV.length; i++) {
              // qV[i] = st.nextToken();
              // }
              //
              // String[] qN = new String[6];
              // for (int i = 0; i < qN.length; i++) {
              // qN[i] = st.nextToken();
              // }
              //
              // ArrayList<String> incNosArray = new ArrayList<String>();
              // incNosArray.add(qN[0]);
              // boolean verifique = false;
              // for (int i = 1; i < qN.length; i++) {
              // for (int j = 0; j < incNosArray.size(); j++) {
              // if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
              // verifique = true;
              // } else {
              // verifique = false;
              // j = incNosArray.size() - 1;
              // }
              // }
              // if (verifique) {
              // incNosArray.add(qN[i]);
              // }
              // }
              //
              // NodeTranscription[] incNos = new
              // NodeTranscription[incNosArray.size()];
              // for (int i = 0; i < incNosArray.size(); i++) {
              // incNos[i] = md.getNode(incNosArray.get(i));
              // }
              //
              // if
              // (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("C3D6")
              // && incA.length == 6) {
              // classeE = "ParametricElement.Tetrahedral.Tetra6";
              // }
              //
              // String nome = "E" + qV[0].trim();
              // aux = new ElementTranscription(incNos, nome, classeE, s, md);
              //
              // el.add(aux);
            }
            break;
          case 4:
            if (nt == 8) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[4];
              for (int i = 0; i < qN.length; i++) {
                qN[i] = st.nextToken();
              }

              ArrayList<String> incNosArray = new ArrayList<String>();
              incNosArray.add(qN[0]);
              boolean verifique = false;
              for (int i = 1; i < qN.length; i++) {
                for (int j = 0; j < incNosArray.size(); j++) {
                  if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
                    verifique = true;
                  } else {
                    verifique = false;
                    j = incNosArray.size() - 1;
                  }
                }
                if (verifique) {
                  incNosArray.add(qN[i]);
                }
              }

              NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
              for (int i = 0; i < incNosArray.size(); i++) {
                incNos[i] = md.getNode(incNosArray.get(i));
              }

              if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CAX4")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CAX4R")) && incNos.length == 4) {
                classeE = "ParametricElement.Quadrilateral.Q4";
              } else if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS4")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS4R")) && incNos.length == 4) {
                classeE = "ParametricElement.Quadrilateral.Q4";
              } else if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE4")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE4R")) && incNos.length == 4) {
                classeE = "ParametricElement.Quadrilateral.Q4";
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);

            } else if (nt == 7) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[3];
              for (int i = 0; i < qN.length; i++) {
                qN[i] = st.nextToken();
              }

              ArrayList<String> incNosArray = new ArrayList<String>();
              incNosArray.add(qN[0]);
              boolean verifique = false;
              for (int i = 1; i < qN.length; i++) {
                for (int j = 0; j < incNosArray.size(); j++) {
                  if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
                    verifique = true;
                  } else {
                    verifique = false;
                    j = incNosArray.size() - 1;
                  }
                }
                if (verifique) {
                  incNosArray.add(qN[i]);
                }
              }

              NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
              for (int i = 0; i < incNosArray.size(); i++) {
                incNos[i] = md.getNode(incNosArray.get(i));
              }

              if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CAX3") && incNos.length == 3) {
                classeE = "ParametricElement.Triangular.T3";
              } else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS3") && incNos.length == 3) {
                classeE = "ParametricElement.Triangular.T3";
              } else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE3") && incNos.length == 3) {
                classeE = "ParametricElement.Triangular.T3";
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);

            } else if (nt == 10) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[6];
              for (int i = 0; i < qN.length; i++) {
                qN[i] = st.nextToken();
              }

              ArrayList<String> incNosArray = new ArrayList<String>();
              incNosArray.add(qN[0]);
              boolean verifique = false;
              for (int i = 1; i < qN.length; i++) {
                for (int j = 0; j < incNosArray.size(); j++) {
                  if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
                    verifique = true;
                  } else {
                    verifique = false;
                    j = incNosArray.size() - 1;
                  }
                }
                if (verifique) {
                  incNosArray.add(qN[i]);
                }
              }

              NodeTranscription[] incA = new NodeTranscription[incNosArray.size()];
              NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
              for (int i = 0; i < incNosArray.size(); i++) {
                incA[i] = md.getNode(incNosArray.get(i));
              }

              if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CAX6") && incNos.length == 6) {
                classeE = "ParametricElement.Triangular.T6";
                NodeTranscription[] incC = { incA[0], incA[3], incA[1], incA[4], incA[2], incA[5] };
                incNos = incC;
              } else if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS6")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS6M")) && incNos.length == 6) {
                classeE = "ParametricElement.Triangular.T6";
                NodeTranscription[] incC = { incA[0], incA[3], incA[1], incA[4], incA[2], incA[5] };
                incNos = incC;
              } else if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE6")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE6M")) && incNos.length == 6) {
                classeE = "ParametricElement.Triangular.T6";
                NodeTranscription[] incC = { incA[0], incA[3], incA[1], incA[4], incA[2], incA[5] };
                incNos = incC;
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);
            }
            break;
          case 5:
            if (nt == 12) {

              for (int i = 0; i < qV.length; i++) {
                qV[i] = st.nextToken();
              }

              String[] qN = new String[8];
              for (int i = 0; i < qN.length; i++) {
                qN[i] = st.nextToken();
              }

              ArrayList<String> incNosArray = new ArrayList<String>();
              incNosArray.add(qN[0]);
              boolean verifique = false;
              for (int i = 1; i < qN.length; i++) {
                for (int j = 0; j < incNosArray.size(); j++) {
                  if (!incNosArray.get(j).equalsIgnoreCase(qN[i])) {
                    verifique = true;
                  } else {
                    verifique = false;
                    j = incNosArray.size() - 1;
                  }
                }
                if (verifique) {
                  incNosArray.add(qN[i]);
                }
              }

              NodeTranscription[] incA = new NodeTranscription[incNosArray.size()];
              NodeTranscription[] incNos = new NodeTranscription[incNosArray.size()];
              for (int i = 0; i < incNosArray.size(); i++) {
                incA[i] = md.getNode(incNosArray.get(i));
              }

              if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS8")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPS8R")) && incA.length == 8) {
                classeE = "ParametricElement.Quadrilateral.Q8";
                NodeTranscription[] incC = { incA[0], incA[4], incA[1], incA[5], incA[2], incA[6], incA[3], incA[7] };
                incNos = incC;
              } else if ((md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE8")
                  || md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("CPE8R")) && incA.length == 8) {
                classeE = "ParametricElement.Quadrilateral.Q8";
                NodeTranscription[] incC = { incA[0], incA[4], incA[1], incA[5], incA[2], incA[6], incA[3], incA[7] };
                incNos = incC;
              }

              String nome = "E" + qV[0].trim();
              aux = new ElementTranscription(incNos, nome, classeE, s, md);

              el.add(aux);
            }
            break;
          default:
            break;
          }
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

    ArrayList<ElementTypeTranscription> elemT = new ArrayList<ElementTypeTranscription>();

    findLineStartingWithString(fi, " LIST OF ELEMENT");
    String line = "";

    String id = null;
    String tipo = null;
    do {
      try {
        line = readLine(fi);
        if (line.startsWith(" ELEMENT TYPE")) {
          StringTokenizer st = new StringTokenizer(line);

          @SuppressWarnings("unused")
          String i1 = st.nextToken().trim();
          @SuppressWarnings("unused")
          String i2 = st.nextToken().trim();

          id = st.nextToken().trim();

          @SuppressWarnings("unused")
          String i3 = st.nextToken().trim();

          tipo = st.nextToken().trim();

          int analiseNum = 0;
          if (tipo.equalsIgnoreCase("C3D8") || tipo.equalsIgnoreCase("C3D8R")) {
            gL = 3;
            ref = 1;
          } else if (tipo.equalsIgnoreCase("SC8R")) {
            gL = 3;
            ref = 1;
          } else if (tipo.equalsIgnoreCase("C3D20") || tipo.equalsIgnoreCase("C3D20R")) {
            gL = 3;
            ref = 2;
          } else if (tipo.equalsIgnoreCase("CAX4") || tipo.equalsIgnoreCase("CAX4R")) {
            gL = 2;
            ref = 4;
            analiseNum = 1;
          } else if (tipo.equalsIgnoreCase("CAX3") || tipo.equalsIgnoreCase("CAX6")) {
            gL = 2;
            ref = 4;
            analiseNum = 1;
          } else if (tipo.equalsIgnoreCase("CPS4") || tipo.equalsIgnoreCase("CPS4R")) {
            gL = 2;
            ref = 4;
            analiseNum = 3;
          } else if (tipo.equalsIgnoreCase("CPS8") || tipo.equalsIgnoreCase("CPS8R")) {
            gL = 2;
            ref = 5;
            analiseNum = 3;
          } else if (tipo.equalsIgnoreCase("CPS3")) {
            gL = 2;
            ref = 4;
            analiseNum = 3;
          } else if (tipo.equalsIgnoreCase("CPS6") || tipo.equalsIgnoreCase("CPS6M")) {
            gL = 2;
            ref = 4;
            analiseNum = 3;
          } else if (tipo.equalsIgnoreCase("CPE4") || tipo.equalsIgnoreCase("CPE4R")) {
            gL = 2;
            ref = 4;
            analiseNum = 2;
          } else if (tipo.equalsIgnoreCase("CPE8") || tipo.equalsIgnoreCase("CPE8R")) {
            gL = 2;
            ref = 5;
            analiseNum = 2;
          } else if (tipo.equalsIgnoreCase("CPE3")) {
            gL = 2;
            ref = 4;
            analiseNum = 2;
          } else if (tipo.equalsIgnoreCase("CPE6") || tipo.equalsIgnoreCase("CPE6M")) {
            gL = 2;
            ref = 4;
            analiseNum = 2;
          } else if (tipo.equalsIgnoreCase("C3D4")) {
            gL = 3;
            ref = 1;
          } else if (tipo.equalsIgnoreCase("C3D10")) {
            gL = 3;
            ref = 3;
            // } else if (tipo.equalsIgnoreCase("C3D6")) {
            // gL = 3;
            // ref = 3;
          }

          String analise = null;
          if (gL == 3) {
            analise = "Solid";
            probDim = 3;
          } else if (gL == 2 & analiseNum == 0) {
            analise = "PlaneStress";
            probDim = 2;
          } else if (gL == 2 & analiseNum == 1) {
            analise = "Axisymmetric";
            probDim = 2;
          } else if (gL == 2 & analiseNum == 2) {
            analise = "PlaneStrain";
            probDim = 2;
          } else if (gL == 2 & analiseNum == 3) {
            analise = "PlaneStress";
            probDim = 2;
          }
          md.setAnalysis(analise);

          ElementTypeTranscription aux = new ElementTypeTranscription(id, tipo);
          elemT.add(aux);
        }

      } catch (Exception e) {
        e.printStackTrace();
      }

    } while (!line.equalsIgnoreCase(""));

    ElementTypeTranscription[] elemTSet = new ElementTypeTranscription[elemT.size()];
    for (int i = 0; i < elemT.size(); i++) {
      elemTSet[i] = elemT.get(i);
    }

    md.setElementsTypes(elemTSet);

    val[0] = gL;
    val[1] = ref;

    return val;
  }

  /**
   * @return probDim probDim
   */
  public int getProbDimension() {
    return probDim;
  }

}