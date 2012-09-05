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

import java.io.FileReader;
import java.util.ArrayList;
import java.util.StringTokenizer;

import br.ufmg.dees.insane.parser.transcriptor.modelData.ElementTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modelData.ElementTypeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modelData.MaterialTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modelData.NodeTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modelData.SectionTranscription;
import br.ufmg.dees.insane.parser.transcriptor.modelData.TranscriptionModel;

/**
 * A class to fill the model data file of ANSYS.
 * 
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class FillingModelDataFromAnsysFiles {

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
					if (tc == '\n'){
						achou = true;
					}
					else{
						temp += tc;
					}
				}
			}
			return temp;
		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			throw new Exception(msg);
		}
	} // fim de leLinha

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

	public static SectionTranscription[] readSection(TranscriptionModel md) {

		SectionTranscription[] sec = new SectionTranscription[1];
		String s = "sec1";

		sec[0] = new SectionTranscription(s, md.getMaterials()[0]);

		return sec;
	}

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
						}
					}

				}

			} catch (Exception e) {
				e.printStackTrace();
			}

		} while (!line.equalsIgnoreCase(""));

	}

	public static void readElement(FileReader fi, TranscriptionModel md, int ref, SectionTranscription s) {

		ArrayList<ElementTranscription> el = new ArrayList<ElementTranscription>();
		ElementTranscription aux = null;
		String[] qV = new String[6];
		String[] oitoLUm = new String[8];
		String[] oitoLDois = new String[8];
		String[] ultQDez = new String[2];
		String[] ultQVinte = new String[4];
		String classeE = null;

		findLineStartingWithString(fi, "    ELEM");
		String line = "";

		do {
			try {
				line = readLine(fi);

				if (!line.startsWith("    ELEM")) {
					StringTokenizer st = new StringTokenizer(line);
					int nt = st.countTokens();

					switch (ref) {
					case 1:
						if (nt == 14) {

							for (int i = 0; i < qV.length; i++) {
								qV[i] = st.nextToken();
							}

							String[] qN = new String[8];
							for (int i = 0; i < qN.length; i++) {
								qN[i] = st.nextToken();
							}

							ArrayList<String> IncNosArray = new ArrayList<String>();
							IncNosArray.add(qN[0]);
							boolean verifique = false;
							for (int i = 1; i < qN.length; i++) {
								for (int j = 0; j < IncNosArray.size(); j++) {
									if (!IncNosArray.get(j).equalsIgnoreCase(qN[i])) {
										verifique = true;
									} else {
										verifique = false;
										j = IncNosArray.size() - 1;
									}
								}
								if (verifique == true) {
									IncNosArray.add(qN[i]);
								}
							}

							NodeTranscription[] IncNos = new NodeTranscription[IncNosArray.size()];
							for (int i = 0; i < IncNosArray.size(); i++) {
								IncNos[i] = md.getNode(IncNosArray.get(i));
							}

							if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SOLID45") && IncNos.length == 8) {
								classeE = "ParametricElement.Hexahedral.H8";
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SOLID185") && IncNos.length == 8) {
								classeE = "ParametricElement.Hexahedral.H8";
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SOLID45") && IncNos.length == 4) {
								classeE = "ParametricElement.Tetrahedral.Tetra4";
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SOLID185") && IncNos.length == 4) {
								classeE = "ParametricElement.Tetrahedral.Tetra4";
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("PLANE183") && IncNos.length == 8) {
								classeE = "ParametricElement.Quadrilateral.Q8";
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("PLANE183") && IncNos.length == 6) {
								classeE = "ParametricElement.Triangular.T6";
							}

							String nome = "E" + qV[0].trim();
							aux = new ElementTranscription(IncNos, nome, classeE, s, md);

							el.add(aux);
						}
						break;
					case 2:
						if (nt == 14) {

							for (int i = 0; i < qV.length; i++) {
								qV[i] = st.nextToken();
							}
							for (int i = 0; i < oitoLUm.length; i++) {
								oitoLUm[i] = st.nextToken();
							}
						} else if (nt == 8) {

							for (int i = 0; i < oitoLDois.length; i++) {
								oitoLDois[i] = st.nextToken();
							}
						} else if (nt == 4) {

							String[] qN = new String[20];
							NodeTranscription[] IncA = new NodeTranscription[20];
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

							if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SOLID186")) {
								classeE = "ParametricElement.Hexahedral.H20";
								for (int i = 0; i < 20; i++) {
									IncA[i] = md.getNode(qN[i]);
								}
							}

							NodeTranscription[] IncNos = { IncA[3], IncA[10], IncA[2], IncA[18], IncA[6], IncA[14], IncA[7], IncA[19], IncA[11], IncA[9], IncA[13], IncA[15], IncA[0], IncA[8], IncA[1], IncA[17], IncA[5], IncA[12], IncA[4], IncA[16] };

							String nome = "E" + qV[0].trim();
							aux = new ElementTranscription(IncNos, nome, classeE, s, md);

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

						} else if (nt == 2) {

							String[] qN = new String[10];
							NodeTranscription[] IncNos = new NodeTranscription[10];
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
								IncNos[i] = md.getNode(qN[i]);
							}

							if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("SOLID187")) {
								classeE = "ParametricElement.Tetrahedral.Tetra10";
								for (int i = 0; i < 10; i++) {
									IncNos[i] = md.getNode(qN[i]);
								}
							}

							String nome = "E" + qV[0].trim();
							aux = new ElementTranscription(IncNos, nome, classeE, s, md);

							el.add(aux);
						}
						break;
					case 4:
						if (nt == 10) {

							for (int i = 0; i < qV.length; i++) {
								qV[i] = st.nextToken();
							}

							String[] qN = new String[4];
							for (int i = 0; i < qN.length; i++) {
								qN[i] = st.nextToken();
							}

							ArrayList<String> IncNosArray = new ArrayList<String>();
							IncNosArray.add(qN[0]);
							boolean verifique = false;
							for (int i = 1; i < qN.length; i++) {
								for (int j = 0; j < IncNosArray.size(); j++) {
									if (!IncNosArray.get(j).equalsIgnoreCase(qN[i])) {
										verifique = true;
									} else {
										verifique = false;
										j = IncNosArray.size() - 1;
									}
								}
								if (verifique == true) {
									IncNosArray.add(qN[i]);
								}
							}

							NodeTranscription[] IncNos = new NodeTranscription[IncNosArray.size()];
							for (int i = 0; i < IncNosArray.size(); i++) {
								IncNos[i] = md.getNode(IncNosArray.get(i));
							}

							if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("PLANE42") && IncNos.length == 3) {
								classeE = "ParametricElement.Triangular.T3";
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("PLANE42") && IncNos.length == 4) {
								classeE = "ParametricElement.Quadrilateral.Q4";
							}

							String nome = "E" + qV[0].trim();
							aux = new ElementTranscription(IncNos, nome, classeE, s, md);

							el.add(aux);

						}
						break;
					case 5:
						if (nt == 14) {

							for (int i = 0; i < qV.length; i++) {
								qV[i] = st.nextToken();
							}

							String[] qN = new String[8];
							for (int i = 0; i < qN.length; i++) {
								qN[i] = st.nextToken();
							}

							ArrayList<String> IncNosArray = new ArrayList<String>();
							IncNosArray.add(qN[0]);
							boolean verifique = false;
							for (int i = 1; i < qN.length; i++) {
								for (int j = 0; j < IncNosArray.size(); j++) {
									if (!IncNosArray.get(j).equalsIgnoreCase(qN[i])) {
										verifique = true;
									} else {
										verifique = false;
										j = IncNosArray.size() - 1;
									}
								}
								if (verifique == true) {
									IncNosArray.add(qN[i]);
								}
							}

							NodeTranscription[] IncA = new NodeTranscription[IncNosArray.size()];
							NodeTranscription[] IncNos = new NodeTranscription[IncNosArray.size()];
							for (int i = 0; i < IncNosArray.size(); i++) {
								IncA[i] = md.getNode(IncNosArray.get(i));
							}

							if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("PLANE183") && IncA.length == 8) {
								classeE = "ParametricElement.Quadrilateral.Q8";
								NodeTranscription[] IncC = { IncA[0], IncA[4], IncA[1], IncA[5], IncA[2], IncA[6], IncA[3], IncA[7] };
								IncNos = IncC;
							} else if (md.getElementType(qV[2]).getTypeET().equalsIgnoreCase("PLANE183") && IncA.length == 6) {
								classeE = "ParametricElement.Triangular.T6";
								NodeTranscription[] IncC = { IncA[0], IncA[3], IncA[1], IncA[4], IncA[2], IncA[5] };
								IncNos = IncC;
							}

							String nome = "E" + qV[0].trim();
							aux = new ElementTranscription(IncNos, nome, classeE, s, md);

							el.add(aux);
						}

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

	public static int[] readElementType(FileReader fi, TranscriptionModel md) {
		int[] val = new int[2];

		int gL = 0;
		int ref = 0;

		ArrayList<ElementTypeTranscription> ElemT = new ArrayList<ElementTypeTranscription>();

		findLineStartingWithString(fi, " LIST ELEMENT");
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

					if (tipo.equalsIgnoreCase("SOLID45") || tipo.equalsIgnoreCase("SOLID185")) {
						gL = 3;
						ref = 1;
					} else if (tipo.equalsIgnoreCase("SOLID186")) {
						gL = 3;
						ref = 2;
					} else if (tipo.equalsIgnoreCase("SOLID187")) {
						gL = 3;
						ref = 3;
					} else if (tipo.equalsIgnoreCase("PLANE42")) {
						gL = 2;
						ref = 4;
					} else if (tipo.equalsIgnoreCase("PLANE183")) {
						gL = 2;
						ref = 5;
					}
				}

				else

				if (line.startsWith("  KEYOPT( 1- 6)")) {
					StringTokenizer st = new StringTokenizer(line);

					@SuppressWarnings("unused")
					String i1 = st.nextToken().trim();
					@SuppressWarnings("unused")
					String i2 = st.nextToken().trim();
					@SuppressWarnings("unused")
					String i3 = st.nextToken().trim();
					@SuppressWarnings("unused")
					String i4 = st.nextToken().trim();
					@SuppressWarnings("unused")
					String i5 = st.nextToken().trim();

					String analiseArq = st.nextToken().trim();

					int analiseNum = Integer.parseInt(analiseArq);

					String analise = null;
					if (gL == 3) {
						analise = "Solid";
					} else if (gL == 2 & analiseNum == 0) {
						analise = "PlaneStress";
					} else if (gL == 2 & analiseNum == 1) {
						analise = "Axisymmetric";
					} else if (gL == 2 & analiseNum == 2) {
						analise = "PlaneStrain";
					}
					md.setAnalysis(analise);

					ElementTypeTranscription aux = new ElementTypeTranscription(id, tipo);
					ElemT.add(aux);
				}

			} catch (Exception e) {
				e.printStackTrace();
			}

		} while (!line.equalsIgnoreCase(""));

		ElementTypeTranscription[] ElemTSet = new ElementTypeTranscription[ElemT.size()];
		for (int i = 0; i < ElemT.size(); i++) {
			ElemTSet[i] = ElemT.get(i);
		}

		md.setElementsTypes(ElemTSet);

		val[0] = gL;
		val[1] = ref;

		return val;
	}

}
