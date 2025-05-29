package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import jep.SharedInterpreter;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Singleton-based manager for Python interpreter sessions.
 *
 * <p>This class maintains a single pool of Python interpreters using the Object Pool pattern.
 * It supports safe usage in multi-threaded environments and allows configuration of timeouts
 * when acquiring interpreters.
 *
 * <p>Typical usage example:
 *
 * <pre>{@code
 * PythonSessionManager manager = PythonSessionManager.getInstance(3);
 * SharedInterpreter interp = manager.getInterpreter(5, TimeUnit.SECONDS);
 * try {
 *     interp.exec("print('Hello')");
 * } finally {
 *     manager.releaseInterpreter(interp);
 * }
 * manager.close();
 * }</pre>
 *
 * @author Saulo
 * @version 1.1
 */
public class PythonSessionManager implements AutoCloseable {

    /** Singleton instance of the session manager. */
    private static PythonSessionManager instance;

    /** Lock object for thread-safe singleton initialization. */
    private static final Object lock = new Object();

    /** Maximum number of Python interpreters in the pool. */
    private final int poolSize;

    /** Queue that manages the pool of interpreters. */
    private final BlockingQueue<SharedInterpreter> interpreterPool;

    /**
     * Private constructor to prevent external instantiation.
     *
     * @param poolSize the maximum number of interpreters in the pool
     */
    private PythonSessionManager(int poolSize) {
        this.poolSize = poolSize;
        this.interpreterPool = new ArrayBlockingQueue<>(poolSize);
        initializePool();
    }

    /**
     * Initializes the interpreter pool with the specified number of interpreters.
     */
    private void initializePool() {
        for (int i = 0; i < poolSize; i++) {
            SharedInterpreter interpreter = new SharedInterpreter();
            try {
                interpreter.exec(
                        "import sys\n" +
                        "from io import StringIO\n" +
                        "sys.stdout = StringIO()\n" +
                        "sys.stderr = StringIO()"
                );
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to initialize Python stdout/stderr redirection.");
                e.printStackTrace();
            }
            interpreterPool.add(interpreter);
        }
    }
    

    /**
     * Retrieves the singleton instance of the session manager.
     *
     * <p>If the instance does not yet exist, it is created with the specified pool size.
     * If the instance already exists, the pool size parameter is ignored.
     *
     * @param poolSize the maximum pool size (used only on first initialization)
     * @return the singleton {@code PythonSessionManager} instance
     */
    public static PythonSessionManager getInstance(int poolSize) {
        synchronized (lock) {
            if (instance == null) {
                instance = new PythonSessionManager(poolSize);
            } else if (instance.getPoolSize() != poolSize) {
                System.out.println("[WARNING] PythonSessionManager already initialized with pool size "
                        + instance.getPoolSize() + ". Ignoring new pool size " + poolSize + ".");
            }
            return instance;
        }
    }

    /**
     * Retrieves an available Python interpreter from the pool.
     * This call blocks indefinitely until an interpreter becomes available.
     *
     * @return an available {@code SharedInterpreter}
     * @throws InterruptedException if interrupted while waiting
     */
    public SharedInterpreter getInterpreter() throws InterruptedException {
        return interpreterPool.take();
    }

    /**
     * Retrieves an available Python interpreter from the pool within the specified timeout.
     *
     * <p>If no interpreter becomes available within the timeout, this method throws
     * {@code InterpreterUnavailableException}.
     *
     * @param timeout the maximum time to wait
     * @param unit    the time unit of the timeout
     * @return an available {@code SharedInterpreter}
     * @throws InterruptedException             if interrupted while waiting
     * @throws InterpreterUnavailableException  if no interpreter becomes available within the timeout
     */
    public SharedInterpreter getInterpreter(long timeout, TimeUnit unit)
            throws InterruptedException, InterpreterUnavailableException {
        SharedInterpreter interpreter = interpreterPool.poll(timeout, unit);
        if (interpreter == null) {
            throw new InterpreterUnavailableException("No Python interpreter available within "
                    + timeout + " " + unit.toString().toLowerCase() + ".");
        }
        return interpreter;
    }

    /**
     * Releases the interpreter back into the pool.
     *
     * @param interpreter the {@code SharedInterpreter} to release
     */
    public void releaseInterpreter(SharedInterpreter interpreter) {
        if (interpreter != null) {
            interpreterPool.offer(interpreter);
        }
    }

    /**
     * Closes all interpreters in the pool and clears the pool.
     *
     * <p>After this call, the singleton instance is also reset to {@code null},
     * allowing reinitialization if needed.
     */
    public void close() {
        synchronized (lock) {
            for (SharedInterpreter interpreter : interpreterPool) {
                try {
                    interpreter.close();
                } catch (Exception e) {
                    System.err.println("[ERROR] Failed to close Python interpreter.");
                    e.printStackTrace();
                }
            }
            interpreterPool.clear();
            instance = null;
        }
    }

    /**
     * Retrieves the configured maximum pool size.
     *
     * @return the pool size
     */
    public int getPoolSize() {
        return poolSize;
    }

    /**
     * Retrieves the number of interpreters currently available in the pool.
     *
     * @return the number of available interpreters
     */
    public int getAvailableInterpreterCount() {
        return interpreterPool.size();
    }
}