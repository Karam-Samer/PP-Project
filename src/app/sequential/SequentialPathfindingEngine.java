package app.sequential;

import app.algorithms.BFSPathFinder;
import app.algorithms.IPathFinder;
import app.algorithms.IPathfindingEngine;
import app.model.Path;
import app.model.PathRequest;

import java.util.ArrayList;
import java.util.List;


public class SequentialPathfindingEngine implements IPathfindingEngine{

    private final IPathFinder pathFinder;

    //-----------------------------------------constructors-----------------------------------------

    public SequentialPathfindingEngine() {
        this(new BFSPathFinder());
    }

    public SequentialPathfindingEngine(IPathFinder pathFinder) {
        if (pathFinder == null) {
            throw new IllegalArgumentException("pathFinder must not be null");
        }
        this.pathFinder = pathFinder;
    }

    //-----------------------------------------getters && setters-----------------------------------------

    @Override
    public IPathFinder getPathFinder() {
        return pathFinder;
    }

    //-----------------------------------------methods-----------------------------------------

    @Override
    public Path findPath(PathRequest request) {
        if (request == null) {
            return new Path();
        }
        return pathFinder.findPath(request);
    }

    @Override
    public List<Path> findPaths(List<PathRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }
        List<Path> paths = new ArrayList<>(requests.size());
        for (PathRequest request : requests) {
            paths.add(pathFinder.findPath(request));
        }
        return paths;
    }

}//class SequentialPathfindingEngine
