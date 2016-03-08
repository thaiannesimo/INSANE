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

package br.ufmg.dees.insane.ui.rich.crossSection.model;

import java.text.DecimalFormat;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class returns the physicals properties of a cross section.
 * 
 * @author Neimar Silveira, Saulo Espíndola
 * @since 13/08/2015
 */

public class PhysicalProperties {

	private HalfEdgeDataStructure dataStructure;
	private double area;
	private double momentoInerciaX;
	private double momentoInerciaY;
	private double qX;
	private double qY;
	private double momentoInerciaOrigem;
	private IPoint3d centroide;
	private double momentoInerciaCentroideX;
	private double momentoInerciaCentroideY;

	public PhysicalProperties(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}

	// Getters and Setters
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}

	public double getArea() {
		return area;
	}

	public double getMomentoInerciaX() {
		return momentoInerciaX;
	}

	public double getMomentoInerciaY() {
		return momentoInerciaY;
	}

	public double getqX() {
		return qX;
	}

	public double getqY() {
		return qY;
	}

	public double getMomentoInerciaOrigem() {
		return momentoInerciaOrigem;
	}

	public IPoint3d getCentroide() {
		return centroide;
	}

	public double getMomentoInerciaCentroideX() {
		return momentoInerciaCentroideX;
	}

	public double getMomentoInerciaCentroideY() {
		return momentoInerciaCentroideY;
	}

	public void calcule() {
		// MÉTODO CALCULO DE AREA POLIGONO, PRIMEIRO MOMENTO, CENTRO DE MASSA,
		// MOMENTO INERCIA

		double xIni;
		double yIni;
		double xEnd;
		double yEnd;
		double deltaY;
		double deltaX;
		IPoint3d pontoIni;
		IPoint3d pontoEnd;

		// ÁREA e MOMENTOS DE INÉRCIA EM RELAÇÃO À X, Y e ORIGEM

		area = 0;
		momentoInerciaX = 0;
		momentoInerciaY = 0;

		for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
			Face triangulo = dataStructure.getFacesList().get(i);

			for (int j = 0; j < triangulo.getLoopList().getFirst()
					.getHalfEdgeList().size(); j++) {
				if ((j == (triangulo.getLoopList().getFirst().getHalfEdgeList()
						.size() - 1))) {

					pontoIni = triangulo.getLoopList().getFirst()
							.getHalfEdgeList().get(j).getVertex().getCoords();
					xIni = pontoIni.getX();
					yIni = pontoIni.getY();

					pontoEnd = triangulo.getLoopList().getFirst()
							.getHalfEdgeList().get(0).getVertex().getCoords();
					xEnd = pontoEnd.getX();
					yEnd = pontoEnd.getY();

				} else {
					pontoIni = triangulo.getLoopList().getFirst()
							.getHalfEdgeList().get(j).getVertex().getCoords();
					xIni = pontoIni.getX();
					yIni = pontoIni.getY();

					pontoEnd = triangulo.getLoopList().getFirst()
							.getHalfEdgeList().get(j + 1).getVertex()
							.getCoords();
					xEnd = pontoEnd.getX();
					yEnd = pontoEnd.getY();
				}

				deltaY = yEnd - yIni;
				deltaX = xEnd - xIni;

				// ÁREA
				area += yIni * deltaX + deltaX * deltaY / 2.0;

				// Qx E Qy
				qY += 1.0 / 2.0
						* (xIni * xIni + xIni * deltaX + deltaX * deltaX / 3.0)
						* deltaY;
				qX += -1.0 / 2.0
						* (yIni * yIni + yIni * deltaY + deltaY * deltaY / 3.0)
						* deltaX;

				// MOMENTO DE INÉRCIA
				momentoInerciaX += -1.0
						/ 3.0
						* (Math.pow(yIni, 3) + 3.0 * Math.pow(yIni, 2) * deltaY
								/ 2.0 + yIni * Math.pow(deltaY, 2) + Math.pow(
								deltaY, 3) / 4.0) * deltaX;

				momentoInerciaY += 1.0
						/ 3.0
						* (Math.pow(xIni, 3) + 3.0 * Math.pow(xIni, 2) * deltaX
								/ 2.0 + xIni * Math.pow(deltaX, 2) + Math.pow(
								deltaX, 3) / 4.0) * deltaY;

			}
		}

		if (area < 0) {
			area = area * (-1);
		}

		// MOMENTO EM RELAÇÃO À ORIGEM
		momentoInerciaOrigem = momentoInerciaX + momentoInerciaY;

		// CENTRO DE MASSA
		double xCentro = qY / area;
		double yCentro = qX / area;
		centroide = new IPoint3d(xCentro, yCentro, 0);

		// TEOREMA DOS EIXOS PARALELOS
		momentoInerciaCentroideX = momentoInerciaX
				- (area * Math.pow(yCentro, 2));
		momentoInerciaCentroideY = momentoInerciaY
				- (area * Math.pow(xCentro, 2));

	}
}