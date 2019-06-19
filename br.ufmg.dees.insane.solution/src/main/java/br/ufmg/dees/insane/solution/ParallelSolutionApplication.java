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

import br.ufmg.dees.insane.assembler.ParallelAssembler;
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
    MPI.Init(args);
    SolutionDataManager dataManager = new SolutionDataManager();
    dataManager.rank = MPI.COMM_WORLD.getRank();
    dataManager.size =  MPI.COMM_WORLD.getSize();
    ParallelSolution solution = ParallelSolutionApplication.getParallelSolution(dataManager);
    
    long start;
    long end;
    
    //Solving each LoadCombination
    for (LoadCombination loadCombination: solution.getAssembler().getModel().getLoadCombinationsList()) {
      solution.setLoadCombination(loadCombination);
      start = System.nanoTime();
      solution.executeParallel();
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      //Serializing Results
      start = System.nanoTime();
      dataManager.writeResults((ParallelAssembler) solution.getAssembler());
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
    }
    ParallelSolutionApplication.gatterResults(dataManager, solution.getAssembler().getModel().getLoadCombinationsList().size());
    
    //Sending data to INSANE
    start = System.nanoTime();
    dataManager.sendResults();
    end = System.nanoTime();
    ParallelSolutionApplication.tempos.add(end - start);
    
    System.out.println("Rank " + dataManager.rank + " " + ParallelSolutionApplication.tempos.toString());
    MPI.Finalize();

  }
  
  /**Method to Receive and Scatter all ParallelSolutions.
   * @param dataManager instance of SolutionDataManager
   * @return a new instance of ParallelSolution
   * @throws Exception Excpetion in MPI
   */
  public static ParallelSolution getParallelSolution(SolutionDataManager dataManager) throws Exception {
    byte[] data = null;
    long start;
    ArrayList<byte[]> dataToSend = null;
    //Receiving the DataManager from INSANE
    if (dataManager.rank == 0) {
      start = System.nanoTime();
      dataToSend = dataManager.getDataManager();
      ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
      data = ParallelSolutionApplication.scatterData(dataManager, dataToSend);
    } else {
     
      data = ParallelSolutionApplication.scatterData(dataManager, dataToSend);
    }
    start = System.nanoTime();
    ParallelSolution solution = dataManager.readData(data);
    ParallelSolutionApplication.tempos.add(System.nanoTime() - start);
    dataManager.clearData();
    return solution;
  }
 
  /**MPI method to send data to others MPI processes.
   * @param dataManager Data Manager of the solution
   * @param dataToSend ArrayList of bytes from the serialized problem
   * @return an instance of solution
   * @throws Exception Exception in I/O
   */
  public static byte[] scatterData(SolutionDataManager dataManager, ArrayList<byte[]> dataToSend) throws Exception {
    int rank = dataManager.rank;
    int size = dataManager.size;
    if (rank == 0) {
      long start = System.nanoTime();
      for (int i = 1; i < size; i++) {
        byte[] send = dataToSend.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, i, 1000);
      }
      long end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      return dataToSend.get(0);
    } else {
      long start = System.nanoTime();
      Status status = MPI.COMM_WORLD.probe(0, 1000);
      int length = status.getCount(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, 0, 1000);
      long end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      return data;
    }
  }

  /**MPI Method to gatter all results from ranks to rank 0.
   * @param dataManager the instance of SolutionDataManager
   * @param numLoadCombination number of LoadCombinations
   * @throws Exception Exception in MPI
   */
  public static void gatterResults(SolutionDataManager dataManager, int numLoadCombination) throws Exception {
    int rank = dataManager.rank;
    int size = dataManager.size;
    //Rank 0 Receiving Results
    if (rank == 0) {
      long start = System.nanoTime();
      for (int i = 1; i < size; i++) {
        for (int j = 0; j < numLoadCombination; j++) {
          Status status = MPI.COMM_WORLD.probe(i, 100);
          int length = status.getCount(MPI.BYTE);
          byte[] data = new byte[length];
          MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, i, 100);
          dataManager.getData().add(data);
        }
      }
      long end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
    //Other Ranks Sending Results  
    } else {
      for (int i = 0; i < numLoadCombination; i++) {
        byte[] send = dataManager.getData().get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, 0, 100);
      }
    }
  }

}
