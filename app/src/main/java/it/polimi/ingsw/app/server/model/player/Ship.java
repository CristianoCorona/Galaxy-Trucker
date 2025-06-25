package it.polimi.ingsw.app.server.model.player;


import java.util.*;
import java.util.stream.Collectors;

import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.exceptions.*;

public class Ship {
    private final ArrayList<ArrayList<Optional<Component>>> grid; //Matrix aren't type-safe because of variance properties
    private final boolean[][] constraints; //this grid filters the valid boxes and depends on the game concrete instance
    private final HashMap<String,ArrayList<Component>> components_map;
    private final ArrayList<Optional<Component>> sideboard;
    private final int firstRowIndex=5; //cardboard coordinates don't start from 0
    private final int firstColIndex=4;

    public Ship(boolean[][] constraints) {
        //initializing empty grid; size is as big as the biggest grid in the game
        int col_max = 7, row_max = 5;
        int starting_row=((row_max - (row_max%2))/2);
        int starting_col=((col_max - (col_max%2))/2);

        grid = new ArrayList<ArrayList<Optional<Component>>>();
        for (int i = 0; i < row_max; i++) {
            ArrayList<Optional<Component>> row = new ArrayList<Optional<Component>>();
            for (int j = 0; j < col_max; j++) {
                row.add(Optional.empty());
            }
            grid.add(row);
        }
        //constraints works as a stencil; it's provided by the GameClass
        this.constraints = constraints;
        components_map = new HashMap<String, ArrayList<Component>>();
        sideboard = new ArrayList<>();
        sideboard.add(Optional.empty());
        sideboard.add(Optional.empty());
        //add the starting cabin
        Connector pipe = new UniversalPipe();
        Component starting_cabin=new Cabin(pipe,pipe,pipe,pipe); //TODO use the actual starting cabin code!
        try{
            weldComponent(starting_cabin,starting_row,starting_col);
        }
        catch (InvalidSpaceExc e){
            System.out.println(e.getMessage());
        }
    }

    public int getFirstRowIndex() {return  firstRowIndex;}
    public int getFirstColIndex() {return  firstColIndex;}

    public boolean outOfBounds(int row, int col) {
        return(row<0||row>=grid.size()||col<0||col>=grid.getFirst().size());
    }

    public Optional<Component> getFromGrid(int row, int col) throws OutOfBoundsExc{
        if(outOfBounds(row,col)) throw new OutOfBoundsExc() ;
        return grid.get(row).get(col);
    }
    public int getGridRowLength(){return grid.getFirst().size();}
    public int getGridColLength(){return grid.size();}

    public boolean checkConnections(){
        for(String key:components_map.keySet()){
            for(Component c:components_map.get(key)){
                if(!c.checkLegal(this)) {
                    return false;
                }
            }
        }
        return true;
        /*Optional<Component> curr;
          for(int i = 0; i < grid.size(); i++){
            for(int j = 0; j < grid.get(i).size(); j++){
                curr=grid.get(i).get(j);
                if(curr.isPresent()){
                    if(!curr.get().checkLegal(this)) return false;
                }
            }
        }
        return true;*/
    }

    public boolean checkIslands(){
        if(components_map.isEmpty()) return true;
        //recursive
        //find first item
        Set<Component> visited = new HashSet<>(); //it will be used to keep track of visited "nodes"
        Optional<Component> start=grid.stream() //Stream of ArrayList<Optional<Component>>
                                        .flatMap(ArrayList::stream) //flatten the rows into a stream of Optional
                                        .filter(Optional::isPresent) //discard empty ones
                                        .map(Optional::get) //Stream of Components
                                        .findAny(); //returns Optional<Component>
        visited=dfs(start.get(),visited);
        //let's see if we found every welded component
        Set<Component> welded = grid.stream()
                .flatMap(ArrayList::stream)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
        return welded.equals(visited);
    }

    private Set<Component> dfs(Component node, Set<Component> visited){
        //recursive implementation of DFS search for graphs
        Optional<Component> neigh;
        visited.add(node);

        for (Orientation orientation : Orientation.values()) {
            try {
                neigh = node.getNeighbor(this, orientation);
                if (neigh.isPresent() && !visited.contains(neigh.get()) && !node.isSmoothSide(orientation)) { //if there's a smooth-smooth interface, we don't explore the path
                    visited = dfs(neigh.get(), visited);
                }
            }
            catch(OutOfBoundsExc e){} //if I reached the end of the grid, I can just check the remaining directions
        }
        return visited;
    }

    public void weldComponent(Component component, int row, int col) throws InvalidSpaceExc{
        //check the availability of the requested placement
        //within the main grid
        if(outOfBounds(row,col)) throw new InvalidSpaceExc();
        //check using constraints
        if(!constraints[row][col]) throw new InvalidSpaceExc();
        //check whether the space is already occupied
        if(grid.get(row).get(col).isPresent()) throw new InvalidSpaceExc();

        //let's set the component info on his position in the grid
        component.setPosition(row,col);
        //the component can now be welded
        grid.get(row).set(col,Optional.of(component));

        //insertion in the map
        String code = component.getComponentCode();
        if(!components_map.containsKey(code))
            components_map.put(code,new ArrayList<Component>());
        components_map.get(code).add(component);
        return;
    }

    public void destroyComponent(int row, int col) throws InvalidSpaceExc{
        if(outOfBounds(row,col)) throw new InvalidSpaceExc();
        Optional<Component> target =  grid.get(row).get(col);
        if(target.isEmpty()) throw new InvalidSpaceExc();
        //LifeSupport -> aliens might die
        if(target.get().getComponentCode().equals("LifeSupportSystem")){ //I need to check whether there is an Alien that cannot live anymore
            Type type =  target.get().getType();
            for(Component cabin : components_map.get("Cabin")){
                if(cabin.getType().equals(type)&&!(cabin.getPrimaryInfo()==0)){ //check if it's still alive
                    boolean foundSupport = false;
                    for (Orientation orientation : Orientation.values()) {
                        Optional<Component> neighbour = cabin.getNeighbor(this, orientation);
                        if (neighbour.isPresent() && neighbour.get().getComponentCode().equals("LifeSupportSystem")) {
                            Component support = neighbour.get();
                            if(support.getType().equals(type) && (support.getComponentID()!=target.get().getComponentID())){ //it has to be a DIFFERENT LifeSupport
                                foundSupport = true;
                                break;
                            }
                        }
                    }
                    if(!foundSupport) { //the alien is dead
                        cabin.removeUnit(1); //TODO we are leaving a cabin with an alien type set, but empty!
                    }
                }
            }
        }
        //remove from map
        String code = target.get().getComponentCode();
        components_map.get(code).remove(target.get());
        //if the list is now empty, I can destroy it
        if(components_map.get(code).isEmpty()){
            components_map.remove(code);
        }
        //remove from grid
        grid.get(row).set(col,Optional.empty());
    }


    public void componentToSideboard(Component component) throws NoMoreSpaceExc{
        if (sideboard.getFirst().isPresent() && sideboard.get(1).isPresent()) throw new NoMoreSpaceExc();
        if(sideboard.getFirst().isEmpty()) sideboard.set(0,Optional.of(component));
        else sideboard.set(1,Optional.of(component));
    }

    public Component componentFromSideboard(int i) throws EmptyExc{
        if(sideboard.get(i).isEmpty()) throw new EmptyExc();
        Component result = sideboard.get(i).get();
        sideboard.set(i,Optional.empty());
        return result;
    }

    public int countExposedConnectors() {
        return components_map.values().stream()
                .flatMap(List::stream)
                .mapToInt(c -> c.countExposedConnectors(this))
                .sum();
    }


    public void equipeWithHumans(){
        for (Component c: components_map.get("Cabin")){
            if(c.getPrimaryInfo()==0)
                c.setPrimaryInfo(Type.HUMAN.ordinal());
        }
    }

    public HashMap<String, ArrayList<Component>> getComponents_map() {
        return new HashMap<>(components_map);
    }
    public ArrayList<Optional<Component>> getSideboard() {
        return new ArrayList<>(sideboard);
    }
}
