/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Cursor;
import java.awt.Event;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.text.NumberFormat;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.GLCapabilities;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since January 2004
 */
public class DrawingAreaJOGL extends PrintableGridCanvasJOGL {

	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

	protected IViewJOGL view;
	private Command mouseMovedCmd;
	private Command mouseDraggedCmd;
	private Command mouseClickedCmd;
	private Command rigthMouseClickedCmd;
	private Command mouseEnteredCmd;
	private Command mouseExitedCmd;
	private Command mousePressedCmd;
	private Command mouseReleasedCmd;
	private boolean repainting = false;
	private Shape shp;
	//mouse cursor dragged coords
	private int dCX;
	private int dCY;
	//mouse cursor pressed coords
	private int pCX;
	private int pCY;
	//mouse cursor released coords
	private int rCX;
	private int rCY;
	//World coordinates system
	 @SuppressWarnings("unused")
	private double xDim;
	 @SuppressWarnings("unused")
	private double yDim;
	 @SuppressWarnings("unused")
	private double zDim;
	 
	private double oX; 
	private double oY;
	private double oZ;
	
	//Dimesoes do mundo mantendo a escala;
	private double xMin;
	private double xMax;
	private double yMin;
	private double yMax;
	private double zMin;
	private double zMax;
		

	/**
	 * The constructor method
	 */
	public DrawingAreaJOGL(IViewJOGL v,GLCapabilities caps) {
		super(caps,v);
		view = v;
	}

	public void setRepainting(boolean on) {
		repainting = on;
	}

	public boolean isRepainting() {
		return repainting;
	}

	public void setShape(Shape s) {
		shp = s;
	}

	public Shape getShape() {
		return shp;
	}

	public void setMovedCommand(Command cmd) {
		mouseMovedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();

	}

	public void setDraggedCommand(Command cmd) {
		mouseDraggedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void setClickedCommand(Command cmd) {
		mouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public Command getClickedCommand() {
		return mouseClickedCmd;
	};

	public void setRightClickedCommand(Command cmd) {
		rigthMouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void setEnteredCommand(Command cmd) {
		mouseEnteredCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void setExitedCommand(Command cmd) {
		mouseExitedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void setPressedCommand(Command cmd) {
		mousePressedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void setReleasedCommand(Command cmd) {
		mouseReleasedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void removeAllCommands() {
		mouseMovedCmd = null;
		mouseDraggedCmd = null;
		mouseClickedCmd = null;
		rigthMouseClickedCmd = null;
		mouseEnteredCmd = null;
		mouseExitedCmd = null;
		mousePressedCmd = null;
		mouseReleasedCmd = null;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	public void setCursor() {
		this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
	}

	@Override
	public void recompose() {
		try {
			view.getControllerJOGL().compose();
		}
		catch (NullPointerException e) {
			//System.out.println("Null Controller");
			// There is always null controller before setToGeometry() in program
			// initialization
		}
		this.display();
	}


	/**
	 * Gets the mouse coords, transform and sets the message field on Interface
	 * (The parent) status bar according to that.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mouseMoved(MouseEvent e) {
		//super.mouseMoved(e);
		if (isRepainting()) {
			repaint();
		}

		if (mouseMovedCmd != null) {
			mouseMovedCmd.execute();
		}
		NumberFormat nf = NumberFormat.getNumberInstance();
		nf.setMinimumFractionDigits((this.view.getViewStateJOGL()).getPrecision());
		nf.setMaximumFractionDigits((this.view.getViewStateJOGL()).getPrecision());
		this.repaint();
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mouseDragged(MouseEvent e) {
		Point p = new  Point(e.getX(),e.getY());
		 @SuppressWarnings("unused")
		double xw = 0;
		 @SuppressWarnings("unused")
		double yw = 0;
		if(this.getBounds().width<=this.getBounds().height){
			xw = (p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin);
			yw = -(this.getBounds().getHeight()/this.getBounds().getWidth())*((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
			//System.out.println("X: "+xw+" Y: "+yw);
		}else{
			xw = (this.getBounds().getWidth()/this.getBounds().getHeight())*((p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin));
			yw = -((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
		//	System.out.println("X: "+xw+" Y: "+yw);
		}
		
		if (mouseDraggedCmd != null) {
			dCX = e.getX();
			dCY = e.getY();
			mouseDraggedCmd.execute();
		}
	}

	public Point2D getWorldPoint(){
		Point p = new Point(pCX,pCY);
		double xw = 0;
		double yw = 0;
		if(this.getBounds().width<=this.getBounds().height){
			xw = (p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin);
			yw = -(this.getBounds().getHeight()/this.getBounds().getWidth())*((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
		}else{
			xw = (this.getBounds().getWidth()/this.getBounds().getHeight())*((p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin));
			yw = -((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
		}
		return new Point2D.Double(xw,yw);
	}
	
	public Point2D getWorldPoint(Point p){
		double xw = 0;
		double yw = 0;
		if(this.getBounds().width<=this.getBounds().height){
			xw = (p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin);
			yw = -(this.getBounds().getHeight()/this.getBounds().getWidth())*((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
		}else{
			xw = (this.getBounds().getWidth()/this.getBounds().getHeight())*((p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin));
			yw = -((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
		}
		return new Point2D.Double(xw,yw);
	}
	
	@Override
	public Point getViewPoint(){
		Point p = new Point(pCX,pCY);
		return p;
	}
	
	public Point getViewPoint(IPoint3d pw){
		int xv = (int)((pw.getX()-this.xMin)*((this.getBounds().getMaxX()-this.getBounds().getMinX())/(this.xMax-this.xMin))+(this.getBounds().getMinX()));
		int yv = (int)((pw.getY()-this.yMin)*((this.getBounds().getMaxY()-this.getBounds().getMinY())/(this.yMax-this.yMin))+(this.getBounds().getMinY()));
		return new Point(xv,yv);
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mouseClicked(MouseEvent e) {
		if ((e.getModifiers() & Event.META_MASK) != 0) {
			if (rigthMouseClickedCmd != null) {
				rigthMouseClickedCmd.execute();
			}
		}
		else {
			if (mouseClickedCmd != null) {
				mouseClickedCmd.execute();
			}
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mouseEntered(MouseEvent e) {
		if (mouseEnteredCmd != null) {
			mouseEnteredCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mouseExited(MouseEvent e) {
		if (mouseExitedCmd != null) {
			mouseExitedCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrote by
	 * subclasses.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mousePressed(MouseEvent e) {
	//	Point p = new  Point(e.getX(),e.getY());
	//	double xw = (p.x-this.getBounds().getMinX())*((this.xMax-this.xMin)/(this.getBounds().getMaxX()-this.getBounds().getMinX()))+(this.xMin);
	//	double yw = -((p.y-this.getBounds().getMinY())*((this.yMax-this.yMin)/(this.getBounds().getMaxY()-this.getBounds().getMinY()))+(this.yMin));
	//	System.out.println("px = "+p.getX()+" py = "+p.getY());
	//	System.out.println("p2dx = "+xw+" p2dy = "+yw);
		pCX = e.getX();
		pCY = e.getY();
		if (mousePressedCmd != null) {
			mousePressedCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by
	 * subclasses.
	 * 
	 * @param e
	 *            The mouse event.
	 */
	public void mouseReleased(MouseEvent e) {
		rCX = e.getX();
		rCY = e.getY();
		if (mouseReleasedCmd != null) {
			mouseReleasedCmd.execute();
		}
	}

	public Command getMouseDraggedCmd() {
		return mouseDraggedCmd;
	}

	public void setMouseDraggedCmd(Command mouseDraggedCmd) {
		this.mouseDraggedCmd = mouseDraggedCmd;
	}

	public Command getMouseReleasedCmd() {
		return mouseReleasedCmd;
	}

	public void setMouseReleasedCmd(Command mouseReleasedCmd) {
		this.mouseReleasedCmd = mouseReleasedCmd;
	}

	public int getDCX() {
		return dCX;
	}

	public int getDCY() {
		return dCY;
	}

	public int getPCX() {
		return pCX;
	}

	public int getPCY() {
		return pCY;
	}

	public int getRCX() {
		return rCX;
	}

	public int getRCY() {
		return rCY;
	}

	public void displayChanged(GLAutoDrawable e, boolean arg1, boolean arg2) {
		
	}
	
	public void setLimits(double oX, double oY, double oZ, double xDim, double yDim, double zDim){
		this.oX = oX;
		this.oY = oY;
		this.oZ = oZ;
		this.xDim = xDim;
		this.yDim = yDim;
		this.zDim = zDim;
		
	//	if(xDim/2.0>yDim/2.0){
			xMin = oX - xDim/2.0;
			xMax = oX + xDim/2.0;
			yMin = oY - yDim/2.0;
			yMax = oY + yDim/2.0;
			zMin = oZ - zDim/2.0;
			zMax = oZ + zDim/2.0;
			//setZoom(new Rectangle2D.Double(xMin,yMin,xDim,xDim));
//			System.out.println("Passou Limits NEW");
//		}else{
//			xMin = oX - xDim/2;
//			xMax = oX + xDim/2;
//			yMin = oY - yDim/2;
//			yMax = oY + yDim/2;
//			zMin = oZ - zDim/2;
//			zMax = oZ + zDim/2;
//			//setZoom(new Rectangle2D.Double(xMin,yMin,yDim,yDim));
//			System.out.println("Passou Limits NEW");
//		}
	}
	
	public void setLimits(double xDim, double yDim, double zDim){
		this.xDim = xDim;
		this.yDim = yDim;
		this.zDim = zDim;
		if(xDim/2>yDim/2){
			xMin = -xDim/2;
			xMax = xDim/2;
			yMin = -xDim/2;
			yMax = xDim/2;
			zMin = -zDim/2;
			zMax = zDim/2;
			setZoom(new Rectangle2D.Double(xMin,yMin,xDim,xDim));
			System.out.println("Passou Limits");
		}else{
			xMin = -yDim/2;
			xMax = yDim/2;
			yMin = -yDim/2;
			yMax = yDim/2;
			zMin = -zDim/2;
			zMax = zDim/2;
			setZoom(new Rectangle2D.Double(xMin,yMin,yDim,yDim));
			System.out.println("Passou Limits");
		}
	}
	
	
	
//	
//	private void setWorld(){
//		double rW = ((double)this.getBounds().height)/((double)this.getBounds().width);
//		double rH = ((double)this.getBounds().width)/((double)this.getBounds().height);
//		System.out.println("rW: "+rW+" rH: "+rH);
//		System.out.println("W: "+this.getBounds().width+" H: "+this.getBounds().height);
//		
////		
////		if(this.wXMin<this.wYMin){
////			this.wYMin = this.wXMin;
////		}else{
////			this.wXMin=this.wYMin;
////		}
//		if ((double)this.getBounds().width <= (double)this.getBounds().height){
//			this.xMin = this.wXMin;
//			this.xMax = this.wXMax;
//			this.yMin = this.wYMin*rW;
//			this.yMax = this.wYMax*rW;
//			this.zMin = this.wZMin;
//			this.zMax = this.wZMax;
//		}else{
//			this.xMin = this.wXMin*rH;
//			this.xMax = this.wXMax*rH;
//			this.yMin = this.wYMin;
//			this.yMax = this.wYMax;
//			this.zMin = this.wZMin;
//			this.zMax = this.wZMax;
//		}
//	}
	
	
	

	
	public void init(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
		gl.glClearColor(0, 0, 0, 0);
		gl.glMatrixMode(GL.GL_PROJECTION);
		// gl.glFrustum (-20f, 20f, -20f, 20f, 1.5f, 20.0f);
		gl.glLoadIdentity();
		gl.glViewport(0,0,this.getBounds().width,this.getBounds().height);
		
		if (this.getBounds().width <= this.getBounds().height){
			
			gl.glOrtho(this.xMin,this.xMax,
					   this.yMin*this.getBounds().height/this.getBounds().width,
					   this.yMax*this.getBounds().height/this.getBounds().width,
					   this.zMin,this.zMax);
		System.out.println("Passou Ortho");
		System.out.println("1 - "+"xMin: "+xMin+" xMax: "+xMax);
		System.out.println("1 - "+"yMin: "+yMin+" yMax: "+yMax);
		}else{
			gl.glOrtho(this.xMin*this.getBounds().width/this.getBounds().height,
					   this.xMax*this.getBounds().width/this.getBounds().height,
					   this.yMin,this.yMax,this.zMin,this.zMax);
			
			System.out.println("Passou Ortho");
			System.out.println("2 - "+"xMin: "+xMin+" xMax: "+xMax);
			System.out.println("2 - "+"yMin: "+yMin+" yMax: "+yMax);
		}
		
		
		gl.glMatrixMode (GL.GL_MODELVIEW);
		 System.out.println("init()");

		   

//		    System.err.println("INIT GL IS: " + gl.getClass().getName());
//		    System.err.println("GL_VENDOR: " + gl.glGetString(GL.GL_VENDOR));
//		    System.err.println("GL_RENDERER: " + gl.glGetString(GL.GL_RENDERER));
//		    System.err.println("GL_VERSION: " + gl.glGetString(GL.GL_VERSION));
//
//		    /* select clearing color 	*/
//			gl.glClearColor (0.0f, 0.0f, 0.0f, 0.0f);
//
//			/* set polygon drawing mode to the front and back face */
//			/* gl.glPolygonMode(GL.GL_FRONT_AND_BACK, GL.GL_LINE); */
//			
//		    /* initialize viewing values  */
//			//gl.glMatrixMode(GL.GL_PROJECTION);
//			/* clear the projection stack matrix */
//			gl.glLoadIdentity();
//		    gl.glFrustum (-20f, 20f, -20f, 20f, 1.5f, 20.0f);
//		    
//		    /* restore the modeling matrix mode */
//		    gl.glMatrixMode (GL.GL_MODELVIEW);  
//		    
//		    /* add the key listener */
//		   // drawable.addKeyListener(this);
	}

	public void reshape(GLAutoDrawable dr, int arg1, int arg2, int arg3, int arg4) {
		init(dr);
	}

	
	public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
		// TODO Auto-generated method stub
		return 0;
	}

	
}// End of the Class
