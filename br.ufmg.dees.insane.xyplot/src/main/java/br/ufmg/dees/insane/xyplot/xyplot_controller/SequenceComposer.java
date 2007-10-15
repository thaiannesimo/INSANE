/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2006 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's Website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 * 
 */
package br.ufmg.dees.insane.xyplot.xyplot_controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.XYPlotSequenceDraw;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.xyplot_model.ISequence;
import br.ufmg.dees.insane.xyplot.xyplot_view.SequenceViewState;
import br.ufmg.dees.insane.xyplot.xyplot_view.XYPlotView;
import br.ufmg.dees.insane.xyplot.xyplot_view.XYPlotViewState;

public class SequenceComposer implements Composable{

    private IView view;
    private ArrayList<ISequence> sequences = new ArrayList<ISequence>();
    private ArrayList<Draw> sequencesDraw = new ArrayList<Draw>();
    private boolean isOn = true;
    public static final String SEQUENCE_COMPOSER = "SEQUENCE_COMPOSER";
   
    public SequenceComposer(IView view, ArrayList<ISequence> sequences){
        this.view = view;
        this.sequences = sequences;
    }

    public synchronized void compose(){
        sequencesDraw = new ArrayList<Draw>();
        // Sequences
        ListIterator<ISequence> sq = this.sequences.listIterator();
        while (sq.hasNext()){
            ISequence s = sq.next();
            ArrayList<Point> points = new ArrayList<Point>();
            for (int i = 0; i < s.getPointsList().size(); i++){
                Point pi = ((XYPlotView)this.view).getDrawingArea().getViewPoint(s.getPoint(i).x, s.getPoint(i).y);
                points.add(pi);
            }
            sequencesDraw.add(new XYPlotSequenceDraw(points,s));
        }
    }



    public boolean contains(Point2D arg0){
        // TODO Auto-generated method stub
        return false;
    }

    public synchronized void draw(Graphics2D g){
        //Drawing the sequences
        Draw draw;
        Iterator<Draw> itSequences = sequencesDraw.iterator();
        int cont = 0;
        while(itSequences.hasNext()){
            draw = itSequences.next();
            SequenceViewState seqState = ((XYPlotViewState)this.view.getViewState()).getSequenceState(cont);
            
            if(seqState.getLineType()==0){
                g.setStroke(new BasicStroke((float)seqState.getLineWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }else if(seqState.getLineType()==7){
                seqState.setLineOn(false);
            }else{
                g.setStroke(new BasicStroke((float)seqState.getLineWidth(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,10,
                        seqState.getDash(seqState.getLineType()),0));
            }
            
            g.setColor(seqState.getLineColor());
            
            if(seqState.isLineOn()){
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

    public boolean isOn(){
        return isOn;
    }

    public void setIsOn(boolean isOn){
        this.isOn = isOn;
    }

    public String getLabel(){
        return SequenceComposer.SEQUENCE_COMPOSER;
    }

    @Override
    public boolean contains(IPoint3d arg0) {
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

}// end of this class
