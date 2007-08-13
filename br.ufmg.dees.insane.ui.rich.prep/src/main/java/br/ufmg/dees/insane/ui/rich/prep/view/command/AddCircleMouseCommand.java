package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.DrawCircleDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/** The Add Circle command.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/06/2007
 * @version 11/08/2007
 */
public class AddCircleMouseCommand implements Command, Cloneable {

	private InternalInterfacePrep intFrame;
	private InsaneInterface frame;
	private PrepGeoController controller;
	private DrawingArea da;
	private int clicks = 0;
	private IPoint3d p3d1, p3d2;
	private Vertex vIni, vFin, vTemp;
	private Edge edgeCurve;
	private HalfEdgePrepModel modelHE;
	private Boolean removeVtemp;
	private ResourceBundle bundle;
	private Vertex newVertex;
	private int workPlane;

//*****************************************************************************
	
	/** Constructor method. */
	public AddCircleMouseCommand(InternalInterfacePrep parent) 
	{
		this.intFrame = parent;
		this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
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
	    	Object obj = (Object)controller.getRepresents(pView);
	    	if ((obj != null) && (obj instanceof Vertex))
	    	{
	    		p3d1  = ((Vertex)obj).getCoords();
	    	}
	    	else
	    	{
				p3d1 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
	    		OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
	    		vTemp = opMVFS.makeVertex(p3d1); // ponto central
	    	}
    		controller.getModel().update();
    		
			PreviewCircleCommand pc = new PreviewCircleCommand(intFrame);
			pc.setCenterPoint(da.getViewPoint(p3d1.x, p3d1.y));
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
	    			   {p3d2 = new IPoint3d(p3d1.x + dlg.getRadius(), p3d1.y, p3d1.z); }
	    			else
	    			   { p3d2 = new IPoint3d(p3d1.x, p3d1.y + dlg.getRadius(), p3d1.z); }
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
	    	OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
	    	vIni = opMVFS.makeVertex(p3d2);		        
	    	if (opMVFS.isNewVertex()) { newVertex = vIni; } else {newVertex = null; }        
	        vFin = vIni;
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
			Curve circleCurve = new Circle(p3d1, p3d2, workPlane);
			if (removeVtemp) { controller.remove(vTemp); }
			
			OpEulerMEV opMEV = new OpEulerMEV(modelHE);
			edgeCurve = opMEV.makeEdge(vIni, vFin, circleCurve);
			
			if (opMEV.isNewEdge() == false)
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
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		
		OpEulerMVFS opMVFS = new OpEulerMVFS(modelHE);
		if (!plnSub.getVertexList().contains(vIni)) { opMVFS.addVertex(vIni); }
		
		OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		opMEV.addEdge(edgeCurve);
		
		controller.compose();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Clone method.*/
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