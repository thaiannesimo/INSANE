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
package br.ufmg.dees.insane.xyplot.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.GeneralVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.XYPlotSequenceDraw;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.plotModel.ISequence;
import br.ufmg.dees.insane.xyplot.view.SequenceViewState;
import br.ufmg.dees.insane.xyplot.view.XYPlotView;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * Sequence Composer.
 * @author Samuel Penna
 *
 */
public class SequenceComposer implements Composable {

	private final IView view;
	private ArrayList<ISequence> sequences = new ArrayList<ISequence>();
	private ArrayList<Draw> sequencesDraw = new ArrayList<Draw>();
	private GeneralVisualizable generalVisualizable;
	public static final String SEQUENCE_COMPOSER = "SEQUENCE_COMPOSER";

	/**
	 * Constructor method.
	 * @param view IView
	 * @param sequences ArrayList
	 */
	public SequenceComposer(IView view, ArrayList<ISequence> sequences) {
		this.view = view;
		this.sequences = sequences;
		this.generalVisualizable = view.getViewState().getGeneralVisualizable();
	}

	/**
	 * Composes.
	 */
	public synchronized void compose() {
		if (!this.view.getViewState().isInAction()) {
			sequencesDraw = new ArrayList<Draw>();
			// Sequences
			int k = 0;
			ListIterator<ISequence> sq = this.sequences.listIterator();
			while (sq.hasNext()) {
				ISequence s = sq.next();
				ArrayList<Point> points = new ArrayList<Point>();
				for (int i = 0; i < s.getPointsList().size(); i++) {
					IPoint3d p3d = s.getPoint(i);

					if (((XYPlotViewState) this.view.getViewState()).getSequenceState(k).isXDelimiterOn() && ((XYPlotViewState) this.view.getViewState()).getSequenceState(k).isYDelimiterOn()) {
						if (p3d.getX() >= s.getInfLimit().getX()) {
							if (p3d.getY() >= s.getInfLimit().getY()) {
								if (p3d.getX() <= s.getSupLimit().getX()) {
									if (p3d.getY() <= s.getSupLimit().getY()) {
										Point pi = ((XYPlotView) this.view).getDrawingArea().getViewPoint(p3d.getX(), p3d.getY());
										points.add(pi);
									}
								}
							}
						}

					} else if (((XYPlotViewState) this.view.getViewState()).getSequenceState(k).isXDelimiterOn()) {
						if (p3d.getX() >= s.getInfLimit().getX()) {
							if (p3d.getX() <= s.getSupLimit().getX()) {
								Point pi = ((XYPlotView) this.view).getDrawingArea().getViewPoint(p3d.getX(), p3d.getY());
								points.add(pi);
							}
						}

					} else if (((XYPlotViewState) this.view.getViewState()).getSequenceState(k).isYDelimiterOn()) {
						if (p3d.getY() >= s.getInfLimit().getY()) {
							if (p3d.getY() <= s.getSupLimit().getY()) {
								Point pi = ((XYPlotView) this.view).getDrawingArea().getViewPoint(p3d.getX(), p3d.getY());
								points.add(pi);
							}
						}
					} else {
						if (p3d.getX() >= s.getInfLimit().getX()) {
							if (p3d.getY() >= s.getInfLimit().getY()) {
								if (p3d.getX() <= s.getSupLimit().getX()) {
									if (p3d.getY() <= s.getSupLimit().getY()) {
										Point pi = ((XYPlotView) this.view).getDrawingArea().getViewPoint(p3d.getX(), p3d.getY());
										points.add(pi);
									}
								}
							}
						}
					}

				}
				sequencesDraw.add(new XYPlotSequenceDraw(points, s));
				k++;
			}
		}
	}

	/**
	 * Returns if this composer contains a Point2D.
	 * @param arg0 Point2D
	 * @return if this composer contains a Point2D
	 */
	public boolean contains(Point2D arg0) {
		return false;
	}

	/**
	 * Draws.
	 * @param g Graphics2D
	 */
	public synchronized void draw(Graphics2D g) {
		if (!this.view.getViewState().isInAction()) {
			//Drawing the sequences
			Draw draw;
			Iterator<Draw> itSequences = sequencesDraw.iterator();
			int cont = 0;
			while (itSequences.hasNext()) {
				draw = itSequences.next();
				SequenceViewState seqState = ((XYPlotViewState) this.view.getViewState()).getSequenceState(cont);

				if (seqState.getLineType() == 0) {
					g.setStroke(new BasicStroke((float) seqState.getLineWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				} else if (seqState.getLineType() == 7) {
					seqState.setLineOn(false);
				} else {
					g.setStroke(new BasicStroke((float) seqState.getLineWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, seqState.getDash(seqState.getLineType()), 0));
				}

				g.setColor(seqState.getLineColor());

				if (seqState.isLineOn()) {
					draw.draw(g);
				}
				cont++;
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void select(Point p) {
//		ArrayList<Object> selections = this.view.getController().getSelection();
//		Draw draw;
//		int index;
//		Iterator<Draw> mdListIt = sequencesDraw.iterator();
//		while (mdListIt.hasNext()) {
//			XYPlotSequenceDraw seqDraw = (XYPlotSequenceDraw)mdListIt.next();
//			
//			ArrayList<Draw> list = seqDraw
//			ListIterator<MarkDraw> mdIt = list.listIterator();
//			while (mdIt.hasNext()) {
//				draw = mdIt.next();
//
//				if (draw.contains(p)) {
//					if (draw.isSelected()) {
//						draw.setSelected(false);
//						index = selections.indexOf(draw.getRepresents());
//						selections.remove(index);
//						((XYPlotController) this.view.getController()).getSelectedPoints().remove(index);
//						return;
//					} else {
//						draw.setSelected(true);
//						selections.add(draw.getRepresents());
//						((XYPlotController) this.view.getController()).getSelectedPoints().add((IPoint3d) draw.getRepresents());
//						return;
//					}
//				}
//
//			}
//
//		}
//		this.view.getDrawingArea().repaint();

		
		
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return SequenceComposer.SEQUENCE_COMPOSER;
	}

	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public void deSelectAll() {
	}

	/**
	 * Returns if is selected.
	 * @return if is selected
	 */
	public boolean isSelected() {
		return false;
	}

	/** {@inheritDoc} */
	@Override
	public Visualizable getVisualizable() {
		return generalVisualizable;
	}

	/** {@inheritDoc} */
	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.generalVisualizable = (GeneralVisualizable) visualizable;

	}

}
