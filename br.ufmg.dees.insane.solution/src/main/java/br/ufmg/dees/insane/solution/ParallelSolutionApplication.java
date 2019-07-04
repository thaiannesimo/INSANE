/*
 *  How to debug this class running MPI:
 *  Each process must start separately in order to allow different 
 *  addresses for remote application port (see startProcessBuilder method).
 *  After calling startProcessBuilder, the processes will stay on hold, waiting 
 *  for a remote debugging to start. For this, go to Debug Configurations and 
 *  create a Remote Java Application. Select this project and write the port to attach
 *  the remote debugging. You must create one Remote Java Application for each process started.
 *  Then, put the needed breakpoints and start all Remote Java Application.
 * */

package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.solution.datamanager.SolutionDataManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.ArrayList;

import mpi.MPI;
import mpi.Status;


/** The main class for a parallel solution.
 * @author gabriela
 */
public class ParallelSolutionApplication {

  public static ArrayList<Long> tempos = new ArrayList<Long>();
  
  /**Main method to start parallel solutions.
   * @param args arguments to the main method
   * @throws Exception Exception
   */
  public static void main(String[] args) throws Exception {
    long start, start2;
    long end;
    long all;
    all = System.nanoTime();
    MPI.Init(args);
    
    start = System.nanoTime();
    ParallelSolution solution = ParallelSolutionApplication.getParallelSolution();
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
   
    //Solving each LoadCombination
    start2 = System.nanoTime();
    for (LoadCombination loadCombination: solution.getAssembler().getModel().getLoadCombinationsList()) {
      solution.setLoadCombination(loadCombination);
      start = System.nanoTime();
      solution.executeParallel();
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
    }
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start2);
    
    start = System.nanoTime();
    ParallelSolutionApplication.gatherResults(solution.dataManager);
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    
    //Sending data to INSANE
    start = System.nanoTime();
    if (solution.dataManager.getRank() == 0) {
      solution.dataManager.sendResults();
    }
    end = System.nanoTime();
    ParallelSolutionApplication.tempos.add(end - start);
    
    ParallelSolutionApplication.tempos.add(System.nanoTime() - all);
    System.out.println("<Rank_" + solution.dataManager.getRank() + ": " + ParallelSolutionApplication.tempos.toString());
    MPI.Finalize();
  }
  
  /**Method to Receive and Scatter all ParallelSolutions.
   * @return a new instance of ParallelSolution
   * @throws Exception Excpetion in MPI
   */
  public static ParallelSolution getParallelSolution() throws Exception {
    byte[] data = null;
    long start;
    SolutionDataManager dataManager = new SolutionDataManager();
    dataManager.setRank(MPI.COMM_WORLD.getRank());
    dataManager.setSize(MPI.COMM_WORLD.getSize());
    //Receiving the DataManager from INSANE
    start = System.nanoTime();
    if (dataManager.getRank() == 0) {
      data = ParallelSolutionApplication.scatterData(dataManager);
    } else {
      data = ParallelSolutionApplication.scatterData(dataManager);
    }
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    
    start = System.nanoTime();
    ParallelSolution solution = dataManager.deserializeDomain(data);
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    
    
    solution.setDataManager(dataManager);
    dataManager.clearData();
    return solution;
  }
 
  /**MPI method to send data to others MPI processes.
   * @param dataManager Data Manager of the solution
   * @return an instance of solution
   * @throws Exception Exception in I/O
   */
  public static byte[] scatterData(SolutionDataManager dataManager) throws Exception {
    long start;
    
    if (dataManager.getRank() == 0) {
      
      start = System.nanoTime();
      dataManager.getSerializedDomains();
      ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    }
    start = System.nanoTime();
    MPI.COMM_WORLD.barrier();
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    
    
    if (dataManager.getRank() == 0) {
      start = System.nanoTime();
      for (int i = 1; i < dataManager.getSize(); i++) {
        byte[] send = dataManager.getData().get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, i, 1000);
      }
      ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
      
      return dataManager.getData().get(0);
    } else {
      
      start = System.nanoTime();
      Status status = MPI.COMM_WORLD.probe(0, 1000);
      int length = status.getCount(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, 0, 1000);
      
      ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
      
      return data;
    }
  }

  /**MPI Method to gatter all results from ranks to rank 0.
   * @param dataManager the instance of SolutionDataManager
   * @throws Exception Exception in MPI
   */
  public static void gatherResults(SolutionDataManager dataManager) throws Exception {
    int numLoadConditions = dataManager.getData().size();
    //Rank 0 Receiving Results
    
    long start = System.nanoTime();
    MPI.COMM_WORLD.barrier();
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    
    if (dataManager.getRank() == 0) {
      for (int i = 1; i < dataManager.getSize(); i++) {
        for (int j = 0; j <  numLoadConditions; j++) {
          Status status = MPI.COMM_WORLD.probe(i, 100);
          int length = status.getCount(MPI.BYTE);
          byte[] data = new byte[length];
          MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, i, 100);
          dataManager.getData().add(data);
        }
      }
      
    //Other Ranks Sending Results  
    } else {
      for (int i = 0; i < dataManager.getData().size(); i++) {
        byte[] send = dataManager.getData().get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, 0, 100);
      }
    }
  }

}
