package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

public class PersistenceTxtFile extends Observable implements Persistence, Observer, Serializable {

  /** The Model of this persistence. */
  private Model model;
  
  /** The Solution of this persistence. */
  private Solution solution;
  
  /**
   * Parameters for TXT printing
   */
  
  private ArrayList<String> nodeTXTPrintingLoadFactorVsDisplacement;
  private ArrayList<String> directionTXTPrintingLoadFactorVsDisplacement;
  
  private String path = "";
  private String fileName ;
  

@Override
  public void fillInsaneFromFile(String file) throws Exception {
    // TODO Auto-generated method stub 
  }

  @Override
  public void fillFileFromModelOutputData() throws Exception {
    // TODO Auto-generated method stub   
  }
  
  @Override
  public void update(Observable o, Object arg) {

    System.out.println("Teste Observer persistence Txt");
    
    File newdirPath = new File(path);
    if (newdirPath.mkdir()) {
      // TODO
    }
    
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("000");
    
    this.setNodeTXTPrintingLoadFactorVsDisplacement(((StaticEquilibriumPath) this.getSolution()).getNodeTXTPrintingLoadFactorVsDisplacement());
    this.setDirectionTXTPrintingLoadFactorVsDisplacement(((StaticEquilibriumPath) this.getSolution()).getDirectionTXTPrintingLoadFactorVsDisplacement());
    
    //saving LoadFactor vs Displacement
    if(this.getNodeForTXTPrintingLoadFactorVsDisplacement()!=null) {
   	     if (solution instanceof StaticEquilibriumPath) {
   	      String path_1 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + " - LoadFactorVsDisplacementTxt";
   	      String path_2 = newdirPath.getAbsolutePath() + File.separator + "RESULTS" + " - LoadFactorVsDisplacementTxt" + File.separator + fileName;
   	      File newdir3 = new File(path_1);
   	      File newdir4 = new File(path_2);
 	          ListIterator<String> nodes = this.getNodeForTXTPrintingLoadFactorVsDisplacement().listIterator();
 	          ListIterator<String> directions = this.getDirectionNodeForTXTPrintingLoadFactorVsDisplacement()
						.listIterator();
				while (nodes.hasNext()) {
					String currentNode = nodes.next();
					String currentDirection = directions.next();
	    	        if (fmt.format(((StaticEquilibriumPath) solution).getStep().getLabel()).equals("000")) {
	        	        if (newdir3.mkdir()) {
	        	            // TODO
	        	        }
						if (newdir4.mkdir()) {
							// TODO
						} 
						fileLoadFactorVsDisplacementHeader(path_2 + File.separator + "Node " + currentNode + " - Direction " + currentDirection  + ".txt");
	    	        }
	    	        fileLoadFactorVsDisplacement(path_2 + File.separator + "Node " + currentNode + " - Direction " + currentDirection  + ".txt",currentNode,currentDirection);  
				}
   	     }
    }
    
  }
  
  
  public Model getModel() {
	return model;
}


public void setModel(Model model) {
	this.model = model;
}

public ArrayList<String> getNodeForTXTPrintingLoadFactorVsDisplacement() {
	return nodeTXTPrintingLoadFactorVsDisplacement;
}


public void setNodeTXTPrintingLoadFactorVsDisplacement(ArrayList<String> nodeTXTPrintingLoadFactorVsDisplacement) {
	this.nodeTXTPrintingLoadFactorVsDisplacement = nodeTXTPrintingLoadFactorVsDisplacement;
}


public ArrayList<String> getDirectionNodeForTXTPrintingLoadFactorVsDisplacement() {
	return directionTXTPrintingLoadFactorVsDisplacement;
}


public void setDirectionTXTPrintingLoadFactorVsDisplacement(
		ArrayList<String> directionTXTPrintingLoadFactorVsDisplacement) {
	this.directionTXTPrintingLoadFactorVsDisplacement = directionTXTPrintingLoadFactorVsDisplacement;
}


public String getPath() {
	return path;
}


public void setPath(String path) {
	this.path = path;
}

public String getFileName() {
	return fileName;
}


public void setFileName(String fileName) {
	this.fileName = fileName;
}
  
  /**
   * Returns the Solution of this application.
   * 
   * @return The Solution of this application.
   */
  public Solution getSolution() {
    return (solution);
  }

  /**
   * Sets the Solution of this application.
   * 
   * @param s The new solution value
   */
  public void setSolution(Solution s) {
    solution = s;
  }
  
  private void fileLoadFactorVsDisplacementHeader(String pathAux) {

		File path = new File(pathAux);
		
		try {
			PrintWriter bw = new PrintWriter(new FileWriter(path));
			bw.write("Displacement" + "    " + "Load");
			bw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
}

private void fileLoadFactorVsDisplacement(String pathAux, String node, String direction) {
	  
    Node n = this.getSolution().getAssembler().getModel().getNode(node);
    double displacement = 0;
    
    if(direction.equals("x")) {
  	  displacement = ((DoublePointValues)n.getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue(0);
    }
    if(direction.equals("y")) {
  	  displacement = ((DoublePointValues)n.getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue(1);
    }
    if(direction.equals("z")) {
  	  displacement = ((DoublePointValues)n.getNodeValues(Node.STATE_VARIABLE)).getDoublePointValue(2);
    }

		File path = new File(pathAux);
		
		try {
			PrintWriter bw = new PrintWriter(new FileWriter(path,true));
			bw.write("\n");
			double load = (((StaticEquilibriumPath) solution).getStep().getLoadFactorTotal());
			bw.write(displacement + "    " + String.valueOf(load));
			bw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
}    

}
