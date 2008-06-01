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
package br.ufmg.dees.insane.xyplot;

import java.util.ArrayList;
import java.util.List;

import junit.framework.TestCase;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.Axis;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.util.plotModel.PlotModel;

/**
 * XYPlotTest.
 * @author Samuel Penna
 * @since 03/10/2005
 */
public class XYPlotTest extends TestCase {

	private IPoint3d originX;
	private IPoint3d endX;
	private IPoint3d originY;
	private IPoint3d endY;
	private Axis x;
	private Axis y;
	private IPoint3d pt1;
	private IPoint3d pt2;
	private IPoint3d pt3;
	private IPoint3d pt4;
	private IPoint3d pt6;
	private IPoint3d pt7;
	private ISequence sequenceOne;
	private ISequence sequenceTwo;
	private PlotModel graphicTest;
	private ArrayList<Axis> axisList;
	private List<IPoint3d> pointsListOne;
	private List<IPoint3d> pointsListTwo;
	private ArrayList<ISequence> sequenceList;

	/** {@inheritDoc} */
	@Override
	protected void setUp() throws Exception {
		// creating origin points for X axis
		originX = new IPoint3d(1.0, 1.0);
		endX = new IPoint3d(8.0, 1.0);
		// creating X axis
		x = new Axis("Strain (uc)", originX, endX);
		// setting X axis main marks
		x.setMainMark(1.0);

		// creating origin points for Y axis
		originY = new IPoint3d(1.0, 1.0);
		endY = new IPoint3d(1.0, 8.0);
		// creating Y axis
		y = new Axis("Stress (uf/uc2)", originY, endY);
		// setting Y axis main marks
		y.setMainMark(1.0);

		// creating axis list
		axisList = new ArrayList<Axis>();

		// adding axis to list
		axisList.add(x);
		axisList.add(y);

		// creating sequence points
		pt1 = new IPoint3d(1.0, 1.0);
		pt2 = new IPoint3d(2.0, 4.0);
		pt3 = new IPoint3d(3.0, 4.0);
		pt4 = new IPoint3d(4.0, 5.5);
		pt6 = new IPoint3d(6.0, 5.0);
		pt7 = new IPoint3d(7.0, 4.0);
		// creating points list
		pointsListOne = new ArrayList<IPoint3d>();
		// adding points to list
		pointsListOne.add(pt1);
		pointsListOne.add(pt2);
		pointsListOne.add(pt3);
		pointsListOne.add(pt4);
		pointsListOne.add(pt6);
		pointsListOne.add(pt7);
		// creating another points list
		pointsListTwo = new ArrayList<IPoint3d>();
		// adding points to list
		pointsListTwo.add(pt1);
		pointsListTwo.add(pt4);
		pointsListTwo.add(pt7);

		// setting upper and bottom boundaries
		IPoint3d inf2 = new IPoint3d(pt1.getX(), pt1.getY());
		IPoint3d sup2 = new IPoint3d(pt7.getX(), pt7.getY());
		// setting upper and bottom boundaries
		IPoint3d inf1 = new IPoint3d(0.0, 0.0);
		IPoint3d sup1 = new IPoint3d(10.0, 10.0);

		// creating sequences
		sequenceOne = new ISequence("seq#1", pointsListOne, inf1, sup1);
		sequenceTwo = new ISequence("seq#2", pointsListTwo, inf2, sup2);

		// creating sequences list
		sequenceList = new ArrayList<ISequence>();

		// add sequences to list
		sequenceList.add(sequenceOne);
		sequenceList.add(sequenceTwo);

		// creating graphical model
		graphicTest = new PlotModel("PlotModel:", "Examples", axisList, sequenceList);
	}

	/**
	 * Tests getFaces().
	 */
	public void testNumbersListGraphicsElements() {
		assertEquals("error", 2, this.graphicTest.getSequencesList().size(), 0);
		assertEquals("error", 6, this.graphicTest.getSequence(0).getNumberOfPoints(), 0);
		assertEquals("error", 3, this.graphicTest.getSequence(1).getNumberOfPoints(), 0);
		assertEquals("error", 2, this.graphicTest.getAxisList().size(), 0);
	}

	/**
	 * Tests points list.
	 */
	public void testPointsList() {

		IPoint3d p1 = new IPoint3d(1.0, 1.0);
		IPoint3d p2 = new IPoint3d(2.0, 4.0);
		IPoint3d p3 = new IPoint3d(3.0, 4.0);
		IPoint3d p4 = new IPoint3d(4.0, 5.5);
		IPoint3d p6 = new IPoint3d(6.0, 5.0);
		IPoint3d p7 = new IPoint3d(7.0, 4.0);

		assertEquals("error", p1.getX(), this.graphicTest.getSequence(0).getPoint(0).getX(), 0);
		assertEquals("error", p1.getY(), this.graphicTest.getSequence(0).getPoint(0).getY(), 0);
		assertEquals("error", p2.getX(), this.graphicTest.getSequence(0).getPoint(1).getX(), 0);
		assertEquals("error", p2.getY(), this.graphicTest.getSequence(0).getPoint(1).getY(), 0);
		assertEquals("error", p3.getX(), this.graphicTest.getSequence(0).getPoint(2).getX(), 0);
		assertEquals("error", p3.getY(), this.graphicTest.getSequence(0).getPoint(2).getY(), 0);
		assertEquals("error", p4.getX(), this.graphicTest.getSequence(0).getPoint(3).getX(), 0);
		assertEquals("error", p4.getY(), this.graphicTest.getSequence(0).getPoint(3).getY(), 0);
		assertEquals("error", p6.getX(), this.graphicTest.getSequence(0).getPoint(4).getX(), 0);
		assertEquals("error", p6.getY(), this.graphicTest.getSequence(0).getPoint(4).getY(), 0);
		assertEquals("error", p7.getX(), this.graphicTest.getSequence(0).getPoint(5).getX(), 0);
		assertEquals("error", p7.getY(), this.graphicTest.getSequence(0).getPoint(5).getY(), 0);

		assertEquals("error", p1.getX(), this.graphicTest.getSequence(1).getPoint(0).getX(), 0);
		assertEquals("error", p1.getY(), this.graphicTest.getSequence(1).getPoint(0).getY(), 0);
		assertEquals("error", p4.getX(), this.graphicTest.getSequence(1).getPoint(1).getX(), 0);
		assertEquals("error", p4.getY(), this.graphicTest.getSequence(1).getPoint(1).getY(), 0);
		assertEquals("error", p7.getX(), this.graphicTest.getSequence(1).getPoint(2).getX(), 0);
		assertEquals("error", p7.getY(), this.graphicTest.getSequence(1).getPoint(2).getY(), 0);

	}

	/**
	 * Tests axis.
	 */
	public void testAxis() {
		// X axis
		assertEquals("error", 1.0, this.graphicTest.getAxis(0).getP1().getX(), 0);
		assertEquals("error", 1.0, this.graphicTest.getAxis(0).getP1().getY(), 0);
		assertEquals("error", 8.0, this.graphicTest.getAxis(0).getP2().getX(), 0);
		assertEquals("error", 1.0, this.graphicTest.getAxis(0).getP2().getY(), 0);
		assertEquals("error", 1.0, this.graphicTest.getAxis(0).getMainMark(), 0);
		assertEquals("error", 0, this.graphicTest.getAxis(0).getSecondaryMark(), 0);
		assertEquals("error", "Strain (uc)", this.graphicTest.getAxis(0).getLabel());
		// Y axis
		assertEquals("error", 1.0, this.graphicTest.getAxis(1).getP1().getX(), 0);
		assertEquals("error", 1.0, this.graphicTest.getAxis(1).getP1().getY(), 0);
		assertEquals("error", 1.0, this.graphicTest.getAxis(1).getP2().getX(), 0);
		assertEquals("error", 8.0, this.graphicTest.getAxis(1).getP2().getY(), 0);
		assertEquals("error", 1.0, this.graphicTest.getAxis(1).getMainMark(), 0);
		assertEquals("error", 0, this.graphicTest.getAxis(1).getSecondaryMark(), 0);
		assertEquals("error", "Stress (uf/uc2)", this.graphicTest.getAxis(1).getLabel());

	}

	/**
	 * Tests sequences.
	 */
	public void testSequences() {
		assertEquals("error", 3, this.graphicTest.getSequence(0).indexOf(this.graphicTest.getSequence(0).getPoint(3)), 0);
		assertEquals("error", this.pt4, this.graphicTest.getSequence(0).getPoint(3));
		assertEquals("error", this.pt6, this.graphicTest.getSequence(0).getPoint(4));
		assertEquals("error", "seq#1", this.graphicTest.getSequence(0).getLabel());
	}

	/**
	 * Tests PlotModel.
	 */
	public void testPlotModel() {

	}

}
