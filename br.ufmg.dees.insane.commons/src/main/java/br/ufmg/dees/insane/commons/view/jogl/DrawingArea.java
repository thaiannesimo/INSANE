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

package br.ufmg.dees.insane.commons.view.jogl;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.common.nio.Buffers;
import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.glu.GLUquadric;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.text.NumberFormat;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public class DrawingArea extends PrintableGridCanvas {

  private static final long serialVersionUID = 1L;

  private IView view;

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
  private IPoint3d[] zoomBox;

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
  private IPoint3d pW = new IPoint3d();
  private IPoint3d inputWPoint = new IPoint3d();
  private double[] wcoord = new double[4];
  private double[] zoomCoord = new double[4];

  private double[] pickCoord = new double[4];
  private boolean pick = false;
  // view point
  private Point pV = new Point();
  private Point inputVPoint = new Point();
  private double[] vcoord = new double[4];
  private double[] vcoord2 = new double[4];

  // JOGL objects
  private GLU glu = new GLU();
  private GLUquadric quadratic;
  private GL2 gl;

  // Rotations mapping.
  private ArcBall arcBall = new ArcBall((float) DrawingArea.WIDTH, (float) DrawingArea.HEIGHT);
  private final Object matrixLock = new Object();
  private Matrix4f lastRot = new Matrix4f();
  private Matrix4f thisRot = new Matrix4f();
  private float[] matrix = new float[16];
  private float[] translationMatrix = new float[16];

  /**
   * The constructor method.
   * 
   * @param v IView
   * @param caps capabilities
   */
  public DrawingArea(IView v, GLCapabilities caps) {
    super(caps, v);
    view = v;
  }

  /**
   * Sets wheel command.
   * 
   * @param cmd command
   */
  public void setWheelCommand(Command cmd) {
    mouseWheelMovedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets wheel moved command.
   * 
   * @param cmd command
   */
  public void setMovedCommand(Command cmd) {
    mouseMovedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets dragged command.
   * 
   * @param cmd command
   */
  public void setDraggedCommand(Command cmd) {
    mouseDraggedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets clicked command.
   * 
   * @param cmd command
   */
  public void setClickedCommand(Command cmd) {
    mouseClickedCmd = cmd;
    setShape(null);
  }

  /**
   * Returns clicked command.
   * 
   * @return clicked command
   */
  public Command getClickedCommand() {
    return mouseClickedCmd;
  }

  /**
   * Sets right clicked command.
   * 
   * @param cmd command
   */
  public void setRightClickedCommand(Command cmd) {
    rigthMouseClickedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets whell clicked command.
   * 
   * @param cmd command
   */
  public void setWheelClickedCommand(Command cmd) {
    wheelMouseClickedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets entered command.
   * 
   * @param cmd command
   */
  public void setEnteredCommand(Command cmd) {
    mouseEnteredCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets exited command.
   * 
   * @param cmd command
   */
  public void setExitedCommand(Command cmd) {
    mouseExitedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets pressed command.
   * 
   * @param cmd command
   */
  public void setPressedCommand(Command cmd) {
    mousePressedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets whell mouse pressed command.
   * 
   * @param cmd command
   */
  public void setWheelMousePressedCommand(Command cmd) {
    wheelMousePressedCmd = cmd;
    setShape(null);
    this.display();
  }

  /**
   * Sets released command.
   * 
   * @param cmd command
   */
  public void setReleasedCommand(Command cmd) {
    mouseReleasedCmd = cmd;
    setShape(null);
    this.display();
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
    setShape(null);
    setBox(null);
    setZoomBox(null);
  }

  /**
   * Returns mouse released command.
   * 
   * @return mouse released command
   */
  public Command getMouseReleasedCmd() {
    return mouseReleasedCmd;
  }

  /**
   * sets mouse released command.
   * 
   * @param mouseReleasedCmd command
   */
  public void setMouseReleasedCmd(Command mouseReleasedCmd) {
    this.mouseReleasedCmd = mouseReleasedCmd;
  }

  /**
   * Return mouse dragged command.
   * 
   * @return mouse dragged command
   */
  public Command getMouseDraggedCmd() {
    return mouseDraggedCmd;
  }

  /**
   * Sets mouse dragged command.
   * 
   * @param mouseDraggedCmd command
   */
  public void setMouseDraggedCmd(Command mouseDraggedCmd) {
    this.mouseDraggedCmd = mouseDraggedCmd;
  }

  /**
   * Sets cursor.
   */
  public void setCursor() {
    this.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
  }

  /**
   * Sets user cursor.
   * 
   * @param userCursor The integer that represents a user cursor
   * 
   */
  public void setUserCursor(Cursor userCursor) {
    this.setCursor(userCursor);
  }

  @Override
  public void recompose() {
     //long startTime = System.currentTimeMillis();

    try {
      view.getController().compose();
    } catch (NullPointerException e) {
      System.out.println("Null Controller");
    }
     //long endTime = System.currentTimeMillis();
     //long totalTime = endTime - startTime;
     //System.out.println("Tempo de da recompose: " + totalTime / 1000.0);
  }

  /**
   * Gets the mouse coords, transform and sets the message field on Interface
   * (The parent) status bar according to that.
   * 
   * @param e The mouse event.
   */
  public void mouseMoved(MouseEvent e) {
    eventMouseMoved = e;
    if (mouseMovedCmd != null) {
      mouseMovedCmd.execute();
    }

    NumberFormat nf = NumberFormat.getNumberInstance();
    nf.setMinimumFractionDigits((this.view.getViewState()).getPrecision());
    nf.setMaximumFractionDigits((this.view.getViewState()).getPrecision());

    this.view.setCoord("" + nf.format(getWorldPoint().getX()), "" + nf.format(getWorldPoint().getY()),
        "" + nf.format(getWorldPoint().getZ()));

    this.display();
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mouseDragged(MouseEvent e) {
    eventMouseDragged = e;
    dCX = e.getX();
    dCY = e.getY();
    if (e.getModifiers() == 16) {
      if (mouseDraggedCmd != null) {
        mouseDraggedCmd.execute();
      }
    }
    if (e.getModifiers() == 8) {
      if (mouseWheelDraggedCmd != null) {
        mouseWheelDraggedCmd.execute();
      }
    }
    if (e.getModifiers() == 4) {
      if (mouseRightDraggedCmd != null) {
        mouseRightDraggedCmd.execute();
      }
    }
  }

  /**
   * @return the world point.
   */
  public IPoint3d getWorldPoint() {
    IPoint3d p = new IPoint3d(wcoord[0], wcoord[1], wcoord[2]);

    if (this.isSnapOn()) {
      p = snap(p);
    }

    return p;
  }

  /**
   * @return the world point to compute zoom limits.
   */
  public IPoint3d getZoomCoord() {
    IPoint3d p = new IPoint3d(zoomCoord[0], zoomCoord[1], zoomCoord[2]);
    return p;
  }

  /**
   * @return the world point to compute zoom limits.
   */
  public IPoint3d getPickCoord() {
    IPoint3d p = new IPoint3d(pickCoord[0], pickCoord[1], pickCoord[2]);
    return p;
  }

  /**
   * @param pv the view point.
   * @return the world point.
   */
  public IPoint3d getWorldPoint(Point pv) {
    this.inputVPoint = pv;
    this.display();
    return pW;
  }

  /**
   * @param p the world point.
   * @return the view point.
   */
  public Point getViewPoint(IPoint3d p) {
    this.inputWPoint = p;
    this.display();
    return pV;
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mouseClicked(MouseEvent e) {
    eventMouseClicked = e;
    if (e.getButton() == MouseEvent.BUTTON1) {
      if (mouseClickedCmd != null) {
        mouseClickedCmd.execute();
      }
    }
    if (e.getButton() == MouseEvent.BUTTON2) {
      if (wheelMouseClickedCmd != null) {
        wheelMouseClickedCmd.execute();
      }
    }
    if (e.getButton() == MouseEvent.BUTTON3) {
      if (rigthMouseClickedCmd != null) {
        rigthMouseClickedCmd.execute();
      }
    }
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mouseEntered(MouseEvent e) {
    eventMouseEntered = e;
    if (mouseEnteredCmd != null) {
      mouseEnteredCmd.execute();
    }
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mouseExited(MouseEvent e) {
    eventMouseExited = e;
    if (mouseExitedCmd != null) {
      mouseExitedCmd.execute();
    }
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mousePressed(MouseEvent e) {
    eventMousePressed = e;
    pCX = e.getX();
    pCY = e.getY();
    if (e.getButton() == MouseEvent.BUTTON1) {
      if (mousePressedCmd != null) {
        mousePressedCmd.execute();
      }
    }
    if (e.getButton() == MouseEvent.BUTTON2) {
      if (wheelMousePressedCmd != null) {
        wheelMousePressedCmd.execute();
      }
    }
    if (e.getButton() == MouseEvent.BUTTON3) {
      if (rigthMousePressedCmd != null) {
        rigthMousePressedCmd.execute();
      }
    }
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mouseReleased(MouseEvent e) {
    eventMouseReleased = e;
    rCX = e.getX();
    rCY = e.getY();
    if (e.getButton() == MouseEvent.BUTTON1) {
      if (mouseReleasedCmd != null) {
        mouseReleasedCmd.execute();
      }
    }
    if (e.getButton() == MouseEvent.BUTTON2) {
      if (mouseWheelReleasedCmd != null) {
        mouseWheelReleasedCmd.execute();
      }
    }
    if (e.getButton() == MouseEvent.BUTTON3) {
      if (mouseRightReleasedCmd != null) {
        mouseRightReleasedCmd.execute();
      }
    }
  }

  /**
   * A method necessary from implementation. It must be overwrited by
   * subclasses.
   * 
   * @param e The mouse event.
   */
  public void mouseWheelMoved(MouseWheelEvent e) {
    wheelRotantion = e.getWheelRotation();
    if (mouseWheelMovedCmd != null) {
      mouseWheelMovedCmd.execute();
    }
  }

  /**
   * Returns dcx.
   * 
   * @return dcx
   */
  public int getDcx() {
    return dCX;
  }

  /**
   * Returns dcy.
   * 
   * @return dcy
   */
  public int getDcy() {
    return dCY;
  }

  /**
   * Returns pcx.
   * 
   * @return pcx
   */
  public int getPcx() {
    return pCX;
  }

  /**
   * Returns pcy.
   * 
   * @return pcy
   */
  public int getPcy() {
    return pCY;
  }

  /**
   * Returns rcx.
   * 
   * @return rcx
   */
  public int getRcx() {
    return rCX;
  }

  /**
   * Returns rcy.
   * 
   * @return rcy
   */
  public int getRcy() {
    return rCY;
  }

  /**
   * Sets shape.
   * 
   * @param s shape
   */
  public void setShape(IPoint3d[] s) {
    shp = s;
  }

  /**
   * Returns shape.
   * 
   * @return shape
   */
  public IPoint3d[] getShape() {
    return shp;
  }

  /**
   * Sets shape.
   * 
   * @param s shape
   */
  public void setBox(IPoint3d[] s) {
    box = s;
  }

  /**
   * Returns shape.
   * 
   * @return shape
   */
  public IPoint3d[] getBox() {
    return box;
  }

  /**
   * Sets shape.
   * 
   * @param s shape
   */
  public void setZoomBox(IPoint3d[] s) {
    zoomBox = s;
  }

  /**
   * Returns shape.
   * 
   * @return shape
   */
  public IPoint3d[] getZoomBox() {
    return zoomBox;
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
   * 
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

  @Override
  public void display(GLAutoDrawable dr) {

    //long startTime = System.currentTimeMillis();

    synchronized (matrixLock) {
      thisRot.get(matrix);
    }

    GL2 gl = dr.getGL().getGL2();
    gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT | GL.GL_STENCIL_BUFFER_BIT);

    // setting lighting
    ligthting(gl);

    // setting limits
    if (this.view.getViewState().isLimitsHasChanged()) {
      this.view.getViewState().setLimitsHasChanged(false);
      double[] limits = new double[6];
      limits[0] = this.view.getViewState().getLimits()[0];
      limits[1] = this.view.getViewState().getLimits()[1];
      limits[2] = this.view.getViewState().getLimits()[2];
      limits[3] = this.view.getViewState().getLimits()[3];
      limits[4] = this.view.getViewState().getLimits()[4];
      limits[5] = this.view.getViewState().getLimits()[5];
      this.view.getDrawingArea().setLimits(limits[3], limits[4], limits[5]);
      if (!this.view.getViewState().isLastZoom()) {
        this.view.getViewState().getPreviousLimits().add(limits);
      }
      this.view.getViewState().setLastZoom(false);
      this.view.getDrawingArea().init(dr);
    }

    Vertex barycenter = new Vertex("", new IPoint3d(0, 0, 0));
    barycenter = this.view.getController().getBarycenter();
    Vertex auxBary = this.view.getViewState().getBasePoint();
    if (view.getViewState().getBasePoint() == null) {
      this.view.getViewState().setBasePoint(new Vertex("", new IPoint3d(0, 0, 0)));
      auxBary = this.view.getViewState().getBasePoint();
    }

    gl.glPushMatrix();
    
    // this command below execute a translation by mouse ("pan")
    gl.glTranslated(this.view.getViewState().getTranslationX(), this.view.getViewState().getTranslationY(), 0.0);

    //preparing to rotate the draw
    
    // movendo objetos para o ponto base (ponto em torno do qual a rotação ocorrerá, o ponto default é o baricentro)
    double translationX = -auxBary.getCoords().getX();
    double translationY = -auxBary.getCoords().getY();
    double translationZ = -auxBary.getCoords().getZ();
    gl.glTranslated(translationX, translationY, translationZ);

    //movendo para o baricentro
    gl.glTranslated(barycenter.getCoords().getX(), barycenter.getCoords().getY(), barycenter.getCoords().getZ());
    //aplicando a rotação
    gl.glMultMatrixf(matrix, 0);
    //movendo de volta para a coordenada original
    gl.glTranslated(-barycenter.getCoords().getX(), -barycenter.getCoords().getY(), -barycenter.getCoords().getZ());

    gl.glRenderMode(GL2.GL_RENDER);

    // draw grid
    drawGrid(gl);

    this.view.getController().display(dr);
    
    //long endTime1 = System.currentTimeMillis();
    //long totalTime1 = endTime1 - startTime;
    //System.out.println("Tempo de da display 1: " + totalTime1 / 1000.0);

    // preview 2D box
    if (this.getBox() != null) {
      gl.glBegin(GL.GL_LINE_LOOP);
      for (int i = 0; i < this.getBox().length; i++) {
        gl.glColor3d(155, 155, 155);
        gl.glVertex3d(this.getBox()[i].getX(), this.getBox()[i].getY(), this.getBox()[i].getZ());
      }
      gl.glEnd();
      this.setBox(null);
    }

    // preview lines
    if (this.getShape() != null) {
      gl.glBegin(GL.GL_LINES);
      for (int i = 0; i < this.getShape().length; i++) {
        gl.glColor3d(155, 155, 155);
        gl.glVertex3d(this.getShape()[i].getX(), this.getShape()[i].getY(), this.getShape()[i].getZ());
      }
      gl.glEnd();
      this.setShape(null);
    }

    // drawing reference point
    gl.glPointSize(5);
    gl.glBegin(GL.GL_POINTS);
    gl.glColor3d(255, 0, 0);
    IPoint3d po = this.getWorldPoint();
    gl.glVertex3d(po.getX(), po.getY(), po.getZ());
    gl.glEnd();
    
    capturing(gl, glu);
    if (pick) {
      picking(gl, glu, dr);
      pick = false;
    }

    gl.glPopMatrix();
    gl.glFlush();

    // Capturing and computing new limits for zoom command.
    gl.glPushMatrix();
    gl.glLoadIdentity();
    gl.glTranslated(-auxBary.getCoords().getX(), -auxBary.getCoords().getY(), -auxBary.getCoords().getZ());
    capturingZoom(gl, glu);
    if (this.getZoomBox() != null) {
      gl.glDisable(GL.GL_DEPTH_TEST);
      gl.glBegin(GL.GL_LINE_LOOP);
      for (int i = 0; i < this.getZoomBox().length; i++) {
        if (this.view.getViewState().getBgcolor() == Color.BLACK) {
          gl.glColor3d(155, 155, 155);
        } else {
          gl.glColor3d(0, 0, 0);
        }
        gl.glVertex3d(this.getZoomBox()[i].getX(), this.getZoomBox()[i].getY(), this.getZoomBox()[i].getZ());
      }
      gl.glEnd();
      gl.glEnable(GL.GL_DEPTH_TEST);
      this.setZoomBox(null);
    }
    gl.glPopMatrix();

    gl.glFlush();

     //long endTime = System.currentTimeMillis();
     //long totalTime = endTime - startTime;
     //System.out.println("Tempo de da display final: " + totalTime / 1000.0);
  }

  public void displayChanged(GLAutoDrawable drawable, boolean arg1, boolean arg2) {
    init(drawable);
  }

  @Override
  public void init(GLAutoDrawable dr) {
    gl = dr.getGL().getGL2();

    // initializing the shade aspect, shade style, and zbuffer (depth test).
    gl.glEnable(GL.GL_DEPTH_TEST);
    gl.glDepthFunc(GL.GL_LEQUAL);

    // gl.glDepthFunc(GL.GL_NEVER);
    // gl.glDepthFunc(GL.GL_LESS);
    // gl.glDepthFunc(GL.GL_EQUAL);
    // gl.glDepthFunc(GL.GL_LEQUAL);
    // gl.glDepthFunc(GL.GL_GREATER);
    // gl.glDepthFunc(GL.GL_NOTEQUAL);
    // gl.glDepthFunc(GL.GL_GEQUAL);
    // gl.glDepthFunc(GL.GL_ALWAYS);

    // gl.glShadeModel(GL.GL_SMOOTH);
    gl.glShadeModel(GL2.GL_FLAT);
    gl.glHint(GL2.GL_PERSPECTIVE_CORRECTION_HINT, GL2.GL_NICEST);
    gl.glClearDepth(this.getZDim());

//    // quadratic: tool for modeling 3d objects.
//    quadratic = glu.gluNewQuadric();
//    glu.gluQuadricNormals(quadratic, GLU.GLU_SMOOTH);
//    glu.gluQuadricTexture(quadratic, true);

    ligthting(gl);

    // sets the background color
    Color bg = this.view.getViewState().getBgcolor();
    float[] bcf = new float[3];
    bg.getRGBColorComponents(bcf);
    gl.glClearColor(bcf[0], bcf[1], bcf[2], 0.5f);

    // initializing the matrices of viewport (view), modelView (world),
    // projection (model).
    gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);
    gl.glMatrixMode(GL2.GL_PROJECTION);
    gl.glLoadIdentity();

    setUpLimits(gl, glu);

    gl.glMatrixMode(GL2.GL_MODELVIEW);
    gl.glLoadIdentity();
    
  }

  @Override
  public void reshape(GLAutoDrawable dr, int arg1, int arg2, int arg3, int arg4) {
    GL2 gl = dr.getGL().getGL2();

    ligthting(gl);

    int width = this.getBounds().width;
    int height = this.getBounds().height;

    Color bg = this.view.getViewState().getBgcolor();
    float[] bcf = new float[3];
    bg.getRGBColorComponents(bcf);
    gl.glClearColor(bcf[0], bcf[1], bcf[2], 0.5f);

    gl.glViewport(0, 0, this.getBounds().width, this.getBounds().height);

    gl.glMatrixMode(GL2.GL_PROJECTION);
    gl.glLoadIdentity();

    setUpLimits(gl, glu);

    gl.glMatrixMode(GL2.GL_MODELVIEW);
    gl.glLoadIdentity();

    arcBall.setBounds((float) width, (float) height);
    try {
      view.getController().compose();
      view.getController().display(dr);
    } catch (NullPointerException e) {
      System.out.println("Null Controller");
    }
  }

  /**
   * Capturing view and world coords.
   * 
   * @param gl the current gl.
   * @param glu the current glu.
   */
  private void capturing(GL2 gl, GLU glu) {
    int x = 0;
    int y = 0;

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

    if (e != null) {
      x = e.getX();
      y = e.getY();
    }

    gl.glGetIntegerv(GL2.GL_VIEWPORT, viewport, 0);
    gl.glGetDoublev(GL2.GL_MODELVIEW_MATRIX, mvmatrix, 0);
    gl.glGetDoublev(GL2.GL_PROJECTION_MATRIX, projmatrix, 0);

    realY = viewport[3] - (int) y - 1;

    int winX = x;
    int winY = realY;

    gl.glReadBuffer(GL2.GL_FRONT);
    FloatBuffer buffer = FloatBuffer.allocate(1);
    gl.glReadPixels(winX, winY, 1, 1, GL2.GL_DEPTH_COMPONENT, GL2.GL_FLOAT, buffer);

    float[] pixels = new float[3];
    pixels = buffer.array();
    glu.gluUnProject((double) x, (double) realY, pixels[0], mvmatrix, 0, projmatrix, 0, viewport, 0, wcoord, 0);
    glu.gluProject(wcoord[0], wcoord[1], wcoord[2], mvmatrix, 0, projmatrix, 0, viewport, 0, vcoord, 0);

    // Codigo usado para transformar coordenadas da vista para coordenadas do
    // mundo
    // Por equanto, ficara desativado para teste de captura de coordenadas do
    // mundo corretamente

    double[] auxWc = new double[4];
    glu.gluUnProject((double) inputVPoint.x, (double) viewport[3] - (int) inputVPoint.y, 0.0, mvmatrix, 0, projmatrix,
        0, viewport, 0, auxWc, 0);

    this.pW = new IPoint3d(auxWc[0], auxWc[1], auxWc[2]);

    double[] auxVc = new double[4];
    glu.gluProject(inputWPoint.getX(), inputWPoint.getY(), inputWPoint.getZ(), mvmatrix, 0, projmatrix, 0, viewport, 0,
        auxVc, 0);
    this.pV = new Point((int) auxVc[0], (int) auxVc[1]);

  }

  /**
   * @param gl graphic library
   * @param glu utilities
   * @param dr drawable
   */
  public void picking(GL2 gl, GLU glu, GLAutoDrawable dr) {
    int[] selectBuf = new int[4];
    IntBuffer selectBuffer = Buffers.newDirectIntBuffer(4);
    // int hits = 0;

    int[] viewport = new int[4];
    double[] mvmatrix = new double[16];
    double[] projmatrix = new double[16];

    int x = 0;
    int y = 0;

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

    int realY = 0; // GL y coord pos
    pickCoord = new double[4]; // pCx, pCy, pCz; // returned xyz coords
    vcoord2 = new double[4];

    if (e != null) {
      x = e.getX();
      y = e.getY();
    }

    gl.glGetIntegerv(GL2.GL_VIEWPORT, viewport, 0);
    gl.glGetDoublev(GL2.GL_MODELVIEW_MATRIX, mvmatrix, 0);
    gl.glGetDoublev(GL2.GL_PROJECTION_MATRIX, projmatrix, 0);

    realY = viewport[3] - (int) y - 1;

    int winX = x;
    int winY = realY;

    gl.glSelectBuffer(4, selectBuffer);
    gl.glGetIntegerv(GL2.GL_VIEWPORT, viewport, 0);
    gl.glRenderMode(GL2.GL_SELECT);

    gl.glInitNames();
    gl.glPushName(0);

    gl.glMatrixMode(GL2.GL_PROJECTION);

    gl.glPushMatrix();
    
    //carregando matriz de transformação como identidade apenas para selecionar 
    gl.glLoadIdentity();
    

    /* create 15x15 pixel picking region near cursor location */
    glu.gluPickMatrix((double) winX, (double) (winY), 5.0, 5.0, viewport, 0);

    this.setUpLimits(gl, glu);

    gl.glMatrixMode(GL2.GL_MODELVIEW);
    this.view.getController().display(dr);

    gl.glMatrixMode(GL2.GL_PROJECTION);
    
    //restaurando a matriz de transformação corrente
    gl.glMultMatrixf(matrix, 0);
   
    gl.glPopMatrix();
    gl.glFlush();

   // hits = gl.glRenderMode(GL2.GL_RENDER);
    gl.glRenderMode(GL2.GL_RENDER);
    selectBuffer.get(selectBuf);

    int[] pixels = new int[4];
    pixels = selectBuf;
    double winZ;

    if (pixels[1] < 0) {
      winZ = 1 + (pixels[1] / (Math.pow(2, 32) - 1));
    } else {
      winZ = pixels[1] / (Math.pow(2, 32) - 1);
    }

    glu.gluUnProject((double) x, (double) realY, winZ, mvmatrix, 0, projmatrix, 0, viewport, 0, pickCoord, 0);
    glu.gluProject(pickCoord[0], pickCoord[1], pickCoord[2], mvmatrix, 0, projmatrix, 0, viewport, 0, vcoord2, 0);

    // processHits( hits, selectBuf ); //Only to verify the world coords and
    // the pick coords;

    gl.glMatrixMode(GL2.GL_MODELVIEW);
  }

  /**
   * @param hits hits
   * @param buffer buffer
   */
  protected void processHits(int hits, int[] buffer) {
    int names, ptr = 0;

    System.out.println("hits = " + hits);
    // ptr = (GLuint *) buffer;
    /*
     * if (hits <0){ System.out.println("Coordenada pick x= "+pickCoord[0] +
     * "  world x= "+wcoord[0]); System.out.println("Coordenada pick y= "
     * +pickCoord[1] +"  world y= "+wcoord[1]); System.out.println(
     * "Coordenada pick z= "+pickCoord[2] +"  world z= "+wcoord[2]); }
     */

    for (int i = 0; i < hits; i++) { /* for each hit */
      names = buffer[ptr];
      System.out.println(" number of names for hit = " + names);
      ptr++;
      System.out.println("  z1 is " + buffer[ptr]);
      ptr++;
      System.out.println(" z2 is " + buffer[ptr]);
      ptr++;
      System.out.println("\n   the name is ");
      System.out.println("Coordenada pick x= " + pickCoord[0] + "  world x= " + wcoord[0]);
      System.out.println("Coordenada pick y= " + pickCoord[1] + "  world y= " + wcoord[1]);
      System.out.println("Coordenada pick z= " + pickCoord[2] + "  world z= " + wcoord[2]);
      System.out.println("V2 x= " + vcoord2[0] + "  V x= " + vcoord[0]);
      System.out.println("V2 y= " + vcoord2[1] + "  V y= " + vcoord[1]);
      System.out.println("V2 z= " + vcoord2[2] + "  V z= " + vcoord[2]);
      for (int j = 0; j < names; j++) { /* for each name */
        System.out.println("" + buffer[ptr]);
        ptr++;
      }
      System.out.println();
    }
    if (hits == 0) {
      System.out.println("  world x= " + wcoord[0]);
      System.out.println("  world y= " + wcoord[1]);
      System.out.println("  world z= " + wcoord[2]);
    }
  }

  /**
   * Capturing view and world coords.
   * 
   * @param gl the current gl.
   * @param glu the current glu.
   */
  private void capturingZoom(GL2 gl, GLU glu) {
    int x = 0;
    int y = 0;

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
    zoomCoord = new double[4]; // wx, wy, wz; // returned xyz coords
    double[] vcoord = new double[4];

    if (e != null) {
      x = e.getX();
      y = e.getY();
    }

    gl.glGetIntegerv(GL2.GL_VIEWPORT, viewport, 0);
    gl.glGetDoublev(GL2.GL_MODELVIEW_MATRIX, mvmatrix, 0);
    gl.glGetDoublev(GL2.GL_PROJECTION_MATRIX, projmatrix, 0);

    realY = viewport[3] - (int) y - 1;

    int winX = x;
    int winY = realY;

    gl.glReadBuffer(GL2.GL_FRONT);
    FloatBuffer buffer = FloatBuffer.allocate(3);
    gl.glReadPixels(winX, winY, 1, 1, GL2.GL_DEPTH_COMPONENT, GL2.GL_FLOAT, buffer);
    float[] pixels = new float[3];
    pixels = buffer.array();

    glu.gluUnProject((double) x, (double) realY, pixels[0], mvmatrix, 0, projmatrix, 0, viewport, 0, zoomCoord, 0);
    glu.gluProject(zoomCoord[0], zoomCoord[1], zoomCoord[2], mvmatrix, 0, projmatrix, 0, viewport, 0, vcoord, 0);
  }

  /**
   * Set up the lights.
   * 
   * @param gl gl.
   */
  private void ligthting(GL2 gl) {
    // if lighting is on this parameters must be set.
    if (this.view.getViewState().isLighting()) {
      float[] ambient = { 1.0f, 1.0f, 1.0f, 0.0f };
      float[] diffuse = { 1.0f, 1.0f, 1.0f, 0f };
      float[] lightpos = { 0, 0, -10, 0.0f };

      gl.glEnable(GL2.GL_LIGHTING);
      gl.glEnable(GL2.GL_LIGHT0);
      gl.glEnable(GL2.GL_LIGHT1);
      gl.glEnable(GL2.GL_LIGHT2);
      gl.glLightModeli(GL2.GL_LIGHT_MODEL_LOCAL_VIEWER, 0);
      gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, ambient, 0);
      gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, diffuse, 0);
      gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, lightpos, 0);

      // Brilho do material
      float[] especularidade = { 1.0f, 1.0f, 1.0f, 1.0f };
      int especMaterial = 60;

      // Define a reflectancia do material
      gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, especularidade, 0);

      // Define a concentracao do brilho
      gl.glMateriali(GL2.GL_FRONT, GL2.GL_SHININESS, especMaterial);

      gl.glEnable(GL2.GL_COLOR_MATERIAL);
      // gl.glColorMaterial(GL2.GL_FRONT_AND_BACK,
      // GL2.GL_AMBIENT_AND_DIFFUSE);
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
      lastRot.set(thisRot); // Set Last Static Rotation To Last Dynamic
      // One
    }
    arcBall.click(mousePt); // Update Start Vector And Prepare For Dragging
  }

  /**
   * @param mousePt the drag operation.
   */
  public void drag(Point mousePt) {
    // Perform Motion Updates Here
    Quat4f thisQuat = new Quat4f();
    arcBall.drag(mousePt, thisQuat); // Update End Vector And Get Rotation
    // As Quaternion
    synchronized (matrixLock) {
      thisRot.setRotation(thisQuat); // Convert Quaternion Into Matrix3fT
      thisRot.mul(thisRot, lastRot); // Accumulate Last Rotation Into This
      // One
    }
  }

  // end of rotation methods

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMouseMoved the MouseEvent.
   */
  public MouseEvent getEventMouseMoved() {
    return eventMouseMoved;
  }

  /**
   * Set the MouseEvent to eventMouseMoved.
   * 
   * @param eventMouseMoved the eventMouseMoved to set
   */
  public void setEventMouseMoved(MouseEvent eventMouseMoved) {
    this.eventMouseMoved = eventMouseMoved;
  }

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMouseDragged the MouseEvent.
   */
  public MouseEvent getEventMouseDragged() {
    return eventMouseDragged;
  }

  /**
   * Set the MouseEvent to eventMouseDragged.
   * 
   * @param eventMouseDragged the eventMouseDragged to set
   */
  public void setEventMouseDragged(MouseEvent eventMouseDragged) {
    this.eventMouseDragged = eventMouseDragged;
  }

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMouseClicked the MouseEvent.
   */
  public MouseEvent getEventMouseClicked() {
    return eventMouseClicked;
  }

  /**
   * Set the MouseEvent to eventMouseClicked.
   * 
   * @param eventMouseClicked the eventMouseClicked to set
   */
  public void setEventMouseClicked(MouseEvent eventMouseClicked) {
    this.eventMouseClicked = eventMouseClicked;
  }

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMouseEntered the MouseEvent.
   */
  public MouseEvent getEventMouseEntered() {
    return eventMouseEntered;
  }

  /**
   * Set the MouseEvent to eventMouseEntered.
   * 
   * @param eventMouseEntered the eventMouseEntered to set
   */
  public void setEventMouseEntered(MouseEvent eventMouseEntered) {
    this.eventMouseEntered = eventMouseEntered;
  }

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMouseExited the MouseEvent.
   */
  public MouseEvent getEventMouseExited() {
    return eventMouseExited;
  }

  /**
   * Set the MouseEvent to eventMouseExited.
   * 
   * @param eventMouseExited the eventMouseExited to set
   */
  public void setEventMouseExited(MouseEvent eventMouseExited) {
    this.eventMouseExited = eventMouseExited;
  }

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMousePressed the MouseEvent.
   */
  public MouseEvent getEventMousePressed() {
    return eventMousePressed;
  }

  /**
   * Set the MouseEvent to eventMousePressed.
   * 
   * @param eventMousePressed the eventMousePressed to set
   */
  public void setEventMousePressed(MouseEvent eventMousePressed) {
    this.eventMousePressed = eventMousePressed;
  }

  /**
   * Return the MouseEvent.
   * 
   * @return the eventMouseReleased the MouseEvent.
   */
  public MouseEvent getEventMouseReleased() {
    return eventMouseReleased;
  }

  /**
   * Set the MouseEvent to eventMouseReleased.
   * 
   * @param eventMouseReleased the eventMouseReleased to set
   */
  public void setEventMouseReleased(MouseEvent eventMouseReleased) {
    this.eventMouseReleased = eventMouseReleased;
  }

  /**
   * @return the translationMatrix
   */
  public float[] getTranslationMatrix() {
    return translationMatrix;
  }

  /**
   * @param translationMatrix the translationMatrix to set
   */
  public void setTranslationMatrix(float[] translationMatrix) {
    this.translationMatrix = translationMatrix;
  }

  /**
   * Return the boolean.
   * 
   * @return the pick the boolean.
   */
  public boolean isPick() {
    return pick;
  }

  /**
   * Set the boolean to pick.
   * 
   * @param pick the pick to set
   */
  public void setPick(boolean pick) {
    this.pick = pick;
  }

  /**
   * (non-Javadoc).
   * 
   * @see com.jogamp.opengl.GLEventListener#dispose(com.jogamp.opengl.GLAutoDrawable)
   * @param arg0 arg0
   */
  public void dispose(GLAutoDrawable arg0) {
    // TODO Auto-generated method stub

  }

} // End of the Class
