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
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.draw.AxisDraw;
import br.ufmg.dees.insane.draw.DeformDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LiberationDraw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.PointDraw;
import br.ufmg.dees.insane.draw.SpringDraw;
import br.ufmg.dees.insane.draw.SupportDraw;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.MSpring;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.disc.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.model.disc.pointforce.PointForce;
import br.ufmg.dees.insane.ui.rich.full_old.Effort;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since September 2004
 */
public class DeformController implements Controller {
	
	protected InsaneInternalInterface parent;
	protected Model model;
	protected FemModel fmodel;
	protected DrawingArea da;
	protected ArrayList<Object> selection = new ArrayList<Object>();
	
	protected ArrayList<Draw> nodes = new ArrayList<Draw>();
	protected ArrayList<Draw> elements = new ArrayList<Draw>();
	
	protected ArrayList<Draw> supports = new ArrayList<Draw>();
	protected ArrayList<Draw> springs = new ArrayList<Draw>();
	
	protected ArrayList<Draw> localAxis = new ArrayList<Draw>();
	protected ArrayList<Draw> liberations = new ArrayList<Draw>();
	protected ArrayList<Draw> elasticConnections = new ArrayList<Draw>();
	
	protected ArrayList<Draw> deformDiagrams = new ArrayList<Draw>();
	
	protected double sDy = 1;
	
//*****************************************************************************
	
    /** The constructor method. */
    public DeformController(Model model, DrawingArea da) {
		this.model = model;
        this.da = da;
        this.fmodel = this.model.getDiscreteModel();
    }
	
//*****************************************************************************
	
	public void setParent(InsaneInternalInterface par) {
		this.parent = par;
	}
	
//*****************************************************************************
	
    public void draw(Graphics2D g) {
        
		double nodeScale = model.getState().nodeScale;
		double supportScale = model.getState().supportScale;
		double deformScale = model.getState().deformScale;
		
        g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		
		Draw draw;
		Node no;
		
		//Draws global axis if selected
		if (model.getState().getViewGlobalAxis()) {
			g.setColor(model.getState().globalAxisColor);
			draw = new AxisDraw();
			((AxisDraw)draw).setLabel1("X");
			((AxisDraw)draw).setLabel2("Y");
			draw.setLocation(new Point(10, da.getHeight()-10));
			draw.draw(g);
		}
		
		//Draws elements
		ListIterator lns = elements.listIterator();
		while(lns.hasNext()) {
			g.setColor(model.getState().lineColor);
			draw = (Draw)lns.next();
			draw.draw(g);
		}
		
		//Draws local axis
		if (model.getState().getViewLocalAxis()) {
			ListIterator la = localAxis.listIterator();
			while(la.hasNext()) {
				g.setColor(model.getState().localAxisColor);
				draw = (Draw)la.next();
				draw.draw(g);
			}
		}
		
		//Draws supports
		g.setColor(model.getState().supportColor);
		ListIterator sts = supports.listIterator();
		while(sts.hasNext()) {
			draw = (Draw)sts.next();
			no = (Node)draw.getRepresents();
			IPoint3d p3 = no.getCoord();
			draw.setLocation(da.getViewPoint( new Point2D.Double(p3.x, p3.y) ));
			draw.setScale(supportScale);
			draw.draw(g);
		}
		
		//Draws liberations
		g.setColor(model.getState().supportColor);
		ListIterator libs = liberations.listIterator();
		while(libs.hasNext()) {
			draw = (Draw)libs.next();
			draw.setScale(supportScale);
			draw.draw(g);
		}
		
		//Draws springs
		g.setColor(model.getState().springColor);
		ListIterator sps = springs.listIterator();
		while(sps.hasNext()) {
			draw = (Draw)sps.next();
			no = (Node)draw.getRepresents();
			IPoint3d p3 = no.getCoord();
			draw.setLocation(da.getViewPoint( new Point2D.Double(p3.x, p3.y) ));
			draw.setScale(supportScale);
			draw.draw(g);
		}
		
		//Draws deform diagrams
		g.setColor(model.getState().deformColor);
		ListIterator dias = deformDiagrams.listIterator();
		while(dias.hasNext()) {
			draw = (Draw)dias.next();
			draw.setScale(deformScale * sDy);
			draw.draw(g);
		}
		
		//Draws nodes
		g.setColor(model.getState().pointColor);
		ListIterator pts = nodes.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			no = (Node)draw.getRepresents();
			if (model.getState().getViewNodeLabel())
				draw.setLabel(no.getLabel());
			else draw.setLabel("");
			if (model.getDiscreteModel().getGlobalAnalysisModel().getType().equals("PlaneTruss")){
				g.setColor(model.getState().pointColor);
				draw.setScale(nodeScale*2);
				draw.draw(g);
				Draw draw2 = (Draw)draw.clone();
				g.setColor(model.getState().getBackground());
				draw2.setScale(nodeScale*1);
				draw2.setSelected(false);
				draw2.setSelectable(false);
				draw2.draw(g);
			} else {
				draw.setScale(nodeScale*1);
				draw.draw(g);
			}
		}
		
	}
	
//*****************************************************************************
	
    public void fit() {
        
        //Calculating bounds
        if (nodes.size() >= 2){
            Point leftUp = new Point();
            Point rightDown = new Point();
            PointDraw po;
            ListIterator pts = nodes.listIterator();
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
		
		if (obj instanceof SpringDraw) {
			SpringDraw sd = (SpringDraw)obj;
			Node no = (Node)sd.getRepresents();
			IPoint3d p3 = no.getCoord();
			sd.setLocation( da.getViewPoint(new Point2D.Double(p3.x, p3.y)) );
			springs.add(sd);
		}
		
		if (obj instanceof SupportDraw) {
			SupportDraw s = (SupportDraw)obj;
			Node no = (Node)s.getRepresents();
			if (no != null){
				IPoint3d p3 = no.getCoord();
				s.setLocation(da.getViewPoint( new Point2D.Double(p3.x, p3.y) ));
				supports.add(s);
			}
		}
		
	}
	
//*****************************************************************************
	
    public boolean contains(Point2D po) {
        Point p = da.getViewPoint(po);
        Draw draw;
        
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(p)) {
                return true;
            }
        }
		
		ListIterator lns = elements.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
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
        
        ListIterator lns = elements.listIterator();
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
		
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(p)) {
                return draw.getLocation();
            }
        }
		ListIterator lns = elements.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.contains(p)) {
				return draw.getLocation();
			}
		}
        return p;
    }
	
//*****************************************************************************
	
    public void remove(Object obj) {
        /*
		if (obj instanceof Node) {
            fmodel.remove((Node)obj);
        }
        if (obj instanceof Element) {
            fmodel.remove((Element)obj);
        }
        if (obj instanceof Material) {
            fmodel.remove((Material)obj);
        }
        if (obj instanceof CrossSection) {
            fmodel.remove((CrossSection)obj);
        }
		if (obj instanceof AnalysisModel) {
            fmodel.remove((AnalysisModel)obj);
        }
		this.compose();
		*/
		
    }
	
//*****************************************************************************
	
    public List removeSelection() {
        
        ArrayList<Object> sel = new ArrayList<Object>();
		PointDraw pd;
        LineDraw ld;
        int index;
        
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) {
            pd = (PointDraw)pts.next();
            if (pd.isSelected()) {
				Node p = (Node)pd.getRepresents();
				index = selection.indexOf(pd.getRepresents());
				selection.remove(index);
                fmodel.remove(p);
                sel.add(p);
            }
        }
		ListIterator lns = elements.listIterator();
		while(lns.hasNext()) {
			ld = (LineDraw)lns.next();
			if (ld.isSelected()){
				Element l = (Element)ld.getRepresents();
				index = selection.indexOf(ld.getRepresents());
				selection.remove(index);
				fmodel.remove(l);
				sel.add(l);
			}
		}
		this.compose();
		
		return sel;
		
    }
    
//*****************************************************************************
	
    public void removeAll() {
        nodes.clear();
		elements.clear();
		
		supports.clear();
		springs.clear();
		
		localAxis.clear();
		liberations.clear();
		elasticConnections.clear();
		
		deformDiagrams.clear();
    }
	
//*****************************************************************************
	
	public void unSelectPoints() {
        Draw draw;
        
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            draw.setSelected(false);
        }
	}
	
//*****************************************************************************
	
    public ArrayList getSelection() {
        return selection;
    }
	
//*****************************************************************************
	
    public Object get(Point2D po) {
		Point location = da.getViewPoint(po);
        Draw draw;
        
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(location)) {
                return draw.getRepresents();
            }
        }
		ListIterator lns = elements.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.contains(location)){
				return draw.getRepresents();
			}
		}
		
        return null;
    }
    
//*****************************************************************************
	
    public boolean isSelected() {
        Draw draw;
        
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.isSelected()) {
                return true;
            }
        }
		ListIterator lns = elements.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.isSelected()){
				return true;
			}
		}
		
		return false;
	}
	
//*****************************************************************************
	
	public void compose() {
		
		this.removeAll();
		
		//Filling the "nodes", "supports" and "springs" lists
		ListIterator femnodes = fmodel.getNodesList().listIterator();
		
		Node node;
		Point2D po;
		Point p;
		while (femnodes.hasNext()) {
			node = (Node)femnodes.next();
			po = new Point2D.Double(node.getCoord().x, node.getCoord().y);
			p = da.getViewPoint(po);
			nodes.add(new PointDraw(p, node));
			
			//adding supports and springs
			boolean Rdx = node.getRestraint(0);
			boolean Rdy = node.getRestraint(1);
			boolean Rrz = node.getRestraint(5);
			
			double Kx = node.getSpring(0);
			double Ky = node.getSpring(1);
			double Krz = node.getSpring(5);
			
			if (Rdx && !Rdy && !Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && Rdy && !Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.Z();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && Rdy && !Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.XY();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && !Rdy && Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.YZ();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && Rdy && Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.YZ();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && Rdy && Rrz && Kx==0 && Ky==0 && Krz==0) {
				Draw draw = new SupportDraw.XYZ();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx!=0 && Ky==0 && Krz==0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx==0 && Ky!=0 && Krz==0) {
				Draw draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx==0 && Ky==0 && Krz!=0) {
				Draw draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx!=0 && Ky!=0 && Krz==0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx!=0 && Ky==0 && Krz!=0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx==0 && Ky!=0 && Krz!=0) {
				Draw draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw); 
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && !Rrz && Kx!=0 && Ky!=0 && Krz!=0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && !Rdy && !Rrz && Kx==0 && Ky!=0 && Krz==0) {
				Draw draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && !Rdy && !Rrz && Kx==0 && Ky==0 && Krz!=0) {
				Draw draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && Rdy && !Rrz && Kx==0 && Ky==0 && Krz!=0) {
				Draw draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && Rdy && !Rrz && Kx!=0 && Ky==0 && Krz==0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && Rrz && Kx!=0 && Ky==0 && Krz==0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.Z();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && Rrz && Kx==0 && Ky!=0 && Krz==0) {
				Draw draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.Z();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && Rdy && !Rrz && Kx==0 && Ky==0 && Krz!=0) {
				Draw draw = new SupportDraw.XY();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && !Rdy && Rrz && Kx==0 && Ky!=0 && Krz==0) {
				Draw draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.YZ();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && Rdy && Rrz && Kx!=0 && Ky==0 && Krz==0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.YZ();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (Rdx && !Rdy && !Rrz && Kx==0 && Ky!=0 && Krz!=0) {
				Draw draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(-Math.toRadians(90) + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && Rdy && !Rrz && Kx!=0 && Ky==0 && Krz!=0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.Y();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Rz();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			} else if (!Rdx && !Rdy && Rrz && Kx!=0 && Ky!=0 && Krz==0) {
				Draw draw = new SpringDraw.Dx();
				draw.setRepresents(node);
				draw.setAngle(Math.toRadians(90)*2 + node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SpringDraw.Dy();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				draw = new SupportDraw.Z();
				draw.setRepresents(node);
				draw.setAngle(node.getAngle()*Math.PI/180);
				this.add(draw);
				
			}//end of adding supports
		
		}
		
		//Filling the "elements", "localAxis", "liberations", "elasticConnections",
		//"fxDiagrams", "fyDiagrams", "fzDiagrams", "mxDiagrams","myDiagrams",
		//"mzDiagrams", "deformDiagrams" lists
		ListIterator elms = fmodel.getElementsList().listIterator();
		FrameElement elm;
		Point p1;
		Point p2;
		
		double hDy = 0;
		
		while (elms.hasNext()) {
			elm = (FrameElement)elms.next();
			node = elm.getInitialNode();
			po = new Point2D.Double(node.getCoord().x, node.getCoord().y);
			p1 = da.getViewPoint(po);
			node = elm.getFinalNode();
			po = new Point2D.Double(node.getCoord().x, node.getCoord().y);
			p2 = da.getViewPoint(po);
			elements.add(new LineDraw(p1, p2, elm));
			
			//Setting the variables in (initial node) and fn (final node)
			Node in = elm.getInitialNode();
			Node fn = elm.getFinalNode();
			
			//Calculating the angle between local axis and global axis and its sine and cosine
			double elmAngle = 0;
			Point2D in2d = new Point2D.Double(in.getCoord().x, in.getCoord().y);
			Point2D fn2d = new Point2D.Double(fn.getCoord().x, fn.getCoord().y);
			in2d = da.getViewPoint(in2d);
			fn2d = da.getViewPoint(fn2d);
			
			if (fn.getCoord().x > in.getCoord().x) {
				elmAngle = -Math.atan((fn2d.getY() - in2d.getY()) / (fn2d.getX() - in2d.getX()));
			} else if (fn.getCoord().x < in.getCoord().x) {
				elmAngle = -Math.atan((fn2d.getY() - in2d.getY()) / (fn2d.getX() - in2d.getX())) + Math.toRadians(180);
			} else if ((fn.getCoord().x==in.getCoord().x) && (fn.getCoord().y>in.getCoord().y)) {
				elmAngle = Math.toRadians(90);
			} else if ((fn.getCoord().x==in.getCoord().x) && (fn.getCoord().y<in.getCoord().y)) {
				elmAngle = Math.toRadians(-90);
			}
			double cos = (fn2d.getX() - in2d.getX()) / in2d.distance(fn2d);
			double sin = -(fn2d.getY() - in2d.getY()) / in2d.distance(fn2d);
			
			//Adding Local Axis
			Draw draw2 = new AxisDraw();
			draw2.setRepresents(elm);
			draw2.setAngle(elmAngle);
			draw2.setLocation(p1);
			((AxisDraw)draw2).setLabel1("X");
			((AxisDraw)draw2).setLabel2("Y");
			localAxis.add(draw2);
			
			//Adding liberations
			//Dx1 liberation
			if (elm.getLiberation(0) && !elm.getLiberation(1) && !elm.getLiberation(5)){
				Draw draw = new LiberationDraw.X();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dy1 liberation
			if (!elm.getLiberation(0) && elm.getLiberation(1) && !elm.getLiberation(5)){
				Draw draw = new LiberationDraw.Y();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Rz1 liberation
			if (!elm.getLiberation(0) && !elm.getLiberation(1) && elm.getLiberation(5)){
				Draw draw = new LiberationDraw.Z();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dx1 and Dy1 liberation
			if (elm.getLiberation(0) && elm.getLiberation(1) && !elm.getLiberation(5)){
				Draw draw = new LiberationDraw.XY();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dx1 and Rz1 liberation
			if (elm.getLiberation(0) && !elm.getLiberation(1) && elm.getLiberation(5)){
				Draw draw = new LiberationDraw.XZ();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dy1 and Rz1 liberation
			if (!elm.getLiberation(0) && elm.getLiberation(1) && elm.getLiberation(5)){
				Draw draw = new LiberationDraw.YZ();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dx1, Dy1 and Rz1 liberation
			if (elm.getLiberation(0) && elm.getLiberation(1) && elm.getLiberation(5)){
				Draw draw = new LiberationDraw.XYZ();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle);
				draw.setLocation(p1);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			
			//Dx2 liberation
			if (elm.getLiberation(6) && !elm.getLiberation(7) && !elm.getLiberation(11)){
				Draw draw = new LiberationDraw.X();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dy2 liberation
			if (!elm.getLiberation(6) && elm.getLiberation(7) && !elm.getLiberation(11)){
				Draw draw = new LiberationDraw.Y();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Rz2 liberation
			if (!elm.getLiberation(6) && !elm.getLiberation(7) && elm.getLiberation(11)){
				Draw draw = new LiberationDraw.Z();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dx2 and Dy2 liberation
			if (elm.getLiberation(6) && elm.getLiberation(7) && !elm.getLiberation(11)){
				Draw draw = new LiberationDraw.XY();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dx2 and Rz2 liberation
			if (elm.getLiberation(6) && !elm.getLiberation(7) && elm.getLiberation(11)){
				Draw draw = new LiberationDraw.XZ();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dy2 and Rz2 liberation
			if (!elm.getLiberation(6) && elm.getLiberation(7) && elm.getLiberation(11)){
				Draw draw = new LiberationDraw.YZ();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//Dx2, Dy2 and Rz2 liberation
			if (elm.getLiberation(6) && elm.getLiberation(7) && elm.getLiberation(11)){
				Draw draw = new LiberationDraw.XYZ();
				draw.setRepresents(elm);
				draw.setAngle(elmAngle + Math.toRadians(180));
				draw.setLocation(p2);
				((LiberationDraw)draw).setModelState(model.getState());
				liberations.add(draw);
			}
			//End of adding liberations
			
			//Adding elastic connections
			if (elm.getMaterial() instanceof MSpring) {
				//MSpring mat = (MSpring)elm.getMaterial();
			}
			//End of adding elastic connections
			
			//Creating the Effort object for this element
			PointForce ipf = new PointForce();
			ArrayList cfs = new ArrayList();
			ArrayList efs = new ArrayList();
			Effort ef;
			
			//Actions at elements extremity (initial node)
			ipf.setCoord(0,0,0);
			ipf.setForce(0, elm.getActionAtExtremity(0));
			ipf.setForce(1, elm.getActionAtExtremity(1));
			ipf.setForce(2, elm.getActionAtExtremity(2));
			ipf.setForce(3, elm.getActionAtExtremity(3));
			ipf.setForce(4, elm.getActionAtExtremity(4));
			ipf.setForce(5, elm.getActionAtExtremity(5));
			
			//Displacements at elements extremity (initial node)
			double[] tempIniDisp = new double[6];
			tempIniDisp[0] = elm.getInitialNode().getDisplacement(0);
			tempIniDisp[1] = elm.getInitialNode().getDisplacement(1);
			tempIniDisp[2] = elm.getInitialNode().getDisplacement(2);
			tempIniDisp[3] = elm.getInitialNode().getDisplacement(3);
			tempIniDisp[4] = elm.getInitialNode().getDisplacement(4);
			tempIniDisp[5] = elm.getInitialNode().getDisplacement(5);
			
			//Calculating element displacement when liberation exists
			//Just for the initial node
			FrameElmAnalysis anl = (FrameElmAnalysis)elm.getAnalysisModel();
			int eq = -1;
			for (int i=0; i<6; i++) {
				if (anl.getValidEquation(i))
					eq++;
				if (elm.getLiberation(i) && anl.getValidEquation(i)) {
					IMatrix k = anl.localStiffnessMatrix(elm);
					double fei = anl.localEquivalentForceVector(elm).getElement(eq);
					double kii = k.getElement(eq,eq);
					double di = 0;
					double sum = 0;
					for (int j=0; j<anl.getNdf(); j++) {
						if (eq!=j) {
							double dj = elm.getInitialNode().getDisplacement(j);
							double kij = k.getElement(eq,j);
							sum += kij * dj;
						}
					}
					di = (fei - sum) / kii;
					tempIniDisp[i] += di;
				}
			}
			
			//It must be corrected for 3D space!!!
			double[] iniDisp = new double[6];
			iniDisp[0] = tempIniDisp[0] * cos + tempIniDisp[1] * sin;
			iniDisp[1] = - tempIniDisp[0] * sin + tempIniDisp[1] * cos;
			iniDisp[2] = tempIniDisp[3];
			iniDisp[3] = tempIniDisp[3];
			iniDisp[4] = tempIniDisp[4];
			iniDisp[5] = tempIniDisp[5];
			
			cfs = elm.getElmPointForcesList();
			efs = elm.getElmLineForcesList();
			
			ef = new Effort(ipf, cfs, efs);
			
			double viewLength = in2d.distance(fn2d);
			double elmLength = elm.getLength();
			double incX = elmLength / viewLength;
			int n = (int)viewLength + 1;
			
			double e = ((LinearElasticIsotropic)elm.getMaterial()).getMaterialValues("ELASTICITY").doubleValue();
			double area = elm.getCrossSection().getArea();
			double iz = elm.getCrossSection().getIz();
			
			double[] x = new double[n];
			double[] x2 = new double[n];
			
			double[] fx = new double[n];
			double[] fy = new double[n];
			double[] fz = new double[n];
			double[] mx = new double[n];
			double[] my = new double[n];
			double[] mz = new double[n];
			
			double[] dx = new double[n];
			double[] dy = new double[n];
			double[] rz = new double[n];
			
			for (int i=0; i<n; i++) {
				x[i] = i*incX;
				x2[i] = x[i] / incX;
				
				ef.setSection(x[i]);
				fx[i] = -ef.getActionFXAtSection();
				fy[i] = ef.getActionFYAtSection();
				fz[i] = ef.getActionFZAtSection();
				mx[i] = ef.getActionMXAtSection();
				my[i] = ef.getActionMYAtSection();
				mz[i] = ef.getActionMZAtSection();
				
				//calculating rotation at Z axis
				if (i == 0) {
					rz[0] = iniDisp[5];
				} else {
					double deltaX = x[i] - x[i-1];
					double a = (mz[i] + mz[i-1]) /2 * deltaX;
					rz[i] = rz[i-1] + a / (e * iz);
					
					//Contribution of temperature change
					if ((elm.getDeltaTemp(0)!=0 || elm.getDeltaTemp(2)!=0) && elm.getCrossSection().getHeight()!=0) {
						
						double alpha = ((LinearElasticIsotropic)elm.getMaterial()).getMaterialValues("THERMAL_COEFF").doubleValue();
						double h = elm.getCrossSection().getHeight();
						double ts = elm.getDeltaTemp(0);
						double ti = elm.getDeltaTemp(2);
						double c = -alpha * (ti - ts) / h;
						double r = c * deltaX;
						rz[i] -= r;
					}
					
				}
				
				//calculating translation at X axis
				if (i == 0) {
					dx[0] = -iniDisp[0];
				} else {
					double deltaX = x[i] - x[i-1];
					double a = (fx[i] + fx[i-1]) /2 * deltaX;
					dx[i] = dx[i-1] + a / (e * area);
					
					//Contribution of temperature change
					if (elm.getDeltaTemp(1)!=0) {
						double alpha = ((LinearElasticIsotropic)elm.getMaterial()).getMaterialValues("THERMAL_COEFF").doubleValue();
						double tn = elm.getDeltaTemp(1);
						double c = alpha * tn * deltaX;
						dx[i] -= c;
					}
					
				}
				
				//calculating translation at Y axis
				if (i == 0) {
					dy[0] = iniDisp[1];
				} else {
					double deltaX = x[i] - x[i-1];
					double q = Math.pow(deltaX, 2) / 6 * (2 * mz[i-1] + mz[i]);
					dy[i] = dy[i-1] + rz[i-1] * deltaX + q / (e*iz);
					
					//Contribution of temperature change
					if ((elm.getDeltaTemp(0)!=0 || elm.getDeltaTemp(2)!=0) && elm.getCrossSection().getHeight()!=0) {
						double alpha = ((LinearElasticIsotropic)elm.getMaterial()).getMaterialValues("THERMAL_COEFF").doubleValue();
						double h = elm.getCrossSection().getHeight();
						double ts = elm.getDeltaTemp(0);
						double ti = elm.getDeltaTemp(2);
						double c = -alpha * (ti - ts) / h;
						double v = c * Math.pow(deltaX, 2) / 2;
						dy[i] -= v;
					}
				}
				
				if (Math.abs(dy[i]) > hDy)
					hDy = Math.abs(dy[i]);
			}
			
			if (hDy==0) {
				for (int i=0; i<n; i++) {
					if (Math.abs(dx[i]) > hDy)
						hDy = Math.abs(dx[i]);
				}
			}
			
			//Adding deform diagram
			DeformDraw defDraw = new DeformDraw(n, x2, dx, dy);
			defDraw.setAngle(elmAngle);
			defDraw.setLocation(p1);
			defDraw.setFactor(incX);
			deformDiagrams.add(defDraw);
			//End of adding deform diagram
			
		}//end of elements
		
		//Setting scales
		if (hDy != 0 && hDy > 1e-10)
			sDy = 100/hDy;
		
	}
	
//*****************************************************************************
	
	public void unSelectAll() {
		selection.clear();
        /*
        ListIterator pts = elements.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            draw.setSelected(false);
        }*/
		
	}
	
//*****************************************************************************
	
	public void selectAll() {
		selection.clear();
        /*
        ListIterator pts = elements.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            draw.setSelected(false);
        }*/
		
	}
	
//*****************************************************************************
	
	public void select(Point p) {
		/*
		ListIterator lns = elements.listIterator();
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
		}*/
		
	}

	public boolean contains(IPoint3d po) {
		// TODO Auto-generated method stub
		return false;
	}
	
//*****************************************************************************
}
