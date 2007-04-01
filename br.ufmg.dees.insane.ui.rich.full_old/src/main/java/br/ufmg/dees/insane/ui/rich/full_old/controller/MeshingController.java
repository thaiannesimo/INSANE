/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.full_old.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.CurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.LoftingRegionDraw;
import br.ufmg.dees.insane.draw.PointDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.draw.RegionDraw;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.geo.GControlPoint;
import br.ufmg.dees.insane.model.geo.GCubicCurve;
import br.ufmg.dees.insane.model.geo.GCurve;
import br.ufmg.dees.insane.model.geo.GLine;
import br.ufmg.dees.insane.model.geo.GPoint;
import br.ufmg.dees.insane.model.geo.GQuadCurve;
import br.ufmg.dees.insane.model.geo.GRegion;
import br.ufmg.dees.insane.model.geo.GeometricModel;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since February 2004
 */
public class MeshingController implements Controller {
	
	private Model model;
	private GeometricModel gmodel;
	private DrawingArea da;
	private ArrayList<Draw> ctrlPoints = new ArrayList<Draw>();
	private ArrayList<Draw> points = new ArrayList<Draw>();
	private ArrayList<Draw> lines = new ArrayList<Draw>();
	private ArrayList<Draw> quads = new ArrayList<Draw>();
	private ArrayList<Draw> cubics = new ArrayList<Draw>();
	private ArrayList<Draw> curves = new ArrayList<Draw>();
	private ArrayList<Draw> regions = new ArrayList<Draw>();
	private ArrayList<Object> selection = new ArrayList<Object>();
    
//*****************************************************************************
	
    /**
     * The constructor method
     *
     * @param     parent   the parent of the class.
     * @see       gui.Interface
     */
	 
    public MeshingController(Model model, DrawingArea da) {
        this.model = model;
        this.da = da;
        this.gmodel = this.model.getGModel();
    }
	
//*****************************************************************************
	
    public void draw(Graphics2D g) {
        
        double nodeScale = model.getState().nodeScale;
        g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		
		Draw draw;
		Point2D p;
		Point ctrl;
		GPoint gp;
		GLine gl;
		GQuadCurve gq;
		GCubicCurve gc;
		ListIterator rgs = regions.listIterator();
		while(rgs.hasNext()) {
			draw = (Draw)rgs.next();
			g.setColor( model.getState().regionColor );
			draw.draw(g);
			if ( model.getState().getViewRegionLabel() ) {
				g.setColor( Color.black );
				//draw.drawLabel(g);
			}
		}
		
		ListIterator cbs = cubics.listIterator();
        while(cbs.hasNext()) {
            draw = (Draw)cbs.next();
			gc = (GCubicCurve)draw.getRepresents();
			p = gc.getCtrl1();
			ctrl= da.getViewPoint(p);
			draw.setControl(ctrl);
			p = gc.getCtrl2();
			ctrl= da.getViewPoint(p);
			draw.setControl2(ctrl);
			g.setColor(gc.getColor());
			draw.draw(g);
        }
		ListIterator qcs = quads.listIterator();
		while(qcs.hasNext()) {
			draw = (QuadCurveDraw)qcs.next();
			gq = (GQuadCurve)draw.getRepresents();
			p = gq.getCtrl();
			ctrl= da.getViewPoint(p);
			draw.setControl(ctrl);
			g.setColor(gq.getColor());
			draw.draw(g);
		}
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			gl = (GLine)draw.getRepresents();
			g.setColor(gl.getColor());
			draw.draw(g);
		}
		ListIterator pts = points.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			gp = (GPoint)draw.getRepresents();
			g.setColor(model.getState().pointColor);
			draw.setScale(nodeScale*2);
			draw.draw(g);
		}
		
		g.setColor( model.getState().markColor );
		cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			gc = (GCubicCurve)draw.getRepresents();
			int nParts = gc.getNParts();
			GPoint[] disc;
			disc = gc.getDiscrete();
			for (int count = 0; count <= nParts; count++) {
				draw = new PointDraw(da.getViewPoint(disc[count]), disc[count]);
				draw.setScale(nodeScale*1);
				draw.draw(g);
			}
		}
		qcs = quads.listIterator();
		while(qcs.hasNext()) {
			draw = (Draw)qcs.next();
			gq = (GQuadCurve)draw.getRepresents();
			int nParts = gq.getNParts();
			GPoint[] disc;
			disc = gq.getDiscrete();
			for (int count = 0; count <= nParts; count++) {
				draw = new PointDraw(da.getViewPoint(disc[count]), disc[count]);
				draw.setScale(nodeScale*1);
				draw.draw(g);
			}
		}
		lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			gl = (GLine)draw.getRepresents();
			int nParts = gl.getNParts();
			GPoint[] disc;
			disc = gl.getDiscrete();
			for (int count = 0; count <= nParts; count++) {
				draw = new PointDraw(da.getViewPoint(disc[count]), disc[count]);
				draw.setScale(nodeScale*1);
				draw.draw(g);
			}
		}
		pts = points.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			gp = (GPoint)draw.getRepresents();
			GPoint[] disc = gp.getDiscrete();
			draw = new PointDraw(da.getViewPoint(disc[0]), disc[0]);
			draw.setScale(nodeScale*1);
			draw.draw(g);
		}
		
	}
	
//*****************************************************************************
	
    public void fit() {
        
        //Calculating bounds
        if (points.size() >= 2){
            Point leftUp = new Point();
            Point rightDown = new Point();
            PointDraw po;
            ListIterator pts = points.listIterator();
            po = (PointDraw)pts.next();
            leftUp.x = po.getLocation().x;
            leftUp.y = po.getLocation().y;
            rightDown.x = po.getLocation().x;
            rightDown.y = po.getLocation().y;
            while (pts.hasNext()){
                po = (PointDraw)pts.next();
                if (po.getLocation().x < leftUp.x){
                    leftUp.x = po.getLocation().x;
                }
                if (po.getLocation().x > rightDown.x){
                    rightDown.x = po.getLocation().x;
                }
                if (po.getLocation().y < leftUp.y){
                    leftUp.y = po.getLocation().y;
                }
                if (po.getLocation().y > rightDown.y){
                    rightDown.y = po.getLocation().y;
                }
            }
            pts = ctrlPoints.listIterator();
            while (pts.hasNext()){
                po = (PointDraw)pts.next();
                if (po.getLocation().x < leftUp.x){
                    leftUp.x = po.getLocation().x;
                }
                if (po.getLocation().x > rightDown.x){
                    rightDown.x = po.getLocation().x;
                }
                if (po.getLocation().y < leftUp.y){
                    leftUp.y = po.getLocation().y;
                }
                if (po.getLocation().y > rightDown.y){
                    rightDown.y = po.getLocation().y;
                }
            }
			
            //Adding some border
            leftUp.x = leftUp.x - 15;
            leftUp.y = leftUp.y - 15;
            rightDown.x = rightDown.x + 15;
            rightDown.y = rightDown.y + 15;
            
            Point2D p1 = da.getWorldPoint(leftUp);
            Point2D p2 = da.getWorldPoint(rightDown);
            Rectangle2D r = new Rectangle2D.Double(p1.getX(), p2.getY(), p2.getX(), p1.getY());
            
			da.setZoom(r);
        }
    }
	
//*****************************************************************************
	
    public void add(Object obj) {
    }
	
//*****************************************************************************
	
    public boolean contains(Point2D po) {
        Point p = da.getViewPoint(po);
        Draw draw;
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(p)) {
                return true;
            }
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.contains(p)) {
				return true;
			}
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			if (draw.contains(p)) {
				return true;
			}
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			if (draw.contains(p)) {
				return true;
			}
		}
		
        return false;
    }
	
//*****************************************************************************
	
    public boolean contains(Line2D l) {
        Point  p1 = da.getViewPoint(l.getP1());
        Point  p2 = da.getViewPoint(l.getP2());
        Draw draw;
        
        ListIterator lns = lines.listIterator();
        while(lns.hasNext()) {
            draw = (Draw)lns.next();
            if (draw.contains(p1) && draw.contains(p2)) {
                return true;
            }
        }
        
        return false;
    }
	
//*****************************************************************************
	
    public Point pick(Point p) {
        
        Draw draw;
		
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(p)) {
                return draw.getLocation();
            }
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.contains(p)) {
				return draw.getLocation();
			}
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			if (draw.contains(p)) {
				return draw.getLocation();
			}
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			if (draw.contains(p)) {
				return draw.getLocation();
			}
		}
        
        return p;
    }
	
//*****************************************************************************
	
    public void remove(Object obj) {
        if (obj instanceof GPoint) {
            gmodel.remove((GPoint)obj);
        }
        if (obj instanceof GLine) {
            gmodel.remove((GLine)obj);
        }
        if (obj instanceof GQuadCurve) {
            gmodel.remove((GQuadCurve)obj);
        }
        if (obj instanceof GCubicCurve) {
            gmodel.remove((GCubicCurve)obj);
        }
		
		this.compose();
    }
	
//*****************************************************************************
	
    public List removeSelection() {
        
        ArrayList<Object> sel = new ArrayList<Object>();
        PointDraw pd;
        LineDraw ld;
        QuadCurveDraw qd;
        CubicCurveDraw cd;
        int index;
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            pd = (PointDraw)pts.next();
            if (pd.isSelected()) {
				GPoint p = (GPoint)pd.getRepresents();
				index = selection.indexOf(pd.getRepresents());
				selection.remove(index);
                gmodel.remove(p);
                sel.add(p);
            }
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			ld = (LineDraw)lns.next();
			if (ld.isSelected()){
				GLine l = (GLine)ld.getRepresents();
				index = selection.indexOf(ld.getRepresents());
				selection.remove(index);
				gmodel.remove(l);
				sel.add(l);
			}
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			qd = (QuadCurveDraw)qds.next();
			if (qd.isSelected()){
				GQuadCurve q = (GQuadCurve)qd.getRepresents();
				index = selection.indexOf(qd.getRepresents());
				selection.remove(index);
				gmodel.remove(q);
				sel.add(q);
			}
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			cd = (CubicCurveDraw)cbs.next();
			if (cd.isSelected()){
				GCubicCurve c = (GCubicCurve)cd.getRepresents();
				index = selection.indexOf(cd.getRepresents());
				selection.remove(index);
				gmodel.remove(c);
				sel.add(c);
			}
		}
		
		this.compose();
        return sel;
    }
    
//*****************************************************************************
	
    public void removeAll() {
        points.clear();
        lines.clear();
        quads.clear();
        cubics.clear();
        curves.clear();
        regions.clear();
    }
	
//*****************************************************************************
	
    public void select(Point p) {
		Draw draw;
		int index;
		
		ListIterator pts = points.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			if (draw.contains(p)) {	
				if (draw.isSelected()) {
					draw.setSelected(false);
					index = selection.indexOf(draw.getRepresents());
					selection.remove(index);
					return;
				}else{
					draw.setSelected(true);
					selection.add(draw.getRepresents());
					return;
				}
			}
		}
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.contains(p)){
				if (draw.isSelected()) {
					draw.setSelected(false);
					index = selection.indexOf(draw.getRepresents());
					selection.remove(index);
					return;
				}else{
					draw.setSelected(true);
					selection.add(draw.getRepresents());
					return;
				}
			}
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			if (draw.contains(p)){
				if (draw.isSelected()) {
					draw.setSelected(false);
					index = selection.indexOf(draw.getRepresents());
					selection.remove(index);
					return;
				}else{
					draw.setSelected(true);
					selection.add(draw.getRepresents());
					return;
				}
			}
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			if (draw.contains(p)){
				if (draw.isSelected()) {
					draw.setSelected(false);
					index = selection.indexOf(draw.getRepresents());
					selection.remove(index);
					return;
				}else{
					draw.setSelected(true);
					selection.add(draw.getRepresents());
					return;
				}
			}
		}
	}
	
//*****************************************************************************
	
    public void selectAll() {
        Draw draw;
		selection.clear();
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            draw.setSelected(true);
			selection.add(draw.getRepresents());
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			draw.setSelected(true);
			selection.add(draw.getRepresents());
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			draw.setSelected(true);
			selection.add(draw.getRepresents());
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			draw.setSelected(true);
			selection.add(draw.getRepresents());
		}
	}
	
//*****************************************************************************
	
    public void unSelectAll() {
        Draw draw;
		selection.clear();
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            draw.setSelected(false);
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			draw.setSelected(false);
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			draw.setSelected(false);
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			draw.setSelected(false);
		}
	}
	
//*****************************************************************************
	
	public void unSelectPoints() {
        Draw draw;
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            draw.setSelected(false);
        }
	}
	
//*****************************************************************************
	
    public ArrayList getSelection() {
        return selection;
    }
	
    public void compose() {
    	ctrlPoints.clear();
        points.clear();
		lines.clear();
		quads.clear();
		cubics.clear();
		curves.clear();
		regions.clear();
        
        Point2D po;
		Point p1, p2;
		ListIterator pts = gmodel.getControlPoints().listIterator();
		while (pts.hasNext()) {
			po = (Point2D)pts.next();
			p1 = da.getViewPoint(po);
			ctrlPoints.add(new PointDraw(p1, po));
		}
		
        pts = gmodel.getPoints().listIterator();
        while (pts.hasNext()) {
            po = (Point2D)pts.next();
            p1 = da.getViewPoint(po);
            points.add(new PointDraw(p1, po));
        }
		Line2D li;
		ListIterator lns = gmodel.getLines().listIterator();
		while (lns.hasNext()) {
			li = (Line2D)lns.next();
			p1 = da.getViewPoint(li.getP1());
			p2 = da.getViewPoint(li.getP2());
			lines.add(new LineDraw(p1, p2, li));
		}
		QuadCurve2D qu;
		Point ctrl1, ctrl2;
		ListIterator qds = gmodel.getQuads().listIterator();
		while (qds.hasNext()) {
			qu = (QuadCurve2D)qds.next();
			p1 = da.getViewPoint(qu.getP1());
			ctrl1 = da.getViewPoint(qu.getCtrlPt());
			p2 = da.getViewPoint(qu.getP2());
			quads.add(new QuadCurveDraw(p1, ctrl1, p2, qu));
		}
		
		CubicCurve2D cb;
		ListIterator cbs = gmodel.getCubics().listIterator();
		while (cbs.hasNext()) {
			cb = (CubicCurve2D)cbs.next();
			p1 = da.getViewPoint(cb.getP1());
			ctrl1 = da.getViewPoint(cb.getCtrlP1());
			ctrl2 = da.getViewPoint(cb.getCtrlP2());
			p2 = da.getViewPoint(cb.getP2());
			cubics.add(new CubicCurveDraw(p1, ctrl1, ctrl2, p2, cb));
		}
		
		ListIterator cvs = gmodel.getCurves().listIterator();
		while (cvs.hasNext()) {
			GCurve cv = (GCurve)cvs.next();
			curves.add(new CurveDraw(da, cv));
		}
		
		ListIterator rgs = gmodel.getRegions().listIterator();
		while (rgs.hasNext()) {
			GRegion rg = (GRegion)rgs.next();
			if (rg.getCurves().size()==2)
				regions.add(new LoftingRegionDraw(da, rg));
			else
				regions.add(new RegionDraw(da, rg));
		}
		
    }
    
//*****************************************************************************
	
    public Object get(Point2D po) {
		Point location = da.getViewPoint(po);
        Draw draw;
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(location)) {
                return draw.getRepresents();
            }
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.contains(location)){
				return draw.getRepresents();
			}
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			if (draw.contains(location)){
				return draw.getRepresents();
			}
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			if (draw.contains(location)){
				return draw.getRepresents();
			}
		}
		
        return null;
    }
    
//*****************************************************************************
	
    public boolean isSelected() {
        Draw draw;
        
        ListIterator pts = points.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.isSelected()) {
                return true;
            }
        }
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.isSelected()){
				return true;
			}
		}
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			if (draw.isSelected()){
				return true;
			}
		}
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			if (draw.isSelected()){
				return true;
			}
		}
		return false;
	}
	
//*****************************************************************************
	
    public Color getCurveColor() {
		return model.getState().curveColor;
	}
	
//*****************************************************************************
	
    public Color getRegionColor() {
		return model.getState().regionColor;
	}
	
//*****************************************************************************
	
	public void setColor() {
		Draw draw;
		Color color = model.getState().lineColor;
		GCubicCurve gc;
		ListIterator cbs = cubics.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			gc = (GCubicCurve)draw.getRepresents();
			gc.setColor(color);
		}
		
		color = model.getState().lineColor;
		GQuadCurve gq;
		ListIterator qds = quads.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			gq = (GQuadCurve)draw.getRepresents();
			gq.setColor(color);
		}
		
		color = model.getState().lineColor;
		GLine gl;
		ListIterator lns = lines.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			gl = (GLine)draw.getRepresents();
			gl.setColor(color);
		}
		
		color = model.getState().pointColor;
		GPoint gp;
		ListIterator pts = points.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			gp = (GPoint)draw.getRepresents();
			gp.setColor(color);
		}
		
		color = model.getState().controlPointColor;
		GControlPoint gcp;
		pts = ctrlPoints.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			gcp = (GControlPoint)draw.getRepresents();
			gcp.setColor(color);
		}
	}
	
//*****************************************************************************
	
	public void setStatus() {
		ListIterator rgs = gmodel.getRegions().listIterator();
		while (rgs.hasNext()) {
			GRegion rg = (GRegion)rgs.next();
			rg.clearElements();
		}
		model.getMModel().clearMapNodes();
		model.getMModel().clearMapElements();
	}

public boolean contains(IPoint3d po) {
	// TODO Auto-generated method stub
	return false;
}
	
//*****************************************************************************
} 
