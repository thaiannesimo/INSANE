/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2006
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 
package br.ufmg.dees.insane.draw;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.ListIterator;
import java.util.Vector;

import br.ufmg.dees.insane.model.ModelState;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since	May 2004
 */
public abstract class LiberationDraw extends Draw {
	
	private static ModelState state;
	
//*****************************************************************************
	
	public void setModelState(ModelState a) {
		state = a;
	}
	
//*****************************************************************************
	
	public ModelState getModelState() {
		return state;
	}
	
//*****************************************************************************
//*****************************************************************************
	
    public static class X extends LiberationDraw {
         
        public X() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public X(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public X(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public X(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
            double comp = 20 * scale;
			double dist = 5 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Rectangle2D.Double(x+comp+dist, y-dist/2, dist, dist)));
			
			//Drawing the liberation representation
			shapes.clear();
			
			shapes.add(new Line2D.Double(x+dist, y+dist, x+comp+2*dist, y+dist));
			shapes.add(new Line2D.Double(x+dist, y-dist, x+comp+2*dist, y-dist));
			shapes.add(new Line2D.Double(x+comp+2*dist, y+dist, x+comp+2*dist, y-dist));
			
			g2.setColor(state.supportColor);
			ListIterator<Object> shps = shapes.listIterator();
			while(shps.hasNext()){
				g2.draw(rot.createTransformedShape((Shape)shps.next()));
			}
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }
	
//*****************************************************************************
//*****************************************************************************
	
    public static class Y extends LiberationDraw {
         
        public Y() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public Y(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public Y(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public Y(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
            double H = 36 * scale;
			double dist = 5 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist)));
			
			//Drawing the liberation representation
			shapes.clear();
			
			shapes.add(new Line2D.Double(x, y+H/2, x, y-H/2));
			shapes.add(new Line2D.Double(x+dist, y+H/2, x+dist, y-H/2));
			shapes.add(new Ellipse2D.Double(x , y-(2.5*dist) , dist, dist));
			shapes.add(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist));
			shapes.add(new Ellipse2D.Double(x, y+(1.5*dist), dist, dist));
			
			g2.setColor(state.supportColor);
			ListIterator<Object> shps = shapes.listIterator();
			while(shps.hasNext()){
				g2.draw(rot.createTransformedShape((Shape)shps.next()));
			}
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }
	
//*****************************************************************************
//*****************************************************************************
	
	public static class Z extends LiberationDraw {
         
        public Z() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public Z(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public Z(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public Z(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
			double dist = 10 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist)));
			
			//Drawing the liberation representation
			g2.setColor(state.supportColor);
			g2.draw(rot.createTransformedShape(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist)));
			
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }
	
//*****************************************************************************
//*****************************************************************************
	
    public static class XY extends LiberationDraw {
         
        public XY() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public XY(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public XY(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public XY(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
            double H = 36 * scale;
			double comp = 20 * scale;
			double dist = 5 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist)));
			g2.fill(rot.createTransformedShape(new Rectangle2D.Double(x+comp+2*dist, y-dist/2, dist, dist)));
			
			//Drawing the liberation representation
			shapes.clear();
			
			shapes.add(new Line2D.Double(x+2*dist, y+dist, x+comp+3*dist, y+dist));
			shapes.add(new Line2D.Double(x+2*dist, y-dist, x+comp+3*dist, y-dist));
			shapes.add(new Line2D.Double(x+comp+3*dist, y+dist, x+comp+3*dist, y-dist));
			shapes.add(new Line2D.Double(x, y+H/2, x, y-H/2));
			shapes.add(new Line2D.Double(x+dist, y+H/2, x+dist, y-H/2));
			shapes.add(new Ellipse2D.Double(x , y-(2.5*dist) , dist, dist));
			shapes.add(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist));
			shapes.add(new Ellipse2D.Double(x, y+(1.5*dist), dist, dist));
			
			g2.setColor(state.supportColor);
			ListIterator<Object> shps = shapes.listIterator();
			while(shps.hasNext()){
				g2.draw(rot.createTransformedShape((Shape)shps.next()));
			}
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }

//*****************************************************************************
//*****************************************************************************
	
    public static class XZ extends LiberationDraw {
         
        public XZ() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public XZ(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public XZ(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public XZ(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
			double dist = 5 * scale;
			double comp = 20 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x+2*dist+comp, y-0.75*dist, 1.5*dist, 1.5*dist)));
			g2.fill(rot.createTransformedShape(new Rectangle2D.Double(x+comp+dist, y-dist/2, dist, dist)));
			
			//Drawing the liberation representation
			shapes.clear();
			
			shapes.add(new Line2D.Double(x+dist, y+dist, x+comp+2*dist, y+dist));
			shapes.add(new Line2D.Double(x+dist, y-dist, x+comp+2*dist, y-dist));
			shapes.add(new Line2D.Double(x+comp+2*dist, y+dist, x+comp+2*dist, y-dist));
			shapes.add(new Ellipse2D.Double(x+2*dist+comp, y-0.75*dist, 1.5*dist, 1.5*dist));
			
			g2.setColor(state.supportColor);
			ListIterator<Object> shps = shapes.listIterator();
			while(shps.hasNext()){
				g2.draw(rot.createTransformedShape((Shape)shps.next()));
			}
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }

//*****************************************************************************
//*****************************************************************************
	
    public static class YZ extends LiberationDraw {
         
        public YZ() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public YZ(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public YZ(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public YZ(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
            double H = 36 * scale;
			double dist = 5 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x+dist, y-dist, 2*dist, 2*dist)));
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist)));
			
			//Drawing the liberation representation
			shapes.clear();
			
			shapes.add(new Line2D.Double(x, y+H/2, x, y-H/2));
			shapes.add(new Line2D.Double(x+dist, y+H/2, x+dist, y-H/2));
			shapes.add(new Ellipse2D.Double(x , y-(2.5*dist) , dist, dist));
			shapes.add(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist));
			shapes.add(new Ellipse2D.Double(x, y+(1.5*dist), dist, dist));
			shapes.add(new Ellipse2D.Double(x+dist, y-dist, 2*dist, 2*dist));
			
			g2.setColor(state.supportColor);
			ListIterator<Object> shps = shapes.listIterator();
			while(shps.hasNext()){
				g2.draw(rot.createTransformedShape((Shape)shps.next()));
			}
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }

//*****************************************************************************
//*****************************************************************************
	
    public static class XYZ extends LiberationDraw {
         
        public XYZ() {
            this(new Point(0, 0), 0);
        }
        
	//*****************************************************************************
		
        public XYZ(Point loc) {
            this(loc, 0);
        }
        
	//*****************************************************************************
		
        public XYZ(Point loc, double theta) {
            this(loc, theta, null);
        }
        
	//*****************************************************************************
		
        public XYZ(Point loc, double theta, Object represents) {
            this.setLocation(loc);
            this.setAngle(theta);
            this.setRepresents(represents);
            this.setSize(new Dimension(32, 24));
        }
        
	//*****************************************************************************
		
		@Override
		public void draw(Graphics2D g2) {
			
			Vector<Object> shapes = new Vector<Object>();
			
			int x = this.getLocation().x;
            int y = this.getLocation().y;
            double scale = this.getScale();
            double H = 36 * scale;
			double dist = 5 * scale;
			double comp = 20 * scale;
			
			AffineTransform rot = new AffineTransform();
			rot.rotate(this.getAngle()*(-1), getLocation().x, getLocation().y);
			
			//"Erasing" a piece of the original element line
			g2.setColor(state.getBackground());
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist)));
			g2.fill(rot.createTransformedShape(new Rectangle2D.Double(x+comp+2*dist, y-dist/2, dist, dist)));
			g2.fill(rot.createTransformedShape(new Ellipse2D.Double(x+3*dist+comp, y-0.75*dist, 1.5*dist, 1.5*dist)));
			
			//Drawing the liberation representation
			shapes.clear();
			
			shapes.add(new Line2D.Double(x+2*dist, y+dist, x+comp+3*dist, y+dist));
			shapes.add(new Line2D.Double(x+2*dist, y-dist, x+comp+3*dist, y-dist));
			shapes.add(new Line2D.Double(x+comp+3*dist, y+dist, x+comp+3*dist, y-dist));
			shapes.add(new Line2D.Double(x, y+H/2, x, y-H/2));
			shapes.add(new Line2D.Double(x+dist, y+H/2, x+dist, y-H/2));
			shapes.add(new Ellipse2D.Double(x , y-(2.5*dist) , dist, dist));
			shapes.add(new Ellipse2D.Double(x, y-(0.5*dist), dist, dist));
			shapes.add(new Ellipse2D.Double(x, y+(1.5*dist), dist, dist));
			shapes.add(new Ellipse2D.Double(x+3*dist+comp, y-0.75*dist, 1.5*dist, 1.5*dist));
			
			g2.setColor(state.supportColor);
			ListIterator<Object> shps = shapes.listIterator();
			while(shps.hasNext()){
				g2.draw(rot.createTransformedShape((Shape)shps.next()));
			}
		}
		
	//*****************************************************************************
		
        @Override
		public Vector<Object> getShapes() {
            return null;
        }
        
	//*****************************************************************************
		
        /**
         * Returns the draw bounds in device units.
         *
         * @return the draw bounds
         */
        @Override
		public Rectangle getBounds() {
            
            int x = this.getLocation().x;
            int y = this.getLocation().y;
            int width = this.getSize().width;
            int height = this.getSize().height;
            double scale = this.getScale();
			
            int W = (int)(width * scale);
            int H = (int)(width * scale);
            int h = (int)(height/6 * scale);
            return new Rectangle((x - W/2), y, W, H - h);
        }
        
    }

//*****************************************************************************
//*****************************************************************************
}
