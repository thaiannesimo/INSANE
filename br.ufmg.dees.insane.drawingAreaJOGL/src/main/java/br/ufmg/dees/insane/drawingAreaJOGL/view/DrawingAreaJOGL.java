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
import java.nio.FloatBuffer;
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
/**
 * @author Samuel Silva Penna
 * 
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

	// mouse events
	private MouseEvent eventMouseMoved;
	private MouseEvent eventMouseDragged;
	private MouseEvent eventMouseClicked;
	private MouseEvent eventMouseEntered;
	private MouseEvent eventMouseExited;
	private MouseEvent eventMousePressed;
	private MouseEvent eventMouseReleased;

	// mouse wheel rotation (1 for Down or -1 for UP)
	private int wheelRotantion;

	// DrawingArea Default shape.
	private IPoint3d[] shp;
	private IPoint3d[] box;

	// mouse cursor dragged coords
	private int dCX;
	private int dCY;
	// mouse cursor pressed coords
	private int pCX;
	private int pCY;
	// mouse cursor released coords
	private int rCX;
	private int rCY;

	// world point
	private double wpX = 0.0;
	private double wpY = 0.0;
	private double wpZ = 0.0;
	private double[] wcoord = new double[4]; // wx, wy, wz; // returned xyz coords

	// view point
	private double vpX = 0;
	private double vpY = 0;
	private double vpZ = 0;
	private double[] vcoord = new double[4];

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

	// World max and min grid ;
	private double xGridMin = -10.0;
	private double xGridMax = 10.0;
	private double yGridMin = -10.0;
	private double yGridMax = 10.0;
	private double zGridMin = -10.0;
	private double zGridMax = 10.0;
	private double gridIncX = 5;
	private double gridIncY = 5;
	private double gridIncZ = 5;

	// Variables to control the real state of jogl machine.
	private boolean repainting = false;

	// JOGL objects
	private GLU glu = new GLU();
	private GLUquadric quadratic;
	private GL gl;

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
		eventMouseMoved = e;
		if (mouseMovedCmd != null) {
			mouseMovedCmd.execute();
		}
		// this.setViewPoint(new Point(e.getX(), e.getY()));

		getWorldPoint();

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
		eventMouseDragged = e;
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

	}

	/**
	 * Compute a standard unity of world in view space.
	 * @param pw world point.
	 * @return view point.
	 */
	public Point getViewUnity(IPoint3d pw) {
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
	 * Compute a standard unity of view in world space.
	 * @param p view point.
	 * @return world point.
	 */
	public IPoint3d getWorldUnity(Point p) {
		double xw = 0;
		double yw = 0;
		if (this.getBounds().width <= this.getBounds().height) {
			xw = (p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin);
			yw = -(this.getBounds().getHeight() / this.getBounds().getWidth()) * ((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		} else {
			xw = (this.getBounds().getWidth() / this.getBounds().getHeight()) * ((p.x - this.getBounds().getMinX()) * ((this.xMax - this.xMin) / (this.getBounds().getMaxX() - this.getBounds().getMinX())) + (this.xMin));
			yw = -((p.y - this.getBounds().getMinY()) * ((this.yMax - this.yMin) / (this.getBounds().getMaxY() - this.getBounds().getMinY())) + (this.yMin));
		}
		return new IPoint3d(xw, yw, 0.0);
	}

	/**
	 * @return the world point.
	 */
	public IPoint3d getWorldPoint() {
		IPoint3d p = new IPoint3d(wcoord[0], wcoord[1], wcoord[2]);

		// if (isSnapOn()) {
		// IPoint3d po = snap(p);
		// }

		// System.out.println("Xpo: "+po.getX()+" Ypo: "+po.getY()+" Zpo: "+po.getZ());

		return p;
	}

	/**
	 * @return the world point.
	 */
	public Point getViewPoint() {
		Point p = new Point((int) vcoord[0], (int) vcoord[1]);
		// this.setViewPoint(p);
		return p;
	}

	/**
	 * @param p the view point.
	 * @return the world point.
	 */
	public IPoint3d getWorldPoint(Point p) {
		this.vpX = p.getX();
		this.vpY = p.getY();
		this.vpZ = 0;
		// this.setViewPoint(p);
		return new IPoint3d(wcoord[0], wcoord[1], wcoord[2]);
	}

	// NÃ£o deu certo ainda...
	// public IPoint3d getWorldPoint(Point p) {
	// this.pv = p;
	// wcoord2 = new double[4];
	// capturing(gl, glu);
	// IPoint3d p2 = new IPoint3d(wcoord2[0], wcoord2[1], wcoord2[2]);
	// System.out.println("getWorldPoint(pv) x: " + p2.getX() + "y: " + p2.getY());
	// return p2;
	// }

	/**
	 * @param pw the world point.
	 * @return the view point.
	 */
	public Point getViewPoint(IPoint3d pw) {
		this.wpX = pw.getX();
		this.wpY = pw.getY();
		this.wpZ = pw.getZ();
		return new Point((int) vcoord[0], (int) vcoord[1]);
	}

	// NÃ£o deu certo ainda...
	// public Point getViewPoint(IPoint3d pw) {
	// this.pw = pw;
	// vcoord2 = new double[4];
	// capturing(gl, glu);
	// Point p = new Point((int) vcoord2[0], (int) vcoord2[1]);
	// System.out.println("getViewPoint(pw) x: " + p.x + "y: " + p.y);
	// return p;
	// }

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseClicked(MouseEvent e) {
		Point p = getViewPoint();
		IPoint3d pw = getWorldPoint();
		System.out.println("wX: " + pw.getX() + " wY: " + pw.getY() + " wZ: " + pw.getZ());
		System.out.println("vX: " + p.getX() + " vY: " + p.getY());

		eventMouseClicked = e;
		if ((e.getModifiers() & Event.META_MASK) != 0) {
			if (rigthMouseClickedCmd != null) {
				rigthMouseClickedCmd.execute();
			}
		} else {
			if (mouseClickedCmd != null) {
				mouseClickedCmd.execute();
			}
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseEntered(MouseEvent e) {
		eventMouseEntered = e;
		if (mouseEnteredCmd != null) {
			mouseEnteredCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrited by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseExited(MouseEvent e) {
		eventMouseExited = e;
		if (mouseExitedCmd != null) {
			mouseExitedCmd.execute();
		}
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mousePressed(MouseEvent e) {
		eventMousePressed = e;
		pCX = e.getX();
		pCY = e.getY();
		if (mousePressedCmd != null) {
			mousePressedCmd.execute();
		}
		startDrag(e.getPoint());
	}

	/**
	 * A method necessary from implementation. It must be overwrote by subclasses.
	 * @param e The mouse event.
	 */
	public void mouseReleased(MouseEvent e) {
		eventMouseReleased = e;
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
	 * Sets shape.
	 * @param s shape
	 */
	public void setBox(IPoint3d[] s) {
		box = s;
	}

	/**
	 * Returns shape.
	 * @return shape
	 */
	public IPoint3d[] getBox() {
		return box;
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
		} else {
			xMin = -yDim / 2;
			xMax = yDim / 2;
			yMin = -yDim / 2;
			yMax = yDim / 2;
			zMin = -zDim / 2;
			zMax = zDim / 2;
		}
	}

	/**
	 * @param gl graphic library.
	 */
	private void drawGrid(GL gl) {
		if (isGridOn()) {
			gl.glColor4d(150, 150, 150, 0.5);

			int zCont = 0;
			for (double j = zGridMin; j <= zGridMax; j += gridIncZ) {
				int cont = 0;
				for (double i = yGridMin; i <= xGridMax; i += gridIncX) {
					gl.glBegin(GL.GL_LINES);
					gl.glVertex3d(xGridMin + (gridIncX * cont), yGridMin, zGridMin + (gridIncZ * zCont));
					gl.glVertex3d(xGridMin + (gridIncX * cont), yGridMax, zGridMin + (gridIncZ * zCont));
					gl.glEnd();
					cont++;
				}
				zCont++;
			}

			zCont = 0;
			for (double j = zGridMin; j <= zGridMax; j += gridIncZ) {
				int cont = 0;
				for (double i = xGridMin; i <= yGridMax; i += gridIncY) {
					gl.glBegin(GL.GL_LINES);
					gl.glVertex3d(xGridMin, yGridMin + (gridIncX * cont), zGridMin + (gridIncZ * zCont));
					gl.glVertex3d(xGridMax, yGridMin + (gridIncX * cont), zGridMin + (gridIncZ * zCont));
					gl.glEnd();
					cont++;
				}
				zCont++;
			}

			int xCont = 0;
			for (double j = xGridMin; j <= xGridMax; j += gridIncX) {
				int cont = 0;
				for (double i = xGridMin; i <= yGridMax; i += gridIncY) {
					gl.glBegin(GL.GL_LINES);
					gl.glVertex3d(xGridMin + (gridIncX * xCont), yGridMin + (gridIncX * cont), zGridMin);
					gl.glVertex3d(xGridMin + (gridIncX * xCont), yGridMin + (gridIncX * cont), zGridMax);
					gl.glEnd();
					cont++;
				}
				xCont++;
			}
		}
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		synchronized (matrixLock) {
			thisRot.get(matrix);
		}
		GL gl = dr.getGL();

		gl.glShadeModel(GL.GL_SMOOTH);

		// if lighting is on this parameters must be set.
		if (this.view.getViewStateJOGL().isLighting()) {
			float[] ambient = { 0.0f, 0.0f, 0.0f, 0.0f };
			float[] diffuse = { 0.0f, 0.0f, 0.0f, 0f };
			float[] lightpos = { 0, 0, -10, 0.0f };

			gl.glEnable(GL.GL_LIGHTING);
			gl.glEnable(GL.GL_LIGHT0);
			gl.glLightModeli(GL.GL_LIGHT_MODEL_LOCAL_VIEWER, 0);
			gl.glLightfv(GL.GL_LIGHT0, GL.GL_AMBIENT, ambient, 0);
			gl.glLightfv(GL.GL_LIGHT0, GL.GL_DIFFUSE, diffuse, 0);

			gl.glLightfv(GL.GL_LIGHT0, GL.GL_POSITION, lightpos, 0);

			// Brilho do material
			float[] especularidade = { 1.0f, 1.0f, 1.0f, 1.0f };
			int especMaterial = 60;

			// Define a reflectância do material
			gl.glMaterialfv(GL.GL_FRONT, GL.GL_SPECULAR, especularidade, 0);

			// Define a concentração do brilho
			gl.glMateriali(GL.GL_FRONT, GL.GL_SHININESS, especMaterial);

			gl.glEnable(GL.GL_COLOR_MATERIAL);
			gl.glColorMaterial(GL.GL_FRONT_AND_BACK, GL.GL_AMBIENT_AND_DIFFUSE);
		}

		this.view.getControllerJOGL().display(dr);

		gl.glPushMatrix();
		gl.glMultMatrixf(this.view.getDrawingAreaJOGL().getMatrix(), 0);

		drawGrid(gl);
		capturing(gl, glu);

		gl.glPointSize(5);
		gl.glBegin(GL.GL_POINTS);
		gl.glColor3d(255, 0, 0);
		IPoint3d po = this.getWorldPoint();
		gl.glVertex3d(po.getX(), po.getY(), po.getZ());
		gl.glEnd();

		gl.glPopMatrix();

		if (this.getBox() != null) {
			gl.glBegin(GL.GL_LINE_LOOP);
			for (int i = 0; i < this.getBox().length; i++) {
				gl.glColor3d(155, 155, 155);
				gl.glVertex3d(this.getBox()[i].getX(), this.getBox()[i].getY(), 0.0);
			}
			gl.glEnd();
			this.setBox(null);
		}

		if (this.getShape() != null) {
			gl.glBegin(GL.GL_LINES);
			for (int i = 0; i < this.getShape().length; i++) {
				gl.glColor3d(155, 155, 155);
				gl.glVertex3d(this.getShape()[i].getX(), this.getShape()[i].getY(), 0.0);
			}
			gl.glEnd();
			this.setShape(null);
		}

		gl.glFlush();
	}

	/**
	 * Capturing view and world coords.
	 * @param gl the current gl.
	 * @param glu the current glu.
	 */
	private void capturing(GL gl, GLU glu) {
		MouseEvent e;
		if (eventMouseMoved != null) {
			e = eventMouseMoved;
		} else if (eventMouseDragged != null) {
			e = eventMouseDragged;
		} else if (eventMouseClicked != null) {
			e = eventMouseClicked;
		} else if (eventMouseEntered != null) {
			e = eventMouseEntered;
		} else if (eventMouseExited != null) {
			e = eventMouseExited;
		} else if (eventMousePressed != null) {
			e = eventMousePressed;
		} else if (eventMouseReleased != null) {
			e = eventMouseReleased;
		} else {
			e = eventMouseClicked;
		}

		int[] viewport = new int[4];
		double[] mvmatrix = new double[16];
		double[] projmatrix = new double[16];

		int realY = 0; // GL y coord pos
		wcoord = new double[4]; // wx, wy, wz; // returned xyz coords
		vcoord = new double[4];
		int x = e.getX();
		int y = e.getY();

		gl.glGetIntegerv(GL.GL_VIEWPORT, viewport, 0);
		gl.glGetDoublev(GL.GL_MODELVIEW_MATRIX, mvmatrix, 0);
		gl.glGetDoublev(GL.GL_PROJECTION_MATRIX, projmatrix, 0);

		realY = viewport[3] - (int) y - 1;

		int winX = x;
		int winY = realY;

		gl.glReadBuffer(GL.GL_FRONT);
		FloatBuffer buffer = FloatBuffer.allocate(27);
		gl.glReadPixels(winX, winY, 3, 3, GL.GL_DEPTH_COMPONENT, GL.GL_FLOAT, buffer);
		float[] pixels = new float[3];
		pixels = buffer.array();
		// System.out.println(pixels[0] + " " + pixels[1] + " " + pixels[2]);

		glu.gluUnProject((double) x, (double) realY, pixels[0], mvmatrix, 0, projmatrix, 0, viewport, 0, wcoord, 0);
		glu.gluProject(wcoord[0], wcoord[1], wcoord[2], mvmatrix, 0, projmatrix, 0, viewport, 0, vcoord, 0);

	}

	/** {@inheritDoc} */
	public void displayChanged(GLAutoDrawable drawable, boolean arg1, boolean arg2) {
		init(drawable);
	}

	/** {@inheritDoc} */
	public void init(GLAutoDrawable drawable) {
		gl = drawable.getGL();

		// init the shade aspect, shade style, and zbuffer (depht test).
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);
		// gl.glShadeModel(GL.GL_SMOOTH);
		gl.glShadeModel(GL.GL_FLAT);
		gl.glHint(GL.GL_PERSPECTIVE_CORRECTION_HINT, GL.GL_NICEST);
		gl.glClearDepth(zDim);

		// quadratic: tool for modeling 3d objects.
		quadratic = glu.gluNewQuadric();
		glu.gluQuadricNormals(quadratic, GLU.GLU_SMOOTH);
		glu.gluQuadricTexture(quadratic, true);

		// if lighting is on this parameters must be set.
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

		// sets the background color
		Color bg = this.view.getViewStateJOGL().getBgcolor();
		float[] bcf = new float[3];
		bg.getRGBColorComponents(bcf);
		gl.glClearColor(bcf[0], bcf[1], bcf[2], 0.5f);

		// init the matrices of viewport (view), modelView (world), projection model.
		gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);
		gl.glMatrixMode(GL.GL_PROJECTION);
		gl.glLoadIdentity();
		gl.glMatrixMode(GL.GL_MODELVIEW);
		gl.glLoadIdentity();

		// set the perspective or ortho projections.
		if (this.view.getViewStateJOGL().isPerspectiveOn()) {
			int width = this.getBounds().width;
			int height = this.getBounds().height;
			glu.gluPerspective(45.0f, (float) (width) / (float) (height), 1, 100);
			glu.gluLookAt(0, 0, this.zDim / 6, 0, 0, 0, 0, 1, 0);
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

		// Rotations: Start Of User Initialization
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

		if (this.view.getViewStateJOGL().isPerspectiveOn()) {
			width = this.getBounds().width;
			height = this.getBounds().height;
			glu.gluPerspective(45.0f, (float) (width) / (float) (height), 1, 100);
			glu.gluLookAt(0, 0, this.zDim / 6, 0, 0, 0, 0, 1, 0);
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

		gl.glMatrixMode(GL.GL_MODELVIEW);
		gl.glLoadIdentity();

		// Start Of User Initialization
		lastRot.setIdentity(); // Reset Rotation
		thisRot.setIdentity(); // Reset Rotation
		thisRot.get(matrix);

		arcBall.setBounds((float) width, (float) height);

		// gl.glPushMatrix();
		gl.glMultMatrixf(this.view.getDrawingAreaJOGL().getMatrix(), 0);
		// gl.glPopMatrix();

		try {
			view.getControllerJOGL().compose();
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
	 * @param wcoord world coords to set.
	 */
	public void setWcoord(double[] wcoord) {
		this.wpX = wcoord[0];
		this.wpY = wcoord[1];
		this.wpZ = wcoord[2];
	}

	/**
	 * @param vcoord view coords to set.
	 */
	public void setVcoord(int[] vcoord) {
		this.vpX = vcoord[0];
		this.vpY = vcoord[1];
		this.vpZ = vcoord[2];
	}

	/**
	 * @return the world coords.
	 */
	public double[] getWcoord() {
		double[] wcoord = new double[3];
		wcoord[0] = this.wpX;
		wcoord[1] = this.wpY;
		wcoord[2] = this.wpZ;
		return wcoord;
	}

	/**
	 * @return the view coords.
	 */
	public double[] getVcoord() {
		double[] vcoord = new double[3];
		vcoord[0] = this.vpX;
		vcoord[1] = this.vpY;
		vcoord[2] = this.vpZ;
		return vcoord;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMouseMoved the MouseEvent.
	 */
	public MouseEvent getEventMouseMoved() {
		return eventMouseMoved;
	}

	/**
	 * Set the MouseEvent to eventMouseMoved.
	 * @param eventMouseMoved the eventMouseMoved to set
	 */
	public void setEventMouseMoved(MouseEvent eventMouseMoved) {
		this.eventMouseMoved = eventMouseMoved;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMouseDragged the MouseEvent.
	 */
	public MouseEvent getEventMouseDragged() {
		return eventMouseDragged;
	}

	/**
	 * Set the MouseEvent to eventMouseDragged.
	 * @param eventMouseDragged the eventMouseDragged to set
	 */
	public void setEventMouseDragged(MouseEvent eventMouseDragged) {
		this.eventMouseDragged = eventMouseDragged;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMouseClicked the MouseEvent.
	 */
	public MouseEvent getEventMouseClicked() {
		return eventMouseClicked;
	}

	/**
	 * Set the MouseEvent to eventMouseClicked.
	 * @param eventMouseClicked the eventMouseClicked to set
	 */
	public void setEventMouseClicked(MouseEvent eventMouseClicked) {
		this.eventMouseClicked = eventMouseClicked;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMouseEntered the MouseEvent.
	 */
	public MouseEvent getEventMouseEntered() {
		return eventMouseEntered;
	}

	/**
	 * Set the MouseEvent to eventMouseEntered.
	 * @param eventMouseEntered the eventMouseEntered to set
	 */
	public void setEventMouseEntered(MouseEvent eventMouseEntered) {
		this.eventMouseEntered = eventMouseEntered;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMouseExited the MouseEvent.
	 */
	public MouseEvent getEventMouseExited() {
		return eventMouseExited;
	}

	/**
	 * Set the MouseEvent to eventMouseExited.
	 * @param eventMouseExited the eventMouseExited to set
	 */
	public void setEventMouseExited(MouseEvent eventMouseExited) {
		this.eventMouseExited = eventMouseExited;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMousePressed the MouseEvent.
	 */
	public MouseEvent getEventMousePressed() {
		return eventMousePressed;
	}

	/**
	 * Set the MouseEvent to eventMousePressed.
	 * @param eventMousePressed the eventMousePressed to set
	 */
	public void setEventMousePressed(MouseEvent eventMousePressed) {
		this.eventMousePressed = eventMousePressed;
	}

	/**
	 * Return the MouseEvent.
	 * @return the eventMouseReleased the MouseEvent.
	 */
	public MouseEvent getEventMouseReleased() {
		return eventMouseReleased;
	}

	/**
	 * Set the MouseEvent to eventMouseReleased.
	 * @param eventMouseReleased the eventMouseReleased to set
	 */
	public void setEventMouseReleased(MouseEvent eventMouseReleased) {
		this.eventMouseReleased = eventMouseReleased;
	}

} // End of the Class

