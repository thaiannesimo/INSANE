package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DrawCircleDialog;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** The Add Circle command.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/06/2007
 * @version 11/09/2007
 */
public class AddCircleMouseCommand implements Command, Cloneable {

	private final InternalInterfaceGeo intFrame;
	private final InsaneInterface frame;
	private final GeoPrepController controller;
	private final DrawingArea da;
	private int clicks = 0;
	private IPoint3d p3d1, p3d2;
	private Vertex vIni, vFin, vTemp;
	private Edge edgeCurve;
	private final HalfEdgeDataStructure dataStructure;
	private final Boolean removeVtemp;
	private final ResourceBundle bundle;
	private Vertex newVertex;
	private int workPlane;

//*****************************************************************************
	
	/** Constructor method. */
	public AddCircleMouseCommand(InternalInterfaceGeo parent) 
	{
		this.intFrame = parent;
		this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.removeVtemp = true;
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		clicks ++;
		
		Point2D po = da.getWorldPoint();
		
		if (clicks == 1)
		{
	    	Point pView = da.getViewPoint();
	    	Object obj = controller.getRepresents(pView);
	    	if ((obj != null) && (obj instanceof Vertex))
	    	{
	    		p3d1  = ((Vertex)obj).getCoords();
	    	}
	    	else
	    	{
				p3d1 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
	    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
	    		vTemp = opMVFS.makeVertex(p3d1); // ponto central
	    	}
    		controller.getModel().update();
    		
			PreviewCircleCommand pc = new PreviewCircleCommand(intFrame);
			pc.setCenterPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			da.setMovedCommand(pc);
			da.setRepainting(true);
			controller.getModel().update();
			
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg2"));
			
			workPlane = 1;
	    	if (intFrame.isKeyboardOn())
	    	{
	    		DrawCircleDialog dlg = new DrawCircleDialog(frame);
	    		if (dlg.getOptionButton() == 0)
	    		{ 
	    			workPlane = dlg.getWorkPlane();
	    			if ((workPlane == 1) || (workPlane == 2))
	    			   {p3d2 = new IPoint3d(p3d1.getX() + dlg.getRadius(), p3d1.getY(), p3d1.getZ()); }
	    			else
	    			   { p3d2 = new IPoint3d(p3d1.getX(), p3d1.getY() + dlg.getRadius(), p3d1.getZ()); }
	    			this.drawCircle();
	    			clicks = 0;
	    		}
	    		else
	    		{ 
	    			controller.remove(vTemp);
	    			controller.getModel().update();
	    			CancelCommand cmd = new CancelCommand(intFrame);
	    			cmd.execute();
	    		}	
	    	}
		}
		else
		{
	    	p3d2 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
	    	this.drawCircle();
		}
	}
	
//  ****************************************************************************
	
	/** Draw a circle with the points p3d1 and p3d2. */
	private void drawCircle()
	{
		if(p3d2.getX()!=p3d1.getX() || p3d2.getY()!=p3d1.getY() || p3d2.getZ()!=p3d1.getZ() )
		{
	    	OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
	    	vIni = opMVFS.makeVertex(p3d2);		        
	    	if (opMVFS.isNewVertex()) { newVertex = vIni; } else {newVertex = null; }        
	        vFin = vIni;
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
			Curve circleCurve = new Circle(p3d1, p3d2, workPlane);
			if (removeVtemp) { controller.remove(vTemp); }
			
			OpEulerME opME = new OpEulerME(dataStructure);
			edgeCurve = opME.makeEdge(vIni, vFin, circleCurve);
			
			if (opME.isNewEdge() == false)
			{
            	String msg = bundle.getString("cmdCircle_msg3");
            	JOptionPane.showMessageDialog(null, msg,
            		bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
			
			controller.compose();
			controller.getModel().update();
			
			frame.addToUndo((Command)this.clone());
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg1"));
			clicks = 0;
		} 
		else 
		{
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg4"));
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg1"));
			clicks = 0;
		}
	}
	
//  ****************************************************************************
	
	/** Undo method.*/
	public void undo() 
	{
		controller.remove(newVertex);
		controller.remove(edgeCurve);
		controller.compose();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Redo method.*/
	public void redo() 
	{
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		if (!plnSub.getVertexList().contains(vIni)) { opMVFS.addVertex(vIni); }
		
		OpEulerME opMEV = new OpEulerME(dataStructure);
		opMEV.addEdge(edgeCurve);
		
		controller.compose();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Clone method.*/
	@Override
	public Object clone() {
		try 
		{
			AddCircleMouseCommand cmd = (AddCircleMouseCommand)super.clone();
			return cmd;
		}
		catch (CloneNotSupportedException e) 
		{
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
//  ****************************************************************************
}