/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.xyplot.controller;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.model.ISequence;
import br.ufmg.dees.insane.xyplot.view.SequenceViewState;
import br.ufmg.dees.insane.xyplot.view.XYPlotView;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

public class MarkComposer implements Composable{

    private final IView view;
    private ArrayList<ISequence> sequences = new ArrayList<ISequence>();
    private ArrayList<ArrayList<MarkDraw>> marksDrawList = new ArrayList<ArrayList<MarkDraw>>();
    private VertexVisualizable vertexVisualizable;
    public static final String MARK_COMPOSER = "MARK_COMPOSER";

    public MarkComposer(IView view, ArrayList<ISequence> sequences){
        this.view = view;
        this.sequences = sequences;
        this.vertexVisualizable = view.getViewState().getVertexVisualizable();
    }

    public synchronized void compose(){
        marksDrawList = new ArrayList<ArrayList<MarkDraw>>();
        ListIterator<ISequence> sq = sequences.listIterator();

        int k = 0;
        while(sq.hasNext()){
            ArrayList<MarkDraw> markDrawAux = new ArrayList<MarkDraw>();
            ISequence s = sq.next();
            IPoint3d p3d;
            Point pi;
            // creating the correct number of marks by sequence
            int interval = s.getPointsList().size() / ((XYPlotViewState)this.view.getViewState()).getSequenceState(k).getMarkNumber();
            if(interval == 0){
                interval = 1;
            }
            for(int i = interval / 2;i < s.getPointsList().size();i = i + interval){
                p3d = s.getPointsList().get(i);
                pi = ((XYPlotView)this.view).getDrawingArea().getViewPoint(p3d.getX(), p3d.getY());
                markDrawAux.add(new MarkDraw(pi, "", 1, (byte)1, (byte)1, p3d));
            }
            k++;

            marksDrawList.add(markDrawAux);
        }
    }

    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public synchronized void draw(Graphics2D g){
        Draw draw;
        int cont = 0;
        Iterator<ArrayList<MarkDraw>> itAMD = marksDrawList.iterator();
        while(itAMD.hasNext()){
            ArrayList<MarkDraw> marks = itAMD.next();
            Iterator<MarkDraw> itMD = marks.iterator();
            while(itMD.hasNext()){
                draw = itMD.next();
                SequenceViewState seqState = ((XYPlotViewState)this.view.getViewState()).getSequenceState(cont);
                g.setStroke(new BasicStroke((float)seqState.getLineWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(seqState.getMarkColor());
                ((MarkDraw)draw).setSize(new Dimension(seqState.getMarkSize(), seqState.getMarkSize()));
                ((MarkDraw)draw).setType((seqState.getMarkType()));
                ((MarkDraw)draw).setMarkColor(seqState.getMarkColor());
                ((MarkDraw)draw).setLabel("(" + ((IPoint3d)draw.getRepresents()).getX() + ";" + ((IPoint3d)draw.getRepresents()).getY() + ")");
                ((MarkDraw)draw).setLabelColor(seqState.getMarkColor());
                ((MarkDraw)draw).setLabelFont(seqState.getMarkTextFont());
                ((MarkDraw)draw).setLabelOn(seqState.isMarkTextOn());
                draw.draw(g);
            }
            cont++;
        }
    }

    public void select(Point p){
    }

    public void selectAll(){
        // TODO Auto-generated method stub
    }

    public String getLabel(){
        return MarkComposer.MARK_COMPOSER;
    }

    @Override
    public boolean contains(IPoint3d arg0){
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void unSelectAll(){
        // TODO Auto-generated method stub

    }

    public boolean isSelected(){
        return false;
    }

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return vertexVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.vertexVisualizable = (VertexVisualizable) visualizable;
		
	}

}// end of this class
