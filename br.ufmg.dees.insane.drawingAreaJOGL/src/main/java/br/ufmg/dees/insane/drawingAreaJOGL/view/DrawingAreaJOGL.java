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

package br.ufmg.dees.insane.drawingAreaJOGL.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Event;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.GLCapabilities;
import javax.media.opengl.glu.GLU;
import javax.media.opengl.glu.GLUquadric;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public class DrawingAreaJOGL extends PrintableGridCanvasJOGL {

	private static final long serialVersionUID = 1L;

	private IViewJOGL view;

	private Command mouseMovedCmd;
	private Command mouseDraggedCmd;
	private Command mouseWheelDraggedCmd;
	private Command mouseRightDraggedCmd;
	private Command mouseClickedCmd;
	private Command wheelMouseClickedCmd;
	private Command rigthMouseClickedCmd;
	private Command mouseEnteredCmd;
	private Command mouseExitedCmd;
	private Command mousePressedCmd;
	private Command wheelMousePressedCmd;
	private Command rigthMousePressedCmd;
	private Command mouseReleasedCmd;
	private Command mouseWheelReleasedCmd;
	private Command mouseRightReleasedCmd;
	private Command mouseWheelMovedCmd;

	// mouse wheel rotation (1 for Down or -1 for UP)
	private int wheelRotantion;
	private MouseEvent mouse;
	
	// DrawingArea Default shape.
	private IPoint3d[] shp;

	// mouse cursor dragged coords
	private int dCX;
	private int dCY;
	// mouse cursor pressed coords
	private int pCX;
	private int pCY;
	// mouse cursor released coords
	private int rCX;
	private int rCY;

	// World dimesions
	private double xDim;
	private double yDim;
	private double zDim;
	// World origin
	private double oX;
	private double oY;
	private double oZ;
	// World max and min coords ;
	private double xMin = 0.0;
	private double xMax = 0.0;
	private double yMin = 0.0;
	private double yMax = 0.0;
	private double zMin = 0.0;
	private double zMax = 0.0;

	// Variables to control the real state of jogl machine.
	private boolean repainting = false;

	// JOGL objects
	private GLU glu = new GLU();
	private GLUquadric quadratic;

	private ArcBall arcBall = new ArcBall((float) DrawingAreaJOGL.WIDTH, (float) DrawingAreaJOGL.HEIGHT);
	private final Object matrixLock = new Object();
	private Matrix4f lastRot = new Matrix4f();
	private Matrix4f thisRot = new Matrix4f();
	private float[] matrix = new float[16];
	

	/**
	 * The constructor method.
	 * @param v IView
	 * @param caps capabilities
	 */
	public DrawingAreaJOGL(IViewJOGL v, GLCapabilities caps) {
		super(caps, v);
		view = v;
	}

	/**
	 * Sets wheel command.
	 * @param cmd command
	 */
	public void setWheelCommand(Command cmd) {
		mouseWheelMovedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets wheel moved command.
	 * @param cmd command
	 */
	public void setMovedCommand(Command cmd) {
		mouseMovedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets dragged command.
	 * @param cmd command
	 */
	public void setDraggedCommand(Command cmd) {
		mouseDraggedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets clicked command.
	 * @param cmd command
	 */
	public void setClickedCommand(Command cmd) {
		mouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
	}

	/**
	 * Returns clicked command.
	 * @return clicked command
	 */
	public Command getClickedCommand() {
		return mouseClickedCmd;
	}

	/**
	 * Sets right clicked command.
	 * @param cmd command
	 */
	public void setRightClickedCommand(Command cmd) {
		rigthMouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets whell clicked command.
	 * @param cmd command
	 */
	public void setWheelClickedCommand(Command cmd) {
		wheelMouseClickedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets entered command.
	 * @param cmd command
	 */
	public void setEnteredCommand(Command cmd) {
		mouseEnteredCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets exited command.
	 * @param cmd command
	 */
	public void setExitedCommand(Command cmd) {
		mouseExitedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets pressed command.
	 * @param cmd command
	 */
	public void setPressedCommand(Command cmd) {
		mousePressedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets whell mouse pressed command.
	 * @param cmd command
	 */
	public void setWheelMousePressedCommand(Command cmd) {
		wheelMousePressedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Sets released command.
	 * @param cmd command
	 */
	public void setReleasedCommand(Command cmd) {
		mouseReleasedCmd = cmd;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Removes all commands.
	 */
	public void removeAllCommands() {
		mouseMovedCmd = null;
		mouseDraggedCmd = null;
		mouseRightDraggedCmd = null;
		mouseRightReleasedCmd = null;
		rigthMousePressedCmd = null;
		rigthMouseClickedCmd = null;
		mouseClickedCmd = null;
		mouseEnteredCmd = null;
		mouseExitedCmd = null;
		mousePressedCmd = null;
		mouseReleasedCmd = null;
		setRepainting(false);
		setShape(null);
		this.repaint();
	}

	/**
	 * Returns mouse released command.
	 * @return mouse released command
	 */
	public Command getMouseReleasedCmd() {
		return mouseReleasedCmd;
	}

	/**
	 * sets mouse released command.
	 * @param mouseReleasedCmd command
	 */
	public void setMouseReleasedCmd(Command mouseReleasedCmd) {
		this.mouseReleasedCmd = mouseReleasedCmd;
	}

	/**
	 * Return mouse dragged command.
	 * @return mouse dragged command
	 */
	public Command getMouseDraggedCmd() {
		return mouseDraggedCmd;
	}

	/**
	 * Sets mouse dragged command.
	 * @param mouseDraggedCmd command
	 */
	public void setMouseDraggedCmd(Command mouseDraggedCmd) {
		this.mouseDraggedCmd = mouseDraggedCmd;
	}

	/**
	 * Sets cursor.
	 */
	public void setCursor() {
		this.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
	}

	/**
	 * Sets user cursor.
	 * @param userCursor The integer that represents a user cursor
	 */
	public void setUserCursor(Cursor userCursor) {
		this.setCursor(userCursor);
	}

	/** {@inheritDoc} */
	@Override
	public void recompose() {
		try {
			view.getControllerJOGL().compose();
		} catch (NullPointerException e) {
			System.out.println("Null Controller");
		}
		this.display();
	}

	/**
	 * Gets the mouse coords, transform and sets the message field on Interface (The parent) status
	 * bar according to that.
	 * @param e The mouse event.
	 */
	public void mouseMoved(MouseEvent e) {
		if (mouseMovedCmd != null) {
			mouseMovedCmd.execute();
		}
		this.setViewPoint(new Point(e.getX(), e.getY()));
		// Point p = new Point(e.getX(), e.getY());
		// System.out.println("X: " + getWorldPoint(p).getX() + " Y: " +
		// getWorldPoint(p).getY());
		// getWorldPoint();

		NumberFormat nf = NumberFormat.getNumberInstance();
		nf.setMinimumFractionDigits((this.view.getViewStateJOGL()).getPrecision());
		nf.setMaximumFractionDigits((this.view.getViewStateJOGL()).getPrecision());
		this.repaint();
	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseDragged(MouseEvent e) {
		Point p = new Point(e.getX(), e.getY());
		@SuppressWarnings("unused")
		double xw = 0;
		@SuppressWarnings("unused")
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}

		if (mouseDraggedCmd != null) {
			dCX = e.getX();
			dCY = e.getY();
			mouseDraggedCmd.execute();
		}

		drag(e.getPoint());

		// System.out.println("X: " + getWorldPoint(p).getX() + " Y: " + getWorldPoint(p).getY());
	}

	

	/**
	 * @return the world point.
	 */
	public IPoint3d getWorldPoint() {
		Point p = this.getViewPoint();
		double xw = 0;
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}
		return new IPoint3d(xw, yw);
	}

	/**
	 * @param p the view point.
	 * @return the world point.
	 */
	public IPoint3d getWorldPoint(Point p) {
		 double xw = 0;
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}

//		 int x = p.x;
//		 int y = p.y;
//		//	      
//		//		   
//		// // gl.glClear(GL.GL_COLOR_BUFFER_BIT);
//		//
//		 int viewport[] = this.viewport;
//		 double mvmatrix[] = this.mvmatrix;
//		 double projmatrix[] = this.projmatrix;
//		// int realy = 0;// GL y coord pos
//		 double wcoord[] = new double[4];// wx, wy, wz;// returned xyz coords
//		//	    
//		//	    
//		//		
//		// gl.glGetIntegerv(GL.GL_VIEWPORT, viewport, 0);
//		// gl.glGetDoublev(GL.GL_MODELVIEW_MATRIX, mvmatrix, 0);
//		// gl.glGetDoublev(GL.GL_PROJECTION_MATRIX, projmatrix, 0);
//		 /* note viewport[3] is height of window in pixels */
//		 realy = viewport[3] - (int) y - 1;
//		 System.out.println("Coordinates at cursor are (" + x + ", " + realy);
//		 glu.gluUnProject((double) x, (double) realy, 0.0, mvmatrix, 0, projmatrix, 0, viewport,
//		 0, wcoord, 0);
//		 System.out.println("World coords at z=0.0 are ( "+ wcoord[0] + ", " + wcoord[1] + ", " +
//		 wcoord[2]+ ")");
//		 glu.gluUnProject((double) x, (double) realy, 1.0, mvmatrix, 0, projmatrix, 0, viewport,
//		 0, wcoord, 0);
//		 System.out.println("World coords at z=1.0 are ("+ wcoord[0] + ", " + wcoord[1] + ", " +
//		 wcoord[2]+ ")");
		//
		//		
		// return new IPoint3d(wcoord[0],wcoord[1],wcoord[2]);
		return new IPoint3d(xw, yw);
	}

	/**
	 * @param pw the world point.
	 * @return the view point.
	 */
	public Point getViewPoint(IPoint3d pw) {
		int xv = 0;
		int yv = 0;

		double xmn = 0.0;
		double xmx = 0.0;
		double ymn = 0.0;
		double ymx = 0.0;

		if (this.getBounds().width <= this.getBounds().height) {
			xmn = this.xMin;
			xmx = this.xMax;
			ymn = this.yMin * this.getBounds().height / this.getBounds().width;
			ymx = this.yMax * this.getBounds().height / this.getBounds().width;
		} else {
			xmn = this.xMin * this.getBounds().width / this.getBounds().height;
			xmx = this.xMax * this.getBounds().width / this.getBounds().height;
			ymn = this.yMin;
			ymx = this.yMax;
		}

		xv = (int) ((pw.getX() - xmn) * ((this.getBounds().getMaxX() - this.getBounds().getMinX()) / (xmx - xmn)) + (this.getBounds().getMinX()));
		yv = -((int) ((pw.getY() - ymn) * ((this.getBounds().getMaxY() - this.getBounds().getMinY()) / (ymx - ymn)) + (this.getBounds().getMinY())) - this.getBounds().height);

		return new Point(xv, yv);
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseClicked(MouseEvent e) {
		if ((e.getModifiers() & Event.META_MASK) != 0) {
			if (rigthMouseClickedCmd != null) {
				rigthMouseClickedCmd.execute();

				// isto deve ficar no comando

			}
		} else {
			if (mouseClickedCmd != null) {
				mouseClickedCmd.execute();
			}
		}

		reset();

	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseEntered(MouseEvent e) {
		if (mouseEnteredCmd != null) {
			mouseEnteredCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseExited(MouseEvent e) {
		if (mouseExitedCmd != null) {
			mouseExitedCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mousePressed(MouseEvent e) {
		pCX = e.getX();
		pCY = e.getY();
		if (mousePressedCmd != null) {
			mousePressedCmd.execute();

		}
		// getWorldPoint(e.getPoint());
		startDrag(e.getPoint());

		mouse = e;
		this.display();

	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseReleased(MouseEvent e) {
		rCX = e.getX();
		rCY = e.getY();
		if (mouseReleasedCmd != null) {
			mouseReleasedCmd.execute();
		}
	}

	/**
	 * Returns dcx.
	 * @return dcx
	 */
	public int getDCX() {
		return dCX;
	}

	/**
	 * Returns dcy.
	 * @return dcy
	 */
	public int getDCY() {
		return dCY;
	}

	/**
	 * Returns pcx.
	 * @return pcx
	 */
	public int getPCX() {
		return pCX;
	}

	/**
	 * Returns pcy.
	 * @return pcy
	 */
	public int getPCY() {
		return pCY;
	}

	/**
	 * Returns rcx.
	 * @return rcx
	 */
	public int getRCX() {
		return rCX;
	}

	/**
	 * Returns rcy.
	 * @return rcy
	 */
	public int getRCY() {
		return rCY;
	}

	/**
	 * Returns if is repainting.
	 * @return if is repainting
	 */
	public boolean isRepainting() {
		return repainting;
	}

	/**
	 * Sets repainting.
	 * @param on repainting
	 */
	public void setRepainting(boolean on) {
		repainting = on;
	}

	/**
	 * Sets shape.
	 * @param s shape
	 */
	public void setShape(IPoint3d[] s) {
		shp = s;
	}

	/**
	 * Returns shape.
	 * @return shape
	 */
	public IPoint3d[] getShape() {
		return shp;
	}

	/**
	 * @return the mouseMovedCmd
	 */
	public Command getMouseMovedCmd() {
		return mouseMovedCmd;
	}

	/**
	 * @param mouseMovedCmd the mouseMovedCmd to set
	 */
	public void setMouseMovedCmd(Command mouseMovedCmd) {
		this.mouseMovedCmd = mouseMovedCmd;
	}

	/**
	 * @return the mouseWheelDraggedCmd
	 */
	public Command getMouseWheelDraggedCmd() {
		return mouseWheelDraggedCmd;
	}

	/**
	 * @param mouseWheelDraggedCmd the mouseWheelDraggedCmd to set
	 */
	public void setMouseWheelDraggedCmd(Command mouseWheelDraggedCmd) {
		this.mouseWheelDraggedCmd = mouseWheelDraggedCmd;
	}

	/**
	 * Return whell rotation.
	 * @return whell rotation
	 */
	public int getWheelRotation() {
		return wheelRotantion;
	}

	/**
	 * @return the mouseRightDraggedCmd
	 */
	public Command getMouseRightDraggedCmd() {
		return mouseRightDraggedCmd;
	}

	/**
	 * @param mouseRightDraggedCmd the mouseRightDraggedCmd to set
	 */
	public void setMouseRightDraggedCmd(Command mouseRightDraggedCmd) {
		this.mouseRightDraggedCmd = mouseRightDraggedCmd;
	}

	/**
	 * @return the mouseClickedCmd
	 */
	public Command getMouseClickedCmd() {
		return mouseClickedCmd;
	}

	/**
	 * @param mouseClickedCmd the mouseClickedCmd to set
	 */
	public void setMouseClickedCmd(Command mouseClickedCmd) {
		this.mouseClickedCmd = mouseClickedCmd;
	}

	/**
	 * @return the wheelMouseClickedCmd
	 */
	public Command getWheelMouseClickedCmd() {
		return wheelMouseClickedCmd;
	}

	/**
	 * @param wheelMouseClickedCmd the wheelMouseClickedCmd to set
	 */
	public void setWheelMouseClickedCmd(Command wheelMouseClickedCmd) {
		this.wheelMouseClickedCmd = wheelMouseClickedCmd;
	}

	/**
	 * @return the rigthMouseClickedCmd
	 */
	public Command getRigthMouseClickedCmd() {
		return rigthMouseClickedCmd;
	}

	/**
	 * @param rigthMouseClickedCmd the rigthMouseClickedCmd to set
	 */
	public void setRigthMouseClickedCmd(Command rigthMouseClickedCmd) {
		this.rigthMouseClickedCmd = rigthMouseClickedCmd;
	}

	/**
	 * @return the mouseEnteredCmd
	 */
	public Command getMouseEnteredCmd() {
		return mouseEnteredCmd;
	}

	/**
	 * @param mouseEnteredCmd the mouseEnteredCmd to set
	 */
	public void setMouseEnteredCmd(Command mouseEnteredCmd) {
		this.mouseEnteredCmd = mouseEnteredCmd;
	}

	/**
	 * @return the mouseExitedCmd
	 */
	public Command getMouseExitedCmd() {
		return mouseExitedCmd;
	}

	/**
	 * @param mouseExitedCmd the mouseExitedCmd to set
	 */
	public void setMouseExitedCmd(Command mouseExitedCmd) {
		this.mouseExitedCmd = mouseExitedCmd;
	}

	/**
	 * @return the mousePressedCmd
	 */
	public Command getMousePressedCmd() {
		return mousePressedCmd;
	}

	/**
	 * @param mousePressedCmd the mousePressedCmd to set
	 */
	public void setMousePressedCmd(Command mousePressedCmd) {
		this.mousePressedCmd = mousePressedCmd;
	}

	/**
	 * @return the wheelMousePressedCmd
	 */
	public Command getWheelMousePressedCmd() {
		return wheelMousePressedCmd;
	}

	/**
	 * @param wheelMousePressedCmd the wheelMousePressedCmd to set
	 */
	public void setWheelMousePressedCmd(Command wheelMousePressedCmd) {
		this.wheelMousePressedCmd = wheelMousePressedCmd;
	}

	/**
	 * @return the rigthMousePressedCmd
	 */
	public Command getRigthMousePressedCmd() {
		return rigthMousePressedCmd;
	}

	/**
	 * @param rigthMousePressedCmd the rigthMousePressedCmd to set
	 */
	public void setRigthMousePressedCmd(Command rigthMousePressedCmd) {
		this.rigthMousePressedCmd = rigthMousePressedCmd;
	}

	/**
	 * @return the mouseWheelReleasedCmd
	 */
	public Command getMouseWheelReleasedCmd() {
		return mouseWheelReleasedCmd;
	}

	/**
	 * @param mouseWheelReleasedCmd the mouseWheelReleasedCmd to set
	 */
	public void setMouseWheelReleasedCmd(Command mouseWheelReleasedCmd) {
		this.mouseWheelReleasedCmd = mouseWheelReleasedCmd;
	}

	/**
	 * @return the mouseRightReleasedCmd
	 */
	public Command getMouseRightReleasedCmd() {
		return mouseRightReleasedCmd;
	}

	/**
	 * @param mouseRightReleasedCmd the mouseRightReleasedCmd to set
	 */
	public void setMouseRightReleasedCmd(Command mouseRightReleasedCmd) {
		this.mouseRightReleasedCmd = mouseRightReleasedCmd;
	}

	/**
	 * @return the mouseWheelMovedCmd
	 */
	public Command getMouseWheelMovedCmd() {
		return mouseWheelMovedCmd;
	}

	/**
	 * @param mouseWheelMovedCmd the mouseWheelMovedCmd to set
	 */
	public void setMouseWheelMovedCmd(Command mouseWheelMovedCmd) {
		this.mouseWheelMovedCmd = mouseWheelMovedCmd;
	}

	/**
	 * @return the limits.
	 */
	public double[] getLimits() {
		double[] limits = new double[6];
		limits[0] = oX;
		limits[1] = oY;
		limits[2] = oZ;
		limits[3] = xDim;
		limits[4] = yDim;
		limits[5] = zDim;
		return limits;
	}

	/**
	 * @param oX x origin.
	 * @param oY y origin.
	 * @param oZ z origin.
	 * @param xDim x dimension.
	 * @param yDim y dimension.
	 * @param zDim z dimension.
	 */
	public void setLimits(double oX, double oY, double oZ, double xDim, double yDim, double zDim) {
		this.oX = oX;
		this.oY = oY;
		this.oZ = oZ;
		this.xDim = xDim;
		this.yDim = yDim;
		this.zDim = zDim;

		xMin = oX - xDim / 2.0;
		xMax = oX + xDim / 2.0;
		yMin = oY - yDim / 2.0;
		yMax = oY + yDim / 2.0;
		zMin = oZ - zDim / 2.0;
		zMax = oZ + zDim / 2.0;
	}

	/**
	 * @param limits the limits origin and dimensions.
	 */
	public void setLimits(double[] limits) {
		this.oX = limits[0];
		this.oY = limits[1];
		this.oZ = limits[2];
		this.xDim = limits[3];
		this.yDim = limits[4];
		this.zDim = limits[5];

		xMin = oX - xDim / 2.0;
		xMax = oX + xDim / 2.0;
		yMin = oY - yDim / 2.0;
		yMax = oY + yDim / 2.0;
		zMin = oZ - zDim / 2.0;
		zMax = oZ + zDim / 2.0;
	}

	/**
	 * @param xDim x limits.
	 * @param yDim y limits
	 * @param zDim z limits
	 */
	public void setLimits(double xDim, double yDim, double zDim) {
		this.xDim = xDim;
		this.yDim = yDim;
		this.zDim = zDim;
		if (xDim / 2 > yDim / 2) {
			xMin = -xDim / 2;
			xMax = xDim / 2;
			yMin = -xDim / 2;
			yMax = xDim / 2;
			zMin = -zDim / 2;
			zMax = zDim / 2;
			setZoom(new Rectangle2D.Double(xMin, yMin, xDim, xDim));
		} else {
			xMin = -yDim / 2;
			xMax = yDim / 2;
			yMin = -yDim / 2;
			yMax = yDim / 2;
			zMin = -zDim / 2;
			zMax = zDim / 2;
			setZoom(new Rectangle2D.Double(xMin, yMin, yDim, yDim));
		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		
		
//		int[] viewport = new int[4];
//		double[] mvmatrix = new double[16];
//		double[] projmatrix = new double[16];
//		int realy = 0; // GL y coord pos
//		double[] wcoord = new double[4]; // wx, wy, wz; // returned xyz coords
//		if (mouse != null) {
//			int x = mouse.getX(), y = mouse.getY();
//			switch (mouse.getButton()) {
//			case MouseEvent.BUTTON1:
//				gl.glGetIntegerv(GL.GL_VIEWPORT, viewport, 0);
//				gl.glGetDoublev(GL.GL_MODELVIEW_MATRIX, mvmatrix, 0);
//				gl.glGetDoublev(GL.GL_PROJECTION_MATRIX, projmatrix, 0);
//				/* note viewport[3] is height of window in pixels */
//				realy = viewport[3] - (int) y - 1;
//				 System.out.println("Coordinates at cursor are (" + x + ", " + realy);
//				glu.gluUnProject((double) x, (double) realy, 0.0, mvmatrix, 0, projmatrix, 0, viewport, 0, wcoord, 0);
//				 System.out.println("World coords at z=0.0 are ( " + wcoord[0] + ", " + wcoord[1]
//				 + ", " + wcoord[2]+ ")");
//				glu.gluUnProject((double) x, (double) realy, 1.0, mvmatrix, 0, projmatrix, 0, viewport, 0, wcoord, 0);
//				 System.out.println("World coords at z=1.0 are (" + wcoord[0] + ", " + wcoord[1] +
//				 ", " + wcoord[2] + ")");
//				 mouse = null;
//				break;
//			case MouseEvent.BUTTON2:
//				break;
//			default:
//				break;
//			}
//		}
//
//		gl.glFlush();

		if (shp != null) {
			gl.glBegin(GL.GL_LINE_LOOP);
			for (int i = 0; i < shp.length; i++) {
				gl.glVertex3d(shp[i].getX(), shp[i].getY(), 0.0);
			}
			gl.glEnd();
		}
		
		this.view.getControllerJOGL().display(dr);
		
		gl.glFlush();

	}

	/** {@inheritDoc} */
	public void displayChanged(GLAutoDrawable drawable, boolean arg1, boolean arg2) {

	}

	/** {@inheritDoc} */
	public void init(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();

		//init the shade aspect, shade style, and zbuffer (depht test).
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);
		gl.glShadeModel(GL.GL_SMOOTH);
		// gl.glShadeModel(GL.GL_FLAT);
		gl.glHint(GL.GL_PERSPECTIVE_CORRECTION_HINT, GL.GL_NICEST);
		gl.glClearDepth(zDim);

		//quadratic: tool for modeling 3d objects.
		quadratic = glu.gluNewQuadric();
		glu.gluQuadricNormals(quadratic, GLU.GLU_SMOOTH);
		glu.gluQuadricTexture(quadratic, true);

		//if lighting is on this parameters must be set.
		if (this.view.getViewStateJOGL().isLighting()) {
			float[] ambient = { 0.65f, 0.65f, 0.65f, 0f };
			float[] diffuse = { 1f, 1f, 1f, 0f };
			float[] lightpos = { -1, 1, 1, 0 };

			gl.glEnable(GL.GL_LIGHTING);
			gl.glLightModeli(GL.GL_LIGHT_MODEL_TWO_SIDE, 1);
			gl.glLightfv(GL.GL_LIGHT0, GL.GL_AMBIENT, ambient, 0);
			gl.glLightfv(GL.GL_LIGHT0, GL.GL_DIFFUSE, diffuse, 0);
			gl.glLightfv(GL.GL_LIGHT0, GL.GL_POSITION, lightpos, 0);
			gl.glEnable(GL.GL_LIGHT0);

			gl.glEnable(GL.GL_COLOR_MATERIAL);
			gl.glColorMaterial(GL.GL_FRONT_AND_BACK, GL.GL_AMBIENT_AND_DIFFUSE);
		}

		//sets the background color
		Color bg = this.view.getViewStateJOGL().getBgcolor();
		float[] bcf = new float[3];
		bg.getRGBColorComponents(bcf);
		gl.glClearColor(bcf[0], bcf[1], bcf[2], 0.5f);

		//init the matrices of viewport (view), modelView (world), projection model.
		gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);
		gl.glMatrixMode(GL.GL_PROJECTION);
		gl.glLoadIdentity();
		gl.glMatrixMode(GL.GL_MODELVIEW);
		gl.glLoadIdentity();

		//set the perspective or ortho projections.
		if (this.view.getViewStateJOGL().isPerspectiveOn()) {
			int width = this.getBounds().width;
			int height = this.getBounds().height;
			glu.gluPerspective(45.0f, (float) (width) / (float) (height), 1, 100);
			glu.gluLookAt(0, 0, this.zDim / 4, 0, 0, 0, 0, 1, 0);
		} else {
			if (this.getBounds().width <= this.getBounds().height) {
				double xmn = this.xMin;
				double xmx = this.xMax;
				double ymn = this.yMin * this.getBounds().height / this.getBounds().width;
				double ymx = this.yMax * this.getBounds().height / this.getBounds().width;
				double zmn = this.zMin;
				double zmx = this.zMax;
				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
			} else {
				double xmn = this.xMin * this.getBounds().width / this.getBounds().height;
				double xmx = this.xMax * this.getBounds().width / this.getBounds().height;
				double ymn = this.yMin;
				double ymx = this.yMax;
				double zmn = this.zMin;
				double zmx = this.zMax;
				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
			}
		}

		//Rotations: Start Of User Initialization
		lastRot.setIdentity(); // Reset Rotation
		thisRot.setIdentity(); // Reset Rotation
		thisRot.get(matrix);
	}

	/** {@inheritDoc} */
	public void reshape(GLAutoDrawable dr, int arg1, int arg2, int arg3, int arg4) {
		GL gl = dr.getGL();

		int width = this.getBounds().width;
		int height = this.getBounds().height;

		Color bg = this.view.getViewStateJOGL().getBgcolor();
		float[] bcf = new float[3];
		bg.getRGBColorComponents(bcf);
		gl.glClearColor(bcf[0], bcf[1], bcf[2], 0.5f);

		gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);

		gl.glMatrixMode(GL.GL_PROJECTION);
		gl.glLoadIdentity();

		gl.glMatrixMode(GL.GL_MODELVIEW);
		gl.glLoadIdentity();

		if (this.view.getViewStateJOGL().isPerspectiveOn()) {
			width = this.getBounds().width;
			height = this.getBounds().height;
			glu.gluPerspective(45.0f, (float) (width) / (float) (height), 1, 100);
			glu.gluLookAt(0, 0, this.zDim / 4, 0, 0, 0, 0, 1, 0);
		} else {
			if (this.getBounds().width <= this.getBounds().height) {
				double xmn = this.xMin;
				double xmx = this.xMax;
				double ymn = this.yMin * this.getBounds().height / this.getBounds().width;
				double ymx = this.yMax * this.getBounds().height / this.getBounds().width;
				double zmn = this.zMin;
				double zmx = this.zMax;
				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
			} else {
				double xmn = this.xMin * this.getBounds().width / this.getBounds().height;
				double xmx = this.xMax * this.getBounds().width / this.getBounds().height;
				double ymn = this.yMin;
				double ymx = this.yMax;
				double zmn = this.zMin;
				double zmx = this.zMax;
				gl.glOrtho(xmn, xmx, ymn, ymx, zmn, zmx);
			}
		}

		// Start Of User Initialization
		lastRot.setIdentity(); // Reset Rotation
		thisRot.setIdentity(); // Reset Rotation
		thisRot.get(matrix);

		arcBall.setBounds((float) width, (float) height);

		try {
			view.getControllerJOGL().compose();
			// this.display();
		} catch (NullPointerException e) {
			System.out.println("Null Controller");
		}
	}
	
	// start of rotation methods
	
	/**
	 * @return the current rotation matrix.
	 */
	public Matrix4f getThisRot() {
		return thisRot;
	}

	/**
	 * @param thisRot sets the current rotation matrix.
	 */
	public void setThisRot(Matrix4f thisRot) {
		this.thisRot = thisRot;
	}

	/**
	 * @return the fixed rotation matrix.
	 */
	public Object getMatrixLock() {
		return matrixLock;
	}

	/**
	 * @return the rotation matrix.
	 */
	public float[] getMatrix() {
		return matrix;
	}

	/**
	 * @param matrix set the rotation matrix.
	 */
	public void setMatrix(float[] matrix) {
		this.matrix = matrix;
	}

	/**
	 * Reset the rotation matrices.
	 */
	public void reset() {
		synchronized (matrixLock) {
			lastRot.setIdentity(); // Reset Rotation
			thisRot.setIdentity(); // Reset Rotation
		}
	}

	/**
	 * @param mousePt the starting point to drag.
	 */
	public void startDrag(Point mousePt) {
		synchronized (matrixLock) {
			lastRot.set(thisRot); // Set Last Static Rotation To Last Dynamic One
		}
		arcBall.click(mousePt); // Update Start Vector And Prepare For Dragging
	}

	/**
	 * @param mousePt the drag operation.
	 */
	public void drag(Point mousePt) {
		// Perform Motion Updates Here
		Quat4f thisQuat = new Quat4f();

		arcBall.drag(mousePt, thisQuat); // Update End Vector And Get Rotation As Quaternion
		synchronized (matrixLock) {
			thisRot.setRotation(thisQuat); // Convert Quaternion Into Matrix3fT
			thisRot.mul(thisRot, lastRot); // Accumulate Last Rotation Into This One
		}
	}

	// end of rotation methods
	
	/**
	 * Return the double.
	 * @return the yDim the double.
	 */
	public double getYDim() {
		return yDim;
	}

	/**
	 * Set the double to dim.
	 * @param dim the yDim to set
	 */
	public void setYDim(double dim) {
		yDim = dim;
	}

	/**
	 * Return the double.
	 * @return the zDim the double.
	 */
	public double getZDim() {
		return zDim;
	}

	/**
	 * Set the double to dim.
	 * @param dim the zDim to set
	 */
	public void setZDim(double dim) {
		zDim = dim;
	}

	/**
	 * Return the double.
	 * @return the xMin the double.
	 */
	public double getXMin() {
		return xMin;
	}

	/**
	 * Set the double to min.
	 * @param min the xMin to set
	 */
	public void setXMin(double min) {
		xMin = min;
	}

	/**
	 * Return the double.
	 * @return the xMax the double.
	 */
	public double getXMax() {
		return xMax;
	}

	/**
	 * Set the double to max.
	 * @param max the xMax to set
	 */
	public void setXMax(double max) {
		xMax = max;
	}

	/**
	 * Return the double.
	 * @return the yMin the double.
	 */
	public double getYMin() {
		return yMin;
	}

	/**
	 * Set the double to min.
	 * @param min the yMin to set
	 */
	public void setYMin(double min) {
		yMin = min;
	}

	/**
	 * Return the double.
	 * @return the yMax the double.
	 */
	public double getYMax() {
		return yMax;
	}

	/**
	 * Set the double to max.
	 * @param max the yMax to set
	 */
	public void setYMax(double max) {
		yMax = max;
	}

	/**
	 * Return the double.
	 * @return the zMin the double.
	 */
	public double getZMin() {
		return zMin;
	}

	/**
	 * Set the double to min.
	 * @param min the zMin to set
	 */
	public void setZMin(double min) {
		zMin = min;
	}

	/**
	 * Return the double.
	 * @return the zMax the double.
	 */
	public double getZMax() {
		return zMax;
	}

	/**
	 * Set the double to max.
	 * @param max the zMax to set
	 */
	public void setZMax(double max) {
		zMax = max;
	}

	/**
	 * Return the MouseEvent.
	 * @return the mouse the MouseEvent.
	 */
	public MouseEvent getMouse() {
		return mouse;
	}

	/**
	 * Set the MouseEvent to mouse.
	 * @param mouse the mouse to set
	 */
	public void setMouse(MouseEvent mouse) {
		this.mouse = mouse;
	}

} // End of the Class

