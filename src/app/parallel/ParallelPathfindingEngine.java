package app.parallel;

import app.algorithms.IPathFinder;
import app.algorithms.IPathfindingEngine;
import app.model.Path;
import app.model.PathRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelPathfindingEngine implements IPathfindingEngine {
    private final int numThreads;
    private final IPathFinder pathFinder;

    //-----------------------------------------------Constructors--------------------------------

    public ParallelPathfindingEngine(int numThreads, IPathFinder pathFinder){
        if (numThreads < 1){
            throw new IllegalArgumentException("numThreads must be at least 1");
        }
        if (pathFinder == null){
            throw new IllegalArgumentException("pathFinder must not be null");
        }
        this.numThreads = numThreads;
        this.pathFinder = pathFinder;
    }//constructor()

    //-----------------------------------------------Getters & Setters----------------------------------

    public int getNumThreads(){
        return numThreads;
    }//getNumThreads()

    @Override
    public IPathFinder getPathFinder(){
        return pathFinder;
    }

    //-----------------------------------------------Methods------------------------------------------

    @Override
    public Path findPath(PathRequest request){
        if (request == null){
            return new Path();
        }
        return pathFinder.findPath(request);
    }//findPath()

    @Override
    public List<Path> findPaths(List<PathRequest> requests){

        if (requests == null || requests.isEmpty()){
            return new ArrayList<>();
        }

        int poolSize = Math.min(numThreads, requests.size());
        ExecutorService executorService = Executors.newFixedThreadPool(poolSize);
        List<Future<Path>> futures = new ArrayList<>(requests.size());

        try{

            for(PathRequest request : requests){
                Callable<Path> task = () -> pathFinder.findPath(request);
                futures.add(executorService.submit(task));
            }

            List<Path> paths = new ArrayList<>(requests.size());

            for(Future<Path> future : futures){
                paths.add(future.get());
            }

            return paths;
        }
        catch(InterruptedException e){
            Thread.currentThread().interrupt();
            cancelAll(futures);
            throw new RuntimeException("Pathfinding execution was interrupted", e);
        }
        catch(ExecutionException e){
            cancelAll(futures);
            throw new RuntimeException("Error while executing pathfinding task", e);
        }
        finally{
            executorService.shutdown();
        }

    }//findPaths()

    private void cancelAll(List<Future<Path>> futures){

        for(Future<Path> future : futures){
            future.cancel(true);
        }

    }//cancelAll()

}//class ParallelPathfindingEngine
